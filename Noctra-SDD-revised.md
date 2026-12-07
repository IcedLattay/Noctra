# 1. Introduction

## 1.1. Purpose

This document describes the software design of Noctra, a native Android mobile application that helps Filipino college students establish consistent pre-sleep routines through personalized wind-down guidance, gamified positive reinforcement, and passive smartwatch-based sleep monitoring. The purpose of this SDD is to translate the functional requirements established in the revised Software Proposal into a concrete, implementable design. It defines the system's architectural structure, module decomposition, component responsibilities, data design, and component interactions. This document is the authoritative technical reference for the development team across all implementation sprints.

## 1.2. Scope 

Noctra is scoped as a behavioral habit-formation mobile application targeting Filipino college students who experience difficulty transitioning from wakefulness to sleep due to the absence of consistent pre-sleep behavioral routines. The system is implemented across four functional modules: Onboarding & Routine Configuration (Module 1), Gamified Nightly Engagement (Module 2), Sleep Quality Monitoring (Module 3), and Routine Auditing & Analytics (Module 4). These modules collectively fulfill the system's three General Objectives. Modules 1 and 2 jointly fulfill GO1; Module 3 fulfills GO2; Module 4 fulfills GO3.

**Module 1** (Onboarding & Routine Configuration): A one-time entry and setup flow covering user authentication (registration with email verification, login, and password reset) and initial routine configuration, where users build a personalized pre-sleep routine by selecting activities from a curated library, arranging their sequence, configuring a target bedtime, and completing a Health Connect pre-flight and permission grant for passive sleep monitoring. After onboarding, users can reconfigure their saved routine at any time through a dedicated edit flow that reuses the activity selection and sequencing screens.

**Module 2** (Gamified Nightly Engagement): A nightly execution layer that guides users step by step through their saved routine across dedicated activity screens, rewards routine completion with streak-tracked Dream Tokens spendable in the Sleep Shop, credits each morning's sleep quality with Growth Points that drive a virtual companion evolution mechanic, and supports social motivation through an opt-in private friends leaderboard where users connect by entering a friend's registered email address and view a ranked top-10 leaderboard of their accepted friends.

**Module 3** (Sleep Quality Monitoring): A passive sleep monitoring layer that reads the previous night's sleep data (including sleep duration, heart rate, and movement) from the paired Health Connect-compatible smartwatch during a morning sync and generates a nightly composite sleep quality score without requiring further user input during the sleep period. The score is computed as a provisional reading in the morning and finalized later the same day once the full night's data has arrived in Health Connect.

**Module 4** (Routine Auditing and Analytics): An automated feedback system that audits each night's routine completion status by assigning completed, missed, or pending verdicts with grace periods and applying the resulting streak consequences, and integrates smartwatch-captured sleep data into a visual analytics dashboard presenting a rolling seven-day detail view of sleep quality, routine completion, and bedtime adherence; a rolling thirty-day sleep-quality trend; and a plain-language insight comparing sleep quality on routine-completion nights versus non-completion nights, supporting the four-week evaluation of sleep-timing consistency improvement.

Noctra is explicitly not designed as a clinical sleep intervention. It does not diagnose or treat sleep disorders, does not provide medical advice, and does not restrict or lock smartphone use. The system is validated for Filipino college students enrolled in tertiary education only and is not intended for clinical populations, working professionals, adolescents below college age, or older adults.

## 1.3. Definitions and Acronyms

<table>
  <thead>
    <tr>
      <th>Term / Acronym</th>
      <th>Definition</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td>Noctra</td>
      <td>The proposed mobile pre-sleep routine assistant application developed for Filipino college students</td>
    </tr>
    <tr>
      <td>Sleep Onset Latency</td>
      <td>The amount of time it takes a person to transition from full wakefulness to sleep after lying down</td>
    </tr>
    <tr>
      <td>Wind-Down Routine</td>
      <td>A user-configured sequence of low-cognitive-load pre-sleep activities completed before the target bedtime to facilitate the transition from wakefulness to rest</td>
    </tr>
    <tr>
      <td>Target Bedtime</td>
      <td>The user's self-defined time at which they intend to fall asleep, configured during onboarding and used as the system's primary operational threshold</td>
    </tr>
    <tr>
      <td>Bedtime Adherence Rate (BAR)</td>
      <td>The primary evaluation metric of the system, defined as the proportion of nights in which the user falls asleep within 30 minutes of their configured target bedtime as detected by the paired smartwatch via Health Connect</td>
    </tr>
    <tr>
      <td>Pre-Bedtime Window</td>
      <td>The period leading up to the user's target bedtime in which the wind-down routine is performed; it opens at target bedtime minus the routine duration, announced by the nightly wind-down notification</td>
    </tr>
    <tr>
      <td>Cognitive Offloading</td>
      <td>The process of externalizing mental content (e.g., worries, tasks, thoughts) into a written or spoken form to reduce pre-sleep cognitive arousal</td>
    </tr>
    <tr>
      <td>Brain Dump</td>
      <td>A micro-journaling wind-down activity in Noctra that operationalizes cognitive offloading by prompting the user to write freely before sleep</td>
    </tr>
    <tr>
      <td>Localized Audioscapes</td>
      <td>Bundled offline audio files featuring locally familiar Philippine ambient soundscapes (e.g., provincial rain on a tin roof, dorm-room lo-fi with electric fan ambience) playable within the routine without network dependency</td>
    </tr>
    <tr>
      <td>Dream Tokens</td>
      <td>Short-term spendable digital currency in Noctra awarded immediately upon nightly routine completion and amplified by streak multipliers; spent in the Sleep Shop</td>
    </tr>
    <tr>
      <td>Growth Points (XP)</td>
      <td>Non-spendable long-term progression currency that accrues from routine completion and from the previous night's sleep quality score, driving the virtual companion's evolution stages</td>
    </tr>
    <tr>
      <td>Streak</td>
      <td>A consecutive count of nights on which the user completed their pre-sleep routine. A first missed night leaves the count intact behind a warning flag; a second consecutive missed night resets it to zero. Wherever the user's own streak is shown (routine home, completion overlay, Profile), an ⓘ opens the Streak Rules sheet, and the streak is marked "At risk" while the warning flag is set and the count is above zero.</td>
    </tr>
    <tr>
      <td>Streak Multiplier</td>
      <td>A bonus coefficient applied to the Dream Token award based on the user's current streak length, designed to reinforce sustained engagement</td>
    </tr>
    <tr>
      <td>Sleep Shop</td>
      <td>The in-app customization store accessible via CompanionFragment where users spend Dream Tokens on cosmetic items for their virtual companion</td>
    </tr>
    <tr>
      <td>Virtual Companion</td>
      <td>A culturally themed in-app animated character that evolves visually through multiple stages as the user accumulates Growth Points, intended to create emotional investment and sustain long-term engagement</td>
    </tr>
    <tr>
      <td>Companion Evolution</td>
      <td>The progression of the virtual companion through predefined XP milestone stages, triggered when the user's total Growth Points crosses a threshold defined by CompanionEvolutionUseCase</td>
    </tr>
        <tr>
      <td>Composite Sleep Quality Score</td>
      <td>A single nightly score from 0 to 100 computed by SleepQualityProcessingUseCase from three Health Connect-derived signals: Sleep Duration Score, Heart Rate Score, and Movement Score</td>
    </tr>
    <tr>
      <td>Sleep Duration Score</td>
      <td>A 0-100 sub-score measuring whether the user's sleep duration fell within the clinically recommended 7-9 hour range for college-aged adults</td>
    </tr>
    <tr>
      <td>Heart Rate Score</td>
      <td>A 0-100 sub-score measuring deviation of the user's average sleep-period heart rate from their personalized baseline, indicating physiological relaxation quality</td>
    </tr>
    <tr>
      <td>Movement Score</td>
      <td>A 0-100 sub-score derived from the count of wake-family stages (awake, awake in bed, out of bed) inside the sleep window as a proxy for physical restlessness and sleep fragmentation; null when the device exported no granular stages</td>
    </tr>
    <tr>
      <td>Personal HR Baseline</td>
      <td>The user's reference heart rate during sleep, computed by HrBaselineUseCase as a rolling median of the last seven nights that have valid heart rate data, activating from a single prior night; used as the reference point for Heart Rate Score calculation</td>
    </tr>
    <tr>
      <td>Partial Data Flag</td>
      <td>The is_partial_data boolean field in sleep_records, set to true while the night is still a provisional morning reading (the wake-up anchor window is open) and cleared by the afternoon finalization pass once the full night's data has arrived</td>
    </tr>
    <tr>
      <td>Weight Redistribution</td>
      <td>The process by which the composite score formula reallocates the weights of missing signals proportionally across available signals to ensure the composite always produces a valid 0-100 score</td>
    </tr>
    <tr>
      <td>Sleeptime Adherence Classification</td>
      <td>The per-night categorization produced by BedtimeAdherenceCalculator: ADHERENT (≤30 min delay), SLIGHT_DELAY (31-60 min), SIGNIFICANT_DELAY (&gt;60 min), or NO_DATA</td>
    </tr>
    <tr>
      <td>Relationship Insight</td>
      <td>A plain-language behavioral summary generated by InsightGenerationUseCase comparing the user's average composite sleep quality score on routine completion nights versus non-completion nights</td>
    </tr>
    <tr>
      <td>Health Connect</td>
      <td>Google's unified Android health data platform (androidx.health.connect.client) that aggregates health and fitness data from compatible smartwatches and fitness apps; used by Noctra to passively retrieve sleep session and heart rate data</td>
    </tr>
    <tr>
      <td>Health Connect-Compatible Smartwatch</td>
      <td>Any consumer-grade, non-Wear OS smartwatch that writes sleep and biometric data to the Android Health Connect platform through its paired brand health application. Compatible devices include but are not limited to Xiaomi Smart Band / Mi Band series (via Zepp), Fitbit devices (via Fitbit app), Huawei Band series (via Huawei Health), and Samsung Galaxy Fit series. Wear OS smartwatches - including Samsung Galaxy Watch 4 and above and Pixel Watch - are explicitly outside the supported scope for two reasons: Wear OS integration requires a separate watch-side companion application developed using the Wear OS Health Services API, which is outside the project scope; and Wear OS devices are priced significantly above the budget-realistic range for the target population of Filipino college students.</td>
    </tr>
    <tr>
      <td>SleepSessionRecord</td>
      <td>The Health Connect data type representing a recorded sleep session, containing sleep onset time, wake time, and duration</td>
    </tr>
    <tr>
      <td>HeartRateRecord</td>
      <td>The Health Connect data type containing timestamped heart rate measurements in beats per minute recorded during a specified time window</td>
    </tr>
    <tr>
      <td>MorningSyncWorker</td>
      <td>A WorkManager CoroutineWorker scheduled every 24 hours with an initial delay to 9:00 AM that retrieves the previous night's Health Connect data and computes the nightly composite sleep quality score</td>
    </tr>
    <tr>
      <td>WindDownNotificationReceiver</td>
      <td>The BroadcastReceiver that posts the nightly wind-down notification when its exact AlarmManager alarm fires, even with the app closed or the device dozing; WindDownNotificationScheduler registers the alarm for target bedtime minus the routine duration, and the receiver re-arms the next alarm, re-checks the routine window, and respects the user's in-app toggle</td>
    </tr>
    <tr>
      <td>MissedSessionCheckerWorker</td>
      <td>A WorkManager CoroutineWorker scheduled every 24 hours with an initial delay to 9:30 AM that detects whether the user failed to complete their routine the previous night and applies the miss penalty: a first miss raises a warning flag without resetting the streak, and a second consecutive miss resets it to zero; each run also re-arms the day's wind-down alarm</td>
    </tr>
    <tr>
      <td>MVVM</td>
      <td>Model-View-ViewModel - the architectural pattern used throughout Noctra, separating UI rendering (View), state management and orchestration (ViewModel), and data/domain logic (Model)</td>
    </tr>
    <tr>
      <td>Single-Activity Architecture</td>
      <td>The Android navigation pattern used by Noctra in which a single MainActivity hosts one NavHostFragment and all screens are implemented as Fragments navigated via the Navigation Component</td>
    </tr>
    <tr>
      <td>NavHostFragment</td>
      <td>The Android Navigation Component container embedded in MainActivity that manages the Fragment back stack and renders the currently active destination from nav_graph.xml</td>
    </tr>
    <tr>
      <td>Nested Navigation Graph</td>
      <td>A sub-graph within nav_graph.xml that groups related destinations - Noctra uses three: auth_graph, onboarding_graph, and main_graph</td>
    </tr>
    <tr>
      <td>navGraphViewModels</td>
      <td>A Kotlin delegate that scopes a ViewModel to a specific nested navigation graph's back stack entry, used in Noctra to share onboarding state across all four onboarding Fragments</td>
    </tr>
    <tr>
      <td>StateFlow</td>
      <td>A Kotlin Coroutines Flow type that holds and emits the current state value; used in Noctra for all UI state exposed from ViewModels to Fragments</td>
    </tr>
    <tr>
      <td>SharedFlow</td>
      <td>A Kotlin Coroutines Flow type used for one-shot events (navigation commands, error dialogs) that should not be re-emitted on configuration change</td>
    </tr>
    <tr>
      <td>WorkManager</td>
      <td>The Android Jetpack library used by Noctra to schedule and execute reliable background tasks (sleep synchronization, missed session auditing, and historical backfill) independent of app lifecycle state</td>
    </tr>
    <tr>
      <td>Supabase</td>
      <td>The open-source Backend-as-a-Service platform used as Noctra's cloud backend, providing Auth, PostgREST, and Realtime services</td>
    </tr>
    <tr>
      <td>Supabase Auth</td>
      <td>The Supabase service managing user registration, login, session tokens, and password reset for Noctra</td>
    </tr>
    <tr>
      <td>Supabase PostgREST</td>
      <td>The Supabase service providing auto-generated REST API access to the PostgreSQL database, used for all CRUD operations in Noctra</td>
    </tr>
    <tr>
      <td>Supabase Realtime</td>
      <td>The Supabase service that broadcasts PostgreSQL table change events to subscribed clients via WebSocket, used in Noctra to refresh the friends and leaderboard screens live when friendship rows change (requests and membership); leaderboard streak values arrive through manual refresh</td>
    </tr>
    <tr>
      <td>Friendship</td>
      <td>A mutual social connection between two users, established when a friend request transitions from PENDING to ACCEPTED. Both users appear on each other's Friends Leaderboard once the friendship is accepted.</td>
    </tr>
    <tr>
      <td>FriendRequest</td>
      <td>A directional social action initiated by one user (requester) toward another (receiver) by entering the receiver's registered email address. Has one of three states: PENDING, ACCEPTED, or DECLINED.</td>
    </tr>
    <tr>
      <td>Leaderboard Rank</td>
      <td>A user's position among their accepted friends, sorted primarily by current streak descending. Tiebreaker: the timestamp of the most recently completed routine session (most recent ranks higher).</td>
    </tr>
    <tr>
      <td>Row Level Security (RLS)</td>
      <td>A PostgreSQL security feature enforced through Supabase policies that limits which rows each authenticated user can read and write</td>
    </tr>
    <tr>
      <td>PostgREST</td>
      <td>The open-source REST API layer that Supabase uses to expose the PostgreSQL database; all Repository classes in Noctra interact with it via the Supabase Kotlin client</td>
    </tr>
    <tr>
      <td>Repository</td>
      <td>A Data Access Layer class in Noctra's MVVM architecture that abstracts all read and write operations for one data domain and exposes suspend functions and Flows to the Business Logic Layer</td>
    </tr>
    <tr>
      <td>Use Case</td>
      <td>A Business Logic Layer class in Noctra's MVVM architecture that encapsulates one discrete domain operation, invoked by ViewModels and invoking Repositories; has no Android framework dependencies</td>
    </tr>
    <tr>
      <td>ViewModel</td>
      <td>A Jetpack Architecture Component class that survives configuration changes, exposes UI state as StateFlow, and orchestrates Use Case invocations in response to user events</td>
    </tr>
    <tr>
      <td>Lottie</td>
      <td>An open-source animation library (com.airbnb.android.lottie) used in Noctra to render animated JSON-based companion character animations</td>
    </tr>
    <tr>
      <td>MPAndroidChart</td>
      <td>An open-source Android charting library used in Noctra's analytics dashboard to render the sleep quality line charts</td>
    </tr>
    <tr>
      <td>MediaPlayer</td>
      <td>The Android system API used in Noctra to play locally bundled audioscape files during routine execution without network dependency</td>
    </tr>
    <tr>
      <td>ItemTouchHelper</td>
      <td>An Android RecyclerView utility used in Noctra's routine sequence builder to enable drag-and-drop reordering of selected activities</td>
    </tr>
    <tr>
      <td>SharedPreferences</td>
      <td>The Android key-value persistence mechanism used by Noctra to store the Supabase auth session and PKCE code verifier on the device</td>
    </tr>
    <tr>
      <td>SDD</td>
      <td>Software Design Description - this document</td>
    </tr>
    <tr>
      <td>SRS</td>
      <td>Software Requirements Specification - the companion requirements document that defines what the system must do</td>
    </tr>
    <tr>
      <td>MVP</td>
      <td>Minimum Viable Product - the initial deployable version of Noctra demonstrating functional IPO behavior across all four modules</td>
    </tr>
    <tr>
      <td>UAT</td>
      <td>User Acceptance Testing - validation conducted with Filipino college students to confirm the system functions as intended within the local academic and cultural context</td>
    </tr>
    <tr>
      <td>IPO</td>
      <td>Input-Process-Output - the fundamental functional model used to evaluate whether the system correctly transforms user inputs and sensor data into meaningful outputs</td>
    </tr>
    <tr>
      <td>MCII</td>
      <td>Mental Contrasting with Implementation Intentions - an evidence-based self-regulation strategy referenced in the RRL (Valshtein et al., 2020); the theoretical basis for the Brain Dump and intention-setting activities in Noctra's wind-down routine</td>
    </tr>
    <tr>
      <td>SUS</td>
      <td>System Usability Scale - a validated ten-item questionnaire used to evaluate the perceived usability of Noctra during UAT</td>
    </tr>
    <tr>
      <td>RLS</td>
      <td>Row Level Security - see definition under Row Level Security above</td>
    </tr>
    <tr>
      <td>HR</td>
      <td>Heart Rate - used as shorthand throughout the SDD when referring to heart rate values, baseline computations, and Health Connect HeartRateRecord data</td>
    </tr>
    <tr>
      <td>XP</td>
      <td>Experience Points - used interchangeably with Growth Points throughout the SDD to refer to the non-spendable long-term progression currency in Noctra's gamification system</td>
    </tr>
  </tbody>
</table>

## 1.4. References

Valshtein, T. J., Oettingen, G., & Gollwitzer, P. M. (2020). Using mental contrasting with implementation intentions to reduce bedtime procrastination: Two randomised trials. Psychology & Health, 35(3), 275-301. https://doi.org/10.1080/08870446.2019.1652753

Hirshkowitz, M., Whiton, K., Albert, S. M., Alessi, C., Bruni, O., DonCarlos, L., Hazen, N., Herman, J., Katz, E. S., Kheirandish-Gozal, L., Neubauer, D. N., O'Donnell, A. E., Ohayon, M., Peever, J., Rawding, R., Sachdeva, R. C., Setters, B., Vitiello, M. V., Ware, J. C., & Adams Hillard, P. J. (2015). National Sleep Foundation's sleep time duration recommendations: Methodology and results summary. Sleep Health, 1(1), 40-43. https://doi.org/10.1016/j.sleh.2014.12.010

Taub, J. M., & Berger, R. J. (1976). The effects of changing the phase and duration of sleep. Journal of Experimental Psychology: Human Perception and Performance, 2(1), 30-41. https://doi.org/10.1037/0096-1523.2.1.30


# 2. Architectural Design

## 2.1. Overview

Noctra follows a **client-server architecture** organized into four distinct layers: the Presentation Layer, the Business Logic Layer, the Data Access Layer, and the Backend Layer. The system is a single-platform native Android application written entirely in Kotlin. There is no web client, desktop client, or companion watch application; all user interaction occurs through the Android mobile app. The backend is hosted entirely on Supabase, providing authentication, relational data persistence, and real-time data synchronization as managed cloud services.

The application adheres to the **MVVM (Model-View-ViewModel)** architectural pattern throughout all four modules. UI components observe state exposed by ViewModels. ViewModels orchestrate the UI: multi-step domain operations are delegated to Use Case classes, while straightforward reads and writes go directly to Repository classes. Use Case classes contain all domain logic and hold no dependency on Android framework classes, so business logic remains independently testable with standard JUnit.

All asynchronous operations are handled using **Kotlin Coroutines and StateFlow/SharedFlow**. Long-running background work is split across two schedulers: WorkManager runs four periodic workers covering sleep synchronization, missed-session auditing, and historical backfill (Section 2.6), while AlarmManager drives the once-daily wind-down notification alarm (also Section 2.6).

**Connectivity and offline behavior.** A process-wide `ConnectivityMonitor` publishes network state as a StateFlow from Application startup, and `NetworkObserver` provides synchronous checks. On cold start without connectivity, MainActivity hides the navigation host and shows a dedicated offline screen with a Retry button instead of initializing the navigation graph; individual screens overlay a no-internet view with their own retry action when their data load fails on a network error. Background work that requires data transfer declares an explicit network constraint so WorkManager defers it until connectivity returns.

## 2.2. Layer 1 - Presentation Layer

The Presentation Layer encompasses all UI components the user interacts with directly. It consists of a single host Activity, Fragments, and custom Views written in Kotlin using XML layouts. The layer is responsible exclusively for rendering state and capturing user input; it contains no business logic and performs no direct data operations.

**Single-Activity Architecture** Noctra is built on a single-Activity architecture. MainActivity serves as the sole host Activity for the entire application. It contains one NavHostFragment that occupies the full screen and is controlled by the Navigation Component using a centralized nav_graph.xml. All screens in the application (authentication, onboarding, routine execution, companion, leaderboard, and analytics) are implemented as Fragments and navigated through this single navigation graph. Beyond hosting the graph and toggling bottom navigation visibility, MainActivity is also responsible for app-level concerns: startup connectivity gating, stale-session cleanup, routine-resume prompts, wind-down alarm scheduling, notification permission requests, and the update check (Section 2.7).

**Navigation Structure** The navigation graph is organized into three nested graphs (defined across nav_graph.xml and onboarding_graph.xml) to maintain clarity and enforce flow boundaries:


nav_graph.xml
>> auth_graph (nested) ← Start destination if not logged in
>>>> LoginFragment ← Start destination of auth_graph
>>>> RegisterFragment
>>>> VerifyOtpFragment ← Launched from RegisterFragment and LoginFragment to confirm the email with a one-time code
>>>> ForgotPasswordFragment ← Launched from LoginFragment
>>>> PasswordResetConfirmationFragment ← Launched from ForgotPasswordFragment
>>>> ResetPasswordFragment ← Deep link destination (noctra://reset-password) for password reset emails
>>>> PasswordResetSuccessFragment ← Launched from ResetPasswordFragment
>> onboarding_graph (nested, defined in onboarding_graph.xml) ← Start destination if logged in but onboarding not completed
>>>> BedtimeConfigFragment ← Graph start destination
>>>> ActivityLibraryFragment
>>>> RoutineSequencingFragment
>>>> HealthGrantFragment ← Grant result advances to SetupInstructionsFragment
>>>> SetupInstructionsFragment ← Continue records step 5 and advances to OnboardingSummaryFragment
>>>> OnboardingSummaryFragment
>> main_graph (nested) ← Start destination if fully onboarded
>>>> CompanionFragment ← Bottom nav tab: Companion (start destination of main_graph)
>>>> RoutineHomeFragment ← Bottom nav tab: Routine
>>>> editActivityLibraryFragment ← Launched from RoutineHomeFragment (edit-mode reuse of ActivityLibraryFragment)
>>>> editRoutineSequencingFragment ← Launched from editActivityLibraryFragment (edit-mode reuse of RoutineSequencingFragment)
>>>> RoutineStartFragment ← Launched from RoutineHomeFragment, or via wind-down notification deep link
>>>> BreathingActivityFragment · AudioscapeActivityFragment · GratitudeJournalingActivityFragment · GenericTimerActivityFragment ← Launched from RoutineStartFragment according to the current activity type
>>>> TimesUpTransitionFragment ← Launched from an activity fragment when its timer expires mid-routine
>>>> RoutineCompletionOverlayFragment ← Final step of the routine; returns to CompanionFragment
>>>> AnalyticsDashboardFragment ← Bottom nav tab: Progress
>>>> UserProfileFragment ← Bottom nav tab: Profile
>>>> LeaderboardFragment ← Launched from UserProfileFragment
>>>> SocialFragment ← Launched from UserProfileFragment
>>>> FriendRequestsFragment ← Launched from SocialFragment
>>>> SettingsFragment ← Launched from CompanionFragment or UserProfileFragment
>>>> HealthSettingsFragment ← Launched from SettingsFragment

The start destination of nav_graph.xml is determined at runtime by MainActivity. After awaiting Supabase session initialization, MainActivity inflates the graph and selects the entry point: if there is no session, navigation begins at auth_graph; if the session exists but onboarding is incomplete, navigation begins at onboarding_graph with its internal start destination remapped to the user's stored onboarding_step (1 → ActivityLibrary, 2 → RoutineSequencing, 3 → HealthGrant, 4 → SetupInstructions, 5 → OnboardingSummary, otherwise BedtimeConfig), allowing a partially completed flow to resume exactly where it stopped. If fully onboarded, navigation begins at CompanionFragment within main_graph, and MainActivity additionally requests notification permission if needed, reschedules the wind-down alarm, and schedules the update check (Section 2.7).

The bottom navigation bar is visible only when the current destination is one of the four main tab roots (CompanionFragment, RoutineHomeFragment, AnalyticsDashboardFragment, UserProfileFragment). For all other destinations (including RoutineStartFragment, the activity fragments, LeaderboardFragment, SocialFragment, FriendRequestsFragment, SettingsFragment, and the edit-mode routine screens) the bottom bar is hidden. This is managed in MainActivity by observing the Navigation Component's currentBackStackEntry and checking the destination ID against a defined set of top-level destination IDs. In addition, an OnBackPressedCallback is enabled only on routine-locked destinations (the activity steps, the Time's Up transition, and the completion overlay), blocking system back navigation so a routine in progress cannot be exited inadvertently.

**Deep Links** The wind-down notification carries a deep-link PendingIntent generated via NavDeepLinkBuilder targeting RoutineStartFragment within main_graph, reconstructing the back stack so that Back returns the user through the routine home screen. Password reset emails carry the custom scheme noctra://reset-password, which resolves to ResetPasswordFragment; MainActivity handles the incoming intent (including the PKCE code exchange or implicit-flow tokens) and reports expired or already-used links as an explicit error message on the reset screen. No other notification types deep-link into the app in the current build.

**State Management** Each Fragment observes its corresponding ViewModel using viewLifecycleOwner to collect StateFlow emissions safely within the Fragment's view lifecycle. One-shot navigation and UI events are delivered through SharedFlow rather than StateFlow to prevent re-emission on configuration change. Onboarding ViewModels are scoped to the root navigation graph's back stack entry using by navGraphViewModels(R.id.nav_graph), allowing one OnboardingViewModel instance to be shared across every onboarding screen, including the edit-mode copies of the library and sequencing screens in main_graph, without persisting beyond the navigation flow. All other ViewModels are scoped to their Fragment. Custom Views encapsulate reusable rendering logic and communicate with their parent Fragment exclusively through callbacks or direct binding.

## 2.3. Layer 2 - Business Logic Layer

The Business Logic Layer contains all domain logic for Noctra's four modules. It is implemented as a set of **Use Case classes**, each a single-responsibility Kotlin class encapsulating one discrete operation. ViewModels invoke Use Cases for multi-step domain operations; Use Cases invoke Repositories. Use Case classes have no dependency on Android framework classes, making them fully unit-testable with standard JUnit.

The primary Use Case classes defined across the four modules are:

<table>
  <thead>
    <tr>
      <th>Use Case</th>
      <th>Module</th>
      <th>Responsibility</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td>RewardCalculationUseCase</td>
      <td>Module 2</td>
      <td>Computes Dream Tokens earned and the new streak value for a completed nightly routine session; routine completion no longer awards XP directly (XP is granted by the morning sleep-quality tier instead)</td>
    </tr>
    <tr>
      <td>CompanionEvolutionUseCase</td>
      <td>Module 2</td>
      <td>Determines companion evolution stage from total XP</td>
    </tr>
    <tr>
      <td>LeaderboardRankingUseCase</td>
      <td>Module 2</td>
      <td>Merges the user's own profile with their friend list, ranks entries by current streak descending (then most recent completion), and assigns rank numbers</td>
    </tr>
    <tr>
      <td>SleepQualityProcessingUseCase</td>
      <td>Module 3</td>
      <td>Computes the duration, heart-rate, and movement sub-scores plus the composite sleep quality score, redistributing the weight of any missing component rather than assuming it is perfect</td>
    </tr>
    <tr>
      <td>HrBaselineUseCase</td>
      <td>Module 3</td>
      <td>Learns the user's personal sleeping heart-rate baseline as a rolling median of prior nights with valid heart-rate data; returns no score when the baseline cannot be established</td>
    </tr>
    <tr>
      <td>BedtimeAdherenceCalculator</td>
      <td>Module 4</td>
      <td>Classifies each night's sleep onset as ADHERENT, SLIGHT_DELAY, SIGNIFICANT_DELAY, or NO_DATA relative to the target bedtime</td>
    </tr>
    <tr>
      <td>InsightGenerationUseCase</td>
      <td>Module 4</td>
      <td>Compares sleep quality on routine-completion nights against non-routine nights and returns a structured outcome plus the underlying numbers, rather than pre-written prose)</td>
    </tr>
    <tr>
      <td>ReconciliationAuditUseCase</td>
      <td>Module 4</td>
      <td>Central audit routine: iterates the audit window, syncs sleep data for each date, determines completion verdicts, and folds missed-session streak penalties</td>
    </tr>
    <tr>
      <td>AuditRangeProvider</td>
      <td>Module 4</td>
      <td>Identifies the window of dates that the Reconciliation Audit needs to review</td>
    </tr>
  </tbody>
</table>

ViewModels invoke Use Cases whenever domain rules are involved, but they also call Repository functions directly for simple reads and writes (loading a profile, saving a draft, refreshing the leaderboard). The invariant is that all decision-making logic lives in Use Cases or other pure domain classes, never in ViewModels or UI code.

## 2.4. Layer 3 - Data Access Layer

The Data Access Layer abstracts all data operations behind **Repository classes**. Each Repository is responsible for one data domain and exposes suspend functions and Flow-returning functions to the Use Case and ViewModel layers above it. The layer has no knowledge of UI state and no dependency on Android View classes.

Noctra does not implement a local Room database. Given that the MVP is designed to demonstrate functional IPO behavior on a stable network connection, all data persistence is handled directly through the Supabase Kotlin client. This simplifies the architecture by eliminating the dual local-cache-plus-remote-sync layer that Room would require. The only local persistence is two small SharedPreferences caches (routine resume state via RoutinePersistenceHelper, and cached wind-down preferences via NotificationPreferences), neither of which functions as a database. Network availability is assumed for the MVP deployment context.

The primary Repository classes and their corresponding data domains are:

<table>
  <thead>
    <tr>
      <th>Repository</th>
      <th>Data Domain</th>
      <th>Service Used</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td>AuthRepository</td>
      <td>Registration, login, email verification via one-time code, password reset, and session state</td>
      <td>Supabase Auth</td>
    </tr>
    <tr>
      <td>UserProfileRepository</td>
      <td>User profile, target bedtime, onboarding progress, equipped outfit, and draft values</td>
      <td>Supabase PostgREST</td>
    </tr>
    <tr>
      <td>RoutineRepository</td>
      <td>Routine configurations and activity library</td>
      <td>Supabase PostgREST</td>
    </tr>
    <tr>
      <td>RoutineSessionRepository</td>
      <td>Nightly session logs, brain dump entries</td>
      <td>Supabase PostgREST</td>
    </tr>
    <tr>
      <td>RewardLedgerRepository</td>
      <td>Reward ledger (tokens, XP, streak), streak-change lines, and audit anchor rows</td>
      <td>Supabase PostgREST</td>
    </tr>
    <tr>
      <td>ShopRepository</td>
      <td>Available shop items, item metadata, and pricing configurations</td>
      <td>Supabase PostgREST</td>
    </tr>
    <tr>
      <td>InventoryRepository</td>
      <td>User-owned outfits; the equipped outfit is stored as a single column on user_profiles</td>
      <td>Supabase PostgREST</td>
    </tr>
    <tr>
      <td>SleepRecordRepository</td>
      <td>Nightly sleep quality records</td>
      <td>Supabase PostgREST</td>
    </tr>
    <tr>
      <td>FriendshipRepository</td>
      <td>Friend list, friend requests, leaderboard ranking, encouragement reactions, plus Realtime channel subscription helpers</td>
      <td>Supabase PostgREST (+ Realtime helpers)</td>
    </tr>
    <tr>
      <td>AppLogRepository</td>
      <td>Fire-and-forget application activity/event logging; every write ignores its own failure so logging errors cannot affect the feature being logged</td>
      <td>Supabase PostgREST</td>
    </tr>
    <tr>
      <td>SleepSyncManager</td>
      <td>Health Connect queries, wake-up anchor windowing, sleep aggregation, and idempotent sleep-record upsert</td>
      <td>Health Connect API</td>
    </tr>
  </tbody>
</table>

SleepSyncManager is architecturally positioned at this layer despite not being a Supabase repository; it acts as a data source adapter, translating Health Connect records into aggregated sleep results that SleepQualityProcessingUseCase scores and SleepRecordRepository persists. The current build performs no client-invoked RPC calls: all writes are ordinary PostgREST table operations, with atomicity for outfit equipping handled by a server-side trigger (Section 2.5).

## 2.5. Layer 4 - Backend Layer (Supabase)

The backend is hosted entirely on Supabase and consists of three services that the application uses.

**Supabase Auth** Manages user registration, login, session tokens, email verification, and password reset flows. The Android client uses the Supabase Kotlin client library's auth module. Registration signs the user up and immediately creates the corresponding user_profiles row via PostgREST and sets their display name; the client then verifies the six-digit code emailed to the user (with resend support), and an unverified login attempt routes to VerifyOtpFragment rather than failing. Password reset emails redirect to the custom scheme noctra://reset-password, handled by MainActivity through the PKCE flow (code exchange on arrival, with explicit error reporting for expired or consumed links). Session state is persisted and restored automatically by the Supabase client's built-in session manager (auto-load/auto-save against app-private storage) and refreshed by the client on expiry.

**Supabase PostgREST (PostgreSQL)** The primary data store for all application data. All tables defined in the Detailed Design are hosted in a single PostgreSQL database accessed via Supabase's auto-generated REST API. Row Level Security (RLS) policies are applied to all tables to ensure users can only read and write their own data. The client performs no RPC calls in this build; multi-row consistency is delegated to the database; for example, the server-side function equip_default_outfit(), attached to user_profiles via an on_profile_created trigger, equips the default outfit the moment a profile row is created.

**Supabase Realtime** Infrastructure for push-style updates exists in FriendshipRepository: it defines channels keyed per user (friendships:{userId} and leaderboard:{friendIds}) and consumes public-schema change events as Kotlin Flows via postgresChangeFlow. In the current build these channels support manual refresh semantics: social and leaderboard screens reload on pull-to-refresh and on resume, and event-driven social push notifications are not part of this build.


## 2.6. Background Processing and Scheduling

Background processing uses two schedulers. WorkManager runs the four periodic workers responsible for sleep synchronization and history auditing, for which a delay of minutes is acceptable and survival across reboots takes precedence over exact timing. AlarmManager drives the wind-down notification and the morning missing-data notification, both time-critical daily alarms that must fire near an exact minute even in Doze mode, which periodic WorkManager work cannot guarantee.

All four workers are registered in NoctraApplication.onCreate as unique periodic work (24-hour period with an initial delay computed to the target local time) under ExistingPeriodicWorkPolicy.KEEP, so repeated app launches never duplicate or reset an already-scheduled chain.

<table>
  <thead>
    <tr>
      <th>Worker</th>
      <th>Schedule</th>
      <th>Network Constraint</th>
      <th>Responsibility</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td>MorningSyncWorker</td>
      <td>Daily, initial delay to 09:00</td>
      <td>None</td>
      <td>Provisional sync of last night's sleep (yesterday's session date) from Health Connect so the morning recap popup has data to show; the wake-up anchor window is still open, so the record is written with is_partial_data = true for later finalization</td>
    </tr>
    <tr>
      <td>MissedSessionCheckerWorker</td>
      <td>Daily, initial delay to 09:30</td>
      <td>CONNECTED</td>
      <td>Audits yesterday's routine: writes MISSED session rows and applies streak penalties, then reschedules the wind-down alarm for the new day</td>
    </tr>
    <tr>
      <td>SleepFinalizationWorker</td>
      <td>Daily, initial delay to 17:00</td>
      <td>None</td>
      <td>Final sync pass that overwrites the provisional sleep record after the wake-up anchor window closes at 16:00, producing the finalized scores used by analytics</td>
    </tr>
    <tr>
      <td>AuditBackfillWorker</td>
      <td>Daily, initial delay to 22:00</td>
      <td>CONNECTED</td>
      <td>Backfills routine history older than the 14-day cap of the open-path audit, in chunks of at most 30 days using a persisted per-user cursor; row-writing only and idempotent throughout</td>
    </tr>
  </tbody>
</table>

The workers contain no domain logic: all aggregation, scoring, and auditing logic lives in SleepSyncManager and the Module 4 use cases they invoke, so the same logic runs identically from the worker, from the app-open reconciliation path, and from manual refresh.

**Wind-down alarm chain (AlarmManager)** The wind-down notification is delivered through a three-component chain rather than WorkManager:

1. **WindDownNotificationScheduler** computes the trigger instant as the routine window opening (target bedtime minus the active routine's total duration) and sets an exact alarm with setExactAndAllowWhileIdle (degrading to a non-exact alarm on Android 12+ when the exact-alarm permission has been denied). It reads bedtime and routine duration from a local cache first (NotificationPreferences) and only falls back to the network, then applies a one-notification-per-app-day guard so a same-day bedtime change cannot produce a second notification. It is rescheduled at onboarding completion, after an Edit Routine save, at a bedtime or wind-down toggle change in Settings, on every cold open of MainActivity, at the morning checker run, and after each delivery itself. FR-1.3 regression tests cover the window and trigger times, including bedtimes around midnight, and the 2 AM app-day rule behind the guard.
2. **WindDownNotificationReceiver** fires even when the app is closed or the phone is in Doze mode. It stamps the day as delivered, schedules the next alarm, respects the user's in-app toggle, and re-checks the routine window against fresh profile and routine data; a late-firing alarm outside the window is suppressed rather than delivered. It then posts the notification.
3. **BootReceiver** reschedules the alarm after a device reboot, so the chain survives restarts.

**Morning missing-data notification (AlarmManager)** A second AlarmManager chain delivers a morning notification when sleep data for last night is missing, directing the user to open Gadgetbridge to sync. It fires once per app-day on the CHANNEL_MORNING channel ("Morning Sleep Score"):

1. **MorningNotificationScheduler** provides `handleSyncResult(Context, SyncResult)` as a single shared entry point for all sync outcomes (`Synced`, `NoData`, `PermissionDenied`, `HealthConnectUnavailable`, `Failed`). It computes the trigger instant as 09:00 local time, sets an exact alarm with `setExactAndAllowWhileIdle`, and applies a one-notification-per-app-day guard (`NotificationPreferences`).
2. **MorningNotificationReceiver**, **MorningSyncWorker**, **DebugMorningNotificationTrigger**, **AnalyticsViewModel**, and **CompanionViewModel** all delegate their sync outcomes through `MorningNotificationScheduler.handleSyncResult()`, ensuring notification state and in-app dashboard/recap state never disagree (AC 6: cancels on `Synced`, posts on `NoData` if enabled and guard passes, and withholds otherwise).

The notification is posted to the CHANNEL_MORNING channel with a deep-link PendingIntent targeting the analytics dashboard (Section 4.1). Permission handling: POST_NOTIFICATIONS is requested on first cold open after onboarding when wind-down or morning score is enabled, and the SCHEDULE_EXACT_ALARM system prompt is offered from onboarding completion, Settings, and MainActivity where the platform requires it.

The notification is posted to the dedicated wind-down channel with a deep-link PendingIntent targeting RoutineStartFragment (Section 2.1). The morning missing-data notification is posted to CHANNEL_MORNING ("Morning Sleep Score") with a deep-link PendingIntent targeting the analytics dashboard. Two notification channels (wind-down reminders and morning sleep score) are registered at application startup; the morning recap itself is shown in-app as a popup rather than posted as a notification. Permission handling is distributed across the flow: POST_NOTIFICATIONS is requested on first cold open after onboarding when wind-down is enabled, and the SCHEDULE_EXACT_ALARM system prompt is offered from onboarding completion, Settings, and MainActivity where the platform requires it.

## 2.7. Application Update Mechanism

Noctra is distributed outside the Play Store, so the application includes a self-update pipeline implemented by three components in the update package. The check runs on every cold open, but only for fully onboarded users; it never appears over the authentication or onboarding flows.

**UpdateChecker** queries the GitHub Releases API (api.github.com/repos/IcedLattay/Noctra/releases/latest), parses the release payload with Kotlin Serialization, and selects the newest APK asset plus its optional companion checksum asset (Noctra-X.Y.apk.sha256). It returns one of three results: Available (a version newer than the installed one), UpToDate, or Failed. The check runs a few seconds after launch so it does not compete with startup navigation, waits while another dialog is on screen (up to 30 seconds), and treats every failure mode (offline, DNS, timeout, malformed payload) identically and silently: a GitHub outage never produces a user-visible message.

**Deferral while a routine runs (FR-2.4).** No update check, offer or install prompt appears while a routine session is actively running; this is the one place where §2.7 depends on §2.1 session state, a genuine structure change (UpdateChecker's caller and UpdateFlowDialogFragment now depend on routine state). The rule is a single pure function, UpdateGate.isWithheld, fed by RoutineViewModel.updatesWithheld, which is true while the live session is InProgress (including Warm Shower with the user outside Noctra) or while the resume dialog is being offered or on screen. A session suspended after 5 to 60 minutes away (FR-2.2) is therefore deferred only while its resume dialog is waiting for an answer, not afterwards. It is deliberately not RoutinePersistenceHelper.hasActiveSession() alone: that only says a resume cache exists, which is also true on a cold start, while the resume dialog is up, and after "Not Now". Deferral therefore ends on completion, on either 60-minute expiry, on process termination, and when the resume dialog is dismissed with "Not Now"; "Resume" makes it apply again. The resume dialog wins: an update that becomes due while it is up waits until it is dismissed, and the two never stack. MainActivity's update check waits on the gate before making any request to GitHub and again before showing anything, and UpdateChecker itself stays stateless. The DownloadManager transfer is not deferred, because a background download harms nothing and only the install prompt terminates the process.

**Install survival (FR-2.5).** An update installed during a routine loses nothing. Installing the APK ends the app's process, but the resume cache is SharedPreferences stored on disk, so it is still there when the new version starts, and the routine session row on the server is not touched by the install. No code reacts to a version change or clears state on the first launch after an update, and nothing in the update package reads or writes the resume cache. The new process therefore treats the session exactly as it would after any other process death: it offers the exact step if the user was away under 5 minutes, offers Step 1 with the reason line between 5 and 60 minutes, and treats the session as expired at 60 minutes or more (no dialog; the routine home explains why). This adds no new machinery; it is covered by the regression test UpdateInstallRegressionTest (all nine cache fields survive, including the routine's step count so the dialog's N is unchanged and the quick mode flag so a Quick session is still Quick after the update, whether the user was inside Noctra or away, the Warm Shower case survives, and a guard fails if version-change logic or an update-package write to the cache is ever added). The parts a unit test cannot show, that the real file survives an install, that the resume dialog appears, and that the server row stays PENDING, are checked by a manual device test.

**UpdateFlowDialogFragment** implements the update dialog as a DialogFragment with a five-state machine: OFFER (version details, update / later), DOWNLOADING (progress), VERIFYING (brief checksum check), PERMISSION (install-unknown-apps grant), and ERROR. It is a DialogFragment rather than a plain AlertDialog so the flow survives configuration changes, and it persists the current download id and version so a dismissed dialog can re-attach to an in-flight or finished download instead of restarting it. Button visibility and labels are state-driven; there are no interactive buttons during DOWNLOADING and VERIFYING. FR-2.4: the dialog observes RoutineViewModel.updatesWithheld and is barred from OFFER and PERMISSION (and from handing the APK to the installer) while a session is actively running. A dialog created in that window dismisses immediately, and one on screen when a routine starts is dismissed rather than stacked; the download keeps running in DownloadManager. On a gate dismissal it reports through the Fragment Result API so MainActivity re-runs the check once the deferral clears, which re-attaches to the download or goes straight to verification.

**UpdateInstaller** performs the download and installation. Downloads go through Android's system DownloadManager, which survives the app being backgrounded, resumes dropped connections, and queues on flaky networks, into the app-specific external files directory (no storage permission required). After download it verifies SHA-256 against the release's checksum asset under the following degradation rules: a missing checksum asset or an unfetchable checksum skips verification (release without published checksum), while a mismatch deletes the download and raises an error state. On success the APK is handed to the system package installer (the app holds REQUEST_INSTALL_PACKAGES). Installation is not silent; the user confirms through the dialog, and no update is installed without that confirmation.

## 2.8. Android System Services and Libraries

The following Android system services and third-party libraries are used across the application in addition to the Supabase backend:

<table>
  <thead>
    <tr>
      <th>Service / Library</th>
      <th>Purpose</th>
      <th>Used In</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td>Health Connect (androidx.health.connect.client)</td>
      <td>Reads sleep session and heart-rate records from Health Connect-compatible devices and wearables</td>
      <td>Module 3</td>
    </tr>
    <tr>
      <td>WorkManager (androidx.work)</td>
      <td>Schedules and executes the four periodic workers for sleep sync, missed-session auditing, and history backfill</td>
      <td>Modules 3, 4</td>
    </tr>
    <tr>
      <td>AlarmManager</td>
      <td>Delivers the time-critical daily wind-down alarm (exact, Doze-aware) via the scheduler/receiver chain</td>
      <td>Module 2</td>
    </tr>
    <tr>
      <td>Navigation Component (androidx.navigation)</td>
      <td>Manages all in-app navigation, back stack, and notification deep links within the single-Activity architecture</td>
      <td>All modules</td>
    </tr>
    <tr>
      <td>NotificationManager</td>
      <td>Delivers the wind-down reminder notification; the wind-down and morning-sleep-score channels are registered at app startup</td>
      <td>Module 2</td>
    </tr>
    <tr>
      <td>MediaPlayer</td>
      <td>Plays locally bundled audioscape files during routine execution and the transition chime at Time's Up</td>
      <td>Module 2</td>
    </tr>
    <tr>
      <td>MPAndroidChart</td>
      <td>Renders the line and bar charts on the analytics dashboard</td>
      <td>Module 4</td>
    </tr>
    <tr>
      <td>Lottie (com.airbnb.android:lottie)</td>
      <td>Renders animated companion character and UI micro-animations</td>
      <td>Module 2</td>
    </tr>
    <tr>
      <td>System DownloadManager</td>
      <td>Downloads update APKs with background survival, resume, and retry for the in-app updater</td>
      <td>Update mechanism (Section 2.7)</td>
    </tr>
    <tr>
      <td>Kotlin Coroutines + Flow</td>
      <td>Handles all asynchronous operations and reactive UI state across all layers</td>
      <td>All modules</td>
    </tr>
    <tr>
      <td>Kotlin Serialization</td>
      <td>Serializes domain models for Supabase PostgREST and parses GitHub release metadata during update checks</td>
      <td>All modules, update mechanism</td>
    </tr>
    <tr>
      <td>ItemTouchHelper</td>
      <td>Enables drag-and-drop reordering in the routine sequence builder (onboarding and edit mode)</td>
      <td>Module 1</td>
    </tr>
  </tbody>
</table>

## 2.9. System Block Diagram Description

This section describes the Noctra system block diagram. It specifies the diagram's information content: every component to draw, the exact text to label it with, the group each component belongs to, and the relationships between groups. The drawer is free to arrange and style the diagram as they see fit.

The diagram has one purpose: to show the parts of the system and how they relate at architecture level. Detailed interaction (which worker calls which repository, which repository uses which Supabase service) is deliberately not drawn here; it is specified in Sections 2.6 and 2.7 and in the transaction designs of Section 3.

### Groups

The diagram contains eight groups: four layers and four supporting groups.

- **Layer 1 - Presentation**: MainActivity / NavHostFragment, the Navigation Component, Fragments, and Custom Views.
- **Layer 2 - Business Logic**: ViewModels and Use Cases.
- **Layer 3 - Data Access**: Repositories, SleepSyncManager, and the local SharedPreferences caches.
- **Layer 4 - Backend (Supabase)**: Supabase Auth, Supabase PostgREST, and Supabase Realtime.
- **Supporting group - Background Processing**: the four WorkManager workers and the AlarmManager wind-down chain (scheduler, receiver, boot receiver).
- **Supporting group - Application Update Mechanism**: UpdateChecker, UpdateFlowDialogFragment, and UpdateInstaller.
- **Supporting group - External Systems**: Health Connect and the GitHub Releases API.
- **Supporting group - Android System Services and Libraries**: platform services and third-party libraries used across the application.

The word "layer" is reserved for the four stacked groups: a layer is a position in the system's stack with defined neighbors, and invocation flows between adjacent layers. The four supporting groups are not stack positions. External Systems sit outside the application; Background Processing enters the stack from outside it; the Application Update Mechanism and the System Services and Libraries cut across layers rather than sitting between them.

Three conventions hold across the diagram:

1. Within the stack, invocation flows downward: Fragments dispatch user events to ViewModels, ViewModels invoke Use Cases, Use Cases and ViewModels call Repositories, and Repositories call Supabase services. State flows upward: ViewModels expose Kotlin StateFlow and SharedFlow streams that Fragments collect. No component in a lower layer calls upward.
2. Background workers are scheduled entry points into Layers 2 and 3 that bypass the Presentation Layer entirely.
3. Every drawn relationship is one plain arrow. The arrowhead points at the component or group receiving the interaction, and each arrow carries a text label stating what is exchanged. No line styles, dash patterns, or colors are used to distinguish relationship types.

### Elements

The Exact label column gives the text to draw inside each box. A slash separates the box's title line from the detail lines beneath it. Boxes may be split into sub-elements (for example one Fragments box, or one box per group of repositories) at the drawer's discretion as long as every listed component is present and labeled.

<table>
  <thead>
    <tr>
      <th>Element</th>
      <th>Exact label</th>
      <th>Group</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td>Diagram title</td>
      <td>Noctra - System Architecture Block Diagram</td>
      <td>Title</td>
    </tr>
    <tr>
      <td>MainActivity</td>
      <td>MainActivity / NavHostFragment; single-activity host; startup routing; offline gating</td>
      <td>Layer 1 - Presentation</td>
    </tr>
    <tr>
      <td>Navigation Component</td>
      <td>Navigation Component / nav_graph.xml + onboarding_graph.xml</td>
      <td>Layer 1 - Presentation</td>
    </tr>
    <tr>
      <td>Fragments</td>
      <td>Fragments / Auth · Onboarding · Routine · Companion · Progress · Profile · Social · Settings</td>
      <td>Layer 1 - Presentation</td>
    </tr>
    <tr>
      <td>Custom Views</td>
      <td>Custom Views / SleepTrendChart · BedtimeAdherenceChart · RoutineCompletionRow · PasswordStrengthIndicator · Waveform · ShleepyAvatar</td>
      <td>Layer 1 - Presentation</td>
    </tr>
    <tr>
      <td>ViewModels</td>
      <td>ViewModels / State holders + event orchestration</td>
      <td>Layer 2 - Business Logic</td>
    </tr>
    <tr>
      <td>Use Cases</td>
      <td>Use Cases / RewardCalculation · CompanionEvolution · LeaderboardRanking · SleepQualityProcessing · HrBaseline · BedtimeAdherence · InsightGeneration · ReconciliationAudit · AuditRangeProvider</td>
      <td>Layer 2 - Business Logic</td>
    </tr>
    <tr>
      <td>Repositories</td>
      <td>Repositories / Auth · UserProfile · Routine · RoutineSession · RewardLedger · Shop · Inventory · SleepRecord · Friendship · AppLog</td>
      <td>Layer 3 - Data Access</td>
    </tr>
    <tr>
      <td>SleepSyncManager</td>
      <td>SleepSyncManager / Health Connect adapter; aggregation; idempotent upsert</td>
      <td>Layer 3 - Data Access (adapter for an external system)</td>
    </tr>
    <tr>
      <td>Local caches</td>
      <td>Local SharedPreferences Caches / RoutinePersistenceHelper (resume state) · NotificationPreferences (wind-down cache)</td>
      <td>Layer 3 - Data Access</td>
    </tr>
    <tr>
      <td>Supabase Auth</td>
      <td>Supabase Auth / Sign-up · sign-in · OTP verification · password reset</td>
      <td>Layer 4 - Backend (Supabase)</td>
    </tr>
    <tr>
      <td>Supabase PostgREST</td>
      <td>Supabase PostgREST / PostgreSQL; all table CRUD; RLS policies; equip_default_outfit() trigger</td>
      <td>Layer 4 - Backend (Supabase)</td>
    </tr>
    <tr>
      <td>Supabase Realtime</td>
      <td>Supabase Realtime / Change-event channels; manual refresh in current build</td>
      <td>Layer 4 - Backend (Supabase)</td>
    </tr>
    <tr>
      <td>WorkManager workers</td>
      <td>MorningSyncWorker / Daily 09:00; provisional sleep sync (is_partial_data = true)</td>
      <td>Supporting group - Background Processing</td>
    </tr>
    <tr>
      <td></td>
      <td>MissedSessionCheckerWorker / Daily 09:30; network required; missed-session audit</td>
      <td>Supporting group - Background Processing</td>
    </tr>
    <tr>
      <td></td>
      <td>SleepFinalizationWorker / Daily 17:00; finalize sleep record</td>
      <td>Supporting group - Background Processing</td>
    </tr>
    <tr>
      <td></td>
      <td>AuditBackfillWorker / Daily 22:00; network required; history backfill</td>
      <td>Supporting group - Background Processing</td>
    </tr>
    <tr>
      <td>WindDownNotificationScheduler</td>
      <td>WindDownNotificationScheduler / Trigger = target bedtime - total routine duration; one notification per app-day</td>
      <td>Supporting group - Background Processing (AlarmManager wind-down chain)</td>
    </tr>
    <tr>
      <td>WindDownNotificationReceiver</td>
      <td>WindDownNotificationReceiver / Window re-check; suppresses late alarms; posts notification</td>
      <td>Supporting group - Background Processing (AlarmManager wind-down chain)</td>
    </tr>
    <tr>
      <td>BootReceiver</td>
      <td>BootReceiver / Reschedules wind-down alarm after reboot</td>
      <td>Supporting group - Background Processing (AlarmManager wind-down chain)</td>
    </tr>
    <tr>
      <td>UpdateChecker</td>
      <td>UpdateChecker / GitHub latest-release query; Available · UpToDate · Failed</td>
      <td>Supporting group - Application Update Mechanism</td>
    </tr>
    <tr>
      <td>UpdateFlowDialogFragment</td>
      <td>UpdateFlowDialogFragment / OFFER &gt; DOWNLOADING &gt; VERIFYING &gt; PERMISSION &gt; ERROR</td>
      <td>Supporting group - Application Update Mechanism</td>
    </tr>
    <tr>
      <td>UpdateInstaller</td>
      <td>UpdateInstaller / DownloadManager download; SHA-256 verification; package installer</td>
      <td>Supporting group - Application Update Mechanism</td>
    </tr>
    <tr>
      <td>Health Connect</td>
      <td>Health Connect / SleepSessionRecord · HeartRateRecord from paired smartwatch</td>
      <td>Supporting group - External Systems</td>
    </tr>
    <tr>
      <td>GitHub Releases API</td>
      <td>GitHub Releases API / Release metadata · APK asset · .sha256 asset</td>
      <td>Supporting group - External Systems</td>
    </tr>
    <tr>
      <td>Android system services</td>
      <td>Android System Services / NotificationManager · DownloadManager · MediaPlayer</td>
      <td>Supporting group - Android System Services and Libraries</td>
    </tr>
    <tr>
      <td>Kotlin libraries</td>
      <td>Kotlin Libraries / Coroutines + Flow · Kotlin Serialization · Lottie · MPAndroidChart · ItemTouchHelper</td>
      <td>Supporting group - Android System Services and Libraries</td>
    </tr>
  </tbody>
</table>

### Connectors

Eight relationships are drawn, all as plain arrows. The arrowhead points at the receiver of the interaction; the label states what is exchanged. No other relationships are drawn on the diagram.

Arrows connect group containers rather than individual component boxes. Where a row names a member in parentheses, that member is the participating component inside the group; the arrow still starts or ends at the group boundary. The only arrows that touch a component box are those whose counterpart is an external system or API: the Data Access arrow ends at Health Connect, and the Application Update Mechanism arrow ends at the GitHub Releases API.

<table>
  <thead>
    <tr>
      <th>From → To</th>
      <th>Label</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td>Presentation (Fragments) → Business Logic (ViewModels)</td>
      <td>dispatch user events</td>
    </tr>
    <tr>
      <td>Business Logic (ViewModels) → Presentation (Fragments)</td>
      <td>StateFlow / SharedFlow state emissions</td>
    </tr>
    <tr>
      <td>Business Logic (Use Cases, ViewModels) → Data Access</td>
      <td>read/write domain data</td>
    </tr>
    <tr>
      <td>Data Access → Backend (Supabase)</td>
      <td>HTTPS calls to Auth, PostgREST, and Realtime</td>
    </tr>
    <tr>
      <td>Data Access (SleepSyncManager) → Health Connect</td>
      <td>read sleep + heart-rate records</td>
    </tr>
    <tr>
      <td>Background Processing → Business Logic and Data Access</td>
      <td>scheduled entry points; bypass the Presentation Layer</td>
    </tr>
    <tr>
      <td>Presentation (MainActivity) → Application Update Mechanism</td>
      <td>cold-open check; fully onboarded users only; silent on failure</td>
    </tr>
    <tr>
      <td>Application Update Mechanism → GitHub Releases API</td>
      <td>fetch release metadata; download APK + checksum assets</td>
    </tr>
  </tbody>
</table>

The Android System Services and Libraries group has no connector; its label states that it is used by all layers.

### Legend

Each of the eight groups gets its own color family so groups are visually distinct; exact colors are the drawer's choice, provided the legend matches the diagram. Group boundaries may be drawn as containers around their members or implied by color and proximity.

There is one connector style: a plain arrow with a filled arrowhead at the receiving end. Every arrow is labeled with the interaction it carries, so no other visual distinction between relationships is needed.

### Diagram Notes

- **No decision nodes.** The diagram contains no diamond-shaped decision symbols and no explicit yes/no branches; all branching behavior is internal to the boxes and described in Section 3.
- The Presentation Layer never calls into external systems directly; every external interaction passes through Layer 2 or Layer 3.
- The wind-down notification is the only notification the application posts; the morning sleep recap is an in-app popup inside the Fragments component, not a notification.
- Supabase Realtime is part of the Backend group. Its channels exist in the current build but screens refresh manually; no event-driven push notifications exist.
- The client performs no RPC calls and uses no Supabase Storage; outfit equipping is atomic via the equip_default_outfit() database trigger, noted inside the PostgREST label.
- Health Connect reads only sleep session and heart-rate records; no steps record exists in the current build.
- Excluded from the diagram: debug-only components and the external admin dashboard, which is not part of the Android application.

# 3. Detailed Design

## Module 1 - Onboarding & Routine Configuration

### 1.1 Authentication and Account Setup

- User Interface Design

<!-- UI Mockups -->

  Mockup scope: Login, Register, Verify OTP, Forgot Password, Reset Link Sent, Create New Password, Reset Success.

- Front-end component(s)

  - MainActivity

    - The sole host Activity and the entry point for this transaction. On launch it installs the splash screen, passes any incoming intent to the Supabase deep-link handler, checks connectivity with NetworkObserver and shows the offline retry view when there is no connection, then awaits Supabase session initialization and selects the navigation graph's start destination: no session routes to auth_graph; a session with incomplete onboarding routes to onboarding_graph with its internal start destination remapped to the stored onboarding_step; a fully onboarded session routes to main_graph and additionally requests the notification permission if wind-down is enabled, reschedules the wind-down alarm, and schedules the update check (Sections 2.6 and 2.7). It handles password-recovery deep links arriving on noctra://reset-password, supporting both PKCE code links, which are exchanged for a session, and implicit fragment links; a link that arrives without a usable token stores a friendly explanation in PendingDeepLinkError for ResetPasswordFragment to display. Bottom navigation visibility is driven by a destination-changed listener that shows the bar only on the four tab root destinations (CompanionFragment, RoutineHomeFragment, AnalyticsDashboardFragment, UserProfileFragment).

    - Type: Activity (Kotlin), Navigation Component with NavHostFragment

  - RegisterFragment

    - Renders the registration form: display name, email, password, and confirm password, each pushing its value into the shared AuthViewModel StateFlows through text watchers. Inline validation messages appear per field once it has been edited: display name of at least 2 characters, valid email format, password of at least 8 characters, and a matching confirmation. The Create Account button is enabled only while the ViewModel's formIsValid is true. The password strength indicator fades in while the password field holds focus and fades out on blur. On success the fragment navigates to VerifyOtpFragment passing the email with auto_resend set to false, since registration already triggered the first code, then resets the ViewModel state so returning to the screen does not re-navigate.

    - Type: Fragment (Kotlin)

  - LoginFragment

    - Renders the login form with email and password fields and a password visibility toggle. The Sign In button is enabled only when both fields are non-empty. Observes AuthViewModel.authState: on Success it routes to main_graph when onboardingCompleted is true and to onboarding_graph otherwise; on UnverifiedEmail it navigates to VerifyOtpFragment with the email and an auto_resend flag so a fresh code is requested; on Error it shows the mapped message in inline error text. Hosts the navigation links to RegisterFragment and ForgotPasswordFragment.

    - Type: Fragment (Kotlin)

  - ForgotPasswordFragment

    - Displayed when the user taps the Forgot Password link on LoginFragment. Renders a single email input field with a brief instructional label and a Send Reset Link button that is enabled only once the entry matches a valid email format. On submission, invokes AuthViewModel.sendPasswordReset(email) and navigates to PasswordResetConfirmationFragment when the state reports PasswordResetSent. A Back to Login button returns to LoginFragment without submitting.

    - Type: Fragment (Kotlin)

  - PasswordResetConfirmationFragment

    - A static confirmation screen displayed after the password reset email has been sent. Displays a confirmation illustration, a heading ("Check your email"), and a message informing the user that a reset link was sent to their email address. Hosts a single Back to Login button that pops the stack back to LoginFragment. No data is loaded and no further interaction is required on this screen.

    - Type: Fragment (Kotlin)

  - VerifyOtpFragment

    - Renders six one-digit input boxes for the emailed verification code. Each box advances focus to the next box on entry and back on erase or backspace, and the Verify button is enabled once six digits are entered. On OtpVerified it navigates to the onboarding graph, since a newly verified account has not completed onboarding. A resend button sits behind a 60-second countdown; arriving from the unverified-login path automatically requests a fresh code first. The Back button pops the stack or returns to LoginFragment when the stack is empty.

    - Type: Fragment (Kotlin)

  - ResetPasswordFragment

    - The destination of the noctra://reset-password recovery deep link. Renders new-password and confirm-password fields with visibility toggles; the Reset Password button is enabled only when the new password is at least 8 characters and both fields match. On first display it consumes any message stashed by the deep-link handler in PendingDeepLinkError and shows it, covering recovery links that arrived expired, already used, or broken. On PasswordUpdated it navigates to PasswordResetSuccessFragment.

    - Type: Fragment (Kotlin)

  - PasswordResetSuccessFragment

    - A static success screen displayed after the password change. Its single button navigates to LoginFragment and clears the back stack so the reset flow cannot be walked backwards.

    - Type: Fragment (Kotlin)

  - PasswordStrengthIndicatorView

    - A custom LinearLayout of three colored segments and a text label, rendered below the password field on the registration screen. setStrength() maps the PasswordStrength enum to segment states: EMPTY colors all segments gray with no label; WEAK colors the first segment red; FAIR colors two segments orange; STRONG colors all three segments green, each with a matching text label. RegisterFragment drives it from the AuthViewModel.passwordStrength flow.

    - Type: Custom View (Kotlin)

- Back-end components(s)

  - AuthViewModel

    - The single ViewModel shared by every auth screen, obtained per fragment through viewModels() so each screen holds its own instance over shared repositories. Exposes displayName, email, password, and confirmPassword as MutableStateFlow fields; passwordStrength as the password mapped through PasswordStrengthEvaluator; and formIsValid as a combine of all four fields requiring a display name of at least 2 characters, a valid email format, a password of at least 8 characters, and a matching confirmation. Operations are signIn, signUp, sendPasswordReset, resendVerificationCode, verifyOtp, updatePassword, resetState, and setError for surfacing deep-link failures. Every result is exposed through authState: StateFlow<AuthState>, where AuthState is a sealed class of Idle, Loading, PasswordResetSent, PasswordUpdated, OtpVerified, VerificationCodeSent, UnverifiedEmail(email), Success(onboardingCompleted), and Error(message). signIn additionally reads the profile after a successful login so Success carries the onboarding status used for routing.

    - Type: ViewModel (Kotlin)

  - AuthRepository

    - Wraps the Supabase Auth client. login() signs in with the Email provider. register() signs up, then initializes the profile through UserProfileRepository.getOrCreateProfile, stores the display name and email on it, and writes the account_created row to the admin log. resetPassword() calls resetPasswordForEmail with the noctra://reset-password redirect so the recovery link re-enters the app. verifyOtp() redeems a six-digit code; when the type is SIGNUP it also stamps is_email_verified on the profile and logs the email_verified event. sendVerificationEmail() resends the SIGNUP code, updatePassword() updates the authenticated user's password, signOut() ends the session, and sessionStatus() exposes the Supabase session status as a Flow.

    - Type: Repository (Kotlin), Supabase Auth client

  - UserProfileRepository

    - Owns the user_profiles table. For this transaction, getOrCreateProfile loads the row for the given user id and creates it when absent, seeding created_at explicitly so the database default still applies, and inserts the user's initial reward_ledger row in the same call; updateDisplayName, updateEmail, and updateEmailVerificationStatus apply the registration and verification writes. Its remaining methods (bedtime, onboarding progress, draft persistence) belong to transactions 1.2 and 1.3.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - PasswordStrengthEvaluator

    - A pure utility class. evaluate() returns WEAK for passwords shorter than 8 characters. Otherwise it awards one point each for containing a digit, containing a non-alphanumeric character, and reaching 12 characters, then maps a score of 2 or more to STRONG, 1 to FAIR, and 0 to WEAK. AuthViewModel recomputes it on every password change through the passwordStrength flow.

    - Type: Utility class (Kotlin)

  - AuthErrorMapper

    - Converts exceptions raised by the Supabase Auth calls into short user-facing messages shown as the screens' inline error text, with per-operation fallback wording for registration, login, reset, verification, and password update failures.

    - Type: Utility class (Kotlin)

  - AppLogRepository

    - Appends rows to the app_log admin feed. In this transaction it records account_created at registration and email_verified after a SIGNUP code is redeemed, resolving the user's display name at write time.

    - Type: Repository (Kotlin), Supabase PostgREST client

- Object-Oriented Components

  - Class Diagram

    Summary: The transaction spans the single navigation host, seven auth fragments, and a custom password strength view in the interface layer, over a shared AuthViewModel that owns all form state and navigation-relevant results. AuthViewModel delegates Supabase Auth work to AuthRepository, onboarding reads to UserProfileRepository, and strength scoring to PasswordStrengthEvaluator, mapping failures through AuthErrorMapper. AuthRepository seeds profile rows through UserProfileRepository and writes feed rows through AppLogRepository. MainActivity owns recovery deep-link decoding and shares its notices with ResetPasswordFragment through PendingDeepLinkError.

    Boxes list the stereotype, the attributes a diagram should show, and the methods the flows below call. Relationships use standard UML notation: a filled diamond at the owner end for composition, a solid line with an open arrowhead for association, and a dashed line with an open arrowhead for dependency; every arrow is labelled with its relationship. MainActivity's callbacks for out-of-scope tooling are omitted, and its routine-recovery and wind-down methods belong to Sections 2.1 and 2.6.

    Classes:

    - MainActivity

      Stereotype: `<<Activity>>`

      Role: Sole activity. Installs the splash screen, processes incoming intents, checks connectivity with an offline retry view, awaits session initialization, and selects the start destination. Owns the noctra://reset-password recovery link handling.

      Methods:

      - `+ onCreate()`
      - `+ checkConnectivityAndInit()`
      - `+ showOfflineUI()` / `+ hideOfflineUI()`
      - `+ handleDeeplinks(intent: Intent?)`
      - `+ onNewIntent(intent: Intent?)`
      - `+ checkOnboardingStatus(navController: NavController, bottomNav: BottomNavigationView)`
      - `+ requestNotificationPermissionIfNeeded()`
      - `+ requestAlarmPermissionIfNeeded()`
      - `+ scheduleUpdateCheck()`

    - LoginFragment

      Stereotype: `<<Fragment>>`

      Role: Login form. Observes AuthViewModel and routes Success to main_graph or onboarding_graph by onboardingCompleted, UnverifiedEmail to VerifyOtpFragment with auto_resend set, and Error to inline text. Hosts the links to registration and password recovery.

      Methods:

      - `+ onViewCreated()`
      - `- setupInputs()`
      - `- setupListeners()`
      - `- observeViewModel()`
      - `- updateButtonState(isValid: Boolean)`
      - `- handleAuthState(state: AuthState)`

    - RegisterFragment

      Stereotype: `<<Fragment>>`

      Role: Registration form with per-field inline validation. Pushes its four fields into the shared AuthViewModel, drives the strength indicator while the password field holds focus, and on Success navigates to VerifyOtpFragment with the email and auto_resend set to false, then resets the ViewModel state so returning does not re-navigate.

      Methods:

      - `+ onViewCreated()`
      - `- observeViewModel()`
      - `- handleAuthState(state: AuthState)`

    - VerifyOtpFragment

      Stereotype: `<<Fragment>>`

      Role: Six-box email code entry with a 60-second resend countdown. Arriving from the unverified-login path requests a fresh code first. On OtpVerified it navigates to the onboarding graph with auth_graph popped.

      Methods:

      - `+ onViewCreated()`
      - `- startResendTimer()`
      - `- setupOtpInputs()`
      - `- setupListeners()`
      - `- getOtpCode(): String`
      - `- updateVerifyButtonState()`
      - `- observeViewModel()`

    - ForgotPasswordFragment

      Stereotype: `<<Fragment>>`

      Role: Single email field with format validation. Calls sendPasswordReset and navigates to the confirmation screen on PasswordResetSent; a Back to Login button returns without submitting.

      Methods:

      - `+ onViewCreated()`
      - `- setupListeners()`
      - `- observeViewModel()`

    - PasswordResetConfirmationFragment

      Stereotype: `<<Fragment>>`

      Role: Static "Check your email" screen after the reset email is sent. Its button pops the stack back to LoginFragment. No data is loaded.

    - ResetPasswordFragment

      Stereotype: `<<Fragment>>`

      Role: Destination of the noctra://reset-password deep link. Validates a new password of at least 8 characters with a matching confirmation, consumes any notice left in PendingDeepLinkError on first display, and navigates to the success screen on PasswordUpdated.

      Methods:

      - `+ onViewCreated()`
      - `- setupInputs()`
      - `- setupListeners()`
      - `- togglePasswordVisibility(editText: EditText)`
      - `- observeViewModel()`
      - `- updateValidationUI()`
      - `- handleAuthState(state: AuthState)`

    - PasswordResetSuccessFragment

      Stereotype: `<<Fragment>>`

      Role: Static success screen after the password change. Its single button navigates to LoginFragment and clears the back stack.

    - PasswordStrengthIndicatorView

      Stereotype: `<<Custom View>>`

      Role: Three colored segments and a label rendered below the registration password field. setStrength() maps the PasswordStrength enum: EMPTY colors all segments gray with no label, WEAK the first segment red, FAIR two segments orange, STRONG all three segments green.

      Methods:

      - `+ setStrength(strength: PasswordStrength)`

    - AuthViewModel

      Stereotype: `<<ViewModel>>`

      Role: One instance per auth screen, obtained through viewModels(). Holds every form field, derives validity and strength reactively, runs the single auth operation for each screen, and exposes every result as authState. signIn reads the profile after login so Success carries the onboarding status used for routing.

      Attributes:

      - `+ displayName, email, password, confirmPassword: MutableStateFlow<String>`
      - `+ authState: StateFlow<AuthState>`
      - `+ passwordStrength: StateFlow<PasswordStrength>`
      - `+ formIsValid: StateFlow<Boolean>`

      Methods:

      - `+ signIn(email: String, pass: String)`
      - `+ signUp()`
      - `+ sendPasswordReset(email: String)`
      - `+ resendVerificationCode(email: String)`
      - `+ verifyOtp(email: String, token: String)`
      - `+ updatePassword(newPassword: String)`
      - `+ resetState()`
      - `+ setError(message: String)`

    - AuthState (nested in AuthViewModel)

      Stereotype: `<<sealed class>>`

      Members: Idle, Loading, PasswordResetSent, PasswordUpdated, OtpVerified, VerificationCodeSent, UnverifiedEmail(email), Success(onboardingCompleted), Error(message).

    - AuthRepository

      Stereotype: `<<Repository>>`

      Role: Wraps the Supabase Auth client. register() also seeds the profile and writes the account_created feed row; a SIGNUP verifyOtp() also stamps is_email_verified and writes email_verified.

      Methods:

      - `+ login(email: String, pass: String)`
      - `+ register(email: String, pass: String, displayName: String)`
      - `+ resetPassword(email: String)`
      - `+ signOut()`
      - `+ updatePassword(newPassword: String)`
      - `+ verifyOtp(email: String, token: String, type: OtpType.Email)`
      - `+ sendVerificationEmail(email: String)`
      - `+ sessionStatus(): Flow<SessionStatus>`

    - UserProfileRepository

      Stereotype: `<<Repository>>`

      Role: Owns the user_profiles table. In this transaction it seeds and updates the registration profile and stamps email verification. Its bedtime, onboarding progress, and draft methods belong to Sections 1.2 and 1.3.

      Methods:

      - `+ getOrCreateProfile(userId: String): Profile`
      - `+ updateDisplayName(userId: String, name: String)`
      - `+ updateEmail(userId: String, email: String)`
      - `+ updateEmailVerificationStatus(userId: String, verified: Boolean)`

    - PasswordStrengthEvaluator

      Stereotype: `<<Utility>>`

      Role: Pure scoring function used by the AuthViewModel passwordStrength flow.

      Methods:

      - `+ evaluate(password: String): PasswordStrength`

    - AuthErrorMapper

      Stereotype: `<<Utility>>`

      Role: Converts Supabase Auth exceptions into short user-facing messages, with per-operation fallback wording.

      Methods:

      - `+ userMessage(throwable: Throwable, fallback: String): String`

    - AppLogRepository

      Stereotype: `<<Repository>>`

      Role: Appends rows to the app_log feed; in this transaction account_created and email_verified, resolving the display name at write time.

      Methods:

      - `+ logWith(userId: String, runType: String, eventDetail: String, vararg extra: Pair<String, String>)`
      - `+ displayNameOf(userId: String): String`

    - PendingDeepLinkError

      Stereotype: `<<object>>`

      Role: Shared holder for a recovery-link notice. MainActivity writes the reason a link failed or clears it when a live link arrives; ResetPasswordFragment consumes the message on first display.

      Attributes:

      - `+ message: String?`

      Methods:

      - `+ consume(): String?`

    - Supabase Auth client

      Stereotype: `<<external>>`

      Role: Supabase GoTrue client reached through SupabaseClient.client.auth. External to the app's class model; drawn as a boundary box.

      Methods used here:

      - `signInWith(Email)`, `signUpWith(Email)`, `resetPasswordForEmail()`, `verifyEmailOtp()`, `resendEmail()`, `updateUser()`, `exchangeCodeForSession()`, `currentUserOrNull()`, `sessionStatus`

    Not included: EmailVerificationSuccessFragment exists in the source tree but is unreachable from any navigation destination; the verification stamp lives in AuthRepository.verifyOtp.

    Relationships:

    - `MainActivity → each auth fragment`: association (solid open arrow), hosts. The fragments are destinations of auth_graph inside the activity's NavHost.
    - `each auth fragment → AuthViewModel`: dependency (dashed open arrow), observes. Each screen holds its own instance through viewModels(); no fragment reads the data layer directly.
    - `RegisterFragment → PasswordStrengthIndicatorView`: composition (filled diamond at RegisterFragment), contains. The view sits below the password field and is driven from passwordStrength.
    - `AuthViewModel → AuthState`: association (solid open arrow), contains. AuthState is declared inside AuthViewModel and reaches every screen as the authState flow.
    - `AuthViewModel → AuthRepository`: dependency (dashed open arrow), delegates. Constructs it and calls login, register, resetPassword, sendVerificationEmail, verifyOtp, and updatePassword.
    - `AuthViewModel → UserProfileRepository`: dependency (dashed open arrow), delegates. Constructs it and reads the profile after login for onboardingCompleted.
    - `AuthViewModel → PasswordStrengthEvaluator`: dependency (dashed open arrow), delegates. Maps password changes through evaluate().
    - `AuthViewModel → AuthErrorMapper`: dependency (dashed open arrow), invokes userMessage() for every caught failure.
    - `AuthViewModel → Supabase Auth client`: dependency (dashed open arrow), reads currentUserOrNull() for the post-login profile lookup.
    - `AuthRepository → Supabase Auth client`: dependency (dashed open arrow), invokes all session, signup, reset, OTP, and password operations.
    - `AuthRepository → UserProfileRepository`: dependency (dashed open arrow), invokes getOrCreateProfile, updateDisplayName, updateEmail, and updateEmailVerificationStatus during register and verifyOtp.
    - `AuthRepository → AppLogRepository`: dependency (dashed open arrow), invokes logWith for account_created and email_verified.
    - `MainActivity → Supabase Auth client`: dependency (dashed open arrow), invokes exchangeCodeForSession for PKCE recovery links.
    - `MainActivity → PendingDeepLinkError`: association (solid open arrow), stores the deep-link failure reason or clears it on a live link.
    - `ResetPasswordFragment → PendingDeepLinkError`: dependency (dashed open arrow), invokes consume() to surface the stashed notice.

  - Sequence Diagram

    Summary: Seven flows cover this transaction: cold-start routing, registration, code verification, login, password recovery request, recovery link arrival, and create new password. Participants are listed in left-to-right order, and each flow draws only the subset its steps use. Solid arrows are calls, dashed arrows are returns; bracketed text marks a branch condition.

    Participants (left to right): User, MainActivity, PendingDeepLinkError, Supabase Auth client, LoginFragment, RegisterFragment, VerifyOtpFragment, ForgotPasswordFragment, PasswordResetConfirmationFragment, ResetPasswordFragment, PasswordResetSuccessFragment, PasswordStrengthIndicatorView, AuthViewModel, AuthRepository, UserProfileRepository, PasswordStrengthEvaluator, AuthErrorMapper, AppLogRepository.

    Flow 1: Cold-start routing

    1. User → MainActivity: open the app; onCreate installs the splash screen.
    2. MainActivity → MainActivity: handleDeeplinks() processes any incoming intent.
    3. MainActivity → MainActivity: checkConnectivityAndInit() checks connectivity; offline shows the retry view (showOfflineUI) and waits.
    4. MainActivity → Supabase Auth client: await session initialization.
    5. MainActivity → MainActivity: checkOnboardingStatus() picks the start destination: no session routes to auth_graph; a session with incomplete onboarding routes to onboarding_graph with its start destination remapped to the stored onboarding_step; a fully onboarded session routes to main_graph.
    6. MainActivity → MainActivity: on the main_graph route, requestNotificationPermissionIfNeeded() when wind-down is enabled, the wind-down alarm is rescheduled, and scheduleUpdateCheck() runs.

    Flow 2: Registration

    1. User → RegisterFragment: fill display name, email, password, and confirm password; text watchers push each value into AuthViewModel.
    2. AuthViewModel → PasswordStrengthEvaluator: evaluate(password) recomputes passwordStrength on every change.
    3. RegisterFragment → PasswordStrengthIndicatorView: setStrength(passwordStrength) while the password field holds focus.
    4. RegisterFragment → AuthViewModel: formIsValid gates the Create Account button; tap calls signUp().
    5. AuthViewModel → AuthRepository: register(email, password, displayName).
    6. AuthRepository → Supabase Auth client: signUpWith(Email); the first verification code is emailed.
    7. AuthRepository → UserProfileRepository: getOrCreateProfile(userId), updateDisplayName(userId, displayName), updateEmail(userId, email).
    8. AuthRepository → AppLogRepository: logWith(account_created).
    9. AuthRepository → AuthViewModel: return; authState becomes Success(false).
    10. RegisterFragment → VerifyOtpFragment: navigate with the email and auto_resend set to false, then AuthViewModel.resetState().
    Branch, failure: any of steps 5 to 8 throws, AuthErrorMapper.userMessage() maps it and authState becomes Error(message); RegisterFragment shows the inline message.

    Flow 3: Code verification

    1. User → VerifyOtpFragment: enter six digits; getOtpCode() assembles the code and updateVerifyButtonState() enables Verify.
    2. VerifyOtpFragment → AuthViewModel: verifyOtp(email, token).
    3. AuthViewModel → AuthRepository: verifyOtp(email, token, SIGNUP).
    4. AuthRepository → Supabase Auth client: verifyEmailOtp(SIGNUP, email, token).
    5. AuthRepository → UserProfileRepository: updateEmailVerificationStatus(userId, true) from the session the OTP just created.
    6. AuthRepository → AppLogRepository: logWith(email_verified).
    7. AuthViewModel → VerifyOtpFragment: authState becomes OtpVerified; navigate to onboarding_graph with auth_graph popped.
    Branch, resend: startResendTimer() starts the 60-second countdown; the tap calls AuthViewModel.resendVerificationCode(), which reaches Supabase Auth client.resendEmail(SIGNUP) through AuthRepository.sendVerificationEmail(); authState becomes VerificationCodeSent and the countdown restarts.
    Branch, auto_resend: arrival from the unverified-login path requests a fresh code on entry before the countdown starts.
    Branch, failure: any of steps 3 to 4 throws, AuthErrorMapper.userMessage() maps it and the inline message shows the invalid or expired code wording.

    Flow 4: Login

    1. User → LoginFragment: enter email and password; updateButtonState() enables Sign In when both are non-empty.
    2. LoginFragment → AuthViewModel: signIn(email, pass).
    3. AuthViewModel → AuthRepository: login(email, pass).
    4. AuthRepository → Supabase Auth client: signInWith(Email); the session and refresh token are stored.
    5. AuthViewModel → Supabase Auth client: currentUserOrNull() for the user id.
    6. AuthViewModel → UserProfileRepository: getOrCreateProfile(userId) for onboardingCompleted.
    7. AuthViewModel → LoginFragment: authState becomes Success(onboardingCompleted).
    8. LoginFragment → LoginFragment: onboarding complete navigates to main_graph, otherwise to onboarding_graph; auth_graph is popped in both cases.
    Branch, unconfirmed email: the failure message reports Email not confirmed, authState becomes UnverifiedEmail(email), and LoginFragment navigates to VerifyOtpFragment with auto_resend set, which requests a fresh code on arrival.
    Branch, other failure: AuthErrorMapper.userMessage() maps it and the inline message shows.

    Flow 5: Password recovery request

    1. User → ForgotPasswordFragment: enter a valid email; tap Send Reset Link calls AuthViewModel.sendPasswordReset(email).
    2. AuthViewModel → AuthRepository: resetPassword(email).
    3. AuthRepository → Supabase Auth client: resetPasswordForEmail(email, redirectUrl noctra://reset-password).
    4. AuthViewModel → ForgotPasswordFragment: authState becomes PasswordResetSent; navigate to PasswordResetConfirmationFragment.
    5. User → PasswordResetConfirmationFragment: Back to Login pops the stack; no data is loaded.
    Branch, failure: step 3 throws, AuthErrorMapper.userMessage() maps it and the inline message shows.

    Flow 6: Recovery link arrival

    1. User → MainActivity: tap the emailed noctra://reset-password link; onNewIntent() passes it to handleDeeplinks().
    Branch, PKCE code link with a code parameter: MainActivity clears PendingDeepLinkError so a live link supersedes an earlier failure, then calls Supabase Auth client.exchangeCodeForSession(code); success establishes the session, failure stores the expired or already used notice.
    Branch, implicit fragment link: MainActivity clears PendingDeepLinkError or stores the error reason reported in the fragment, then navigates to resetPasswordFragment through the nav-graph deep link.
    2. MainActivity → MainActivity: with a session, route by onboarding state as in Flow 1; the reset destination renders.

    Flow 7: Create new password

    1. User → ResetPasswordFragment: open the screen; onViewCreated consumes PendingDeepLinkError.consume() and shows any stashed message.
    2. User → ResetPasswordFragment: enter new and confirm passwords; updateValidationUI() enables Reset Password at 8 characters with a match.
    3. ResetPasswordFragment → AuthViewModel: updatePassword(newPassword).
    4. AuthViewModel → AuthRepository: updatePassword(newPassword).
    5. AuthRepository → Supabase Auth client: updateUser { password }.
    6. AuthViewModel → ResetPasswordFragment: authState becomes PasswordUpdated.
    7. ResetPasswordFragment → PasswordResetSuccessFragment: navigate with auth_graph popped.
    8. User → PasswordResetSuccessFragment: tap the button, which navigates to LoginFragment with the back stack cleared.
    Branch, failure: step 5 throws, AuthErrorMapper.userMessage() maps it and the inline message shows the failed update wording.

- Data Design

  - ERD or Schema

    Diagram title: ERD - Module 1.1: Authentication and Account Setup

    <table>
        <thead>
            <tr>
                <th colspan="3">user_profiles</th>
            </tr>
        </thead>
        <tbody>
            <tr>
                <td>PK</td>
                <td><u>user_id</u></td>
                <td>TEXT</td>
            </tr>
            <tr>
                <td></td>
                <td>display_name</td>
                <td>TEXT (default 'Sleepyhead')</td>
            </tr>
            <tr>
                <td></td>
                <td>email</td>
                <td>TEXT (nullable)</td>
            </tr>
            <tr>
                <td></td>
                <td>is_email_verified</td>
                <td>BOOLEAN</td>
            </tr>
            <tr>
                <td></td>
                <td>onboarding_completed</td>
                <td>BOOLEAN</td>
            </tr>
            <tr>
                <td></td>
                <td>onboarding_step</td>
                <td>INTEGER</td>
            </tr>
            <tr>
                <td></td>
                <td>onboarding_completed_at</td>
                <td>TIMESTAMPTZ (nullable)</td>
            </tr>
            <tr>
                <td></td>
                <td>created_at</td>
                <td>TIMESTAMPTZ (default now())</td>
            </tr>
            <tr>
                <td></td>
                <td>updated_at</td>
                <td>TIMESTAMP</td>
            </tr>
        </tbody>
    </table>

    <br>

    <table>
        <thead>
            <tr>
                <th colspan="3">app_log</th>
            </tr>
        </thead>
        <tbody>
            <tr>
                <td>PK</td>
                <td><u>id</u></td>
                <td>UUID (default gen_random_uuid())</td>
            </tr>
            <tr>
                <td></td>
                <td>user_id</td>
                <td>UUID</td>
            </tr>
            <tr>
                <td></td>
                <td>run_type</td>
                <td>TEXT</td>
            </tr>
            <tr>
                <td></td>
                <td>event_detail</td>
                <td>TEXT</td>
            </tr>
            <tr>
                <td></td>
                <td>event_date</td>
                <td>DATE</td>
            </tr>
            <tr>
                <td></td>
                <td>event_time</td>
                <td>TIME</td>
            </tr>
            <tr>
                <td></td>
                <td>details</td>
                <td>JSONB</td>
            </tr>
            <tr>
                <td></td>
                <td>created_at</td>
                <td>TIMESTAMPTZ</td>
            </tr>
            <tr>
                <td></td>
                <td>parent_id</td>
                <td>UUID</td>
            </tr>
        </tbody>
    </table>

  - Two rows are created alongside the profile on first sign-in: the initial `reward_ledger` row (`user_id`, `last_updated`) and the `account_created` row in `app_log`, followed by the `email_verified` row once the OTP is redeemed. The `user_profiles` columns not shown above are `target_bedtime`, `draft_bedtime`, `draft_activity_ids`, and `outfit_equipped`, written by transactions 1.2, 1.4, and 2.2; the legacy `health_connect_granted` and `hr_baseline_bpm` columns are no longer written by the app. `app_log` declares no foreign keys: `user_id` carries the owning user's profile id, and `parent_id` nests an entry beneath the entry it belongs to.

### 1.2 Routine Configuration and Layout Setup

- User Interface Design

<!-- UI mockups -->

  Mockup scope: Set Your Bedtime, Choose Activities, Arrange Routine, You're All Set, Edit Activities, Edit Order, bedtime picker sheet.

- Front-end component(s)

  - BedtimeConfigFragment

    - First step of the onboarding flow. Displays the target bedtime on a card (default 22:00); tapping the card opens BedtimePickerBottomSheet and the picked time is written back to the card. A hint card clarifies that the chosen time is when the user wants to be asleep, not when the routine starts. On entry it restores the saved draft once per ViewModel lifetime (fresh-process resume); normal back navigation reuses the in-memory state. Continue stores the bedtime in OnboardingViewModel, records onboarding step 1, saves the draft, and navigates to ActivityLibraryFragment; it stays enabled at all times because a default bedtime always exists.

    - Type: Fragment (Kotlin)

  - ActivityLibraryFragment

    - Second onboarding step, and also the entry screen of the Edit Routine flow in main_graph (editMode=true) and the read-only preview flow (previewMode). Renders every activity_library entry in a two-column GridLayoutManager RecyclerView whose last card spans the full row when the item count is odd. Each card shows the label and illustration; tapping toggles the selection through OnboardingViewModel.toggleActivity, which allows one to three activities. Selected cards get a highlighted stroke and a check badge; cards are never click-blocked, so once three are chosen a tap on an unselected card shows a visible "max reached" snackbar instead of doing nothing. A live banner reports the selection progress ("choose 1–3") and switches to a max-reached message at three. The info button on a card opens ActivityInfoDialogFragment. Continue is disabled until at least one activity is selected (one to three enable it), then copies the selection into the ordered list (confirmSelectionAndProceed), records onboarding step 2 and the draft (onboarding mode only), and navigates to RoutineSequencingFragment. An inline error text is shown if the library fetch fails. In onboarding mode the back button is hidden to keep the flow one-way; in edit mode a back button and the system back-press callback both cancel the edit by discarding the ViewModel's edit state and popping back. Edit mode first preloads the active routine and the profile's bedtime into the ViewModel; preview mode hides Continue so no write path is reachable.

    - Type: Fragment (Kotlin), RecyclerView with DiffUtil ListAdapter

  - ActivityGridAdapter

    - ListAdapter that renders a single activity card: label, illustration, and check badge. bind() applies the selected stroke and check badge. Cards are always clickable; when three activities are already chosen, a tap on an unselected card still reaches toggleActivity, which raises the visible "max reached" message rather than being silently blocked.

    - Type: RecyclerView ListAdapter (Kotlin)

  - ActivitySelectionRules

    - The single place that defines how many activities a routine may have: at least one and at most three. It decides whether a count is a savable routine, whether the cap has been reached, and what a toggle does: remove an already selected activity, add a new one when there is room, or leave the list unchanged and report that the cap was hit so the screen can say so. OnboardingViewModel.toggleActivity, the Choose Activities banner and Continue guard, and the Arrange Routine Confirm guard all read it, so the limit is not repeated across screens. Pure Kotlin with no Android types, so it can be unit tested on the JVM.

    - Type: Singleton object (Kotlin), pure logic

  - RoutineSequencingFragment

    - Third onboarding step, and the second screen of the Edit Routine flow. Renders the ordered activities in a vertical RecyclerView: step number, label, duration, and illustration per row, with move up and move down chevron buttons and a long-press drag gesture (ItemTouchHelper) for reordering. Every reorder calls OnboardingViewModel.reorderActivities; the ViewModel flow re-submits the list so DiffUtil animates the move, and the drag is clamped to stay inside the list. Tapping a row's duration opens a single-choice picker that lists only that activity's own duration options (from ActivityDurationOptions), for example "Standard · 10 cycles (3 min)"; there is no free-text or number input. The picked option goes to OnboardingViewModel.setDuration, and the row and the total update at once. The total routine duration is displayed below the list. Confirm is enabled whenever the list holds one to three activities (it is disabled only if every activity has been removed). The Confirm button behaves by mode: in onboarding it records step 3 and the draft, then navigates to the Grant Permissions screen; in edit mode it invokes OnboardingViewModel.saveEditedRoutine, ignores further taps while saving, shows a toast on failure, and on success stores the new total in the local notification cache, re-registers the wind-down alarm so it moves to target bedtime minus the new total, and pops back to RoutineHomeFragment, which re-reads the saved routine on resume. Preview mode hides Confirm and loads the active routine read-only.

    - Type: Fragment (Kotlin), RecyclerView with ItemTouchHelper

  - RoutineSequencingAdapter

    - ListAdapter rendering one sequencing row: the step number, illustration, label, and duration, with move up and move down chevron buttons that commit every move through the onMove callback so DiffUtil animates it. The duration line shows the picked option and its minutes, so a row reads like "Slow-Paced Breathing · Standard (3 min)". For an activity that has options, the duration line is tappable and reports the tap through the onDurationTap callback.

    - Type: RecyclerView ListAdapter (Kotlin)

  - SetupInstructionsFragment

    - Generic setup instruction screen (FR-5.2): one static step list for every user with no brand branching — three steps shown as white cards with round pale-purple number badges (1, 2, 3): install your watch's companion app, pair your watch with your companion app over Bluetooth, turn on Health Connect export in the companion app — shown after the health permission grant. Header displays "Setup Sleep Capturing" with a "Step 5 of 6" label (display only; the stored step is unchanged and Continue still records step 5). The intro is plain text, no dark card. Step 2 carries a helper line ("Some watches need an extra step to pair.") and a purple bold link ("View setup instructions →"); a footer above Continue reads "Need more help?" plus a bold purple "Help Center" — both links navigate to the Help Center home (helpCenterFragment) in either presentation, onboarding or settings mode: helpCenterFragment is a child of main_graph inside the single root nav_graph, so the destination resolves from the onboarding copy of the screen too, with no MainActivity change, and system back returns to this screen with the onboarding step untouched (the links only push a destination; they never record or skip a step). The Step 2 link carries a TODO(❓) to retarget to the Gadgetbridge "How do I start sleep data capturing?" article once that article exists. Icons, the STEP pills, and the old Bluetooth deep link are gone. The screen offers only a Continue button: no skip control on it and no watch-brand picker. It is registered in onboarding_graph, where Continue records onboarding step 5 through OnboardingViewModel.updateStep and opens the summary, and in nav_graph, where Health Settings opens it in settings mode: Continue then only returns to Settings and records no step. HealthEducationFragment and SkipHealthBottomSheet were retired in FR-5.2 part 2. A static band-fit hint row (FR-4.1, shared string band_fit_guidance) sits between the three step cards and Continue — snug against the wrist, not tight, with the consequence that a loose band may record nothing — and gates nothing: no button, no dialog, no state.

    - Type: Fragment (Kotlin)

  - OnboardingSummaryFragment

    - The final onboarding screen, reached from the setup instructions screen. Shows the formatted target bedtime and the total routine duration side by side as two cards, up to three activity rows with each step's chosen duration (or its library default when none was picked), and live Health Connect status badges for sleep, heart rate, and stages reading Granted or Not Granted (refreshed on every resume). It also shows a static Daily-habits card (FR-5.6) below the Health Connect status card — wear the watch to bed, keep it paired over Bluetooth, open Gadgetbridge in the morning, with a note that Noctra will tell the user if data's missing; it is a statement only and fires no notification. The primary button runs the save sequence: persist the target bedtime, insert a new active routine_configurations row, refresh the local notification settings cache with the new bedtime and routine duration, mark onboarding complete (sets onboarding_completed, onboarding_step 5, and onboarding_completed_at), write the onboarding_complete entry to the admin log, seed the reward-ledger audit anchor at the day before the onboarding day (best effort), clear the onboarding draft, and schedule the first wind-down notification. It then requests the POST_NOTIFICATIONS permission and, on Android 12 and above, the exact-alarm permission, and relaunches MainActivity with a cleared task so the app re-runs its cold-start routing into the main flow (nested navigation graphs cannot navigate across to each other). On failure the button re-enables with a snackbar message so the user can retry. The Welcome Bonus card was removed so the screen matches the approved FR-5.6 mockup.

    - Type: Fragment (Kotlin)

  - ActivityIllustrations

    - The single resolver behind every activity picture: the library cards and the sequencing rows both load through one label-to-drawable map keyed by the exact activity_library labels, and a label with no drawing falls back to the placeholder, so the same activity always shows the same picture on every screen.

    - Type: Utility object (Kotlin)

- Back-end component(s)


  - OnboardingViewModel

    - Scoped to the root navigation graph via navGraphViewModels(R.id.nav_graph), so one instance is shared by the onboarding screens and the Edit Routine copies in main_graph; it outlives the onboarding flow and resetEditSession() clears leftover edit state. Holds targetBedtime (default "22:00"), selectedActivities, and orderedActivities as StateFlows, plus isEditMode and a saveState (Idle, Saving, Saved, Error). Also exposes maxReachedEvents, a SharedFlow emitted when a fourth activity is tapped at the cap. Operations: setBedtime; toggleActivity (one to three activities; a fourth is refused and emits maxReachedEvents, using the shared ActivitySelectionRules bound of one minimum and three maximum); confirmSelectionAndProceed (keeps any duration already picked for an activity that stays selected); reorderActivities; setDuration (sets one step's duration to one of its options, or back to the library default); getActivitySequence (maps the ordered list to RoutineActivityEntry rows with 1-based order, adding the duration in seconds only for a step whose duration was picked); getTotalDurationMinutes (every step's seconds added together and rounded up to whole minutes, through RoutineDurations); loadExistingRoutine (edit preload, keeping each step's stored duration); saveStep (saves the draft, when the step has one, then onboarding_step, and reports success or failure); updateStep (persists onboarding_step for cold-start resume mapping); saveDraft and restoreDraftIfEmpty (restores once per ViewModel lifetime, no-op when state already exists, skipped in edit mode); saveEditedRoutine (deactivates the old configuration and inserts the new active one through RoutineRepository.updateRoutineConfiguration, guarded against double taps); resetSaveState; resetEditSession; and previewActiveRoutine for the read-only preview flow. Every onboarding Next/Continue/Confirm button waits for saveStep before moving on, and if the save fails (for example, the internet drops) the user stays on the same step with "Couldn't save — check your connection and try again." and can retry with the same button; a network error in any onboarding save, including updateStep and saveDraft, is logged and never crashes the app.

    - Type: ViewModel (Kotlin), scoped via navGraphViewModels on the root graph

  - RoutineRepository

    - Owns routine_configurations and the read-only activity_library seed table. getActivityLibrary returns the seeded activities ordered by sort_order; hydrateActivitySequence loads an entire stored sequence in one query and gives each step the duration stored on its entry, falling back to the library default when the entry has none; parseActivitySequence converts the JSONB activity_sequence column into RoutineActivityEntry rows and ignores keys it does not know, so a routine saved by a newer version still loads. getActiveRoutine returns the user's row where is_active is true. saveRoutineConfiguration (onboarding) and updateRoutineConfiguration (edit) both deactivate every existing configuration for the user and then insert the new row as the single active one, building the activity_sequence JSONB from the ordered entries; the deactivation and the insert are two separate PostgREST operations.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - ActivityDurationOptions

    - The duration options each activity offers, in the activity's own unit, with the minutes shown as a worked-out value. Breathing: Short 5, Standard 10 or Long 20 cycles, each cycle one full 19-second 4-7-8 breath. Progressive Muscle Relaxation: Quick 4, Standard 8 or Long 12 muscle groups; the app has 5 groups, so it goes through them in order and loops back to the first one (8 = groups 1-2-3-4-5-1-2-3), and the minutes come from the real 20-second group length. Bedtime Stretching: Quick 3 (the first three stretches) or Full 5, each stretch always done fully. Gratitude Journaling and Bedtime To-Do List: 3, 5 or 10 minutes. Reading: 10, 15 or 25 minutes. Warm Shower: 10, 15 or 20 minutes. White/Pink Noise, Mindfulness and Low-Stimulus Audio: 5 minutes or Full track, where Full track is the audio file's real length; there is no 10-minute option because every file is about 10 minutes long, and no option is longer than its file. The option sets live in the app code instead of the activity_library seed, because a seed column would need a second database migration and quick_mode is the only migration in the refactor. Their lengths are worked out from the same content the activity screens run (the breath cycle, the muscle-group and stretch step tables, the audio file lengths), so the minutes a user picks match what runs. It also supplies the row text, the picker lines, the shortest option per activity (what Quick Routine runs, see QuickRoutine below and Section 2.1), and the "Current (N min)" choice described under Data Design. Pure Kotlin, unit tested on the JVM.

    - Type: Singleton object (Kotlin), pure logic

  - RoutineDurations

    - Works out the routine total: every step's seconds added together and rounded up to whole minutes. Rounding up opens the routine window slightly early, which is safe; rounding down could open it late and let the routine run past bedtime. The 15-second get-ready countdown before each activity and the 5-second countdown between activities are not part of the total. Used by OnboardingViewModel for the saved total and by the routine start screen for the total it shows.

    - Type: Singleton object (Kotlin), pure logic

  - QuickRoutine

    - Builds the steps a Quick Routine runs (FR-1.4): every saved activity, in the saved order, each switched to its activity's shortest option from ActivityDurationOptions. Nothing is dropped, merged or reordered, and there is no time budget. The shortest option is used whatever was saved for the step, including an old library default shown as "Current (N min)"; an activity with no options keeps its duration. For a normal run (Begin) it returns the saved steps unchanged. Its total is the same activity-time total as everywhere else, rounded up, so the get-ready and transition countdowns are not counted. It is the one place the Quick run is built: the confirmation sheet on the routine home, RoutineViewModel.setupSession, and the routine home while a Quick session can be resumed all call it, so what the user is shown is exactly what runs (Section 2.1). It only builds a new list in memory; the saved routine is never changed. Pure Kotlin, unit tested on the JVM.

    - Type: Singleton object (Kotlin), pure logic

  - UserProfileRepository

    - For this transaction: updateTargetBedtime writes target_bedtime; updateOnboardingStep writes onboarding_step (1 to 3 per step, 5 on completion), used by MainActivity's cold-start resume mapping; markOnboardingComplete sets onboarding_completed, onboarding_step 5, and onboarding_completed_at; saveDraft and clearDraft write and erase draft_bedtime and draft_activity_ids. The repository's remaining methods belong to transactions 1.1, 1.3, and 2.2.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - BedtimePickerBottomSheet

    - The bottom-sheet time picker opened from BedtimeConfigFragment. configure() takes the current bedtime and a callback that returns the picked time as an HH:mm:ss string.

    - Type: BottomSheetDialogFragment (Kotlin)

- Object-Oriented Components

  - Class Diagram

    Summary: The transaction spans the single navigation host, five onboarding screens, two RecyclerView list adapters, and the bedtime picker sheet in the interface layer, over the nav-graph-scoped OnboardingViewModel that holds the target bedtime, the activity selection, and the ordered routine. OnboardingViewModel persists onboarding steps and drafts through UserProfileRepository and saves edited routines through RoutineRepository; the screens also reach the repositories directly for the library load, the edit preload, and the final save sequence. That sequence additionally refreshes NotificationPreferences, writes the onboarding_complete feed row through AppLogRepository, seeds the RewardLedgerRepository audit anchor, and schedules the first wind-down notification through WindDownNotificationScheduler, while HealthConnectPermissionHelper supplies the summary's permission badges. MainActivity hosts the graph and receives the cleared-task relaunch that re-runs cold-start routing into the main flow.

    Boxes list the stereotype, the attributes a diagram should show, and the methods the flows below call. Relationships use standard UML notation: a filled diamond at the owner end for composition, a solid line with an open arrowhead for association, and a dashed line with an open arrowhead for dependency; every arrow is labelled with its relationship. The health grant screen navigated to from the arrange step and the setup instructions screen that follows it belong to Section 1.3, the activity info dialog opened from the cards belongs to Section 2.1, and MainActivity's deep-link handling, permission requests, and update scheduling belong to Sections 1.1, 2.6, and 2.7.

    Classes:

    - MainActivity

      Stereotype: `<<Activity>>`

      Role: Sole host activity. Inflates the navigation graph containing onboarding_graph and, on cold start, routes a session with incomplete onboarding into it, remapping the internal start destination to the stored onboarding_step. OnboardingSummaryFragment relaunches it with a cleared task so the routing re-runs into main_graph.

      Methods:

      - `+ onCreate()`
      - `+ checkConnectivityAndInit()`
      - `+ checkOnboardingStatus(navController: NavController, bottomNav: BottomNavigationView)`

    - BedtimeConfigFragment

      Stereotype: `<<Fragment>>`

      Role: First onboarding step. Shows the target bedtime card (default 22:00) with a hint card, opens BedtimePickerBottomSheet on tap and writes the picked time back to the card, and restores the saved draft once per ViewModel lifetime on entry. Continue stores the bedtime in the ViewModel, records onboarding step 1, saves the draft, and navigates to ActivityLibraryFragment.

      Methods:

      - `+ onViewCreated()`
      - `- showTimePicker()`
      - `- updateTimeDisplay()`

    - ActivityLibraryFragment

      Stereotype: `<<Fragment>>`

      Role: Second onboarding step and the entry point of the Edit Routine and read-only preview flows. Loads the activity library through RoutineRepository into the two-column grid, with card taps toggling selection through toggleActivity (one to three activities, with a "max reached" snackbar on a fourth tap); edit mode first preloads the active routine and the profile's bedtime. Continue confirms the selection into the ordered list, records onboarding step 2 and the draft in onboarding mode, and navigates to RoutineSequencingFragment; in edit mode a back button and the system back press both discard the edit session.

      Methods:

      - `+ onViewCreated()`
      - `- setupEditMode()`
      - `- setupEditModeBackPress()`
      - `- cancelEditAndGoBack()`
      - `- setupAdapter()`
      - `- setupButtons()`
      - `- loadActivities()`
      - `- observeSelection()`
      - `- showActivityDetails(activity: Activity)`

    - ActivityGridAdapter

      Stereotype: `<<ListAdapter>>`

      Role: ListAdapter rendering one activity card with its label, illustration, and check badge. bind() applies the selected stroke and check badge; cards are never click-blocked, so a tap at three chosen still reports through the click callback and surfaces the "max reached" message. Card taps report through onActivityClick into toggleActivity; info taps report through onInfoClick back to the fragment.

      Attributes:

      - `- onActivityClick: (Activity) -> Unit`
      - `- onInfoClick: (Activity) -> Unit`
      - `- selectedIds: Set<String>`

      Methods:

      - `+ setSelected(ids: Set<String>)`
      - `- onBindViewHolder(holder: ViewHolder, position: Int)`
      - `- ViewHolder.bind(activity: Activity)`

    - ActivitySelectionRules

      Stereotype: `<<object>>`

      Role: The single definition of the routine's activity count: at least one and at most three. isValid says whether a count is a savable routine, isAtMax says whether no more can be added, and toggle removes a selected activity, adds a new one when there is room, or leaves the list unchanged and reports maxReached so the screen can show the "max reached" message. Read by OnboardingViewModel, ActivityLibraryFragment, and RoutineSequencingFragment. Pure Kotlin with no Android types.

      Attributes:

      - `+ MIN: Int` (1)
      - `+ MAX: Int` (3)

      Methods:

      - `+ isValid(count: Int): Boolean`
      - `+ isAtMax(count: Int): Boolean`
      - `+ toggle(current: List<T>, item: T, idOf: (T) -> String): ToggleResult<T>`

    - RoutineSequencingFragment

      Stereotype: `<<Fragment>>`

      Role: Third onboarding step and second Edit Routine screen. Renders the ordered list through RoutineSequencingAdapter, shows the total routine duration, and sends every chevron or drag move through moveItem into reorderActivities. A tap on a row's duration opens showDurationPicker, which lists only that activity's options and passes the pick to setDuration. Confirm is enabled for one to three activities. Confirm behaves by mode: onboarding records step 3 and the draft and navigates to the Grant Permissions screen; edit mode invokes saveEditedRoutine, ignoring further taps while Saving; on Saved it calls refreshWindDownAlarm (new total into the notification cache, then the wind-down alarm re-registered) and pops back to Routine Home; on Error it shows a toast; preview mode loads the active routine read-only and hides Confirm.

      Methods:

      - `+ onViewCreated()`
      - `- moveItem(from: Int, to: Int)`
      - `- showDurationPicker(activity: Activity)`
      - `- refreshWindDownAlarm(totalMinutes: Int)`
      - `- setupRecyclerView()`
      - `- observeActivities()`
      - `- observeSaveState()`
      - `- setupButtons()`
      - `- goBackToRoutineHome()`

    - RoutineSequencingAdapter

      Stereotype: `<<ListAdapter>>`

      Role: ListAdapter rendering one sequencing row with the step number, illustration, label, duration, and move up and move down chevrons. The duration line shows the picked option and its minutes (for example "Standard (3 min)") and, for an activity with options, is tappable through onDurationTap. Chevron taps commit through the onMove callback so DiffUtil animates the move; long-press dragging is owned by the fragment's ItemTouchHelper.

      Attributes:

      - `- onMove: (from: Int, to: Int) -> Unit`
      - `- onDurationTap: (activity: Activity) -> Unit`

      Methods:

      - `+ bind(activity: Activity, position: Int)`
      - `- onBindViewHolder(holder: ViewHolder, position: Int)`

    - OnboardingSummaryFragment

      Stereotype: `<<Fragment>>`

      Role: Final onboarding screen, reached from the setup instructions screen. populateSummary renders the bedtime, total duration, and up to three activity rows; loadHealthStatus refreshes the three Health Connect badges on every resume. saveAndFinish runs the save sequence in order: persist the target bedtime, insert the routine configuration, refresh the local notification cache, mark onboarding complete, write the admin log entry, seed the audit anchor, clear the draft, and schedule the first wind-down notification; it then requests the notification and exact-alarm permissions and relaunches MainActivity. On failure the button re-enables with a snackbar.

      Methods:

      - `+ onViewCreated()`
      - `+ onResume()`
      - `- populateSummary()`
      - `- loadHealthStatus()`
      - `- setHealthRow(badge: TextView, granted: Boolean)`
      - `- formatBedtime(hhmm: String): String`
      - `- saveAndFinish()`
      - `- requestPermissionsSequentially()`
      - `- requestAlarmPermission()`
      - `- reinitNavGraphToMain()`

    - ActivityIllustrations

      Stereotype: `<<object>>`

      Role: Resolves the illustration for an activity label through a map keyed by the exact activity_library labels. The library cards and the sequencing rows both load through it, and a label with no mapping or a missing drawable falls back to the placeholder instead of failing, so the same activity always shows the same picture on every screen.

      Methods:

      - `+ load(imageView: ImageView, label: String?)`

    - BedtimePickerBottomSheet

      Stereotype: `<<BottomSheetDialogFragment>>`

      Role: Bottom-sheet time picker opened from BedtimeConfigFragment, offering the 8 PM to 2 AM window in 5-minute steps. configure() takes the current bedtime and the callback that receives the picked time; Save reports through that callback so the card can display it.

      Attributes:

      - `- currentBedtime: String?`
      - `- onSave: ((String) -> Unit)?`

      Methods:

      - `+ configure(currentBedtime: String?, onSave: (String) -> Unit): BedtimePickerBottomSheet`
      - `+ onViewCreated()`
      - `- parseInitialSelection(bedtime: String?, hourValues: IntArray, minuteValues: List<Int>): Pair<Int, Int>`

    - OnboardingViewModel

      Stereotype: `<<ViewModel>>`

      Role: Scoped to the root navigation graph through navGraphViewModels(R.id.nav_graph), so one instance is shared by the onboarding screens and the Edit Routine copies in main_graph. Holds the bedtime and the selection as StateFlows, copies the selection into the ordered list on confirm, tracks the edit result as saveState, and delegates every persistence call to the repositories.

      Attributes:

      - `+ targetBedtime: StateFlow<String>`
      - `+ selectedActivities: StateFlow<List<Activity>>`
      - `+ orderedActivities: StateFlow<List<Activity>>`
      - `+ isEditMode: Boolean`
      - `+ saveState: StateFlow<SaveState>`

      Methods:

      - `+ setBedtime(hhmm: String)`
      - `+ toggleActivity(activity: Activity)`
      - `+ isActivitySelected(activity: Activity): Boolean`
      - `+ confirmSelectionAndProceed()`
      - `+ reorderActivities(from: Int, to: Int)`
      - `+ setDuration(activityId: String, seconds: Int?)`
      - `+ getActivitySequence(): List<RoutineActivityEntry>`
      - `+ getTotalDurationMinutes(): Int`
      - `+ loadExistingRoutine(activities: List<Activity>, bedtime: String)`
      - `+ previewActiveRoutine(userId: String): Boolean`
      - `+ updateStep(userId: String, step: Int)`
      - `+ saveDraft(userId: String)`
      - `+ restoreDraftIfEmpty(userId: String): Boolean`
      - `+ saveEditedRoutine(userId: String)`
      - `+ resetSaveState()`
      - `+ resetEditSession()`

    - SaveState (nested in OnboardingViewModel)

      Stereotype: `<<sealed class>>`

      Members: Idle, Saving, Saved, Error(message).

    - RoutineRepository

      Stereotype: `<<Repository>>`

      Role: Owns routine_configurations and the read-only activity_library seed table. In this transaction it supplies the library for selection, preloads and previews the active routine for the edit flows, and writes the new active configuration; saveRoutineConfiguration deactivates the existing rows and inserts the replacement as two separate PostgREST operations.

      Methods:

      - `+ getActivityLibrary(): List<Activity>`
      - `+ hydrateActivitySequence(entries: List<RoutineActivityEntry>): List<Activity>`
      - `+ getActiveRoutine(userId: String): RoutineConfiguration?`
      - `+ parseActivitySequence(jsonArray: JsonArray): List<RoutineActivityEntry>`
      - `+ saveRoutineConfiguration(userId: String, activitySequence: List<RoutineActivityEntry>, totalDurationMinutes: Int): RoutineConfiguration`
      - `+ updateRoutineConfiguration(userId: String, activitySequence: List<RoutineActivityEntry>, totalDurationMinutes: Int): RoutineConfiguration`

    - ActivityDurationOptions

      Stereotype: `<<object>>`

      Role: The duration options each activity offers, kept in the app code instead of the activity_library seed (a seed column would need a second migration, and quick_mode is the only migration in the refactor). Each option's seconds come from the content the activity screens run. Also builds the row text, the picker lines, and the "Current (N min)" choice for an old default that is not one of the options.

      Methods:

      - `+ optionsFor(label: String): List<DurationOption>`
      - `+ hasOptions(label: String): Boolean`
      - `+ shortest(label: String): DurationOption?`
      - `+ optionFor(label: String, seconds: Int): DurationOption?`
      - `+ countFor(activity: Activity): Int?`
      - `+ displayMinutes(seconds: Int): String`
      - `+ showsCurrent(activity: Activity): Boolean`
      - `+ rowText(activity: Activity): String`
      - `+ choicesFor(activity: Activity): List<DurationChoice>`

    - DurationOption

      Stereotype: `<<data class>>`

      Attributes: name (for example "Standard", empty for plain minutes), detail (for example "10 cycles"), count (how many muscle groups or stretches to run), seconds; rowText and pickerText are worked out from them.

    - RoutineDurations

      Stereotype: `<<object>>`

      Role: The routine total: every step's seconds added together and rounded up to whole minutes. The get-ready and transition countdowns are not counted.

      Methods:

      - `+ totalSeconds(stepSeconds: List<Int>): Int`
      - `+ totalMinutes(stepSeconds: List<Int>): Int`
      - `+ totalMinutesOf(activities: List<Activity>): Int`

    - QuickRoutine

      Stereotype: `<<object>>`

      Role: Builds the Quick Routine run (FR-1.4): every saved activity in the saved order, each at its shortest option, with no budget; returns the saved steps unchanged for a normal run. The one source for the Quick confirmation sheet, RoutineViewModel.setupSession and the resumable routine home (Section 2.1).

      Methods:

      - `+ stepsFor(saved: List<Activity>, quick: Boolean): List<Activity>`
      - `+ totalMinutes(steps: List<Activity>): Int`

    - UserProfileRepository

      Stereotype: `<<Repository>>`

      Role: Owns the user_profiles table. In this transaction it writes the target bedtime, the onboarding step, and the completion stamp, saves and clears the onboarding draft, and supplies the profile read for draft restore and edit preload. Its remaining methods belong to Sections 1.1, 1.3, and 2.2.

      Methods:

      - `+ getOrCreateProfile(userId: String): UserProfile`
      - `+ updateTargetBedtime(userId: String, bedtime: String)`
      - `+ markOnboardingComplete(userId: String)`
      - `+ updateOnboardingStep(userId: String, step: Int)`
      - `+ saveDraft(userId: String, bedtime: String, activityIds: List<String>)`
      - `+ clearDraft(userId: String)`

    - AppLogRepository

      Stereotype: `<<Repository>>`

      Role: Appends rows to the app_log feed; in this transaction onboarding_complete with the bedtime, total minutes, and activity count, resolving the display name at write time.

      Methods:

      - `+ logWith(userId: String, runType: String, eventDetail: String, vararg extra: Pair<String, String>)`
      - `+ displayNameOf(userId: String): String`

    - NotificationPreferences

      Stereotype: `<<object>>`

      Role: Local notification settings cache read by the wind-down scheduler. The save sequence refreshes it with the saved bedtime and routine duration.

      Methods:

      - `+ updateCachedSettings(context: Context, bedtime: String?, durationMinutes: Int?)`

    - RewardLedgerRepository

      Stereotype: `<<Repository>>`

      Role: Owns the reward ledger. The save sequence calls ensureAuditAnchor as best effort to stamp the anchor at the day before the onboarding day so the audit range covers it; existing stamps are never rewound.

      Methods:

      - `+ ensureAuditAnchor(userId: String, anchorDate: String)`

    - WindDownNotificationScheduler

      Stereotype: `<<object>>`

      Role: Schedules the next wind-down alarm. The save sequence triggers it once so the first notification follows the newly created routine.

      Methods:

      - `+ scheduleNext(context: Context)`

    - HealthConnectPermissionHelper

      Stereotype: `<<object>>`

      Role: Reads Health Connect availability and granted permissions. The summary screen uses it for the sleep, heart rate, and stages badges.

      Methods:

      - `+ isAvailable(context: Context): Boolean`
      - `+ getGrantedPermissions(client: HealthConnectClient): Set<String>`
      - `+ hasSleepPermission(granted: Set<String>): Boolean`
      - `+ hasHeartRatePermission(granted: Set<String>): Boolean`

    - Supabase PostgREST client

      Stereotype: `<<external>>`

      Role: Supabase PostgREST API reached through SupabaseClient.from(table) by the repositories. External to the app's class model; drawn as a boundary box.

      Methods used here:

      - `from("activity_library")`, `from("routine_configurations")`, `from("user_profiles")`, `from("app_log")`, `from("reward_ledger")`, `select()`, `insert()`, `update()`

    Not included: ActivityInfoDialogFragment, opened from the cards' info buttons, belongs to Section 2.1; the Grant Permissions screen and the setup instructions screen that follow this flow belong to Section 1.3; UserSession and AuthErrorMapper supply the user id and the failure snackbar text at incidental call sites.

    Relationships:

    - `MainActivity → each onboarding fragment`: association (solid open arrow), hosts. The five screens are destinations of onboarding_graph inside the activity's NavHost.
    - `OnboardingSummaryFragment → MainActivity`: dependency (dashed open arrow), relaunches. reinitNavGraphToMain() starts it with a cleared task so the cold-start routing lands in main_graph.
    - `each onboarding fragment → OnboardingViewModel`: dependency (dashed open arrow), observes. Every screen shares one instance through navGraphViewModels(R.id.nav_graph); the library and summary screens additionally reach the repositories directly.
    - `BedtimeConfigFragment → BedtimePickerBottomSheet`: composition (filled diamond at BedtimeConfigFragment), opens. The sheet reports the picked time back through the configure() callback, which the fragment writes to the card.
    - `ActivityLibraryFragment → ActivityGridAdapter`: composition (filled diamond at ActivityLibraryFragment), renders. Owns the adapter over the two-column grid.
    - `ActivityGridAdapter → OnboardingViewModel`: dependency (dashed open arrow), reports card taps. The onActivityClick handler bound at construction invokes toggleActivity; info taps report back to the fragment instead.
    - `RoutineSequencingFragment → RoutineSequencingAdapter`: composition (filled diamond at RoutineSequencingFragment), renders. Owns the list adapter; chevron moves commit through onMove and drag moves through the fragment's ItemTouchHelper, both converging on moveItem.
    - `ActivityGridAdapter → ActivityIllustrations`: dependency (dashed open arrow), invokes. Each card's picture resolves through load with the activity label, falling back to the placeholder when the label has no drawing.
    - `RoutineSequencingAdapter → ActivityIllustrations`: dependency (dashed open arrow), invokes. Each row's picture resolves through load with the activity label.
    - `OnboardingViewModel → SaveState`: association (solid open arrow), contains. SaveState is declared inside the ViewModel and reaches the arrange screen as saveState.
    - `OnboardingViewModel → RoutineRepository`: dependency (dashed open arrow), delegates. Constructs it for the edit save, the edit preload, the preview, and the draft's library reload.
    - `OnboardingViewModel → UserProfileRepository`: dependency (dashed open arrow), delegates. Constructs it for step writes, draft writes, and profile reads.
    - `OnboardingViewModel → ActivitySelectionRules`: dependency (dashed open arrow), delegates. toggleActivity hands the current selection to toggle, which returns the new list and whether a fourth add was refused.
    - `ActivityLibraryFragment → ActivitySelectionRules`: dependency (dashed open arrow), reads. The banner text, the max-reached state, and the Continue guard use isValid and isAtMax.
    - `RoutineSequencingFragment → ActivitySelectionRules`: dependency (dashed open arrow), reads. The Confirm guard uses isValid.
    - `RoutineSequencingFragment → ActivityDurationOptions`: dependency (dashed open arrow), reads. The duration picker lists choicesFor the tapped activity.
    - `RoutineSequencingAdapter → ActivityDurationOptions`: dependency (dashed open arrow), reads. Each row's duration text comes from rowText.
    - `RoutineSequencingFragment → NotificationPreferences`: dependency (dashed open arrow), invokes updateCachedSettings with the new total after an Edit Routine save.
    - `RoutineSequencingFragment → WindDownNotificationScheduler`: dependency (dashed open arrow), invokes scheduleNext after an Edit Routine save so the alarm moves to the new window.
    - `OnboardingViewModel → RoutineDurations`: dependency (dashed open arrow), delegates. getTotalDurationMinutes adds the step seconds and rounds up.
    - `QuickRoutine → ActivityDurationOptions`: dependency (dashed open arrow), reads. Each Quick step takes shortest for its activity label.
    - `QuickRoutine → RoutineDurations`: dependency (dashed open arrow), delegates. The Quick total uses the same rounded-up total.
    - `ActivityLibraryFragment → RoutineRepository`: dependency (dashed open arrow), loads the activity library and, in edit mode, the active routine for preloading.
    - `ActivityLibraryFragment → UserProfileRepository`: dependency (dashed open arrow), reads the profile bedtime for the edit preload.
    - `OnboardingSummaryFragment → RoutineRepository`: dependency (dashed open arrow), invokes saveRoutineConfiguration for the new active routine.
    - `OnboardingSummaryFragment → UserProfileRepository`: dependency (dashed open arrow), invokes updateTargetBedtime, markOnboardingComplete, and clearDraft.
    - `OnboardingSummaryFragment → AppLogRepository`: dependency (dashed open arrow), invokes logWith and displayNameOf for onboarding_complete.
    - `OnboardingSummaryFragment → NotificationPreferences`: dependency (dashed open arrow), invokes updateCachedSettings with the saved bedtime and duration.
    - `OnboardingSummaryFragment → RewardLedgerRepository`: dependency (dashed open arrow), invokes ensureAuditAnchor as best effort.
    - `OnboardingSummaryFragment → WindDownNotificationScheduler`: dependency (dashed open arrow), invokes scheduleNext for the first wind-down notification.
    - `OnboardingSummaryFragment → HealthConnectPermissionHelper`: dependency (dashed open arrow), invokes isAvailable, getGrantedPermissions, hasSleepPermission, and hasHeartRatePermission for the badges.
    - `RoutineRepository → Supabase PostgREST client`: dependency (dashed open arrow), invokes select, insert, and update; deactivating the old configuration and inserting the new one are two separate calls.
    - `UserProfileRepository → Supabase PostgREST client`: dependency (dashed open arrow), invokes profile, draft, and onboarding writes.
    - `AppLogRepository → Supabase PostgREST client`: dependency (dashed open arrow), appends app_log rows.
    - `RewardLedgerRepository → Supabase PostgREST client`: dependency (dashed open arrow), reads and stamps the reward_ledger audit anchor.

  - Sequence Diagram

    Summary: Seven flows cover this transaction: set your bedtime, choose activities, arrange routine, save and finish, fresh-process resume, edit activities, and edit order. Participants are listed in left-to-right order, and each flow draws only the subset its steps use. Solid arrows are calls, dashed arrows are returns; bracketed text marks a branch condition.

    Participants (left to right): User, MainActivity, BedtimeConfigFragment, BedtimePickerBottomSheet, ActivityLibraryFragment, ActivityGridAdapter, RoutineSequencingFragment, RoutineSequencingAdapter, ActivityIllustrations, ActivityDurationOptions, OnboardingSummaryFragment, OnboardingViewModel, RoutineRepository, UserProfileRepository, AppLogRepository, NotificationPreferences, RewardLedgerRepository, WindDownNotificationScheduler, HealthConnectPermissionHelper, Supabase PostgREST client.

    Flow 1: Set your bedtime

    1. User → BedtimeConfigFragment: open Set Your Bedtime; the target bedtime card shows 22:00 by default.
    2. User → BedtimeConfigFragment: tap the bedtime card.
    3. BedtimeConfigFragment → BedtimePickerBottomSheet: showTimePicker() opens the sheet through configure(currentBedtime, callback).
    4. User → BedtimePickerBottomSheet: pick a time in the 8 PM to 2 AM window in 5-minute steps and tap Save.
    5. BedtimePickerBottomSheet → BedtimeConfigFragment: the callback returns the picked time as HH:mm:ss and updateTimeDisplay() writes it to the card.
    6. User → BedtimeConfigFragment: tap Continue.
    7. BedtimeConfigFragment → OnboardingViewModel: setBedtime(currentBedtime), updateStep(userId, 1), and saveDraft(userId).
    8. OnboardingViewModel → UserProfileRepository: updateOnboardingStep(userId, 1) records the step and saveDraft(userId, bedtime, activityIds) stores the draft.
    9. BedtimeConfigFragment → ActivityLibraryFragment: Continue navigates to Choose Activities.

    Flow 2: Choose activities

    1. User → ActivityLibraryFragment: open Choose Activities after Continue on Set Your Bedtime.
    2. ActivityLibraryFragment → RoutineRepository: getActivityLibrary() returns the seeded activity list.
    3. ActivityLibraryFragment → ActivityGridAdapter: submitList() renders each card with its label, illustration, and check badge.
    4. ActivityGridAdapter → ActivityIllustrations: load(imageView, label) resolves each card's picture, falling back to the placeholder.
    5. User → ActivityGridAdapter: tap a card to select or deselect it; once three are selected, a tap on an unselected card shows a "max reached" message.
    6. ActivityGridAdapter → OnboardingViewModel: onActivityClick invokes toggleActivity(activity), which accepts one to three activities and emits maxReachedEvents on a fourth.
    7. OnboardingViewModel → ActivityLibraryFragment: selectedActivities emits; the banner, the progress segments, and the adapter's selected set update, and Continue enables from one selected activity up to three.
    8. User → ActivityLibraryFragment: tap Continue.
    9. ActivityLibraryFragment → OnboardingViewModel: confirmSelectionAndProceed() copies the selection into the ordered list; updateStep(userId, 2) and saveDraft(userId) record step 2 and the draft.
    10. OnboardingViewModel → UserProfileRepository: updateOnboardingStep(userId, 2) and saveDraft(userId, bedtime, activityIds) persist.
    11. ActivityLibraryFragment → RoutineSequencingFragment: Continue navigates to Arrange Routine.
    Branch, load failure: getActivityLibrary() throws and the inline error text shows.

    Flow 3: Arrange routine

    1. User → RoutineSequencingFragment: open Arrange Routine after Continue on Choose Activities.
    2. RoutineSequencingFragment → OnboardingViewModel: observe orderedActivities.
    3. OnboardingViewModel → RoutineSequencingFragment: emit the ordered activities; the total duration and the minutes-before-bedtime hint update.
    4. RoutineSequencingFragment → RoutineSequencingAdapter: submitList() renders the rows with step numbers, labels, durations, and illustrations.
    5. RoutineSequencingAdapter → ActivityIllustrations: load(imageView, label) resolves each row's picture.
    6. User → RoutineSequencingFragment: tap a move chevron or long-press drag a row.
    7. RoutineSequencingAdapter → RoutineSequencingFragment: onMove reports the chevron move; the long-press drag converges on the same moveItem(from, to).
    8. RoutineSequencingFragment → OnboardingViewModel: reorderActivities(from, to) moves the entry.
    9. OnboardingViewModel → RoutineSequencingFragment: emit the updated list; DiffUtil animates the move, the step numbers renumber, and the total duration updates.
    Optional, change a duration: User → RoutineSequencingAdapter: tap a row's duration; onDurationTap reaches RoutineSequencingFragment, which asks ActivityDurationOptions for choicesFor(activity) and shows only those options. The user picks one; RoutineSequencingFragment → OnboardingViewModel: setDuration(activityId, seconds). OnboardingViewModel → RoutineSequencingFragment: emit the updated list; the row shows the new option, for example "Standard (3 min)", and the total updates.
    10. User → RoutineSequencingFragment: tap Confirm, enabled when one to three activities are in the list.
    11. RoutineSequencingFragment → OnboardingViewModel: updateStep(userId, 3) and saveDraft(userId) record step 3 and the draft.
    12. OnboardingViewModel → UserProfileRepository: updateOnboardingStep(userId, 3) and saveDraft(userId, bedtime, activityIds) persist.
    13. RoutineSequencingFragment → RoutineSequencingFragment: Confirm navigates to the Grant Permissions screen (Section 1.3).

    Flow 4: Save and finish

    1. User → OnboardingSummaryFragment: open You're All Set from the setup instructions screen (Section 1.2).
    2. OnboardingSummaryFragment → OnboardingSummaryFragment: populateSummary() renders the formatted bedtime, the total duration, and the three activity rows.
    3. OnboardingSummaryFragment → HealthConnectPermissionHelper: loadHealthStatus() reads availability and granted permissions for the sleep, heart rate, and stages badges, refreshing them on every resume.
    4. User → OnboardingSummaryFragment: tap Start Using Noctra; saveAndFinish() disables the button and shows Saving...
    5. OnboardingSummaryFragment → UserProfileRepository: updateTargetBedtime(userId, bedtime) persists the target bedtime.
    6. OnboardingSummaryFragment → RoutineRepository: saveRoutineConfiguration(userId, entries, totalMinutes) writes the new active configuration.
    7. RoutineRepository → Supabase PostgREST client: update() deactivates the existing rows, then insert() adds the new active row as two separate operations.
    8. OnboardingSummaryFragment → NotificationPreferences: updateCachedSettings(context, bedtime, durationMinutes) refreshes the local notification cache.
    9. OnboardingSummaryFragment → UserProfileRepository: markOnboardingComplete(userId) sets onboarding completed, step 5, and the completion timestamp.
    10. OnboardingSummaryFragment → AppLogRepository: logWith(userId, onboarding_complete, detail) appends the feed row with the detail built from displayNameOf(userId) and the bedtime, minutes, and activity count extras.
    11. OnboardingSummaryFragment → RewardLedgerRepository: ensureAuditAnchor(userId, yesterday) stamps the day before onboarding as best effort.
    12. OnboardingSummaryFragment → UserProfileRepository: clearDraft(userId) erases the draft as best effort.
    13. OnboardingSummaryFragment → WindDownNotificationScheduler: scheduleNext(context) schedules the first wind-down notification.
    14. OnboardingSummaryFragment → User: requestPermissionsSequentially() requests the notification permission when it is missing, waits for the response, then requestAlarmPermission() opens the exact-alarm settings screen on Android 12 and above when that permission is missing.
    15. OnboardingSummaryFragment → MainActivity: reinitNavGraphToMain() relaunches with a cleared task so cold-start routing lands in main_graph (Section 1.1 Flow 1).
    Branch, save failure: any of steps 5 to 14 throws; the button re-enables with its original label and OnboardingSummaryFragment shows the snackbar message mapped by AuthErrorMapper.userMessage().
    Branch, relaunch failure: the cleared-task relaunch throws; the button re-enables with a retry snackbar.

    Flow 5: Fresh-process resume

    1. User → MainActivity: reopen the app with onboarding unfinished; checkOnboardingStatus() routes by the stored onboarding_step (Section 1.1 Flow 1).
    2. MainActivity → ActivityLibraryFragment: the stored step selects its screen; Choose Activities stands in for it and the bedtime and arrange screens restore the same way.
    3. ActivityLibraryFragment → OnboardingViewModel: restoreDraftIfEmpty(userId) runs once per ViewModel lifetime with the in-memory state empty.
    4. OnboardingViewModel → UserProfileRepository: getOrCreateProfile(userId) returns the draft bedtime and activity ids.
    5. OnboardingViewModel → RoutineRepository: getActivityLibrary() maps the draft ids back to activities in draft order.
    6. OnboardingViewModel → ActivityLibraryFragment: emit the restored bedtime and selection; the banner and progress segments reflect the draft and Continue enables at three.
    7. ActivityLibraryFragment → RoutineRepository: getActivityLibrary() loads the list for the grid.
    8. ActivityLibraryFragment → ActivityGridAdapter: submitList() renders the cards with the restored selection applied.
    Branch, no draft: with nothing saved or a restore failure, the screen starts with the default bedtime and an empty selection.

    Flow 6: Edit activities

    1. User → ActivityLibraryFragment: open Edit Activities from Edit Routine on Routine Home (Section 2.1); the editMode argument is set.
    2. ActivityLibraryFragment → OnboardingViewModel: isEditMode marks the session as an edit.
    3. ActivityLibraryFragment → RoutineRepository: getActiveRoutine(userId) returns the active configuration.
    4. ActivityLibraryFragment → UserProfileRepository: getOrCreateProfile(userId) returns the profile bedtime.
    5. ActivityLibraryFragment → RoutineRepository: parseActivitySequence(json) and hydrateActivitySequence(entries) rebuild the saved activities.
    6. ActivityLibraryFragment → OnboardingViewModel: loadExistingRoutine(activities, bedtime) seeds the edit session.
    7. OnboardingViewModel → ActivityLibraryFragment: the seeded selection emits; the banner, progress segments, and card badges reflect the saved routine, and Continue enables at three.
    8. ActivityLibraryFragment → RoutineRepository: getActivityLibrary() returns the seeded activity list.
    9. ActivityLibraryFragment → ActivityGridAdapter: submitList() renders the grid cards.
    10. User → ActivityGridAdapter: tap cards to change the selection.
    11. ActivityGridAdapter → OnboardingViewModel: onActivityClick invokes toggleActivity(activity), which accepts one to three activities and emits maxReachedEvents on a fourth.
    12. User → ActivityLibraryFragment: tap Continue to proceed to Edit Order.
    13. ActivityLibraryFragment → OnboardingViewModel: confirmSelectionAndProceed() copies the selection; edit mode writes no step or draft.
    14. ActivityLibraryFragment → RoutineSequencingFragment: Continue navigates to Edit Order, the main_graph copy of the arrange screen.
    Branch, discard: the back button or the system back press runs cancelEditAndGoBack(); resetEditSession() clears the edit state and popBackStack() returns to Routine Home.

    Flow 7: Edit order

    1. User → RoutineSequencingFragment: open Edit Order after Continue on Edit Activities.
    2. RoutineSequencingFragment → OnboardingViewModel: observe orderedActivities.
    3. OnboardingViewModel → RoutineSequencingFragment: emit the seeded ordered activities; the total duration updates.
    4. RoutineSequencingFragment → RoutineSequencingAdapter: submitList() renders the rows.
    5. RoutineSequencingAdapter → ActivityIllustrations: load(imageView, label) resolves each row's picture.
    6. User → RoutineSequencingFragment: reorder through a move chevron or long-press drag.
    7. RoutineSequencingAdapter → RoutineSequencingFragment: onMove reports the chevron move; the long-press drag converges on the same moveItem(from, to).
    8. RoutineSequencingFragment → OnboardingViewModel: reorderActivities(from, to) moves the entry.
    9. OnboardingViewModel → RoutineSequencingFragment: emit the updated list; DiffUtil animates the move and the total duration updates.
    Optional, change a duration: the same steps as in Flow 3; the seeded rows already show each step's stored duration, or "Current (N min)" for an old default that is not one of the options.
    10. User → RoutineSequencingFragment: tap Confirm; further taps are ignored while Saving.
    11. RoutineSequencingFragment → OnboardingViewModel: saveEditedRoutine(userId) guards double taps and sets saveState to Saving; the fragment disables the button and shows Saving...
    12. OnboardingViewModel → RoutineRepository: updateRoutineConfiguration(userId, entries, totalMinutes) deactivates the old rows and inserts the new active row.
    13. RoutineRepository → Supabase PostgREST client: update() then insert() as two separate operations.
    14. OnboardingViewModel → RoutineSequencingFragment: saveState becomes Saved.
    15. RoutineSequencingFragment → NotificationPreferences: updateCachedSettings(context, durationMinutes) stores the new total.
    16. RoutineSequencingFragment → WindDownNotificationScheduler: scheduleNext(context) re-registers the wind-down alarm at target bedtime minus the new total (the one-notification-per-day guard still applies).
    17. RoutineSequencingFragment → User: shows the Routine updated toast, resets the edit session, and pops back to Routine Home, whose resume re-reads the routine and its window.
    Branch, save failure: updateRoutineConfiguration() throws; saveState becomes Error and RoutineSequencingFragment shows the failure toast, resets saveState to Idle, and re-enables Confirm for a retry.

- Data Design

  - ERD or Schema

    Diagram title: ERD - Module 1.2: Routine Configuration and Layout Setup

    <table>
      <tr>
        <th colspan="3">activity_library</th>
      </tr>
      <tr>
        <td>PK</td>
        <td>activity_id</td>
        <td>UUID</td>
      </tr>
      <tr>
        <td></td>
        <td>label</td>
        <td>TEXT</td>
      </tr>
      <tr>
        <td></td>
        <td>description</td>
        <td>TEXT</td>
      </tr>
      <tr>
        <td></td>
        <td>instruction</td>
        <td>TEXT</td>
      </tr>
      <tr>
        <td></td>
        <td>activity_type</td>
        <td>(AUDIO|JOURNAL|PHYS|...)</td>
      </tr>
      <tr>
        <td></td>
        <td>default_duration_minutes</td>
        <td>INTEGER</td>
      </tr>
      <tr>
        <td></td>
        <td>icon_asset</td>
        <td>TEXT</td>
      </tr>
      <tr>
        <td></td>
        <td>sort_order</td>
        <td>INTEGER</td>
      </tr>
    </table>

    <br>

    <table>
      <tr>
        <th colspan="3">routine_configurations</th>
      </tr>
      <tr>
        <td>PK</td>
        <td>id</td>
        <td>UUID</td>
      </tr>
      <tr>
        <td>FK</td>
        <td>user_id</td>
        <td>TEXT</td>
      </tr>
      <tr>
        <td></td>
        <td>activity_sequence</td>
        <td>JSONB</td>
      </tr>
      <tr>
        <td></td>
        <td>total_duration_minutes</td>
        <td>INTEGER</td>
      </tr>
      <tr>
        <td></td>
        <td>is_active</td>
        <td>BOOLEAN</td>
      </tr>
      <tr>
        <td></td>
        <td>created_at</td>
        <td>TIMESTAMPTZ</td>
      </tr>
    </table>

    <br>

    <table>
      <tr>
        <th colspan="3">user_profiles (columns written by this transaction)</th>
      </tr>
      <tr>
        <td>PK</td>
        <td>user_id</td>
        <td>TEXT</td>
      </tr>
      <tr>
        <td></td>
        <td>target_bedtime</td>
        <td>TIME</td>
      </tr>
      <tr>
        <td></td>
        <td>onboarding_step</td>
        <td>INTEGER</td>
      </tr>
      <tr>
        <td></td>
        <td>onboarding_completed</td>
        <td>BOOLEAN</td>
      </tr>
      <tr>
        <td></td>
        <td>onboarding_completed_at</td>
        <td>TIMESTAMPTZ (nullable)</td>
      </tr>
      <tr>
        <td></td>
        <td>draft_bedtime</td>
        <td>TEXT (nullable)</td>
      </tr>
      <tr>
        <td></td>
        <td>draft_activity_ids</td>
        <td>JSONB (nullable)</td>
      </tr>
    </table>

    <br>

    The remaining user_profiles columns are written by other transactions: the authentication columns by 1.1 and outfit_equipped by 2.2. The legacy columns health_connect_granted and hr_baseline_bpm are no longer written by the app (grant state is queried live from Health Connect, and the HR baseline moved to sleep_records under Section 3.1).

    Notes:

    - `app_log` receives the `onboarding_complete` entry written by the save sequence.

    - `reward_ledger`: the save sequence stamps the `last_session_date` audit anchor at the day before the onboarding day (best effort); the row itself is seeded alongside the profile at first sign-in (Section 1.1).

    - Local SharedPreferences: the save sequence refreshes the cached bedtime and routine duration held in the notification preferences, which the wind-down scheduler reads (Section 2.6). The Edit Routine save refreshes the cached duration too and re-registers the alarm, so the alarm follows a changed total.

    - Step durations (`activity_sequence` entries): each entry is `{"activity_id", "order", "duration_seconds"}`. `duration_seconds` is the chosen option's length in seconds and is optional, so no migration was needed. It is written only when the user picked a duration for that step.

      - An entry without `duration_seconds` (any routine saved before durations were selectable) falls back to `activity_library.default_duration_minutes` and runs exactly as before.
      - If that old default is not one of the activity's options (Breathing 5, Progressive Muscle Relaxation 8, Bedtime Stretching 7 minutes), the duration picker shows an extra choice, "Current (N min)", already selected next to the normal options. Leaving it alone keeps the entry without `duration_seconds`; picking another option replaces it.
      - When a routine is loaded, a stored `duration_seconds` always wins over the library default.

    - `total_duration_minutes` is recomputed from the entries on every save: all step seconds added together, rounded up to whole minutes. The routine window opens at target bedtime minus this total, so rounding up can only open it early, never late. The 15-second get-ready countdown and the 5-second countdown between activities are not part of any option or of the total.

    - Where the option sets live: in the app code (ActivityDurationOptions), not in the `activity_library` seed. Putting them in the seed would need a new column, which is a second database migration, and quick_mode is the only migration in the refactor. `activity_library` is unchanged.

    - Quick Routine (FR-1.4) never writes `routine_configurations`. It runs a shortened copy of the saved steps built in memory (QuickRoutine), so `activity_sequence` and `total_duration_minutes` stay as saved, and the routine window and wind-down alarm, which are worked out from that saved total, do not move. The only data Quick adds is the `quick_mode` marker on `routine_sessions` (Section 2.1, Data Design).

    - Stretching acceptance criterion, reworded: the earlier wording, "No Stretching option falls below the minimum needed to fit all five stretches", came from the old idea of typing free minutes, where a short setting could cut a stretch in half. With fixed options counted in whole stretches that can no longer happen, so the criterion now reads: "Every Stretching option runs whole stretches; no stretch is cut short." Quick runs the first three stretches fully; Full runs all five.

    <br>
    
    ---

    Description of Relationships

    - **`user_profiles` to `routine_configurations` (One-to-Many / Zero-or-Many):**
        - A solid line connects `user_profiles.user_id` to `routine_configurations.user_id`.

        - The mandatory-one notation (double vertical stroke) on the `user_profiles` side means a routine configuration must belong to an existing user.

        - The optional-many notation (crow's foot with a circle) on the `routine_configurations` side indicates that a single user can have zero, one, or multiple routine configurations saved over time (e.g., historical records or different variations), though typically only one is flagged via `is_active`.

    - **`activity_library` to `routine_configurations` (Indirect JSONB Reference):**

      - A dashed line labeled `activity_id refs (via JSONB)` connects `activity_library.activity_id` to the `activity_sequence` column in `routine_configurations`.

      - Instead of a traditional SQL foreign key constraint table join, individual activity IDs from the library are stored inside a structured JSON array (`JSONB`) within the `activity_sequence` column. This architecture allows the application to save a dynamic, reordered sequence of multiple library activities directly inside a single field.

### 1.3 Health Connect Permission Setup

- User Interface Design

<!-- UI Mockups -->

  Mockup scope: Grant Permissions, Health Settings.

- Front-end component(s)
  
  - HealthEducationFragment
    
    - Retired in FR-5.2 part 2: the screen was removed from onboarding_graph and its file deleted. Its numbered setup steps moved to SetupInstructionsFragment (Section 1.2) and its ongoing daily habits to the summary's Daily-habits card (FR-5.6); onboarding now goes from Arrange Routine straight to HealthGrantFragment.
    
    - Type: Fragment (Kotlin) — deleted
  
  - HealthGrantFragment
    
    - First health step, reached from the routine sequencing screen (or a cold-start resume at onboarding step 3). The Grant button behaves according to availability: when Health Connect is available it enters a loading state and launches the one-shot system permission request for the sleep session and heart rate read permissions; when the Health Connect module is missing (Android below 14) the button becomes an install action that opens the module's Play Store listing; when the device cannot run Health Connect at all the button is disabled with an unsupported message. The single permission result, whether full, partial, or denied, is treated as final for onboarding and advances immediately: step 4 is recorded and the flow continues to SetupInstructionsFragment. If both permissions are already granted on entry, the screen auto-advances once. There is no skip control. Every resume logs availability diagnostics and restores the button to its normal state; the button stays enabled while loading so a stalled request can simply be re-opened.
    
    - Type: Fragment (Kotlin)
  
  - SkipHealthBottomSheet
    
    - Deleted in FR-5.2 part 2 along with its layout: both callers were removed (HealthEducationFragment retired, the grant screen's skip control removed), so the sheet no longer exists rather than being left unused.
    
    - Type: BottomSheetDialogFragment (Kotlin) — deleted
  
  - HealthSettingsFragment
    
    - The post-onboarding permission management screen in main_graph, opened from Settings. Displays three live badges (sleep, heart rate, and sleep stages, the last mirroring the sleep permission) that read Granted or Not Granted from Health Connect on every resume, with all badges reading Not Granted when Health Connect is unavailable. A button opens the Health Connect system settings screen, and a second button opens SetupInstructionsFragment in settings mode, where Continue only returns to this screen and records no onboarding step. The screen is read-only and never re-requests permissions itself, since Health Connect suppresses repeat prompts after denials and direct management is the prescribed route from that point on. Below the two buttons a static band-fit hint row (FR-4.1) shows the shared string band_fit_guidance — identical to the instruction screen's copy — unconditionally, regardless of permission state.
    
    - Type: Fragment (Kotlin)

- Back-end component(s)

  - HealthConnectPermissionHelper

    - A singleton utility and the single source of truth for Health Connect availability and permission state, shared by the health screens and the sleep sync pipeline (Section 3.1) so they never disagree. Declares the two permissions Noctra requests as constants: read access to sleep session records (mandatory for the sync pipeline) and read access to heart rate records (optional; scoring redistributes its weight when missing). Availability: getSdkStatus maps the Health Connect SDK states, isAvailable reports whether Health Connect is present and usable, needsInstall detects the Android below 14 module case, and getInstallIntent returns the Play Store listing intent for the module. Permissions: getGrantedPermissions reads the current grant set from the permission controller, and hasSleepPermission and hasHeartRatePermission test membership. openAppManagement routes to Health Connect's per-app management page for post-denial changes, falling back to the general Health Connect settings screen. logDiagnostics writes a one-shot status line for bug reports.

    - Type: Utility object (Kotlin), androidx.health.connect.client

  - OnboardingViewModel (step updates within this transaction)

    - The shared onboarding ViewModel from 1.2 is used here only to record onboarding_step 4 when the health grant flow completes (grant result or already-granted auto-advance), keeping MainActivity's cold-start resume mapping in sync (a stored step of 3 resumes at the grant screen, 4 at the setup instructions screen, which records 5 in Section 1.2).

    - Type: ViewModel (Kotlin), cross-reference 1.2

- Object-Oriented Components

  - Class Diagram

    Summary: The transaction spans the host activity, the onboarding grant step, and the post-onboarding Health Settings screen in the interface layer, with no ViewModel or table write of its own. The grant step records its progress through the OnboardingViewModel shared from Section 1.2, while both screens that need permission state invoke HealthConnectPermissionHelper, the single source of truth that also feeds the summary badges in Section 1.2 and the sleep sync pipeline in Section 3.1. The grant screen and the settings screen additionally reach the external Health Connect framework directly for the one-shot permission request, the existing grant set, and the system settings intent, and MainActivity hosts the screens and remaps the cold-start start destination from the stored onboarding step.

    Boxes list the stereotype, the attributes a diagram should show, and the methods the flows below call. Relationships use standard UML notation: a filled diamond at the owner end for composition, a solid line with an open arrowhead for association, and a dashed line with an open arrowhead for dependency; every arrow is labelled with its relationship. SetupInstructionsFragment, which this flow hands off to, belongs to Section 1.2; the sleep sync pipeline sharing HealthConnectPermissionHelper belongs to Section 3.1; and MainActivity's auth routing, recovery deep links, and update scheduling belong to Sections 1.1, 2.6, and 2.7.

    Classes:

    - MainActivity

      Stereotype: `<<Activity>>`

      Role: Sole host activity. Hosts both navigation graphs, and its onboarding routing remaps the internal start destination from the stored onboarding_step on cold start, so a stored step of 3 lands on HealthGrantFragment and 4 on SetupInstructionsFragment.

      Methods:

      - `+ onCreate()`
      - `+ checkOnboardingStatus(navController: NavController, bottomNav: BottomNavigationView)`

    - HealthEducationFragment

      Stereotype: `<<Fragment>>`

      Role: Retired in FR-5.2 part 2 — the class was deleted. Its numbered setup steps moved to SetupInstructionsFragment (Section 1.2) and its daily-habits content to the summary card (FR-5.6); onboarding now goes from Arrange Routine directly to HealthGrantFragment.

      Methods:

      - (class deleted in FR-5.2 part 2)

    - HealthGrantFragment

      Stereotype: `<<Fragment>>`

      Role: First health step, reached from the routine sequencing screen or a cold-start resume at onboarding step 3. The Grant button gates on HealthConnectPermissionHelper: when Health Connect is available it enters a loading state and launches the one-shot permission request for sleep and heart rate, when the module is missing it opens the Play Store listing, and when the device is unsupported it stays disabled. The single result, full, partial, or denied, is treated as final and advances through advanceAfterHealthFlow, which records step 4 and navigates to SetupInstructionsFragment. If both permissions are already granted on entry the screen auto-advances once; there is no skip control; every resume logs diagnostics and restores the button.

      Attributes:

      - `- requestPermissions: ActivityResultLauncher<Set<String>>`

      Methods:

      - `+ onViewCreated()`
      - `+ onResume()`
      - `- setGrantLoading(loading: Boolean)`
      - `- refreshUiState()`
      - `- launchPermissionRequest()`
      - `- handlePermissionResult(granted: Set<String>)`
      - `- advanceAfterHealthFlow()`

    - SkipHealthBottomSheet

      Stereotype: `<<BottomSheetDialogFragment>>`

      Role: Deleted in FR-5.2 part 2 along with its layout — both of its callers were removed, so it no longer exists rather than being left unused.

      Attributes:

      - (class deleted in FR-5.2 part 2)

      Methods:

      - (class deleted in FR-5.2 part 2)

    - HealthSettingsFragment

      Stereotype: `<<Fragment>>`

      Role: Post-onboarding permission management screen in main_graph, opened from Settings. On every resume it refreshes three badges (sleep, heart rate, and sleep stages, the last mirroring the sleep permission) from HealthConnectPermissionHelper, all reading Not Granted when Health Connect is unavailable. The button opens the Health Connect system settings screen directly. The screen is read-only and never re-requests permissions.

      Methods:

      - `+ onViewCreated()`
      - `+ onResume()`
      - `- refreshStatus()`
      - `- updateBadge(badge: TextView, granted: Boolean)`
      - `- openHealthConnectSettings()`

    - HealthConnectPermissionHelper

      Stereotype: `<<object>>`

      Role: Singleton utility and single source of truth for Health Connect availability and permission state, shared with the summary badges in Section 1.2 and the sleep sync pipeline in Section 3.1. Declares the two requested permissions as constants and answers availability, install, grant-set, and membership queries; every availability answer derives from the SDK status.

      Attributes:

      - `+ READ_SLEEP_PERMISSION: String`
      - `+ READ_HEART_RATE_PERMISSION: String`

      Methods:

      - `+ isAvailable(context: Context): Boolean`
      - `+ needsInstall(context: Context): Boolean`
      - `+ getInstallIntent(): Intent`
      - `+ getGrantedPermissions(client: HealthConnectClient): Set<String>`
      - `+ hasSleepPermission(granted: Set<String>): Boolean`
      - `+ hasHeartRatePermission(granted: Set<String>): Boolean`
      - `+ logDiagnostics(context: Context)`

    - OnboardingViewModel (cross-reference Section 1.2)

      Stereotype: `<<ViewModel>>`

      Role: The nav-graph-scoped onboarding ViewModel obtained through navGraphViewModels(R.id.nav_graph), shared with the screens of Section 1.2. This transaction only records progress through updateStep: 4 when the health grant flow completes. The step write itself runs through UserProfileRepository under Section 1.2.

      Methods:

      - `+ updateStep(userId: String, step: Int)`

    - Health Connect framework

      Stereotype: `<<external>>`

      Role: The Android Health Connect framework reached through HealthConnectClient and PermissionController. External to the app's class model; drawn as a boundary box. The module install listing on Android below 14 is a Play Store surface returned by getInstallIntent.

      Methods used here:

      - `getSdkStatus()`, `getOrCreate(context)`, `getGrantedPermissions()`, `createRequestPermissionResultContract()`, `ACTION_HEALTH_CONNECT_SETTINGS`

    Not included: UserSession supplies the signed-in user id at both step-recording call sites and UserProfileRepository performs the step write, both modeled in Section 1.2; OnboardingSummaryFragment is the handoff destination this flow navigates to (Section 1.2); and HealthConnectPermissionHelper declares openAppManagement, which no screen calls since HealthSettingsFragment opens the system intent directly, and getSdkStatus, which only the helper's own availability checks reach.

    Relationships:

    - `MainActivity → each health fragment`: association (solid open arrow), hosts. The grant screen is an onboarding_graph destination inside the activity's NavHost; HealthSettings is a main_graph destination opened from Settings.
    - `HealthGrantFragment → OnboardingViewModel`: dependency (dashed open arrow), records completion. advanceAfterHealthFlow invokes updateStep(userId, 4) after a grant result or the already-granted auto-advance, then navigates to SetupInstructionsFragment.
    - `HealthSettingsFragment → SetupInstructionsFragment`: association (solid open arrow), opens. The entry-point button navigates with settingsMode=true, where Continue only pops back.
    - `HealthGrantFragment → HealthConnectPermissionHelper`: dependency (dashed open arrow), invokes. Availability and install gating through isAvailable and needsInstall, the Play Store intent, the grant-set read, the membership checks, resume diagnostics, and the two permission constants.
    - `HealthSettingsFragment → HealthConnectPermissionHelper`: dependency (dashed open arrow), invokes. logDiagnostics, isAvailable, getGrantedPermissions, hasSleepPermission, and hasHeartRatePermission feed the three badges.
    - `HealthGrantFragment → Health Connect framework`: dependency (dashed open arrow), invokes. Launches the one-shot request through createRequestPermissionResultContract and reads the existing grant set through HealthConnectClient.getOrCreate.
    - `HealthSettingsFragment → Health Connect framework`: dependency (dashed open arrow), invokes. Reads the grant set through HealthConnectClient.getOrCreate and opens the system settings screen through ACTION_HEALTH_CONNECT_SETTINGS.
    - `HealthConnectPermissionHelper → Health Connect framework`: dependency (dashed open arrow), invokes. Reads the SDK status and the permission controller's grant set, and exposes both requested permissions as constants.

  - Sequence Diagram

    Summary: Two flows cover this transaction: grant permissions and health settings. (The former health-sync flow was removed in FR-5.2 part 2 when HealthEducationFragment was retired.) Participants are listed in left-to-right order, and each flow draws only the subset its steps use. Solid arrows are calls, dashed arrows are returns; bracketed text marks a branch condition.

    Participants (left to right): User, HealthGrantFragment, SetupInstructionsFragment, HealthSettingsFragment, OnboardingViewModel, HealthConnectPermissionHelper, Health Connect framework.

    Flow 1: Grant permissions

    1. User → HealthGrantFragment: open Grant Permissions from Arrange Routine (Section 1.2) or a cold-start resume at stored onboarding step 3 (Section 1.1 Flow 1).
    2. HealthGrantFragment → HealthConnectPermissionHelper: on entry, isAvailable(context) gates the check for permissions already granted.
    3. HealthGrantFragment → Health Connect framework: HealthConnectClient.getOrCreate(context) provides the client.
    4. HealthGrantFragment → HealthConnectPermissionHelper: getGrantedPermissions(client), hasSleepPermission(granted), and hasHeartRatePermission(granted) read the existing grant set.
    Branch, both already granted: the entry check finds sleep and heart rate granted, so advanceAfterHealthFlow() records step 4 and navigates to Setup Instructions without showing a request (Section 1.2).
    5. HealthGrantFragment → HealthConnectPermissionHelper: onResume runs refreshUiState(): logDiagnostics() writes the status line and the Grant button is restored from isAvailable() and needsInstall(), disabled when the device cannot run Health Connect.
    6. User → HealthGrantFragment: tap the Grant button.
    7. HealthGrantFragment → HealthConnectPermissionHelper: isAvailable(context) passes; setGrantLoading(true) dims the button to its opening state with a spinner while it stays tappable so a stalled request re-opens.
    Branch, module missing: the tap takes the needsInstall() path and startActivity(getInstallIntent()) opens the Health Connect module's Play Store listing.
    8. HealthGrantFragment → Health Connect framework: launchPermissionRequest() launches the one-shot request for READ_SLEEP_PERMISSION and READ_HEART_RATE_PERMISSION through createRequestPermissionResultContract().
    9. User → HealthGrantFragment: respond to the permission prompt with a full, partial, or denied result.
    10. HealthGrantFragment → HealthGrantFragment: handlePermissionResult(granted) treats the single result as final.
    11. HealthGrantFragment → OnboardingViewModel: advanceAfterHealthFlow() records step 4 through updateStep(userId, 4).
    12. HealthGrantFragment → SetupInstructionsFragment: advanceAfterHealthFlow() then navigates to Setup Instructions (Section 1.2), whose Continue records step 5 and opens You're All Set.

    Flow 2: Health settings

    1. User → HealthSettingsFragment: open Health Settings from the Health Connect row in Settings (Section 1.4); onResume runs refreshStatus().
    2. HealthSettingsFragment → HealthConnectPermissionHelper: logDiagnostics() writes the status line and isAvailable(context) decides whether Health Connect is usable.
    3. HealthSettingsFragment → Health Connect framework: HealthConnectClient.getOrCreate(context) provides the client when Health Connect is available.
    4. HealthSettingsFragment → HealthConnectPermissionHelper: getGrantedPermissions(client), hasSleepPermission(granted), and hasHeartRatePermission(granted) read the grant set.
    5. HealthSettingsFragment → HealthSettingsFragment: updateBadge() renders the sleep, heart rate, and sleep stages badges as Granted or Not Granted, the stages badge mirroring sleep; with Health Connect unavailable all three read Not Granted.
    6. User → HealthSettingsFragment: tap Open Health Connect Settings.
    7. HealthSettingsFragment → Health Connect framework: openHealthConnectSettings() starts the ACTION_HEALTH_CONNECT_SETTINGS system screen.

- Data Design

  - This transaction writes no tables. Permission grants live in Health Connect itself and are queried fresh on every screen appearance; nothing about grant state is persisted in Noctra's database. The user_profiles.health_connect_granted column exists in earlier migrations but the app no longer writes it, and the HR baseline moved to sleep_records.hr_baseline_at_scoring under the sleep sync pipeline (Section 3.1). The only Noctra-side writes are the onboarding_step updates on the user_profiles row, whose columns are owned by transaction 1.2.

### 1.4 Settings

- User Interface Design

<!-- UI Mockups -->

  Mockup scope: Settings, plus its dialogs.

- Front-end component(s)

  - SettingsFragment 

    - The single screen for account, routine, and notification preferences, opened from the user profile tab. Renders the sections as labeled rows and controls. Account section: read-only display name and email values, a Change Password row that opens a dialog pre-filled with the current email and sends a reset link through SettingsViewModel, and a Delete Account row that shows a confirmation dialog but keeps deletion disabled with an explanatory toast. Routine section: a bedtime pill that opens BedtimePickerBottomSheet and applies the picked time through SettingsViewModel. Notification section: a wind-down switch that saves the preference and immediately reschedules or cancels the alarm, a morning score switch that saves the preference only, a Notification Permissions row that requests POST_NOTIFICATIONS on Android 13 and above or opens the system notification settings when already granted, and an Alarm Permissions row that opens the exact-alarm system settings page. Health Connect section: a status row (green dot when fully connected, yellow when partial, no dot when disconnected, with a matching subtitle) that re-reads permission state on every resume and navigates to HealthSettingsFragment, followed by a Help center row that navigates to helpCenterFragment — the primary entry point to the in-app help center. Footer rows: Check for updates, which runs the startup update checker manually with explicit feedback (Section 2), Privacy Policy and Terms of Use links, and the app version. The Sign Out button shows a confirmation dialog, then clears the inventory cache and the in-memory state of the companion, social, and routine ViewModels, ends the Supabase session, and navigates to the auth graph with the back stack cleared.

    - Type: Fragment (Kotlin) 

  - HelpCenterFragment / BrandSelectionFragment / CauseListFragment / HelpArticleFragment

    - The in-app help center under ui/help, entered from the Settings Help center row. The home (S1) shows the leader's updated mockup: heading "Explore the help center" with a right-aligned "7 topics", then four cards — Sleep Data Capturing (highlighted light-purple) with rows "No sleep data getting captured" (brand selection, cause flow), "How do I start sleep data capturing?" (brand selection, start flow → one per-app article) and "What if I don't set up sleep data capturing?" (article A1); Streaks & Rewards with A2 and A4; Your Routine with A5; Sleep Insights with A3. Notifications, Your Shleepy Companion and Account were removed. Brand selection (S2) takes a "flow" nav argument (default "cause"): the cause flow routes to a per-app cause list (S3; Gadgetbridge / Samsung Health / Google Health — routing only, nothing is stored), while the start flow routes straight to the shared article with id "start" plus the picked appId — both flows now show white rounded brand cards (bold label + chevron + thin border) instead of plain rows, and the start flow overrides the breadcrumb ("Sleep Data Capturing › How do I start sleep data capturing?") and subtitle in code from existing strings (no new resources). One generic article screen (S4–S6 plus the five new articles A1–A5 and the three per-app start articles B1–B3) renders static blocks. The start articles share a shape: Title, muted intro, then a Quicklinks card (small muted-grey label, bold dark-purple rows with a chevron, thin dividers) whose rows smooth-scroll the article's ScrollView to the matching top-level section heading (window coordinates, so nested cards do not skew the offset), then Heading + Steps cards — each start Section is ONE merged Steps card holding titled groups (bold near-black group titles, a 1dp divider between groups, numbering restarting at 1 per group; the legacy flat Steps path renders exactly as before), followed by the Health Connect note (its own string, not the shared chip note) and a flat numbered list; step children recurse as indented "• " bullets (a trailing child may carry an indented plain paragraph instead of a bullet), and a start article's breadcrumb breaks into two lines ending with the app segment ("Sleep Data Capturing ›" / "How do I start sleep data capturing? › <App>"). The block model gained Block.Quicklinks (label + section-indexed rows), Steps.groups with StepGroup, and the recursive Step.children/bulleted fields for this flow. The block model grew for the new articles: Card (optional bold title, optional body, optional plain bullet list), CheckList (green rounded-square badge + white check), CrossList (red rounded-square + white x), IconPair (two centered columns, each a round coloured icon above small centered text — yellow moon-with-star for Dream Tokens, purple trending-up for Shleepy's level), Group (ONE white card containing its children — A3 puts both tables, both headings and the closing paragraph in a single card, with only the article title and intro outside), and Table (bold header row, thin #E4DEF5 dividers, centered and left-aligned variants) — alongside the existing Title/Heading/Paragraph/Note/Steps. Intros and footers are muted paragraphs outside any card with inline **bold**. Global style: ==chips== are bold as well as yellow-backgrounded, every help text view and span carries Poppins explicitly (poppinsbold titles, poppinsregular body; HelpText.render takes the faces), and inline **bold** in muted body text keeps the surrounding colour. Inline links `[label ↗]` render purple, underlined and with the trailing ↗ kept inside the spans; each link resolves through a per-article ordered action list (HelpContent.linkActionsFor) consumed at render time by HelpArticleFragment. All six links of the Gadgetbridge start article are wired: F-Droid, the Gadgetbridge Pairing guide and the Xiaomi Cloud Tokens Extractor open in the default browser through ACTION_VIEW (ActivityNotFoundException ⇒ silent no-op; the visible label keeps the "PiortMachowski" typo while the URL spells Piotr), and the three token pointers smooth-scroll — through the same window-coordinate helper the Quicklinks rows use — to the Section 2 heading, the bold "Getting an Authentication token from Zepp" line and the bold "…from Mi Fitness" line respectively (targets are collected while rendering and guarded so a missing view does nothing). Links with no configured action, and every link outside this article, stay styled no-ops. Article A2's breadcrumb is special-cased to exactly "Sleep Data Capturing › How do streaks work?" per the mockup (TODO(❓)); other A-series breadcrumbs are [category, title]. The "Noctra doesn't have permissions to read" article (S4) is one shared block list reused under all three apps, differing only in the breadcrumb's app segment. All copy lives in res/values/strings_help_center.xml; there is no server, fetch path, sync message or notification, an unknown article id renders an empty screen instead of crashing, and the renderer never formats a string that lacks the %1$s placeholder (bare "%" cells like "50%" must not reach String.format). Breadcrumbs are plain text, the back arrow is normal back navigation, and external links either open a configured URL, scroll to a configured target, or stay styled no-ops.

    - Type: Fragments (Kotlin)

  - BedtimePickerBottomSheet

    - The shared bottom-sheet time picker, also opened from Section 1.2. The bedtime pill opens it with the current bedtime, and the picked time is applied through SettingsViewModel.updateTargetBedtime.

    - Type: BottomSheetDialogFragment (Kotlin)

- Back-end component(s)

  - SettingsViewModel 

    - Obtained per fragment through viewModels(). Holds SettingsUiState (displayName, email, targetBedtime, isEmailVerified, HealthConnectStatus, healthConnectSubtitle) and a SettingsState sealed class (Idle, Loading, PasswordResetSent, VerificationSent, Error) for one-shot results. loadProfile reads the profile through UserProfileRepository.getOrCreateProfile. updateTargetBedtime persists the new bedtime, refreshes the local notification settings cache, and reschedules the wind-down notification through WindDownNotificationScheduler (Section 2.6). checkHealthConnectStatus queries Health Connect availability and the granted permission set, then derives Disconnected, Partial, or FullyConnected plus the subtitle text shown on the health row. sendPasswordReset calls AuthRepository with errors mapped through AuthErrorMapper. resetState returns the one-shot state to Idle after the fragment has consumed it.

    - Type: ViewModel (Kotlin) 

  - UserProfileRepository

    - Cross-reference Sections 1.1 and 1.2. For this transaction, getOrCreateProfile feeds loadProfile with the display name, email, target bedtime, and verification flag, and updateTargetBedtime writes target_bedtime when the bedtime pill applies a new time; the column is owned by Section 1.2.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - AuthRepository

    - Cross-reference Section 1.1. For this transaction, sendPasswordReset calls resetPassword with the noctra://reset-password redirect for the Change Password row, with failures mapped to user-facing wording by AuthErrorMapper.

    - Type: Repository (Kotlin), Supabase Auth client

  - NotificationPreferences

    - Cross-reference Section 1.2. The SharedPreferences store behind the Notification section: the fragment reads the wind-down and morning score toggles when the screen opens and writes them on switch changes, and updateTargetBedtime refreshes the cached bedtime the scheduler reads.

    - Type: Utility object (Kotlin), SharedPreferences

  - WindDownNotificationScheduler

    - Cross-reference Sections 1.2 and 2.1. Applies scheduling changes immediately: the wind-down switch calls scheduleNext to reschedule or cancel the alarm, and updateTargetBedtime calls it after a bedtime change.

    - Type: Singleton object (Kotlin), AlarmManager

  - HealthConnectPermissionHelper

    - Cross-reference Sections 1.2 and 1.3. checkHealthConnectStatus derives the health row's state from availability and the granted permission set: Disconnected when Health Connect is unavailable or nothing is granted, Partial for one of the two permissions, and FullyConnected for both, each with its subtitle text.

    - Type: Utility object (Kotlin), androidx.health.connect.client

- Object-Oriented Components

  - Class Diagram

    Summary: Settings is a hub transaction: one screen and one ViewModel in its own layers, with every other participant owned elsewhere and drawn here as a cross-reference. SettingsFragment renders the four sections and the footer rows, builds its three confirmation dialogs inline, and forwards each preference change to SettingsViewModel, which exposes two observable states, the rendered profile state and the one-shot result state. The ViewModel delegates the profile read and the bedtime write to UserProfileRepository, password reset to AuthRepository, the cache refresh and alarm rescheduling to the notification components of Section 2.6, and the health row's derivation to HealthConnectPermissionHelper and the external Health Connect framework, while Sign Out reaches the Supabase Auth client directly from the fragment.

    Boxes list the stereotype, the attributes a diagram should show, and the methods the flows below call; the sealed state type lists its members instead. Relationships use standard UML notation: a filled diamond at the owner end for composition, a solid line with an open arrowhead for association, and a dashed line with an open arrowhead for dependency; every arrow is labelled with its relationship. SettingsFragment is a main_graph destination opened from the profile tab of Section 1.5, the health row navigates to HealthSettingsFragment from Section 1.3, the update row's checker and dialog belong to Section 2, and the host activity's routing belongs to Sections 1.1 to 1.3.

    Classes:

    - SettingsFragment

      Stereotype: `<<Fragment>>`

      Role: The single screen for account, routine, and notification preferences, opened from the profile tab. Renders the sections as labeled rows; the reset request, logout, and delete account dialogs are built from layouts inside the fragment rather than dialog classes, and delete stays disabled behind an explanatory toast. The bedtime pill opens BedtimePickerBottomSheet; both notification switches read and write NotificationPreferences and the wind-down switch reschedules immediately; the permission rows open the system permission surfaces; the health row shows the live Health Connect status and navigates to HealthSettingsFragment; the update row runs the Section 2 checker; and Sign Out clears the caches and ViewModels, ends the Supabase session, and navigates to the auth graph with the back stack cleared.

      Attributes:

      - `- viewModel: SettingsViewModel`
      - `- notificationPermissionLauncher: ActivityResultLauncher<String>`

      Methods:

      - `+ onViewCreated()`
      - `+ onResume()`
      - `- checkForUpdatesManually()`
      - `- setupDialogSize(dialog: AlertDialog)`
      - `- showResetPasswordDialog()`
      - `- formatBedtime(raw: String?): String`
      - `- showBedtimePicker(current: String?)`
      - `- showLogoutConfirmation()`
      - `- showDeleteAccountConfirmation()`
      - `- performLogout()`
      - `- openUrl(url: String)`
      - `- requestNotificationPermission()`
      - `- openAppNotificationSettings()`
      - `- requestAlarmPermissionManually()`

    - SettingsViewModel

      Stereotype: `<<ViewModel>>`

      Role: Obtained per fragment through viewModels(). Loads the profile, persists bedtime changes, derives the health row status, sends the password reset link, and holds the two states the screen observes; every persistence call goes through the repositories below.

      Attributes:

      - `- userProfileRepository: UserProfileRepository`
      - `- authRepository: AuthRepository`
      - `+ profileState: StateFlow<SettingsUiState>`
      - `+ settingsState: StateFlow<SettingsState>`

      Methods:

      - `+ loadProfile(context: Context)`
      - `+ updateTargetBedtime(context: Context, newBedtime: String)`
      - `+ sendPasswordReset(email: String)`
      - `+ checkHealthConnectStatus(context: Context)`
      - `+ resetState()`

    - SettingsState (nested in SettingsViewModel)

      Stereotype: `<<sealed class>>`

      Members: Idle, Loading, PasswordResetSent, VerificationSent, Error(message).

    - SettingsUiState

      Stereotype: `<<data class>>`

      Attributes:

      - `+ displayName: String`
      - `+ email: String?`
      - `+ targetBedtime: String?`
      - `+ isEmailVerified: Boolean`
      - `+ healthConnectStatus: HealthConnectStatus (Disconnected, Partial, FullyConnected)`
      - `+ healthConnectSubtitle: String`

    - UserProfileRepository (cross-reference Sections 1.1 and 1.2)

      Stereotype: `<<Repository>>`

      Role: Owns user_profiles. For this transaction, getOrCreateProfile feeds loadProfile with the display name, email, target bedtime, and verification flag, and updateTargetBedtime writes target_bedtime when the bedtime pill applies a new time. The remaining methods belong to Sections 1.1, 1.2, and 1.3.

      Methods:

      - `+ getOrCreateProfile(userId: String): UserProfile`
      - `+ updateTargetBedtime(userId: String, bedtime: String)`

    - AuthRepository (cross-reference Section 1.1)

      Stereotype: `<<Repository>>`

      Role: Wraps the Supabase Auth client. For this transaction, the ViewModel's sendPasswordReset calls resetPassword with the noctra://reset-password redirect so the recovery link re-enters the app; failures are mapped to user-facing wording by AuthErrorMapper.

      Methods:

      - `+ resetPassword(email: String)`

    - NotificationPreferences (cross-reference Section 1.2)

      Stereotype: `<<object>>`

      Role: Local SharedPreferences store behind the Notification section. The fragment reads the wind-down and morning score toggles when the screen opens and writes them on switch changes, and updateTargetBedtime refreshes the cached bedtime that the scheduler reads.

      Methods:

      - `+ isWindDownEnabled(context: Context): Boolean`
      - `+ setWindDownEnabled(context: Context, enabled: Boolean)`
      - `+ isMorningScoreEnabled(context: Context): Boolean`
      - `+ setMorningScoreEnabled(context: Context, enabled: Boolean)`
      - `+ updateCachedSettings(context: Context, bedtime: String?, durationMinutes: Int?)`

    - WindDownNotificationScheduler (cross-reference Sections 1.2 and 2.1)

      Stereotype: `<<object>>`

      Role: Registers the next wind-down alarm from the cached settings. The wind-down switch calls it immediately to apply or cancel the alarm, and updateTargetBedtime calls it after a bedtime change.

      Methods:

      - `+ scheduleNext(context: Context)`

    - HealthConnectPermissionHelper (cross-reference Sections 1.2 and 1.3)

      Stereotype: `<<object>>`

      Role: Availability and permission reads behind the health row. checkHealthConnectStatus derives Disconnected when Health Connect is unavailable or nothing is granted, Partial for one of the two permissions, and FullyConnected for both, each with its subtitle text; a failed read falls back to Disconnected.

      Methods:

      - `+ isAvailable(context: Context): Boolean`
      - `+ getGrantedPermissions(client: HealthConnectClient): Set<String>`
      - `+ hasSleepPermission(granted: Set<String>): Boolean`
      - `+ hasHeartRatePermission(granted: Set<String>): Boolean`

    - BedtimePickerBottomSheet (cross-reference Section 1.2)

      Stereotype: `<<BottomSheetDialogFragment>>`

      Role: The shared bedtime sheet. The settings pill opens it with the current bedtime and applies the picked time through SettingsViewModel.updateTargetBedtime.

      Methods:

      - `+ configure(currentBedtime: String?, onSave: (String) -> Unit): BedtimePickerBottomSheet`

    - Supabase Auth client

      Stereotype: `<<external>>`

      Role: Supabase GoTrue client reached through SupabaseClient.client.auth. External to the app's class model; drawn as a boundary box.

      Methods used here:

      - `signOut()`, `currentUserOrNull()`, `resetPasswordForEmail()`

    - Health Connect framework

      Stereotype: `<<external>>`

      Role: The Android Health Connect framework reached through HealthConnectClient. External to the app's class model; drawn as a boundary box and modeled in full in Section 1.3.

      Methods used here:

      - `getOrCreate(context)`, `getGrantedPermissions()`

    Not included: UserSession supplies the signed-in user id at the load and bedtime-write call sites; the update check row delegates to UpdateChecker and UpdateFlowDialogFragment under Section 2; performLogout clears the inventory cache and the companion, social, and routine ViewModels, which belong to Sections 2.1 to 2.3.

    Relationships:

    - `SettingsFragment → SettingsViewModel`: dependency (dashed open arrow), observes and drives. The fragment collects profileState and settingsState and invokes loadProfile, updateTargetBedtime, checkHealthConnectStatus, sendPasswordReset, and resetState.
    - `SettingsViewModel → SettingsState`: association (solid open arrow), contains. SettingsState is declared inside the ViewModel and reaches the fragment as the settingsState flow for one-shot results.
    - `SettingsViewModel → SettingsUiState`: association (solid open arrow), holds. The backing _profileState exposes profileState, which the fragment renders into the display name, email, bedtime pill, and health row.
    - `SettingsViewModel → UserProfileRepository`: dependency (dashed open arrow), delegates. loadProfile reads through getOrCreateProfile and updateTargetBedtime persists the picked bedtime.
    - `SettingsViewModel → AuthRepository`: dependency (dashed open arrow), delegates. sendPasswordReset calls resetPassword for the Change Password row.
    - `SettingsViewModel → NotificationPreferences`: dependency (dashed open arrow), invokes. updateTargetBedtime refreshes the cached bedtime through updateCachedSettings.
    - `SettingsViewModel → WindDownNotificationScheduler`: dependency (dashed open arrow), invokes. updateTargetBedtime reschedules the wind-down alarm through scheduleNext.
    - `SettingsViewModel → HealthConnectPermissionHelper`: dependency (dashed open arrow), invokes. checkHealthConnectStatus reads availability and the grant set to derive the health row state.
    - `SettingsViewModel → Health Connect framework`: dependency (dashed open arrow), invokes. checkHealthConnectStatus obtains the client through getOrCreate before reading the grant set.
    - `SettingsFragment → NotificationPreferences`: dependency (dashed open arrow), invokes. Reads both notification toggles when the screen opens and writes them on switch changes.
    - `SettingsFragment → WindDownNotificationScheduler`: dependency (dashed open arrow), invokes. The wind-down switch calls scheduleNext immediately to apply or cancel the alarm.
    - `SettingsFragment → BedtimePickerBottomSheet`: composition (filled diamond at SettingsFragment), opens. showBedtimePicker configures the sheet with the current bedtime and applies the picked time through the ViewModel.
    - `SettingsFragment → Supabase Auth client`: dependency (dashed open arrow), invokes. performLogout ends the session with signOut, and the email row falls back to currentUserOrNull when the profile carries no email.
    - `AuthRepository → Supabase Auth client`: dependency (dashed open arrow), invokes. resetPassword calls resetPasswordForEmail with the noctra://reset-password redirect.

  - Sequence Diagram

    Summary: Seven flows cover this transaction: open settings, change password, change bedtime, notification preferences, sign out, delete account, and open health settings. Participants are listed in left-to-right order, and each flow draws only the subset its steps use. Solid arrows are calls, dashed arrows are returns; bracketed text marks a branch condition.

    Participants (left to right): User, SettingsFragment, BedtimePickerBottomSheet, SettingsViewModel, NotificationPreferences, WindDownNotificationScheduler, HealthConnectPermissionHelper, UserProfileRepository, AuthRepository, Supabase Auth client, Health Connect framework.

    Flow 1: Open settings

    1. User → SettingsFragment: open Settings through the settings icon on the profile tab (Section 1.5).
    2. SettingsFragment → NotificationPreferences: isWindDownEnabled(context) and isMorningScoreEnabled(context) set the two switches when the screen opens.
    3. SettingsFragment → SettingsViewModel: the fragment observes profileState and settingsState; loadProfile(context) and checkHealthConnectStatus(context) then request the profile and the health row state.
    4. SettingsViewModel → UserProfileRepository: getOrCreateProfile(userId) returns the display name, email, target bedtime, and verification flag.
    5. SettingsViewModel → SettingsFragment: profileState emits the profile; the fragment renders the display name and bedtime pill, and the email falls back to the session account when the profile carries none.
    6. SettingsViewModel → HealthConnectPermissionHelper: isAvailable(context) gates the health row read.
    Branch, unavailable: the helper reports no Health Connect and profileState emits Disconnected with the Not available on this device subtitle.
    7. SettingsViewModel → Health Connect framework: HealthConnectClient.getOrCreate(context) provides the client.
    8. SettingsViewModel → HealthConnectPermissionHelper: getGrantedPermissions(client), hasSleepPermission(granted), and hasHeartRatePermission(granted) read the grant set.
    Branch, read failure: a thrown read falls back to Disconnected with the Not connected subtitle.
    9. SettingsViewModel → SettingsFragment: profileState emits FullyConnected, Partial, or Disconnected; the fragment shows the green dot, the yellow dot, or no dot with the matching subtitle.
    10. SettingsFragment → SettingsViewModel: onResume runs checkHealthConnectStatus(context) again so returning to the screen re-reads the status (steps 6 to 9).

    Flow 2: Change password

    1. User → SettingsFragment: tap Change Password.
    2. SettingsFragment → SettingsFragment: showResetPasswordDialog() inflates the dialog and pre-fills the email from profileState.
    3. User → SettingsFragment: tap Send with a valid address; the dialog dismisses.
    Branch, invalid email: an address that fails EMAIL_ADDRESS validation keeps the dialog open and shows the Please enter a valid email toast.
    4. SettingsFragment → SettingsViewModel: sendPasswordReset(email) sends the request.
    5. SettingsViewModel → AuthRepository: resetPassword(email) requests the link with the noctra://reset-password redirect.
    6. AuthRepository → Supabase Auth client: resetPasswordForEmail(email, redirectUrl) delivers the mail.
    7. SettingsViewModel → SettingsFragment: settingsState becomes PasswordResetSent; the fragment shows the Reset link sent to your email! toast and resetState() returns it to Idle.
    Branch, failure: resetPassword throws and settingsState becomes Error; AuthErrorMapper.userMessage() maps the wording, which the fragment toasts before resetState() returns it to Idle.

    Flow 3: Change bedtime

    1. User → SettingsFragment: tap the bedtime pill.
    2. SettingsFragment → BedtimePickerBottomSheet: showBedtimePicker(current) opens the sheet through configure(currentBedtime, callback).
    3. User → BedtimePickerBottomSheet: pick a time and tap Save.
    4. BedtimePickerBottomSheet → SettingsFragment: the callback carries the picked time as HH:mm:ss.
    5. SettingsFragment → SettingsViewModel: updateTargetBedtime(context, newBedtime) applies the picked time.
    6. SettingsViewModel → UserProfileRepository: updateTargetBedtime(userId, bedtime) writes target_bedtime.
    7. SettingsViewModel → NotificationPreferences: updateCachedSettings(context, bedtime) refreshes the cached bedtime the scheduler reads.
    8. SettingsViewModel → WindDownNotificationScheduler: scheduleNext(context) reschedules the wind-down alarm.
    9. SettingsViewModel → SettingsFragment: profileState emits the new bedtime and the pill shows the picked time.

    Flow 4: Notification preferences

    1. User → SettingsFragment: toggle the wind-down switch.
    2. SettingsFragment → NotificationPreferences: setWindDownEnabled(context, enabled) saves the preference.
    3. SettingsFragment → WindDownNotificationScheduler: scheduleNext(context) applies or cancels the alarm immediately.
    4. User → SettingsFragment: toggle the morning score switch.
    5. SettingsFragment → NotificationPreferences: setMorningScoreEnabled(context, enabled) saves the preference and no alarm change follows.
    6. User → SettingsFragment: tap Notification Permissions.
    7. SettingsFragment → User: requestNotificationPermission() launches the POST_NOTIFICATIONS prompt on Android 13 and above when the permission is missing; when the prompt reports granted the fragment shows the Notifications enabled toast.
    Branch, already granted or older version: openAppNotificationSettings() opens the app's system notification settings page instead.
    8. User → SettingsFragment: tap Alarm Permissions.
    9. SettingsFragment → SettingsFragment: requestAlarmPermissionManually() opens the exact-alarm settings page on Android 12 and above; older versions show the Exact alarms are not restricted on this version toast.

    Flow 5: Sign out

    1. User → SettingsFragment: tap Sign Out.
    2. SettingsFragment → SettingsFragment: showLogoutConfirmation() shows the Logout? confirmation dialog.
    3. User → SettingsFragment: tap Yes, Logout to confirm.
    4. SettingsFragment → SettingsFragment: performLogout() clears the inventory cache and resets the companion, social, and routine ViewModels (Sections 2.1 to 2.3).
    5. SettingsFragment → Supabase Auth client: signOut() ends the session.
    6. SettingsFragment → SettingsFragment: navigate to the auth graph with the back stack cleared (Section 1.1).
    Branch, cancel: the negative button dismisses the dialog and nothing changes.

    Flow 6: Delete account

    1. User → SettingsFragment: tap Delete Account.
    2. SettingsFragment → SettingsFragment: showDeleteAccountConfirmation() shows the confirmation dialog.
    3. User → SettingsFragment: tap Delete Account in the dialog.
    4. SettingsFragment → SettingsFragment: deletion stays disabled, so the fragment shows the Account deletion is disabled for safety toast and closes the dialog.
    Branch, cancel: the negative button dismisses the dialog and nothing changes.

    Flow 7: Open health settings

    1. User → SettingsFragment: tap the Health Connect row.
    2. SettingsFragment → SettingsFragment: the health row navigates to Health Settings (Section 1.3).

- Data Design

  - user_profiles (read and written by this transaction): reads display_name, email, is_email_verified, and target_bedtime, and writes target_bedtime when the bedtime is changed. The columns are owned by transactions 1.1 and 1.2.

  - SharedPreferences (NotificationPreferences): local device storage rather than a database table, holding the wind-down and morning score toggles plus the cached bedtime and routine duration that the notification scheduler reads (Section 2.6).

### 1.5 User Profile

- User Interface Design

<!-- UI Mockups -->

  Mockup scope: Profile, Edit Display Name dialog.

- Front-end component(s)

  - UserProfileFragment 
    
    - The Profile tab root destination. The header offers edit display name, settings, add friend (with a pending request count badge), and trophy actions. The body shows the display name, email, the three lifetime stats (current streak, longest streak, routines completed), and the companion stage block: stage name and number, the XP progress message toward the next stage, the stage expression face, and the Lottie avatar rendering the equipped outfit frozen on its charged frame, with a small spinner while a new composition resolves. The edit icon opens EditDisplayNameDialog. Settings, add friend, and trophy navigate to SettingsFragment, SocialFragment, and LeaderboardFragment; the bottom navigation bar stays visible since this is a tab root destination. The pending friend request count is fetched through FriendshipRepository and displayed both as a header badge and as the Profile tab badge on the bottom navigation bar. Loading shows a pulsing skeleton until the first successful load, refreshes keep the content visible under the swipe-refresh spinner, and the offline state replaces the content with a retry view. The profile and the request count reload on every resume. Streak rules (P7, SRS UC-1.5.1): the Current Streak stat carries an ⓘ, and tapping it opens the Streak Rules sheet (StreakRulesSheet, Section 2.1); closing the sheet leaves the Profile as it was. While the first miss is set and the streak is above zero, a warning icon and "At risk" show next to the number. Both only read the ledger the screen already loaded; nothing is written.

    - Type: Fragment (Kotlin) 

  - EditDisplayNameDialog

    - A dialog for changing the display name, opened from the profile header. configure() takes the current name and a callback carrying the new name, which the fragment forwards to UserProfileViewModel.updateDisplayName.

    - Type: DialogFragment (Kotlin)
	
- Back-end component(s)

  - UserProfileViewModel

    - An AndroidViewModel, since connectivity observation needs the application context, obtained per fragment through viewModels(). Exposes profileData: StateFlow<ProfileUiState> holding displayName, email, currentStreak, streakAtRisk (StreakRules.isAtRisk on the same ledger read: first miss set and streak above zero), longestStreak, routinesCompleted, stageNumber, stageName, xpToNextStageMessage, stageAvatarRes, outfitAsset, isOffline, isLoading, and hasLoaded. loadProfile checks connectivity first, then reads the profile, the reward ledger (current streak, longest streak, and total XP), the completed-session count, the companion evolution stage derived from total XP with the matching XP-to-next-stage message, and the equipped outfit's asset name for the avatar; a failure while online leaves the last loaded state in place. The init block observes connectivity pushes: going offline flips to the offline state immediately, and reconnecting while that state is showing triggers an automatic reload. updateDisplayName persists through UserProfileRepository and updates the local state at once so the change appears without a refetch. retry clears the offline state and reloads. getAvatarResForStage maps the five evolution stages to their expression drawables.

    - Type: AndroidViewModel (Kotlin)

  - FriendshipRepository

    - Used here only for getPendingRequestCount, which returns the number of incoming friend requests waiting on the user; the count feeds both the header badge and the bottom navigation Profile tab badge.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - UserProfileRepository

    - Cross-reference Sections 1.1 and 1.2. For this transaction, getOrCreateProfile feeds loadProfile with the display name, email, and equipped outfit id, and updateDisplayName writes display_name; the column is owned by Section 1.1.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - RewardLedgerRepository

    - Cross-reference Sections 1.2 and 2.2. For this transaction, getRewardLedger supplies the current streak, the longest streak, and the total XP behind the three stats and the evolution stage; the table is written by the routine and reward flows of Module 2.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - RoutineSessionRepository

    - Cross-reference Section 2.1. For this transaction, countCompletedSessions returns the completed-session total shown as the third stat.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - ShopRepository

    - Cross-reference Section 2.2. For this transaction, getAllShopItems resolves the equipped outfit id from the profile to the avatar's item asset, falling back to default when the lookup fails.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - CompanionEvolutionUseCase

    - Cross-reference Section 2.2. For this transaction, execute(totalXp) maps the ledger's total XP to the stage level and stage name (Depleted, Awakening, Charged, Overdrive, Zen Master); the ViewModel builds the XP-to-next-stage message from the same 1500, 5000, 15000, and 50000 XP thresholds.

    - Type: Use Case class (Kotlin)

  - NetworkObserver

    - Point-in-time connectivity checks over ConnectivityManager. loadProfile calls checkNow before the requests run and again on failure to decide between the offline state and a logged error; its isConnected flow is what ConnectivityMonitor collects process-wide.

    - Type: Utility class (Kotlin), ConnectivityManager

  - ConnectivityMonitor

    - The app's single source of truth for live connectivity, started once from NoctraApplication.onCreate: one NetworkObserver's push callbacks feed a hot isOnline StateFlow. The ViewModel's init block collects it, so dropping offline flips this screen immediately and reconnecting while the placeholder shows triggers a reload.

    - Type: Utility object (Kotlin), NetworkObserver

- Object-Oriented Components

  - Class Diagram

    Summary: The Profile tab root renders the header, the three lifetime stats, the companion stage block, and the avatar from a single ProfileUiState that UserProfileViewModel assembles from four repositories, one pure evolution use case, and a point-in-time connectivity gate, while the pending-request count is fetched by the fragment itself through FriendshipRepository. Live connectivity arrives as a push from ConnectivityMonitor, so the screen flips to its offline placeholder the moment the connection drops and reloads on reconnect. EditDisplayNameDialog reports the new name through a callback that writes it through UserProfileRepository and updates the local state without a refetch, and every read resolves through the external Supabase PostgREST client.

    Boxes list the stereotype, the attributes a diagram should show, and the methods the flows below call; ProfileUiState lists its attributes. Relationships use standard UML notation: a filled diamond at the owner end for composition, a solid line with an open arrowhead for association, and a dashed line with an open arrowhead for dependency; every arrow is labelled with its relationship. UserProfileFragment is a tab root of main_graph inside the activity modeled in Sections 1.1 to 1.3, its header actions navigate to SettingsFragment (Section 1.4) and to the Social and Leaderboard screens (Section 2.3), and ConnectivityMonitor and NetworkObserver are app-wide infrastructure started from NoctraApplication that other screens share.

    Classes:

    - UserProfileFragment

      Stereotype: `<<Fragment>>`

      Role: The Profile tab root destination of main_graph. The header offers edit display name, settings, add friend, and trophy actions; the body shows the display name, email, the three lifetime stats, and the companion stage block with the Lottie avatar frozen on the equipped outfit's charged frame and a spinner while a new composition resolves. The fragment collects profileData to render all of it, reloads the profile and the pending-request count on every resume and on swipe refresh, and reaches into the activity's bottom navigation to set the Profile tab badge from that count. Loading shows a pulsing skeleton until the first successful load, refreshes keep the content visible under the swipe spinner, and the offline state replaces the content with a retry view that calls retry. The Current Streak stat carries an ⓘ and opens the Streak Rules sheet (StreakRulesSheet, Section 2.1), and shows a warning icon with "At risk" while profileData.streakAtRisk is true; both are read-only.

      Attributes:

      - `- viewModel: UserProfileViewModel`
      - `- streakRulesSheet: BottomSheetDialog?`

      Methods:

      - `+ onViewCreated()`
      - `+ onResume()`
      - `- loadPendingRequestCount()`
      - `- setupRetryButton(view: View)`

    - EditDisplayNameDialog

      Stereotype: `<<DialogFragment>>`

      Role: Dialog for changing the display name, opened from the profile header. configure() takes the current name and a callback carrying the new name. Save stays disabled until the trimmed entry differs from the current name, with inline validation for an empty value, and a successful save invokes the callback and dismisses; Cancel just dismisses.

      Attributes:

      - `- currentName: String`
      - `- onSave: ((String) -> Unit)?`

      Methods:

      - `+ configure(currentName: String, onSave: (String) -> Unit)`
      - `+ onCreateDialog(savedInstanceState: Bundle?): Dialog`

    - UserProfileViewModel

      Stereotype: `<<ViewModel>>`

      Role: An AndroidViewModel, since the connectivity gate needs the application context, obtained per fragment through viewModels(). Assembles ProfileUiState: loadProfile gates on NetworkObserver.checkNow, then reads the profile, the reward ledger, the completed-session count, and the shop items, derives the stage through CompanionEvolutionUseCase, and builds the XP-to-next-stage message; a failure while online keeps the last loaded state. The init block collects ConnectivityMonitor.isOnline, so dropping offline flips the state immediately and reconnecting while the placeholder shows triggers retry. updateDisplayName persists through UserProfileRepository and updates the local state at once; retry clears the offline state and reloads; getAvatarResForStage maps the five stages to their expression drawables.

      Attributes:

      - `- userProfileRepository: UserProfileRepository`
      - `- rewardLedgerRepository: RewardLedgerRepository`
      - `- routineSessionRepository: RoutineSessionRepository`
      - `- shopRepository: ShopRepository`
      - `- evolutionUseCase: CompanionEvolutionUseCase`
      - `- networkObserver: NetworkObserver`
      - `+ profileData: StateFlow<ProfileUiState>`

      Methods:

      - `+ loadProfile(context: Context)`
      - `+ updateDisplayName(context: Context, newName: String)`
      - `+ retry(context: Context)`
      - `- getAvatarResForStage(stageNumber: Int): Int`

    - ProfileUiState

      Stereotype: `<<data class>>`

      Attributes:

      - `+ displayName: String`
      - `+ email: String?`
      - `+ currentStreak: Int`
      - `+ longestStreak: Int`
      - `+ routinesCompleted: Int`
      - `+ stageNumber: Int`
      - `+ stageName: String`
      - `+ xpToNextStageMessage: String`
      - `+ stageAvatarRes: Int`
      - `+ outfitAsset: String`
      - `+ isOffline: Boolean`
      - `+ isLoading: Boolean`
      - `+ hasLoaded: Boolean`

    - UserProfileRepository (cross-reference Sections 1.1 and 1.2)

      Stereotype: `<<Repository>>`

      Role: Owns user_profiles. For this transaction, getOrCreateProfile feeds loadProfile with the display name, email, and equipped outfit id, and updateDisplayName writes display_name. The remaining methods belong to Sections 1.1, 1.2, and 1.4.

      Methods:

      - `+ getOrCreateProfile(userId: String): UserProfile`
      - `+ updateDisplayName(userId: String, newName: String)`

    - RewardLedgerRepository (cross-reference Sections 1.2 and 2.2)

      Stereotype: `<<Repository>>`

      Role: Owns reward_ledger. For this transaction, getRewardLedger supplies the current streak, the longest streak, and the total XP behind the three stats and the evolution stage; the table is written by the routine and reward flows of Module 2.

      Methods:

      - `+ getRewardLedger(userId: String): RewardLedger?`

    - RoutineSessionRepository (cross-reference Section 2.1)

      Stereotype: `<<Repository>>`

      Role: Owns routine_sessions. For this transaction, countCompletedSessions returns the completed-session total shown as the third stat; the table is written by the routine execution flow.

      Methods:

      - `+ countCompletedSessions(userId: String): Int`

    - ShopRepository (cross-reference Section 2.2)

      Stereotype: `<<Repository>>`

      Role: Owns shop_items. For this transaction, getAllShopItems resolves the equipped outfit id from the profile to the avatar's item asset, falling back to default when the lookup fails.

      Methods:

      - `+ getAllShopItems(): List<ShopItem>`

    - CompanionEvolutionUseCase (cross-reference Section 2.2)

      Stereotype: `<<Use Case>>`

      Role: Maps total XP to the companion stage. execute returns an EvolutionState carrying the stage name and level, stepping at 1500, 5000, 15000, and 50000 XP from Depleted through Zen Master; the ViewModel builds the XP-to-next-stage message from the same thresholds.

      Methods:

      - `+ execute(totalXp: Int): EvolutionState`

    - NetworkObserver

      Stereotype: `<<Utility>>`

      Role: Point-in-time connectivity checks over ConnectivityManager, shared app-wide. The ViewModel constructs one with the application context and gates every load with checkNow before the requests run, re-checking on failure to choose between the offline state and a logged error. Its isConnected flow feeds ConnectivityMonitor.

      Attributes:

      - `- connectivityManager: ConnectivityManager`
      - `+ isConnected: Flow<Boolean>`

      Methods:

      - `+ checkNow(): Boolean`

    - ConnectivityMonitor

      Stereotype: `<<object>>`

      Role: The app's single source of truth for live connectivity, started once from NoctraApplication.onCreate: one NetworkObserver's push callbacks feed the hot isOnline StateFlow so every screen reacts to the same flip. The ViewModel's init block collects it, so dropping offline flips this screen immediately and reconnecting while the placeholder shows triggers a reload; the flow answers whether connectivity changed, while checkNow answers whether it is online right now.

      Attributes:

      - `+ isOnline: StateFlow<Boolean>`

      Methods:

      - `+ start(context: Context)`

    - FriendshipRepository (cross-reference Section 2.3)

      Stereotype: `<<Repository>>`

      Role: Owns the friendships table. For this transaction, getPendingRequestCount returns the number of incoming requests with status PENDING for the signed-in user; the fragment fetches it on entry and every resume and shows it as the header badge and the Profile tab badge.

      Methods:

      - `+ getPendingRequestCount(userId: String): Int`

    - Supabase PostgREST client

      Stereotype: `<<external>>`

      Role: Supabase PostgREST API reached through SupabaseClient.from(table) by the repositories. External to the app's class model; drawn as a boundary box.

      Methods used here:

      - `from("user_profiles")`, `from("reward_ledger")`, `from("routine_sessions")`, `from("shop_items")`, `from("friendships")`, `select()`, `insert()`, `update()`

    Not included: UserSession supplies the signed-in user id at the load, badge, and display-name write call sites; and the Settings, Social, and Leaderboard destinations this screen navigates to belong to Sections 1.4 and 2.3.

    Relationships:

    - `UserProfileFragment → UserProfileViewModel`: dependency (dashed open arrow), observes and drives. The fragment collects profileData, and invokes loadProfile on entry, on resume, and on swipe refresh, updateDisplayName through the dialog callback, and retry from the offline placeholder.
    - `UserProfileViewModel → ProfileUiState`: association (solid open arrow), holds. The backing _profileData exposes profileData, which the fragment renders into the header, the stats, the stage block, and the avatar.
    - `UserProfileFragment → EditDisplayNameDialog`: composition (filled diamond at UserProfileFragment), opens. configure() supplies the current name and a callback carrying the trimmed new name into updateDisplayName.
    - `UserProfileViewModel → UserProfileRepository`: dependency (dashed open arrow), delegates. loadProfile reads through getOrCreateProfile and updateDisplayName persists the new name.
    - `UserProfileViewModel → RewardLedgerRepository`: dependency (dashed open arrow), delegates. loadProfile reads the ledger through getRewardLedger for both streaks and the total XP.
    - `UserProfileViewModel → RoutineSessionRepository`: dependency (dashed open arrow), delegates. loadProfile reads the completed-session total through countCompletedSessions.
    - `UserProfileViewModel → ShopRepository`: dependency (dashed open arrow), delegates. loadProfile resolves the equipped outfit through getAllShopItems, falling back to default when the lookup fails.
    - `UserProfileViewModel → CompanionEvolutionUseCase`: dependency (dashed open arrow), delegates. execute(totalXp) returns the stage level and name, and the ViewModel builds the XP message from the same thresholds.
    - `UserProfileViewModel → NetworkObserver`: dependency (dashed open arrow), invokes. checkNow gates every load before the requests run and re-checks on failure to choose between the offline state and a logged error.
    - `UserProfileViewModel → ConnectivityMonitor`: dependency (dashed open arrow), observes. The init block collects isOnline; a drop sets the offline state immediately and a reconnect while the placeholder shows triggers retry.
    - `UserProfileFragment → FriendshipRepository`: dependency (dashed open arrow), invokes. loadPendingRequestCount constructs it and calls getPendingRequestCount on entry and every resume; the count feeds the header badge and the Profile tab badge.
    - `UserProfileRepository → Supabase PostgREST client`: dependency (dashed open arrow), invokes. Reads user_profiles and writes display_name.
    - `RewardLedgerRepository → Supabase PostgREST client`: dependency (dashed open arrow), invokes. Reads reward_ledger.
    - `RoutineSessionRepository → Supabase PostgREST client`: dependency (dashed open arrow), invokes. Counts routine_sessions.
    - `ShopRepository → Supabase PostgREST client`: dependency (dashed open arrow), invokes. Reads shop_items.
    - `FriendshipRepository → Supabase PostgREST client`: dependency (dashed open arrow), invokes. Selects the pending rows from friendships for the signed-in receiver.

  - Sequence Diagram

    Summary: Five flows cover this transaction: open profile, edit display name, refresh, connection drop and retry, and navigate to other screens. Participants are listed in left-to-right order, and each flow draws only the subset its steps use. Solid arrows are calls, dashed arrows are returns; bracketed text marks a branch condition.

    Participants (left to right): User, UserProfileFragment, EditDisplayNameDialog, UserProfileViewModel, NetworkObserver, ConnectivityMonitor, UserProfileRepository, RewardLedgerRepository, RoutineSessionRepository, ShopRepository, CompanionEvolutionUseCase, FriendshipRepository, Supabase PostgREST client.

    Flow 1: Open profile

    1. User → UserProfileFragment: tap the Profile tab in the bottom navigation (Section 1.1); the pulsing skeleton shows until the first successful load.
    2. UserProfileFragment → UserProfileViewModel: the fragment observes profileData, then loadProfile(context) requests the screen data.
    3. UserProfileFragment → FriendshipRepository: loadPendingRequestCount() requests the pending-request count for the badges.
    4. UserProfileViewModel → UserProfileViewModel: profileData sets isLoading and clears isOffline while the load runs.
    5. UserProfileViewModel → NetworkObserver: checkNow() gates the load before any request runs.
    Branch, offline at entry: NetworkObserver.checkNow() reports no connection and profileData flips to the offline state, which UserProfileFragment replaces with the retry view.
    6. UserProfileViewModel → UserProfileRepository: getOrCreateProfile(userId) returns the display name, email, and equipped outfit id.
    7. UserProfileViewModel → RewardLedgerRepository: getRewardLedger(userId) returns the current streak, longest streak, and total XP; an absent ledger reads as zero.
    8. UserProfileViewModel → RoutineSessionRepository: countCompletedSessions(userId) returns the completed-session total.
    9. UserProfileViewModel → ShopRepository: getAllShopItems() resolves the equipped outfit id to the avatar asset, falling back to default when the lookup fails.
    10. UserProfileViewModel → CompanionEvolutionUseCase: execute(totalXp) returns the stage level and name; the ViewModel builds the XP-to-next-stage message from the same 1500, 5000, 15000, and 50000 XP thresholds.
    11. UserProfileViewModel → UserProfileFragment: getAvatarResForStage() maps the stage to its expression drawable, then profileData emits the loaded state; the fragment renders the display name, email, three lifetime stats, stage name and number, XP message, expression face, and the charged-frame avatar with a spinner while a new outfit composition resolves.
    12. FriendshipRepository → UserProfileFragment: the count feeds the header badge and the Profile tab badge on the bottom navigation.
    13. UserProfileFragment → UserProfileViewModel: onResume runs loadProfile(context) again so returning to the screen re-reads the profile (steps 4 to 11).
    14. UserProfileFragment → FriendshipRepository: onResume also calls loadPendingRequestCount() to refresh the badges.
    Branch, load failure: any read step throws; NetworkObserver.checkNow() re-checks, online keeps the last loaded state and logs the error, offline flips profileData to the placeholder.

    Flow 2: Edit display name

    1. User → UserProfileFragment: tap the edit icon beside the display name.
    2. UserProfileFragment → EditDisplayNameDialog: configure(currentName, callback) supplies the current name and show() opens the dialog with Save disabled.
    3. User → EditDisplayNameDialog: type a new name; an empty entry shows the Display name cannot be empty error, matching the current name keeps Save disabled, and a changed name enables it.
    4. User → EditDisplayNameDialog: tap Save; the dialog dismisses with the trimmed name.
    5. EditDisplayNameDialog → UserProfileFragment: the onSave callback carries the new name.
    6. UserProfileFragment → UserProfileViewModel: updateDisplayName(context, newName) applies it through the callback.
    7. UserProfileViewModel → UserProfileRepository: updateDisplayName(userId, newName) writes display_name.
    8. UserProfileRepository → Supabase PostgREST client: update() writes the column.
    9. UserProfileViewModel → UserProfileFragment: profileData emits with the new display name; the header updates without a refetch.
    Branch, cancel: tapping Cancel just dismisses EditDisplayNameDialog.

    Flow 3: Refresh

    1. User → UserProfileFragment: pull to refresh.
    2. UserProfileFragment → UserProfileViewModel: loadProfile(context) reloads the screen as in Flow 1; the refresh keeps the content visible under the swipe spinner rather than the skeleton.

    Flow 4: Connection drop and retry

    1. UserProfileViewModel → ConnectivityMonitor: the init block collects isOnline.
    2. ConnectivityMonitor → UserProfileViewModel: a push of false sets isOffline and clears isLoading.
    3. UserProfileFragment → UserProfileFragment: the collector swaps content for the retry view and binds the retry button.
    Branch, connection returns: ConnectivityMonitor pushes true while the placeholder shows; UserProfileViewModel runs retry(), which clears the offline state and reloads as in Flow 1.
    4. User → UserProfileFragment: tap retry on the placeholder; the button hides behind a progress spinner.
    5. UserProfileFragment → UserProfileViewModel: retry(context) clears the offline state and runs loadProfile(context) as in Flow 1.

    Flow 5: Navigate to other screens

    1. User → UserProfileFragment: tap the settings icon.
    2. UserProfileFragment → UserProfileFragment: navigate to Settings (Section 1.4).
    3. User → UserProfileFragment: tap the add friend icon.
    4. UserProfileFragment → UserProfileFragment: navigate to the friends screen (Section 2.3).
    5. User → UserProfileFragment: tap the trophy icon.
    6. UserProfileFragment → UserProfileFragment: navigate to the leaderboard (Section 2.3).

- Data Design

  - user_profiles (read here; one column written): reads display_name, email, and outfit_equipped; updateDisplayName writes display_name, a column owned by transaction 1.1.

  - reward_ledger (read): current_streak, longest_streak, and total_xp feed the three stats and the evolution stage; the table is written by the routine and reward flows of Module 2.

  - routine_sessions (read): countCompletedSessions returns the completed-session total shown as the third stat; the table is written by the routine execution flow (Section 2.1).

  - shop_items (read): resolves the equipped outfit's asset name to the avatar animation; owned by the shop and inventory flow (Section 2.2).

## Module 2 - Gamified Nightly Engagement

### 2.1 Nightly Routine Execution

- User Interface Design

<!-- UI Mockups -->

  Mockup scope: Routine Home (six states), Routine Start (three panels), Breathing, Audioscape (three variants), Gratitude Journaling, Stepper, Times Up transition, Completion overlay, Resume dialog, Activity info dialog, wind-down notification.

- Front-end component(s)


  - RoutineHomeFragment

    - The Routine tab root. Renders one of several states driven by RoutineHomeViewModel: offline (a full-screen retry view), no routine (an empty state prompting setup), before window (activity cards, the streak count, a window hint showing when the routine opens, and an Edit Routine button), in window (activity cards and two half-width buttons side by side, Begin Routine and Quick Routine), resumable (activity cards and a Resume Routine button showing the step position), and completed (a celebration card with the streak). Streak badge (P7, SRS UC-2.1.3): the "N day streak" badge carries an ⓘ, and tapping it opens the Streak Rules sheet (StreakRulesSheet); closing the sheet leaves the home as it was. While the first miss is set and the streak is above zero, the badge also shows a warning icon and "At risk". The flag comes from the same ledger read as the streak, and the badge's touch area is 48dp tall even though the pill is slimmer. The activity cards are inflated directly into an equal-weight column, each showing the step number, label, duration, and description, with a long press opening ActivityInfoDialogFragment. Begin sets up the session in RoutineViewModel and navigates to RoutineStartFragment, exactly as before Quick existed. Quick Routine (FR-1.4) is offered only in the in-window state, so it is available any time inside the routine window. It first opens a confirmation bottom sheet: the title "Quick routine", "N activities ready to start", one row per activity in the saved order with its minutes (the usual display rule, for example 1.5, 3 and 10 min), the total duration (activity time only, rounded up, for example 15 min), the line "Plus a 15-second get-ready before each activity.", and Start and Cancel buttons. The rows and the total come from QuickRoutine (Section 1.2), the same function setupSession uses, so the sheet shows exactly the steps that will run. Cancel, or swiping the sheet away, starts nothing. Start calls setupSession with quick mode on and goes to RoutineStartFragment, the same start screen as Begin. Quick does not edit the saved routine, so the routine window and the wind-down alarm do not move. Resume calls confirmResume() before navigating; Edit enters the routine edit flow from Section 1.2. The Resume button's step comes from RoutineViewModel.resumeStepForHome(), which applies FR-2.2's return rule to the current time away (the cached step under 5 minutes, otherwise Step 1), so the button never offers a mid-sequence resume it will not honour. FR-2.2: when a routine ended without a resume dialog, a dismissible banner above the cards explains why: "Your last routine ended because you were away for over an hour. You can start fresh next time." after 60 minutes away, or "Your last routine ended because it ran past the 60-minute limit. You can start fresh next time." after 60 minutes of in-session use. It reads RoutineViewModel.endedNotice and stays until the user taps its close button or a new routine starts; it is held in memory, so a process death before the user opens the Routine tab drops it. The state refreshes on every resume, and the offline state is pushed live when connectivity drops.

    - Type: Fragment (Kotlin)

  - RoutineStartFragment

    - The pre-execution screen, entered from the wind-down notification, the home screen's Begin button, or the Start button on the home screen's Quick Routine sheet, as a three-panel sequence inside one fragment. It is unchanged by Quick Routine: its Ready panel lists the session's steps, so after a Quick start it shows the shortest durations and the same total as the sheet. An entry gate runs first: an expired routine window shows a toast and bounces back to Routine Home, and a session already completed for tonight bounces silently. The Wind Down panel offers a Start Activity button that advances to a loading panel (a pulsing lightbulb beat of about two seconds), which then reveals the Ready panel: the activity count and total duration, the ordered activity list rendered through RoutineStepAdapter (each row opens ActivityInfoDialogFragment), and a Start Routine button that creates the session through RoutineViewModel. The exit button returns to Routine Home. Starting a session dispatches to the activity fragment by matching the activity label: Slow-Paced Breathing to BreathingActivityFragment, Gratitude Journaling to GratitudeJournalingActivityFragment, Progressive Muscle Relaxation and Bedtime Stretching to GenericTimerActivityFragment, and everything else to AudioscapeActivityFragment.

    - Type: Fragment (Kotlin)

  - RoutineStepAdapter

    - ListAdapter rendering one row of the Ready panel's activity list: the step number, illustration, label, and duration, with a long press opening the activity's info dialog.

    - Type: RecyclerView ListAdapter (Kotlin)

  - BreathingActivityFragment

    - Serves Slow-Paced Breathing only. Opens with a local 15-second pre-countdown panel, then runs the guided breathing animation: a circle scaling through 4-second inhale, 7-second hold, and 8-second exhale phases with matching phase labels. When the ViewModel-owned main timer ends it triggers the transition to the next activity. The pre-countdown pauses when the user leaves Noctra and continues from the time left on return; a screen lock does not pause it (FR-2.3).

    - Type: Fragment (Kotlin)

  - AudioscapeActivityFragment

    - Serves six activities through three visual variants sharing the same 15-second pre-countdown, main timer, and transition skeleton. The waveform variant (White/Pink Noise, Low-Stimulus Audio Listening) plays bundled audio with an animated waveform; the nature variant (Mindfulness) crossfades a slideshow of scenery images every 10 seconds over ambient audio; the plain variant (Reading, Bedtime To-Do List Writing, Warm Shower) shows an illustration without a waveform. Audio comes from res/raw per activity label; Reading and the to-do activity have no audio. Audio keeps playing through a screen lock and pauses whenever RoutineViewModel.isAway turns true, which is collected for the view's whole life rather than only while started, so that Warm Shower's audio stops when its timer ends while the user is still outside Noctra (team decision: Warm Shower exception, FR-2.2); it is not restarted on return for a session that has expired (FR-2.3). The pre-countdown follows the leaving rule too: leaving Noctra pauses it in onStop and onResume continues it from the time left, so it can never finish while the user is away and start the audio and the main timer behind them.

    - Type: Fragment (Kotlin), MediaPlayer

  - WaveformView

    - A decorative animated waveform of twenty-eight rounded vertical bars that rise and fall on a pseudo-random sine pattern while audio plays. It reads no audio stream, so it needs no recording permission. The Audioscape screen inflates it in the layout, shows it only for the waveform variant, and starts and stops it with playback.

    - Type: Custom View (Kotlin)

  - GratitudeJournalingActivityFragment

    - Serves Gratitude Journaling. Opens with the 15-second pre-countdown, then shows a text input for private reflection alongside the countdown. The typed text is never saved or transmitted; it exists only for the session. The ViewModel-owned timer triggers the transition on completion. The pre-countdown pauses when the user leaves Noctra and continues from the time left on return; a screen lock does not pause it (FR-2.3).

    - Type: Fragment (Kotlin)

  - GenericTimerActivityFragment

    - Serves the stepper-shaped activities (Progressive Muscle Relaxation and Bedtime Stretching). Holds per-label step definitions (instruction, illustration frames, and instruction, prep, action, and rest durations), plays them through as a sequence inside one main timer whose total is the sum of all step durations, passed to RoutineViewModel.startCurrentActivityTimer so the transition fires only after the last step. The pre-countdown pauses when the user leaves Noctra and continues from the time left on return; a screen lock does not pause it (FR-2.3).

    - Type: Fragment (Kotlin)

  - TimesUpTransitionFragment

    - The between-activities beat. Shows an encouragement message keyed to the activity that just finished, an up-next card with the next activity's illustration, name, and duration, plays a chime, and counts down 5 seconds on a draining progress ring before calling onTransitionComplete(), which makes the ViewModel emit the navigation event to the next activity fragment. The system back button is consumed so the transition cannot be escaped. The countdown pauses when the user leaves Noctra and continues from the second it reached on return, so onTransitionComplete never fires while no screen is listening for the next activity; a screen lock does not pause it (FR-2.3).

    - Type: Fragment (Kotlin)

  - Leaving the routine screens after an expiry (FR-2.2)

    - The four activity fragments and TimesUpTransitionFragment return to the routine home when the session ends or is suspended. Each one handles NavigationEvent.GoToHome and also watches sessionState for Exited or Suspended, outside preview mode. The second signal is needed because GoToHome is a SharedFlow without replay, and an expiry decided in MainActivity.onStart can fire before the fragment's collector has re-subscribed. Both signals stop the fragment's media or animation and call the shared helper navigateToRoutineHome (RoutineHomeExit.kt), which does nothing if the routine home is already showing.

    - Type: Kotlin extension functions


  - RoutineCompletionOverlayFragment

    - A full-screen overlay shown when the last activity completes. Displays the Dream Tokens earned and the new streak from the ViewModel's reward result (its newStreak, the streak the completion actually wrote). The back button is blocked, and after 4 seconds it auto-navigates to CompanionFragment. The streak row carries an ⓘ that opens the Streak Rules sheet (P7); the 4-second auto-close pauses while the sheet is open and starts again in full when it closes. "Learn more" leaves for the help article, and back from there returns to the overlay, which starts its 4 seconds again. No at-risk indicator appears here: the completion that opened the overlay has just cleared the first miss.

    - Type: Fragment (Kotlin)

  - StreakRules

    - P7 (SRS UC-2.1.3). Pure, read-only helpers behind the Streak Rules sheet and the at-risk indicator. isAtRisk is true when the first miss is set and the streak is above zero; the zero check matters because a second consecutive miss (and the 14-day reset) leaves the flag set with the streak at zero, and the indicator must clear then. The sheet's four lines, in SRS order: "Miss a night and your streak is safe, but it's marked at risk." · "Miss the next night too and it resets to 0." · "A night you started but didn't finish neither warns nor resets while it's still being checked." · "Longer streaks earn more Dream Tokens: ×1.25 at 3 nights, ×1.5 at 7, ×2 at 14." The reset value comes from running applyMissPenalty twice and the multiplier tiers from calling getMultiplier for each streak length, so the text cannot drift from the rule. It takes no repository and writes nothing; the rule itself stays in RewardCalculationUseCase, unchanged.

    - Type: Utility object (Kotlin)

  - StreakRulesSheet

    - P7 (SRS UC-2.1.3). The shared Streak Rules bottom sheet, styled like the Quick Routine sheet, opened from the ⓘ on the routine home, the completion overlay, and the Profile. It shows the title "How your streak works", the four lines from StreakRules as numbered rows, a "Learn more in the Help Center ›" link, and Got it. The link opens the help center's "How do streaks work?" article (helpArticleFragment with articleId "streaks", the Streaks & Rewards category), and back returns to the screen the sheet was opened from. Got it, a swipe down, or back closes the sheet and leaves the screen as it was. Opening it reads nothing from the database and writes nothing to reward_ledger.

    - Type: Singleton object (Kotlin), BottomSheetDialog

  - ResumeRoutineDialogFragment

    - The reusable resume prompt shown by MainActivity. Since FR-2.2 it appears on both process paths: after a cold start for any time away under 60 minutes, and in a surviving process for 5 to 60 minutes away. It shows the step position against the routine's real activity count, how long the user was continuously away, and, for 5 to 60 minutes (which restarts at Step 1), the reason line "You were away a while, so the wind-down has cooled. Let's start fresh." (team decision: option B for the reason line). Resume and Not Now are reported back through the Fragment Result API, leaving the decision (confirmResume or declineResume) and navigation to the caller. It is not cancelable by back press.

    - Type: DialogFragment (Kotlin)

  - ActivityInfoDialogFragment

    - A shared dialog showing an activity's illustration, label, duration, and description with the step number, opened by long press on the home screen cards and by the info buttons on the activity selection and sequencing screens.

    - Type: DialogFragment (Kotlin)

  - ActivityIllustrations

    - Cross-reference Section 1.2. load resolves the picture behind the home screen's activity cards, the start screen's list rows, the transition's up-next card, and the activity info dialog, falling back to the placeholder when the label has no drawing.

    - Type: Utility object (Kotlin)

- Back-end component(s)

  - RoutineViewModel

    - An AndroidViewModel shared across the whole execution flow through activityViewModels(). Holds the session data (activities, routineConfigId, currentStreak), the session state (Ready, InProgress, Completed, Exited, and Suspended, which FR-2.2 adds for a live session left for 5 to 60 minutes), the current step index, and two timers derived from persisted clocks through SessionClock rather than in-memory countdowns (FR-2.3): a 60-minute in-session timer and the current activity's timer, alongside a 60-minute away clock. One-second tickers only refresh sessionSecondsRemaining and activitySecondsRemaining from the clocks, and either the in-session or the away clock reaching 60 minutes ends the session through onSafetyNetExpired. isAway is true while the user has left Noctra (not during a screen lock) and drives the activity audio pause; isSessionLive (a running session or a debug preview) tells the screens whether a paused countdown may continue. setupSession seeds the data (called by the home screen, or by initializeIfNecessary for deep links, which fetches the active routine, validates the routine window through RoutineWindowProvider, and reads the current streak). It takes a quick mode flag (FR-1.4), off by default: when it is on, the steps are built through QuickRoutine, so every saved activity runs in the saved order at its shortest option, with nothing dropped and no time budget; when it is off (Begin, deep links) the saved steps run unchanged. initializeIfNecessary does not apply its result when a resumed session is already running: after a cold-start resume, the start screen's fetch runs alongside confirmResume, and applying it late would set the session back to Ready and switch off the away handling (FR-2.3). startSession refuses to run outside the window, inserts the routine_sessions row with the night's session date (starts before 4 AM belong to the previous calendar day) and, for a Quick session only, quick_mode set to true, writes the start_routine admin log entry, stores the local resume cache (including the routine's real step count and whether it is a Quick session), starts the session timer, and emits GoToActivity(0). confirmResume reads the quick flag back from the cache, so a Quick session resumes as Quick after a process kill, a 5 to 60 minute return, or the routine home's Resume button, and an exact-step resume rebuilds the remaining time against the shortened length. Rewards and the streak do not depend on duration: a Quick session completes through the same completeSession, so it earns the full reward (100 Dream Tokens times the streak multiplier) and counts for the streak exactly like a normal routine. Activity timers are started by the active fragment through startCurrentActivityTimer(durationSeconds); a start requested while the user is away is held by DeferredTimerStart and run by onAppReturned, so step-start is never written after away-since (FR-2.3). When the timer ends, a non-final step advances the index, refreshes the resume cache, and emits GoToTransition, while the final step waits for the Complete Routine action. onTransitionComplete re-emits GoToActivity after the transition's countdown. completeSession clears the resume cache, writes the complete_routine admin log entry as the parent for the nested reward ledger deltas, runs RewardCalculationUseCase, marks the session row complete with the reward figures, and emits GoToCompletion; if the ledger update fails, the locally computed figures are used instead. Recovery follows one return rule (FR-2.2, described below). Backgrounding is handled by onAppBackgrounded and onAppReturned (FR-2.1, FR-2.3), called from MainActivity's onStop and onStart: leaving Noctra freezes the in-session clock, stamps away-since and pauses both tickers; returning within the limit resets the away clock, shifts step-start forward by the time away so the activity resumes where it paused, and restarts both tickers from the persisted values, with the in-session counter continuing from the stored elapsed, never from 60, and starts a main timer that was deferred while away. On a cold start a session whose clock has already reached 60 is cleared before recovery runs, and confirmResume ends the session instead of resuming if a clock reached 60 while the dialog was up. navigationEvent is a SharedFlow of GoToActivity, GoToTransition, GoToCompletion, and GoToHome. onLogout clears all per-user session state.

      Recovery (FR-2.2) follows one rule, ReturnRule, based on continuous time away (SessionClock.awayElapsed, measured from the persisted away-since, never from the last-activity timestamp). It applies the same way whether or not the process survived:
      - Under 5 minutes: resume at the exact step. This is silent when the process survived, and goes through the resume dialog after a cold start.
      - 5 to 60 minutes: the resume dialog offers Step 1 of N with the reason line, and accepting restarts at activity 1.
      - 60 minutes or more: the session is already gone, no dialog appears, and the routine home explains why.

      The live half runs in onAppReturned, on every return. For 5 to 60 minutes it suspends the session: timers stop, the cache is kept, the away clock keeps running, and the state becomes Suspended. That is the same state a relaunched process is in, so the same Resumable offer follows, and accepting (confirmResume) or declining (declineResume) runs the same code as after a cold start. The cold half runs in checkRecoveryState, called once per process from MainActivity's onResume, after onAppReturned has stamped away-since in onStart. Resumable carries the step index, the routine's real activity count (the in-memory routine, else the step count stored in the resume cache (FR-1.1), else the active routine's sequence; the old fixed 3 is gone), the minutes away, and restartsFromStart, which shows the reason line. confirmResume re-hydrates the current active routine and continues at the chosen step, declineResume only clears the offer, and resumeStepForHome re-applies the rule for the home screen's passive Resume button.

      Team decision, Warm Shower exception: while Warm Shower's main timer runs, leaving Noctra is not away. Warm Shower is identified by activity_library.activity_id 7f0d16ce-b715-46b0-b4e0-0eee001287f6, never by its label. onAppBackgrounded calls SessionClock.onLeftDuringExemptActivity with the instant the shower timer ends, so the timer, the in-session clock and the audio keep running. When that timer ends with the user still outside Noctra, the step does not advance. Instead isAway turns true and the in-session ticker stops, so the normal rules apply from that instant.

      Team decision, no eight-hour cleanup: the old eight-hour morning cleanup in MainActivity is deleted, including its jump to the analytics dashboard. Its only remaining job, clearing a stale cache, is covered by a safety fallback in onAppReturned. A cache written by the old v1.2.8 app has none of the FR-2.1 or FR-2.3 timer values (both the in-session anchor and step-start are 0). If its last-activity gap is over 60 minutes it is cleared as expired; otherwise away-since is seeded from the last-activity timestamp so the normal rule applies.

      Every expiry goes through onSafetyNetExpired(reason): in-session 60, away 60 on either path, and the old-cache fallback. It clears the local resume cache synchronously, sets sessionState to Exited, sets endedNotice to AWAY or SESSION_LIMIT for the routine-home banner, and emits GoToHome. It writes nothing to Supabase; any remote status update is pending a separate database decision. Known limit: after a cold-start resume at the exact step, the activity fragment's 15-second pre-countdown plays again before the rebuilt timer continues. The step and the remaining activity time are exact, and leaving Noctra during that replay pauses it like any other pre-countdown.

    - Type: AndroidViewModel (Kotlin), activity-scoped

  - RoutineHomeViewModel

    - An AndroidViewModel driving the home screen's sealed RoutineHomeState (Loading, Offline, NoRoutine, BeforeWindow, InWindow, Resumable, Completed, Error). loadHomeState checks connectivity first, then reads the profile's target bedtime and the active routine (a missing routine is NoRoutine); a locally cached session short-circuits to Resumable with the cached step index (when the cached session is a Quick Routine, its activity list and total are the shortened ones from QuickRoutine, so the home screen shows what the resume will run, FR-1.4); completion for tonight wins over window logic and yields Completed; otherwise the window is evaluated to pick InWindow or BeforeWindow, both carrying the activity list, total duration, formatted bedtime and routine start time (bedtime minus duration), and the current streak. Every state that carries the streak also carries streakAtRisk (P7), worked out by StreakRules.isAtRisk from the same ledger read, with no extra request. The routine window opens at target bedtime minus the routine duration and closes 60 minutes after bedtime, handling windows that cross midnight. Connectivity pushes Offline immediately and auto-retries on reconnect; errors surface through AuthErrorMapper.

    - Type: AndroidViewModel (Kotlin)

  - RewardCalculationUseCase

    - Computes and credits the rewards for a completed session. execute() reads the ledger, resolves the night's calendar date from the session row (falling back to the pre-4 AM boundary), and computes the new streak from the chain rule: a completion on the night after the last credited one extends the streak, a re-run of the same night leaves it unchanged, and a real gap restarts it at 1, unless every uncredited night in the gap is still pending, in which case the chain is suspended rather than broken. The result is a multiplier tiered on the new streak (1.0 below 3, 1.25 from 3, 1.5 from 7, 2.0 from 14) applied to a base of 100 Dream Tokens; the routine pays no XP, because mornings pay XP by sleep tier (Section 4.1). The ledger is updated with the new token balance, streak, and high-water mark, the first-miss flag is cleared, and the deltas are logged under the completion's admin log entry. applyMissPenalty is the shared rule for missed nights (the first miss keeps the streak and hops the anchor onto the missed night, a second consecutive miss resets the streak to zero); it is used by the morning checker and audit described in Section 4.2. calculate() is the offline fallback that returns the figures without writing.

    - Type: Use Case class (Kotlin)

  - WindDownNotificationScheduler

    - Computes the next routine window opening (target bedtime minus routine duration) and registers an exact AlarmManager alarm for WindDownNotificationReceiver, replacing any previous alarm with the same intent. It reads the bedtime and routine duration from the local notification cache first and falls back to Supabase, applies a one-per-app-day guard so a later bedtime change cannot fire twice on the same day, and cancels the alarm when the wind-down notification preference is off. Exact alarms degrade to inexact where the platform requires it. It is called after onboarding, after a bedtime or wind-down toggle change in Settings, from MainActivity's startup as a safety net, from the morning checker run, from the receiver's own delivery chain, and from BootReceiver after a reboot (Section 2.6).

    - Type: Singleton object (Kotlin), AlarmManager

  - WindDownNotificationReceiver

    - The alarm target, able to run with the app closed or the device dozing. It stamps the fire day, reschedules the next alarm, and then checks the wind-down preference and the routine window (recomputed fresh from the profile and active routine) before posting the wind-down notification, whose tap opens RoutineStartFragment through a navigation deep link. Permission failures on Android 13 and above are swallowed.

    - Type: BroadcastReceiver (Kotlin)

  - RoutineWindowProvider

    - The single source of truth for window and night-date logic. isTimeInWindow places the current time in [bedtime minus duration, bedtime plus 60 minutes], handling windows that cross midnight. resolveRoutineSessionDate attributes times before 4 AM to the previous calendar day so routines and sleep agree on what last night means, resolveRoutineScreenDate is the Routine screen's day boundary (3 AM, so a moved bedtime cannot reopen a second routine), and isSessionDateClosed is the night-closure guard used by miss judgements (Section 4.2).

    - Type: Singleton object (Kotlin)

  - RoutinePersistenceHelper

    - The local resume cache in SharedPreferences (routine_persistence_prefs): the active session id, the current step index, the total step count (the routine's real length, one to three), and the last activity timestamp, plus four session-timing fields: accumulated in-session elapsed time, an away-since timestamp (0 means not away), the current step's start instant (FR-2.1), and the in-session anchor, the instant the in-session clock last started counting (FR-2.3). The anchor grows FR-2.1's set from three fields to four: the in-session clock keeps counting through a screen lock, so without a persisted anchor a process killed during a lock would lose that time, and FR-2.1 requires that no field needed to decide an outcome exists only in memory. A ninth field, quick mode (FR-1.4), records that the session was started with Quick Routine; confirmResume reads it so a resumed Quick session runs the shortest options again instead of the saved durations, and a cache written before it existed reads as a normal session. Written when a session starts, on each step advance, when an activity's main timer starts, and on backgrounding, screen lock, return and resume; read by SessionClock, the recovery check, the home screen's resumable state, and cleared on completion or on any expiry, including the old-cache fallback (FR-2.2; the eight-hour morning cleanup no longer exists). Purely local; the Supabase session row remains the source of truth for status.

    - Type: Singleton object (Kotlin), SharedPreferences

  - SessionClock

    - Derives the session's three clocks from the persisted timing fields (FR-2.3) and holds no timing state of its own, so a fresh instance after process death derives exactly what the surviving process would. In-session elapsed is the stored elapsed plus the time since the anchor while not away; it pauses while the user is away, so a session is capped at 60 minutes of real use. Away elapsed is the time since away-since, and resets on return. Activity remaining is the activity's duration minus the time since step-start. The session is expired when either in-session or away elapsed reaches 60 minutes. A screen lock is not leaving (team decision: a screen lock does not count as leaving Noctra), so the in-session and activity clocks keep running through it and the away clock does not start. Leaving Noctra through Home or another app pauses the in-session clock and the activity clock; on return, step-start is shifted forward by the time away so the activity resumes where it paused (team decision: leaving Noctra pauses the activity timer and audio).

      Warm Shower exception (team decision, FR-2.2): onLeftDuringExemptActivity stores an away-since in the future, at the instant the Warm Shower timer ends. Until that instant the away clock reads 0, and the in-session and activity clocks keep counting. From that instant the away clock runs as normal. The in-session and activity clocks therefore count up to whichever is earlier, now or away-since, and onReturned banks the in-session time up to away-since before re-anchoring. No extra field is persisted, so a relaunch during or after the shower derives the same values.

    - Type: Class (Kotlin), pure, wall-clock time injected

  - CountdownPause

    - The pause rule for the countdowns a screen runs itself: the 15-second pre-countdown in each activity screen and the 5-second transition countdown (FR-2.3). It applies the same rule as the activity timer: leaving Noctra (RoutineViewModel.isAway true when the screen stops) pauses the countdown, and a screen lock does not. It records the time left on each tick, tells the screen in onStop whether to cancel its timer, and in onResume gives back the time to continue from. A countdown paused in a session that ended while the user was away is not continued. Each screen owns one instance; the timer itself stays in the screen.

    - Type: Class (Kotlin), pure

  - DeferredTimerStart

    - Keeps an activity's main timer from starting while the user is away (FR-2.3). startCurrentActivityTimer asks it first: while away, it keeps the requested duration instead of the ViewModel writing step-start and starting the ticker, and onAppReturned takes the duration and starts the timer once the user is back. Cleared on a new session, a resume, a reset, an expiry, and logout.

    - Type: Class (Kotlin), pure

  - RoutineSessionRepository (this transaction's share)

    - startSession inserts the routine_sessions row with status PENDING and the night's session date; for a Quick Routine start (FR-1.4) the row also carries quick_mode = true, while a normal start sends exactly the same row as before, so normal sessions carry no marker; completeSession stamps the completion timestamp, status COMPLETED, and the reward figures; hasCompletedSessionForDate answers the completed-tonight gate for both the home screen and the start screen's entry gate; getSessionById supplies the authoritative night date to the reward calculation. The remaining methods belong to Sections 2.2 and 4.1.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - RoutineRepository

    - Cross-reference Section 1.2. getActiveRoutine supplies the active routine to the home state, the deep-link session setup, the resume re-hydration, and the receiver's window guard; parseActivitySequence with hydrateActivitySequence turn its activity_sequence JSON into playable activities.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - RewardLedgerRepository

    - Cross-reference Sections 1.2 and 2.2. getRewardLedger supplies the current streak behind every home and session state, and updateRewardLedger credits a completion's token balance and streak, nesting the delta entries under the admin log line.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - UserProfileRepository

    - Cross-reference Sections 1.1 and 1.2. getOrCreateProfile supplies target bedtime for the home state, the start gate, and the receiver's window guard, plus the onboarding flag the recovery check requires.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - NotificationPreferences

    - Cross-reference Section 1.2. The SharedPreferences store behind the wind-down and morning score toggles: isWindDownEnabled gates the posted notification, getCachedBedtime with getCachedDuration seed the next alarm trigger, and appDayFor with setLastWindDownFireDay carry the one-per-app-day guard stamped when the receiver fires.

    - Type: Utility object (Kotlin), SharedPreferences

  - AppLogRepository

    - Cross-reference Sections 1.1 and 1.2. logWith writes the start_routine entry when a session begins and the complete_routine entry when it finishes; the completion entry is the parent under which the reward ledger's nested delta entries land.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - NetworkObserver

    - Cross-reference Section 1.5. Point-in-time connectivity checks; checkNow gates the home state load before any request runs and re-checks on failure to choose between the offline and error states, and MainActivity uses it for its startup and offline-retry gates.

    - Type: Utility class (Kotlin), ConnectivityManager

  - ConnectivityMonitor

    - Cross-reference Section 1.5. The process-wide connectivity StateFlow; the home screen collects isOnline so a disconnect flips to Offline immediately and a reconnect while the placeholder shows retries.

    - Type: Utility object (Kotlin), NetworkObserver

- Object-Oriented Components

  - Class Diagram

    Summary: The Routine tab assembles its states and the whole nightly execution flow around two ViewModels. RoutineHomeViewModel composes RoutineHomeState from the profile, the active routine, the reward ledger, tonight's session, the local resume cache, and a live connectivity push, while the activity-scoped RoutineViewModel carries the running session itself: it validates the window, dates and inserts the night's session row, drives the sixty-minute and per-activity countdowns, dispatches each screen through a sealed navigation event, and on the final step writes the completion log entry, runs RewardCalculationUseCase, and stamps the session row with its reward figures. The wind-down alarm chain opens the night through a deep link into the start screen, a killed process offers the unfinished session back through MainActivity's resume dialog, and every read and write resolves through the external Supabase PostgREST client.

    Boxes list the stereotype, the attributes a diagram should show, and the methods the flows below call; the sealed state types list their members. Relationships use standard UML notation: a filled diamond at the owner end for composition, a solid line with an open arrowhead for association, and a dashed line with an open arrowhead for dependency; every arrow is labelled with its relationship. MainActivity is the sole host of main_graph inside which every fragment here is a destination, the wind-down notification deep-links to RoutineStartFragment, and NetworkObserver and ConnectivityMonitor are app-wide infrastructure shared with the other transactions.

    Classes:

    - MainActivity

      Stereotype: `<<Activity>>`

      Role: Sole host activity. Its onCreate registers the resume dialog's result listener and begins observing recoveryState, its onStart calls RoutineViewModel.onAppReturned, its onStop calls onAppBackgrounded with leftApp true only when the screen is interactive and the keyguard is not locked, so a screen lock is not treated as leaving Noctra (FR-2.1), and skipping the call during a configuration change such as rotation (FR-2.3), and its onResume calls checkRecoveryState, which does its work once per process. The eight-hour morning cleanup and its jump to the analytics dashboard were deleted by FR-2.2 (team decision: no morning cleanup); RoutineViewModel's old-cache fallback replaces them. A Resumable state opens ResumeRoutineDialogFragment through showResumeDialogIfNeeded, which passes restartsFromStart so a 5 to 60 minute return shows the reason line, and the reported result calls confirmResume, navigating to the start screen, or declineResume. Startup also re-arms the wind-down alarm for onboarded users, and its connectivity gates use NetworkObserver.checkNow before allowing navigation work. FR-2.4: scheduleUpdateCheck waits on RoutineViewModel.updatesWithheld (and for any other dialog to close) before and after the GitHub request, so no request or dialog occurs while a routine is actively running or the resume dialog is up, and it re-runs when a dialog the gate dismissed reports back.

      Attributes:

      - `- routineViewModel: RoutineViewModel`
      - `- networkObserver: NetworkObserver`

      Methods:

      - `+ onCreate()`
      - `+ onStart()`
      - `+ onStop()`
      - `+ onResume()`
      - `- registerResumeDialogResultListener()`
      - `- observeRecoveryState()`
      - `- showResumeDialogIfNeeded(state: RecoveryState.Resumable)`
      - `- checkResumableRoutine()`
      - `- navigateToRoutineStart()`

    - RoutineHomeFragment

      Stereotype: `<<Fragment>>`

      Role: The Routine tab root. Collects RoutineHomeState to render the screen: offline (a full-screen retry view), no routine (an empty state prompting setup), before window (activity cards, the streak, a window hint, and an Edit Routine button), in window (cards and a Begin Routine button), resumable (cards and a Resume Routine button showing the step position), and completed (a celebration card with the streak), with loading and error as intermediates. Cards inflate into an equal-weight column with long press opening ActivityInfoDialogFragment; Begin seeds setupSession and navigates to the start screen, Resume calls confirmResume first, and Edit enters the routine edit flow of Section 1.2. The state refreshes on every resume and the offline placeholder's retry calls retry(). The streak badge carries an ⓘ and opens the Streak Rules sheet (StreakRulesSheet), and renderStreak shows a warning icon with "At risk" while the state's streakAtRisk is true (P7); both are read-only.

      Attributes:

      - `- homeViewModel: RoutineHomeViewModel`
      - `- routineViewModel: RoutineViewModel`
      - `- streakRulesSheet: BottomSheetDialog?`

      Methods:

      - `+ onViewCreated()`
      - `+ onResume()`
      - `- observeState()`
      - `- renderState(state: RoutineHomeState)`
      - `- renderCards(activities: List<Activity>)`
      - `- showQuickSheet(state: RoutineHomeState.InWindow)`
      - `- renderStreak(streak: Int, atRisk: Boolean)`
      - `- setupRetryButton()`
      - `- navigateToEditRoutine()`

    - RoutineStartFragment

      Stereotype: `<<Fragment>>`

      Role: The pre-execution screen, entered from the wind-down notification deep link, the home screen's Begin button, or the resume dialog, as three panels inside one fragment: Wind Down with a Start Activity button, a loading panel with a pulsing lightbulb beat of about two seconds, and Ready showing the activity count, total duration, and the ordered list rendered through RoutineStepAdapter. evaluateEntry enforces the gates: an expired window shows a toast and bounces back to Routine Home, and a session already completed for tonight bounces silently. Start Routine calls startSession; observeNavigationEvents then dispatches GoToActivity by matching the activity label to one of the four activity fragments and GoToHome back to the Routine tab, and the exit button navigates home.

      Attributes:

      - `- routineViewModel: RoutineViewModel`
      - `- routineSessionRepository: RoutineSessionRepository`

      Methods:

      - `+ onViewCreated()`
      - `- evaluateEntry()`
      - `- bounceFromExpiredWindow()`
      - `- observeState()`
      - `- setupRecyclerView()`
      - `- populateRoutineData()`
      - `- showWindDownPanel()`
      - `- showLoadingPanel()`
      - `- showReadyPanel()`
      - `- setupClickListeners()`
      - `- observeNavigationEvents()`
      - `- navigateToActivity(index: Int)`

    - RoutineStepAdapter

      Stereotype: `<<ListAdapter>>`

      Role: ListAdapter rendering one row of the Ready panel's activity list: the step number, illustration, label, and duration, bound by the nested StepViewHolder. A row long press invokes the onLongPress callback the start screen supplies, which opens the activity's info dialog.

      Attributes:

      - `- onLongPress: ((Activity, Int) -> Unit)?`

      Methods:

      - `+ onCreateViewHolder(parent: ViewGroup, viewType: Int): StepViewHolder`
      - `+ onBindViewHolder(holder: StepViewHolder, position: Int)`

    - BreathingActivityFragment

      Stereotype: `<<Fragment>>`

      Role: Serves Slow-Paced Breathing only. Opens with a local 15-second pre-countdown panel, then runs the guided breathing animation: a circle scaling through 4-second inhale, 7-second hold, and 8-second exhale phases with matching phase labels. It starts the ViewModel-owned main timer through startCurrentActivityTimer, renders activitySecondsRemaining, shows the Complete Routine action once the timer reaches zero and isLastStep allows it, and handles the navigation event's transition and completion hops. Through CountdownPause, onStop pauses the pre-countdown when the user has left Noctra and onResume continues it from the time left (FR-2.3).

      Attributes:

      - `- routineViewModel: RoutineViewModel`

      Methods:

      - `+ onViewCreated()`
      - `- setupListeners()`
      - `- observeVm()`
      - `- handleNavigationEvent(event: RoutineViewModel.NavigationEvent)`
      - `- showPreCountdownPanel()`
      - `- showBreathingPanel()`
      - `- startPreCountdown(totalDurationMillis: Long)`
      - `+ onStop()`
      - `+ onResume()`
      - `- runNextBreathPhase(phase: BreathPhase)`

    - AudioscapeActivityFragment

      Stereotype: `<<Fragment>>`

      Role: Serves six activities through three visual variants sharing the same 15-second pre-countdown, main timer, and transition skeleton. The waveform variant (White/Pink Noise, Low-Stimulus Audio Listening) plays bundled res/raw audio with an animated waveform; the nature variant (Mindfulness) crossfades a slideshow of scenery images every 10 seconds over ambient audio; the plain variant (Reading, Bedtime To-Do List Writing, Warm Shower) shows an illustration. Audio comes from res/raw per activity label, and Reading and the to-do activity have no audio. Audio keeps playing through a screen lock and pauses whenever RoutineViewModel.isAway turns true, which is collected for the view's whole life rather than only while started, so that Warm Shower's audio stops when its timer ends while the user is still outside Noctra (team decision: Warm Shower exception, FR-2.2); it is not restarted on return for a session that has expired (FR-2.3). Through CountdownPause, onStop also pauses the pre-countdown when the user has left Noctra and onResume continues it from the time left, so the audio and main timer never start while the user is away.

      Attributes:

      - `- routineViewModel: RoutineViewModel`

      Methods:

      - `+ onViewCreated()`
      - `- setupListeners()`
      - `- observeVm()`
      - `- handleNavigationEvent(event: RoutineViewModel.NavigationEvent)`
      - `- showPreCountdownPanel()`
      - `- showAudioPanel()`
      - `- startPreCountdown(totalMs: Long)`
      - `+ onStop()`
      - `+ onResume()`
      - `- startAudio()`
      - `- stopAudio()`
      - `- startNatureSlideshow()`

    - WaveformView

      Stereotype: `<<Custom View>>`

      Role: A decorative animated waveform of twenty-eight rounded vertical bars that rise and fall on a pseudo-random sine pattern while audio plays; it reads no audio stream, so no recording permission is needed. The Audioscape screen shows it only for the waveform variant, starts it when audio begins and again on resume while the audio panel shows, and stops it when the audio stops and on pause; the bars settle flat whenever it stops.

      Methods:

      - `+ start()`
      - `+ stop()`

    - GratitudeJournalingActivityFragment

      Stereotype: `<<Fragment>>`

      Role: Serves Gratitude Journaling. Opens with the 15-second pre-countdown, then shows a text input for private reflection alongside the countdown. The typed text is never saved or transmitted; it exists only for the session, and lockJournalEntry clears it when the activity ends. The ViewModel-owned timer triggers the transition on completion. Through CountdownPause, onStop pauses the pre-countdown when the user has left Noctra and onResume continues it from the time left (FR-2.3).

      Attributes:

      - `- routineViewModel: RoutineViewModel`

      Methods:

      - `+ onViewCreated()`
      - `- setupListeners()`
      - `- observeVm()`
      - `- handleNavigationEvent(event: RoutineViewModel.NavigationEvent)`
      - `- showPreCountdownPanel()`
      - `- showJournalPanel()`
      - `- startPreCountdown(totalMs: Long)`
      - `+ onStop()`
      - `+ onResume()`
      - `- lockJournalEntry()`

    - GenericTimerActivityFragment

      Stereotype: `<<Fragment>>`

      Role: Serves the stepper-shaped activities (Progressive Muscle Relaxation and Bedtime Stretching). Holds per-label step definitions with prep, action, and rest durations plus illustration frames, plays them through as a sequence inside one main timer whose total is the sum of all step durations, and passes that total to startCurrentActivityTimer so the transition fires only after the last step; step dots and frame illustrations track progress. Through CountdownPause, onStop pauses the pre-countdown when the user has left Noctra and onResume continues it from the time left (FR-2.3).

      Attributes:

      - `- routineViewModel: RoutineViewModel`

      Methods:

      - `+ onViewCreated()`
      - `- setupListeners()`
      - `- observeVm()`
      - `- handleNavigationEvent(event: RoutineViewModel.NavigationEvent)`
      - `- showPreCountdownPanel()`
      - `- showStepPanel()`
      - `- startPreCountdown(totalMs: Long)`
      - `+ onStop()`
      - `+ onResume()`
      - `- renderTick(remaining: Int)`
      - `- renderStepDots(activeIndex: Int)`

    - TimesUpTransitionFragment

      Stereotype: `<<Fragment>>`

      Role: The between-activities beat. Shows an encouragement message keyed to the activity that just finished, an up-next card with the next activity's illustration, name, and duration, plays a chime, and counts down 5 seconds on a draining progress ring. The countdown ends by calling onTransitionComplete, which makes the ViewModel re-emit GoToActivity, and the fragment collects that event to navigate to the next activity; the system back button is consumed so the transition cannot be escaped. Through CountdownPause, onStop pauses the countdown when the user has left Noctra and onResume continues it from the second it reached, so onTransitionComplete never fires while the fragment is not listening for GoToActivity (FR-2.3).

      Methods:

      - `+ onViewCreated()`
      - `- showTransitionText()`
      - `- observeNavigation()`
      - `- startCountdown(fromSeconds: Int)`
      - `+ onStop()`
      - `+ onResume()`
      - `- playChime()`
      - `- navigateToActivity(index: Int)`

    - RoutineCompletionOverlayFragment

      Stereotype: `<<Fragment>>`

      Role: A full-screen overlay shown when the last activity completes. Collects rewardResult to display the Dream Tokens earned and the new streak (the result's newStreak, the streak the completion wrote), blocks the back button, and after 4 seconds calls reset() and auto-navigates to the Companion tab. P7: the streak row's ⓘ calls openStreakRules, which pauses the 4-second timer while the Streak Rules sheet is open and restarts it in full when the sheet closes. There is no at-risk indicator here, because the completion has just cleared the first miss.

      Attributes:

      - `- routineViewModel: RoutineViewModel`
      - `- streakRulesSheet: BottomSheetDialog?`

      Methods:

      - `+ onViewCreated()`
      - `- bindViews()`
      - `- blockBackButton()`
      - `- observeRewardResult()`
      - `- populateRewards(result: RewardResult)`
      - `- openStreakRules()`
      - `- scheduleAutoDismiss()`

    - StreakRules

      Stereotype: `<<object>>`

      Role: P7 (SRS UC-2.1.3). Pure, read-only helpers for the Streak Rules sheet and the at-risk indicator. isAtRisk is the first miss AND a streak above zero. ruleLines builds the sheet's four lines in SRS order, taking the reset value from applyMissPenalty and the multiplier tiers from getMultiplier, so the words follow the rule code. No repository, no writes.

      Methods:

      - `+ isAtRisk(ledger: RewardLedger?): Boolean`
      - `+ isAtRisk(hasFirstMiss: Boolean, currentStreak: Int): Boolean`
      - `+ multiplierTiers(): List<MultiplierTier>`
      - `+ resetValue(): Int`
      - `+ ruleLines(): List<String>`

    - StreakRulesSheet

      Stereotype: `<<object>>`

      Role: P7 (SRS UC-2.1.3). Opens the shared Streak Rules bottom sheet over the calling fragment: the title, the StreakRules lines, a "Learn more" link to the help center's streaks article (helpArticleFragment, articleId "streaks"), and Got it. onClosed runs when the user closes it and stays on the same screen; the completion overlay uses it to restart its 4-second auto-close. Reads and writes nothing.

      Methods:

      - `+ show(fragment: Fragment, onClosed: () -> Unit): BottomSheetDialog`

    - ResumeRoutineDialogFragment

      Stereotype: `<<DialogFragment>>`

      Role: The resume prompt shown by MainActivity when a cached session is found on a fresh process. newInstance carries the step position, total steps, and minutes away, which the dialog shows with progress dots; Resume and Not Now are reported back through the Fragment Result API, leaving the decision and navigation to the caller. It is not cancelable by back press.

      Methods:

      - `+ newInstance(currentStepIndex: Int, totalSteps: Int, awayMinutes: Long)`
      - `+ onCreateDialog(savedInstanceState: Bundle?): Dialog`
      - `- renderProgressDots(totalSteps: Int, currentStepIndex: Int)`

    - ActivityInfoDialogFragment

      Stereotype: `<<DialogFragment>>`

      Role: A shared dialog showing an activity's illustration, label, duration, and description with the step number. It opens from long press on the Routine home cards and the start screen's list rows, and from the info buttons of the edit screens (Section 1.2); friendlyType maps the raw type to friendly wording.

      Methods:

      - `+ newInstance(activity: Activity, stepNumber: Int)`
      - `+ show(fm: FragmentManager, activity: Activity, stepNumber: Int)`
      - `+ friendlyType(raw: String?): String`

    - RoutineViewModel

      Stereotype: `<<ViewModel>>`

      Role: An AndroidViewModel shared across the whole execution flow through activityViewModels(). Holds the session data (activities, routineConfigId, currentStreak), the session state, the current step index, and two timers derived from persisted clocks through SessionClock (FR-2.3): a 60-minute in-session timer and the current activity's timer, alongside a 60-minute away clock; one-second tickers only refresh the displayed values, either the in-session or the away clock reaching 60 minutes ends the session through onSafetyNetExpired, and isAway (true while the user has left Noctra, not during a screen lock) drives the activity audio pause. setupSession seeds the data, called by the home screen's Begin, by the Start button on the home screen's Quick Routine sheet with quickMode on (the steps then come from QuickRoutine: every saved activity in order at its shortest option, FR-1.4), or by initializeIfNecessary for deep links, which fetches the active routine, validates the window through RoutineWindowProvider, and reads the current streak; initializeIfNecessary skips applying its result when a resumed session is already InProgress, so a late fetch cannot set it back to Ready (FR-2.3). startSession refuses to run outside the window, dates the row through resolveRoutineSessionDate (starts before 4 AM belong to the previous calendar day), inserts the routine_sessions row, writes the start_routine admin log entry, stores the local resume cache, starts the session timer, and emits GoToActivity(0). Activity timers are started by the active fragment through startCurrentActivityTimer, which hands a start requested while away to DeferredTimerStart for onAppReturned to run (FR-2.3); when the timer ends a non-final step advances the index, refreshes the cache, and emits GoToTransition, while the final step waits for the Complete Routine action. onTransitionComplete re-emits GoToActivity after the transition's countdown, and completeSession clears the resume cache, writes the complete_routine admin log entry as the parent for the nested reward ledger deltas, runs RewardCalculationUseCase, marks the session row complete with the reward figures (falling back to calculate when the write fails), and emits GoToCompletion. Backgrounding (FR-2.1, FR-2.3): onAppBackgrounded(leftApp) freezes the in-session elapsed, stamps away-since and stops both tickers only when leftApp is true, and otherwise (a screen lock) just checkpoints the elapsed; onAppReturned, on a live session, ends it if either clock reached 60 minutes, and otherwise resets the away clock, shifts step-start forward by the time away and restarts both tickers from the persisted values, or starts the deferred main timer if one was requested while away. isSessionLive (a running session or a debug preview) tells the screens whether a paused countdown may continue. On a cold start it clears a cache whose clock already reached 60 before recovery runs, and otherwise counts the time before the resume dialog is answered as away; confirmResume ends the session instead of resuming if a clock reached 60 meanwhile, and resumes the stored step with its remaining activity time carried over. Every expiry runs onSafetyNetExpired(reason), which clears the local cache, sets sessionState to Exited synchronously, sets endedNotice for the routine-home banner, and emits GoToHome. It does not write to Supabase. onLogout clears all per-user session state when Settings signs out.

      Recovery (FR-2.2) uses one rule, ReturnRule, on continuous time away from SessionClock, and it is the same on both process paths: under 5 minutes resumes at the exact step, 5 to 60 minutes offers Step 1 with the reason line, and 60 minutes or more ends the session with an explanation on the routine home. onAppReturned applies the rule to a live session on every return. Under 5 minutes it resumes silently. For 5 to 60 minutes it suspends the session (SessionState.Suspended) and offers Resumable. checkRecoveryState, called once per process from MainActivity's onResume, applies the rule after a cold start. confirmResume re-hydrates the active routine and continues at the chosen step, declineResume only clears the offer, and resumeStepForHome re-applies the rule for the home screen's Resume button. FR-2.4: updatesWithheld exposes whether updates must wait (session InProgress, or a resume dialog being offered or on screen), computed by UpdateGate, for MainActivity's update check and UpdateFlowDialogFragment (Section 2.7).

      Warm Shower (WARM_SHOWER_ACTIVITY_ID) is exempt from away while its timer runs (team decision: Warm Shower exception). A cache from the old app with no timer values is expired if its last-activity gap is over 60 minutes (team decision: no morning cleanup, safety fallback instead).

      Attributes:

      - `- routineSessionRepository: RoutineSessionRepository`
      - `- rewardLedgerRepository: RewardLedgerRepository`
      - `- routineRepository: RoutineRepository`
      - `- userProfileRepository: UserProfileRepository`
      - `- rewardCalculationUseCase: RewardCalculationUseCase`
      - `+ activities: List<Activity>`
      - `+ currentStreak: Int`
      - `+ isInitialized: StateFlow<Boolean>`
      - `+ isWindowExpired: StateFlow<Boolean>`
      - `+ sessionState: StateFlow<SessionState>`
      - `+ currentStepIndex: StateFlow<Int>`
      - `+ sessionSecondsRemaining: StateFlow<Int>`
      - `+ activitySecondsRemaining: StateFlow<Int>`
      - `+ isLastStep: Boolean`
      - `+ navigationEvent: SharedFlow<NavigationEvent>`
      - `+ rewardResult: StateFlow<RewardResult?>`
      - `+ recoveryState: StateFlow<RecoveryState>`
      - `+ endedNotice: StateFlow<EndReason?>`
      - `+ isAway: StateFlow<Boolean>`
      - `- leftDuringWarmShower: Boolean`
      - `+ quickMode: Boolean` (read-only outside; set by setupSession)
      - `+ isSessionLive: Boolean`
      - `- clock: SessionClock`
      - `- deferredTimerStart: DeferredTimerStart`

      Methods:

      - `+ setupSession(activities: List<Activity>, routineConfigId: String, currentStreak: Int, quickMode: Boolean = false)`
      - `+ initializeIfNecessary()`
      - `+ startSession()`
      - `+ startCurrentActivityTimer(durationSeconds: Int)`
      - `+ onActivityComplete()`
      - `+ onTransitionComplete()`
      - `+ onCompleteRoutineTapped()`
      - `- completeSession()`
      - `+ checkRecoveryState()`
      - `- offerResume(restartsFromStart: Boolean)`
      - `+ confirmResume()`
      - `+ declineResume()`
      - `+ resumeStepForHome(): Int`
      - `+ onAppBackgrounded(leftApp: Boolean)`
      - `+ onAppReturned()`
      - `- suspendForResumeDialog()`
      - `- applyLegacyCacheFallback(): Boolean`
      - `- onExemptActivityEndedWhileAway()`
      - `- startSessionTimer()`
      - `- runActivityTicker()`
      - `- onSafetyNetExpired(reason: EndReason)`
      - `+ clearEndedNotice()`
      - `+ reset()`
      - `+ onLogout()`

    - SessionState (nested in RoutineViewModel)

      Stereotype: `<<sealed class>>`

      Members: Ready, InProgress, Completed, Exited, Suspended (FR-2.2: a live session left for 5 to 60 minutes, in the same state as a relaunched process while the resume dialog decides).

    - ReturnRule (nested in RoutineViewModel)

      Stereotype: `<<object>>`

      Role: FR-2.2's single return rule, kept pure so it can be unit-tested (ReturnRuleTest). classify(awayMs) returns EXACT_STEP (under 5 minutes), RESTART_AT_STEP_1 (5 to 60 minutes) or EXPIRED (60 minutes or more). resumeStepIndex gives the step a resume starts at. legacyAction implements the old-cache fallback of the no-morning-cleanup team decision.

    - EndReason (nested in RoutineViewModel)

      Stereotype: `<<enum>>`

      Members: AWAY, SESSION_LIMIT. These choose the routine-home banner text.

    - NavigationEvent (nested in RoutineViewModel)

      Stereotype: `<<sealed class>>`

      Members: GoToActivity(index), GoToTransition(nextIndex), GoToCompletion, GoToHome.

    - RecoveryState (nested in RoutineViewModel)

      Stereotype: `<<sealed class>>`

      Members: None, Resumable(stepIndex, totalSteps, awayMinutes, restartsFromStart).

    - RoutineHomeViewModel

      Stereotype: `<<ViewModel>>`

      Role: An AndroidViewModel driving the home screen's sealed RoutineHomeState. loadHomeState gates on NetworkObserver.checkNow, then reads the profile's target bedtime and the active routine (a missing routine is NoRoutine), parse and hydrating its activity sequence; a locally cached session short-circuits to Resumable with the cached step index, and completion for tonight wins over window logic and yields Completed. Otherwise RoutineWindowProvider picks InWindow or BeforeWindow, both carrying the activity list, total duration, formatted bedtime and routine start time (bedtime minus duration), and the current streak; every state with the streak also carries streakAtRisk (P7), from StreakRules.isAtRisk on the same ledger read. The window opens at bedtime minus duration and closes 60 minutes after bedtime, handling windows that cross midnight. observeConnectivity collects ConnectivityMonitor.isOnline, so a disconnect flips to Offline immediately and a reconnect while the placeholder shows retries automatically.

      Attributes:

      - `- routineRepository: RoutineRepository`
      - `- routineSessionRepository: RoutineSessionRepository`
      - `- rewardLedgerRepository: RewardLedgerRepository`
      - `- userProfileRepository: UserProfileRepository`
      - `- networkObserver: NetworkObserver`
      - `+ state: StateFlow<RoutineHomeState>`
      - `+ activeRoutineConfigId: String?`

      Methods:

      - `+ refresh()`
      - `+ retry()`
      - `- loadHomeState()`
      - `- observeConnectivity()`

    - RoutineHomeState (nested in RoutineHomeViewModel)

      Stereotype: `<<sealed class>>`

      Members: Loading, Offline, NoRoutine, BeforeWindow(activities, totalDurationMinutes, targetBedtime, routineStartTime, currentStreak, streakAtRisk), InWindow(activities, totalDurationMinutes, targetBedtime, routineStartTime, currentStreak, streakAtRisk), Resumable(activities, totalDurationMinutes, currentStreak, resumeStepIndex, streakAtRisk), Completed(currentStreak, streakAtRisk), Error(message). streakAtRisk (P7) is StreakRules.isAtRisk on the same ledger read as currentStreak.

    - RewardCalculationUseCase

      Stereotype: `<<Use Case>>`

      Role: Computes and credits the rewards for a completed session. execute reads the ledger, resolves the night's calendar date from the session row (falling back to the pre-4 AM boundary), computes the new streak by the chain rule (consecutive night extends it, a re-run of the same night leaves it, a real gap restarts at 1, and a gap where every uncredited night is still pending suspends rather than breaks it), and returns a RewardResult carrying tokensEarned, xpEarned, multiplierApplied, streakTier, and newStreak; the ledger is then updated with the new token balance, streak, and high-water mark under the caller's log parent. The multiplier tiers on the new streak (1.0 below 3, 1.25 from 3, 1.5 from 7, 2.0 from 14) applied to a base of 100 Dream Tokens, and the routine pays no XP because mornings pay XP by sleep tier (Section 4.1). calculate is the offline fallback that returns the figures without writing. The companion object also holds applyMissPenalty, the shared first-miss and second-miss rule used by the morning checker and audit of Section 4.2.

      Attributes:

      - `- rewardRepository: RewardLedgerRepository?`
      - `- routineSessionRepository: RoutineSessionRepository?`

      Methods:

      - `+ execute(userId: String, sessionId: String, completedOnTime: Boolean, logParentId: String?): RewardResult`
      - `+ calculate(currentStreak: Int): RewardResult`
      - `+ getMultiplier(streak: Int): Double`
      - `+ getTierLabel(streak: Int): String`
      - `+ computeNewStreak(currentStreak: Int, lastSessionDate: LocalDate?, nightDate: LocalDate, gapNightsAllPending: Boolean): Int (companion)`
      - `+ applyMissPenalty(ledger: RewardLedger, missedDate: LocalDate): RewardLedger (companion)`

    - RewardResult (nested in RewardCalculationUseCase)

      Stereotype: `<<data class>>`

      Attributes:

      - `+ tokensEarned: Int`
      - `+ xpEarned: Int`
      - `+ multiplierApplied: Double`
      - `+ streakTier: String`
      - `+ newStreak: Int`

    - WindDownNotificationScheduler

      Stereotype: `<<object>>`

      Role: Computes the next routine window opening (target bedtime minus routine duration) and registers an exact AlarmManager alarm for WindDownNotificationReceiver, replacing any previous alarm with the same intent. It reads the bedtime and routine duration from the local notification cache first and falls back to Supabase, applies a one-per-app-day guard so a later bedtime change cannot fire twice on the same day, and cancels the alarm when the wind-down preference is off. Exact alarms degrade to inexact where the platform requires it. It is called after onboarding, after a bedtime or wind-down toggle change in Settings, from MainActivity's startup as a safety net, from the morning checker run, and from the receiver's own delivery chain.

      Methods:

      - `+ scheduleNext(context: Context)`
      - `+ cancel(context: Context)`

    - WindDownNotificationReceiver

      Stereotype: `<<BroadcastReceiver>>`

      Role: The alarm target, able to run with the app closed or the device dozing. Inside one goAsync window it stamps the fire day, reschedules the next alarm, and then checks the wind-down preference and the routine window, recomputed fresh from the profile and active routine, before posting the wind-down notification; a late alarm outside the window is suppressed rather than delivered. The notification's tap opens RoutineStartFragment through a navigation deep link, and permission failures on Android 13 and above are swallowed.

      Methods:

      - `+ onReceive(context: Context, intent: Intent)`
      - `- isRoutineWindowOpen(context: Context): Boolean`

    - RoutineWindowProvider

      Stereotype: `<<object>>`

      Role: The single source of truth for window and night-date logic. isTimeInWindow places the current time in [bedtime minus duration, bedtime plus 60 minutes], handling windows that cross midnight. resolveRoutineSessionDate attributes times before 4 AM to the previous calendar day so routines and sleep agree on what last night means, resolveRoutineScreenDate is the Routine screen's day boundary (3 AM, so a moved bedtime cannot reopen a second routine), and isSessionDateClosed is the night-closure guard; missJudgementDates serves the audit of Section 4.2.

      Methods:

      - `+ isTimeInWindow(now: LocalTime, targetBedtime: String, routineDurationMinutes: Int): Boolean`
      - `+ resolveRoutineSessionDate(now: LocalDateTime): LocalDate`
      - `+ resolveRoutineScreenDate(now: LocalDateTime): LocalDate`
      - `+ isSessionDateClosed(date: LocalDate, now: LocalDateTime): Boolean`
      - `+ missJudgementDates(anchor: LocalDate?, today: LocalDate): List<LocalDate>`

    - RoutinePersistenceHelper

      Stereotype: `<<object>>`

      Role: The local resume cache in SharedPreferences (routine_persistence_prefs): the active session id, the current step index, the total step count (the routine's real length, one to three), and the last activity timestamp, plus four session-timing fields: accumulated in-session elapsed time, an away-since timestamp (0 means not away), the current step's start instant (FR-2.1), and the in-session anchor (FR-2.3). The anchor grows FR-2.1's field set from three to four because the in-session clock keeps counting through a screen lock, and FR-2.1 requires that no field needed to decide an outcome exists only in memory. A ninth field, quick mode (FR-1.4), records that the session was started with Quick Routine; confirmResume reads it so a resumed Quick session runs the shortest options again instead of the saved durations, and a cache written before it existed reads as a normal session. Written when a session starts, on each step advance, when an activity's main timer starts, and on backgrounding, screen lock, return and resume; read by SessionClock, the recovery check, the home screen's resumable state, and cleared on completion or on any expiry, including the old-cache fallback (FR-2.2; the eight-hour morning cleanup no longer exists). Purely local; the Supabase session row remains the source of truth for status.

      Methods:

      - `+ setActiveSessionId(sessionId: String?)`
      - `+ getActiveSessionId(): String?`
      - `+ setCurrentStepIndex(index: Int)`
      - `+ getCurrentStepIndex(): Int`
      - `+ setTotalSteps(totalSteps: Int)`
      - `+ getTotalSteps(): Int`
      - `+ setLastActivityTimestamp(timestampMillis: Long)`
      - `+ getLastActivityTimestamp(): Long`
      - `+ setInSessionElapsedMillis(elapsedMillis: Long)`
      - `+ getInSessionElapsedMillis(): Long`
      - `+ setAwaySince(timestampMillis: Long)`
      - `+ getAwaySince(): Long`
      - `+ clearAwaySince()`
      - `+ setStepStart(timestampMillis: Long)`
      - `+ getStepStart(): Long`
      - `+ setInSessionAnchor(timestampMillis: Long)`
      - `+ getInSessionAnchor(): Long`
      - `+ setQuickMode(quick: Boolean)`
      - `+ isQuickMode(): Boolean`
      - `+ hasActiveSession(): Boolean`
      - `+ clear()`

    - RoutineSessionRepository

      Stereotype: `<<Repository>>`

      Role: Owns routine_sessions. In this transaction's share, startSession inserts the row with status PENDING and the night's session date, completeSession stamps the completion timestamp, status COMPLETED, and the reward figures, hasCompletedSessionForDate answers the completed-tonight gate for both the home screen and the start screen's entry gate, getSessionById supplies the authoritative night date to the reward calculation, and getSessionsInRange feeds its pending-gap check. The remaining methods belong to Sections 2.2 and 4.1.

      Methods:

      - `+ startSession(userId: String, routineConfigId: String, sessionDate: String, startTimestamp: String, quickMode: Boolean = false): RoutineSession`
      - `+ completeSession(sessionId: String, completionTimestamp: String, streakAtCompletion: Int, multiplierApplied: Double, tokensEarned: Int, xpEarned: Int, logParentId: String?)`
      - `+ hasCompletedSessionForDate(userId: String, sessionDate: String): Boolean`
      - `+ getSessionById(sessionId: String): RoutineSession?`
      - `+ getSessionsInRange(userId: String, startDate: String, endDate: String): List<RoutineSession>`
      - `~ startRow(userId: String, routineConfigId: String, sessionDate: String, startTimestamp: String, quickMode: Boolean): JsonObject` (companion; the inserted row, with quick_mode only for a Quick start)

    - QuickRoutine (cross-reference Section 1.2)

      Stereotype: `<<object>>`

      Role: Builds the Quick Routine run (FR-1.4): every saved activity, in the saved order, at its shortest option, with no time budget. Used by the Quick sheet, setupSession, and the resumable home state, so all three show and run the same steps.

      Methods:

      - `+ stepsFor(saved: List<Activity>, quick: Boolean): List<Activity>`
      - `+ totalMinutes(steps: List<Activity>): Int`

    - RoutineRepository (cross-reference Section 1.2)

      Stereotype: `<<Repository>>`

      Role: Owns routine_configurations and activity_library. For this transaction, getActiveRoutine supplies the active routine to the home state, the deep-link session setup, the resume re-hydration, and the receiver's window guard, and parseActivitySequence with hydrateActivitySequence turn its activity_sequence JSON into playable activities. The remaining methods belong to Section 1.2.

      Methods:

      - `+ getActiveRoutine(userId: String): RoutineConfiguration?`
      - `+ parseActivitySequence(jsonArray: JsonArray): List<RoutineActivityEntry>`
      - `+ hydrateActivitySequence(entries: List<RoutineActivityEntry>): List<Activity>`

    - RewardLedgerRepository (cross-reference Sections 1.2 and 2.2)

      Stereotype: `<<Repository>>`

      Role: Owns reward_ledger. For this transaction, getRewardLedger supplies the current streak behind every home and session state, and updateRewardLedger credits a completion's token balance and streak, nesting the delta entries under the admin log line. The remaining methods belong to Sections 1.2, 1.5, and 2.2.

      Methods:

      - `+ getRewardLedger(userId: String): RewardLedger?`
      - `+ updateRewardLedger(rewardLedger: RewardLedger, logParentId: String?)`

    - UserProfileRepository (cross-reference Sections 1.1 and 1.2)

      Stereotype: `<<Repository>>`

      Role: Owns user_profiles. For this transaction, getOrCreateProfile supplies target bedtime for the home state, the start gate, and the receiver's guard, and the onboarding flag the recovery check requires. The remaining methods belong to Sections 1.1, 1.2, and 1.4.

      Methods:

      - `+ getOrCreateProfile(userId: String): UserProfile`

    - NotificationPreferences (cross-reference Section 1.2)

      Stereotype: `<<object>>`

      Role: The SharedPreferences store behind the wind-down and morning score toggles. For this transaction, isWindDownEnabled gates the posted notification, getCachedBedtime with getCachedDuration seed the next alarm trigger, and appDayFor with setLastWindDownFireDay carry the one-per-app-day guard stamped when the receiver fires. The remaining methods belong to Sections 1.2 and 1.4.

      Methods:

      - `+ isWindDownEnabled(context: Context): Boolean`
      - `+ getCachedBedtime(context: Context): String?`
      - `+ getCachedDuration(context: Context): Int`
      - `+ appDayFor(now: LocalDateTime): String`
      - `+ setLastWindDownFireDay(context: Context, appDay: String)`
      - `+ getLastWindDownFireDay(context: Context): String?`

    - AppLogRepository (cross-reference Sections 1.1 and 1.2)

      Stereotype: `<<Repository>>`

      Role: Appends rows to the app_log admin feed. For this transaction, logWith writes the start_routine entry when a session begins and the complete_routine entry when it finishes, and the completion entry is the parent under which the reward ledger's nested delta entries land. The remaining methods belong to Sections 1.1 and 1.2.

      Methods:

      - `+ logWith(userId: String, runType: String, eventDetail: String, vararg pairs: Pair<String, String>, parentId: String?): String?`

    - NetworkObserver (cross-reference Section 1.5)

      Stereotype: `<<Utility>>`

      Role: Point-in-time connectivity checks over ConnectivityManager. For this transaction, checkNow gates the home state load before any request runs and re-checks on failure to choose between the offline and error states, and MainActivity uses it for its startup and offline-retry gates.

      Methods:

      - `+ checkNow(): Boolean`

    - ConnectivityMonitor (cross-reference Section 1.5)

      Stereotype: `<<object>>`

      Role: The process-wide connectivity StateFlow. For this transaction, the home screen's observeConnectivity collects isOnline, so a disconnect flips the screen to Offline immediately and a reconnect while the placeholder shows retries automatically.

      Attributes:

      - `+ isOnline: StateFlow<Boolean>`

    - ActivityIllustrations (cross-reference Section 1.2)

      Stereotype: `<<object>>`

      Role: For this transaction, load(imageView, label) resolves the picture behind the home screen's activity cards, the start screen's list rows, the transition's up-next card, and the activity info dialog, falling back to the placeholder when the label has no drawing. The remaining methods belong to Section 1.2.

      Methods:

      - `+ load(imageView: ImageView, label: String?)`

    - Supabase PostgREST client

      Stereotype: `<<external>>`

      Role: Supabase PostgREST API reached through SupabaseClient.from(table) by the repositories. External to the app's class model; drawn as a boundary box.

      Methods used here:

      - `from("routine_sessions")`, `from("routine_configurations")`, `from("activity_library")`, `from("reward_ledger")`, `from("user_profiles")`, `from("app_log")`, `select()`, `insert()`, `update()`

    Not included: UserSession supplies the signed-in user id and AuthErrorMapper maps load failures to snackbar text (Section 1.1); the sign-out cascade that invokes onLogout runs from Settings (Section 1.4); MissedSessionCheckerWorker and the audit that apply RewardCalculationUseCase.applyMissPenalty and RoutineWindowProvider.missJudgementDates belong to Section 4.2; and BootReceiver re-arms the alarm after a reboot (Section 2.6).

    Relationships:

    - `MainActivity → RoutineViewModel`: association (solid open arrow), observes and drives. onCreate wires the dialog result and the recovery observation, onResume calls checkRecoveryState once per process, onStart calls onAppReturned and onStop calls onAppBackgrounded (FR-2.1), and the dialog result calls confirmResume, then navigating to the start screen, or declineResume.
    - `MainActivity → ResumeRoutineDialogFragment`: composition (filled diamond at MainActivity), shows. newInstance carries the Resumable step index, total steps, minutes away, and showReason (restartsFromStart), and the dialog reports Resume or Not Now back through the Fragment Result API.
    - FR-2.2 removed the former `MainActivity → RoutinePersistenceHelper` dependency (the eight-hour morning cleanup and its route to the analytics dashboard). MainActivity no longer reads or clears the resume cache directly.
    - FR-2.4 adds `UpdateFlowDialogFragment → RoutineViewModel` and `MainActivity → RoutineViewModel` (update check) dependencies on `updatesWithheld`, so the update mechanism (Section 2.7) now depends on routine session state (Section 2.1). The rule itself lives in `UpdateGate` (update package).
    - `MainActivity → WindDownNotificationScheduler`: dependency (dashed open arrow), invokes. The cold-start safety net re-arms the next window alarm for onboarded users.
    - `MainActivity → each routine fragment`: association (solid open arrow), hosts. Every screen here is a destination of main_graph inside the activity's NavHost.
    - `RoutineHomeFragment → RoutineHomeViewModel`: dependency (dashed open arrow), observes and drives. The fragment collects state to render the screen, calls refresh() on every resume, and retry() from the offline placeholder.
    - `RoutineHomeFragment → RoutineViewModel`: dependency (dashed open arrow), drives. Begin seeds setupSession with the activity list, the active config id, and the streak before navigating; the Quick Routine sheet's Start does the same with quickMode on (FR-1.4); Resume takes its step from resumeStepForHome and calls confirmResume first; the ended-routine banner collects endedNotice and its close button calls clearEndedNotice (FR-2.2).
    - `RoutineHomeFragment → ActivityInfoDialogFragment`: composition (filled diamond at RoutineHomeFragment), opens. Long press on a card passes the activity and step number through show().
    - `RoutineHomeViewModel → RoutineHomeState`: association (solid open arrow), holds. The backing _state exposes state, which the fragment renders.
    - `RoutineStartFragment → RoutineViewModel`: dependency (dashed open arrow), observes and drives. initializeIfNecessary on entry, the window and completed-tonight gates, startSession from Start Routine, and navigationEvent for GoToActivity and GoToHome.
    - `RoutineStartFragment → RoutineSessionRepository`: dependency (dashed open arrow), invokes. The completed-tonight entry gate reads hasCompletedSessionForDate directly.
    - `RoutineStartFragment → RoutineStepAdapter`: composition (filled diamond at RoutineStartFragment), renders. Owns the list adapter over the Ready panel's ordered activity list.
    - `RoutineStartFragment → ActivityInfoDialogFragment`: composition (filled diamond at RoutineStartFragment), opens. Row long press passes the activity and step number through the adapter's onLongPress callback to show().
    - `each activity fragment → RoutineViewModel`: association (solid open arrow), observes and drives. Each starts its timer through startCurrentActivityTimer with the activity's duration, collects activitySecondsRemaining for the countdown, shows the Complete Routine action once the timer reaches zero and isLastStep allows it (invoking onCompleteRoutineTapped), and handles the navigation event's GoToTransition and GoToCompletion. They also handle GoToHome and watch sessionState for Exited or Suspended, returning to the routine home (FR-2.2). AudioscapeActivityFragment additionally reads isAway in onStop to pause its audio (FR-2.3), and collects isAway for the view's whole life so Warm Shower's audio stops when its timer ends outside Noctra (team decision: Warm Shower exception). Each also reads isAway in onStop to pause its pre-countdown, and isSessionLive in onResume to decide whether to continue it (FR-2.3).
    - `TimesUpTransitionFragment → RoutineViewModel`: association (solid open arrow), observes and drives. Its five-second countdown calls onTransitionComplete, which re-emits GoToActivity, and the fragment collects that event to navigate to the next activity. It reads isAway in onStop to pause the countdown and isSessionLive in onResume to continue it (FR-2.3), and returns to the routine home on GoToHome or on an Exited or Suspended sessionState (FR-2.2).
    - `RoutineCompletionOverlayFragment → RoutineViewModel`: dependency (dashed open arrow), observes. It collects rewardResult for the Dream Tokens and streak display and calls reset() before auto-navigating to the Companion tab.
    - `RoutineViewModel → SessionState`: association (solid open arrow), holds. The backing _sessionState exposes sessionState, which steps Ready, InProgress, Completed, Exited, and Suspended (FR-2.2).
    - `RoutineViewModel → NavigationEvent`: association (solid open arrow), emits. navigationEvent is a SharedFlow carrying GoToActivity, GoToTransition, GoToCompletion, and GoToHome to whichever screen is collecting.
    - `RoutineViewModel → RecoveryState`: association (solid open arrow), holds. The backing _recoveryState exposes recoveryState, which is either None or Resumable with the step index, total steps, minutes away, and restartsFromStart.
    - `RewardCalculationUseCase → RewardResult`: association (solid open arrow), produces. execute and calculate return the figures the ViewModel exposes through rewardResult.
    - `RoutineViewModel → RoutineSessionRepository`: dependency (dashed open arrow), delegates. startSession inserts the night's PENDING row and completeSession stamps its completion and reward figures.
    - `RoutineHomeViewModel → RoutineSessionRepository`: dependency (dashed open arrow), delegates. hasCompletedSessionForDate decides the Completed state.
    - `RewardCalculationUseCase → RoutineSessionRepository`: dependency (dashed open arrow), invokes. getSessionById supplies the authoritative night date and getSessionsInRange supports the pending-gap check.
    - `RoutineViewModel → RewardCalculationUseCase`: dependency (dashed open arrow), delegates. execute runs on completion under the complete_routine log parent, and calculate is the offline fallback for a failed write.
    - `RewardCalculationUseCase → RewardLedgerRepository`: dependency (dashed open arrow), invokes. execute reads the ledger and updateRewardLedger credits the tokens and streak with nested log deltas.
    - `RoutineViewModel → RewardLedgerRepository`: dependency (dashed open arrow), delegates. getRewardLedger supplies the streak when the session is set up and re-hydrated.
    - `RoutineHomeViewModel → RewardLedgerRepository`: dependency (dashed open arrow), delegates. getRewardLedger supplies the streak carried by the window and completion states.
    - `RoutineViewModel → RoutineRepository`: dependency (dashed open arrow), delegates. initializeIfNecessary and confirmResume fetch the active routine and parse and hydrate its activity sequence.
    - `RoutineHomeViewModel → RoutineRepository`: dependency (dashed open arrow), delegates. loadHomeState fetches and hydrates the active routine; a missing routine is NoRoutine.
    - `WindDownNotificationReceiver → RoutineRepository`: dependency (dashed open arrow), invokes. getActiveRoutine feeds the fresh window guard at fire time.
    - `RoutineViewModel → UserProfileRepository`: dependency (dashed open arrow), delegates. getOrCreateProfile supplies the bedtime that validates the start gate and the onboarding flag the recovery check requires.
    - `RoutineHomeViewModel → UserProfileRepository`: dependency (dashed open arrow), delegates. getOrCreateProfile supplies target bedtime for the window evaluation.
    - `WindDownNotificationReceiver → UserProfileRepository`: dependency (dashed open arrow), invokes. getOrCreateProfile supplies the bedtime for the window guard.
    - `RoutineViewModel → AppLogRepository`: dependency (dashed open arrow), invokes. logWith writes start_routine at session start and complete_routine at completion, the parent for the ledger's nested deltas.
    - `RoutineViewModel → RoutineWindowProvider`: dependency (dashed open arrow), invokes. resolveRoutineSessionDate dates the session row and isTimeInWindow validates the start gate.
    - `RoutineHomeViewModel → RoutineWindowProvider`: dependency (dashed open arrow), invokes. isTimeInWindow picks InWindow or BeforeWindow and resolveRoutineScreenDate dates tonight's completion check.
    - `WindDownNotificationReceiver → RoutineWindowProvider`: dependency (dashed open arrow), invokes. isTimeInWindow re-checks the window at fire time.
    - `RewardCalculationUseCase → RoutineWindowProvider`: dependency (dashed open arrow), invokes. resolveRoutineSessionDate is the fallback when the session row cannot be read.
    - `RoutineViewModel → SessionClock`: composition (filled diamond at RoutineViewModel), derives. The ViewModel owns one SessionClock and reads the in-session, away and activity clocks from it on every ticker refresh, and drives its transitions (start, left, locked, returned, step advanced, activity timer started, resume) from the lifecycle and navigation events (FR-2.3).
    - `SessionClock → RoutinePersistenceHelper`: dependency (dashed open arrow), reads and writes. All four timing fields live in the resume cache; SessionClock keeps nothing in memory.
    - `RoutineViewModel → DeferredTimerStart`: composition (filled diamond at RoutineViewModel), defers. startCurrentActivityTimer hands it a start requested while away, and onAppReturned takes it back and starts the timer (FR-2.3).
    - `each activity fragment and TimesUpTransitionFragment → CountdownPause`: composition (filled diamond at the fragment), pauses. Each owns one CountdownPause for its own countdown, consulted in onStop and onResume (FR-2.3).
    - `RoutineViewModel → RoutinePersistenceHelper`: dependency (dashed open arrow), writes and reads. The resume cache is written at start and each step advance, the timing fields are also written on backgrounding, return and resume, read by the recovery check, and cleared on completion and safety-net expiry.
    - `RoutineHomeViewModel → RoutinePersistenceHelper`: dependency (dashed open arrow), reads. hasActiveSession with the cached step index produce the Resumable state; isQuickMode decides whether it shows the Quick durations.
    - `RoutineHomeFragment → QuickRoutine`: dependency (dashed open arrow), invokes. The Quick Routine sheet's rows and total come from stepsFor and totalMinutes (FR-1.4).
    - `RoutineViewModel → QuickRoutine`: dependency (dashed open arrow), invokes. setupSession builds the session's steps through stepsFor, so the sheet and the session use the same steps.
    - `RoutineHomeViewModel → QuickRoutine`: dependency (dashed open arrow), invokes. The Resumable state of a Quick session shows the shortened steps and total.
    - `WindDownNotificationReceiver → WindDownNotificationScheduler`: dependency (dashed open arrow), invokes. It stamps the fire day, then scheduleNext keeps the one-alarm-per-day chain alive.
    - `WindDownNotificationScheduler → NotificationPreferences`: dependency (dashed open arrow), reads. The cached bedtime and duration seed the next trigger, gated by the wind-down toggle and the last-fire-day guard.
    - `WindDownNotificationReceiver → NotificationPreferences`: dependency (dashed open arrow), invokes. appDayFor with setLastWindDownFireDay stamp the fire day, and isWindDownEnabled gates the post.
    - `RoutineHomeViewModel → NetworkObserver`: dependency (dashed open arrow), invokes. checkNow gates loadHomeState before any request and re-checks on failure to choose between the offline and error states.
    - `RoutineHomeViewModel → ConnectivityMonitor`: dependency (dashed open arrow), observes. observeConnectivity collects isOnline, so a disconnect flips to Offline immediately and a reconnect while the placeholder shows retries.
    - `WindDownNotificationReceiver → RoutineStartFragment`: dependency (dashed open arrow), opens. The posted notification's tap carries a navigation deep link to the start screen.
    - `RoutineHomeFragment → ActivityIllustrations`: dependency (dashed open arrow), invokes. Each home card's picture resolves through load with the activity label.
    - `RoutineStepAdapter → ActivityIllustrations`: dependency (dashed open arrow), invokes. Each Ready panel row's picture resolves through load with the activity label.
    - `TimesUpTransitionFragment → ActivityIllustrations`: dependency (dashed open arrow), invokes. The up-next card's picture resolves through load with the activity label.
    - `ActivityInfoDialogFragment → ActivityIllustrations`: dependency (dashed open arrow), invokes. The dialog's picture resolves through load with the activity label.
    - `AudioscapeActivityFragment → WaveformView`: composition (filled diamond at AudioscapeActivityFragment), renders. The screen layout inflates it as the animated waveform, shown only for the waveform variant and driven with start and stop alongside playback.
    - `RoutineSessionRepository → Supabase PostgREST client`: dependency (dashed open arrow), invokes. Selects, inserts, and updates routine_sessions.
    - `RoutineRepository → Supabase PostgREST client`: dependency (dashed open arrow), invokes. Reads routine_configurations and the activity library.
    - `RewardLedgerRepository → Supabase PostgREST client`: dependency (dashed open arrow), invokes. Reads and updates reward_ledger.
    - `UserProfileRepository → Supabase PostgREST client`: dependency (dashed open arrow), invokes. Reads user_profiles for bedtime and onboarding flags.
    - `AppLogRepository → Supabase PostgREST client`: dependency (dashed open arrow), invokes. Appends app_log entries.

  - Sequence Diagram

    Summary: Eight flows cover this transaction: open Routine Home, begin a routine, run an activity, complete a routine, resume an unfinished session, the wind-down notification, the activity info dialog, and edit routine. Slow-Paced Breathing stands in for the four activity fragments, which share one execution skeleton. Participants are listed in left-to-right order, and each flow draws only the subset its steps use. Solid arrows are calls, dashed arrows are returns; bracketed text marks a branch condition.

    Participants (left to right): User, MainActivity, RoutineHomeFragment, RoutineStartFragment, BreathingActivityFragment, TimesUpTransitionFragment, AudioscapeActivityFragment, RoutineCompletionOverlayFragment, ResumeRoutineDialogFragment, ActivityInfoDialogFragment, RoutineStepAdapter, ActivityIllustrations, RoutineHomeViewModel, RoutineViewModel, RewardCalculationUseCase, WindDownNotificationReceiver, WindDownNotificationScheduler, RoutineWindowProvider, RoutinePersistenceHelper, NetworkObserver, ConnectivityMonitor, UserProfileRepository, RoutineRepository, RoutineSessionRepository, RewardLedgerRepository, AppLogRepository, NotificationPreferences, Supabase PostgREST client.

    Flow 1: Open Routine Home

    1. User → RoutineHomeFragment: tap the Routine tab in the bottom navigation.
    2. RoutineHomeFragment → RoutineHomeViewModel: observeState() subscribes to state and the ViewModel's init block runs loadHomeState().
    3. RoutineHomeViewModel → NetworkObserver: checkNow() gates the load before any request runs.
    Branch, offline at entry: checkNow() reports no connection and state becomes Offline, which the fragment replaces with the retry view.
    4. RoutineHomeViewModel → UserProfileRepository: getOrCreateProfile(userId) supplies target bedtime for the window evaluation.
    5. RoutineHomeViewModel → RoutineRepository: getActiveRoutine(userId) with parseActivitySequence and hydrateActivitySequence builds the playable activities.
    Branch, no routine: getActiveRoutine returns null and state becomes NoRoutine, which the fragment shows as the empty setup prompt.
    6. RoutineHomeViewModel → RoutinePersistenceHelper: hasActiveSession() with getCurrentStepIndex() read the local resume cache.
    Branch, cached session: hasActiveSession answers yes, the streak reads, and state becomes Resumable with the cached step index behind the Resume Routine button.
    7. RoutineHomeViewModel → RoutineWindowProvider: resolveRoutineScreenDate(now) dates tonight's completion check at the 3 AM boundary.
    8. RoutineHomeViewModel → RoutineSessionRepository: hasCompletedSessionForDate(userId, sessionDate) answers whether tonight already completed.
    9. RoutineHomeViewModel → RewardLedgerRepository: getRewardLedger(userId) supplies the current streak carried by the completion and window states.
    Branch, completed tonight: state becomes Completed and the celebration card shows the streak.
    10. RoutineHomeViewModel → RoutineWindowProvider: isTimeInWindow(now, targetBedtime, routineDurationMinutes) picks InWindow or BeforeWindow, handling windows that cross midnight.
    11. RoutineHomeViewModel → RoutineHomeFragment: state emits; the fragment renders the screen for the state: the before-window cards with streak, window hint, and Edit Routine button, or the in-window cards with the Begin Routine button.
    12. RoutineHomeFragment → ActivityIllustrations: load(imageView, label) resolves each card's picture with the placeholder fallback.
    13. RoutineHomeFragment → RoutineHomeViewModel: onResume runs refresh() again so returning to the tab re-reads the state.
    Branch, load failure: a thrown read re-checks connectivity; offline becomes the Offline state and online becomes Error with the message mapped by AuthErrorMapper.
    Branch, connection drop: ConnectivityMonitor pushes false and state flips to Offline immediately; a push of true while the placeholder shows runs retry() (steps 3 to 11).

    Flow 2: Begin a routine

    1. User → RoutineHomeFragment: tap Begin Routine in the in-window state.
    2. RoutineHomeFragment → RoutineViewModel: setupSession(activities, routineConfigId, currentStreak) seeds the session data and marks the ViewModel initialized.
    Branch, Quick Routine (FR-1.4): the user taps Quick Routine instead. RoutineHomeFragment → QuickRoutine: stepsFor(activities, quick = true) and totalMinutes build the confirmation sheet's rows and total, which open before anything starts. Cancel closes the sheet and nothing starts. Start closes it and calls setupSession(activities, routineConfigId, currentStreak, quickMode = true); RoutineViewModel → QuickRoutine: stepsFor builds the same shortened steps, and the flow continues at step 3 unchanged. At step 11 the inserted row also carries quick_mode = true, and at step 15 setQuickMode(true) is stored with the resume cache (a Begin session stores false and its row carries no quick_mode).
    3. RoutineHomeFragment → RoutineStartFragment: navigate to the start screen; initializeIfNecessary() runs on entry and returns early for the seeded session, then evaluateEntry() passes the gates and shows the Wind Down panel.
    Branch, expired window on entry: evaluateEntry shows the expired-window toast and bounces back to Routine Home.
    Branch, already completed tonight: hasCompletedSessionForDate answers yes for tonight's screen date and the screen bounces silently.
    4. User → RoutineStartFragment: tap Start Activity; the loading panel pulses for about two seconds before the Ready panel appears.
    5. RoutineStartFragment → RoutineViewModel: populateRoutineData() reads the ordered activities from the ViewModel and sums their durations for the Ready panel.
    6. RoutineStartFragment → RoutineStepAdapter: setupRecyclerView() renders the Ready panel's rows; a row's long press opens the activity's info dialog (Flow 7).
    7. User → RoutineStartFragment: tap Start Routine.
    8. RoutineStartFragment → RoutineViewModel: startSession() runs the start gates and begins the session.
    Branch, expired window: the cached window-expired flag refuses the start and no session event follows.
    9. RoutineViewModel → RoutineViewModel: sessionState becomes InProgress and the step index resets to zero.
    10. RoutineViewModel → RoutineWindowProvider: resolveRoutineSessionDate(now) dates the night's session row (starts before 4 AM belong to the previous calendar day).
    11. RoutineViewModel → RoutineSessionRepository: startSession(userId, routineConfigId, sessionDate, startTimestamp) inserts the PENDING row.
    12. RoutineSessionRepository → Supabase PostgREST client: insert() writes the row.
    13. RoutineViewModel → AppLogRepository: logWith(start_routine) writes the admin entry for the session.
    14. AppLogRepository → Supabase PostgREST client: insert() appends the app_log row.
    15. RoutineViewModel → RoutinePersistenceHelper: setActiveSessionId, setCurrentStepIndex, setTotalSteps (the number of activities in the routine), and setLastActivityTimestamp store the resume cache; SessionClock.start() initialises the timing fields: in-session elapsed 0 with the anchor at now, away-since cleared, and step-start at now.
    16. RoutineViewModel → RoutineStartFragment: navigationEvent emits GoToActivity(0) while the sixty-minute session timer runs.
    17. RoutineStartFragment → BreathingActivityFragment: navigateToActivity(0) dispatches by matching the activity label: Slow-Paced Breathing to BreathingActivityFragment, Gratitude Journaling to GratitudeJournalingActivityFragment, Progressive Muscle Relaxation and Bedtime Stretching to GenericTimerActivityFragment, and everything else to AudioscapeActivityFragment.
    Branch, exit: the exit button navigates directly back to Routine Home.

    Flow 3: Run an activity

    1. BreathingActivityFragment → BreathingActivityFragment: showPreCountdownPanel() runs the local 15-second pre-countdown, then the breathing panel starts with its 4-second inhale, 7-second hold, and 8-second exhale phases.
    2. BreathingActivityFragment → RoutineViewModel: startCurrentActivityTimer(durationSeconds) starts the ViewModel-owned main timer for the activity's duration. SessionClock.onActivityTimerStarted() re-stamps step-start at this moment, after the transition and the 15-second pre-countdown, minus any activity time carried over from a cold-start resume (FR-2.3).
    3. RoutineViewModel → BreathingActivityFragment: activitySecondsRemaining emits each second, worked out as the duration minus the time since step-start rather than decremented; the fragment renders the countdown and freezes the animation at zero.
    Branch, final step: the timer reaches zero with isLastStep set, no transition follows, and the fragment shows the Complete Routine action (Flow 4).
    4. RoutineViewModel → RoutineViewModel: the timer ends on a non-final step and onActivityComplete() advances the step index.
    5. RoutineViewModel → RoutinePersistenceHelper: setCurrentStepIndex(index) with setLastActivityTimestamp refreshes the resume cache, and SessionClock.onStepAdvanced() records the new step's start instant and checkpoints the in-session elapsed (FR-2.1).
    6. RoutineViewModel → BreathingActivityFragment: navigationEvent emits GoToTransition(nextIndex).
    7. BreathingActivityFragment → TimesUpTransitionFragment: the transition hop opens TimesUpTransitionFragment, whose back button is consumed.
    8. TimesUpTransitionFragment → TimesUpTransitionFragment: showTransitionText() keys the encouragement to the finished activity and fills the up-next card with the next activity's illustration, name, and duration through ActivityIllustrations.load; playChime() sounds and startCountdown() drains 5 seconds on the progress ring.
    9. TimesUpTransitionFragment → RoutineViewModel: onTransitionComplete() ends the countdown.
    10. RoutineViewModel → TimesUpTransitionFragment: navigationEvent re-emits GoToActivity with the advanced index.
    11. TimesUpTransitionFragment → AudioscapeActivityFragment: navigateToActivity(nextIndex) opens the next activity by matching its label, AudioscapeActivityFragment in this example (the mapping is in Flow 2).
    Branch, backgrounding and return (FR-2.1, FR-2.3): MainActivity.onStop calls RoutineViewModel.onAppBackgrounded(leftApp) before super.onStop(), so fragments' onStop already sees isAway, and skips the call during a configuration change such as rotation. leftApp is true only when the screen is interactive and the keyguard is not locked (PowerManager.isInteractive and KeyguardManager.isKeyguardLocked).
    - Leaving Noctra (leftApp true; Home or another app): SessionClock.onLeft() freezes the in-session elapsed and stamps away-since. The session ticker and the activity timer stop, and isAway becomes true, so AudioscapeActivityFragment pauses its audio in onStop (team decision: leaving Noctra pauses the activity timer and audio). In the same onStop, the activity screen's 15-second pre-countdown and the transition's 5-second countdown pause, so neither can finish while the user is away. If a main timer start is still requested while away, startCurrentActivityTimer holds it in DeferredTimerStart instead of writing step-start.
    - Leaving Noctra while the Warm Shower timer runs (team decision, FR-2.2): this is not away. SessionClock.onLeftDuringExemptActivity(step-start + duration) stores the shower's end instant as away-since. Both tickers, the shower timer and its audio keep running, and isAway stays false. If the shower timer ends while the user is still outside Noctra, the step does not advance: isAway becomes true, which pauses the audio, the in-session ticker stops, and the away clock runs from that instant under the normal rules below.
    - Screen lock (leftApp false): not backgrounding (team decision: a screen lock does not count as leaving Noctra). The in-session clock keeps counting, the away clock does not start, and the activity timer and audio keep running. onLocked() only checkpoints the elapsed and the anchor, so a process killed during the lock still counts the locked time.
    - Return with a live session (FR-2.2): MainActivity.onStart calls onAppReturned(). If either clock has reached 60 minutes, the session ends through onSafetyNetExpired. Otherwise ReturnRule classifies the continuous time away. Returning from a screen lock changes nothing, because the user was never away; the countdowns kept running through the lock.
      - Under 5 minutes, silent resume: onReturned() clears away-since and shifts step-start forward by the time away, so the activity, and a cold start after it, resumes with the same remaining time. The anchor moves to now so the in-session counter continues from the stored value, never 60. Both tickers restart and isAway clears, so audio resumes in onResume. A main timer deferred while away starts now, with step-start written at the return. In onResume a paused pre-countdown or transition countdown continues from the time it had left. The activity ticker waits one tick before its first completion check, so a timer that is already finished emits after the fragment's collector has re-subscribed.
      - 5 to 60 minutes, suspend: suspendForResumeDialog() stops the timers, drops any deferred main-timer start, and keeps the cache and the away clock, and sessionState becomes Suspended. Because the session is no longer live, a paused countdown is not continued; the activity or transition fragment returns to the routine home, and Flow 5 continues from step 6 with restartsFromStart set, exactly as after a cold start.
    - Cold start: onAppReturned() runs in onStart, before checkRecoveryState in onResume. First comes the old-cache fallback (team decision: no morning cleanup): a cache with no FR-2.1 or FR-2.3 timer values is cleared as expired if its last-activity gap is over 60 minutes; otherwise away-since is seeded from last-activity. Then, if either clock already reached 60 minutes, the cache is cleared at once, so recovery finds no session. Otherwise onColdStartPendingDialog() stamps away-since if it is not set (the process died during a lock or crashed), so the time the resume dialog is on screen counts as away rather than in-session.
    Branch, expiry (in-session or away reaches 60 minutes, or the old-cache fallback): onSafetyNetExpired(reason) runs one path for all of them. It stops the timers, synchronously clears the resume cache, and sets sessionState to Exited, so a recovery check that runs right afterwards cannot see the session. It then sets endedNotice (AWAY or SESSION_LIMIT) and emits GoToHome. Activity and transition fragments return to the routine home on GoToHome or on the Exited state, and the routine home shows the banner explaining why the routine ended. No resume dialog is offered, a paused countdown is not continued, and any deferred main-timer start is dropped. Nothing is written to Supabase.

    Flow 4: Complete a routine

    1. User → BreathingActivityFragment: tap Complete Routine on the final activity.
    2. BreathingActivityFragment → RoutineViewModel: onCompleteRoutineTapped() hands the final step to onActivityComplete(), which runs completeSession(); the timers cancel and sessionState becomes Completed.
    3. RoutineViewModel → RoutinePersistenceHelper: clear() removes the resume cache.
    4. RoutineViewModel → AppLogRepository: logWith(complete_routine) writes the admin entry and returns its id as the log parent.
    5. AppLogRepository → Supabase PostgREST client: insert() appends the app_log row.
    6. RoutineViewModel → RewardCalculationUseCase: execute(userId, sessionId, completedOnTime, logParentId) computes and credits the rewards under that parent.
    7. RewardCalculationUseCase → RewardLedgerRepository: getRewardLedger(userId) reads the current balance and streak.
    8. RewardCalculationUseCase → RoutineSessionRepository: getSessionById(sessionId) supplies the night's session date and getSessionsInRange feeds the pending-gap check; a missing row falls back to resolveRoutineSessionDate.
    9. RewardCalculationUseCase → RewardCalculationUseCase: computeNewStreak applies the chain rule and calculate() applies the streak multiplier to the 100 Dream Token base; the routine pays no XP.
    10. RewardCalculationUseCase → RewardLedgerRepository: updateRewardLedger(ledger, logParentId) credits the token balance and streak with the nested delta entries.
    11. RewardLedgerRepository → Supabase PostgREST client: update() writes the reward_ledger row.
    12. RewardCalculationUseCase → RoutineViewModel: execute returns RewardResult (tokensEarned, xpEarned, multiplierApplied, streakTier, newStreak), which the ViewModel stores.
    13. RoutineViewModel → RoutineSessionRepository: completeSession(sessionId, completionTimestamp, streakAtCompletion, multiplierApplied, tokensEarned, xpEarned, logParentId) stamps the row COMPLETED with the reward figures.
    14. RoutineSessionRepository → Supabase PostgREST client: update() writes the completion and reward figures and insert() appends the session_status entry beneath the log parent.
    Branch, completion write failure: execute or the session-row update throws; the catch sets rewardResult from calculate(currentStreak) and GoToCompletion still emits.
    15. RoutineViewModel → BreathingActivityFragment: navigationEvent emits GoToCompletion.
    16. BreathingActivityFragment → RoutineCompletionOverlayFragment: the completion hop opens the overlay, whose back button is blocked.
    17. RoutineViewModel → RoutineCompletionOverlayFragment: rewardResult emits; the overlay shows the Dream Tokens earned and the new streak.
    18. RoutineCompletionOverlayFragment → RoutineViewModel: after 4 seconds reset() clears the session state.
    19. RoutineCompletionOverlayFragment → RoutineCompletionOverlayFragment: the overlay auto-navigates to the Companion tab (Section 2.2).

    Flow 5: Resume an unfinished session

    (FR-2.2: this flow covers the cold start. A surviving process that was left for 5 to 60 minutes joins it at step 6 through onAppReturned's suspend branch in Flow 3, so for any gap of 5 minutes or more the behaviour is the same either way. The eight-hour morning cleanup that used to run here was deleted, and onAppReturned's old-cache fallback replaces it.)
    1. MainActivity → MainActivity: onResume runs checkResumableRoutine(). onAppReturned() already ran in onStart (Flow 3).
    2. MainActivity → UserProfileRepository: getOrCreateProfile(userId) supplies the onboarding flag that gates the recovery check.
    3. MainActivity → RoutineViewModel: checkRecoveryState() applies the return rule to the cached session once per ViewModel instance.
    4. RoutineViewModel → SessionClock: awayElapsed() gives the continuous time away from the persisted away-since, not from the last-activity timestamp; RoutinePersistenceHelper.getCurrentStepIndex() reads the cached step, and getTotalSteps() supplies the routine length for the resume offer.
    Branch, no usable cache: recoveryState stays None and no offer is made.
    5. RoutineViewModel → RoutineViewModel: ReturnRule.classify gives EXACT_STEP for under 5 minutes, which resumes at the cached step, and RESTART_AT_STEP_1 for 5 to 60 minutes, which resumes at the first activity with restartsFromStart set. offerResume takes N from the in-memory routine, else the step count stored in the resume cache, else the active routine's activity sequence.
    Branch, 60 minutes or more: onSafetyNetExpired(AWAY) clears the cache, sessionState becomes Exited, no dialog is offered, and the routine home shows the explanation banner. In practice onAppReturned has already done this in onStart.
    6. RoutineViewModel → MainActivity: recoveryState emits Resumable(stepIndex, totalSteps, awayMinutes, restartsFromStart).
    7. MainActivity → ResumeRoutineDialogFragment: showResumeDialogIfNeeded opens the dialog through newInstance with the step position, total steps, minutes away, showReason and progress dots. With showReason it reads "Resume at Step 1 of N" plus "You were away a while, so the wind-down has cooled. Let's start fresh." The dialog is not cancelable by back press.
    8. User → ResumeRoutineDialogFragment: tap Resume.
    9. ResumeRoutineDialogFragment → MainActivity: the Fragment Result API reports the choice and dismisses the dialog.
    Branch, Not Now: the result reports false and declineResume() clears the offer. If a routine screen is still showing (one Android brought back after closing the app, with no routine running behind it), MainActivity then opens the routine home, where Resume Routine is; anywhere else nothing changes.
    10. MainActivity → RoutineViewModel: confirmResume() re-hydrates the session at the chosen step.
    11. RoutineViewModel → RoutineRepository: getActiveRoutine(userId) with parseActivitySequence and hydrateActivitySequence rebuild the playable activities; a missing routine clears the cache and ends the offer. RoutineViewModel → RoutinePersistenceHelper: isQuickMode() is passed to setupSession, so a Quick session's steps are switched back to their shortest options through QuickRoutine before resuming (FR-1.4).
    12. RoutineViewModel → RewardLedgerRepository: getRewardLedger(userId) reads the current streak for the re-seeded session.
    13. RoutineViewModel → SessionClock: if either clock has already reached 60 minutes while the dialog was on screen, the session ends through onSafetyNetExpired instead of resuming. Otherwise the active session id, chosen step index, and last activity timestamp rewrite the resume cache, and resumeAt() ends the away period, restarts the in-session clock from the stored elapsed (never 60) by moving the anchor to now, and writes step-start (FR-2.1). When the chosen step is the stored step, the activity time already used before the cold start (up to away-since, or up to now if the process died during a screen lock) is carried into the next startCurrentActivityTimer, so the activity's timer is rebuilt with the same remaining time rather than restarted (FR-2.3). Any other step starts its activity fresh. Known limit: the fragment's 15-second pre-countdown still replays before the rebuilt timer continues; the step and the remaining activity time are exact. Leaving Noctra during that replay pauses it like any other pre-countdown.
    14. MainActivity → RoutineStartFragment: navigateToRoutineStart() opens the start screen, which is already collecting navigation events.
    15. RoutineViewModel → RoutineStartFragment: navigationEvent emits GoToActivity with the chosen step while the session timer restarts.
    16. RoutineStartFragment → BreathingActivityFragment: navigateToActivity dispatches to the chosen step's activity by matching its label (the mapping is in Flow 2).
    Branch, resume from the home screen: the resumable state's Resume Routine button takes its step from resumeStepForHome(). That applies the same return rule to the current time away, so the label matches where the resume will start. The button then calls confirmResume (steps 10 to 13), and the home screen navigates to the start screen.

    Flow 6: Wind-down notification

    1. WindDownNotificationReceiver → WindDownNotificationReceiver: onReceive() runs in one goAsync window with the app closed or the device dozing.
    2. WindDownNotificationReceiver → NotificationPreferences: appDayFor(now) with setLastWindDownFireDay(context, appDay) stamp the one-per-app-day fire guard.
    3. WindDownNotificationReceiver → WindDownNotificationScheduler: scheduleNext(context) re-arms the chain before any gate can return.
    4. WindDownNotificationScheduler → NotificationPreferences: getCachedBedtime(context) with getCachedDuration(context) seed the next trigger, the last-fire-day guard rolls a same-day recomputation forward, and the alarm cancels when the wind-down preference is off; the exact alarm registers for the receiver, degrading to inexact where the platform requires it.
    Branch, empty cache: getOrCreateProfile and getActiveRoutine fetch the bedtime and duration from Supabase and re-cache them.
    5. WindDownNotificationReceiver → NotificationPreferences: isWindDownEnabled(context) gates the post.
    Branch, preference off: the wind-down toggle is off and the receiver returns without posting.
    6. WindDownNotificationReceiver → UserProfileRepository: getOrCreateProfile(userId) supplies the bedtime for the fresh window recomputation.
    7. WindDownNotificationReceiver → RoutineRepository: getActiveRoutine(userId) supplies the routine; a missing routine suppresses the post.
    8. WindDownNotificationReceiver → RoutineWindowProvider: isTimeInWindow(now, targetBedtime, routineDurationMinutes) re-checks the window at fire time.
    Branch, window closed: a late alarm outside the window is suppressed rather than delivered.
    9. WindDownNotificationReceiver → User: the wind-down notification posts; permission failures on Android 13 and above are swallowed.
    10. User → RoutineStartFragment: tap the notification; its navigation deep link opens the start screen directly through the navigation host.
    11. RoutineStartFragment → RoutineViewModel: initializeIfNecessary() fetches the active routine and profile, hydrates the activities, reads the current streak, and validates the window before seeding the session; the entry gates then evaluate as in Flow 2.

    Flow 7: Activity info dialog

    1. User → RoutineHomeFragment: long press an activity card.
    2. RoutineHomeFragment → ActivityInfoDialogFragment: show(fm, activity, stepNumber) opens the dialog with the illustration, label, step badge, duration, type, and description.
    Branch, start screen row: a Ready panel row's long press reaches the same dialog through the adapter's onLongPress callback.
    3. ActivityInfoDialogFragment → ActivityIllustrations: load(imageView, label) resolves the dialog's picture with the placeholder fallback.

    Flow 8: Edit routine

    1. User → RoutineHomeFragment: tap Edit Routine in the before-window state.
    2. RoutineHomeFragment → RoutineHomeFragment: navigateToEditRoutine() enters the routine edit flow (Section 1.2).

- Data Design

  - ERD or Schema

    Diagram title: ERD - Module 2.1: Nightly Routine Execution

    <table>
      <tr>
        <th colspan="3">routine_sessions</th>
      </tr>
      <tr>
        <td>PK</td>
        <td>id</td>
        <td>UUID</td>
      </tr>
      <tr>
        <td>FK</td>
        <td>user_id</td>
        <td>TEXT</td>
      </tr>
      <tr>
        <td>FK</td>
        <td>routine_config_id</td>
        <td>UUID (nullable)</td>
      </tr>
      <tr>
        <td></td>
        <td>session_date</td>
        <td>DATE</td>
      </tr>
      <tr>
        <td></td>
        <td>start_timestamp</td>
        <td>TIMESTAMP</td>
      </tr>
      <tr>
        <td></td>
        <td>completion_timestamp</td>
        <td>TIMESTAMP (nullable)</td>
      </tr>
      <tr>
        <td></td>
        <td>status</td>
        <td>TEXT (PENDING / COMPLETED / MISSED)</td>
      </tr>
      <tr>
        <td></td>
        <td>streak_at_completion</td>
        <td>INTEGER</td>
      </tr>
      <tr>
        <td></td>
        <td>multiplier_applied</td>
        <td>NUMERIC</td>
      </tr>
      <tr>
        <td></td>
        <td>tokens_earned</td>
        <td>INTEGER</td>
      </tr>
      <tr>
        <td></td>
        <td>xp_earned</td>
        <td>INTEGER</td>
      </tr>
      <tr>
        <td></td>
        <td>quick_mode</td>
        <td>BOOLEAN (nullable, no default; TRUE = Quick Routine, NULL = normal)</td>
      </tr>
    </table>

    <br>

    <table>
      <tr>
        <th colspan="3">routine_configurations</th>
      </tr>
      <tr>
        <td>PK</td>
        <td>id</td>
        <td>UUID</td>
      </tr>
      <tr>
        <td>FK</td>
        <td>user_id</td>
        <td>TEXT</td>
      </tr>
      <tr>
        <td></td>
        <td>activity_sequence</td>
        <td>JSONB</td>
      </tr>
      <tr>
        <td></td>
        <td>total_duration_minutes</td>
        <td>INTEGER</td>
      </tr>
      <tr>
        <td></td>
        <td>is_active</td>
        <td>BOOLEAN</td>
      </tr>
      <tr>
        <td></td>
        <td>created_at</td>
        <td>TIMESTAMPTZ</td>
      </tr>
    </table>

    <br>

    <table>
      <tr>
        <th colspan="3">reward_ledger</th>
      </tr>
      <tr>
        <td>PK</td>
        <td>user_id</td>
        <td>TEXT</td>
      </tr>
      <tr>
        <td></td>
        <td>token_balance</td>
        <td>INTEGER</td>
      </tr>
      <tr>
        <td></td>
        <td>total_xp</td>
        <td>INTEGER</td>
      </tr>
      <tr>
        <td></td>
        <td>current_streak</td>
        <td>INTEGER</td>
      </tr>
      <tr>
        <td></td>
        <td>longest_streak</td>
        <td>INTEGER</td>
      </tr>
      <tr>
        <td></td>
        <td>has_first_miss</td>
        <td>BOOLEAN</td>
      </tr>
      <tr>
        <td></td>
        <td>last_session_date</td>
        <td>DATE (nullable)</td>
      </tr>
      <tr>
        <td></td>
        <td>last_updated</td>
        <td>TIMESTAMP</td>
      </tr>
    </table>

    Notes:

    - `user_profiles` is read only in this transaction (its `target_bedtime` feeds the window math); it is owned by Sections 1.1 and 1.2.

    - `activity_library` is read only in this transaction: `hydrateActivitySequence` resolves the saved `activity_sequence` against the read-only seed table; the table is documented in Section 1.2.

    - `app_log` receives a `start_routine` entry when a session begins and a `complete_routine` entry when it finishes; the completion entry is the parent for the reward ledger's nested delta entries and for the `session_status` entry that records the PENDING to COMPLETED transition.

    - `routine_sessions.quick_mode` (FR-1.4) marks a session started with Quick Routine, so Quick usage can be measured. It is a nullable BOOLEAN with no default and no backfill: a Quick start writes TRUE, and a normal start does not send the column at all, so normal sessions (and every row from before Quick existed, and MISSED rows written by the audit) stay NULL, meaning no marker. It is added by MIGRATION 12 in supabase_migrations.sql, the only database migration in the refactor, which must be run before a build with Quick Routine is installed. Rewards, the streak, the audit and analytics do not read it, and it is not part of the app's RoutineSession model, because the audit writes whole session rows back and would otherwise start sending the column; leaving it out means those writes never touch the marker.

    - Local SharedPreferences: `routine_persistence_prefs` holds the resume cache (active session id, current step index, total step count, last activity timestamp, the four session-timing fields, and the quick mode flag that keeps a resumed Quick session Quick), and the notification preferences hold the wind-down toggle, the cached bedtime and routine duration, and the last fire day.

    ---

    Description of Relationships

    - **`user_profiles` to `routine_sessions` (One-to-Many / Zero-or-Many):**
      - A solid line connects `user_profiles.user_id` to `routine_sessions.user_id`.

      - Each session row belongs to the profile that ran it, and one profile accumulates many session rows over time.

    - **`routine_configurations` to `routine_sessions` (One-to-Many / Zero-or-Many):**
      - A solid line connects `routine_configurations.id` to `routine_sessions.routine_config_id`.

      - The link records which routine template was active during a given execution; the foreign key is nullable, so a session can exist without a resolvable configuration.

    - **`user_profiles` to `reward_ledger` (One-to-One):**
      - A solid line connects `user_profiles.user_id` to `reward_ledger.user_id`.

      - Every profile has exactly one ledger row holding its token balance, XP total, and streak state, updated by the reward calculation on completion.

FR-2.2 note: MainActivity's eight-hour morning cleanup has been deleted (team decision: no morning cleanup). The first open of the morning no longer clears a stale routine cache and no longer jumps to the analytics dashboard. A routine left unfinished overnight is cleared by Section 2.1's 60-minute away rule, or by its old-cache fallback, and the Routine tab explains why. The morning recap and the Companion flows described in Section 2.2 are unchanged.

### 2.2 Gamification - Rewards, Companion, and Sleep Shop

- User Interface Design

<!-- UI Mockups -->

  Mockup scope: Companion tab default (skeleton and loaded), customize and shop mode, purchase confirmation, insufficient tokens toast, morning recap (single and multi-night, plus the FR-3.1 sync-state variants — synced, no data, sync failed, Health Connect permission required, Health Connect not installed, Health Connect unsupported, each with its syncing-disabled button where a re-sync is the remedy), streak notice (three variants), evolution dialog, offline state.

- Front-end component(s)


  - CompanionFragment

    - The root Fragment for the Companion tab. Shows the token balance pill, the stage label, the XP progress card (total XP and a progress bar toward the next milestone), the Shleepy animation, and a Customize button, each protected by a pulsing skeleton while loading and swapped in on first data. The animation resolves the raw asset shleepy_{stage}_{outfit} from the stage level and the equipped outfit's item asset, so both an evolution and an outfit change swap the animation, with a smoke overlay played on change. A pending dialog queue shows one dialog at a time in priority order: morning recap, then streak notice, then evolution, and it survives navigation until dismissed. Customize mode is a toggle inside this fragment rather than a separate screen: the shop panel replaces the companion panel, the bottom navigation bar hides, the back button exits the mode, and one coordinated transition runs across the whole switch. Tapping a shop item equips it if owned, opens a purchase confirmation if affordable, and shows an insufficient-tokens toast otherwise. An offline state replaces the content with a retry view. Every resume reloads the data using the stored last-shown recap date.

    - Type: Fragment (Kotlin)

  - ShopItemAdapter

    - ListAdapter rendering one shop item card: the outfit preview image resolved from the item label, the equipped card background when the item is worn, and the token price shown only for unowned items. Taps are reported to the fragment as the card's click handler.

    - Type: RecyclerView ListAdapter (Kotlin)

  - MorningSleepPopupDialog

    - The morning recap dialog. Shows last night's sleep score on a gauge with a quality label (Good at 75 and above, Fair at 50 and above, otherwise Poor), the XP portion earned or lost for last night as a signed sentence, and, when the settlement bundled several nights, an extra total row with the combined figure and night count. View Details switches the bottom navigation to the Analytics tab and dismisses; Not Now dismisses only.

    - FR-3.1: the recap carries the sync outcome together with its remedy, rendered from the shared SyncStateUi so it matches the Progress dashboard exactly. When a data-unavailable outcome replaces the score (NoData, Permission Denied, Health Connect unavailable — or Failed with no record), the subtitle, gauge, and XP rows hide and the message block takes the inner card: the bold heading with muted body and troubleshooting link for NoData, one muted paragraph for the rest, and the remedy pill at the card's bottom — Sync, Retry with the refresh glyph, Open Health Connect Settings, Install Health Connect, or no button at all for an unsupported device. While a sync runs, the Sync and Retry pills become the disabled lavender "Syncing…" state. A Synced outcome adds the muted "Last synced: Today, h:mm a" line under the XP sentence, stamped only when a sync finishes so an in-flight sync keeps the previous stamp. The dialog collects the shared CompanionViewModel state, so it repaints through the Syncing transitions without being rebuilt; its Sync pill calls syncNow(). Before any sync has run and with no record, the recap does not show at all.

    - Type: DialogFragment (Kotlin)

  - StreakNoticeDialogFragment

    - The streak notice dialog with three variants: restored (late data found and the streak recovered), lost (the streak broke, with an encouragement to start a new one), and warning (a missed routine kept safe for one night). Shows the matching Shleepy mascot image and an OK button.

    - Type: DialogFragment (Kotlin)

  - EvolutionDialogFragment

    - The evolution celebration dialog, shown when the stage level increases. Announces the energy level move, describes the old and new states (drained, waking up, full of energy, in overdrive, completely zen), teases the next level unless the user is already at the top stage, and renders Shleepy in the new stage and equipped outfit. An Awesome button dismisses it.

    - Type: DialogFragment (Kotlin)

  - Purchase confirmation

    - Built by CompanionFragment before a purchase: asks whether to buy the item for its token price, with Purchase proceeding to purchaseAndEquip and Cancel dismissing.

    - Type: AlertDialog (Kotlin)

- Back-end component(s)

  - CompanionViewModel

    - An AndroidViewModel shared with the tab through activityViewModels(), holding a single CompanionUiState (loading, offline, display name, evolution state, token balance, last sleep score, equipped outfit, shop items with ownership and affordability, error). loadData runs on every resume: it verifies connectivity, applies the journey-start gate (nights before the account's onboarding completion are never synced or recapped), triggers the inline first-open-of-the-day sync of last night when the recap flag for that date is unset (Section 4.1), runs the reconciliation audit with ledger snapshots before and after and emits at most one streak notice per session (restored, lost, or warning; Section 4.2), then refreshes. refreshData reads the profile, latest sleep record, ledger, inventory, and catalog; derives each shop item's owned, equipped, and affordable flags (equipped comes from the profile's outfit, not the inventory); computes the evolution state and emits an evolution event when the level increased; updates the state (including the sync outcome carried for FR-3.1); and emits the morning recap once per session date when last night's record exists or the inline sync produced an outcome — the no-data recaps of the Letter B mockups need a sync to have run, not a record — and it has not been shown. syncNow() runs one manual re-sync for the open recap's remedy button: an in-flight guard makes a second tap a no-op rather than a second sync, and it updates the outcome and the last sleep score for the dialog. purchaseAndEquip re-checks the balance, updates the UI optimistically, then writes the ledger, inserts the inventory row, sets the equipped outfit, and refreshes; equipItem does the same without the purchase. settleMorningXp sums every unsettled sleep record's frozen XP, applies it to the ledger in one update, and marks the rows settled, leaving the first-miss flag untouched because only a completion may consume it. The ViewModel also observes connectivity to flip into the offline state immediately and auto-retry on reconnect, and onLogout clears all per-user state.

    - Type: AndroidViewModel (Kotlin), activity-scoped

    - FR-4.3: the morning recap fires on no-data nights. When no sleep record
      exists for yesterday's session date, the recap is emitted with a no-data
      message ("No sleep data found for last night.") rather than being
      suppressed entirely. If a record for that date arrives later, the recap
      fires again with the score (DC-13). At most two emissions per session
      date — once for no-data, once with the score — and the stamp records
      "what was last shown for this date," not merely that something was
      shown. A no-data message never re-fires on its own without a state
      change. The recap message includes the remedy ("Open your companion app
      to sync.") and states that sleep score and XP aren't available for this
      night — never fabricating a score or implying a permanent condition.

  - CompanionEvolutionUseCase

    - Pure stage computation from the XP total. Returns an EvolutionState with the stage name, level, XP within the stage, the next milestone, and the progress fraction, across five stages: Depleted (below 1500), Awakening (1500 to 4999), Charged (5000 to 14999), Overdrive (15000 to 49999), and Zen Master (50000 and above). There is no devolution: stage loss was removed from the app, and a missed night now affects only the streak through the miss penalty (Sections 2.1 and 4.2).

      <table>
        <tr>
          <th>Level</th>
          <th>Stage Name</th>
          <th>XP Range</th>
        </tr>
        <tr>
          <td>1</td>
          <td>Depleted</td>
          <td>0 to 1499</td>
        </tr>
        <tr>
          <td>2</td>
          <td>Awakening</td>
          <td>1500 to 4999</td>
        </tr>
        <tr>
          <td>3</td>
          <td>Charged</td>
          <td>5000 to 14999</td>
        </tr>
        <tr>
          <td>4</td>
          <td>Overdrive</td>
          <td>15000 to 49999</td>
        </tr>
        <tr>
          <td>5</td>
          <td>Zen Master</td>
          <td>50000 and above</td>
        </tr>
      </table>

    - Type: Use Case class (Kotlin)

  - RewardLedgerRepository

    - The single write path for reward_ledger. getRewardLedger reads the row; updateRewardLedger writes it and, when the write moved the streak or XP, appends the matching app_log entry (streak_change or xp_change) with before and after values, optionally nested under a parent log id, so every ledger change in the app (routine completion, morning settlement, miss penalty) records its deltas in one place. ensureAuditAnchor seeds the ledger's last session date at onboarding completion without ever rewinding an existing stamp, which keeps the audit range from collapsing (Section 4.2). There are no RPC calls; the token balance changes by writing the updated row.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - ShopRepository

    - Reads the seeded shop_items catalog. getAllShopItems loads the full catalog once per process and serves it from a companion cache; getShopItemsByCategory filters that list client-side. The table is world-readable and written only from the dashboard, so the client never writes it.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - InventoryRepository

    - Manages the user_inventory ownership table. getUserInventory reads the user's rows with a per-user cache; purchaseItem inserts the ownership row with a fresh id and clears the cache; setEquippedOutfit writes the worn item to user_profiles.outfit_equipped, which is where equipped state lives, since the inventory table has no equipped column. clearCache drops the cache when the user logs out.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - equip_default_outfit

    - A database trigger that runs after every user_profiles insert: it looks up the catalog row whose item asset is default, inserts that item into the new user's inventory, and sets outfit_equipped, so every account starts with the default outfit owned and worn without any client code.

    - Type: Database trigger (PostgreSQL)

  - SleepRecordRepository

    - Cross-reference Section 3.1. getLatestSleepRecord supplies last night's score to the morning recap, getUnsettledRecords with markXpSettled run the morning settlement that applies frozen XP, and insertRecord is where the inline sync writes the night's row.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - SleepSyncManager

    - Cross-reference Section 3.1. The sleep sync pipeline for one session date (Health Connect read, stage parsing, aggregation, scoring, idempotent upsert); syncSessionDate runs the inline first-open-of-the-day sync of last night, gated on the recap flag and the journey-start stamp, and its first write appends the sleep_insert log line.

    - Type: Utility class (Kotlin), Health Connect

  - ReconciliationAuditUseCase

    - Cross-reference Section 4.2. The gap auditor run synchronously when the tab loads; loadData brackets it with ledger snapshots before and after so at most one streak notice per session derives from any change the audit makes.

    - Type: Use Case class (Kotlin)

  - UserProfileRepository

    - Cross-reference Sections 1.1 and 1.2. getOrCreateProfile supplies the display name, the equipped outfit behind the equipped flag, and the onboarding stamp behind the journey-start gate; its first-time insert also seeds the reward_ledger row and fires the default-outfit trigger.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - AppLogRepository

    - Cross-reference Sections 1.1 and 1.2. log writes the streak_change and xp_change delta entries appended by every ledger write, nested under the parent id, and prettyDate formats the date line of the inline sync's sleep_insert entry.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - NetworkObserver

    - Cross-reference Section 1.5. Point-in-time connectivity checks; checkNow gates the tab's load before any request runs and re-checks on failure to choose between the offline state and a logged error.

    - Type: Utility class (Kotlin), ConnectivityManager

  - ConnectivityMonitor

    - Cross-reference Section 1.5. The process-wide connectivity StateFlow; the ViewModel's init collection flips the tab to Offline on a disconnect and auto-retries on reconnect.

    - Type: Utility object (Kotlin), NetworkObserver

- Object-Oriented Components

  - Class Diagram

    Summary: The Companion tab pairs one fragment with one ViewModel around a single observable state. CompanionViewModel loads on every resume: it gates on connectivity, syncs last night inline when the recap flag for that date is unset, brackets the reconciliation audit with ledger snapshots so at most one streak notice derives from any change it makes, and refreshData folds profile, sleep record, ledger, inventory, and catalog into CompanionUiState while computing the evolution stage and emitting an evolution event on a level increase. The fragment renders the tab behind pulsing skeletons, resolves the Shleepy animation from the stage level and the equipped outfit, owns a priority dialog queue that shows the morning recap, the streak notice, and the evolution dialog one at a time, and toggles the customize shop mode over the same screen, where a shop tap equips an owned item, opens the purchase confirmation, or toasts the insufficient balance. Purchases debit the ledger and record ownership through the repositories, the morning settlement applies frozen XP without consuming the first-miss flag, and every read and write resolves through the external Supabase PostgREST client.

    Boxes list the stereotype, the attributes a diagram should show, and the methods the flows below call; the data classes list their attributes. Relationships use standard UML notation: a filled diamond at the owner end for composition, a solid line with an open arrowhead for association, and a dashed line with an open arrowhead for dependency; every arrow is labelled with its relationship. Every fragment here is a destination of the main_graph that MainActivity hosts, the purchase confirmation is an inline AlertDialog the fragment builds rather than a class, CompanionNotice is an enum drawn as an attribute type, EvolutionState and ShopItemUiModel are payloads folded into CompanionUiState, and ShopItem, RewardLedger, SleepRecord, UserInventoryItem, and UserProfile are attribute types rather than drawn classes.

    Classes:

    - CompanionFragment

      Stereotype: `<<Fragment>>`

      Role: The Companion tab root. It shows the token pill, stage label, XP progress card, Shleepy animation, and Customize button behind pulsing skeletons until first data, resolves the raw animation asset shleepy_{stage}_{outfit} from the stage level and the equipped outfit's item asset with a smoke overlay on change, and keeps a priority dialog queue (morning recap, then streak notice, then evolution) that survives navigation until each dialog closes. Customize is a toggle inside this fragment: the shop panel replaces the companion panel, the bottom navigation hides, the back button exits, and one coordinated transition covers the switch; a shop tap equips an owned item, opens the purchase confirmation when affordable, and toasts the insufficient balance otherwise. The offline state swaps in a retry view, and every resume reloads with the stored last-shown recap date.

      Attributes:

      - `- viewModel: CompanionViewModel`
      - `- shopAdapter: ShopItemAdapter`
      - `- currentStageLevel: Int`
      - `- previousOutfitAsset: String?`
      - `- isCustomizeMode: Boolean`
      - `- dialogQueue: MutableList<PendingDialog>`
      - `- isDialogShowing: Boolean`

      Methods:

      - `+ onViewCreated()`
      - `+ onResume()`
      - `- observeUiState()`
      - `- updateUi(state: CompanionUiState)`
      - `- handleItemClick(model: ShopItemUiModel)`
      - `- showPurchaseConfirmation(item: ShopItem)`
      - `- showAllItems()`
      - `- setupRecyclerView()`
      - `- setupBackNavigation()`
      - `- setupRetryButton()`
      - `- applyIdleAnimation(playSmoke: Boolean)`
      - `- toggleCustomizeMode(enabled: Boolean)`
      - `- enqueueDialog(dialog: PendingDialog)`
      - `- processNextDialog()`
      - `- onDialogClosed()`

    - ShopItemAdapter

      Stereotype: `<<ListAdapter>>`

      Role: ListAdapter rendering one shop card: the outfit preview drawable resolved from the item label, the equipped card background when worn, and the token price shown only for unowned items. The click callback reports the tapped model to the fragment, which routes it to equip, purchase confirmation, or the insufficient-tokens toast.

      Attributes:

      - `- onItemClick: (ShopItemUiModel) -> Unit`

      Methods:

      - `+ onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder`
      - `+ onBindViewHolder(holder: ViewHolder, position: Int)`

    - MorningSleepPopupDialog

      Stereotype: `<<DialogFragment>>`

      Role: The morning recap. It shows last night's sleep score on the gauge with the quality label (Good at 75 and above, Fair at 50 and above, otherwise Poor), the signed XP portion sentence, and, when the settlement bundled several nights, an extra total row with the combined figure and the night count. View Details hands back to the fragment, which switches the bottom navigation to the Analytics tab; Not Now dismisses only, and the dismiss callback releases the fragment's dialog queue.

      Attributes:

      - `- onDismissListener: (() -> Unit)?`
      - `- onViewDetailsListener: (() -> Unit)?`

      Methods:

      - `+ setOnDismissCallback(listener: () -> Unit)`
      - `+ setOnViewDetailsCallback(listener: () -> Unit)`
      - `+ onViewCreated()`
      - `+ newInstance(score: Int, xpBonus: Int, xpTotal: Int, xpNights: Int)`

    - StreakNoticeDialogFragment

      Stereotype: `<<DialogFragment>>`

      Role: The streak notice with three variants selected from CompanionNotice: restored (late data found and the streak recovered), lost (the streak broke, with encouragement to start a new one), and warning (a missed routine kept safe for one night). Each variant sets its own title, description, and Shleepy mascot image; OK dismisses and the dismiss callback releases the queue.

      Attributes:

      - `- onDismissListener: (() -> Unit)?`

      Methods:

      - `+ onViewCreated()`
      - `- setupContent(type: CompanionNotice)`
      - `+ setOnDismissCallback(listener: () -> Unit)`
      - `+ newInstance(type: CompanionNotice)`

    - EvolutionDialogFragment

      Stereotype: `<<DialogFragment>>`

      Role: The evolution celebration shown when the stage level increased. It announces the move, describes the old and new states, teases the next level unless the user is already at the top stage, and renders Shleepy in the new stage and the equipped outfit, reading the outfit from the shared ViewModel state; Awesome dismisses and the dismiss callback releases the queue.

      Attributes:

      - `- companionViewModel: CompanionViewModel`
      - `- onDismissListener: (() -> Unit)?`

      Methods:

      - `+ onViewCreated()`
      - `- renderShleepy(level: Int)`
      - `+ setOnDismissCallback(listener: () -> Unit)`
      - `+ newInstance(oldLevel: Int, newLevel: Int)`

    - CompanionViewModel

      Stereotype: `<<ViewModel>>`

      Role: An AndroidViewModel shared with the tab through activityViewModels(). It holds a single CompanionUiState; loadData runs on every resume: it verifies connectivity, applies the journey-start gate (nights before the account's onboarding completion are never synced or recapped), triggers the inline first-open-of-the-day sync of last night when the recap flag for that date is unset, runs the reconciliation audit with ledger snapshots before and after so at most one streak notice per session derives from any change it makes, then refreshData reads the profile, latest sleep record, ledger, inventory, and catalog, derives each shop item's owned, equipped, and affordable flags (equipped comes from the profile's outfit, not the inventory), computes the evolution state and emits an evolution event when the level increased, updates the state, and emits the morning recap once per session date when last night's record exists and has not been shown. purchaseAndEquip re-checks the balance, updates the UI optimistically, then writes the ledger, inserts the inventory row, sets the equipped outfit, and refreshes; equipItem does the same without the purchase. settleMorningXp sums every unsettled sleep record's frozen XP, applies it to the ledger in one update, and marks the rows settled, leaving the first-miss flag untouched because only a completion may consume it. The init block collects connectivity to flip into the offline state immediately and auto-retry on reconnect, and onLogout clears all per-user state.

      - FR-4.3 & DC-13: the morning recap fires on no-data nights. When no sleep record exists for yesterday's session date, the recap is emitted with a no-data message ("No sleep data found for last night.") rather than being suppressed. If a record arrives later, it re-fires once with the score (DC-13, at most two emissions per date).

      Attributes:

      - `- networkObserver: NetworkObserver`
      - `- userProfileRepository: UserProfileRepository`
      - `- rewardRepository: RewardLedgerRepository`
      - `- sleepRecordRepository: SleepRecordRepository`
      - `- shopRepository: ShopRepository`
      - `- inventoryRepository: InventoryRepository`
      - `- evolutionUseCase: CompanionEvolutionUseCase`
      - `- auditUseCase: ReconciliationAuditUseCase`
      - `- sleepSyncManager: SleepSyncManager`
      - `+ uiState: StateFlow<CompanionUiState>`
      - `+ showMorningPopup: SharedFlow<Pair<Int, Int>>`
      - `+ showEvolutionPopup: SharedFlow<EvolutionEvent>`
      - `+ showNoticePopup: SharedFlow<CompanionNotice>`
      - `- lastUserId: String?`
      - `- previousStageLevel: Int?`
      - `- noticeHandledThisSession: Boolean`
      - `- morningPopupEmittedForDate: String?`

      Methods:

      - `+ loadData(userId: String, lastShownSleepDate: String?)`
      - `- readShownSleepDate(): String?`
      - `- refreshData(userId: String, lastShownSleepDate: String?, triggerMorningPopup: Boolean)`
      - `- determineNotice(old: RewardLedger, new: RewardLedger): CompanionNotice?`
      - `+ purchaseAndEquip(userId: String, item: ShopItem)`
      - `+ equipItem(userId: String, item: ShopItem)`
      - `+ settleMorningXp(userId: String): Settlement`
      - `- applyXp(userId: String, amount: Int)`
      - `+ retry(userId: String)`
      - `+ onLogout()`

    - CompanionUiState (nested in CompanionViewModel)

      Stereotype: `<<data class>>`

      Attributes:

      - `+ isLoading: Boolean`
      - `+ isOffline: Boolean`
      - `+ isAnimationLoaded: Boolean`
      - `+ displayName: String`
      - `+ evolutionState: CompanionEvolutionUseCase.EvolutionState?`
      - `+ tokenBalance: Int`
      - `+ lastSleepScore: Int?`
      - `+ equippedOutfit: ShopItem?`
      - `+ shopItems: List<ShopItemUiModel>`
      - `+ error: String?`

    - EvolutionEvent (nested in CompanionViewModel)

      Stereotype: `<<data class>>`

      Attributes:

      - `+ newStage: CompanionEvolutionUseCase.EvolutionState`
      - `+ oldLevel: Int`

    - Settlement (nested in CompanionViewModel)

      Stereotype: `<<data class>>`

      Attributes:

      - `+ total: Int`
      - `+ nights: Int`

    - CompanionEvolutionUseCase

      Stereotype: `<<Use Case>>`

      Role: Pure stage computation from the XP total. execute returns an EvolutionState carrying the stage name, level, XP within the stage, the next milestone, and the progress fraction, across five stages: Depleted (below 1500), Awakening (1500 to 4999), Charged (5000 to 14999), Overdrive (15000 to 49999), and Zen Master (50000 and above). There is no devolution: stage loss was removed from the app, and a missed night now affects only the streak through the miss penalty (Sections 2.1 and 4.2).

      Methods:

      - `+ execute(totalXp: Int): EvolutionState`

    - RewardLedgerRepository

      Stereotype: `<<Repository>>`

      Role: Owns reward_ledger as its single write path. getRewardLedger reads the row; updateRewardLedger writes it and, when the write moved the streak or XP, appends the matching app_log entry (streak_change or xp_change) with before and after values, optionally nested under a parent log id, so every ledger change in the app records its deltas in one place. ensureAuditAnchor seeds the ledger's last session date at onboarding completion without ever rewinding an existing stamp (Section 4.2). There are no RPC calls; the token balance changes by writing the updated row.

      Methods:

      - `+ getRewardLedger(userId: String): RewardLedger?`
      - `+ updateRewardLedger(rewardLedger: RewardLedger, logParentId: String?)`
      - `+ ensureAuditAnchor(userId: String, anchorDate: String)`

    - ShopRepository

      Stereotype: `<<Repository>>`

      Role: Reads the seeded shop_items catalog. getAllShopItems loads the full catalog once per process and serves it from a companion cache; getShopItemsByCategory filters that list client-side. The table is world-readable and written only from the dashboard, so the client never writes it.

      Methods:

      - `+ getAllShopItems(): List<ShopItem>`
      - `+ getShopItemsByCategory(category: String): List<ShopItem>`

    - InventoryRepository

      Stereotype: `<<Repository>>`

      Role: Manages the user_inventory ownership table. getUserInventory reads the user's rows with a per-user cache; purchaseItem inserts the ownership row with a fresh id and clears the cache; setEquippedOutfit writes the worn item to user_profiles.outfit_equipped, which is where equipped state lives, since the inventory table has no equipped column. clearCache drops the cache when the user logs out.

      Methods:

      - `+ getUserInventory(userId: String): List<UserInventoryItem>`
      - `+ purchaseItem(userId: String, itemId: String)`
      - `+ setEquippedOutfit(userId: String, itemId: String)`
      - `+ clearCache() (companion)`

    - Supabase PostgREST client

      Stereotype: `<<external>>`

      Role: Supabase PostgREST API reached through SupabaseClient.from(table) by the repositories. External to the app's class model; drawn as a boundary box.

      Methods used here:

      - `from("reward_ledger")`, `from("shop_items")`, `from("user_inventory")`, `from("user_profiles")`, `from("sleep_records")`, `from("app_log")`, `select()`, `insert()`, `upsert()`, `update()`

    - equip_default_outfit

      Stereotype: `<<external>>`

      Role: A database trigger that runs after every user_profiles insert: it looks up the catalog row whose item asset is default, inserts that item into the new user's inventory, and sets outfit_equipped, so every account starts with the default outfit owned and worn without any client code.

      Methods used here:

      - Server-side only; fires after the profile insert with no client call site.

    - AppLogRepository (cross-reference Sections 1.1 and 1.2)

      Stereotype: `<<Repository>>`

      Role: Appends rows to the app_log admin feed. For this transaction, log writes the streak_change and xp_change delta entries with before and after values, nested under the parent id passed by the ledger write, and prettyDate formats the date line of the sleep_insert entry the inline sync appends on a first write. The remaining methods belong to Sections 1.1 and 1.2.

      Methods:

      - `+ log(userId: String, runType: String, eventDetail: String, details: JsonObject?, parentId: String?): String?`
      - `+ prettyDate(iso: String): String`

    - SleepRecordRepository (cross-reference Section 3.1)

      Stereotype: `<<Repository>>`

      Role: Owns sleep_records. For this transaction, getLatestSleepRecord supplies last night's score to the morning recap, getUnsettledRecords with markXpSettled run the morning settlement that applies frozen XP, and insertRecord is where the inline sync writes the night's row. The remaining methods belong to Section 3.1.

      Methods:

      - `+ getLatestSleepRecord(userId: String): SleepRecord?`
      - `+ getUnsettledRecords(userId: String): List<SleepRecord>`
      - `+ markXpSettled(userId: String, sessionDate: String)`
      - `+ insertRecord(record: SleepRecord)`

    - SleepSyncManager (cross-reference Section 3.1)

      Stereotype: `<<Utility>>`

      Role: The sleep sync pipeline for one session date: Health Connect read, stage parsing, aggregation, scoring, and an idempotent upsert, logging its first-write line through AppLogRepository. For this transaction, syncSessionDate runs the inline first-open-of-the-day sync of last night, gated on the recap flag and the journey-start stamp. The remaining methods belong to Section 3.1.

      Methods:

      - `+ syncSessionDate(userId: String, sessionDate: LocalDate, hrBaseline: Double?, logParentId: String?): SyncResult`

    - ReconciliationAuditUseCase (cross-reference Section 4.2)

      Stereotype: `<<Use Case>>`

      Role: The gap auditor that re-derives the ledger over its anchor range. For this transaction, execute runs synchronously when the tab loads, bracketed by the ledger snapshots that decide the streak notice, with one app_log check entry under the synchronous trigger. The remaining methods belong to Section 4.2.

      Methods:

      - `+ execute(userId: String)`

    - UserProfileRepository (cross-reference Sections 1.1 and 1.2)

      Stereotype: `<<Repository>>`

      Role: Owns user_profiles. For this transaction, getOrCreateProfile supplies the display name, the equipped outfit behind the equipped flag, and the onboarding stamp behind the journey-start gate; its first-time insert also seeds the reward_ledger row and fires the default-outfit trigger. The remaining methods belong to Sections 1.1, 1.2, and 1.4.

      Methods:

      - `+ getOrCreateProfile(userId: String): UserProfile`

    - NetworkObserver (cross-reference Section 1.5)

      Stereotype: `<<Utility>>`

      Role: Point-in-time connectivity checks over ConnectivityManager. For this transaction, checkNow gates the tab load before any request runs and re-checks on failure to choose between the offline state and a logged error. The remaining methods belong to Section 1.5.

      Methods:

      - `+ checkNow(): Boolean`

    - ConnectivityMonitor (cross-reference Section 1.5)

      Stereotype: `<<object>>`

      Role: The process-wide connectivity StateFlow. For this transaction, the ViewModel's init block collects isOnline, so a disconnect flips the tab to Offline immediately and a reconnect while the placeholder shows retries.

      Attributes:

      - `+ isOnline: StateFlow<Boolean>`

    Not included: UserSession supplies the signed-in user id and AuthErrorMapper maps load failures to toast text (Section 1.1); the sign-out cascade that invokes onLogout and clearCache runs from Settings (Section 1.4); and MorningSyncWorker, the scheduled 9:00 sync that backs up this inline trigger, belongs to Section 3.1.

    Relationships:

    - `CompanionFragment → CompanionViewModel`: dependency (dashed open arrow), observes and drives. The fragment obtains it through activityViewModels, collects uiState and the three event flows, reloads with loadData on every resume, and drives retry, purchaseAndEquip, equipItem, and settleMorningXp.
    - `CompanionFragment → ShopItemAdapter`: composition (filled diamond at CompanionFragment), owns. setupRecyclerView creates it, and its click callback routes each tap through handleItemClick.
    - `ShopItemAdapter → CompanionViewModel`: dependency (dashed open arrow), type reference. Its item type ShopItemUiModel(item, isOwned, isEquipped, canAfford) is declared inside CompanionViewModel and handed in by the fragment.
    - `CompanionFragment → MorningSleepPopupDialog`: composition (filled diamond at CompanionFragment), shows. The queue builds it through newInstance with the score, portion, total, and night count, wires the dismiss and view-details callbacks, and View Details switches the bottom navigation to the Analytics tab.
    - `CompanionFragment → StreakNoticeDialogFragment`: composition (filled diamond at CompanionFragment), shows. The queue builds it through newInstance with the notice type and wires the dismiss callback.
    - `CompanionFragment → EvolutionDialogFragment`: composition (filled diamond at CompanionFragment), shows. The queue builds it through newInstance with the old and new levels and wires the dismiss callback.
    - `EvolutionDialogFragment → CompanionViewModel`: dependency (dashed open arrow), reads. renderShleepy reads the equipped outfit from uiState to resolve the animation asset.
    - `StreakNoticeDialogFragment → CompanionViewModel`: dependency (dashed open arrow), type reference. newInstance takes CompanionNotice, which is declared inside CompanionViewModel.
    - `CompanionViewModel → CompanionUiState`: association (solid open arrow), holds. The backing _uiState exposes uiState, which the fragment renders.
    - `CompanionViewModel → EvolutionEvent`: association (solid open arrow), emits. showEvolutionPopup is a SharedFlow carrying the new stage and old level when the level increased.
    - `CompanionViewModel → Settlement`: association (solid open arrow), produces. settleMorningXp returns the applied total and night count, which travel into the recap dialog.
    - `CompanionViewModel → CompanionEvolutionUseCase`: dependency (dashed open arrow), invokes. execute derives the stage folded into the state, and a level increase emits the evolution event.
    - `CompanionViewModel → RewardLedgerRepository`: dependency (dashed open arrow), invokes. loadData snapshots the ledger before and after the audit, refreshData reads the balance, and purchaseAndEquip with applyXp write it.
    - `CompanionViewModel → ShopRepository`: dependency (dashed open arrow), invokes. getAllShopItems supplies the catalog behind the shop items.
    - `CompanionViewModel → InventoryRepository`: dependency (dashed open arrow), invokes. getUserInventory derives ownership, purchaseAndEquip inserts the ownership row, and equipItem with purchaseAndEquip set the worn outfit.
    - `CompanionViewModel → UserProfileRepository`: dependency (dashed open arrow), invokes. getOrCreateProfile supplies the display name, the equipped outfit, and the journey-start stamp.
    - `CompanionViewModel → SleepRecordRepository`: dependency (dashed open arrow), invokes. getLatestSleepRecord supplies the recap score; getUnsettledRecords with markXpSettled run the settlement.
    - `CompanionViewModel → SleepSyncManager`: dependency (dashed open arrow), invokes. syncSessionDate runs the inline first-open sync, gated on the recap flag and the journey-start stamp.
    - `CompanionViewModel → ReconciliationAuditUseCase`: dependency (dashed open arrow), invokes. execute runs between the ledger snapshots whose difference decides the streak notice.
    - `CompanionViewModel → NetworkObserver`: dependency (dashed open arrow), invokes. checkNow gates loadData before any request and re-checks on failure to choose between the offline state and a logged error.
    - `CompanionViewModel → ConnectivityMonitor`: dependency (dashed open arrow), observes. The init block collects isOnline, so a disconnect flips the tab to Offline immediately and a reconnect while the placeholder shows retries.
    - `RewardLedgerRepository → AppLogRepository`: dependency (dashed open arrow), invokes. Every streak or XP movement appends its delta entry through log, nested under the parent id.
    - `SleepSyncManager → SleepRecordRepository`: dependency (dashed open arrow), invokes. insertRecord writes the night's row idempotently.
    - `SleepSyncManager → AppLogRepository`: dependency (dashed open arrow), invokes. The first write for the night appends the sleep_insert entry through log, formatted by prettyDate.
    - `UserProfileRepository → equip_default_outfit`: dependency (dashed open arrow), fires on. The first-time profile insert triggers the server-side seeding of the default outfit.
    - `RewardLedgerRepository → Supabase PostgREST client`: dependency (dashed open arrow), invokes. Reads and updates reward_ledger.
    - `ShopRepository → Supabase PostgREST client`: dependency (dashed open arrow), invokes. Reads shop_items.
    - `InventoryRepository → Supabase PostgREST client`: dependency (dashed open arrow), invokes. Reads and inserts user_inventory and updates user_profiles.
    - `UserProfileRepository → Supabase PostgREST client`: dependency (dashed open arrow), invokes. Reads and inserts user_profiles and seeds reward_ledger.
    - `SleepRecordRepository → Supabase PostgREST client`: dependency (dashed open arrow), invokes. Selects, upserts, and updates sleep_records.
    - `AppLogRepository → Supabase PostgREST client`: dependency (dashed open arrow), invokes. Appends app_log entries.

  - Sequence Diagram

    Summary: Seven flows cover this transaction: open the Companion tab, the morning recap, the streak notice, the evolution dialog, customize mode, equipping an owned item, and purchasing an item. Participants are listed in left-to-right order, and each flow draws only the subset its steps use. Solid arrows are calls, dashed arrows are returns; bracketed text marks a branch condition.

    Participants (left to right): User, CompanionFragment, ShopItemAdapter, MorningSleepPopupDialog, StreakNoticeDialogFragment, EvolutionDialogFragment, CompanionViewModel, CompanionEvolutionUseCase, SleepSyncManager, ReconciliationAuditUseCase, NetworkObserver, ConnectivityMonitor, UserProfileRepository, SleepRecordRepository, RewardLedgerRepository, InventoryRepository, ShopRepository, AppLogRepository, Supabase PostgREST client.

    Flow 1: Open the Companion tab

    1. User → CompanionFragment: tap the Companion tab in the bottom navigation.
    2. CompanionFragment → ShopItemAdapter: setupRecyclerView() creates the adapter for the shop panel.
    3. CompanionFragment → CompanionFragment: onViewCreated() wires the click listeners and back navigation while the pulsing skeletons start.
    4. CompanionFragment → CompanionViewModel: observeUiState() subscribes to uiState and the three event flows.
    5. CompanionFragment → CompanionViewModel: onResume() runs loadData(userId, lastShownSleepDate) on every resume with the stored last-shown recap date.
    6. CompanionViewModel → NetworkObserver: checkNow() gates the load before any request runs.
    Branch, offline at entry: checkNow() reports no connection and state becomes Offline, which the fragment replaces with the retry view; its button calls retry(userId), which runs loadData again (steps 6 to 21).
    7. CompanionViewModel → UserProfileRepository: getOrCreateProfile(userId) supplies the onboarding stamp behind the journey-start gate.
    8. CompanionViewModel → SleepSyncManager: syncSessionDate(userId, sessionDate) runs the inline first-open sync of last night, where the session date is the previous calendar day, when the recap flag for that date is unset (Section 4.1).
    Branch, night predating the journey: the journey-start gate skips the inline sync and its recap for a night earlier than the onboarding stamp.
    9. CompanionViewModel → RewardLedgerRepository: getRewardLedger(userId) takes the ledger snapshot before the audit.
    10. CompanionViewModel → ReconciliationAuditUseCase: execute(userId) re-derives the ledger over its anchor range under one check log entry (Section 4.2).
    11. CompanionViewModel → RewardLedgerRepository: getRewardLedger(userId) takes the snapshot after the audit.
    12. CompanionViewModel → CompanionFragment: showNoticePopup emits restored, lost, or warning when the audit moved the streak, dropped it to zero, or set the first-miss flag; at most one notice passes per session (Flow 3).
    13. CompanionViewModel → UserProfileRepository: getOrCreateProfile(userId) reads the profile again for the display name and the equipped outfit.
    14. CompanionViewModel → SleepRecordRepository: getLatestSleepRecord(userId) supplies last night's record for the score and frozen XP.
    15. CompanionViewModel → RewardLedgerRepository: getRewardLedger(userId) supplies the token balance and total XP.
    16. CompanionViewModel → InventoryRepository: getUserInventory(userId) supplies the ownership rows.
    17. CompanionViewModel → ShopRepository: getAllShopItems() supplies the catalog once per process; each item derives its owned, equipped, and affordable flags.
    18. CompanionViewModel → CompanionEvolutionUseCase: execute(totalXp) derives the stage across the five energy levels.
    Branch, level increased: showEvolutionPopup emits EvolutionEvent(newStage, oldLevel) when the stage rises above the previous one; the first load never emits (Flow 4).
    19. CompanionViewModel → CompanionFragment: uiState emits the loaded state; the fragment swaps the skeletons for the token pill, stage label, XP progress card, Shleepy animation, and Customize button.
    20. CompanionFragment → CompanionFragment: applyIdleAnimation() resolves shleepy_{stage}_{outfit} from the stage level and the equipped outfit's item asset, playing the smoke overlay when the outfit changed.
    21. CompanionViewModel → CompanionFragment: showMorningPopup emits the score and frozen XP when last night's record exists and has not been shown for the session date, once per session (Flow 2).
    Branch, load failure: a thrown read re-checks connectivity; offline becomes the Offline state and online surfaces the error, which the fragment toasts.
    Branch, connection drop: ConnectivityMonitor pushes false and state becomes Offline immediately; a push of true while the placeholder shows runs retry (steps 6 to 21).

    Flow 2: Morning recap

    1. CompanionFragment → CompanionFragment: the showMorningPopup collector stamps the last-shown recap date so the event cannot fire again for the session.
    2. CompanionFragment → CompanionViewModel: settleMorningXp(userId) applies the morning XP before the dialog opens.
    3. CompanionViewModel → SleepRecordRepository: getUnsettledRecords(userId) reads every record whose frozen XP has not been applied.
    Branch, nothing unsettled: the list is empty and Settlement(0, 0) carries no XP into the dialog (step 13).
    Branch, zero portion: a zero sum skips the ledger write and only the settled flags run (step 10).
    4. CompanionViewModel → RewardLedgerRepository: getRewardLedger(userId) reads the ledger the settlement applies to.
    5. CompanionViewModel → RewardLedgerRepository: updateRewardLedger applies the summed XP portion to the total under no parent id, leaving the first-miss flag untouched.
    6. RewardLedgerRepository → Supabase PostgREST client: update() writes the reward_ledger row.
    7. RewardLedgerRepository → AppLogRepository: log() appends the xp_change delta with before and after values.
    8. AppLogRepository → Supabase PostgREST client: insert() appends the app_log row.
    9. CompanionViewModel → CompanionFragment: the refresh after applyXp re-emits uiState with the adjusted XP.
    10. CompanionViewModel → SleepRecordRepository: markXpSettled(userId, sessionDate) marks each settled record so the XP cannot be applied twice.
    11. SleepRecordRepository → Supabase PostgREST client: update() writes the settled flags.
    12. CompanionViewModel → CompanionFragment: settleMorningXp returns Settlement(total, nights) for the dialog's combined figure.
    13. CompanionFragment → MorningSleepPopupDialog: the queue shows newInstance(score, xpBonus, xpTotal, xpNights) first: the score gauge with its quality label, the signed XP portion, and the combined total row when several nights were settled.
    14. User → MorningSleepPopupDialog: tap View Details.
    15. MorningSleepPopupDialog → CompanionFragment: the View Details callback switches the bottom navigation to the Analytics tab (Section 4.1); the dialog dismisses.
    Branch, Not Now: the Not Now button dismisses without switching tabs.
    16. MorningSleepPopupDialog → CompanionFragment: the dismiss callback runs onDialogClosed, which releases the queue.
    17. CompanionFragment → CompanionFragment: processNextDialog() shows the next queued dialog after a short delay (Flow 3).

    Flow 3: Streak notice

    1. CompanionViewModel → CompanionFragment: showNoticePopup emits restored, lost, or warning (Flow 1 step 12).
    2. CompanionFragment → StreakNoticeDialogFragment: the queue enqueues the notice behind the recap and shows newInstance(type) with the variant's title, description, and mascot image.
    3. User → StreakNoticeDialogFragment: tap OK.
    4. StreakNoticeDialogFragment → CompanionFragment: the dismiss callback runs onDialogClosed, releasing the queue.
    5. CompanionFragment → CompanionFragment: processNextDialog() shows the next queued dialog after a short delay (Flow 4).

    Flow 4: Evolution dialog

    1. CompanionViewModel → CompanionFragment: showEvolutionPopup emits EvolutionEvent(newStage, oldLevel) when the stage rises above the previous one (Flow 1 step 18).
    2. CompanionFragment → EvolutionDialogFragment: the queue shows newInstance(oldLevel, newLevel) with the energy-level move, the old and new states, and Shleepy in the new stage and equipped outfit.
    3. User → EvolutionDialogFragment: tap Awesome.
    4. EvolutionDialogFragment → CompanionFragment: the dismiss callback runs onDialogClosed, releasing the queue.
    5. CompanionFragment → CompanionFragment: processNextDialog() runs again and shows anything else still queued.

    Flow 5: Customize mode

    1. User → CompanionFragment: tap Customize.
    2. CompanionFragment → CompanionFragment: toggleCustomizeMode(true) swaps the companion panel for the shop panel, hides the bottom navigation, and shows the back button under one coordinated transition.
    3. CompanionFragment → ShopItemAdapter: showAllItems() submits the shop items; the empty list shows the coming-soon note and a card tap routes to Flows 6 and 7.
    Branch, state refresh while open: every uiState emission re-submits the list so the owned, equipped, and affordable flags stay current.
    4. User → CompanionFragment: tap the back button or press back.
    5. CompanionFragment → CompanionFragment: toggleCustomizeMode(false) restores the companion panel and the bottom navigation.

    Flow 6: Equip an owned item

    1. User → ShopItemAdapter: tap an owned shop card; the click callback reports the model to the fragment.
    2. CompanionFragment → CompanionFragment: handleItemClick routes an owned item straight to equip.
    3. CompanionFragment → CompanionViewModel: equipItem(userId, item) runs.
    4. CompanionViewModel → CompanionFragment: the state updates optimistically and applyIdleAnimation swaps the animation to the new outfit with the smoke overlay.
    5. CompanionViewModel → InventoryRepository: setEquippedOutfit(userId, itemId) writes the worn item to the profile.
    6. InventoryRepository → Supabase PostgREST client: update() writes user_profiles.outfit_equipped.
    7. CompanionViewModel → CompanionFragment: the refresh re-emits uiState with the persisted outfit.
    Branch, write failure: an exception surfaces the error text through AuthErrorMapper and refreshes the state.

    Flow 7: Purchase an item

    1. User → ShopItemAdapter: tap an unowned shop card; the click callback reports the model to the fragment.
    2. CompanionFragment → CompanionFragment: handleItemClick routes an affordable item to showPurchaseConfirmation, which builds the dialog with the item's label and token price.
    Branch, not affordable: the item is unaffordable and the fragment toasts Insufficient Dream Tokens.
    3. User → CompanionFragment: tap Purchase; the confirmation dialog dismisses.
    Branch, Cancel: the Cancel button dismisses the dialog and nothing is purchased.
    4. CompanionFragment → CompanionViewModel: purchaseAndEquip(userId, item) runs the purchase.
    5. CompanionViewModel → RewardLedgerRepository: getRewardLedger(userId) reads the balance for the purchase re-check.
    Branch, balance dropped: the re-check fails and the purchase is skipped silently.
    6. CompanionViewModel → CompanionFragment: the balance still covers the price and the state updates optimistically: the item becomes owned and equipped, the others unequip, the token balance drops, and the animation swaps with the smoke overlay.
    7. CompanionViewModel → RewardLedgerRepository: updateRewardLedger writes the reduced token balance under no parent id.
    8. RewardLedgerRepository → Supabase PostgREST client: update() writes the reward_ledger row.
    9. CompanionViewModel → InventoryRepository: purchaseItem(userId, itemId) inserts the ownership row.
    10. InventoryRepository → Supabase PostgREST client: insert() appends the user_inventory row.
    11. CompanionViewModel → InventoryRepository: setEquippedOutfit(userId, itemId) writes the worn item to the profile.
    12. InventoryRepository → Supabase PostgREST client: update() writes user_profiles.outfit_equipped.
    13. CompanionViewModel → CompanionFragment: the refresh re-emits uiState with the persisted flags and balance.
    Branch, write failure: an exception surfaces the error text through AuthErrorMapper and refreshes the state.

- Data Design

  - ERD or Schema

    Diagram Title: ERD - Module 2.2: Gamification - Rewards, Companion, and Sleep Shop

    <table>
      <tr>
        <th colspan="3">reward_ledger</th>
      </tr>
      <tr>
        <td>PK, FK</td>
        <td>user_id</td>
        <td>TEXT</td>
      </tr>
      <tr>
        <td></td>
        <td>token_balance</td>
        <td>INTEGER</td>
      </tr>
      <tr>
        <td></td>
        <td>total_xp</td>
        <td>INTEGER</td>
      </tr>
      <tr>
        <td></td>
        <td>current_streak</td>
        <td>INTEGER</td>
      </tr>
      <tr>
        <td></td>
        <td>longest_streak</td>
        <td>INTEGER</td>
      </tr>
      <tr>
        <td></td>
        <td>has_first_miss</td>
        <td>BOOLEAN</td>
      </tr>
      <tr>
        <td></td>
        <td>last_session_date</td>
        <td>DATE (nullable)</td>
      </tr>
      <tr>
        <td></td>
        <td>last_updated</td>
        <td>TIMESTAMP</td>
      </tr>
    </table>

    <br>

    <table>
      <tr>
        <th colspan="3">shop_items</th>
      </tr>
      <tr>
        <td>PK</td>
        <td>item_id</td>
        <td>UUID</td>
      </tr>
      <tr>
        <td></td>
        <td>label</td>
        <td>TEXT</td>
      </tr>
      <tr>
        <td></td>
        <td>description</td>
        <td>TEXT</td>
      </tr>
      <tr>
        <td></td>
        <td>category</td>
        <td>TEXT (default 'outfit'; catalog is a single OUTFIT category)</td>
      </tr>
      <tr>
        <td></td>
        <td>token_cost</td>
        <td>INTEGER</td>
      </tr>
      <tr>
        <td></td>
        <td>preview_asset</td>
        <td>TEXT</td>
      </tr>
      <tr>
        <td>UQ</td>
        <td>item_asset</td>
        <td>TEXT</td>
      </tr>
      <tr>
        <td></td>
        <td>sort_order</td>
        <td>INTEGER</td>
      </tr>
    </table>

    <br>

    <table>
      <tr>
        <th colspan="3">user_inventory</th>
      </tr>
      <tr>
        <td>PK</td>
        <td>id</td>
        <td>UUID</td>
      </tr>
      <tr>
        <td>FK</td>
        <td>user_id</td>
        <td>TEXT</td>
      </tr>
      <tr>
        <td>FK</td>
        <td>item_id</td>
        <td>UUID</td>
      </tr>
      <tr>
        <td></td>
        <td>purchased_at</td>
        <td>TIMESTAMPTZ</td>
      </tr>
      <tr>
        <td>UQ</td>
        <td>user_id + item_id</td>
        <td>composite unique constraint</td>
      </tr>
    </table>

    Notes:

    - `user_profiles` is read and written here for two columns only: `outfit_equipped` (the worn item, changed by purchase, equip, and the signup trigger) and `onboarding_completed_at` (the journey-start gate); the full table is owned by Section 1.1.

    - `sleep_records` is read for the recap (score and frozen XP); the inline first-open sync upserts the night's row through the Section 3.1 pipeline, settlement flags `xp_settled`, and the table itself belongs to Section 3.1.

    - `app_log` receives the settlement's `xp_change` delta under no parent id; the purchase's token deduction writes no entry.

    - Local SharedPreferences: `noctra_prefs` holds the morning recap's last-shown session date, read on load and stamped when the recap shows.

    - Row level security: `shop_items` is world-readable with dashboard-only writes, and `user_inventory` rows are visible, insertable, and deletable only by their owner.

    - The `equip_default_outfit` trigger (AFTER INSERT on `user_profiles`) grants the default outfit and equips it at signup, so a new profile never has a null outfit or an empty inventory.

    ---

    Description of Relationships

    - **`user_profiles` to `user_inventory` (One-to-Many / Zero-or-Many):**
      - A solid line connects `user_profiles.user_id` to `user_inventory.user_id`.

      - One profile accumulates ownership rows over time, and the composite unique constraint prevents buying the same item twice.

    - **`shop_items` to `user_inventory` (One-to-Many / Zero-or-Many):**
      - A solid line connects `shop_items.item_id` to `user_inventory.item_id`.

      - A catalog row can be owned by zero or more users, and deleting a catalog row cascades to its ownership rows.

    - **`shop_items` to `user_profiles` (Zero-or-One / Many):**
      - A solid line connects `shop_items.item_id` to `user_profiles.outfit_equipped`.

      - Each profile wears at most one catalog item at a time; the column is nullable, meaning the app default with no explicit choice recorded.

    - **`user_profiles` to `reward_ledger` (One-to-One):**
      - A solid line connects `user_profiles.user_id` to `reward_ledger.user_id`.

      - Every profile has exactly one ledger row; purchases deduct the token balance and morning settlement raises total XP through it (the table is detailed in Section 2.1).

### 2.3 Peer Leaderboard

- User Interface Design

<!-- UI Mockups -->

  Mockup scope: Friends list (banner badge, empty, remove dialog), Add friend sheet (default and error), Friend requests (Received, Sent, empty), Leaderboard (empty, populated, your rank).

- Front-end component(s)

  - SocialFragment

    - The friends list screen, opened from the profile screen. Shows a header banner carrying the pending request count (capped at 9+) that navigates to FriendRequestsFragment when tapped, an Add by email button that opens AddFriendBottomSheet, and the friends list. Each friend row has a remove action that asks for confirmation in a dialog before removing. The screen pulses a skeleton while loading, supports pull-to-refresh, and shows a toast for each accepted action result. On resume it reloads all social data.

    - Type: Fragment (Kotlin)

  - LeaderboardFragment

    - The leaderboard screen, opened from the trophy entry on the profile screen. Shows the ranked friends list under a Compete with Friends header banner, an empty state before the first refresh completes, and pull-to-refresh capped at 10 seconds. The list is padded to ten cards with placeholder rows, and the list scrolls to the top once on first load.

    - Type: Fragment (Kotlin)

  - LeaderboardAdapter

    - Plain RecyclerView adapter over the leaderboard rows: a synthetic header row, ranked entry cards, and synthetic placeholder rows. Each entry shows rank position, display name, and streak count, with medal styling for the top three; the user's own entry gets a distinct outline and a "your rank" line.

    - Type: RecyclerView adapter (Kotlin)

  - FriendAdapter

    - Plain RecyclerView adapter over the friends list: a synthetic header row holding the request banner and pending badge, friend rows with a remove action, and an empty placeholder row when there are no friends.

    - Type: RecyclerView adapter (Kotlin)

  - FriendRequestsFragment

    - The friend requests screen with Received and Sent tabs over two lists. Incoming rows offer Accept and Decline; sent rows offer Cancel, which deletes the request outright. Each tab shows an empty state, supports pull-to-refresh, and surfaces every action result as a toast.

    - Type: Fragment (Kotlin)

  - FriendRequestAdapter

    - ListAdapter rendering one request row: the avatar, display name, and email, with Accept offered only when the adapter is bound to incoming rows and Decline or Cancel otherwise.

    - Type: RecyclerView ListAdapter (Kotlin)

  - AddFriendBottomSheet

    - A BottomSheetDialogFragment with one email field and a send button. The field is validated locally (empty and format) before submission, the button disables while the request is in flight, and repository errors (no account, self request, existing request) render inline under the field. Success shows a toast and dismisses the sheet.

    - Type: BottomSheetDialogFragment (Kotlin)

  - ShleepyAvatarView

    - A FrameLayout that applies the shared static Shleepy avatar asset with a circular outline clip; it decorates friend and request rows.

    - Type: Custom View (Kotlin)

- Back-end component(s)

  - SocialViewModel

    - A plain ViewModel shared with all three social screens through activityViewModels(). Holds the leaderboard state (entries, the user's rank, friend total, has-friends flag), incoming and outgoing request lists, a pending request count, an action-result channel, and loading flags. refreshAll runs the three loads concurrently: loadLeaderboard fetches the accepted friends and the own profile and hands both to LeaderboardRankingUseCase; loadMyProgress reads the streak from the ledger, last night's sleep score, and this week's routine completion rate; loadPendingRequests fetches both directions. The progress state is computed on each refresh but is not rendered by any current screen. init subscribes to Supabase Realtime friendship changes and refreshes everything when any arrive, with manual refresh as the path when the subscription fails. Actions cover sendFriendRequest (returning the result so the sheet can render errors inline), acceptRequest, declineRequest, cancelRequest (which deletes the outgoing row), removeFriend, and sendEncouragement (one per sender, receiver, and date, though no screen currently calls it), each followed by a refresh and an emitted result message.

    - Type: ViewModel (Kotlin), activity-scoped

  - LeaderboardRankingUseCase

    - Pure ranking over the friend set. Builds entries from the accepted friends, adds the user's own profile when they have no friends yet so they still appear, sorts by streak descending and then most recent completion, assigns ranks, and returns the display slice: the natural position when the user is in the top ten, otherwise the top nine friends with the user pinned last, along with the user's true rank and the friend total.

    - Type: Use Case class (Kotlin)

  - FriendshipRepository

    - Manages friendships and encouragement_reactions. sendFriendRequest looks the receiver up by email in user_profiles and rejects self, unknown, and existing requests (either direction, PENDING or ACCEPTED) before inserting a PENDING row; accept and decline update the status; cancel and remove delete the row. getAcceptedFriends returns accepted rows in either direction joined with profiles, streaks read from reward_ledger (with a recount fallback against completed sessions), and each friend's latest completed session for the last-completion timestamp; getOwnProfile is the same for the user without the timestamp. getPendingIncomingRequests and getPendingOutgoingRequests order by creation time descending and carry display names. sendReaction inserts with the one-per-day rule backed by a unique constraint. The Realtime helper subscribes to friendship changes filtered to the user's rows, and getPendingRequestCount backs the badge on the profile screen. 

    - Type: Repository (Kotlin), Supabase PostgREST + Realtime 

  - RewardLedgerRepository

    - Cross-reference Sections 1.2 and 2.2. For this transaction, getRewardLedger supplies the current streak behind the progress state; the table is written by the routine and reward flows of Module 2.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - SleepRecordRepository

    - Cross-reference Section 3.1. For this transaction, getSleepRecordForDate supplies last night's sleep score behind the progress state.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - RoutineSessionRepository

    - Cross-reference Section 2.1. For this transaction, getSessionsInRange counts this week's completed sessions behind the weekly completion rate.

    - Type: Repository (Kotlin), Supabase PostgREST client

- Object-Oriented Components

  - Class Diagram

    Summary: The transaction spans the friends list, the leaderboard, and the friend requests screens, plus the add friend sheet, over one activity-scoped SocialViewModel. loadAll reads the signed-in user and runs three loads concurrently: the accepted friends and the own profile pass through LeaderboardRankingUseCase into the leaderboard state that both list screens render, with the friends list filtering out the user's own card and the placeholders while the leaderboard pads to ten cards, the progress state reads the ledger streak, last night's sleep score, and this week's completion rate without any current screen rendering it, and the two request lists derive the pending badge count shown on the friends banner. Every action refreshes after its write and emits a result message that the collecting screen toasts, sendFriendRequest returns its result so the sheet renders repository errors inline, and the init block subscribes to Realtime friendship changes and re-runs the loads when any arrive, with manual refresh as the path when the subscription fails. Every read and write resolves through the external Supabase PostgREST client, the subscription and cleanup open and remove the per-user channel through the Supabase Realtime API, and the friend and request rows carry the shared Shleepy avatar.

    Boxes list the stereotype, the attributes a diagram should show, and the methods the flows below call; the data classes list their attributes. Relationships use standard UML notation: a filled diamond at the owner end for composition, a solid line with an open arrowhead for association, and a dashed line with an open arrowhead for dependency; every arrow is labelled with its relationship. The three screens are destinations of the main_graph that MainActivity hosts, AddFriendBottomSheet is shown with parentFragmentManager instead of the nav graph, the remove confirmation is an inline dialog the fragment builds rather than a class, LeaderboardUiState, MyProgressUiState, and ActionResult are file-level types declared alongside SocialViewModel, LeaderboardEntryUiModel and FriendRequestUiModel are row models folded into the observable state, and LeaderboardEntry, LeaderboardResult, FriendWithProfile, FriendRequestWithProfile, and FriendshipChangeEvent are return payloads rather than drawn classes.

    Classes:

    - SocialFragment

      Stereotype: `<<Fragment>>`

      Role: The friends list screen, opened from the profile screen. The header banner carries the pending request count capped at 9+ and navigates to FriendRequestsFragment when tapped, the Add by email button opens AddFriendBottomSheet, and each friend row has a remove action that confirms in an inline dialog before calling removeFriend. It renders behind a pulsing skeleton until the first data arrives, supports pull-to-refresh, filters the shared leaderboard state down to the friends by dropping the user's own card and the leaderboard placeholders, toasts each action result, and reloads all social data on every resume.

      Attributes:

      - `- viewModel: SocialViewModel`
      - `- friendAdapter: FriendAdapter`

      Methods:

      - `+ onViewCreated()`
      - `- confirmRemoveFriend(friend: LeaderboardEntryUiModel)`
      - `+ onResume()`

    - LeaderboardFragment

      Stereotype: `<<Fragment>>`

      Role: The leaderboard screen, opened from the trophy entry on the profile screen. It shows the ranked friends list under the Compete with Friends banner, an empty state before the first refresh completes, and pull-to-refresh with a 10-second safety cap so a stalled load cannot spin forever. The list is padded to ten cards with placeholder rows, the list scrolls to the top once on first load, and every resume reloads.

      Attributes:

      - `- viewModel: SocialViewModel`
      - `- leaderboardAdapter: LeaderboardAdapter`
      - `- scrolledToTopOnLoad: Boolean`
      - `- refreshTimeoutJob: Job?`

      Methods:

      - `+ onViewCreated()`
      - `+ onResume()`
      - `- padWithPlaceholders(entries: List<LeaderboardEntryUiModel>): List<LeaderboardEntryUiModel>`

    - LeaderboardAdapter

      Stereotype: `<<RecyclerView.Adapter>>`

      Role: Plain RecyclerView adapter over the leaderboard rows: the synthetic Compete with Friends header at position 0, the ranked entry cards, and the synthetic placeholder rows that fill the list to ten. Each entry shows the rank position, display name, and streak count, with a medal image for the top three, a distinct outline and a your rank line for the user's own card, and a lighter fill with hidden content for placeholders.

      Attributes:

      - `- items: List<LeaderboardEntryUiModel>`

      Methods:

      - `+ submitList(newItems: List<LeaderboardEntryUiModel>, commitCallback: Runnable?)`
      - `+ getItemCount(): Int`
      - `+ getItemViewType(position: Int): Int`
      - `+ onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder`
      - `+ onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int)`

    - FriendAdapter

      Stereotype: `<<RecyclerView.Adapter>>`

      Role: Plain RecyclerView adapter over the friends list: the synthetic banner header at position 0 that holds the request badge and routes its tap to the requests screen, the friend rows with a remove action, and an empty placeholder row when there are no friends. It deliberately rebinds the whole list on change instead of using ListAdapter so the synthetic-row offsets cannot go stale, and the badge caps at 9+.

      Attributes:

      - `- onRemoveClick: (LeaderboardEntryUiModel) -> Unit`
      - `- onBannerClick: () -> Unit`
      - `- items: List<LeaderboardEntryUiModel>`
      - `- pendingBadgeCount: Int?`

      Methods:

      - `+ submitList(newItems: List<LeaderboardEntryUiModel>)`
      - `+ setPendingBadge(count: Int)`
      - `+ getItemCount(): Int`
      - `+ getItemViewType(position: Int): Int`
      - `+ onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder`
      - `+ onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int)`

    - FriendRequestsFragment

      Stereotype: `<<Fragment>>`

      Role: The friend requests screen with Received and Sent tabs over two lists. Incoming rows offer Accept and Decline, sent rows offer Cancel, which deletes the request outright; the row callbacks drive the ViewModel's accept, decline, and cancel actions. Each tab shows an empty state derived from the current list, supports pull-to-refresh, surfaces every action result as a toast, and reloads on resume.

      Attributes:

      - `- viewModel: SocialViewModel`
      - `- receivedAdapter: FriendRequestAdapter`
      - `- sentAdapter: FriendRequestAdapter`

      Methods:

      - `+ onViewCreated()`
      - `- updateEmptyState()`
      - `+ onResume()`

    - FriendRequestAdapter

      Stereotype: `<<ListAdapter>>`

      Role: ListAdapter rendering one request row: the avatar, display name, and email, with the Accept button shown only when the adapter is bound to incoming rows and the cross button declining incoming rows or cancelling sent rows otherwise. The accept callback is optional so the sent instance can omit it.

      Attributes:

      - `- isIncoming: Boolean`
      - `- onAcceptClick: ((FriendRequestUiModel) -> Unit)?`
      - `- onDeclineClick: (FriendRequestUiModel) -> Unit`

      Methods:

      - `+ onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder`
      - `+ onBindViewHolder(holder: ViewHolder, position: Int)`

    - AddFriendBottomSheet

      Stereotype: `<<BottomSheetDialogFragment>>`

      Role: The add friend sheet. The email field is validated locally for empty and format before submission, the send button disables while the request is in flight, and repository errors for no account, self request, and existing request render inline under the field; success shows a toast and dismisses the sheet. It is shown from SocialFragment with parentFragmentManager rather than the nav graph.

      Attributes:

      - `- viewModel: SocialViewModel`

      Methods:

      - `+ onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View?`
      - `+ onViewCreated(view: View, savedInstanceState: Bundle?)`
      - `+ onStart()`

    - ShleepyAvatarView

      Stereotype: `<<Custom View>>`

      Role: A FrameLayout that applies the shared static Shleepy avatar asset with a circular outline clip; it decorates friend and request rows, which inflate it from the item layouts.

    - SocialViewModel

      Stereotype: `<<ViewModel>>`

      Role: A plain ViewModel shared with the three social screens and the add sheet through activityViewModels(). loadAll reads the signed-in user id and runs refreshAll, which loads the leaderboard, progress, and requests concurrently: loadLeaderboard fetches the accepted friends and the own profile and hands both to LeaderboardRankingUseCase, loadMyProgress reads the streak from the ledger, last night's sleep score, and this week's completion rate, and loadPendingRequests fetches both directions and derives the badge count from the incoming size. The progress state is computed on each refresh but is not rendered by any current screen. The init block subscribes to Supabase Realtime friendship changes and refreshes everything when any arrive, with manual refresh as the path when the subscription fails, and onCleared removes the channels. Actions cover sendFriendRequest, returning the result so the sheet can render errors inline, acceptRequest, declineRequest, cancelRequest, removeFriend, and sendEncouragement, one per sender, receiver, and date though no screen currently calls it, each followed by a refresh and an emitted result message; onLogout clears the per-user state so the next login never flashes the previous account's data.

      Attributes:

      - `- friendshipRepository: FriendshipRepository`
      - `- rewardLedgerRepository: RewardLedgerRepository`
      - `- sleepRecordRepository: SleepRecordRepository`
      - `- leaderboardRankingUseCase: LeaderboardRankingUseCase`
      - `- currentUserId: String?`
      - `+ leaderboardState: StateFlow<LeaderboardUiState>`
      - `+ myProgressState: StateFlow<MyProgressUiState>`
      - `+ incomingRequests: StateFlow<List<FriendRequestUiModel>>`
      - `+ outgoingRequests: StateFlow<List<FriendRequestUiModel>>`
      - `+ pendingRequestCount: StateFlow<Int>`
      - `+ actionResult: SharedFlow<ActionResult>`
      - `+ isLoading: StateFlow<Boolean>`

      Methods:

      - `+ loadAll(context: Context)`
      - `- refreshAll(userId: String)`
      - `- loadLeaderboard(userId: String)`
      - `- loadMyProgress(userId: String)`
      - `- loadPendingRequests(userId: String)`
      - `+ sendFriendRequest(context: Context, email: String): Result<Unit>`
      - `+ acceptRequest(friendshipId: String)`
      - `+ declineRequest(friendshipId: String)`
      - `+ cancelRequest(friendshipId: String)`
      - `+ removeFriend(friendshipId: String)`
      - `+ sendEncouragement(context: Context, friendUserId: String)`
      - `+ onLogout()`
      - `+ onCleared()`

    - LeaderboardUiState

      Stereotype: `<<data class>>`

      Attributes:

      - `+ entries: List<LeaderboardEntryUiModel>`
      - `+ userRank: Int`
      - `+ totalFriends: Int`
      - `+ hasFriends: Boolean`

    - MyProgressUiState

      Stereotype: `<<data class>>`

      Attributes:

      - `+ currentStreak: Int`
      - `+ lastNightScore: Int?`
      - `+ weeklyCompletionRate: Int`

    - ActionResult

      Stereotype: `<<sealed class>>`

      Members: Success(message), Error(message).

    - LeaderboardRankingUseCase

      Stereotype: `<<Use Case>>`

      Role: Pure ranking over the friend set. execute builds entries from the accepted friends, adds the user's own profile when they have no friends yet so they still appear at their natural rank, sorts by streak descending and then most recent completion, assigns ranks, and returns the display slice: the natural position when the user is in the top ten, otherwise the top nine friends with the user pinned last, along with the user's true rank and the friend total.

      Methods:

      - `+ execute(friends: List<FriendshipRepository.FriendWithProfile>, userId: String, userProfile: FriendshipRepository.FriendWithProfile?): LeaderboardResult`

    - FriendshipRepository

      Stereotype: `<<Repository>>`

      Role: Owns friendships and encouragement_reactions. sendFriendRequest looks the receiver up by email in user_profiles and rejects self, unknown, and existing requests in either direction before inserting a PENDING row; accept and decline update the status, and cancel and remove delete the row. getAcceptedFriends returns accepted rows in either direction joined with profiles, streaks read from reward_ledger with a recount fallback against completed sessions, and each friend's latest completed session for the last-completion timestamp; getOwnProfile is the same for the user without the timestamp. The pending queries order by creation time descending and carry display names, getPendingRequestCount backs the badge on the profile screen (Section 1.5), and sendReaction inserts one encouragement per sender, receiver, and date behind the unique-constraint rule. subscribeToFriendshipChanges opens the per-user Realtime channel filtered to the user's rows, and unsubscribeFromChannels removes the channels when the ViewModel clears.

      Methods:

      - `+ sendFriendRequest(requesterId: String, receiverEmail: String): Result<Unit>`
      - `+ acceptFriendRequest(friendshipId: String)`
      - `+ declineFriendRequest(friendshipId: String)`
      - `+ cancelFriendRequest(friendshipId: String)`
      - `+ removeFriend(friendshipId: String)`
      - `+ getAcceptedFriends(userId: String): List<FriendWithProfile>`
      - `+ getOwnProfile(userId: String): FriendWithProfile?`
      - `+ getPendingIncomingRequests(userId: String): List<FriendRequestWithProfile>`
      - `+ getPendingOutgoingRequests(userId: String): List<FriendRequestWithProfile>`
      - `+ getPendingRequestCount(userId: String): Int`
      - `+ sendReaction(senderId: String, receiverId: String): Result<Unit>`
      - `+ subscribeToFriendshipChanges(userId: String): Flow<FriendshipChangeEvent>`
      - `+ unsubscribeFromChannels(userId: String)`

    - Supabase PostgREST client

      Stereotype: `<<external>>`

      Role: Supabase PostgREST API reached through SupabaseClient.from(table) by the repository. External to the app's class model; drawn as a boundary box.

      Methods used here:

      - `from("friendships")`, `from("user_profiles")`, `from("reward_ledger")`, `from("routine_sessions")`, `from("encouragement_reactions")`, `select()`, `insert()`, `update()`, `delete()`

    - Supabase Realtime

      Stereotype: `<<external>>`

      Role: Supabase Realtime channel API reached through client.realtime by the repository. External to the app's class model; drawn as a boundary box.

      Methods used here:

      - `channel(name)`, `postgresChangeFlow()`, `removeChannel()`

    - RewardLedgerRepository (cross-reference Sections 1.2 and 2.2)

      Stereotype: `<<Repository>>`

      Role: Owns reward_ledger as its single write path. For this transaction, getRewardLedger supplies the current streak behind the progress state. The remaining methods belong to Sections 1.2 and 2.2.

      Methods:

      - `+ getRewardLedger(userId: String): RewardLedger?`

    - SleepRecordRepository (cross-reference Section 3.1)

      Stereotype: `<<Repository>>`

      Role: Owns sleep_records. For this transaction, getSleepRecordForDate supplies last night's sleep score behind the progress state. The remaining methods belong to Section 3.1.

      Methods:

      - `+ getSleepRecordForDate(userId: String, date: String): SleepRecord?`

    - RoutineSessionRepository (cross-reference Section 2.1)

      Stereotype: `<<Repository>>`

      Role: Owns routine_sessions. For this transaction, getSessionsInRange counts this week's completed sessions behind the weekly completion rate. The remaining methods belong to Section 2.1.

      Methods:

      - `+ getSessionsInRange(userId: String, startDate: String, endDate: String): List<RoutineSession>`

    Not included: UserSession supplies the signed-in user id (Section 1.1), and the sign-out cascade that invokes onLogout runs from Settings (Section 1.4).

    Relationships:

    - `SocialFragment → SocialViewModel`: dependency (dashed open arrow), observes and drives. The fragment obtains it through activityViewModels, collects leaderboardState for the friends list, pendingRequestCount for the banner badge, isLoading for the refresh spinner, and actionResult for the toasts, calls loadAll on create, refresh, and resume, and drives removeFriend from the confirm dialog.
    - `SocialFragment → FriendAdapter`: composition (filled diamond at SocialFragment), owns. onViewCreated creates it with the remove and banner callbacks, submitList feeds the friends filtered out of the leaderboard state, and setPendingBadge updates the banner count.
    - `SocialFragment → AddFriendBottomSheet`: composition (filled diamond at SocialFragment), shows. The Add by email button builds it and calls show with the fragment's parentFragmentManager.
    - `SocialFragment → FriendRequestsFragment`: dependency (dashed open arrow), navigates to. The banner tap follows the social to friendRequests action.
    - `LeaderboardFragment → SocialViewModel`: dependency (dashed open arrow), observes and drives. The fragment collects leaderboardState for the ranked list and the empty state and isLoading for the spinner, calls loadAll on create and resume, and caps a pull-to-refresh at 10 seconds.
    - `LeaderboardFragment → LeaderboardAdapter`: composition (filled diamond at LeaderboardFragment), owns. onViewCreated creates it, and submitList receives the entries padded to ten with placeholders.
    - `FriendRequestsFragment → SocialViewModel`: dependency (dashed open arrow), observes and drives. The fragment collects incomingRequests and outgoingRequests into the two lists, isLoading for the spinner, and actionResult for the toasts, calls loadAll on resume, and its tab callbacks drive acceptRequest, declineRequest, and cancelRequest.
    - `FriendRequestsFragment → FriendRequestAdapter`: composition (filled diamond at FriendRequestsFragment), owns. Two instances are created: an incoming one wired to accept and decline, and a sent one wired to cancel.
    - `AddFriendBottomSheet → SocialViewModel`: dependency (dashed open arrow), drives. sendFriendRequest's Result renders the inline error under the field or the success toast and dismissal.
    - `FriendAdapter → ShleepyAvatarView`: composition (filled diamond at FriendAdapter), renders per row. The friend row layout inflates it as the row avatar.
    - `FriendRequestAdapter → ShleepyAvatarView`: composition (filled diamond at FriendRequestAdapter), renders per row. The request row layout inflates it as the row avatar.
    - `SocialViewModel → LeaderboardUiState`: association (solid open arrow), holds. The backing _leaderboardState exposes leaderboardState, which both list screens render.
    - `SocialViewModel → MyProgressUiState`: association (solid open arrow), computes and holds. loadMyProgress writes it on every refresh, and no current screen renders it.
    - `SocialViewModel → ActionResult`: association (solid open arrow), emits. actionResult is a SharedFlow carrying Success or Error to whichever screen is collecting, shown as a toast.
    - `SocialViewModel → LeaderboardRankingUseCase`: dependency (dashed open arrow), invokes. execute ranks the accepted friends and the own profile into the display slice.
    - `SocialViewModel → FriendshipRepository`: dependency (dashed open arrow), invokes. The three loads and the six actions read and write through it, the init block subscribes to friendship changes and re-runs refreshAll when any arrive, and onCleared removes the channels.
    - `SocialViewModel → RewardLedgerRepository`: dependency (dashed open arrow), invokes. getRewardLedger supplies the current streak behind the progress state.
    - `SocialViewModel → SleepRecordRepository`: dependency (dashed open arrow), invokes. getSleepRecordForDate supplies last night's sleep score behind the progress state.
    - `SocialViewModel → RoutineSessionRepository`: dependency (dashed open arrow), invokes. getSessionsInRange counts this week's completed sessions behind the weekly completion rate.
    - `LeaderboardRankingUseCase → FriendshipRepository`: dependency (dashed open arrow), type reference. Its execute signature takes FriendshipRepository.FriendWithProfile, and its LeaderboardResult rows are folded into LeaderboardUiState by the ViewModel.
    - `FriendshipRepository → Supabase PostgREST client`: dependency (dashed open arrow), invokes. Reads and writes friendships, reads user_profiles, reward_ledger, and routine_sessions for the friend rows, and reads and writes encouragement_reactions.
    - `FriendshipRepository → Supabase Realtime`: dependency (dashed open arrow), invokes. subscribeToFriendshipChanges opens the per-user channel filtered to the user's rows, and unsubscribeFromChannels removes the channels when the ViewModel clears.

  - Sequence Diagram

    Summary: Seven flows cover this transaction: opening the friends list, adding a friend, removing a friend, opening the friend requests screen, responding to a friend request, opening the leaderboard, and refreshing on a friendship change. Participants are listed in left-to-right order, and each flow draws only the subset its steps use. Solid arrows are calls, dashed arrows are returns; bracketed text marks a branch condition.

    Participants (left to right): User, SocialFragment, FriendAdapter, AddFriendBottomSheet, FriendRequestsFragment, FriendRequestAdapter, LeaderboardFragment, LeaderboardAdapter, SocialViewModel, LeaderboardRankingUseCase, FriendshipRepository, RewardLedgerRepository, SleepRecordRepository, RoutineSessionRepository, Supabase PostgREST client, Supabase Realtime.

    Flow 1: Open the friends list

    1. User → SocialFragment: open the friends list from the profile screen.
    2. SocialFragment → SocialFragment: onViewCreated() wires the back button and the Add by email button that opens the sheet (Flow 2).
    3. SocialFragment → FriendAdapter: the adapter is created with the remove and banner callbacks and wired to the list.
    4. SocialFragment → SocialFragment: the pull-to-refresh listener is installed and the pulsing skeleton starts.
    5. SocialFragment → SocialViewModel: the collectors subscribe to leaderboardState, pendingRequestCount, isLoading, and actionResult.
    6. SocialFragment → SocialViewModel: onResume() runs loadAll(context) on open and on every return; loadAll reads the signed-in user and sets isLoading around the three loads.
    7. SocialViewModel → SocialFragment: isLoading turns on and the pull-to-refresh spinner shows while the loads run.
    8. SocialViewModel → FriendshipRepository: getAcceptedFriends(userId) returns the accepted rows joined with profiles, streaks, and last completion.
    9. SocialViewModel → FriendshipRepository: getOwnProfile(userId) returns the user's own row for the ranking.
    10. SocialViewModel → LeaderboardRankingUseCase: execute(friends, userId, userProfile) ranks the entries and returns the display slice with the user's rank and friend total.
    Branch, no friends yet: LeaderboardRankingUseCase adds the user's own profile so the leaderboard still shows them (Flow 6).
    11. SocialViewModel → RewardLedgerRepository: getRewardLedger(userId) reads the streak behind the progress state.
    12. SocialViewModel → SleepRecordRepository: getSleepRecordForDate(userId, yesterday) reads last night's sleep score behind the progress state.
    13. SocialViewModel → RoutineSessionRepository: getSessionsInRange(userId, weekStart, weekEnd) counts this week's completed sessions behind the progress state, which no screen renders.
    14. SocialViewModel → FriendshipRepository: getPendingIncomingRequests(userId) returns the received requests newest first.
    15. SocialViewModel → FriendshipRepository: getPendingOutgoingRequests(userId) returns the sent requests newest first; the incoming size becomes the pending badge count.
    Branch, load failure: a thrown read is caught and logged inside SocialViewModel, no state changes, and the spinner still stops.
    16. SocialViewModel → SocialFragment: leaderboardState emits; the friends list drops the user's own card and the placeholders, submits the friends, and clears the skeleton on the first emission.
    Branch, no friends: with the user's own card and placeholders dropped, FriendAdapter shows the empty placeholder row.
    17. SocialViewModel → SocialFragment: pendingRequestCount emits the incoming size.
    18. SocialFragment → FriendAdapter: setPendingBadge stores the count and the banner binds it capped at 9+.
    Branch, no pending requests: FriendAdapter hides the banner badge at a zero count.
    19. SocialViewModel → SocialFragment: isLoading turns off and the spinner stops when the loads finish.
    Branch, pull to refresh: SocialFragment's swipe-refresh listener runs loadAll again (steps 6 to 19).

    Flow 2: Add a friend

    1. User → SocialFragment: tap Add by email.
    2. SocialFragment → AddFriendBottomSheet: show() opens the sheet with the fragment's parentFragmentManager.
    3. User → AddFriendBottomSheet: enter an email and tap Send Friend Request; local validation runs first and the button disables while the request is in flight.
    Branch, empty or malformed email: AddFriendBottomSheet shows Please enter an email address or Please enter a valid email address and nothing is sent.
    4. AddFriendBottomSheet → SocialViewModel: sendFriendRequest(context, email) runs.
    5. SocialViewModel → FriendshipRepository: sendFriendRequest(requesterId, receiverEmail) looks the receiver up by email in user_profiles and applies the rejections before inserting.
    Branch, unknown email: FriendshipRepository finds no profile for the address and the Result carries No user found with that email address.
    Branch, self request: FriendshipRepository rejects the receiver as the requester and the Result carries You cannot add yourself as a friend.
    Branch, existing request: FriendshipRepository finds a request already existing in either direction and the Result carries A friend request already exists with this user.
    6. FriendshipRepository → Supabase PostgREST client: insert() appends the friendships row with status PENDING.
    7. SocialViewModel → FriendshipRepository: loadPendingRequests(userId) re-runs the two request reads after the write (Flow 1 steps 14 and 15).
    8. SocialViewModel → AddFriendBottomSheet: sendFriendRequest returns its Result to the sheet.
    Branch, request rejected: AddFriendBottomSheet renders the failure message inline under the field and re-enables Send Friend Request.
    9. AddFriendBottomSheet → AddFriendBottomSheet: success toasts Request Sent! and dismisses the sheet.

    Flow 3: Remove a friend

    1. User → FriendAdapter: tap the remove action on a friend row; the click callback reports the friend to the screen.
    2. SocialFragment → SocialFragment: confirmRemoveFriend(friend) builds the confirmation dialog with the friend's name and the Remove Friend and Never Mind buttons.
    3. User → SocialFragment: tap Remove Friend; the dialog dismisses.
    Branch, Never Mind: the Never Mind button dismisses the dialog and nothing is removed.
    4. SocialFragment → SocialViewModel: removeFriend(friendshipId) runs.
    5. SocialViewModel → FriendshipRepository: removeFriend(friendshipId) deletes the friendship row.
    6. FriendshipRepository → Supabase PostgREST client: delete() removes the friendships row.
    Branch, write failure: the delete throws and SocialViewModel emits an Error result that SocialFragment toasts without a refresh.
    7. SocialViewModel → SocialFragment: actionResult emits Success and the screen toasts Friend removed.
    8. SocialViewModel → SocialViewModel: refreshAll re-runs the three loads (Flow 1 steps 8 to 15).
    9. SocialViewModel → SocialFragment: leaderboardState re-emits without the removed friend and the list updates.

    Flow 4: Open the friend requests screen

    1. User → FriendRequestsFragment: tap the header banner carrying the pending count on the friends list; the social to friendRequests action opens the requests screen.
    2. FriendRequestsFragment → FriendRequestAdapter: onViewCreated() creates the incoming adapter wired to accept and decline and the sent adapter wired to cancel.
    3. FriendRequestsFragment → FriendRequestsFragment: onViewCreated() wires the Received and Sent tabs over the two lists, the pull-to-refresh listener, and the shared empty state.
    4. FriendRequestsFragment → SocialViewModel: the collectors subscribe to incomingRequests, outgoingRequests, isLoading, and actionResult.
    5. FriendRequestsFragment → SocialViewModel: onResume() runs loadAll(context) on open and on every return (Flow 1 steps 6 to 19).
    6. SocialViewModel → FriendRequestsFragment: incomingRequests emits and the Received list fills.
    7. SocialViewModel → FriendRequestsFragment: outgoingRequests emits and the Sent list fills.
    8. FriendRequestsFragment → FriendRequestsFragment: updateEmptyState() reads the visible tab and its list and shows the shared empty state when the list is empty.
    Branch, empty tab: the visible tab has no rows and FriendRequestsFragment shows the shared empty state.
    9. User → FriendRequestsFragment: switch tabs; the listener shows the selected list, hides the other, and re-runs updateEmptyState.
    Branch, pull to refresh: FriendRequestsFragment's swipe-refresh listener runs loadAll again (Flow 1 steps 6 to 19).

    Flow 5: Respond to a friend request

    1. User → FriendRequestAdapter: tap Accept on a received row; the click callback reports the request to the screen.
    Branch, decline: the Decline action runs declineRequest on SocialViewModel, which updates the request to DECLINED through FriendshipRepository and reloads only the two request lists (Flow 1 steps 14 and 15); FriendRequestsFragment toasts Request declined.
    Branch, cancel: the Cancel action runs cancelRequest on SocialViewModel, which deletes the outgoing row through FriendshipRepository and reloads only the two request lists (Flow 1 steps 14 and 15); FriendRequestsFragment toasts Request cancelled.
    2. FriendRequestsFragment → SocialViewModel: acceptRequest(friendshipId) runs.
    3. SocialViewModel → FriendshipRepository: acceptFriendRequest(friendshipId) updates the request to ACCEPTED.
    4. FriendshipRepository → Supabase PostgREST client: update() writes the friendships row.
    Branch, write failure: the write throws and SocialViewModel emits an Error result that FriendRequestsFragment toasts without a refresh.
    5. SocialViewModel → FriendRequestsFragment: actionResult emits Success and the screen toasts Friend request accepted!.
    6. SocialViewModel → SocialViewModel: refreshAll re-runs the three loads (Flow 1 steps 8 to 15).
    7. SocialViewModel → FriendRequestsFragment: incomingRequests re-emits without the accepted request.

    Flow 6: Open the leaderboard

    1. User → LeaderboardFragment: open the leaderboard from the trophy entry on the profile screen.
    2. LeaderboardFragment → LeaderboardAdapter: onViewCreated() creates the adapter for the ranked list.
    3. LeaderboardFragment → LeaderboardFragment: onViewCreated() wires the back button and the pull-to-refresh listener, which restarts a 10-second timer that stops the spinner if the load stalls.
    4. LeaderboardFragment → SocialViewModel: loadAll(context) runs on create and on every resume (Flow 1 steps 6 to 19).
    5. LeaderboardFragment → SocialViewModel: the collectors subscribe to leaderboardState for the ranked list and empty state and isLoading for the refresh spinner.
    Branch, no entries yet: the initial state carries no entries and LeaderboardFragment shows the empty state in place of the list.
    6. SocialViewModel → LeaderboardFragment: leaderboardState emits the ranked entries with the user's rank and friend total.
    7. LeaderboardFragment → LeaderboardAdapter: padWithPlaceholders() pads the list to ten cards with placeholder rows and submitList delivers them; each card shows rank, name, and streak, and the user's own entry gets a distinct outline and a "your rank" line.
    8. LeaderboardFragment → LeaderboardFragment: the first non-empty submission scrolls the list to the top once; later refreshes keep the user's scroll position.
    Branch, pull to refresh: LeaderboardFragment's swipe-refresh listener runs loadAll again and restarts the 10-second cap (Flow 1 steps 6 to 19).

    Flow 7: Friendship change refresh

    1. SocialViewModel → SocialViewModel: the init block runs when the screens first create the ViewModel and attempts the friendship-change subscription for the signed-in user.
    Branch, subscription not established: the user id is not yet set when init runs, so SocialViewModel never opens the channel and manual refresh through pull-to-refresh or resume is the path (Flows 1, 4, and 6).
    2. SocialViewModel → FriendshipRepository: subscribeToFriendshipChanges(userId) builds the change flow for the signed-in user.
    3. FriendshipRepository → Supabase Realtime: channel(name) and postgresChangeFlow() register the per-user channel filtered to the user's rows.
    4. Supabase Realtime → FriendshipRepository: a change to one of the user's rows arrives on the channel.
    5. FriendshipRepository → SocialViewModel: the change event reaches the init collector.
    6. SocialViewModel → SocialViewModel: refreshAll re-runs the three loads (Flow 1 steps 8 to 15) so every collecting screen re-renders.

- Data Design

  - ERD or Schema

    Diagram title: Module 2.3 - Peer Leaderboard

    <table>
      <tr>
        <th colspan="3">friendships</th>
      </tr>
      <tr>
        <td>PK</td>
        <td>id</td>
        <td>UUID</td>
      </tr>
      <tr>
        <td>FK</td>
        <td>requester_id</td>
        <td>TEXT</td>
      </tr>
      <tr>
        <td>FK</td>
        <td>receiver_id</td>
        <td>TEXT</td>
      </tr>
      <tr>
        <td></td>
        <td>status</td>
        <td>TEXT (PENDING, ACCEPTED, or DECLINED; default PENDING)</td>
      </tr>
      <tr>
        <td></td>
        <td>created_at</td>
        <td>TIMESTAMPTZ</td>
      </tr>
      <tr>
        <td></td>
        <td>updated_at</td>
        <td>TIMESTAMPTZ</td>
      </tr>
    </table>

    Notes:

    - `user_profiles` is read here for display names, emails, and the email lookup behind sending requests; the full table is owned by Section 1.1.

    - `reward_ledger` supplies each friend's current streak for the ranking and the signed-in user's own streak behind the progress state, `routine_sessions` supplies the latest completed session used in sorting and this week's sessions for the completion rate, and `sleep_records` supplies last night's sleep score; all three are read only in this transaction.

    - Declining a request keeps the row with status DECLINED while cancelling deletes it, so the received and sent histories read the same table differently.

    - Realtime is enabled on `friendships` only: live refresh covers request and membership changes, while leaderboard streak changes arrive through manual refresh.

    - Row level security restricts `friendships` to rows the user sends or receives.

    ---

    Description of Relationships

    - **`user_profiles` to `friendships` (Double One-to-Many / Zero-or-Many):**
      - Two distinct solid lines connect `user_profiles` to the `friendships` table, one into `requester_id` and one into `receiver_id`.

      - A connection row therefore always links back to two distinct valid user accounts, and either account can hold many rows over time.


## Module 3 - Sleep Quality Monitoring

### 3.1 Health Connect Integration and Sleep Data Retrieval

- User Interface Design

<!-- UI Mockups -->

  No mockups: this transaction has no screens of its own; its effects surface on screens owned by Sections 1.3, 2.2, and 4.1.

- Front-end component(s)

  This transaction has no screens of its own. Its user-visible effects surface on screens documented in other transactions: the Health Connect permission flow (Section 1.3), the morning recap popup (Section 2.2), and the analytics last-night card (Section 4.1). Sync state reaches those screens through the SyncResult values and the sleep_records rows written here.

- Back-end component(s)

  - SleepSyncManager

    - The sync pipeline for one session date: Health Connect availability and permission guards, wake-up anchor windowing, stage parsing, aggregation, scoring, and an idempotent upsert. syncSessionDate(userId, sessionDate) returns a sealed SyncResult (Synced, NoData, PermissionDenied, HealthConnectUnavailable, Failed). The permission guard runs before any read: sleep access is mandatory, heart rate is optional, and a missing sleep grant returns PermissionDenied as a quiet no-op that callers never retry. 
    - FR-3.1, FR-3.2, FR-3.5, FR-4.3, FR-4.4: SyncResult outcomes are surfaced with remedies on dashboard and morning recap; sync actions include one-sync-in-flight guards; morning notifications and recaps share handleSyncResult(); morning recaps fire on no-data nights with DC-13 re-firing on late data arrival; and NO_DATA nights stay honest in analytics without coercion. The wake-up anchor attributes any sleep session ending between 4:00 AM and 4:00 PM the following day to the session date, and the written row is flagged partial while that window is still open. Fetching starts at session-date noon because Health Connect filters records by start time; anchor attribution is applied afterwards in code. Each session is parsed into onset, wake, and duration from sleep-type stages (stage UNKNOWN included for devices that write it instead of the sleep stage), with movement counted from wake-family stages only when the device exported granular stages and null otherwise. Main sleep and naps aggregate into one night, the nightly average heart rate is read over the aggregated interval (a plus or minus 12 hour sweep runs only to diagnose empty reads), and a failed heart rate read never sinks the night. Scores come from SleepQualityProcessingUseCase against the HrBaselineUseCase baseline. The upsert reuses the existing row's id for the user and date so the 9:00 AM provisional pass and the 5:00 PM finalization converge on one row; the bedtime snapshot is first-write-wins, the XP payout is frozen at first computation so finalization cannot reprice the night, and the first write appends a sleep_insert app_log entry. When no data exists no row is written, and any pre-feature row missing a bedtime stamp gets just that column filled.

    - Type: Data sync coordinator (Kotlin), Health Connect + Supabase PostgREST client

  - MorningSyncWorker

    - The provisional pass, scheduled from NoctraApplication as unique periodic work every 24 hours with an initial delay to 9:00 AM. It syncs yesterday's session date while the wake-up anchor window is still open, so the row lands with is_partial_data set for the morning recap to show. It appends an app_log check entry under the 9:00 am trigger and nests the sleep row beneath it. Synced, NoData, PermissionDenied, and HealthConnectUnavailable all complete successfully; only Failed returns retry so WorkManager applies backoff.

    - Type: WorkManager CoroutineWorker (Kotlin)

  - SleepFinalizationWorker

    - The finalization pass, scheduled as unique periodic work every 24 hours with an initial delay to 5:00 PM, after the 4:00 PM anchor close. It re-syncs yesterday's session date and overwrites the provisional row in place (same user, date, and id), clearing the partial flag; it appends an app_log check entry under the 5:00 pm trigger and follows the same result handling as MorningSyncWorker.

    - Type: WorkManager CoroutineWorker (Kotlin)

  - HealthConnectPermissionHelper

    - The single source of truth for Health Connect availability and permission state, shared by the sync pipeline and the health UI flow so they never disagree. Exposes the two read permissions Noctra requests (sleep and heart rate, no steps), SDK status checks with an install or update intent for devices that lack the module, granted-permission queries against the Health Connect store, a diagnostics logger for bug reports, and the management deep link used once Health Connect suppresses re-prompts after denials.

    - Type: Object (Kotlin), androidx.health.connect.client

  - HrBaselineUseCase

    - Computes the user's personal sleeping heart rate baseline as a rolling median of the last seven nights that carry an average heart rate, strictly before the night being scored, so a night can never influence its own baseline. The median rather than a mean keeps outlier nights (illness, alcohol, a loose band) from dragging the baseline down and then penalizing the following normal night. The baseline activates from a single prior night and returns null while no history exists or the history read fails, in which case the night scores without heart rate and the composite redistributes the weight. The value used is snapshotted into sleep_records.hr_baseline_at_scoring so any score stays auditable against the baseline in force at the time.

    - Type: Use Case class (Kotlin)

  - SleepQualityProcessingUseCase

    - The core computation class for the nightly sleep quality score. Receives the aggregated night (duration in minutes, an optional average heart rate, an optional movement count) and the user's current HR baseline, computes three sub-scores, and combines them into a composite score. The heart rate and movement inputs are nullable; a missing component is excluded and its weight redistributed rather than assumed perfect.

      - Sub-Score 1 - Sleep Duration Score (0-100): Reference range: 7-9 hours for college-aged adults. Any duration within this range scores 100. Durations outside this range are penalized using the following formula: 

        - <7 hours = hours / 7 * 100

        - 7 to 9 hours = 100

        - \>9 hours = max(0, 100 - (hours - 9) * 20)

        Rationale: The 7-9 hour range is the clinically established recommendation for young adults (National Sleep Foundation). The linear penalty below 7 hours reflects the proportional relationship between sleep deprivation and cognitive impairment documented by Taub and Berger (1976). The accelerated penalty above 9 hours reflects the association between excessive sleep duration and sleep fragmentation. 

      - Sub-Score 2 - Heart Rate Score (0-100): Absolute deviation from the user's personal HR baseline established by HrBaselineUseCase. Zero deviation scores 100, and each BPM of deviation in either direction reduces the score by 5 points, floored at 0.

        - HRScore = max(0, 100 - abs(HRavg - HRbase) * 5)

        Rationale: Individual heart rate varies significantly between users, making a universal threshold inappropriate. A personalized baseline ensures the score reflects deviation from the user's own physiological norm rather than a population average. The 5-point penalty per BPM is calibrated so that a 20 BPM deviation - indicative of significantly disrupted sleep - produces a score of 0. 

        Null handling: If no prior night with heart rate data exists yet, or the night carries no heart rate samples, heartRateScore is null and excluded from the composite with its weight redistributed across the remaining signals. 

      - Sub-Score 3 - Movement Score (0-100): Derived from the count of wake-family stages (awake, awake in bed, out of bed) inside the sleep window as a proxy for restlessness. The count is taken only when the device exported granular stages; coarse devices return null. A count of 10 or below scores 100, and each event above 10 reduces the score by 0.5 points, floored at 0.

        - Movement ≤ 10 = 100
        - Movement > 10 = max(0, 100 - (Movement - 10) * 0.5)

        Rationale: Movement during sleep is a well-established proxy for sleep fragmentation and restlessness, and is the measurement basis of actigraphy research (Pu et al., 2022). Wake-stage counting is used rather than raw accelerometer data because Health Connect standardizes sleep stages across devices, reducing inter-device variability. The 0.5 penalty per event is calibrated so that 200 events - indicative of a highly restless night - produces a score of 0. Movement receives the lowest weight in the composite (20%) due to its relative inconsistency across consumer smartwatch brands compared to duration and heart rate. 

      - Composite Score: The three sub-scores are combined using a weighted average. Weights reflect the relative empirical support for each signal as a sleep quality predictor in the reviewed literature and are acknowledged as informed design parameters subject to empirical validation through study data (Taub & Berger, 1976; Pu et al., 2022):

        <table>
          <tr>
            <th>Signal</th>
            <th>Weight</th>
            <th>Rationale</th>
          </tr>
          <tr>
            <td>Sleep Duration</td>
            <td>50%</td>
            <td>Strongest single predictor of cognitive outcomes in the RRL</td>
          </tr>
          <tr>
            <td>Heart Rate</td>
            <td>30%</td>
            <td>Direct physiological relaxation indicator; personalized baseline improves validity</td>
          </tr>
          <tr>
            <td>Movement</td>
            <td>20%</td>
            <td>Useful proxy; lowest weight due to inter-device measurement inconsistency</td>
          </tr>
        </table>

        With all three signals present: composite = duration * 0.50 + heartRate * 0.30 + movement * 0.20.

        When a signal is unavailable the remaining two share the composite as duration * 0.70 + other * 0.30, and with duration alone the composite equals the duration score. Every combination lands on the 0-100 scale.

    - Type: Use Case class (Kotlin)

  - SleepRecordRepository 

    - Manages sleep_records reads and writes. getRecordsInRange returns a user's rows for a date window in ascending session date order and backs analytics, the reconciliation audit, and the HR baseline lookup; getSleepRecordForDate and getMostRecentRecord return single rows; getEarliestSessionDate returns the first recorded night so analytics windows anchor to when tracking started. insertRecord upserts on id, which is what makes the provisional and finalization passes idempotent. stampTargetBedtime fills only the bedtime column, getUnsettledRecords and markXpSettled drive XP settlement (Section 2.2).

    - Type: Repository (Kotlin), Supabase PostgREST client

  - AppLogRepository

    - Cross-reference Sections 1.1 and 1.2. logCheck opens the 9:00 am and 5:00 pm check entries the two workers run under, log appends the sleep_insert entry for a first write nested beneath that check id, and prettyDate formats its date line.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - UserProfileRepository

    - Cross-reference Sections 1.1 and 1.2. getOrCreateProfile supplies target bedtime for the written row's first-write-wins snapshot and the bedtime stamp filled when a pass finds no data.

    - Type: Repository (Kotlin), Supabase PostgREST client

- Object-Oriented Components

  - Class Diagram

    Summary: The transaction runs headlessly: MorningSyncWorker at 9:00 am and SleepFinalizationWorker at 5:00 pm each open an app_log check entry and hand yesterday's session date to SleepSyncManager, which gates on Health Connect availability and permissions through HealthConnectPermissionHelper, reads sleep sessions and heart rate from the Health Connect framework and attributes them to the session date through the wake-up anchor window, parses each session and aggregates the night, learns the heart rate baseline through HrBaselineUseCase from earlier sleep_records rows, scores the night through SleepQualityProcessingUseCase, and upserts one idempotent row through SleepRecordRepository on the Supabase PostgREST client with the profile's bedtime snapshotted first-write-wins and a sleep_insert log entry appended on the first write. Every pass returns a sealed SyncResult the worker branches on to complete or retry, and the same pipeline serves the inline first-open sync and the gap audit drawn from their own transactions; the rows written here surface on the morning recap and analytics screens of Sections 2.2 and 4.1.

    Boxes list the stereotype, the attributes a diagram should show, and the methods the flows below call. Relationships use standard UML notation: a filled diamond at the owner end for composition, a solid line with an open arrowhead for association, and a dashed line with an open arrowhead for dependency; every arrow is labelled with its relationship. SyncResult is declared inside SleepSyncManager and drawn with its nested name; SleepRecord is the sleep_records row model carried inside Synced rather than a drawn class, and RawSleepSegment, AggregatedSleep, and SleepScores are intermediate shapes folded into the written row. With no screens of its own, the diagram draws no activity or fragment and no MainActivity host; the two workers run headless under WorkManager.

    Classes:

    - SleepSyncManager

      Stereotype: `<<Utility>>`

      Role: The sync pipeline for one session date: Health Connect availability and permission guards, wake-up anchor windowing, stage parsing, aggregation, heart rate reading, baseline lookup, scoring, and an idempotent upsert. The anchor attributes any sleep session ending between 4:00 AM and 4:00 PM the following day to the session date and flags the row partial while that window is still open; fetching starts at session-date noon because Health Connect filters records by start time. The upsert reuses the existing row's id for the user and date so the 9:00 am pass and the 5:00 pm pass converge on one row, the bedtime snapshot is first-write-wins from the profile, the XP payout is frozen at first computation so finalization cannot reprice the night, the first write appends a sleep_insert log entry nested under the caller's check id, and the NoData path writes nothing while filling a missing bedtime stamp.

      Methods:

      - `+ isHealthConnectAvailable(context: Context): Boolean`
      - `+ getWakeUpAnchorWindow(sessionDate: LocalDate): Pair<Instant, Instant>`
      - `+ isAnchorWindowClosed(sessionDate: LocalDate): Boolean`
      - `+ syncSessionDate(userId: String, sessionDate: LocalDate, hrBaseline: Double?, logParentId: String?): SyncResult`
      - `+ aggregateSegments(segments: List<RawSleepSegment>): AggregatedSleep?`

    - SyncResult (nested in SleepSyncManager)

      Stereotype: `<<sealed class>>`

      Members: Synced(record, isPartial), NoData, PermissionDenied, HealthConnectUnavailable, Failed(error).

    - MorningSyncWorker

      Stereotype: `<<CoroutineWorker>>`

      Role: The provisional pass, scheduled from NoctraApplication as unique periodic work every 24 hours with an initial delay to 9:00 AM. doWork reads the signed-in user, opens the 9:00 am app_log check entry, and syncs yesterday's session date while the wake-up anchor window is still open, so the row lands with is_partial_data set for the morning recap to show. Synced, NoData, PermissionDenied, and HealthConnectUnavailable all complete; only Failed returns retry so WorkManager applies backoff.

      Attributes:

      - `- sleepSyncManager: SleepSyncManager`

      Methods:

      - `+ doWork(): Result`

    - SleepFinalizationWorker

      Stereotype: `<<CoroutineWorker>>`

      Role: The finalization pass, scheduled from NoctraApplication as unique periodic work every 24 hours with an initial delay to 5:00 PM, after the 4:00 PM anchor close. It re-syncs yesterday's session date, overwrites the provisional row in place under the same id while clearing the partial flag, opens the 5:00 pm app_log check entry, and maps the results exactly as MorningSyncWorker does.

      Attributes:

      - `- sleepSyncManager: SleepSyncManager`

      Methods:

      - `+ doWork(): Result`

    - HrBaselineUseCase

      Stereotype: `<<Use Case>>`

      Role: Learns the user's sleeping heart rate baseline as a rolling median of the last seven nights that carry an average heart rate, strictly before the night being scored, so a night can never influence its own baseline and an outlier night cannot drag the median. It activates from a single prior night and returns null while no history exists or the history read fails, in which case the night scores without heart rate and the composite redistributes the weight; the value used is snapshotted into sleep_records.hr_baseline_at_scoring so the score stays auditable against the baseline in force at the time.

      Methods:

      - `+ computeBaseline(userId: String, beforeDate: LocalDate): Double?`

    - SleepQualityProcessingUseCase

      Stereotype: `<<Use Case>>`

      Role: Scores one night from the aggregated duration, the optional average heart rate, the optional movement count, and the baseline. The three sub-scores combine into the composite with the 50, 30, and 20 percent weights; a missing signal is dropped and its weight redistributed across the remaining components rather than assumed perfect, heart rate scores as deviation from the personal baseline, and movement exists only for devices that exported granular stages.

      Methods:

      - `+ calculateScores(durationMinutes: Int, avgHeartRate: Double?, movementCount: Int?, hrBaseline: Double?): SleepScores`

    - SleepRecordRepository

      Stereotype: `<<Repository>>`

      Role: Owns sleep_records. getRecordsInRange backs the sync's existing-row lookup, the NoData stamp check, the HR baseline history, and the analytics windows; getSleepRecordForDate and getMostRecentRecord with its getLatestSleepRecord alias return single rows; getEarliestSessionDate returns the first recorded night so analytics windows anchor to when tracking started. insertRecord upserts on id, which is what makes the provisional and finalization passes idempotent, stampTargetBedtime fills only the bedtime column, and getUnsettledRecords with markXpSettled drive the morning XP settlement (Section 2.2).

      Methods:

      - `+ getRecordsInRange(userId: String, startDate: String, endDate: String): List<SleepRecord>`
      - `+ getSleepRecordForDate(userId: String, date: String): SleepRecord?`
      - `+ getMostRecentRecord(userId: String): SleepRecord?`
      - `+ getLatestSleepRecord(userId: String): SleepRecord?`
      - `+ getEarliestSessionDate(userId: String): String?`
      - `+ insertRecord(record: SleepRecord)`
      - `+ stampTargetBedtime(userId: String, sessionDate: String, bedtime: String)`
      - `+ getUnsettledRecords(userId: String): List<SleepRecord>`
      - `+ markXpSettled(userId: String, sessionDate: String)`

    - Health Connect framework

      Stereotype: `<<external>>`

      Role: The Android Health Connect framework reached through HealthConnectClient and PermissionController. External to the app's class model; drawn as a boundary box. The pipeline reads sleep session and heart rate records through it behind the permission guard, and the availability gate reads the module's SDK status.

      Methods used here:

      - `getSdkStatus()`, `getOrCreate(context)`, `readRecords(request)`, `getGrantedPermissions()`

    - Supabase PostgREST client

      Stereotype: `<<external>>`

      Role: Supabase PostgREST API reached through SupabaseClient.from(table) by the repositories. External to the app's class model; drawn as a boundary box.

      Methods used here:

      - `from("sleep_records")`, `select()`, `upsert()`, `update()`

    - HealthConnectPermissionHelper (cross-reference Sections 1.2 and 1.3)

      Stereotype: `<<object>>`

      Role: The single source of truth for Health Connect availability and permission state. For this transaction, isAvailable gates the pipeline before any read, getGrantedPermissions with hasSleepPermission and hasHeartRatePermission run the guard that treats sleep access as mandatory and heart rate as optional, and logDiagnostics writes the availability line when Health Connect is unavailable. The remaining methods belong to Sections 1.2 and 1.3.

      Methods:

      - `+ isAvailable(context: Context): Boolean`
      - `+ logDiagnostics(context: Context)`
      - `+ getGrantedPermissions(client: HealthConnectClient): Set<String>`
      - `+ hasSleepPermission(granted: Set<String>): Boolean`
      - `+ hasHeartRatePermission(granted: Set<String>): Boolean`

    - AppLogRepository (cross-reference Sections 1.1 and 1.2)

      Stereotype: `<<Repository>>`

      Role: Appends rows to the app_log admin feed. For this transaction, logCheck opens the 9:00 am and 5:00 pm check entries the two workers run under, log appends the sleep_insert entry for a first write nested beneath that check id, and prettyDate formats its date line. The remaining methods belong to Sections 1.1 and 1.2.

      Methods:

      - `+ log(userId: String, runType: String, eventDetail: String, details: JsonObject?, parentId: String?): String?`
      - `+ logCheck(userId: String, trigger: String): String?`
      - `+ prettyDate(iso: String): String`

    - UserProfileRepository (cross-reference Sections 1.1 and 1.2)

      Stereotype: `<<Repository>>`

      Role: Owns user_profiles. For this transaction, getOrCreateProfile supplies target bedtime for the written row's first-write-wins snapshot and the bedtime stamp filled when a pass finds no data. The remaining methods belong to Sections 1.1 and 1.2.

      Methods:

      - `+ getOrCreateProfile(userId: String): UserProfile`

    Not included: NoctraApplication installs both passes as unique periodic work at startup (Section 2.6), and UserSession supplies the signed-in user id each worker reads (Section 1.1). CompanionViewModel runs the same pipeline inline on the first open of the day (Section 2.2) and ReconciliationAuditUseCase invokes it while repairing a gap (Section 4.2); both appear from their own transactions.

    Relationships:

    - `MorningSyncWorker → SleepSyncManager`: composition (filled diamond at MorningSyncWorker), owns. doWork hands yesterday's session date to the worker's own pipeline instance and maps the returned result to WorkManager's success or retry.
    - `SleepFinalizationWorker → SleepSyncManager`: composition (filled diamond at SleepFinalizationWorker), owns. The 5:00 pm pass runs the same pipeline after the anchor window has closed.
    - `MorningSyncWorker → AppLogRepository`: dependency (dashed open arrow), invokes. logCheck opens the 9:00 am check entry whose id nests the sleep row written beneath it.
    - `SleepFinalizationWorker → AppLogRepository`: dependency (dashed open arrow), invokes. logCheck opens the 5:00 pm check entry for the finalized write.
    - `MorningSyncWorker → SyncResult`: dependency (dashed open arrow), branches on. Synced, NoData, PermissionDenied, and HealthConnectUnavailable complete; only Failed returns retry so WorkManager applies backoff.
    - `SleepFinalizationWorker → SyncResult`: dependency (dashed open arrow), branches on. The same four outcomes complete, and Failed retries after the overwrite window.
    - `SleepSyncManager → SyncResult`: association (solid open arrow), returns. syncSessionDate's sealed result carries the persisted row and its partial flag, or the reason the pass stopped.
    - `SleepSyncManager → HealthConnectPermissionHelper`: dependency (dashed open arrow), invokes. The availability gate runs through isAvailable before any read, getGrantedPermissions with the two membership checks enforces the mandatory sleep grant, and logDiagnostics writes the availability line when Health Connect is unavailable.
    - `SleepSyncManager → Health Connect framework`: dependency (dashed open arrow), invokes. getOrCreate resolves the client, and readRecords pulls sleep sessions from the session-date noon to the anchor end and heart rate samples over the aggregated interval, with a plus or minus 12 hour sweep only to diagnose empty reads.
    - `HealthConnectPermissionHelper → Health Connect framework`: dependency (dashed open arrow), invokes. isAvailable and logDiagnostics read the module's SDK status, and getGrantedPermissions reads the permission controller's grant set through the client the pipeline passes in.
    - `SleepSyncManager → SleepRecordRepository`: dependency (dashed open arrow), invokes. The same-day range reads that find the existing row for the id-reusing upsert and check for a bedtime stamp, insertRecord for the write, and stampTargetBedtime on the NoData path.
    - `SleepSyncManager → SleepQualityProcessingUseCase`: dependency (dashed open arrow), invokes. calculateScores turns the aggregated night, the heart rate, and the baseline into the four scores copied onto the row.
    - `SleepSyncManager → HrBaselineUseCase`: dependency (dashed open arrow), invokes. computeBaseline supplies the rolling median when the night has heart rate, unless the caller passes an explicit override.
    - `SleepSyncManager → UserProfileRepository`: dependency (dashed open arrow), invokes. getOrCreateProfile supplies target bedtime for the first-write-wins snapshot and the NoData stamp fallback.
    - `SleepSyncManager → AppLogRepository`: dependency (dashed open arrow), invokes. log appends the sleep_insert entry when a first write creates the row, nested under the worker's check id, with prettyDate formatting its date line.
    - `HrBaselineUseCase → SleepRecordRepository`: dependency (dashed open arrow), invokes. getRecordsInRange returns the prior nights whose heart rate averages form the median.
    - `SleepRecordRepository → Supabase PostgREST client`: dependency (dashed open arrow), invokes. select reads sleep_records by range and date, upsert writes on id, and update fills the bedtime stamp and the settled flag.

  - Sequence Diagram

    Summary: Two flows cover this transaction: the provisional morning pass at 9:00 am and the finalization pass at 5:00 pm, where the same pipeline re-runs after the anchor window closes. The transaction runs headlessly with no screen of its own, so no actor participant appears. Participants are listed in left-to-right order, and each flow draws only the subset its steps use. Solid arrows are calls, dashed arrows are returns; bracketed text marks a branch condition.

    Participants (left to right): MorningSyncWorker, SleepFinalizationWorker, SleepSyncManager, HealthConnectPermissionHelper, Health Connect framework, HrBaselineUseCase, SleepQualityProcessingUseCase, SleepRecordRepository, UserProfileRepository, AppLogRepository, Supabase PostgREST client.

    Flow 1: Provisional morning pass

    1. MorningSyncWorker → MorningSyncWorker: WorkManager runs doWork() at the 9:00 am scheduled time while the anchor window for yesterday's session date is still open.
    2. MorningSyncWorker → MorningSyncWorker: doWork() reads the signed-in user id.
    Branch, no signed-in user: MorningSyncWorker completes without a check entry or a sync.
    3. MorningSyncWorker → AppLogRepository: logCheck(userId, 9:00 am) opens the morning check entry and returns its id as the log parent.
    4. AppLogRepository → Supabase PostgREST client: insert() writes the checker row carrying the 9:00 am trigger.
    5. MorningSyncWorker → SleepSyncManager: syncSessionDate(userId, yesterday, null, checkId) hands over yesterday's session date with the check id as the log parent.
    6. SleepSyncManager → HealthConnectPermissionHelper: isAvailable(context) gates the pass before any read.
    Branch, Health Connect unavailable: isAvailable() resolves false, logDiagnostics() writes the availability line, and MorningSyncWorker completes on the HealthConnectUnavailable result.
    7. SleepSyncManager → Health Connect framework: getOrCreate(context) provides the client.
    8. SleepSyncManager → HealthConnectPermissionHelper: getGrantedPermissions(client), hasSleepPermission(granted), and hasHeartRatePermission(granted) read the grant set.
    Branch, sleep permission missing: hasSleepPermission() fails and syncSessionDate returns PermissionDenied as a quiet no-op that MorningSyncWorker completes on; a missing heart rate grant only nulls heart rate for the night.
    9. SleepSyncManager → Health Connect framework: readRecords() pulls sleep sessions from session-date noon to the anchor end because Health Connect filters by start time, and sessions ending between 4:00 am and 4:00 pm the following day attribute to the session date.
    10. SleepSyncManager → SleepSyncManager: each session parses to onset, wake, and duration from sleep-type stages including UNKNOWN, movement counts from wake-family stages only when the device exported granular stages, and main sleep plus naps aggregate into one night.
    Branch, no valid night: with no sessions or nothing to aggregate, syncSessionDate returns NoData, writes no row, and fills a missing bedtime stamp on an existing row through SleepRecordRepository.
    11. SleepSyncManager → Health Connect framework: readRecords() reads heart rate over the aggregated interval when heart rate is granted; a failed or empty read returns null and never sinks the night, and the plus or minus 12 hour sweep runs only to diagnose an empty read.
    12. SleepSyncManager → HrBaselineUseCase: computeBaseline(userId, sessionDate) resolves the rolling median of the prior nights with heart rate for this night.
    Branch, no heart rate history: computeBaseline resolves null and SleepQualityProcessingUseCase scores the night without heart rate while redistributing the weight.
    13. SleepSyncManager → SleepQualityProcessingUseCase: calculateScores(duration, avgHeartRate, movement, baseline) returns the four scores combined at the 50, 30, and 20 percent weights.
    14. SleepSyncManager → SleepRecordRepository: getRecordsInRange(userId, date, date) returns the existing row whose id the upsert reuses.
    15. SleepSyncManager → UserProfileRepository: getOrCreateProfile(userId) returns the target bedtime for the first-write-wins snapshot.
    16. SleepSyncManager → SleepSyncManager: the record assembles under the existing row's id when one exists, with the bedtime snapshot first-write-wins, the XP payout frozen at first computation, and the partial flag set while the anchor window is still open.
    17. SleepSyncManager → SleepRecordRepository: insertRecord(record) upserts the night's row.
    18. SleepRecordRepository → Supabase PostgREST client: upsert() writes the sleep_records row on id.
    Branch, not a first write: the pass updated an existing row and appends no sleep_insert entry.
    19. SleepSyncManager → AppLogRepository: log() appends the sleep_insert entry nested under the morning check id.
    20. AppLogRepository → Supabase PostgREST client: insert() writes the sleep_insert row beneath the check id.
    21. SleepSyncManager → MorningSyncWorker: syncSessionDate returns Synced with the persisted row while the row is still partial.
    22. MorningSyncWorker → MorningSyncWorker: doWork() maps the result to Result.success().
    Branch, sync failed: any exception returns Failed and MorningSyncWorker maps it to retry so WorkManager applies backoff.

    Flow 2: Finalization pass

    1. SleepFinalizationWorker → SleepFinalizationWorker: WorkManager runs doWork() at the 5:00 pm scheduled time, after the 4:00 pm anchor close for yesterday's session date.
    2. SleepFinalizationWorker → SleepFinalizationWorker: doWork() reads the signed-in user id.
    Branch, no signed-in user: SleepFinalizationWorker completes without a check entry or a sync.
    3. SleepFinalizationWorker → AppLogRepository: logCheck(userId, 5:00 pm) opens the finalization check entry and returns its id as the log parent.
    4. AppLogRepository → Supabase PostgREST client: insert() writes the checker row carrying the 5:00 pm trigger.
    5. SleepFinalizationWorker → SleepSyncManager: syncSessionDate(userId, yesterday, null, checkId) re-runs the guards, reads, baseline, scoring, and row lookups as in Flow 1 steps 6 to 15.
    Branch, pass stops early: the availability, permission, and no-data outcomes from Flow 1 return without a write and reach the same result mapping.
    6. SleepSyncManager → SleepSyncManager: the closed anchor window makes is_partial_data false while the reused id, the bedtime snapshot, and the frozen XP payout carry forward from the first write.
    7. SleepSyncManager → SleepRecordRepository: insertRecord(record) overwrites the provisional row in place under the same id.
    8. SleepRecordRepository → Supabase PostgREST client: upsert() writes the finalized sleep_records row on id.
    Branch, not a first write: the pass updated the provisional row and appends no sleep_insert entry.
    9. SleepSyncManager → AppLogRepository: log() appends the sleep_insert entry nested under the finalization check id.
    10. AppLogRepository → Supabase PostgREST client: insert() writes the sleep_insert row beneath the check id.
    11. SleepSyncManager → SleepFinalizationWorker: syncSessionDate returns Synced with the finalized row and its partial flag cleared.
    12. SleepFinalizationWorker → SleepFinalizationWorker: doWork() maps the result to Result.success() exactly as the morning pass does.
    Branch, sync failed: any exception returns Failed and SleepFinalizationWorker maps it to retry so WorkManager applies backoff.

- Data Design

  - ERD or Schema

    Diagram Title: ERD - Module 3.1: Health Connect Integration and Sleep Data Retrieval

    <table>
      <tr>
        <th colspan="3">sleep_records</th>
      </tr>
      <tr>
        <td>PK</td>
        <td>id</td>
        <td>UUID</td>
      </tr>
      <tr>
        <td>FK</td>
        <td>user_id</td>
        <td>TEXT</td>
      </tr>
      <tr>
        <td></td>
        <td>session_date</td>
        <td>DATE</td>
      </tr>
      <tr>
        <td></td>
        <td>sleep_onset_time</td>
        <td>TIMESTAMP</td>
      </tr>
      <tr>
        <td></td>
        <td>wake_time</td>
        <td>TIMESTAMP</td>
      </tr>
      <tr>
        <td></td>
        <td>sleep_duration_minutes</td>
        <td>INTEGER</td>
      </tr>
      <tr>
        <td></td>
        <td>avg_heart_rate_bpm</td>
        <td>NUMERIC</td>
      </tr>
      <tr>
        <td></td>
        <td>movement_event_count</td>
        <td>INTEGER</td>
      </tr>
      <tr>
        <td></td>
        <td>hr_baseline_at_scoring</td>
        <td>NUMERIC</td>
      </tr>
      <tr>
        <td></td>
        <td>duration_score</td>
        <td>INTEGER</td>
      </tr>
      <tr>
        <td></td>
        <td>heart_rate_score</td>
        <td>INTEGER (nullable)</td>
      </tr>
      <tr>
        <td></td>
        <td>movement_score</td>
        <td>INTEGER (nullable)</td>
      </tr>
      <tr>
        <td></td>
        <td>composite_score</td>
        <td>INTEGER</td>
      </tr>
      <tr>
        <td></td>
        <td>is_partial_data</td>
        <td>BOOLEAN</td>
      </tr>
      <tr>
        <td></td>
        <td>data_capture_success</td>
        <td>BOOLEAN</td>
      </tr>
      <tr>
        <td></td>
        <td>target_bedtime</td>
        <td>TEXT (nullable)</td>
      </tr>
      <tr>
        <td></td>
        <td>xp_accrued</td>
        <td>INTEGER</td>
      </tr>
      <tr>
        <td></td>
        <td>xp_settled</td>
        <td>BOOLEAN</td>
      </tr>
    </table>

    Notes:

    - `user_profiles` is read here for the profile bedtime snapshot and written nowhere in this transaction; the full table is owned by Section 1.1.

    - `app_log` receives the 9:00 am and 5:00 pm check entries the two workers open and the `sleep_insert` entry a first write appends beneath the check entry; the inline first-open sync (Section 2.2) appends the same entry with no parent.

    - One row per user and session date in practice: the sync reads the existing row and reuses its id, so the 9:00 AM provisional pass and the 5:00 PM finalization overwrite the same row instead of inserting a second one.

    - A night with no sleep data writes no row at all; the legacy `data_capture_success` column is retained and is true on every row the current pipeline produces.

    - `is_partial_data` marks the provisional pass while the wake-up anchor window is still open; finalization clears it after 4:00 PM.

    - `xp_accrued` is frozen at first computation (160 at a composite of 75 and above, 80 at 50 to 74, minus 100 below 50) and settles through the morning recap (Section 2.2); a later finalization never reprices the night.

    - `target_bedtime` is a first-write-wins snapshot of the profile bedtime at sync time; a null on pre-feature rows falls back to the current profile bedtime when judging.

    - `hr_baseline_at_scoring` snapshots the baseline in force, and `heart_rate_score` or `movement_score` is null when that signal was unavailable, with the composite redistributing the weight.

    ---

    Description of Relationships

    - **`user_profiles` to `sleep_records` (One-to-Many / Zero-or-Many):**
      - A solid line connects `user_profiles.user_id` to `sleep_records.user_id`.

      - A profile accumulates one nightly row per tracked session, and a row is written only when Health Connect returned sleep data for that night.

      - Every row maps back to an existing user account, and the analytics, audit, and baseline reads all resolve through this link.

## Module 4 - Routine Auditing & Analytics

### 4.1 Personal Analytics Dashboard

- User Interface Design

<!-- UI Mockups -->

  Mockup scope: Analytics screen (populated, first-load spinner, offline placeholder with retry, trend placeholder before the fourteen-day unlock, Last Night with data and no-data states, insight available and insufficient states, and the FR-3.1 sync-state variants of the Last Night panel — Synced, NoData, Failed, each also with its syncing-disabled button, plus Permission Denied, Health Connect not installed, and Health Connect unsupported). FR-3.2 adds the one-sync-in-flight guard: two rapid Sync taps produce exactly one request, and the pill stays disabled "Syncing…" until the first resolves.

- Front-end component(s)

  - AnalyticsDashboardFragment

    - The root screen of the Progress tab and the only host of this transaction's views. A pure render layer over a single AnalyticsUiState StateFlow: on each emission it writes the real date range labels, dims navigation controls that would move out of range, rebuilds all seven-day charts from the same seven real dates so their axes align, fills the Last Night panel, maps the insight outcome to its locked sentence, and toggles the offline placeholder. A single loading spinner shows only during the very first resolve; later window shifts reuse the already-loaded snapshot. Offline swaps the content for a placeholder whose retry button enters a progress state while the ViewModel re-fetches, and a reconnect re-runs automatically. Section order: seven-day sleep quality line, completion cells, bedtime pairs, variability caption, thirty-day trend with its own controls, Last Night panel, Today's Insight. Also owns the scroll-to-top button.

    - Type: Fragment (Kotlin)

  - Seven-day sleep quality line

    - An MPAndroidChart LineChart configured by SleepQualityChartConfig. Plots the window's composite scores on a 0 to 100 axis with real per-day date labels shared with the other two charts in the block; the chart takes no taps. Missing nights are structural gaps: the config emits one dataset per contiguous run of scores so the line never connects across a gap and never substitutes a zero, and an all-empty window shows a plain no-data message instead of a chart.

    - Type: MPAndroidChart LineChart configured by a helper object (Kotlin)

  - RoutineCompletionRowView

    - Renders the seven completion cells for the same seven dates. Each cell maps a DayStatus: COMPLETED filled, MISSED pink, PENDING yellow for tonight that has not been judged yet or a row still awaiting its verdict, and UPCOMING as an empty slot with a faint date label for nights that have not happened. The row consumes no touches, and it starts at the window's first date so it lines up with the charts beside it.

    - Type: Custom View (Kotlin)

  - BedtimeAdherenceChartView

    - Renders the bedtime pairs: for each night a grey hollow marker at the target bedtime, a filled marker at the actual sleep onset when a record exists, and a connector whose length tracks the delay. Filled marker colour encodes the classification: green ADHERENT (on time or up to 30 minutes late, early sleep counts as on time), orange SLIGHT_DELAY (31 to 60 minutes), red SIGNIFICANT_DELAY (over 60 minutes); nights without an onset show only the target marker. Each night judges against its own stamped bedtime when present and the live profile target otherwise, and the hour label under a night renders only when that night has a row (stamped value or live target) and stays blank when it does not. Read-only.

    - Type: Custom View (Kotlin)

  - Variability caption

    - A single line stating the standard deviation of the week's bedtime deviations in whole minutes. Hidden entirely when fewer than two nights carry data, so no figure is ever fabricated.

    - Type: TextView bound in the screen layout (XML)

  - SleepTrendChartView

    - The thirty-day trend section: its own previous and next controls moving seven days per tap with a real date range label, and a chart rendering the thirty daily scores plus the trailing-seven-day average line (drawn only for windows with at least four scored nights) under first, middle, and last date labels. Until the account has fourteen days of history since its first recorded night the chart is replaced by a placeholder and its controls are disabled; the gate asks about total history, not the current window.

    - Type: Custom View (Kotlin)

  - Last Night panel

    - A read-only block bound to plain views in the analytics layout; there is no dedicated card class. It always shows yesterday's row regardless of the window controls: session date, composite score in a fixed colour, quality label (Good at 75 and above, Moderate at 50 to 74, Poor below 50), duration, sleep onset in local time, average heart rate, and restlessness (Low at 10 or fewer movement events, Moderate at 30 or fewer, High above 30). When no row exists it hides the score and the stats and shows an honest no-data message instead of placeholder numbers.

    - FR-3.1: the panel also carries the most recent sync outcome together with its remedy, shown with the state and never gated behind a tap. The sync-state block is built once in the Fragment (a burst of emissions can never duplicate views) and mutated in place: a muted, centered "Last synced: Today, h:mm a" stamp for Synced; the bold heading "No sleep data found for last night." with the muted body "Sleep score and XP aren't available yet. Open your companion app to sync." and the "Still nothing? Troubleshooting guide." link for NoData; one muted paragraph with an Open Health Connect Settings pill for Permission Denied; "isn't installed" with an Install Health Connect pill on Android 13+ and "isn't supported" with no button below that (a button that cannot install anything would lie); and "Sync failed." with a Retry pill carrying the refresh glyph for Failed. While a sync runs, the Sync and Retry pills become the disabled lavender "Syncing…" state with a gray spinner glyph. The three data-unavailable outcomes hide score, stats, and illustration and stand the message up in a tall centered block with the button at the card's bottom; Failed keeps the score when the record already exists. The illustration remains only before the first sync resolves, so the card is never an empty area.

    - FR-3.2: the dashboard Sync control carries an in-flight guard — two rapid taps produce exactly one sync request, no duplicate upsert. While `refresh()` is in flight, the Sync/Retry pill is disabled "Syncing…"; when it resolves, the pill returns to its outcome-correct label (Sync, Retry, Open Health Connect Settings, Install Health Connect, or no button for an unsupported device).

    - FR-4.4: no-data nights stay honest in analytics. A night with no sleep
      record is `NO_DATA` — never coerced into a pass or a fail, never given a
      fabricated or defaulted score. `NO_DATA` nights are excluded from the
      routine-completion vs non-completion insight comparison, and the
      seven-night adherence chart renders them as a distinct absence, not as a
      zero-length bar or a pass. The composite score is never computed for a
      night with no sleep record.

    - Type: Views bound in the screen layout (XML), with the sync-state block built by the Fragment (Kotlin)

  - SyncStateUi

    - The single source for FR-3.1's sync-state wording and remedies: the fixed message per SyncResult outcome, the bold NoData heading, the muted-plus-purple troubleshooting spannable, the "Last synced" stamp, the remedy button label with its glyph (null meaning "no button" for the unsupported-device outcome), the installed-vs-unsupported Health Connect check (Android 13+, deliberately no package query), and the flags telling a surface which outcomes replace the score. The Progress dashboard and the morning recap both render from it, which makes the "remedy renders identically on both surfaces" acceptance criterion structural rather than a convention.

    - FR-3.2: the dashboard Sync control carries an in-flight guard — two rapid taps produce exactly one sync request, no duplicate upsert. While `refresh()` is in flight, the Sync/Retry pill is disabled "Syncing…"; when it resolves, the pill returns to its outcome-correct label.

    - Type: Kotlin object

  - Today's Insight panel

    - A text block showing the InsightGenerationUseCase outcome for the trailing thirty days ending today, independent of the window controls. The Fragment maps BETTER, WORSE, SIMILAR, and insufficient-data outcomes to their locked sentences in strings.xml; insufficient data renders dimmed rather than blank, and a pending first load renders nothing.

    - Type: TextView bound in the screen layout (XML)

  - Scroll-to-top button

    - An image button that slides into view once the user scrolls past the middle of the content's scroll travel, slides back out near the top, and smooth-scrolls to the top on tap. The threshold is relative to the actual scroll travel, so the button can never become unreachable on short content.

    - Type: ImageView bound in the screen layout (XML), animated by the Fragment

- Back-end component(s)
  - AnalyticsViewModel

    - An AndroidViewModel scoped to AnalyticsDashboardFragment. Holds a single AnalyticsUiState StateFlow covering the load flags, offline state, firstDataDate, the detail window (start, scores, completion statuses, onsets, per-night target stamps, variability), the trend window (start, points, averages), the insight result, the last-night row, the profile target bedtime, and — FR-3.1 — the most recent sync outcome for last night (the existing SyncResult sealed class; no new data structure). — FR-3.2 — `refresh()` carries an in-flight guard (`syncInFlight`): two rapid taps produce exactly one sync request, no duplicate upsert; the guard resets in a `finally` block so a second tap is never lost. The two windows run on separate clocks: shiftDetail moves one day per tap and shiftTrend seven days, each clamped between firstDataDate and today. The first load resolves firstDataDate as the earliest of the first sleep record and the first routine session, falling back to the profile's created date when no data exists yet, and opens both windows ending today. refresh runs its reads concurrently (detail sleep rows, detail sessions, trend sleep rows, trailing-thirty-day insight rows and sessions, yesterday's row, the profile, and the Health Connect sync of last night, whose SyncResult is the outcome the sync-state block surfaces) and reshapes them: one score per day with nulls where rows are missing, completion statuses that mirror the auditor (future nights UPCOMING, today or a PENDING row PENDING, past nights without a row MISSED, COMPLETED sticky, any other stored status MISSED), onsets paired with per-night stamped bedtimes falling back to the live profile target, the standard deviation of the week's bedtime deviations, and trailing-seven-day trend averages (at least four scored nights, gaps shrink the divisor rather than zero-fill). The trend gate counts total history: fourteen days since firstDataDate. ConnectivityMonitor drives the offline flag, and a reconnect re-runs the refresh automatically. The screen performs no writes.

    - Type: ViewModel (Kotlin)

  - BedtimeAdherenceCalculator

    - A pure Use Case that classifies one night against one target bedtime and returns the date, the classification, and the delay in minutes. Classification:

      - NO_DATA when the night has no target bedtime or no sleep onset

      - ADHERENT when the delay is at most 30 minutes; a negative delay (the user fell asleep early) also counts as ADHERENT

      - SLIGHT_DELAY when the delay is over 30 minutes and at most 60

      - SIGNIFICANT_DELAY when the delay exceeds 60 minutes

      The target instant resolves by hour: targets of 8:00 PM or later sit on the session date itself and earlier targets sit on the following day, so a 1:00 AM target judges the evening that preceded it.

    - Type: Use Case class (Kotlin)

  - InsightGenerationUseCase

    - A pure Use Case that compares sleep quality on nights where the routine was completed against nights where it was not, over the trailing thirty days ending today. Pending nights are excluded from both groups, and both groups need at least three scored nights. The result carries an outcome plus the absolute point difference and never a finished sentence, because a Use Case holds no Android dependency; the Fragment maps it to the locked copy in strings.xml. Outcomes: BETTER when the completion-group average leads by five points or more, WORSE when it trails by five or more, SIMILAR for any smaller gap (a verdict needs a clear difference), and InsufficientData when either group is too thin.

    - Type: Use Case class (Kotlin)

  - Repository read paths

    - The screen reads through existing repositories and adds no tables of its own: SleepRecordRepository.getRecordsInRange for the detail, trend, and insight windows; SleepRecordRepository.getSleepRecordForDate for the last-night row; SleepRecordRepository.getEarliestSessionDate and RoutineSessionRepository.getEarliestSessionDate for the anchor; RoutineSessionRepository.getSessionsInRange for completion and insight sessions; and UserProfileRepository.getOrCreateProfile for the target bedtime and anchor fallback. NetworkObserver.checkNow gates each load and refresh before any request, and ConnectivityMonitor.isOnline flips the screen offline on a disconnect and re-runs the load on a reconnect.

    - Type: Repository reads and platform observers (Kotlin)

- Object-Oriented Components

  - Class Diagram

    Summary: The diagram covers the Analytics dashboard as a single read path over data other transactions wrote: AnalyticsDashboardFragment renders one AnalyticsUiState and drives AnalyticsViewModel, which resolves the anchor as the earliest recorded night, opens both windows ending today, runs seven reads concurrently against SleepRecordRepository, RoutineSessionRepository, and UserProfileRepository, reshapes them into the per-day arrays the screen renders, and folds in the insight verdict from InsightGenerationUseCase; the fragment maps each emission onto the seven-day line through SleepQualityChartConfig and onto the completion and pair charts through the custom views, classifies the seven nights for the pair chart through BedtimeAdherenceCalculator, fills the Last Night panel from the state's row, and maps the insight outcome to its locked sentence. NetworkObserver gates each load, ConnectivityMonitor flips the offline placeholder and retries on reconnect, and the screen performs no writes of any kind.

    Boxes list the stereotype, the attributes a diagram should show, and the methods the flows below call; the data classes list their attributes. Relationships use standard UML notation: a filled diamond at the owner end for composition, a solid line with an open arrowhead for association, and a dashed line with an open arrowhead for dependency; every arrow is labelled with its relationship. AnalyticsDashboardFragment is a destination of the main_graph that MainActivity hosts, and AnalyticsUiState is a file-level type declared alongside AnalyticsViewModel. The types folded into the state or carried locally are not drawn: SleepRecord (Section 3.1), InsightGenerationUseCase.Result with its Outcome values, BedtimeAdherenceCalculator.NightAdherence with the Adherence bands, and the nested RoutineCompletionRowView.DayStatus (COMPLETED, MISSED, PENDING, UPCOMING), whose values the list carries. The MPAndroidChart LineChart and the plain layout views the fragment resolves by id belong to the screen layout rather than the class model.

    Classes:

    - AnalyticsDashboardFragment

      Stereotype: `<<Fragment>>`

      Role: The root screen of the Progress tab and the only host of this transaction's views. onViewCreated resolves every view by id, wires the four range arrows to shiftDetail and shiftTrend, binds the seven-day line through SleepQualityChartConfig, and ends with one load call; the state collection then repaints on every emission: the first-load spinner shows only while loading before the first resolve, an offline state swaps the content for the placeholder whose retry button enters a progress state while retry runs, the range labels and the four arrow alphas follow the canShift predicates, all three detail charts receive the same seven real date labels so their axes align, the trend stays behind its placeholder until fourteen days of history exist, the Last Night panel fills from the row or shows the honest no-data branch, and the insight outcome maps to its locked sentence with insufficient data dimmed. setupScrollToTop parks the button past mid-scroll and smooth-scrolls to the top, and the private formatting helpers cover the locked range text, the shared date labels, the duration and onset text, the quality and restlessness labels, and the hour-only target labels.

      Attributes:

      - `- viewModel: AnalyticsViewModel`

      Methods:

      - `+ onViewCreated()`
      - `- setupScrollToTop(root: View)`
      - `- setupRetryButton(view: View)`

    - SleepQualityChartConfig

      Stereotype: `<<object>>`

      Role: The configuration and fill path for the seven-day MPAndroidChart LineChart. configure applies the locked axis, the faint gridlines at 0, 25, 50, 75, and 100, and the read-only touch settings once per chart instance; setData emits one dataset per contiguous run of scored nights so a missing night is structurally a gap the line can never bridge, pins all seven slots, and colours each dot by its score band. It fills the library chart rather than being a view itself.

      Methods:

      - `+ configure(chart: LineChart, context: Context)`
      - `+ setData(chart: LineChart, context: Context, scores: List<Int?>, labels: List<String>)`

    - RoutineCompletionRowView

      Stereotype: `<<Custom View>>`

      Role: The seven pill cells of the detail block. setData takes the completion statuses with the shared date labels and draws one cell per night: solid green for COMPLETED, solid pink for MISSED, solid yellow for PENDING, and an empty slot with a faint label for UPCOMING, so a night still in flight never reads as a failure. The view consumes no touches, and its nested DayStatus enum is the type the state carries rather than a drawn class.

      Methods:

      - `+ setData(statuses: List<DayStatus>, dateLabels: List<String>)`

    - BedtimeAdherenceChartView

      Stereotype: `<<Custom View>>`

      Role: The bedtime pair chart for the detail block. setData takes the seven classified nights with the shared date labels and the hour-only target labels; each night draws a hollow dashed ring at its target bedtime and, only when onset was recorded, a filled dot below it joined by a connector whose length grows with the delay, coloured by the adherence band, with the hour labels above and brackets joining runs of equal targets. A night with no data shows the ring alone, and a wholly rowless window shows only its caption. The view consumes no touches.

      Methods:

      - `+ setData(weekAdherence: List<BedtimeAdherenceCalculator.NightAdherence>, dateLabels: List<String>, targetLabels: List<String>)`

    - SleepTrendChartView

      Stereotype: `<<Custom View>>`

      Role: The thirty-day trend, hand-drawn on Canvas rather than with a chart library. setData takes the nightly points, the trailing-seven averages, and the first, middle, and last date labels; onDraw draws the axes, the average, the dots, and the three labels, both series break at the same gaps, and a missing night gets no dot rather than a zero. It consumes no touches.

      Methods:

      - `+ setData(points: List<Int?>, averages: List<Double?>, labels: List<String>)`

    - AnalyticsViewModel

      Stereotype: `<<ViewModel>>`

      Role: An AndroidViewModel scoped to AnalyticsDashboardFragment through viewModels(). It holds a single AnalyticsUiState StateFlow. load resolves firstDataDate as the earliest of the first sleep record and the first routine session, falling back to the profile's created date when no data exists yet, and opens both windows ending today clamped to the anchor; refresh gates on NetworkObserver.checkNow, runs seven reads concurrently (detail sleep rows, detail sessions, trend sleep rows, the trailing-thirty-day insight rows and sessions, yesterday's row, and the profile), and reshapes them into one score per day with nulls where rows are missing, completion statuses that mirror the auditor (future nights UPCOMING, today without a row or a PENDING row PENDING, past nights without a row MISSED, COMPLETED sticky, any other stored status MISSED), onsets paired with per-night stamped bedtimes falling back to the live profile target, the standard deviation of the week's bedtime deviations, and trailing-seven-day averages that need at least four scored nights with gaps shrinking the divisor rather than zero-filling; the trend gate counts total history at fourteen days since firstDataDate. The two windows run on separate clocks: shiftDetail moves one day per tap and shiftTrend seven days, each clamped between firstDataDate and today, and the four canShift predicates drive the arrows. The init block collects ConnectivityMonitor.isOnline: a disconnect flips the offline state on immediately and a reconnect while it shows retries the load. The screen performs no writes.

      Attributes:

      - `- sleepRepo: SleepRecordRepository`
      - `- sessionRepo: RoutineSessionRepository`
      - `- profileRepo: UserProfileRepository`
      - `- insightUseCase: InsightGenerationUseCase`
      - `- networkObserver: NetworkObserver`
      - `+ state: StateFlow<AnalyticsUiState>`

      Methods:

      - `+ load(context: Context)`
      - `+ retry(context: Context)`
      - `+ shiftDetail(days: Long)`
      - `+ shiftTrend(weeks: Long)`
      - `+ canShiftDetailBack(): Boolean`
      - `+ canShiftDetailForward(): Boolean`
      - `+ canShiftTrendBack(): Boolean`
      - `+ canShiftTrendForward(): Boolean`
      - `- refresh()`

    - AnalyticsUiState

      Stereotype: `<<data class>>`

      Attributes:

      - `+ hasLoaded: Boolean`
      - `+ isLoading: Boolean`
      - `+ isOffline: Boolean`
      - `+ firstDataDate: LocalDate`
      - `+ detailStart: LocalDate`
      - `+ detailScores: List<Int?>`
      - `+ detailCompletion: List<RoutineCompletionRowView.DayStatus>`
      - `+ detailOnsets: List<Instant?>`
      - `+ detailTargets: List<String?>`
      - `+ variabilitySd: Int?`
      - `+ trendStart: LocalDate`
      - `+ trendPoints: List<Int?>`
      - `+ trendAverages: List<Double?>`
      - `+ insightResult: InsightGenerationUseCase.Result?`
      - `+ lastNightRecord: SleepRecord?`
      - `+ targetBedtime: String?`
      - `+ hasEnoughForTrend: Boolean`

    - BedtimeAdherenceCalculator

      Stereotype: `<<Use Case>>`

      Role: Classifies one night against one target bedtime and returns the date, the band, and the delay in minutes. A night with no target or no onset is NO_DATA; a delay of at most 30 minutes is ADHERENT, which also covers falling asleep early; over 30 and up to 60 minutes is SLIGHT_DELAY; beyond 60 is SIGNIFICANT_DELAY. The target instant resolves by hour, with targets from 8:00 PM sitting on the session date itself and earlier targets on the following day, so a 1:00 AM target judges the evening that preceded it. The fragment calls it directly for each of the seven nights, and the nested NightAdherence and Adherence types travel into the pair chart rather than being drawn.

      Methods:

      - `+ classify(sessionDate: LocalDate, targetBedtime: LocalTime?, sleepOnsetTime: String?): NightAdherence`

    - InsightGenerationUseCase

      Stereotype: `<<Use Case>>`

      Role: Compares sleep quality on nights where the routine was completed against nights where it was not, over the trailing thirty days ending today. Pending nights are excluded from both groups and both groups need at least three scored nights; the completion-group average leading by five or more points is BETTER, trailing by five or more is WORSE, a smaller gap is SIMILAR, and either group too thin returns InsufficientData. It returns an outcome plus the absolute point difference and never a finished sentence, because a Use Case holds no Android dependency; the Fragment maps it to the locked copy in strings.xml.

      Methods:

      - `+ generate(sleepRecords: List<SleepRecord>, routineSessions: List<RoutineSession>): Result`

    - SleepRecordRepository (cross-reference Section 3.1)

      Stereotype: `<<Repository>>`

      Role: Owns sleep_records. For this transaction, getEarliestSessionDate contributes the anchor candidate, getRecordsInRange resolves the detail, trend, and insight windows, and getSleepRecordForDate supplies yesterday's row for the Last Night card. The remaining methods belong to Section 3.1.

      Methods:

      - `+ getRecordsInRange(userId: String, startDate: String, endDate: String): List<SleepRecord>`
      - `+ getSleepRecordForDate(userId: String, date: String): SleepRecord?`
      - `+ getEarliestSessionDate(userId: String): String?`

    - RoutineSessionRepository (cross-reference Section 2.1)

      Stereotype: `<<Repository>>`

      Role: Owns routine_sessions. For this transaction, getSessionsInRange resolves the completion statuses and supplies the insight's routine nights, and getEarliestSessionDate contributes the anchor candidate. The remaining methods belong to Section 2.1.

      Methods:

      - `+ getSessionsInRange(userId: String, startDate: String, endDate: String): List<RoutineSession>`
      - `+ getEarliestSessionDate(userId: String): String?`

    - UserProfileRepository (cross-reference Sections 1.1 and 1.2)

      Stereotype: `<<Repository>>`

      Role: Owns user_profiles. For this transaction, getOrCreateProfile supplies the target bedtime behind every night's fallback and the profile created date as the anchor when no data exists yet. The remaining methods belong to Sections 1.1 and 1.2.

      Methods:

      - `+ getOrCreateProfile(userId: String): UserProfile`

    - NetworkObserver (cross-reference Section 1.5)

      Stereotype: `<<Utility>>`

      Role: Point-in-time connectivity checks over ConnectivityManager. For this transaction, checkNow gates load and refresh before any request and re-checks in the failure path to keep or clear the offline flag. The remaining methods belong to Section 1.5.

      Methods:

      - `+ checkNow(): Boolean`

    - ConnectivityMonitor (cross-reference Section 1.5)

      Stereotype: `<<object>>`

      Role: The process-wide connectivity StateFlow. For this transaction, the ViewModel's init block collects isOnline: a disconnect flips the dashboard to the offline placeholder immediately, and a reconnect while it shows retries the load.

      Attributes:

      - `+ isOnline: StateFlow<Boolean>`

    Not included: UserSession supplies the signed-in user id (Section 1.1), and DbTime parses the stored PostgREST timestamps at incidental call sites in the ViewModel, the calculator, and the fragment. The screen performs no writes, so no repository write path is drawn.

    Relationships:

    - `AnalyticsDashboardFragment → AnalyticsViewModel`: dependency (dashed open arrow), observes and drives. viewModels binds the fragment-scoped instance, onViewCreated ends with one load call, the state collection repaints on every emission, the four range arrows call shiftDetail and shiftTrend, the canShift predicates dim them, and the offline retry calls retry.
    - `AnalyticsDashboardFragment → SleepQualityChartConfig`: dependency (dashed open arrow), invokes. configure applies the locked axis and read-only settings once per chart instance, and setData refills the line on every emission with the seven scores and the shared date labels.
    - `AnalyticsDashboardFragment → RoutineCompletionRowView`: composition (filled diamond at AnalyticsDashboardFragment), renders. setData receives the seven completion statuses with the same shared date labels, so the three detail charts align pixel for pixel.
    - `AnalyticsDashboardFragment → BedtimeAdherenceChartView`: composition (filled diamond at AnalyticsDashboardFragment), renders. setData receives the seven NightAdherence entries the fragment classifies locally, the shared date labels, and the hour-only target labels.
    - `AnalyticsDashboardFragment → SleepTrendChartView`: composition (filled diamond at AnalyticsDashboardFragment), renders. setData receives the trend points, the trailing averages, and three date labels once the fourteen-day gate opens, and the placeholder covers it until then.
    - `AnalyticsDashboardFragment → BedtimeAdherenceCalculator`: dependency (dashed open arrow), invokes. classify judges each of the seven nights against its own stamped bedtime with the live profile target as fallback, and the local instance's results feed the pair chart.
    - `AnalyticsViewModel → AnalyticsUiState`: association (solid open arrow), holds. The backing _state exposes state, which the fragment renders.
    - `AnalyticsViewModel → SleepRecordRepository`: dependency (dashed open arrow), invokes. getEarliestSessionDate contributes the anchor, getRecordsInRange resolves the detail, trend, and insight windows concurrently, and getSleepRecordForDate supplies yesterday's row for the Last Night card.
    - `AnalyticsViewModel → RoutineSessionRepository`: dependency (dashed open arrow), invokes. getSessionsInRange resolves the completion statuses and the insight's routine nights, and getEarliestSessionDate contributes the anchor.
    - `AnalyticsViewModel → UserProfileRepository`: dependency (dashed open arrow), invokes. getOrCreateProfile supplies the target bedtime behind every night's fallback and the profile created date as the anchor when no data exists yet.
    - `AnalyticsViewModel → InsightGenerationUseCase`: dependency (dashed open arrow), invokes. generate compares the completion and non-routine groups over the trailing thirty days, and its Available or InsufficientData result is folded into the state.
    - `AnalyticsViewModel → NetworkObserver`: dependency (dashed open arrow), invokes. checkNow gates load and refresh before any request and re-checks in the failure path to keep or clear the offline flag.
    - `AnalyticsViewModel → ConnectivityMonitor`: dependency (dashed open arrow), observes. The init block collects isOnline: a disconnect flips the screen to the offline placeholder immediately, and a reconnect while it shows retries the load.
    - `AnalyticsViewModel → RoutineCompletionRowView`: dependency (dashed open arrow), type reference. buildCompletionStatuses produces List<RoutineCompletionRowView.DayStatus> for the state, so the ViewModel references the view's nested enum.
    - `BedtimeAdherenceChartView → BedtimeAdherenceCalculator`: dependency (dashed open arrow), type reference. setData takes List<BedtimeAdherenceCalculator.NightAdherence>, so the view references the calculator's nested result type.

  - Sequence Diagram

    Summary: Five flows cover this transaction: opening the dashboard with its first load, shifting the detail window one day, shifting the trend window seven days, going offline and retrying, and scrolling back to the top. Participants are listed in left-to-right order, and each flow draws only the subset its steps use. Solid arrows are calls, dashed arrows are returns; bracketed text marks a branch condition.

    Participants (left to right): User, AnalyticsDashboardFragment, SleepQualityChartConfig, BedtimeAdherenceChartView, RoutineCompletionRowView, SleepTrendChartView, BedtimeAdherenceCalculator, AnalyticsViewModel, NetworkObserver, ConnectivityMonitor, InsightGenerationUseCase, SleepRecordRepository, RoutineSessionRepository, UserProfileRepository.

    Flow 1: Open the dashboard

    1. User → AnalyticsDashboardFragment: open the Progress tab from the bottom navigation.
    2. AnalyticsDashboardFragment → AnalyticsDashboardFragment: onViewCreated() resolves the views, binds the seven-day line through SleepQualityChartConfig.configure(), and wires the four range arrows.
    3. AnalyticsDashboardFragment → AnalyticsDashboardFragment: the single collector subscribes to state, and setupScrollToTop() parks the scroll-to-top button until the content scrolls past its middle.
    4. AnalyticsDashboardFragment → AnalyticsViewModel: load(context) ends onViewCreated and starts the first load.
    5. AnalyticsViewModel → AnalyticsViewModel: load() sets isLoading, which shows the first-load spinner until the first resolve, and reads the signed-in user id.
    6. AnalyticsViewModel → NetworkObserver: checkNow() gates the load before any request.
    Branch, offline at open: checkNow() reports no connection, the state becomes offline without a request, and the collector swaps the content for the placeholder whose retry button runs Flow 4.
    7. AnalyticsViewModel → SleepRecordRepository: getEarliestSessionDate(userId) returns the first recorded night as one anchor candidate.
    8. AnalyticsViewModel → RoutineSessionRepository: getEarliestSessionDate(userId) returns the first routine session date as the other candidate, and the earlier of the two becomes firstDataDate.
    Branch, no data yet: with no rows on either side, getOrCreateProfile(userId) supplies the profile's created date as the anchor, falling back to today, and both windows open clamped to it.
    9. AnalyticsViewModel → AnalyticsViewModel: the detail window opens on the later of firstDataDate and today minus six days, the trend on the later of firstDataDate and today minus twenty-nine days, both ending today; hasLoaded turns on and refresh() starts.
    10. AnalyticsViewModel → AnalyticsViewModel: refresh() gates again on NetworkObserver.checkNow() and launches the seven reads concurrently against the three repositories.
    11. AnalyticsViewModel → SleepRecordRepository: getRecordsInRange(userId, detailStart, detailEnd) returns the window's rows behind the scores, onsets, and bedtime stamps.
    12. AnalyticsViewModel → RoutineSessionRepository: getSessionsInRange(userId, detailStart, detailEnd) returns the window's session rows behind the completion statuses.
    13. AnalyticsViewModel → SleepRecordRepository: getRecordsInRange(userId, trendStart, trendEnd) returns the thirty days behind the trend line.
    14. AnalyticsViewModel → SleepRecordRepository: getRecordsInRange(userId, insightFrom, today) returns the trailing thirty days behind the insight groups.
    15. AnalyticsViewModel → RoutineSessionRepository: getSessionsInRange(userId, insightFrom, today) returns the trailing thirty days of sessions for the insight.
    16. AnalyticsViewModel → SleepRecordRepository: getSleepRecordForDate(userId, yesterday) returns yesterday's row for the Last Night panel.
    17. AnalyticsViewModel → UserProfileRepository: getOrCreateProfile(userId) returns the live target bedtime behind every night's fallback.
    Branch, load failure: a thrown read is caught, isLoading turns off, and the offline flag follows a fresh connectivity check.
    18. AnalyticsViewModel → InsightGenerationUseCase: generate(sleepRecords, routineSessions) returns BETTER, WORSE, or SIMILAR with the point gap, or InsufficientData when either group holds fewer than three scored nights.
    19. AnalyticsViewModel → AnalyticsViewModel: refresh() reshapes the reads into the state's fields: one score per day with nulls where rows are missing, completion statuses that mirror the auditor, onsets paired with per-night bedtimes falling back to the live profile target, the variability deviation, and trailing-seven averages that need four scored nights with gaps shrinking the divisor.
    20. AnalyticsViewModel → AnalyticsDashboardFragment: the one emission turns the first-load spinner off, clears the offline flag, and hands the collector both windows, the insight, the last-night row, and the profile target.
    21. AnalyticsDashboardFragment → AnalyticsDashboardFragment: the collector writes the range labels and dims the four arrows from the canShift predicates over the seven shared date labels.
    22. AnalyticsDashboardFragment → SleepQualityChartConfig: setData(chart, context, scores, labels) fills the seven-day line as one dataset per contiguous run so a gap can never be bridged.
    23. AnalyticsDashboardFragment → BedtimeAdherenceCalculator: classify(sessionDate, targetBedtime, sleepOnsetTime) judges each of the seven nights against its own stamped bedtime with the live profile target as fallback.
    24. AnalyticsDashboardFragment → BedtimeAdherenceChartView: setData(weekAdherence, dateLabels, targetLabels) fills the bedtime pairs with their hour labels.
    25. AnalyticsDashboardFragment → RoutineCompletionRowView: setData(statuses, dateLabels) fills the seven completion cells from the mirrored statuses.
    26. AnalyticsDashboardFragment → AnalyticsDashboardFragment: the variability caption shows the week's deviation only when at least two nights carry data.
    27. AnalyticsDashboardFragment → SleepTrendChartView: setData(points, averages, labels) fills the thirty-day trend under its first, middle, and last date labels while the trend label and arrow alphas update with it.
    Branch, trend locked: fewer than fourteen days since firstDataDate leaves the placeholder over the chart and its arrows disabled.
    28. AnalyticsDashboardFragment → AnalyticsDashboardFragment: the Last Night panel fills from yesterday's row.
    Branch, no row last night: the panel hides the score and stats and shows the no-data message instead of placeholder numbers.
    29. AnalyticsDashboardFragment → AnalyticsDashboardFragment: Today's Insight maps the outcome to its locked sentence and stays empty before the first result.
    Branch, insight insufficient: InsufficientData renders the locked need-more-data sentence dimmed.

    Flow 2: Shift the detail window

    1. User → AnalyticsDashboardFragment: tap the previous or next range arrow beside the seven-day label.
    2. AnalyticsDashboardFragment → AnalyticsViewModel: shiftDetail(-1) or shiftDetail(+1) moves the window one day.
    Branch, at a bound: with detailStart at firstDataDate or a shift that would push detailEnd past today the clamp returns without a refresh, and the arrow stays dimmed.
    3. AnalyticsViewModel → AnalyticsViewModel: with the clamp passed, shiftDetail writes the new detailStart and runs refresh() with no spinner because the snapshot is already loaded.
    Branch, offline mid-shift: the connectivity check fails and the offline placeholder replaces the shifted window until Flow 4's retry runs.
    4. AnalyticsViewModel → AnalyticsDashboardFragment: refresh() re-runs the seven reads and the insight, and the re-emitted state arrives as in Flow 1 steps 10 to 20.
    5. AnalyticsDashboardFragment → AnalyticsDashboardFragment: the collector repaints the whole screen from the re-emitted state as in Flow 1 steps 21 to 29.

    Flow 3: Shift the trend window

    1. User → AnalyticsDashboardFragment: tap the previous or next arrow beside the trend's date label.
    Branch, trend locked: while fewer than fourteen days exist since firstDataDate the placeholder covers the chart and its arrows are disabled, so the tap does nothing.
    2. AnalyticsDashboardFragment → AnalyticsViewModel: shiftTrend(-1) or shiftTrend(+1) moves the window seven days.
    Branch, at a bound: with trendStart at firstDataDate or a shift that would push trendEnd past today the clamp returns without a refresh.
    3. AnalyticsViewModel → AnalyticsViewModel: with the clamp passed, shiftTrend writes the new trendStart and runs refresh(); the reads, the insight, and the emission run as in Flow 1 steps 10 to 20.
    4. AnalyticsDashboardFragment → SleepTrendChartView: setData(points, averages, labels) refills the thirty-day trend over the shifted window with its first, middle, and last date labels.

    Flow 4: Go offline and retry

    1. ConnectivityMonitor → AnalyticsViewModel: the connection drops while the dashboard is open; isOnline flips and the init collector sets the offline state and stops the spinner.
    2. AnalyticsViewModel → AnalyticsDashboardFragment: the offline emission shows the placeholder over the content and registers the retry button's listener.
    3. User → AnalyticsDashboardFragment: tap retry; the button hides, the progress indicator shows, the label changes to retrying..., and retry(context) runs.
    Branch, reconnect while offline: isOnline flips back while the placeholder shows and the init collector runs retry() itself, so the reload starts without a tap.
    4. AnalyticsViewModel → AnalyticsViewModel: retry(context) clears the offline flag, returns to first-load state, and runs load() again.
    5. AnalyticsViewModel → NetworkObserver: checkNow() gates the retried load before any request.
    Branch, still offline: the check fails and the state returns to offline, so the placeholder reappears with the tap's progress state still showing.
    6. AnalyticsViewModel → AnalyticsViewModel: the anchor and both windows recompute and refresh() runs the reads and the emission as in Flow 1 steps 7 to 20.
    7. AnalyticsDashboardFragment → AnalyticsDashboardFragment: the collector repaints the dashboard from the fresh snapshot and the placeholder hides with it.

    Flow 5: Scroll to top

    1. User → AnalyticsDashboardFragment: scroll the dashboard past the middle of the content's scroll travel; the scroll listener slides the scroll-to-top button into view.
    2. User → AnalyticsDashboardFragment: tap the scroll-to-top button; the content smooth-scrolls to the top and the listener slides the button back out near the top.

- Data Design

  This transaction introduces no tables; every value is read from tables owned by earlier modules. Cross-reference of each view or component to the tables behind it:

  <table>
    <tr>
      <th>View or component</th>
      <th>Tables read</th>
      <th>Defined in</th>
    </tr>
    <tr>
      <td>Last Night panel</td>
      <td>sleep_records</td>
      <td>Module 3</td>
    </tr>
    <tr>
      <td>Seven-day sleep quality line</td>
      <td>sleep_records</td>
      <td>Module 3</td>
    </tr>
    <tr>
      <td>Completion cells</td>
      <td>routine_sessions</td>
      <td>Module 2</td>
    </tr>
    <tr>
      <td>Bedtime pairs and variability caption</td>
      <td>sleep_records, user_profiles</td>
      <td>Module 3, Module 1</td>
    </tr>
    <tr>
      <td>Thirty-day trend points and averages</td>
      <td>sleep_records</td>
      <td>Module 3</td>
    </tr>
    <tr>
      <td>Today's Insight (InsightGenerationUseCase)</td>
      <td>sleep_records, routine_sessions</td>
      <td>Module 3, Module 2</td>
    </tr>
    <tr>
      <td>Window anchor and target bedtime</td>
      <td>sleep_records, routine_sessions, user_profiles</td>
      <td>Module 3, Module 2, Module 1</td>
    </tr>
  </table>

  Notes:

  - The screen never writes. sleep_records rows are produced by the sync pipeline (Section 3.1), routine_sessions statuses by the routine itself (Section 2.1) and by the audit (Section 4.2), and user_profiles by onboarding and settings (Sections 1.1 to 1.5) and by outfit changes (Section 2.2).

  - The eligibility anchor (firstDataDate) derives from the earliest sleep_records.session_date and routine_sessions.session_date, falling back to user_profiles.created_at only while neither table has a row; windows clamp between that anchor and today.

### 4.2 Routine and Sleep Data Auditing

- User Interface Design

<!-- UI Mockups -->

  No mockups: this transaction has no screens of its own; its effects surface on screens owned by Sections 4.1, 2.2, and 2.1.

- Front-end component(s)

  This transaction has no screens of its own. Its effects surface on screens documented elsewhere: verdicts appear as completion cells in the analytics screen (Section 4.1), streak movement appears as the morning or streak notice in the companion (Section 2.2), and the wind-down schedule it re-arms belongs to Section 2.1.

- Back-end component(s)

  - MissedSessionCheckerWorker

    - The nightly miss judger, scheduled from NoctraApplication as unique periodic work every 24 hours with a network constraint and an initial delay to 9:30 AM. Each run first re-arms the wind-down notification schedule for today, so a missed reschedule heals itself, then opens one app_log check entry under the 9:30 am trigger and walks the dates from RoutineWindowProvider.missJudgementDates(anchor), where anchor is the reward ledger's last session date; the range is capped at the previous fourteen days and walked in chronological order. A date is skipped when its 4:00 AM attribution anchor has not closed yet (a post-midnight start can still be dated to it) or when any routine_sessions row already exists for it: completed and missed rows are final, and pending rows belong to the reconciliation audit. A miss writes a MISSED row through recordMissedSession under the run's check entry, which is what makes the night appear in analytics, then folds the penalty through RewardCalculationUseCase.applyMissPenalty: the first miss raises the warning flag and hops the anchor onto the night, and a second consecutive miss resets the streak. The ledger is saved immediately after each date, so a crash between the row write and the save cannot lose that penalty. The walk completes with success; an uncaught error surfaces as a work failure.

    - Type: WorkManager CoroutineWorker (Kotlin)

  - ReconciliationAuditUseCase

    - The gap auditor, run synchronously in-app when the companion opens (Section 2.2), with one app_log check entry under the synchronous trigger. It finalizes ancient pending rows as housekeeping, resolves the window through AuditRangeProvider and stops when the window is empty or the reward ledger row does not exist, then applies the big-gap rule before any verdict, where more than fourteen days since the last session date zeroes the streak and sets the warning flag so a long absence never reads as a fresh streak; refreshes sleep data across the trailing fourteen days anchored at the last session date, pulling each night that has no row or a partial row through SleepSyncManager while never fabricating an empty row and never reaching back before signup, so a fresh account cannot accrue ghost nights; then walks the window night by night. Each night optionally re-syncs sleep first, skipped while the night's anchor window has not opened, with every sync outcome treated as non-fatal; the verdict then runs, and the ledger folds only when the verdict changes stored state, so an already credited or already penalized night can never be applied twice. The ledger is persisted after every date to shrink the crash window. Verdict rules: COMPLETED stays completed; a closed night with no row becomes MISSED; a pending row passes to COMPLETED under the one-hour rule when sleep onset falls within zero to sixty minutes of the routine start; a pending row older than the day after its date expires to MISSED; anything else keeps its stored status. Penalty folds share the morning checker's chain: COMPLETED increments the streak, updates the longest, and clears the warning flag, with a forward-only watermark that never moves last session date backward; MISSED goes through the same RewardCalculationUseCase.applyMissPenalty so both judgers produce identical ledgers.

    - Type: Use Case class (Kotlin)

  - AuditRangeProvider

    - Resolves the window the audit must cover. The start is the oldest pending routine_sessions row's date when one exists, otherwise the day after the ledger's last session date, otherwise today for a fresh account; the start is then capped at the previous fourteen days. Returns every date from the start through today inclusive. When the resolved start falls after today, such as when the ledger was already stamped today, the window is empty and the audit ends before any work runs.

    - Type: Use Case class (Kotlin)

  - AuditBackfillWorker

    - The history backfill for nights older than the open audit's fourteen-day cap, scheduled as unique periodic work every 24 hours with a network constraint and an initial delay to 10:00 PM. Coverage runs from the onboarding day, bounded by user_profiles.onboarding_completed_at, up to where the open path takes over (today minus fourteen days), processed in chunks of thirty days behind a per-user cursor persisted in the noctra_backfill SharedPreferences file. It writes rows only: a pending row flips straight to MISSED with a status-change log because its grace expired long ago, an empty past date gets a MISSED row, and no verdicts or ledger folds are applied because streaks belong to the open path and the big-gap rule. The cursor always advances, even on a catch-up run, so the next run picks up exactly the one new date that fell due instead of resweeping history. An account with no onboarding stamp and an already caught-up range both no-op; an IO failure returns retry and any other failure returns failure.

    - Type: WorkManager CoroutineWorker (Kotlin)

  - RewardCalculationUseCase

    - Cross-reference Section 2.1. applyMissPenalty is the shared miss rule both judgers fold through: the first miss raises the warning flag and hops the anchor onto the missed night, and a second consecutive miss resets the streak.

    - Type: Use Case class (Kotlin)

  - RoutineWindowProvider

    - Cross-reference Section 2.1. missJudgementDates walks the checker's open nights after the ledger anchor, capped at the previous fourteen days, and isSessionDateClosed guards every judgement until the night's 4:00 AM attribution anchor has closed.

    - Type: Singleton object (Kotlin)

  - WindDownNotificationScheduler

    - Cross-reference Sections 1.2 and 2.1. scheduleNext re-arms today's wind-down alarm at the start of every checker run, so a missed reschedule heals itself.

    - Type: Singleton object (Kotlin), AlarmManager

  - RoutineSessionRepository

    - Cross-reference Section 2.1. getSessionsByDate answers whether a night already has a row, recordMissedSession writes the MISSED row for an empty closed night and returns the log id it wrote beneath, finalizeOldPendingSessions retires ancient pendings as audit housekeeping, insertSession rewrites a row's status, and logStatusChanged spells out each transition for the admin log.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - RewardLedgerRepository

    - Cross-reference Sections 1.2 and 2.2. getRewardLedger supplies the anchor behind every walk and the row the audit rewrites, and updateRewardLedger persists the ledger after each audited date, nesting its delta entries under the run's check entry.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - SleepRecordRepository

    - Cross-reference Section 3.1. getRecordsInRange finds the nights still missing a sleep row or flagged partial before the refresh, and re-reads a pending night's row for the one-hour rule.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - SleepSyncManager

    - Cross-reference Section 3.1. syncSessionDate pulls each open night's sleep data before its verdict with every outcome treated as non-fatal, and getWakeUpAnchorWindow gates each per-date sync until the night's anchor window has opened.

    - Type: Utility class (Kotlin), Health Connect

  - UserProfileRepository

    - Cross-reference Sections 1.1 and 1.2. getOrCreateProfile supplies the onboarding stamp that bounds the backfill's coverage; an account without the stamp no-ops.

    - Type: Repository (Kotlin), Supabase PostgREST client

  - AppLogRepository

    - Cross-reference Sections 1.1 and 1.2. logCheck opens the check entry each run threads its writes beneath, one under the 9:30 am trigger and one under the synchronous trigger.

    - Type: Repository (Kotlin), Supabase PostgREST client

- Object-Oriented Components

  - Class Diagram

    Summary: The transaction runs headlessly: MissedSessionCheckerWorker at 9:30 AM walks the open nights after the ledger's last session date and writes a MISSED row with its penalty for every empty closed night, AuditBackfillWorker at 10:00 PM sweeps the history older than the audit's fourteen-day cap behind a per-user cursor with row writes only, and ReconciliationAuditUseCase runs in-app when the companion opens, finalizing ancient pendings, applying the big-gap rule, refreshing missing or partial sleep through SleepSyncManager, judging each night, and persisting the ledger after every date; AuditRangeProvider resolves each window from the oldest pending row, the day after the ledger anchor, or today, capped at fourteen days. Both judgers fold misses through the shared RewardCalculationUseCase.applyMissPenalty chain, RoutineWindowProvider supplies the walk dates and the night-closure guard, every write threads beneath one app_log check entry, and the verdicts surface as completion cells and streak movement on the screens of Sections 4.1 and 2.2.

    Boxes list the stereotype, the attributes a diagram should show, and the methods the flows below call. Relationships use standard UML notation: a filled diamond at the owner end for composition, a solid line with an open arrowhead for association, and a dashed line with an open arrowhead for dependency; every arrow is labelled with its relationship. The row models these flows carry are not drawn: RoutineSession, RewardLedger, and UserProfile are the tables' rows, SleepRecord (Section 3.1) is the row the sync upserts, and the nested SleepSyncManager.SyncResult (Section 3.1) is the sealed result the audit's sync step pattern matches. With no screens of its own, the diagram draws no activity or fragment and no MainActivity host; the two workers run headless under WorkManager.

    Classes:

    - MissedSessionCheckerWorker

      Stereotype: `<<CoroutineWorker>>`

      Role: The nightly miss judger, scheduled from NoctraApplication as unique periodic work every 24 hours with a network constraint and an initial delay to 9:30 AM. doWork first re-arms today's wind-down alarm through WindDownNotificationScheduler.scheduleNext so a missed reschedule heals itself, reads the signed-in user and the ledger, and walks the dates RoutineWindowProvider.missJudgementDates derives from the ledger's last session date; a date is skipped while its 4:00 AM attribution anchor has not closed or when any routine_sessions row already exists, because completed and missed rows are final and pending rows belong to the reconciliation audit. An empty closed night writes a MISSED row through recordMissedSession under the run's check entry, which is what makes the night appear in analytics, then folds the penalty through RewardCalculationUseCase.applyMissPenalty and saves the ledger immediately, so a crash between the row write and the save cannot lose the penalty. The walk completes with success, and an uncaught error surfaces as a work failure.

      Attributes:

      - `- sessionRepository: RoutineSessionRepository`
      - `- rewardRepository: RewardLedgerRepository`

      Methods:

      - `+ doWork(): Result`

    - ReconciliationAuditUseCase

      Stereotype: `<<Use Case>>`

      Role: The gap auditor, run synchronously in-app when the companion opens (Section 2.2). execute opens the synchronous app_log check entry, finalizes ancient pendings as housekeeping, stops when the ledger row does not exist or AuditRangeProvider returns an empty window, applies the big-gap rule where more than fourteen days since the last session date zeroes the streak and sets the warning flag, refreshes sleep across the trailing fourteen days anchored at the last session date, and walks the window night by night through auditDate, persisting the ledger after every date so a crash between a row write and the save cannot drop a verdict. refreshSleepWindow pulls each night that has no row or a partial row through SleepSyncManager.syncSessionDate while never fabricating an empty row and never reaching back before signup. auditDate optionally re-syncs the night's sleep first, skipped while getWakeUpAnchorWindow's window has not opened and with every SyncResult treated as non-fatal, then runs determineStatus and changes stored state only on a transition: a closed night with no row becomes MISSED through recordMissedSession, a changed status rewrites the row through insertSession with logStatusChanged spelling out the flip, and a row already COMPLETED or MISSED is never touched again. determineStatus keeps COMPLETED, passes a pending row to COMPLETED under the one-hour rule when DbTime parses the routine start and sleep onset within zero to sixty minutes, expires a pending row older than the day after its date to MISSED, and otherwise keeps the stored status. applyPenaltyChain increments the streak, updates the longest, and clears the warning flag on a COMPLETED verdict behind a forward-only watermark, and routes MISSED through RewardCalculationUseCase.applyMissPenalty so both judgers produce identical ledgers.

      Attributes:

      - `- auditRangeProvider: AuditRangeProvider`
      - `- sessionRepository: RoutineSessionRepository`
      - `- sleepSyncManager: SleepSyncManager`
      - `- sleepRecordRepository: SleepRecordRepository`
      - `- rewardRepository: RewardLedgerRepository`

      Methods:

      - `+ execute(userId: String)`
      - `+ auditDate(userId: String, date: LocalDate, currentLedger: RewardLedger, syncSleep: Boolean, logParentId: String?): RewardLedger`
      - `- refreshSleepWindow(userId: String, logParentId: String?)`
      - `- syncSleepForDate(userId: String, date: LocalDate, logParentId: String?)`
      - `- determineStatus(userId: String, date: LocalDate, session: RoutineSession?): String`
      - `- applyPenaltyChain(ledger: RewardLedger, status: String, date: LocalDate): RewardLedger`

    - AuditRangeProvider

      Stereotype: `<<Use Case>>`

      Role: Resolves the window the audit must cover. getAuditRange reads the ledger and the oldest pending routine_sessions row: the start is the oldest pending row's date when one exists, otherwise the day after the ledger's last session date, otherwise today for a fresh account; the start is then capped at the previous fourteen days, and every date from the start through today inclusive is returned. When the resolved start falls after today the window is empty and the audit ends before any work runs.

      Attributes:

      - `- sessionRepository: RoutineSessionRepository`
      - `- rewardRepository: RewardLedgerRepository`

      Methods:

      - `+ getAuditRange(userId: String): List<LocalDate>`

    - AuditBackfillWorker

      Stereotype: `<<CoroutineWorker>>`

      Role: The history backfill for nights older than the open audit's fourteen-day cap, scheduled from NoctraApplication as unique periodic work every 24 hours with a network constraint and an initial delay to 10:00 PM. doWork reads the signed-in user, bounds coverage with the profile's onboarding stamp, and walks from the onboarding day up to where the open path takes over at today minus fourteen days in thirty-day chunks behind a per-user cursor persisted in the noctra_backfill SharedPreferences file. It writes rows only: a pending row flips straight to MISSED through insertSession with logStatusChanged spelling out the flip because its grace expired long ago, an empty past date gets a MISSED row through recordMissedSession, and no verdict or ledger fold is applied because streaks belong to the open path and the big-gap rule. The cursor always advances, even on a catch-up run, so the next run picks up exactly the one new date that fell due. An account with no onboarding stamp and an already caught-up range both no-op, an IO failure returns retry, and any other failure returns failure.

      Attributes:

      - `- sessionRepository: RoutineSessionRepository`
      - `- profileRepository: UserProfileRepository`

      Methods:

      - `+ doWork(): Result`

    - RewardCalculationUseCase (cross-reference Section 2.1)

      Stereotype: `<<Use Case>>`

      Role: Computes and credits the rewards for a completed session. For this transaction, applyMissPenalty is the shared miss rule both judgers fold through: the first miss raises the warning flag and hops the anchor onto the missed night, and a second consecutive miss resets the streak. The remaining methods belong to Section 2.1.

      Methods:

      - `+ applyMissPenalty(ledger: RewardLedger, missedDate: LocalDate): RewardLedger (companion)`

    - RoutineWindowProvider (cross-reference Section 2.1)

      Stereotype: `<<object>>`

      Role: The single source of truth for window and night-date logic. For this transaction, missJudgementDates returns the checker's open nights after the ledger anchor capped at the previous fourteen days, and isSessionDateClosed guards every judgement until the night's 4:00 AM attribution anchor has closed. The remaining methods belong to Section 2.1.

      Methods:

      - `+ isSessionDateClosed(date: LocalDate, now: LocalDateTime): Boolean`
      - `+ missJudgementDates(anchor: LocalDate?, today: LocalDate): List<LocalDate>`

    - WindDownNotificationScheduler (cross-reference Sections 1.2 and 2.1)

      Stereotype: `<<object>>`

      Role: Registers the next wind-down alarm from the cached settings. For this transaction, scheduleNext re-arms today's alarm at the start of every checker run, so a missed reschedule heals itself. The remaining methods belong to Sections 1.2 and 2.1.

      Methods:

      - `+ scheduleNext(context: Context)`

    - RoutineSessionRepository (cross-reference Section 2.1)

      Stereotype: `<<Repository>>`

      Role: Owns routine_sessions. For this transaction, getSessionsByDate answers whether a night already has a row, recordMissedSession writes the MISSED row for an empty closed night and returns the log id it wrote beneath, finalizeOldPendingSessions retires ancient pendings as audit housekeeping, insertSession rewrites a row's status, and logStatusChanged spells out each transition for the admin log. The remaining methods belong to Section 2.1.

      Methods:

      - `+ getSessionsByDate(userId: String, sessionDate: String): List<RoutineSession>`
      - `+ recordMissedSession(userId: String, sessionDate: String, logParentId: String?): String?`
      - `+ finalizeOldPendingSessions(userId: String, logParentId: String?)`
      - `+ insertSession(session: RoutineSession)`
      - `+ logStatusChanged(userId: String, sessionDate: String, newStatus: String, logParentId: String?)`

    - RewardLedgerRepository (cross-reference Sections 1.2 and 2.2)

      Stereotype: `<<Repository>>`

      Role: Owns reward_ledger. For this transaction, getRewardLedger supplies the anchor behind every walk and the row the audit rewrites, and updateRewardLedger persists the ledger after each audited date, nesting its delta entries under the run's check entry. The remaining methods belong to Sections 1.2 and 2.2.

      Methods:

      - `+ getRewardLedger(userId: String): RewardLedger?`
      - `+ updateRewardLedger(rewardLedger: RewardLedger, logParentId: String?)`

    - SleepRecordRepository (cross-reference Section 3.1)

      Stereotype: `<<Repository>>`

      Role: Owns sleep_records. For this transaction, getRecordsInRange finds the nights still missing a sleep row or flagged partial before the refresh, and re-reads a pending night's row for the one-hour rule. The remaining methods belong to Section 3.1.

      Methods:

      - `+ getRecordsInRange(userId: String, startDate: String, endDate: String): List<SleepRecord>`

    - SleepSyncManager (cross-reference Section 3.1)

      Stereotype: `<<Utility>>`

      Role: The sync pipeline for one session date. For this transaction, syncSessionDate pulls each open night's sleep data before its verdict with every outcome treated as non-fatal, and getWakeUpAnchorWindow gates each per-date sync until the night's anchor window has opened. The remaining methods belong to Section 3.1.

      Methods:

      - `+ getWakeUpAnchorWindow(sessionDate: LocalDate): Pair<Instant, Instant>`
      - `+ syncSessionDate(userId: String, sessionDate: LocalDate, hrBaseline: Double?, logParentId: String?): SyncResult`

    - UserProfileRepository (cross-reference Sections 1.1 and 1.2)

      Stereotype: `<<Repository>>`

      Role: Owns user_profiles. For this transaction, getOrCreateProfile supplies the onboarding stamp that bounds the backfill's coverage, and an account without the stamp no-ops. The remaining methods belong to Sections 1.1 and 1.2.

      Methods:

      - `+ getOrCreateProfile(userId: String): UserProfile`

    - AppLogRepository (cross-reference Sections 1.1 and 1.2)

      Stereotype: `<<Repository>>`

      Role: Appends rows to the app_log admin feed. For this transaction, logCheck opens the check entry each run threads its writes beneath, one under the 9:30 am trigger and one under the synchronous trigger. The remaining methods belong to Sections 1.1 and 1.2.

      Methods:

      - `+ logCheck(userId: String, trigger: String): String?`

    Not included: NoctraApplication installs both workers as unique periodic work at startup (Section 2.6), and UserSession supplies the signed-in user id each worker reads (Section 1.1). CompanionViewModel runs the audit when the companion opens (Section 2.2) and appears from its own transaction. DbTime parses the stored PostgREST timestamps at the audit's one-hour rule, and the backfill's cursor persists in the noctra_backfill SharedPreferences file rather than a drawn class.

    Relationships:

    - `MissedSessionCheckerWorker → WindDownNotificationScheduler`: dependency (dashed open arrow), re-arms. scheduleNext runs first in every doWork so today's wind-down alarm is refreshed even when a previous reschedule was missed.
    - `MissedSessionCheckerWorker → RewardLedgerRepository`: dependency (dashed open arrow), invokes. getRewardLedger supplies the last session date the walk starts from, and updateRewardLedger persists the ledger immediately after each missed night so a crash cannot lose the penalty.
    - `MissedSessionCheckerWorker → RoutineWindowProvider`: dependency (dashed open arrow), invokes. missJudgementDates returns the open nights after the anchor capped at fourteen days, and isSessionDateClosed skips any date whose attribution anchor is still ahead.
    - `MissedSessionCheckerWorker → AppLogRepository`: dependency (dashed open arrow), invokes. logCheck opens the 9:30 am check entry every write of the run threads beneath.
    - `MissedSessionCheckerWorker → RoutineSessionRepository`: dependency (dashed open arrow), invokes. getSessionsByDate skips nights that already have a row, and recordMissedSession writes the MISSED row with its log entry under the run's check id.
    - `MissedSessionCheckerWorker → RewardCalculationUseCase`: dependency (dashed open arrow), invokes. applyMissPenalty folds the shared first-miss warning and second-miss reset onto each missed night.
    - `ReconciliationAuditUseCase → AppLogRepository`: dependency (dashed open arrow), invokes. logCheck opens the synchronous check entry every write of the run nests beneath.
    - `ReconciliationAuditUseCase → AuditRangeProvider`: dependency (dashed open arrow), invokes. getAuditRange resolves the window before any work runs, and an empty window ends the run.
    - `ReconciliationAuditUseCase → RoutineSessionRepository`: dependency (dashed open arrow), invokes. finalizeOldPendingSessions retires ancient pendings as housekeeping, getSessionsByDate reads the night's row, recordMissedSession writes a closed empty night, insertSession rewrites a changed status, and logStatusChanged spells out the flip.
    - `ReconciliationAuditUseCase → RewardLedgerRepository`: dependency (dashed open arrow), invokes. getRewardLedger supplies the anchor and the big-gap inputs, and updateRewardLedger persists the ledger after every audited date.
    - `ReconciliationAuditUseCase → SleepRecordRepository`: dependency (dashed open arrow), invokes. getRecordsInRange finds the nights still missing a row or flagged partial before the refresh and re-reads a pending night's row for the one-hour rule.
    - `ReconciliationAuditUseCase → SleepSyncManager`: dependency (dashed open arrow), invokes. getWakeUpAnchorWindow gates each per-date sync until the night's window has opened, and syncSessionDate pulls the night's sleep with every SyncResult treated as non-fatal.
    - `ReconciliationAuditUseCase → RoutineWindowProvider`: dependency (dashed open arrow), invokes. isSessionDateClosed keeps the audit from judging a night whose attribution anchor is still ahead.
    - `ReconciliationAuditUseCase → RewardCalculationUseCase`: dependency (dashed open arrow), invokes. applyMissPenalty folds a MISSED verdict through the same chain the morning checker uses so both judgers produce identical ledgers.
    - `AuditRangeProvider → RoutineSessionRepository`: dependency (dashed open arrow), invokes. getOldestPendingSession supplies the first start candidate.
    - `AuditRangeProvider → RewardLedgerRepository`: dependency (dashed open arrow), invokes. getRewardLedger supplies the day-after-anchor start candidate.
    - `AuditBackfillWorker → UserProfileRepository`: dependency (dashed open arrow), invokes. getOrCreateProfile supplies the onboarding stamp that bounds coverage, and an account without it no-ops.
    - `AuditBackfillWorker → RoutineSessionRepository`: dependency (dashed open arrow), invokes. getSessionsByDate reads each swept date, insertSession flips a pending row to MISSED with logStatusChanged spelling out the flip, and recordMissedSession writes an empty past date.

  - Sequence Diagram

    Summary: Three flows cover this transaction: the nightly miss check at 9:30 am, the history backfill at 10:00 pm, and the reconciliation audit that CompanionViewModel runs when the companion opens. The transaction runs headlessly with no screen of its own, so no actor participant appears. Participants are listed in left-to-right order, and each flow draws only the subset its steps use. Solid arrows are calls, dashed arrows are returns; bracketed text marks a branch condition.

    Participants (left to right): CompanionViewModel, MissedSessionCheckerWorker, AuditBackfillWorker, ReconciliationAuditUseCase, AuditRangeProvider, WindDownNotificationScheduler, RoutineWindowProvider, RewardCalculationUseCase, SleepSyncManager, RoutineSessionRepository, RewardLedgerRepository, SleepRecordRepository, UserProfileRepository, AppLogRepository, Supabase PostgREST client.

    Flow 1: Nightly miss check

    1. MissedSessionCheckerWorker → MissedSessionCheckerWorker: WorkManager runs doWork() at the 9:30 am initial delay of the unique periodic work that repeats every twenty-four hours with a network constraint.
    2. MissedSessionCheckerWorker → WindDownNotificationScheduler: scheduleNext(context) re-arms today's wind-down alarm first, so a missed reschedule heals itself.
    Branch, no signed-in user: without a user id the run completes with success before any read.
    3. MissedSessionCheckerWorker → RewardLedgerRepository: getRewardLedger(userId) returns the ledger behind the walk.
    Branch, no reward ledger: a missing ledger fails the run before the check entry or the walk.
    4. MissedSessionCheckerWorker → RoutineWindowProvider: the run parses the ledger's last session date as the anchor, and missJudgementDates(anchor) returns the open nights after it, capped at the previous fourteen days and ending yesterday.
    5. MissedSessionCheckerWorker → AppLogRepository: logCheck(userId, 9:30 am) opens the run's check entry and returns its id.
    6. AppLogRepository → Supabase PostgREST client: insert() writes the checker row carrying the 9:30 am trigger.
    7. MissedSessionCheckerWorker → RoutineWindowProvider: isSessionDateClosed(date) gates each date in chronological order until its 4:00 am attribution anchor has closed.
    Branch, night still open: an open date is skipped while a post-midnight start can still be dated to it.
    8. MissedSessionCheckerWorker → RoutineSessionRepository: getSessionsByDate(userId, date) returns the night's rows.
    Branch, night already has a row: any completed, missed, or pending row skips the date, with pending rows left to the reconciliation audit.
    9. MissedSessionCheckerWorker → RoutineSessionRepository: recordMissedSession(userId, date, checkId) writes the MISSED row and returns the log id beneath the run's check entry.
    10. RoutineSessionRepository → Supabase PostgREST client: insert() writes the MISSED session row and its missed_insert log entry.
    11. MissedSessionCheckerWorker → RewardCalculationUseCase: applyMissPenalty(ledger, date) raises the first-miss warning and hops the anchor, or resets the streak on a second consecutive miss.
    12. MissedSessionCheckerWorker → RewardLedgerRepository: updateRewardLedger(ledger, logParentId) saves the fold immediately after the date, nested beneath the date's log entry when one exists.
    13. RewardLedgerRepository → Supabase PostgREST client: update() writes the reward_ledger row.
    14. MissedSessionCheckerWorker → MissedSessionCheckerWorker: with the walk exhausted, doWork() returns success.
    Branch, run fails: an uncaught read or write error escapes doWork() and WorkManager records a failed run.

    Flow 2: History backfill

    1. AuditBackfillWorker → AuditBackfillWorker: WorkManager runs doWork() at the 10:00 pm initial delay of the unique periodic work that repeats every twenty-four hours with a network constraint.
    2. AuditBackfillWorker → AuditBackfillWorker: the run reads the signed-in user id.
    Branch, no signed-in user: the run completes with success before any read.
    3. AuditBackfillWorker → UserProfileRepository: getOrCreateProfile(userId) returns the profile whose onboarding stamp bounds coverage.
    Branch, no onboarding stamp: an account without the stamp completes with success.
    4. AuditBackfillWorker → AuditBackfillWorker: the stamp parses to the first eligible day, and the per-user cursor reads from the noctra_backfill preferences defaulting to that day.
    Branch, already caught up: a first eligible day or stored cursor at or past today minus fourteen days completes with success.
    5. AuditBackfillWorker → AuditBackfillWorker: the run computes one thirty-day chunk from the cursor up to the cap at today minus fourteen days.
    6. AuditBackfillWorker → RoutineSessionRepository: getSessionsByDate(userId, date) reads the date's first row while the chunk walks forward from the cursor.
    Branch, pending row: the first row is PENDING, so RoutineSessionRepository.insertSession rewrites it to MISSED and logStatusChanged spells out the flip with no parent, and Supabase PostgREST upserts the rewritten row and inserts its session_status entry.
    Branch, final row: a COMPLETED or MISSED row needs no rewrite and the walk moves on.
    7. AuditBackfillWorker → RoutineSessionRepository: with no row for the date, recordMissedSession(userId, date) writes a MISSED row with no log parent.
    8. RoutineSessionRepository → Supabase PostgREST client: insert() writes the MISSED session row and its missed_insert log entry.
    9. AuditBackfillWorker → AuditBackfillWorker: after the chunk the run persists the cursor at the chunk's end, so the next run picks up exactly the date that fell due.
    10. AuditBackfillWorker → AuditBackfillWorker: doWork() returns success after the single chunk.
    Branch, run fails: an IOException returns retry for WorkManager backoff and any other failure returns failure.

    Flow 3: Companion-open reconciliation

    1. CompanionViewModel → ReconciliationAuditUseCase: execute(userId) runs when the companion opens (Section 2.2).
    2. ReconciliationAuditUseCase → AppLogRepository: logCheck(userId, synchronous) opens the run's check entry and returns its id.
    3. AppLogRepository → Supabase PostgREST client: insert() writes the checker row carrying the synchronous trigger.
    4. ReconciliationAuditUseCase → RoutineSessionRepository: finalizeOldPendingSessions(userId, checkId) retires pendings older than the fourteen-day cap as housekeeping.
    5. RoutineSessionRepository → Supabase PostgREST client: upsert() rewrites the expired pendings to MISSED and insert() writes their session_status entries beneath the check id.
    6. ReconciliationAuditUseCase → AuditRangeProvider: getAuditRange(userId) resolves the window from the oldest pending row, the day after the ledger anchor, or today, capped at the previous fourteen days through today.
    Branch, empty window: when the resolved start falls past today the run stops before any verdict work.
    7. ReconciliationAuditUseCase → RewardLedgerRepository: getRewardLedger(userId) returns the anchor and the big-gap inputs.
    Branch, no reward ledger: a missing ledger stops the run.
    8. ReconciliationAuditUseCase → ReconciliationAuditUseCase: more than fourteen days since the last session date zeroes the streak and sets the first-miss flag in the running ledger, which the first save persists.
    9. ReconciliationAuditUseCase → SleepRecordRepository: getRecordsInRange(userId, start, today) returns the trailing fourteen days behind the refresh, anchored at the last session date so no night before signup is pulled.
    10. ReconciliationAuditUseCase → ReconciliationAuditUseCase: the run walks the refresh window and syncs each night that has no row or a partial row, leaving final rows alone.
    11. ReconciliationAuditUseCase → SleepSyncManager: syncSessionDate(userId, date, null, checkId) pulls the night's sleep with every outcome treated as non-fatal and never fabricates an empty row.
    12. ReconciliationAuditUseCase → RoutineSessionRepository: getSessionsByDate(userId, date) reads the night's row first for each date in the audit window.
    13. ReconciliationAuditUseCase → SleepSyncManager: getWakeUpAnchorWindow(date) gates the night's re-sync until the 4:00 am anchor window the day after has opened.
    Branch, window not open: the re-sync is skipped while the night can still be attributed later.
    14. ReconciliationAuditUseCase → SleepSyncManager: syncSessionDate(userId, date, null, checkId) re-pulls the night's sleep before its verdict, with every outcome non-fatal.
    15. ReconciliationAuditUseCase → RoutineWindowProvider: isSessionDateClosed(date) keeps the audit off a night whose 4:00 am attribution anchor is still ahead.
    16. ReconciliationAuditUseCase → ReconciliationAuditUseCase: determineStatus keeps COMPLETED, judges a closed night with no row MISSED, passes a pending row to COMPLETED when sleep onset falls within zero to sixty minutes of the routine start, expires a pending row past the day after its date to MISSED, and keeps the stored status otherwise.
    Branch, pending row with sleep: the one-hour rule re-reads the night's row through SleepRecordRepository.getRecordsInRange(userId, date, date) and compares onset against the routine start.
    Branch, verdict unchanged: an already completed or already missed night returns without a write or a fold, so no night can be credited or penalized twice.
    Branch, status flip: a pending row that flips rewrites through insertSession and logStatusChanged under the check id, and Supabase PostgREST upserts the rewritten row and inserts its session_status entry.
    17. ReconciliationAuditUseCase → RoutineSessionRepository: with the verdict changed, recordMissedSession(userId, date, checkId) writes a closed night that has no row.
    18. RoutineSessionRepository → Supabase PostgREST client: insert() writes the MISSED session row and its missed_insert log entry beneath the check id.
    19. ReconciliationAuditUseCase → ReconciliationAuditUseCase: applyPenaltyChain folds the verdict into the running ledger.
    Branch, COMPLETED verdict: the fold increments the streak, updates the longest, and clears the warning flag behind a forward-only watermark that never moves last session date backward.
    Branch, MISSED verdict: the fold routes through RewardCalculationUseCase.applyMissPenalty, the same chain the nightly checker uses so both judgers produce identical ledgers.
    20. ReconciliationAuditUseCase → RewardLedgerRepository: updateRewardLedger(ledger, checkId) persists the ledger after the date.
    21. RewardLedgerRepository → Supabase PostgREST client: update() writes the reward_ledger row beneath the check id.
    22. ReconciliationAuditUseCase → RewardLedgerRepository: after the window, updateRewardLedger(ledger, checkId) saves once more, covering a range that changed nothing or the big-gap reset, written as in step 21.
    23. ReconciliationAuditUseCase → CompanionViewModel: execute() returns to the caller, which compares the ledger snapshots and refreshes the companion (Section 2.2).
    Branch, run fails: an uncaught read or write error propagates to CompanionViewModel, which reports it through the companion's error state (Section 2.2).

- Data Design

  This transaction creates no tables. It transitions rows in tables defined earlier:

  <table>
    <tr>
      <th>Table</th>
      <th>Touched by</th>
      <th>Defined in</th>
    </tr>
    <tr>
      <td>routine_sessions</td>
      <td>MissedSessionCheckerWorker, ReconciliationAuditUseCase, AuditBackfillWorker (status transitions only)</td>
      <td>Module 2</td>
    </tr>
    <tr>
      <td>reward_ledger</td>
      <td>MissedSessionCheckerWorker, ReconciliationAuditUseCase (streak fields, warning flag, watermark)</td>
      <td>Module 2</td>
    </tr>
    <tr>
      <td>sleep_records</td>
      <td>ReconciliationAuditUseCase, through the SleepSyncManager upsert (Section 3.1)</td>
      <td>Module 3</td>
    </tr>
    <tr>
      <td>user_profiles</td>
      <td>read only; the onboarding stamp bounds the backfill and the wind-down re-arm falls back to the profile bedtime</td>
      <td>Module 1</td>
    </tr>
    <tr>
      <td>app_log</td>
      <td>one check entry per checker or reconciliation run, with verdict, status-change, sleep-refresh, and ledger delta entries threading beneath it; the backfill opens no check entry and its verdict and status-change entries carry no parent</td>
      <td>Module 1</td>
    </tr>
  </table>

  Notes:

  - `routine_sessions.status` is the only column this transaction transitions: no row to MISSED once the attribution anchor has closed, and PENDING to COMPLETED or MISSED. A row already COMPLETED or MISSED is never touched again.

  - `reward_ledger` moves only on state-changing verdicts: `current_streak`, `longest_streak`, `has_first_miss`, and the forward-only `last_session_date` watermark, persisted after every audited date.

  - `sleep_records` are read for verdicts and refreshed through SleepSyncManager (Section 3.1); the audit never writes a row of its own and never reaches back before the account's journey began.

  - A verdict that does not change stored state produces no ledger write, which is what keeps a rerun from double-counting a completion or penalizing the same miss twice.

  - The backfill cursor lives in the local `noctra_backfill` SharedPreferences file rather than the database: it is per-user, advances monotonically, and survives only while app data persists.

  - Local SharedPreferences: each checker run first re-arms the wind-down alarm, reading the wind-down toggle and cached schedule from the notification preferences and refreshing the cache from the profile when it is empty (Section 2.6).

  Relationships: none new. The links are the `user_profiles` to `routine_sessions`, `user_profiles` to `reward_ledger`, and `user_profiles` to `sleep_records` relationships defined in Modules 1 and 2 and Section 3.1.
