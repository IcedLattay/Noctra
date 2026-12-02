package com.noctra.app.ui.routine.execution.activities

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.noctra.app.R
import com.noctra.app.databinding.FragmentBreathingActivityBinding
import com.noctra.app.ui.routine.RoutineViewModel
import com.noctra.app.ui.routine.execution.CountdownPause
import com.noctra.app.ui.routine.execution.navigateToRoutineHome
import com.noctra.app.ui.routine.execution.shouldLeaveRoutineScreens
import kotlinx.coroutines.launch

/**
 * BreathingActivityFragment
 *
 * Serves Slow-Paced Breathing ONLY.
 *
 * Mindfulness previously routed here too (with a waveform + audio branch),
 * but it has since been re-scoped to a nature-scenery ambient screen and
 * now routes to AudioscapeActivityFragment instead. All the audio/waveform
 * branching has been removed from this file as a result — this fragment is
 * back to a single purpose: the guided 4-7-8 breathing circle with
 * Inhale/Hold/Exhale phase labels.
 */
class BreathingActivityFragment : Fragment() {

    private var _binding: FragmentBreathingActivityBinding? = null
    private val binding get() = _binding!!

    private val routineViewModel: RoutineViewModel by activityViewModels()

    // Pre-countdown is a local 15s warm-up. VM doesn't know about it.
    private var preCountdownTimer: CountDownTimer? = null
    // FR-2.3: leaving Noctra pauses the pre-countdown; a screen lock does not.
    private val preCountdownPause = CountdownPause()

    private var breathingAnimatorSet: AnimatorSet? = null
    private var isBreathingRunning = false

    // Session 5 (R11): true once the real breathing timer starts, so the
    // "timer = 0 -> freeze" check ignores the VM's leftover 0 value.
    private var breathingTimerStarted = false

    // 4-7-8 breath, shared with the duration options (BreathingContent).
    private val INHALE_MS = BreathingContent.INHALE_MS
    private val HOLD_MS = BreathingContent.HOLD_MS
    private val EXHALE_MS = BreathingContent.EXHALE_MS
    private val CIRCLE_MIN_SCALE = 0.6f
    private val CIRCLE_MAX_SCALE = 1.0f

    companion object {
        private const val PRE_COUNTDOWN_SECONDS = 15L
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBreathingActivityBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupStaticUI()
        showPreCountdownPanel()
        setupListeners()
        observeVm()
        startPreCountdown()
    }

    /**
     * Title/instruction pulled from the DB rather than the hardcoded XML
     * text, so the screen always reflects the real activity record.
     */
    private fun setupStaticUI() {
        val activity = routineViewModel.currentActivity ?: return
        binding.tvPreTitle.text = activity.label
        binding.tvPreInstruction.text = activity.instruction
        binding.tvActiveTitle.text = activity.label
    }

    private fun setupListeners() {
        binding.btnCompleteRoutine.setOnClickListener {
            routineViewModel.onCompleteRoutineTapped()
        }
    }

    private fun observeVm() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    routineViewModel.activitySecondsRemaining.collect { secs ->
                        updateMainTimerDisplay(secs.toLong())
                        updateMainTimerColor(secs.toLong())

                        // Session 5 (R11): time's up — freeze the circle and the
                        // Inhale/Hold/Exhale label exactly where they are.
                        if (secs == 0 && breathingTimerStarted) stopBreathingAnimation()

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

    /** FR-2.2: session expired or suspended — stop the animation and go to the routine home. */
    private fun leaveToRoutineHome() {
        preCountdownTimer?.cancel()
        stopBreathingAnimation()
        navigateToRoutineHome()
    }

    private fun handleNavigationEvent(event: RoutineViewModel.NavigationEvent) {
        when (event) {
            is RoutineViewModel.NavigationEvent.GoToTransition -> {
                stopBreathingAnimation()
                findNavController().navigate(R.id.timesUpTransitionFragment)
            }
            is RoutineViewModel.NavigationEvent.GoToCompletion -> {
                stopBreathingAnimation()
                findNavController().navigate(R.id.routineCompletionOverlayFragment)
            }
            is RoutineViewModel.NavigationEvent.GoToHome -> leaveToRoutineHome()
            else -> { /* not for us */ }
        }
    }

    // ─── Panels ───────────────────────────────────────────────────────────────

    private fun showPreCountdownPanel() {
        binding.preCountdownPanel.visibility = View.VISIBLE
        binding.breathingPanel.visibility = View.GONE
        updatePreTimer(PRE_COUNTDOWN_SECONDS)
    }

    private fun showBreathingPanel() {
        binding.preCountdownPanel.visibility = View.GONE
        binding.breathingPanel.visibility = View.VISIBLE
        startBreathingLoop()
        breathingTimerStarted = true
        // FR-1.2: the picked option (cycles × 19 s), else the library default.
        val durationSeconds = routineViewModel.currentActivity?.durationSeconds ?: 0
        routineViewModel.startCurrentActivityTimer(durationSeconds)
    }

    // ─── Pre-countdown ────────────────────────────────────────────────────────

    private fun startPreCountdown(totalDurationMillis: Long = (PRE_COUNTDOWN_SECONDS * 1000L) + 500L) {
        preCountdownPause.onStarted(totalDurationMillis)
        preCountdownTimer = object : CountDownTimer(totalDurationMillis, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                preCountdownPause.onTick(millisUntilFinished)
                val secs = millisUntilFinished / 1000L
                val display = if (secs > PRE_COUNTDOWN_SECONDS) PRE_COUNTDOWN_SECONDS else secs
                updatePreTimer(display)
                val colorRes = if (display <= 5) R.color.timer_red else R.color.timer_green
                binding.tvPreTimer.setTextColor(ContextCompat.getColor(requireContext(), colorRes))
            }
            override fun onFinish() {
                preCountdownPause.onFinished()
                preCountdownTimer = null
                updatePreTimer(0)
                showBreathingPanel()
            }
        }.start()
    }

    private fun updatePreTimer(seconds: Long) {
        val mins = seconds / 60
        val secs = seconds % 60
        binding.tvPreTimer.text = String.format("%02d : %02d", mins, secs)
    }

    // ─── Main Timer Display (driven by VM) ────────────────────────────────────

    private fun updateMainTimerDisplay(seconds: Long) {
        if (_binding == null) return
        val mins = seconds / 60
        val secs = seconds % 60
        binding.tvMainTimer.text = String.format("%02d : %02d", mins, secs)
    }

    private fun updateMainTimerColor(seconds: Long) {
        if (_binding == null) return
        // Wireframe only shows default color and red near the end — no green phase.
        val colorRes = if (seconds <= 5) R.color.timer_red else R.color.timer_default
        binding.tvMainTimer.setTextColor(ContextCompat.getColor(requireContext(), colorRes))
    }

    // ─── Breathing Animation (4-7-8) ──────────────────────────────────────────

    private fun startBreathingLoop() {
        if (isBreathingRunning) return
        isBreathingRunning = true
        runNextBreathPhase(BreathPhase.INHALE)
    }

    private enum class BreathPhase { INHALE, HOLD, EXHALE }

    private fun runNextBreathPhase(phase: BreathPhase) {
        if (!isBreathingRunning || _binding == null) return
        when (phase) {
            BreathPhase.INHALE -> {
                setPhaseLabel("Inhale", "#4CAF50")
                animateCircle(CIRCLE_MIN_SCALE, CIRCLE_MAX_SCALE, INHALE_MS) {
                    runNextBreathPhase(BreathPhase.HOLD)
                }
            }
            BreathPhase.HOLD -> {
                setPhaseLabel("Hold", "#7C4DFF")
                binding.root.postDelayed({
                    if (isBreathingRunning) runNextBreathPhase(BreathPhase.EXHALE)
                }, HOLD_MS)
            }
            BreathPhase.EXHALE -> {
                setPhaseLabel("Exhale", "#5C6BC0")
                animateCircle(CIRCLE_MAX_SCALE, CIRCLE_MIN_SCALE, EXHALE_MS) {
                    runNextBreathPhase(BreathPhase.INHALE)
                }
            }
        }
    }

    private fun animateCircle(fromScale: Float, toScale: Float, duration: Long, onEnd: () -> Unit) {
        val circle = binding.breathingCircle
        val scaleX = ObjectAnimator.ofFloat(circle, "scaleX", fromScale, toScale)
        val scaleY = ObjectAnimator.ofFloat(circle, "scaleY", fromScale, toScale)
        breathingAnimatorSet = AnimatorSet().apply {
            playTogether(scaleX, scaleY)
            this.duration = duration
            interpolator = AccelerateDecelerateInterpolator()
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    if (isBreathingRunning) onEnd()
                }
            })
            start()
        }
    }

    private fun setPhaseLabel(text: String, hexColor: String) {
        if (_binding == null) return
        binding.tvBreathPhase.text = text
        binding.tvBreathPhase.setTextColor(android.graphics.Color.parseColor(hexColor))
    }

    /**
     * Stops the breathing loop. cancel() leaves the circle at its current
     * size (no snap back), and the phase label keeps its last text, so the
     * screen looks "frozen". The pending Hold-phase postDelayed is ignored
     * because isBreathingRunning is now false.
     */
    private fun stopBreathingAnimation() {
        isBreathingRunning = false
        breathingAnimatorSet?.cancel()
        breathingAnimatorSet = null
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
        stopBreathingAnimation()
        _binding = null
    }
}