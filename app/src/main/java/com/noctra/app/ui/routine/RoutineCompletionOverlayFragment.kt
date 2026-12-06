package com.noctra.app.ui.routine

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.noctra.app.R
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.noctra.app.domain.usecase.RewardCalculationUseCase
import com.noctra.app.ui.streak.StreakRulesSheet
import kotlinx.coroutines.launch

/**
 * RoutineCompletionOverlayFragment
 *
 * Full-screen completion overlay shown after the user completes their routine.
 * Displays Dream Tokens, Growth Points, and current streak.
 *
 * Behavior (per SDD):
 *   - Not dismissible via back button
 *   - Auto-navigates to CompanionFragment after AUTO_DISMISS_MS milliseconds
 *   - Fades out before navigating (handled via nav transition animation)
 *
 * File location: com/noctra/app/ui/routine/RoutineCompletionOverlayFragment.kt
 */
class RoutineCompletionOverlayFragment : Fragment() {

    // ─── ViewModel ────────────────────────────────────────────────────────────

    private val routineViewModel: RoutineViewModel by activityViewModels()

    // ─── Views ────────────────────────────────────────────────────────────────

    private lateinit var tvTokensEarned: TextView
    private lateinit var tvStreak: TextView
    private lateinit var streakRow: View

    // ─── Constants ────────────────────────────────────────────────────────────

    companion object {
        /** How long the overlay stays visible before auto-navigating. */
        private const val AUTO_DISMISS_MS = 4000L
    }

    private val autoDismissHandler = Handler(Looper.getMainLooper())

    // ─── Lifecycle ────────────────────────────────────────────────────────────

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_routine_completion_overlay, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindViews(view)
        blockBackButton()
        observeRewardResult()
        scheduleAutoDismiss()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        autoDismissHandler.removeCallbacksAndMessages(null)
        // Detach first so closing the sheet here can't restart the timer.
        streakRulesSheet?.setOnDismissListener(null)
        streakRulesSheet?.dismiss()
        streakRulesSheet = null
    }

    // ─── Setup ────────────────────────────────────────────────────────────────

    private fun bindViews(view: View) {
        tvTokensEarned = view.findViewById(R.id.tv_tokens_earned)
        tvStreak       = view.findViewById(R.id.tv_streak)
        streakRow      = view.findViewById(R.id.ll_streak_row)
        streakRow.setOnClickListener { openStreakRules() }
    }

    /**
     * Blocks the system back button per SDD spec:
     * "Not dismissible via back button."
     */
    private fun blockBackButton() {
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    // Intentionally consume the back press — do nothing
                }
            }
        )
    }

    // ─── Reward Display ───────────────────────────────────────────────────────

    private fun observeRewardResult() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                routineViewModel.rewardResult.collect { result ->
                    result?.let { populateRewards(it) }
                }
            }
        }
    }

    private fun populateRewards(result: RewardCalculationUseCase.RewardResult) {
        tvTokensEarned.text = "+${result.tokensEarned}"

        // P7: the streak the completion actually wrote to the ledger (the
        // offline fallback's calculate() also fills newStreak). The old
        // "home streak + 1" was wrong whenever the chain restarted.
        val newStreak = result.newStreak
        val streakText = "$newStreak ${if (newStreak == 1) "day" else "days"}"
        tvStreak.text = streakText
        streakRow.contentDescription =
            "Current streak, $streakText. " + getString(R.string.streak_rules_info_cd)
    }

    // ─── Streak Rules (P7) ────────────────────────────────────────────────────

    private var streakRulesSheet: BottomSheetDialog? = null

    /**
     * Opens the Streak Rules sheet (SRS UC-2.1.3). The 4-second auto-close is
     * paused while the sheet is open and restarts in full when it closes, so
     * the user comes back to this same overlay. "Learn more" leaves for the
     * help article; back from there re-creates this overlay, which starts its
     * own 4 seconds again.
     */
    private fun openStreakRules() {
        if (streakRulesSheet?.isShowing == true) return
        autoDismissHandler.removeCallbacksAndMessages(null)
        streakRulesSheet = StreakRulesSheet.show(this) {
            streakRulesSheet = null
            if (view != null) scheduleAutoDismiss()
        }
    }

    // ─── Auto Dismiss ─────────────────────────────────────────────────────────

    /**
     * Navigates to CompanionFragment after AUTO_DISMISS_MS milliseconds.
     * Resets the RoutineViewModel so it's fresh for tomorrow's session.
     */
    private fun scheduleAutoDismiss() {
        autoDismissHandler.postDelayed({
            if (isAdded && !isDetached) {
                routineViewModel.reset()
                findNavController().navigate(
                    R.id.action_routineCompletionOverlayFragment_to_companionFragment
                )
            }
        }, AUTO_DISMISS_MS)
    }
}