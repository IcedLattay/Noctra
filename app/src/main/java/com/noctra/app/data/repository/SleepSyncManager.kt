package com.noctra.app.data.repository

import android.content.Context
import android.util.Log
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.noctra.app.NoctraApplication
import com.noctra.app.data.model.SleepRecord
import com.noctra.app.domain.usecase.HrBaselineUseCase
import com.noctra.app.domain.usecase.SleepQualityProcessingUseCase
import com.noctra.app.utils.HealthConnectPermissionHelper
import com.noctra.app.utils.DebugSyncFault
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.UUID

/**
 * SleepSyncManager
 *
 * The "Syncer" of the audit flow. Queries Google Health Connect, implements the
 * "Wake-Up Anchor" windowing and aggregation logic, derives sleep quality scores,
 * and stores the result as an idempotent SleepRecord (upsert on user_id + session_date).
 */
class SleepSyncManager {

    private val sleepRecordRepository = SleepRecordRepository()
    private val scoreCalculator = SleepQualityProcessingUseCase()
    private val hrBaselineUseCase = HrBaselineUseCase()

    sealed class SyncResult {
        data class Synced(val record: SleepRecord, val isPartial: Boolean) : SyncResult()
        data object NoData : SyncResult()

        /**
         * Sleep permission not granted (HR-only or nothing granted). The syncer
         * exits BEFORE any read attempt, so callers must treat this as a quiet
         * no-op — never retry. Self-heals if the user grants access later.
         */
        data object PermissionDenied : SyncResult()
        data object HealthConnectUnavailable : SyncResult()
        data class Failed(val error: Throwable) : SyncResult()
    }

    companion object {
        private const val TAG = "SleepSyncManager"

        // Stage types representing sleep (used to derive onset, wake, and duration)
        // Includes STAGE_TYPE_UNKNOWN because Mi Fitness uses it instead of STAGE_TYPE_SLEEPING
        private val SLEEP_STAGE_TYPES = setOf(
            SleepSessionRecord.STAGE_TYPE_SLEEPING,
            SleepSessionRecord.STAGE_TYPE_UNKNOWN,
            SleepSessionRecord.STAGE_TYPE_LIGHT,
            SleepSessionRecord.STAGE_TYPE_DEEP,
            SleepSessionRecord.STAGE_TYPE_REM
        )

        // Stage types with real granularity (vs. generic SLEEPING/UNKNOWN fillers)
        private val GRANULAR_STAGE_TYPES = setOf(
            SleepSessionRecord.STAGE_TYPE_LIGHT,
            SleepSessionRecord.STAGE_TYPE_DEEP,
            SleepSessionRecord.STAGE_TYPE_REM,
            SleepSessionRecord.STAGE_TYPE_AWAKE,
            SleepSessionRecord.STAGE_TYPE_AWAKE_IN_BED,
            SleepSessionRecord.STAGE_TYPE_OUT_OF_BED
        )

        // Wake-family stages: the restlessness signal
        private val WAKE_STAGE_TYPES = setOf(
            SleepSessionRecord.STAGE_TYPE_AWAKE,
            SleepSessionRecord.STAGE_TYPE_AWAKE_IN_BED,
            SleepSessionRecord.STAGE_TYPE_OUT_OF_BED
        )
    }

    // ---------------------------------------------------------------------
    // Public API
    // ---------------------------------------------------------------------

    fun isHealthConnectAvailable(context: Context = NoctraApplication.instance): Boolean {
        // DEBUG-ONLY override for FR-3.1 mockup 8 testing (HC not installed).
        // The flag is false in every normal run, so real availability checks are
        // completely unchanged.
        if (DebugSyncFault.forceHealthConnectUnavailable) {
            Log.w(TAG, "DebugSyncFault.forceHealthConnectUnavailable — reporting HC unavailable")
            return false
        }
        return HealthConnectPermissionHelper.isAvailable(context)
    }

    /**
     * Calculates the "Wake-Up Anchor" window for a specific session date.
     * Rule: Sleep segments ending between 4:00 AM and 4:00 PM on the following day
     * (device-local time) are attributed to that session date.
     */
    fun getWakeUpAnchorWindow(sessionDate: LocalDate): Pair<Instant, Instant> {
        val zone = ZoneId.systemDefault()
        val dayAfter = sessionDate.plusDays(1)

        val startOfWindow = LocalDateTime.of(dayAfter, LocalTime.of(4, 0))
            .atZone(zone)
            .toInstant()

        val endOfWindow = LocalDateTime.of(dayAfter, LocalTime.of(16, 0))
            .atZone(zone)
            .toInstant()

        return Pair(startOfWindow, endOfWindow)
    }

    /**
     * True once the anchor window for this session date has fully elapsed,
     * i.e. the synced data can be treated as final (no late sleepers pending).
     */
    fun isAnchorWindowClosed(sessionDate: LocalDate): Boolean {
        return Instant.now() >= getWakeUpAnchorWindow(sessionDate).second
    }

    /**
     * Full sync pipeline for one session date:
     * Health Connect -> parse stages -> aggregate -> score -> idempotent upsert.
     *
     * @param hrBaseline an explicit baseline override (debug/seed paths). When
     *                   null — the normal case — the baseline is learned from
     *                   the user's own sleep history via [HrBaselineUseCase]:
     *                   a rolling median of the last 7 nights with valid HR,
     *                   strictly before this session date. Stays null while
     *                   no HR history exists, so night 1 scores without HR
     *                   and its weight is redistributed.
     */
    suspend fun syncSessionDate(
        userId: String,
        sessionDate: LocalDate,
        hrBaseline: Double? = null,
        logParentId: String? = null
    ): SyncResult {
        Log.d(TAG, "syncSessionDate called for $sessionDate")

        // DEBUG-ONLY fault injection (FR-3.1 mockups 5/6). The flag is false in
        // every normal run, so this never alters real behaviour; when the debug
        // panel flips it, we return the same non-fatal Failed outcome a genuine
        // error would, exercising the Failed/Retry UI without a real I/O fault.
        if (DebugSyncFault.forceFailure) {
            Log.w(TAG, "DebugSyncFault.forceFailure set — returning synthetic Failed")
            return SyncResult.Failed(
                IllegalStateException("Forced sync failure (debug toggle)")
            )
        }

        // DEBUG-ONLY: force a Synced outcome so mockups 1/2 can be reached
        // without real Health Connect data. Checked after forceFailure so a
        // forced failure wins if both are on.
        if (DebugSyncFault.forceSynced) {
            Log.w(TAG, "DebugSyncFault.forceSynced set — returning synthetic Synced")
            val dateStr = sessionDate.toString()
            val existing = sleepRecordRepository
                .getRecordsInRange(userId, dateStr, dateStr)
                .firstOrNull()
            val record = DebugSyncFault.syncedRecord(userId, sessionDate, existing?.id)
            try {
                sleepRecordRepository.insertRecord(record)
            } catch (e: Exception) {
                Log.e(TAG, "Force-synced record insert failed", e)
            }
            return SyncResult.Synced(record, isPartial = false)
        }

        if (!isHealthConnectAvailable()) {
            Log.w(TAG, "Health Connect unavailable")
            HealthConnectPermissionHelper.logDiagnostics(NoctraApplication.instance)
            return SyncResult.HealthConnectUnavailable
        }

        return try {
            val client = HealthConnectClient.getOrCreate(NoctraApplication.instance)

            // PERMISSION GUARD: check grants BEFORE any read attempt.
            // Reading an ungranted type throws SecurityException, which callers
            // would misinterpret as a retryable failure. Sleep permission is
            // mandatory for the pipeline (HR alone feeds nothing); HR is optional.
            val granted = HealthConnectPermissionHelper.getGrantedPermissions(client)
            val sleepGranted = HealthConnectPermissionHelper.hasSleepPermission(granted)
            val hrGranted = HealthConnectPermissionHelper.hasHeartRatePermission(granted)
            Log.d(TAG, "Permissions — sleep: $sleepGranted, hr: $hrGranted")

            if (!sleepGranted) {
                Log.w(TAG, "Sleep permission denied — returning early")
                return SyncResult.PermissionDenied
            }

            val (anchorStart, anchorEnd) = getWakeUpAnchorWindow(sessionDate)
            Log.d(TAG, "Anchor window: $anchorStart → $anchorEnd")

            // 1. FETCH: Health Connect filters interval records by START time,
            //    so the query window must cover plausible sleep starts
            //    (previous noon onward) — NOT the anchor window, which starts
            //    at 4 AM and would exclude every normal night that began
            //    before it. The wake-up-anchor attribution (session END
            //    inside the anchor) is applied in code below instead.
            val zone = ZoneId.systemDefault()
            val fetchStart = LocalDateTime.of(sessionDate, LocalTime.NOON)
                .atZone(zone)
                .toInstant()
            val sleepResponse = client.readRecords(
                ReadRecordsRequest(
                    recordType = SleepSessionRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(fetchStart, anchorEnd)
                )
            )
            Log.d(TAG, "Raw sleep records fetched: ${sleepResponse.records.size}")
            val anchoredRecords = sleepResponse.records.filter { record ->
                record.endTime >= anchorStart && record.endTime <= anchorEnd
            }
            Log.d(TAG, "Records ending inside anchor: ${anchoredRecords.size}")

            // 2. PARSE: one RawSleepSegment per session (onset/wake from sleep stages)
            val segments = anchoredRecords.mapNotNull(::parseSession)
                .filter { it.durationMinutes > 0 }
            Log.d(TAG, "Parsed segments: ${segments.size}")

            if (segments.isEmpty()) {
                Log.w(TAG, "No valid segments — returning NoData")
                stampExistingRowIfNeeded(userId, sessionDate)
                return SyncResult.NoData
            }

            // 3. AGGREGATE: merge main sleep + naps into one night
            val aggregated = aggregateSegments(segments)
            if (aggregated == null) {
                Log.w(TAG, "Aggregation returned null — returning NoData")
                stampExistingRowIfNeeded(userId, sessionDate)
                return SyncResult.NoData
            }

            // 4. HEART RATE: nightly average over the aggregated sleep interval
            // (only when the user granted heart-rate access; null otherwise —
            // calculateScores() redistributes the weight)
            val avgHeartRate = if (hrGranted) {
                readAverageHeartRate(client, aggregated.onset, aggregated.wake)
            } else {
                null
            }

            // 4b. HR BASELINE: learned from prior nights' averages (rolling
            //     median). Only worth fetching history when this night actually
            //     has HR to compare; an explicit override wins for debug/seed.
            //     Null on the user's first-ever HR night, by design.
            val effectiveBaseline = if (avgHeartRate != null) {
                hrBaseline ?: hrBaselineUseCase.computeBaseline(userId, sessionDate)
            } else {
                null
            }

            // 5. SCORE
            val scores = scoreCalculator.calculateScores(
                durationMinutes = aggregated.durationMinutes,
                avgHeartRate = avgHeartRate,
                movementCount = aggregated.movementCount,
                hrBaseline = effectiveBaseline
            )
            Log.d(TAG, "Scores — duration: ${scores.durationScore}, hr: ${scores.heartRateScore}, movement: ${scores.movementScore}, composite: ${scores.compositeScore}")

            // 6. UPSERT: reuse the existing record's id for this user+date so the
            //    write is idempotent (provisional pass -> finalization overwrite)
            val dateStr = sessionDate.toString()
            val existing = sleepRecordRepository
                .getRecordsInRange(userId, dateStr, dateStr)
                .firstOrNull()

            val isPartial = !isAnchorWindowClosed(sessionDate)

            // Per-night bedtime snapshot, first-write-wins: keep the stamp
            // from the provisional pass; only unstamped rows take now.
            val profileBedtime = try {
                UserProfileRepository().getOrCreateProfile(userId).targetBedtime
            } catch (e: Exception) {
                Log.w(TAG, "Profile read failed, stamp falls back to null", e)
                null
            }

            val record = SleepRecord(
                id = existing?.id ?: UUID.randomUUID().toString(),
                userId = userId,
                sessionDate = dateStr,
                targetBedtime = existing?.targetBedtime ?: profileBedtime,
                // TEMP (XP economy): frozen at first computation — later
                // finalizations must not reprice the night.
                xpAccrued = existing?.xpAccrued ?: tierXp(scores.compositeScore),
                xpSettled = existing?.xpSettled ?: false,
                sleepOnsetTime = aggregated.onset.toString(),
                wakeTime = aggregated.wake.toString(),
                sleepDurationMinutes = aggregated.durationMinutes,
                avgHeartRateBpm = avgHeartRate,
                movementEventCount = aggregated.movementCount,
                hrBaselineAtScoring = effectiveBaseline,
                durationScore = scores.durationScore,
                heartRateScore = scores.heartRateScore,
                movementScore = scores.movementScore,
                compositeScore = scores.compositeScore,
                isPartialData = isPartial,
                dataCaptureSuccess = true
            )

            sleepRecordRepository.insertRecord(record)
            // First write for this night = a row now exists where there
            // wasn't one. The 5 PM overwrite of the 9 AM provisional pass
            // reuses the id, so it stays silent (per admin-panel spec).
            if (existing == null) {
                AppLogRepository.log(
                    userId = userId,
                    runType = "sleep_insert",
                    eventDetail = "System inserted a sleep session row " +
                        "for ${AppLogRepository.prettyDate(dateStr)}.",
                    details = buildJsonObject {
                        put("session_date", dateStr)
                        put("is_partial_data", isPartial)
                    },
                    parentId = logParentId
                )
            }
            Log.d(TAG, "Sync complete — record saved: ${record.sessionDate}, composite: ${record.compositeScore}")
            SyncResult.Synced(record, isPartial)
        } catch (e: Exception) {
            Log.e(TAG, "Sync failed", e)
            SyncResult.Failed(e)
        }
    }

    /**
     * XP economy (final): tier payout from a composite score.
     * Good ≥75: +160 · Moderate 50–74: +80 · Poor <50: −100.
     */
    private fun tierXp(compositeScore: Int?): Int {
        val score = compositeScore ?: 0
        return when {
            score >= 75 -> 160
            score >= 50 -> 80
            else -> -100
        }
    }

    // ---------------------------------------------------------------------
    // Parsing & aggregation
    // ---------------------------------------------------------------------

    /**
     * Stamp-only backfill for pre-feature rows: if this date already has a
     * row with no bedtime stamp, fill just that column (never overwrites).
     * Runs on the NoData path so already-synced nights still converge.
     */
    private suspend fun stampExistingRowIfNeeded(userId: String, sessionDate: LocalDate) {
        try {
            val dateStr = sessionDate.toString()
            val existing = sleepRecordRepository
                .getRecordsInRange(userId, dateStr, dateStr)
                .firstOrNull()
                ?: return
            if (existing.targetBedtime != null) return
            val bedtime = try {
                UserProfileRepository().getOrCreateProfile(userId).targetBedtime
            } catch (e: Exception) {
                null
            } ?: return
            sleepRecordRepository.stampTargetBedtime(userId, dateStr, bedtime)
            Log.d(TAG, "Stamped $dateStr with $bedtime")
        } catch (e: Exception) {
            Log.w(TAG, "Stamp pass failed for $sessionDate", e)
        }
    }

    /**
     * A single Health Connect sleep session parsed into Noctra's shape.
     *
     * @param onset start of the FIRST sleep-type stage (excludes pre-sleep awake time)
     * @param wake end of the LAST sleep-type stage (excludes morning awake-in-bed time)
     * @param durationMinutes sum of sleep-type stage durations
     * @param movementCount count of wake-family stages strictly between the first and
     *                      last sleep stage; null when the device only exports
     *                      coarse (SLEEPING/UNKNOWN) stages or no stages at all
     */
    data class RawSleepSegment(
        val onset: Instant,
        val wake: Instant,
        val durationMinutes: Int,
        val movementCount: Int?
    )

    data class AggregatedSleep(
        val onset: Instant,
        val wake: Instant,
        val durationMinutes: Int,
        val movementCount: Int?,
        val avgHeartRate: Double?
    )

    private fun parseSession(record: SleepSessionRecord): RawSleepSegment? {
        val stages = record.stages
        Log.d(TAG, "parseSession — ${stages.size} stages, session: ${record.startTime} → ${record.endTime}")

        // No stages exported: treat the whole session as one coarse sleep block
        if (stages.isEmpty()) {
            Log.d(TAG, "parseSession — no stages, treating as coarse block")
            return RawSleepSegment(
                onset = record.startTime,
                wake = record.endTime,
                durationMinutes = Duration.between(record.startTime, record.endTime)
                    .toMinutes().toInt(),
                movementCount = null
            )
        }

        // Log all stage types for debugging
        stages.forEach { stage ->
            Log.d(TAG, "parseSession — stage type: ${stage.stage}, start: ${stage.startTime}, end: ${stage.endTime}")
        }

        val sleepStages = stages.filter { it.stage in SLEEP_STAGE_TYPES }
        Log.d(TAG, "parseSession — sleepStages: ${sleepStages.size}")

        if (sleepStages.isEmpty()) {
            Log.w(TAG, "parseSession — no sleep-type stages found, returning null")
            return null
        }

        val onset = sleepStages.minOf { it.startTime }
        val wake = sleepStages.maxOf { it.endTime }

        // Calculate duration from onset → wake (not sum of individual stages)
        // This handles overlapping stages correctly (e.g., Mi Fitness writes
        // both SLEEPING and UNKNOWN for the same time range)
        val durationMinutes = Duration.between(onset, wake).toMinutes().toInt()

        // Coarse-device guard: only trust the movement count if the device
        // exported granular stages; SLEEPING-only exports carry no restlessness info
        val isGranular = stages.any { it.stage in GRANULAR_STAGE_TYPES }

        val movementCount = if (isGranular) {
            stages.count {
                it.stage in WAKE_STAGE_TYPES &&
                    it.startTime >= onset && it.endTime <= wake
            }
        } else {
            null
        }

        return RawSleepSegment(onset, wake, durationMinutes, movementCount)
    }

    /**
     * Aggregates multiple sleep segments (main sleep + naps) into a single night.
     */
    fun aggregateSegments(segments: List<RawSleepSegment>): AggregatedSleep? {
        if (segments.isEmpty()) return null

        val earliestOnset = segments.minOf { it.onset }
        val latestWake = segments.maxOf { it.wake }
        val totalDurationMinutes = segments.sumOf { it.durationMinutes }
        val totalMovement = segments.mapNotNull { it.movementCount }.sumOrNull()

        return AggregatedSleep(
            onset = earliestOnset,
            wake = latestWake,
            durationMinutes = totalDurationMinutes,
            movementCount = totalMovement,
            avgHeartRate = null // filled by readAverageHeartRate after aggregation
        )
    }

    private fun List<Int>.sumOrNull(): Int? {
        if (isEmpty()) return null
        return sum()
    }

    // ---------------------------------------------------------------------
    // Health Connect reads
    // ---------------------------------------------------------------------

    private suspend fun readAverageHeartRate(
        client: HealthConnectClient,
        start: Instant,
        end: Instant
    ): Double? {
        Log.d(TAG, "HR query window: $start → $end")
        val response = try {
            client.readRecords(
                ReadRecordsRequest(
                    recordType = HeartRateRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(start, end)
                )
            )
        } catch (e: Exception) {
            // HR is optional (weights redistribute), so a failed read must not
            // sink the whole night's sync — but log loudly so it's never silent.
            Log.e(TAG, "HR read threw ${e::class.simpleName}: ${e.message}")
            return null
        }

        dumpHrRecords("in-window", response.records)

        val samples = response.records.flatMap { it.samples }
        if (samples.isEmpty()) {
            // Distinguish "device has no HR data at all" from "HR exists but
            // sits OUTSIDE our sleep window" (clock skew, timezone shifts,
            // companion writing HR as workout-only blocks). Sweep ±12h.
            val sweepStart = start.minus(Duration.ofHours(12))
            val sweepEnd = end.plus(Duration.ofHours(12))
            val sweep = try {
                client.readRecords(
                    ReadRecordsRequest(
                        recordType = HeartRateRecord::class,
                        timeRangeFilter = TimeRangeFilter.between(sweepStart, sweepEnd)
                    )
                )
            } catch (e: Exception) {
                Log.e(TAG, "HR sweep threw ${e::class.simpleName}: ${e.message}")
                return null
            }
            dumpHrRecords("sweep ±12h [$sweepStart → $sweepEnd]", sweep.records)
            return null
        }

        val values = samples.map { it.beatsPerMinute.toDouble() }
        Log.d(
            TAG,
            "HR avg = ${"%.1f".format(values.average())} bpm " +
                "(${values.size} samples, min=${values.minOrNull()}, max=${values.maxOrNull()})"
        )
        return values.average()
    }

    /**
     * Diagnostic dump of what Health Connect actually handed back: per record
     * its interval, sample count, first bpm values, and the package that wrote
     * it — so "empty read" splits into "no data on device" vs "wrong window"
     * vs "written by <companion app>" at a glance.
     */
    private fun dumpHrRecords(label: String, records: List<HeartRateRecord>) {
        Log.d(TAG, "HR records $label: ${records.size}")
        records.take(10).forEachIndexed { i, r ->
            val bpms = r.samples.take(8).joinToString(",") { it.beatsPerMinute.toString() }
            val origin = r.metadata.dataOrigin.packageName
            Log.d(
                TAG,
                "  #$i [${r.startTime} → ${r.endTime}] " +
                    "${r.samples.size} samples from $origin, bpm=[$bpms]"
            )
        }
        if (records.size > 10) Log.d(TAG, "  …and ${records.size - 10} more records")
    }
}
