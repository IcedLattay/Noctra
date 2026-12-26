package com.noctra.app.ui.companion

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.noctra.app.R
import com.noctra.app.data.repository.SleepSyncManager
import com.noctra.app.databinding.DialogMorningSleepBinding
import com.noctra.app.ui.common.SyncStateUi
import kotlinx.coroutines.launch

/**
 * Morning recap. FR-3.1: the recap carries the sync outcome together with
 * its remedy — the score block for Synced outcomes, the message + remedy
 * block for NoData / PermissionDenied / Health-Connect / Failed (Letter B
 * mockups). Wording and remedies come from [SyncStateUi], so this dialog
 * can never disagree with the Progress dashboard (AC: identical rendering).
 */
class MorningSleepPopupDialog : DialogFragment() {

    private var _binding: DialogMorningSleepBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CompanionViewModel by activityViewModels()

    private var onDismissListener: (() -> Unit)? = null
    private var onViewDetailsListener: (() -> Unit)? = null

    // Recap args, kept so every state emission can repaint the block.
    private var scoreArg = 0
    private var xpBonusArg = 0
    private var xpTotalArg = 0
    private var xpNightsArg = 1

    // "Last synced" stamp: written when a sync finishes, kept while the next
    // one runs — mockup 2 keeps the previous time.
    private var lastSyncedStamp: String? = null

    // Glyphs tinted once and reused (never re-created inside the collector).
    private var retryGlyph: android.graphics.drawable.Drawable? = null
    private var syncingGlyph: android.graphics.drawable.Drawable? = null

    fun setOnDismissCallback(listener: () -> Unit) {
        this.onDismissListener = listener
    }

    fun setOnViewDetailsCallback(listener: () -> Unit) {
        this.onViewDetailsListener = listener
    }

    override fun onDismiss(dialog: android.content.DialogInterface) {
        super.onDismiss(dialog)
        onDismissListener?.invoke()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogMorningSleepBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        scoreArg = arguments?.getInt(ARG_SCORE) ?: 0
        xpBonusArg = arguments?.getInt(ARG_XP_BONUS) ?: 0
        xpTotalArg = arguments?.getInt(ARG_XP_TOTAL) ?: xpBonusArg
        xpNightsArg = arguments?.getInt(ARG_XP_NIGHTS) ?: 1

        retryGlyph = ContextCompat.getDrawable(requireContext(), R.drawable.ic_refresh)
            ?.mutate()?.apply { setTint(Color.WHITE) }
        syncingGlyph = ContextCompat.getDrawable(requireContext(), R.drawable.ic_refresh)
            ?.mutate()?.apply { setTint(0xFF5A5A5A.toInt()) }

        renderScoreBlock()

        binding.btnViewDetails.setOnClickListener {
            onViewDetailsListener?.invoke()
            dismiss()
        }

        binding.btnNotNow.setOnClickListener {
            dismiss()
        }

        // FR-3.1: live sync state — the dialog repaints itself through the
        // Syncing transitions (mockups 2/4/6) without being rebuilt.
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state -> renderSync(state) }
            }
        }
    }

    /** Args-driven score block: gauge, band, XP rows, sentence. */
    private fun renderScoreBlock() {
        binding.tvScoreValue.text = scoreArg.toString()
        binding.pbSleepGauge.progress = scoreArg

        // Portion row always shows; total row (double star) only when the
        // tally bundles more than last night — repeating it would read as a bug.
        binding.tvXpPortion.text = signedPts(xpBonusArg)
        if (xpNightsArg > 1) {
            binding.tvXpTotal.text = signedPts(xpTotalArg)
            binding.tvXpTotal.visibility = View.VISIBLE
            binding.ivTotalStar.visibility = View.VISIBLE
        }

        // Full sentence multi-night, short form single-night. Words, no symbols.
        val portionVerb = if (xpBonusArg >= 0) "earned" else "lost"
        val portionPts = kotlin.math.abs(xpBonusArg)
        binding.tvXpSentence.text = if (xpNightsArg <= 1) {
            "You $portionVerb $portionPts sleep points from last night."
        } else {
            val totalPart = if (xpTotalArg >= 0) "a total of $xpTotalArg points"
            else "a total loss of ${kotlin.math.abs(xpTotalArg)} points"
            "You $portionVerb $portionPts sleep points from last night " +
                "and $totalPart across $xpNightsArg mornings."
        }

        binding.tvSleepQualityLabel.text = qualityLabel(scoreArg)
    }

    /**
     * One render for every mockup scenario: the score block for Synced
     * outcomes (and the pre-sync record), the message + remedy block for
     * everything else (mockups 3–9), and the pill button's states
     * (mockups 2/4/6 disable it to "Syncing…").
     */
    private fun renderSync(state: CompanionViewModel.CompanionUiState) {
        val result = state.syncResult
        val isSyncing = state.isLoading
        val dataUnavailable = SyncStateUi.isDataUnavailable(result)

        // The recap was emitted with a record (score/xp args) — or without
        // one, in which case the dialog's own Sync may still bring it in.
        val hasRecord = scoreArg > 0 || state.lastSleepScore != null
        val showScore = !dataUnavailable && hasRecord

        binding.tvSubtitle.visibility = if (showScore) View.VISIBLE else View.GONE
        binding.scoreGroup.visibility = if (showScore) View.VISIBLE else View.GONE
        if (showScore) {
            val gaugeScore = scoreArg.takeIf { it > 0 } ?: state.lastSleepScore ?: 0
            binding.tvScoreValue.text = gaugeScore.toString()
            binding.pbSleepGauge.progress = gaugeScore
            binding.tvSleepQualityLabel.text = qualityLabel(gaugeScore)
            // XP rows only when the recap was built from a settled record —
            // a later sync can bring the score but never the settlement.
            binding.rewardRows.visibility = if (scoreArg > 0) View.VISIBLE else View.GONE
            binding.tvXpSentence.visibility = if (scoreArg > 0) View.VISIBLE else View.GONE
        }

        // Last synced: Synced only, stamped when a sync finishes (mockup 2).
        val synced = result is SleepSyncManager.SyncResult.Synced
        if (synced && !isSyncing) lastSyncedStamp = SyncStateUi.lastSynced()
        binding.tvLastSynced.visibility = if (synced) View.VISIBLE else View.GONE
        if (synced) {
            binding.tvLastSynced.text = lastSyncedStamp ?: SyncStateUi.lastSynced()
        }

        // Message + remedy block (mockups 3–9). Failed keeps the score when
        // the record exists — a failed re-sync must not make data vanish.
        val showMessage = dataUnavailable || result is SleepSyncManager.SyncResult.Failed
        binding.messageGroup.visibility = if (showMessage) View.VISIBLE else View.GONE
        if (showMessage) {
            (binding.messageGroup.layoutParams as ViewGroup.MarginLayoutParams).let {
                it.height = if (showScore) {
                    ViewGroup.LayoutParams.WRAP_CONTENT
                } else {
                    dp(140)
                }
                binding.messageGroup.layoutParams = it
            }

            val heading = SyncStateUi.showHeading(result)
            binding.tvSyncHeading.visibility = if (heading) View.VISIBLE else View.GONE
            if (heading) binding.tvSyncHeading.text = SyncStateUi.HEADING
            binding.tvTroubleshootLink.visibility = if (heading) View.VISIBLE else View.GONE
            if (heading) {
                binding.tvTroubleshootLink.text = SyncStateUi.troubleshooting(requireContext())
                // TODO(FR-5.x): lands in the help center's "Sleep Data
                // Capturing" article; the host screen doesn't exist yet.
                binding.tvTroubleshootLink.setOnClickListener { }
            }
            binding.tvSyncMessage.text = SyncStateUi.body(result)
            binding.tvSyncMessage.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.analytics_muted))
        }

        renderSyncButton(result, isSyncing)
    }

    /** The remedy pill: violet + white, lavender + gray while syncing. */
    private fun renderSyncButton(result: SleepSyncManager.SyncResult?, isSyncing: Boolean) {
        val btn = binding.btnSync
        val label = SyncStateUi.actionLabel(result)
        if (label == null) {
            // Unsupported device (mockup 9): no button at all — one that
            // cannot install Health Connect would lie.
            btn.visibility = View.GONE
            return
        }
        btn.visibility = View.VISIBLE

        // Settings / install are the fix — they stay live even mid-sync
        // (mockups 7/8). Sync/Retry mirror the dashboard's Syncing state.
        if (!SyncStateUi.isDirectRemedy(result) && isSyncing) {
            btn.isEnabled = false
            btn.text = SyncStateUi.SYNCING
            btn.setTextColor(0xFF4D4D4D.toInt())
            btn.setCompoundDrawablesWithIntrinsicBounds(syncingGlyph, null, null, null)
        } else {
            btn.isEnabled = true
            btn.text = label
            btn.setTextColor(Color.WHITE)
            val icon = if (result is SleepSyncManager.SyncResult.Failed) retryGlyph else null
            btn.setCompoundDrawablesWithIntrinsicBounds(icon, null, null, null)
        }

        btn.setOnClickListener {
            when (result) {
                is SleepSyncManager.SyncResult.PermissionDenied -> runCatching {
                    startActivity(android.content.Intent(
                        androidx.health.connect.client.HealthConnectClient
                            .ACTION_HEALTH_CONNECT_SETTINGS))
                }
                SleepSyncManager.SyncResult.HealthConnectUnavailable -> runCatching {
                    startActivity(
                        com.noctra.app.utils.HealthConnectPermissionHelper.getInstallIntent())
                }
                else -> viewModel.syncNow()
            }
        }
    }

    private fun qualityLabel(score: Int): String = when {
        score >= 75 -> getString(R.string.companion_good_sleep_quality)
        score >= 50 -> "Fair Sleep Quality"
        else -> "Poor Sleep Quality"
    }

    /** dp → px for the message block's mockup height. */
    private fun dp(v: Int): Int =
        (v * resources.displayMetrics.density + 0.5f).toInt()

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // INC-052: the shown guard is persisted only now — the dialog has
        // actually started. Producing the pending recap in the ViewModel
        // never writes it, so a recap lost to backgrounding re-appears on
        // the next load instead of being silenced by its own guard.
        // Identity args are absent in the debug preview → zero writes there.
        val sessionDate = arguments?.getString(ARG_SESSION_DATE)
        val userId = arguments?.getString(ARG_USER_ID)
        val recapTypeName = arguments?.getString(ARG_RECAP_TYPE)
        if (sessionDate != null && userId != null && recapTypeName != null) {
            viewModel.onMorningRecapShown(
                MorningRecap(
                    sessionDate = sessionDate,
                    userId = userId,
                    type = if (recapTypeName == MorningRecapType.NO_DATA.name) {
                        MorningRecapType.NO_DATA
                    } else {
                        MorningRecapType.SCORE
                    },
                    score = arguments?.getInt(ARG_SCORE) ?: 0,
                    xp = arguments?.getInt(ARG_XP_BONUS) ?: 0
                )
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun signedPts(v: Int) = (if (v >= 0) "+" else "-") + kotlin.math.abs(v) + " pts"

    companion object {
        private const val ARG_SCORE = "score"
        private const val ARG_XP_BONUS = "xp_bonus"
        private const val ARG_XP_TOTAL = "xp_total"
        private const val ARG_XP_NIGHTS = "xp_nights"
        private const val ARG_SESSION_DATE = "session_date"
        private const val ARG_USER_ID = "user_id"
        private const val ARG_RECAP_TYPE = "recap_type"

        /** Debug preview: no recap identity → onStart() writes no guard. */
        fun newInstance(
            score: Int,
            xpBonus: Int,
            xpTotal: Int = xpBonus,
            xpNights: Int = 1
        ): MorningSleepPopupDialog {
            val args = Bundle().apply {
                putInt(ARG_SCORE, score)
                putInt(ARG_XP_BONUS, xpBonus)
                putInt(ARG_XP_TOTAL, xpTotal)
                putInt(ARG_XP_NIGHTS, xpNights)
            }
            return MorningSleepPopupDialog().apply {
                arguments = args
            }
        }

        /**
         * INC-052: the real recap carries its identity so onStart() can
         * persist the shown guard for exactly this date and account.
         */
        fun newInstance(
            sessionDate: String,
            userId: String,
            recapType: MorningRecapType,
            score: Int,
            xpBonus: Int,
            xpTotal: Int = xpBonus,
            xpNights: Int = 1
        ): MorningSleepPopupDialog {
            val args = Bundle().apply {
                putInt(ARG_SCORE, score)
                putInt(ARG_XP_BONUS, xpBonus)
                putInt(ARG_XP_TOTAL, xpTotal)
                putInt(ARG_XP_NIGHTS, xpNights)
                putString(ARG_SESSION_DATE, sessionDate)
                putString(ARG_USER_ID, userId)
                putString(ARG_RECAP_TYPE, recapType.name)
            }
            return MorningSleepPopupDialog().apply {
                arguments = args
            }
        }
    }
}
