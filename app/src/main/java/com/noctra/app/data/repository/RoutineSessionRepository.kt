package com.noctra.app.data.repository

import android.util.Log
import com.noctra.app.data.model.RoutineSession
import com.noctra.app.data.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * RoutineSessionRepository
 *
 * Data Access Layer for:
 *   - routine_sessions  (read + write)
 *
 * UPDATED per DB Migration 1 (8/28/26): the is_completed:Boolean column
 * was dropped and replaced with a status:String column
 * (PENDING/COMPLETED/MISSED).
 */
class RoutineSessionRepository {

    private val client = SupabaseClient.client
    private val tag = "RoutineSessionRepo"

    // ─── Session Lifecycle ───────────────────────────────────────────────────

    /**
     * Inserts tonight's PENDING row. [quickMode] true (FR-1.4) also marks the row
     * quick_mode = TRUE; a normal start sends exactly the same row as before
     * Quick existed, so it carries no marker (quick_mode stays NULL).
     */
    suspend fun startSession(
        userId: String,
        routineConfigId: String,
        sessionDate: String,
        startTimestamp: String,
        quickMode: Boolean = false
    ): RoutineSession {
        return try {
            client
                .from("routine_sessions")
                .insert(startRow(
                    userId = userId,
                    routineConfigId = routineConfigId,
                    sessionDate = sessionDate,
                    startTimestamp = startTimestamp,
                    quickMode = quickMode
                )) {
                    select()
                }
                .decodeSingle<RoutineSession>()
        } catch (e: IOException) {
            Log.e(tag, "Network error starting session", e)
            throw e
        } catch (e: SocketTimeoutException) {
            Log.e(tag, "Timeout starting session", e)
            throw e
        }
    }

    suspend fun completeSession(
        sessionId: String,
        completionTimestamp: String,
        streakAtCompletion: Int,
        multiplierApplied: Double,
        tokensEarned: Int,
        xpEarned: Int,
        logParentId: String? = null
    ) {
        try {
            client
                .from("routine_sessions")
                .update(SessionCompletion(
                    completionTimestamp = completionTimestamp,
                    streakAtCompletion = streakAtCompletion,
                    multiplierApplied = multiplierApplied,
                    tokensEarned = tokensEarned,
                    xpEarned = xpEarned
                )) {
                    filter { eq("id", sessionId) }
                }
            logStatusCompleted(sessionId, logParentId)
        } catch (e: IOException) {
            Log.e(tag, "Network error completing session", e)
            throw e
        } catch (e: SocketTimeoutException) {
            Log.e(tag, "Timeout completing session", e)
            throw e
        }
    }

    // ─── Completion Checks ───────────────────────────────────────────────────

    suspend fun hasCompletedSessionForDate(
        userId: String,
        sessionDate: String
    ): Boolean {
        return try {
            val result = client
                .from("routine_sessions")
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("session_date", sessionDate)
                        eq("status", "COMPLETED")
                    }
                }
                .decodeList<RoutineSession>()

            result.isNotEmpty()
        } catch (e: IOException) {
            Log.e(tag, "Network error checking completed session", e)
            throw e
        } catch (e: SocketTimeoutException) {
            Log.e(tag, "Timeout checking completed session", e)
            throw e
        }
    }

    suspend fun getSessionById(sessionId: String): RoutineSession? {
        return try {
            client.from("routine_sessions")
                .select { filter { eq("id", sessionId) } }
                .decodeSingleOrNull<RoutineSession>()
        } catch (e: IOException) {
            Log.e(tag, "Network error getting session by id", e)
            throw e
        } catch (e: SocketTimeoutException) {
            Log.e(tag, "Timeout getting session by id", e)
            throw e
        }
    }

    suspend fun getLastCompletedSession(userId: String): RoutineSession? {
        return try {
            client
                .from("routine_sessions")
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("status", "COMPLETED")
                    }
                    order("completion_timestamp", Order.DESCENDING)
                    limit(1)
                }
                .decodeSingleOrNull<RoutineSession>()
        } catch (e: IOException) {
            Log.e(tag, "Network error getting last completed session", e)
            throw e
        } catch (e: SocketTimeoutException) {
            Log.e(tag, "Timeout getting last completed session", e)
            throw e
        }
    }

    suspend fun getInProgressSession(
        userId: String,
        sessionDate: String
    ): RoutineSession? {
        return try {
            client
                .from("routine_sessions")
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("session_date", sessionDate)
                        eq("status", "PENDING")
                    }
                }
                .decodeSingleOrNull<RoutineSession>()
        } catch (e: IOException) {
            Log.e(tag, "Network error getting in-progress session", e)
            throw e
        } catch (e: SocketTimeoutException) {
            Log.e(tag, "Timeout getting in-progress session", e)
            throw e
        }
    }

    suspend fun getOldestPendingSession(userId: String): RoutineSession? {
        return try {
            client
                .from("routine_sessions")
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("status", "PENDING")
                    }
                    order("session_date", Order.ASCENDING)
                    limit(1)
                }
                .decodeSingleOrNull<RoutineSession>()
        } catch (e: IOException) {
            Log.e(tag, "Network error getting oldest pending session", e)
            throw e
        } catch (e: SocketTimeoutException) {
            Log.e(tag, "Timeout getting oldest pending session", e)
            throw e
        }
    }

    fun getTodayDateString(): String {
        return java.time.LocalDate.now().toString()
    }

    suspend fun getSessionsByDate(
        userId: String,
        sessionDate: String
    ): List<RoutineSession> {
        return try {
            client
                .from("routine_sessions")
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("session_date", sessionDate)
                    }
                }
                .decodeList<RoutineSession>()
        } catch (e: IOException) {
            Log.e(tag, "Network error getting sessions by date", e)
            throw e
        } catch (e: SocketTimeoutException) {
            Log.e(tag, "Timeout getting sessions by date", e)
            throw e
        }
    }

    // ─── Streak ──────────────────────────────────────────────────────────────

    suspend fun countCompletedSessions(userId: String): Int {
        return try {
            client.from("routine_sessions")
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("status", "COMPLETED")
                    }
                }
                .decodeList<RoutineSession>()
                .size
        } catch (e: IOException) {
            Log.e(tag, "Network error counting completed sessions", e)
            throw e
        } catch (e: SocketTimeoutException) {
            Log.e(tag, "Timeout counting completed sessions", e)
            throw e
        }
    }

    // ─── Missed Session ──────────────────────────────────────────────────────

    suspend fun recordMissedSession(
        userId: String,
        sessionDate: String,
        logParentId: String? = null
    ): String? {
        var loggedId: String? = null
        try {
            val existing = client
                .from("routine_sessions")
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("session_date", sessionDate)
                    }
                }
                .decodeList<RoutineSession>()

            if (existing.isEmpty()) {
                client
                    .from("routine_sessions")
                    .insert(MissedSessionInsert(
                        userId = userId,
                        sessionDate = sessionDate,
                        startTimestamp = "${sessionDate}T00:00:00"
                    ))
                loggedId = AppLogRepository.log(
                    userId = userId,
                    runType = "missed_insert",
                    eventDetail = "System inserted a routine session row " +
                        "marked as missed for ${AppLogRepository.prettyDate(sessionDate)}.",
                    details = buildJsonObject { put("session_date", sessionDate) },
                    parentId = logParentId
                )
            }
        } catch (e: IOException) {
            Log.e(tag, "Network error recording missed session", e)
            throw e
        } catch (e: SocketTimeoutException) {
            Log.e(tag, "Timeout recording missed session", e)
            throw e
        }
        return loggedId
    }

    /**
     * Writes the PENDING->COMPLETED transition and the admin-panel line for
     * it. Reads the row back first: [sessionId] is all the caller has, but
     * the log sentence needs the night's date.
     */
    suspend fun logStatusCompleted(sessionId: String, logParentId: String? = null) {
        val row = runCatching { getSessionById(sessionId) }.getOrNull() ?: return
        AppLogRepository.log(
            userId = row.userId,
            runType = "session_status",
            eventDetail = "System updated the status of the routine session row " +
                "for ${AppLogRepository.prettyDate(row.sessionDate)} to COMPLETED.",
            details = buildJsonObject {
                put("session_date", row.sessionDate)
                put("status", "COMPLETED")
            },
            parentId = logParentId
        )
    }

    /**
     * Logs one PENDING->MISSED (or any) status flip for a session row the
     * caller just rewrote.
     */
    suspend fun logStatusChanged(
        userId: String,
        sessionDate: String,
        newStatus: String,
        logParentId: String? = null
    ) {
        AppLogRepository.log(
            userId = userId,
            runType = "session_status",
            eventDetail = "System updated the status of the routine session row " +
                "for ${AppLogRepository.prettyDate(sessionDate)} to $newStatus.",
            details = buildJsonObject {
                put("session_date", sessionDate)
                put("status", newStatus)
            },
            parentId = logParentId
        )
    }

    /**
     * Returns the earliest session_date the user has ever recorded, or null if
     * they have no rows at all.
     *
     * ANALYTICS_SPEC.md §3: windows and the "Week N" counter anchor to the
     * first recorded night, not to profile creation. Paired with
     * [SleepRecordRepository.getEarliestSessionDate]; the caller takes the
     * earlier of the two.
     */
    suspend fun getEarliestSessionDate(userId: String): String? {
        return try {
            client.from("routine_sessions")
                .select {
                    filter { eq("user_id", userId) }
                    order("session_date", Order.ASCENDING)
                    limit(1)
                }
                .decodeSingleOrNull<SessionDateOnly>()
                ?.sessionDate
        } catch (e: Exception) {
            Log.w(tag, "Could not read earliest routine_sessions date", e)
            null
        }
    }

    @Serializable
    private data class SessionDateOnly(
        @SerialName("session_date") val sessionDate: String
    )

    suspend fun getSessionsInRange(
        userId: String,
        startDate: String,
        endDate: String
    ): List<RoutineSession> {
        return try {
            client
                .from("routine_sessions")
                .select {
                    filter {
                        eq("user_id", userId)
                        gte("session_date", startDate)
                        lte("session_date", endDate)
                    }
                    order("session_date", Order.ASCENDING)
                }
                .decodeList<RoutineSession>()
        } catch (e: IOException) {
            Log.e(tag, "Network error getting sessions in range", e)
            throw e
        } catch (e: SocketTimeoutException) {
            Log.e(tag, "Timeout getting sessions in range", e)
            throw e
        }
    }

    // ─── Database Sync Helpers ──────────────────────────────────────────────

    suspend fun insertSession(session: RoutineSession) {
        try {
            client.from("routine_sessions").upsert(session, onConflict = "id")
        } catch (e: IOException) {
            Log.e(tag, "Network error inserting session", e)
            throw e
        } catch (e: SocketTimeoutException) {
            Log.e(tag, "Timeout inserting session", e)
            throw e
        }
    }

    suspend fun insertSessions(sessions: List<RoutineSession>) {
        try {
            client.from("routine_sessions").upsert(sessions, onConflict = "id")
        } catch (e: IOException) {
            Log.e(tag, "Network error inserting sessions", e)
            throw e
        } catch (e: SocketTimeoutException) {
            Log.e(tag, "Timeout inserting sessions", e)
            throw e
        }
    }

    suspend fun deleteAllForUser(userId: String) {
        try {
            client.from("routine_sessions").delete {
                filter { eq("user_id", userId) }
            }
        } catch (e: IOException) {
            Log.e(tag, "Network error deleting sessions", e)
            throw e
        } catch (e: SocketTimeoutException) {
            Log.e(tag, "Timeout deleting sessions", e)
            throw e
        }
    }

    suspend fun finalizeOldPendingSessions(userId: String, logParentId: String? = null) {
        try {
            val fourteenDaysAgo = java.time.LocalDate.now().minusDays(14).toString()

            // Snapshot the rows this update is about to flip — once the
            // bulk write runs, PENDING is gone and the log can't tell
            // which nights it touched.
            val affected = runCatching {
                client.from("routine_sessions")
                    .select {
                        filter {
                            eq("user_id", userId)
                            eq("status", "PENDING")
                            lt("session_date", fourteenDaysAgo)
                        }
                    }
                    .decodeList<RoutineSession>()
            }.getOrDefault(emptyList())

            client.from("routine_sessions")
                .update(mapOf("status" to "MISSED")) {
                    filter {
                        eq("user_id", userId)
                        eq("status", "PENDING")
                        lt("session_date", fourteenDaysAgo)
                    }
                }

            affected.forEach { row ->
                logStatusChanged(userId, row.sessionDate, "MISSED", logParentId)
            }
        } catch (e: IOException) {
            Log.e(tag, "Network error finalizing old pending sessions", e)
            throw e
        } catch (e: SocketTimeoutException) {
            Log.e(tag, "Timeout finalizing old pending sessions", e)
            throw e
        }
    }

    companion object {
        /** Same settings as the app's Supabase client (SupabaseClient), so the row matches what it sends. */
        private val rowJson = Json {
            encodeDefaults = true
            explicitNulls = true
            ignoreUnknownKeys = true
        }

        /**
         * The routine_sessions row startSession inserts. Pure, so it is unit tested.
         *
         * A normal start is the same five keys as before Quick existed (user_id,
         * routine_config_id, session_date, start_timestamp, status PENDING). A Quick
         * start (FR-1.4) adds "quick_mode": true. The key is left out — not sent as
         * null — for a normal start, so normal sessions carry no marker and still
         * insert on a database that has no quick_mode column.
         */
        internal fun startRow(
            userId: String,
            routineConfigId: String,
            sessionDate: String,
            startTimestamp: String,
            quickMode: Boolean
        ): JsonObject {
            val normal = rowJson.encodeToJsonElement(
                NewSessionInsert.serializer(),
                NewSessionInsert(
                    userId = userId,
                    routineConfigId = routineConfigId,
                    sessionDate = sessionDate,
                    startTimestamp = startTimestamp
                )
            ).jsonObject
            if (!quickMode) return normal
            return JsonObject(normal + ("quick_mode" to JsonPrimitive(true)))
        }
    }

    @Serializable
    private data class NewSessionInsert(
        @SerialName("user_id") val userId: String,
        @SerialName("routine_config_id") val routineConfigId: String,
        @SerialName("session_date") val sessionDate: String,
        @SerialName("start_timestamp") val startTimestamp: String,
        val status: String = "PENDING"
    )

    @Serializable
    private data class MissedSessionInsert(
        @SerialName("user_id") val userId: String,
        @SerialName("session_date") val sessionDate: String,
        @SerialName("start_timestamp") val startTimestamp: String,
        val status: String = "MISSED"
    )

    @Serializable
    private data class SessionCompletion(
        val status: String = "COMPLETED",
        @SerialName("completion_timestamp") val completionTimestamp: String,
        @SerialName("streak_at_completion") val streakAtCompletion: Int,
        @SerialName("multiplier_applied") val multiplierApplied: Double,
        @SerialName("tokens_earned") val tokensEarned: Int,
        @SerialName("xp_earned") val xpEarned: Int
    )
}
