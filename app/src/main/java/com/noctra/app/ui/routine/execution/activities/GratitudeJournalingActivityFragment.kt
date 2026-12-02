package com.noctra.app.ui.routine.execution.activities

import android.content.Context
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.noctra.app.R
import com.noctra.app.databinding.FragmentGratitudeJournalingActivityBinding
import com.noctra.app.ui.routine.RoutineViewModel
import com.noctra.app.ui.routine.execution.CountdownPause
import com.noctra.app.ui.routine.execution.navigateToRoutineHome
import com.noctra.app.ui.routine.execution.shouldLeaveRoutineScreens
import kotlinx.coroutines.launch

/**
 * GratitudeJournalingActivityFragment
 *
 * Serves: Gratitude Journaling only.
 *
 * FIXED: previously called routineViewModel.startCurrentActivityTimer() with
 * no argument, silently defaulting to the VM's 15s demo value permanently —
 * not a test-mode choice, just never wired to the real DB duration (5min)
 * at all. Now passes the real duration (or the temporary 15s test override),
 * same pattern as AudioscapeActivityFragment and GenericTimerActivityFragment.
 *
 * FIXED: previous PRE_COUNTDOWN_SECONDS was 10L, not the standard 15L every
 * other activity uses — inconsistent with the wireframe. Corrected to 15L.
 *
 * Session 5: keyboard-inset handling (R3), and typing is locked once the
 * journal timer reaches 0 (R7).
 *
 * Session 5 (R16): the time's-up lock used `isEnabled = false`, and a
 * disabled EditText ignores ALL touches — so the journal stopped scrolling
 * once the timer hit 0. It now becomes read-only instead (no typing, no
 * keyboard, no cursor) but stays enabled, so it can still be scrolled.
 */
class GratitudeJournalingActivityFragment : Fragment() {

    private var _binding: FragmentGratitudeJournalingActivityBinding? = null
    private val binding get() = _binding!!

    private val routineViewModel: RoutineViewModel by activityViewModels()

    private var preCountdownTimer: CountDownTimer? = null
    // FR-2.3: leaving Noctra pauses the pre-countdown; a screen lock does not.
    private val preCountdownPause = CountdownPause()

    // Session 5 (R7): true once the real journal timer starts, so the
    // "timer = 0" lock doesn't fire on the VM's leftover 0 value.
    private var journalTimerStarted = false

    companion object {
        private const val PRE_COUNTDOWN_SECONDS = 15L
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGratitudeJournalingActivityBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        showPreCountdownPanel()
        setupListeners()
        observeVm()
        startPreCountdown()

        // The panel scrolls, so it steals vertical swipes from the textbox.
        // While touching the textbox, it keeps scroll rights for itself.
        binding.etJournalEntry.setOnTouchListener { v, event ->
            if (v.canScrollVertically(1) || v.canScrollVertically(-1)) {
                v.parent.requestDisallowInterceptTouchEvent(true)
            }
            false
        }
    }

    private fun setupListeners() {
        binding.btnCompleteRoutine.setOnClickListener {
            routineViewModel.onCompleteRoutineTapped()
        }
    }

    // No manual inset padding: pan + the scroll container is the whole
    // strategy (login pattern). Extra padding would lift content over
    // nothing and fight the pan.

    private fun showPreCountdownPanel() {
        binding.preCountdownPanel.visibility = View.VISIBLE
        binding.journalPanel.visibility = View.GONE
        updatePreTimer(PRE_COUNTDOWN_SECONDS)
    }

    private fun showJournalPanel() {
        binding.preCountdownPanel.visibility = View.GONE
        binding.journalPanel.visibility = View.VISIBLE
        // Auto-focus the EditText so keyboard comes up
        binding.etJournalEntry.requestFocus()
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(binding.etJournalEntry, InputMethodManager.SHOW_IMPLICIT)
        // FR-1.2: the picked option, else the library default.
        val durationSeconds = routineViewModel.currentActivity?.durationSeconds ?: 0
        journalTimerStarted = true
        routineViewModel.startCurrentActivityTimer(durationSeconds)
    }

    private fun startPreCountdown(totalMs: Long = (PRE_COUNTDOWN_SECONDS * 1000L) + 500L) {
        preCountdownPause.onStarted(totalMs)
        preCountdownTimer = object : CountDownTimer(totalMs, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                preCountdownPause.onTick(millisUntilFinished)
                val secs = (millisUntilFinished / 1000L).coerceAtMost(PRE_COUNTDOWN_SECONDS)
                updatePreTimer(secs)
                val colorRes = if (secs <= 5) R.color.timer_red else R.color.timer_green
                binding.tvPreTimer.setTextColor(ContextCompat.getColor(requireContext(), colorRes))
            }
            override fun onFinish() {
                preCountdownPause.onFinished()
                preCountdownTimer = null
                updatePreTimer(0)
                showJournalPanel()
            }
        }.start()
    }

    private fun updatePreTimer(seconds: Long) {
        val mins = seconds / 60
        val secs = seconds % 60
        binding.tvPreTimer.text = String.format("%02d : %02d", mins, secs)
    }

    private fun observeVm() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    routineViewModel.activitySecondsRemaining.collect { secs ->
                        updateTimerDisplay(secs.toLong())
                        updateTimerColor(secs.toLong())

                        // Session 5 (R7): time's up — no more typing.
                        if (secs == 0 && journalTimerStarted) lockJournalEntry()

                        // Show "Complete Routine" button if timer is 0 AND it's the last step
                        if (secs == 0 && routineViewModel.isLastStep) {
                            binding.btnCompleteRoutine.visibility = View.VISIBLE
                        } else {
                            binding.btnCompleteRoutine.visibility = View.GONE
                        }
                    }
                }
                launch {
                    routineViewModel.navigationEvent.collect { handleNavigationEvent(it) }
                }
                launch {
                    routineViewModel.sessionState.collect { state ->
                        if (routineViewModel.shouldLeaveRoutineScreens(state)) leaveToRoutineHome()
                    }
                }
            }
        }
    }

    /** FR-2.2: session expired or suspended — clear the entry and go to the routine home. */
    private fun leaveToRoutineHome() {
        preCountdownTimer?.cancel()
        clearEntryAndDismissKeyboard()
        navigateToRoutineHome()
    }

    private fun handleNavigationEvent(event: RoutineViewModel.NavigationEvent) {
        when (event) {
            is RoutineViewModel.NavigationEvent.GoToTransition -> {
                clearEntryAndDismissKeyboard()
                findNavController().navigate(R.id.timesUpTransitionFragment)
            }
            is RoutineViewModel.NavigationEvent.GoToCompletion -> {
                clearEntryAndDismissKeyboard()
                findNavController().navigate(R.id.routineCompletionOverlayFragment)
            }
            is RoutineViewModel.NavigationEvent.GoToHome -> leaveToRoutineHome()
            else -> {}
        }
    }

    /**
     * Session 5 (R7/R16): time's up — stop typing and close the keyboard,
     * but keep the text scrollable (do NOT use isEnabled = false).
     */
    private fun lockJournalEntry() {
        if (_binding == null) return
        val et = binding.etJournalEntry
        et.keyListener = null          // no more typing
        et.showSoftInputOnFocus = false // tapping won't reopen the keyboard
        et.isCursorVisible = false
        et.isLongClickable = false      // no paste menu
        et.clearFocus()
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.etJournalEntry.windowToken, 0)
    }

    private fun clearEntryAndDismissKeyboard() {
        binding.etJournalEntry.setText("")
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.etJournalEntry.windowToken, 0)
    }

    private fun updateTimerDisplay(seconds: Long) {
        if (_binding == null) return
        val mins = seconds / 60
        val secs = seconds % 60
        binding.tvTimer.text = String.format("%02d : %02d", mins, secs)
    }

    private fun updateTimerColor(seconds: Long) {
        if (_binding == null) return
        // Wireframe only shows default color and red near the end — no green phase.
        val colorRes = if (seconds <= 5) R.color.timer_red else R.color.timer_default
        binding.tvTimer.setTextColor(ContextCompat.getColor(requireContext(), colorRes))
    }

    override fun onStop() {
        super.onStop()
        // FR-2.3: leaving Noctra pauses the pre-countdown (MainActivity sets isAway
        // before fragments stop), so it cannot start the activity timer while away.
        if (preCountdownPause.shouldPauseOnStop(routineViewModel.isAway.value)) {
            preCountdownTimer?.cancel()
            preCountdownTimer = null
        }
    }

    override fun onResume() {
        super.onResume()
        preCountdownPause.takeResume(routineViewModel.isSessionLive)?.let { startPreCountdown(it) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        preCountdownTimer?.cancel()
        preCountdownTimer = null
        _binding = null
    }
}