# Noctra — Design Changes & Requirements

Working document. Records what we agree on while working through the refactoring priorities in `Noctra Section 4 - Refactoring Priorities.md`.

Nothing here is applied to the SRS or SDD yet — this is the running record of decisions, to be used as input when those documents are revised.

**Status key:** 🟡 proposed, under discussion · 🟢 agreed · 🔴 blocked / needs input

---

## Priority 1 — Routine length flexibility

**Status:** 4 FRs final, **all with ACs** (FR-1.1 to FR-1.4) · ✅ no open decisions · ❌ FR-1.5 cut (no skip button)

### What the system does today

- `toggleActivity` is **capped at exactly three** activities; Continue stays disabled until three are selected (Activity Library — onboarding step 2 and the Edit Routine flow).
- Routine Sequencing Confirm is **enabled only when exactly three** activities are in the list.
- Activity durations are **read-only**, taken from `activity_library.default_duration_minutes` (5–15 min each).
- The routine window opens at `target bedtime − total duration` and closes 60 minutes after bedtime.
- No skip path exists anywhere in Module 2.

### Proposed changes

1. **Relax the activity count** — allow 1–3 instead of exactly 3. Banner becomes "Choose 1–3 activities"; Continue enables at ≥1; selecting a 4th deselects or shows "max reached" instead of silently doing nothing.
2. **Selectable activity durations** — a tappable duration control per row on the sequencing screen, offering a small set of options expressed in the activity's *natural unit* (cycles for breathing, muscle groups for PMR, stretches for stretching, minutes for the rest). Total duration display recalculates live. See FR-1.2 for the full option set.
3. **Quick Routine at run time** — "Short version tonight" alongside Begin Routine on the in-window Routine Home. Runs **every** saved activity at its shortest preset, in the saved order. Nothing is dropped and there is no time budget (DC-04, option B). No second routine to configure.
4. ~~**Skip / "Not tonight"**~~ — **cut.** No skip button. See the record further down.

### Functional requirements

**FR-1.1 — Relaxed activity count** *(Functional, Usability)* ✅ **final**

The system shall allow the user to select between one and three activities for their routine.

**In practice:** today you must pick exactly three activities — one or two is blocked. After this change, one, two or three all work, and tapping a fourth shows *"max reached"* instead of silently doing nothing.

> **How:** flip the `== 3` guards to `1..3` in `OnboardingViewModel.toggleActivity`, the Activity Library Continue guard, and the Routine Sequencing Confirm guard. `ActivityGridAdapter` must replace its current "block taps on unselected cards" behaviour with a visible "max reached" affordance. No data change — `activity_sequence` is a JSONB list.

**Acceptance criteria**
- With one activity selected, the Continue button is enabled.
- With three activities selected, tapping a fourth shows a visible "max reached" affordance rather than doing nothing silently.
- With three selected, deselecting one re-enables selection of another.
- Edit mode with an existing three-activity routine preloads correctly and can be reduced to one activity.
- Completing onboarding with a single activity saves an `activity_sequence` containing exactly one entry, and the routine executes as a single step.

**Components:** `ActivityLibraryFragment` (§1.2) · `ActivityGridAdapter` · `OnboardingViewModel.toggleActivity` · `RoutineSequencingFragment` Confirm guard · `RoutineSequencingAdapter`

**FR-1.2 — Selectable activity durations** *(Functional, Data/input/output)* ✅ **final**
The system shall let the user choose each activity step's duration from a set of content-appropriate options, and shall recompute the routine's total duration from those choices.

**In practice:** instead of typing minutes, you pick from a short list of sensible options per activity — Breathing offers ~1.5, ~3 or ~6 minutes. Change your picks and the routine's total time, the window it runs in, and the wind-down reminder all move to match.

> **Why presets rather than free editing — see closed concern DC-01.** Free minute-based editing conflicts with activities built from fixed content: stretching a 4-7-8 breathing cycle to fill an arbitrary duration breaks both the technique and the on-screen instruction. Content-anchored options remove the problem instead of managing it, and suit GO1's low-cognitive-load requirement.

**Input unit and options per activity:**

| Activity | Input unit | Options |
|---|---|---|
| Slow-Paced Breathing | cycles | Short 5 (~1.5 min) · Standard 10 (~3 min) · Long 20 (~6 min) |
| Progressive Muscle Relaxation | muscle groups | Quick 4 (~1 min) · Standard 8 (~2 min) · Long 12 (~3 min) |
| Bedtime Stretching | stretches | Quick 3 (~1.5 min) · Full 5 (~2.5 min) |
| Gratitude Journaling | minutes | 3 · 5 · 10 |
| Bedtime To-Do List | minutes | 3 · 5 · 10 |
| Reading | minutes | 10 · 15 · 25 |
| Warm Shower *(advisory — user leaves the app)* | minutes | 10 · 15 · 20 |
| White/Pink Noise | minutes, **capped at file length** | 5 · 10 · full track |
| Mindfulness | minutes, **capped at file length** | 5 · 10 · full track |
| Low-Stimulus Audio | minutes, **capped at file length** | 5 · 10 · full track |

> Implementation: today a step's duration is **not stored per step** — it is resolved from `activity_library.default_duration_minutes` when hydrating. Add the chosen option's **duration in seconds** to each `activity_sequence` JSONB entry (no migration required; JSONB). On read, a **missing key falls back to the library default** so existing routines keep working. `hydrateActivitySequence` must prefer the stored value; `getTotalDurationMinutes()` and `total_duration_minutes` recompute from entries. The sequencing row shows the option label **and** the derived minutes (e.g. `Breathing · Standard (3 min)`).

**Rounding rule — round the routine total UP.**
The routine window is `target bedtime − total duration`. Cycle-based options give inexact totals (10 cycles × 19 s = 3 min 10 s), so rounding down would open the window late and risk the routine running past bedtime. Rounding up opens it slightly early, which is always safe.

**Acceptance criteria**
- Opening the duration control for an activity shows only that activity's authored options — no free-text or numeric input is available.
- Selecting `Standard` for Breathing renders the sequencing row as `Breathing · Standard (3 min)`.
- A routine saved before this change (JSONB entry with no duration key) hydrates to the `activity_library.default_duration_minutes` value and behaves exactly as it does today.
- Changing a duration recalculates `total_duration_minutes`, and the routine window plus wind-down alarm move to match.
- A cycle-based option stores its value in **seconds**, and the window calculation rounds the total **up**.
- No audio option exceeds the media file's own length.
- No Stretching option falls below the minimum needed to fit all five stretches.

**Components:** `RoutineSequencingFragment` / `RoutineSequencingAdapter` · `OnboardingViewModel` · `RoutineRepository.parseActivitySequence` / `hydrateActivitySequence` / `getTotalDurationMinutes` · `activity_library` seed (option sets) · `NotificationPreferences.updateCachedSettings` · `WindDownNotificationScheduler`

**FR-1.3 — Window derives from total duration** *(Functional — verification only)* ✅ **final**

The system shall derive the routine window and the wind-down notification trigger from the routine's current total duration.

**In practice:** make your routine longer and the *"time to wind down"* reminder moves earlier to match. This already works — the requirement exists as a stated invariant so FR-1.2's duration changes cannot break it.

> Already true by design: window = `target bedtime − total duration`, and `saveEditedRoutine` → `updateCachedSettings(bedtime, durationMinutes)` → reschedule. Exists as a stated invariant that FR-1.2 must not break.

**Acceptance criteria**
- With total duration `T` and target bedtime `B`, the routine window opens at `B − T` and closes 60 minutes after `B`.
- Changing the routine's duration re-registers the wind-down alarm for the new `B − T`.
- The delivered notification deep-links to `RoutineStartFragment`.
- A same-day duration or bedtime change does not produce a second wind-down notification (one-per-app-day guard holds).
- The window correctly handles targets that cross midnight.

**Components:** `WindDownNotificationScheduler` (§2.6) · `WindDownNotificationReceiver` · `NotificationPreferences` · `RoutineWindowProvider`

**FR-1.4 — Quick Routine** *(Functional, Algorithm/method, Data)* ✅ **final**

The system shall offer a shortened execution path — **Quick** — that runs **every** activity in the saved routine, in the saved order, each at its **shortest available duration option**.

Before the session begins, the system shall show the selected activities and their total duration for confirmation.

**In practice:** a second button beside **Begin** on the routine home. Tap it and you get the same routine with every step at its quickest — `Breathing + Journaling + Reading` drops from ~30 min to **~14.5 min**. Nothing is removed. You see what you're about to do before starting, and you earn the **full** reward either way.

> **Selection rule — settled by DC-04 (Option B).** There is **no time budget** and **no activity is ever dropped.**
> `Breathing 10 → Journaling 5 → Reading 15` → Quick runs **all three**, each at its shortest preset (1.5 + 3 + 10 = **14.5 min**).
>
> **Rewards — settled by DC-02 (Option A).** Quick pays the **full** reward, identical to a normal routine: base 100 Dream Tokens × streak multiplier, with **no reduction anywhere**. It is a genuine completion; only the durations differ.
>
> **Pre-start confirmation.** The activities and total duration are shown before the session starts, so the substitution is never silent.
>
> **How:**
> - Second action beside Begin on the in-window Routine Home
> - `RoutineViewModel.setupSession` switches each step to its shortest preset — **no budget parameter**
> - `quick_mode` marker on `routine_sessions` so usage is measurable — **this one does need a migration**
> - The routine window is unchanged; Quick may start any time inside it
>
> **Record:** *Why no budget (DC-04):* an activity the user picked with care shouldn't be removed, and shortening every step already gives a fast path — a budget would add a rule without adding value. *Why full rewards (DC-02):* a reduced reward would penalise exactly the tired-night users Quick exists to retain, and GO1 measures sleep onset, not effort, so there is nothing to game. *Why confirm:* the user chose those durations for a reason. The earlier *"never truncate mid-execution"* caveat is now trivially true rather than a guard — under Option B nothing is dropped at all.

**Acceptance criteria**
- Quick is offered as a second action beside **Begin** on the in-window routine home, and is available any time inside the routine window.
- Tapping Quick runs **every** activity in the saved routine, in the saved order — nothing is dropped, merged, or reordered.
- Each activity runs at its **shortest available duration option**; no time budget is applied anywhere.
- With `Breathing 10 → Journaling 5 → Reading 15` saved, Quick runs all three at ~1.5 + 3 + 10 = **~14.5 minutes**.
- Before the session starts, the selected activities and their total duration are shown, and the user can cancel without starting.
- The total duration shown before starting matches the duration actually run.
- A Quick session earns the **full** reward — base 100 Dream Tokens × streak multiplier, with no reduction anywhere.
- A Quick session counts as a **genuine completion** for streak purposes, exactly as a normal routine does.
- Quick sessions are distinguishable from normal sessions in `routine_sessions`, so usage can be measured; normal sessions carry no such marker.
- Choosing Quick does **not** change the routine window or reschedule the wind-down alarm.
- Quick works with one, two or three activities (FR-1.1).
- **Begin behaves exactly as it does today** — choosing Quick changes nothing about the normal path.

**Components:** `RoutineHomeFragment` (in-window actions) · `RoutineViewModel.setupSession` · `routine_sessions` — the `quick_mode` migration · `activity_library` shortest presets (FR-1.2)

### ❌ Cut — the skip button (FR-1.5) is not being built

**What was proposed:** let the user record a deliberate skip for the night, stored as `SKIPPED`.

**Why it was cut:**

- **The complaint was that the routine was too long.** Skip does not make anything shorter — it removes the routine. Shortening already answers the complaint.
- **Users already have three ways to make a routine shorter:** pick fewer activities (FR-1.1), pick shorter durations (FR-1.2), or tap Quick (FR-1.4). The shortest possible routine is about **1.5 minutes**.
- **Only one tester asked for a skip**, and they asked for it together with the shortening features.
- **It would cost a lot to build** — a new status value, changes in many parts of the code, a new screen and confirmation box, plus a guard so the nightly audit does not overwrite it.
- **It would have behaved almost the same as the existing "missed" rule anyway**, so it would have added very little.

**What we rely on instead:** the existing **first-miss grace** — one free night per streak. That is the safety net.

⚠️ **Because skip is gone, telling users about that grace matters more than ever.** Testers did not know it existed. This raises the importance of **Priority 7**.

*Full record with reasoning: DC-03 in `Noctra Design Concerns.md`.*

### Decisions closed

- **DC-02 → FR-1.4** — Quick Routine earns **full** rewards, identical to a normal routine.
- **DC-04 → FR-1.4** — Quick runs **every** activity at its shortest preset. No budget, nothing dropped.
- **DC-03 → FR-1.5** — **cut.** No skip button. See the record above.

**No decisions remain open under Priority 1.**

### Ripple effects to carry into the SDD

- Module 1: `ActivityLibraryFragment` selection cap and banner; `RoutineSequencingFragment` row layout and Confirm guard; `OnboardingViewModel.toggleActivity`.
- Module 2: `RoutineHomeFragment` in-window actions — the Quick action.
- Module 4: **nothing changes for skip.** No `SKIPPED` status, no fifth completion-cell state, no new penalty branch, no overwrite guard.
- Note: `BedtimeAdherenceCalculator` is unaffected — it judges sleep onset against target bedtime, independent of whether the routine ran.
- ⚠️ **Priority 7 becomes more important.** The first-miss grace is now the only relief for a night the user could not do — and testers did not know it existed.

### Streak rule — no change needed

There is **no skip**, so there is nothing new to decide about the streak. The existing rule stays exactly as it is:

- **First missed night** — streak is kept, a warning is shown.
- **Second missed night in a row** — streak resets to zero.
- **No activity for 14 days** — streak resets to zero.

*Why DC-03 is no longer a decision: DC-03 in `Noctra Design Concerns.md`.*

### Correction to carry into Section 4

GO1's 75% is **not** routine completion. The SDD defines *Bedtime Adherence Rate* as the proportion of nights the user **falls asleep within 30 minutes of target bedtime**, measured from smartwatch data. Routine completion is the *intervention*; sleep onset is the *outcome*. Section 4 Priority 1 field 6 should be reworded accordingly — a too-long routine costs the mechanism that produces adherence, not the metric directly.

---

## Priority 2 — Session durability across backgrounding, restart, and update

**Status:** 5 FRs final (FR-2.1 to FR-2.5) · ✅ **no open decisions** — DC-05 closed (Option B), DC-06 closed (Option E)

**Source finding:** provisional F6 — "Active routine is not protected."
> "Updates shouldn't interrupt active routines or reset user progress." Another tester wants the timer to keep running when the app is in the background.

### What the system does today

`RoutinePersistenceHelper` (SharedPreferences `routine_persistence_prefs`) stores the **active session id, current step index, and last-activity timestamp**. The timers themselves live in `RoutineViewModel` as **in-memory countdowns**: a 60-minute session timer and the current activity timer.

`checkRecoveryState` — called once per process from `MainActivity.onResume` — classifies the cache's time gap into three buckets:

| Gap | Behaviour |
|---|---|
| < 5 minutes | Resume at the exact step |
| **5–60 minutes** | **Restart at the first activity** — discards the stored step index |
| > 60 minutes | Safety-net cleanup: cache cleared, session abandoned |

Two further timers overlap: the **60-minute session timer** (on expiry → cache cleared, session `Exited`) and an **8-hour morning cleanup** in `MainActivity.onResume`.

On the update side, `MainActivity.scheduleUpdateCheck()` fires a few seconds after launch on the main-graph route. `UpdateChecker` waits while *another dialog* is on screen (up to 30 seconds) but **does not check whether a routine session is active**; `UpdateFlowDialogFragment` can therefore present OFFER over an active session, and its PERMISSION state can prompt an install that terminates the process mid-routine.

### Proposed changes

1. *(DC-06 → option E)* Persist **in-session elapsed**, an **away-since** timestamp, and the **current step start** alongside the existing cache fields — so both timers survive process death.
2. *(DC-05 → option A)* Apply the **5–60 minute restart-at-activity-1** rule **uniformly on both process paths**, replacing the split where a surviving process silently kept the user's place.
3. *(DC-06 → option E)* Keep session and activity time **derived from persisted clock instants** rather than in-memory counters, so elapsed time on return is real.
4. **Gate the update check and the install prompt** on active-session state. *(The background download is not deferred — only the check and the install prompt matter.)*
5. Verify session state survives an APK update, backed by a regression test.

### Functional requirements

**FR-2.1 — Persist session timing state** *(Data/input/output, System architecture/design)* ✅ **final**

The system shall persist, alongside the existing session id, step index, and last-activity timestamp: **(a)** accumulated in-session elapsed time, **(b)** an away-since timestamp, and **(c)** the current step's start instant.

**In practice:** three extra saved values so that closing the app — or the phone killing it — doesn't lose your place or reset your clock. The timer picks up from where it was instead of starting over.

> **Why these three (DC-06, Option E):** E needs *in-session elapsed* and *away-since* rather than the session-start instant originally proposed. The **step start remains** — it is what lets the activity timer be reconstructed after a cold start instead of restarted.

**Acceptance criteria**
- Backgrounding the app writes the in-session elapsed accumulated so far and stamps away-since.
- Returning within 60 minutes clears away-since and resumes the in-session counter **from the stored value — never from 60**.
- Killing the process and relaunching reconstructs both timers from the persisted values and produces the same outcome as a surviving process.
- The step-start instant is written on every step advance and on resume.
- No field needed to decide an outcome exists only in memory.

**Components:** `RoutinePersistenceHelper` (§2.1) · `RoutineViewModel` timer ownership

**FR-2.2 — Resume behaviour on return** *(Functional, System process/workflow)* ✅ **final**

The system shall classify every return to an in-progress session by **continuous time away**, and shall behave identically whether or not the process survived — with one stated exception at the shortest gap.

**In practice:** come back to a routine you left and one of three things happens — **silently resume** where you were (under 5 minutes), **get asked** *"start fresh?"* with a reason (5–60 minutes), or **find it gone** and be told why on the routine home (over 60 minutes). The rule is the same whether your phone kept the app alive or killed it.

| Time away | Behaviour |
|---|---|
| **under 5 minutes** | Resume at the step the user left. **Silent if the process survived**; resume dialog if it was killed. |
| **5–60 minutes** | Resume dialog offering **Step 1 of N**, stating why. On acceptance, **restart at activity 1**. |
| **over 60 minutes** | The session has already been destroyed by the away timer (DC-06). **No dialog** — the user is told why on the routine home. |

> **The reason line — resolved by DC-05 → Option B.** The 5–60 dialog must state the consequence rather than implying a mid-sequence resume:
>
> > *"You were away a while, so the wind-down has cooled. Let's start fresh."*
>
> Today's dialog already renders *"Resume at Step 1 of N"* and *"Away for ~N min"* — so this adds the **reason**, not the restart. The restart itself already happens; what was missing was explaining it.

**Acceptance criteria**
- Gap under 5 minutes with a surviving process → no dialog; the session resumes at the exact step.
- Gap under 5 minutes after process death → the resume dialog appears and resumes at the exact step.
- Gap of 5–60 minutes on **either** path → the dialog shows *"Resume at Step 1 of N"* **plus the reason line**; accepting starts at activity 1.
- Gap of 60 minutes or more on **either** path → no resume dialog; the session is gone and an explanation is shown on the routine home.
- For any gap of 5 minutes or more, the behaviour is **identical regardless of process survival**.
- The dialog never offers a mid-sequence resume it will not honour.

**Components:** `RoutineViewModel.checkRecoveryState` (§2.1) · `ResumeRoutineDialogFragment` · `MainActivity.showResumeDialogIfNeeded`

**FR-2.3 — Elapsed time derived from persisted clocks** *(Functional)* ✅ **final**

The system shall derive session and activity elapsed time from **persisted clock instants** rather than in-memory countdowns, so that backgrounding, process death, and relaunch all yield the same elapsed values.

**In practice:** your timers are stored as real timestamps, not as a countdown held in memory. Background the app, get it killed, reopen it tomorrow — the numbers come out the same either way.

> **Two rules settled by DC-06 (Option E):**
> - **The in-session timer pauses while the app is backgrounded.** It accumulates only time actually spent inside the session — a session is capped at **60 minutes of real use**, not 60 minutes of wall-clock. *(Confirmed by the team: pause, not reset.)*
> - **The away timer runs while backgrounded and resets on return.**

**Acceptance criteria**
- Killing the process and relaunching after N minutes yields the same away duration as leaving the app backgrounded for N minutes.
- The in-session counter **does not advance** while the app is backgrounded.
- Backgrounding, returning, and backgrounding again does **not** restore the in-session counter to 60 — it resumes from the accumulated value.
- The away counter starts at backgrounding and resets on return.
- The session is destroyed when **either** counter reaches 60 minutes.

**Components:** `RoutineViewModel` timer ownership (§2.1) · `RoutinePersistenceHelper` field set

**Record:** this requirement's original justification was the tester line *"keep the timer running when the app is in the background,"* which the team has since **disregarded**. It stands anyway — **E's away timer cannot exist without persisted clock instants**, and an in-memory countdown dies with the process, which is the very defect E fixes.

**FR-2.4 — Update prompts deferred while a routine session is actively running** *(System process/workflow, System architecture/design)* ✅ **final**

The system shall not present an update check, an update offer, or an install prompt while a routine session is actively running. Deferral ends when the user gets out of the session by any of:

1. **completing** the session, or
2. **terminating the application**, or
3. **being away long enough that the resume dialog is offered**

**In practice:** if an update is ready while you're winding down, it waits. You never get an install prompt mid-routine — it appears once you've finished, closed the app, or been away long enough that the resume dialog has taken over.

> **What "actively running" means:** the session has started and the user is engaged with it — timers counting, activities advancing. It stops being active on completion, on process death, or when the user's absence suspends it to the point where recovery offers the resume dialog.
>
> **If the user resumes** from the resume dialog, deferral applies again from that moment.
>
> **Precedence — settled:** the **resume dialog wins.** If an update check or install prompt becomes due while the resume dialog is on screen, it waits until that dialog is dismissed — it never stacks on top. This mirrors the rule that already runs the other way (starting a routine over an update dialog dismisses the update).
>
> So the full sequence on return from a killed session is: resume dialog appears → deferral is released → update waits for the dismissal → update proceeds.
>
> **Scope note:** this covers only the **check** and the **PERMISSION (install) state**. The `DownloadManager` transfer itself is *not* deferred — a background download harms nothing, and only the install prompt terminates the process.
>
> **Condition 3's threshold — settled by DC-06 (Option E): 60 minutes of continuous absence.** Under that, the resume dialog is offered for any gap under 60 minutes; beyond it the away timer has already destroyed the session, so no dialog appears and deferral ends because `hasActiveSession()` is false.
>
> Implementation: `MainActivity.scheduleUpdateCheck()` gates on `RoutinePersistenceHelper.hasActiveSession()`; `UpdateFlowDialogFragment` barred from **OFFER** and **PERMISSION** while a session is active.
> ⚠️ **Architectural coupling:** `UpdateChecker` (§2.7) now depends on routine persistence state (§2.1). This is a genuine SDD structure change, not only a code change.

**Acceptance criteria**
- With a session actively running, when the scheduled update check fires, no network request for releases is made and no dialog appears.
- With a session actively running, an already-downloaded update reaching the `PERMISSION` state does not show the install prompt.
- The prompt stays withheld until the session completes, the application is terminated, or the user's absence triggers the resume dialog.
- With no session active, update checking behaves exactly as it does today — no regression.
- After the deferral clears, the update check resumes and the update can proceed normally.
- Starting a routine while an update dialog is on screen dismisses or defers the dialog rather than stacking on top of it.
- With the resume dialog on screen, an update check or install prompt waits until that dialog is dismissed — the two never stack.
- Resuming a session from the resume dialog puts the deferral back in force.

**Components:** `MainActivity.scheduleUpdateCheck()` · `UpdateChecker` (§2.7) · `UpdateFlowDialogFragment` · `RoutinePersistenceHelper` (§2.1) · `ResumeRoutineDialogFragment`

**Record:** this wording previously ended *"or the routine window closes"* — DC-06 option B's language. FR-2.4 no longer presumes any particular bound; the 60-minute threshold above replaced it. ⚠️ **Architecturally, `UpdateChecker` (§2.7) now depends on routine persistence state (§2.1) — a genuine SDD structure change, not only a code change.**

**FR-2.5 — Session state survives an update install** *(Data/input/output, verification)* ✅ **final**

The resume cache and the `routine_sessions` row shall survive an application update.

**In practice:** install an update mid-routine and nothing is lost — reopen the app and you're offered the same session, exactly where you left it. This should already hold; it is written as a **regression test**, not as new machinery.

> SharedPreferences and Supabase both persist across an APK install, so this should already hold; the exposure is first-post-update launch logic clearing state.

**Acceptance criteria**
- A session in progress when an APK update is installed relaunches with all resume-cache fields intact and the resume dialog offering the session.
- A `routine_sessions` row that was `PENDING` before the update is still `PENDING` after it.
- First launch after an update does not re-route a fully onboarded user to onboarding, and does not clear their cache.
- An automated regression test exists covering update-install during an active session.

**Components:** `RoutinePersistenceHelper` · `MainActivity` cold-start routing · `RoutineSessionRepository` · `UpdateInstaller` / `UpdateFlowDialogFragment`

### Ripple effects to carry into the SDD

- **§2.1 Module 2:** `checkRecoveryState` bucket logic changes shape — the 5–60 rule now applies **on both process paths** rather than only after process death, and a gap of 60 minutes or more is handled by the new away timer rather than by the in-memory session timer. `RoutineViewModel` moves from **two in-memory countdowns to two persisted clocks**. `RoutinePersistenceHelper` gains **three fields**: in-session elapsed, away-since, and step-start instant.
- **§2.1 Module 2:** `ResumeRoutineDialogFragment` gains the **reason line** on the 5–60 dialog.
- **§2.7 Update mechanism:** `UpdateChecker` gating, `UpdateFlowDialogFragment` state machine — **new dependency on §2.1**.
- **§2.2 Module 2:** `MainActivity` resume dialog and 8-hour morning cleanup.
- **Module 4:** **confirmed unchanged.** DC-05 settled on Option B, so `routine_sessions` status semantics are untouched — no `interrupted` flag, no fourth status, no new cell rendering in §4.1.

### Decisions — ✅ all closed

- **DC-06 → FR-2.1, FR-2.2, FR-2.3** — 🟢 **closed (Option E: the team's two-timer design).** An **in-session** 60-minute timer that **pauses while backgrounded** and an **away** 60-minute timer that runs while backgrounded and resets on return; **both persisted**, so either expiring destroys the session. Option B (routine window close) was **struck** — the window governs *opening*, never closing, and its only hook was an FR-2.4 phrase that has since been removed.
  - *Justification:* the concern's original premise — "three clocks conflict" — was **overstated on the team's own correction**: the session timer is in-memory and the cache-gap check runs only after process death, so they take turns rather than race. And #1 and #2 are one rule with two delivery mechanisms, not two rules — both call `onSafetyNetExpired()`, and `lastActivity` can never precede session start. **The real defect was that the outcome depended on whether Android killed the process.** Persisting both timers removes that.
  - *Rejected:* **A** (the conflict was already disproved), **C** (superseded), **D** (drops the ceiling on session length — nothing would stop an actively-used session running for hours).
- **DC-05 → FR-2.2** — 🟢 **closed (Option B: chain, but explained).** A gap of **5–60 minutes restarts at activity 1**, now **on both paths**, with the dialog stating why. Under 5 minutes resumes at the exact step (silent if the process survived, dialog if killed). 60 minutes or more destroys the session.
  - *Justification:* **no tester feedback asked for the checklist behaviour**, and the "wind-down must be contiguous" argument was already flagged inside this concern as *an inference made during analysis, not feedback.* Choosing consistency over the surviving process's accidental convenience was accepted as a real cost — that path loses a free resume it gets today. The reason line addresses the original concern that a silent restart reads as a defect.
  - *Rejected:* **C (checklist)** — would make a fragmented routine count as a full completion, weakening GO3's completion-vs-non-completion contrast. **A (silent restart)** — superseded by B, which differs only by one line of copy.
  - *Finding note:* the tester line *"keep the timer running in the background"* was **disregarded by the team**. Priority 2's remaining work is therefore driven by internal consistency rather than by that request.

---

## Priority 3 — Sleep data sync visibility and reliability

**Status:** 3 final with ACs (FR-3.1, FR-3.2, FR-3.5) · ✅ no open decisions — DC-07 closed (Option B) · ✍️ wording fixed by **DC-12 → Gadgetbridge** · ❌ FR-3.3 cut · ❌ FR-3.4 dissolved into FR-3.1 · ❌ **FR-3.6 cut** (banner unnecessary — the Progress dashboard already shows the outcome)

**Source finding:** provisional F3 — "Sleep data is slow to sync or does not show up."
> "I have to open and close the app to see if the data has synced." One tester had the right permissions but saw no data at first. It showed up later on its own, so we think it was a sync delay.

### What the system does today

Sleep data originates in the vendor watch app and reaches Noctra only through Health Connect — **a platform constraint Noctra cannot remove.** Noctra never pulls data that isn't already in Health Connect.

Four sync triggers exist:

| Trigger | When | Behaviour |
|---|---|---|
| `MorningSyncWorker` | Daily 9:00 AM | Provisional sync; writes with `is_partial_data = true` |
| `SleepFinalizationWorker` | Daily 5:00 PM | Re-syncs and clears the partial flag (after the 4:00 PM anchor close) |
| Inline first-open sync | Companion tab, first open of the day | Gated on the recap flag and journey-start stamp |
| Reconciliation audit | Companion tab open | Refreshes trailing 14 days where a row is missing or partial |

`SleepSyncManager.syncSessionDate` **already returns a sealed `SyncResult` with five values:**

`Synced` · `NoData` · `PermissionDenied` · `HealthConnectUnavailable` · `Failed`

**None of this is shown to the user.** `PermissionDenied` is explicitly *"a quiet no-op that callers never retry"*; `NoData` writes nothing (by design — no empty rows are ever fabricated); only `Failed` returns retry to WorkManager. Everything else completes silently and is written to `app_log` for the admin feed.

The Progress dashboard and Last Night panel show an honest no-data branch, but **a no-data branch looks identical whether data is still in transit or was never captured.** The only retry affordances in the app are generic offline/connectivity placeholders.

### Proposed changes

1. Surface the existing `SyncResult` on the Progress dashboard and the morning recap — **together with what the user should do about it, shown with the outcome and never gated behind a tap.**
2. Add an on-demand sync action that re-runs the check and refreshes the display — state **and** remedy.

> Two of the originally proposed changes were **cut during review, both for the same underlying reason:** *the wake-up anchor window does not change what the user should do, so it must not change what we tell them.*
>
> - **Distinguish "not yet available" from "not captured"** → ❌ **cut (FR-3.3).** The window is not a deadline — the reconciliation audit re-pulls a rowless night for fourteen days — and `NoData` can never support *"not captured"* in the first place.
> - **A separate vendor-app prompt** → ❌ **dissolved (FR-3.4).** Its content survives as a clause inside FR-3.1's single `NoData` message; only its existence as a standalone FR goes.
>
> Full reasoning for both is in the Decisions section below.

### Functional requirements

**FR-3.1 — Surface the sync outcome together with its remedy** *(Functional, Usability, Data/input/output)* ✅ **final**

The system shall display the most recent sync outcome for a session date — `Synced`, `NoData`, `PermissionDenied`, `HealthConnectUnavailable`, or `Failed` — **together with what the user should do about it.**

The remedy shall be **shown with the outcome, never gated behind a tap.**

**In practice:** open the Progress dashboard and you see either *"Synced at 9:04 AM"* or *"No sleep data found… Open Gadgetbridge to sync"* with a button that actually helps. You never have to tap Sync just to find out what the fix is.

> **How:** **no new data structure is required** — `SyncResult` already carries exactly these five states. The change is presentation: surface it on the Progress dashboard and the morning recap rather than only writing it to `app_log`.
>
> **Why the remedy travels with the outcome:** a sync has already run by the time any of these screens renders — the inline first-open sync on app open, plus the 9:00 AM and 5:00 PM workers. The outcome is already known, and so is its fix. Asking the user to tap Sync to reveal the fix means performing an action that, for three of the five outcomes, **cannot change the result.**
>
> **The rule: if tapping Sync cannot fix it, the fix is shown with the state.**
>
> | Outcome | Shown with the state | Why |
> |---|---|---|
> | `Synced` | timestamp of when | — |
> | `Failed` | **Retry** button | retry *is* the fix — the button is the remedy |
> | `NoData` | the message below + **Sync** control | retry cannot create data Health Connect doesn't hold |
> | `PermissionDenied` | **Open Health Connect settings** button | retry cannot grant a permission |
> | `HealthConnectUnavailable` | **Install Health Connect** button, or the unsupported-device message | retry cannot install a module |
>
> **The `NoData` message — one string, no wake-up-window branching:**
>
> ```
> No sleep data found for last night. Sleep score and XP aren't available yet.
> Open Gadgetbridge to sync. Still nothing? Troubleshooting guide
> ```
>
> It carries three things at once: what is unavailable (FR-4.3), what to do about it (the former FR-3.4), and where to go deeper (the help-center article).
>
> **Rule: one message, no time-of-day branching.** The wake-up anchor window marks only that *the morning provisional pass has run*. It is **not** a deadline — with no row written, the reconciliation audit keeps re-pulling that night for **fourteen days**, and attribution depends on when the **session ended**, not when the data arrived. So the correct action is identical at 10 AM, at 6 PM, and a week later: *open Gadgetbridge*. **A message that doesn't change what the user should do has no reason to change.**
>
> **Constraint:** surfacing must **not** change failure behaviour. Every outcome stays non-fatal to the surrounding flow; a visible failure must never block the dashboard or the recap.

**Acceptance criteria**
- When the most recent sync returned `Synced`, the dashboard shows a synced state together with a timestamp of when.
- Each of `NoData`, `PermissionDenied`, `HealthConnectUnavailable`, and `Failed` renders as a state visually distinct from the other four.
- **For `NoData`, `PermissionDenied`, and `HealthConnectUnavailable`, the remedy is visible without the user tapping Sync.**
- **The `NoData` message states all three parts — unavailability, the action that fixes it (open Gadgetbridge), and the troubleshooting link — as one string.**
- **The `NoData` message has a single wording at all times of day; it does not vary with the wake-up anchor window.**
- The remedy renders identically on the Progress dashboard and on the morning recap.
- After any failure, the dashboard and the morning recap still render fully — no blank screen, no crash, no blocked content.
- Before any sync has run, an initial "not yet synced" state appears rather than an empty area.
- When the outcome changes (e.g. `NoData` → `Synced`), the display updates on the next resume without requiring an app restart.

**Components:** `AnalyticsDashboardFragment` / `AnalyticsViewModel` (§4.1) · morning recap host in `CompanionFragment` / `CompanionViewModel` (§2.2) · `SleepSyncManager.SyncResult` (§3.1) · shared sync-state view

**FR-3.2 — On-demand sync** *(Functional, System process/workflow)* ✅ **final**
The system shall let the user trigger a sync for a specific session date, and shall refresh the displayed outcome — state **and** remedy — when it returns.

**In practice:** a **Sync** button on the Progress dashboard and on the morning recap. Tap it and the screen updates with the new result and its fix — no app restart, and two quick taps never fire two syncs.

> **FR-3.2's jobs:**
> - the **Sync** control itself, on both surfaces
> - re-running the sync and refreshing the display with the new outcome and its remedy
> - `Failed` → the retry affordance. Retry directly addresses a failed *read*, so this is the one outcome where tapping genuinely **is** the fix
> - `Synced` → refresh the displayed data immediately
> - **one sync in flight** — two rapid taps must not produce a duplicate request or a duplicate upsert
>
> ⚠️ A Retry button that silently returns `PermissionDenied` and does nothing would be **worse than having no button at all.** With the remedy shown alongside the state, the user can see *before* tapping that retry will not help — which is precisely why the remedy moved to FR-3.1.

**Acceptance criteria**
- Tapping Sync starts exactly one sync; two rapid taps result in only one in flight — no duplicate request, no duplicate upsert.
- After a tap returns a new outcome, the display — state **and** remedy — updates without an app restart.
- Receiving `Failed` offers retry, and a further failure neither crashes nor blocks the screen.
- Receiving `Synced` refreshes the displayed data immediately.
- The Sync control renders identically on the Progress dashboard and the morning recap popup.
- No outcome is a silent no-op: every state carries a visible remedy per FR-3.1.

**Components:** `SleepSyncManager.syncSessionDate` (§3.1) · `HealthConnectPermissionHelper` (§1.3) · the sync control on the dashboard and morning recap

**Record:** the per-outcome remedy moved to FR-3.1. Because a sync has already run on app open, the outcome and its fix are both known before the user taps anything — so FR-3.2 no longer *reveals* the remedy, it **re-runs the check** and the display updates.

### ❌ Cut — FR-3.3 is not a requirement

**What it said:** distinguish *"not yet available"* from *"not captured"* using the wake-up anchor window — *"waiting"* while the window is open, *"No sleep recorded for this night"* once it closes — plus label a morning reading provisional until finalization.

**Why it's not a requirement:**

1. **It could never assert what it claimed.** `NoData` means exactly one thing: *Health Connect holds no row.* It cannot say why. After the deadline the causes are still *watch never recorded*, *Gadgetbridge never synced*, and *Gadgetbridge can't write to Health Connect* — indistinguishable from one another. *"No sleep recorded"* asserted something Noctra does not know, and guessed the **less likely** of the two main causes, since the source finding was about sync friction.
2. **The window is not a deadline.** It marks only that the morning provisional pass has run. With no row written, the reconciliation audit keeps re-pulling that night for **fourteen days**, and attribution turns on when the **session ended** — not when the data arrived. So data arriving at 6 PM is still credited to the correct night. The two branches were built on a premise that does not hold.
3. **The distinction never changed the correct action.** At 10 AM, at 6 PM, and a week later the answer is the same: *open Gadgetbridge.* A message that does not change what the user should do has no reason to change.

**What covers the ground instead:**
- **FR-3.1** — one `NoData` message at all times of day, carrying unavailability, the health-app action, and the troubleshooting link
- **FR-3.1's single wording** removes the branch, the contradictory states, and the two strings that had to be kept in sync

**The provisional-label remnant, dropped separately:** `is_partial_data` survives as an **internal** flag — it is read in exactly one place, `ReconciliationAuditUseCase`, to decide whether to re-pull. No Fragment, ViewModel, or layout has ever surfaced it. It is kept as a cut because it has **no finding behind it** (Priority 3's source is *"I have to open and close the app to see if the data has synced"* — about `NoData`, never about provisional scores), **no SMART objective that reads score precision**, and **no consumer**: XP is frozen at first computation, so a later score change never reprices the night. If provisional labelling is ever wanted, it is a one-line addition to FR-3.1, decided on its own merits rather than used to keep an FR alive.

*Context: the tester ambiguity this addressed is recorded in Priority 3's source finding above.*

### ❌ Dissolved — FR-3.4 is not a separate requirement

**What it said:** a plain text prompt beneath the sync state — *"open your watch's health app to sync"* — shown only for `NoData`, worded differently depending on the wake-up anchor window, with no launch button and no package query.

**Why it's not a requirement:** **its content survives; its existence does not.** The action it carried is now a clause inside FR-3.1's single `NoData` message:

```
No sleep data found for last night. Sleep score and XP aren't available yet.
Open Gadgetbridge to sync. Still nothing? Troubleshooting guide
```

Everything that made FR-3.4 a separate FR is gone with it:

| What FR-3.4 carried | Where it went |
|---|---|
| *"open your watch's health app"* action | a clause in FR-3.1's `NoData` message |
| window-keyed wording (two variants) | **dropped** — one wording at all times (see the cut of FR-3.3) |
| *"shown only for `NoData`, never for `PermissionDenied` or `HealthConnectUnavailable`"* | **replaced by FR-3.1's general rule** — *if tapping Sync cannot fix it, the fix is shown with the state* |
| plain text, no launch button, no package query | **preserved as a constraint on FR-3.1's message** |
| *"presented alongside the manual sync action rather than instead of it"* | **preserved** — FR-3.1 shows message and Sync control together |

**The one thing genuinely gained:** FR-3.4's exclusion of `PermissionDenied` and `HealthConnectUnavailable` was an inconsistency. Those two outcomes had their remedy hidden behind a tap that cannot help — permission was already denied, the module already missing, so re-reading returns the same result. FR-3.1's rule closes that hole for all three at once.

**The no-launch-button decision stands** and is now a property of the message rather than of its own FR: the text never queries installed packages, never starts another application, and has no fallback path because it has nothing to fall back from. **DC-12 has since chosen Gadgetbridge, so the wording is settled: *"open Gadgetbridge to sync."***

*Context: DC-12 in `Noctra Design Concerns.md` is now ✅ decided (Option B, Gadgetbridge) — this wording is final, not conditional.*

**FR-3.5 — Morning prompt to open Gadgetbridge** *(Functional, Notification)* ✅ **final**

The system shall post a morning notification prompting the user to open **Gadgetbridge** to complete the sync, delivered **only when sleep data for the most recent night is missing** — never on a night where the sync already succeeded.

**In practice:** on a morning when last night's data didn't arrive, you get one short notification — *"No sleep data yet — open Gadgetbridge to sync."* On a normal morning you get nothing.

> **Naming — settled by DC-12 (Option B):** the app the user must open is **Gadgetbridge**, not a watch maker's app. This wording appears on both sync surfaces — FR-3.1's `NoData` message and this notification — and the two never disagree.
>
> **Delivery — resolved by DC-07, Option B: a real notification, not in-app only.**
> It goes out on the existing **morning sleep-score channel**, which is already registered at application startup, and `POST_NOTIFICATIONS` is already requested after onboarding — so **no new permission work**.
>
> **Why a notification rather than in-app only:** the one action that unblocks sync is the user opening Gadgetbridge, and an in-app message can only reach someone who has already opened Noctra. This is the only surface that reaches a user who hasn't.
>
> **Safeguards:**
> - **Short.** One line and an action, not a report.
> - **Conditional.** Sent only when data is actually missing — this is a signal about a real problem, not a daily nag.
> - **Shared, not duplicated.** The channel and trigger are configured **once** and shared with the setup instruction screen (FR-5.5). Priority 5 builds no notification of its own.
>
> **Relationship to the in-app surfaces:** not an alternative to them. FR-3.1's dashboard and morning-recap messages cover a user who opened Noctra; this covers one who hasn't. Both now exist and never disagree about the state. *(FR-3.6's banner was cut — see below — so these are the only two.)*
>
> **Held back:** a dedicated sync status screen (DC-07 option C) until testing shows in-app + notification are insufficient.

**Acceptance criteria**
- With sleep data missing for the most recent night, a morning notification is posted on the existing morning channel.
- With sleep data present for the most recent night, **no** notification is posted.
- The notification posts only after `POST_NOTIFICATIONS` has been granted; with permission denied it is silently withheld and no crash or error results.
- The notification prompts the user to **open Gadgetbridge** — it does not attempt to sync in the background.
- The notification's channel and trigger are configured once and shared with the setup instruction screen; that screen does not configure a second, separate one.
- The state it announces matches FR-3.1's sync outcome and message exactly — the notification, the dashboard, and the recap never disagree.
- With no notification permission granted, the in-app surface (FR-3.1) still functions exactly as before.

**Components:** `WindDownNotificationScheduler` pattern on the morning channel (§2.6) · `SleepSyncManager.SyncResult` (§3.1) · the missing-data condition shared with FR-3.1 · shared config with FR-5.5

### ❌ Cut — FR-3.6 (persistent sync-status banner) is not being built

**What it said:** a persistent strip on the main tab surfaces while last night's data is missing, carrying FR-3.1's message verbatim — dismissible for the day, never rendered over an active routine.

**Why it's cut — the banner's only audience is the one group that doesn't need it:**

| | |
|---|---|
| **Who would act on it?** | Someone who wants last night's sleep data |
| **Where do they already look?** | The Progress dashboard — which shows FR-3.1's state **and** its remedy |
| **So the banner either…** | …talks to someone who **already knows** (redundant), **or** …to someone who **isn't looking**, because they don't care (pointless) |

It is a reminder aimed at precisely the one group that doesn't need reminding. The original framing — *"the user who never navigates to Progress"* — quietly assumes that user **wants** to know. If they wanted to know, they would be on Progress.

**What already covers the ground, without it:**
- **FR-3.5** morning notification — reaches a user who has **not opened Noctra at all**
- **FR-3.1 on the morning recap** — reaches a user who opened Noctra that morning, on the **default tab, every morning**
- **FR-3.1 on the Progress dashboard** — reaches anyone deliberately checking

That is three surfaces; the banner would have been the fourth.

**On the tester's complaint:** *"I have to open and close the app to see if the data has synced"* is solved by the **notification** (you do not have to open the app) and by **the state being on the dashboard** when you do. The banner was an inference *from* that complaint, not the complaint itself.

**Cost accepted:** a user who dismissed the morning recap, denied notification permission, and never opens Progress will not learn their data is missing. They were, however, already told once — on the default tab, that morning.

**Removed from the build:** the shared banner view at the `main_graph` host, its active-session gate (`RoutinePersistenceHelper`), and the dismiss-for-today state. ⚠️ **This deletes one of the five known starter tasks.**

*Related:* the tap-through question (nothing / Health Connect settings / help article) **dies with this FR** — there is no banner to tap.

### Ripple effects to carry into the SDD

- **§3.1 Module 3:** `SleepSyncManager.SyncResult` becomes user-visible; the `PermissionDenied` quiet-no-op becomes a **remedy shown with the state** (FR-3.1) rather than a branch reached only after a tap.
- **§4.1 Module 4:** Last Night panel and the thirty-day trend placeholder gain a sync-state line **that also carries the remedy**.
- **§2.2 Module 2:** morning recap carries the sync state **and its remedy as one message**; `CompanionViewModel` inline sync result is no longer discarded.
- **§2.6 Background processing:** new notification delivery path on the existing morning channel — **confirmed by DC-07**. Conditional on missing data only, and configured once for sharing with FR-5.5.
- **`main_graph` host:** ~~a shared persistent banner surface (FR-3.6), gated so it never renders over an active routine session~~ — **nothing new here.** FR-3.6 was cut, so no banner view is added at the host and no active-session gate is needed for one.
- **Constraint to preserve:** no empty `sleep_records` rows are ever fabricated, and every sync outcome remains non-fatal.

### Decisions — ✅ all closed

- **FR-3.6 → ❌ cut.** *Justification:* the banner's only useful audience is people who care about last night's sleep — and those are exactly the people who open the Progress dashboard, where FR-3.1 already shows the state **and** the remedy. So the banner either talks to someone who already knows (redundant) or to someone who isn't looking because they don't care (pointless): **a reminder aimed at the one group that doesn't need reminding.** Three other surfaces already cover the ground — FR-3.5's notification (hasn't opened the app), FR-3.1 on the morning recap (opened it that morning, default tab), and FR-3.1 on the dashboard (deliberately checking). The tester's *"open and close to check"* complaint is solved by the notification and by the dashboard state, not by a banner; the banner was an inference from that complaint rather than the complaint itself. *Cost accepted:* a user who dismissed the recap, denied notification permission, and never opens Progress won't be told — but they were already told once, that morning, on the default tab. *Also removed:* the tap-through question, which died with the FR, and one of the five known starter tasks.
- **DC-07 → FR-3.5** — in-app surfaces **plus** a morning notification, sent only when data is missing. No dedicated status screen yet (held for testing).

**Settled in discussion (recorded here because they changed the shape of Priority 3):**

- **FR-3.1 now carries the remedy with the outcome.** *Justification:* a sync has already run by the time any sync surface renders — the inline first-open sync on app open, plus the 9:00 AM and 5:00 PM workers — so the outcome **and** its fix are both already known. Requiring a tap to reveal the fix asked the user to perform an action that, for `NoData`, `PermissionDenied`, and `HealthConnectUnavailable`, **cannot change the result**: data isn't in Health Connect, the permission is already denied, the module is already missing. The rule that replaces it is *if tapping Sync cannot fix it, the fix is shown with the state.* This also closed a real asymmetry — `NoData` had a visible remedy while the other two did not, despite being *more* certainly unfixable by retry.
- **FR-3.3 → ❌ cut.** *Justification:* its window branch rested on a premise that does not hold. The wake-up anchor window marks only that the morning provisional pass ran — it is **not** a deadline. With no row written, the reconciliation audit re-pulls that night for **fourteen days**, and attribution depends on when the **session ended**, not when data arrived. So the correct action is identical at 10 AM, at 6 PM, and a week later, and a message that does not change what the user should do has no reason to change. Separately, `NoData` can never support *"No sleep recorded"* — it means only *Health Connect holds no row*, and the cause is unknowable from Noctra. Its provisional-label remnant was dropped for having no finding, no SMART objective, and no consumer (XP is frozen at first computation).
- **FR-3.4 → ❌ dissolved into FR-3.1.** *Justification:* its content — *"open your watch's health app"* — survives as a clause in FR-3.1's single `NoData` message; only its existence as a separate FR goes. The window-keyed wording fell with FR-3.3. What was **gained** is that FR-3.4's explicit exclusion of `PermissionDenied` and `HealthConnectUnavailable` was the inconsistency itself — those two had their fix hidden behind a useless tap. FR-3.1's general rule fixes all three at once. The **no-launch-button** decision is preserved as a constraint on FR-3.1's message: no package query, no starting another application, no fallback path.
- **One `NoData` string, no wake-up-window branching.** *Justification:* same reasoning as the FR-3.3 cut — the window changes no action, so it changes no wording. The string also absorbs FR-4.3's unavailability statement, so state, remedy, and deeper help render as one block rather than two messages that could appear to contradict each other.

### Honest scope note

Noctra **cannot** make the watch sync, and cannot pull data that Health Connect doesn't yet hold. This priority converts an invisible failure into a recoverable one — it does not remove the underlying platform constraint. Expectation-setting for Section 4's "expected improvement" wording should reflect that.

---

## Priority 4 — Watch-wear friction and graceful operation without sleep data

**Status:** 3 FRs final with ACs (FR-4.1, FR-4.3, FR-4.4) · ✅ no open decisions — DC-13 closed (B) · ⚪ DC-08, DC-09 withdrawn as irrelevant · ❌ FR-4.2 removed (describes existing behaviour) · ❌ FR-4.5 cut

**Source finding:** provisional F1 — *"Wearing the watch to sleep is uncomfortable."*
> *"Sleeping with a watch is kinda uncomfortable, but if I put it on too loosely my sleep won't record."* **6 of 15 testers** said the watch is the main thing that could stop them using Noctra every night.

### What the system does today

Three verified facts, and the third is the important one.

**1. There is no band-fit guidance anywhere in the app.** The tester's own words describe a requirement the system depends on and never communicates: band fit directly determines whether Health Connect receives anything at all.

**2. There is already a supported way to skip Health Connect.** `SkipHealthBottomSheet` exists on both the screen that replaces `HealthEducationFragment` and `HealthGrantFragment`. But skipping is defined only as *navigation* — it advances the onboarding flow. **Nothing defines what the app does afterwards for a user who skipped.** No degraded mode, no message, no accounting.

> ⚠️ **Superseded by the Priority 5 restructure:** skip is now **removed from both health screens** — `HealthGrantFragment` (with its warning popup) and the instruction screen (FR-5.2). **The headline above is no longer true of the planned design:** there will be no in-app way to skip health setup at all. What does remain true is that **the OS permission can still be refused** — that is the only way to end up without Health Connect, and it is a system-level choice Noctra does not override. The gap described above still matters for exactly that case: nothing defines what the app does afterwards for a user who refused.

**3. The system already degrades — silently.**

| Continues without sleep data | Does not work without sleep data |
|---|---|
| Routine execution | Sleep score (no record → no composite) |
| Dream Tokens (100 base × streak multiplier) | **Sleep XP — `xp_accrued` is written only on a sleep record** |
| Streak (chain rule reads only `routine_sessions`) | **Companion evolution (drives on total XP)** |
| Sleep Shop purchases (spend tokens) | Sleep-side insights (comparison needs scores) |
| Bedtime adherence — `NO_DATA` band already exists | **Morning recap — emitted only when a record exists** |
| Profile, social, leaderboard | |

The critical line from the design: **the routine pays no XP, because mornings pay XP by sleep tier.** XP tiers are `+160` at a composite of 75+, `+80` at 50–74, and `−100` below 50.

So a user who never wears a watch earns tokens forever and XP never — **their companion cannot evolve at any pace.** That is the silent cliff. The system doesn't refuse them; it just quietly stops one of its core reward loops with no explanation.

### Proposed changes

1. Band-fit guidance at the two places health setup happens.
2. An explicit, *visible* degraded mode: say what is unavailable tonight instead of showing nothing.
3. Keep analytics honest — `NO_DATA` stays `NO_DATA`, never coerced.
4. Account for users who don't wear a watch at all, so GO2's capture measurement stays interpretable.

### Functional requirements

**FR-4.1 — Band-fit guidance** *(Usability)* ✅ **final**

The system shall state the band-fit requirement at each point where health tracking is set up or configured: snug against the wrist, not tight, with the explicit consequence that a loose band produces no data.

**In practice:** wherever you set up health tracking, you're told *"wear it snug — not tight. A band worn too loosely may record nothing."* The consequence is stated, not just the instruction.

> **Placement — the two surfaces that already explain Health Connect:**
> - **Setup instruction screen** (onboarding **step 4**, shown after the permission grant; see FR-5.2)
> - **Health settings screen** (`HealthSettingsFragment` — currently renders sleep / heart rate / sleep-stage badges and the Open Health Connect Settings action)
>
> Content must state the **consequence**, not just the action: *snug against the wrist, not tight. A band worn too loosely may record nothing.* The tester's complaint was precisely that the trade-off was invisible.
>
> Documentation only — no state, no schema, no logic change.

**Acceptance criteria**
- Opening the setup instruction screen during onboarding displays band-fit guidance.
- The guidance states **both** the action (snug against the wrist, not tight) **and** the consequence (a band worn too loosely may record nothing) — not the action alone.
- The same guidance is reachable from the health settings screen.
- The guidance is shown regardless of whether Health Connect permission has already been granted — it is not conditional on permission state.
- The guidance itself adds **no new gate**: it never prompts, never blocks, and never changes whether the user can advance. Skip behaviour is governed by Priority 5, not by this FR.
- No new permissions, schema fields, or network calls are introduced.

**Components:** setup instruction screen host (§1.2 — onboarding step 4) · `HealthSettingsFragment` (§1.3) · their layout resources

### ❌ Not a requirement — FR-4.2 removed

**What it said:** the app stays fully functional when sleep capture is unavailable — routine, tokens, streak, shop and profile all continue.

**Why it's not a requirement:** it describes behaviour the app **already has**. Nothing changes, nothing gets built, and the two-column table it carried is already in *What the system does today* above. It was duplicating the priority's own context.

**What covers the ground instead:**
- **FR-4.3** — tell the user what's unavailable on a no-data night
- **FR-4.4** — analytics never coerce a no-data night into a pass or a fail
- **The table above** — documents what continues and what doesn't

**One fact worth not losing:** the companion **not** evolving without sleep data is **intended behaviour, not a bug.** That is recorded in the table above and in DC-08. If anyone later treats a frozen companion as a defect, that's the record to check.

*Context: DC-08 in `Noctra Design Concerns.md`.*

**FR-4.3 — State plainly what is unavailable on a no-data night** *(Usability, Communication)* ✅ **final**

The system shall tell the user, on a night with no sleep record, that sleep scoring, sleep-based XP, and sleep-side insights are unavailable **for this night** — rather than showing an empty dashboard with no explanation.

**In practice:** no watch data last night? Instead of a blank dashboard, you get a morning popup saying *"No sleep data for last night — score and XP aren't available tonight"* plus what to do about it. It reads as *tonight*, not as *forever*, and no score is invented.

> **Today a no-data night produces no morning recap at all.** `CompanionViewModel` emits it only *"when last night's record exists."* The user receives no feedback whatsoever, which is indistinguishable from the app being broken.
>
> What the message must do:
> - be scoped to **this night**, not a permanent condition
> - never present a fabricated, inferred, or defaulted score
> - appear on the surfaces that would otherwise be empty — morning recap, Progress dashboard, Last Night panel
> - on the surfaces where FR-3.1's `NoData` message also appears, the two render as **one combined message** — unavailability and remedy together, never one substituting for the other
>
> **XP wording — settled by DC-08's withdrawal:** the message states that sleep-based XP is unavailable tonight. **No routine credit is offered or mentioned**, because DC-08 introduced no XP change.
>
> **Re-fire once, when the state changes — settled by DC-13, Option B:** the recap is stamped with **what was last shown for that date**, not merely *that something was shown*.
> - Shown the **no-data message** → and a record for that date arrives later → the recap **fires again, now with the score**.
> - Shown a **score** → never fires again for that date.
> - A no-data message **never re-fires on its own** — the stamp still prevents repetition, so it cannot nag on every resume.
> - **At most two emissions per date**, and the second can only follow the single transition no-data → score. Sleep records are never deleted, so the state cannot flip back.
> - **If the open recap swaps from the no-data message to the score after a manual sync, the stamp records the score and the recap is not emitted again for that date.** The swap itself is the second emission; no third popup follows for that date.
>
> *Why:* the recap's job is to deliver the score. The no-data message is a substitute, not the deliverable — so once the real thing exists, deliver it. This is the moment the user has just done what the message asked; the second popup is good news, not a nag.

**Acceptance criteria**
- On a night with no sleep record, the morning recap is emitted with an explanation rather than being suppressed entirely.
- If that recap has already shown a no-data message for a session date and a record for that date arrives later, the recap is emitted **again, now with the score**.
- A no-data message never re-fires without a state change — repeated resumes on an unchanged no-data day produce exactly one recap.
- The recap is emitted **at most twice** for any session date.
- The message is scoped to that night — it does not read as a permanent condition.
- No fabricated, inferred, or defaulted score appears anywhere on that night's surfaces.
- The message appears on the morning recap, the Progress dashboard, and the Last Night panel.
- The message states **both** the unavailability (sleep score and XP unavailable tonight) and the remedy (open the health app, plus the troubleshooting link) — neither substitutes for the other.
- The message states that sleep-based XP is unavailable for the night and offers no routine credit in its place.
- With sleep data present, none of this messaging appears.

**Components:** recap host in `CompanionFragment` / `CompanionViewModel` (§2.2) · `AnalyticsDashboardFragment` (§4.1) · shared sync-state view (FR-3.1)

**FR-4.4 — No-data nights stay honest in analytics** *(verification only)* ✅ **final**

A night with no sleep record shall remain `NO_DATA` for adherence classification, shall be excluded from sleep-side insight comparison, and shall never be coerced into a pass or a fail.

**In practice:** a night with no data shows as *"no data"* — never counted as good, never counted as bad, never defaulted to zero. This already works; it is written as an invariant so a later refactor doesn't "improve" it.

> **Already true by design:**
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

### ❌ Cut — the non-wearer declaration (FR-4.5) is not being built

**What was proposed:** let a user declare *"I don't wear a watch to bed,"* stored as a new `user_profiles` field, so GO2's capture rate could be reported without silently penalising them.

**Why it was cut:**

- **It existed for exactly one purpose** — feeding GO2's counting rule. DC-09 settled that counting rule by withdrawing it: with validation participants required to wear watches, there are no non-wearers to count, so **the declaration has no consumer.**
- **It is a schema change with no reader.** A new column on `user_profiles`, written once and never used by any measurement, screen, or logic during validation.
- **The underlying finding is already scoped out.** The 6-of-15 watch-wear concern is handled by FR-4.1's band-fit guidance and by the validation protocol itself — not by a reporting flag.

**What we rely on instead:** participants wear their watches, so GO2's formula (*nights with a record ÷ active nights*) measures what it was always meant to measure, unchanged.

⚠️ **Reopen if this moves past validation.** Toward real users, non-wearers exist again and GO2's denominator question returns. At that point DC-09 and this requirement should both be reopened together.

*Full record with reasoning: DC-09 in `Noctra Design Concerns.md`.*

### Ripple effects to carry into the SDD

- **§1.2 onboarding:** the **setup instruction screen** (onboarding step 4, after the permission grant) and `HealthSettingsFragment` gain band-fit copy (FR-4.1).
- **§2.2 Module 2:** the morning recap must fire on no-data nights with different content (FR-4.3) — today it does not fire at all — **and must fire a second time with the score if data for that date arrives later** (DC-13). The stamp becomes *"what was last shown for this date"* rather than *"shown"*.
- **§4.1 Module 4:** Last Night panel, dashboard, and insight comparison gain a no-data presentation path (FR-4.3, FR-4.4); `xp_accrued` semantics are **unchanged** — DC-08 introduced no XP change.
- **Schema:** **no change** — the non-wearer field was cut with FR-4.5.
- **Constraint to preserve:** never fabricate a sleep score; `NO_DATA` is never coerced into a pass or a fail.

### Decisions

- **DC-13 → FR-4.3** — 🟢 **closed (Option B): re-fire once, when the state changes.** If the recap has shown a no-data message for a date and a record for that date arrives later, the recap fires again with the score. *Justification:* the recap's job is to deliver the score, and the no-data message is a substitute rather than the deliverable — so once the real thing exists it should be delivered. The date stamp exists to prevent repetition, and a genuine state change is not repetition. *Safety:* sleep records are never deleted, so no-data → score happens at most once, giving **at most two recaps per date**; a no-data message never re-fires on its own, so it cannot nag. *Rejected:* **A** (the user who fixes their sync never gets their score popup — a broken promise), **C** (never stamping no-data would re-fire on every resume).
- **DC-08 → FR-4.3** — ⚪ **withdrawn as irrelevant.** No routine-credit XP is introduced; `xp_accrued` stays written only on a sleep record. *Reason: the no-data case is scoped out for this phase because validation participants wear their watches.* FR-4.3 is final.
- **FR-4.2 → removed.** It stated behaviour the app already has, so it isn't a requirement — the table it carried lives in *What the system does today* above. The companion-not-evolving fact is preserved there and in DC-08.
- **DC-09 → FR-4.5** — ⚪ **withdrawn as irrelevant.** With no non-wearers in validation, GO2's counting question never arises; the formula is unchanged. *Same reasoning as DC-08.*
- **FR-4.5 → cut.** With the counting rule gone, the declaration had no consumer — recorded as a cut, not a decision. **No `user_profiles` schema change from this priority.**

### Note on the source finding

The 6-of-15 watch-wear finding is **scoped out for validation, not solved.** Requiring participants to wear watches means the case doesn't appear in the measurement; it does not mean the barrier is gone. **FR-4.1 (band-fit guidance) remains the mitigation that stands.** DC-08 should be reopened if this moves beyond validation toward real users.

### Honest scope note

Band fit is a physical property of how the user wears a device. Noctra can explain it and cannot verify it. The 6/15 finding will be **reduced, not eliminated** — and the degraded-mode work only helps if the user still opens the app, which is why Priority 3's visibility work and this one reinforce each other.

---

## Priority 5 — Setup guidance and self-service help

**Status:** 3 final with ACs (FR-5.2, FR-5.5, FR-5.6) · ❌ FR-5.1, FR-5.3, FR-5.4 **cut** · ⚪ DC-10 **withdrawn** · DC-11 narrowed to a single generic step list · ✅ **DC-12 closed — Gadgetbridge (B)**, so nothing in this priority is blocked · **onboarding remap revised** — `3 → Health Grant, 4 → Setup instructions, 5 → Summary`, still 5 stored steps · **skip removed from both health screens** (`SkipHealthBottomSheet` deleted)

*Settled context: stays 🟠 Medium (user decision), with the escalation condition — if GO2's ≥80% capture is at risk at the four-week mark because of setup drop-off, this becomes 🔴.*

> ### ⚠️ This priority was restructured — read this first
>
> The original shape was an **in-app, per-brand guided setup guide with a brand picker** (Huawei first). The team has restructured it. The three reasons, in order:
>
> 1. **Brand pickers are dropped entirely.** Gadgetbridge pairs many brands directly, so the brand value loses its consumer — and with it, *which guide to show*.
> 2. **Setup knowledge moves to the help center**, entered from Settings, rather than being duplicated as an in-app flow.
> 3. **What stays in-app is one generic instruction screen** shown after the permission grant — not a brand-branched guide.
>
> **What that costs:** FR-5.1 (brand picker), FR-5.3 (precondition validation) and FR-5.4 (name the failed step) are cut, because they existed to serve a per-brand guide that no longer exists. DC-10 is withdrawn with them.
>
> **What else changed:** **Skip is removed from both health screens.** The grant screen and the instruction screen now advance only on **Continue**, so health setup becomes a walk-through of all five screens — and `SkipHealthBottomSheet` loses both of its callers and is deleted.
>
> **What survives unchanged:** FR-5.5 (reuse Priority 3's surfaces — never duplicate them) and FR-5.6 (daily-habits card on the summary).
>
> **What is now resolved:** ~~FR-5.2's *step content* waits on **DC-12*~~. **DC-12 is decided — Gadgetbridge (Option B)** — so FR-5.2's step set is written (three steps) and the FR is **final**. The help-center article *content* is likewise unblocked: it is now Gadgetbridge-oriented rather than Huawei/Health Sync.

**Source finding:** provisional F2 — *"Huawei setup is complicated."*
> Even after the orientation session and the checklist, Huawei users needed two extra apps (**Huawei Health** and **Health Sync**) and a few account settings. Some had package conflicts and installed from Huawei's app store instead. *"I had to download another health app just to connect my Huawei Health app to Noctra."*

### What the system does today

Setup knowledge lives **outside the system** — an orientation session plus a checklist document. Inside the app there is only:

| Exists in-app | Covers |
|---|---|
| `HealthEducationFragment` → **retired** | *was* "Why Health Connect matters" — in fact a 2-item pre-flight checklist; its content splits to the instruction screen and the FR-5.6 card |
| `HealthGrantFragment` | The Health Connect permission request |
| `SkipHealthBottomSheet` | Opting out → **deleted by the restructure**; no skip remains on either health screen |
| `HealthSettingsFragment` | Live badges for sleep / heart rate / stages |

`HealthConnectPermissionHelper` is the single source of truth for permission state and already knows how to deep-link to a Play Store listing (`getInstallIntent`).

**Nothing covers the vendor-side prerequisites** Huawei requires: installing Huawei Health, the account, account settings, installing Health Sync, resolving package conflicts, and bridging Huawei Health → Health Sync → Health Connect.

> ⚠️ **Superseded by DC-12:** the plan is no longer to guide users **through** this sequence but to **replace it** with Gadgetbridge. This paragraph stands as a record of the process that exists *today*, not of what will be built.

Three things worth flagging before writing requirements:

1. **No brand exists anywhere in the data model.** `user_profiles` has no brand column. *(Now moot — the brand picker was cut; see the restructure note above.)*
2. **The app's own onboarding screen is called "Health Sync"** — which is also the name of a third-party app users must install for Huawei. Same words, two different things, on the very screen where a confused user is trying to follow instructions.
3. **Two of the five preconditions cannot be checked by Noctra.** *(Recorded, then cut with FR-5.3. The rule survives as a standing constraint: never show a verified tick for something Noctra did not check.)*

### Proposed changes

1. **A generic instruction screen** shown after the permission grant — one screen, one step list, no brand branching.
2. **Help-center articles**, entered from Settings, carrying the depth a static screen cannot.
3. A reminder to open **Gadgetbridge** to sync — **reusing** Priority 3's surface, not building a second one.
4. A daily-habits card on the onboarding summary stating what to do every day.

> **Cut from the original list:** the per-brand guide (→ generic), precondition validation that names the failed step (FR-5.3 / FR-5.4), the brand picker (FR-5.1), and the reusable multi-brand structure (there is no longer a brand to branch on).

### Functional requirements

### ❌ Cut — FR-5.1 (brand picker) is not being built

**What it said:** detect the user's watch brand from installed vendor applications, pre-select it on a brand picker at the head of the setup guide, let the user confirm or change it, and persist `watch_brand` to `user_profiles` for split-by-brand reporting.

**Why it's cut:**

- **Its consumer is gone.** The brand existed for exactly two jobs: *which guide to show* (FR-5.2) and *split-by-brand reporting*. The guide is now **generic** — one step list for everyone — so the first consumer disappears, and the second measured a single row anyway (at MVP every value was Huawei).
- **The premise it rested on has moved.** Gadgetbridge pairs many brands directly, so the app no longer needs to know which watch the user owns in order to guide them. **Brand pickers are dropped entirely.**
- **It was a schema change with no reader.** A new `user_profiles` column, written once, feeding a query that could not discriminate.

**What covers the ground instead:**
- **The generic instruction screen (FR-5.2)** — no brand needed to render it
- **Help-center articles** — carry the brand-specific depth a static screen never could, and are editable without a release
- **No `user_profiles` schema change from this priority**

⚠️ **Reopen if brand-specific guidance proves necessary.** DC-12 has since chosen **Gadgetbridge**, which is brand-agnostic — so **this condition can no longer trigger** and FR-5.1 stays cut. Only a reversal of DC-12 itself (back to the vendor path) would bring the picker and the column back, and then **together, with FR-5.2** — never one without the others.

*Context: DC-10 is withdrawn with this cut — see Decisions below.*

**FR-5.2 — Generic setup instructions** *(System process/workflow, Usability)* ✅ **final**

The system shall present a single, generic setup instruction screen — one step list for every user, with no brand branching — shown **after** the Health Connect permission grant, and reachable later from Settings.

**In practice:** after you allow Health Connect, one screen lists three steps — *install Gadgetbridge, pair your watch, turn on Health Connect export*. Same list for everyone, no brand picker, only a **Continue** button. You can come back to it later from Settings.

> **Placement — the onboarding remap changed shape:**
>
> | | Old remap | **New remap** |
> |---|---|---|
> | 1 | Activity Library | Activity Library |
> | 2 | Routine Sequencing | Routine Sequencing |
> | 3 | ~~Setup Guide~~ | **Health Grant** |
> | 4 | ~~Health Grant~~ | **Setup instructions** |
> | 5 | Summary | Summary |
>
> **Still 5 stored steps**, so no resume-logic or `updateStep` shape change — only which fragment sits behind steps 3 and 4. The instruction screen follows the grant rather than preceding it, because instructions that depend on a permission are useless before the permission is asked for.
>
> **Bedtime Config is *not* in this table — it is the entry screen, and it was never removed.** `BedtimeConfigFragment` sits at stored step **0** (the `else` branch of `MainActivity`'s resume `when`) and calls `updateStep(userId, 1)` when it finishes. The table covers stored steps 1–5 only. **Onboarding is therefore 6 screens and 5 stored steps** — the SRS's *"Step 1: Configure Target Bedtime"* numbers *screens*, which is why the two look like they disagree.
>
> **Skip is gone from both health screens.** `HealthGrantFragment` loses its skip control **and** its warning popup; the instruction screen keeps only **Continue**, which records **5** and opens the summary.
>
> *Why the instruction screen's Skip went too:* it existed solely to jump **past** the permission ask. Once the grant sits *before* the instructions, Skip and Continue land on the same screen — a duplicate button with nothing left to skip. It would also open a confirmation sheet reading *"skip the health flow entirely"* at a point where the health flow has already happened.
>
> **Consequence — onboarding becomes a walk-through, not an opt-in path:** all five screens are visited in order. That is deliberate, because everything downstream (the instructions, the daily-habits card, the articles) presumes the grant has been attempted.
>
> ⚠️ **The distinction that must hold:** *no screen can be skipped* ≠ *permission cannot be denied*. The OS permission can still be refused — that is a system-level choice Noctra does not override. What is removed is the in-app skip control that let a user walk past a screen without engaging it.
>
> **Reachable from Settings** as well as onboarding: a user who granted and later revoked must still be able to come back to it.
>
> **Code consequence:** `SkipHealthBottomSheet` loses **both** of its callers — `HealthEducationFragment` (retired) and `HealthGrantFragment` (skip removed) — so it can be deleted outright rather than left as dead code.
>
> **Implementation shape — DC-11 narrowed, not discarded:** the generic renderer survives (static content, structured as a list of steps, each with **text**, an **optional deep link**, and an **optional checkable flag**). What is dropped is *per-brand lists* — there is now exactly **one** list shipped with the build. Adding a brand later means adding a list again, which is the same cheap change DC-11 was designed for.
>
> **Deep links still need a fallback.** ⚠️ **Noctra itself is distributed outside the Play Store**, and some testers already hit package conflicts that pushed them to Huawei's own app store — so if a listing cannot be opened, show the application name and manual instructions rather than failing silently.
>
> **Step set — settled by DC-12 (Option B, Gadgetbridge):** the screen shows **three** steps. Gadgetbridge replaced both the watch maker's app and Health Sync, so the old six-step Huawei sequence is gone with them.
>
> 1. **Install Gadgetbridge** — ⚠️ **by sideloading.** The device test confirmed there is **no Play Store install** on the target devices, so this is not a store listing to deep-link to. The step must carry **manual install instructions** as its primary content, not as a fallback.
> 2. **Pair your watch with Gadgetbridge**
> 3. **Turn on Health Connect export** in Gadgetbridge
>
> **Deliberately not on this screen:**
> - *Grant Noctra's permission* — that is onboarding **step 3**, which has already happened before this screen opens.
> - *"Open Gadgetbridge each morning"* — a **daily habit, not a one-time setup task**; it belongs on the summary card (**FR-5.6**), and the flow never returns here after Continue.
>
> ⚠️ **Still to confirm before shipping:** the exact menu path for Health Connect export in the Gadgetbridge version actually shipped. *(Install source is now answered — the test showed sideloading.)*

**Acceptance criteria**
- The instruction screen renders one generic step list — there is no brand picker and no brand branching anywhere in the flow.
- Onboarding stores exactly **5** steps under the new remap: `1 → Activity Library, 2 → Routine Sequencing, 3 → Health Grant, 4 → Setup instructions, 5 → Summary`. **Bedtime Config remains the entry screen at step 0** — 6 screens in total, never removed.
- Cold-start resume lands on the correct stored step under the new remap, with no change to `updateStep` call shape.
- `HealthGrantFragment` presents **no skip control and no skip-warning popup**.
- The instruction screen presents **only Continue**, which records step 5 and opens the summary — **no skip control on it either**.
- **No screen anywhere in the health setup flow offers a skip**, and `SkipHealthBottomSheet` is deleted rather than left unused.
- The instruction screen is reachable from Settings as well as from onboarding.
- Gadgetbridge install instructions are shown as **primary content, not a fallback** — the device test confirmed sideloading, so there is no store listing to open.
- If a store listing *is* available on some device, the deep link still works and the manual instructions remain visible alongside it.
- The three steps shown are **Install Gadgetbridge → pair your watch → turn on Health Connect export**, matching DC-12's decision.
- The screen does **not** list granting Noctra's permission (onboarding step 3, already done) or the daily *open Gadgetbridge* habit (FR-5.6's card).
- Before shipping, the step list has been confirmed against a real device running Gadgetbridge — menu path and install source both. *(Install source now confirmed: **sideload**; the menu path is still to be checked.)*
- No step renders a verified tick for a precondition Noctra did not check — uncheckable steps are user-confirmed (carried forward from the cut FR-5.3 as a standing constraint).
- No failure path blocks onboarding; the user can always advance.

**Components:** generic instruction screen host · `HealthGrantFragment` (§1.2) · `OnboardingViewModel.updateStep` · MainActivity cold-start resume remap · `HealthSettingsFragment` entry point (§1.3)

**Record:** the original FR-5.2 was *"per-brand guided setup"* with a brand picker at its head. **Both are gone** — Gadgetbridge pairs many brands directly, so there is no brand to select and no list to choose between: one screen, one list.

### ❌ Cut — FR-5.3 (precondition validation) is not being built

**What it said:** verify each precondition Noctra can genuinely check, and clearly mark the steps it cannot check as *user-confirmed* rather than *validated* — so the UI never displays a verified tick for something Noctra did not check.

| Precondition | Checkable? | How |
|---|---|---|
| Vendor app installed | ✅ | `PackageManager` query |
| Bluetooth enabled | ✅ | `BluetoothAdapter` |
| Health Connect permission granted | ✅ | already built |
| Health Connect module present | ✅ | already built (`needsInstall`) |
| Vendor account signed in | ❌ | no vendor SDK exists |
| Health Sync connected | ❌ | its connection state is not exposed |

**Why it's cut:** it existed to make a **per-brand guided flow** trustworthy — tick the steps as the user completes them. With the guide replaced by a **generic instruction screen**, there is no step list to tick and no flow to validate against. The screen shows instructions; it does not track progress.

**What survives as a standing constraint** (carried into FR-5.2's ACs, not lost):
> **Never display a verified tick for something Noctra did not check.** A false *"✓ verified"* on a step that silently failed is worse than no validation at all, because it sends the user hunting in the wrong place.

⚠️ **Reopen if the instruction screen ever becomes interactive** — i.e. if it starts tracking which steps the user has completed rather than simply listing them. The moment it does, this requirement comes back with it.

### ❌ Cut — FR-5.4 (name the failed step) is not being built

**What it said:** when setup fails, report *which* precondition failed and offer the action that addresses it, rather than a generic connection error — inline on the failed step, plus a summary on Continue that warns but never blocks.

**Why it's cut:** it is the **diagnostic half of FR-5.3**, and it shares its fate. There is no per-brand flow, no step list, and no inline failure surface for it to report on.

**What covers the ground instead:**
- **The generic instruction screen** tells the user what to do, in order
- **Help-center articles** (entered from Settings) carry the *"here's what to look for"* depth — including the package-conflict and misconfigured-account cases that pushed testers to sideload
- **Priority 3's FR-3.1** already names the failure for the sync path: `PermissionDenied` → Health Connect settings, `HealthConnectUnavailable` → install module — **shown with the state, not behind a tap**

**The routing table itself was never wrong** — permission → Health Connect settings, module missing → store listing, vendor app absent → install, Bluetooth off → system settings. It simply has no in-app host anymore, so it lives in the articles.

⚠️ **Reopen with FR-5.3** if the instruction screen becomes interactive.

**FR-5.5 — Reuse Priority 3's sync-status surfaces rather than duplicating them** *(System architecture/design)* ✅ **final**

The system shall reuse the vendor-app prompt and sync state defined in Priority 3 rather than presenting a second, competing version of either.

**In practice:** Priority 5 builds **no** sync message, status line or notification of its own. The instruction screen *describes* them; the runtime surfaces live in one place only, so two screens can never disagree about whether data arrived.

> Section 4's Priority 5 lists *"a persistent reminder to open the vendor health app to sync."* Read precisely, that maps onto things Priority 3 already owns: *(Section 4's field 5 now reads **"open Gadgetbridge to sync"**, following DC-12.)*
>
> | Surface | What it is | Status |
> |---|---|---|
> | **FR-3.1** | In-app state **and remedy** on the Progress dashboard and morning recap | ✅ final |
> | **FR-3.5** | Morning notification | ✅ final |
> | ~~**FR-3.6**~~ | ~~Persistent banner on the main tab surfaces~~ | ❌ **cut** — the dashboard already shows the outcome |
>
> **Priority 5 builds none of them.** Building a second copy would produce surfaces with different wording and different triggers, disagreeing about the same fact.
>
> What Priority 5 *does* contribute to these surfaces: **nothing.** They stay brand-agnostic. FR-3.1's message is a plain message with no launch button (decided in discussion), so it neither needs nor uses a stored brand — and after the restructure **no brand is stored at all.**
>
> **DC-07 chose B, so the notification exists** — its channel and trigger are configured **once** and shared with the instruction screen and help center, never separately.

**Acceptance criteria**
- Neither the instruction screen nor any help-center article presents its own vendor-app prompt or sync state alongside Priority 3's — there is exactly one of each.
- The message shown during setup and the one shown on the dashboard and morning recap use the same wording.
- That wording is the same **plain message everywhere** — no launch button and no package query, in setup or out of it.
- Setup configures no second notification channel and no second trigger — the morning notification from FR-3.5 is shared, not duplicated.

**Components:** shared sync-state view (introduced by FR-3.1) · instruction screen host · help center (§1.4)

**FR-5.6 — Onboarding summary states the daily data-flow habits** *(Usability, Communication)* ✅ **final**

The system shall show, on the onboarding summary screen, a single card listing the daily actions required for sleep data to keep arriving — wear the watch to bed, keep it paired over Bluetooth, and open **Gadgetbridge** each morning — and shall state that Noctra will notify the user when data is missing.

**In practice:** the last onboarding screen carries one small card — *"Every night: wear your watch to bed · keep it paired · open Gadgetbridge in the morning. We'll tell you if data's missing."* That's it: a statement, not a reminder that fires.

> **Rules:**
> - **One card, one place.** All three habits sit together on the summary — they are **not** split between the instruction screen and the summary, and the instruction screen shows **no** equivalent card.
> - **It announces FR-3.5; it does not repeat it.** The morning notification is the reminder. This card only says it exists, so a no-data morning doesn't feel like a bug. **One reminder, one message** — the card never becomes a second nudge and never fires on its own.
> - **It absorbs the instruction screen's closing habit** — *"open Gadgetbridge to sync"* — which the flow never returns to after Continue.
> - **Not a conflict with FR-5.5:** that FR governs the *runtime* sync surfaces (prompt and state) and forbids building a second copy. This is onboarding copy that **describes** them, and it builds no runtime surface of its own.

**Acceptance criteria**
- The card appears on the onboarding summary via **every** path into it — Continue, and cold-start resume landing back on step 5.
- It lists all three habits: wear the watch to bed, keep it paired over Bluetooth, open **Gadgetbridge** each morning.
- It states that Noctra will notify the user when data is missing, and **sends no notification, reminder, or alarm of its own**.
- It appears whether or not Health Connect permission has already been granted.
- It introduces no new screen, no new stored onboarding step, and no new dialog.
- The setup instruction screen shows **no** equivalent card — the habits are stated exactly once.

**Components:** `OnboardingSummaryFragment` (§1.2) · shared card layout

**Record:** *Why this card at all* — the onboarding merge retired `HealthEducationFragment` and its generic content had to go somewhere: the numbered steps went to the setup instruction screen, the *ongoing* habits to the end of onboarding, where setup is finished. *Why Summary rather than the instruction screen or a dialog* — the instruction screen is *setup* while these are *ongoing*, and mixing them muddies both · Summary is the last screen before onboarding ends and, **with no skip anywhere in the flow, the only way through**, so everyone passes it · a new screen would add a stored step and onboarding **stays at 5**, while a dialog would be the third one Summary already fires, competing with `POST_NOTIFICATIONS` and the exact-alarm prompt. An earlier draft put a closing card inside the guide; it was superseded because it said the same thing in two places.

### Help center (planned)

Setup and troubleshooting content moves out of onboarding and into an **in-app help center**, entered from Settings. The team's draft is in place; the standing instruction is:

> **Take all article categories eventually — but build the Sleep Data Capturing section first.**

| Category | Articles | Carries |
|---|---|---|
| **Sleep Data Capturing** *(first)* | How do I start sleep data capturing? · What if I don't set up sleep data capturing? · No sleep data getting captured | Priority 5, GO2 |
| Your Shleepy Companion | Shleepy levelling | — |
| Streaks & Rewards | How do streaks work? · What happens when I miss a night? · What are Dream Tokens? · What can I buy? | **Priority 7** |
| Your Routine | How do I set up a routine? · How do I edit it? · What is Quick Routine? | Priority 1 |
| Notifications | Why didn't my wind-down reminder fire? · Why the morning nudge? · How do I change reminder times? | Priority 6 |
| Sleep Insights | How is my sleep score calculated? · What does "no data" mean? | Priority 4, GO3 |
| Account | How do I sign out? · Where is my data stored? | — |

- **Naming note:** *Shleepy levelling* describes the companion, which is a **different system** from the token/streak/shop economy (DC-08 established the companion deliberately doesn't evolve without sleep data). GO1's gamification wants its own category rather than hiding under *Your Shleepy Companion*.
- **Entry point:** Settings — this is now the **primary home** for setup depth after the restructure, not an add-on. The instruction screen (FR-5.2) lists steps; the articles explain what to do when a step doesn't work.
- **`NoData` routes here:** FR-3.1's `NoData` message ends with *"Still nothing? Troubleshooting guide"* — that link lands in **Sleep Data Capturing**. The article is the diagnostic surface FR-5.4 used to be.
- **Content status:** ✅ **resolved — DC-12 chose Gadgetbridge.** The setup articles are now **Gadgetbridge-oriented**, not Huawei/Health Sync. ⚠️ **The orientation checklist is no longer an input to this priority at all** — the step set is the three-step Gadgetbridge path (FR-5.2), and the checklist belongs to a path we are not taking.

### Ripple effects to carry into the SDD

- **§1.2 onboarding:** `HealthEducationFragment` is **retired**. The `onboarding_step` remap **changes shape**: `1 → Activity Library, 2 → Routine Sequencing, 3 → Health Grant, 4 → Setup instructions, 5 → Summary` — still **5 stored steps**, so the resume-logic and `updateStep` call shape are unchanged, but the fragments behind steps **3 and 4 swap**. **Skip is removed from both health screens** — `HealthGrantFragment` loses its skip control and warning popup, and the instruction screen has **only Continue** — so `SkipHealthBottomSheet` loses both callers and is deleted. `OnboardingSummaryFragment` gains the daily-habits card (FR-5.6).
- **§1.3 health settings:** gains an entry point to the instruction screen.
- **§1.4 settings:** health section gains an entry point to the **help center** — now the primary home for setup depth, not an add-on.
- **Schema:** **no change** — `watch_brand` was cut with FR-5.1.
- **§3.1 sync:** unchanged. FR-3.1's message has no launch path at all, so nothing reaches the sync layer.
- **§4.1 / reporting:** split-by-brand reporting is **dropped** with FR-5.1 — there is no brand to split by, and the column never shipped.
- **Constraint to preserve:** never show a verified tick for an unverified precondition; every store deep link has a non-store fallback.

### Decisions

- **DC-12 → FR-5.2, FR-5.6, FR-3.1, FR-3.5** — 🟢 **closed (Option B): switch to Gadgetbridge.** *Justification:* it removes **exactly** what the testers complained about — two extra apps, a vendor account, and a page of account settings — replacing them with one install and a pair. It also makes setup **brand-agnostic**, which is what makes the generic instruction screen (and DC-10's withdrawal) coherent rather than merely convenient. And the data requirement is modest: GO2 needs sleep **duration, heart rate and movement**, *not* sleep stages — which is Gadgetbridge's weakest area on Huawei.
  - ***Device test run — passed.*** *Sleep data landed in Health Connect; watch confirmed **Huawei**; **install required sideloading**. Still unverified: Issue #6453 and the first-night-after-pairing problem.*
  - *Risks accepted:* a third-party open-source app now sits in the data pipeline, so if it stops working Noctra gets no sleep data · **sideloading is the install path, not the Play Store** · Issue #6453 (single sleep segment, open July 2026, **unverified**) · the first night after pairing may not sync (**unverified**) · only Huawei confirmed so far.
  - *Consequences:* FR-5.2's step set becomes **three** Gadgetbridge steps · the orientation checklist and the Huawei/Health Sync sequence **cease to be inputs to this project** · FR-3.1 and FR-3.5 wording becomes *"open Gadgetbridge"* · DC-10's reopen condition is permanently closed.
- **Priority 5 restructure → FR-5.1, FR-5.2, FR-5.3, FR-5.4, DC-10, DC-11** — 🟢 **recorded.** The per-brand guided guide becomes a **generic instruction screen shown after the permission grant**, and setup depth moves to **help-center articles entered from Settings**. *Justification:* Gadgetbridge pairs many brands directly, so the app no longer needs to know which watch the user owns in order to guide them — which removes the brand picker's only real consumer and makes *which guide to show* moot. A generic screen plus editable articles also ships and corrects faster than a branded flow, and the articles can carry the failure diagnosis (package conflicts, account settings) that a static screen structurally cannot. *Cost accepted:* FR-5.1, FR-5.3 and FR-5.4 are cut, and the onboarding remap changes which fragments sit behind steps 3 and 4.
- **DC-10 → ⚪ withdrawn.** *Justification:* its entire output — the stored `watch_brand` and the picker that reads it — had one consumer, *which guide to show*. The guide is now generic, so the value has no reader. Withdrawing it also removes a `user_profiles` schema change that would have shipped with a single discriminating value. **Its reopen condition is now permanently closed:** DC-12 chose Gadgetbridge, which is brand-agnostic, so there is no brand to store. Only reversing DC-12 would reopen this — and then **DC-10, FR-5.1 and FR-5.2 together**, never one without the others.
- **DC-11 → narrowed, not discarded.** 🟢 **still Option C** — static in the app, built as a list of steps, one generic screen rendering whichever list it is handed. What is dropped is *per-brand lists*: there is now exactly **one** list shipped with the build. *Cost retained:* the step schema still has to be designed before the first list is written. *Cost removed:* no brand branching, no picker, no second list.
- **Skip removed from both health screens** — 🟢 **recorded.** `HealthGrantFragment` loses its skip control and warning popup; the instruction screen keeps **only Continue**; `SkipHealthBottomSheet` loses both callers and is deleted. *Justification:* Skip's only job was to jump past the permission ask — with the grant now sitting *before* the instructions, Skip and Continue land on the same screen, so it became a duplicate button whose confirmation sheet (*"skip the health flow entirely"*) would be untrue. *Cost accepted:* health setup becomes a walk-through — all five screens, in order. *Scope, stated precisely:* **no screen can be skipped** ≠ **permission cannot be denied** — the OS permission remains refuseable at system level.
- **Onboarding merge → FR-5.2, FR-5.6** — 🟢 **confirmed, remap revised.** `HealthEducationFragment` is retired; `HealthGrantFragment` **stays a separate screen and stays in onboarding**, now at **step 3**, followed by the instruction screen at **step 4** and the summary at **step 5**. **Onboarding stays at 5 stored steps.** The daily-habits card (FR-5.6) still lands on the summary. *Superseded:* the earlier remap (`3 → Setup Guide, 4 → Health Grant`) and the brand picker at the guide's head — both gone with the restructure.

### Honest scope note

**DC-12 changed this priority's honest answer.** The two uncheckable preconditions that used to sit here — *vendor account signed in* and *Health Sync connected* — **no longer exist as preconditions.** Gadgetbridge has no vendor account and no Health Sync to connect. What remains outside Noctra's control is **Gadgetbridge itself**: a third-party open-source app sitting in the middle of the pipeline. If it fails to pair, fails to sync, or is unavailable on a device, Noctra gets no sleep data — and no amount of in-app guidance fixes that.

**So the finding is not merely relocated — it is largely removed.** The restructure on its own would have *pointed at* the orientation checklist; **DC-12 went further and deleted the reason for it.** One install and a pair replaces the two extra apps, the account, and the settings page the testers struggled with. That is a cheaper answer than guided setup *and* a better one.

**The escalation condition still stands, but its shape has changed:** if GO2's ≥80% capture is at risk at the four-week mark because of setup drop-off, the escalation is no longer *bring the guide back* — it is **revisit DC-12** and reconsider the vendor path.

---

## Priority 6 — Adjustable wind-down reminders and delivery verification

**Status:** ❌ **removed from the refactoring priorities — deferred to a future release**

**Decision:** the lead-time setting and the delivery-confirmation surface are **not being built** in this cycle. The wind-down reminder ships exactly as it works today — `target bedtime − routine duration`, a binary toggle, no delivery check.

**Justification (supplied by the team):**
1. **It blocks no SMART objective.** GO1's ≥75% bedtime adherence depends on whether the user starts and completes the routine — not on whether the cue fires at *T−30* versus *T−routine duration*. The existing timing is derived from the routine's own length, which is defensible on its own terms.
2. **Nothing else depends on it.** No other priority, FR, or objective reads the reminder's lead time. Removing it breaks no chain, and current behaviour ships unchanged.
3. **It is cleanly deferrable.** Configurability and delivery verification are additive features layered on working infrastructure — both can land later without rework.

**Honest note on the feedback:** the request *is* in the validation document — twice, in *§3 Features to Add* and again in *§5 Changes Before Full Implementation*: *"Reminders that users can adjust, for example 30 minutes before the target bedtime. We also need to check that the current reminders reach all devices."* It is therefore a **genuine tester ask**, but a *feature request* rather than a report of something broken, and it sits below the findings that drove Priorities 1–5. **Reasons 1 and 2 above — not an absence of feedback — are what carry this decision.**

**If it is ever revisited, the two halves split cleanly:**
- *Lead-time configurability* is a pure nice-to-have.
- *Delivery verification* is different in kind: today an undelivered notification is **indistinguishable from a user ignoring it** — a silent failure mode on the cue that starts the entire nightly loop. If GO1 stalls despite good setup, that is the first thing to re-open.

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
