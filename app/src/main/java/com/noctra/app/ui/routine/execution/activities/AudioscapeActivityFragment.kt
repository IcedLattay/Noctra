package com.noctra.app.ui.routine.execution.activities

import android.media.MediaPlayer
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.noctra.app.R
import com.noctra.app.databinding.FragmentAudioscapeActivityBinding
import com.noctra.app.ui.routine.RoutineViewModel
import com.noctra.app.ui.routine.execution.CountdownPause
import com.noctra.app.ui.routine.execution.navigateToRoutineHome
import com.noctra.app.ui.routine.execution.shouldLeaveRoutineScreens
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * AudioscapeActivityFragment
 *
 * Serves six activities across three visual variants, all sharing the same
 * 15s prep countdown -> main timer -> transition skeleton:
 *
 *   1. WAVEFORM variant — White/Pink Noise, Low-Stimulus Audio Listening.
 *      Audio plays on entry, animated waveform under the instruction card.
 *
 *   2. NATURE variant — Mindfulness only. A slideshow of nature scenery
 *      images crossfades every 10 seconds while ambient audio plays.
 *      NO waveform.
 *
 *   3. PLAIN variant — Reading, Bedtime To-Do List Writing, Warm Shower.
 *      Shleepy illustration, no waveform.
 */
class AudioscapeActivityFragment : Fragment() {

    private var _binding: FragmentAudioscapeActivityBinding? = null
    private val binding get() = _binding!!

    private val routineViewModel: RoutineViewModel by activityViewModels()

    private var mediaPlayer: MediaPlayer? = null
    private var preCountdownTimer: CountDownTimer? = null
    // FR-2.3: leaving Noctra pauses the pre-countdown; a screen lock does not.
    private val preCountdownPause = CountdownPause()

    /** Preloaded downscaled scenery bitmaps; empty for non-Mindfulness. */
    private var natureSceneryBitmaps: List<android.graphics.Bitmap> = emptyList()
    private var slideshowJob: Job? = null

    companion object {
        private const val PRE_COUNTDOWN_SECONDS = 15L

        private const val LABEL_MINDFULNESS = "Mindfulness"
        private const val LABEL_WHITE_PINK_NOISE = "White/Pink Noise"

        // Must match the `label` column in Supabase exactly once this row is
        // seeded — it does NOT exist in the DB yet.
        private const val LABEL_LOW_STIMULUS = "Low-Stimulus Audio Listening"

        // Audio filename per activity label. Each must exist in res/raw/.
        private val AUDIO_RES_BY_LABEL = mapOf(
            LABEL_WHITE_PINK_NOISE to "whitenoiseaudio",
            LABEL_LOW_STIMULUS to "meditationaudio",
            LABEL_MINDFULNESS to "natureaudio",
            "Warm Shower" to "warm_shower"
            // Reading, Bedtime To-Do List Writing intentionally absent — no audio.
        )

        // Only these two get the animated waveform. Mindfulness deliberately
        // excluded — it gets the nature slideshow instead.
        private val WAVEFORM_LABELS = setOf(LABEL_WHITE_PINK_NOISE, LABEL_LOW_STIMULUS)

        // Nature slideshow: expects bg_nature_scenery_1 .. bg_nature_scenery_8
        // in res/drawable/ (NOT res/raw — raw is for audio only).
        // Any that are missing are silently skipped, so a partial set still works.
        private const val NATURE_SCENERY_PREFIX = "bg_nature_scenery_"
        private const val NATURE_SCENERY_COUNT = 8
        private const val SLIDESHOW_INTERVAL_MS = 10_000L
        private const val SLIDESHOW_FADE_MS = 600L
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAudioscapeActivityBinding.inflate(inflater, container, false)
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

    private fun setupStaticUI() {
        val activity = routineViewModel.currentActivity ?: return
        val label = activity.label

        binding.tvPreTitle.text = label
        binding.tvPreInstruction.text = activity.instruction
        binding.tvAudioLabel.text = label
        binding.tvActiveInstruction.text = activity.instruction

        val isMindfulness = label == LABEL_MINDFULNESS
        val showWaveform = WAVEFORM_LABELS.contains(label)

        if (isMindfulness) {
            natureSceneryBitmaps = loadSceneryBitmaps()
            if (natureSceneryBitmaps.isNotEmpty()) {
                binding.imgNatureScenery.setImageBitmap(natureSceneryBitmaps.first())
                binding.imgNatureScenery.visibility = View.VISIBLE
                binding.imgShleepyBodyActive.visibility = View.GONE
            } else {
                // No scenery assets present — fall back to Shleepy rather than
                // showing an empty box.
                binding.imgNatureScenery.visibility = View.GONE
                binding.imgShleepyBodyActive.visibility = View.VISIBLE
            }
        } else {
            binding.imgNatureScenery.visibility = View.GONE
            binding.imgShleepyBodyActive.visibility = View.VISIBLE
        }

        binding.waveformView.visibility = if (showWaveform) View.VISIBLE else View.GONE
    }

    /**
     * Decodes bg_nature_scenery_1..8 once, downscaled to the display size.
     * Full-res files (2.5–6MB) decoded on every switch blew the heap after
     * a few pictures (blank frame, then OOM) — this keeps one small set.
     */
    private fun loadSceneryBitmaps(maxSidePx: Int = 1024): List<android.graphics.Bitmap> {
        val pkg = requireContext().packageName
        return (1..NATURE_SCENERY_COUNT).mapNotNull { i ->
            val id = resources.getIdentifier("$NATURE_SCENERY_PREFIX$i", "drawable", pkg)
            if (id == 0) return@mapNotNull null
            decodeSampled(id, maxSidePx)
        }
    }

    private fun decodeSampled(resId: Int, maxSidePx: Int): android.graphics.Bitmap? {
        return try {
            val bounds = android.graphics.BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            android.graphics.BitmapFactory.decodeResource(resources, resId, bounds)
            var sample = 1
            while (bounds.outWidth / sample > maxSidePx || bounds.outHeight / sample > maxSidePx) {
                sample *= 2
            }
            val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
            android.graphics.BitmapFactory.decodeResource(resources, resId, opts)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Crossfades to the next scenery bitmap every SLIDESHOW_INTERVAL_MS.
     * No-op unless there are at least 2 images to cycle between.
     */
    private fun startNatureSlideshow() {
        if (natureSceneryBitmaps.size < 2) return
        slideshowJob?.cancel()
        slideshowJob = viewLifecycleOwner.lifecycleScope.launch {
            var index = 0
            while (true) {
                delay(SLIDESHOW_INTERVAL_MS)
                if (_binding == null) return@launch
                index = (index + 1) % natureSceneryBitmaps.size
                crossfadeSceneryTo(natureSceneryBitmaps[index])
            }
        }
    }

    private fun crossfadeSceneryTo(bitmap: android.graphics.Bitmap) {
        val image = _binding?.imgNatureScenery ?: return
        image.animate()
            .alpha(0f)
            .setDuration(SLIDESHOW_FADE_MS / 2)
            .withEndAction {
                if (_binding == null) return@withEndAction
                image.setImageBitmap(bitmap)
                image.animate()
                    .alpha(1f)
                    .setDuration(SLIDESHOW_FADE_MS / 2)
                    .start()
            }
            .start()
    }

    private fun stopNatureSlideshow() {
        slideshowJob?.cancel()
        slideshowJob = null
    }

    private fun setupListeners() {
        binding.btnCompleteRoutine.setOnClickListener {
            routineViewModel.onCompleteRoutineTapped()
        }
    }

    private fun showPreCountdownPanel() {
        binding.preCountdownPanel.visibility = View.VISIBLE
        binding.audioPanel.visibility = View.GONE
        updatePreTimer(PRE_COUNTDOWN_SECONDS)
    }

    private fun showAudioPanel() {
        binding.preCountdownPanel.visibility = View.GONE
        binding.audioPanel.visibility = View.VISIBLE
        startAudio()
        if (binding.waveformView.visibility == View.VISIBLE) {
            binding.waveformView.start()
        }
        if (binding.imgNatureScenery.visibility == View.VISIBLE) {
            startNatureSlideshow()
        }
        // FR-1.2: the picked option ("Full track" = the file's own length),
        // else the library default.
        val durationSeconds = routineViewModel.currentActivity?.durationSeconds ?: 0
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
                showAudioPanel()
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
                        updateMainTimerDisplay(secs.toLong())
                        updateMainTimerColor(secs.toLong())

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
        // Leader Decision 3: Warm Shower's timer can end while the user is still
        // outside Noctra; isAway then turns true and its audio must stop. Collected
        // for the view's whole life (not only while STARTED) so it works in the background.
        viewLifecycleOwner.lifecycleScope.launch {
            routineViewModel.isAway.collect { away ->
                if (away) mediaPlayer?.let { if (it.isPlaying) it.pause() }
            }
        }
    }

    private fun handleNavigationEvent(event: RoutineViewModel.NavigationEvent) {
        when (event) {
            is RoutineViewModel.NavigationEvent.GoToTransition -> {
                stopAudio()
                stopNatureSlideshow()
                findNavController().navigate(R.id.timesUpTransitionFragment)
            }
            is RoutineViewModel.NavigationEvent.GoToCompletion -> {
                stopAudio()
                stopNatureSlideshow()
                findNavController().navigate(R.id.routineCompletionOverlayFragment)
            }
            is RoutineViewModel.NavigationEvent.GoToHome -> leaveToRoutineHome()
            else -> {}
        }
    }

    /** FR-2.2: session expired or suspended — stop media and go to the routine home. */
    private fun leaveToRoutineHome() {
        preCountdownTimer?.cancel()
        stopAudio()
        stopNatureSlideshow()
        navigateToRoutineHome()
    }

    private fun startAudio() {
        val label = routineViewModel.currentActivity?.label ?: return
        val name = AUDIO_RES_BY_LABEL[label] ?: return
        val resId = resources.getIdentifier(name, "raw", requireContext().packageName)
        if (resId == 0) return
        try {
            mediaPlayer = MediaPlayer.create(requireContext(), resId)?.apply {
                isLooping = true
                setVolume(0.85f, 0.85f)
                start()
            }
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun stopAudio() {
        try { mediaPlayer?.run { if (isPlaying) stop(); release() } } catch (e: Exception) {}
        mediaPlayer = null
        _binding?.waveformView?.stop()
    }

    private fun updateMainTimerDisplay(seconds: Long) {
        if (_binding == null) return
        val mins = seconds / 60
        val secs = seconds % 60
        binding.tvMainTimer.text = String.format("%02d : %02d", mins, secs)
    }

    private fun updateMainTimerColor(seconds: Long) {
        if (_binding == null) return
        val colorRes = if (seconds <= 5) R.color.timer_red else R.color.timer_default
        binding.tvMainTimer.setTextColor(ContextCompat.getColor(requireContext(), colorRes))
    }

    override fun onPause() {
        super.onPause()
        // Leader Decision 2: audio is NOT paused here — onPause also fires on a screen
        // lock, and a lock keeps the activity (and its audio) running. Visuals only.
        _binding?.waveformView?.stop()
        stopNatureSlideshow()
    }

    override fun onStop() {
        super.onStop()
        // Leader Decision 2: leaving Noctra (Home / another app) pauses activity audio,
        // like the activity timer. MainActivity sets isAway before fragments stop.
        // onResume restarts it on return.
        if (routineViewModel.isAway.value) {
            mediaPlayer?.let { if (it.isPlaying) it.pause() }
        }
        // FR-2.3: the pre-countdown is paused the same way, so it cannot finish
        // while the user is away and start the audio and activity timer behind them.
        if (preCountdownPause.shouldPauseOnStop(routineViewModel.isAway.value)) {
            preCountdownTimer?.cancel()
            preCountdownTimer = null
        }
    }

    override fun onResume() {
        super.onResume()
        preCountdownPause.takeResume(routineViewModel.isSessionLive)?.let { startPreCountdown(it) }
        // Don't restart audio for a session that expired while the user was away.
        val sessionLive = routineViewModel.previewMode ||
            routineViewModel.sessionState.value == RoutineViewModel.SessionState.InProgress
        if (binding.audioPanel.visibility == View.VISIBLE) {
            if (sessionLive) mediaPlayer?.let { if (!it.isPlaying) it.start() }
            if (binding.waveformView.visibility == View.VISIBLE) {
                binding.waveformView.start()
            }
            if (binding.imgNatureScenery.visibility == View.VISIBLE) {
                startNatureSlideshow()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        preCountdownTimer?.cancel()
        preCountdownTimer = null
        stopAudio()
        stopNatureSlideshow()
        natureSceneryBitmaps.forEach { if (!it.isRecycled) it.recycle() }
        natureSceneryBitmaps = emptyList()
        _binding = null
    }
}