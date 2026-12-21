# Noctra — Design Changes & Requirements

Working document. Records what we agree on while working through the refactoring priorities in `Noctra Section 4 - Refactoring Priorities.md`.

Nothing here is applied to the SRS or SDD yet — this is the running record of decisions, to be used as input when those documents are revised.

**Status key:** 🟡 proposed, under discussion · 🟢 agreed · 🔴 blocked / needs input

---

## Priority 1 — Routine length flexibility

**Status:** 3 final with ACs (FR-1.1, FR-1.2, FR-1.3) · 2 provisional (FR-1.4, FR-1.5) · 🔴 blocked on DC-03, DC-04

### What the system does today

- `toggleActivity` is **capped at exactly three** activities; Continue stays disabled until three are selected (Activity Library — onboarding step 2 and the Edit Routine flow).  
- Routine Sequencing Confirm is **enabled only when exactly three** activities are in the list.  
- Activity durations are **read-only**, taken from `activity_library.default_duration_minutes` (5–15 min each).  
- The routine window opens at `target bedtime − total duration` and closes 60 minutes after bedtime.  
- No skip path exists anywhere in Module 2\.

### Proposed changes

1. **Relax the activity count** — allow 1–3 instead of exactly 3\. Banner becomes "Choose 1–3 activities"; Continue enables at ≥1; selecting a 4th deselects or shows "max reached" instead of silently doing nothing.  
2. **Selectable activity durations** — a tappable duration control per row on the sequencing screen, offering a small set of options expressed in the activity's *natural unit* (cycles for breathing, muscle groups for PMR, stretches for stretching, minutes for the rest). Total duration display recalculates live. See FR-1.2 for the full option set.  
3. **Quick Routine at run time** — "Short version tonight (\~8 min)" alongside Begin Routine on the in-window Routine Home. Runs the *same* saved activities in the saved order, stopping when a \~10-minute budget is used (minimum one step). No second routine to configure.  
4. **Skip / "Not tonight"** — secondary action on Routine Home when the window is open → confirmation sheet → writes a `routine_sessions` row with status `SKIPPED`.

### Functional requirements

**FR-1.1 — Relaxed activity count** *(Functional, Usability)* ✅ **final** The system shall allow the user to select between one and three activities for their routine.

> Implementation: flip the `== 3` guards to `1..3` in `OnboardingViewModel.toggleActivity`, the Activity Library Continue guard, and the Routine Sequencing Confirm guard. `ActivityGridAdapter` must replace its current "block taps on unselected cards" behaviour with a visible "max reached" affordance. No data change — `activity_sequence` is a JSONB list.

**Acceptance criteria**

- With one activity selected, the Continue button is enabled.  
- With three activities selected, tapping a fourth shows a visible "max reached" affordance rather than doing nothing silently.  
- With three selected, deselecting one re-enables selection of another.  
- Edit mode with an existing three-activity routine preloads correctly and can be reduced to one activity.  
- Completing onboarding with a single activity saves an `activity_sequence` containing exactly one entry, and the routine executes as a single step.

**Components:** `ActivityLibraryFragment` (§1.2) · `ActivityGridAdapter` · `OnboardingViewModel.toggleActivity` · `RoutineSequencingFragment` Confirm guard · `RoutineSequencingAdapter`

**FR-1.2 — Selectable activity durations** *(Functional, Data/input/output)* ✅ **final** The system shall let the user choose each activity step's duration from a set of content-appropriate options, and shall recompute the routine's total duration from those choices.

> **Why presets rather than free editing — see closed concern DC-01.** Free minute-based editing conflicts with activities built from fixed content: stretching a 4-7-8 breathing cycle to fill an arbitrary duration breaks both the technique and the on-screen instruction. Content-anchored options remove the problem instead of managing it, and suit GO1's low-cognitive-load requirement.

**Input unit and options per activity:**

| Activity | Input unit | Options |
| :---- | :---- | :---- |
| Slow-Paced Breathing | cycles | Short 5 (\~1.5 min) · Standard 10 (\~3 min) · Long 20 (\~6 min) |
| Progressive Muscle Relaxation | muscle groups | Quick 4 (\~1 min) · Standard 8 (\~2 min) · Long 12 (\~3 min) |
| Bedtime Stretching | stretches | Quick 3 (\~1.5 min) · Full 5 (\~2.5 min) |
| Gratitude Journaling | minutes | 3 · 5 · 10 |
| Bedtime To-Do List | minutes | 3 · 5 · 10 |
| Reading | minutes | 10 · 15 · 25 |
| Warm Shower *(advisory — user leaves the app)* | minutes | 10 · 15 · 20 |
| White/Pink Noise | minutes, **capped at file length** | 5 · 10 · full track |
| Mindfulness | minutes, **capped at file length** | 5 · 10 · full track |
| Low-Stimulus Audio | minutes, **capped at file length** | 5 · 10 · full track |

> Implementation: today a step's duration is **not stored per step** — it is resolved from `activity_library.default_duration_minutes` when hydrating. Add the chosen option's **duration in seconds** to each `activity_sequence` JSONB entry (no migration required; JSONB). On read, a **missing key falls back to the library default** so existing routines keep working. `hydrateActivitySequence` must prefer the stored value; `getTotalDurationMinutes()` and `total_duration_minutes` recompute from entries. The sequencing row shows the option label **and** the derived minutes (e.g. `Breathing · Standard (3 min)`).

**Rounding rule — round the routine total UP.** The routine window is `target bedtime − total duration`. Cycle-based options give inexact totals (10 cycles × 19 s \= 3 min 10 s), so rounding down would open the window late and risk the routine running past bedtime. Rounding up opens it slightly early, which is always safe.

**Acceptance criteria**

- Opening the duration control for an activity shows only that activity's authored options — no free-text or numeric input is available.  
- Selecting `Standard` for Breathing renders the sequencing row as `Breathing · Standard (3 min)`.  
- A routine saved before this change (JSONB entry with no duration key) hydrates to the `activity_library.default_duration_minutes` value and behaves exactly as it does today.  
- Changing a duration recalculates `total_duration_minutes`, and the routine window plus wind-down alarm move to match.  
- A cycle-based option stores its value in **seconds**, and the window calculation rounds the total **up**.  
- No audio option exceeds the media file's own length.  
- No Stretching option falls below the minimum needed to fit all five stretches.

**Components:** `RoutineSequencingFragment` / `RoutineSequencingAdapter` · `OnboardingViewModel` · `RoutineRepository.parseActivitySequence` / `hydrateActivitySequence` / `getTotalDurationMinutes` · `activity_library` seed (option sets) · `NotificationPreferences.updateCachedSettings` · `WindDownNotificationScheduler`

**FR-1.3 — Window derives from total duration** *(Functional — verification only)* ✅ **final** The system shall derive the routine window and the wind-down notification trigger from the routine's current total duration.

> Already true by design: window \= `target bedtime − total duration`, and `saveEditedRoutine` → `updateCachedSettings(bedtime, durationMinutes)` → reschedule. Exists as a stated invariant that FR-1.2 must not break.

**Acceptance criteria**

- With total duration `T` and target bedtime `B`, the routine window opens at `B − T` and closes 60 minutes after `B`.  
- Changing the routine's duration re-registers the wind-down alarm for the new `B − T`.  
- The delivered notification deep-links to `RoutineStartFragment`.  
- A same-day duration or bedtime change does not produce a second wind-down notification (one-per-app-day guard holds).  
- The window correctly handles targets that cross midnight.

**Components:** `WindDownNotificationScheduler` (§2.6) · `WindDownNotificationReceiver` · `NotificationPreferences` · `RoutineWindowProvider`

**FR-1.4 — Quick Routine** *(Functional, Algorithm/method, Data)* — ⏸️ **draft, pending DC-04**

> **Not finalised.** The selection rule below is disputed and awaiting a team decision (DC-04). The current wording is also **ambiguous** — "stopping when a time budget is consumed" reads as though an activity could be cut short mid-execution. **No option under consideration does that**; all of them run each selected activity for its full configured duration.

*Provisional wording:* The system shall offer a shortened execution path that selects activities from the saved routine **in the saved order** and runs each selected activity for its **full configured duration**. The system shall never truncate an activity mid-execution, never select fewer than one activity, and shall present the selected activities and total duration for confirmation before the session begins.

> Implementation (pending DC-04): second action beside Begin on the in-window Routine Home; `RoutineViewModel.setupSession` takes a budget and applies whichever selection rule the team selects — longest fitting prefix (A), shortest option for every activity (B), or shortest-first with end-drop as fallback (C, our lean). Requires a marker on `routine_sessions` (e.g. `quick_mode` or `executed_duration_minutes`) so usage is measurable — **this one does need a migration**. The routine window is unchanged; Quick may start any time inside it.

**FR-1.5 — Skip verdict** *(Functional, Data/input/output, System process/workflow)* — ⏸️ **provisional, pending DC-03** The system shall let the user record a deliberate skip for the current night before the routine window closes, stored as `SKIPPED`, distinct from `MISSED`, and never counted as a completion.

> Implementation: `routine_sessions.status` is free text with no DB constraint (the PENDING/COMPLETED/MISSED convention is enforced in code), so **no migration is required** — but every exhaustive status branch must gain a case: `ReconciliationAuditUseCase.determineStatus` (must not flip a closed `SKIPPED` row to `MISSED`), the penalty chain, the dashboard's completion cells (fifth state), `InsightGenerationUseCase` (exclude alongside pending), and the `RoutineHomeState` / `hasCompletedSessionForDate` gates. **Blocked on the open streak decision below.**

### Decisions still open

- **FR-1.4 rewards** — does a Quick Routine earn the full token/XP reward, or a reduced one? *(leaning: full — it is a genuine completion, and reduced rewards penalise the tired-night users we are trying to retain)*  
- **FR-1.5 streak effect** — see the streak decision below.

### Ripple effects to carry into the SDD

- Module 1: `ActivityLibraryFragment` selection cap and banner; `RoutineSequencingFragment` row layout and Confirm guard; `OnboardingViewModel.toggleActivity`.  
- Module 2: `RoutineHomeFragment` in-window actions; a skip entry point and confirmation sheet.  
- Module 4: `ReconciliationAuditUseCase.determineStatus` must not flip `SKIPPED` → `MISSED`; the penalty chain needs a branch for `SKIPPED`; the dashboard needs a fifth completion-cell state; `InsightGenerationUseCase` should exclude skipped nights alongside pending ones (no performance occurred).  
- Note: `BedtimeAdherenceCalculator` is unaffected — it judges sleep onset against target bedtime, independent of whether the routine ran.

### Open decision — 🔴

**What `SKIPPED` does to the streak.**

- **(a) Neutral** — streak neither grows nor resets, just holds. Kindest, but a user could skip indefinitely and keep a frozen streak, hollowing out the mechanic.  
- **(b) Counts as a miss** — routes through the existing `applyMissPenalty` (first miss \= warning, second consecutive \= reset). Honest, but then skip barely differs from failing — which is what testers were pushing back against.  
- **(c) Neutral, then a miss** — hold the streak for **1 consecutive skip**, reset on the second. *Recommended.* Gives the tired-night escape hatch testers wanted while keeping the streak meaningful; bounded by the existing big-gap rule (14 days) that already zeroes a stale streak.

### Correction to carry into Section 4

GO1's 75% is **not** routine completion. The SDD defines *Bedtime Adherence Rate* as the proportion of nights the user **falls asleep within 30 minutes of target bedtime**, measured from smartwatch data. Routine completion is the *intervention*; sleep onset is the *outcome*. Section 4 Priority 1 field 6 should be reworded accordingly — a too-long routine costs the mechanism that produces adherence, not the metric directly.

---

## Priority 2 — Session durability across backgrounding, restart, and update

**Status:** 2 FRs final (FR-2.4, FR-2.5) · 3 provisional (FR-2.1, FR-2.2, FR-2.3) · 🔴 blocked on DC-05, DC-06

**Source finding:** provisional F6 — "Active routine is not protected."

> "Updates shouldn't interrupt active routines or reset user progress." Another tester wants the timer to keep running when the app is in the background.

### What the system does today

`RoutinePersistenceHelper` (SharedPreferences `routine_persistence_prefs`) stores the **active session id, current step index, and last-activity timestamp**. The timers themselves live in `RoutineViewModel` as **in-memory countdowns**: a 60-minute session timer and the current activity timer.

`checkRecoveryState` — called once per process from `MainActivity.onResume` — classifies the cache's time gap into three buckets:

| Gap | Behaviour |
| :---- | :---- |
| \< 5 minutes | Resume at the exact step |
| **5–60 minutes** | **Restart at the first activity** — discards the stored step index |
| \> 60 minutes | Safety-net cleanup: cache cleared, session abandoned |

Two further timers overlap: the **60-minute session timer** (on expiry → cache cleared, session `Exited`) and an **8-hour morning cleanup** in `MainActivity.onResume`.

On the update side, `MainActivity.scheduleUpdateCheck()` fires a few seconds after launch on the main-graph route. `UpdateChecker` waits while *another dialog* is on screen (up to 30 seconds) but **does not check whether a routine session is active**; `UpdateFlowDialogFragment` can therefore present OFFER over an active session, and its PERMISSION state can prompt an install that terminates the process mid-routine.

### Proposed changes

1. *(provisional — DC-06)* Persist the **session start** and **current step start** instants alongside the existing cache fields.  
2. *(provisional — DC-05)* Replace the three-bucket recovery heuristic with a single rule that never silently discards completed steps.  
3. *(provisional — DC-05)* Keep session and activity time **accurate across backgrounding and process death**, so elapsed time on return is real.  
4. **Gate the update check and the install prompt** on active-session state. *(The background download is not deferred — only the check and the install prompt matter.)*  
5. Verify session state survives an APK update, backed by a regression test.

### Functional requirements

**FR-2.1 — Persist session timing state** *(Data/input/output, System architecture/design)* — ⏸️ **provisional, pending DC-06**

> **Not finalised.** Whether a session start instant needs persisting depends on which bound DC-06 selects. If the bound is *routine window close*, bedtime already provides it and this requirement may be unnecessary. If the bound is *60 minutes from session start*, it is required.

The system shall persist the session start instant and the current step start instant alongside the existing session id, step index, and last-activity timestamp.

> Implementation: largely already present — `setLastActivityTimestamp` fires on every step advance and `startSession` already knows its start time. This requirement is mostly naming what exists plus adding the session start, written through `RoutinePersistenceHelper`.

**FR-2.2 — Resume behaviour on return** *(Functional, System process/workflow)* — ⏸️ **provisional, pending DC-05**

> **Not finalised.** The requirement cannot be stated until DC-05 decides whether a gap *breaks* the wind-down sequence or *resumes* it. Note also that testers never complained about the current recovery rule — that connection was an analytical inference, not feedback.

The system shall resume an interrupted routine at an appropriate point, and shall never silently discard steps the user has already completed.

> Implementation: replaces the three-bucket heuristic in `checkRecoveryState` (\<5 min exact step / 5–60 min first activity / \>60 min abandon). Whichever direction DC-05 takes, the 5–60 minute bucket's *silent* discarding of stored progress is the part that must change.

**FR-2.3 — Elapsed time across backgrounding and process death** *(Functional)* — ⏸️ **provisional, pending DC-05**

> **Not finalised.** This requirement exists only if DC-05 chooses to count time away (walk-forward). Under the checklist option it falls away entirely, because position comes from the stored step index and no elapsed arithmetic is needed.

The system shall keep session and activity time accurate across backgrounding and process death, deriving elapsed time from persisted clock instants rather than in-memory counters.

> This is the mechanism behind the tester's request that *"the timer keep running when the app is in the background."* An in-memory countdown cannot survive process death, so the only way to honour that request is clock-derived elapsed time — which is what FR-2.1's persisted instants enable.

**FR-2.4 — Update check and install prompt deferred during an active session** *(System process/workflow, System architecture/design)* ✅ **final**

The system shall not present an update check, an update offer, or an install prompt while a routine session is in progress; each shall be deferred until the session completes or the routine window closes.

> **Scope note:** this covers only the **check** and the **PERMISSION (install) state**. The `DownloadManager` transfer itself is *not* deferred — a background download harms nothing, and only the install prompt terminates the process. Implementation: `MainActivity.scheduleUpdateCheck()` gates on `RoutinePersistenceHelper.hasActiveSession()`. `UpdateFlowDialogFragment` must be barred from **OFFER** and **PERMISSION** during a session. ⚠️ **New architectural coupling:** `UpdateChecker` (§2.7) would now depend on routine persistence state (§2.1). This is a genuine SDD structure change, not only a code change.

**Acceptance criteria**

- With a session in progress, when the scheduled update check fires, no network request for releases is made and no dialog appears.  
- With a session in progress, when an already-downloaded update reaches the `PERMISSION` state, the install prompt is withheld until the session ends or its window closes.  
- With no session active, update checking behaves exactly as it does today — no regression.  
- After the deferred session completes, the update check resumes and the update can proceed normally.  
- Starting a routine while an update dialog is on screen dismisses or defers the dialog rather than stacking on top of it.

**Components:** `MainActivity.scheduleUpdateCheck()` · `UpdateChecker` (§2.7) · `UpdateFlowDialogFragment` · `RoutinePersistenceHelper.hasActiveSession()` (§2.1)

**FR-2.5 — Session state survives an update install** *(Data/input/output, verification)* ✅ **final** The resume cache and the `routine_sessions` row shall survive an application update.

> SharedPreferences and Supabase both persist across an APK install, so this should already hold; the exposure is first-post-update launch logic clearing state. The requirement is a **regression test covering update-install during an active session**, not new machinery.

**Acceptance criteria**

- A session in progress when an APK update is installed relaunches with all resume-cache fields intact and the resume dialog offering the session.  
- A `routine_sessions` row that was `PENDING` before the update is still `PENDING` after it.  
- First launch after an update does not re-route a fully onboarded user to onboarding, and does not clear their cache.  
- An automated regression test exists covering update-install during an active session.

**Components:** `RoutinePersistenceHelper` · `MainActivity` cold-start routing · `RoutineSessionRepository` · `UpdateInstaller` / `UpdateFlowDialogFragment`

### Ripple effects to carry into the SDD

- **§2.1 Module 2:** `checkRecoveryState` bucket logic; `RoutineViewModel` countdown ownership; `RoutinePersistenceHelper` field set.  
- **§2.7 Update mechanism:** `UpdateChecker` gating, `UpdateFlowDialogFragment` state machine — **new dependency on §2.1**.  
- **§2.2 Module 2:** `MainActivity` resume dialog and 8-hour morning cleanup.  
- **Module 4:** nothing changes — `routine_sessions` status semantics are untouched unless DC-05 forces it.

### Decisions still open — 🔴

- **DC-06** *(settle this first)* — which of the three overlapping time rules should bound an abandoned session. Defines the outer boundary everything else operates within.  
- **DC-05** — is the wind-down a **chain** (a gap breaks it) or a **checklist** (each step counts)? Governs FR-2.1, FR-2.2, and FR-2.3.

---

## Priority 3 — Sleep data sync visibility and reliability

**Status:** 5 final with ACs (FR-3.1, FR-3.2, FR-3.3, FR-3.4, FR-3.6) · 1 provisional (FR-3.5) · 🔴 blocked on DC-07

**Source finding:** provisional F3 — "Sleep data is slow to sync or does not show up."

> "I have to open and close the app to see if the data has synced." One tester had the right permissions but saw no data at first. It showed up later on its own, so we think it was a sync delay.

### What the system does today

Sleep data originates in the vendor watch app and reaches Noctra only through Health Connect — **a platform constraint Noctra cannot remove.** Noctra never pulls data that isn't already in Health Connect.

Four sync triggers exist:

| Trigger | When | Behaviour |
| :---- | :---- | :---- |
| `MorningSyncWorker` | Daily 9:00 AM | Provisional sync; writes with `is_partial_data = true` |
| `SleepFinalizationWorker` | Daily 5:00 PM | Re-syncs and clears the partial flag (after the 4:00 PM anchor close) |
| Inline first-open sync | Companion tab, first open of the day | Gated on the recap flag and journey-start stamp |
| Reconciliation audit | Companion tab open | Refreshes trailing 14 days where a row is missing or partial |

`SleepSyncManager.syncSessionDate` **already returns a sealed `SyncResult` with five values:**

`Synced` · `NoData` · `PermissionDenied` · `HealthConnectUnavailable` · `Failed`

**None of this is shown to the user.** `PermissionDenied` is explicitly *"a quiet no-op that callers never retry"*; `NoData` writes nothing (by design — no empty rows are ever fabricated); only `Failed` returns retry to WorkManager. Everything else completes silently and is written to `app_log` for the admin feed.

The Progress dashboard and Last Night panel show an honest no-data branch, but **a no-data branch looks identical whether data is still in transit or was never captured.** The only retry affordances in the app are generic offline/connectivity placeholders.

### Proposed changes

1. Surface the existing `SyncResult` on the Progress dashboard and the morning recap.  
2. Add an on-demand sync action whose response is **routed by outcome**, not a generic error.  
3. Distinguish *"not yet available"* from *"not captured"*, using the wake-up anchor window.  
4. Prompt the user to open their watch's vendor health app — the one action that actually unblocks the pipeline.

### Functional requirements

**FR-3.1 — Surface the sync outcome** *(Functional, Usability, Data/input/output)* ✅ **final** The system shall display the most recent sync outcome for a session date, distinguishing `Synced`, `NoData`, `PermissionDenied`, `HealthConnectUnavailable`, and `Failed`.

> Implementation: **no new data structure is required** — `SyncResult` already carries exactly these five states. The change is presentation: surface it on the Progress dashboard and the morning recap rather than only writing it to `app_log`. Constraint: surfacing must **not** change failure behaviour. Every outcome stays non-fatal to the surrounding flow; a visible failure must never block the dashboard or the recap.

**Acceptance criteria**

- When the most recent sync returned `Synced`, the dashboard shows a synced state together with a timestamp of when.  
- Each of `NoData`, `PermissionDenied`, `HealthConnectUnavailable`, and `Failed` renders as a state visually distinct from the other four.  
- After any failure, the dashboard and the morning recap still render fully — no blank screen, no crash, no blocked content.  
- Before any sync has run, an initial "not yet synced" state appears rather than an empty area.  
- When the outcome changes (e.g. `NoData` → `Synced`), the display updates on the next resume without requiring an app restart.

**Components:** `AnalyticsDashboardFragment` / `AnalyticsViewModel` (§4.1) · morning recap host in `CompanionFragment` / `CompanionViewModel` (§2.2) · `SleepSyncManager.SyncResult` (§3.1)

**FR-3.2 — On-demand sync with outcome-specific routing** *(Functional, System process/workflow)* ✅ **final** The system shall let the user trigger a sync for a specific session date, and shall route each outcome to an appropriate response rather than a generic error.

> Routing table:  
> 

> - `PermissionDenied` → **Health Connect settings**. Retry cannot help here — this path is currently a deliberate quiet no-op.  
> - `HealthConnectUnavailable` → module install action, or the unsupported-device message  
> - `NoData` → the FR-3.3 explanation  
> - `Synced` → show the refreshed result  
> - `Failed` → offer retry ⚠️ A Retry button that silently returns `PermissionDenied` and does nothing would be **worse than having no button at all.**

**Acceptance criteria**

- Tapping sync and receiving `PermissionDenied` opens Health Connect settings — never a silent no-op.  
- Receiving `HealthConnectUnavailable` shows the module-install action or the unsupported-device message.  
- Receiving `NoData` shows the FR-3.3 explanation, not a generic error.  
- Receiving `Failed` offers retry, and a further failure neither crashes nor blocks the screen.  
- Receiving `Synced` refreshes the displayed data immediately.  
- Two rapid taps result in only one sync in flight — no duplicate request, no duplicate upsert.

**Components:** `SleepSyncManager.syncSessionDate` (§3.1) · `HealthConnectPermissionHelper` (§1.3) · the retry control on the dashboard and morning recap

**FR-3.3 — Distinguish "not yet available" from "not captured"** *(Functional, Algorithm/method, Usability)* ✅ **final** The system shall distinguish sleep data that has not yet arrived from sleep data that was never recorded.

> **How — no new inference needed:** the wake-up anchor window already exists (a sleep session ending between 4:00 AM and 4:00 PM the following day is attributed to the session date), and `is_partial_data` already marks provisional rows.  
> 

> - **Anchor window still open** (before 4:00 PM after the night) → *"Waiting for sleep data…"*  
> - **Anchor window closed** and outcome is `NoData` → *"No sleep recorded for this night"* This is what makes the tester's ambiguity resolvable: today both cases render the same no-data branch.

**Acceptance criteria**

- With the anchor window still open (before 4:00 PM after the night) and the outcome `NoData`, the message uses "waiting" phrasing.  
- With the anchor window closed and the outcome still `NoData`, the message uses "no sleep recorded" phrasing.  
- The two cases render as visually distinct states, not as one shared branch.  
- When `is_partial_data = true`, the reading is labelled as provisional; when the 5:00 PM finalization pass clears the flag, the label updates to final without a restart.

**Components:** Last Night panel in `AnalyticsDashboardFragment` (§4.1) · `SleepSyncManager` anchor-window logic (§3.1) · `SleepFinalizationWorker`

**FR-3.4 — Direct the user to the action that actually unblocks sync** *(Functional, Usability, System process/workflow)* ✅ **final** When sleep data is unavailable, the system shall prompt the user to open their watch's vendor health application with Bluetooth connected, presented **alongside** the manual sync action rather than instead of it.

> **Why both are needed:** the two address different causes. Retry helps only when data is already in Health Connect and Noctra hasn't picked it up. The vendor-app prompt helps when the data isn't in Health Connect yet — which is the common case, since data reaches Health Connect only after the vendor app syncs. Offering only one leaves half the cases unsolvable.  
>   
> **Placement:** rendered directly beneath the sync state produced by FR-3.1, on **both** the Progress dashboard and the morning recap — the same surfaces, so the state and its remedy are never separated.  
>   
> **When it appears:** whenever the outcome is `NoData`, with wording keyed to FR-3.3's anchor-window rule:  
> 

> - *Window open* → "Waiting for sleep data — open your watch's health app to sync."  
> - *Window closed, still `NoData`* → "No data received. If you wore your watch last night, open its health app to check."

>   
> It does **not** appear for `PermissionDenied` or `HealthConnectUnavailable` — those route elsewhere per FR-3.2.  
>   
> **Action:** a button that attempts to launch a known vendor health app by package (Huawei Health, Zepp/Mi Fitness, Fitbit, Samsung Health), falling back to plain instructions if none is installed. Noctra cannot determine which vendor app the user actually pairs with, so the button tries what is present rather than guessing.  
>   
> **Constraint:** no background polling or retry loop. The prompt is passive — it tells the user what to do and waits. Noctra still cannot make the watch sync.

**Acceptance criteria**

- With outcome `NoData` and the anchor window open, the prompt appears beneath the sync state using the "waiting" wording.  
- With the anchor window closed and outcome still `NoData`, the wording switches to the "no data received" variant.  
- With `PermissionDenied` or `HealthConnectUnavailable`, the prompt does **not** appear — those route through FR-3.2 instead.  
- When a known vendor health app is installed, the button launches it.  
- When none is installed, fallback instructions are shown and nothing crashes.  
- The prompt renders identically on the Progress dashboard and on the morning recap.  
- With the prompt on screen, no background polling or retry loop is started.

**Components:** `AnalyticsDashboardFragment` (§4.1) · morning recap host in `CompanionFragment` (§2.2) · shared sync-state view · vendor package launcher helper

**FR-3.5 — Morning prompt to open the vendor health app** *(Functional, Notification)* — ⏸️ **provisional, pending DC-07** The system shall remind the user in the morning to open their watch's vendor health application to complete the sync.

> Implementation note: two notification channels are already registered at application startup (wind-down and morning sleep-score), and the morning recap is currently shown **in-app as a popup rather than posted as a notification** — so a channel exists to carry this without new permission work. POST\_NOTIFICATIONS is already requested after onboarding. **Whether to deliver this as a notification or in-app only is undecided — see DC-07.**

**FR-3.6 — Persistent sync-status banner** *(Usability, System process/workflow)* ✅ **final**

The system shall display a persistent banner on the main application surfaces while sleep data for the most recent night is missing, so the state stays visible without the user having to navigate to a specific screen.

> **Why this exists:** the tester's complaint was *"I have to open and close the app to see if the data has synced."* FR-3.1 puts the state on the Progress dashboard — but only a user who navigates there ever sees it.  
>   
> Section 4's Priority 5 called for a *"persistent reminder to open the vendor health app to sync."* That requirement **belongs here**, with the rest of the sync-status surface, not in Priority 5 — so it is written as FR-3.6 rather than left embedded in Priority 5's wording.  
>   
> **Scope:**  
> 

> - Appears while FR-3.3's rule says data is unavailable — anchor window open → *waiting*; window closed with `NoData` → *no data received*  
> - Sits on the main `main_graph` tab surfaces — **never a modal, never blocking**  
> - Dismissible for the current day; reappears the next day if data is still missing

>   
> ⚠️ **Must never appear over an active routine session.** Update dialogs interrupting a routine was a Priority 2 tester complaint (addressed by FR-2.4) — a banner repeating that mistake would undo it.  
>   
> **Relationship to DC-07:** the banner and a notification are **not alternatives**. The banner reaches a user who has opened Noctra; a notification reaches one who hasn't. DC-07 decides only whether the second one exists.

**Acceptance criteria**

- With sleep data missing for the most recent night, the banner is visible on the main tab surfaces without navigating anywhere.  
- With sleep data present, no banner is shown.  
- The banner's wording follows FR-3.3's anchor-window rule — *waiting* versus *no data received*.  
- The banner is dismissible for the current day and reappears the following day if data is still missing.  
- The banner never renders over an active routine session.  
- The banner never blocks interaction with the content beneath it.  
- The banner and FR-3.4's dashboard prompt always show the same state and wording — they never disagree.

**Components:** shared banner view hosted by the `main_graph` host · `CompanionViewModel` / `AnalyticsViewModel` sync state · `RoutinePersistenceHelper` (active-session check) · `SleepSyncManager.SyncResult` (§3.1)

### Ripple effects to carry into the SDD

- **§3.1 Module 3:** `SleepSyncManager.SyncResult` becomes user-visible; the `PermissionDenied` quiet-no-op needs an explicit routing branch.  
- **§4.1 Module 4:** Last Night panel and the thirty-day trend placeholder gain a sync-state line.  
- **§2.2 Module 2:** morning recap carries the sync state; `CompanionViewModel` inline sync result is no longer discarded.  
- **§2.6 Background processing:** possible new notification delivery path (pending DC-07).  
- **`main_graph` host:** a shared persistent banner surface (FR-3.6), gated so it never renders over an active routine session — the same §2.1 state that FR-2.4 gates the update check on.  
- **Constraint to preserve:** no empty `sleep_records` rows are ever fabricated, and every sync outcome remains non-fatal.

### Decisions still open — 🔴

- **DC-07** — how should sync status and the vendor-app reminder be delivered: in-app only, in-app plus a morning notification, or a dedicated status surface?

### Honest scope note

Noctra **cannot** make the watch sync, and cannot pull data that Health Connect doesn't yet hold. This priority converts an invisible failure into a recoverable one — it does not remove the underlying platform constraint. Expectation-setting for Section 4's "expected improvement" wording should reflect that.

---

## Priority 4 — Watch-wear friction and graceful operation without sleep data

**Status:** 2 final with ACs (FR-4.1, FR-4.4) · 3 provisional (FR-4.2, FR-4.3, FR-4.5) · 🔴 blocked on DC-08, DC-09

**Source finding:** provisional F1 — *"Wearing the watch to sleep is uncomfortable."*

> *"Sleeping with a watch is kinda uncomfortable, but if I put it on too loosely my sleep won't record."* **6 of 15 testers** said the watch is the main thing that could stop them using Noctra every night.

### What the system does today

Three verified facts, and the third is the important one.

**1\. There is no band-fit guidance anywhere in the app.** The tester's own words describe a requirement the system depends on and never communicates: band fit directly determines whether Health Connect receives anything at all.

**2\. There is already a supported way to skip Health Connect.** `SkipHealthBottomSheet` exists on both `HealthEducationFragment` and `HealthGrantFragment`. But skipping is defined only as *navigation* — it advances the onboarding flow. **Nothing defines what the app does afterwards for a user who skipped.** No degraded mode, no message, no accounting.

**3\. The system already degrades — silently.**

| Continues without sleep data | Does not work without sleep data |
| :---- | :---- |
| Routine execution | Sleep score (no record → no composite) |
| Dream Tokens (100 base × streak multiplier) | **Sleep XP — `xp_accrued` is written only on a sleep record** |
| Streak (chain rule reads only `routine_sessions`) | **Companion evolution (drives on total XP)** |
| Sleep Shop purchases (spend tokens) | Sleep-side insights (comparison needs scores) |
| Bedtime adherence — `NO_DATA` band already exists | **Morning recap — emitted only when a record exists** |
| Profile, social, leaderboard |  |

The critical line from the design: **the routine pays no XP, because mornings pay XP by sleep tier.** XP tiers are `+160` at a composite of 75+, `+80` at 50–74, and `−100` below 50\.

So a user who never wears a watch earns tokens forever and XP never — **their companion cannot evolve at any pace.** That is the silent cliff. The system doesn't refuse them; it just quietly stops one of its core reward loops with no explanation.

### Proposed changes

1. Band-fit guidance at the two places health setup happens.  
2. An explicit, *visible* degraded mode: say what is unavailable tonight instead of showing nothing.  
3. Keep analytics honest — `NO_DATA` stays `NO_DATA`, never coerced.  
4. Account for users who don't wear a watch at all, so GO2's capture measurement stays interpretable.

### Functional requirements

**FR-4.1 — Band-fit guidance** *(Usability)* ✅ **final** The system shall state the band-fit requirement at each point where health tracking is set up or configured: snug against the wrist, not tight, with the explicit consequence that a loose band produces no data.

> Placement — the two surfaces that already explain Health Connect:  
> 

> - **Health Education step** (onboarding step 3, `HealthEducationFragment`)  
> - **Health settings screen** (`HealthSettingsFragment` — currently renders sleep / heart rate / sleep-stage badges and the Open Health Connect Settings action)

>   
> Content must state the **consequence**, not just the action: *snug against the wrist, not tight. A band worn too loosely may record nothing.* The tester's complaint was precisely that the trade-off was invisible.  
>   
> Documentation only — no state, no schema, no logic change.

**Acceptance criteria**

- Opening the Health Education step during onboarding displays band-fit guidance.  
- The guidance states **both** the action (snug against the wrist, not tight) **and** the consequence (a band worn too loosely may record nothing) — not the action alone.  
- The same guidance is reachable from the health settings screen.  
- The guidance is shown regardless of whether Health Connect permission has already been granted — it is not conditional on permission state.  
- Skipping health setup behaves exactly as it does today; the guidance adds no new gate to the flow.  
- No new permissions, schema fields, or network calls are introduced.

**Components:** `HealthEducationFragment` (§1.2) · `HealthSettingsFragment` (§1.3) · their layout resources

**FR-4.2 — Supported degraded mode on a night without sleep data** *(Functional, Non-functional: graceful degradation)* — ⏸️ **provisional, pending DC-08** On a night for which no sleep record exists, the system shall continue to operate the routine, Dream Tokens, streak, Sleep Shop, and companion as normal, and shall treat that night as a supported state rather than an error.

> **Settled — these already work and must not be broken:**  
> 

> - Routine completion credits tokens: 100 base × streak multiplier (1.0 / 1.25 / 1.5 / 2.0)  
> - Streak follows the chain rule, which reads only `routine_sessions` — sleep data never feeds it  
> - Shop purchases spend tokens; unaffected  
> - `BedtimeAdherenceCalculator` already returns `NO_DATA` for a night with no target or no onset, rather than coercing the night into a pass or a fail

>   
> ⚠️ **The companion does *not* currently continue — see DC-08.** `xp_accrued` is written only on a sleep record, and the routine pays no XP. A no-watch user earns tokens forever and XP never, so evolution stalls permanently. Whether that remains is undecided.

**FR-4.3 — State plainly what is unavailable on a no-data night** *(Usability, Communication)* — ⏸️ **provisional, pending DC-08** The system shall tell the user, on a night with no sleep record, that sleep scoring, sleep-based XP, and sleep-side insights are unavailable **for this night** — rather than showing an empty dashboard with no explanation.

> **Today a no-data night produces no morning recap at all.** `CompanionViewModel` emits it only *"when last night's record exists."* The user receives no feedback whatsoever, which is indistinguishable from the app being broken.  
>   
> What the message must do:  
> 

> - be scoped to **this night**, not a permanent condition  
> - never present a fabricated, inferred, or defaulted score  
> - appear on the surfaces that would otherwise be empty — morning recap, Progress dashboard, Last Night panel  
> - sit beside the FR-3.x sync state where relevant: *"no data received"* (sync) and *"no sleep data for this night"* (degraded) are different messages and must not be confused

>   
> The wording of the XP portion depends on **DC-08**.

**FR-4.4 — No-data nights stay honest in analytics** *(verification only)* ✅ **final** A night with no sleep record shall remain `NO_DATA` for adherence classification, shall be excluded from sleep-side insight comparison, and shall never be coerced into a pass or a fail.

> Already true by design — stated as an invariant so a later refactor doesn't "improve" it:  
> 

> - `BedtimeAdherenceCalculator` → `NO_DATA` when there is no target bedtime or no sleep onset  
> - `InsightGenerationUseCase` compares composite scores, which requires a record; a no-data night has none to compare  
> - The composite's weight-redistribution rule is for **partial signals within a night that has data** — it must never be applied to manufacture a score from no data at all

**Acceptance criteria**

- A night with no target bedtime or no sleep onset classifies as `NO_DATA` — never `ADHERENT`, `SLIGHT_DELAY`, or `SIGNIFICANT_DELAY`.  
- A `NO_DATA` night is excluded from the routine-completion vs non-completion insight comparison.  
- No composite score is produced for a night with no sleep record: no row, no score, and no defaulted `0`.  
- The weight-redistribution rule does not fire when there is zero data — it applies only to missing *signals* within a night that has data.  
- The seven-night adherence chart renders `NO_DATA` nights as a distinct absence, not as a zero-length bar or a pass.

**Components:** `BedtimeAdherenceCalculator` · `InsightGenerationUseCase` · `SleepQualityProcessingUseCase` · adherence chart in `AnalyticsDashboardFragment` (§4.1)

**FR-4.5 — Non-wearer status for measurement validity** *(Other: measurement validity)* — ⏸️ **provisional, pending DC-09** The system shall let a user who cannot or will not wear a watch to bed declare that status, and shall record it so GO2's capture rate can be reported without silently penalising them.

> **Why a declaration rather than an inference:** "no sleep records for N nights" could equally mean a broken watch, revoked permission, or a week of travel. Guessing misclassifies people.  
>   
> **Schema:** a new field on `user_profiles` — flagged as a schema change.  
>   
> **This does not touch the data itself.** A non-wearer still gets `NO_DATA` nights; nothing is fabricated to make them look like contributors. The flag affects **reporting only**.  
>   
> **Whether GO2 excludes them, counts them, or reports both — see DC-09.**

### Ripple effects to carry into the SDD

- **§1.2 onboarding:** `HealthEducationFragment` and `HealthSettingsFragment` gain band-fit copy (FR-4.1).  
- **§2.2 Module 2:** the morning recap must fire on no-data nights with different content (FR-4.3) — today it does not fire at all.  
- **§4.1 Module 4:** Last Night panel, dashboard, and insight comparison gain a no-data presentation path (FR-4.3, FR-4.4); `xp_accrued` semantics may change (DC-08).  
- **Schema:** `user_profiles` gains a non-wearer field (FR-4.5).  
- **Constraint to preserve:** never fabricate a sleep score; `NO_DATA` is never coerced into a pass or a fail.

### Decisions still open — 🔴

- **DC-08** — should a night without sleep data earn any XP? The companion currently cannot evolve for a user who doesn't wear a watch.  
- **DC-09** — how should non-wearers be counted in GO2's ≥80% capture measurement?

### Honest scope note

Band fit is a physical property of how the user wears a device. Noctra can explain it and cannot verify it. The 6/15 finding will be **reduced, not eliminated** — and the degraded-mode work only helps if the user still opens the app, which is why Priority 3's visibility work and this one reinforce each other.

---

## Priority 5 — In-app per-brand device setup guide (Huawei first)

**Status:** 3 final with ACs (FR-5.3, FR-5.4, FR-5.5) · 2 provisional (FR-5.1, FR-5.2) · 🔴 blocked on DC-10, DC-11

*Settled context: stays 🟠 Medium (user decision), with the escalation condition — if GO2's ≥80% capture is at risk at the four-week mark because of setup drop-off, this becomes 🔴.*

**Source finding:** provisional F2 — *"Huawei setup is complicated."*

> Even after the orientation session and the checklist, Huawei users needed two extra apps (**Huawei Health** and **Health Sync**) and a few account settings. Some had package conflicts and installed from Huawei's app store instead. *"I had to download another health app just to connect my Huawei Health app to Noctra."*

### What the system does today

Setup knowledge lives **outside the system** — an orientation session plus a checklist document. Inside the app there is only:

| Exists in-app | Covers |
| :---- | :---- |
| `HealthEducationFragment` ("Health Sync" screen) | Why Health Connect matters |
| `HealthGrantFragment` | The Health Connect permission request |
| `SkipHealthBottomSheet` | Opting out |
| `HealthSettingsFragment` | Live badges for sleep / heart rate / stages |

`HealthConnectPermissionHelper` is the single source of truth for permission state and already knows how to deep-link to a Play Store listing (`getInstallIntent`).

**Nothing covers the vendor-side prerequisites** Huawei requires: installing Huawei Health, the account, account settings, installing Health Sync, resolving package conflicts, and bridging Huawei Health → Health Sync → Health Connect.

Three things worth flagging before writing requirements:

1. **No brand exists anywhere in the data model.** `user_profiles` has no brand column. The app does not know what watch its user owns.  
2. **The app's own onboarding screen is called "Health Sync"** — which is also the name of a third-party app users must install for Huawei. Same words, two different things, on the very screen where a confused user is trying to follow instructions.  
3. **Two of the five preconditions cannot be checked by Noctra.** See FR-5.3.

### Proposed changes

1. Per-brand guided setup reproducing the orientation checklist step by step, with deep links.  
2. Precondition validation that names the step that failed instead of a generic error.  
3. A reminder to open the vendor app to sync — **reusing** Priority 3's surface, not building a second one.  
4. A reusable structure so more brands are added as content, not as new flows.

### Functional requirements

**FR-5.1 — Identify and store the user's watch brand** *(Data/input/output, Usability)* — ⏸️ **provisional, pending DC-10** The system shall let the user identify their watch brand, pre-selecting it where the installed vendor application can be detected, and shall persist the selection.

> **Schema:** a new `watch_brand` column on `user_profiles`.  
>   
> **Why it must be stored server-side, not in local preferences:** the measurement plan requires onboarding completion and setup failures **reported split by watch brand**, which is a query across users. A local preference would be invisible to it.  
>   
> **Supported values initially:** Huawei, Xiaomi/Zepp, Fitbit, Samsung Galaxy Fit — the four named in the compatibility statement. **Only Huawei gets guide content at first**; see FR-5.2 for how the others are handled.  
>   
> **Second consumer:** FR-3.4 currently guesses at the vendor app by trying every known package, because Noctra cannot know the brand. A stored brand removes that guessing.  
>   
> **How the value is obtained is undecided — see DC-10.**

**FR-5.2 — Per-brand guided setup** *(System process/workflow, Usability)* — ⏸️ **provisional, pending DC-11** The system shall present a step-by-step setup guide for the selected brand, each step naming the required action, offering a deep link to the required application or store listing where one exists, and advancing only when the user continues.

> **Placement:** reachable from **both** the onboarding health step and the health settings screen. This is not optional — skipping onboarding is a supported path (FR-4.1 context), so a user who skipped has to be able to reach the guide later.  
>   
> **Expected Huawei step set** *(to be confirmed against the orientation checklist — see gap note below)*:  
> 

> 1. Install Huawei Health  
> 2. Sign in or create the Huawei account  
> 3. Configure the required account settings  
> 4. Install Health Sync  
> 5. Connect Huawei Health → Health Sync  
> 6. Grant Health Connect permissions — *already built* (`HealthGrantFragment`)  
> 7. Open the vendor app to complete the sync

>   
> **Deep links:** the Play Store intent pattern already exists (`HealthConnectPermissionHelper.getInstallIntent`). ⚠️ **Noctra itself is distributed outside the Play Store**, and some testers already hit package conflicts that pushed them to Huawei's own app store — so every store deep link needs a **fallback**: if the listing cannot be opened, show the application name and manual instructions rather than failing silently.  
>   
> **Brands with no guide yet:** a known brand without content must not dead-end. It falls back to the existing health screens plus a clear "guide not available yet for your device" message.  
>   
> ⚠️ **Missing input:** the actual orientation checklist document. The step list above is reconstructed from the validation finding, not read from the source. **The team's checklist is needed before this FR can be finalised** — this is missing material, not an open design question.

**FR-5.3 — Validate only what can actually be validated** *(System process/workflow, Usability)* ✅ **final** The system shall verify each precondition it can genuinely check, and shall clearly mark the steps it cannot check as user-confirmed rather than validated.

> **The honest split** — the Section 4 draft says "validates each precondition," which overclaims for two of them:  
> 

| Precondition | Checkable? | How |
| :---- | :---- | :---- |
| Vendor app installed | ✅ Yes | `PackageManager` query |
| Bluetooth enabled | ✅ Yes | `BluetoothAdapter` |
| Health Connect permission granted | ✅ Yes | already built |
| Health Connect module present | ✅ Yes | already built (`needsInstall`) |
| **Vendor account signed in** | ❌ **No** | no vendor SDK or integration exists |
| **Health Sync connected** | ❌ **No** | its connection state is not exposed |

>   
> **Rule:** the UI must never display a verified tick for something Noctra did not check. Uncheckable steps are presented as instructions the user confirms, and are labelled as user-confirmed.  
>   
> This is a correctness requirement, not a preference — a false "✓ verified" on a step that silently failed is worse than no validation at all, because it sends the user hunting in the wrong place.

**Acceptance criteria**

- With a required vendor application installed, the corresponding check reports present; with it absent, it reports absent.  
- The Bluetooth check reflects adapter state **at the moment it is evaluated**, not a value cached when the screen was opened.  
- The permission check agrees with the live grant set shown on `HealthSettingsFragment` — the two never disagree, since both read through `HealthConnectPermissionHelper`.  
- A step Noctra cannot check is labelled **user-confirmed**, and never renders a verified tick.  
- When the user marks an uncheckable step done but setup still fails downstream, the message says it cannot be verified — it does not claim the step passed.  
- The Health Connect module-missing case still routes to the store listing, preserving today's `needsInstall` behaviour.

**Components:** new precondition checker · `HealthConnectPermissionHelper` (§1.3) · `PackageManager` · `BluetoothAdapter`

**FR-5.4 — Name the step that failed** *(Usability, System process/workflow)* ✅ **final** When setup does not work, the system shall report which specific precondition failed and offer the action that addresses it, rather than a generic connection error.

> This is the diagnostic payoff, and it is what a static document structurally cannot do — package conflicts and misconfigured accounts are exactly the failures that pushed testers to sideload.  
>   
> Each failed check routes to its own remedy: permission → Health Connect settings (same routing as FR-3.2); module missing → store listing; vendor app absent → install step; Bluetooth off → system Bluetooth settings.  
>   
> An uncheckable step that the user reports as done, but which still fails downstream, must say **"we can't check this one — here's what to look for"** rather than claiming the step passed.

**Acceptance criteria**

- With sleep permission not granted, the message names the permission and offers a route to Health Connect settings — not a generic connection error.  
- With the Health Connect module missing, the message names it and offers the install action.  
- With a required vendor application absent, the message names that application and offers its install step.  
- With Bluetooth off, the message says so and offers system Bluetooth settings.  
- When an uncheckable precondition fails downstream, the message states that it cannot be verified and gives the user what to look for.  
- Two different failing preconditions never render the same message.  
- No failure path crashes, blocks the guide, or prevents the user from continuing.

**Components:** precondition checker · guide host · routing intents (settings / store / Bluetooth)

**FR-5.5 — Reuse Priority 3's sync-status surfaces rather than duplicating them** *(System architecture/design)* ✅ **final**

The system shall reuse the vendor-app prompt, sync state, and banner defined in Priority 3 rather than presenting a second, competing version of any of them.

> Section 4's Priority 5 lists *"a persistent reminder to open the vendor health app to sync."* Read precisely, that maps onto three things Priority 3 already owns:  
> 

| Surface | What it is | Status |
| :---- | :---- | :---- |
| **FR-3.4** | In-app prompt on the Progress dashboard and morning recap | ✅ final |
| **FR-3.6** | Persistent banner on the main tab surfaces | ✅ final |
| **FR-3.5** | Morning notification | ⏸️ pending DC-07 |

>   
> **Priority 5 builds none of them.** Building a second copy would produce surfaces with different wording and different triggers, disagreeing about the same fact.  
>   
> What Priority 5 *does* contribute: the brand from FR-5.1, so these surfaces can name and launch **the user's** vendor application instead of falling back to package detection.  
>   
> If DC-07 approves a notification, its channel and trigger are configured **once** and shared with the setup guide — never separately.

**Acceptance criteria**

- The setup guide does not present its own vendor-app prompt, sync state, or banner alongside Priority 3's — there is exactly one of each.  
- The prompt shown during setup and the one shown on the dashboard and morning recap use the same wording.  
- With a brand stored from FR-5.1, the prompt names and launches **that** vendor application.  
- With no brand stored, the prompt identifies which known vendor health applications are installed and opens the one it finds; with none installed, it shows plain instructions rather than failing.  
- If DC-07 later approves a notification, setup configures no second channel and no second trigger.

**Components:** shared sync-state, prompt and banner views (introduced by FR-3.1, FR-3.4, FR-3.6) · guide host · vendor package launcher

### Ripple effects to carry into the SDD

- **§1.2 / §1.3 onboarding and health settings:** gain the brand picker and the guide host.  
- **Schema:** `user_profiles` gains `watch_brand`.  
- **§1.4 settings:** health section gains an entry point to the guide.  
- **§3.1 sync:** FR-3.4's vendor-app launch can resolve to a specific package instead of guessing.  
- **§4.1 / reporting:** onboarding completion and setup failures become reportable split by brand.  
- **Constraint to preserve:** never show a verified tick for an unverified precondition; every store deep link has a non-store fallback.

### Decisions still open — 🔴

- **DC-10** — how does the app determine the user's brand: detect, ask, or both?  
- **DC-11** — where does guide content live: static in the app, or server-delivered?

### Honest scope note

The two uncheckable preconditions are **vendor-side and permanent** — Noctra has no integration with Huawei's accounts or Health Sync's connection state, and building one is far outside this project's boundary. The guide can make setup *legible*; it cannot make it *automatic*. Expect a residual setup-failure rate that no amount of in-app work removes.

---

Here is the complete draft for **Priority 6, Priority 7, and Priority 8**, following the exact template of `Noctra Design Changes & Requirements.md`, grounded in your actual Google Form questions (Q1–Q20) and the Validation Findings you provided.

---

## Priority 6 — Adjustable wind-down reminders and delivery verification

**Status:** not started

**Source finding:** provisional Finding \#10 — "Reminders that users can adjust."

> *"Reminders that users can adjust, for example 30 minutes before the target bedtime. We also need to check that the current reminders reach all devices."*

### What the system does today

| Component | Behavior |
| :---- | :---- |
| `WindDownNotificationScheduler` | Computes trigger as `target bedtime − routine total duration`; schedules as one `OneTimeWorkRequest` per day via `WorkManager` with `exactAlarm` |
| Notification channel | Dedicated "wind-down" channel with deep link to `RoutineStartFragment` |
| User control | Binary toggle only — no configurable lead time |
| Delivery confirmation | None — no way for the user to know if a notification was actually delivered |
| One-per-day guard | One notification per day; no reschedule on lead-time change (there is no lead time to change) |

### Proposed changes

1. **Adjustable lead time** — User can configure how many minutes before target bedtime the notification fires (default remains current behavior: T minus routine duration; suggested alternative: 30 minutes before target bedtime).  
2. **Delivery confirmation** — System records when a wind-down notification is dispatched and displays the last delivery timestamp on Settings; if the channel is disabled or exact-alarm permission is denied, the UI shows that state instead of silently dropping the notification.  
3. **One notification per day guard** — Re-keyed to the chosen lead time so changing the lead time does not suppress or double-fire the daily notification.

### Functional requirements

**FR-6.1 — Adjustable wind-down reminder lead time** *(Functional, User interface)* — ⏸️ **provisional**

The system shall allow the user to configure the lead time of the wind-down notification relative to the target bedtime, defaulting to `target bedtime − routine duration` (current behavior) or an explicit configurable lead time such as 30 minutes before target bedtime.

> **Implementation:** `WindDownNotificationScheduler` accepts a configurable lead time; `SettingsViewModel` stores the selected lead time in `SharedPreferences`; changing the lead time reschedules the next notification without changing the target bedtime.  
>   
> **Acceptance criteria**  
> 

> - Default lead time is `target bedtime − routine total duration` (existing behavior).  
> - User can select a different lead time (e.g., 30 minutes before target bedtime).  
> - Changing the lead time reschedules the next wind-down notification without changing the target bedtime.  
> - Changing the lead time does not fire a second notification in the same day.

**Components:** `SettingsFragment`, `SettingsViewModel`, `WindDownNotificationScheduler`, `UserProfileRepository`

**FR-6.2 — Delivery verification / confirmation** *(Functional, Notification)* — ⏸️ **provisional**

The system shall allow the user to confirm that a wind-down notification was delivered to the device, or shall display the delivery state for the most recent notification.

> **Implementation:** After `WindDownNotificationWorker` dispatches a notification, record a `notification_sent_at` timestamp locally (in `SharedPreferences` or `EncryptedSharedPreferences`). The Settings screen shows "Last wind-down notification sent at \[time\]" if a delivery was recorded, and shows the channel enabled state and exact-alarm permission state. If the channel is disabled or exact-alarm permission is denied, show that state instead of silently dropping the notification.  
>   
> **Acceptance criteria**  
> 

> - When a wind-down notification is dispatched, a delivery timestamp is recorded locally.  
> - Settings screen shows last delivery timestamp.  
> - When the notification channel is disabled or exact-alarm permission is denied, the UI shows that state instead of silently dropping.

**Components:** `WindDownNotificationScheduler`, `SettingsViewModel`, `SettingsFragment`, `WindDownNotificationReceiver`

**FR-6.3 — One notification per day limit on the new lead time** *(Functional)* — ⏸️ **provisional**

The system shall ensure the one-per-day rule applies to the new lead time so that changing the lead time does not suppress or double-fire the daily wind-down notification.

> **Implementation:** Re-key the one-per-app-day guard on the chosen lead time so a lead-time change cannot suppress the day's notification or fire twice in one day.  
>   
> **Acceptance criteria**  
> 

> - Changing the lead time does not suppress the current day's notification.  
> - Changing the lead time does not fire two notifications in one day.

**Components:** `WindDownNotificationScheduler`

---

### Ripple effects to carry into the SDD

- **§2.1 Module 1:** `SettingsFragment` gains a lead-time picker; `SettingsViewModel` persists the chosen lead time; `WindDownNotificationScheduler` accepts a lead-time parameter.  
- **Module 4:** No change.  
- **Schema:** `SharedPreferences` or `EncryptedSharedPreferences` stores `wind_down_lead_time_minutes` and `last_wind_down_notification_sent_at`; no DB schema change required.

---

### Decisions still open — 🔴

- **DC-12** — What is the default lead time? Default to `target bedtime − routine duration` (current behavior) or a fixed 30 minutes before target bedtime?

---

### Honest scope note

This priority does **not** add a second daily notification or a separate channel; it reuses the existing wind-down channel. It does **not** add push notifications beyond what WorkManager already dispatches. The delivery confirmation is local (device-side timestamp), not server-confirmed delivery receipt, because Supabase PostgREST has no delivery-receipt concept for local Android notifications.

---

## Priority 7 — Streak rule transparency

**Status:** not started

**Source finding:** Provisional Finding \#11 — "Clearer streak rules." Supporting: Finding \#7 — "Streak and XP do not motivate everyone."

> *"Probably the pressure of keeping up a streak."* 3 testers disagreed that XP and the companion motivated them.

### What the system does today

| Component | Behavior |
| :---- | :---- |
| `RewardCalculationUseCase` | Classifies each night as `COMPLETED`, `MISSED`, or `PENDING` based on `routine_sessions.status` |
| `RewardCalculationUseCase` | First miss: sets `devolution_pending` flag, streak preserved; second consecutive miss: resets streak to zero |
| `RewardCalculationUseCase` | Streak multiplier tiers: 0–2 nights ×1.0, 3–6 nights ×1.25, 7–13 nights ×1.5, 14+ nights ×2.0 |
| `CompanionViewModel` / `CompanionFragment` | Streak rendered as a bare number (e.g., "Streak: 4") with no explanation of what happened on missed nights |
| `RoutineSessionRepository` | Stores `status` per session date; no UI exposes *why* a streak broke |

There is **no** "How streaks work" explanation, and the first-miss warning flag (`devolution_pending`) is an internal flag, not rendered to the user.

### Proposed changes

1. **"How streaks work" sheet** — Reachable from every streak display (CompanionFragment streak display, RoutineCompletionOverlayFragment, UserProfileFragment stats). States: first miss \= warning and streak survives; second consecutive miss \= reset to zero; pending/incomplete nights don't count against the streak; multipliers unlock at 3 / 7 / 14 nights.  
2. **Visible first-miss warning state** — Render the first-miss flag as a visible state ("streak at risk") on streak displays instead of only an internal flag.  
3. **Grace night** — Only if post-change testing shows the two-strike rule still feels punitive, add a configurable grace night — implemented as a change to the existing miss penalty, not a new mechanism.

### Functional requirements

**FR-7.1 — "How streaks work" information sheet** *(Functional, Usability)* — ⏸️ **provisional**

The system shall provide an accessible explanation of streak rules, reachable from every streak display (CompanionFragment streak display, RoutineCompletionOverlayFragment, UserProfileFragment stats).

> **Specification:** A sheet or dialog reachable from streak displays states: first miss \= warning and streak survives; second consecutive miss \= reset to zero; pending/incomplete nights don't count against the streak; streak multipliers unlock at 3 / 7 / 14 nights.  
>   
> **Acceptance criteria**  
> 

> - Reachable from streak display on `CompanionFragment`, `RoutineCompletionOverlayFragment`, and `UserProfileFragment`.  
> - Contains plain-language explanation of first-miss warning vs reset.  
> - Mentions that pending/incomplete nights do not break the streak.

**Components:** `CompanionFragment`, `RoutineCompletionOverlayFragment`, `UserProfileFragment`, new `StreakInfoSheet` dialog/fragment

**FR-7.2 — Visible first-miss warning state** *(Functional, UI/UX)* — ⏸️ **provisional**

The system shall render the first-miss warning flag as a visible state on streak displays, not just an internal flag.

> **Specification:** When a user has one missed night (first-miss flag set), the streak display shows a visible indicator (e.g., "streak at risk") indicating the streak is at risk but not yet reset. On the second consecutive miss, the streak resets to zero and the warning clears. Pending/incomplete nights do not trigger the warning or reset.  
>   
> **Acceptance criteria**  
> 

> - After one missed night with no routine, streak display shows warning state (not yet reset).  
> - After second consecutive missed night, streak resets to zero and warning clears.  
> - Pending/incomplete nights do not trigger warning or reset.

**Components:** `CompanionFragment`, `RoutineHomeFragment`, `UserProfileFragment`, `RewardLedger` (first-miss flag), `RoutineSessionRepository`

**FR-7.3 — Streak grace period option** *(Functional)* — ⏸️ **provisional, pending testing**

Only if post-change testing shows the two-strike rule still feels punitive, add a configurable grace night — implemented as a change to the existing miss penalty, not as a new mechanism.

> **Specification:** Only if post-change testing shows the two-strike rule still causes churn, add a configurable grace period (e.g., one grace night per week) that prevents streak reset on the first miss after a grace period.  
>   
> **Acceptance criteria**  
> 

> - Only implemented if post-change testing shows two-strike rule still causes churn.  
> - Implemented as modification to existing miss penalty logic, not a new mechanism.

**Components:** `RewardCalculationUseCase`, `RewardLedger`, `RoutineSessionRepository`

---

### Ripple effects to carry into the SDD

- **Module 2 — Gamified Nightly Engagement:** `RoutineCompletionOverlayFragment` and `CompanionFragment` gain a "How streaks work" entry point and visible first-miss warning state; `UserProfileFragment` streak display shows warning state.  
- **Module 4 — Routine Auditing & Analytics:** `InsightGenerationUseCase` excludes pending/incomplete nights from routine-completion vs non-completion comparisons (already does this per SDD §4.1, but must remain true after any streak rule change).  
- **Schema:** `reward_ledger` may need a visible `streak_at_risk` flag if not already persisted; currently `devolution_pending` exists but is internal only.

---

### Decisions still open — 🔴

- **DC-08** — Should a night without sleep data earn any XP? This affects whether companion evolution can progress without sleep, which indirectly affects how users perceive streak value, but does not change streak rules themselves.

---

### Honest scope note

This priority is **communication and transparency**, not a change to the underlying streak math. The existing two-strike rule (first miss \= warning, second miss \= reset) already exists in code; the problem is that users cannot see it coming. This priority makes the rule visible without changing the mechanic, unless post-implementation testing shows the two-strike rule itself is too punitive, in which case a grace night is a small follow-up change.

---

## Priority 8 — Error clarity, self-service help, and sleep-score transparency

**Status:** not started

**Source finding:** Provisional Finding \#8 — "Error messages are unclear." Supporting: request for an FAQ and a sleep-score explanation.

> *"This was the lowest-rated item in the usability questionnaire: error messages that tell users how to fix a problem."*

### What the system does today

| Area | Current behavior |
| :---- | :---- |
| Error messages | Failures surface through `AuthViewModel` toasts and scattered inline error strings; no unified error-message pattern |
| FAQ / Help | No FAQ or support tab anywhere in the app |
| Sleep score explanation | Composite score computed in `SleepQualityProcessingUseCase` with three sub-scores (duration, heart rate, movement), weight redistribution when a sub-signal is missing, HR baseline as rolling median of prior seven nights snapshotted into `hr_baseline_at_scoring` — but **none of this is explained to the user**. The score appears as a bare number with no derivation |

### Proposed changes

1. **Manual error-message pass** — Map every user-visible failure to a message with three parts: what happened, why, and the next action — prioritising the errors behind the lowest questionnaire score.  
2. **FAQ / Help section** — Cover device setup (linking to Priority \#5), sync (linking to Priority \#3), streaks (linking to Priority \#7), XP and tokens, and sleep score.  
3. **Expandable "How your sleep score is calculated"** — On the Last Night card / sleep quality card, list the three sub-scores, their weights (50% duration, 30% heart rate, 20% movement), and flag explicitly when a sub-score was unavailable and its weight was redistributed.

### Functional requirements

**FR-8.1 — Actionable error messages** *(Functional, Usability)* — ⏸️ **provisional**

The system shall render every user-visible failure with three parts: what happened, why, and the next action — prioritising the errors behind the lowest questionnaire score.

> **Specification:** `AuthViewModel` error messages and any other client-visible failures must state what happened, why, and the next action — prioritising the errors behind the lowest questionnaire score.  
>   
> **Acceptance criteria**  
> 

> - Every user-visible error from authentication, sync, or permissions states what happened, why, and the next action.  
> - No generic "Something went wrong" messages remain.  
> - Errors related to permissions direct to the relevant settings or setup screen.

**Components:** `AuthViewModel`, `AuthRepository` — and any other error sources identified in the audit

**FR-8.2 — FAQ / Help section** *(Functional, UI/UX)* — ⏸️ **provisional**

The system shall host a FAQ / Help section covering device setup (linking to Priority \#5), sync (linking to Priority \#3), streaks (linking to Priority \#7), XP and tokens, and sleep score.

> **Specification:** A dedicated FAQ / Help screen or section covers device setup (linking to Priority \#5), sync (linking to Priority \#3), streaks (linking to Priority \#7), XP and tokens, and sleep score.  
>   
> **Acceptance criteria**  
> 

> - FAQ topics: device setup, sync, streaks, XP and tokens, sleep score.  
> - Accessible from Settings or main navigation.  
> - Written in plain language suitable for Filipino college students.

**Components:** `SettingsFragment` or new `HelpFragment` / `FaqFragment` · `SettingsViewModel`

**FR-8.3 — Sleep quality score explanation** *(Functional, UI/UX)* — ⏸️ **provisional**

The system shall display an expandable "How your sleep score is calculated" panel on the Last Night card / sleep quality card, listing the three sub-scores, their weights (50% duration, 30% heart rate, 20% movement), and flagging explicitly when a sub-score was unavailable and its weight was redistributed.

> **Specification:** An expandable panel on the Last Night card / sleep quality card lists the three components, their weights, and flags explicitly when a sub-score was unavailable and its weight redistributed.  
>   
> **Acceptance criteria**  
> 

> - Card lists the three components: duration score, heart rate score, movement score.  
> - Card shows weights: 50% duration, 30% heart rate, 20% movement.  
> - Card flags explicitly when a sub-score was unavailable and its weight redistributed.  
> - Card appears on Last Night card / sleep quality card view.

**Components:** `AnalyticsDashboardFragment` · `AnalyticsViewModel` · `SleepQualityProcessingUseCase` · `BedtimeAdherenceCalculator`

---

### Ripple effects to carry into the SDD

- **Module 1 — Onboarding & Routine Configuration:** `OnboardingViewModel` reads/writes `draft_*` columns on every interaction; `UserProfileRepository.saveDraft()` gains `onboarding_step` persistence; `HealthConnectSetupFragment` reads/writes per-datum grant status.  
- **Module 4 — Routine Auditing & Analytics:** `AnalyticsViewModel` unaffected; `CompanionViewModel` unaffected.  
- **Schema:** `user_profiles` may need `onboarding_step` column if not already present as a separate write target (it may already exist in `user_profiles` from Module 1).  
- **Constraint to preserve:** Onboarding draft must never write to `sleep_records` or fabricate sleep data; it only affects routine configuration and Health Connect permission state.

---

### Decisions still open — 🔴

- **DC-11** — Should setup guide content be static in the app or server-delivered? (Affects FR-8.2 if Health Connect setup guide content needs server updates.)  
- **DC-10** — How should Noctra determine the user's watch brand? (Affects FR-5.1, which indirectly affects FR-8.1 if device-specific error messages are needed.)

---

### Honest scope note

Draft persistence is **device-local**; no cross-device sync of onboarding drafts. If a user starts onboarding on Phone A and opens Noctra on Phone B, draft state does not transfer. The draft is device-local via `user_profiles` (which is stored server-side via Supabase, keyed by `user_id`, so draft state **does** transfer across devices for the same user account — this is actually a feature, not a limitation: draft edits on Phone A are visible on Phone B immediately). No conflict resolution is implemented for concurrent draft edits on two devices simultaneously; last-write-wins via Supabase upsert.

---

## Priority 6 — Adjustable wind-down reminders and delivery verification

**Status:** not started

---

## Priority 7 — Streak rule transparency

**Status:** not started

*Settled context: testers most likely did not know the existing first-miss grace rule (option A — a communication defect, not a rule defect). Remains 🟠.*

---

## Priority 8 — Error clarity, self-service help, and sleep-score transparency

**Status:** not started

---

## Settled outside the priorities

- Priority 5 (Huawei setup) stays **🟠 Medium**.  
- Activities/outfits expansion stays **cut** from Section 4 — retained as backlog.