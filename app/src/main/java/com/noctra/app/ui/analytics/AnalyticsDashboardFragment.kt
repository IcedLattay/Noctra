package com.noctra.app.ui.analytics

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.noctra.app.R
import com.noctra.app.domain.usecase.BedtimeAdherenceCalculator
import com.noctra.app.domain.usecase.InsightGenerationUseCase
import com.noctra.app.data.repository.SleepSyncManager
import com.noctra.app.ui.common.SyncStateUi
import com.noctra.app.utils.HealthConnectPermissionHelper
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

class AnalyticsDashboardFragment : Fragment(R.layout.fragment_analytics_dashboard) {

    private val viewModel: AnalyticsViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val weekRangeLabel = view.findViewById<TextView>(R.id.text_week_range)
        val variability = view.findViewById<TextView>(R.id.text_variability)
        val btnPrev = view.findViewById<ImageView>(R.id.btn_week_prev)
        val btnNext = view.findViewById<ImageView>(R.id.btn_week_next)

        val lastNightDate = view.findViewById<TextView>(R.id.last_night_date)
        val lastNightScore = view.findViewById<TextView>(R.id.last_night_score)
        val lastNightLabel = view.findViewById<TextView>(R.id.last_night_label)
        val lastNightEmpty = view.findViewById<View>(R.id.last_night_empty)
        val lastNightStatsTop = view.findViewById<View>(R.id.last_night_stats_top)
        val lastNightStatsBottom = view.findViewById<View>(R.id.last_night_stats_bottom)
        val statDuration = view.findViewById<TextView>(R.id.stat_duration)
        val statOnset = view.findViewById<TextView>(R.id.stat_sleep_onset)
        val statHr = view.findViewById<TextView>(R.id.stat_avg_hr)
        val statRestlessness = view.findViewById<TextView>(R.id.stat_restlessness)
        val muted = ContextCompat.getColor(requireContext(), R.color.analytics_muted)
        val score = ContextCompat.getColor(requireContext(), R.color.analytics_score)
        val accent = score
        val black = ContextCompat.getColor(requireContext(), R.color.black)
        val loadingSpinner = view.findViewById<View>(R.id.loadingSpinner)

        val bedtimeAdherenceChart = view.findViewById<BedtimeAdherenceChartView>(R.id.chart_bedtime_adherence)
        val adherenceCalculator = BedtimeAdherenceCalculator()
        val routineCompletionChart = view.findViewById<RoutineCompletionRowView>(R.id.routine_completion_chart)
        val sleepQualityChart = view.findViewById<com.github.mikephil.charting.charts.LineChart>(R.id.chart_sleep_quality)
        SleepQualityChartConfig.configure(sleepQualityChart, requireContext())

        // Set empty state text for the chart
        sleepQualityChart.setNoDataText("No sleep quality data for this week")
        sleepQualityChart.setNoDataTextColor(requireContext().getColor(R.color.analytics_muted))

        val insightText = view.findViewById<TextView>(R.id.insight_text)

        // 30-day trend — its own clock, never shared with the block above
        val btnTrendPrev = view.findViewById<ImageView>(R.id.btn_trend_prev)
        val btnTrendNext = view.findViewById<ImageView>(R.id.btn_trend_next)
        val trendRangeLabel = view.findViewById<TextView>(R.id.text_trend_range)
        val trendChart = view.findViewById<SleepTrendChartView>(R.id.chart_trend)
        val trendPlaceholder = view.findViewById<TextView>(R.id.trend_placeholder)

        // ─── FR-3.1: sync-state block inside the Last Night card ──────────
        // Built ONCE here; the collector below only flips visibility/text, so
        // a burst of state emissions can never duplicate views (the
        // ScrollView rule that used to crash this screen).
        val cardLastNight = view.findViewById<ViewGroup>(R.id.card_last_night)

        val syncCard = android.widget.LinearLayout(requireContext()).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER_HORIZONTAL
            visibility = View.GONE
            layoutParams = android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(12) }
        }

        // Message block: fixed height in the message-only mockups (3–9) so
        // the copy sits centered with the button at the card's bottom, and
        // wrap-content when the score above it is showing.
        val syncBody = android.widget.LinearLayout(requireContext()).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            layoutParams = android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val syncHeading = TextView(requireContext()).apply {
            textSize = 15f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setTextColor(black)
            gravity = android.view.Gravity.CENTER
            visibility = View.GONE
            layoutParams = android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) }
        }

        val syncMessage = TextView(requireContext()).apply {
            textSize = 13f
            setTextColor(muted)
            gravity = android.view.Gravity.CENTER
            layoutParams = android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val troubleshootingLink = TextView(requireContext()).apply {
            textSize = 12f
            setTextColor(muted)
            gravity = android.view.Gravity.CENTER
            visibility = View.GONE
            layoutParams = android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(14) }
            // TODO(FR-5.x): lands in the help center's "Sleep Data Capturing"
            // article; the host screen doesn't exist yet.
            setOnClickListener { }
        }

        syncBody.addView(syncHeading)
        syncBody.addView(syncMessage)
        syncBody.addView(troubleshootingLink)

        val syncButton = androidx.appcompat.widget.AppCompatButton(requireContext()).apply {
            isAllCaps = false
            gravity = android.view.Gravity.CENTER
            textSize = 13f
            setBackgroundResource(R.drawable.bg_sync_button)
            setTextColor(android.graphics.Color.WHITE)
            setPadding(dp(20), dp(9), dp(20), dp(9))
            compoundDrawablePadding = dp(6)
            layoutParams = android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(14) }
        }

        // Glyphs tinted once and reused: retry is white on violet, the
        // syncing spinner gray on lavender (mockups 2/4/6).
        val retryGlyph = ContextCompat.getDrawable(requireContext(), R.drawable.ic_refresh)
            ?.mutate()?.apply { setTint(android.graphics.Color.WHITE) }
        val syncingGlyph = ContextCompat.getDrawable(requireContext(), R.drawable.ic_refresh)
            ?.mutate()?.apply { setTint(0xFF5A5A5A.toInt()) }

        syncCard.addView(syncBody)
        syncCard.addView(syncButton)
        cardLastNight.addView(syncCard)

        // The one writer for the remedy button: violet + white for actions,
        // lavender + gray + "Syncing…" while a sync runs (mockups 2/4/6).
        fun showActionButton(label: String, icon: android.graphics.drawable.Drawable?, action: () -> Unit) {
            syncButton.visibility = View.VISIBLE
            syncButton.isEnabled = true
            syncButton.text = label
            syncButton.setTextColor(android.graphics.Color.WHITE)
            syncButton.setCompoundDrawablesWithIntrinsicBounds(icon, null, null, null)
            syncButton.setOnClickListener { action() }
        }

        fun showSyncingButton() {
            syncButton.visibility = View.VISIBLE
            syncButton.isEnabled = false
            syncButton.text = SyncStateUi.SYNCING
            syncButton.setTextColor(0xFF4D4D4D.toInt())
            syncButton.setCompoundDrawablesWithIntrinsicBounds(syncingGlyph, null, null, null)
            syncButton.setOnClickListener(null)
        }

        // "Last synced" stamp: written when a sync finishes, kept while the
        // next one runs — mockup 2 keeps the previous time.
        var lastSyncedStamp: String? = null

        val mainContent = view.findViewById<View>(R.id.mainContent)
        val noInternetView = view.findViewById<View>(R.id.noInternetView)

        // Detail block navigation — ±1 day per tap (§3 small steps)
        btnPrev.setOnClickListener { viewModel.shiftDetail(-1) }
        btnNext.setOnClickListener { viewModel.shiftDetail(+1) }
        btnTrendPrev.setOnClickListener { viewModel.shiftTrend(-1) }
        btnTrendNext.setOnClickListener { viewModel.shiftTrend(+1) }

        lifecycleScope.launch {
            viewModel.state.collect { state ->
                // §3 batched loading: one spinner for the whole content block,
                // shown only on the very first resolve. Later window shifts reuse
                // the already-loaded snapshot, so a spinner there would be a lie.
                val showSpinner = state.isLoading && !state.hasLoaded
                loadingSpinner.visibility = if (showSpinner) View.VISIBLE else View.GONE

                // Handle offline state (§5: revisit-only data, so the existing
                // offline placeholder with retry is the right surface)
                if (state.isOffline) {
                    noInternetView.visibility = View.VISIBLE
                    mainContent.visibility = View.GONE
                    setupRetryButton(view)
                    return@collect
                } else {
                    noInternetView.visibility = View.GONE
                    mainContent.visibility = View.VISIBLE
                }

                weekRangeLabel.text = formatRange(state.detailStart, 7)
                btnNext.alpha = if (viewModel.canShiftDetailForward()) 1.0f else 0.3f
                btnPrev.alpha = if (viewModel.canShiftDetailBack()) 1.0f else 0.3f

                // Real date labels — §3 bans Mon-Sun calendar framing, so all
                // three charts label the same seven real dates.
                val dateLabels = dateLabelsFor(state.detailStart)

                // Sleep Quality chart — nulls become gaps, never zeros
                SleepQualityChartConfig.setData(
                    sleepQualityChart, requireContext(), state.detailScores, dateLabels
                )

                // Bedtime Adherence chart, built from the onsets already resolved
                // for this window so the pair chart and the completion cells can
                // never disagree about which nights exist. Each night is judged
                // against its own stamped bedtime, falling back to live.
                val globalTargetTime = parseTargetBedtime(state.targetBedtime)
                val adherence = dateLabels.indices.map { offset ->
                    val nightTarget = state.detailTargets.getOrNull(offset)
                        ?.let { parseTargetBedtime(it) } ?: globalTargetTime
                    adherenceCalculator.classify(
                        sessionDate = state.detailStart.plusDays(offset.toLong()),
                        targetBedtime = nightTarget,
                        sleepOnsetTime = state.detailOnsets.getOrNull(offset)?.toString()
                    )
                }
                // Hour-only target labels ("10 PM"), one per night with a row.
                // Stamp only — rowless nights stay blank (rule 4). Judging
                // above keeps the live fallback; labels don't.
                val targetLabels = dateLabels.indices.map { offset ->
                    formatTargetHour(state.detailTargets.getOrNull(offset))
                }
                bedtimeAdherenceChart.setData(adherence, dateLabels, targetLabels)

                // Completion cells
                routineCompletionChart.setData(state.detailCompletion, dateLabels)

                // §7 locked caption. No SD yet means no caption at all rather
                // than a fabricated "±0 min".
                variability.text = state.variabilitySd?.let {
                    getString(R.string.analytics_variability, it)
                }.orEmpty()
                variability.visibility =
                    if (state.variabilitySd == null) View.GONE else View.VISIBLE

                // ─── 30-day trend ─────────────────────────────────────────
                trendRangeLabel.text = formatRange(state.trendStart, TREND_DAYS)
                btnTrendNext.alpha = if (viewModel.canShiftTrendForward()) 1.0f else 0.3f
                btnTrendPrev.alpha = if (viewModel.canShiftTrendBack()) 1.0f else 0.3f

                // §2.2: only the trend waits. Everything else shows from night one.
                val showTrend = state.hasEnoughForTrend
                trendPlaceholder.visibility = if (showTrend) View.GONE else View.VISIBLE
                trendChart.visibility = if (showTrend) View.VISIBLE else View.INVISIBLE
                btnTrendPrev.isEnabled = showTrend
                btnTrendNext.isEnabled = showTrend

                if (showTrend) {
                    // First / middle / last date labels only — a 30-point axis of
                    // full dates would be unreadable at phone width.
                    val fmt = DateTimeFormatter.ofPattern("MMM d")
                    val end = state.trendStart.plusDays((TREND_DAYS - 1).toLong())
                    val mid = state.trendStart.plusDays((TREND_DAYS / 2).toLong())
                    trendChart.setData(
                        state.trendPoints,
                        state.trendAverages,
                        listOf(
                            state.trendStart.format(fmt),
                            mid.format(fmt),
                            end.format(fmt)
                        )
                    )
                }

                // Last Night card — §2.4. No window, no navigation: always the
                // most recent row, ignoring both range controls. The score keeps
                // one fixed colour (§6 item 3); the band lives in the label text,
                // so a low score reads as information rather than as an alarm.
                val syncResult = state.syncResult
                val isSyncing = state.isLoading
                // FR-3.1: the Synced result carries its own record — the
                // parallel DB read in refresh() can land before the upsert.
                val record = (syncResult as? SleepSyncManager.SyncResult.Synced)?.record
                    ?: state.lastNightRecord

                // Mockups 3–9: NoData / PermissionDenied / HC-unavailable
                // replace the card body with their remedy — no score, no
                // stats, no illustration behind the message.
                val dataUnavailable = SyncStateUi.isDataUnavailable(syncResult)
                val showScore = record != null && !dataUnavailable

                lastNightDate.text =
                    if (record != null) formatDate(record.sessionDate)
                    else formatDate(LocalDate.now().minusDays(1).toString())

                if (showScore && record != null) {
                    lastNightScore.visibility = View.VISIBLE
                    lastNightLabel.visibility = View.VISIBLE
                    lastNightEmpty.visibility = View.GONE
                    lastNightStatsTop.visibility = View.VISIBLE
                    lastNightStatsBottom.visibility = View.VISIBLE
                    lastNightLabel.textAlignment = View.TEXT_ALIGNMENT_INHERIT
                    (lastNightLabel.layoutParams as? ViewGroup.MarginLayoutParams)?.let {
                        it.width = ViewGroup.LayoutParams.WRAP_CONTENT
                        lastNightLabel.layoutParams = it
                    }
                    lastNightScore.text = record.compositeScore?.toString()
                        ?: getString(R.string.analytics_placeholder_dash)
                    // Set explicitly rather than left to the XML: the no-data
                    // branch below mutes these, and a score that arrives after a
                    // failed load must win its colour back.
                    lastNightScore.setTextColor(score)
                    lastNightLabel.text = qualityLabel(record.compositeScore)
                    lastNightLabel.setTextColor(black)
                    statDuration.text = formatDuration(record.sleepDurationMinutes)
                    statOnset.text = formatOnsetTime(record.sleepOnsetTime)
                    statHr.text = record.avgHeartRateBpm?.let { "${it.toInt()} bpm" }
                        ?: getString(R.string.analytics_placeholder_dash)
                    statRestlessness.text = restlessnessLabel(record.movementEventCount)
                } else if (syncResult == null) {
                    // Before the first sync resolves: the honest illustration
                    // state (FR-3.1 AC: never an empty area), no sync block yet.
                    lastNightScore.visibility = View.GONE
                    lastNightLabel.visibility = View.VISIBLE
                    lastNightEmpty.visibility = View.VISIBLE
                    lastNightStatsTop.visibility = View.GONE
                    lastNightStatsBottom.visibility = View.GONE
                    (lastNightLabel.layoutParams as? ViewGroup.MarginLayoutParams)?.let {
                        it.width = ViewGroup.LayoutParams.MATCH_PARENT
                        lastNightLabel.layoutParams = it
                    }
                    lastNightLabel.textAlignment = View.TEXT_ALIGNMENT_CENTER
                    lastNightLabel.text = getString(R.string.analytics_no_sleep_data)
                    lastNightLabel.setTextColor(black)
                } else {
                    // The remedy IS the card body (mockups 3–9): score, label,
                    // illustration and stats all step aside for the message.
                    lastNightScore.visibility = View.GONE
                    lastNightLabel.visibility = View.GONE
                    lastNightEmpty.visibility = View.GONE
                    lastNightStatsTop.visibility = View.GONE
                    lastNightStatsBottom.visibility = View.GONE
                }

                // ─── FR-3.1: outcome + remedy, exactly as the mockups ──────
                if (syncResult == null) {
                    syncCard.visibility = View.GONE
                } else {
                    syncCard.visibility = View.VISIBLE
                    // Message-only states get the mockups' tall, centered
                    // body; with the score above it the block just wraps.
                    (syncBody.layoutParams as android.widget.LinearLayout.LayoutParams).let {
                        it.height = if (showScore) {
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        } else {
                            dp(180)
                        }
                        syncBody.layoutParams = it
                    }

                    val heading = SyncStateUi.showHeading(syncResult)
                    syncHeading.visibility = if (heading) View.VISIBLE else View.GONE
                    if (heading) syncHeading.text = SyncStateUi.HEADING
                    troubleshootingLink.visibility = if (heading) View.VISIBLE else View.GONE
                    if (heading) troubleshootingLink.text =
                        SyncStateUi.troubleshooting(requireContext())

                    syncMessage.visibility = View.VISIBLE
                    syncMessage.setTextColor(muted)
                    syncMessage.text = SyncStateUi.body(syncResult)

                    when {
                        syncResult is SleepSyncManager.SyncResult.Synced -> {
                            // Stamp only when no sync is running; while one is,
                            // the previous stamp stays (mockup 2).
                            if (!isSyncing) lastSyncedStamp = SyncStateUi.lastSynced()
                            syncMessage.text = lastSyncedStamp ?: SyncStateUi.lastSynced()
                            if (isSyncing) showSyncingButton()
                            else showActionButton(SyncStateUi.SYNC, null) { viewModel.refresh() }
                        }
                        syncResult is SleepSyncManager.SyncResult.Failed -> {
                            if (isSyncing) showSyncingButton()
                            else showActionButton(
                                SyncStateUi.RETRY, retryGlyph
                            ) { viewModel.refresh() }
                        }
                        SyncStateUi.isDirectRemedy(syncResult) -> {
                            // Settings / install are the fix — they stay live
                            // even while a sync runs (mockups 7/8). No button
                            // at all when the device can't run Health Connect
                            // (mockup 9): one that can't install would lie.
                            val label = SyncStateUi.actionLabel(syncResult)
                            if (label == null) {
                                syncButton.visibility = View.GONE
                            } else if (syncResult is SleepSyncManager.SyncResult.PermissionDenied) {
                                showActionButton(label, null) {
                                    runCatching {
                                        startActivity(android.content.Intent(
                                            androidx.health.connect.client.HealthConnectClient
                                                .ACTION_HEALTH_CONNECT_SETTINGS))
                                    }
                                }
                            } else {
                                showActionButton(label, null) {
                                    runCatching {
                                        startActivity(
                                            HealthConnectPermissionHelper.getInstallIntent())
                                    }
                                }
                            }
                        }
                        else -> {
                            if (isSyncing) showSyncingButton()
                            else showActionButton(SyncStateUi.SYNC, null) { viewModel.refresh() }
                        }
                    }
                }

                // §2.3 / §7: the use case decides the outcome and the number;
                // the locked sentence lives in strings.xml. No bold spans — §6
                // drops the emphasised metric so the points read off the same
                // scale as the trend line above.
                when (val result = state.insightResult) {
                    is InsightGenerationUseCase.Result.Available -> {
                        insightText.text = when (result.outcome) {
                            InsightGenerationUseCase.Outcome.BETTER ->
                                getString(R.string.analytics_insight_better, result.points)
                            InsightGenerationUseCase.Outcome.WORSE ->
                                getString(R.string.analytics_insight_worse)
                            InsightGenerationUseCase.Outcome.SIMILAR ->
                                getString(R.string.analytics_insight_similar)
                        }
                        insightText.alpha = 1.0f
                    }
                    is InsightGenerationUseCase.Result.InsufficientData -> {
                        insightText.text = getString(R.string.analytics_insight_insufficient)
                        insightText.alpha = 0.7f
                    }
                    null -> {
                        insightText.text = ""
                        insightText.alpha = 0.5f
                    }
                }
            }
        }

        setupScrollToTop(view)

        viewModel.load(requireContext())
    }

    /** dp → px for the views built in code (FR-3.1 sync block). */
    private fun dp(v: Int): Int =
        (v * resources.displayMetrics.density + 0.5f).toInt()

    /**
     * §8: the FAB slides up once scrolled past the middle of the screen's
     * own scroll travel and slides back down near the top; tapping it does
     * a smooth scroll to 0. Single controller — show/hide is done with one
     * translation animator, never raw visibility, which fights it.
     *
     * Threshold is travel-relative (middle): fixed viewport multiples can
     * exceed the max travel and hide the button forever.
     */
    private fun setupScrollToTop(root: View) {
        val scrollView = root.findViewById<androidx.core.widget.NestedScrollView>(R.id.mainContent)
            ?: return
        val fab = root.findViewById<android.widget.ImageView>(R.id.btn_scroll_top) ?: return

        val density = root.resources.displayMetrics.density
        val parkedDy = (48 + 16 + 16) * density // button + margins, fully below edge
        var shown = false
        scrollView.setOnScrollChangeListener { _, _, scrollY, _, _ ->
            val maxTravel =
                ((scrollView.getChildAt(0)?.height ?: 0) - scrollView.height)
                    .coerceAtLeast(0)
            val wantShown = maxTravel > 0 && scrollY > maxTravel / 2
            if (wantShown == shown) return@setOnScrollChangeListener
            shown = wantShown
            if (wantShown) {
                fab.visibility = View.VISIBLE
                fab.animate().translationY(0f).setDuration(200).start()
            } else {
                fab.animate().translationY(parkedDy).setDuration(200).withEndAction {
                    if (!shown) fab.visibility = View.INVISIBLE
                }.start()
            }
        }

        fab.setOnClickListener {
            scrollView.smoothScrollTo(0, 0)
        }
    }

    // ─── Formatting helpers ──────────────────────────────────────────────

    /**
     * §7 locked range format: "Jun 14, 2026 - Jun 20, 2026". Plain dates only —
     * no Monday/Sunday framing, no month names standing in for a range.
     */
    private fun formatRange(start: LocalDate, days: Int): String {
        val end = start.plusDays((days - 1).toLong())
        return "${start.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))} - " +
            end.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
    }

    /**
     * "Jun 14" for each of the seven nights starting at [start]. All three charts
     * in the block share this list so their x-axes line up pixel for pixel.
     */
    private fun dateLabelsFor(start: LocalDate): List<String> {
        val fmt = DateTimeFormatter.ofPattern("MMM d")
        return (0 until DETAIL_DAYS).map { start.plusDays(it.toLong()).format(fmt) }
    }

    private fun formatDate(isoDate: String): String = try {
        LocalDate.parse(isoDate).format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
    } catch (e: Exception) { isoDate }

    private fun formatDuration(minutes: Int?): String {
        if (minutes == null) return getString(R.string.analytics_placeholder_dash)
        val h = minutes / 60
        val m = minutes % 60
        return "${h}h ${m}m"
    }

    private fun formatOnsetTime(isoTimestamp: String?): String {
        if (isoTimestamp == null) return getString(R.string.analytics_placeholder_dash)
        // Lenient parse (DbTime): strict Instant.parse rejects PostgREST
        // offset strings on pre-Android-14 runtimes.
        val instant = com.noctra.app.utils.DbTime.parseInstantOrNull(isoTimestamp)
            ?: return isoTimestamp
        return try {
            // Parse as UTC then convert to local time
            val localTime = LocalDateTime.ofInstant(instant, ZoneOffset.systemDefault())
            localTime.format(DateTimeFormatter.ofPattern("h:mm a"))
        } catch (e: Exception) {
            isoTimestamp
        }
    }

    private fun qualityLabel(score: Int?): String = when {
        score == null -> ""
        score >= 75 -> getString(R.string.analytics_quality_good)
        score >= 50 -> getString(R.string.analytics_quality_moderate)
        else -> getString(R.string.analytics_quality_poor)
    }

    private fun restlessnessLabel(count: Int?): String = when {
        count == null -> getString(R.string.analytics_placeholder_dash)
        count <= 10 -> "Low"
        count <= 30 -> "Moderate"
        else -> "High"
    }

    private fun parseTargetBedtime(stored: String?): java.time.LocalTime? {
        if (stored.isNullOrBlank()) return null
        return try {
            java.time.LocalTime.parse(stored)
        } catch (e: Exception) {
            null
        }
    }

    /** Hour-only target label ("10 PM"); blank when the night has no row. */
    private fun formatTargetHour(stored: String?): String {
        val time = parseTargetBedtime(stored) ?: return ""
        val hour12 = when (val h = time.hour % 12) {
            0 -> 12
            else -> h
        }
        return "$hour12 ${if (time.hour < 12) "AM" else "PM"}"
    }

    private fun setupRetryButton(view: View) {
        val noInternetView = view.findViewById<View>(R.id.noInternetView) ?: return
        val btnRetry = noInternetView.findViewById<android.widget.ImageButton>(R.id.btnRetry)
        val progressRetry = noInternetView.findViewById<android.widget.ProgressBar>(R.id.progressRetry)
        val tvRetry = noInternetView.findViewById<TextView>(R.id.tvRetry)

        btnRetry.setOnClickListener {
            btnRetry.visibility = View.GONE
            progressRetry.visibility = View.VISIBLE
            tvRetry.text = "retrying..."
            viewModel.retry(requireContext())
        }
    }
}
