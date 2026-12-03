package com.noctra.app.ui.routine

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.noctra.app.data.model.Activity
import com.noctra.app.data.repository.AppLogRepository
import com.noctra.app.data.repository.RewardLedgerRepository
import com.noctra.app.data.repository.RoutineRepository
import com.noctra.app.data.repository.RoutineSessionRepository
import com.noctra.app.data.repository.UserProfileRepository
import com.noctra.app.data.utils.RoutinePersistenceHelper
import com.noctra.app.domain.usecase.RewardCalculationUseCase
import com.noctra.app.utils.UserSession
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class RoutineViewModel(application: Application) : AndroidViewModel(application) {

    private val routineSessionRepository = RoutineSessionRepository()
    private val rewardLedgerRepository    = RewardLedgerRepository()
    private val routineRepository         = RoutineRepository()
    private val userProfileRepository    = UserProfileRepository()

    private val rewardCalculationUseCase = RewardCalculationUseCase(
        rewardRepository = rewardLedgerRepository,
        routineSessionRepository = routineSessionRepository
    )

    private val userId: String? get() = UserSession.getUserId(getApplication())

    // ─── Session Setup ────────────────────────────────────────────────────────

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    private val _isWindowExpired = MutableStateFlow(false)
    val isWindowExpired: StateFlow<Boolean> = _isWindowExpired.asStateFlow()

    var activities: List<Activity> = emptyList(); private set
    var routineConfigId: String = ""; private set
    var currentStreak: Int = 0; private set

    /**
     * Debug preview only: when true, session completion skips every write
     * (ledger, XP, session row) — look freely, finish freely, nothing lands
     * in the DB. Cleared by the next real setupSession().
     */
    var previewMode: Boolean = false

    /**
     * FR-1.4: true when this session was started with Quick Routine. Set only by
     * setupSession; startSession records it on the routine_sessions row and in
     * the resume cache.
     */
    var quickMode: Boolean = false; private set

    /**
     * Seeds the session. [quickMode] true (Quick Routine, FR-1.4) runs every saved
     * activity in the saved order, each switched to its shortest option — the
     * steps come from QuickRoutine.stepsFor, the same function the confirmation
     * sheet uses. There is no time budget. false (Begin, deep links) runs the
     * saved routine unchanged.
     */
    fun setupSession(
        activities: List<Activity>,
        routineConfigId: String,
        currentStreak: Int,
        quickMode: Boolean = false
    ) {
        this.activities = com.noctra.app.domain.routine.QuickRoutine.stepsFor(activities, quickMode)
        this.quickMode = quickMode
        this.routineConfigId = routineConfigId
        this.currentStreak = currentStreak
        previewMode = false
        _isInitialized.value = true
        _sessionState.value = SessionState.Ready
    }

    /**
     * Debug preview only: puts activities in memory WITHOUT marking the
     * session initialized, so later real flows still load fresh instead of
     * reusing preview data.
     */
    fun seedPreview(previewActivities: List<Activity>) {
        this.activities = previewActivities
        this.quickMode = false
        this.routineConfigId = ""
        this.currentStreak = 0
        previewMode = true
        _currentStepIndex.value = 0
    }

    /**
     * Called by RoutineStartFragment. If the VM wasn't initialized by the
     * Home screen (e.g. deep link), it fetches the active routine from DB.
     */
    fun initializeIfNecessary() {
        // A debug preview never counts as initialization — real flows
        // always reload fresh afterwards.
        if (_isInitialized.value && !previewMode) return

        viewModelScope.launch {
            try {
                val userId = userId ?: return@launch
                val activeRoutine = routineRepository.getActiveRoutine(userId)
                val profile = userProfileRepository.getOrCreateProfile(userId)
                val targetBedtimeRaw = profile.targetBedtime ?: "22:00:00"

                if (activeRoutine != null) {
                    val entries = routineRepository.parseActivitySequence(activeRoutine.activitySequence)
                    val activities = routineRepository.hydrateActivitySequence(entries)
                    val streak = rewardLedgerRepository.getRewardLedger(userId)?.currentStreak ?: 0

                    // FR-2.3: a cold-start resume (confirmResume) may have started the session
                    // while this fetch was in flight — never knock a running session back to Ready.
                    if (_sessionState.value == SessionState.InProgress) return@launch

                    // Validate window before completing setup
                    val inWindow = com.noctra.app.utils.RoutineWindowProvider.isTimeInWindow(
                        now = LocalTime.now(),
                        targetBedtime = targetBedtimeRaw,
                        routineDurationMinutes = activeRoutine.totalDurationMinutes
                    )
                    _isWindowExpired.value = !inWindow && !com.noctra.app.utils.DebugSettings.forceRoutineWindow.value

                    setupSession(activities, activeRoutine.id, streak)
                }
            } catch (e: Exception) {
                android.util.Log.e("RoutineViewModel", "Initialization failed", e)
            }
        }
    }

    sealed class SessionState {
        object Ready : SessionState()
        object InProgress : SessionState()
        object Completed : SessionState()
        object Exited : SessionState()

        /**
         * FR-2.2: the live session was left for 5–60 minutes. Nothing runs in memory,
         * the resume cache is kept and the away clock keeps running — the same state a
         * freshly started process is in — while the resume dialog decides what happens.
         */
        object Suspended : SessionState()
    }

    /** Why a session ended without being completed (FR-2.2 routine-home explanation). */
    enum class EndReason { AWAY, SESSION_LIMIT }

    /**
     * FR-2.2 — the single return rule, applied to continuous time away on BOTH
     * process paths (live and cold start). Pure, so it is unit-tested directly.
     */
    object ReturnRule {
        const val FIVE_MINUTES_MS = 5L * 60 * 1000
        const val SIXTY_MINUTES_MS = SessionClock.LIMIT_MS

        enum class Outcome { EXACT_STEP, RESTART_AT_STEP_1, EXPIRED }

        fun classify(awayMs: Long): Outcome = when {
            awayMs >= SIXTY_MINUTES_MS -> Outcome.EXPIRED
            awayMs < FIVE_MINUTES_MS -> Outcome.EXACT_STEP
            else -> Outcome.RESTART_AT_STEP_1
        }

        /** Step a resume will start at: the stored step under 5 minutes, else activity 1. */
        fun resumeStepIndex(outcome: Outcome, storedStepIndex: Int): Int =
            if (outcome == Outcome.EXACT_STEP) storedStepIndex else 0

        enum class LegacyAction { NOT_LEGACY, EXPIRE, SEED_AWAY_FROM_LAST_ACTIVITY }

        /**
         * Leader Decision 4 — safety fallback for a cache written by the old v1.2.8 app,
         * which has none of the FR-2.1/2.3 timing values (clock.start() always writes the
         * anchor and step-start, so both being 0 means the cache predates them).
         * Last-activity gap over 60 minutes → expired. Otherwise away-since is seeded from
         * last-activity so the normal rule above applies.
         */
        fun legacyAction(
            inSessionAnchor: Long,
            stepStart: Long,
            lastActivity: Long,
            now: Long
        ): LegacyAction = when {
            inSessionAnchor != 0L || stepStart != 0L -> LegacyAction.NOT_LEGACY
            now - lastActivity > SIXTY_MINUTES_MS -> LegacyAction.EXPIRE
            else -> LegacyAction.SEED_AWAY_FROM_LAST_ACTIVITY
        }
    }

    companion object {
        /**
         * Leader Decision 3 — Warm Shower is exempt from "away" while its timer runs.
         * activity_library.activity_id of "Warm Shower" (production id, preserved by
         * supabase_migrations.sql MIGRATION 10). Matched by id, never by display label.
         */
        const val WARM_SHOWER_ACTIVITY_ID = "7f0d16ce-b715-46b0-b4e0-0eee001287f6"
    }

    private val _sessionState = MutableStateFlow<SessionState>(SessionState.Ready)
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    // ─── Step Tracking ────────────────────────────────────────────────────────

    private val _currentStepIndex = MutableStateFlow(0)
    val currentStepIndex: StateFlow<Int> = _currentStepIndex.asStateFlow()

    val currentActivity: Activity? get() = activities.getOrNull(_currentStepIndex.value)
    val isLastStep: Boolean get() = _currentStepIndex.value == activities.size - 1

    // ─── Timers ───────────────────────────────────────────────────────────────

    private val SESSION_DURATION_SECONDS = 60 * 60
    private val _sessionSecondsRemaining = MutableStateFlow(SESSION_DURATION_SECONDS)
    val sessionSecondsRemaining: StateFlow<Int> = _sessionSecondsRemaining.asStateFlow()
    private var sessionTimerJob: Job? = null

    // Fallback only. Callers that know their own real duration (e.g. the
    // Stepper shape, which sums its own sub-step durations) should pass it
    // explicitly to startCurrentActivityTimer(). Callers that don't pass
    // anything still get this 15s demo value, unchanged from before.
    private val DEMO_ACTIVITY_DURATION_SECONDS = 15

    private val _activitySecondsRemaining = MutableStateFlow(0)
    val activitySecondsRemaining: StateFlow<Int> = _activitySecondsRemaining.asStateFlow()
    private var activityTimerJob: Job? = null

    // FR-2.3: both timers are DERIVED from persisted instants via SessionClock; the
    // tickers below only refresh the displayed values once a second.
    private val clock = SessionClock()

    /** Duration of the current activity's main timer; 0 = not started for this step. */
    private var activityDurationSeconds = 0

    /** Activity time already used before a cold start, applied at the next timer start. */
    private var pendingCarriedActivityMs = 0L

    /** True while the user has left Noctra (Home / another app). Not set by a screen lock. */
    private val _isAway = MutableStateFlow(false)
    val isAway: StateFlow<Boolean> = _isAway.asStateFlow()

    /**
     * Warm Shower exception (FR-2.2): the user left Noctra while the Warm Shower timer was running,
     * so they are not away yet. When that timer ends they become away (normal rules).
     * Process death is covered by the persisted future away-since (SessionClock).
     */
    private var leftDuringWarmShower = false

    // ─── FR-2.2: why the last session ended (routine-home banner) ─────────────

    private val _endedNotice = MutableStateFlow<EndReason?>(null)
    val endedNotice: StateFlow<EndReason?> = _endedNotice.asStateFlow()

    /** Banner ✕, or a new session starting. */
    fun clearEndedNotice() {
        _endedNotice.value = null
    }

    /** FR-2.3: a main-timer start requested while away; onAppReturned starts it. */
    private val deferredTimerStart = DeferredTimerStart()

    /** True while a session is running (or a debug preview is on screen). */
    val isSessionLive: Boolean
        get() = previewMode || _sessionState.value == SessionState.InProgress

    // ─── Navigation Events ────────────────────────────────────────────────────

    private val _navigationEvent = MutableSharedFlow<NavigationEvent>(extraBufferCapacity = 1)
    val navigationEvent: SharedFlow<NavigationEvent> = _navigationEvent.asSharedFlow()

    sealed class NavigationEvent {
        data class GoToActivity(val index: Int) : NavigationEvent()
        data class GoToTransition(val nextIndex: Int) : NavigationEvent()
        object GoToCompletion : NavigationEvent()
        object GoToHome : NavigationEvent()
    }

    // ─── Reward Result ────────────────────────────────────────────────────────

    private val _rewardResult = MutableStateFlow<RewardCalculationUseCase.RewardResult?>(null)
    val rewardResult: StateFlow<RewardCalculationUseCase.RewardResult?> = _rewardResult.asStateFlow()

    /**
     * Debug preview only: puts a sample reward on screen with no session,
     * no ledger, no writes of any kind.
     */
    fun previewReward() {
        previewMode = true
        _rewardResult.value = RewardCalculationUseCase.RewardResult(
            tokensEarned = 100,
            xpEarned = 0,
            multiplierApplied = 1.0,
            streakTier = "Rested",
            newStreak = 6
        )
    }

    // ─── Session Tracking ─────────────────────────────────────────────────────

    private var activeSessionId: String? = null
    private var sessionStartTimestamp: String = ""

    // ─── Public Lifecycle ─────────────────────────────────────────────────────

    // Clears per-user session state so the next login never flashes the
    // previous account's routine while fresh data loads
    fun onLogout() {
        sessionTimerJob?.cancel()
        activityTimerJob?.cancel()
        sessionTimerJob = null
        activityTimerJob = null
        _isInitialized.value = false
        _isWindowExpired.value = false
        activities = emptyList()
        quickMode = false
        routineConfigId = ""
        currentStreak = 0
        _sessionState.value = SessionState.Ready
        _currentStepIndex.value = 0
        _sessionSecondsRemaining.value = SESSION_DURATION_SECONDS
        _activitySecondsRemaining.value = 0
        _rewardResult.value = null
        activeSessionId = null
        sessionStartTimestamp = ""
        _isAway.value = false
        leftDuringWarmShower = false
        activityDurationSeconds = 0
        pendingCarriedActivityMs = 0L
        _endedNotice.value = null
        _recoveryState.value = RecoveryState.None
        deferredTimerStart.clear()
    }

    fun startSession() {
        if (_isWindowExpired.value) {
            android.util.Log.e("RoutineViewModel", "Attempted to start session outside of window.")
            return
        }
        viewModelScope.launch {
            val userId = userId ?: return@launch
            _sessionState.value = SessionState.InProgress
            _currentStepIndex.value = 0

            val now = LocalDateTime.now()
            sessionStartTimestamp = now.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            // Attribute post-midnight sessions to the night they serve
            // (see RoutineWindowProvider.resolveRoutineSessionDate)
            val todayDate = com.noctra.app.utils.RoutineWindowProvider
                .resolveRoutineSessionDate(now).toString()

            try {
                val session = routineSessionRepository.startSession(
                    userId = userId,
                    routineConfigId = routineConfigId,
                    sessionDate = todayDate,
                    startTimestamp = sessionStartTimestamp,
                    quickMode = quickMode // FR-1.4: marks the row only for Quick
                )
                activeSessionId = session.id
                android.util.Log.d("StreakDebug", "SESSION STARTED id=$activeSessionId")
            } catch (e: Exception) {
                android.util.Log.e("StreakDebug", "START SESSION FAILED", e)
                activeSessionId = null
            }

            // Admin feed — fire-and-forget, never affects session state.
            AppLogRepository.logWith(
                userId = userId,
                runType = "start_routine",
                eventDetail = "User started their routine.",
                "session_id" to (activeSessionId ?: "offline"),
                "session_date" to todayDate
            )

            // Local resume cache — updated regardless of whether the Supabase
            // insert above succeeded, so the user can still resume a
            // just-started routine locally even if that insert failed
            // (e.g. no connectivity). NOTE: if activeSessionId is null here,
            // the cached session has no known remote ID — checkRecoveryState()
            // will need to account for that case when it's built.
            RoutinePersistenceHelper.setActiveSessionId(activeSessionId)
            RoutinePersistenceHelper.setCurrentStepIndex(0)
            RoutinePersistenceHelper.setTotalSteps(activities.size) // FR-1.1: real step count for offerResume
            RoutinePersistenceHelper.setQuickMode(quickMode) // FR-1.4: a resume stays Quick
            RoutinePersistenceHelper.setLastActivityTimestamp(System.currentTimeMillis())
            // FR-2.1/2.3: fresh session — zero elapsed counting from now, not away,
            // step 0 starts now.
            clock.start()
            _isAway.value = false
            leftDuringWarmShower = false
            _endedNotice.value = null // a new routine replaces the "why it ended" banner
            activityDurationSeconds = 0
            pendingCarriedActivityMs = 0L
            deferredTimerStart.clear()
            _sessionSecondsRemaining.value = clock.sessionRemainingSeconds()

            // Pre-populate display so the first activity shows the right time before it starts ticking
            _activitySecondsRemaining.value = DEMO_ACTIVITY_DURATION_SECONDS

            startSessionTimer()
            _navigationEvent.emit(NavigationEvent.GoToActivity(0))
        }
    }

    /**
     * Called by the active activity fragment when it's ready to begin
     * (e.g. after the 15s pre-countdown shared by every activity shape).
     * VM owns the countdown — fragments observe `activitySecondsRemaining` for display.
     *
     * @param durationSeconds Real duration for this activity's main timer.
     *   Defaults to the 15s demo value if the caller doesn't know its own
     *   duration. The Stepper shape (Progressive Muscle Relaxation, Bedtime
     *   Stretching) MUST pass its own computed total (sum of all step
     *   action+rest durations) here — otherwise the VM will fire
     *   GoToTransition at 15s regardless of how many steps remain.
     */
    fun startCurrentActivityTimer(durationSeconds: Int = DEMO_ACTIVITY_DURATION_SECONDS) {
        if (currentActivity == null) return
        activityTimerJob?.cancel()

        if (previewMode) {
            // Debug preview writes nothing to the resume cache — keep the plain
            // in-memory countdown there.
            _activitySecondsRemaining.value = durationSeconds
            activityTimerJob = viewModelScope.launch {
                while (_activitySecondsRemaining.value > 0) {
                    delay(1000)
                    _activitySecondsRemaining.value--
                }
                if (!isLastStep) onActivityComplete()
            }
            return
        }

        // FR-2.3: never start the main timer while the user is away — that would stamp
        // step-start after away-since and tick behind them. onAppReturned starts it.
        if (deferredTimerStart.deferIfAway(_isAway.value, durationSeconds)) return

        // FR-2.3: re-stamp step-start now that the main timer actually starts (after
        // the transition and the 15s pre-countdown). After a cold-start resume, the
        // activity time already used is carried in so the same remaining time is rebuilt.
        clock.onActivityTimerStarted(pendingCarriedActivityMs)
        pendingCarriedActivityMs = 0L
        activityDurationSeconds = durationSeconds
        runActivityTicker()
    }

    /** Refreshes activitySecondsRemaining from step-start once a second (FR-2.3). */
    private fun runActivityTicker() {
        activityTimerJob?.cancel()
        val duration = activityDurationSeconds
        _activitySecondsRemaining.value = clock.activityRemainingSeconds(duration)
        activityTimerJob = viewModelScope.launch {
            // do-while: always waits one tick first, so a timer already at 0 on return
            // emits its navigation event after the fragment's collector re-subscribes.
            do {
                delay(1000)
                _activitySecondsRemaining.value = clock.activityRemainingSeconds(duration)
            } while (_activitySecondsRemaining.value > 0)
            if (leftDuringWarmShower) {
                // Leader Decision 3: Warm Shower ended while the user is still outside
                // Noctra. Don't advance — from now on they are away (the persisted
                // away-since is this instant), so the normal return rules apply.
                onExemptActivityEndedWhileAway()
                return@launch
            }
            // Timer ended.
            // If it's NOT the last step, auto-transition to next.
            // If it IS the last step, we stay here until the user taps "Complete Routine".
            if (!isLastStep) {
                onActivityComplete()
            }
        }
    }

    fun onActivityComplete() {
        viewModelScope.launch {
            activityTimerJob?.cancel()
            if (isLastStep) {
                completeSession()
            } else {
                val nextIndex = _currentStepIndex.value + 1
                _currentStepIndex.value = nextIndex

                // Local resume cache — skipped in debug preview so a tour
                // can never plant a fake resumable session.
                if (!previewMode) {
                    RoutinePersistenceHelper.setCurrentStepIndex(nextIndex)
                    RoutinePersistenceHelper.setLastActivityTimestamp(System.currentTimeMillis())
                    // FR-2.1: step-start on every advance; elapsed checkpointed.
                    clock.onStepAdvanced()
                }
                activityDurationSeconds = 0 // next step's timer not started yet

                _navigationEvent.emit(NavigationEvent.GoToTransition(nextIndex))
            }
        }
    }

    /**
     * Called by TimesUpTransitionFragment after its 5-second countdown.
     * Emits GoToActivity so the transition fragment navigates to the next activity.
     */
    fun onTransitionComplete() {
        viewModelScope.launch {
            currentActivity?.let {
                _activitySecondsRemaining.value = DEMO_ACTIVITY_DURATION_SECONDS
            }
            _navigationEvent.emit(NavigationEvent.GoToActivity(_currentStepIndex.value))
        }
    }

    fun onCompleteRoutineTapped() = onActivityComplete()

    fun onExitConfirmed() {
        viewModelScope.launch {
            cancelAllTimers()
            _sessionState.value = SessionState.Exited
            _navigationEvent.emit(NavigationEvent.GoToHome)
        }
    }

    fun reset() {
        cancelAllTimers()
        previewMode = false
        _currentStepIndex.value = 0
        _sessionSecondsRemaining.value = SESSION_DURATION_SECONDS
        _activitySecondsRemaining.value = 0
        _sessionState.value = SessionState.Ready
        _rewardResult.value = null
        activeSessionId = null
        sessionStartTimestamp = ""
        _isAway.value = false
        leftDuringWarmShower = false
        activityDurationSeconds = 0
        pendingCarriedActivityMs = 0L
        deferredTimerStart.clear()
    }

    // ─── Resume Logic (Recovery) ────────────────────────────────────────────

    sealed class RecoveryState {
        object None : RecoveryState()
        data class Resumable(
            val stepIndex: Int,
            val totalSteps: Int,
            val awayMinutes: Long,
            /** 5–60 minutes away: the dialog shows the reason line (FR-2.2, DC-05 → B). */
            val restartsFromStart: Boolean
        ) : RecoveryState()
    }

    private val _recoveryState = MutableStateFlow<RecoveryState>(RecoveryState.None)
    val recoveryState: StateFlow<RecoveryState> = _recoveryState.asStateFlow()

    private var recoveryCheckPerformed = false
    private var pendingResumeStepIndex = 0

    /**
     * checkRecoveryState() — cold-start half of FR-2.2's return rule.
     *
     * Called by MainActivity.onResume; does real work once per VM instance, i.e.
     * once per process. By then onAppReturned (onStart) has already stamped
     * away-since for a cached session (or cleared it if expired), so the gap is
     * continuous time away from SessionClock — never the last-activity timestamp.
     *
     * A session that is live in THIS process is never classified here: the same
     * rule runs for it in onAppReturned (live half), every time the user returns.
     *
     * Does NOT navigate — only exposes `recoveryState` for MainActivity's resume
     * dialog. Resuming happens in confirmResume() after the user taps Resume.
     */
    fun checkRecoveryState() {
        if (recoveryCheckPerformed) return
        recoveryCheckPerformed = true

        if (!RoutinePersistenceHelper.hasActiveSession()) return
        val state = _sessionState.value
        if (state == SessionState.InProgress || state == SessionState.Suspended) return

        if (clock.isExpired()) {
            // Normally already handled in onAppReturned; kept as a safety net.
            onSafetyNetExpired(expiryReason())
            return
        }
        val outcome = ReturnRule.classify(clock.awayElapsed())
        if (outcome == ReturnRule.Outcome.EXPIRED) {
            onSafetyNetExpired(EndReason.AWAY)
            return
        }
        pendingResumeStepIndex = ReturnRule.resumeStepIndex(
            outcome, RoutinePersistenceHelper.getCurrentStepIndex()
        )
        offerResume(restartsFromStart = outcome == ReturnRule.Outcome.RESTART_AT_STEP_1)
    }

    /**
     * Exposes the resume dialog's content. N is the routine's real activity count:
     * the in-memory routine if there is one, else the active routine's sequence.
     */
    private fun offerResume(restartsFromStart: Boolean) {
        val awayMinutes = (clock.awayElapsed() / 60_000L).coerceAtLeast(1)
        // FR-2.4: the resume dialog wins over update prompts. Raised synchronously so
        // there is no gap between the session leaving InProgress and the dialog's
        // arrival (the step count below can suspend on the network).
        _resumeOfferInFlight.value = true
        viewModelScope.launch {
            val totalSteps = routineStepCount()
                ?: (pendingResumeStepIndex + 1) // unknown (offline): never claim fewer steps than the resume step
            pendingResumeStepIndex = pendingResumeStepIndex.coerceIn(0, (totalSteps - 1).coerceAtLeast(0))
            _recoveryState.value = RecoveryState.Resumable(
                stepIndex = pendingResumeStepIndex,
                totalSteps = totalSteps,
                awayMinutes = awayMinutes,
                restartsFromStart = restartsFromStart
            )
            _resumeOfferInFlight.value = false
        }
    }

    // ─── Update gate (FR-2.4) ─────────────────────────────────────────────────

    private val _resumeOfferInFlight = MutableStateFlow(false)

    /**
     * FR-2.4: true while update checks, offers and install prompts must wait — a live
     * session is InProgress (including Warm Shower with the user outside Noctra), or a
     * resume dialog is being offered / on screen (it wins; the two never stack).
     * False on completion, either 60-minute expiry, process death (fresh VM), and once
     * the resume dialog is dismissed with "Not Now" — "Resume" makes it true again via
     * InProgress. Definition lives in [com.noctra.app.update.UpdateGate].
     */
    val updatesWithheld: StateFlow<Boolean> = combine(
        _sessionState, _recoveryState, _resumeOfferInFlight
    ) { session, recovery, inFlight ->
        com.noctra.app.update.UpdateGate.isWithheld(
            sessionInProgress = session == SessionState.InProgress,
            previewMode = previewMode,
            resumeDialogPending = inFlight || recovery is RecoveryState.Resumable
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /**
     * N for the resume offer: the in-memory routine, else the count stored with the
     * session (FR-1.1; 0 means a cache written before it was stored), else the active
     * routine's sequence.
     */
    private suspend fun routineStepCount(): Int? {
        if (activities.isNotEmpty() && !previewMode) return activities.size
        RoutinePersistenceHelper.getTotalSteps().takeIf { it > 0 }?.let { return it }
        return try {
            val userId = userId ?: return null
            val routine = routineRepository.getActiveRoutine(userId) ?: return null
            routineRepository.parseActivitySequence(routine.activitySequence).size.takeIf { it > 0 }
        } catch (e: Exception) {
            android.util.Log.e("RoutineViewModel", "routineStepCount failed", e)
            null
        }
    }

    /**
     * Routine home's passive Resume button (after "Not Now"). Re-applies the return
     * rule to the CURRENT time away, so the button's "Step X of N" is exactly where
     * confirmResume() will start: the stored step under 5 minutes, otherwise step 1.
     */
    fun resumeStepForHome(): Int {
        if (!RoutinePersistenceHelper.hasActiveSession()) return 0
        pendingResumeStepIndex = ReturnRule.resumeStepIndex(
            ReturnRule.classify(clock.awayElapsed()),
            RoutinePersistenceHelper.getCurrentStepIndex()
        )
        return pendingResumeStepIndex
    }

    /**
     * Called by MainActivity (task 7) when the user taps "Resume Routine"
     * on the dialog (task 6). Re-hydrates the routine's activities and
     * resumes at the step decided by checkRecoveryState(), then emits
     * GoToActivity so the host can navigate straight to the right
     * activity fragment.
     *
     * FLAG: re-hydrates via routineRepository.getActiveRoutine(userId) —
     * the user's CURRENT active routine — since no "fetch routine config
     * by ID" method was available to look up the exact historical config
     * the original session referenced. In practice these are almost
     * always the same routine; this only matters if the user edited their
     * routine (Edit Routine) in the gap between leaving and returning.
     *
     * Also resolves Flag 1: if RoutinePersistenceHelper's cached session
     * ID is null (original startSession() insert failed offline), this
     * still works — it doesn't depend on the session ID to find which
     * routine to resume.
     */
    fun confirmResume() {
        viewModelScope.launch {
            try {
                val userId = userId ?: return@launch
                val activeRoutine = routineRepository.getActiveRoutine(userId)
                if (activeRoutine == null) {
                    // Nothing to resume into — clear stale cache rather
                    // than leaving the app in a confusing half-state.
                    RoutinePersistenceHelper.clear()
                    _recoveryState.value = RecoveryState.None
                    return@launch
                }

                val entries = routineRepository.parseActivitySequence(activeRoutine.activitySequence)
                val hydratedActivities = routineRepository.hydrateActivitySequence(entries)
                val streak = rewardLedgerRepository.getRewardLedger(userId)?.currentStreak ?: 0

                // FR-2.3: either clock may have reached 60 while the dialog was up
                // (the away clock keeps running until the user is back in the session).
                // Must be checked before resumeAt(), which ends the away period.
                if (clock.isExpired()) {
                    onSafetyNetExpired(expiryReason())
                    return@launch
                }
                val storedStepIndex = RoutinePersistenceHelper.getCurrentStepIndex()

                // FR-1.4: a Quick session resumes as Quick — the cached flag switches
                // the re-read saved steps back to their shortest options, so the
                // carried activity time is rebuilt against the length that was running.
                setupSession(
                    hydratedActivities, activeRoutine.id, streak,
                    quickMode = RoutinePersistenceHelper.isQuickMode()
                )
                activeSessionId = RoutinePersistenceHelper.getActiveSessionId() // may be null — see Flag 1
                _currentStepIndex.value = pendingResumeStepIndex.coerceIn(0, hydratedActivities.size - 1)
                _sessionState.value = SessionState.InProgress
                _recoveryState.value = RecoveryState.None

                RoutinePersistenceHelper.setActiveSessionId(activeSessionId)
                RoutinePersistenceHelper.setCurrentStepIndex(_currentStepIndex.value)
                RoutinePersistenceHelper.setLastActivityTimestamp(System.currentTimeMillis())
                // FR-2.1/2.3: resume ends the away period, the in-session clock restarts
                // from the stored elapsed (never 60), and step-start is written. Resuming
                // the exact step carries the activity time already used, so the timer is
                // rebuilt rather than restarted; any other step starts fresh.
                pendingCarriedActivityMs = clock.resumeAt(
                    exactStep = _currentStepIndex.value == storedStepIndex
                )
                activityDurationSeconds = 0
                _isAway.value = false
                leftDuringWarmShower = false
                _endedNotice.value = null
                deferredTimerStart.clear()

                startSessionTimer()
                _navigationEvent.emit(NavigationEvent.GoToActivity(_currentStepIndex.value))
            } catch (e: Exception) {
                android.util.Log.e("StreakDebug", "confirmResume failed", e)
            }
        }
    }

    // ─── FR-2.1 / FR-2.3: backgrounding and return ───────────────────────────

    /**
     * MainActivity.onStop (called before super.onStop so fragments already see [isAway]).
     *
     * [leftApp] true — the screen is on and unlocked, so the user left Noctra (Home /
     * another app): in-session elapsed is frozen and away-since stamped; the session
     * ticker, the activity timer and (via [isAway]) activity audio all pause.
     *
     * [leftApp] false — screen lock (Leader Decision 1/2): NOT backgrounding. The
     * in-session clock, activity timer and audio keep running; elapsed is checkpointed.
     *
     * Leader Decision 3 (FR-2.2): leaving while the Warm Shower timer runs is not
     * away either — timer and audio keep running; away starts when that timer ends.
     */
    fun onAppBackgrounded(leftApp: Boolean) {
        if (previewMode || _sessionState.value != SessionState.InProgress) return
        if (leftApp && isWarmShowerTimerRunning()) {
            val showerEndsAt = RoutinePersistenceHelper.getStepStart() + activityDurationSeconds * 1000L
            clock.onLeftDuringExemptActivity(showerEndsAt)
            leftDuringWarmShower = true
            return
        }
        if (leftApp) {
            clock.onLeft()
            sessionTimerJob?.cancel()
            activityTimerJob?.cancel()
            sessionTimerJob = null
            activityTimerJob = null
            _isAway.value = true
        } else {
            clock.onLocked()
        }
    }

    /**
     * MainActivity.onStart — runs before onResume's checkRecoveryState.
     *
     * Live session (FR-2.2 live half — same ReturnRule as the cold start), by
     * continuous time away:
     *   - under 5 min: silent resume — away resets, step-start shifts forward by the
     *     time away (the activity resumes where it paused) and both tickers restart
     *     from the persisted values (in-session from the stored elapsed, never 60);
     *   - 5–60 min: the session is suspended — exactly the state of a fresh process —
     *     and the resume dialog offers Step 1 with the reason line;
     *   - 60+ min (or 60 min in-session used): destroyed, banner on routine home.
     *
     * Cold start (cached session, nothing live in memory): an old-app cache is
     * handled first (Leader Decision 4). If either clock already reached 60 the
     * cache is cleared synchronously, so recovery finds nothing, and the routine
     * home explains why. Otherwise the session waits for the resume dialog,
     * counting as away meanwhile.
     */
    fun onAppReturned() {
        if (previewMode) return
        if (_sessionState.value == SessionState.InProgress) {
            if (clock.isExpired()) {
                onSafetyNetExpired(expiryReason())
                return
            }
            if (!clock.isAway()) return // e.g. returning from a screen lock
            leftDuringWarmShower = false
            when (ReturnRule.classify(clock.awayElapsed())) {
                ReturnRule.Outcome.EXACT_STEP -> {
                    clock.onReturned()
                    _isAway.value = false
                    startSessionTimer()
                    // A main timer asked to start while away starts now, from the return.
                    val deferred = deferredTimerStart.take()
                    if (deferred != null) startCurrentActivityTimer(deferred)
                    else if (activityDurationSeconds > 0) runActivityTicker()
                }
                ReturnRule.Outcome.RESTART_AT_STEP_1 -> suspendForResumeDialog()
                ReturnRule.Outcome.EXPIRED -> onSafetyNetExpired(EndReason.AWAY)
            }
            return
        }
        if (!RoutinePersistenceHelper.hasActiveSession()) return
        if (applyLegacyCacheFallback()) return
        if (clock.isExpired()) {
            onSafetyNetExpired(expiryReason())
            return
        }
        clock.onColdStartPendingDialog()
    }

    /**
     * FR-2.2, live process, 5–60 minutes away: drop the in-memory session so it is
     * in exactly the state a killed-and-relaunched process would be in (cache kept,
     * away clock still running), then offer the same dialog. Accept → confirmResume,
     * Not Now → declineResume: the identical code path to a cold start. Activity
     * fragments see [SessionState.Suspended] and return to the routine home.
     */
    private fun suspendForResumeDialog() {
        cancelAllTimers()
        _sessionState.value = SessionState.Suspended
        _isAway.value = true
        activityDurationSeconds = 0
        pendingCarriedActivityMs = 0L
        deferredTimerStart.clear() // a start waiting from before the suspend must not survive it
        pendingResumeStepIndex = 0
        offerResume(restartsFromStart = true)
    }

    /**
     * Leader Decision 4 — a cache from the old v1.2.8 app has no FR-2.1/2.3 timer
     * values. Last-activity gap over 60 minutes → cleared as expired (returns true).
     * Otherwise away-since is seeded from last-activity so the normal rule applies.
     */
    private fun applyLegacyCacheFallback(): Boolean {
        val lastActivity = RoutinePersistenceHelper.getLastActivityTimestamp()
        return when (ReturnRule.legacyAction(
            inSessionAnchor = RoutinePersistenceHelper.getInSessionAnchor(),
            stepStart = RoutinePersistenceHelper.getStepStart(),
            lastActivity = lastActivity,
            now = System.currentTimeMillis()
        )) {
            ReturnRule.LegacyAction.NOT_LEGACY -> false
            ReturnRule.LegacyAction.EXPIRE -> {
                onSafetyNetExpired(EndReason.AWAY)
                true
            }
            ReturnRule.LegacyAction.SEED_AWAY_FROM_LAST_ACTIVITY -> {
                if (RoutinePersistenceHelper.getAwaySince() == 0L) {
                    RoutinePersistenceHelper.setAwaySince(lastActivity)
                }
                false
            }
        }
    }

    /** Leader Decision 3: the current activity is Warm Shower and its main timer is running. */
    private fun isWarmShowerTimerRunning(): Boolean =
        currentActivity?.activityId == WARM_SHOWER_ACTIVITY_ID &&
            activityDurationSeconds > 0 &&
            activityTimerJob?.isActive == true &&
            clock.activityRemainingSeconds(activityDurationSeconds) > 0

    /**
     * Leader Decision 3: the Warm Shower timer ended while the user is still outside
     * Noctra. The persisted away-since is this instant, so the away clock is already
     * running; pause the in-session ticker and activity audio (via [isAway]).
     */
    private fun onExemptActivityEndedWhileAway() {
        leftDuringWarmShower = false
        sessionTimerJob?.cancel()
        sessionTimerJob = null
        _isAway.value = true
    }

    /** Which clock ended the session: the away clock, else the in-session limit. */
    private fun expiryReason(): EndReason =
        if (clock.awayElapsed() >= SessionClock.LIMIT_MS) EndReason.AWAY else EndReason.SESSION_LIMIT

    /**
     * Called by MainActivity when the user taps "Not Now" on the dialog. Does NOT
     * touch the local cache — the session stays resumable via the passive Resume
     * button on the Routines tab (see resumeStepForHome). Only clears the in-memory
     * "offer" so the dialog doesn't reappear later this same app session.
     */
    fun declineResume() {
        _recoveryState.value = RecoveryState.None
    }

    // ─── Private ──────────────────────────────────────────────────────────────

    private fun completeSession() {
        viewModelScope.launch {
            val userId = userId ?: return@launch
            cancelAllTimers()
            _sessionState.value = SessionState.Completed

            // Debug preview: show the completion screen, write nothing —
            // no resume-cache clear, no ledger, no session row.
            if (previewMode) {
                _navigationEvent.emit(NavigationEvent.GoToCompletion)
                return@launch
            }

            // Routine finished normally — clear the local resume cache so a
            // completed session can never be mistaken for a resumable one
            // (e.g. by a future Resume Dialog check).
            RoutinePersistenceHelper.clear()

            val completionTimestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)

            android.util.Log.d("StreakDebug", "COMPLETING sessionId=$activeSessionId")

            // Admin feed: written first so everything this completion does
            // (ledger moves, session status flip) nests under it. Details
            // stay minimal — the streak/XP lines carry the numbers.
            val completeLogId = AppLogRepository.logWith(
                userId = userId,
                runType = "complete_routine",
                eventDetail = "User completed their routine.",
                "session_id" to (activeSessionId ?: "offline"),
                "completion_time" to completionTimestamp
            )

            try {
                // 1. Update the Reward Ledger (tokens, XP, streaks) via UseCase
                val reward = rewardCalculationUseCase.execute(
                    userId = userId,
                    sessionId = activeSessionId ?: "",
                    completedOnTime = true,
                    logParentId = completeLogId
                )
                _rewardResult.value = reward

                // 2. Mark the Routine Session itself as complete in DB
                activeSessionId?.let { sessionId ->
                    routineSessionRepository.completeSession(
                        sessionId = sessionId,
                        completionTimestamp = completionTimestamp,
                        streakAtCompletion = reward.newStreak,
                        multiplierApplied = reward.multiplierApplied,
                        tokensEarned = reward.tokensEarned,
                        xpEarned = reward.xpEarned,
                        logParentId = completeLogId
                    )
                    android.util.Log.d("StreakDebug", "COMPLETE SESSION WROTE OK")
                }
            } catch (e: Exception) {
                android.util.Log.e("StreakDebug", "COMPLETE SESSION FAILED", e)
                // Fallback to calculation only if ledger update fails so UI doesn't break
                _rewardResult.value = rewardCalculationUseCase.calculate(currentStreak)
            }

            _navigationEvent.emit(NavigationEvent.GoToCompletion)
        }
    }

    /**
     * FR-2.3: the in-session timer. Not a countdown — every tick re-derives the
     * remaining time from the persisted clock (stored elapsed + anchor), so it is
     * correct after a return, a cold start, or ticks delayed by Doze during a lock.
     */
    private fun startSessionTimer() {
        sessionTimerJob?.cancel()
        _sessionSecondsRemaining.value = clock.sessionRemainingSeconds()
        sessionTimerJob = viewModelScope.launch {
            while (!clock.isExpired()) {
                delay(1000)
                _sessionSecondsRemaining.value = clock.sessionRemainingSeconds()
            }
            // Safety Net Watchdog: 60 minutes of in-session time used without the
            // user finishing. End the session rather than leaving it silently
            // stuck as "in progress."
            onSafetyNetExpired(expiryReason())
        }
    }

    /**
     * Safety Net Watchdog — one path for EVERY expiry: in-session 60, away 60 (live
     * or cold start), and the old-app cache fallback (Leader Decision 4).
     *
     * Clears the LOCAL resume cache only, so no later resume check can offer a
     * session that has expired, sets [endedNotice] so the routine home can say why
     * the routine ended (FR-2.2), and emits GoToHome. It does NOT write anything to
     * Supabase: the routine_sessions row is left as it is (any remote status update
     * is pending a separate DB decision).
     *
     * Cache clear and state change are synchronous so a recovery check running
     * right after (onStart → onResume) can never see the destroyed session.
     */
    private fun onSafetyNetExpired(reason: EndReason) {
        cancelAllTimers()
        RoutinePersistenceHelper.clear()
        _sessionState.value = SessionState.Exited
        _isAway.value = false
        leftDuringWarmShower = false
        activityDurationSeconds = 0
        pendingCarriedActivityMs = 0L
        _recoveryState.value = RecoveryState.None
        _endedNotice.value = reason
        deferredTimerStart.clear()
        viewModelScope.launch {
            _navigationEvent.emit(NavigationEvent.GoToHome)
        }
    }

    private fun cancelAllTimers() {
        sessionTimerJob?.cancel()
        activityTimerJob?.cancel()
        sessionTimerJob = null
        activityTimerJob = null
    }

    override fun onCleared() {
        super.onCleared()
        cancelAllTimers()
    }
}