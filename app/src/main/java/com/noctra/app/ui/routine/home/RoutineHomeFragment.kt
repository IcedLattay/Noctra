package com.noctra.app.ui.routine.home

import android.graphics.Rect
import android.os.Bundle
import android.view.LayoutInflater
import android.view.TouchDelegate
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.noctra.app.R
import com.noctra.app.domain.routine.ActivityDurationOptions
import com.noctra.app.domain.routine.QuickRoutine
import com.noctra.app.ui.routine.RoutineViewModel
import com.noctra.app.ui.streak.StreakRules
import com.noctra.app.ui.streak.StreakRulesSheet
import kotlinx.coroutines.launch

/**
 * RoutineHomeFragment
 *
 * The Routine tab's root screen. Renders one of:
 *   - Loading    → (skeleton, optional)
 *   - NoRoutine  → empty state, prompts onboarding completion
 *   - BeforeWindow → activity list + "Edit Routine" button + window hint
 *   - InWindow   → activity list + "Begin Routine" and "Quick Routine" (FR-1.4) buttons
 *   - Resumable  → activity list + "Resume Routine" button — NEW, Flag 26
 *   - Completed  → "Routine Complete!" celebration card
 *
 * File location: com/noctra/app/ui/routine/home/RoutineHomeFragment.kt
 */
class RoutineHomeFragment : Fragment() {

    // ─── ViewModels ──────────────────────────────────────────────────────────

    private val homeViewModel: RoutineHomeViewModel by viewModels()
    private val routineViewModel: RoutineViewModel by activityViewModels()

    // ─── Views ───────────────────────────────────────────────────────────────

    private lateinit var tvTitle: TextView
    private lateinit var tvSubtitle: TextView
    private lateinit var tvWindowHint: TextView
    private lateinit var tvStreakCount: TextView
    private lateinit var streakBadge: View
    private lateinit var ivStreakAtRisk: View
    private lateinit var tvStreakAtRisk: View
    private lateinit var cardsContainer: LinearLayout
    private lateinit var btnBeginRoutine: Button
    private lateinit var btnQuickRoutine: Button
    private lateinit var btnEditRoutine: Button
    private lateinit var btnResumeRoutine: Button
    private lateinit var layoutCompleted: LinearLayout
    private lateinit var layoutNoRoutine: LinearLayout
    private lateinit var layoutEndedNotice: LinearLayout
    private lateinit var tvEndedNotice: TextView

    // ─── Lifecycle ───────────────────────────────────────────────────────────

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_routine_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindViews(view)
        setupListeners()
        observeState()
    }

    override fun onResume() {
        super.onResume()
        homeViewModel.refresh()
    }

    // ─── Setup ───────────────────────────────────────────────────────────────

    private fun bindViews(view: View) {
        tvTitle           = view.findViewById(R.id.tv_routine_title)
        tvSubtitle        = view.findViewById(R.id.tv_routine_subtitle)
        tvWindowHint      = view.findViewById(R.id.tv_window_hint)
        tvStreakCount     = view.findViewById(R.id.tv_streak_count)
        streakBadge       = view.findViewById(R.id.ll_streak_badge)
        ivStreakAtRisk    = view.findViewById(R.id.iv_streak_at_risk)
        tvStreakAtRisk    = view.findViewById(R.id.tv_streak_at_risk)
        cardsContainer  = view.findViewById(R.id.cards_container)
        btnBeginRoutine   = view.findViewById(R.id.btn_begin_routine)
        btnQuickRoutine   = view.findViewById(R.id.btn_quick_routine)
        btnEditRoutine    = view.findViewById(R.id.btn_edit_routine)
        btnResumeRoutine  = view.findViewById(R.id.btn_resume_routine)
        layoutCompleted   = view.findViewById(R.id.layout_completed_state)
        layoutNoRoutine   = view.findViewById(R.id.layout_no_routine_state)
        layoutEndedNotice = view.findViewById(R.id.layout_ended_notice)
        tvEndedNotice     = view.findViewById(R.id.tv_ended_notice)
    }

    private fun setupListeners() {
        view?.findViewById<View>(R.id.btn_dismiss_ended_notice)?.setOnClickListener {
            routineViewModel.clearEndedNotice()
        }

        // P7 (SRS UC-2.1.3): the streak badge opens the Streak Rules sheet.
        // Read-only — closing it leaves the home exactly as it was.
        streakBadge.setOnClickListener {
            if (streakRulesSheet?.isShowing == true) return@setOnClickListener
            streakRulesSheet = StreakRulesSheet.show(this)
        }
        // The badge is a slim pill (~28dp); grow its touch area to 48dp tall
        // without changing how it looks. Re-done on every layout, since the
        // badge widens when "At risk" appears.
        streakBadge.addOnLayoutChangeListener { badge, _, _, _, _, _, _, _, _ ->
            val parent = badge.parent as? View ?: return@addOnLayoutChangeListener
            val hit = Rect()
            badge.getHitRect(hit)
            val minPx = (48 * badge.resources.displayMetrics.density).toInt()
            val grow = ((minPx - hit.height()) / 2).coerceAtLeast(0)
            hit.top -= grow
            hit.bottom += grow
            parent.touchDelegate = TouchDelegate(hit, badge)
        }
    }

    // ─── Streak (P7) ─────────────────────────────────────────────────────────

    private var streakRulesSheet: BottomSheetDialog? = null

    /**
     * The streak badge: the number, plus the at-risk indicator while the first
     * miss is set and the streak is above zero (StreakRules.isAtRisk, decided
     * in the ViewModel from the ledger it already read).
     */
    private fun renderStreak(streak: Int, atRisk: Boolean) {
        val base = "$streak day streak"
        tvStreakCount.text = base
        val riskVisibility = if (atRisk) View.VISIBLE else View.GONE
        ivStreakAtRisk.visibility = riskVisibility
        tvStreakAtRisk.visibility = riskVisibility
        val risk = if (atRisk) {
            ". " + getString(R.string.streak_at_risk_cd, StreakRules.resetValue())
        } else ""
        streakBadge.contentDescription =
            "$base$risk. " + getString(R.string.streak_rules_info_cd)
    }

    // ─── State Observation ───────────────────────────────────────────────────

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    homeViewModel.state.collect { state ->
                        renderState(state)
                    }
                }
                launch {
                    routineViewModel.endedNotice.collect { renderEndedNotice(it) }
                }
            }
        }
    }

    /**
     * FR-2.2: explains why the last routine ended without a resume dialog. Stays
     * until the user dismisses it (✕) or a new routine starts.
     */
    private fun renderEndedNotice(reason: RoutineViewModel.EndReason?) {
        if (reason == null) {
            layoutEndedNotice.visibility = View.GONE
            return
        }
        tvEndedNotice.text = when (reason) {
            RoutineViewModel.EndReason.AWAY ->
                "Your last routine ended because you were away for over an hour. You can start fresh next time."
            RoutineViewModel.EndReason.SESSION_LIMIT ->
                "Your last routine ended because it ran past the 60-minute limit. You can start fresh next time."
        }
        layoutEndedNotice.visibility = View.VISIBLE
    }

    private fun renderState(state: RoutineHomeViewModel.RoutineHomeState) {
        val noInternetView = view?.findViewById<View>(R.id.noInternetView)

        if (state is RoutineHomeViewModel.RoutineHomeState.Offline) {
            noInternetView?.visibility = View.VISIBLE
            tvTitle.visibility = View.GONE
            tvSubtitle.visibility = View.GONE
            view?.findViewById<View>(R.id.ll_streak_badge)?.visibility = View.GONE
            layoutCompleted.visibility = View.GONE
            layoutNoRoutine.visibility = View.GONE
            btnBeginRoutine.visibility = View.GONE
            btnQuickRoutine.visibility = View.GONE
            btnEditRoutine.visibility = View.GONE
            cardsContainer.visibility = View.GONE
            tvWindowHint.visibility = View.GONE
            quickSheet?.dismiss()
            setupRetryButton()
            return
        } else {
            noInternetView?.visibility = View.GONE
            tvTitle.visibility = View.VISIBLE
            tvSubtitle.visibility = View.VISIBLE
            view?.findViewById<View>(R.id.ll_streak_badge)?.visibility = View.VISIBLE
        }

        // Reset all conditional UI first.
        layoutCompleted.visibility = View.GONE
        layoutNoRoutine.visibility = View.GONE
        btnBeginRoutine.visibility = View.GONE
        btnQuickRoutine.visibility = View.GONE
        btnEditRoutine.visibility = View.GONE
        btnResumeRoutine.visibility = View.GONE
        // The Quick sheet belongs to the in-window state only (FR-1.4).
        if (state !is RoutineHomeViewModel.RoutineHomeState.InWindow) quickSheet?.dismiss()
        cardsContainer.visibility = View.GONE
        tvWindowHint.visibility = View.GONE

        when (state) {
            is RoutineHomeViewModel.RoutineHomeState.Loading -> {
                // TODO: optional shimmer skeleton
            }

            is RoutineHomeViewModel.RoutineHomeState.NoRoutine -> {
                layoutNoRoutine.visibility = View.VISIBLE
            }

            is RoutineHomeViewModel.RoutineHomeState.BeforeWindow -> {
                tvSubtitle.text = "${state.activities.size} activities • ${state.totalDurationMinutes} minutes total"
                renderStreak(state.currentStreak, state.streakAtRisk)
                tvWindowHint.text = "Routine opens at ${state.routineStartTime}"
                tvWindowHint.visibility = View.VISIBLE

                renderCards(state.activities)
                cardsContainer.visibility = View.VISIBLE

                btnEditRoutine.visibility = View.VISIBLE
                btnEditRoutine.setOnClickListener {
                    navigateToEditRoutine()
                }
            }

            is RoutineHomeViewModel.RoutineHomeState.InWindow -> {
                tvSubtitle.text = "${state.activities.size} activities • ${state.totalDurationMinutes} minutes total"
                renderStreak(state.currentStreak, state.streakAtRisk)

                renderCards(state.activities)
                cardsContainer.visibility = View.VISIBLE

                btnBeginRoutine.visibility = View.VISIBLE
                btnBeginRoutine.setOnClickListener {
                    routineViewModel.setupSession(
                        activities      = state.activities,
                        routineConfigId = homeViewModel.activeRoutineConfigId ?: "",
                        currentStreak   = state.currentStreak
                    )
                    findNavController().navigate(
                        R.id.action_routineHomeFragment_to_routineStartFragment
                    )
                }

                // FR-1.4: Quick Routine — shows what will run first; nothing
                // starts until the sheet's Start.
                btnQuickRoutine.visibility = View.VISIBLE
                btnQuickRoutine.setOnClickListener { showQuickSheet(state) }
            }

            is RoutineHomeViewModel.RoutineHomeState.Resumable -> {
                // NEW — Flag 26 (task 8's other half). Passive resume path:
                // the Resume Dialog (MainActivity) is the "active" path that
                // pops up automatically; this button is the fallback for a
                // user who dismissed that dialog with "Not Now" and only
                // later navigates to the Routine tab.
                tvSubtitle.text = "${state.activities.size} activities • ${state.totalDurationMinutes} minutes total"
                renderStreak(state.currentStreak, state.streakAtRisk)

                renderCards(state.activities)
                cardsContainer.visibility = View.VISIBLE

                // FR-2.2: the step comes from the same return rule applied to the
                // current time away (stored step under 5 min, else Step 1), so the
                // button never offers a mid-sequence resume it will not honour.
                val resumeStep = routineViewModel.resumeStepForHome()
                    .coerceIn(0, (state.activities.size - 1).coerceAtLeast(0))
                btnResumeRoutine.visibility = View.VISIBLE
                btnResumeRoutine.text = "Resume Routine (Step ${resumeStep + 1} of ${state.activities.size})"
                btnResumeRoutine.setOnClickListener {
                    // Re-applies the rule at tap time: if the screen sat open across
                    // the 5-minute mark, the rule (Step 1) wins over the older label.
                    routineViewModel.resumeStepForHome()
                    routineViewModel.confirmResume()
                    findNavController().navigate(
                        R.id.action_routineHomeFragment_to_routineStartFragment
                    )
                }
            }

            is RoutineHomeViewModel.RoutineHomeState.Completed -> {
                tvSubtitle.text = "All done for tonight"
                renderStreak(state.currentStreak, state.streakAtRisk)
                layoutCompleted.visibility = View.VISIBLE
            }

            is RoutineHomeViewModel.RoutineHomeState.Error -> {
                tvSubtitle.text = state.message
            }

            is RoutineHomeViewModel.RoutineHomeState.Offline -> {
                // Already handled above
            }
        }
    }

    // ─── Navigation ──────────────────────────────────────────────────────────

    private fun setupRetryButton() {
        val noInternetView = view?.findViewById<View>(R.id.noInternetView) ?: return
        val btnRetry = noInternetView.findViewById<android.widget.ImageButton>(R.id.btnRetry)
        val progressRetry = noInternetView.findViewById<android.widget.ProgressBar>(R.id.progressRetry)
        val tvRetry = noInternetView.findViewById<TextView>(R.id.tvRetry)

        btnRetry.setOnClickListener {
            btnRetry.visibility = View.GONE
            progressRetry.visibility = View.VISIBLE
            tvRetry.text = "retrying..."
            homeViewModel.retry()
        }
    }

    /**
     * Navigates into the edit flow. Reuses ActivityLibraryFragment +
     * RoutineSequencingFragment from onboarding, passing editMode = true so
     * those fragments know to preload existing data and re-save on completion
     * instead of inserting a new config.
     * Save happens in RoutineSequencingFragment (Session 5 fix).
     */
    /**
     * No adapter: always ~3 cards, inflated directly with equal weights so
     * they share the container height natively. Long-press opens info.
     */
    private fun renderCards(activities: List<com.noctra.app.data.model.Activity>) {
        cardsContainer.removeAllViews()
        val inflater = LayoutInflater.from(requireContext())
        activities.forEachIndexed { index, activity ->
            val card = inflater.inflate(R.layout.item_activity_card_home, cardsContainer, false)
            card.findViewById<TextView>(R.id.tv_step_number).text = "${index + 1}"
            card.findViewById<TextView>(R.id.tv_activity_label).text = activity.label
            card.findViewById<TextView>(R.id.tv_activity_duration).text =
                // FR-1.2: the step's picked duration, else the library default.
                "${com.noctra.app.domain.routine.ActivityDurationOptions.displayMinutes(activity.durationSeconds)} min"
            val desc = card.findViewById<TextView>(R.id.tv_activity_description)
            if (activity.description.isNotBlank()) {
                desc.text = activity.description
                desc.visibility = View.VISIBLE
            } else {
                desc.visibility = View.GONE
            }
            com.noctra.app.utils.ActivityIllustrations.load(
                card.findViewById(R.id.iv_activity_icon), activity.label
            )
            card.setOnLongClickListener {
                ActivityInfoDialogFragment.show(childFragmentManager, activity, index + 1)
                true
            }
            card.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ).apply {
                // XML margins are dropped when params are replaced: re-apply
                // in px so the gutters actually exist.
                val d = resources.displayMetrics.density
                setMargins((4 * d).toInt(), (10 * d).toInt(), (4 * d).toInt(), (10 * d).toInt())
            }
            cardsContainer.addView(card)
        }
    }

    // ─── Quick Routine (FR-1.4) ──────────────────────────────────────────────

    private var quickSheet: BottomSheetDialog? = null

    /**
     * The Quick Routine confirmation sheet: every saved activity, in order, at its
     * shortest option, and the total. The rows and the total come from
     * QuickRoutine.stepsFor — the same function setupSession runs — so what is
     * shown is exactly what runs. Start sets up the Quick session and goes to the
     * normal start screen, the same as Begin. Cancel (or swiping the sheet away)
     * starts nothing. The app is portrait-only, so a plain dialog owned by this
     * fragment is enough.
     */
    private fun showQuickSheet(state: RoutineHomeViewModel.RoutineHomeState.InWindow) {
        if (quickSheet?.isShowing == true) return
        val steps = QuickRoutine.stepsFor(state.activities, quick = true)

        val sheetView = layoutInflater.inflate(R.layout.bottom_sheet_quick_routine, null)
        sheetView.findViewById<TextView>(R.id.tv_quick_subtitle).text =
            "${steps.size} ${if (steps.size == 1) "activity" else "activities"} ready to start"
        val rows = sheetView.findViewById<LinearLayout>(R.id.ll_quick_rows)
        steps.forEachIndexed { index, activity ->
            val row = layoutInflater.inflate(R.layout.item_quick_routine_row, rows, false)
            row.findViewById<TextView>(R.id.tv_quick_row_number).text = "${index + 1}"
            row.findViewById<TextView>(R.id.tv_quick_row_label).text = activity.label
            row.findViewById<TextView>(R.id.tv_quick_row_minutes).text =
                "${ActivityDurationOptions.displayMinutes(activity.durationSeconds)} min"
            rows.addView(row)
        }
        // Activity time only, rounded up — the same rule as every routine total.
        sheetView.findViewById<TextView>(R.id.tv_quick_total).text =
            "${QuickRoutine.totalMinutes(steps)} min"

        val dialog = BottomSheetDialog(requireContext())
        dialog.setContentView(sheetView)
        sheetView.findViewById<Button>(R.id.btn_quick_cancel).setOnClickListener {
            dialog.dismiss()
        }
        sheetView.findViewById<Button>(R.id.btn_quick_start).setOnClickListener {
            dialog.dismiss()
            routineViewModel.setupSession(
                activities      = state.activities, // the saved steps; setupSession shortens them
                routineConfigId = homeViewModel.activeRoutineConfigId ?: "",
                currentStreak   = state.currentStreak,
                quickMode       = true
            )
            findNavController().navigate(
                R.id.action_routineHomeFragment_to_routineStartFragment
            )
        }
        dialog.setOnDismissListener { if (quickSheet === dialog) quickSheet = null }
        quickSheet = dialog
        dialog.show()
    }

    override fun onDestroyView() {
        quickSheet?.dismiss()
        quickSheet = null
        streakRulesSheet?.dismiss()
        streakRulesSheet = null
        super.onDestroyView()
    }

    private fun navigateToEditRoutine() {
        val args = Bundle().apply { putBoolean("editMode", true) }
        findNavController().navigate(
            R.id.action_routineHomeFragment_to_editRoutine,
            args
        )
    }
}