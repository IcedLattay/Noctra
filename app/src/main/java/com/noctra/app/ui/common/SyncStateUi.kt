package com.noctra.app.ui.common

import android.content.Context
import android.graphics.Typeface
import android.os.Build
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import androidx.core.content.ContextCompat
import com.noctra.app.R
import com.noctra.app.data.repository.SleepSyncManager
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * FR-3.1: the sync outcome travels with its remedy, rendered **identically**
 * on the Progress dashboard and on the morning recap (AC: one wording, two
 * surfaces). Every string here is fixed by the Letter B mockups — do not
 * paraphrase, and keep both surfaces calling into this object so they can
 * never drift apart.
 */
object SyncStateUi {

    /** Bold, own-line heading — NoData only (mockups 3/4). */
    const val HEADING = "No sleep data found for last night."

    /** NoData body, rendered under [HEADING] (mockups 3/4). */
    const val NO_DATA_BODY =
        "Sleep score and XP aren't available yet. Open your companion app to sync."

    const val FAILED = "Sync failed."

    const val SYNC = "Sync"
    const val RETRY = "Retry"
    const val SYNCING = "Syncing..."
    const val OPEN_HC_SETTINGS = "Open Health Connect Settings"
    const val INSTALL_HC = "Install Health Connect"

    private const val LINK_PREFIX = "Still nothing? "
    private const val LINK_TEXT = "Troubleshooting guide."

    /**
     * Mockups 8 vs 9: on Android 13+ Health Connect installs from the Play
     * Store, so "isn't installed" + Install is honest; below that the device
     * cannot run it at all — "isn't supported", no button (a button that
     * cannot install anything would lie). Deliberately no package query:
     * FR-3.1's message constraint forbids one.
     */
    fun healthConnectInstallable(): Boolean = Build.VERSION.SDK_INT >= 33

    /** The three outcomes whose remedy replaces the score (mockups 3–9). */
    fun isDataUnavailable(result: SleepSyncManager.SyncResult?): Boolean =
        result is SleepSyncManager.SyncResult.NoData ||
            result is SleepSyncManager.SyncResult.PermissionDenied ||
            result is SleepSyncManager.SyncResult.HealthConnectUnavailable

    /**
     * The message for [result]. NoData returns the body only — its heading
     * is rendered separately, bold — while every other state is one muted
     * paragraph (mockups 3–9).
     */
    fun body(result: SleepSyncManager.SyncResult?): String = when (result) {
        is SleepSyncManager.SyncResult.Synced -> lastSynced()
        SleepSyncManager.SyncResult.NoData -> NO_DATA_BODY
        SleepSyncManager.SyncResult.PermissionDenied ->
            "$HEADING Sleep score and XP aren't available yet. Noctra needs Health Connect permission to read them."
        SleepSyncManager.SyncResult.HealthConnectUnavailable ->
            if (healthConnectInstallable())
                "$HEADING Sleep score and XP aren't available yet. Health Connect isn't installed on this device."
            else
                "$HEADING Sleep score and XP aren't available yet. Health Connect isn't supported on this device."
        is SleepSyncManager.SyncResult.Failed -> FAILED
        null -> NO_DATA_BODY
    }

    /** The bold black heading line — NoData only (mockups 3/4). */
    fun showHeading(result: SleepSyncManager.SyncResult?): Boolean =
        result is SleepSyncManager.SyncResult.NoData

    /** "Still nothing?" muted, link purple + bold (mockups 3/4). */
    fun troubleshooting(context: Context): SpannableString {
        val text = SpannableString(LINK_PREFIX + LINK_TEXT)
        val start = LINK_PREFIX.length
        val color = ContextCompat.getColor(context, R.color.analytics_score)
        text.setSpan(StyleSpan(Typeface.BOLD), start, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        text.setSpan(ForegroundColorSpan(color), start, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        return text
    }

    /**
     * "Last synced: Today, 7:30 AM" — stamped when a sync finishes and kept
     * while the next one runs (mockups 2/4/6 keep the previous stamp).
     */
    fun lastSynced(): String =
        "Last synced: Today, " +
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("h:mm a"))

    /**
     * The remedy button for [result]; null means no button at all — the
     * unsupported-device case, where a button would be a lie (mockup 9).
     */
    fun actionLabel(result: SleepSyncManager.SyncResult?): String? = when (result) {
        SleepSyncManager.SyncResult.HealthConnectUnavailable ->
            if (healthConnectInstallable()) INSTALL_HC else null
        SleepSyncManager.SyncResult.PermissionDenied -> OPEN_HC_SETTINGS
        is SleepSyncManager.SyncResult.Failed -> RETRY
        else -> SYNC
    }

    /** Retry is the only remedy carrying the refresh glyph. */
    fun actionIcon(result: SleepSyncManager.SyncResult?): Int? =
        if (result is SleepSyncManager.SyncResult.Failed) R.drawable.ic_refresh else null

    /** Settings / install: the remedy is not a re-sync (mockups 7–9). */
    fun isDirectRemedy(result: SleepSyncManager.SyncResult?): Boolean =
        result is SleepSyncManager.SyncResult.PermissionDenied ||
            result is SleepSyncManager.SyncResult.HealthConnectUnavailable
}
