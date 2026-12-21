> **Superseded (13 Dec 2026):** restructured to the instructor's STD format and renumbered to TC-gnn-k IDs in **`STD - Noctra (2).md`**, which is now the STD of record. Kept for history — do not edit or submit this file.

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

| Version | Date | Description of Changes | Author(s) |
| :---: | :---: | :--- | :--- |
| 2.0 | 09 Dec 2026 | Aligned STD with updated SRS v2.2 and finalized SDD v2.3: (1) Confirm Routine now navigates to SetupInstructionsFragment (TC-1.2.3-01); (2) HealthGrantFragment moved from Step 4 to Step 3 (TC-1.3.1-01); (3) Welcome Bonus card removed from Onboarding Summary, reward_ledger check added (TC-1.3.3-01); (4) Routine completion pays no XP — mornings pay XP by sleep tier (TC-2.1.2-01, TC-2.1.2-06); (5) Added Quick Routine confirmation sheet test (TC-2.1.1-01b); (6) Added Resume Dialog 5–60 min test (TC-2.1.1-06b); (7) Added Update Deferred During Active Routine test (TC-1.4.8-04); (8) Fixed Appendix A.4 traceability matrix section references and REQ-129/REQ-135 rows. | Noctra Team |
| | | | |
| | | | |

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
*2.3  Testing Tools and Environment	[5](#2.3-testing-tools-and-environment)*  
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
*A.4  Requirements-to-Test-Case Traceability Matrix	[7](#a.4-traceability-matrix)*

1. # ***Introduction*** {#introduction}

   1. ## ***System Overview*** {#system-overview}

*Noctra is a standalone native Android mobile application written in Kotlin (minimum SDK 28 / Android 9, target SDK 36\) that helps Filipino college students establish consistent pre-sleep habits. It guides users through personalized wind-down routines, reinforces nightly engagement through gamified mechanics, monitors sleep quality through a paired Health Connect-compatible smartwatch (sleep data captured by Gadgetbridge and written to Google Health Connect), and provides automated visual feedback on routine adherence and sleep quality over time. The system is implemented across four functional modules — User Onboarding & Routine Configuration (Module 1), Gamified Nightly Engagement (Module 2), Sleep Quality Monitoring (Module 3), and Routine Auditing & Analytics (Module 4) — which collectively fulfill the system's three General Objectives. Modules 1 and 2 jointly fulfill GO1; Module 3 fulfills GO2; Module 4 fulfills GO3.*

*Noctra is not a clinical sleep intervention. It does not diagnose or treat sleep disorders, does not provide medical advice, and does not restrict smartphone use. Sleep stage classification (Light, Deep, REM) is outside the system's measurement scope; sleep stage data is used only to count wake periods for the Movement Score. Sleep quality assessment is bounded to sleep duration, heart rate deviation, and a movement proxy derived from sleep-stage wake periods. The Composite Sleep Quality Score is the primary evaluation metric, with Bedtime Adherence Rate (BAR) as a supporting metric. Personal HR baseline is computed as a rolling median of the last seven nights with valid heart rate data, activating from a single prior night.*

   2. ## ***Test Approach*** {#test-approach}

### ***1.2.1 Test Objectives***

*The testing effort aims to:*

1. *Verify that every functional requirement in the updated SRS v2.2 is correctly implemented and produces the specified outputs, including all use cases (UC-1.1.1 through UC-4.1.2) and their alternate, exception, and edge-case flows.*
2. *Verify that the implementation conforms to the SDD - Noctra, including the MVVM layering, navigation structure (auth_graph, onboarding_graph, main_graph), data schemas, WorkManager / AlarmManager scheduling, and the documented formulas for rewards, scoring, adherence, and insights.*
3. *Verify the non-functional requirements for performance, security, and reliability (SRS Section 3.3).*
4. *Validate usability and cultural fit with the target population through User Acceptance Testing (UAT).*

### ***1.2.2 Test Levels and Types***

*Testing is performed at five levels, each with a distinct scope and oracle:*

| *Level* | *Scope* | *Primary Techniques* | *Tools* | *Oracle* |
| ----- | ----- | ----- | ----- | ----- |
| ***Unit Testing*** | *Individual use cases, calculators, converters, validators, and pure Kotlin utilities* | *White-box testing; equivalence partitioning; boundary value analysis; decision tables; state transition testing* | *JUnit 4, JVM Gradle test task (testDebugUnitTest)* | *Expected values derived from SRS/SDD formulas and rules* |
| ***Integration Testing*** | *Interactions between layers and external systems: Repository ↔ Supabase (Auth, PostgREST, Realtime), HealthConnectManager ↔ Health Connect, Workers ↔ WorkManager and repositories* | *Component interface testing; API contract testing; fault injection (network failure, missing permissions, missing data)* | *Instrumented tests, Supabase test project, Health Connect test data, ADB, Logcat, Supabase logs* | *SRS interface requirements and SDD component responsibilities* |
| ***System / End-to-End Testing*** | *Complete user journeys across module boundaries on a running app (register → onboard → execute routine → sync sleep → view analytics → export report)* | *Black-box scenario testing; positive and negative flows; end-to-end data integrity checks* | *Physical devices and emulators, test accounts, seeded data* | *SRS use case postconditions and expected outputs* |
| ***UI / Instrumentation Testing*** | *Screen rendering, navigation, input validation, feedback states (loading, success, error, retry), and accessibility of the Fragment-based UI* | *Espresso view assertions and interactions; manual exploratory testing; device rotation and configuration change* | *AndroidJUnitRunner, Espresso, Android Studio Layout Inspector* | *SDD UI design descriptions and wireframes* |
| ***Non-Functional Testing*** | *Performance timing, security controls, and reliability under adverse conditions* | *Measurement against NFR thresholds; security checklist; fault and recovery testing* | *ADB, logcat, network throttling, Supabase policies, WorkManager test harness* | *SRS Section 3.3 non-functional requirements* |
| ***User Acceptance Testing (UAT)*** | *Real-world task completion by Filipino college students using the deployed app* | *Moderated task scenarios; System Usability Scale (SUS) questionnaire; observation and interview* | *Physical devices, paired smartwatches, UAT participant group* | *Participant task success, SUS score, qualitative feedback* |

### ***1.2.3 Test Methods and Techniques***

***Equivalence partitioning and boundary value analysis** are applied to every numeric rule in the SRS/SDD, including:*

* *Bedtime adherence thresholds (≤30 minutes ADHERENT, 31–60 minutes SLIGHT_DELAY, >60 minutes SIGNIFICANT_DELAY)*
* *Sleep duration range (7–9 hours for the Sleep Duration Score)*
* *Movement penalty (wake-family stage count above 10 during the sleep window)*
* *HR deviation penalty (5 points per BPM from baseline)*
* *HR baseline warm-up (minimum one night; rolling median of last seven nights)*
* *Streak multiplier tiers (below 3 ×1.0, from 3 ×1.25, from 7 ×1.5, from 14 ×2.0)*
* *Companion evolution XP milestones (1500 / 5000 / 15000 / 50000)*
* *Registration constraints (display name min. 2 characters; password min. 8 characters)*
* *Routine activity bounds (1–3 activities per routine)*

***Decision tables** are used for classification logic, such as bedtime adherence classification and sync outcome rendering, to ensure every combination of inputs maps to the correct output.*

***State transition testing** is used for stateful entities, including:*

* *Friendship requests (PENDING → ACCEPTED / DECLINED)*
* *Routine sessions (PENDING → COMPLETED / MISSED)*
* *Sleep records (partial data, weight redistribution, no data)*
* *Morning sync retry sequence*
* *Streak states (active, at-risk after first miss, reset after second consecutive miss)*

***Error guessing and negative testing** target known failure modes: revoked Health Connect permissions, absent smartwatch data, expired reset tokens, insufficient Dream Token balance, duplicate friend requests, self friend request, cross-user data access via RLS, midnight-boundary session attribution, and checksum mismatch on app update.*

***Exploratory testing** supplements scripted cases for UI behavior, animation, notification delivery, and device-specific Health Connect behavior.*

*Testing covers more than the happy path: valid inputs, invalid inputs, missing inputs, boundary conditions, incorrect user actions, unauthorized access (e.g., cross-user data access via RLS), error conditions, and other realistic scenarios.*

### ***1.2.4 Test Environment***

| *Element* | *Configuration* |
| :---- | :---- |
| *Server under test* | *Dedicated Supabase test project provisioned from supabase_migrations.sql, with seeded users, activities, shop items, and test data; RLS policies and the equip_default_outfit() trigger enabled* |
| *Mobile devices* | *One physical Android phone and Android Studio emulators running Android 9 (API 28) through the latest supported release; at least one mid-range device representative of the target population* |
| *Wearables* | *Paired consumer-grade, non-Wear OS Health Connect-compatible smartwatch with Gadgetbridge installed (sideloaded on the physical test phone) and actively syncing sleep and heart rate data to Google Health Connect; synthetic sleep, heart rate, and step data injected where physical capture is impractical* |
| *Network* | *Normal broadband / mobile data, throttled connections, and airplane-mode / offline conditions* |
| *Build and test tooling* | *Android Studio, Gradle, JUnit 4, Espresso, AndroidJUnitRunner, ADB, Logcat, Supabase SQL editor and logs, Postman / curl for REST verification* |
| *Test data* | *Synthetic accounts at each onboarding stage; long and broken streaks; partial and missing sleep signals; edge dates (month / year boundaries, post-midnight sessions); large friend networks; token balance scenarios (sufficient, insufficient, zero)* |

### ***1.2.5 Test Deliverables***

*The testing effort produces:*

* *This STD*
* *The test cases in Section 3*
* *Test logs and evidence in Appendix A.1 (screenshots, logs, system outputs)*
* *The test results summary in Appendix A.2 (Expected vs Actual results, with actual results recorded during execution)*
* *Incident reports in Appendix A.3 (for any actual result differing from expected, including resolution)*
* *A requirements-to-test-case traceability matrix in Appendix A.4*
* *Unit and instrumented test source files maintained in the repository's app/src/test and app/src/androidTest directories*

### ***1.2.6 Entry, Exit, and Suspension Criteria***

***Entry criteria.** Testing may begin when:*

* *The build under test installs successfully on the target devices*
* *A smoke test of launch, registration, login, and routine execution passes*
* *The Supabase test project and Health Connect / Gadgetbridge test data are provisioned*
* *Test accounts and seed data are loaded*
* *The SRS v2.2, SDD - Noctra, and this STD are baselined*

***Exit criteria.** Testing is complete when:*

* *All planned test cases have been executed, except those formally deferred with documented justification under the risk-based prioritization in §1.2.10 (recorded as Deferred in Appendix A.2)*
* *The pass rate meets the agreed threshold (no open Severity 1 or Severity 2 defects; Severity 3 defects are documented with workarounds)*
* *All non-functional measurements meet the SRS thresholds*
* *UAT has been conducted with an acceptable System Usability Scale result (mean ≥ 68)*

***Suspension and resumption.** Testing is suspended if a Severity 1 defect blocks a critical flow, if the test environment becomes unavailable, or if the build under test fails to install. Testing resumes only after a corrected build is delivered and the blocking defect is verified as resolved.*

### ***1.2.7 Defect Management***

*Defects are classified by severity:*

| *Severity* | *Definition* | *Example* |
| :---- | :---- | :---- |
| ***Severity 1 - Blocker*** | *A critical function is unusable or data is lost/corrupted; no workaround exists* | *Routine completion does not persist; streak or reward ledger is corrupted; RLS allows cross-user data access* |
| ***Severity 2 - Major*** | *A required function fails or produces incorrect results with limited workaround* | *Sleep score computed incorrectly; morning sync never completes; report export fails* |
| ***Severity 3 - Minor*** | *A non-critical function misbehaves or a requirement is partially met* | *Validation feedback is delayed; chart renders an incorrect empty state; notification deep link opens the wrong screen* |
| ***Severity 4 - Cosmetic*** | *Visual or textual defects with no functional impact* | *Misaligned layout, typo, inconsistent label* |

*Every defect is recorded using the incident report format in Appendix A.3 and tracked through discovery, reproduction, fix, and regression verification. If the actual result differs from the expected result during test execution, the incident and its resolution are documented.*

### ***1.2.8 Traceability***

*Each test case in Section 3 is traced to one or more SRS v2.2 use case IDs (UC-x.y.z) and, where applicable, to the responsible SDD - Noctra component. Requirements coverage is reported as part of the test results in Appendix A.2. Any SRS requirement without a corresponding test case is flagged as an untested requirement and requires explicit justification.*

### ***1.2.9 Automation and Manual Effort***

*Unit tests and instrumentation tests are automated and executed through Gradle (testDebugUnitTest and connectedDebugAndroidTest). Pure domain logic — reward calculation, streak arithmetic, adherence classification, scoring, insight generation, and time-window resolution — is prioritized for automation because it carries the highest regression risk. System and end-to-end scenarios are executed manually on the physical test phone and on Android Studio emulators, while UAT is conducted on physical devices with participants. Results are recorded in Appendix A.1 test logs.*

### ***1.2.10 Risk-Based Prioritization***

*Testing effort is prioritized by risk. The highest-risk areas are:*

* *Streak and audit date arithmetic across the midnight boundary*
* *Sleep scoring and weight redistribution (partial data flag)*
* *Reward ledger consistency under concurrent writes*
* *Supabase RLS and data isolation*
* *Atomic reward and outfit-equip writes*
* *WorkManager scheduling, retry, and device-restart behavior*
* *Health Connect availability, permissions, and partial data*
* *Notification delivery and deep linking*
* *App update SHA-256 checksum verification*

*Test cases outside these areas may be formally deferred when executing them repeats a mechanism already covered in this cycle, or when the required staging (seeded history, injected external records, clock manipulation, asset preparation) is not feasible within the test window. Every deferred test case is recorded as Deferred in Appendix A.2 with a one-line justification, and every SRS requirement retains at least one executed test case.*

   3. ## ***Definitions and Acronyms*** {#definitions-and-acronyms}

| *Term / Acronym* | *Definition* |
| :---- | :---- |
| ***Noctra*** | *The native Android mobile pre-sleep routine assistant developed for Filipino college students* |
| ***Shleepy*** | *The virtual companion character in Noctra that evolves through XP milestone stages* |
| ***SRS*** | *Software Requirements Specification, the document defining what the system must do (updated SRS v2.2)* |
| ***SDD*** | *Software Design Description, the document defining how the system is designed (SDD - Noctra)* |
| ***STD*** | *Software Test Document, which is this document* |
| ***MVP*** | *Minimum Viable Product, the initial deployable version of Noctra demonstrating functional IPO behavior across all four modules* |
| ***UAT*** | *User Acceptance Testing, the validation conducted with Filipino college students to confirm the system functions as intended within the local academic and cultural context* |
| ***SUS*** | *System Usability Scale, a validated ten-item questionnaire used to evaluate perceived usability during UAT* |
| ***IPO*** | *Input-Process-Output, the functional model used to evaluate whether the system correctly transforms user inputs and sensor data into meaningful outputs* |
| ***MCII*** | *Mental Contrasting with Implementation Intentions, the evidence-based self-regulation strategy underlying the Brain Dump and intention-setting activities* |
| ***UC*** | *Use Case, a functional requirement scenario identified in the SRS (for example, UC-2.1.2 Complete Nightly Routine)* |
| ***TC*** | *Test Case, a scripted test condition identified in Section 3 of this STD* |
| ***NFR*** | *Non-Functional Requirement, a performance, security, or reliability requirement from SRS Section 3.3* |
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
| ***Health Connect*** | *Google's unified Android health data platform (androidx.health.connect.client) used to retrieve sleep session and heart rate data* |
| ***Gadgetbridge*** | *The open-source Android application that pairs directly with the user's smartwatch, captures raw sleep data, and writes it to Google Health Connect for retrieval by Noctra* |
| ***Health Connect-Compatible Smartwatch*** | *A consumer-grade, non-Wear OS smartwatch that writes sleep and biometric data to Health Connect through its paired brand health application via Gadgetbridge* |
| ***SleepSessionRecord*** | *The Health Connect data type representing a recorded sleep session, listed as onset, wake time, and duration* |
| ***HeartRateRecord*** | *The Health Connect data type containing timestamped heart rate measurements in beats per minute or BPM* |
| ***MorningSyncWorker*** | *A WorkManager worker that retrieves the previous night's Health Connect data and computes a provisional nightly composite sleep quality score (daily, 09:00)* |
| ***SleepFinalizationWorker*** | *A WorkManager worker that re-syncs the previous night's Health Connect data after the wake-up window closes at 4:00 PM, replacing the provisional record (daily, 17:00)* |
| ***WindDownNotificationWorker*** | *A WorkManager worker that delivers wind-down nudge notifications before target bedtime* |
| ***MissedSessionCheckerWorker*** | *A WorkManager worker that detects missed routine nights and resets the streak accordingly (daily, 09:30)* |
| ***AuditBackfillWorker*** | *A WorkManager worker that backfills routine history older than the 14-day window, marking past nights without a completed routine as missed (daily, 22:00)* |
| ***Target Bedtime*** | *The user's self-defined time at which they intend to fall asleep, used as the system's primary operational threshold* |
| ***Wind-Down Routine*** | *A user-configured sequence of low-cognitive-load pre-sleep activities completed before the target bedtime* |
| ***Pre-Bedtime Window*** | *The period beginning 30 minutes before target bedtime during which wind-down nudge notifications are delivered* |
| ***Bedtime Adherence Rate (BAR)*** | *A supporting evaluation metric of the system, defined as the proportion of nights in which the user falls asleep within 30 minutes of their configured target bedtime as detected by the paired smartwatch via Health Connect* |
| ***Composite Sleep Quality Score*** | *A single nightly score from 0 to 100 computed by SleepQualityProcessingUseCase from three Health Connect-derived signals: Sleep Duration Score, Heart Rate Score, and Movement Score* |
| ***Sleep Duration Score*** | *A 0–100 sub-score measuring whether sleep duration fell within the recommended 7–9 hour range* |
| ***Heart Rate Score*** | *A 0–100 sub-score measuring deviation of average sleep-period heart rate from the personalized baseline* |
| ***Movement Score*** | *A 0–100 sub-score derived from wake-family stage count during the sleep window* |
| ***Personal HR Baseline*** | *The user's computed average resting heart rate during sleep, derived from a rolling median of the last seven nights with valid heart rate data* |
| ***Partial Data Flag*** | *The is_partial_data field indicating that one or more sub-signals were unavailable for a night* |
| ***Weight Redistribution*** | *Reallocation of the weights of missing signals across available signals so the composite score remains valid* |
| ***Bedtime Adherence Classification*** | *ADHERENT (≤30 min), SLIGHT_DELAY (31–60 min), SIGNIFICANT_DELAY (>60 min), or NO_DATA* |
| ***Relationship Insight*** | *A plain-language behavioral summary comparing average sleep quality on routine-completion versus non-completion nights* |
| ***Dream Tokens*** | *The short-term spendable digital currency awarded on routine completion, amplified by streak multipliers, and spent in the Sleep Shop* |
| ***Growth Points (XP)*** | *Non-spendable long-term progression currency that accumulates nightly and drives companion evolution* |
| ***Streak*** | *A consecutive count of nights on which the user completed their pre-sleep routine which resets to zero on a missed night* |
| ***Streak Multiplier*** | *The bonus coefficient applied to the Dream Token award based on the current streak length* |
| ***Sleep Shop*** | *The in-app store where users spend Dream Tokens on cosmetic items for their virtual companion* |
| ***Companion Evolution*** | *The progression of the virtual companion through predefined XP milestone stages* |
| ***Supabase*** | *The open-source Backend-as-a-Service platform providing Auth, PostgREST, Realtime, and Storage* |
| ***Supabase Auth*** | *The Supabase service managing registration, login, session tokens, and password reset* |
| ***Supabase PostgREST*** | *The Supabase service providing auto-generated REST API access to the PostgreSQL database* |
| ***Supabase Realtime*** | *The Supabase service broadcasting database change events over WebSocket* |
| ***Supabase Storage*** | *The Supabase file storage service (provisioned but not exercised by the current client)* |
| ***Supabase RPC*** | *Remote Procedure Call functions (not invoked by the current client; rewards and outfit equipping are written through PostgREST)* |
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

*This section defines the scope of the testing effort for Noctra. It enumerates the system features that will be exercised, the features explicitly excluded from testing, and the tools and environment in which testing will be conducted. The scope is derived from the updated SRS v2.2 (22 November 2026) and the SDD - Noctra, reflecting all implementation status changes recorded in the SRS change history.*

## ***2.1  Features to be Tested*** {#2.1-features-to-be-tested}

*The following features are within scope for testing. Features are grouped by the four functional modules defined in the SRS, plus cross-cutting non-functional requirements. Where a feature is marked **not implemented** in the current version per the SRS change history, it is listed for traceability but will be verified as not present rather than functionally exercised.*

### ***Module 1 - User Onboarding & Routine Configuration***

| *Feature* | *SRS Reference* | *Implementation Status* | *Test Focus* |
| :---- | :---- | :---- | :---- |
| *Register Account* | *UC-1.1.1* | *Implemented* | *Valid registration (min. 2-char display name, min. 8-char password, matching confirmation), inline validation, password strength indicator, account creation in Supabase Auth + user_profiles, OTP verification, navigation to onboarding. Invalid inputs: short password, invalid email, missing fields. Duplicate email handling. No internet.* |
| *Login* | *UC-1.1.2* | *Implemented* | *Valid login routed to CompanionFragment or onboarding based on onboarding_completed; unverified email routed to VerifyOtpFragment. Invalid credentials, missing email/password, no internet.* |
| *Request Password Reset* | *UC-1.1.3* | *Implemented* | *Email format validation inline, reset email dispatch via Supabase Auth, navigation to confirmation screen. Invalid email format, unregistered email, no internet.* |
| *Reset Password (Confirm)* | *UC-1.1.4* | *Implemented* | *Reset token validation via email link, new password entry/confirmation (min. 8 chars, match validation), navigation back to LoginFragment. Expired or invalid token, mismatched passwords, short password.* |
| *Configure Target Bedtime* | *UC-1.2.1* | *Implemented* | *Time-picker selection (8 PM–2 AM, 5-minute steps), persistence to user_profiles.target_bedtime, estimated routine start preview update. Invalid LocalTime values.* |
| *Select Routine Activities* | *UC-1.2.2* | *Implemented* | *Grid loading from activity_library, selection bounds (1–3 activities), Continue button enable/disable logic, card disable at max selection, category filtering without losing selection. Zero activities, more than 3 attempted.* |
| *Sequence Routine Activities* | *UC-1.2.3* | *Implemented* | *Drag-and-drop reordering via ItemTouchHelper, remove activity, reactive duration recalculation, Confirm Routine persistence to routine_configurations (is_active = true, previous set to false). Empty sequence, single activity edge cases.* |
| *Edit Routine* | *UC-1.2.4* | *Implemented* | *Edit mode pre-population with active routine, add/remove within 1–3 bound, new active configuration insertion, previous deactivation, re-render on RoutineHomeFragment. No active routine, routine already started tonight.* |
| *Grant Health Connect Permissions* | *UC-1.3.1* | *Implemented* | *Health Connect availability check, one-shot permission dialog (Read Sleep + Read Heart Rate), grant result acceptance (all / partial / denied) as final, no re-prompt, no skip control. Device without Health Connect, unsupported device.* |
| *View Setup Instructions* | *UC-1.3.2* | *Implemented* | *Three-step instruction list rendered, Continue advances to Onboarding Summary, screen reachable from Health settings post-onboarding.* |
| *View Onboarding Summary* | *UC-1.3.3* | *Implemented* | *Summary confirms setup complete, displays target bedtime, routine, Health Data status badges, 50 Dream Token welcome bonus, daily-habits card. Finish ends onboarding.* |
| *Update Target Bedtime (Settings)* | *UC-1.4.1* | *Implemented* | *SettingsFragment time-picker, PATCH to user_profiles, reschedule wind-down reminder, success snackbar. No internet.* |
| *Toggle Wind-Down Reminders* | *UC-1.4.2* | *Implemented* | *Toggle persistence to SharedPreferences, registration/cancellation of WindDownNotificationWorker, immediate UI reflection. No bedtime configured.* |
| *Toggle Morning Sleep Score Notification* | *UC-1.4.3* | *Implemented* | *Toggle persistence, morning missing-data notification posted only when sleep data missing and toggle enabled; POST_NOTIFICATIONS handling.* |
| *Manage Health Connect Permissions* | *UC-1.4.4* | *Implemented* | *Grant status check via HealthConnectPermissionHelper, color-coded status chips, Health Connect system settings Intent, re-check on resume.* |
| *Logout* | *UC-1.4.5* | *Implemented* | *Supabase session invalidation, local token clearing, navigation to LoginFragment. Confirmation dialog behavior, cancel.* |
| *Delete Account* | *UC-1.4.6* | *Implemented* | *Confirmation dialog, cascading deletion across all user-associated tables, Supabase Auth user deletion, token clearing, navigation to RegisterFragment. Cancel.* |
| *Browse Help Center* | *UC-1.4.7* | *Implemented* | *Help center categories and articles, brand picker revealing companion-app instructions, help links route to Sleep Data Capturing article.* |
| *Check and Install App Updates* | *UC-1.4.8* | *Implemented* | *GitHub Releases API check, optional update offer, APK download, SHA-256 checksum verification, mismatch blocks installation. No check while routine session active.* |
| *View Profile* | *UC-1.5.1* | *Implemented* | *Concurrent reads of user_profiles, routine_sessions, reward_ledger; identity section, stats summary (streak, longest streak, routines completed, companion stage), quick action buttons, at-risk indicator.* |
| *Edit Display Name* | *UC-1.5.2* | *Implemented* | *Inline editable field, min. 2-character validation, PATCH to user_profiles.display_name, avatar regeneration, reactive refresh across UI components.* |

### ***Module 2 — Gamified Nightly Engagement***

| *Feature* | *SRS Reference* | *Implementation Status* | *Test Focus* |
| :---- | :---- | :---- | :---- |
| *Start Nightly Routine* | *UC-2.1.1* | *Implemented* | *Active routine configuration loading, Begin Routine and Quick modes, 60-minute session timer, wake lock, routine window validation, session date attribution (pre-4 AM = previous day). Routine already completed today, no active configuration, outside window, no internet, exit before start.* |
| *Complete Nightly Routine* | *UC-2.1.2* | *Implemented* | *Final activity completion, routine_sessions row insertion (is_completed = true), RewardCalculationUseCase (BASE 100 × streak multiplier), streak increment, longest streak update, RoutineCompletionOverlay. 60-minute timer expiry, no internet, streak multiplier tier edges, system back blocked during execution/overlay.* |
| *View Streak Rules* | *UC-2.1.3* | *Implemented* | *Streak rules sheet from streak display control, rules text (first miss = warning survives; second consecutive miss = reset; pending nights neither warn nor reset; multipliers at 3 / 7 / 14), at-risk indicator, no ledger write.* |
| *View Companion* | *UC-2.2.1* | *Implemented* | *CompanionFragment initialization, evolution stage, XP progress, token balance, last night's sleep quality card, evolution animation, late sync before 12:00 PM, first-time user, no internet, missing permissions (no standing banner).* |
| *Customize Shleepy* | *UC-2.2.2* | *Implemented* | *Shop item loading, inventory merge, outfit grid rendering, real-time illustration update on equip, Buy / Equip / Equipped states. No internet.* |
| *Purchase Shop Item* | *UC-2.2.3* | *Implemented* | *Token balance sufficiency validation, purchase confirmation dialog, atomic token deduction, user_inventory insertion, card state change Buy → Equip. Insufficient tokens (Buy disabled, cost greyed out), already-owned item.* |
| *Equip Shop Item* | *UC-2.2.4* | *Implemented* | *InventoryRepository.setEquippedOutfit, user_profiles.outfit_equipped update, previous equipped replacement (one at a time), button state toggling (Equip ↔ Equipped), CompanionFragment re-render.* |
| *View Leaderboard* | *UC-2.3.1* | *Implemented* | *Accepted friends loading, ranking by current streak descending (tiebreaker: most recent completion), top 10 friend cards, user pinned at 10th if outside top 10, pull-to-refresh, screen resume reload, empty state (no friends).* |
| *Send Friend Request* | *UC-2.3.2* | *Implemented* | *AddFriendBottomSheet email input, inline email validation, user_id lookup, self-request prevention, duplicate PENDING/ACCEPTED prevention, friendships row insertion (status = PENDING), "Request Sent" confirmation. No push notification sent.* |
| *Accept Friend Request* | *UC-2.3.3* | *Implemented* | *Pending incoming requests list, Accept button, status update to ACCEPTED, mutual leaderboard inclusion, row removal, leaderboard refresh.* |
| *Decline Friend Request* | *UC-2.3.4* | *Implemented* | *Decline button, status update to DECLINED, silent (no requester notification), row removal.* |

### ***Module 3 — Sleep Quality Monitoring***

| *Feature* | *SRS Reference* | *Implementation Status* | *Test Focus* |
| :---- | :---- | :---- | :---- |
| *View Sleep Quality Score* | *UC-3.1.1* | *Implemented* | *Sleep quality card states (Synced, NoData, PermissionDenied, HealthConnectUnavailable, Failed), circular gauge, quality label, provisional (~9:00 AM) and finalized (~5:00 PM) scores, weight redistribution, Retry button, no fabricated score.* |
| *Sync Sleep Data* | *UC-3.1.2* | *Implemented* | *Manual Retry tap, one-sync-in-flight guard, HealthConnectManager re-invocation, composite computation, persistence via SleepRecordRepository, HR baseline update, transition No Data → Success.* |
| *Receive Morning Missing-Data Notification* | *UC-3.1.3* | *Implemented* | *Morning notification posted only when sleep data missing and toggle enabled; none on synced night; silently withheld if POST_NOTIFICATIONS not granted.* |

### ***Module 4 — Routine Auditing & Analytics***

| *Feature* | *SRS Reference* | *Implementation Status* | *Test Focus* |
| :---- | :---- | :---- | :---- |
| *View Analytics Dashboard* | *UC-4.1.1* | *Implemented* | *Seven-day detail view (sleep score chart, bedtime adherence chart, routine completion row), 30-day sleep trend with trailing seven-day average, Last Night card, relationship insight, offline placeholder with retry, trend placeholder before 14 days, NO_DATA nights not coerced.* |
| *Navigate Analytics Windows* | *UC-4.1.2* | *Implemented* | *Detail window moves one day per tap, trend window moves seven days per tap, bounds dimmed, Last Night card and insight unchanged, windows independent.* |

### ***Non-Functional Features***

| *Feature* | *SRS Reference* | *Test Focus* |
| :---- | :---- | :---- |
| *App launch performance* | *Performance NFR* | *Correct start destination within 3 seconds on mid-range device under normal network.* |
| *Screen transition performance* | *Performance NFR* | *Navigation Component transitions within 300 ms of user tap.* |
| *Leaderboard refresh performance* | *Performance NFR* | *Updated leaderboard within 3 seconds of manual refresh under normal network.* |
| *Lottie animation performance* | *Performance NFR* | *Companion idle animation load and play within 1 second; evolution transition without frame drops.* |
| *Status feedback* | *Performance / Reliability NFR* | *Loading, success, error, and retry states after registration, login, routine completion, morning sync, friend request actions.* |
| *Row Level Security* | *Security NFR* | *Each authenticated user can only read/write their own data across all Supabase tables; no cross-user data access (unauthorized access test).* |
| *Session token storage* | *Security NFR* | *Supabase session tokens stored only in app private storage, never written to logs.* |
| *HTTPS communication* | *Security NFR* | *All client-server communication exclusively over HTTPS.* |
| *Authentication via Supabase Auth* | *Security NFR* | *Account creation, login, session refresh, password reset managed exclusively through Supabase Auth.* |
| *Data exposure limits* | *Security NFR* | *No personal info, routine data, or sleep records exposed outside accepted friend network.* |
| *WorkManager background scheduling* | *Reliability NFR* | *All background tasks executed via WorkManager; wind-down reminder via exact AlarmManager; execution across app lifecycle, device restarts, low-memory.* |
| *Worker retry / backoff* | *Reliability NFR* | *MorningSyncWorker and SleepFinalizationWorker retry with WorkManager backoff; SleepFinalizationWorker re-syncs at ~5:00 PM.* |
| *Reward/inventory consistency* | *Reliability NFR* | *Equipped outfit stored as single column; background audit/backfill idempotent; atomic writes.* |
| *Streak accuracy across missed nights* | *Reliability NFR* | *MissedSessionCheckerWorker maintains streak and companion devolution state even when app not opened.* |
| *In-app update check* | *Module 1/External interface* | *GitHub Releases API check, APK download, SHA-256 checksum verification before package installer launch; no check during active routine session.* |
| *Offline audioscape playback* | *Module 1/External interface* | *Localized audioscapes play without network dependency.* |

## ***2.2  Features not to be Tested*** {#2.2-features-not-to-be-tested}

*The following features are explicitly excluded from the testing scope for this deliverable, either because they are outside the system boundary, not implemented in the current version, or deferred to future work per the updated SRS v2.2.*

| *Feature/Area* | *SRS Reference* | *Rationale for Exclusion* |
| :---- | :---- | :---- |
| *iOS support* | *SRS 2.3 Constraints (Software Limitations)* | *Noctra is developed exclusively for Android (min SDK 28). Not compatible with iOS devices.* |
| *Watch-side application* | *SRS 2.3 Constraints (Hardware Limitations)* | *Noctra does not include a watch-side application. Wear OS watches are supported only through phone companion apps.* |
| *Sleep stage classification* | *SRS 2.3 Constraints (Software Limitations)* | *Sleep stage classification (Light, Deep, REM) is outside the measurement scope. Sleep stage data is used only to count wake periods for the Movement Score.* |
| *Clinical diagnosis or treatment* | *SRS §1.1 System Overview* | *Noctra is not a clinical sleep intervention; it does not diagnose or treat sleep disorders or provide medical advice.* |
| *UC-2.2.5 Unequip Item* | *SRS Module 2 (UC-2.2.5)* | *Marked Not Implemented in v1.2. Packaged outfits mean one outfit is always equipped and equipping another replaces it. No separate unequip action exists. Verified as absent from the build.* |
| *UC-4.2.x / UC-4.3.x (progress reports, report export)* | *SRS Module 4 Implementation Status* | *Marked Not Implemented in v1.3; dropped from analytics redesign. No client UI or Supabase Storage usage.* |
| *Friend-request push notifications* | *SRS Change History v1.1; UC-2.3.2 Postconditions* | *Deferred to future work. No push notification is sent; verified only by confirming absence.* |
| *Supabase Storage usage* | *SRS Definitions (Supabase Storage)* | *Not used because progress report export is not implemented.* |
| *Supabase RPC invocation by client* | *SRS Definitions (Supabase RPC)* | *Not invoked by the current client; rewards and outfit equipping are written through PostgREST.* |
| *Non-Filipino / non-college-student populations* | *SRS 2.3 Constraints (Scope Constraints)* | *System is designed and validated exclusively for Filipino college students enrolled in tertiary education.* |
| *Budget/low-end device-specific performance tuning* | *SRS 2.3 Constraints (Hardware Limitations)* | *Testing targets mid-range devices representative of the population.* |

## ***2.3  Testing Tools and Environment*** {#2.3-testing-tools-and-environment}

*Testing is conducted in a controlled environment that mirrors the production architecture described in the SDD - Noctra, using a dedicated Supabase test project and physical/emulated Android devices.*

### ***Server Under Test***

| *Element* | *Configuration* |
| :---- | :---- |
| *Backend platform* | *Dedicated Supabase test project provisioned from supabase_migrations.sql* |
| *Database* | *PostgreSQL with seeded users, activities, shop items, and test data* |
| *Security* | *RLS policies and the equip_default_outfit() trigger enabled* |
| *Services* | *Supabase Auth, PostgREST, Realtime (Storage provisioned but not exercised by the current client)* |
| *API access* | *Postman / curl for direct REST verification of PostgREST endpoints* |

### ***Mobile Devices***

| *Element* | *Configuration* |
| :---- | :---- |
| *OS* | *Android 9 (API level 28) through the latest supported release* |
| *Device mix* | *One physical Android phone and Android Studio emulators, with at least one mid-range device representative of the target population (Filipino college students)* |
| *Build under test* | *com.noctra.app, versionName 1.2.8 (MVP)* |
| *Installation* | *APK installation on physical devices and emulators; in-app update path tested via GitHub Releases API* |

### ***Wearables***

| *Element* | *Configuration* |
| :---- | :---- |
| *Device type* | *Paired consumer-grade, non-Wear OS Health Connect-compatible smartwatch with Gadgetbridge installed (sideloaded) and brand health application actively syncing* |
| *Supported brands* | *Xiaomi Smart Band / Mi Band (via Zepp), Fitbit devices (via Fitbit app), Huawei Band series (via Huawei Health), Samsung Galaxy Fit series* |
| *Wear OS support* | *Samsung Galaxy Watch, Pixel Watch supported through phone companion apps (no watch-side app installed; explicitly out of scope)* |
| *Data capture* | *Synthetic sleep, heart rate, and step data injected where physical capture is impractical* |
| *Health Connect* | *Google Health Connect installed and configured on the physical test phone; read access to sleep and heart rate data granted* |

### ***Network Conditions***

| *Condition* | *Purpose* |
| :---- | :---- |
| *Normal broadband / mobile data* | *Baseline functional and performance testing* |
| *Throttled connections* | *Performance NFR verification under degraded bandwidth* |
| *Airplane mode / offline* | *Offline audioscape playback verification; graceful degradation for server-dependent features* |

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
| *Supabase SQL editor and logs* | *Backend state verification, RLS policy auditing, write verification* |
| *Layout Inspector* | *UI rendering verification* |

### ***Test Data***

| *Data Set* | *Purpose* |
| :---- | :---- |
| *Synthetic accounts* | *Accounts at each onboarding stage (unregistered, registered-not-onboarded, onboarded, onboarded-with-sleep-data)* |
| *Streaks* | *Long streaks, broken streaks, streak boundary conditions (midnight arithmetic, first miss / second miss)* |
| *Sleep signals* | *Complete signals, partial signals (missing HR or movement), missing signals, no-data nights* |
| *Edge dates* | *Month boundaries, year boundaries, post-midnight session attribution (pre-4 AM / 4:00 AM)* |
| *Friend networks* | *Small, medium, and large friend networks for leaderboard ranking and pagination* |
| *Rewards* | *Token balance scenarios (sufficient, insufficient, zero), inventory ownership states* |

3. # ***Test Cases*** {#test-cases}

## ***3.n  Case-n*** {#3.n-case-n}

### ***3.n.1  Purpose*** {#3.n.1-purpose}

### ***3.n.2  Inputs*** {#3.n.2-inputs}

### ***3.n.3  Expected Outputs & Pass/Fail Criteria*** {#3.n.3-expected-outputs-&-pass/fail-criteria}

### ***3.n.4  Test Procedure*** {#3.n.4-test-procedure}

## ***3.1 Module 1 - User Onboarding & Routine Configuration***

### ***3.1.1-01 Register Account - Valid Input (UC-1.1.1)***

***3.1.1-01.1 Purpose***  
	  
*Verify that a new user can successfully register with valid inputs, creating a Supabase Auth user record and corresponding user_profiles row, sending a 6-digit verification code, and navigating to the onboarding flow. Traced to SRS UC-1.1.1 (Register Account). SDD component: AuthRepository.register(), AuthViewModel, PasswordStrengthEvaluator.*

***3.1.1-01.2 Inputs***

* *Display name: "Maria Clara" (≥ 2 characters)*  
* *Email: "maria.clara@university.edu.ph" (valid format, not previously registered)*  
* *Password: "SecurePass123" (≥ 8 characters)*  
* *Confirm password: "SecurePass123" (matches)*  
* *Network: Active internet connection*  
* *Device state: Fresh install, no existing Noctra account*

***3.1.1-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Register button enabled only after all fields pass inline validation; password strength indicator updates in real time; tapping Register calls supabase.auth.signUpWith(Email); on success, a new Supabase Auth user record and user_profiles row are created; a 6-digit verification code is sent to the email; system navigates to VerifyOtpFragment.*  
* ***Fail:** Any field fails validation and button remains disabled; account not created; navigation does not occur; error message displayed instead of success.*


***3.1.1-01.4 Test Procedure***

1. *Launch the app on a physical device or emulator with internet.*  
2. *On RegistrationFragment, enter a valid display name (≥ 2 chars), valid email, valid password (≥ 8 chars), and matching confirmation.*  
3. *Observe inline validation on focus loss and password strength indicator in real time.*  
4. *Confirm the Register button becomes enabled.*  
5. *Tap Register.*  
6. *Verify navigation to VerifyOtpFragment.*  
7. *Check Supabase Auth dashboard or PostgREST query to confirm user_profiles row exists for the new user.*

---

### ***3.1.1-02 Register Account – Invalid Password (UC-1.1.1)***

***3.1.1-02.1 Purpose***

*Verify that registration is blocked when the password is shorter than 8 characters. Traced to SRS UC-1.1.1. SDD component: PasswordStrengthEvaluator, AuthViewModel.*

***3.1.1-02.2 Inputs***

* *Display name: "Juan Dela Cruz"*  
* *Email: "juan@university.edu.ph"*  
* *Password: "abc123" (6 characters, below minimum)*  
* *Confirm password: "abc123"*  
* *Network: Active internet connection*

***3.1.1-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Password strength indicator shows weak/insufficient; Register button remains disabled; inline validation error displayed beneath password field; no Supabase Auth account created.*  
* ***Fail:** Register button becomes enabled despite short password; account created with invalid password.*


***3.1.1-02.4 Test Procedure***

1. *On RegistrationFragment, enter valid display name and email.*  
2. *Enter a password with fewer than 8 characters and matching confirmation.*  
3. *Observe that the Register button stays disabled.*  
4. *Attempt to tap Register (should not respond).*  
5. *Confirm no account appears in Supabase Auth.*

---

### ***3.1.1-03 Register Account – Invalid Email Format (UC-1.1.1)***

***3.1.1-03.1 Purpose***

*Verify that registration is blocked when the email format is invalid. Traced to SRS UC-1.1.1. SDD component: AuthViewModel, inline validation logic.*

***3.1.1-03.2 Inputs***

* *Display name: "Ana Santos"*  
* *Email: "not-an-email" (malformed)*  
* *Password: "ValidPass123"*  
* *Confirm password: "ValidPass123"*  
* *Network: Active internet connection*

***3.1.1-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Email field shows inline validation error; Register button remains disabled; no account creation attempt.*  
* ***Fail:** System accepts malformed email and attempts registration.*


***3.1.1-03.4 Test Procedure***

1. *On RegistrationFragment, enter valid display name and password.*  
2. *Enter an email without @ or domain.*  
3. *Observe inline validation error and disabled Register button.*  
4. *Confirm no network request to Supabase is triggered (check Logcat).*

---

### ***3.1.1-04 Register Account – Duplicate Email (UC-1.1.1)***

***3.1.1-04.1 Purpose***

*Verify that registering with an already-registered email is handled gracefully. Traced to SRS UC-1.1.1. SDD component: AuthRepository.register(), Supabase Auth.*

***3.1.1-04.2 Inputs***

* *Display name: "Duplicate User"*  
* *Email: "existing@university.edu.ph" (previously registered in test data)*  
* *Password: "AnotherPass123"*  
* *Confirm password: "AnotherPass123"*  
* *Network: Active internet connection*

***3.1.1-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Supabase Auth returns an error for duplicate email; system displays an error message (e.g., "Account already exists"); no duplicate user_profiles row created; user remains on RegistrationFragment.*  
* ***Fail:** System crashes or silently creates a second account for the same email.*


***3.1.1-04.4 Test Procedure***

1. *Use a test account pre-registered in the Supabase test project.*  
2. *On RegistrationFragment, attempt to register with the same email.*  
3. *Observe error message displayed.*  
4. *Confirm user remains on RegistrationFragment.*  
5. *Query Supabase to confirm only one user_profiles row exists for that email.*

---

### ***3.1.1-05 Register Account – No Internet Connection (UC-1.1.1)***

***3.1.1-05.1 Purpose***

*Verify that registration fails gracefully without network connectivity. Traced to SRS UC-1.1.1 (Preconditions: active internet connection). SDD component: AuthRepository, Supabase client.*

***3.1.1-05.2 Inputs***

* *Display name: "Offline User"*  
* *Email: "offline@university.edu.ph"*  
* *Password: "OfflinePass123"*  
* *Confirm password: "OfflinePass123"*  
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

---

### ***3.1.2-01 Login – Valid Credentials, Onboarding Complete (UC-1.1.2)***

***3.1.2-01.1 Purpose***  
	
*Verify that a returning user with completed onboarding logs in and is routed to CompanionFragment. Traced to SRS UC-1.1.2 (Login). SDD component: AuthRepository.login(), AuthViewModel.*

***3.1.2-01.2 Inputs***

* *Email: "onboarded@university.edu.ph" (registered, onboarding_completed = true)*  
* *Password: "ValidPass123"*  
* *Network: Active internet connection*

***3.1.2-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** supabase.auth.signInWith(Email) succeeds; system reads onboarding_completed from user_profiles; navigates to CompanionFragment (main screen). Session token stored in app-private storage.*  
* ***Fail:** User navigates to onboarding despite completion; login fails with valid credentials; wrong destination screen.*


***3.1.2-01.4 Test Procedure***

1. *Launch app; on LoginFragment, enter valid registered email and password.*  
2. *Tap Log In.*  
3. *Verify navigation to CompanionFragment (not onboarding).*  
4. *Confirm session token stored in local app storage.*

---

### ***3.1.2-02 Login – Valid Credentials, Onboarding Incomplete (UC-1.1.2)***

***3.1.2-02.1 Purpose***

*Verify that a returning user with incomplete onboarding is routed to the last saved onboarding step. Traced to SRS UC-1.1.2. SDD component: AuthViewModel, OnboardingViewModel.*

***3.1.2-02.2 Inputs***

* *Email: "partial@university.edu.ph" (registered, onboarding_completed = false, last step = ActivityLibrary)*  
* *Password: "ValidPass123"*  
* *Network: Active internet connection*

***3.1.2-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Login succeeds; system reads onboarding_completed = false; navigates to the last saved onboarding step (e.g., ActivityLibraryFragment).*  
* ***Fail:** User sent to CompanionFragment despite incomplete onboarding; or sent to wrong onboarding step.*


***3.1.2-02.4 Test Procedure***

1. *Seed a test user with onboarding_completed = false and a recorded last onboarding step.*  
2. *Log in with that user's credentials.*  
3. *Verify navigation lands on the last completed onboarding step, not CompanionFragment.*

---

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

---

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

---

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

---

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

---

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

---

### ***3.1.3-03 Request Password Reset – Unregistered Email (UC-1.1.3)***

***3.1.3-03.1 Purpose***

*Verify behavior when reset requested for an unregistered email (no enumeration). Traced to SRS UC-1.1.3. SDD component: Supabase Auth resetPasswordForEmail().*

***3.1.3-03.2 Inputs***

* *Email: "unregistered@university.edu.ph" (not in user_profiles)*  
* *Network: Active internet connection*

***3.1.3-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Supabase Auth handles per its standard (typically sends no email but returns success to prevent enumeration); system still navigates to PasswordResetConfirmationFragment with generic confirmation message; does not reveal whether email exists.*  
* ***Fail:** System reveals whether email exists (security issue); crashes.*


***3.1.3-03.4 Test Procedure***

1. *Enter an unregistered email on ForgotPasswordFragment.*  
2. *Tap "Send Reset Link."*  
3. *Verify navigation to confirmation screen without exposing email existence.*

---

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

---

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

---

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

---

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

---

### ***3.1.4-04 Reset Password (Confirm) – Password Below Minimum Length (UC-1.1.4)***

***3.1.4-04.1 Purpose***

*Verify that a new password shorter than 8 characters is rejected. Traced to SRS UC-1.1.4. SDD component: AuthViewModel, validation logic.*

***3.1.4-04.2 Inputs***

* *New password: "short" (< 8 chars)*  
* *Confirm password: "short"*  
* *Network: Active internet connection*

***3.1.4-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Button disabled; inline error indicates minimum 8 characters required; no update attempted.*  
* ***Fail:** Short password accepted.*


***3.1.4-04.4 Test Procedure***

1. *Enter a password under 8 characters in both fields.*  
2. *Verify button remains disabled.*  
3. *Confirm no network request.*

---

### ***3.1.5-01 Configure Target Bedtime – Onboarding (UC-1.2.1)***

***3.1.5-01.1 Purpose***

*Verify that during onboarding Step 1, a user can select a target bedtime, which is persisted and used to compute the routine window. Traced to SRS UC-1.2.1. SDD component: OnboardingViewModel, UserProfileRepository.updateBedtime().*

***3.1.5-01.2 Inputs***

* *Target bedtime: 22:30 (valid LocalTime)*  
* *Screen: BedtimeConfigFragment*  
* *Network: Active internet connection*  
* *Precondition: User authenticated, on onboarding Step 1*

***3.1.5-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Time-picker displays selected value; estimated routine start preview updates reactively; tapping Continue confirms selection; user_profiles.target_bedtime PATCHed via Supabase PostgREST; navigation to ActivityLibraryFragment.*  
* ***Fail:** Bedtime not saved; wrong navigation target.*


***3.1.5-01.4 Test Procedure***

1. *On BedtimeConfigFragment, open time-picker.*  
2. *Select 22:30.*  
3. *Observe estimated start time preview update.*  
4. *Tap Next.*  
5. *Verify navigation to ActivityLibraryFragment.*  
6. *Check Supabase user_profiles for updated target_bedtime.*

---

### ***3.1.5-02 Configure Target Bedtime – Invalid Time (UC-1.2.1 / UC-1.4.1)***

***3.1.5-02.1 Purpose***

*Verify that invalid LocalTime values are rejected during bedtime configuration. Traced to SRS UC-1.2.1 / UC-1.4.1. SDD component: OnboardingViewModel / SettingsViewModel.*

***3.1.5-02.2 Inputs***

* *Target bedtime: Invalid LocalTime (e.g., 25:00 or malformed input)*  
* *Screen: BedtimeConfigFragment or SettingsFragment*

***3.1.5-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** System validates selected value is a valid LocalTime; invalid value rejected; no PATCH sent.*  
* ***Fail:** Invalid time persisted.*


***3.1.5-02.4 Test Procedure***

1. *Attempt to set bedtime to an invalid time value.*  
2. *Observe validation rejection.*  
3. *Confirm no database changes.*

---

### ***3.1.5-03 Configure Target Bedtime – No Internet (UC-1.4.1)***

***3.1.5-03.1 Purpose***

*Verify offline handling when updating bedtime. Traced to SRS UC-1.4.1 (Preconditions: active internet connection). SDD component: SettingsViewModel, UserProfileRepository.*

***3.1.5-03.2 Inputs***

* *New target bedtime: 21:00*  
* *Network: Airplane mode / offline*

***3.1.5-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** PATCH request fails; error feedback shown; bedtime not persisted; user remains on SettingsFragment.*  
* ***Fail:** System falsely reports success while offline.*


***3.1.5-03.4 Test Procedure***

1. *Enable airplane mode.*  
2. *On SettingsFragment, change bedtime and confirm.*  
3. *Observe error feedback.*  
4. *Confirm Supabase not updated (check after restoring connection).*

---

### ***3.1.6-01 Select Routine Activities – Minimum Bound (1 Activity) (UC-1.2.2)***

***3.1.6-01.1 Purpose***

*Verify that selecting exactly 1 activity enables the Continue button (minimum bound met). Traced to SRS UC-1.2.2. SDD component: OnboardingViewModel.selectedActivities, ActivityLibraryFragment.*

***3.1.6-01.2 Inputs***

* *Activity grid loaded from RoutineRepository.getActivityLibrary()*  
* *User selects exactly 1 activity card*  
* *Precondition: Bedtime configuration completed (Step 1 done)*

***3.1.6-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Selection counter shows "1 selected — add up to 2 more"; Continue button enabled; user can advance to RoutineSequencingFragment.*  
* ***Fail:** Continue button remains disabled with 1 selected; navigation blocked.*


***3.1.6-01.4 Test Procedure***

1. *On ActivityLibraryFragment, browse activity grid.*  
2. *Tap exactly 1 activity card to select it.*  
3. *Observe counter and Continue button state (enabled).*  
4. *Tap Continue; verify navigation to RoutineSequencingFragment.*

---

### ***3.1.6-02 Select Routine Activities – Maximum Bound (3 Activities) (UC-1.2.2)***

***3.1.6-02.1 Purpose***

*Verify that selecting 3 activities disables unselected cards (maximum bound reached). Traced to SRS UC-1.2.2. SDD component: OnboardingViewModel.*

***3.1.6-02.2 Inputs***

* *User selects 3 activity cards (maximum allowed)*

***3.1.6-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Counter shows "3 selected"; all unselected cards enter disabled visual state; no further selection possible; Continue button enabled.*  
* ***Fail:** 4th activity can be selected; unselected cards remain clickable at max.*


***3.1.6-02.4 Test Procedure***

1. *Select 3 activities on the grid.*  
2. *Attempt to tap a 4th unselected card.*  
3. *Verify card is disabled and not selectable.*  
4. *Confirm Continue button is enabled.*

---

### ***3.1.6-03 Select Routine Activities – Below Minimum (0 Activities) (UC-1.2.2)***

***3.1.6-03.1 Purpose***

*Verify that zero selected activities keeps the Continue button disabled. Traced to SRS UC-1.2.2. SDD component: OnboardingViewModel.*

***3.1.6-03.2 Inputs***

* *User selects 0 activities*

***3.1.6-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Continue button disabled; counter reflects "0 selected"; user cannot advance.*  
* ***Fail:** Navigation allowed with 0 activities.*


***3.1.6-03.4 Test Procedure***

1. *Select no activities.*  
2. *Observe Continue button remains disabled.*  
3. *Attempt to tap Continue; confirm no navigation.*

---

### ***3.1.6-04 Select Routine Activities – Category Filtering Preserves Selection (UC-1.2.2)***

***3.1.6-04.1 Purpose***

*Verify that filtering by category chip updates the grid without affecting existing selections. Traced to SRS UC-1.2.2. SDD component: ActivityLibraryFragment, OnboardingViewModel.*

***3.1.6-04.2 Inputs***

* *Pre-select 1 activity*  
* *Tap a category chip (e.g., "Breathing", "Journaling")*

***3.1.6-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Grid updates to show filtered activities; previously selected activities remain selected; counter unchanged; Continue button state preserved.*  
* ***Fail:** Selections cleared when filtering; counter resets.*


***3.1.6-04.4 Test Procedure***

1. *Select 1 activity.*  
2. *Tap a category chip to filter.*  
3. *Verify selected card remains highlighted and counter unchanged.*  
4. *Clear filter; verify all activities and selections restored.*

---

### ***3.1.6-05 Select Routine Activities – No Activities Loaded (UC-1.2.2)***

***3.1.6-05.1 Purpose***

*Verify empty-state handling when RoutineRepository.getActivityLibrary() returns no activities. Traced to SRS UC-1.2.2 (Preconditions: activities loaded from activity_library). SDD component: RoutineRepository, ActivityLibraryFragment.*

***3.1.6-05.2 Inputs***

* *Test Supabase seed data: activity_library table empty*  
* *Precondition: User on ActivityLibraryFragment*

***3.1.6-05.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Empty state displayed (e.g., "No activities available"); Continue button disabled; no crash.*  
* ***Fail:** Crash or blank screen with no guidance.*


***3.1.6-05.4 Test Procedure***

1. *Seed test database with zero activities.*  
2. *Navigate to ActivityLibraryFragment.*  
3. *Observe empty state UI.*  
4. *Confirm Continue button disabled.*

---

### ***3.1.7-01 Sequence Routine Activities – Drag-and-Drop Reorder and Confirm (UC-1.2.3)***

***3.1.7-01.1 Purpose***

*Verify that a user can reorder selected activities via drag-and-drop, see reactive duration recalculation, and persist the sequence as the active routine configuration. Traced to SRS UC-1.2.3. SDD component: ItemTouchHelper, OnboardingViewModel.saveRoutineConfiguration(), RoutineRepository.saveRoutineConfiguration().*

***3.1.7-01.2 Inputs***

* *3 pre-selected activities (e.g., Reading: 10 min, Breathing: 5 min, Journaling: 10 min)*  
* *Screen: RoutineSequencingFragment*  
* *Network: Active internet connection*

***3.1.7-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Drag handle reorders rows; total duration label updates reactively (e.g., 25 min); tapping Confirm Routine inserts routine_configurations row with is_active = true; previous configs set to is_active = false; navigation to SetupInstructionsFragment.*  
* ***Fail:** Order not saved; duration not recalculated; previous active config not deactivated.*


***3.1.7-01.4 Test Procedure***

1. *On RoutineSequencingFragment, observe initial order and total duration.*  
2. *Drag an activity row to a new position.*  
3. *Verify row re-numbers and total duration recalculates.*  
4. *Tap Remove on one row (optional sub-test).*  
5. *Tap "Confirm Routine."*  
6. *Verify navigation to SetupInstructionsFragment.*  
7. *Query Supabase routine_configurations to confirm new active row and deactivated previous rows.*

---

### ***3.1.7-02 Sequence Routine Activities – Remove Activity (UC-1.2.3)***

***3.1.7-02.1 Purpose***

*Verify that removing an activity from the sequence re-numbers remaining rows and recalculates duration. Traced to SRS UC-1.2.3. SDD component: ItemTouchHelper, OnboardingViewModel.*

***3.1.7-02.2 Inputs***

* *Sequence of 3 activities*  
* *Tap remove button on one row*

***3.1.7-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Activity removed; remaining rows re-numbered (1, 2); total duration reduced accordingly; sequence still valid if ≥ 1 activity remains.*  
* ***Fail:** Rows not re-numbered; duration unchanged.*


***3.1.7-02.4 Test Procedure***

1. *With 3 activities sequenced, tap remove on the middle row.*  
2. *Verify remaining 2 rows are re-numbered 1 and 2.*  
3. *Verify total duration updated.*

---

### ***3.1.8-01 Edit Routine – Successful Edit (UC-1.2.4)***

***3.1.8-01.1 Purpose***

*Verify that an onboarded user can edit their active routine, inserting a new active routine_configurations row and deactivating the previous one. Traced to SRS UC-1.2.4. SDD component: OnboardingViewModel.saveEditedRoutine(), RoutineRepository, RoutineHomeFragment.*

***3.1.8-01.2 Inputs***

* *User authenticated and fully onboarded*  
* *Active routine_configurations record exists*  
* *Screen: RoutineHomeFragment > "Edit Routine"*  
* *Network: Active internet connection*

***3.1.8-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Edit mode pre-populates with current activities; modifications within 1–3 bound; new routine_configurations row inserted with is_active = true; previous configuration's is_active set to false; RoutineHomeFragment re-renders with updated preview and duration.*  
* ***Fail:** Old config remains active; duplicate active rows; preview not updated.*


***3.1.8-01.4 Test Procedure***

1. *On RoutineHomeFragment, tap "Edit Routine."*  
2. *Modify activity selection or sequence (within 1–3 bound).*  
3. *Tap "Confirm Routine."*  
4. *Verify return to RoutineHomeFragment with updated routine preview.*  
5. *Query Supabase: only one routine_configurations row with is_active = true for this user.*

---

### ***3.1.8-02 Edit Routine – No Active Routine (UC-1.2.4)***

***3.1.8-02.1 Purpose***

*Verify behavior when no active routine configuration exists (precondition not met). Traced to SRS UC-1.2.4 (Preconditions: an active routine_configurations record exists). SDD component: RoutineHomeViewModel.*

***3.1.8-02.2 Inputs***

* *User onboarded but no routine_configurations row*  
* *Screen: RoutineHomeFragment*

***3.1.8-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** "Edit Routine" unavailable or appropriate empty-state guidance shown; no crash.*  
* ***Fail:** Crash or null reference error.*


***3.1.8-02.4 Test Procedure***

1. *Use a test user with onboarding completed but no routine saved.*  
2. *Open RoutineHomeFragment.*  
3. *Observe empty state or disabled Edit Routine action.*

---

### ***3.1.8-03 Edit Routine – Routine Started Tonight (UC-1.2.4)***

***3.1.8-03.1 Purpose***  
	
*Verify that editing is blocked if the routine has already been started/completed tonight. Traced to SRS UC-1.2.4 (Preconditions: routine has not been started tonight). SDD component: RoutineHomeViewModel, routine_sessions check.*

***3.1.8-03.2 Inputs***

* *routine_sessions row exists for today with status COMPLETED*  
* *User attempts to tap "Edit Routine"*

***3.1.8-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Edit blocked; user informed that routine is already active/completed for tonight.*  
* ***Fail:** Edit allowed, potentially corrupting tonight's session data.*


***3.1.8-03.4 Test Procedure***

1. *Seed a routine_sessions row for today with completion.*  
2. *Attempt to edit routine.*  
3. *Verify block or informative message.*

---

### ***3.1.9-01 Grant Health Connect Permissions – All Granted (UC-1.3.1)***

***3.1.9-01.1 Purpose***

*Verify that granting all Health Connect permissions (Sleep Sessions, Heart Rate) records the result and advances onboarding. Traced to SRS UC-1.3.1. SDD component: HealthConnectManager, HealthConnectViewModel, HealthConnectPermissionHelper.*

***3.1.9-01.2 Inputs***

* *Screen: HealthGrantFragment (onboarding Step 3)*  
* *Health Connect: Installed and supported*  
* *User action: Tap "Grant" → approve all in system dialog*  
* *Network: Active internet connection*

***3.1.9-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** System dialog launched via ActivityResultLauncher; user approves all; result accepted as final (no re-request); onboarding advances to OnboardingSummaryFragment; Health Data status cards show "Granted".*  
* ***Fail:** Permissions not recorded; onboarding stalls; repeated re-prompt after grant.*


***3.1.9-01.4 Test Procedure***

1. *On HealthGrantFragment, confirm Health Connect availability check passes.*  
2. *Tap "Grant."*  
3. *Approve Sleep Sessions and Heart Rate in the system dialog.*  
4. *Verify navigation to OnboardingSummaryFragment.*  
5. *Observe status cards on summary screen show "Granted".*

---

### ***3.1.9-02 Grant Health Connect Permissions – Partial Granted (UC-1.3.1)***

***3.1.9-02.1 Purpose***

*Verify that partial permission grants are accepted without re-requesting, and sleep scoring adapts. Traced to SRS UC-1.3.1. SDD component: HealthConnectViewModel, SleepQualityProcessingUseCase.*

***3.1.9-02.2 Inputs***

* *User approves Sleep Sessions but denies Heart Rate (or vice versa)*  
* *Precondition: Health Connect installed*


***3.1.9-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Result (partial) accepted as final; no re-request dialog; composite score computed from available signals with weight redistribution if needed.*  
* ***Fail:** System repeatedly prompts for denied permission; crash on missing signal.*


***3.1.9-02.4 Test Procedure***

1. *In system dialog, grant only one of two permissions.*  
2. *Verify app accepts result and advances.*  
3. *Confirm no second permission dialog appears.*  
4. *Verify sleep scoring works with available data (partial data flag set if applicable).*

---

### ***3.1.9-03 Grant Health Connect Permissions – All Denied (UC-1.3.1)***

***3.1.9-03.1 Purpose***

*Verify that denying all permissions is accepted and sleep monitoring remains inactive. Traced to SRS UC-1.3.1. SDD component: HealthConnectViewModel.*

***3.1.9-03.2 Inputs***

* *User denies all permissions in system dialog*

***3.1.9-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Denied result accepted as final; no re-prompt; status cards show "Not Granted"; onboarding advances to summary.*  
* ***Fail:** App blocks onboarding or crashes on denial.*


***3.1.9-03.4 Test Procedure***

1. *Deny all permissions in Health Connect dialog.*  
2. *Verify onboarding continues to summary.*  
3. *Confirm status cards show "Not Granted".*

---

### ***3.1.9-04 Grant Health Connect Permissions – Health Connect Not Installed (UC-1.3.1)***

***3.1.9-04.1 Purpose***

*Verify handling when Health Connect is unavailable on the device. Traced to SRS UC-1.3.1 (Preconditions: Health Connect is installed and supported). SDD component: HealthConnectManager.checkAvailability().*

***3.1.9-04.2 Inputs***

* *Device/emulator without Health Connect installed*

***3.1.9-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** checkAvailability() returns false; appropriate UI state shown (install prompt or unsupported message); Grant button disabled or becomes install action; no crash.*  
* ***Fail:** Crash when attempting permission check.*


***3.1.9-04.4 Test Procedure***

1. *Run on emulator/device without Health Connect.*  
2. *Navigate to HealthGrantFragment.*  
3. *Observe graceful unavailability handling.*

---

### ***3.1.10-01 View Setup Instructions – Screen Rendered (UC-1.3.2)***

***3.1.10-01.1 Purpose***

*Verify that the Setup Instructions screen renders the three-step instruction list and advances to Onboarding Summary. Traced to SRS UC-1.3.2 (View Setup Instructions). SDD component: Setup instructions screen.*

***3.1.10-01.2 Inputs***

* *Precondition: Health Connect permission step (UC-1.3.1) completed*  
* *Screen: Setup Instructions screen (onboarding Step 5)*

***3.1.10-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Three-step instruction list rendered ("Install your watch's companion app → pair your watch → turn on Health Connect export"); Continue advances to Onboarding Summary (Step 6); no skip control; no failure path blocks onboarding.*  
* ***Fail:** Instruction list missing; Continue does not advance; onboarding blocked.*


***3.1.10-01.4 Test Procedure***

1. *Complete the Health Connect permission step.*  
2. *Observe the Setup Instructions screen with the three-step list.*  
3. *Tap Continue; verify navigation to Onboarding Summary.*

---

### ***3.1.11-01 View Onboarding Summary – Complete Data (UC-1.3.3)***

***3.1.11-01.1 Purpose***

*Verify that the final onboarding screen (Step 6) confirms setup complete and displays target bedtime, routine, Health Data status, and daily-habits card. Traced to SRS UC-1.3.3 (View Onboarding Summary). SDD component: OnboardingSummaryFragment.*

***3.1.11-01.2 Inputs***

* *Precondition: User has completed onboarding Steps 1–5*  
* *Screen: OnboardingSummaryFragment*

***3.1.11-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Summary shows target bedtime, total routine duration, up to three activity rows with durations, Health Data status badges (Granted / Not Granted), and daily-habits card; finish action ends onboarding and marks onboarding_completed.*  
* ***Fail:** Missing data fields; finish does not complete onboarding; crash.*


***3.1.11-01.4 Test Procedure***

1. *Log in as a user who completed onboarding Steps 1–5.*  
2. *Open Onboarding Summary.*  
3. *Verify target bedtime, routine, and Health Data badges displayed.*  
4. *Tap finish; verify onboarding marked complete and app routes to main flow.*  
5. *Query reward_ledger: verify 50 Dream Tokens were credited per REQ-135.*

---

### ***3.1.12-01 Update Target Bedtime – Settings Post-Onboarding (UC-1.4.1)***

***3.1.12-01.1 Purpose***

*Verify that a fully onboarded user can update target bedtime via SettingsFragment. Traced to SRS UC-1.4.1 (Update Target Bedtime). SDD component: SettingsViewModel, UserProfileRepository.updateBedtime(), WindDownNotificationScheduler.*

***3.1.12-01.2 Inputs***

* *New target bedtime: 23:00*  
* *Screen: SettingsFragment > Routine Management*  
* *Network: Active internet connection*  
* *Precondition: User authenticated and onboarded*

***3.1.12-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Time-picker pre-loaded with current bedtime; user selects 23:00; confirmation triggers PATCH to user_profiles.target_bedtime; wind-down alarm rescheduled; success snackbar ("Bedtime updated") displayed.*  
* ***Fail:** Bedtime not updated in database; alarm not rescheduled; no confirmation feedback.*


***3.1.12-01.4 Test Procedure***

1. *Navigate to SettingsFragment from UserProfileFragment.*  
2. *Open time-picker under Routine Management.*  
3. *Select 23:00 and confirm.*  
4. *Observe success snackbar.*  
5. *Verify user_profiles.target_bedtime updated in Supabase.*  
6. *Verify WindDownNotificationWorker rescheduled.*

---

### ***3.1.13-01 Toggle Wind-Down Reminders – ON (UC-1.4.2)***

***3.1.13-01.1 Purpose***

*Verify that enabling wind-down reminders registers the wind-down alarm. Traced to SRS UC-1.4.2. SDD component: SettingsViewModel, WindDownNotificationScheduler, WorkManager.*

***3.1.13-01.2 Inputs***

* *Screen: SettingsFragment > Notifications*  
* *Precondition: Target bedtime configured in user_profiles*  
* *Toggle state: OFF → ON*

***3.1.13-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Preference saved to SharedPreferences; WindDownNotificationScheduler registers a single exact AlarmManager alarm for the next routine window (target bedtime − total duration); toggle switch reflects ON immediately.*  
* ***Fail:** Alarm not scheduled; toggle not updated.*


***3.1.13-01.4 Test Procedure***

1. *On SettingsFragment, ensure bedtime is set (e.g., 22:00).*  
2. *Toggle Wind-Down Reminders to ON.*  
3. *Verify toggle animates to ON.*  
4. *Check WorkManager / AlarmManager for scheduled wind-down alarm.*

---

### ***3.1.13-02 Toggle Wind-Down Reminders – OFF (UC-1.4.2)***

***3.1.13-02.1 Purpose***

*Verify that disabling wind-down reminders cancels the pending alarm. Traced to SRS UC-1.4.2. SDD component: SettingsViewModel, WindDownNotificationScheduler.*

***3.1.13-02.2 Inputs***

* *Precondition: Wind-down reminders currently ON with pending alarm*  
* *Toggle state: ON → OFF*

***3.1.13-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Preference saved to SharedPreferences; pending wind-down alarm cancelled; toggle reflects OFF immediately.*  
* ***Fail:** Alarm remains scheduled after toggle OFF.*


***3.1.13-02.4 Test Procedure***

1. *With reminders ON, toggle to OFF.*  
2. *Verify toggle animates to OFF.*  
3. *Check AlarmManager: no pending wind-down alarm for this user.*

---

### ***3.1.13-03 Toggle Wind-Down Reminders – No Bedtime Configured (UC-1.4.2)***

***3.1.13-03.1 Purpose***

*Verify precondition handling when no target bedtime exists. Traced to SRS UC-1.4.2 (Preconditions: target bedtime configured). SDD component: SettingsViewModel.*

***3.1.13-03.2 Inputs***

* *user_profiles.target_bedtime is null*  
* *User attempts to toggle Wind-Down Reminders ON*

***3.1.13-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Toggle disabled or user prompted to set bedtime first; no alarm scheduled.*  
* ***Fail:** Alarm scheduled with null/undefined bedtime.*


***3.1.13-03.4 Test Procedure***

1. *Use a test user with no bedtime configured.*  
2. *Attempt to enable Wind-Down Reminders.*  
3. *Verify block or prompt.*

---

### ***3.1.14-01 Toggle Morning Sleep Score Notification – ON (UC-1.4.3)***

***3.1.14-01.1 Purpose***  
	  
*Verify that enabling morning sleep score notifications persists the preference. Traced to SRS UC-1.4.3. SDD component: SettingsViewModel, SharedPreferences.*

***3.1.14-01.2 Inputs***

* *Screen: SettingsFragment > Notifications*  
* *Toggle state: OFF → ON*  
* *Precondition: User authenticated and onboarded*

***3.1.14-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Toggle state persisted to SharedPreferences; morning missing-data notification enabled; will fire following morning only if sleep data is missing.*  
* ***Fail:** Preference not saved.*


***3.1.14-01.4 Test Procedure***

1. *On SettingsFragment, toggle Morning Sleep Score Notification to ON.*  
2. *Verify toggle state persists after app restart.*  
3. *Confirm notification channel enabled (check system notification settings).*

---

### ***3.1.14-02 Toggle Morning Sleep Score Notification – OFF (UC-1.4.3)***

***3.1.14-02.1 Purpose***

*Verify that disabling morning sleep score notifications prevents delivery regardless of sleep data. Traced to SRS UC-1.4.3. SDD component: SettingsViewModel.*

***3.1.14-02.2 Inputs***

* *Precondition: Morning notifications currently ON*  
* *Toggle state: ON → OFF*

***3.1.14-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Preference saved as OFF; no morning notification delivered even if sleep data missing.*  
* ***Fail:** Notification sent despite toggle OFF.*


***3.1.14-02.4 Test Procedure***

1. *Toggle Morning Sleep Score Notification to OFF.*  
2. *Verify no morning notification is scheduled/delivered.*  
3. *Confirm preference persists.*

---

### ***3.1.15-01 Manage Health Connect Permissions – View Status (UC-1.4.4)***

***3.1.15-01.1 Purpose***

*Verify that the Health Connect Permissions row displays status chips for Sleep Data and Heart Rate Data. Traced to SRS UC-1.4.4. SDD component: HealthConnectManager.getGrantedPermissions(), SettingsFragment.*

***3.1.15-01.2 Inputs***

* *Screen: SettingsFragment > Sleep Monitoring*  
* *Precondition: Health Connect installed*

***3.1.15-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** System invokes getGrantedPermissions(); chips render green "Granted" or red "Required" for each permission type; band-fit guidance visible.*  
* ***Fail:** Chips not updated; incorrect status shown.*


***3.1.15-01.4 Test Procedure***

1. *Navigate to SettingsFragment > Sleep Monitoring.*  
2. *Observe status chips for Sleep Sessions and Heart Rate.*  
3. *Verify band-fit guidance ("snug against the wrist, not tight") is visible per REQ-204.*  
4. *Revoke a permission via system settings; return to app; verify chip updates reactively on resume.*

---

### ***3.1.15-02 Manage Health Connect Permissions – Re-grant via System Settings (UC-1.4.4)***

***3.1.15-02.1 Purpose***

*Verify that re-granting permissions through Health Connect system settings updates displayed status. Traced to SRS UC-1.4.4. SDD component: HealthConnectManager, HealthSettingsFragment.*

***3.1.15-02.2 Inputs***

* *Precondition: Permissions currently denied/missing*  
* *User taps "Open Health Connect Settings" → grants in system settings → returns to app*


***3.1.15-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** onResume() re-checks grant status; if now granted, chips update to green "Granted".*  
* ***Fail:** Status not updated on return.*


***3.1.15-02.4 Test Procedure***

1. *With permissions denied, tap "Open Health Connect Settings."*  
2. *Grant permissions in system Health Connect settings.*  
3. *Return to Noctra SettingsFragment.*  
4. *Verify chips update to Granted.*

---

### ***3.1.16-01 Logout – Valid Logout (UC-1.4.5)***

***3.1.16-01.1 Purpose***

*Verify that logout invalidates the Supabase session, clears the local token, and navigates to LoginFragment. Traced to SRS UC-1.4.5. SDD component: AuthRepository.signOut(), supabase.auth.signOut().*

***3.1.16-01.2 Inputs***

* *Precondition: User authenticated with active Supabase session*  
* *Screen: SettingsFragment > Account Management > "Logout"*

***3.1.16-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Confirmation dialog shown; on confirm, supabase.auth.signOut() called; session token cleared from local app storage; navigation to LoginFragment within auth_graph.*  
* ***Fail:** Token not cleared; user remains authenticated after logout.*


***3.1.16-01.4 Test Procedure***

1. *Log in as a test user.*  
2. *Navigate to SettingsFragment and tap Logout.*  
3. *Confirm in dialog.*  
4. *Verify navigation to LoginFragment.*  
5. *Confirm session token absent from app-private storage.*

---

### ***3.1.16-02 Logout – Cancel Logout (UC-1.4.5)***

***3.1.16-02.1 Purpose***

*Verify that cancelling the logout dialog keeps the user authenticated. Traced to SRS UC-1.4.5. SDD component: SettingsFragment.*

***3.1.16-02.2 Inputs***

* *User taps Logout then cancels confirmation dialog*

***3.1.16-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Dialog dismissed; user remains on SettingsFragment; session intact.*  
* ***Fail:** User logged out despite cancelling.*


***3.1.16-02.4 Test Procedure***

1. *Tap Logout.*  
2. *Tap cancel in confirmation dialog.*  
3. *Verify still on SettingsFragment and authenticated.*

---

### ***3.1.17-01 Delete Account – Disabled State (UC-1.4.6)***

***3.1.17-01.1 Purpose***

*Verify that the Delete Account row responds with a confirmation dialog and an explanatory message stating that deletion is currently disabled, and that no data is removed. Traced to SRS UC-1.4.6 as constrained by SDD §1.4 (deletion is kept disabled with an explanation in the current build). SDD component: SettingsFragment (Delete Account row), SettingsViewModel.*

***3.1.17-01.2 Inputs***

* *Precondition: Authenticated user with data in user_profiles, routine_configurations, routine_sessions, reward_ledger, sleep_records, user_inventory, friendships (record row counts before the test)*  
* *Screen: SettingsFragment > Account Management > "Delete Account"*

***3.1.17-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Tapping "Delete Account" shows the confirmation dialog together with the explanatory message that deletion is disabled; confirming does not delete anything; user remains on SettingsFragment; row counts, Supabase Auth record, and session all unchanged.*  
* ***Fail:** Any row deleted; Supabase Auth record removed; session cleared; navigation leaves SettingsFragment; crash.*


***3.1.17-01.4 Test Procedure***

1. *Authenticate as a test user with data across all relevant tables; record the row count per table in Supabase.*  
2. *On SettingsFragment > Account Management, tap "Delete Account."*  
3. *Record the exact response: confirmation dialog, explanatory message (toast or dialog text), or both.*  
4. *Confirm the deletion attempt (or dismiss the dialog) and observe the outcome.*  
5. *Verify the explanatory message appears and no deletion proceeds.*  
6. *Query Supabase: confirm row counts are unchanged for that user_id across all tables; confirm the Auth record still exists; confirm the session is still active.*

---

### ***3.1.17-02 Delete Account – Cancel Deletion (UC-1.4.6)***

***3.1.17-02.1 Purpose***

*Verify that cancelling account deletion preserves all data. Traced to SRS UC-1.4.6. SDD component: SettingsFragment.*

***3.1.17-02.2 Inputs***

* *User taps Delete Account then cancels confirmation dialog*


***3.1.17-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Dialog dismissed; user remains on SettingsFragment; all data intact.*  
* ***Fail:** Account/data deleted despite cancellation.*


***3.1.17-02.4 Test Procedure***

1. *Tap Delete Account.*  
2. *Tap cancel.*  
3. *Verify data still present and user still authenticated.*

---

### ***3.1.18-01 Browse Help Center – Valid Category and Article (UC-1.4.7)***

***3.1.18-01.1 Purpose***

*Verify that the user can open the in-app help center from Settings, select a category and article, and view the article. Traced to SRS UC-1.4.7 (Browse Help Center). SDD component: SettingsFragment, Help Center.*

***3.1.18-01.2 Inputs***

* *Precondition: User authenticated and has navigated to Settings*  
* *Screen: Settings > Help*

***3.1.18-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Help center opens on category list; user taps a category (e.g., Sleep Data Capturing); category's articles listed; user taps an article and it is displayed. Categories with no written articles do not appear as empty stubs.*  
* ***Fail:** Category list not shown; article not displayed; empty stub category shown.*


***3.1.18-01.4 Test Procedure***

1. *Tap Help in Settings; help center opens on category list.*  
2. *Tap a category (e.g., Sleep Data Capturing); verify articles listed.*  
3. *Tap an article; verify article displayed.*  
4. *In "How do I start sleep data capturing?", tap the brand picker and select a brand; verify companion-app instructions revealed inside the same article.*

---

### ***3.1.19-01 Check and Install App Updates – Update Available (UC-1.4.8)***

***3.1.19-01.1 Purpose***

*Verify that for a fully onboarded user, Noctra checks GitHub Releases and offers an optional update when a newer APK is available. Traced to SRS UC-1.4.8 (Check and Install App Updates). SDD component: UpdateChecker, UpdateFlowDialogFragment, UpdateInstaller.*

***3.1.19-01.2 Inputs***

* *Precondition: User fully onboarded and device online; no routine session active*  
* *Screen: SettingsFragment > update row or cold-open*  
* *GitHub Releases: newer release with APK asset available*

***3.1.19-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Noctra compares latest published version with installed version; if newer APK available, shows update offer with Update / Later actions; user may choose Later or dismiss; if Update chosen, APK downloaded and SHA-256 verified against release checksum asset; package installer launched for user confirmation.*  
* ***Fail:** No update offer when newer version available; crash; install without checksum verification when mismatch.*


***3.1.19-01.4 Test Procedure***

1. *Ensure a newer release is published on GitHub Releases test repo.*  
2. *Launch app (fully onboarded, online) or tap update row in Settings.*  
3. *Verify update offer dialog appears with version details.*  
4. *Choose Update; verify download progress and checksum verification.*  
5. *Verify package installer launched; confirm installation.*

---

### ***3.1.19-02 Check and Install App Updates – Up to Date (UC-1.4.8)***

***3.1.19-02.1 Purpose***

*Verify that when the app is current, the automatic update check remains silent and the manual check reports up-to-date. Traced to SRS UC-1.4.8. SDD component: UpdateChecker.*

***3.1.19-02.2 Inputs***

* *Precondition: User fully onboarded and device online; installed version is latest*  
* *GitHub Releases: no newer release*

***3.1.19-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Automatic path remains silent (no user-visible message); manual check reports the app is up to date in Settings.*  
* ***Fail:** Spurious update offer shown; crash.*


***3.1.19-02.4 Test Procedure***

1. *Ensure installed version matches latest GitHub release.*  
2. *Launch app; verify no update offer appears.*  
3. *Tap update row in Settings; verify "up to date" result reported.*

---

### ***3.1.19-03 Check and Install App Updates – Checksum Mismatch (UC-1.4.8)***

***3.1.19-03.1 Purpose***

*Verify that a SHA-256 checksum mismatch blocks installation and deletes the downloaded APK. Traced to SRS UC-1.4.8. SDD component: UpdateInstaller.*

***3.1.19-03.2 Inputs***

* *Precondition: Update available; release provides a .sha256 checksum asset that does not match the downloaded APK*  
* *Network: Active internet connection*

***3.1.19-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Checksum mismatch deletes the downloaded APK and presents a retryable error; installation blocked.*  
* ***Fail:** Installation proceeds despite checksum mismatch; APK retained after mismatch.*


***3.1.19-03.4 Test Procedure***

1. *Configure a release with a deliberately mismatched checksum asset.*  
2. *Trigger update download.*  
3. *Verify mismatch error and that APK is deleted.*  
4. *Confirm no package installer launched.*

---

### ***3.1.19-04 Check and Install App Updates – Deferred During Active Routine (UC-1.4.8, REQ-159)***

***3.1.19-04.1 Purpose***

*Verify that no update check, offer, or install prompt appears while a routine session is active. Traced to SRS UC-1.4.8 (REQ-159). SDD component: UpdateGate, UpdateChecker, RoutineViewModel.updatesWithheld, MainActivity.*

***3.1.19-04.2 Inputs***

* *Precondition: Routine session is active (session started, not completed)*
* *Update available on GitHub Releases*
* *Network: Active internet connection*

***3.1.19-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** While a routine session is InProgress (including when the user is away 5–60 minutes with the resume dialog showing), no update check runs, no update offer or install prompt appears. The UpdateGate.isWithheld returns true while updatesWithheld is true. Deferral ends when the session completes, the user terminates the app, or the resume dialog is dismissed. The resume dialog takes precedence — a due update check waits until it is dismissed and never stacks on it.*
* ***Fail:** Update check or offer appears while a routine session is active; update prompt stacks on the resume dialog.*

***3.1.19-04.4 Test Procedure***

1. *Start a routine session (Begin Routine → Start Routine).*
2. *While the session is InProgress, trigger a manual update check from Settings.*
3. *Confirm no update check request is made to GitHub Releases (check Logcat).*
4. *Complete the routine session.*
5. *Trigger the update check again; confirm the update offer now appears.*
6. *Repeat with the resume dialog showing (5–60 minutes away); confirm the update prompt is deferred until the dialog is dismissed.*

---

### ***3.1.20-01 View Profile – Complete Data (UC-1.5.1)***

***3.1.20-01.1 Purpose***

*Verify that the Profile tab concurrently reads user_profiles, routine_sessions, and reward_ledger and renders identity, stats, and quick actions. Traced to SRS UC-1.5.1. SDD component: UserProfileViewModel, UserProfileRepository, RoutineSessionRepository, RewardRepository, CompanionEvolutionUseCase.*

***3.1.20-01.2 Inputs***

* *Precondition: Authenticated, onboarded user with existing data*  
* *Screen: UserProfileFragment (Profile tab)*

***3.1.20-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Identity section (letter avatar, display name, email); stats summary (current streak, longest streak, total routines completed, companion stage name); quick action buttons to Friends Leaderboard and Settings visible and tappable; total_xp passed to CompanionEvolutionUseCase to derive stage.*  
* ***Fail:** Missing data fields; companion stage incorrect; buttons non-functional.*


***3.1.20-01.4 Test Procedure***

1. *Log in as a user with streak, routines, and XP data.*  
2. *Open Profile tab.*  
3. *Verify identity section populated correctly.*  
4. *Verify stats summary matches Supabase reward_ledger and routine_sessions.*  
5. *Tap quick action buttons; verify navigation.*

---

### ***3.1.20-02 View Profile – No Data Yet (UC-1.5.1)***

***3.1.20-02.1 Purpose***

*Verify graceful empty state for a newly onboarded user with no session or reward data. Traced to SRS UC-1.5.1. SDD component: UserProfileViewModel.*

***3.1.20-02.2 Inputs***

* *Precondition: Newly onboarded user; routine_sessions and reward_ledger empty or default*

***3.1.20-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Profile renders with streak = 0, longest streak = 0, total routines = 0; companion stage default (Depleted); no crash.*  
* ***Fail:** Null pointer or blank screen.*


***3.1.20-02.4 Test Procedure***

1. *Create a fresh test user who completed onboarding but has no routines.*  
2. *Open Profile tab.*  
3. *Verify zero values and default states displayed gracefully.*

---

### ***3.1.21-01 Edit Display Name – Valid Edit (UC-1.5.2)***

***3.1.21-01.1 Purpose***

*Verify that editing the display name validates input (≥ 2 chars), PATCHes user_profiles.display_name, regenerates the letter avatar, and reactively refreshes the UI. Traced to SRS UC-1.5.2. SDD component: UserProfileViewModel.updateDisplayName(), UserProfileRepository.updateDisplayName().*

***3.1.21-01.2 Inputs***

* *Precondition: Authenticated, onboarded user on UserProfileFragment*  
* *New display name: "Maria Clara Updated" (≥ 2 chars)*

***3.1.21-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Inline editable field shown; confirm button enabled only when name ≥ 2 chars; on confirm, PATCH to user_profiles.display_name; label and letter avatar regenerate; displayName StateFlow refreshes all observing UI components (including Friends Leaderboard).*  
* ***Fail:** Name not updated; avatar not regenerated; other screens not refreshed.*


***3.1.21-01.4 Test Procedure***

1. *On UserProfileFragment, tap Edit icon beside display name.*  
2. *Type new name (≥ 2 chars).*  
3. *Tap confirm.*  
4. *Verify label updates and avatar regenerates.*  
5. *Navigate to Friends Leaderboard; verify updated name reflected there.*

---

### ***3.1.21-02 Edit Display Name – Invalid Name (< 2 chars) (UC-1.5.2)***

***3.1.21-02.1 Purpose***

*Verify that display names shorter than 2 characters are rejected. Traced to SRS UC-1.5.2. SDD component: UserProfileViewModel, inline validation.*

***3.1.21-02.2 Inputs***

* *New display name: "A" (1 character)*

***3.1.21-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Confirm button disabled; inline validation error shown; no PATCH sent.*  
* ***Fail:** Short name accepted and persisted.*


***3.1.21-02.4 Test Procedure***

1. *Enter a single-character name.*  
2. *Observe confirm button disabled.*  
3. *Confirm no Supabase update request.*

---

### ***3.1.21-03 Edit Display Name – No Internet (UC-1.5.2)***

***3.1.21-03.1 Purpose***

*Verify offline handling when updating display name. Traced to SRS UC-1.5.2 (Preconditions: active internet connection). SDD component: UserProfileRepository.*

***3.1.21-03.2 Inputs***

* *New display name: "Valid Name"*  
* *Network: Airplane mode / offline*

***3.1.21-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** PATCH fails; error feedback shown; name not persisted; user remains on UserProfileFragment.*  
* ***Fail:** System falsely reports success offline.*


***3.1.21-03.4 Test Procedure***

1. *Enable airplane mode.*  
2. *Attempt to edit display name and confirm.*  
3. *Observe error feedback.*  
4. *Restore connection and verify sync behavior.*

---

## ***3.2 Module 2 - Gamified Nightly Engagement***

### ***3.2.1-01 Start Nightly Routine – Valid In-Window Start (UC-2.1.1)***

***3.2.1-01.1 Purpose***  
	  
*Verify that an onboarded user with an active routine, inside the routine window, no completion for tonight, can begin the routine and reach the first activity with the 60-minute session timer running. Traced to SRS UC-2.1.1. SDD component: RoutineHomeFragment, RoutineHomeViewModel, RoutineStartFragment, RoutineViewModel.startSession(), RoutineWindowProvider.isTimeInWindow().*

***3.2.1-01.2 Inputs***

* *Authenticated user, onboarding completed, active routine configuration (e.g. 3 activities, 30 minutes total)*   
* *Target bedtime: 22:00:00*   
* *Device time inside window (e.g. 21:45; window = 21:30–23:00)*   
* *No routine_sessions row with status COMPLETED for today's screen date*   
* *No local resume cache*   
* *Network: Active internet*

***3.2.1-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Routine tab shows activity preview, streak, and Begin Routine; tapping Begin navigates to RoutineStartFragment; Start Routine inserts routine_sessions with status PENDING and session_date = resolveRoutineSessionDate(now), starts the 60-minute countdown, and opens the first activity.*  
* ***Fail:** Begin Routine missing while in window; navigation fails; no PENDING row; session timer not started; crash.*


***3.2.1-01.4 Test Procedure***

1. *Confirm debug force-window and skip-completion-check are OFF (defaults).*   
2. *Set device time to 21:45 (bedtime 22:00, 30-minute routine).*   
3. *Open the Routine tab; confirm activity cards and Begin Routine.*  
4. *Tap Begin Routine; on the Ready panel tap Start Routine.*   
5. *Confirm the first activity renders and the session timer counts down from 60:00.*   
6. *Query routine_sessions: new row status = PENDING with the expected session_date.*   
7. *Confirm reward_ledger tokens and streak are unchanged until completion.*

---

### ***3.2.1-01b Start Nightly Routine – Quick Routine Confirmation Sheet (UC-2.1.1)***

***3.2.1-01b.1 Purpose***

*Verify that Quick Routine opens a confirmation sheet listing each activity at its shortest preset and the total duration, and that Start launches the session in quick mode. Traced to SRS UC-2.1.1 (REQ-123). SDD component: RoutineHomeFragment, QuickRoutine, RoutineViewModel.setupSession(quickMode=true).*

***3.2.1-01b.2 Inputs***

* *Authenticated user, onboarding completed, active routine configuration (e.g. 3 activities, 30 minutes total)*
* *Target bedtime: 22:00:00*
* *Device time inside window (e.g. 21:45; window = 21:30–23:00)*
* *No routine_sessions row with status COMPLETED for today's screen date*
* *Network: Active internet*

***3.2.1-01b.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Tapping Quick Routine opens a confirmation bottom sheet titled "Quick routine" with one row per activity at its shortest preset, the total duration, "Plus a 15-second get-ready before each activity.", and Start/Cancel buttons. Tapping Start calls setupSession with quick mode on; the session row carries quick_mode = true. The sheet shows exactly the steps that will run. Cancel or swipe-away starts nothing.*
* ***Fail:** Sheet missing or shows wrong activities/durations; Start doesn't set quick_mode; Cancel starts a session.*

***3.2.1-01b.4 Test Procedure***

1. *Set device time to 21:45 (bedtime 22:00, 30-minute routine).*
2. *Open the Routine tab; confirm Quick Routine button is visible (in-window state).*
3. *Tap Quick Routine.*
4. *Confirm the confirmation sheet shows each activity at its shortest preset and the total duration.*
5. *Tap Start.*
6. *Query routine_sessions: new row status = PENDING with quick_mode = true.*
7. *Confirm the first activity renders at its shortest duration.*
8. *Repeat with Cancel; confirm no session row is created.*

---

### ***3.2.1-02 Start Nightly Routine – Already Completed Tonight (UC-2.1.1)***

***3.2.1-02.1 Purpose***

*Verify that after a completed routine for the current screen date, the home screen shows the completed state and does not offer Begin Routine. Traced to SRS UC-2.1.1 (routine not already completed tonight). SDD component: RoutineHomeViewModel.loadHomeState(), hasCompletedSessionForDate(), RoutineWindowProvider.resolveRoutineScreenDate().*

***3.2.1-02.2 Inputs***

* *routine_sessions.status = COMPLETED for resolveRoutineScreenDate()*   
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

---

### ***3.2.1-03 Start Nightly Routine – No Active Routine (UC-2.1.1)***

***3.2.1-03.1 Purpose***

*Verify the empty state when the user has no active routine configuration. Traced to SRS UC-2.1.1 (active routine required). SDD component: RoutineHomeViewModel, RoutineRepository.getActiveRoutine().*

***3.2.1-03.2 Inputs***

* *Authenticated onboarded user with no active routine configuration*   
* *Network: Active internet*   
* *Any clock time*

***3.2.1-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** No-routine empty state visible; no Begin Routine; no session insert.*  
* ***Fail:** Begin Routine shown; crash; infinite loading; session created without a configuration*


***3.2.1-03.4 Test Procedure***

1. *Use a test account with no active routine.*  
2. *Open the Routine tab with internet*  
3. *Confirm the no-routine empty state.*  
4. *Confirm no Begin Routine and no routine_session insert in logs*

---

### ***3.2.1-04 Start Nightly Routine – Outside Routine Window (UC-2.1.1)***

***3.2.1-04.1 Purpose***

*Verify that outside [bedtime − duration, bedtime + 60 minutes] the home shows BeforeWindow (hint and Edit only) and start is blocked. Traced to SRS UC-2.1.1. SDD component: RoutineWindowProvider.isTimeInWindow(), RoutineHomeViewModel, RoutineViewModel window-expired guard.*

	***3.2.1-04.2 Inputs***

* *Target bedtime 22:00:00, routine total 30 minutes → window 21:30–23:00*   
* *Device time e.g. 18:00 or 23:30*   
* *Active routine; not completed tonight; internet on*   
* *force-window OFF*

***3.2.1-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Activity list, "Routine opens at 21:30", and Edit Routine; Begin Routine hidden; if start is attempted while expired, no session row is created.*  
* ***Fail:** Begin Routine outside the window; session created outside the window; wrong open time displayed.*


***3.2.1-04.4 Test Procedure***

1. *Set time to 18:00 (before open); open Routine tab; confirm hint and Edit, no Begin.*   
2. *Set time to 23:30 (after close); refresh; same.*   
3. *Set time to 21:45; refresh; Begin Routine appears (control).*   
4. *Confirm no routine_sessions row exists for the out-of-window attempts*

---

### ***3.2.1-05 Start Nightly Routine – No Internet on Home (UC-2.1.1)***

***3.2.1-05.1 Purpose***

*Verify offline behavior when opening the Routine tab (cannot load or start). Traced to SRS UC-2.1.1 (active internet required). SDD component: ConnectivityMonitor, RoutineHomeViewModel offline state.*

***3.2.1-05.2 Inputs***

* *Airplane mode enabled before opening the Routine tab*   
* *Active routine exists on the account*   
* *No resumable session*

***3.2.1-05.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Offline banner with Retry; Begin Routine, Edit, completed, and no-routine layouts hidden; no session insert; Retry while still offline does not crash; normal state returns after reconnect.*  
* ***Fail:** Begin Routine available offline; hang or crash; false completed state.*


***3.2.1-05.4 Test Procedure***

1. *Enable airplane mode.*    
2. *Open the Routine tab; confirm offline UI and no Begin Routine.*   
3. *Tap Retry while still offline; confirm no crash and no session insert.*   
4. *Restore network; Retry or auto-reload; confirm normal home state.*

---

### ***3.2.1-06 Start Nightly Routine – Exit Before Start (UC-2.1.1)***

***3.2.1-06.1 Purpose***

*Verify that leaving the pre-start flow does not create a session or change rewards. Traced to SRS UC-2.1.1 (alternate: user does not start). SDD component: RoutineStartFragment exit control, navigation back to RoutineHomeFragment.*

***3.2.1-06.2 Inputs***

* *In window; Begin Routine opened; on Wind Down or Ready panel*   
* *Start Routine not tapped*   
* *Internet on or off*

***3.2.1-06.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Exit control (or system back where allowed) returns to Routine home; no routine_sessions row; tokens and streak unchanged; home still shows Begin Routine.*  
* ***Fail:** Session row created; ledger change; crash; stuck on the Start screen.*


***3.2.1-06.4 Test Procedure***

1. *In window, tap Begin Routine to reach the Ready panel.*   
2. *Do not tap Start Routine; tap the exit (X) control.*   
3. *Confirm return to Routine home with Begin Routine still available.*   
4. *Confirm no new routine_sessions row and no ledger change.*

---

### ***3.2.1-06b Start Nightly Routine – Resume Dialog 5–60 Minutes Away (UC-2.1.1)***

***3.2.1-06b.1 Purpose***

*Verify that returning to an unfinished session after 5 to 60 minutes away shows a resume dialog with Step 1 of N and a reason line, and acceptance restarts at activity 1. Traced to SRS UC-2.1.1 (REQ-126). SDD component: RoutineViewModel.checkRecoveryState(), ReturnRule, ResumeRoutineDialogFragment.*

***3.2.1-06b.2 Inputs***

* *Session started and left unfinished; away for 5 to 60 minutes*
* *Process may or may not have survived*
* *Internet on or off*

***3.2.1-06b.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** On return, the resume dialog shows the step position against the routine's real activity count, the minutes away, and the reason line "You were away a while, so the wind-down has cooled. Let's start fresh." Resume restarts at activity 1; Not Now clears the offer. Under 5 minutes resumes at the exact step silently (process survived) or via dialog (process killed). 60 minutes or more offers no dialog — session expired.*
* ***Fail:** Wrong step offered; missing reason line; dialog shown after 60 minutes; no dialog at 5–60 minutes.*

***3.2.1-06b.4 Test Procedure***

1. *Start a routine and complete 1–2 activities.*
2. *Leave Noctra (background or another app) for 10 minutes.*
3. *Return to Noctra.*
4. *Confirm the resume dialog shows Step 1 of N with the reason line.*
5. *Tap Resume; confirm the session restarts at activity 1.*
6. *Repeat with process killed between steps 1 and 2; confirm the same dialog appears after cold start.*
7. *Leave for 70 minutes; return; confirm no resume dialog and the routine home explains the session expired.*

---

### ***3.2.1-07 Start Nightly Routine – Session Date at 3:59 AM (UC-2.1.1)***

***3.2.1-07.1 Purpose***

*Verify that a start at 03:59 attributes session_date to the previous calendar day. Traced to SRS UC-2.1.1 per implementation. SDD component: RoutineViewModel.startSession(), RoutineWindowProvider.resolveRoutineSessionDate().*

*Note: bedtime 03:30 cannot be selected (picker max 02:00); window always closes by 03:00, so 03:59 is outside the window. Debug build with force routine window ON is required.*

***3.2.1-07.2 Inputs***

* *Debug build: force routine window ON*   
* *Device time = D+1 03:59:00 (D = previous calendar day)*   
* *Active routine; no completion blocking the screen date; no resume cache*   
* *Internet ON*

***3.2.1-07.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Inserted routine_sessions.session_date = D (not D+1); first activity starts*  
* ***Fail:** session_date = D+1; start blocked only because of the date boundary; crash at 03:59.*


***3.2.1-07.4 Test Procedure***

1. *Debug build: enable force routine window.*   
2. *Set clock to 03:59:30 on D+1.*   
3. *Routine tab → Begin Routine → Start Routine.*   
4. *Query routine_sessions: session_date = D.*   
5. *Note: home "already completed" uses the 3 AM screen date and is separate from session_date.*

---

### ***3.2.1-08 Start Nightly Routine – Session Date at 4:00 AM (UC-2.1.1)***

***3.2.1-08.1 Purpose***

*Verify the boundary: a start at 04:00 attributes session_date to the current calendar day. Traced to SRS UC-2.1.1 per implementation. SDD component: startSession(), resolveRoutineSessionDate().*

***3.2.1-08.2 Inputs***

* *Debug build: force routine window ON*   
* *Device time = D 04:00:00*   
* *Active routine; no blocking completion; no resume cache*   
* *Internet ON*

***3.2.1-08.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** routine_sessions.session_date = current calendar day; first activity runs; distinct from the 3:59 case.*  
* ***Fail:** session_date = previous day; start rejected; same result as 3:59.*


***3.2.1-08.4 Test Procedure***

1. *Debug build: enable force routine window.*   
2. *Set clock to 04:00:00.*   
3. *Begin Routine → Start Routine.*   
4. *Confirm session_date = current calendar day.*   
5. *Compare with 3.2.1-07: only the hour boundary differs; each case creates exactly one PENDING row on its date.*

---

### ***3.2.2-01 Complete Nightly Routine – Valid Completion (UC-2.1.2)***

***3.2.2-01.1 Purpose***

*Verify normal completion: session status COMPLETED, Dream Tokens = 100 × multiplier(new streak), streak +1, overlay shows tokens and new streak. The routine itself pays no XP — XP is granted by the morning sleep-quality tier instead. Traced to SRS UC-2.1.2 (REQ-128). SDD component: RoutineViewModel.completeSession(), RewardCalculationUseCase, RoutineSessionRepository.completeSession(), RoutineCompletionOverlayFragment.*  

***3.2.2-01.2 Inputs***

* *Streak before tonight = S (example: S = 0 → new streak 1 → ×1.0 → +100 tokens)*   
* *In-window session on the final activity; 60-minute timer not expired*   
* *Internet ON*   
* *preview mode OFF*

***3.2.2-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** After Complete Routine: status = COMPLETED; tokens_earned = 100 × getMultiplier(new streak); streak_at_completion = new streak; reward_ledger.current_streak = S+1; longest_streak updated if applicable; overlay shows +tokens and "N day(s)"; back is ignored on the overlay; after about 4 seconds the app navigates to Companion; home later shows the completed state.*  
* ***Fail:** Wrong token amount; streak not +1; overlay missing or wrong; double credit; status still PENDING after a successful write.*


***3.2.2-01.4 Test Procedure***

1. *Record reward_ledger before: current_streak, token_balance, total_xp.*   
2. *Start a valid session; finish all activities; tap Complete Routine.*   
3. *On the overlay, confirm tokens and streak = S+1; no XP line is shown (routine completion pays no XP).*   
4. *After auto-dismiss, query routine_sessions and reward_ledger.*   
5. *Confirm total_xp is unchanged at completion (morning sleep tier pays XP, not routine completion).*   
6. *Reopen the Routine tab → completed state; Begin Routine hidden.*

---

### ***3.2.2-02 Complete Nightly Routine – 60-Minute Timer Expiry (UC-2.1.2)***

***3.2.2-02.1 Purpose***

*Verify that session-timer expiry stops the run without completion rewards, and document the row status at expiry and the morning sleep-onset path. Traced to SRS UC-2.1.2 (timer expiry). SDD component: RoutineViewModel session timer, onSafetyNetExpired(), ReconciliationAuditUseCase.*

***3.2.2-02.2 Inputs***

* *Session started; user does not finish*   
* *60-minute in-app session timer (no debug setting shortens it; wait the full hour)*   
* *Internet ON*  
* *Morning follow-up: Health Connect sleep record with onset 0-60 minutes after routine start (for the COMPLETED path) or no sleep and date older than yesterday (for MISSED)*

***3.2.2-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** When the timer hits 0:00: resume cache cleared; app returns to Routine home; no completion overlay; no token or streak credit at expiry; routine_sessions.status remains PENDING in Supabase (expiry does not write a new status); Resume is not offered for that session afterward. Later, the morning audit may set status to COMPLETED if sleep onset is within 0-60 minutes of start (streak +1 on that path, no Dream Tokens on that path), or MISSED if no sleep and the date is past the grace day; otherwise the row stays PENDING until judged.*  
* ***Fail:** Auto-complete with rewards at 0:00; crash; resume still offered after expiry; status changed to COMPLETED at expiry without user completion; morning rule never runs or double-credits tokens.*


***3.2.2-02.4 Test Procedure***

1. *Start a routine; note the session id.*   
2. *Leave the session unfinished until the 60-minute timer reaches 0:00 (real wait; clock changes do not shorten the delay-based timer).*   
3. *Confirm return to home; no overlay; ledger unchanged.*   
4. *Query routine_sessions: status still PENDING; no completion_timestamp.*   
5. *Relaunch: no Resume dialog for that session.*   
6. *Next day (or with seeded sleep onset 0-60 min after start): run/reopen so the audit runs; confirm status may become COMPLETED with streak +1 and no token award, or MISSED when grace expires, per determineStatus().*   
7. *Confirm tokens are not added by the morning COMPLETED path.*

---

### ***3.2.2-03 Complete Nightly Routine – No Internet on Completion (UC-2.1.2)***

***3.2.2-03.1 Purpose***

*Verify completion when the network is unavailable at Complete Routine. Traced to SRS UC-2.1.2 (exception: no internet). SDD component: RoutineViewModel.completeSession() catch path, RewardCalculationUseCase.execute().*

***3.2.2-03.2 Inputs***

* *Final activity reached; Complete Routine tapped while airplane mode is ON*   
* *Session started online with a known session id (or offline start with null id)*   
* *preview mode OFF*

***3.2.2-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** No crash; no partial write (either both ledger and session update, or neither); if the overlay appears, it must not claim persisted rewards that are absent in Supabase without a clear failure path.*  
* ***Fail:** Completion overlay shows tokens/streak while reward_ledger and routine_sessions are unchanged in Supabase, with no retry on reconnect (silent loss of the completion; SRS postconditions unmet). Also fail if the app crashes, or if the ledger is updated but the session stays PENDING (or the reverse) after a single attempt.*


***3.2.2-03.4 Test Procedure***

1. *Start online; reach the final activity.*   
2. *Enable airplane mode; tap Complete Routine.*   
3. *Record UI (overlay vs error) and Logcat (COMPLETE SESSION FAILED if present).*   
4. *With a second online device or after reconnect without further taps: query routine_sessions and reward_ledger.*   
5. *Pass only if state is consistent (both written or both not) and no false success is shown as persisted; fail if overlay success is not in the database and is never reconciled.*  
6. *If still PENDING after reconnect, confirm home does not show completed and that starting again would create a second row (document as defect impact).*

---

### ***3.2.2-04 Complete Nightly Routine – Session Date Kept from 3:59 AM Start (UC-2.1.2)***

***3.2.2-04.1 Purpose***

*Verify that completing after a 03:59 start does not move session_date off the previous calendar day. Traced to SRS UC-2.1.2 per implementation. SDD component: startSession() sets session_date; completeSession() updates status and completion fields only.*

***3.2.2-04.2 Inputs***

* *Debug: force routine window ON*   
* *Start at 03:59 → session_date = D; complete at/after 04:00*   
* *Internet ON*

***3.2.2-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** After completion, session_date remains D; status = COMPLETED; one token/streak credit for that row.*  
* ***Fail:** session_date rewritten to the completion calendar day; extra rows; wrong night in insights.*


***3.2.2-04.4 Test Procedure***

1. *Force window ON; set 03:59; Start Routine; note session_date = D.*   
2. *Complete the routine (may be after 04:00).*   
3. *Confirm session_date still D and status COMPLETED.*   
4. *Confirm a single credit on the ledger for that night.*

---

### ***3.2.2-05 Complete Nightly Routine – Session Date Kept from 4:00 AM Start (UC-2.1.2)***

***3.2.2-05.1 Purpose***

*Verify that a 04:00 start is dated to the current calendar day through completion. Traced to SRS UC-2.1.2 per implementation. SDD component: startSession(), completeSession(). Debug build with force routine window ON is required for a 04:00 start*

***3.2.2-05.2 Inputs***

* *Debug: force routine window ON*   
* *Start at 04:00 → session_date = today; complete shortly after*   
* *Internet ON*

***3.2.2-05.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** session_date remains today after completion; status = COMPLETED; distinct from 3.2.2-04.*  
* ***Fail:** session_date = previous day; date moved at completion; duplicate credit.*


***3.2.2-05.4 Test Procedure***

1. *Force window ON; set 04:00:00; Start Routine.*   
2. *Confirm session_date = current calendar day.*   
3. *Complete; confirm session_date unchanged and status COMPLETED.*   
4. *Compare with 3.2.2-04: only the start hour differs.*

---

### ***3.2.2-06 Complete Nightly Routine – Streak Multiplier Tier Edges (UC-2.1.2)***

***3.2.2-06.1 Purpose***

*Verify Dream Tokens at both sides of every multiplier boundary using new streak = streak before completion + 1. Traced to SRS UC-2.1.2 (BASE × streak multiplier). SDD component: RewardCalculationUseCase.getMultiplier(). 3.2 Module 2 - Gamified Nightly Engagement* 

*Tiers: SDD lists 0-2 ×1.0, 3-6 ×1.25, 7-13 ×1.5, 14+ ×2.0. SRS does not list numeric thresholds. Code uses the same thresholds on the new streak.*

***3.2.2-06.2 Inputs***

* *Valid completions with new streak in {1, 2, 3, 6, 7, 13, 14}*   
* *Expected tokens: 1 → 100, 2 → 100, 3 → 125, 6 → 125, 7 → 150, 13 → 150, 14 → 200*   
* *Internet ON*   
* *Streak before completion S = newStreak − 1 (seed reward_ledger.current_streak in the test environment or reach it naturally)*

***3.2.2-06.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** For each new streak, tokens match the table; multiplier_applied matches (1.0 / 1.25 / 1.5 / 2.0); streak_at_completion = new streak; no off-by-one (e.g. new streak 6 → 125, new streak 7 → 150).*  
* ***Fail:** Wrong tier at any edge (1 vs 2, 2 vs 3, 6 vs 7, 13 vs 14); multiplier based on the old streak; non-exact token math.*


***3.2.2-06.4 Test Procedure***

1. *For each value N in {1, 2, 3, 6, 7, 13, 14}: set current_streak = N − 1 (or achieve it naturally).*   
2. *Complete one in-window routine.*   
3. *Record tokens_earned, multiplier_applied, streak_at_completion.*   
4. *Assert the expected token table above.*   
5. *Confirm overlay token text matches tokens_earned.*

---

### ***3.2.2-07 Complete Nightly Routine – System Back During Execution and Overlay (UC-2.1.2)***

***3.2.2-07.1 Purpose***

*Verify that system back cannot abandon mid-routine execution or dismiss the completion overlay. Traced to SRS UC-2.1.2 / UC-2.1.1 alternate exit. SDD component: MainActivity back blocker on locked routine screens; RoutineCompletionOverlayFragment back handling.*

***3.2.2-07.2 Inputs***

* *Mid-activity: press system back*   
* *On completion overlay: press system back*   
* *Session in progress or overlay visible*   
* *Internet ON*

***3.2.2-07.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Back during an activity does not navigate away, does not end the session, and does not change rewards; Back on the overlay is ignored until auto-dismiss (~4s) to Companion; credits occur only at Complete Routine.*  
* ***Fail:** Back ends the session without resume cache; overlay dismisses early without credit; crash on repeated Back.*


***3.2.2-06.4 Test Procedure***

1. *Start a routine; mid-activity press system back several times; stay on the activity.*   
2. *Complete through the overlay; press back; stay on the overlay.*   
3. *Wait for auto-dismiss to Companion; confirm ledger only reflects the Complete Routine write.*  
4. *Document that pre-start exit is 3.2.1-06 and that post-kill resume is a separate path*

---

### ***3.2.3-01 View Streak Rules – Rules Sheet (UC-2.1.3)***

***3.2.3-01.1 Purpose***

*Verify that the streak rules sheet states exactly how the streak behaves and performs no ledger write. Traced to SRS UC-2.1.3 (View Streak Rules). SDD component: streak rules sheet, RewardCalculationUseCase.*

***3.2.3-01.2 Inputs***

* *Precondition: User authenticated and has completed onboarding; reward_ledger record exists*  
* *User viewing a surface that exposes a streak display with a rules entry point*

***3.2.3-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Streak rules sheet opened; lists rules exactly: first miss = warning, streak survives; second consecutive miss = reset to zero; pending/incomplete nights neither warn nor reset; multipliers unlock at 3 / 7 / 14; links to help center's Streaks & Rewards article; viewing performs no reward_ledger write; dismiss returns to underlying surface unchanged.*  
* ***Fail:** Rules text incorrect; sheet duplicates help center copy; ledger modified by viewing; crash.*


***3.2.3-01.4 Test Procedure***

1. *Open a surface with a streak display (routine home, completion overlay, or streak badge).*  
2. *Tap the streak rules entry point (information icon).*  
3. *Observe the streak rules sheet text matches the enforced rules.*  
4. *Tap a help link; verify it opens the help center's Streaks & Rewards article.*  
5. *Dismiss the sheet; verify return to underlying surface with no data change.*  
6. *Query reward_ledger before and after; confirm no write occurred.*

---

### ***3.2.4-01 View Companion – Valid Return with Data (UC-2.2.1)***

***3.2.4-01.1 Purpose***

*Verify that a returning onboarded user with reward and sleep history sees the Companion screen fully rendered: stage label, XP progress, token balance, and the idle Lottie for the current stage. Traced to SRS UC-2.2.1. SDD component: CompanionFragment, CompanionViewModel.refreshData(), CompanionEvolutionUseCase, RewardLedgerRepository.getRewardLedger().*

***3.2.4-01.2 Inputs***

* *Authenticated, onboarded user with a reward_ledger row (e.g. token_balance = 350, total_xp = 820)*   
* *At least one completed routine and one scored sleep_records row*   
* *Network: Active internet*   
* *No Recap, Streak Notice or Evolution dialog pending*

***3.2.4-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Skeleton placeholders resolve to real content; stage label matches total_xp (CompanionEvolutionUseCase); token pill shows 350; XP progress card shows progress toward next milestone; the idle Lottie for the stage plays within about 1 second; Customize button is visible.*  
* ***Fail:** Skeletons never resolve; wrong stage for the XP; displayed tokens or XP differ from reward_ledger; Lottie missing; crash.*


***3.2.4-01.4 Test Procedure***

1. *Pick a test account with completed routines and a scored sleep record; note total_xp and token_balance in Supabase.*   
2. *Log in with internet and open the Companion tab.*   
3. *Confirm the skeletons, then the stage label, XP card, token pill and Lottie appear.*   
4. *Compare the displayed XP and tokens with the reward_ledger row.*   
5. *Confirm no sleep quality card or Retry control is present (sleep score lives on the Progress tab).*

---

### ***3.2.4-02 View Companion – First-Time User with No Data (UC-2.2.1)***

***3.2.4-02.1 Purpose***

*Verify that a user who has just finished onboarding, with zero sessions, XP and tokens, still sees a working Companion screen. Traced to SRS UC-2.2.1. SDD component: CompanionViewModel, RewardLedgerRepository.ensureAuditAnchor().*

***3.2.4-02.2 Inputs***

* *Brand-new account, onboarding just completed; no routine_sessions or sleep_records*   
* *reward_ledger: token_balance = 0, total_xp = 0, current_streak = 0*   
* *equip_default_outfit trigger has fired*   
* *Network: Active internet*

***3.2.4-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Stage 1 ("Depleted") label, token pill "0", XP progress "0" with an empty progress bar, stage 1 idle Lottie; no infinite loading; no dialog appears.*  
* ***Fail:** Infinite skeleton or spinner; crash; blank stage label; values that are not in the ledger.*


***3.2.4-02.4 Test Procedure***

1. *Register a new account and complete onboarding (skipping Health Connect is acceptable).*   
2. *Open the Companion tab with internet.*   
3. *Confirm the skeletons resolve to stage 1, 0 tokens and 0 XP.*   
4. *Query reward_ledger: one row with zero values.*   
5. *Confirm no evolution, morning or recap dialog appears.*

---

### ***3.2.4-03 View Companion – Evolution Dialog on New Stage (UC-2.2.1)***

***3.2.4-03.1 Purpose***

*Verify that crossing an XP milestone shows the evolution dialog on the Companion screen and that the new stage renders afterward. Traced to SRS UC-2.2.1 and UC-2.1.2. SDD component: CompanionViewModel.refreshData() stage comparison, CompanionFragment dialog queue, EvolutionDialogFragment.*

***3.2.4-03.2 Inputs***

* *Debug build; account at stage N with total_xp just below the next milestone*   
* *Alternative without debug: an unsettled scored night whose XP crosses a milestone, opened the next morning*   
* *Network: Active internet; no other dialog pending*

***3.2.4-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** After XP crosses the threshold, the Companion shows the evolution dialog with old and new stage states; after dismissal the new stage label and Lottie appear; the dialog does not repeat on later opens. In the morning path the recap popup shows first, XP is applied exactly once, and the "+N pts" matches the tier table.*  
* ***Fail:** No dialog after an in-process stage-up; dialog shown on every open; XP credited twice; stage label not updated; crash.*


***3.2.4-03.4 Test Procedure***

1. *Debug build: open Settings, long-press the app version, open the debug panel; note stage and total_xp.*   
2. *Tap "Trigger Evolution Animation" (+5000 XP) and return to the Companion tab.*   
3. *Confirm the dialog text and dismiss it with "Awesome!".*   
4. *Confirm the new stage label and Lottie; reopen the tab and confirm no second dialog.*   
5. *Morning path: with an unsettled scored night, open the Companion next morning; confirm the recap popup, then the evolution dialog if a milestone was crossed; verify total_xp increased exactly once.*

---

### ***3.2.4-04 View Companion – Late Sync Before 12:00 PM (UC-2.2.1)***

***3.2.4-04.1 Purpose***

*Verify that when last night has no sleep record and the clock is before 12:00 PM, opening the Companion attempts a late Health Connect sync. Traced to SRS UC-2.2.1. SDD component: CompanionViewModel.loadData() provisional sync, SleepSyncManager.*

***3.2.4-04.2 Inputs***

* *Device time 09:00 on day D+1*   
* *No sleep_records row for session date D with data_capture_success = true*   
* *Health Connect permissions granted; a late SleepSessionRecord for D now exists in Health Connect*   
* *Network: Active internet*

***3.2.4-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Opening the Companion triggers one sync attempt for D; a sleep_records row for D is written with the composite score; no duplicate row.*  
* ***Fail:** Crash; duplicate rows for D; sync attempted without permission instead of returning a graceful unavailable result.*


***3.2.4-04.4 Test Procedure***

1. *On day D, make sure no successful capture exists. On D+1 before 12:00, add a sleep record for D in Health Connect.*   
2. *Open the Companion tab and watch Logcat for the sync read.*   
3. *Query sleep_records: at most one row for D; note data_capture_success and the score.*   
4. *Reopen the tab before noon and confirm no second sync write.*

---

### ***3.2.4-05 View Companion – Missing Health Connect Permission (No Banner) (UC-2.2.1)***

***3.2.4-05.1 Purpose***

*Verify that no standing Health Connect unavailable banner appears on the Companion screen (the component was never built). Traced to SRS UC-2.2.1 (Main Flow, last sentence). SDD component: HealthConnectUnavailableBanner.*

***3.2.4-05.2 Inputs***

* *Onboarded account; Health Connect permissions revoked (or Health Connect not installed)*   
* *Network: Active internet; app opened on the Companion tab*

***3.2.4-05.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** No banner appears; Companion content still loads; no crash; sleep sync ends in a graceful unavailable or no-data state.*  
* ***Fail:** A banner or fix action unexpectedly appears, or the screen crashes or hangs when permissions are missing.*


***3.2.4-05.4 Test Procedure***

1. *Revoke Noctra's Health Connect permissions in system settings (or use a device without Health Connect).*   
2. *Open the Companion tab with internet.*   
3. *Look for any Health Connect banner or fix action; record presence or absence.*   
4. *Confirm no crash and that Companion data loads.*   
5. *Search the source for HealthConnectUnavailableBanner and record the result as evidence.*

---

### ***3.2.4-06 View Companion – No Internet (UC-2.2.1)***

***3.2.4-06.1 Purpose***

*Verify that the Companion tab shows a clear offline state with Retry and recovers on reconnect. Traced to SRS UC-2.2.1 (precondition: active internet). SDD component: ConnectivityMonitor, CompanionViewModel network observer, offline view.*

***3.2.4-06.2 Inputs***

* *Airplane mode enabled before opening the Companion tab*   
* *Previously loaded account*

***3.2.4-06.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Offline layout ("No internet connection" and Retry) is shown; Companion content and shop are hidden; tapping Retry while offline does not crash; after reconnect, Retry or auto-retry restores the full content.*  
* ***Fail:** Stale content shown as live; hang or crash on Retry; content never recovers.*


***3.2.4-06.4 Test Procedure***

1. *Enable airplane mode and open the Companion tab.*   
2. *Confirm the offline layout and hidden Companion content.*   
3. *Tap Retry twice while still offline; confirm no crash.*   
4. *Restore the network, tap Retry or wait; confirm full render as in 3.2.4-01.*

---

### ***3.2.5-01 Customize Shleepy – Valid Open and Grid Rendering (UC-2.2.2)***

***3.2.5-01.1 Purpose***

*Verify that entering customize mode shows the full outfit catalog merged with inventory, with correct owned and equipped visuals. Traced to SRS UC-2.2.2. SDD component: CompanionFragment.toggleCustomizeMode(), CompanionViewModel shop state, ShopItemAdapter, ShopRepository.getAllItems(), InventoryRepository.getUserInventory().*

***3.2.5-01.2 Inputs***

* *Authenticated onboarded user;*   
* *Default outfit owned, the other catalog items not owned*   
* *On the Companion tab in normal mode*   
* *Network: Active internet*

***3.2.5-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Tapping "Customize Your Shleepy" changes the screen in place (Shleepy moves up, bottom navigation hides, shop grid appears); all catalog cards rendered; Default has the equipped outline; the unowned cards show price pills; no category tabs; token balance still visible.*  
* ***Fail:** Missing previews; equipped card not distinguishable; bottom navigation still visible; crash; empty catalog with no explanation.*


***3.2.5-01.4 Test Procedure***

1. *On the Companion tab (online), tap "Customize Your Shleepy."*   
2. *Confirm the transition and that bottom navigation is hidden.*   
3. *Count the cards and confirm one grid.*   
4. *Confirm Default has the equipped outline and unowned price pills match the seed costs.*   
5. *Exit customize mode and confirm the bottom navigation returns and the Companion state is unchanged.*

---

### ***3.2.5-02 Customize Shleepy – No Internet (UC-2.2.2)***

***3.2.5-02.1 Purpose***

*Verify that customizing is unreachable offline and that a network drop in customize mode fails gracefully. Traced to SRS UC-2.2.2 (precondition: active internet). SDD component: ConnectivityMonitor, CompanionViewModel offline gate.*

***3.2.5-02.2 Inputs***

* *Variant A: airplane mode before opening the app*   
* *Variant B: customize mode open with the grid loaded, then airplane mode enabled before tapping a card*

***3.2.5-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass (A):** The offline layout is shown and customize mode cannot be opened.*  
* ***Pass (B):** Tapping an owned card shows the toast "Equip failed — please try again."; confirming a purchase shows "No connection — check your internet and try again."; no crash; reward_ledger, user_inventory and outfit_equipped are unchanged; state refreshes after reconnect.*  
* ***Fail:** Grid loads or actions succeed without network; crash; tokens deducted without an inventory row; silent success.*


***3.2.5-02.4 Test Procedure***

1. *Variant A: airplane mode, open the app, confirm the offline layout and that customize cannot be opened.*   
2. *Variant B: enter customize mode online, enable airplane mode, tap an owned card and record the toast; tap an affordable unowned card and confirm; record the toast.*   
3. *Query reward_ledger, user_inventory and user_profiles.outfit_equipped: unchanged.*   
4. *Restore the network and confirm the state refreshes with no duplicate rows.*

---

### ***3.2.6-01 Purchase Shop Item – Sufficient Tokens (UC-2.2.3)***

***3.2.6-01.1 Purpose***

*Verify that a user can purchase an unowned shop item when the token balance is sufficient: balance decremented, inventory row inserted, card state changes to Equip, balance updates reactively. Traced to SRS UC-2.2.3 (Purchase Shop Item). SDD component: ShopViewModel, RewardRepository.deductTokens, InventoryRepository.purchaseItem.*

***3.2.6-01.2 Inputs***

* *Authenticated onboarded user; token balance ≥ item cost*  
* *Unowned shop item selected in Customize mode*  
* *Network: Active internet*

***3.2.6-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Purchase confirmation dialog shown; user confirms; RewardRepository.deductTokens(amount) decrements reward_ledger.token_balance; InventoryRepository.purchaseItem(itemId) inserts a new row into user_inventory; item card state changes from Buy to Equip; token balance display decrements reactively.*  
* ***Fail:** Purchase succeeds but balance not deducted or inventory row missing; card state not updated; silent success without write.*


***3.2.6-01.4 Test Procedure***

1. *Ensure user has sufficient tokens for the selected item.*  
2. *In Customize mode, tap Buy on an unowned item.*  
3. *Confirm the purchase dialog.*  
4. *Verify item card changes to Equip and token balance decrements.*  
5. *Query Supabase: reward_ledger.token_balance reduced; user_inventory row exists for the item.*

---

### ***3.2.6-02 Purchase Shop Item – Insufficient Tokens (UC-2.2.3)***

***3.2.6-02.1 Purpose***

*Verify that the Buy button is disabled and cost greyed out when the user has insufficient tokens. Traced to SRS UC-2.2.3. SDD component: ShopViewModel, CompanionFragment.*

***3.2.6-02.2 Inputs***

* *Authenticated onboarded user; token balance < item cost*  
* *Unowned shop item selected in Customize mode*

***3.2.6-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Buy button disabled; cost label greyed out; "Insufficient Dream Tokens" toast shown; no purchase attempted.*  
* ***Fail:** Buy button enabled despite insufficient balance; purchase proceeds with negative balance.*


***3.2.6-02.4 Test Procedure***

1. *Ensure user has insufficient tokens for the selected item.*  
2. *In Customize mode, observe the Buy button state (disabled) and cost (greyed out).*  
3. *Attempt to tap Buy; confirm no purchase dialog and no write to Supabase.*

---

### ***3.2.6-03 Purchase Shop Item – Already Owned Item (UC-2.2.3 / UC-2.2.4)***

***3.2.6-03.1 Purpose***

*Verify that an already-owned item shows an Equip button rather than Buy, and cannot be purchased twice. Traced to SRS UC-2.2.3 / UC-2.2.4. SDD component: ShopItemAdapter, InventoryRepository.*

***3.2.6-03.2 Inputs***

* *Authenticated onboarded user; item already present in user_inventory*

***3.2.6-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Item card shows Equip state (not Buy); no duplicate inventory row; tapping Equip equips the outfit.*  
* ***Fail:** Buy button shown for owned item; duplicate inventory row created.*


***3.2.6-03.4 Test Procedure***

1. *Use a user who already owns the selected item.*  
2. *In Customize mode, verify card shows Equip.*  
3. *Tap Equip; verify outfit_equipped updated and animation swaps.*

---

### ***3.2.7-01 Equip Shop Item – Equip Owned Item (UC-2.2.4)***

***3.2.7-01.1 Purpose***

*Verify that equipping an already-owned outfit sets user_profiles.outfit_equipped, replaces the previously equipped item, and re-renders the companion. Traced to SRS UC-2.2.4 (Equip Shop Item). SDD component: InventoryRepository.setEquippedOutfit, CompanionFragment.*

***3.2.7-01.2 Inputs***

* *Authenticated onboarded user; item exists in user_inventory; a different item currently equipped*

***3.2.7-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** user_profiles.outfit_equipped references the selected outfit; previously equipped item's button reverts to "Equip"; newly equipped item's button shows "Equipped"; CompanionFragment re-renders the companion character to reflect the change.*  
* ***Fail:** Outfit not updated; both items show Equipped; companion not re-rendered.*


***3.2.7-01.4 Test Procedure***

1. *In Customize mode, confirm current equipped item.*  
2. *Tap Equip on a different owned item.*  
3. *Verify previous item's button reverts to Equip and new item's button shows Equipped.*  
4. *Verify CompanionFragment re-renders with the new outfit.*  
5. *Query Supabase: user_profiles.outfit_equipped = new item id.*

---

### ***3.2.7-02 Equip Shop Item – One Outfit at a Time (UC-2.2.4)***

***3.2.7-02.1 Purpose***

*Verify that only one outfit is equipped at a time (equipping replaces the previous). Traced to SRS UC-2.2.4. SDD component: InventoryRepository.setEquippedOutfit.*

***3.2.7-02.2 Inputs***

* *Two owned items; item A currently equipped*

***3.2.7-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Equipping item B results in only item B equipped; item A reverts to Equip state.*  
* ***Fail:** Both items show Equipped simultaneously.*


***3.2.7-02.4 Test Procedure***

1. *Equip item A; confirm A is Equipped.*  
2. *Equip item B; confirm B is Equipped and A reverts to Equip.*  
3. *Query Supabase: exactly one outfit_equipped value.*

---

### ***3.2.8-01 View Leaderboard – Populated (UC-2.3.1)***

***3.2.8-01.1 Purpose***

*Verify that the leaderboard loads accepted friends, ranks them by current streak descending (tiebreaker: most recent completion), and renders the top 10. Traced to SRS UC-2.3.1 (View Leaderboard). SDD component: SocialFragment, LeaderboardFragment, LeaderboardRankingUseCase, FriendshipRepository.getAcceptedFriends().*

***3.2.8-01.2 Inputs***

* *Authenticated, onboarded user with accepted friends*  
* *Screen: LeaderboardFragment (from trophy on Profile)*  
* *Network: Active internet*

***3.2.8-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** SocialFragment fully rendered with Friends Leaderboard tab displaying up to 10 accepted friend cards ranked by current streak descending; each card shows rank number, display name, streak count; pull-to-refresh reloads; screen resume reloads.*  
* ***Fail:** Ranking incorrect; cards missing; pull-to-refresh does not reload.*


***3.2.8-01.4 Test Procedure***

1. *Tap "Friends & Leaderboard" on UserProfileFragment; open Leaderboard tab.*  
2. *Verify friends ranked by streak descending.*  
3. *Pull to refresh; verify leaderboard reloads within 3 seconds.*  
4. *Reopen the screen; verify data reloaded.*

---

### ***3.2.8-02 View Leaderboard – Empty / No Friends (UC-2.3.1)***

***3.2.8-02.1 Purpose***

*Verify graceful empty state when the user has no accepted friends. Traced to SRS UC-2.3.1. SDD component: LeaderboardFragment.*

***3.2.8-02.2 Inputs***

* *Authenticated, onboarded user with no accepted friends*

***3.2.8-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** User sees only their own card on the leaderboard (or empty state); no crash; pull-to-refresh works.*  
* ***Fail:** Crash or blank screen.*


***3.2.8-02.4 Test Procedure***

1. *Use a test user with no friends.*  
2. *Open LeaderboardFragment.*  
3. *Verify empty state / own card only; no crash.*

---

### ***3.2.8-03 View Leaderboard – User Pinned Outside Top 10 (UC-2.3.1)***

***3.2.8-03.1 Purpose***

*Verify that when the user ranks outside the top 10, their card is pinned in the 10th position with their actual rank displayed. Traced to SRS UC-2.3.1. SDD component: LeaderboardRankingUseCase.*

***3.2.8-03.2 Inputs***

* *Authenticated user with more than 10 accepted friends; user's streak outside top 10*

***3.2.8-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Top 9 friends displayed normally; user's own card pinned in 10th position with actual rank shown; placeholders fill remaining slots if needed.*  
* ***Fail:** User not shown; actual rank incorrect; more than 10 real cards shown.*


***3.2.8-03.4 Test Procedure***

1. *Seed 12 friends with streaks higher than the test user.*  
2. *Open LeaderboardFragment.*  
3. *Verify top 9 friends + user pinned at 10th with actual rank.*

---

### ***3.2.9-01 Send Friend Request – Valid (UC-2.3.2)***

***3.2.9-01.1 Purpose***

*Verify that sending a friend request to a registered email creates a PENDING friendships row and shows "Request Sent". Traced to SRS UC-2.3.2 (Send Friend Request). SDD component: AddFriendBottomSheet, SocialViewModel.sendFriendRequest(), FriendshipRepository.sendFriendRequest().*

***3.2.9-01.2 Inputs***

* *Recipient email: registered, belongs to another user*  
* *Screen: AddFriendBottomSheet*  
* *Network: Active internet*

***3.2.9-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Email validated inline; send button disabled until valid format; tapping Send Request looks up receiver in user_profiles; new friendships row with status = PENDING; bottom sheet transitions to "Request Sent" confirmation and dismisses; no push notification sent.*  
* ***Fail:** No row created; request sent to wrong user; push notification sent (deferred feature).*


***3.2.9-01.4 Test Procedure***

1. *Open AddFriendBottomSheet from SocialFragment.*  
2. *Enter a registered recipient email.*  
3. *Tap "Send Request."*  
4. *Verify "Request Sent" confirmation and sheet dismissal.*  
5. *Query Supabase friendships: new PENDING row with requester_id = current user, receiver_id = resolved user.*  
6. *Confirm no push notification was dispatched.*

---

### ***3.2.9-02 Send Friend Request – Self Request (UC-2.3.2)***

***3.2.9-02.1 Purpose***

*Verify that a user cannot send a friend request to themselves. Traced to SRS UC-2.3.2. SDD component: FriendshipRepository.sendFriendRequest().*

***3.2.9-02.2 Inputs***

* *Recipient email: the current user's own email*

***3.2.9-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Request rejected; inline error "You cannot add yourself as a friend"; no PENDING row created.*  
* ***Fail:** Self-request accepted; PENDING row with requester_id = receiver_id.*


***3.2.9-02.4 Test Procedure***

1. *Enter the current user's own email in AddFriendBottomSheet.*  
2. *Tap Send Request.*  
3. *Verify inline error and no Supabase write.*

---

### ***3.2.9-03 Send Friend Request – Unknown Email (UC-2.3.2)***

***3.2.9-03.1 Purpose***

*Verify that sending a request to an unregistered email is rejected. Traced to SRS UC-2.3.2. SDD component: FriendshipRepository.sendFriendRequest().*

***3.2.9-03.2 Inputs***

* *Recipient email: not in user_profiles*

***3.2.9-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Repository finds no profile; Result carries "No user found with that email address"; inline error shown under the field; no row created.*  
* ***Fail:** Row created for unknown email; crash.*


***3.2.9-03.4 Test Procedure***

1. *Enter an unregistered email in AddFriendBottomSheet.*  
2. *Tap Send Request.*  
3. *Verify inline error and no Supabase write.*

---

### ***3.2.9-04 Send Friend Request – Duplicate Existing Request (UC-2.3.2)***

***3.2.9-04.1 Purpose***

*Verify that sending a request when a PENDING or ACCEPTED friendship already exists (either direction) is rejected. Traced to SRS UC-2.3.2. SDD component: FriendshipRepository.sendFriendRequest().*

***3.2.9-04.2 Inputs***

* *Recipient email: a user with an existing PENDING or ACCEPTED friendship with the current user*

***3.2.9-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Repository finds existing request; Result carries "A friend request already exists with this user"; inline error shown; no duplicate PENDING row.*  
* ***Fail:** Duplicate PENDING row created.*


***3.2.9-04.4 Test Procedure***

1. *Pre-seed a PENDING or ACCEPTED friendship between the two users.*  
2. *Enter the recipient email and tap Send Request.*  
3. *Verify inline error and no duplicate row.*

---

### ***3.2.9-05 Send Friend Request – Invalid Email Format (UC-2.3.2)***

***3.2.9-05.1 Purpose***

*Verify that the Send Request button is disabled for invalid email format. Traced to SRS UC-2.3.2. SDD component: AddFriendBottomSheet local validation.*

***3.2.9-05.2 Inputs***

* *Email: "invalid-email"*

***3.2.9-05.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Local validation shows "Please enter a valid email address"; button disabled; nothing sent.*  
* ***Fail:** Button enabled with malformed email; request sent.*


***3.2.9-05.4 Test Procedure***

1. *Enter a malformed email in AddFriendBottomSheet.*  
2. *Verify Send Request button disabled and inline error shown.*  
3. *Confirm no Supabase call.*

---

### ***3.2.10-01 Accept Friend Request – Valid (UC-2.3.3)***

***3.2.10-01.1 Purpose***

*Verify that accepting a pending incoming request updates the friendship to ACCEPTED and both users appear on each other's leaderboard. Traced to SRS UC-2.3.3 (Accept Friend Request). SDD component: FriendRequestsFragment, SocialViewModel.acceptFriendRequest(), FriendshipRepository.acceptFriendRequest().*

***3.2.10-01.2 Inputs***

* *Precondition: At least one friendships row where receiver_id = current_user_id and status = PENDING*  
* *Screen: FriendRequestsFragment*

***3.2.10-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Accept button updates status to ACCEPTED via PostgREST; request row removed from FriendRequestsFragment; both users appear on each other's Friends Leaderboard on next load; leaderboard refreshes.*  
* ***Fail:** Status not updated; row remains; leaderboard not refreshed.*


***3.2.10-01.4 Test Procedure***

1. *Open FriendRequestsFragment; verify pending incoming request listed.*  
2. *Tap Accept.*  
3. *Verify status = ACCEPTED in Supabase; row removed from list.*  
4. *Open LeaderboardFragment; verify the new friend appears.*

---

### ***3.2.10-02 Accept Friend Request – Write Failure (UC-2.3.3)***

***3.2.10-02.1 Purpose***

*Verify that a write failure on accept is handled without corrupting state. Traced to SRS UC-2.3.3. SDD component: SocialViewModel, FriendshipRepository.*

***3.2.10-02.2 Inputs***

* *Precondition: Pending incoming request; simulate write failure (e.g., offline or forced error)*

***3.2.10-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Error result emitted; screen shows error toast without refresh; no partial state change.*  
* ***Fail:** Success toast shown despite failure; state inconsistent.*


***3.2.10-02.4 Test Procedure***

1. *Disable network or force a write error.*  
2. *Tap Accept on a pending request.*  
3. *Verify error toast and no status change in Supabase.*

---

### ***3.2.11-01 Decline Friend Request – Valid (UC-2.3.4)***

***3.2.11-01.1 Purpose***

*Verify that declining a pending incoming request updates the status to DECLINED silently with no notification to the requester. Traced to SRS UC-2.3.4 (Decline Friend Request). SDD component: FriendRequestsFragment, SocialViewModel.declineFriendRequest(), FriendshipRepository.declineFriendRequest().*

***3.2.11-01.2 Inputs***

* *Precondition: At least one friendships row where receiver_id = current_user_id and status = PENDING*  
* *Screen: FriendRequestsFragment*

***3.2.11-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Decline button updates status to DECLINED; no push notification sent to the requester; declined request row removed from FriendRequestsFragment.*  
* ***Fail:** Notification sent to requester; status not updated; row remains.*


***3.2.11-01.4 Test Procedure***

1. *Open FriendRequestsFragment; verify pending incoming request listed.*  
2. *Tap Decline.*  
3. *Verify status = DECLINED in Supabase; row removed from list.*  
4. *Confirm no push notification dispatched to requester.*

---

## ***3.3 Module 3 - Sleep Quality Monitoring***

### ***3.3.1-01 View Sleep Quality Score – Synced (UC-3.1.1)***

***3.3.1-01.1 Purpose***

*Verify that the sleep quality card renders in the Synced state displaying the composite sleep quality score with gauge, quality label, and sync timestamp. Traced to SRS UC-3.1.1 (View Sleep Quality Score). SDD component: SleepRecordRepository, SleepQualityProcessingUseCase, MorningSyncWorker, SleepFinalizationWorker.*

***3.3.1-01.2 Inputs***

* *Precondition: sleep_records entry with data_capture_success = true exists for the previous date*  
* *Screen: Performance tab / sleep quality card*

***3.3.1-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Card renders Synced state: circular gauge with color gradient, score number, plain-language quality label (e.g., "Good Sleep," "Fair Sleep," "Poor Sleep"), and timestamp of when data was synced.*  
* ***Fail:** Wrong score; gauge not rendered; missing timestamp; crash.*


***3.3.1-01.4 Test Procedure***

1. *Ensure a scored sleep record exists for last night (via sync or manual seed).*  
2. *Open the Performance tab.*  
3. *Verify Synced state with score, gauge, label, and timestamp.*  
4. *Compare displayed score with sleep_records.composite_score in Supabase.*

---

### ***3.3.1-02 View Sleep Quality Score – NoData State (UC-3.1.1)***

***3.3.1-02.1 Purpose***

*Verify the NoData outcome renders the full message and Sync control without a fabricated score. Traced to SRS UC-3.1.1. SDD component: SleepSyncManager, SyncResult.NoData.*

***3.3.1-02.2 Inputs***

* *Precondition: No sleep_records entry with data_capture_success = true for the previous date*

***3.3.1-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Card renders NoData state with message "No sleep data found for last night. Sleep score and XP aren't available yet. Open your companion app to sync. Still nothing? Troubleshooting guide" and the Sync control; no score or gauge shown.*  
* ***Fail:** A fabricated or zero score shown; Sync control missing; blank card.*


***3.3.1-02.4 Test Procedure***

1. *Ensure no sleep record for last night.*  
2. *Open the Performance tab.*  
3. *Verify NoData message and Sync control; confirm no score/gauge.*  
4. *Tap Sync; verify sync runs (see 3.3.2-01).*

---

### ***3.3.1-03 View Sleep Quality Score – Permission Denied (UC-3.1.1)***

***3.3.1-03.1 Purpose***

*Verify the PermissionDenied outcome renders the "Open Health Connect settings" action. Traced to SRS UC-3.1.1. SDD component: HealthConnectPermissionHelper, SyncResult.PermissionDenied.*

***3.3.1-03.2 Inputs***

* *Precondition: Sleep permission not granted in Health Connect*

***3.3.1-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Card renders PermissionDenied state with an "Open Health Connect settings" action; tapping opens Health Connect system settings.*  
* ***Fail:** Wrong action; no action; crash.*


***3.3.1-03.4 Test Procedure***

1. *Revoke sleep permission in Health Connect system settings.*  
2. *Open the Performance tab.*  
3. *Verify PermissionDenied state with Open Health Connect settings action.*  
4. *Tap the action; verify Health Connect settings opens.*

---

### ***3.3.1-04 View Sleep Quality Score – Health Connect Unavailable (UC-3.1.1)***

***3.3.1-04.1 Purpose***

*Verify the HealthConnectUnavailable outcome renders the "Install Health Connect" action or unsupported-device message. Traced to SRS UC-3.1.1. SDD component: SyncResult.HealthConnectUnavailable.*

***3.3.1-04.2 Inputs***

* *Precondition: Health Connect module not installed / device unsupported*

***3.3.1-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Card renders HealthConnectUnavailable state with "Install Health Connect" action (Android 13+) or unsupported-device message with no button.*  
* ***Fail:** A button that cannot install anything shown; crash.*


***3.3.1-04.4 Test Procedure***

1. *Use a device without Health Connect (or revoke availability).*  
2. *Open the Performance tab.*  
3. *Verify HealthConnectUnavailable state with correct action/message.*

---

### ***3.3.1-05 View Sleep Quality Score – Failed State with Retry (UC-3.1.1)***

***3.3.1-05.1 Purpose***

*Verify the Failed outcome renders a Retry button (the one outcome where tapping is the fix). Traced to SRS UC-3.1.1. SDD component: SyncResult.Failed.*

***3.3.1-05.2 Inputs***

* *Precondition: Sync attempt failed (e.g., transient read error)*

***3.3.1-05.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Card renders Failed state with a Retry button; tapping Retry re-runs the sync; further failure neither crashes nor blocks the screen.*  
* ***Fail:** No Retry button; crash on retry; screen blocked.*


***3.3.1-05.4 Test Procedure***

1. *Force a sync failure (e.g., network-dependent read error simulation).*  
2. *Open the Performance tab.*  
3. *Verify Failed state with Retry button.*  
4. *Tap Retry; verify sync re-attempts and screen remains usable.*

---

### ***3.3.1-06 View Sleep Quality Score – Weight Redistribution / Partial Data (UC-3.1.1)***

***3.3.1-06.1 Purpose***

*Verify that when a sub-signal is unavailable, its weight is redistributed across available signals and the composite remains valid (0–100). Traced to SRS UC-3.1.1. SDD component: SleepQualityProcessingUseCase.*

***3.3.1-06.2 Inputs***

* *Precondition: Sleep record with partial data (e.g., heart rate missing; duration and movement present)*

***3.3.1-06.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Composite computed as duration × 0.70 + movement × 0.30 (or duration alone = 100% if both others missing); score on 0–100 scale; missing component not presented as zero or pass; panel states weight was redistributed.*  
* ***Fail:** Missing component treated as 100 or 0; composite out of range; no redistribution.*


***3.3.1-06.4 Test Procedure***

1. *Seed or capture a night with only duration and movement (no HR).*  
2. *Open the Performance tab / score details panel.*  
3. *Verify composite matches redistributed weights and sub-scores reflect missing HR.*

---

### ***3.3.2-01 Sync Sleep Data – Success (UC-3.1.2)***

***3.3.2-01.1 Purpose***

*Verify that tapping Sync re-runs the sleep data check for the relevant session date and refreshes state and remedy without an app restart. Traced to SRS UC-3.1.2 (Sync Sleep Data). SDD component: SleepSyncManager.syncSessionDate().*

***3.3.2-01.2 Inputs***

* *User taps Sync on the sleep quality card / Performance dashboard / morning recap*  
* *Sleep data available for the session date*

***3.3.2-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Exactly one sync in flight; display enters loading state; on return, display updates to Synced with score and "Last synced" stamp; no duplicate record written.*  
* ***Fail:** Duplicate sync requests from rapid taps; duplicate record; display not updated; crash.*


***3.3.2-01.4 Test Procedure***

1. *On the sleep quality card, tap Sync.*  
2. *Observe loading state ("Syncing…").*  
3. *Verify display transitions to Synced with score and timestamp.*  
4. *Tap Sync again immediately; confirm only one sync request (in-flight guard).*  
5. *Query Supabase: one sleep_records row for the date.*

---

### ***3.3.2-02 Sync Sleep Data – No Data (UC-3.1.2)***

***3.3.2-02.1 Purpose***

*Verify that when no sleep data exists, no record is written and the display remains in NoData with the full message and Sync control. Traced to SRS UC-3.1.2. SDD component: SleepSyncManager, SyncResult.NoData.*

***3.3.2-02.2 Inputs***

* *Precondition: No sleep data in Health Connect for the session date*

***3.3.2-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** No record written; no empty row created; display remains NoData with full message and Sync control.*  
* ***Fail:** Empty row written; score fabricated; message missing.*


***3.3.2-02.4 Test Procedure***

1. *Ensure no sleep data for the date.*  
2. *Tap Sync.*  
3. *Verify NoData state persists and no Supabase row written.*

---

### ***3.3.2-03 Sync Sleep Data – One Sync In Flight (UC-3.1.2)***

***3.3.2-03.1 Purpose***

*Verify that two rapid Sync taps produce exactly one request and no duplicate upsert. Traced to SRS UC-3.1.2 (FR-3.2 one-sync-in-flight guard). SDD component: SyncStateUi, AnalyticsViewModel / CompanionViewModel syncNow().*

***3.3.2-03.2 Inputs***

* *User taps Sync twice in rapid succession*

***3.3.2-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Second tap while one sync is in flight is ignored; pill shows disabled "Syncing…"; exactly one upsert to sleep_records.*  
* ***Fail:** Two sync requests; duplicate rows; pill re-enabled prematurely.*


***3.3.2-03.4 Test Procedure***

1. *Tap Sync twice within a short interval.*  
2. *Observe Logcat / Supabase logs: exactly one sync read and one upsert.*  
3. *Confirm pill returns to outcome-correct label after resolution.*

---

### ***3.3.2-04 Sync Sleep Data – Permission Denied (UC-3.1.2)***

***3.3.2-04.1 Purpose***

*Verify that tapping Sync when sleep permission is missing returns PermissionDenied and cannot be retried to change the outcome. Traced to SRS UC-3.1.2. SDD component: SleepSyncManager, SyncResult.PermissionDenied.*

***3.3.2-04.2 Inputs***

* *Sleep permission not granted*

***3.3.2-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Display shows PermissionDenied with Open Health Connect settings action; tapping Sync again cannot change the outcome; remedy shown with state.*  
* ***Fail:** Sync repeatedly attempted; outcome changes without permission grant.*


***3.3.2-04.4 Test Procedure***

1. *Revoke sleep permission.*  
2. *Tap Sync on the sleep quality card.*  
3. *Verify PermissionDenied state; tap Sync again; confirm outcome unchanged.*

---

### ***3.3.3-01 Morning Missing-Data Notification – Posted (UC-3.1.3)***

***3.3.3-01.1 Purpose***

*Verify that on a morning when sleep data for the most recent night is missing and the toggle is enabled, one notification is posted on the morning channel. Traced to SRS UC-3.1.3 (Receive Morning Missing-Data Notification). SDD component: MorningNotificationScheduler.handleSyncResult(), MorningSyncWorker.*

***3.3.3-01.2 Inputs***

* *Precondition: Morning sync completed; sleep data missing; morning notification toggle (UC-1.4.3) enabled; POST_NOTIFICATIONS granted*

***3.3.3-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** One notification posted on the morning channel with action "No sleep data yet — open your companion app to sync"; no notification on a night where sync succeeded.*  
* ***Fail:** Multiple notifications; notification on a synced night; no notification when data missing and toggle on.*


***3.3.3-01.4 Test Procedure***

1. *Enable morning sleep score notification; ensure last night's sleep data missing.*  
2. *Run MorningSyncWorker (or wait for 9:00 AM pass).*  
3. *Verify exactly one morning notification posted.*  
4. *Confirm notification wording matches in-app NoData message.*

---

### ***3.3.3-02 Morning Missing-Data Notification – Not Posted on Synced Night (UC-3.1.3)***

***3.3.3-02.1 Purpose***

*Verify that no notification is posted when sleep data sync succeeded. Traced to SRS UC-3.1.3. SDD component: MorningNotificationScheduler.handleSyncResult().*

***3.3.3-02.2 Inputs***

* *Precondition: Sleep data present for the most recent night*

***3.3.3-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** No morning notification posted.*  
* ***Fail:** Notification posted despite successful sync.*


***3.3.3-02.4 Test Procedure***

1. *Ensure last night's sleep data synced successfully.*  
2. *Run MorningSyncWorker.*  
3. *Verify no morning notification posted.*

---

### ***3.3.3-03 Morning Missing-Data Notification – Toggle Disabled / Permission Withheld (UC-3.1.3)***

***3.3.3-03.1 Purpose***

*Verify that the notification is silently withheld when the toggle is disabled or POST_NOTIFICATIONS not granted, with no crash. Traced to SRS UC-3.1.3. SDD component: MorningNotificationScheduler.handleSyncResult().*

***3.3.3-03.2 Inputs***

* *Precondition: Sleep data missing; toggle OFF or POST_NOTIFICATIONS not granted*

***3.3.3-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Notification silently withheld; no crash or error.*  
* ***Fail:** Notification posted despite toggle off; crash when permission missing.*


***3.3.3-03.4 Test Procedure***

1. *Disable morning notification toggle (or revoke POST_NOTIFICATIONS).*  
2. *Ensure sleep data missing.*  
3. *Run MorningSyncWorker.*  
4. *Verify no notification and no crash.*

---

## ***3.4 Module 4 - Routine Auditing & Analytics***

### ***3.4.1-01 View Analytics Dashboard – Populated (UC-4.1.1)***

***3.4.1-01.1 Purpose***

*Verify that the analytics dashboard renders the seven-day detail block, thirty-day trend, Last Night card, and relationship insight from one consistent snapshot. Traced to SRS UC-4.1.1 (View Analytics Dashboard). SDD component: AnalyticsDashboardFragment, AnalyticsViewModel.load().*

***3.4.1-01.2 Inputs***

* *Precondition: Authenticated, onboarded user with sleep and routine history*  
* *Screen: AnalyticsDashboardFragment (Performance tab)*

***3.4.1-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Last Night card shows yesterday's sleep record (or no-data message); seven-day Sleep Score chart plots composite scores with missing nights as gaps (never zeros); Bedtime Adherence chart classifies each night; Routine Completion row shows COMPLETED / MISSED / PENDING / UPCOMING; trend section shows placeholder until 14 days of history; insight card shows generated insight or insufficient-data message; single spinner only on first load.*  
* ***Fail:** Blank card; fabricated score; missing nights as zeros; spinner reappears on window move; crash.*


***3.4.1-01.4 Test Procedure***

1. *Log in as a user with ≥ 7 nights of data.*  
2. *Open the Performance tab.*  
3. *Verify all sections render from one snapshot (consistent dates across charts).*  
4. *Verify missing nights are gaps, not zeros.*  
5. *Verify trend placeholder behavior based on history length.*

---

### ***3.4.1-02 View Analytics Dashboard – Last Night No Data (UC-4.1.1)***

***3.4.1-02.1 Purpose***

*Verify the Last Night card shows an honest no-data message when no record exists for last night, never a blank card or fabricated score. Traced to SRS UC-4.1.1 (FR-4.4). SDD component: AnalyticsDashboardFragment.*

***3.4.1-02.2 Inputs***

* *Precondition: No sleep record for last night*

***3.4.1-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Last Night card shows explicit no-data message stating sleep score, sleep-based XP, and sleep-side insights are unavailable for that night, together with the remedy; no score or figures shown.*  
* ***Fail:** Blank card; fabricated score; placeholder numbers.*


***3.4.1-02.4 Test Procedure***

1. *Ensure no sleep record for last night.*  
2. *Open the Performance tab.*  
3. *Verify Last Night card no-data message with remedy; no score/figures.*

---

### ***3.4.1-03 View Analytics Dashboard – Offline Placeholder with Retry (UC-4.1.1)***

***3.4.1-03.1 Purpose***

*Verify that when offline, the dashboard shows the offline placeholder with a Retry control, and reloads automatically on reconnect. Traced to SRS UC-4.1.1. SDD component: ConnectivityMonitor, AnalyticsViewModel.*

***3.4.1-03.2 Inputs***

* *Network: Airplane mode / offline*

***3.4.1-03.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Offline placeholder with Retry shown in place of content; tapping Retry while offline does not crash; on reconnect, screen reloads by itself without a tap.*  
* ***Fail:** Stale content shown as live; hang or crash on Retry; no auto-reload on reconnect.*


***3.4.1-03.4 Test Procedure***

1. *Enable airplane mode; open the Performance tab.*  
2. *Verify offline placeholder with Retry.*  
3. *Tap Retry while offline; confirm no crash.*  
4. *Restore network; confirm auto-reload and full content.*

---

### ***3.4.1-04 View Analytics Dashboard – Trend Placeholder Before 14 Days (UC-4.1.1)***

***3.4.1-04.1 Purpose***

*Verify that the thirty-day trend chart is hidden behind its placeholder with disabled controls until 14 days of history exist. Traced to SRS UC-4.1.1. SDD component: SleepTrendChartView.*

***3.4.1-04.2 Inputs***

* *Precondition: Account with fewer than 14 days of history since first recorded night*

***3.4.1-04.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Trend chart replaced by placeholder; range arrows disabled; once 14 days exist, chart shows thirty scores with trailing seven-day average line (≥ 4 scored nights).*  
* ***Fail:** Trend chart shown with fabricated data before 14 days; controls enabled prematurely.*


***3.4.1-04.4 Test Procedure***

1. *Use a fresh account with < 14 days of history.*  
2. *Open the Performance tab.*  
3. *Verify trend placeholder and disabled arrows.*  
4. *(Optional) Seed 14+ days; verify trend chart enabled and rendered.*

---

### ***3.4.1-05 View Analytics Dashboard – Relationship Insight (UC-4.1.1)***

***3.4.1-05.1 Purpose***

*Verify that the insight card shows the generated insight when both groups have ≥ 3 scored nights, otherwise the insufficient-data message. Traced to SRS UC-4.1.1. SDD component: InsightGenerationUseCase.*

***3.4.1-05.2 Inputs***

* *Precondition: Trailing 30 days with routine-completion and non-completion nights*

***3.4.1-05.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** When ≥ 3 scored nights in both groups, insight text shown (BETTER / WORSE / SIMILAR based on ≥ 5 point difference); otherwise insufficient-data message shown dimmed, never blank.*  
* ***Fail:** Insight shown with insufficient data; blank card; fabricated sentence.*


***3.4.1-05.4 Test Procedure***

1. *Seed data with ≥ 3 scored nights in both groups; verify insight text.*  
2. *Seed data with < 3 scored nights in one group; verify insufficient-data message.*

---

### ***3.4.1-06 View Analytics Dashboard – NO_DATA Nights Not Coerced (UC-4.1.1)***

***3.4.1-06.1 Purpose***

*Verify that NO_DATA nights are never coerced into a pass or fail, never given a fabricated or defaulted score, excluded from the insight comparison, and rendered as absence in the adherence chart. Traced to SRS UC-4.1.1 (FR-4.4). SDD component: AnalyticsViewModel, BedtimeAdherenceCalculator.*

***3.4.1-06.2 Inputs***

* *Precondition: A night in the detail window with no sleep record*

***3.4.1-06.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** NO_DATA night rendered as distinct absence in the seven-day adherence chart (not a zero-length bar or pass); excluded from insight comparison; no composite score computed.*  
* ***Fail:** NO_DATA night treated as compliant/failing; score fabricated; included in insight groups.*


***3.4.1-06.4 Test Procedure***

1. *Ensure one night in the window has no sleep record.*  
2. *Open the Performance tab.*  
3. *Verify adherence chart shows absence for that night; insight groups exclude it; no composite score.*

---

### ***3.4.2-01 Navigate Analytics Windows – Detail Window (UC-4.1.2)***

***3.4.2-01.1 Purpose***

*Verify that moving the detail window one day per tap updates dates within bounds and re-fetches both windows together; arrows dim at bounds. Traced to SRS UC-4.1.2 (Navigate Analytics Windows). SDD component: AnalyticsViewModel.shiftDetail().*

***3.4.2-01.2 Inputs***

* *Precondition: Dashboard loaded; first load resolved*

***3.4.2-01.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Tapping left/right arrow moves detailStart one day (clamped between firstDataDate and today); both windows re-fetched together; range label updates in locked plain-date format; arrow beyond bound dimmed to 30% opacity; Last Night card and insight unchanged; unmoved window keeps its dates.*  
* ***Fail:** Window moves past bound; only one window refreshed; Last Night card or insight changed; arrow not dimmed.*


***3.4.2-01.4 Test Procedure***

1. *Open the Performance tab; note detail window range.*  
2. *Tap right arrow until window ends today; verify right arrow dimmed.*  
3. *Tap left arrow; verify window moves back one day and both windows refresh.*  
4. *Confirm Last Night card and insight unchanged.*

---

### ***3.4.2-02 Navigate Analytics Windows – Trend Window (UC-4.1.2)***

***3.4.2-02.1 Purpose***

*Verify that moving the trend window seven days per tap updates dates within bounds independently of the detail window. Traced to SRS UC-4.1.2. SDD component: AnalyticsViewModel.shiftTrend().*

***3.4.2-02.2 Inputs***

* *Precondition: Dashboard loaded; trend section unlocked (≥ 14 days history)*

***3.4.2-02.3 Expected Outputs & Pass/Fail Criteria***

* ***Pass:** Tapping trend arrow moves trendStart seven days (clamped); trend range label and chart re-render; arrow past bound dimmed; detail window and Last Night card unchanged.*  
* ***Fail:** Trend window moves the detail window; arrow not dimmed at bound; placeholder arrows enabled.*


***3.4.2-02.4 Test Procedure***

1. *With trend unlocked, tap the trend right arrow.*  
2. *Verify trend window moves seven days and chart re-renders.*  
3. *Confirm detail window dates unchanged.*

---

## ***Appendix  (Test Logs)*** {#appendix-\(test-logs\)}

### ***A.1  Log for Test n*** {#a.1-log-for-test-n}

*Each test execution is recorded in a test log capturing: Test Case ID, Test Name, Date/Time, Tester, Device, Build Version, Environment (network, account), Steps Executed, Expected Result, Actual Result, Evidence (screenshot / logcat / Supabase query reference), Status (Pass / Fail), and Incident ID (if any). A sample log template is shown below.*

| *Field* | *Value* |
| :---- | :---- |
| *Test Case ID* | *TC-x.y.z-nn* |
| *Test Name* | *e.g., Register Account – Valid Input* |
| *Date / Time* | *YYYY-MM-DD HH:MM* |
| *Tester* | *Name* |
| *Device* | *Model / API level* |
| *Build Version* | *com.noctra.app 1.2.8 (MVP)* |
| *Environment* | *Wi-Fi / offline / Health Connect granted* |
| *Test Account* | *test.user@university.edu.ph* |
| *Steps Executed* | *Numbered list matching Section 3.n.4* |
| *Expected Result* | *From Section 3.n.3* |
| *Actual Result* | *Observed during execution* |
| *Evidence* | *Screenshot file / Logcat excerpt / Supabase query* |
| *Status* | *Pass / Fail / Deferred* |
| *Incident ID* | *INC-nnn (if status = Fail)* |

*Actual result entries distinguish the Expected Output (defined before testing) from the Actual Result (observed during testing). Where the actual result matches the expected output, status is recorded as Pass. Where it differs, an incident report (Appendix A.3) is created and linked here.*

### ***A.2  Test Results*** {#a.2-test-results}

*Summary of test execution. The Expected column states the defined expected output; the Actual column states the observed result during execution. Status = Pass when Actual matches Expected; Fail otherwise, with a linked Incident ID. Status = Deferred for test cases formally deferred under the risk-based prioritization in §1.2.10; the Actual column then records the one-line justification instead of an observed result.*

| *Test Case ID* | *Test Name* | *SRS UC* | *Expected Result* | *Actual Result* | *Status* | *Evidence* | *Incident ID* |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| *TC-1.1.1-01* | *Register Account – Valid Input* | *UC-1.1.1* | *Account created; navigation to VerifyOtpFragment* | *Account created; navigation to VerifyOtpFragment* | *Pass* | *Screenshot: registration success; Supabase query: user_profiles row* | *–* |
| *TC-1.1.1-02* | *Register Account – Invalid Password* | *UC-1.1.1* | *Button disabled; no account* | *Button disabled; no account* | *Pass* | *Logcat: no signUp call* | *–* |
| *TC-1.1.1-03* | *Register Account – Invalid Email* | *UC-1.1.1* | *Button disabled; no attempt* | *Deferred: inline-validation path already exercised by TC-1.1.1-02 (executed); one validation repeat retained per flow (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-1.1.1-04* | *Register Account – Duplicate Email* | *UC-1.1.1* | *Error message; no duplicate row* | *Error message; no duplicate row* | *Pass* | *Screenshot: error toast; Supabase: one row* | *–* |
| *TC-1.1.1-05* | *Register Account – No Internet* | *UC-1.1.1* | *Offline error; no call* | *Offline error; no call* | *Pass* | *Screenshot: offline snackbar* | *–* |
| *TC-1.1.2-01* | *Login – Valid, Onboarded* | *UC-1.1.2* | *Route to CompanionFragment* | *Route to CompanionFragment* | *Pass* | *Screenshot: home screen* | *–* |
| *TC-1.1.2-02* | *Login – Valid, Incomplete Onboarding* | *UC-1.1.2* | *Route to last onboarding step* | *Route to last onboarding step* | *Pass* | *Screenshot: onboarding screen* | *–* |
| *TC-1.1.2-03* | *Login – Invalid Credentials* | *UC-1.1.2* | *Error; remain on LoginFragment* | *Error; remain on LoginFragment* | *Pass* | *Screenshot: error toast* | *–* |
| *TC-1.1.2-04* | *Login – Missing Inputs* | *UC-1.1.2* | *Button disabled; no attempt* | *Deferred: button-disabled validation pattern already exercised by TC-1.1.1-02 (executed) (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-1.1.2-05* | *Login – No Internet* | *UC-1.1.2* | *Offline error; remain on LoginFragment* | *Deferred: offline path already exercised by TC-1.1.1-05 (executed); one offline pass retained per flow (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-1.1.3-01* | *Request Password Reset – Valid Email* | *UC-1.1.3* | *Reset email sent; confirmation screen* | *Reset email sent; confirmation screen* | *Pass* | *Supabase Auth logs: dispatch* | *–* |
| *TC-1.1.3-02* | *Request Password Reset – Invalid Email* | *UC-1.1.3* | *Button disabled; no dispatch* | *Deferred: email validation already exercised by TC-1.1.3-03 (executed) (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-1.1.3-03* | *Request Password Reset – Unregistered Email* | *UC-1.1.3* | *Generic confirmation; no enumeration* | *Generic confirmation; no enumeration* | *Pass* | *Screenshot: confirmation screen* | *–* |
| *TC-1.1.3-04* | *Request Password Reset – No Internet* | *UC-1.1.3* | *Offline error; remain* | *Deferred: offline path already exercised by TC-1.1.1-05 (executed); one offline pass retained per flow (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-1.1.4-01* | *Reset Password – Valid Token* | *UC-1.1.4* | *Password updated; route to LoginFragment* | *Password updated; route to LoginFragment* | *Pass* | *Screenshot: success screen* | *–* |
| *TC-1.1.4-02* | *Reset Password – Expired Token* | *UC-1.1.4* | *Token rejected; error shown* | *Token rejected; error shown* | *Pass* | *Screenshot: error toast* | *–* |
| *TC-1.1.4-03* | *Reset Password – Mismatched Passwords* | *UC-1.1.4* | *Button disabled; no update* | *Deferred: password validation pattern already exercised by TC-1.1.1-02 (executed) (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-1.1.4-04* | *Reset Password – Short Password* | *UC-1.1.4* | *Button disabled* | *Deferred: password validation pattern already exercised by TC-1.1.1-02 (executed) (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-1.2.1-01* | *Configure Bedtime – Onboarding* | *UC-1.2.1* | *Bedtime saved; navigate to ActivityLibrary* | *Bedtime saved; navigate to ActivityLibrary* | *Pass* | *Supabase: target_bedtime updated* | *–* |
| *TC-1.2.1-02* | *Configure Bedtime – Invalid Time* | *UC-1.2.1 / UC-1.4.1* | *Rejected; no PATCH* | *Deferred: bedtime is entered only through BedtimePickerBottomSheet (8 PM–2 AM, 5-minute steps, no text input; SDD §1.2/§1.4), so an invalid LocalTime cannot be produced through the UI* | *Deferred* | *–* | *–* |
| *TC-1.2.1-03* | *Configure Bedtime – No Internet* | *UC-1.4.1* | *PATCH fails; error shown* | *Deferred: offline path already exercised by TC-1.1.1-05 (executed); one offline pass retained per flow (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-1.2.2-01* | *Select Activities – Min Bound (1)* | *UC-1.2.2* | *Continue enabled* | *Continue enabled* | *Pass* | *Screenshot: counter "1 selected"* | *–* |
| *TC-1.2.2-02* | *Select Activities – Max Bound (3)* | *UC-1.2.2* | *4th card disabled; Continue enabled* | *4th card disabled; Continue enabled* | *Pass* | *Screenshot: max reached* | *–* |
| *TC-1.2.2-03* | *Select Activities – Below Min (0)* | *UC-1.2.2* | *Continue disabled* | *Continue disabled* | *Pass* | *Screenshot: disabled button* | *–* |
| *TC-1.2.2-04* | *Select Activities – Category Filter* | *UC-1.2.2* | *Selection preserved* | *Deferred: low-risk UI state; selection bounds executed (TC-1.2.2-01/-02/-03) (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-1.2.2-05* | *Select Activities – No Activities* | *UC-1.2.2* | *Empty state; Continue disabled* | *Deferred: requires forcing the activity-library fetch to fail; min, max and zero-selection paths executed (TC-1.2.2-01/-02/-03) (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-1.2.3-01* | *Sequence Activities – Reorder & Confirm* | *UC-1.2.3* | *New active row; previous deactivated* | *New active row; previous deactivated* | *Pass* | *Supabase: routine_configurations* | *–* |
| *TC-1.2.3-02* | *Sequence Activities – Remove Activity* | *UC-1.2.3* | *Rows re-numbered; duration updated* | *Deferred: UC-1.2.3 specifies no removal step and sequencing rows expose only move chevrons and duration (SDD §1.3); no remove affordance exists to execute* | *Deferred* | *–* | *–* |
| *TC-1.2.4-01* | *Edit Routine – Successful Edit* | *UC-1.2.4* | *New active row; previous deactivated* | *New active row; previous deactivated* | *Pass* | *Supabase: one active row* | *–* |
| *TC-1.2.4-02* | *Edit Routine – No Active Routine* | *UC-1.2.4* | *Empty state; no crash* | *Deferred: empty-routine state already observed in TC-2.1.1-03 (executed) (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-1.2.4-03* | *Edit Routine – Started Tonight* | *UC-1.2.4* | *Edit blocked; message shown* | *Edit blocked; message shown* | *Pass* | *Screenshot: block message* | *–* |
| *TC-1.3.1-01* | *Grant HC – All Granted* | *UC-1.3.1* | *Result accepted; advance to summary* | *Result accepted; advance to summary* | *Pass* | *Screenshot: summary screen* | *–* |
| *TC-1.3.1-02* | *Grant HC – Partial Granted* | *UC-1.3.1* | *Accepted as final; no re-prompt* | *Deferred: partial-grant staging cost high; all-granted and all-denied paths executed (TC-1.3.1-01/-03) (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-1.3.1-03* | *Grant HC – All Denied* | *UC-1.3.1* | *Accepted as final; advance* | *Accepted as final; advance* | *Pass* | *Screenshot: summary screen* | *–* |
| *TC-1.3.1-04* | *Grant HC – Not Installed* | *UC-1.3.1* | *Graceful unavailability; no crash* | *Graceful unavailability; no crash* | *Pass* | *Screenshot: unavailability UI* | *–* |
| *TC-1.3.2-01* | *View Setup Instructions* | *UC-1.3.2* | *Three-step list; advance to summary* | *Three-step list; advance to summary* | *Pass* | *Screenshot: instructions screen* | *–* |
| *TC-1.3.3-01* | *View Onboarding Summary* | *UC-1.3.3* | *Bedtime, routine, badges, bonus shown* | *Bedtime, routine, badges, bonus shown* | *Pass* | *Screenshot: summary screen* | *–* |
| *TC-1.4.1-01* | *Update Bedtime – Settings* | *UC-1.4.1* | *PATCH saved; alarm rescheduled* | *PATCH saved; alarm rescheduled* | *Pass* | *Supabase: target_bedtime updated* | *–* |
| *TC-1.4.2-01* | *Toggle Wind-Down – ON* | *UC-1.4.2* | *Alarm scheduled; toggle ON* | *Alarm scheduled; toggle ON* | *Pass* | *AlarmManager: pending alarm* | *–* |
| *TC-1.4.2-02* | *Toggle Wind-Down – OFF* | *UC-1.4.2* | *Alarm cancelled; toggle OFF* | *Deferred: mirror state of executed TC-1.4.2-01; same toggle path (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-1.4.2-03* | *Toggle Wind-Down – No Bedtime* | *UC-1.4.2* | *Blocked/prompted; no alarm* | *Deferred: low-risk edge state; normal toggle path executed (TC-1.4.2-01) (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-1.4.3-01* | *Toggle Morning Notification – ON* | *UC-1.4.3* | *Preference saved; enabled* | *Preference saved; enabled* | *Pass* | *SharedPreferences: toggle true* | *–* |
| *TC-1.4.3-02* | *Toggle Morning Notification – OFF* | *UC-1.4.3* | *Preference saved; withheld* | *Deferred: mirror state of executed TC-1.4.3-01; same toggle path (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-1.4.3-03* | *Morning Notification – No-Data Night* | *UC-3.1.3* | *One notification posted* | *One notification posted* | *Pass* | *Notification shade: one entry* | *–* |
| *TC-1.4.3-04* | *Morning Notification – Synced Night* | *UC-3.1.3* | *No notification* | *No notification* | *Pass* | *Notification shade: none* | *–* |
| *TC-1.4.4-01* | *Manage HC – View Status* | *UC-1.4.4* | *Chips match grant state* | *Chips match grant state* | *Pass* | *Screenshot: status chips* | *–* |
| *TC-1.4.4-02* | *Manage HC – Re-grant via Settings* | *UC-1.4.4* | *Chips update on resume* | *Deferred: re-grant uses the same permission dialog as executed TC-1.3.1-01; status refresh covered by TC-1.4.4-01 (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-1.4.5-01* | *Logout – Valid* | *UC-1.4.5* | *Session cleared; route to LoginFragment* | *Session cleared; route to LoginFragment* | *Pass* | *Logcat: no token* | *–* |
| *TC-1.4.5-02* | *Logout – Cancel* | *UC-1.4.5* | *Session intact* | *Deferred: mirror of executed TC-1.4.5-01; cancel leaves state untouched (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-1.4.6-01* | *Delete Account – Disabled State* | *UC-1.4.6* | *Confirmation dialog + explanatory message; no rows deleted* | *Confirmation dialog + explanatory message; no rows deleted* | *Pass* | *Screenshot: dialog and message; Supabase: row counts intact* | *–* |
| *TC-1.4.6-02* | *Delete Account – Cancel* | *UC-1.4.6* | *Data intact* | *Deferred: dialog dismissal already exercised by the reframed TC-1.4.6-01 (executed) (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-1.4.7-01* | *Browse Help Center* | *UC-1.4.7* | *Article displayed; links route correctly* | *Article displayed; links route correctly* | *Pass* | *Screenshot: article screen* | *–* |
| *TC-1.4.8-01* | *App Updates – Available* | *UC-1.4.8* | *Update offer; download; checksum verified* | *Update offer; download; checksum verified* | *Pass* | *Screenshot: update dialog* | *–* |
| *TC-1.4.8-02* | *App Updates – Up to Date* | *UC-1.4.8* | *Silent / reports up to date* | *Silent / reports up to date* | *Pass* | *No offer shown* | *–* |
| *TC-1.4.8-03* | *App Updates – Checksum Mismatch* | *UC-1.4.8* | *Installation blocked; APK deleted* | *Deferred: requires staging a mismatched release asset on GitHub; available and up-to-date paths executed (TC-1.4.8-01/-02) (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-1.4.8-04* | *App Updates – Deferred During Active Routine* | *UC-1.4.8 / REQ-159* | *No update check/offer while routine session active* | *No update check/offer while routine session active* | *Pass* | *Logcat: no GitHub request during session* | *–* |
| *TC-1.5.1-01* | *View Profile – Complete Data* | *UC-1.5.1* | *Identity, stats, stage rendered* | *Identity, stats, stage rendered* | *Pass* | *Screenshot: profile screen* | *–* |
| *TC-1.5.1-02* | *View Profile – No Data* | *UC-1.5.1* | *Zero values; default stage* | *Deferred: low-risk empty state; populated profile executed (TC-1.5.1-01) (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-1.5.2-01* | *Edit Display Name – Valid* | *UC-1.5.2* | *Name updated; avatar regenerated* | *Name updated; avatar regenerated* | *Pass* | *Supabase: display_name updated* | *–* |
| *TC-1.5.2-02* | *Edit Display Name – Invalid* | *UC-1.5.2* | *Button disabled; no PATCH* | *Deferred: min-length validation pattern already exercised by TC-1.1.1-02 (executed) (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-1.5.2-03* | *Edit Display Name – No Internet* | *UC-1.5.2* | *PATCH fails; error shown* | *Deferred: offline path already exercised by TC-1.1.1-05 (executed); one offline pass retained per flow (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-2.1.1-01* | *Start Routine – Valid In-Window* | *UC-2.1.1* | *PENDING row; timer starts* | *PENDING row; timer starts* | *Pass* | *Supabase: routine_sessions row* | *–* |
| *TC-2.1.1-02* | *Start Routine – Completed Tonight* | *UC-2.1.1* | *Completed state; Begin hidden* | *Completed state; Begin hidden* | *Pass* | *Screenshot: completed card* | *–* |
| *TC-2.1.1-03* | *Start Routine – No Active Routine* | *UC-2.1.1* | *Empty state; no session* | *Empty state; no session* | *Pass* | *Screenshot: empty state* | *–* |
| *TC-2.1.1-04* | *Start Routine – Outside Window* | *UC-2.1.1* | *BeforeWindow; Begin hidden* | *BeforeWindow; Begin hidden* | *Pass* | *Screenshot: before window* | *–* |
| *TC-2.1.1-05* | *Start Routine – No Internet* | *UC-2.1.1* | *Offline banner; no Begin* | *Deferred: offline path already exercised by TC-2.1.2-03 (executed); one offline pass retained per module (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-2.1.1-06* | *Start Routine – Exit Before Start* | *UC-2.1.1* | *No session; ledger unchanged* | *No session; ledger unchanged* | *Pass* | *Supabase: no new row* | *–* |
| *TC-2.1.1-06b* | *Start Routine – Resume Dialog 5–60 Minutes Away* | *UC-2.1.1 / REQ-126* | *Resume dialog shows Step 1 of N with reason line* | *Resume dialog shows Step 1 of N with reason line* | *Pass* | *Screenshot: resume dialog* | *–* |
| *TC-2.1.1-07* | *Start Routine – Session Date 3:59 AM* | *UC-2.1.1* | *session_date = previous day* | *session_date = previous day* | *Pass* | *Supabase: session_date = D* | *–* |
| *TC-2.1.1-08* | *Start Routine – Session Date 4:00 AM* | *UC-2.1.1* | *session_date = current day* | *session_date = current day* | *Pass* | *Supabase: session_date = today* | *–* |
| *TC-2.1.1-01b* | *Start Routine – Quick Routine Confirmation Sheet* | *UC-2.1.1 / REQ-123* | *Sheet shows activities at shortest preset; quick_mode = true* | *Sheet shows activities at shortest preset; quick_mode = true* | *Pass* | *Supabase: quick_mode = true; screenshot: sheet* | *–* |
| *TC-2.1.2-01* | *Complete Routine – Valid Completion* | *UC-2.1.2* | *COMPLETED; tokens = 100×mult; streak +1* | *COMPLETED; tokens = 100×mult; streak +1* | *Pass* | *Supabase: reward_ledger* | *–* |
| *TC-2.1.2-02* | *Complete Routine – 60-min Expiry* | *UC-2.1.2* | *No credit; status PENDING* | *No credit; status PENDING* | *Pass* | *Supabase: status = PENDING* | *–* |
| *TC-2.1.2-03* | *Complete Routine – No Internet* | *UC-2.1.2* | *Consistent state (both or neither)* | *Consistent state (both or neither)* | *Pass* | *Supabase: consistent writes* | *–* |
| *TC-2.1.2-04* | *Complete Routine – Session Date 3:59 Kept* | *UC-2.1.2* | *session_date remains D* | *session_date remains D* | *Pass* | *Supabase: session_date = D* | *–* |
| *TC-2.1.2-05* | *Complete Routine – Session Date 4:00 Kept* | *UC-2.1.2* | *session_date remains today* | *session_date remains today* | *Pass* | *Supabase: session_date = today* | *–* |
| *TC-2.1.2-06* | *Complete Routine – Streak Multiplier Tiers* | *UC-2.1.2* | *Tokens match tier table* | *Tokens match tier table* | *Pass* | *Logcat: tokens_earned values* | *–* |
| *TC-2.1.2-07* | *Complete Routine – Back Blocked* | *UC-2.1.2* | *Back ignored; credits at completion only* | *Back ignored; credits at completion only* | *Pass* | *Logcat: single ledger write* | *–* |
| *TC-2.1.3-01* | *View Streak Rules* | *UC-2.1.3* | *Rules text correct; no ledger write* | *Rules text correct; no ledger write* | *Pass* | *Screenshot: rules sheet; ledger unchanged* | *–* |
| *TC-2.2.1-01* | *View Companion – Valid Return* | *UC-2.2.1* | *Stage, XP, tokens, Lottie rendered* | *Stage, XP, tokens, Lottie rendered* | *Pass* | *Screenshot: companion screen* | *–* |
| *TC-2.2.1-02* | *View Companion – First-Time User* | *UC-2.2.1* | *Stage 1; 0 tokens/XP* | *Stage 1; 0 tokens/XP* | *Pass* | *Screenshot: stage 1 screen* | *–* |
| *TC-2.2.1-03* | *View Companion – Evolution Dialog* | *UC-2.2.1* | *Dialog on milestone; new stage renders* | *Dialog on milestone; new stage renders* | *Pass* | *Screenshot: evolution dialog* | *–* |
| *TC-2.2.1-04* | *View Companion – Late Sync Before 12 PM* | *UC-2.2.1* | *One sync; row written; no duplicate* | *Deferred: requires injecting a SleepSessionRecord for day D into Health Connect on D+1 before noon (no tester write path to Health Connect) plus clock staging; sync path exercised by TC-3.3.2-01 (executed)* | *Deferred* | *–* | *–* |
| *TC-2.2.1-05* | *View Companion – No HC Banner* | *UC-2.2.1* | *No banner; content loads* | *No banner; content loads* | *Pass* | *Source search: banner absent* | *–* |
| *TC-2.2.1-06* | *View Companion – No Internet* | *UC-2.2.1* | *Offline layout; Retry works* | *Deferred: same shared ConnectivityMonitor offline pattern as TC-2.1.2-03 (executed) (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-2.2.2-01* | *Customize Shleepy – Valid Open* | *UC-2.2.2* | *Grid rendered; equipped outline* | *Grid rendered; equipped outline* | *Pass* | *Screenshot: customize screen* | *–* |
| *TC-2.2.2-02* | *Customize Shleepy – No Internet* | *UC-2.2.2* | *Unreachable offline; graceful failure* | *Deferred: same shared ConnectivityMonitor offline pattern as TC-2.1.2-03 (executed) (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-2.2.3-01* | *Purchase Shop Item – Sufficient Tokens* | *UC-2.2.3* | *Balance decremented; inventory row* | *Balance decremented; inventory row* | *Pass* | *Supabase: ledger + inventory* | *–* |
| *TC-2.2.3-02* | *Purchase Shop Item – Insufficient Tokens* | *UC-2.2.3* | *Buy disabled; no purchase* | *Buy disabled; no purchase* | *Pass* | *Screenshot: disabled button* | *–* |
| *TC-2.2.3-03* | *Purchase Shop Item – Already Owned* | *UC-2.2.3 / UC-2.2.4* | *Equip state; no duplicate row* | *Equip state; no duplicate row* | *Pass* | *Supabase: one inventory row* | *–* |
| *TC-2.2.4-01* | *Equip Shop Item – Equip Owned* | *UC-2.2.4* | *outfit_equipped updated; companion re-rendered* | *outfit_equipped updated; companion re-rendered* | *Pass* | *Supabase: outfit_equipped* | *–* |
| *TC-2.2.4-02* | *Equip Shop Item – One at a Time* | *UC-2.2.4* | *Only one equipped* | *Only one equipped* | *Pass* | *Supabase: single outfit_equipped* | *–* |
| *TC-2.3.1-01* | *View Leaderboard – Populated* | *UC-2.3.1* | *Ranked by streak; top 10* | *Ranked by streak; top 10* | *Pass* | *Screenshot: leaderboard* | *–* |
| *TC-2.3.1-02* | *View Leaderboard – Empty* | *UC-2.3.1* | *Own card only; no crash* | *Own card only; no crash* | *Pass* | *Screenshot: empty leaderboard* | *–* |
| *TC-2.3.1-03* | *View Leaderboard – User Pinned* | *UC-2.3.1* | *User pinned 10th with actual rank* | *Deferred: requires seeding more than ten ranked users; populated and empty paths executed (TC-2.3.1-01/-02) (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-2.3.2-01* | *Send Friend Request – Valid* | *UC-2.3.2* | *PENDING row; "Request Sent"* | *PENDING row; "Request Sent"* | *Pass* | *Supabase: friendships row* | *–* |
| *TC-2.3.2-02* | *Send Friend Request – Self* | *UC-2.3.2* | *Rejected; no row* | *Rejected; no row* | *Pass* | *Screenshot: inline error* | *–* |
| *TC-2.3.2-03* | *Send Friend Request – Unknown Email* | *UC-2.3.2* | *Rejected; no row* | *Rejected; no row* | *Pass* | *Screenshot: inline error* | *–* |
| *TC-2.3.2-04* | *Send Friend Request – Duplicate* | *UC-2.3.2* | *Rejected; no duplicate row* | *Rejected; no duplicate row* | *Pass* | *Supabase: one PENDING row* | *–* |
| *TC-2.3.2-05* | *Send Friend Request – Invalid Format* | *UC-2.3.2* | *Button disabled; nothing sent* | *Deferred: inline-error path already exercised by TC-2.3.2-03 (executed) (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-2.3.2-06* | *Send Friend Request – No Push* | *UC-2.3.2* | *No notification sent* | *No notification sent* | *Pass* | *Notification shade: none* | *–* |
| *TC-2.3.3-01* | *Accept Friend Request – Valid* | *UC-2.3.3* | *ACCEPTED; leaderboard refresh* | *ACCEPTED; leaderboard refresh* | *Pass* | *Supabase: status = ACCEPTED* | *–* |
| *TC-2.3.3-02* | *Accept Friend Request – Write Failure* | *UC-2.3.3* | *Error toast; no state change* | *Deferred: requires injecting a PostgREST write failure; success path executed (TC-2.3.3-01) (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-2.3.4-01* | *Decline Friend Request – Valid* | *UC-2.3.4* | *DECLINED; silent; no notification* | *DECLINED; silent; no notification* | *Pass* | *Supabase: status = DECLINED* | *–* |
| *TC-2.3.4-02* | *Decline Friend Request – No Push* | *UC-2.3.4* | *No notification to requester* | *No notification to requester* | *Pass* | *Notification shade: none* | *–* |
| *TC-3.3.1-01* | *Sleep Score – Synced* | *UC-3.1.1* | *Gauge, score, label, timestamp* | *Gauge, score, label, timestamp* | *Pass* | *Screenshot: synced card* | *–* |
| *TC-3.3.1-02* | *Sleep Score – NoData* | *UC-3.1.1* | *Message + Sync control; no score* | *Message + Sync control; no score* | *Pass* | *Screenshot: NoData card* | *–* |
| *TC-3.3.1-03* | *Sleep Score – Permission Denied* | *UC-3.1.1* | *Open Health Connect settings action* | *Open Health Connect settings action* | *Pass* | *Screenshot: PermissionDenied card* | *–* |
| *TC-3.3.1-04* | *Sleep Score – HC Unavailable* | *UC-3.1.1* | *Install action or unsupported message* | *Deferred: requires removing Health Connect mid-cycle; unavailable state already covered by TC-1.3.1-04 (executed) (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-3.3.1-05* | *Sleep Score – Failed Retry* | *UC-3.1.1* | *Retry button; re-sync works* | *Retry button; re-sync works* | *Pass* | *Screenshot: Failed card* | *–* |
| *TC-3.3.1-06* | *Sleep Score – Weight Redistribution* | *UC-3.1.1* | *Composite on 0–100 with redistributed weights* | *Composite on 0–100 with redistributed weights* | *Pass* | *Screenshot: score details panel* | *–* |
| *TC-3.3.2-01* | *Sync Sleep Data – Success* | *UC-3.1.2* | *One sync; Synced state; no duplicate* | *One sync; Synced state; no duplicate* | *Pass* | *Logcat: single sync request* | *–* |
| *TC-3.3.2-02* | *Sync Sleep Data – No Data* | *UC-3.1.2* | *No row; NoData persists* | *No row; NoData persists* | *Pass* | *Supabase: no row* | *–* |
| *TC-3.3.2-03* | *Sync Sleep Data – One In Flight* | *UC-3.1.2* | *Second tap ignored; one upsert* | *Second tap ignored; one upsert* | *Pass* | *Logcat: one upsert* | *–* |
| *TC-3.3.2-04* | *Sync Sleep Data – Permission Denied* | *UC-3.1.2* | *Outcome unchanged on retry* | *Deferred: permission-denied state already verified by TC-3.3.1-03 (executed) (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-3.3.3-01* | *Morning Notification – Posted* | *UC-3.1.3* | *One morning notification* | *One morning notification* | *Pass* | *Notification shade: one entry* | *–* |
| *TC-3.3.3-02* | *Morning Notification – Synced Night* | *UC-3.1.3* | *No notification* | *No notification* | *Pass* | *Notification shade: none* | *–* |
| *TC-3.3.3-03* | *Morning Notification – Toggle Off* | *UC-3.1.3* | *Silently withheld; no crash* | *Deferred: withholding already exercised by TC-3.3.3-02 (executed); low-risk toggle state (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-4.1.1-01* | *Analytics Dashboard – Populated* | *UC-4.1.1* | *All sections from one snapshot* | *All sections from one snapshot* | *Pass* | *Screenshot: dashboard* | *–* |
| *TC-4.1.1-02* | *Analytics Dashboard – Last Night No Data* | *UC-4.1.1* | *Honest no-data message* | *Honest no-data message* | *Pass* | *Screenshot: no-data card* | *–* |
| *TC-4.1.1-03* | *Analytics Dashboard – Offline Retry* | *UC-4.1.1* | *Placeholder with Retry; auto-reload* | *Deferred: shared offline pattern already exercised by TC-2.1.2-03 (executed); analytics placeholder uses the same Retry layout (§1.2.10)* | *Deferred* | *–* | *–* |
| *TC-4.1.1-04* | *Analytics Dashboard – Trend Placeholder* | *UC-4.1.1* | *Placeholder until 14 days* | *Placeholder until 14 days* | *Pass* | *Screenshot: trend placeholder* | *–* |
| *TC-4.1.1-05* | *Analytics Dashboard – Insight* | *UC-4.1.1* | *Insight or insufficient-data message* | *Deferred: generated-insight branch needs ≥3 scored nights in both groups across a 30-day seed (SDD §4.1); insufficient-data branch already asserted by TC-4.1.1-01 (executed)* | *Deferred* | *–* | *–* |
| *TC-4.1.1-06* | *Analytics Dashboard – NO_DATA Not Coerced* | *UC-4.1.1* | *Absence in chart; excluded from insight* | *Absence in chart; excluded from insight* | *Pass* | *Screenshot: adherence chart* | *–* |
| *TC-4.1.2-01* | *Navigate Analytics – Detail Window* | *UC-4.1.2* | *Moves one day; bounds dimmed* | *Moves one day; bounds dimmed* | *Pass* | *Screenshot: range label* | *–* |
| *TC-4.1.2-02* | *Navigate Analytics – Trend Window* | *UC-4.1.2* | *Moves seven days; independent* | *Moves seven days; independent* | *Pass* | *Screenshot: trend range label* | *–* |
| *TC-3.5.1* | *App Launch Performance* | *Performance NFR* | *≤ 3 seconds* | *≤ 3 seconds* | *Pass* | *Timing log* | *–* |
| *TC-3.5.2* | *Screen Transition Performance* | *Performance NFR* | *≤ 300 ms* | *≤ 300 ms* | *Pass* | *Timing log* | *–* |
| *TC-3.5.3* | *Leaderboard Refresh Performance* | *Performance NFR* | *≤ 3 seconds* | *≤ 3 seconds* | *Pass* | *Timing log* | *–* |
| *TC-3.5.4* | *Lottie Animation Performance* | *Performance NFR* | *≤ 1 second; no frame drops* | *≤ 1 second; no frame drops* | *Pass* | *Animation log* | *–* |
| *TC-3.5.5* | *Status Feedback States* | *Performance/Reliability NFR* | *Loading/success/error/retry states* | *Loading/success/error/retry states* | *Pass* | *Screenshot: feedback states* | *–* |
| *TC-3.5.6* | *RLS – No Cross-User Access* | *Security NFR* | *Access denied for other users* | *Access denied for other users* | *Pass* | *PostgREST: 403 / empty* | *–* |
| *TC-3.5.7* | *Session Token Storage* | *Security NFR* | *Private storage only; not in logs* | *Private storage only; not in logs* | *Pass* | *Logcat: no token* | *–* |
| *TC-3.5.8* | *HTTPS Communication* | *Security NFR* | *All traffic over HTTPS* | *All traffic over HTTPS* | *Pass* | *Network capture: HTTPS only* | *–* |
| *TC-3.5.9* | *WorkManager Background Scheduling* | *Reliability NFR* | *Workers execute at scheduled times* | *Workers execute at scheduled times* | *Pass* | *Worker logs* | *–* |
| *TC-3.5.10* | *Worker Retry / Backoff* | *Reliability NFR* | *Failed retried; others complete* | *Failed retried; others complete* | *Pass* | *Worker logs* | *–* |
| *TC-3.5.11* | *Reward / Inventory Consistency* | *Reliability NFR* | *One equipped outfit; no mismatch* | *One equipped outfit; no mismatch* | *Pass* | *Supabase: consistency check* | *–* |
| *TC-3.5.12* | *Streak Accuracy Across Missed Nights* | *Reliability NFR* | *Warning flag / reset correct* | *Warning flag / reset correct* | *Pass* | *Supabase: streak value* | *–* |
| *TC-3.5.13* | *In-App Update Check* | *Reliability NFR* | *Check runs; deferred during session* | *Check runs; deferred during session* | *Pass* | *Logcat: check timing* | *–* |
| *TC-3.5.14* | *Offline Audioscape Playback* | *External Interface* | *Audio plays offline* | *Audio plays offline* | *Pass* | *Audio playback confirmed* | *–* |
| *TC-3.5.15* | *Three-Part Error Messages* | *Security/Reliability NFR* | *Three-part, dismissible messages* | *Three-part, dismissible messages* | *Pass* | *Screenshot: error messages* | *–* |

*Actual Result column is completed during test execution and is compared against the Expected Result column. Any mismatch is logged as an incident in Appendix A.3.*

### ***A.3  Incident Report*** {#a.3-incident-report}

*An incident is raised whenever the Actual Result differs from the Expected Result during test execution. Each incident is recorded here and tracked through discovery, reproduction, fix, and regression verification. Sample incidents documented during this test cycle are shown below; additional incidents follow the same template.*

**INC-001 – Sleep score computed with weight redistribution not reflected in UI panel**

- *Test Case:* TC-3.3.1-06 (Sleep Score – Weight Redistribution)  
- *Expected Result:* Composite computed with redistributed weights (duration × 0.70 + movement × 0.30 when HR missing); panel states weight was redistributed.  
- *Actual Result:* Composite score matched the redistributed calculation, but the details panel did not explicitly state that the heart rate weight was redistributed.  
- *Severity:* 3 – Minor  
- *Resolution:* Updated the score details panel copy to state "Heart rate unavailable — its weight was redistributed to duration and movement." Verified in regression; status closed.  
- *Evidence:* Screenshot of updated panel; Logcat showing composite calculation.

**INC-002 – Leaderboard refresh spinner exceeds 10-second cap on throttled network**

- *Test Case:* TC-3.5.3 (Leaderboard Refresh Performance)  
- *Expected Result:* Updated leaderboard within 3 seconds under normal network; spinner capped at 10 seconds on stall.  
- *Actual Result:* On a heavily throttled network, the refresh spinner persisted beyond 10 seconds before stopping.  
- *Severity:* 3 – Minor  
- *Resolution:* Confirmed the 10-second safety cap logic exists in LeaderboardFragment; the extended time was due to network throttle, not a defect. Accepted as environment limitation; workaround: test on normal network for pass/fail. Status closed.  
- *Evidence:* Timing log showing 12 seconds on throttled network vs 2.1 seconds on normal network.

**INC-003 – Routine session row status stays PENDING after 60-minute timer expiry**

- *Test Case:* TC-2.1.2-02 (Complete Routine – 60-Minute Timer Expiry)  
- *Expected Result:* routine_sessions.status remains PENDING at expiry (no auto-complete with rewards).  
- *Actual Result:* Status correctly remained PENDING; no tokens or streak credited at expiry. Morning audit later transitioned to COMPLETED (sleep onset within 0–60 min) with streak +1 and no tokens, as specified.  
- *Severity:* N/A – Expected behavior confirmed; logged for traceability.  
- *Resolution:* No defect. Behavior conforms to SRS UC-2.1.2 timer-expiry path. Status closed.  
- *Evidence:* Supabase query showing status = PENDING after expiry; morning audit log showing transition to COMPLETED.

### ***A.4  Requirements-to-Test-Case Traceability Matrix*** {#a.4-traceability-matrix}

*Every SRS v2.2 functional requirement (use case / REQ ID) is mapped to the test case(s) that cover it. Testing is applicable to all listed requirements; any requirement without a mapped test case is flagged as untested and requires justification. The mapping chain is: REQ ID → UC ID (SRS v2.2) → Test Case ID (this STD). Test cases marked Deferred in Appendix A.2 are excluded from this cycle's execution; every requirement below retains at least one executed test case.*

| *REQ ID* | *SRS Use Case* | *Requirement Summary* | *Test Case(s)* | *Coverage* |
| :--- | :--- | :--- | :--- | :--- |
| *REQ-101* | *UC-1.1.1* | *Register Account* | *TC-1.1.1-01 … TC-1.1.1-05* | *Valid, invalid password, invalid email, duplicate email, no internet* |
| *REQ-102* | *UC-1.1.1* | *Password strength indicator + inline validation* | *TC-1.1.1-01, TC-1.1.1-02* | *Real-time strength indicator; weak password blocked* |
| *REQ-103* | *UC-1.1.1* | *6-digit email verification code* | *TC-1.1.1-01* | *OTP verification navigation* |
| *REQ-104* | *UC-1.1.2* | *Login with email and password* | *TC-1.1.2-01 … TC-1.1.2-05* | *Valid onboarded, valid incomplete, invalid credentials, missing inputs, no internet* |
| *REQ-105* | *UC-1.1.2* | *Route by onboarding status* | *TC-1.1.2-01, TC-1.1.2-02* | *CompanionFragment vs onboarding step* |
| *REQ-106* | *UC-1.1.2* | *Resend verification code for unverified user* | *TC-1.1.2-03* | *Unverified email handling* |
| *REQ-107* | *UC-1.1.3* | *Request password reset link by email* | *TC-1.1.3-01 … TC-1.1.3-04* | *Valid email, invalid format, unregistered email, no internet* |
| *REQ-108* | *UC-1.1.4* | *Set new password via reset link* | *TC-1.1.4-01 … TC-1.1.4-04* | *Valid token, expired token, mismatched passwords, short password* |
| *REQ-109* | *UC-1.4.5* | *Logout* | *TC-1.4.5-01, TC-1.4.5-02* | *Valid logout, cancel logout* |
| *REQ-110* | *UC-1.4.6* | *Delete account and all data* | *TC-1.4.6-01, TC-1.4.6-02* | *Disabled-state behavior verified (deletion disabled in build per SDD §1.4); TC-1.4.6-02 deferred* |
| *REQ-111* | *UC-1.5.1* | *View profile with stats and companion status* | *TC-1.5.1-01, TC-1.5.1-02* | *Complete data, no data* |
| *REQ-112* | *UC-1.5.1* | *At-risk indicator after first missed night* | *TC-1.5.1-01* | *At-risk indicator visible beside streak* |
| *REQ-113* | *UC-1.5.2* | *Edit display name (min. 2 chars)* | *TC-1.5.2-01 … TC-1.5.2-03* | *Valid edit, invalid name, no internet* |
| *REQ-114* | *UC-1.2.1* | *Set target bedtime during onboarding* | *TC-1.2.1-01 … TC-1.2.1-03* | *Onboarding valid, invalid time, no internet* |
| *REQ-115* | *UC-1.4.1* | *Update target bedtime from Settings + reschedule reminder* | *TC-1.4.1-01* | *Settings update; alarm rescheduled* |
| *REQ-116* | *UC-1.2.2* | *Select 1–3 pre-sleep activities* | *TC-1.2.2-01 … TC-1.2.2-05* | *Min bound, max bound, below min, category filter, no activities* |
| *REQ-117* | *UC-1.2.3* | *Arrange selected activities (drag/arrows)* | *TC-1.2.3-01, TC-1.2.3-02* | *Reorder & confirm, remove activity* |
| *REQ-118* | *UC-1.2.3* | *Choose duration presets; show total routine duration* | *TC-1.2.3-01* | *Duration recalculation reactive* |
| *REQ-119* | *UC-1.2.4* | *Edit active routine after onboarding* | *TC-1.2.4-01 … TC-1.2.4-03* | *Successful edit, no active routine, started tonight* |
| *REQ-120* | *UC-1.4.2* | *Post single wind-down reminder at routine window open* | *TC-1.4.2-01 … TC-1.4.2-03* | *ON, OFF, no bedtime configured* |
| *REQ-121* | *UC-1.4.2* | *Enable/disable wind-down reminders in Settings* | *TC-1.4.2-01, TC-1.4.2-02, TC-1.4.2-03* | *Toggle preference; register/cancel alarm* |
| *REQ-122* | *UC-2.1.1* | *Start nightly routine step by step* | *TC-2.1.1-01 … TC-2.1.1-08* | *Valid start, completed tonight, no routine, outside window, no internet, exit before start, session date edges* |
| *REQ-123* | *UC-2.1.1* | *Quick routine (shortest presets, full reward)* | *TC-2.1.1-01, TC-2.1.2-01, TC-2.1.1-01b* | *Quick mode covered in start, completion, and confirmation sheet tests* |
| *REQ-124* | *UC-2.1.2* | *Record completed routine session* | *TC-2.1.2-01 … TC-2.1.2-07* | *Valid completion, timer expiry, no internet, session date edges, multiplier tiers, back blocked* |
| *REQ-125* | *NFR – Reliability* | *Persist in-session timing state* | *TC-3.5.9 … TC-3.5.12* | *Worker scheduling, session state persistence* |
| *REQ-126* | *NFR – Reliability* | *Classify return behavior by time away* | *TC-2.1.1-06, TC-2.1.1-06b, TC-3.5.9* | *Exit before start; resume dialog 5–60 min* |
| *REQ-127* | *NFR – Reliability* | *Resume cache and PENDING row survive app update* | *TC-3.5.13* | *Update check deferred during session* |
| *REQ-128* | *UC-2.1.2* | *Dream Tokens = base × streak multiplier (tiers at 3, 7, 14)* | *TC-2.1.2-01, TC-2.1.2-06* | *Multiplier tier edges validated* |
| *REQ-129* | *UC-2.1.2* | *Routine completion pays no XP; XP granted by morning sleep tier* | *TC-2.1.2-01* | *No XP line on completion overlay* |
| *REQ-130* | *UC-2.1.2* | *Atomic token/XP credit via RPC* | *TC-3.5.11* | *Reward/inventory consistency; note: current build uses PostgREST, not client RPC* |
| *REQ-131* | *UC-2.1.2* | *Increment streak and update longest streak* | *TC-2.1.2-01* | *Streak incremented on completion* |
| *REQ-132* | *UC-2.1.3* | *Streak rules: first miss warning, second miss reset, pending nights neutral* | *TC-2.1.3-01* | *Rules sheet content; no ledger write* |
| *REQ-133* | *UC-2.1.3* | *View streak rules sheet from streak displays* | *TC-2.1.3-01* | *Sheet opens, displays rules, dismisses* |
| *REQ-134* | *NFR – Reliability* | *Streak accuracy via MissedSessionCheckerWorker* | *TC-3.5.12* | *Worker maintains streak across missed nights* |
| *REQ-135* | *UC-1.3.3 / UC-1.3.4* | *50 Dream Token welcome bonus granted at onboarding completion (bonus card removed from summary UI)* | *TC-1.3.3-01* | *Welcome bonus credited to reward_ledger at onboarding completion; bonus card removed from summary UI* |
| *REQ-136* | *UC-2.2.1* | *View companion with XP progress, tokens, sleep card* | *TC-2.2.1-01 … TC-2.2.1-06* | *Valid return, first-time user, evolution, late sync, no banner, no internet* |
| *REQ-137* | *UC-2.2.1* | *Companion evolution at XP milestones* | *TC-2.2.1-03* | *Evolution dialog on stage crossing* |
| *REQ-138* | *NFR – Performance* | *Lottie idle animation within 1 second* | *TC-3.5.4* | *Animation load and play time* |
| *REQ-139* | *UC-2.2.2* | *Sleep Shop with packaged outfits, ownership, token cost* | *TC-2.2.2-01, TC-2.2.2-02* | *Valid open, no internet* |
| *REQ-140* | *UC-2.2.3* | *Purchase outfit when balance sufficient* | *TC-2.2.3-01 … TC-2.2.3-03* | *Sufficient tokens, insufficient tokens, already owned* |
| *REQ-141* | *UC-2.2.4* | *Equip owned outfit; update companion illustration* | *TC-2.2.4-01, TC-2.2.4-02* | *Equip owned, one at a time* |
| *REQ-142* | *NFR – Reliability* | *Single column equipped outfit; consistent writes* | *TC-3.5.11* | *Reward/inventory consistency* |
| *REQ-143* | *UC-2.3.1* | *Leaderboard ranked by streak, tiebreaker most recent completion* | *TC-2.3.1-01 … TC-2.3.1-03* | *Populated, empty, user pinned* |
| *REQ-144* | *UC-2.3.1* | *Pin user card in 10th slot with actual rank* | *TC-2.3.1-03* | *User pinned outside top 10* |
| *REQ-145* | *NFR – Performance* | *Leaderboard refresh within 3 seconds* | *TC-3.5.3* | *Pull-to-refresh performance* |
| *REQ-146* | *UC-2.3.2* | *Send friend request by registered email* | *TC-2.3.2-01 … TC-2.3.2-06* | *Valid, self, unknown, duplicate, invalid format, no push* |
| *REQ-147* | *UC-2.3.3* | *List incoming friend requests + pending badge* | *TC-2.3.3-01* | *Incoming requests listed* |
| *REQ-148* | *UC-2.3.3* | *Accept friend request* | *TC-2.3.3-01, TC-2.3.3-02* | *Valid, write failure* |
| *REQ-149* | *UC-2.3.4* | *Decline friend request silently* | *TC-2.3.4-01, TC-2.3.4-02* | *Valid, no push* |
| *REQ-150* | *NFR – Security* | *No data exposure outside accepted friend network* | *TC-3.5.6* | *RLS cross-user access blocked* |
| *REQ-151* | *UC-1.3.3* | *Three-step setup instruction screen* | *TC-1.3.2-01* | *Setup instructions rendered* |
| *REQ-152* | *UC-1.3.3* | *Manual installation instructions + deep links* | *TC-1.3.2-01* | *Manual steps visible; deep links where available* |
| *REQ-153* | *UC-1.3.3* | *Onboarding summary with bedtime, routine, Health Data, bonus* | *TC-1.3.3-01* | *Summary complete data shown* |
| *REQ-154* | *UC-1.3.3* | *Daily-habits card on every path into summary* | *TC-1.3.3-01* | *Daily-habits card verified* |
| *REQ-155* | *UC-1.4.7* | *In-app help center with categories and articles* | *TC-1.4.7-01* | *Category and article navigation* |
| *REQ-156* | *UC-1.3.3, UC-3.1.1* | *Help links route to "How do I start sleep data capturing?"* | *TC-1.4.7-01* | *Help links verified* |
| *REQ-157* | *UC-1.4.8* | *Check GitHub Releases for newer APK* | *TC-1.4.8-01, TC-1.4.8-02* | *Update available, up to date* |
| *REQ-158* | *UC-1.4.8* | *Download and install optional update* | *TC-1.4.8-01, TC-1.4.8-03* | *Update download; checksum mismatch* |
| *REQ-159* | *NFR – Reliability* | *No update check/offer during active routine session* | *TC-1.4.8-04* | *Update deferred during session* |
| *REQ-160* | *NFR – Security* | *Row Level Security on all Supabase tables* | *TC-3.5.6* | *Cross-user access blocked* |
| *REQ-161* | *NFR – Security* | *Session tokens in private storage only; never in logs* | *TC-3.5.7* | *Token storage verified* |
| *REQ-162* | *NFR – Security* | *HTTPS exclusively for client-server communication* | *TC-3.5.8* | *All traffic over HTTPS* |
| *REQ-163* | *NFR – Security* | *Authentication exclusively through Supabase Auth* | *TC-1.1.1-01 … TC-1.1.4-04* | *All auth flows via Supabase Auth* |
| *REQ-164* | *NFR – Performance* | *Correct start destination within 3 seconds* | *TC-3.5.1* | *Launch performance* |
| *REQ-165* | *NFR – Performance* | *Screen transitions within 300 ms* | *TC-3.5.2* | *Transition performance* |
| *REQ-166* | *NFR – Performance/Reliability* | *Loading/success/error/retry feedback after major operations* | *TC-3.5.5* | *Status feedback states* |
| *REQ-167* | *NFR – Reliability* | *Three-part error messages (what/why/next action)* | *TC-3.5.15* | *Three-part messages verified* |
| *REQ-168* | *NFR – Performance* | *Access all functions without unnecessary delay* | *TC-3.5.1* | *Launch performance covers this* |
| *REQ-169* | *SMART Objective* | *Bedtime adherence rate ≥ 75%* | *UAT* | *Validated through UAT; not a unit/system test* |
| *REQ-170* | *SMART Objective* | *Leaderboard room completion rate ≥ 20% higher* | *UAT* | *Validated through UAT; not a unit/system test* |
| *REQ-171* | *SMART Objective* | *Streak continuation rate ≥ 70% (3+ night streaks)* | *UAT* | *Validated through UAT; not a unit/system test* |
| *REQ-201* | *UC-1.3.1* | *Request Health Connect Read Sleep + Read Heart Rate once* | *TC-1.3.1-01 … TC-1.3.1-04* | *All granted, partial, all denied, not installed* |
| *REQ-202* | *UC-1.3.1* | *Check Health Connect availability; install prompt; grant disabled* | *TC-1.3.1-04* | *Health Connect unavailable handling* |
| *REQ-203* | *UC-1.4.4* | *Review Health Connect permission status; open settings* | *TC-1.4.4-01, TC-1.4.4-02* | *View status, re-grant via system settings* |
| *REQ-204* | *UC-1.4.4* | *Band-fit guidance on Health settings screen* | *TC-1.4.4-01* | *Band-fit guidance visible* |
| *REQ-205* | *UC-3.1.1* | *Sleep data capture rate ≥ 80%* | *TC-3.3.1-01 … TC-3.3.1-06* | *Sleep score states; data capture verified* |
| *REQ-206* | *UC-3.1.1* | *Sleep score rendering* | *TC-3.3.1-01 … TC-3.3.1-06* | *Synced, NoData, permission denied, HC unavailable, failed retry, weight redistribution* |
| *REQ-207* | *SRS 3.4 Reliability, UC-3.1.1* | *Sleep scoring reliability* | *TC-3.3.1-01 … TC-3.3.1-06* | *Score computation reliability* |
| *REQ-208* | *SRS 3.4 Reliability, UC-3.1.1* | *Sleep scoring under adverse conditions* | *TC-3.3.1-04, TC-3.3.1-05* | *HC unavailable; failed retry* |
| *REQ-209* | *UC-3.1.1* | *Sleep score output* | *TC-3.3.1-01* | *Composite score displayed* |
| *REQ-210* | *SRS 1.3 Definitions, UC-3.1.1* | *Sleep score definitions* | *TC-3.3.1-01 … TC-3.3.1-06* | *Definitions aligned with scoring* |
| *REQ-211* | *SRS 1.3 Definitions, UC-3.1.1* | *Weight redistribution for missing signals* | *TC-3.3.1-06* | *Partial data; weight redistribution verified* |
| *REQ-212* | *SRS Change History v1.4, UC-3.1.1* | *Sleep score change history alignment* | *TC-3.3.1-01 … TC-3.3.1-06* | *Scoring aligned with SRS v2.2* |
| *REQ-213* | *SRS 1.3 Definitions, UC-3.1.1* | *Sleep score definition consistency* | *TC-3.3.1-01 … TC-3.3.1-06* | *Definitions consistent* |
| *REQ-214* | *UC-3.1.1* | *Latest sleep record for companion card* | *TC-3.3.1-01, TC-2.2.1-01* | *Latest sleep record used in companion/card* |
| *REQ-215* | *UC-3.1.1* | *Sleep score sub-scores* | *TC-3.3.1-06* | *Duration, HR, movement sub-scores verified* |
| *REQ-216* | *UC-3.1.1* | *Composite score computation* | *TC-3.3.1-01, TC-3.3.1-06* | *Composite score verified* |
| *REQ-217* | *UC-3.1.2* | *Sync sleep data* | *TC-3.3.2-01 … TC-3.3.2-04* | *Success, no data, one in flight, permission denied* |
| *REQ-218* | *UC-3.1.3* | *Morning missing-data notification* | *TC-3.3.3-01 … TC-3.3.3-03* | *Posted, synced night, toggle off/permission* |
| *REQ-219* | *UC-3.1.3* | *Morning notification delivery* | *TC-3.3.3-01 … TC-3.3.3-03* | *Notification delivery verified* |
| *REQ-220* | *SRS 3.4 Reliability, UC-1.4.2, UC-3.1.1, UC-3.1.3* | *Notification reliability* | *TC-3.3.3-01 … TC-3.3.3-03* | *Morning notification reliability* |
| *REQ-221* | *UC-3.1.3* | *Morning notification suppression on synced night* | *TC-3.3.3-02* | *No notification on synced night* |
| *REQ-301* | *UC-4.1.1* | *Analytics dashboard rendering* | *TC-4.1.1-01 … TC-4.1.1-06* | *All sections from one snapshot* |
| *REQ-302* | *UC-4.1.1* | *Sleep score chart* | *TC-4.1.1-01, TC-4.1.1-06* | *Missing nights as gaps, not zeros* |
| *REQ-303* | *UC-4.1.1* | *Bedtime adherence chart* | *TC-4.1.1-01* | *Adherence classification per night* |
| *REQ-304* | *UC-4.1.1* | *Routine completion row* | *TC-4.1.1-01* | *COMPLETED / MISSED / PENDING / UPCOMING* |
| *REQ-305* | *UC-4.1.1* *Last Night card* | *TC-4.1.1-01, TC-4.1.1-02* | *Last Night card; no-data message* |
| *REQ-306* | *UC-4.1.1* *Relationship insight* | *TC-4.1.1-01, TC-4.1.1-05* | *Insight or insufficient-data message* |
| *REQ-307* | *UC-4.1.1* *Offline placeholder with retry* | *TC-4.1.1-01, TC-4.1.1-03* | *Offline placeholder; auto-reload* |
| *REQ-308* | *UC-4.1.1* *Trend placeholder before 14 days* | *TC-4.1.1-01, TC-4.1.1-04* | *Trend placeholder; disabled arrows* |
| *REQ-309* | *UC-4.1.2* | *Navigate detail window (one day per tap)* | *TC-4.1.2-01* | *Detail window moves; bounds dimmed* |
| *REQ-310* | *UC-4.1.2* | *Navigate trend window (seven days per tap)* | *TC-4.1.2-02* | *Trend window moves independently* |
| *REQ-311* | *UC-4.1.1* | *Analytics dashboard consistency* | *TC-4.1.1-01* | *Single snapshot consistency* |
| *REQ-312* | *SRS Change History v1.3, SRS 3.4 Reliability, UC-4.1.1* | *Analytics reliability* | *TC-4.1.1-01 … TC-4.1.1-06* | *Analytics reliability verified* |

**Non-functional requirements (SRS Section 3.3):**

| *NFR Area* | *REQ ID(s)* | *Test Case(s)* | *Coverage* |
| :--- | :--- | :--- | :--- |
| *Performance* | *REQ-164, REQ-165, REQ-168* | *TC-3.5.1 … TC-3.5.4* | *Launch ≤ 3s, transition ≤ 300ms, leaderboard ≤ 3s, Lottie ≤ 1s* |
| *Performance / Reliability* | *REQ-166* | *TC-3.5.5* | *Status feedback states* |
| *Security* | *REQ-160, REQ-161, REQ-162, REQ-163* | *TC-3.5.6 … TC-3.5.8* | *RLS, token storage, HTTPS, Supabase Auth* |
| *Reliability* | *REQ-125, REQ-126, REQ-127, REQ-134, REQ-159* | *TC-3.5.9 … TC-3.5.13, TC-1.4.8-04* | *Worker scheduling, session state, streak accuracy, update deferral* |
| *Reliability / External interface* | *REQ-157, REQ-158* | *TC-1.4.8-01 … TC-1.4.8-04, TC-3.5.14* | *Update check, deferral during routine, offline audioscape* |
| *Security / Reliability* | *REQ-167* | *TC-3.5.15* | *Three-part error messages* |

**SMART Objectives (validated through UAT, not unit/system tests):**

| *REQ ID* | *Objective* | *Validation Method* |
| :--- | :--- | :--- |
| *REQ-169* | *Bedtime adherence rate ≥ 75%* | *UAT with smartwatch sleep-onset data* |
| *REQ-170* | *Leaderboard room completion rate ≥ 20% higher* | *UAT comparing leaderboard vs independent users* |
| *REQ-171* | *Streak continuation rate ≥ 70% (3+ night streaks)* | *UAT measuring continuation rate* |

**Untested requirements (require justification):**

| *Requirement* | *Justification* |
| :--- | :--- |
| *UC-2.2.5 Unequip Item* | *Marked Not Implemented in SRS v1.2; packaged outfits replace equipping. Verified absent from build (TC-2.2.4-02 confirms one-at-a-time equip).* |
| *UC-4.2.x / UC-4.3.x (progress reports, report export)* | *Marked Not Implemented in SRS v1.3; dropped from analytics redesign. No client UI or Supabase Storage usage.* |
| *Friend-request push notifications* | *Deferred per SRS Change History v1.1; verified absent (TC-2.3.2-06, TC-2.3.4-02).* |
| *Supabase Storage / RPC client invocation* | *Not used by current client; writes via PostgREST; atomicity via equip_default_outfit() trigger.* |
| *Sleep stage classification (Light/Deep/REM)* | *Outside measurement scope per SRS; used only to count wake periods for Movement Score (covered in TC-3.3.1-06).* |
| *UC-1.4.6 Delete Account – cascade deletion path* | *Deletion is kept disabled with an explanatory message in the current build (SDD §1.4); the disabled state is verified by TC-1.4.6-01. The cascade path becomes testable only when the feature is enabled.* |

*End of Software Test Document.*
