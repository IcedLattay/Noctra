package com.noctra.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.noctra.app.data.repository.UserProfileRepository
import com.noctra.app.data.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.handleDeeplinks
import com.noctra.app.ui.debug.DebugPanelListener
import com.noctra.app.ui.debug.StagePreviewDialogFragment
import com.noctra.app.ui.companion.MorningSleepPopupDialog
import com.noctra.app.ui.companion.StreakNoticeDialogFragment
import com.noctra.app.ui.companion.CompanionViewModel.CompanionNotice
import com.noctra.app.ui.companion.CompanionViewModel
import com.noctra.app.ui.companion.EvolutionDialogFragment
import androidx.lifecycle.ViewModelProvider
import com.noctra.app.ui.routine.RoutineViewModel
import com.noctra.app.ui.routine.home.ResumeRoutineDialogFragment
import com.noctra.app.utils.DebugSettings
import com.noctra.app.utils.PendingDeepLinkError
import com.noctra.app.utils.UserSession
import com.noctra.app.utils.NetworkObserver
import com.noctra.app.update.UpdateChecker
import com.noctra.app.update.UpdateFlowDialogFragment
import com.noctra.app.update.UpdateInstaller
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import com.noctra.app.workers.WindDownNotificationScheduler
import com.noctra.app.workers.MorningNotificationScheduler
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.noctra.app.data.repository.RewardLedgerRepository
import com.noctra.app.domain.usecase.RewardCalculationUseCase
import com.noctra.app.data.repository.RoutineSessionRepository
import com.noctra.app.data.repository.SleepRecordRepository
import com.noctra.app.data.model.SleepRecord
import com.noctra.app.domain.usecase.SleepQualityProcessingUseCase
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlin.random.Random
import kotlinx.coroutines.launch
import android.widget.Toast
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.activity.OnBackPressedCallback
import com.noctra.app.data.model.UserProfile

class MainActivity : AppCompatActivity(), DebugPanelListener {

    private var isLoading = true
    private lateinit var networkObserver: NetworkObserver

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        // After notification permission is handled, check for alarm permission
        requestAlarmPermissionIfNeeded()
    }

    // Same instance the routine execution fragments obtain via
    // activityViewModels() — Activity-scoped, so this and those fragments
    // all share one ViewModel/ViewModelStore.
    private val routineViewModel: RoutineViewModel by viewModels()

    private val routineLockedScreens = com.noctra.app.ui.routine.execution.ROUTINE_SCREEN_IDS

    private val routineBackBlocker = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() { /* ignore Back during the routine */ }
    }

    // Tracks previous Force Synced toggle state so toggling off removes the
    // synthetic record the debug path created.
    private var previousForceSynced = false

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().setKeepOnScreenCondition { isLoading }
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        onBackPressedDispatcher.addCallback(this, routineBackBlocker)
        networkObserver = NetworkObserver(applicationContext)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host) as NavHostFragment
        val navController = navHostFragment.navController

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)

        // Pre-select Companion: the bar defaults its highlight to the first
        // menu item (Routines) until setupWithNavController syncs it after
        // the async auth check — this removes the startup flicker. No
        // listener is attached yet, so this is visual only, no navigation.
        bottomNav.selectedItemId = R.id.companionFragment

        // Handle deep links from Supabase (e.g. password recovery)
        handleDeeplinks(intent)

        // Check connectivity before proceeding
        checkConnectivityAndInit(navController, bottomNav)
    }

    private fun checkConnectivityAndInit(
        navController: androidx.navigation.NavController,
        bottomNav: BottomNavigationView
    ) {
        if (!networkObserver.checkNow()) {
            showOfflineUI()
            return
        }

        registerResumeDialogResultListener()
        observeRecoveryState()

        // Check onboarding status and handle permissions if already completed
        checkOnboardingStatus(navController, bottomNav)
    }

    override fun onStart() {
        super.onStart()
        routineViewModel.onAppReturned()
    }

    override fun onStop() {
        // FR-2.1/2.3: a screen lock is not backgrounding — only stamp away-since when
        // the screen is on and unlocked (user left Noctra via Home / another app).
        // A rotation (configuration change) is neither. Called BEFORE super.onStop()
        // so fragments' onStop already sees routineViewModel.isAway (activity audio).
        if (!isChangingConfigurations) {
            val pm = getSystemService(android.content.Context.POWER_SERVICE) as android.os.PowerManager
            val km = getSystemService(android.content.Context.KEYGUARD_SERVICE) as android.app.KeyguardManager
            routineViewModel.onAppBackgrounded(leftApp = pm.isInteractive && !km.isKeyguardLocked)
        }
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        // FR-2.2: the old 8-hour morning cleanup is gone (Leader Decision 4). Every
        // expiry — including an old-app cache with no FR-2.1/2.3 timer values — is
        // decided by RoutineViewModel.onAppReturned (onStart) before this runs.
        checkResumableRoutine()
    }

    // ─── Offline UI ──────────────────────────────────────────────────────────

    private fun showOfflineUI() {
        isLoading = false
        val navHost = findViewById<View>(R.id.nav_host)
        val offlineView = findViewById<View>(R.id.offlineView)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)

        navHost.visibility = View.GONE
        bottomNav.visibility = View.GONE
        offlineView.visibility = View.VISIBLE

        offlineView.findViewById<android.widget.Button>(R.id.btnRetry).setOnClickListener {
            if (networkObserver.checkNow()) {
                hideOfflineUI()
                val navHostFragment = supportFragmentManager
                    .findFragmentById(R.id.nav_host) as NavHostFragment
                val navController = navHostFragment.navController
                val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)
                checkOnboardingStatus(navController, bottomNav)
            }
        }
    }

    private fun hideOfflineUI() {
        val navHost = findViewById<View>(R.id.nav_host)
        val offlineView = findViewById<View>(R.id.offlineView)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)

        offlineView.visibility = View.GONE
        navHost.visibility = View.VISIBLE
        bottomNav.visibility = View.VISIBLE
    }

    // ─── Global Resume Popup (tasks 7 & 8) ───────────────────────────────────

    private fun checkResumableRoutine() {
        lifecycleScope.launch {
            try {
                val userId = UserSession.getUserId(applicationContext) ?: return@launch
                val profile = UserProfileRepository().getOrCreateProfile(userId)
                if (!profile.onboardingCompleted) return@launch

                routineViewModel.checkRecoveryState()
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "checkResumableRoutine failed", e)
            }
        }
    }

    private fun observeRecoveryState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                routineViewModel.recoveryState.collect { state ->
                    if (state is RoutineViewModel.RecoveryState.Resumable) {
                        showResumeDialogIfNeeded(state)
                    }
                }
            }
        }
    }

    private fun showResumeDialogIfNeeded(state: RoutineViewModel.RecoveryState.Resumable) {
        if (supportFragmentManager.findFragmentByTag(ResumeRoutineDialogFragment.TAG) != null) return

        // FR-2.2: same dialog on both process paths. 5–60 min away offers Step 1
        // plus the reason line; under 5 min (cold start only) the exact step.
        ResumeRoutineDialogFragment.newInstance(
            currentStepIndex = state.stepIndex,
            totalSteps = state.totalSteps,
            awayMinutes = state.awayMinutes,
            showReason = state.restartsFromStart
        ).show(supportFragmentManager, ResumeRoutineDialogFragment.TAG)
    }

    private fun registerResumeDialogResultListener() {
        supportFragmentManager.setFragmentResultListener(
            ResumeRoutineDialogFragment.REQUEST_KEY, this
        ) { _, bundle ->
            val resumed = bundle.getBoolean(ResumeRoutineDialogFragment.RESULT_RESUMED)
            if (resumed) {
                routineViewModel.confirmResume()
                navigateToRoutineStart()
            } else {
                routineViewModel.declineResume()
                leaveEmptyRoutineScreenAfterNotNow()
            }
        }
    }

    /**
     * After "Not Now": a routine screen Android brought back after the app was closed
     * has no session behind it — go to the routine home (its Resume button keeps the
     * session reachable). Anywhere else, stay.
     */
    private fun leaveEmptyRoutineScreenAfterNotNow() {
        val navController = (supportFragmentManager
            .findFragmentById(R.id.nav_host) as NavHostFragment).navController
        if (com.noctra.app.ui.routine.execution.leaveForRoutineHomeAfterNotNow(
                navController.currentDestination?.id
            )
        ) {
            navController.navigate(R.id.action_global_routineHomeFragment)
        }
    }

    private fun navigateToRoutineStart() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host) as NavHostFragment
        navHostFragment.navController.navigate(R.id.routineStartFragment)
    }

    private fun handleDeeplinks(intent: android.content.Intent?) {
        val url = intent?.dataString ?: return

        // Log only the SHAPE of the link — param names + value lengths.
        // Codes/tokens are credentials and must never reach logcat verbatim;
        // error descriptions are diagnostics (no secrets) and are safe to show.
        val uri = android.net.Uri.parse(url)
        val queryShape = uri.queryParameterNames.joinToString { name ->
            "$name:len=${uri.getQueryParameter(name)?.length ?: 0}"
        }.ifEmpty { "none" }
        val fragment = uri.fragment
        val fragShape = when {
            fragment == null -> "none"
            else -> {
                // The fragment is itself a param list (a=b&c=d), so parse it
                // the same way to see WHICH fields arrived without their values.
                val fragParams = android.net.Uri.parse("http://x/?" + fragment)
                fragParams.queryParameterNames.joinToString { name ->
                    val value = fragParams.getQueryParameter(name)
                    when {
                        name.startsWith("error") -> "$name=$value"
                        value == null -> name
                        else -> "$name:len=${value.length}"
                    }
                }.ifEmpty { "(no params, rawlen=${fragment.length})" }
            }
        }
        android.util.Log.d("DeepLink", "${uri.scheme}://${uri.host} query=[$queryShape] fragment=[$fragShape]")

        // PKCE flow: supabase-kt 2.4.0's handleDeeplinks only understands
        // implicit #access_token links and throws "No access token found"
        // on ?code= links (observed in production — left no session, so the
        // password update went out unauthenticated and401'd).
        val code = uri.getQueryParameter("code")
        if (!code.isNullOrBlank()) {
            // A live link supersedes any earlier dead-link notice.
            PendingDeepLinkError.message = null
            lifecycleScope.launch {
                try {
                    SupabaseClient.client.auth.exchangeCodeForSession(code)
                    android.util.Log.d("DeepLink", "PKCE session established")
                } catch (e: Exception) {
                    android.util.Log.e("DeepLink", "PKCE exchange failed", e)
                    PendingDeepLinkError.message =
                        "This reset link has expired or was already used. Request a new one from the login screen."
                }
            }
            return
        }

        // Implicit flow: tokens arrive in the fragment (#access_token=...).
        // A fragment without an access token means the link was dead before
        // it reached us — consumed by an upstream click/scanner, expired, or
        // stripped in transit. Log the server's reason and hand the screen a
        // friendly explanation instead of failing silently at password time.
        val fragParams = fragment?.let { android.net.Uri.parse("http://x/?" + it) }
        val accessToken = fragParams?.getQueryParameter("access_token")
        if (!accessToken.isNullOrBlank()) {
            // A live link supersedes any earlier dead-link notice.
            PendingDeepLinkError.message = null
            try {
                SupabaseClient.client.handleDeeplinks(intent)
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "Deep link handling failed", e)
            }
            return
        }

        val reason = fragParams?.getQueryParameter("error_description")
            ?: fragParams?.getQueryParameter("error")
        android.util.Log.w("DeepLink", "link arrived without usable token; reason=$reason")
        // Idempotent: the intent can be delivered twice on launch (onCreate +
        // onNewIntent) — keep the first notice, a live link clears it later.
        if (PendingDeepLinkError.message == null) {
            PendingDeepLinkError.message = if (reason != null) {
                "This reset link has expired or was already used. Request a new one from the login screen."
            } else {
                "This reset link is broken or incomplete. Request a new one from the login screen."
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        handleDeeplinks(intent)
    }

    private fun checkOnboardingStatus(navController: androidx.navigation.NavController, bottomNav: BottomNavigationView) {
        lifecycleScope.launch {
            try {
                val auth = SupabaseClient.client.auth

                // 1. Wait for Supabase to finish loading from storage
                auth.awaitInitialization()

                // 2. Double-check the current session status
                val session = auth.currentSessionOrNull()

                android.util.Log.d("MainActivity", "Session check: ${session?.user?.id != null}")

                val navInflater = navController.navInflater
                val graph = navInflater.inflate(R.navigation.nav_graph)

                if (session == null) {
                    // Not logged in, set the Auth Group as start
                    graph.setStartDestination(R.id.auth_graph)
                    navController.graph = graph
                } else {
                    val userId = UserSession.getUserId(applicationContext) ?: throw Exception("User ID not found")
                    val profile = UserProfileRepository().getOrCreateProfile(userId)
                    if (profile.onboardingCompleted) {
                        // Fully onboarded, set the Main Group as start
                        graph.setStartDestination(R.id.main_graph)
                        navController.graph = graph

                        // Handle background tasks for onboarded users
                        if (com.noctra.app.utils.NotificationPreferences.isWindDownEnabled(applicationContext)) {
                            requestNotificationPermissionIfNeeded()
                        }
                        WindDownNotificationScheduler.scheduleNext(applicationContext)
                        MorningNotificationScheduler.scheduleNext(applicationContext)

                        // Update check on every cold open — only for fully
                        // onboarded users, so it never appears over auth or
                        // onboarding.
                        scheduleUpdateCheck()
                    } else {
                        // Mid-flow recovery: Set the Onboarding Group as start
                        // and then adjust the internal start of that group
                        android.util.Log.d(
                            "MainActivity",
                            "Onboarding resume: userId=$userId step=${profile.onboardingStep} completed=${profile.onboardingCompleted}"
                        )
                        val onboardingGraph = graph.findNode(R.id.onboarding_graph) as androidx.navigation.NavGraph
                        val startStep = when (profile.onboardingStep) {
                            1 -> R.id.activityLibraryFragment
                            2 -> R.id.routineSequencingFragment
                            3 -> R.id.healthGrantFragment
                            4 -> R.id.setupInstructionsFragment
                            5 -> R.id.onboardingSummaryFragment
                            else -> R.id.bedtimeConfigFragment
                        }
                        onboardingGraph.setStartDestination(startStep)

                        graph.setStartDestination(R.id.onboarding_graph)
                        navController.graph = graph
                    }
                }

                // 3. ONLY after the graph is set, connect the BottomNav
                setupNavigationUI(navController, bottomNav)

            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "Onboarding check failed", e)
                // Fallback to default
                navController.setGraph(R.navigation.nav_graph)
                setupNavigationUI(navController, bottomNav)
            } finally {
                isLoading = false
            }
        }
    }

    // ─── Update check ────────────────────────────────────────────────────────

    /**
     * Cold-start update check, scheduled only from the fully-onboarded
     * branch of checkOnboardingStatus (and thus only behind
     * checkConnectivityAndInit's online gate — offline never reaches this).
     *
     * Behavior: runs on every cold open (by design — see the release plan);
     * completely silent on failure (a GitHub outage must never surface);
     * delayed a few seconds so it never competes with startup navigation;
     * and it will not stack on top of any dialog that's already on screen
     * (morning popup, resume dialog, ...).
     */
    private fun scheduleUpdateCheck() {
        // FR-2.4: an update flow dismissed because a routine started is owed a re-run
        // once the deferral clears (the download itself kept going in DownloadManager).
        supportFragmentManager.setFragmentResultListener(
            UpdateFlowDialogFragment.REQUEST_KEY_WITHHELD, this
        ) { _, _ -> startUpdateCheck(initialDelayMs = 0) }
        startUpdateCheck(initialDelayMs = 4_000) // let navigation + first frames settle
    }

    private var updateCheckJob: kotlinx.coroutines.Job? = null

    /**
     * FR-2.4: while a routine session is actively running (or the resume dialog is
     * on screen — it wins) there is NO network request and NO dialog; the check waits
     * for [RoutineViewModel.updatesWithheld] to clear, however long that takes, and
     * re-verifies right before it asks and again before it shows anything. With no
     * session active this behaves exactly as before.
     */
    private fun startUpdateCheck(initialDelayMs: Long) {
        if (updateCheckJob?.isActive == true) return
        updateCheckJob = lifecycleScope.launch {
            delay(initialDelayMs)

            while (true) {
                if (isFinishing || isDestroyed) return@launch

                // Deferral first (unbounded), then the existing "don't stack on another
                // dialog" wait of up to 30s.
                if (routineViewModel.updatesWithheld.value) {
                    routineViewModel.updatesWithheld.first { !it }
                    continue
                }
                var waited = 0L
                while (waited < 30_000 && anyDialogShowing()) {
                    delay(3_000)
                    waited += 3_000
                }
                if (routineViewModel.updatesWithheld.value) continue // became due mid-wait
                if (anyDialogShowing() || isFinishing || isDestroyed) return@launch

                val result = UpdateChecker.check()

                // A routine may have started (or the resume dialog appeared) while the
                // request was in flight — never show over it; go back to waiting.
                if (routineViewModel.updatesWithheld.value) continue

                when (result) {
                    is UpdateChecker.CheckResult.Available -> {
                        if (!isFinishing && !isDestroyed) {
                            UpdateFlowDialogFragment.launch(supportFragmentManager, result.info)
                        }
                    }
                    // UpToDate and Failed are both silent by design.
                    else -> Unit
                }
                return@launch
            }
        }
    }

    /**
     * True when any DialogFragment is currently showing — including ones in
     * the nav host's child fragment manager, where the morning popup lives.
     */
    private fun anyDialogShowing(
        fm: androidx.fragment.app.FragmentManager = supportFragmentManager
    ): Boolean = fm.fragments.toList().any { fragment ->
        (fragment is DialogFragment && fragment.dialog?.isShowing == true) ||
            anyDialogShowing(fragment.childFragmentManager)
    }

    private fun setupNavigationUI(navController: androidx.navigation.NavController, bottomNav: BottomNavigationView) {
        bottomNav.setupWithNavController(navController)

        // Navigation UI Logic
        navController.addOnDestinationChangedListener { _, destination, _ ->
            // 1. Visibility Logic: Show only for the 4 main tabs
            val mainTabs = setOf(
                R.id.companionFragment,
                R.id.routineHomeFragment,
                R.id.analyticsDashboardFragment,
                R.id.userProfileFragment
            )
            bottomNav.visibility = if (destination.id in mainTabs) View.VISIBLE else View.GONE
            routineBackBlocker.isEnabled = destination.id in routineLockedScreens
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                // If notifications already granted, still check if alarms are needed
                requestAlarmPermissionIfNeeded()
            }
        } else {
            // Older version, skip notifications and check alarms
            requestAlarmPermissionIfNeeded()
        }
    }

    private fun requestAlarmPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(android.content.Context.ALARM_SERVICE) as android.app.AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                val intent = android.content.Intent().apply {
                    action = android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM
                    data = android.net.Uri.fromParts("package", packageName, null)
                }
                startActivity(intent)
            }
        }
    }

    // ─── DebugPanelListener ───────────────────────────────────────────────────

    override fun onResetOnboarding() {
        lifecycleScope.launch {
            val userId = UserSession.getUserId(applicationContext) ?: return@launch
            UserProfileRepository().resetOnboarding(userId)
            Toast.makeText(this@MainActivity, "Onboarding reset. Restart app to see flow.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onForceRoutineWindowOpen() {
        DebugSettings.setForceRoutineWindow(true)
        Toast.makeText(this, "Routine window forced open!", Toast.LENGTH_SHORT).show()
    }

    override fun onFireWindDownNotification() {
        val intent = android.content.Intent(this, com.noctra.app.receivers.WindDownNotificationReceiver::class.java)
        sendBroadcast(intent)
        Toast.makeText(this, "Notification triggered!", Toast.LENGTH_SHORT).show()
    }

    override fun onSimulateMorningSync() {
        lifecycleScope.launch {
            try {
                val userId = UserSession.getUserId(applicationContext) ?: return@launch

                // 1. Generate realistic mock data
                val durationMinutes = Random.nextInt(330, 540)
                val avgHeartRate = Random.nextDouble(55.0, 75.0)
                val movementCount = Random.nextInt(0, 50)
                val hrBaseline = 60.0

                val scores = SleepQualityProcessingUseCase().calculateScores(
                    durationMinutes = durationMinutes,
                    avgHeartRate = avgHeartRate,
                    movementCount = movementCount,
                    hrBaseline = hrBaseline
                )

                val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

                // Reuse today's row id when one exists: upsert matches on
                // id, so a random id per tap would pile duplicate rows.
                val existingId = SleepRecordRepository()
                    .getRecordsInRange(userId, today, today)
                    .firstOrNull()?.id

                val mockRecord = SleepRecord(
                    id = existingId ?: UUID.randomUUID().toString(),
                    userId = userId,
                    sessionDate = today,
                    sleepOnsetTime = Instant.now().minusSeconds((durationMinutes * 60).toLong()).toString(),
                    wakeTime = Instant.now().toString(),
                    sleepDurationMinutes = durationMinutes,
                    avgHeartRateBpm = avgHeartRate,
                    movementEventCount = movementCount,
                    hrBaselineAtScoring = hrBaseline,
                    durationScore = scores.durationScore,
                    heartRateScore = scores.heartRateScore,
                    movementScore = scores.movementScore,
                    compositeScore = scores.compositeScore,
                    dataCaptureSuccess = true
                )

                SleepRecordRepository().insertSleepRecord(mockRecord)

                // Clear the "last shown" flag so the CompanionFragment shows it immediately
                getSharedPreferences("noctra_prefs", MODE_PRIVATE).edit().remove("last_shown_sleep_date").apply()

                Toast.makeText(this@MainActivity, "Morning sync simulated! Check Companion tab.", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "Simulate Morning Sync failed", e)
                Toast.makeText(this@MainActivity, "Sync simulation failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onSimulateMissedNight() {
        lifecycleScope.launch {
            try {
                val userId = UserSession.getUserId(applicationContext) ?: return@launch
                val yesterday = LocalDate.now().minusDays(1)

                // Follow the SAME rules the real judgers follow: between
                // midnight and 4 AM last night's window is still open (a
                // post-midnight start can still be dated to it), and a date
                // that already has any session row is left alone — this
                // button used to upsert a random-id twin unconditionally.
                if (!com.noctra.app.utils.RoutineWindowProvider.isSessionDateClosed(yesterday)) {
                    Toast.makeText(this@MainActivity, "Last night's window is still open.", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val sessionRepo = RoutineSessionRepository()
                if (sessionRepo.getSessionsByDate(userId, yesterday.toString()).isNotEmpty()) {
                    Toast.makeText(this@MainActivity, "Last night already has a session row.", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                // 1. Record the missed row via the shared, existence-checked insert
                sessionRepo.recordMissedSession(userId, yesterday.toString())

                // 2. Fold through the SAME shared penalty chain the auditors
                // use: warning vs reset decided by hasFirstMiss, anchor
                // hopping onto the missed night. (This used to be a private
                // copy that never moved the anchor — the exact audit/checker
                // divergence fixed in a80c5f3.)
                val repo = RewardLedgerRepository()
                val ledger = repo.getRewardLedger(userId)
                if (ledger != null) {
                    repo.updateRewardLedger(
                        RewardCalculationUseCase.applyMissPenalty(ledger, yesterday)
                            .copy(lastUpdated = OffsetDateTime.now().toString())
                    )
                }

                Toast.makeText(this@MainActivity, "Missed night simulated.", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "Simulate Missed Night failed", e)
                Toast.makeText(this@MainActivity, "Missed night simulation failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onTriggerEvolution() {
        lifecycleScope.launch {
            try {
                val userId = UserSession.getUserId(applicationContext) ?: return@launch
                RewardLedgerRepository().addXp(userId, 5000)
                Toast.makeText(this@MainActivity, "XP boosted by 5000!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "Trigger Evolution failed", e)
                Toast.makeText(this@MainActivity, "Evolution trigger failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onPreviewEvolution() {
        // Zero-write preview: shows the evolution dialog for the next stage directly.
        // Rendered animation comes from the already-loaded CompanionViewModel state,
        // so visit the Companion tab first for the Shleepy preview to appear.
        val companionVm = ViewModelProvider(this)[CompanionViewModel::class.java]
        val currentLevel = companionVm.uiState.value.evolutionState?.stageLevel ?: 1
        val previewLevel = (currentLevel + 1).coerceAtMost(5)
        EvolutionDialogFragment.newInstance(currentLevel, previewLevel)
            .show(supportFragmentManager, "EvolutionPreview")
    }

    override fun onPreviewStageAnimations() {
        StagePreviewDialogFragment()
            .show(supportFragmentManager, "StagePreview")
    }

    override fun onPreviewMorningRecap() {
        val dialog = MorningSleepPopupDialog.newInstance(82, 160, 60, 4)
        dialog.setOnViewDetailsCallback {
            // Same tab-switch as the real path (never a push).
            findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_nav)
                ?.selectedItemId = R.id.analyticsDashboardFragment
        }
        dialog.show(supportFragmentManager, "MorningPreview")
    }

    override fun onPreviewStreakRestored() {
        StreakNoticeDialogFragment.newInstance(CompanionNotice.RESTORED)
            .show(supportFragmentManager, "StreakPreview")
    }

    override fun onPreviewStreakLost() {
        StreakNoticeDialogFragment.newInstance(CompanionNotice.LOST)
            .show(supportFragmentManager, "StreakPreview")
    }

    override fun onPreviewStreakWarning() {
        StreakNoticeDialogFragment.newInstance(CompanionNotice.WARNING)
            .show(supportFragmentManager, "StreakPreview")
    }

    override fun onPreviewResumeDialog() {
        // 25 min away → FR-2.2's 5–60 variant: Step 1 plus the reason line.
        ResumeRoutineDialogFragment.newInstance(0, 3, 25L, showReason = true)
            .show(supportFragmentManager, "ResumePreview")
    }

    override fun onPreviewUpdateDialog() {
        // Debug preview: a fake offer pointing at the REAL published v1.2.1
        // assets, so the whole chain walks the genuine path (download →
        // verify → permission) instead of erroring out on a dead URL.
        // UpdateChecker never produces this info itself.
        val previewVersion = "1.2.1"

        // Reset first: the dialog restores mid-flight state by design
        // (finished file → straight to verify, live download → re-attach),
        // which would otherwise stop the preview from ever showing the
        // OFFER state again after one full walkthrough.
        val activeId = UpdateInstaller.activeDownloadId(this)
        if (activeId != -1L) UpdateInstaller.cancel(this, activeId)
        UpdateInstaller.clearActive(this)
        UpdateInstaller.apkFile(this, previewVersion)?.delete()

        val info = UpdateChecker.UpdateInfo(
            version = previewVersion,
            notes = "Streaks, made honest. This update fixes several ways your nightly " +
                "streak could be reported wrong: after-midnight routine finishes, nights " +
                "still awaiting their morning verdict, and mismatched streak numbers " +
                "between screens. Streaks now come from a single source everywhere and " +
                "only change when a night is actually judged. Also includes the timestamp " +
                "parsing hotfix for older devices.",
            sizeBytes = 130_200_992L,
            downloadUrl = "https://github.com/IcedLattay/Noctra/releases/download/v1.2.1/Noctra-1.2.1.apk",
            releasePageUrl = "https://github.com/IcedLattay/Noctra/releases/tag/v1.2.1",
            checksumUrl = "https://github.com/IcedLattay/Noctra/releases/download/v1.2.1/Noctra-1.2.1.apk.sha256"
        )
        UpdateFlowDialogFragment.launch(supportFragmentManager, info)
    }

    override fun onDumpSleepSession() {
        lifecycleScope.launch {
            try {
                val context = applicationContext
                if (!com.noctra.app.utils.HealthConnectPermissionHelper.isAvailable(context)) {
                    Toast.makeText(context, "Health Connect unavailable", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val client = androidx.health.connect.client.HealthConnectClient.getOrCreate(context)
                val granted = com.noctra.app.utils.HealthConnectPermissionHelper.getGrantedPermissions(client)
                if (!com.noctra.app.utils.HealthConnectPermissionHelper.hasSleepPermission(granted)) {
                    Toast.makeText(context, "Sleep permission not granted", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val now = java.time.Instant.now()
                val response = client.readRecords(
                    androidx.health.connect.client.request.ReadRecordsRequest(
                        androidx.health.connect.client.records.SleepSessionRecord::class,
                        androidx.health.connect.client.time.TimeRangeFilter.between(
                            now.minus(48, java.time.temporal.ChronoUnit.HOURS), now
                        )
                    )
                )
                val latest = response.records.maxByOrNull {
                    it.endTime.epochSecond
                }
                if (latest == null) {
                    android.util.Log.d("SleepDump", "no sessions in last 48h")
                    Toast.makeText(context, "No sessions in last 48h", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                android.util.Log.d("SleepDump", "window ${latest.startTime} -> ${latest.endTime} (${latest.stages.size} stages, by ${latest.metadata.dataOrigin.packageName})")
                latest.stages.forEach { stage ->
                    val name = when (stage.stage) {
                        androidx.health.connect.client.records.SleepSessionRecord.STAGE_TYPE_AWAKE -> "AWAKE"
                        androidx.health.connect.client.records.SleepSessionRecord.STAGE_TYPE_SLEEPING -> "SLEEPING"
                        androidx.health.connect.client.records.SleepSessionRecord.STAGE_TYPE_OUT_OF_BED -> "OUT_OF_BED"
                        androidx.health.connect.client.records.SleepSessionRecord.STAGE_TYPE_LIGHT -> "LIGHT"
                        androidx.health.connect.client.records.SleepSessionRecord.STAGE_TYPE_DEEP -> "DEEP"
                        androidx.health.connect.client.records.SleepSessionRecord.STAGE_TYPE_REM -> "REM"
                        androidx.health.connect.client.records.SleepSessionRecord.STAGE_TYPE_AWAKE_IN_BED -> "AWAKE_IN_BED"
                        else -> "UNKNOWN(${stage.stage})"
                    }
                    android.util.Log.d("SleepDump", "  $name ${stage.startTime} -> ${stage.endTime}")
                }
                Toast.makeText(context, "Dumped ${latest.stages.size} stages — see logcat", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                android.util.Log.e("SleepDump", "dump failed", e)
                Toast.makeText(applicationContext, "Dump failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDumpHeartRate() {
        lifecycleScope.launch {
            try {
                val context = applicationContext
                if (!com.noctra.app.utils.HealthConnectPermissionHelper.isAvailable(context)) {
                    Toast.makeText(context, "Health Connect unavailable", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val client = androidx.health.connect.client.HealthConnectClient.getOrCreate(context)
                val granted = com.noctra.app.utils.HealthConnectPermissionHelper.getGrantedPermissions(client)
                if (!com.noctra.app.utils.HealthConnectPermissionHelper.hasHeartRatePermission(granted)) {
                    Toast.makeText(context, "Heart rate permission not granted", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val now = java.time.Instant.now()
                val twoDaysAgo = now.minus(48, java.time.temporal.ChronoUnit.HOURS)
                // Latest sleep window first, so samples are shown in context
                val sessions = client.readRecords(
                    androidx.health.connect.client.request.ReadRecordsRequest(
                        androidx.health.connect.client.records.SleepSessionRecord::class,
                        androidx.health.connect.client.time.TimeRangeFilter.between(twoDaysAgo, now)
                    )
                ).records
                val latest = sessions.maxByOrNull { it.endTime.epochSecond }
                val windowStart: java.time.Instant
                val windowEnd: java.time.Instant
                val windowLabel: String
                if (latest != null) {
                    windowStart = latest.startTime
                    windowEnd = latest.endTime
                    windowLabel = "latest sleep window $windowStart -> $windowEnd"
                } else {
                    windowStart = now.minus(12, java.time.temporal.ChronoUnit.HOURS)
                    windowEnd = now
                    windowLabel = "last 12h (no sleep session found)"
                }
                val samples = client.readRecords(
                    androidx.health.connect.client.request.ReadRecordsRequest(
                        androidx.health.connect.client.records.HeartRateRecord::class,
                        androidx.health.connect.client.time.TimeRangeFilter.between(windowStart, windowEnd)
                    )
                ).records.flatMap { it.samples }
                    .sortedBy { it.time.epochSecond }
                if (samples.isEmpty()) {
                    android.util.Log.d("HeartDump", "no HR samples in $windowLabel")
                    Toast.makeText(context, "No HR samples in window", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val avg = samples.map { it.beatsPerMinute }.average()
                android.util.Log.d("HeartDump", "${samples.size} samples in $windowLabel, avg=${"%.1f".format(avg)} bpm")
                samples.forEach { sample ->
                    android.util.Log.d("HeartDump", "  ${sample.time} -> ${sample.beatsPerMinute} bpm")
                }
                Toast.makeText(context, "Dumped ${samples.size} samples — see logcat", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                android.util.Log.e("HeartDump", "dump failed", e)
                Toast.makeText(applicationContext, "Dump failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onResyncLastNight() {
        lifecycleScope.launch {
            try {
                val userId = UserSession.getUserId(applicationContext) ?: return@launch
                val yesterday = java.time.LocalDate.now().minusDays(1)
                val result = com.noctra.app.data.repository.SleepSyncManager()
                    .syncSessionDate(userId, yesterday)
                Toast.makeText(applicationContext, "Resync: $result", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(applicationContext, "Resync failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onBackfillNow() {
        androidx.work.WorkManager.getInstance(applicationContext).enqueueUniqueWork(
            "AuditBackfillNow",
            androidx.work.ExistingWorkPolicy.REPLACE,
            androidx.work.OneTimeWorkRequestBuilder<com.noctra.app.workers.AuditBackfillWorker>()
                .build()
        )
        Toast.makeText(applicationContext, "Backfill enqueued — watch logcat", Toast.LENGTH_SHORT).show()
    }

    override fun onStampMissingBedtimes() {
        lifecycleScope.launch {
            try {
                val userId = UserSession.getUserId(applicationContext) ?: return@launch
                val sleepRepo = com.noctra.app.data.repository.SleepRecordRepository()
                val unstamped = sleepRepo.getUnstampedRecords(userId)
                if (unstamped.isEmpty()) {
                    Toast.makeText(applicationContext, "No unstamped nights", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val bedtime = com.noctra.app.data.repository.UserProfileRepository()
                    .getOrCreateProfile(userId).targetBedtime
                    ?: return@launch
                var done = 0
                for (record in unstamped) {
                    sleepRepo.stampTargetBedtime(userId, record.sessionDate, bedtime)
                    done++
                }
                Toast.makeText(applicationContext, "Stamped $done night(s)", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(applicationContext, "Sweep failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onPreviewSequencing() {
        try {
            val navHost =
                supportFragmentManager.findFragmentById(R.id.nav_host) as androidx.navigation.fragment.NavHostFragment
            val controller = navHost.navController
            val args = android.os.Bundle().apply { putBoolean("previewMode", true) }
            try {
                controller.navigate(R.id.action_global_previewSequencing, args)
            } catch (e: Exception) {
                // Nested-graph scoping can reject the cross-graph hop:
                // step back to the main graph first, then go direct. Back
                // from the preview then lands on the pre-debug screen.
                controller.popBackStack()
                controller.navigate(R.id.editRoutineSequencingFragment, args)
            }
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Preview arrange screen failed", e)
            Toast.makeText(applicationContext, "Preview failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onPreviewActivity(label: String) = previewActivityFlow(
        labels = setOf(label),
        actionId = destinationForLabel(label)
    )

    override fun onPreviewCompletion() {
        val vm = androidx.lifecycle.ViewModelProvider(this@MainActivity)
            .get(com.noctra.app.ui.routine.RoutineViewModel::class.java)
        vm.previewReward()
        previewNavigate(R.id.action_global_previewCompletion)
    }

    override fun onPreviewLibrary(editMode: Boolean) {
        val args = android.os.Bundle().apply {
            putBoolean("editMode", editMode)
            putBoolean("previewMode", true)
        }
        previewNavigate(R.id.action_global_previewLibrary, args)
    }

    override fun onPreviewRoutineStart() {
        lifecycleScope.launch {
            try {
                val userId = UserSession.getUserId(applicationContext)
                val vm = androidx.lifecycle.ViewModelProvider(this@MainActivity)
                    .get(com.noctra.app.ui.routine.RoutineViewModel::class.java)
                // Seed the active routine if the VM is empty; the screen's
                // own initializeIfNecessary() loads it live otherwise.
                // Writes stay disabled: the session-starting button is
                // hidden in preview mode.
                if (userId != null) {
                    val repo = com.noctra.app.data.repository.RoutineRepository()
                    val active = repo.getActiveRoutine(userId)
                    if (active != null) {
                        val entries = repo.parseActivitySequence(active.activitySequence)
                        vm.seedPreview(repo.hydrateActivitySequence(entries))
                    }
                }
                val args = android.os.Bundle().apply { putBoolean("previewMode", true) }
                previewNavigate(R.id.action_global_previewRoutineStart, args)
            } catch (e: Exception) {
                Toast.makeText(applicationContext, "Preview failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onResetMorningPopup() {
        // Clears the persisted shown-flag so the REAL morning popup fires
        // again on next companion open. Writes nothing. (The VM's
        // in-memory guard clears on process restart; force-stop the app
        // after tapping this for a fully fresh replay.)
        getSharedPreferences("noctra_prefs", MODE_PRIVATE).edit()
            .remove("last_shown_sleep_date").apply()
        Toast.makeText(applicationContext, "Morning popup reset — force-stop and reopen", Toast.LENGTH_LONG).show()
    }    /** Debug preview navigation with pop-then-direct fallback. */
    private fun previewNavigate(actionId: Int, args: android.os.Bundle? = null) {
        try {
            val navHost =
                supportFragmentManager.findFragmentById(R.id.nav_host) as androidx.navigation.fragment.NavHostFragment
            navHost.navController.navigate(actionId, args)
        } catch (e: Exception) {
            try {
                val navHost =
                    supportFragmentManager.findFragmentById(R.id.nav_host) as androidx.navigation.fragment.NavHostFragment
                navHost.navController.popBackStack()
                navHost.navController.navigate(actionId, args)
            } catch (e2: Exception) {
                Toast.makeText(applicationContext, "Preview failed: ${e2.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
    private fun destinationForLabel(label: String): Int = when (label) {
        "Bedtime To-Do List Writing",
        "Reading",
        "White/Pink Noise",
        "Warm Shower",
        "Mindfulness",
        "Low-Stimulus Audio Listening"
            -> R.id.action_global_previewAudioscape

        "Slow-Paced Breathing"
            -> R.id.action_global_previewBreathing

        "Gratitude Journaling"
            -> R.id.action_global_previewGratitude

        else -> R.id.action_global_previewTimer
    }

    /**
     * Debug preview: seeds the shared RoutineViewModel with library
     * activities (memory only, writes disabled via previewMode) and opens
     * that flow's player. Back returns to the debug panel.
     */
    private fun previewActivityFlow(labels: Set<String>, actionId: Int) {
        lifecycleScope.launch {
            try {
                val vm = androidx.lifecycle.ViewModelProvider(this@MainActivity)
                    .get(com.noctra.app.ui.routine.RoutineViewModel::class.java)
                val library = com.noctra.app.data.repository.RoutineRepository().getActivityLibrary()
                // Seed the one tapped activity: it plays, then offers
                // Complete (writes disabled, so finishing lands nowhere).
                val seed = labels.mapNotNull { label ->
                    library.firstOrNull { it.label == label }
                }.ifEmpty { listOfNotNull(library.firstOrNull()) }
                if (seed.isEmpty()) return@launch
                vm.seedPreview(seed)
                val navHost =
                    supportFragmentManager.findFragmentById(R.id.nav_host) as androidx.navigation.fragment.NavHostFragment
                try {
                    navHost.navController.navigate(actionId)
                } catch (e: Exception) {
                    navHost.navController.popBackStack()
                    navHost.navController.navigate(actionId)
                }
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "Preview activity flow failed", e)
                Toast.makeText(applicationContext, "Preview failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onSeedDemoData() {
        lifecycleScope.launch {
            try {
                val userId = UserSession.getUserId(applicationContext) ?: return@launch
                com.noctra.app.domain.usecase.DataSeedingUseCase().seedMockData(userId)
                Toast.makeText(this@MainActivity, "Shop items and 7 days of data seeded!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "Seed Demo Data failed", e)
                Toast.makeText(this@MainActivity, "Seeding failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onClearDemoData() {
        lifecycleScope.launch {
            try {
                val userId = UserSession.getUserId(applicationContext) ?: return@launch
                SleepRecordRepository().deleteAllForUser(userId)
                RoutineSessionRepository().deleteAllForUser(userId)
                Toast.makeText(this@MainActivity, "All analytics data cleared!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "Clear Demo Data failed", e)
                Toast.makeText(this@MainActivity, "Clear failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onToggleForceSyncFailure(enabled: Boolean) {
        com.noctra.app.utils.DebugSyncFault.forceFailure = enabled
        Toast.makeText(
            this@MainActivity,
            if (enabled) "Next sync will fail (debug)" else "Force-failure off",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onToggleForceHealthConnectUnavailable(enabled: Boolean) {
        com.noctra.app.utils.DebugSyncFault.forceHealthConnectUnavailable = enabled
        Toast.makeText(
            this@MainActivity,
            if (enabled) "Health Connect will report unavailable (debug)" else "Force HC unavailable off",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onToggleForceSynced(enabled: Boolean) {
        if (previousForceSynced && !enabled) {
            // Clean up synthetic record created by Force Synced
            lifecycleScope.launch {
                val userId = com.noctra.app.utils.UserSession.getUserId(applicationContext) ?: return@launch
                val yesterday = java.time.LocalDate.now().minusDays(1).toString()
                com.noctra.app.data.repository.SleepRecordRepository()
                    .deleteRecordsForDate(userId, yesterday)
            }
        }
        previousForceSynced = enabled
        com.noctra.app.utils.DebugSyncFault.forceSynced = enabled
        Toast.makeText(
            this@MainActivity,
            if (enabled) "Next sync will return Synced (debug)" else "Force-synced off — synthetic row removed",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onTriggerMorningNotification() {
        com.noctra.app.ui.debug.DebugMorningNotificationTrigger.trigger(this@MainActivity, lifecycleScope) { msg ->
            Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResetNotificationGuard() {
        com.noctra.app.utils.NotificationPreferences.resetNotificationGuard(this@MainActivity)
        com.noctra.app.workers.MorningNotificationScheduler.cancelPostedNotification(this@MainActivity)
        Toast.makeText(
            this@MainActivity,
            "Notification guard + persisted result reset (test receiver path again)",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onRunMorningSyncWorkerNow() {
        androidx.work.WorkManager.getInstance(applicationContext)
            .enqueue(
                androidx.work.OneTimeWorkRequestBuilder<com.noctra.app.workers.MorningSyncWorker>()
                    .build()
            )
        Toast.makeText(
            this@MainActivity,
            "MorningSyncWorker enqueued (check logcat)",
            Toast.LENGTH_SHORT
        ).show()
    }

    /** INC-051: debug-only one-time delivery probe (see WorkerDeliveryDiagnostic). */
    override fun onEnqueueWorkerDeliveryProbe(delayMillis: Long, requireNetwork: Boolean) {
        if (!BuildConfig.DEBUG) return
        val run = com.noctra.app.ui.debug.WorkerDeliveryDiagnostic.enqueue(
            applicationContext,
            delayMillis,
            requireNetwork
        )
        Toast.makeText(
            this@MainActivity,
            "Probe ${run.runId} enqueued (+${delayMillis / 1000}s" +
                (if (requireNetwork) ", CONNECTED" else "") + ")",
            Toast.LENGTH_LONG
        ).show()
    }
}