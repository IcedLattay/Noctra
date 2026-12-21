# 

## **CEBU INSTITUTE OF TECHNOLOGY**

***UNIVERSITY***

*COLLEGE OF COMPUTER STUDIES*

# 

# 

## 

## 

# **Software Test Document**

## *for*

## Noctra

***Change History***

***Table of Contents***

***Change History…………………………………..[2](#bookmark=id.vt5cu03tosgs)***  
***Table of Contents	[3](#bookmark=id.na4vwjmvmut4)***  
***1\.**	**Introduction	[4](#introduction)***  
*1.1.	System Overview	[4](#system-overview)*  
*1.2.	Test Approach	[4](#test-approach)*  
*1.3.	Definitions and Acronyms	[4](#definitions-and-acronyms)*  
***2\.**	**Test Plan	[5](#test-plan)***  
*2.1  Features to be Tested	[5](#2.1-features-to-be-tested)*  
*2.2  Features not to be Tested	[5](#2.2-features-not-to-be-tested)*  
*3.3  Testing Tools and Environment	[5](#3.3-testing-tools-and-environment)*  
***3\.**	**Test Cases	[6](#test-cases)***  
*3.n  Case-n	[6](#3.n-case-n)*  
3.n.1  Purpose	[6](#3.n.1-purpose)  
3.n.2  Inputs	[6](#3.n.2-inputs)  
3.n.3  Expected Outputs & Pass/Fail Criteria	[6](#3.n.3-expected-outputs-&-pass/fail-criteria)  
3.n.4  Test Procedure	[6](#3.n.4-test-procedure)  
***Appendix  (Test Logs)	[7](#appendix-\(test-logs\))***  
*A.1  Log for Test n	[7](#a.1-log-for-test-n)*  
*A.2  Test Results	[7](#a.2-test-results)*  
*A.3  Incident Report	[7](#a.3-incident-report)*

1. # ***Introduction*** {#introduction}

   1. ## ***System Overview*** {#system-overview}

*Noctra is a standalone native Android mobile application written in Kotlin (minimum SDK 28 / Android 9, target SDK 36\) that helps Filipino college students establish consistent pre-sleep habits. It guides users through personalized wind-down routines, reinforces nightly engagement through gamified mechanics, monitors sleep quality through a paired Health Connect-compatible smartwatch, and provides automated visual feedback on routine adherence and sleep quality over time.*

*Noctra is not a clinical sleep intervention. It does not diagnose or treat sleep disorders, does not provide medical advice, and does not restrict smartphone use. Sleep stage classification (Light, Deep, REM) is outside the system's measurement scope. Sleep quality assessment is bounded to sleep duration, heart rate deviation, and a movement proxy derived from step count during the sleep window.*

2. ## ***Test Approach*** {#test-approach}

### 

### ***1.2.1 Test Objectives***

*The testing effort aims to:*

1. *Verify that every functional requirement in the updated SRS is correctly implemented and produces the specified outputs, including all use cases (UC-1.1.1 through UC-4.3.2) and their alternate, exception, and edge-case flows.*  
2. *Verify that the implementation conforms to the SDD, including the MVVM layering, navigation structure, data schemas, RPC atomicity, and the documented formulas for rewards, scoring, adherence, and insights.*  
3. *Verify the non-functional requirements for performance, security, and reliability (SRS Section 3.4).*  
4. *Validate usability and cultural fit with the target population through User Acceptance Testing (UAT).*

### 

### ***1.2.2 Test Levels and Types***

*Testing is performed at five levels, each with a distinct scope and oracle:*

| *Level* | *Scope* | *Primary Techniques* | *Tools* | *Oracle* |
| ----- | ----- | ----- | ----- | ----- |
| ***Unit Testing*** | *Individual Use Cases, calculators, converters, validators, and pure Kotlin utilities* | *White-box testing; equivalence partitioning; boundary value analysis; decision tables; state transition testing* | *JUnit 4, JVM Gradle test task (testDebugUnitTest)* | *Expected values derived from SRS/SDD formulas and rules* |
| ***Integration Testing*** | *Interactions between layers and external systems: Repository Supabase (Auth, PostgREST, Realtime, Storage, RPC), HealthConnectManager ↔ Health Connect, Workers ↔ WorkManager and repositories* | *Component interface testing; API contract testing; fault injection (network failure, missing permissions, missing data)* | *Instrumented tests, Supabase test project, Health Connect test data, ADB, Logcat, Supabase logs* | *SRS interface requirements and SDD component responsibilities* |
| ***System / End-to-End Testing*** | *Complete user journeys across module boundaries on a running app (register → onboard → execute routine → sync sleep → view analytics → export report)* | *Black-box scenario testing; positive and negative flows; end-to-end data integrity checks* | *Physical devices and emulators, test accounts, seeded data* | *SRS use case postconditions and expected outputs* |
| ***UI / Instrumentation Testing*** | *Screen rendering, navigation, input validation, feedback states (loading, success, error, retry), and accessibility of the Fragment-based UI* | *Espresso view assertions and interactions; manual exploratory testing; device rotation and configuration change* | *AndroidJUnitRunner, Espresso, Android Studio Layout Inspector* | *SDD UI design descriptions and wireframes* |
| ***Non-Functional Testing*** | *Performance timing, security controls, and reliability under adverse conditions* | *Measurement against NFR thresholds; security checklist; fault and recovery testing* | *ADB, logcat, network throttling, Supabase policies, WorkManager test harness* | *SRS Section 3.4 non-functional requirements* |
| ***User Acceptance Testing (UAT)*** | *Real-world task completion by Filipino college students using the deployed app* | *Moderated task scenarios; System Usability Scale (SUS) questionnaire; observation and interview* | *Physical devices, paired smartwatches, UAT participant group* | *Participant task success, SUS score, qualitative feedback* |

### 

### ***1.2.3 Test Methods and Techniques***

***Equivalence partitioning and boundary value analysis** are applied to every numeric rule in the SRS/SDD, including:*

* *Bedtime adherence thresholds (≤30 minutes ADHERENT, 31–60 minutes SLIGHT\_DELAY, \>60 minutes SIGNIFICANT\_DELAY)*  
* *Sleep duration range (7–9 hours for the Sleep Duration Score)*  
* *Movement penalty (steps above 10 during the sleep window)*  
* *HR deviation penalty (5 points per BPM from baseline)*  
* *HR baseline warm-up (minimum three nights)*  
* *Streak multiplier tiers (0–2, 3–6, 7–13, 14+)*  
* *Companion evolution XP milestones*  
* *Registration constraints (display name min. 2 characters; password min. 8 characters)*

***Decision tables** are used for classification logic, such as bedtime adherence classification and relationship insight generation, to ensure every combination of inputs maps to the correct output.*

***State transition testing** is used for stateful entities, including:*

* *Friendship requests (PENDING → ACCEPTED / DECLINED)*  
* *Routine sessions (PENDING → COMPLETED / MISSED)*  
* *Sleep records (partial data, weight redistribution, no data)*  
* *Morning sync retry sequence*

***Error guessing and negative testing** target known failure modes: revoked Health Connect permissions, absent smartwatch data, expired reset tokens, insufficient Dream Token balance, duplicate friend requests, concurrent reward writes, and midnight-boundary session attribution.*

***Exploratory testing** supplements scripted cases for UI behavior, animation, notification delivery, and device-specific Health Connect behavior.*

*Testing covers more than the happy path: valid inputs, invalid inputs, missing inputs, boundary conditions, incorrect user actions, unauthorized access (e.g., cross-user data access via RLS), error conditions, and other realistic scenarios.*

### ***1.2.4 Test Environment***

| *Element* | *Configuration* |
| :---- | :---- |
| ***Server under test*** | *Dedicated Supabase test project provisioned from supabase\_migrations.sql, with seeded users, activities, shop items, and test data; RLS policies and RPC functions enabled* |
| ***Mobile devices*** | *Physical Android devices and emulators running Android 9 (API 28\) through the latest supported release; at least one mid-range device representative of the target population* |
| ***Wearables*** | *Paired consumer-grade, non-Wear OS Health Connect-compatible smartwatch with its brand health application actively syncing; synthetic sleep, heart rate, and step data injected where physical capture is impractical* |
| ***Network*** | *Normal broadband/mobile data, throttled connections, and airplane-mode/offline conditions* |
| ***Build and test tooling*** | *Android Studio, Gradle, JUnit 4, Espresso, AndroidJUnitRunner, ADB, Logcat, Supabase SQL editor and logs, Postman/curl for REST verification* |
| ***Test data*** | *Synthetic accounts at each onboarding stage; long and broken streaks; partial and missing sleep signals; edge dates (month/year boundaries, post-midnight sessions); large friend networks* |

### 

### ***1.2.5 Test Deliverables***

*The testing effort produces:*

* *This STD*  
* *The test cases in Section 3*  
* *Test logs and evidence in Appendix A.1 (screenshots, logs, system outputs)*  
* *The test results summary in Appendix A.2*  
* *Incident reports in Appendix A.3 (for any actual result differing from expected)*  
* *A requirements-to-test-case traceability matrix*  
* *Unit and instrumented test source files maintained in the repository's app/src/test and app/src/androidTest directories*

### 

### ***1.2.6 Entry, Exit, and Suspension Criteria***

***Entry criteria.** Testing may begin when:*

* *The build under test installs successfully on the target devices*  
* *A smoke test of launch, registration, login, and routine execution passes*  
* *The Supabase test project and Health Connect test data are provisioned*  
* *Test accounts and seed data are loaded*  
* *The SRS, SDD, and this STD are baselined*

***Exit criteria.** Testing is complete when:*

* *All planned test cases have been executed*  
* *The pass rate meets the agreed threshold (no open Severity 1 or Severity 2 defects; Severity 3 defects are documented with workarounds)*  
* *All non-functional measurements meet the SRS thresholds*  
* *UAT has been conducted with an acceptable System Usability Scale result (mean ≥ 68\)*

***Suspension and resumption.** Testing is suspended if a Severity 1 defect blocks a critical flow, if the test environment becomes unavailable, or if the build under test fails to install. Testing resumes only after a corrected build is delivered and the blocking defect is verified as resolved.*

### 

### ***1.2.7 Defect Management***

*Defects are classified by severity:*

| *Severity* | *Definition* | *Example* |
| :---- | :---- | :---- |
| ***Severity 1 \- Blocker*** | *A critical function is unusable or data is lost/corrupted; no workaround exists* | *Routine completion does not persist; streak or reward ledger is corrupted; RLS allows cross-user data access* |
| ***Severity 2 \- Major*** | *A required function fails or produces incorrect results with limited workaround* | *Sleep score computed incorrectly; morning sync never completes; report export fails* |
| ***Severity 3 \- Minor*** | *A non-critical function misbehaves or a requirement is partially met* | *Validation feedback is delayed; chart renders an incorrect empty state; notification deep link opens the wrong screen* |
| ***Severity 4 \- Cosmetic*** | *Visual or textual defects with no functional impact* | *Misaligned layout, typo, inconsistent label* |

*Every defect is recorded using the incident report format in Appendix A.3 and tracked through discovery, reproduction, fix, and regression verification. If the actual result differs from the expected result during test execution, the incident and its resolution are documented.*

### 

### ***1.2.8 Traceability***

*Each test case in Section 3 is traced to one or more SRS use case IDs (UC-x.y.z) and, where applicable, to the responsible SDD component. Requirements coverage is reported as part of the test results in Appendix A.2. Any SRS requirement without a corresponding test case is flagged as an untested requirement and requires explicit justification.*

### 

### ***1.2.9 Automation and Manual Effort***

*Unit tests and instrumentation tests are automated and executed through Gradle (testDebugUnitTest and connectedDebugAndroidTest). Pure domain logic, which is the reward calculation, streak arithmetic, adherence classification, scoring, insight generation, and time-window resolution, is prioritized for automation because it carries the highest regression risk. System, end-to-end, and UAT scenarios are executed manually on physical devices, with results recorded in Appendix A.1 test logs.*

### 

### ***1.2.10 Risk-Based Prioritization***

*Testing effort is prioritized by risk. The highest-risk areas are:*

* *Streak and audit date arithmetic across the midnight boundary*  
* *Sleep scoring and weight redistribution (partial data flag)*  
* *Reward ledger consistency under concurrent writes*  
* *Supabase RLS and data isolation*  
* *Atomic RPC operations (credit\_rewards, equip\_item)*  
* *WorkManager scheduling, retry, and device-restart behavior*  
* *Health Connect availability, permissions, and partial data*  
* *Notification delivery and deep linking*

  3. ## ***Definitions and Acronyms*** {#definitions-and-acronyms}

| *Term / Acronym* | *Definition* |
| :---- | :---- |
| ***Noctra*** | *The native Android mobile pre-sleep routine assistant developed for Filipino college students* |
| ***Shleepy*** | *The virtual companion character in Noctra that evolves through XP milestone stages and devolves on missed nights* |
| ***SRS*** | *Software Requirements Specification, the document defining what the system must do (updated SRS, version 2.0)* |
| ***SDD*** | *Software Design Description, the document defining how the system is designed* |
| ***STD*** | *Software Test Document, which is this document* |
| ***MVP*** | *Minimum Viable Product, the initial deployable version of Noctra demonstrating functional IPO behavior across all four modules* |
| ***UAT*** | *User Acceptance Testing, the validation conducted with Filipino college students to confirm the system functions as intended within the local academic and cultural context* |
| ***SUS*** | *System Usability Scale, a validated ten-item questionnaire used to evaluate perceived usability during UAT* |
| ***IPO*** | *Input-Process-Output, the functional model used to evaluate whether the system correctly transforms user inputs and sensor data into meaningful outputs* |
| ***MCII*** | *Mental Contrasting with Implementation Intentions, the evidence-based self-regulation strategy underlying the Brain Dump and intention-setting activities* |
| ***UC*** | *Use Case, a functional requirement scenario identified in the SRS (for example, UC-2.1.2 Complete Nightly Routine)* |
| ***TC*** | *Test Case, a scripted test condition identified in Section 3 of this STD* |
| ***NFR*** | *Non-Functional Requirement, a performance, security, or reliability requirement from SRS Section 3.4* |
| ***API*** | *Application Programming Interface* |
| ***REST*** | *Representational State Transfer, the HTTP-based interface style used by Supabase PostgREST* |
| ***HTTPS*** | *HyperText Transfer Protocol Secure, the encrypted transport used for all client-server communication* |
| ***MVVM*** | *Model-View-ViewModel, the architectural pattern separating UI rendering, state management, and domain/data logic* |
| ***Single-Activity Architecture*** | *The Android navigation pattern in which one MainActivity hosts a NavHostFragment and all screens are Fragments* |
| ***StateFlow / SharedFlow*** | *Kotlin Coroutines Flow types used for UI state (StateFlow) and one-shot events such as navigation and dialogs (SharedFlow)* |
| ***Repository*** | *A Data Access Layer class abstracting all read/write operations for one data domain* |
| ***Use Case*** | *A Business Logic Layer class encapsulating one discrete domain operation; has no Android framework dependencies* |
| ***ViewModel*** | *A Jetpack Architecture Component that survives configuration changes and orchestrates Use Case invocations* |
| ***WorkManager*** | *The Android Jetpack library used to schedule reliable background tasks independent of app lifecycle state* |
| ***Health Connect*** | *Google's unified Android health data platform (androidx.health.connect.client) used to retrieve sleep session, heart rate, and step data* |
| ***Health Connect-Compatible Smartwatch*** | *A consumer-grade, non-Wear OS smartwatch that writes sleep and biometric data to Health Connect through its paired brand health application like Zepp, Mi Fitness, Samsung Health, Google Health, Garmin Connect, or Huawei Health through Health Sync* |
| ***SleepSessionRecord*** | *The Health Connect data type representing a recorded sleep session, listed as onset, wake time, and duration* |
| ***HeartRateRecord*** | *The Health Connect data type containing timestamped heart rate measurements in beats per minute or BPM* |
| ***StepsRecord*** | *The Health Connect data type containing step counts, used as the movement proxy* |
| ***MorningSyncWorker*** | *A WorkManager worker that retrieves the previous night's Health Connect data and computes the nightly composite sleep quality score* |
| ***SleepFinalizationWorker*** | *A WorkManager worker that re-syncs the previous night's Health Connect data after the wake-up window closes, replacing the provisional record* |
| ***WindDownNotificationWorker*** | *A WorkManager worker that delivers wind-down nudge notifications before target bedtime* |
| ***MissedSessionCheckerWorker*** | *A WorkManager worker that detects missed routine nights and resets the streak accordingly* |
| ***AuditBackfillWorker*** | *A WorkManager worker that backfills routine history older than the 14-day window, marking past nights without a completed routine as missed* |
| ***Target Bedtime*** | *The user's self-defined time at which they intend to fall asleep, used as the system's primary operational threshold* |
| ***Wind-Down Routine*** | *A user-configured sequence of low-cognitive-load pre-sleep activities completed before the target bedtime* |
| ***Pre-Bedtime Window*** | *The period beginning 30 minutes before target bedtime during which wind-down nudge notifications are delivered* |
| ***Sleep Onset Latency*** | *The time it takes a person to transition from full wakefulness to sleep after lying down* |
| ***Bedtime Adherence Rate (BAR)*** | *The proportion of nights in which the user falls asleep within 30 minutes of their configured target bedtime, as detected by the paired smartwatch via Health Connect* |
| ***Cognitive Offloading*** | *Externalizing mental content (worries, tasks, thoughts) into written or spoken form to reduce pre-sleep cognitive arousal* |
| ***Brain Dump*** | *A micro-journaling wind-down activity that operationalizes cognitive offloading* |
| ***Localized Audioscapes*** | *Bundled offline audio files played during audio-based routine activities without network dependency. These are listed as white/pink noise, nature ambience, guided meditation audio, and warm-shower ambience* |
| ***Dream Tokens*** | *The short-term spendable digital currency awarded on routine completion, amplified by streak multipliers, and spent in the Sleep Shop* |
| ***Growth Points (XP)*** | *Non-spendable long-term progression currency that accumulates nightly and drives companion evolution* |
| ***Streak*** | *A consecutive count of nights on which the user completed their pre-sleep routine which resets to zero on a missed night, and also triggers companion devolution* |
| ***Streak Multiplier*** | *The bonus coefficient applied to the Dream Token award based on the current streak length* |
| ***Sleep Shop*** | *The in-app store where users spend Dream Tokens on cosmetic items for their virtual companion* |
| ***Companion Evolution*** | *The progression of the virtual companion through predefined XP milestone stages, triggered by CompanionEvolutionUseCase* |
| ***Composite Sleep Quality Score*** | *A single nightly score from 0 to 100 computed by SleepQualityProcessingUseCase from three Health Connect-derived signals: Sleep Duration Score, Heart Rate Score, and Movement Score* |
| ***Sleep Duration Score*** | *A 0-100 sub-score measuring whether sleep duration fell within the recommended 7–9 hour range for college-aged adults* |
| ***Heart Rate Score*** | *A 0-100 sub-score measuring deviation of average sleep-period heart rate from the personalized baseline* |
| ***Movement Score*** | *A 0-100 sub-score derived from step count during the sleep window as a proxy for restlessness and sleep fragmentation* |
| ***Personal HR Baseline*** | *The user's computed average resting heart rate during sleep, derived from Health Connect data and updated using an exponential moving average (α \= 0.1)* |
| ***EMA*** | *Exponential Moving Average — the smoothing technique applied to the personal HR baseline* |
| ***Partial Data Flag*** | *The is\_partial\_data field indicating that one or more sub-signals were unavailable for a night* |
| ***Weight Redistribution*** | *Reallocation of the weights of missing signals across available signals so the composite score remains valid* |
| ***Bedtime Adherence Classification*** | *The per-night categorization produced by BedtimeAdherenceCalculator: ADHERENT (≤30 min), SLIGHT\_DELAY (31–60 min), SIGNIFICANT\_DELAY (\>60 min), or NO\_DATA* |
| ***Relationship Insight*** | *A plain-language behavioral summary generated by InsightGenerationUseCase comparing average sleep quality on routine-completion versus non-completion nights* |
| ***Friendship*** | *A mutual social connection established when a friend request transitions from PENDING to ACCEPTED* |
| ***Friend Request*** | *A directional social action with one of three states, PENDING, ACCEPTED, or DECLINED* |
| ***Leaderboard Rank*** | *A user's position among accepted friends, sorted by current streak descending with most-recent completion as tiebreaker* |
| ***Supabase*** | *The open-source Backend-as-a-Service platform providing Auth, PostgREST, Realtime, and Storage* |
| ***Supabase Auth*** | *The Supabase service managing registration, login, session tokens, and password reset* |
| ***Supabase PostgREST*** | *The Supabase service providing auto-generated REST API access to the PostgreSQL database* |
| ***Supabase Realtime*** | *The Supabase service broadcasting database change events over WebSocket* |
| ***Supabase Storage*** | *The Supabase service used to store exported report files* |
| ***Supabase RPC*** | *Remote Procedure Call functions used for atomic multi-row operations (credit\_rewards, equip\_item)* |
| ***RLS*** | *Row Level Security — PostgreSQL policies ensuring each user can only read and write their own data* |
| ***HR*** | *Heart Rate* |
| ***XP*** | *Experience Points — used interchangeably with Growth Points* |
| ***E2E*** | *End-to-End — testing a complete user journey across system boundaries* |
| ***CI*** | *Continuous Integration — automated build and test execution on code changes* |
| ***Lottie*** | *The animation library used to render the companion character* |
| ***MPAndroidChart*** | *The charting library used on the analytics dashboard* |
| ***ItemTouchHelper*** | *The RecyclerView utility enabling drag-and-drop reordering in the routine sequence builder* |
| ***EncryptedSharedPreferences*** | *The Android security component used to store Supabase session tokens on-device* |

2. # ***Test Plan*** {#test-plan}

*This section defines the scope of the testing effort for Noctra. It enumerates the system features that will be exercised, the features explicitly excluded from testing, and the tools and environment in which testing will be conducted. The scope is derived from the updated SRS (version 2.0, 10 November 2026\) and the SDD, reflecting all implementation status changes recorded in the SRS change history.*

## ***2.1  Features to be Tested*** {#2.1-features-to-be-tested}

*The following features are within scope for testing. Features are grouped by the four functional modules defined in the SRS, plus cross-cutting non-functional requirements. Where a feature is marked **not implemented** in the current version per the SRS change history, it is listed for traceability but will be verified as not present rather than functionally exercised.*

### ***Module 1 \- User Onboarding & Routine Configuration***

| *Feature* | *SRS Reference* | *Implementation Status* | *Test Focus* |
| :---- | :---- | :---- | :---- |
| *Register Account* | *UC-1.1.1* | *Implemented* | *Valid registration (min. 2-char display name, min. 8-char password), inline validation, password strength indicator, account creation in Supabase Auth \+ user\_profiles, navigation to onboarding. Invalid inputs: short password, invalid email, missing fields. Duplicate email handling.* |
| *Login* | *UC-1.1.2* | *Implemented* | *Valid login, navigation to HomeFragment or last onboarding step based on onboarding\_completed. Invalid credentials, missing email/password, inactive internet connection.* |
| *Request Password Reset* | *UC-1.1.3* | *Implemented* | *Email format validation inline, reset email dispatch via Supabase Auth, navigation to confirmation screen. Invalid email format, unregistered email.* |
| *Reset Password (Confirm)* | *UC-1.1.4* | *Implemented* | *Reset token validation via email link, new password entry/confirmation (min. 8 chars, match validation), navigation back to LoginFragment. Expired or invalid token, mismatched passwords.* |
| *Configure Target Bedtime* | *UC-1.2.1* | *Implemented* | *Time-picker selection, persistence to user\_profiles.target\_bedtime, rescheduling WindDownNotificationWorker (T-30 / T-15), estimated routine start preview update. Invalid LocalTime values.* |
| *Select Routine Activities* | *UC-1.2.2* | *Implemented* | *Grid loading from activity\_library, selection bounds (2–5 activities), Next button enable/disable logic, card disable at max selection, category filtering without losing selection. Fewer than 2 selected, more than 5 attempted.* |
| *Sequence Routine Activities* | *UC-1.2.3* | *Implemented* | *Drag-and-drop reordering via ItemTouchHelper, remove activity, reactive duration recalculation, Confirm Routine persistence to routine\_configurations (is\_active \= true, previous set to false). Empty sequence, single activity edge cases.* |
| *Edit Routine* | *UC-1.2.4* | *Implemented* | *Edit mode pre-population with active routine, add/remove within 2–5 bound, new active configuration insertion, previous deactivation, re-render on RoutineHomeFragment.* |
| *Grant Health Connect Permissions* | *UC-1.3.1* | *Implemented* | *Health Connect availability check, permission dialog launch (ActivityResultLauncher), grant result acceptance (all / partial / denied without rerequesting), persistence to user\_profiles.health\_connect\_granted, banner behavior when skipped. Device without Health Connect installed, user denial.* |
| *Skip Health Connect Setup* | *UC-1.3.2* | *Implemented* | *Warning dialog display, skip confirmation, banner flag in SharedPreferences, HealthConnectUnavailableBanner on CompanionFragment, advancement to OnboardingSummaryFragment.* |
| *Update Target Bedtime (Settings)* | *UC-1.4.1* | *Implemented* | *SettingsFragment time-picker, PATCH to user\_profiles, reschedule wind-down reminder, success snackbar.* |
| *Toggle Wind-Down Reminders* | *UC-1.4.2* | *Implemented* | *Toggle persistence to SharedPreferences, registration/cancellation of WindDownNotificationWorker OneTimeWorkRequests, immediate UI reflection.* |
| *Toggle Morning Sleep Score Notification* | *UC-1.4.3* | *Implemented* | *Toggle persistence, MorningSyncWorker result notification enable/disable, morning notification when composite score \> 80\.* |
| *Manage Health Connect Permissions* | *UC-1.4.4* | *Implemented* | *Grant status check via HealthConnectManager.getGrantedPermissions(), color-coded status chips, Health Connect system settings Intent, re-check on resume, PATCH update on re-grant.* |
| *Logout* | *UC-1.4.5* | *Implemented* | *Supabase session invalidation, local token clearing, navigation to LoginFragment. Confirmation dialog behavior.* |
| *Delete Account* | *UC-1.4.6* | *Implemented* | *Confirmation dialog, cascading deletion across all user-associated tables, Supabase Auth user deletion, token clearing, navigation to RegistrationFragment. RLS enforcement during deletion.* |
| *View Profile* | *UC-1.5.1* | *Implemented* | *Concurrent reads of user\_profiles, routine\_sessions, reward\_ledger, identity section (letter avatar), stats summary (streak, longest streak, routines completed, companion stage), quick action buttons.* |
| *Edit Display Name* | *UC-1.5.2* | *Implemented* | *Inline editable field, min. 2-character validation, PATCH to user\_profiles.display\_name, avatar regeneration, reactive refresh across UI components (including Friends Leaderboard).* |

### 

### ***Module 2 — Gamified Nightly Engagement***

| *Feature* | *SRS Reference* | *Implementation Status* | *Test Focus* |
| :---- | :---- | :---- | :---- |
| *Start Nightly Routine* | *UC-2.1.1* | *Implemented* | *Active routine configuration loading, RoutineExecutionFragment start screen, 60-minute background session timer, wake lock activation, first activity screen render. Routine already completed today, no active configuration.* |
| *Complete Nightly Routine* | *UC-2.1.2* | *Implemented* | *Final activity completion, routine\_sessions row insertion (is\_completed \= true), RewardCalculationUseCase (BASE\_TOKEN\_AWARD × streak multiplier, flat XP), atomic credit\_rewards RPC, streak increment, longest streak update, RoutineCompletionOverlay, evolution\_pending flag. 60-minute timer expiry, no internet connection.* |
| *View Companion* | *UC-2.2.1* | *Implemented* | *CompanionFragment initialization, reward\_ledger reads, CompanionEvolutionUseCase stage determination, XP progress bar, token balance, last night's sleep quality card, evolution animation play, late-sync check before 12:00 PM, HealthConnectUnavailableBanner. First-time user (no prior session), missing Health Connect permissions.* |
| *Customize Shleepy* | *UC-2.2.2* | *Implemented* | *Shop item loading from ShopRepository, inventory merge, outfit grid rendering, real-time illustration update on equip, Buy/Equip/Equipped states.* |
| *Purchase Shop Item* | *UC-2.2.3* | *Implemented* | *Token balance sufficiency validation, purchase confirmation dialog, atomic token deduction via RewardRepository.deductTokens, user\_inventory insertion, card state change Buy → Equip, reactive token balance update. Insufficient tokens (Buy button disabled, cost greyed out), already-owned item.* |
| *Equip Shop Item* | *UC-2.2.4* | *Implemented* | *InventoryRepository.setEquippedOutfit, user\_profiles.outfit\_equipped update, previous equipped replacement (one at a time), button state toggling (Equip ↔ Equipped), CompanionFragment re-render.* |
| *Unequip Item* | *UC-2.2.5* | ***Not Implemented*** | *Verified as absent from the build; retained for reference only. Per SRS v2.0 change history, packaged outfits make unequip unnecessary.* |
| *View Leaderboard* | *UC-2.3.1* | *Implemented* | *Accepted friends loading, ranking by current streak descending (tiebreaker: most recent routine completion), top 10 friend cards, user pinned at 10th if outside top 10, pull-to-refresh, screen resume reload, empty state (no friends).* |
| *Send Friend Request* | *UC-2.3.2* | *Implemented* | *AddFriendBottomSheet email input, inline email format validation, user\_id lookup in user\_profiles, self-request prevention, duplicate PENDING/ACCEPTED prevention, friendships row insertion (status \= PENDING), "Request Sent" confirmation, bottom sheet dismissal. (Friend-request push notifications deferred per SRS v1.1 — verified as not sent.)* |
| *Accept Friend Request* | *UC-2.3.3* | *Implemented* | *FriendRequestsFragment pending incoming requests list, Accept button, status update to ACCEPTED via PostgREST, mutual leaderboard inclusion, row removal, leaderboard refresh.* |
| *Decline Friend Request* | *UC-2.3.4* | *Implemented* | *Decline button, status update to DECLINED, silent (no requester notification), row removal.* |

### ***Module 3 — Sleep Quality Monitoring***

| *Feature* | *SRS Reference* | *Implementation Status* | *Test Focus* |
| :---- | :---- | :---- | :---- |
| *View Sleep Quality Score* | *UC-3.1.1* | *Implemented* | *CompanionFragment SleepQualityCardView states (Loading, Success, No Data), MorningSyncWorker provisional score (\~9:00 AM), SleepFinalizationWorker re-sync (\~5:00 PM), circular gauge with color gradient, plain-language quality label, Retry button in No Data state, late-sync before 12:00 PM, HealthConnectUnavailableBanner. Missing Health Connect permissions, last sync \> 48 hours ago.* |
| *Retry Sleep Data Sync* | *UC-3.1.2* | *Implemented* | *Manual Retry tap, loading shimmer state, HealthConnectManager.readSleepData() re-invocation, heart rate and step (movement) reads, SleepQualityProcessingUseCase composite computation, persistence via SleepRecordRepository.saveSleepRecord(), HR baseline update (user\_profiles.hr\_baseline\_bpm), transition No Data → Success. Data still unavailable after retry.* |

### 

### ***Module 4 — Routine Auditing & Analytics (Deferred / Not Implemented)***

*Per SRS v2.0 (change history v1.3 and v2.0), the Module 4 use cases UC-4.1.1 through UC-4.3.2 are **not implemented** in the current version and are retained for reference as deferred scope:*

- *UC-4.1.1 View Weekly Analytics Dashboard — Not Implemented*  
- *UC-4.1.2 Navigate Weekly Analytics — Not Implemented*  
- *UC-4.1.3 View Monthly Analytics Dashboard — Not Implemented*  
- *UC-4.1.4 Navigate Monthly Analytics — Not Implemented*  
- *UC-4.2.1 View Weekly Progress Report — Not Implemented*  
- *UC-4.2.2 Export Weekly Progress Report — Not Implemented*  
- *UC-4.3.1 View Monthly Progress Overview — Not Implemented*  
- *UC-4.3.2 Export Monthly Progress Report — Not Implemented*

***In the currently implemented analytics module**, AnalyticsDashboardFragment provides a seven-day detail view (one day at a time) and a 30-day sleep quality trend (trailing average line moving seven days at a time) with generated insights. These are tested as part of the available analytics surface.*

### 

### 

### ***Non-Functional Features***

| *Feature* | *SRS Reference* | *Test Focus* |
| :---- | :---- | :---- |
| *App launch performance* | *Performance NFR* | *Correct start destination (RegistrationFragment / onboarding step / HomeFragment) within 3 seconds on mid-range device under normal network.* |
| *Screen transition performance* | *Performance NFR* | *Navigation Component transitions within 300 ms of user tap.* |
| *Leaderboard refresh performance* | *Performance NFR* | *Updated leaderboard within 3 seconds of manual refresh under normal network.* |
| *Lottie animation performance* | *Performance NFR* | *Companion idle animation load and play within 1 second; evolution transition without frame drops.* |
| *Status feedback* | *Performance / Reliability NFR* | *Loading, success, error, and retry states after registration, login, routine completion, morning sync, friend request actions.* |
| *Row Level Security* | *Security NFR* | *Each authenticated user can only read/write their own data across all Supabase tables; no cross-user data access.* |
| *Session token storage* | *Security NFR* | *Supabase session tokens stored only in app private storage (EncryptedSharedPreferences), never written to logs.* |
| *HTTPS communication* | *Security NFR* | *All client-server communication exclusively over HTTPS.* |
| *Authentication via Supabase Auth* | *Security NFR* | *Account creation, login, session refresh, password reset managed exclusively through Supabase Auth.* |
| *Data exposure limits* | *Security NFR* | *No personal info, routine data, or sleep records exposed outside accepted friend network.* |
| *WorkManager background scheduling* | *Reliability NFR* | *All background tasks (MorningSyncWorker, SleepFinalizationWorker, MissedSessionCheckerWorker, AuditBackfillWorker) executed via WorkManager; wind-down reminder via exact AlarmManager; execution across app lifecycle, device restarts, low-memory.* |
| *Worker retry / backoff* | *Reliability NFR* | *MorningSyncWorker and SleepFinalizationWorker retry with WorkManager backoff; SleepFinalizationWorker re-syncs at \~5:00 PM when no completed SleepSessionRecord available; manual retry (UC-3.1.2).* |
| *Reward/inventory consistency* | *Reliability NFR* | *Equipped outfit stored as single column (user\_profiles.outfit\_equipped); background audit/backfill operations idempotent; atomic RPC operations (credit\_rewards, equip\_item).* |
| *Streak accuracy across missed nights* | *Reliability NFR* | *MissedSessionCheckerWorker scheduled morning execution maintains streak and companion devolution state even when app not opened.* |
| *In-app update check* | *Module 1/External interface* | *GitHub Releases API check, APK download, SHA-256 checksum verification before package installer launch.* |
| *Offline audioscape playback* | *Module 1/External interface* | *Localized audioscapes play without network dependency.* |

## ***2.2  Features not to be Tested*** {#2.2-features-not-to-be-tested}

*The following features are explicitly excluded from the testing scope for this deliverable, either because they are outside the system boundary, not implemented in the current version, or deferred to future work per the updated SRS.*

| *Feature/Area* | *SRS Reference* | *Rationale for Exclusion* |
| :---- | :---- | :---- |
| *iOS support* | *SRS 2.3 Constraints (Software Limitations)* | *Noctra is developed exclusively for Android (min SDK 28). Not compatible with iOS devices.* |
| *Watch-side application* | *SRS 2.3 Constraints (Hardware Limitations)* | *Noctra does not include a watch-side application. Wear OS watches are supported only through phone companion apps.* |
| *Sleep stage classification* | *SRS 2.3 Constraints (Software Limitations)* | *Sleep stage classification (Light, Deep, REM) is outside the measurement scope. Sleep stage data is used only to count wake periods for the Movement Score; stage-level data is not used for composite scoring.* |
| *Clinical diagnosis or treatment* | *SRS §1.1 System Overview* | *Noctra is not a clinical sleep intervention as it does not diagnose or treat sleep disorders, does not provide medical advice, and does not restrict smartphone use.* |
| *UC-2.2.5 Unequip Item* | *SRS Module 2 (UC-2.2.5)* | *Marked **Not Implemented** in v?.0. Packaged outfits mean one outfit is always equipped and equipping another replaces it. No separate unequip action exists.* |
| *UC-4.1.1 through UC-4.3.2 (all Module 4 use cases)* | *SRS Module 4 Implementation Status* | *Marked **Not Implemented** in v?.0; retained for reference as deferred scope. Weekly/monthly calendar views, progress reports, and report export were intentionally left out of the analytics redesign.* |
| *Friend-request push notifications* | *SRS Change History v1.1; UC-2.3.2 Postconditions* | *Deferred to future work. No push notification is sent in version ?.0; verified only by confirming absence.* |
| *Supabase Storage usage* | *SRS Definitions (Supabase Storage)* | *Not used in version ?.0 because progress report export (UC-4.2.2, UC-4.3.2) is not implemented.* |
| *Supabase RPC invocation by client* | *SRS Definitions (Supabase RPC)* | *Not invoked by the version ?.0 client; rewards and outfit equipping are written through PostgREST, with a database trigger (equip\_default\_outfit) handling default outfit equipping.* |
| *Non-Filipino / non-college-student populations* | *SRS 2.3 Constraints (Scope Constraints)* | *System is designed and validated exclusively for Filipino college students enrolled in tertiary education.* |
| *Budget/low-end device-specific performance tuning* | *SRS 2.3 Constraints (Hardware Limitations)* | *Testing targets mid-range devices representative of the population; extreme low-end device optimization is out of scope.* |

## ***3.3  Testing Tools and Environment*** {#3.3-testing-tools-and-environment}

*Testing is conducted in a controlled environment that mirrors the production architecture described in the SDD, using a dedicated Supabase test project and physical/emulated Android devices.*

### 

### ***Server Under Test***

| *Element* | *Configuration* |
| :---- | :---- |
| *Backend platform* | *Dedicated Supabase test project provisioned from supabase\_migrations.sql* |
| *Database* | *PostgreSQL with seeded users, activities, shop items, and test data* |
| *Security* | *RLS policies and RPC functions (credit\_rewards, equip\_item) enabled* |
| *Services* | *Supabase Auth, PostgREST, Realtime, Storage (Storage provisioned but not exercised by v?.0 client)* |
| *API access* | *Postman/curl for direct REST verification of PostgREST endpoints* |

### 

### ***Mobile Devices***

| *Element* | *Configuration* |
| :---- | :---- |
| *OS* | *Android 9 (API level 28\) through the latest supported release* |
| *Device mix* | *Physical Android devices and emulators, at least one mid-range device representative of the target population (Filipino college students)* |
| *Build under test* | *com.noctra.app, versionName 1.2.8 (MVP)* |
| *Installation* | *APK installation on physical devices and emulators; in-app update path tested via GitHub Releases API* |

### 

### ***Wearables***

| *Element* | *Configuration* |
| :---- | :---- |
| *Device type* | *Paired consumer-grade, non-Wear OS Health Connect-compatible smartwatch with brand health application actively syncing* |
| *Supported brands* | *Zepp (Amazfit), Mi Fitness (Xiaomi/Redmi), Samsung Health, Google Health (Fitbit/Pixel), Garmin Connect, Huawei Health through Health Sync* |
| *Wear OS support* | *Samsung Galaxy Watch, Pixel Watch supported through phone companion apps (no watch-side app installed)* |
| *Data capture* | *Synthetic sleep, heart rate, and step data injected where physical capture is impractical* |
| *Health Connect* | *Google Health Connect installed and configured on the test device; read access to sleep and heart rate data granted* |

### 

### ***Network Conditions***

| *Condition* | *Purpose* |
| :---- | :---- |
| *Normal broadband / mobile data* | *Baseline functional and performance testing* |
| *Throttled connections* | *Performance NFR verification under degraded bandwidth* |
| *Airplane mode / offline* | *Offline audioscape playback verification; graceful degradation for server-dependent features* |

### 

### ***Build and Test Tooling***

| *Tool* | *Purpose* |
| :---- | :---- |
| *Android Studio* | *IDE, build, and debug environment* |
| *Gradle* | *Build automation; testDebugUnitTest for unit tests, connectedDebugAndroidTest for instrumented tests* |
| *JUnit 4* | *Unit test framework for pure Kotlin domain logic* |
| *Espresso* | *UI instrumentation testing for Fragment-based screens* |
| *AndroidJUnitRunner* | *Instrumented test runner* |
| *ADB* | *Device control, log capture, APK installation* |
| *Logcat* | *Runtime log collection for evidence and incident diagnosis* |
| *Supabase SQL editor and logs* | *Backend state verification, RLS policy auditing, RPC execution review* |
| *Layout Inspector* | *UI rendering verification* |

### 

### ***Test Data***

| *Data Set* | *Purpose* |
| :---- | :---- |
| *Synthetic accounts* | *Accounts at each onboarding stage (unregistered, registered-not-onboarded, onboarded, onboarded-with-sleep-data)* |
| *Streaks* | *Long streaks, broken streaks, streak boundary conditions (midnight arithmetic)* |
| *Sleep signals* | *Complete signals, partial signals (missing HR or steps), missing signals, no-data nights* |
| *Edge dates* | *Month boundaries, year boundaries, post-midnight session attribution* |
| *Friend networks* | *Small, medium, and large friend networks for leaderboard ranking and pagination* |
| *Rewards* | *Token balance scenarios (sufficient, insufficient, zero), inventory ownership states* |

3. # ***Test Cases*** {#test-cases}

## ***3.n  Case-n*** {#3.n-case-n}

### ***3.n.1  Purpose*** {#3.n.1-purpose}

### ***3.n.2  Inputs*** {#3.n.2-inputs}

### ***3.n.3  Expected Outputs & Pass/Fail Criteria*** {#3.n.3-expected-outputs-&-pass/fail-criteria}

### ***3.n.4  Test Procedure*** {#3.n.4-test-procedure}

## ***3.1 Module 1 \- User Onboarding & Routine Configuration***

### 

### ***3.1.1-01 Register Account \- Valid Input (UC-1.1.1)***

***3.1.1-01.1 Purpose***  
	  
*Verify that a new user can successfully register with valid inputs, creating a Supabase Auth user record and corresponding user\_profiles row, then navigating to onboarding. Traced to SRS UC-1.1.1 (Register Account). SDD component: AuthRepository.register(), AuthViewModel.*

***3.1.1-01.2 Inputs***

* *Display name: "Maria Clara" (≥ 2 characters)*  
* *Email: "maria.clara@university.edu.ph" (valid format, not previously registered)*  
* *Password: "SecurePass123" (≥ 8 characters)*  
* *Network: Active internet connection*  
* *Device state: Fresh install, no existing Noctra account*

***3.1.1-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Register button enabled only after all fields pass inline validation; password strength indicator updates in real time; tapping Register calls supabase.auth.signUpWith(Email); on success, a new Supabase Auth user record and user\_profiles row are created; system navigates to BedtimeConfigFragment (onboarding Step 1).*  
* ***Fail:** Any field fails validation and button remains disabled; account not created; navigation does not occur; error message displayed instead of success.*


***3.1.1-01.4 Test Procedure***

1. *Launch the app on a physical device or emulator with internet.*  
2. *On RegistrationFragment, enter a valid display name (≥ 2 chars), valid email, and valid password (≥ 8 chars).*  
3. *Observe inline validation on focus loss and password strength indicator in real time.*  
4. *Confirm the Register button becomes enabled.*  
5. *Tap Register.*  
6. *Verify navigation to BedtimeConfigFragment.*  
7. *Check Supabase Auth dashboard or PostgREST query to confirm user\_profiles row exists for the new user.*

### ***3.1.1-02 Register Account – Invalid Password (UC-1.1.1)***

***3.1.1-02.1 Purpose***

*Verify that registration is blocked when the password is shorter than 8 characters. Traced to SRS UC-1.1.1. SDD component: PasswordStrengthEvaluator, AuthViewModel.*

***3.1.1-02.2 Inputs***

* *Display name: "Juan Dela Cruz"*  
* *Email: "juan@university.edu.ph"*  
* *Password: "abc123" (6 characters, below minimum)*  
* *Network: Active internet connection*

***3.1.1-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Password strength indicator shows weak/insufficient; Register button remains disabled; inline validation error displayed beneath password field; no Supabase Auth account created.*  
* ***Fail:** Register button becomes enabled despite short password; account created with invalid password.*

***3.1.1-02.4 Test Procedure***

1. *On RegistrationFragment, enter valid display name and email.*  
2. *Enter a password with fewer than 8 characters.*  
3. *Observe that the Register button stays disabled.*  
4. *Attempt to tap Register (should not respond).*  
5. *Confirm no account appears in Supabase Auth.*

### ***3.1.1-03 Register Account – Invalid Email Format (UC-1.1.1)***

***3.1.1-03.1 Purpose***

*Verify that registration is blocked when the email format is invalid. Traced to SRS UC-1.1.1. SDD component: AuthViewModel, inline validation logic.*

***3.1.1-03.2 Inputs***

* *Display name: "Ana Santos"*  
* *Email: "not-an-email" (malformed)*  
* *Password: "ValidPass123"*  
* *Network: Active internet connection*

***3.1.1-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Email field shows inline validation error; Register button remains disabled; no account creation attempt.*  
* ***Fail:** System accepts malformed email and attempts registration.*

***3.1.1-03.4 Test Procedure***

1. *On RegistrationFragment, enter valid display name and password.*  
2. *Enter an email without @ or domain.*  
3. *Observe inline validation error and disabled Register button.*  
4. *Confirm no network request to Supabase is triggered (check Logcat).*

### ***3.1.1-04 Register Account – Duplicate Email (UC-1.1.1)***

***3.1.1-04.1 Purpose***

	*Verify that registering with an already-registered email is handled gracefully. Traced to SRS	UC-1.1.1. SDD component: AuthRepository.register(), Supabase Auth.*

***3.1.1-04.2 Inputs***

* *Display name: "Duplicate User"*  
* *Email: "existing@university.edu.ph" (previously registered in test data)*  
* *Password: "AnotherPass123"*  
* *Network: Active internet connection*

***3.1.1-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Supabase Auth returns an error for duplicate email; system displays an error message (e.g., "Account already exists"); no duplicate user\_profiles row created; user remains on RegistrationFragment.*  
* ***Fail:** System crashes or silently creates a second account for the same email.*

***3.1.1-04.4 Test Procedure***

1. *Use a test account pre-registered in the Supabase test project.*  
2. *On RegistrationFragment, attempt to register with the same email.*  
3. *Observe error message displayed.*  
4. *Confirm user remains on RegistrationFragment.*  
5. *Query Supabase to confirm only one user\_profiles row exists for that email.*

---

### ***3.1.1-05 Register Account – No Internet Connection (UC-1.1.1)***

***3.1.1-05.1 Purpose***

*Verify that registration fails gracefully without network connectivity. Traced to SRS UC-1.1.1 (Preconditions: active internet connection). SDD component: AuthRepository, Supabase client.*

***3.1.1-05.2 Inputs***

* *Display name: "Offline User"*  
* *Email: "offline@university.edu.ph"*  
* *Password: "OfflinePass123"*  
* *Network: Airplane mode / offline*

***3.1.1-05.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** System detects no internet; displays error snackbar/dialog (e.g., "No internet connection"); no Supabase call attempted; user remains on RegistrationFragment.*  
* ***Fail:** System hangs, crashes, or falsely indicates success while offline.*

***3.1.1-05.4 Test Procedure***

1. *Enable airplane mode on the test device.*  
2. *On RegistrationFragment, enter all valid fields.*  
3. *Tap Register.*  
4. *Observe offline error feedback.*  
5. *Confirm no entry in Supabase Auth for the new user.*  
6. *Restore connectivity and verify normal behavior resumes.*

### ***3.1.2-01 Login – Valid Credentials, Onboarding Complete (UC-1.1.2)***

***3.1.2-01.1 Purpose***  
	*Verify that a returning user with completed onboarding logs in and is routed to HomeFragment. Traced to SRS UC-1.1.2 (Login). SDD component: AuthRepository.login(), AuthViewModel.*

***3.1.2-01.2 Inputs***

* *Email: "onboarded@university.edu.ph" (registered, onboarding\_completed \= true)*  
* *Password: "ValidPass123"*  
* *Network: Active internet connection*

***3.1.2-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** supabase.auth.signInWith(Email) succeeds; system reads onboarding\_completed from user\_profiles; navigates to HomeFragment.*  
* ***Fail:** User navigates to onboarding despite completion; login fails with valid credentials; wrong destination screen.*

***3.1.2-01.4 Test Procedure***

1. *Launch app; on LoginFragment, enter valid registered email and password.*  
2. *Tap Log In.*  
3. *Verify navigation to HomeFragment (not onboarding).*  
4. *Confirm session token stored in local app storage (EncryptedSharedPreferences).*

### ***3.1.2-02 Login – Valid Credentials, Onboarding Incomplete (UC-1.1.2)***

***3.1.2-02.1 Purpose***

	*Verify that a returning user with incomplete onboarding is routed to the last saved onboarding step. Traced to SRS UC-1.1.2. SDD component: AuthViewModel, OnboardingViewModel.*

***3.1.2-02.2 Inputs***

* *Email: "partial@university.edu.ph" (registered, onboarding\_completed \= false, last step \= ActivityLibrary)*  
* *Password: "ValidPass123"*  
* *Network: Active internet connection*


***3.1.2-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Login succeeds; system reads onboarding\_completed \= false; navigates to the last saved onboarding step (e.g., ActivityLibraryFragment).*  
* ***Fail:** User sent to HomeFragment despite incomplete onboarding; or sent to wrong onboarding step.*

***3.1.2-02.4 Test Procedure***

1. *Seed a test user with onboarding\_completed \= false and a recorded last onboarding step.*  
2. *Log in with that user’s credentials.*  
3. *Verify navigation lands on the last completed onboarding step, not HomeFragment.*  
 


### ***3.1.2-03 Login – Invalid Credentials (UC-1.1.2)***

***3.1.2-03.1 Purpose***  
	*Verify that login fails with incorrect email or password. Traced to SRS UC-1.1.2. SDD component: AuthRepository.login().*

***3.1.2-03.2 Inputs***

* *Email: "nonexistent@university.edu.ph"*  
* *Password: "WrongPassword123"*  
* *Network: Active internet connection*

***3.1.2-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Supabase Auth returns invalid credentials error; system displays error message; user remains on LoginFragment.*  
* ***Fail:** System allows login with wrong credentials or crashes.*

***3.1.2-03.4 Test Procedure***

1. *On LoginFragment, enter an unregistered email or wrong password.*  
2. *Tap Log In.*  
3. *Observe error message displayed.*  
4. *Confirm user remains on LoginFragment.*

### ***3.1.2-04 Login – Missing Inputs (UC-1.1.2)***

***3.1.2-04.1 Purpose***  
	  
*Verify that the Log In button remains disabled when email or password fields are empty. Traced to SRS UC-1.1.2. SDD component: AuthViewModel, inline validation.*  
	  
***3.1.2-04.2 Inputs***

* *Email: "" (empty)*  
* *Password: "ValidPass123"*  
* *Network: Active internet connection*

***3.1.2-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Log In button disabled; inline validation error shown for empty email; no authentication attempt.*  
* ***Fail:** Button enabled with empty fields; Supabase call attempted.*

***3.1.2-04.4 Test Procedure***

1. *On LoginFragment, leave email empty and enter a password.*  
2. *Observe Log In button state (disabled).*  
3. *Confirm no network request in Logcat.*

### ***3.1.2-05 Login – No Internet Connection (UC-1.1.2)***

***3.1.2-05.1 Purpose***

	*Verify login failure under offline conditions. Traced to SRS UC-1.1.2 (Preconditions: active internet connection). SDD component: AuthRepository.*

***3.1.2-05.2 Inputs***

* *Email: "onboarded@university.edu.ph"*  
* *Password: "ValidPass123"*  
* *Network: Airplane mode / offline*

***3.1.2-05.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Offline error displayed; no Supabase sign-in attempt; user remains on LoginFragment.*  
* ***Fail:** System hangs or falsely reports success offline.*

***3.1.2-05.4 Test Procedure***

1. *Enable airplane mode.*  
2. *Enter valid credentials on LoginFragment.*  
3. *Tap Log In.*  
4. *Observe offline error feedback.*  
5. *Restore connectivity.*

### ***3.1.3-01 Request Password Reset – Valid Email (UC-1.1.3)***

***3.1.3-01.1 Purpose***

	*Verify that requesting a password reset with a valid registered email dispatches a reset email via Supabase Auth and navigates to confirmation screen. Traced to SRS UC-1.1.3. SDD component: AuthRepository.resetPassword().*

***3.1.3-01.2 Inputs***

* *Email: "registered@university.edu.ph" (registered account)*  
* *Network: Active internet connection*

***3.1.3-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Email format validated inline; "Send Reset Link" enabled; supabase.auth.resetPasswordForEmail() called; system navigates to PasswordResetConfirmationFragment with instruction to check inbox.*  
* ***Fail:** Reset email not sent; user not navigated to confirmation screen.*

***3.1.3-01.4 Test Procedure***

1. *On LoginFragment, tap "Forgot Password" to reach ForgotPasswordFragment.*  
2. *Enter a registered email address.*  
3. *Tap "Send Reset Link."*  
4. *Verify navigation to PasswordResetConfirmationFragment.*  
5. *Check Supabase Auth logs or test inbox for reset email dispatch.*

### ***3.1.3-02 Request Password Reset – Invalid Email Format (UC-1.1.3)***

***3.1.3-02.1 Purpose***

*Verify that the "Send Reset Link" button is disabled for invalid email format. Traced to SRS UC-1.1.3. SDD component: AuthViewModel, inline validation.*

***3.1.3-02.2 Inputs***

* *Email: "invalid-email"*  
* *Network: Active internet connection*

***3.1.3-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Inline email validation error; button disabled; no reset email dispatched.*  
* ***Fail:** Button enabled with malformed email.*

***3.1.3-02.4 Test Procedure***

1. *On ForgotPasswordFragment, enter an email without valid format.*  
2. *Observe "Send Reset Link" button remains disabled.*  
3. *Confirm no Supabase reset request in Logcat.*

### ***3.1.3-03 Request Password Reset – Unregistered Email (UC-1.1.3)***

***3.1.3-03.1 Purpose***

*Verify behavior when reset requested for an unregistered email. Traced to SRS UC-1.1.3. SDD component: Supabase Auth resetPasswordForEmail().*

***3.1.3-03.2 Inputs***

* *Email: "unregistered@university.edu.ph" (not in user\_profiles)*  
* *Network: Active internet connection*

***3.1.3-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Supabase Auth handles per its standard (typically sends no email but returns success to prevent enumeration); system still navigates to PasswordResetConfirmationFragment with generic confirmation message.*  
* ***Fail:** System reveals whether email exists (security issue); crashes.*

***3.1.3-03.4 Test Procedure***

1. *Enter an unregistered email on ForgotPasswordFragment.*  
2. *Tap "Send Reset Link."*  
3. *Verify navigation to confirmation screen without exposing email existence.*

### ***3.1.3-04 Request Password Reset – No Internet (UC-1.1.3)***

***3.1.3-04.1 Purpose***

*Verify offline handling of password reset request. Traced to SRS UC-1.1.3 (Preconditions: active internet connection). SDD component: AuthRepository.*

***3.1.3-04.2 Inputs***

* *Email: "registered@university.edu.ph"*  
* *Network: Airplane mode / offline*

***3.1.3-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Offline error displayed; no Supabase request; user remains on ForgotPasswordFragment.*  
* ***Fail:** System hangs or falsely indicates email sent.*

***3.1.3-04.4 Test Procedure***

1. *Enable airplane mode.*  
2. *Enter registered email and tap "Send Reset Link."*  
3. *Observe offline error feedback.*  
4. *Restore connectivity.*

### ***3.1.4-01 Reset Password (Confirm) – Valid Token and Matching Passwords (UC-1.1.4)***

***3.1.4-01.1 Purpose***

*Verify that a user can confirm a password reset with a valid token and matching new passwords (≥ 8 chars), updating the password in Supabase Auth and returning to LoginFragment. Traced to SRS UC-1.1.4. SDD component: AuthRepository.updatePassword(), supabase.auth.updateUser().*

***3.1.4-01.2 Inputs***

* *Reset token: Valid, non-expired (from email link)*  
* *New password: "NewSecurePass123" (≥ 8 chars)*  
* *Confirm password: "NewSecurePass123" (matches)*  
* *Network: Active internet connection*

***3.1.4-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Both fields match and meet minimum length; supabase.auth.updateUser() called with new password; on success, navigated to LoginFragment with confirmation message ("Password updated successfully. Please log in.").*  
* ***Fail:** Password not updated; navigation error; mismatch not caught.*

***3.1.4-01.4 Test Procedure***

1. *Use a valid reset link from a previously requested reset.*  
2. *On the reset screen, enter and confirm a new password (≥ 8 chars, matching).*  
3. *Tap "Reset Password."*  
4. *Verify navigation to LoginFragment.*  
5. *Confirm success message displayed.*  
6. *(Optional) Log in with new password to verify update.*

### ***3.1.4-02 Reset Password (Confirm) – Expired or Invalid Token (UC-1.1.4)***

***3.1.4-02.1 Purpose***

*Verify that an expired or invalid reset token is rejected. Traced to SRS UC-1.1.4 (Preconditions: reset link has not expired). SDD component: Supabase Auth token validation.*

***3.1.4-02.2 Inputs***

* *Reset token: Expired or tampered*  
* *New password: "NewSecurePass123"*  
* *Confirm password: "NewSecurePass123"*  
* *Network: Active internet connection*

***3.1.4-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Supabase Auth rejects token; error message displayed (e.g., "Invalid or expired reset link"); user remains on reset screen or redirected appropriately.*  
* ***Fail:** Token accepted despite expiration; password changed without valid token.*

***3.1.4-02.4 Test Procedure***

1. *Use an expired reset link (or manually expire token in test Supabase).*  
2. *Attempt to enter new password and confirm.*  
3. *Observe token validation error.*  
4. *Confirm password not changed.*

### ***3.1.4-03 Reset Password (Confirm) – Mismatched Passwords (UC-1.1.4)***

***3.1.4-03.1 Purpose***

*Verify that mismatched new password and confirm fields block submission. Traced to SRS UC-1.1.4. SDD component: AuthViewModel, inline validation.*

***3.1.4-03.2 Inputs***

* *New password: "NewSecurePass123"*  
* *Confirm password: "DifferentPass123"*  
* *Network: Active internet connection*

***3.1.4-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** "Reset Password" button disabled; inline error shown (passwords do not match); no updateUser() call.*  
* ***Fail:** Button enabled despite mismatch.*

***3.1.4-03.4 Test Procedure***

1. *On reset screen, enter different values in new password and confirm fields.*  
2. *Observe button disabled state.*  
3. *Confirm no Supabase update request in Logcat.*

### ***3.1.4-04 Reset Password (Confirm) – Password Below Minimum Length (UC-1.1.4)***

***3.1.4-04.1 Purpose***

*Verify that a new password shorter than 8 characters is rejected. Traced to SRS UC-1.1.4. SDD component: AuthViewModel, validation logic.*

***3.1.4-04.2 Inputs***

* *New password: "short" (\< 8 chars)*  
* *Confirm password: "short"*  
* *Network: Active internet connection*

***3.1.4-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Button disabled; inline error indicates minimum 8 characters required; no update attempted.*  
* ***Fail:** Short password accepted.*

***3.1.4-04.4 Test Procedure***

1. *Enter a password under 8 characters in both fields.*  
2. *Verify button remains disabled.*  
3. *Confirm no network request.*

### ***3.1.5-01 Configure Target Bedtime – Onboarding (UC-1.2.1)***

***3.1.5-01.1 Purpose***

*Verify that during onboarding Step 1, a user can select a target bedtime, which is persisted and used to reschedule wind-down reminders. Traced to SRS UC-1.2.1. SDD component: OnboardingViewModel, UserProfileRepository.updateBedtime(), WindDownNotificationScheduler.*

***3.1.5-01.2 Inputs***

* *Target bedtime: 22:30 (valid LocalTime)*  
* *Screen: BedtimeConfigFragment*  
* *Network: Active internet connection*  
* *Precondition: User authenticated, on onboarding Step 1*

***3.1.5-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Time-picker displays selected value; estimated routine start preview updates reactively; tapping Next confirms selection; user\_profiles.target\_bedtime PATCHed via Supabase PostgREST; WindDownNotificationWorker rescheduled at T-30 and T-15; navigation to ActivityLibraryFragment.*  
* ***Fail:** Bedtime not saved; alarm not rescheduled; wrong navigation target.*

***3.1.5-01.4 Test Procedure***

1. *On BedtimeConfigFragment, open time-picker.*  
2. *Select 22:30.*  
3. *Observe estimated start time preview update.*  
4. *Tap Next.*  
5. *Verify navigation to ActivityLibraryFragment.*  
6. *Check Supabase user\_profiles for updated target\_bedtime.*  
7. *Verify WorkManager has WindDownNotificationWorker scheduled for T-30 / T-15 relative to 22:30.*

### ***3.1.5-02 Configure Target Bedtime \- Settings Post-Onboarding (UC-1.4.1)***

***3.1.5-02.1 Purpose***

*Verify that a fully onboarded user can update target bedtime via SettingsFragment. Traced to SRS UC-1.4.1 (Update Target Bedtime). SDD component: SettingsViewModel, UserProfileRepository.updateBedtime().*

***3.1.5-02.2 Inputs***

* *New target bedtime: 23:00*  
* *Screen: SettingsFragment \> Routine Management*  
* *Network: Active internet connection*  
* *Precondition: User authenticated and onboarded*

***3.1.5-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Time-picker pre-loaded with current bedtime; user selects 23:00; confirmation triggers PATCH to user\_profiles.target\_bedtime; wind-down alarm rescheduled; success snackbar ("Bedtime updated") displayed.*  
* ***Fail:** Bedtime not updated in database; alarm not rescheduled; no confirmation feedback.*

***3.1.5-02.4 Test Procedure***

1. *Navigate to SettingsFragment from UserProfileFragment.*  
2. *Open time-picker under Routine Management.*  
3. *Select 23:00 and confirm.*  
4. *Observe success snackbar.*  
5. *Verify user\_profiles.target\_bedtime updated in Supabase.*  
6. *Verify WindDownNotificationWorker rescheduled.*

---

### ***3.1.5-03 Configure Target Bedtime – Invalid Time (UC-1.2.1 / UC-1.4.1)***

***3.1.5-03.1 Purpose***

*Verify that invalid LocalTime values are rejected during bedtime configuration. Traced to SRS UC-1.2.1 / UC-1.4.1. SDD component: OnboardingViewModel / SettingsViewModel.*

***3.1.5-03.2 Inputs***

* *Target bedtime: Invalid LocalTime (e.g., 25:00 or malformed input)*  
* *Screen: BedtimeConfigFragment or SettingsFragment*

***3.1.5-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** System validates selected value is a valid LocalTime; invalid value rejected; no PATCH sent; no alarm rescheduled.*  
* ***Fail:** Invalid time persisted or alarm scheduled for invalid time.*

***3.1.5-03.4 Test Procedure***

1. *Attempt to set bedtime to an invalid time value.*  
2. *Observe validation rejection.*  
3. *Confirm no database or WorkManager changes.*

### ***3.1.5-04 Configure Target Bedtime – No Internet (UC-1.4.1)***

***3.1.5-04.1 Purpose***  
	  
*Verify offline handling when updating bedtime. Traced to SRS UC-1.4.1 (Preconditions: active internet connection). SDD component: SettingsViewModel, UserProfileRepository.*

***3.1.5-04.2 Inputs***

* *New target bedtime: 21:00*  
* *Network: Airplane mode / offline*

***3.1.5-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** PATCH request fails; error feedback shown; bedtime not persisted; user remains on SettingsFragment.*  
* ***Fail:** System falsely reports success while offline.*

***3.1.5-04.4 Test Procedure***

1. *Enable airplane mode.*  
2. *On SettingsFragment, change bedtime and confirm.*  
3. *Observe error feedback.*  
4. *Confirm Supabase not updated (check after restoring connection).*

### ***3.1.6-01 Select Routine Activities – Minimum Bound (2 Activities) (UC-1.2.2)***

***3.1.6-01.1 Purpose***

*Verify that selecting exactly 2 activities enables the Next button (minimum bound met). Traced to SRS UC-1.2.2. SDD component: OnboardingViewModel.selectedActivities, ActivityLibraryFragment.*

***3.1.6-01.2 Inputs***

* *Activity grid loaded from RoutineRepository.getAllActivities()*  
* *User selects exactly 2 activity cards*  
* *Precondition: Bedtime configuration completed (Step 1 done)*

***3.1.6-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Selection counter shows "2 selected — add up to 3 more"; Next button enabled; user can advance to RoutineSequenceFragment.*  
* ***Fail:** Next button remains disabled with 2 selected; navigation blocked.*

***3.1.6-01.4 Test Procedure***

1. *On ActivityLibraryFragment, browse activity grid.*  
2. *Tap exactly 2 activity cards to select them.*  
3. *Observe counter and Next button state (enabled).*  
4. *Tap Next; verify navigation to RoutineSequenceFragment.*

### ***3.1.6-02 Select Routine Activities – Maximum Bound (5 Activities) (UC-1.2.2)***

***3.1.6-02.1 Purpose***

*Verify that selecting 5 activities disables unselected cards (maximum bound reached). Traced to SRS UC-1.2.2. SDD component: OnboardingViewModel.*

***3.1.6-02.2 Inputs***

* *User selects 5 activity cards (maximum allowed)*

***3.1.6-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Counter shows "5 selected"; all unselected cards enter disabled visual state; no further selection possible; Next button enabled.*  
* ***Fail:** 6th activity can be selected; unselected cards remain clickable at max.*

***3.1.6-02.4 Test Procedure***

1. *Select 5 activities on the grid.*  
2. *Attempt to tap a 6th unselected card.*  
3. *Verify card is disabled and not selectable.*  
4. *Confirm Next button is enabled.*

### ***3.1.6-03 Select Routine Activities – Below Minimum (UC-1.2.2)***

***3.1.6-03.1 Purpose***

*Verify that fewer than 2 selected activities keeps the Next button disabled. Traced to SRS UC-1.2.2. SDD component: OnboardingViewModel.*

***3.1.6-03.2 Inputs***

* *User selects 0 or 1 activity*

***3.1.6-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Next button disabled; counter reflects selection count (e.g., "1 selected — add 1 more"); user cannot advance.*  
* ***Fail:** Navigation allowed with \< 2 activities.*

***3.1.6-03.4 Test Procedure***

1. *Select only 1 activity (or none).*  
2. *Observe Next button remains disabled.*  
3. *Attempt to tap Next; confirm no navigation.*  
 


### ***3.1.6-04 Select Routine Activities – Category Filtering Preserves Selection (UC-1.2.2)***

***3.1.6-04.1 Purpose***

*Verify that filtering by category chip updates the grid without affecting existing selections. Traced to SRS UC-1.2.2. SDD component: ActivityLibraryFragment, OnboardingViewModel.*

***3.1.6-04.2 Inputs***

* *Pre-select 2 activities*  
* *Tap a category chip (e.g., "Breathing", "Journaling")*

***3.1.6-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Grid updates to show filtered activities; previously selected activities remain selected; counter unchanged; Next button state preserved.*  
* ***Fail:** Selections cleared when filtering; counter resets.*

***3.1.6-04.4 Test Procedure***

1. *Select 2 activities.*  
2. *Tap a category chip to filter.*  
3. *Verify selected cards remain highlighted and counter unchanged.*  
4. *Clear filter; verify all activities and selections restored.*

### ***3.1.6-05 Select Routine Activities – No Activities Loaded (UC-1.2.2)***

***3.1.6-05.1 Purpose***

*Verify empty-state handling when RoutineRepository.getAllActivities() returns no activities. Traced to SRS UC-1.2.2 (Preconditions: activities loaded from activity\_library). SDD component: RoutineRepository, ActivityLibraryFragment.*

***3.1.6-05.2 Inputs***

* *Test Supabase seed data: activity\_library table empty*  
* *Precondition: User on ActivityLibraryFragment*

***3.1.6-05.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Empty state displayed (e.g., "No activities available"); Next button disabled; no crash.*  
* ***Fail:** Crash or blank screen with no guidance.*

***3.1.6-05.4 Test Procedure***

1. *Seed test database with zero activities.*  
2. *Navigate to ActivityLibraryFragment.*  
3. *Observe empty state UI.*  
4. *Confirm Next button disabled.*

### ***3.1.7-01 Sequence Routine Activities – Drag-and-Drop Reorder and Confirm (UC-1.2.3)***

***3.1.7-01.1 Purpose***

*Verify that a user can reorder selected activities via drag-and-drop, see reactive duration recalculation, and persist the sequence as the active routine configuration. Traced to SRS UC-1.2.3. SDD component: ItemTouchHelper, OnboardingViewModel.saveRoutineConfiguration(), RoutineRepository.saveRoutineConfiguration().*

***3.1.7-01.2 Inputs***

* *3 pre-selected activities (e.g., Reading: 10 min, Breathing: 5 min, Journaling: 10 min)*  
* *Screen: RoutineSequenceFragment*  
* *Network: Active internet connection*

***3.1.7-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Drag handle reorders rows; total duration label updates reactively (e.g., 25 min); tapping Confirm Routine inserts routine\_configurations row with is\_active \= true; previous configs set to is\_active \= false; navigation to HealthConnectSetupFragment.*  
* ***Fail:** Order not saved; duration not recalculated; previous active config not deactivated.*

***3.1.7-01.4 Test Procedure***

1. *On RoutineSequenceFragment, observe initial order and total duration.*  
2. *Drag an activity row to a new position.*  
3. *Verify row re-numbers and total duration recalculates.*  
4. *Tap Remove on one row (optional sub-test).*  
5. *Tap "Confirm Routine."*  
6. *Verify navigation to HealthConnectSetupFragment.*  
7. *Query Supabase routine\_configurations to confirm new active row and deactivated previous rows.*

### ***3.1.7-02 Sequence Routine Activities \- Remove Activity (UC-1.2.3)***

***3.1.7-02.1 Purpose***

*Verify that removing an activity from the sequence re-numbers remaining rows and recalculates duration. Traced to SRS UC-1.2.3. SDD component: ItemTouchHelper, OnboardingViewModel.*

***3.1.7-02.2 Inputs***

* *Sequence of 3 activities*  
* *Tap remove button on one row*

***3.1.7-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Activity removed; remaining rows re-numbered (1, 2); total duration reduced accordingly; sequence still valid if ≥ 2 activities remain.*  
* ***Fail:** Rows not re-numbered; duration unchanged.*

***3.1.7-02.4 Test Procedure***

1. *With 3 activities sequenced, tap remove on the middle row.*  
2. *Verify remaining 2 rows are re-numbered 1 and 2\.*  
3. *Verify total duration updated.*

### ***3.1.8-01 Edit Routine – Successful Edit (UC-1.2.4)***

***3.1.8-01.1 Purpose***

*Verify that an onboarded user can edit their active routine, inserting a new active routine\_configurations row and deactivating the previous one. Traced to SRS UC-1.2.4. SDD component: OnboardingViewModel.saveRoutineConfiguration(), RoutineRepository, RoutineHomeFragment.*

***3.1.8-01.2 Inputs***

* *User authenticated and fully onboarded*  
* *Active routine\_configurations record exists*  
* *Screen: RoutineHomeFragment \> "Edit Routine"*  
* *Network: Active internet connection*

***3.1.8-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Edit mode pre-populates with current activities; modifications within 2–5 bound; new routine\_configurations row inserted with is\_active \= true; previous configuration’s is\_active set to false; RoutineHomeFragment re-renders with updated preview and duration.*  
* ***Fail:** Old config remains active; duplicate active rows; preview not updated.*

***3.1.8-01.4 Test Procedure***

1. *On RoutineHomeFragment, tap "Edit Routine."*  
2. *Modify activity selection or sequence (within 2–5 bound).*  
3. *Tap "Confirm Routine."*  
4. *Verify return to RoutineHomeFragment with updated routine preview.*  
5. *Query Supabase: only one routine\_configurations row with is\_active \= true for this user.*

### ***3.1.8-02 Edit Routine – No Active Routine (UC-1.2.4)***

***3.1.8-02.1 Purpose***

*Verify behavior when no active routine configuration exists (precondition not met). Traced to SRS UC-1.2.4 (Preconditions: an active routine\_configurations record exists). SDD component: RoutineHomeViewModel.*

***3.1.8-02.2 Inputs***

* *User onboarded but no routine\_configurations row*  
* *Screen: RoutineHomeFragment*

***3.1.8-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** "Edit Routine" unavailable or appropriate empty-state guidance shown; no crash.*  
* ***Fail:** Crash or null reference error.*


***3.1.8-02.4 Test Procedure***

1. *Use a test user with onboarding completed but no routine saved.*  
2. *Open RoutineHomeFragment.*  
3. *Observe empty state or disabled Edit Routine action.*

### ***3.1.8-03 Edit Routine – Routine Started Tonight (UC-1.2.4)***

***3.1.8-03.1 Purpose***  
	*Verify that editing is blocked if the routine has already been started/completed tonight. Traced to SRS UC-1.2.4 (Preconditions: routine has not been started tonight). SDD component: RoutineHomeViewModel, routine\_sessions check.*

***3.1.8-03.2 Inputs***

* *routine\_sessions row exists for today with is\_completed \= true*  
* *User attempts to tap "Edit Routine"*

***3.1.8-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Edit blocked; user informed that routine is already active/completed for tonight.*  
* ***Fail:** Edit allowed, potentially corrupting tonight’s session data.*

***3.1.8-03.4 Test Procedure***

1. *Seed a routine\_sessions row for today with completion.*  
2. *Attempt to edit routine.*  
3. *Verify block or informative message.*

### ***3.1.9-01 Grant Health Connect Permissions – All Granted (UC-1.3.1)***

***3.1.9-01.1 Purpose***

*Verify that granting all Health Connect permissions (Sleep Sessions, Heart Rate, background read) records the result and advances onboarding. Traced to SRS UC-1.3.1. SDD component: HealthConnectManager, HealthConnectViewModel, UserProfileRepository.updateHealthConnectGranted().*

***3.1.9-01.2 Inputs***

* *Screen: HealthConnectSetupFragment (onboarding Step 4\)*  
* *Health Connect: Installed and supported*  
* *User action: Tap "Grant Permissions" → approve all in system dialog*  
* *Network: Active internet connection*

***3.1.9-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** System dialog launched via ActivityResultLauncher; user approves all; health\_connect\_granted set true in user\_profiles via PATCH; onboarding advances to OnboardingSummaryFragment; Health Data status card shows granted status.*  
* ***Fail:** Permissions not recorded; onboarding stalls; no PATCH sent.*

***3.1.9-01.4 Test Procedure***

1. *On HealthConnectSetupFragment, confirm Health Connect availability check passes.*  
2. *Tap "Grant Permissions."*  
3. *Approve Sleep Sessions and Heart Rate in the system dialog.*  
4. *Verify navigation to OnboardingSummaryFragment.*  
5. *Check user\_profiles.health\_connect\_granted \= true in Supabase.*  
6. *Observe status card on summary screen.*

### ***3.1.9-02 Grant Health Connect Permissions – Partial Granted (UC-1.3.1)***

***3.1.9-02.1 Purpose***

*Verify that partial permission grants are accepted without rerequesting, and sleep scoring adapts. Traced to SRS UC-1.3.1. SDD component: HealthConnectViewModel, SleepQualityProcessingUseCase.*

***3.1.9-02.2 Inputs***

* *User approves Sleep Sessions but denies Heart Rate (or vice versa)*  
* *Precondition: Health Connect installed*


***3.1.9-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Result (partial) accepted as final; no re-request dialog; health\_connect\_granted updated accordingly; composite score computed from available signals with weight redistribution if needed.*  
* ***Fail:** System repeatedly prompts for denied permission; crash on missing signal.*

***3.1.9-02.4 Test Procedure***

1. *In system dialog, grant only one of two permissions.*  
2. *Verify app accepts result and advances.*  
3. *Confirm no second permission dialog appears.*  
4. *Verify sleep scoring works with available data (partial data flag set if applicable).*

### ***3.1.9-03 Grant Health Connect Permissions – All Denied (UC-1.3.1)***

***3.1.9-03.1 Purpose***

*Verify that denying all permissions is accepted and sleep monitoring remains inactive. Traced to SRS UC-1.3.1. SDD component: HealthConnectViewModel, HealthConnectUnavailableBanner.*

***3.1.9-03.2 Inputs***

* *User denies all permissions in system dialog*

***3.1.9-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Denied result accepted; health\_connect\_granted remains false; HealthConnectUnavailableBanner flagged for CompanionFragment next day; onboarding advances.*  
* ***Fail:** App blocks onboarding or crashes on denial.*

***3.1.9-03.4 Test Procedure***

1. *Deny all permissions in Health Connect dialog.*  
2. *Verify onboarding continues to summary.*  
3. *Confirm banner flag set for next app open.*  
 


### ***3.1.9-04 Grant Health Connect Permissions – Health Connect Not Installed (UC-1.3.1)***

***3.1.9-04.1 Purpose***

*Verify handling when Health Connect is unavailable on the device. Traced to SRS UC-1.3.1 (Preconditions: Health Connect is installed and supported). SDD component: HealthConnectManager.checkAvailability().*

***3.1.9-04.2 Inputs***

* *Device/emulator without Health Connect installed*

***3.1.9-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** checkAvailability() returns false; appropriate UI state shown (e.g., skip option or unavailability message); no crash.*  
* ***Fail:** Crash when attempting permission check.*

***3.1.9-04.4 Test Procedure***

1. *Run on emulator/device without Health Connect.*  
2. *Navigate to HealthConnectSetupFragment.*  
3. *Observe graceful unavailability handling.*

### ***3.1.10-01 Skip Health Connect Setup – Skip Confirmed (UC-1.3.2)***

***3.1.10-01.1 Purpose***

*Verify that skipping Health Connect sets the banner flag and advances onboarding. Traced to SRS UC-1.3.2. SDD component: HealthConnectViewModel, SharedPreferences, OnboardingViewModel.*

***3.1.10-01.2 Inputs***

* *Screen: HealthConnectSetupFragment*  
* *User action: Tap "Skip for Now" → confirm "Skip Anyway" in warning dialog*

***3.1.10-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Warning dialog displayed; on confirmation, health\_connect\_granted remains false; banner flag set in SharedPreferences; HealthConnectUnavailableBanner scheduled for CompanionFragment; navigation to OnboardingSummaryFragment.*  
* ***Fail:** Banner not set; onboarding stalls; permissions granted despite skip.*

***3.1.10-01.4 Test Procedure***

1. *On HealthConnectSetupFragment, tap "Skip for Now."*  
2. *Confirm "Skip Anyway" in warning dialog.*  
3. *Verify navigation to OnboardingSummaryFragment.*  
4. *Check SharedPreferences for banner flag.*  
5. *Reopen app next day; verify banner appears on CompanionFragment.*

### ***3.1.10-02 Skip Health Connect Setup – Skip Cancelled (UC-1.3.2)***

***3.1.10-02.1 Purpose***

*Verify that cancelling the skip dialog keeps the user on HealthConnectSetupFragment. Traced to SRS UC-1.3.2. SDD component: HealthConnectViewModel.*

***3.1.10-02.2 Inputs***

* *User taps "Skip for Now" then cancels the warning dialog*

***3.1.10-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Dialog dismissed; user remains on HealthConnectSetupFragment; no banner flag set.*  
* ***Fail:** User advanced to summary without confirming skip.*

***3.1.10-02.4 Test Procedure***

1. *Tap "Skip for Now."*  
2. *Tap cancel/back in warning dialog.*  
3. *Verify still on HealthConnectSetupFragment.*

### ***3.1.11-01 Toggle Wind-Down Reminders – ON (UC-1.4.2)***

***3.1.11-01.1 Purpose***

*Verify that enabling wind-down reminders registers two WindDownNotificationWorker tasks at T-30 and T-15. Traced to SRS UC-1.4.2. SDD component: SettingsViewModel, WindDownNotificationScheduler, WorkManager.*

***3.1.11-01.2 Inputs***

* *Screen: SettingsFragment \> Notifications*  
* *Precondition: Target bedtime configured in user\_profiles*  
* *Toggle state: OFF → ON*

***3.1.11-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Preference saved to SharedPreferences; two WindDownNotificationWorker OneTimeWorkRequests registered with WorkManager at T-30 and T-15 relative to bedtime; toggle switch reflects ON immediately.*  
* ***Fail:** Workers not scheduled; toggle not updated.*

***3.1.11-01.4 Test Procedure***

1. *On SettingsFragment, ensure bedtime is set (e.g., 22:00).*  
2. *Toggle Wind-Down Reminders to ON.*  
3. *Verify toggle animates to ON.*  
4. *Check WorkManager for scheduled workers tagged for wind-down at 21:30 and 21:45.*

### ***3.1.11-02 Toggle Wind-Down Reminders – OFF (UC-1.4.2)***

***3.1.11-02.1 Purpose***

*Verify that disabling wind-down reminders cancels pending worker tasks. Traced to SRS UC-1.4.2. SDD component: SettingsViewModel, WindDownNotificationScheduler.*

***3.1.11-02.2 Inputs***

* *Precondition: Wind-down reminders currently ON with pending workers*  
* *Toggle state: ON → OFF*

***3.1.11-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Preference saved to SharedPreferences; all pending WindDownNotificationWorker tasks cancelled via WorkManager work tag; toggle reflects OFF immediately.*  
* ***Fail:** Workers remain scheduled after toggle OFF.*

***3.1.11-02.4 Test Procedure***

1. *With reminders ON, toggle to OFF.*  
2. *Verify toggle animates to OFF.*  
3. *Check WorkManager: no pending wind-down workers for this user.*

### ***3.1.11-03 Toggle Wind-Down Reminders – No Bedtime Configured (UC-1.4.2)***

***3.1.11-03.1 Purpose***

*Verify precondition handling when no target bedtime exists. Traced to SRS UC-1.4.2 (Preconditions: target bedtime configured). SDD component: SettingsViewModel.*

***3.1.11-03.2 Inputs***

* *user\_profiles.target\_bedtime is null*  
* *User attempts to toggle Wind-Down Reminders ON*

***3.1.11-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Toggle disabled or user prompted to set bedtime first; no workers scheduled.*  
* ***Fail:** Workers scheduled with null/undefined bedtime.*

***3.1.11-03.4 Test Procedure***

1. *Use a test user with no bedtime configured.*  
2. *Attempt to enable Wind-Down Reminders.*  
3. *Verify block or prompt.*  
 


### ***3.1.12-01 Toggle Morning Sleep Score Notification – ON (UC-1.4.3)***

***3.1.12-01.1 Purpose***  
	  
*Verify that enabling morning sleep score notifications persists the preference and enables MorningSyncWorker result notifications. Traced to SRS UC-1.4.3. SDD component: SettingsViewModel, SharedPreferences.*

***3.1.12-01.2 Inputs***

* *Screen: SettingsFragment \> Notifications*  
* *Toggle state: OFF → ON*  
* *Precondition: User authenticated and onboarded*

***3.1.12-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Toggle state persisted to SharedPreferences; morning score notification enabled; will fire following morning if composite score \> 80\.*  
* ***Fail:** Preference not saved; notification channel not enabled.*

***3.1.12-01.4 Test Procedure***

1. *On SettingsFragment, toggle Morning Sleep Score Notification to ON.*  
2. *Verify toggle state persists after app restart.*  
3. *Confirm notification channel enabled (check system notification settings).*

### ***3.1.12-02 Toggle Morning Sleep Score Notification – OFF (UC-1.4.3)***

***3.1.12-02.1 Purpose***

*Verify that disabling morning sleep score notifications prevents delivery regardless of score. Traced to SRS UC-1.4.3. SDD component: SettingsViewModel.*

***3.1.12-02.2 Inputs***

* *Precondition: Morning notifications currently ON*  
* *Toggle state: ON → OFF*

***3.1.12-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Preference saved as OFF; no morning score notification delivered even if composite score \> 80\.*  
* ***Fail:** Notification sent despite toggle OFF.*

***3.1.12-02.4 Test Procedure***

1. *Toggle Morning Sleep Score Notification to OFF.*  
2. *Verify no morning notification is scheduled/delivered.*  
3. *Confirm preference persists.*

### ***3.1.13-01 Manage Health Connect Permissions – View Status (UC-1.4.4)***

***3.1.13-01.1 Purpose***

*Verify that the Health Connect Permissions row displays color-coded status chips for READ\_SLEEP and READ\_HEART\_RATE. Traced to SRS UC-1.4.4. SDD component: HealthConnectManager.getGrantedPermissions(), SettingsFragment.*

***3.1.13-01.2 Inputs***

* *Screen: SettingsFragment \> Sleep Monitoring*  
* *Precondition: Health Connect installed*

***3.1.13-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** System invokes getGrantedPermissions(); chips render green "Granted" or red "Required" for each permission type.*  
* ***Fail:** Chips not updated; incorrect status shown.*

***3.1.13-01.4 Test Procedure***

1. *Navigate to SettingsFragment \> Sleep Monitoring.*  
2. *Observe status chips for Sleep Sessions and Heart Rate.*  
3. *Revoke a permission via system settings; return to app; verify chip updates reactively on resume.*

### ***3.1.13-02 Manage Health Connect Permissions – Re-grant via System Settings (UC-1.4.4)***

***3.1.13-02.1 Purpose***

*Verify that re-granting permissions through Health Connect system settings updates user\_profiles.health\_connect\_granted. Traced to SRS UC-1.4.4. SDD component: HealthConnectManager, UserProfileRepository.updateHealthConnectGranted().*

***3.1.13-02.2 Inputs***

* *Precondition: Permissions currently denied/missing*  
* *User taps "Manage in Health Connect" → grants in system settings → returns to app*


***3.1.13-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** onResume() re-checks grant status; if now granted, PATCH to user\_profiles.health\_connect\_granted \= true; chips update to green "Granted."*  
* ***Fail:** Status not updated on return; PATCH not sent.*

***3.1.13-02.4 Test Procedure***

1. *With permissions denied, tap "Manage in Health Connect."*  
2. *Grant permissions in system Health Connect settings.*  
3. *Return to Noctra SettingsFragment.*  
4. *Verify chips update to Granted.*  
5. *Confirm user\_profiles.health\_connect\_granted \= true in Supabase.*

### ***3.1.14-01 Logout – Valid Logout (UC-1.4.5)***

***3.1.14-01.1 Purpose***

*Verify that logout invalidates the Supabase session, clears the local token, and navigates to LoginFragment. Traced to SRS UC-1.4.5. SDD component: AuthRepository.logout(), supabase.auth.signOut(), EncryptedSharedPreferences.*

***3.1.14-01.2 Inputs***

* *Precondition: User authenticated with active Supabase session*  
* *Screen: SettingsFragment \> Account Management \> "Logout"*

***3.1.14-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Confirmation dialog shown; on confirm, supabase.auth.signOut() called; session token cleared from local storage; navigation to LoginFragment within auth\_graph.*  
* ***Fail:** Token not cleared; user remains authenticated after logout.*

***3.1.14-01.4 Test Procedure***

1. *Log in as a test user.*  
2. *Navigate to SettingsFragment and tap Logout.*  
3. *Confirm in dialog.*  
4. *Verify navigation to LoginFragment.*  
5. *Confirm session token absent from EncryptedSharedPreferences.*

### ***3.1.14-02 Logout – Cancel Logout (UC-1.4.5)***

***3.1.14-02.1 Purpose***

*Verify that cancelling the logout dialog keeps the user authenticated. Traced to SRS UC-1.4.5. SDD component: SettingsFragment.*

***3.1.14-02.2 Inputs***

* *User taps Logout then cancels confirmation dialog*

***3.1.14-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Dialog dismissed; user remains on SettingsFragment; session intact.*  
* ***Fail:** User logged out despite cancelling.*

***3.1.14-02.4 Test Procedure***

1. *Tap Logout.*  
2. *Tap cancel in confirmation dialog.*  
3. *Verify still on SettingsFragment and authenticated.*

### ***3.1.15-01 Delete Account – Valid Deletion (UC-1.4.6)***

***3.1.15-01.1 Purpose***

*Verify that account deletion cascades across all user tables, deletes the Supabase Auth record, clears the session, and navigates to RegistrationFragment. Traced to SRS UC-1.4.6. SDD component: AuthRepository.deleteAccount(), supabase.auth.admin.deleteUser(), RLS policies.*

***3.1.15-01.2 Inputs***

* *Precondition: Authenticated user with data in user\_profiles, routine\_configurations, routine\_sessions, reward\_ledger, sleep\_records, user\_inventory, friendships, encouragement\_reactions*  
* *Screen: SettingsFragment \> Account Management \> "Delete Account"*

***3.1.15-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Confirmation dialog shown; on confirm, all user-associated rows deleted via cascading delete / PostgREST; Supabase Auth user record deleted; session token cleared; navigation to RegistrationFragment within auth\_graph.*  
* ***Fail:** Residual data found in any table; Auth record still exists; session not cleared.*

***3.1.15-01.4 Test Procedure***

1. *Seed a test user with data across all relevant tables.*  
2. *Navigate to Delete Account and confirm.*  
3. *Verify navigation to RegistrationFragment.*  
4. *Query Supabase: confirm zero rows for that user\_id across all tables.*  
5. *Confirm Supabase Auth user record deleted.*  
6. *Confirm session token cleared locally.*

### ***3.1.15-02 Delete Account – Cancel Deletion (UC-1.4.6)***

***3.1.15-02.1 Purpose***

*Verify that cancelling account deletion preserves all data. Traced to SRS UC-1.4.6. SDD component: SettingsFragment.*

***3.1.15-02.2 Inputs***

* *User taps Delete Account then cancels confirmation dialog*


***3.1.15-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Dialog dismissed; user remains on SettingsFragment; all data intact.*  
* ***Fail:** Account/data deleted despite cancellation.*

***3.1.15-02.4 Test Procedure***

1. *Tap Delete Account.*  
2. *Tap cancel.*  
3. *Verify data still present and user still authenticated.*

### ***3.1.16-01 View Profile – Complete Data (UC-1.5.1)***

***3.1.16-01.1 Purpose***

*Verify that the Profile tab concurrently reads user\_profiles, routine\_sessions, and reward\_ledger and renders identity, stats, and quick actions. Traced to SRS UC-1.5.1. SDD component: UserProfileViewModel, UserProfileRepository, RoutineSessionRepository, RewardRepository, CompanionEvolutionUseCase.*

***3.1.16-01.2 Inputs***

* *Precondition: Authenticated, onboarded user with existing data*  
* *Screen: UserProfileFragment (Profile tab)*

***3.1.16-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Identity section (letter avatar, display name, email); stats summary (current streak, longest streak, total routines completed, companion stage name); quick action buttons to SocialFragment and SettingsFragment visible and tappable.*  
* ***Pass:** total\_xp passed to CompanionEvolutionUseCase to derive stage name.*  
* ***Fail:** Missing data fields; companion stage incorrect; buttons non-functional.*

***3.1.16-01.4 Test Procedure***

1. *Log in as a user with streak, routines, and XP data.*  
2. *Open Profile tab.*  
3. *Verify identity section populated correctly.*  
4. *Verify stats summary matches Supabase reward\_ledger and routine\_sessions.*  
5. *Tap quick action buttons; verify navigation.*

### ***3.1.16-02 View Profile – No Data Yet (UC-1.5.1)***

***3.1.16-02.1 Purpose***

*Verify graceful empty state for a newly onboarded user with no session or reward data. Traced to SRS UC-1.5.1. SDD component: UserProfileViewModel.*

***3.1.16-02.2 Inputs***

* *Precondition: Newly onboarded user; routine\_sessions and reward\_ledger empty or default*

***3.1.16-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Profile renders with streak \= 0, longest streak \= 0, total routines \= 0; companion stage default; no crash.*  
* ***Fail:** Null pointer or blank screen.*

***3.1.16-02.4 Test Procedure***

1. *Create a fresh test user who completed onboarding but has no routines.*  
2. *Open Profile tab.*  
3. *Verify zero values and default states displayed gracefully.*

### ***3.1.17-01 Edit Display Name – Valid Edit (UC-1.5.2)***

***3.1.17-01.1 Purpose***

*Verify that editing the display name validates input (≥ 2 chars), PATCHes user\_profiles.display\_name, regenerates the letter avatar, and reactively refreshes the UI. Traced to SRS UC-1.5.2. SDD component: UserProfileViewModel.updateDisplayName(), UserProfileRepository.updateDisplayName().*

***3.1.17-01.2 Inputs***

* *Precondition: Authenticated, onboarded user on UserProfileFragment*  
* *New display name: "Maria Clara Updated" (≥ 2 chars)*

***3.1.17-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Inline editable field shown; confirm button enabled only when name ≥ 2 chars; on confirm, PATCH to user\_profiles.display\_name; label and letter avatar regenerate; displayName StateFlow refreshes all observing UI components (including Friends Leaderboard).*  
* ***Fail:** Name not updated; avatar not regenerated; other screens not refreshed.*

***3.1.17-01.4 Test Procedure***

1. *On UserProfileFragment, tap Edit icon beside display name.*  
2. *Type new name (≥ 2 chars).*  
3. *Tap confirm.*  
4. *Verify label updates and avatar regenerates.*  
5. *Navigate to Friends Leaderboard; verify updated name reflected there.*  
 


### ***3.1.17-02 Edit Display Name – Invalid Name (\< 2 chars) (UC-1.5.2)***

***3.1.17-02.1 Purpose***

*Verify that display names shorter than 2 characters are rejected. Traced to SRS UC-1.5.2. SDD component: UserProfileViewModel, inline validation.*

***3.1.17-02.2 Inputs***

* *New display name: "A" (1 character)*

***3.1.17-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Confirm button disabled; inline validation error shown; no PATCH sent.*  
* ***Fail:** Short name accepted and persisted.*

***3.1.17-02.4 Test Procedure***

1. *Enter a single-character name.*  
2. *Observe confirm button disabled.*  
3. *Confirm no Supabase update request.*

### ***3.1.17-03 Edit Display Name – No Internet (UC-1.5.2)***

***3.1.17-03.1 Purpose***

*Verify offline handling when updating display name. Traced to SRS UC-1.5.2 (Preconditions: active internet connection). SDD component: UserProfileRepository.*

***3.1.17-03.2 Inputs***

* *New display name: "Valid Name"*  
* *Network: Airplane mode / offline*

***3.1.17-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** PATCH fails; error feedback shown; name not persisted; user remains on UserProfileFragment.*  
* ***Fail:** System falsely reports success offline.*

***3.1.17-03.4 Test Procedure***

1. *Enable airplane mode.*  
2. *Attempt to edit display name and confirm.*  
3. *Observe error feedback.*  
4. *Restore connection and verify sync behavior.*

## ***3.1 Module 2 \- Gamified Nightly Engagement***

### 

### ***3.2.1-01 Start Nightly Routine \- Valid In-Window Start(UC-2.1.1)***

***3.2.1-01.1 Purpose***  
	  
*Verify that an onboarded user with an active routine, inside the routine window, no completion for tonight, and no resumable session can begin the routine and reach the first activity with the 60-minute session timer running. Traced to SRS UC-2.1.1. SDD component: RoutineHomeFragment, RoutineHomeViewModel, RoutineStartFragment, RoutineViewModel.startSession(), RoutineWindowProvider.isTimeInWindow().*

***3.2.1-01.2 Inputs***

* *Authenticated user, onboarding completed, active routine configuration (e.g. 3 activities, 30 minutes total)*   
* *Target bedtime: 22:00:00*   
* *Device time inside window (e.g. 21:45; window \= 21:30-23:00)*   
* *No routine\_sessions row with status COMPLETED for resolveRoutineScreenDate()*   
* *No local resume cache*   
* *Network: Active internet*

***3.2.1-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Routine tab shows activity preview, streak, and Begin Routine; tapping Begin navigates to RoutineStartFragment (Wind Down → loading → Ready); Start Routine inserts routine\_sessions with status PENDING and session\_date \= resolveRoutineSessionDate(now), starts the 60-minute countdown, and opens the first activity.*  
* ***Fail:** Begin Routine missing while in window; navigation fails; no PENDING row; session timer not started; crash.*


***3.2.1-01.4 Test Procedure***

1. *Confirm debug force-window and skip-completion-check are OFF (defaults).*   
2. *Set device time to 21:45 (bedtime 22:00, 30-minute routine).*   
3. *Open the Routine tab; confirm activity cards and Begin Routine. 3*  
4. *Tap Begin Routine; on the Ready panel tap Start Routine.*   
5. *Confirm the first activity renders and the session timer counts down from 60:00.*   
6. *Query routine\_sessions: new row status \= PENDING with the expected session\_date.*   
7. *Confirm reward\_ledger tokens and streak are unchanged until completion.*

### ***3.2.1-02 Start Nightly Routine \- Already Completed Tonight(UC2.1.1)***

***3.2.1-02.1 Purpose***

*Verify that after a completed routine for the current screen date, the home screen shows the completed state and does not offer Begin Routine. Traced to SRS UC-2.1.1 (routine not already completed tonight). SDD component: RoutineHomeViewModel.loadHomeState(), hasCompletedSessionForDate(), RoutineWindowProvider.resolveRoutineScreenDate().*

***3.2.1-02.2 Inputs***

* *outine\_sessions.status \= COMPLETED for resolveRoutineScreenDate()*   
* *Time after completion but still the same screen date (e.g. 22:15 after a 22:05 completion; or 00:30 after a previous-evening completion)*   
* *Network: Active internet*   
* *skip-completion-check OFF*

***3.2.1-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Home shows "All done for tonight" with streak; Begin Routine hidden; no second session row for that screen date; tokens and streak not credited twice.*  
* ***Fail:** Begin Routine still shown and starts a second session; tokens awarded twice; completed state missing while a COMPLETED row exists.*

***3.2.1-02.4 Test Procedure***

1. *Complete a valid routine with internet (or ensure a COMPLETED row exists for the screen date).*  
2. *Return to the Routine tab.*   
3. *Confirm the completed card; Begin Routine not visible.*   
4. *If still before 3 AM after midnight: force-stop and relaunch; completed state remains.*   
5. *Confirm no new session row and no extra ledger credit.*

### ***3.2.1-03 Start Nightly Routine \- No Active Routine (UC-2.1.1)***

***3.2.1-03.1 Purpose***

*Verify the empty state when the user has no active routine configuration. Traced to SRS UC-2.1.1 (active routine required). SDD component: RoutineHomeViewModel, RoutineRepository.getActiveRoutine().*

***3.2.1-03.2 Inputs***

* *Authenticated onboarded user with no active routine configuration*   
* *Network: Active internet*   
* *Any clock time*

***3.2.1-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** No-routine empty state visible; no Begin Routine; no session insert.*  
* ***Fail:** Begin Routine shown; crash; infinite loading; session created without a configuration*


***3.1.1-03.4 Test Procedure***

1. *Use a test account with no active routine.*  
2. *Open the Routine tab with internet*  
3. *Confirm the no-routine empty state.*  
4. *Confirm no Begin Routine and no routine\_session insert in logs*

### ***3.2.1-04 Start Nightly Routine \- Outside Routine Window (UC2.1.1)***

***3.1.1-04.1 Purpose***

*Verify that outside \[bedtime − duration, bedtime \+ 60\] the home shows BeforeWindow (hint and Edit only) and start is blocked. Traced to SRS UC-2.1.1. SDD component: RoutineWindowProvider.isTimeInWindow(), RoutineHomeViewModel, RoutineViewModel window-expired guard.*

	***3.2.1-04.2 Inputs***

* *Target bedtime 22:00:00, routine total 30 minutes → window 21:30-23:00*   
* *Device time e.g. 18:00 or 23:30*   
* *Active routine; not completed tonight; internet on*   
* *force-window OFF*

***3.2.1-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** SActivity list, "Routine opens at 21:30", and Edit Routine; Begin Routine hidden; if start is attempted while expired, no session row is created.*  
* ***Fail:** Begin Routine outside the window; session created outside the window; wrong open time displayed.*

***3.2.1-04.4 Test Procedure***

1. *Set time to 18:00 (before open); open Routine tab; confirm hint and Edit, no Begin.*   
2. *Set time to 23:30 (after close); refresh; same.*   
3. *Set time to 21:45; refresh; Begin Routine appears (control).*   
4. *Confirm no routine\_sessions row exists for the out-of-window attempts*

### ***3.2.1-05 Start Nightly Routine \- No Internet on Home (UC-2.1.1)***

***3.1.1-05.1 Purpose***

*Verify offline behavior when opening the Routine tab (cannot load or start). Traced to SRS UC-2.1.1 (active internet required). SDD component: ConnectivityMonitor, RoutineHomeViewModel offline state.*

***3.1.1-05.2 Inputs***

* *Airplane mode enabled before opening the Routine tab*   
* *Active routine exists on the account*   
* *No resumable session*

***3.1.1-05.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Offline banner with Retry; Begin Routine, Edit, completed, and no-routine layouts hidden; no session insert; Retry while still offline does not crash; normal state returns after reconnect.*   
* ***Fail:** Begin Routine available offline; hang or crash; false completed state.*


  
***3.2.1-05.4 Test Procedure***

1. *Enable airplane mode.*    
2. *Open the Routine tab; confirm offline UI and no Begin Routine.*   
3. *Tap Retry while still offline; confirm no crash and no session insert.*   
4. *Restore network; Retry or auto-reload; confirm normal home state.*

### ***3.2.1-06 Start Nightly Routine \- Exit Before Start(UC-2.1.1)***

***3.2.2-06.1 Purpose***

*Verify that leaving the pre-start flow does not create a session or change rewards. Traced to SRS UC-2.1.1 (alternate: user does not start). SDD component: RoutineStartFragment exit control, navigation back to routineHomeFragment.*

***3.2.2-06.2 Inputs***

* *In window; Begin Routine opened; on Wind Down or Ready panel*   
* *Start Routine not tapped*   
* *Internet on or off*

***3.2.2-06.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Exit control (or system back where allowed) returns to Routine home; no routine\_sessions row; tokens and streak unchanged; home still shows Begin Routine.*   
* ***Fail:** Session row created; ledger change; crash; stuck on the Start screen.*

***3.2.2-06.4 Test Procedure***

1. *In window, tap Begin Routine to reach the Ready panel.*   
2. *Do not tap Start Routine; tap the exit (X) control.*   
3. *Confirm return to Routine home with Begin Routine still available.*   
4. *Confirm no new routine\_sessions row and no ledger change.*

### ***3.2.1-07 Start Nightly Routine \- Session Date at 3:59 AM (UC-2.1.1)***

***3.2.2-07.1 Purpose***

*Verify that a start at 03:59 attributes session\_date to the previous calendar day. Traced to SRS UC-2.1.1 per implementation. SDD component: RoutineViewModel.startSession(), RoutineWindowProvider.resolveRoutineSessionDate().*

*Note: bedtime 03:30 cannot be selected (picker max 02:00); window always closes by 03:00, so 03:59 is outside the window. Debug build with force routine window ON is required.*

***3.2.2-07.2 Inputs***

* *Debug build: force routine window ON*   
* *Device time \= D+1 03:59:00 (D \= previous calendar day)*   
* *Active routine; no completion blocking the screen date; no resume cache 3.2 Module 2 \- Gamified Nightly Engagement Page 6 of 15*   
* *Internet ON*

***3.2.2-07.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Inserted routine\_sessions.session\_date \= D (not D+1); first activity starts*  
* ***Fail:**session\_date \= D+1; start blocked only because of the date boundary; crash at 03:59.*

***3.2.2-07.4 Test Procedure***

1. *Debug build: enable force routine window.*   
2. *Set clock to 03:59:30 on D+1.*   
3. *Routine tab → Begin Routine → Start Routine.*   
4. *Query routine\_sessions: session\_date \= D.*   
5. *Note: home "already completed" uses the 3 AM screen date and is separate from session\_date.*

### ***3.2.1-08 Start Nightly Routine \- Session Date at 4:00 AM (UC-2.1.1)***

***3.2.2-08.1 Purpose***

*Verify the boundary: a start at 04:00 attributes session\_date to the current calendar day. Traced to SRS UC-2.1.1 per implementation. SDD component: startSession(), resolveRoutineSessionDate().*

***3.2.2-08.2 Inputs***

* *Debug build: force routine window ON*   
* *Device time \= D 04:00:00*   
* *Active routine; no blocking completion; no resume cache*   
* *Internet ON*

***3.2.2-08.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** routine\_sessions.session\_date \= current calendar day; first activity runs; distinct from the 3:59 case.*  
* ***Fail:** session\_date \= previous day; start rejected; same result as 3:59.*

***3.2.2-08.4 Test Procedure***

1. *Debug build: enable force routine window.*   
2. *Set clock to 04:00:00.*   
3. *Begin Routine → Start Routine.*   
4. *Confirm session\_date \= current calendar day.*   
5. *Compare with 3.2.1-07: only the hour boundary differs; each case creates exactly one PENDING row on its date.*

### ***3.2.2-01 Complete Nightly Routine \- Valid Completion (UC-2.1.2)***

***3.2.2-01.1 Purpose***

*Verify normal completion: session status COMPLETED, Dream Tokens \= 100 × multiplier(new streak), streak \+1, overlay shows tokens and new streak, and no XP is granted at completion. Traced to SRS UC-2.1.2. SDD component: RoutineViewModel.completeSession(), RewardCalculationUseCase, RoutineSessionRepository.completeSession(), RoutineCompletionOverlayFragment.*  
***3.2.2-01.2 Inputs***

* *Streak before tonight \= S (example: S \= 0 → new streak 1 → ×1.0 → \+100 tokens)*   
* *In-window session on the final activity; 60-minute timer not expired*   
* *Internet ON*   
* *preview mode OFF*

***3.2.2-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** After Complete Routine: status \= COMPLETED; tokens\_earned \= 100 × getMultiplier(new streak); streak\_at\_completion \= new streak; xp\_earned \= 0; reward\_ledger.current\_streak \= S+1; longest\_streak updated if applicable; overlay shows \+tokens and "N day(s)"; back is ignored on the overlay; after about 4 seconds the app navigates to Companion; home later shows the completed state.*  
* ***Fail:** XP increased at completion; wrong token amount; streak not \+1; overlay missing or wrong; double credit; status still PENDING after a successful write.*

***3.2.2-01.4 Test Procedure***

1. *Record reward\_ledger before: current\_streak, token\_balance, total\_xp.*   
2. *Start a valid session; finish all activities; tap Complete Routine.*   
3. *On the overlay, confirm tokens and streak \= S+1; no XP line is required (code does not show XP).*   
4. *After auto-dismiss, query routine\_sessions and reward\_ledger.*   
5. *Confirm total\_xp is unchanged at completion.*   
6. *Reopen the Routine tab → completed state; Begin Routine hidden.*

### ***3.2.2-02 Complete Nightly Routine \- 60-Minute Timer Expiry (UC-2.1.2)***

***3.2.2-02.1 Purpose***

*Verify that session-timer expiry stops the run without completion rewards, and document the row status at expiry and the morning sleep-onset path. Traced to SRS UC-2.1.2 (timer expiry). SDD component: RoutineViewModel session timer, onSafetyNetExpired(), ReconciliationAuditUseCase.*

***3.2.2-02.2 Inputs***

* *Session started; user does not finish*   
* *60-minute in-app session timer (no debug setting shortens it; wait the full hour)*   
* *Internet ON*  
* *Morning follow-up: Health Connect sleep record with onset 0-60 minutes after routine start (for the COMPLETED path) or no sleep and date older than yesterday (for MISSED)*

***3.2.2-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** When the timer hits 0:00: resume cache cleared; app returns to Routine home; no completion overlay; no token or streak credit at expiry; routine\_sessions.status remains PENDING in Supabase (expiry does not write a new status); Resume is not offered for that session afterward. Later, the morning audit may set status to COMPLETED if sleep onset is within 0-60 minutes of start (streak \+1 on that path, no Dream Tokens on that path), or MISSED if no sleep and the date is past the grace day; otherwise the row stays PENDING until judged.*  
* ***Fail:** Auto-complete with rewards at 0:00; crash; resume still offered after expiry; status changed to COMPLETED at expiry without user completion; morning rule never runs or double-credits tokens.*

***3.2.2-07.4 Test Procedure***

1. *Start a routine; note the session id.*   
2. *Leave the session unfinished until the 60-minute timer reaches 0:00 (real wait; clock changes do not shorten the delay-based timer).*   
3. *Confirm return to home; no overlay; ledger unchanged.*   
4. *Query routine\_sessions: status still PENDING; no completion\_timestamp.*   
5. *Relaunch: no Resume dialog for that session.*   
6. *Next day (or with seeded sleep onset 0-60 min after start): run/reopen so the audit runs; confirm status may become COMPLETED with streak \+1 and no token award, or MISSED when grace expires, per determineStatus().*   
7. *Confirm tokens are not added by the morning COMPLETED path.*

### ***3.2.2-03 Complete Nightly Routine \- No Internet on Completion (UC-2.1.2)***

***3.2.2-03.1 Purpose***

*Verify completion when the network is unavailable at Complete Routine. Traced to SRS UC-2.1.2 (exception: no internet). SDD component: RoutineViewModel.completeSession() catch path, RewardCalculationUseCase.execute().*

***3.2.2-03.2 Inputs***

* *Final activity reached; Complete Routine tapped while airplane mode is ON*   
* *Session started online with a known session id (or offline start with null id)*   
* *preview mode OFF*

***3.2.2-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** No crash; no partial write (either both ledger and session update, or neither); if the overlay appears, it must not claim persisted rewards that are absent in Supabase without a clear failure path.*  
* ***Fail:** Completion overlay shows tokens/streak while reward\_ledger and routine\_sessions are unchanged in Supabase, with no retry on reconnect (silent loss of the completion; SRS postconditions unmet). Also fail if the app crashes, or if the ledger is updated but the session stays PENDING (or the reverse) after a single attempt.*

***3.2.2-03.4 Test Procedure***

1. *Start online; reach the final activity.*   
2. *Enable airplane mode; tap Complete Routine.*   
3. *Record UI (overlay vs error) and Logcat (COMPLETE SESSION FAILED if present).*   
4. *With a second online device or after reconnect without further taps: query routine\_sessions and reward\_ledger.*   
5. *Pass only if state is consistent (both written or both not) and no false success is shown as persisted; fail if overlay success is not in the database and is never reconciled.*  
6. *If still PENDING after reconnect, confirm home does not show completed and that starting again would create a second row (document as defect impact).*

   

### ***3.2.2-04 Complete Nightly Routine \- Session Date Kept from 3:59 AM Start(UC-2.1.2)***

***3.2.2-04.1 Purpose***

*Verify that completing after a 03:59 start does not move session\_date off the previous calendar day. Traced to SRS UC-2.1.2 per implementation. SDD component: startSession() sets session\_date; completeSession() updates status and completion fields only.*

***3.2.2-03.2 Inputs***

* *Debug: force routine window ON*   
* *Start at 03:59 → session\_date \= D; complete at/after 04:00*   
* *Internet ON*

***3.2.2-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** After completion, session\_date remains D; status \= COMPLETED; one token/streak credit for that row.*  
* ***Fail:** session\_date rewritten to the completion calendar day; extra rows; wrong night in insights.*

***3.2.2-04.4 Test Procedure***

1. *Force window ON; set 03:59; Start Routine; note session\_date \= D.*   
2. *Complete the routine (may be after 04:00).*   
3. *Confirm session\_date still D and status COMPLETED.*   
4. *Confirm a single credit on the ledger for that night.*

### ***3.2.2-05 Complete Nightly Routine \- Session Date Kept from 4:00 AM Start(UC-2.1.2)***

***3.2.2-05.1 Purpose***

*Verify that a 04:00 start is dated to the current calendar day through completion. Traced to SRS UC-2.1.2 per implementation. SDD component: startSession(), completeSession(). Debug build with force routine window ON is required for a 04:00 start*

***3.2.2-05.2 Inputs***

* *Debug: force routine window ON*   
* *Start at 04:00 → session\_date \= today; complete shortly after*   
* *Internet ON*

***3.2.2-05.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** session\_date remains today after completion; status \= COMPLETED; distinct from 3.2.2-04.*  
* ***Fail:** session\_date \= previous day; date moved at completion; duplicate credit.*

***3.2.2-05.4 Test Procedure***

1. *Force window ON; set 04:00:00; Start Routine.*   
2. *Confirm session\_date \= current calendar day.*   
3. *Complete; confirm session\_date unchanged and status COMPLETED.*   
4. *Compare with 3.2.2-04: only the start hour differs.*

### ***3.2.2-06 Complete Nightly Routine \- Streak Multiplier Tier Edges (UC-2.1.2)***

***3.2.2-06.1 Purpose***

*Verify Dream Tokens at both sides of every multiplier boundary using new streak \= streak before completion \+ 1\. Traced to SRS UC-2.1.2 (BASE × streak multiplier). SDD component: RewardCalculationUseCase.getMultiplier(). 3.2 Module 2 \- Gamified Nightly Engagement* 

*Tiers: SDD lists 0-2 ×1.0, 3-6 ×1.25, 7-13 ×1.5, 14+ ×2.0. SRS does not list numeric thresholds. Code uses the same thresholds on the new streak.*

***3.2.2-06.2 Inputs***

* *Valid completions with new streak in {1, 2, 3, 6, 7, 13, 14}*   
* *Expected tokens: 1 → 100, 2 → 100, 3 → 125, 6 → 125, 7 → 150, 13 → 150, 14 → 200*   
* *xp\_earned \= 0 each time*   
* *Internet ON*   
* *Streak before completion S \= newStreak − 1 (seed reward\_ledger.current\_streak in the test environment or reach it naturally)*

***3.2.2-06.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** For each new streak, tokens match the table; multiplier\_applied matches (1.0 / 1.25 / 1.5 / 2.0); streak\_at\_completion \= new streak; no XP; no off-by-one (e.g. new streak 6 → 125, new streak 7 → 150).*  
* ***Fail:** Wrong tier at any edge (1 vs 2, 2 vs 3, 6 vs 7, 13 vs 14); multiplier based on the old streak; non-exact token math.*

***3.2.2-06.4 Test Procedure***

1. *For each value N in {1, 2, 3, 6, 7, 13, 14}: set current\_streak \= N − 1 (or achieve it).*   
2. *Complete one in-window routine.*   
3. *Record tokens\_earned, multiplier\_applied, xp\_earned, streak\_at\_completion.*   
4. *Assert the expected token table above.*   
5. *Confirm overlay token text matches tokens\_earned.*

### ***3.2.2-07 Complete Nightly Routine \- System Back During Execution and Overlay (UC-2.1.2)***

***3.2.2-07.1 Purpose***

*Verify that system back cannot abandon mid-routine execution or dismiss the completion overlay. Traced to SRS UC-2.1.2 / UC-2.1.1 alternate exit. SDD component: MainActivity back blocker on locked routine screens; RoutineCompletionOverlayFragment back handling.*

***3.2.2-07.2 Inputs***

* *Mid-activity: press system back*   
* *On completion overlay: press system back*   
* *Session in progress or overlay visible*   
* *Internet ON*

***3.2.2-07.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Back during an activity does not navigate away, does not end the session, and does not change rewards; Back on the overlay is ignored until auto-dismiss (\~4s) to Companion; credits occur only at Complete Routine.*  
* ***Fail:** Back ends the session without resume cache; overlay dismisses early without credit; crash on repeated Back.*

***3.2.2-06.4 Test Procedure***

1. *Start a routine; mid-activity press system back several times; stay on the activity.*   
2. *Complete through the overlay; press back; stay on the overlay.*   
3. *Wait for auto-dismiss to Companion; confirm ledger only reflects the Complete Routine write.*  
4. *Document that pre-start exit is 3.2.1-06 and that post-kill resume is a separate path*

### ***3.2.3-01 View Companion – Valid Return with Data (UC-2.2.1)***

***3.2.2-07.1 Purpose***

*Verify that a returning onboarded user with reward and sleep history sees the Companion screen fully rendered: stage label, Sleep Points card with progress, token balance, and the idle Lottie for the current stage. Traced to SRS UC-2.2.1. SDD component: CompanionFragment, CompanionViewModel.refreshData(), CompanionEvolutionUseCase, RewardLedgerRepository.getRewardLedger().*

***3.2.3-01.2 Inputs***

* *Authenticated, onboarded user with a reward\_ledger row (e.g. token\_balance \= 350, total\_xp \= 820\)*   
* *At least one completed routine and one scored sleep\_records row*   
* *Network: Active internet*   
* *No Recap, Streak Notice or Evolution dialog pending*

***3.2.2-07.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Skeleton placeholders resolve to real content; stage label matches total\_xp (CompanionEvolutionUseCase); token pill shows 350; Sleep Points card shows “820 XP” with a progress bar; the idle Lottie for the stage plays within about 1 second; Customize button is visible; no sleep quality card or Retry control is present.*  
* ***Fail:** Skeletons never resolve; wrong stage for the XP; displayed tokens or XP differ from reward\_ledger; Lottie missing; crash.*

***3.2.2-06.4 Test Procedure***

1. *Pick a test account with completed routines and a scored sleep record; note total\_xp and token\_balance in Supabase.*   
2. *Log in with internet and open the Companion tab.*   
3. *Confirm the skeletons, then the stage label, XP card, token pill and Lottie appear.*   
4. *Compare the displayed XP and tokens with the reward\_ledger row.*   
5. *Confirm no sleep quality card or Retry control exists on this screen.*

### ***3.2.3-02 View Companion – First-Time User with No Data (UC-2.2.1)***

***3.2.2-02.1 Purpose***

*Verify that a user who has just finished onboarding, with zero sessions, XP and tokens, still sees a working Companion screen. Traced to SRS UC-2.2.1. SDD component: CompanionViewModel, RewardLedgerRepository.ensureAuditAnchor().*

***3.2.3-02.2 Inputs***

* *Brand-new account, onboarding just completed; no routine\_sessions or sleep\_records*   
* *reward\_ledger: token\_balance \= 0, total\_xp \= 0, current\_streak \= 0*   
* *equip\_default\_outfit trigger has fired*   
* *Network: Active internet*

***3.2.3-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Stage 1 (“The Depleted”) label, token pill “0”, Sleep Points “0 XP” with an empty progress bar, stage 1 idle Lottie; no infinite loading; no dialog appears.*  
* ***Fail:** Infinite skeleton or spinner; crash; blank stage label; values that are not in the ledger.*

***3.2.3-02.4 Test Procedure***

1. *Register a new account and complete onboarding (skipping Health Connect is acceptable).*   
2. *Open the Companion tab with internet.*   
3. *Confirm the skeletons resolve to stage 1, 0 tokens and 0 XP.*   
4. *Query reward\_ledger: one row with zero values.*   
5. *Confirm no evolution, morning or recap dialog appears.*

### ***3.2.3-03 View Companion – Evolution Dialog on New Stage (UC-2.2.1)***

***3.2.3-03.1 Purpose***

*Verify that crossing an XP milestone shows the evolution dialog on the Companion screen and that the new stage renders afterward. Traced to SRS UC-2.2.1 and UC-2.1.2. SDD component: CompanionViewModel.refreshData() stage comparison, CompanionFragment dialog queue (Recap, then Streak Notice, then Evolution), EvolutionDialogFragment*

***3.2.3-03.2 Inputs***

* *Debug build; account at stage N with total\_xp just below the next milestone*   
* *Alternative without debug: an unsettled scored night whose XP crosses a milestone, opened the next morning*   
* *Network: Active internet; no other dialog pending*

***3.2.3-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** After XP crosses the threshold, the Companion shows the dialog “Shleepy just moved up an energy level\!” with an “Awesome\!” button; after dismissal the new stage label and Lottie appear; the dialog does not repeat on later opens. In the morning path the recap popup shows first, XP is applied exactly once, and the “+N pts” matches the tier table.*  
* ***Fail:** No dialog after an in-process stage-up; dialog shown on every open; XP credited twice; stage label not updated; crash.*


***3.2.3-03.4 Test Procedure***

1. *Debug build: open Settings, long-press the app version, open the debug panel; note stage and total\_xp.*   
2. *Tap “Trigger Evolution Animation” (+5000 XP) and return to the Companion tab.*   
3. *Confirm the dialog text and dismiss it with “Awesome\!”.*   
4. *Confirm the new stage label and Lottie; reopen the tab and confirm no second dialog.*   
5. *Morning path: with an unsettled scored night, open the Companion next morning; confirm the recap popup, then the evolution dialog if a milestone was crossed; verify total\_xp increased exactly once.*   
6. *Optional UI check: “Preview Evolution Screen” shows the dialog with no XP or stage change.*

### ***3.2.3-04 View Companion – Late Sync Before 12:00 PM (UC-2.2.1)***

***3.2.3-04.1 Purpose***

*Verify that when last night has no sleep record and the clock is before 12:00 PM, opening the Companion attempts a late Health Connect sync. Traced to SRS UC-2.2.1. SDD component: CompanionViewModel.loadData() provisional sync, SleepSyncManager.*

***3.2.3-04.2 Inputs***

* *Device time 09:00 on day D+1*   
* *No sleep\_records row for session date D with data\_capture\_success \= true*   
* *Health Connect permissions granted; a late SleepSessionRecord for D now exists in Health Connect*   
* *Network: Active internet*

***3.2.3-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Opening the Companion triggers one sync attempt for D; a sleep\_records row for D is written with the composite score; the recap popup appears at most once for that date; no duplicate row.*  
* ***Fail:** Crash; duplicate rows for D; XP settled twice for one night; sync attempted without permission instead of returning a graceful unavailable result.*


***3.2.3-04.4 Test Procedure***

1. *On day D, make sure no successful capture exists. On D+1 before 12:00, add a sleep record for D in Health Connect.*   
2. *Open the Companion tab and watch Logcat for the sync read.*   
3. *Query sleep\_records: at most one row for D; note data\_capture\_success and the score.*   
4. *If the recap popup shows, confirm it appears once and tier XP is applied once.*   
5. *Reopen the tab before noon and confirm no second sync write or popup.*

### ***3.2.3-05 View Companion – Missing Health Connect Permission Banner (UC2.2.1)***

***3.2.3-05.1 Purpose***

*Verify that the Health Connect unavailable banner described in the SRS is absent from the build. Traced to SRS UC-2.2.1 (Main Flow, last sentence). SDD component: HealthConnectUnavailableBanner.*

***3.2.3-05.2 Inputs***

* *Onboarded account; Health Connect permissions revoked (or Health Connect not installed)*   
* *Network: Active internet; app opened on the Companion tab*

***3.2.3-05.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** No banner appears; Companion content still loads; no crash; sleep sync ends in a graceful unavailable or no-data state.*  
* ***Fail:** A banner or fix action unexpectedly appears (the UC is present), or the screen crashes or hangs when permissions are missing.*


***3.2.3-05.4 Test Procedure***

1. *Revoke Noctra’s Health Connect permissions in system settings (or use a device without Health Connect).*   
2. *Open the Companion tab with internet.*   
3. *Look for any Health Connect banner or fix action; record presence or absence.*   
4. *Confirm no crash and that Companion data loads.*   
5. *Search the source for HealthConnectUnavailableBanner and record the result as evidence.*

### ***3.2.3-06 View Companion – No Internet(UC-2.2.1)***

***3.2.3-06.1 Purpose***

*Verify that the Companion tab shows a clear offline state with Retry and recovers on reconnect. Traced to SRS UC-2.2.1 (precondition: active internet). SDD component: ConnectivityMonitor, CompanionViewModel network observer, offline view.*

***3.2.3-06.2 Inputs***

* *Airplane mode enabled before opening the Companion tab*   
* *Previously loaded account*

***3.2.3-06.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Offline layout (“No internet connection” and Retry) is shown; Companion content and shop are hidden; tapping Retry while offline does not crash; after reconnect, Retry or auto-retry restores the full content.*  
* ***Fail:** Stale content shown as live; hang or crash on Retry; content never recovers.*


***3.2.3-06.4 Test Procedure***

1. *Enable airplane mode and open the Companion tab.*   
2. *Confirm the offline layout and hidden Companion content.*   
3. *Tap Retry twice while still offline; confirm no crash.*   
4. *Restore the network, tap Retry or wait; confirm full render as in 3.2.3-01.*

### ***3.2.4-01 Customize Shleepy – Valid Open and Grid Rendering (UC-2.2.2)***

***3.2.4-01.1 Purpose***

*Verify that entering customize mode shows the full outfit catalog merged with inventory, with correct owned and equipped visuals. Traced to SRS UC-2.2.2. SDD component: CompanionFragment.toggleCustomizeMode(), CompanionViewModel shop state, ShopItemAdapter, ShopRepository.getAllItems(), InventoryRepository.getUserInventory().*

***3.2.4-01.2 Inputs***

* *Authenticated onboarded user;*   
* *Default outfit owned, the other 10 not owned*   
* *On the Companion tab in normal mode*   
* *Network: Active internet*

***3.2.4-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Tapping “Customize Your Shleepy” changes the screen in place (Shleepy moves up, bottom navigation hides, shop grid appears behind Shleepy); exactly 11 cards in a 3-column grid; Default has the equipped outline; the 10 unowned cards show price pills; no category tabs; token balance still visible.*  
* ***Fail:** Card count other than 11; missing previews; equipped card not distinguishable; bottom navigation still visible; crash; empty catalog with no explanation.*

***3.2.4-01.4 Test Procedure***

1. *On the Companion tab (online), tap “Customize Your Shleepy”.*   
2. *Confirm the transition and that bottom navigation is hidden.*   
3. *Count the cards (11) and confirm one grid with no tabs.*   
4. *Confirm Default has the equipped outline and unowned price pills match the seed costs (e.g. Cozy 50, Pajamas 100).*   
5. *Exit customize mode and confirm the bottom navigation returns and the Companion state is unchanged.*

### ***3.2.4-02 Customize Shleepy – No Internet(UC-2.2.2)***

***3.2.4-02.1 Purpose***

*Verify that customizing is unreachable offline and that a network drop in customize mode fails gracefully. Traced to SRS UC-2.2.2 (precondition: active internet). SDD component: ConnectivityMonitor, CompanionViewModel offline gate.*

***3.2.4-02.2 Inputs***

* *Variant A: airplane mode before opening the app*   
* *Variant B: customize mode open with the grid loaded, then airplane mode enabled before tapping a card*

***3.2.4-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass (A):** The offline layout from 3.2.3-06 is shown and customize mode cannot be opened.*  
* ***Pass (B):** Tapping an owned card shows the toast “Equip failed — please try again.”; confirming a purchase shows “No connection — check your internet and try again.”; no crash; reward\_ledger, user\_inventory and outfit\_equipped are unchanged; state refreshes after reconnect.*  
* ***Fail:** Grid loads or actions succeed without network; crash; tokens deducted without an inventory row; silent success.*

***3.2.4-02.4 Test Procedure***

1. *Variant A: airplane mode, open the app, confirm the offline layout and that customize cannot be opened.*   
2. *Variant B: enter customize mode online, enable airplane mode, tap an owned card and record the toast; tap an affordable unowned card and confirm; record the toast.*   
3. *Query reward\_ledger, user\_inventory and user\_profiles.outfit\_equipped: unchanged.*   
4. *Restore the network and confirm the state refreshes with no duplicate rows.*

# ***Appendix  (Test Logs)*** {#appendix-(test-logs)}

## ***A.1  Log for Test n*** {#a.1-log-for-test-n}

## ***A.2  Test Results*** {#a.2-test-results}

## ***A.3  Incident Report*** {#a.3-incident-report}

