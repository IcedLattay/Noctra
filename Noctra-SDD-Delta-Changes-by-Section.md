# Noctra — SDD Delta: refactoring changes, sorted by section

**Purpose:** a *lookup index*. You have been assigned an area of the app — this tells you which refactoring requirements touch it, in one place.

**What this is not:** it is not a design document and it does not restate the design. It points at the authoritative record.

| Question | Where to go |
|---|---|
| *What must the system do?* | `Noctra Design Changes & Requirements.md` — the FRs |
| *Why was it decided that way?* | `Noctra Design Concerns.md` — the DCs |
| *What was the original finding?* | `Noctra Section 4 - Refactoring Priorities.md` |
| *Where does my change land?* | **← this document** |

---

## ⚠️ Read this first

**1. `Noctra-SDD-revised.md` still describes the OLD design.** If you build from it alone you will build the pre-refactor system. Use it for *structure and naming only* — for behaviour, use the FRs listed below.

**2. Section numbers are ambiguous in this project.** The SDD has **two** numbering systems that collide:

| You might see | It means |
|---|---|
| `§1.2`, `§1.3`, `§1.4` | **Module 1** — Detailed Design (onboarding, health setup, settings) — *not* Part 2's "1.2 Scope" / "1.3 Definitions" / "1.4 References" |
| `§2.1`, `§2.2` | **Module 2** — Detailed Design (routine execution, gamification) — *not* Part 2's "2.1 Overview" / "2.2 Presentation Layer" |
| `§2.6`, `§2.7` | **Part 2** — Architectural Design (background processing, update mechanism) |
| `§3.1`, `§4.1` | **Module 3 / Module 4** — Detailed Design |

This index therefore always writes **both** the module and the full section title. Do the same in tickets.

**3. Status legend:** ✅ final requirement · ❌ cut / not built · ⚠️ constraint to preserve · 📝 no change, recorded so you don't re-check

---

## Module 1 — Onboarding & Routine Configuration

### §1.2 — Routine Configuration and Layout Setup

> *Covers: activity library, routine sequencing, onboarding steps, routine home, onboarding summary.*

**FRs:** FR-1.1 · FR-1.2 · FR-1.4 · FR-4.1 · FR-5.2 · FR-5.6

**From Priority 1 — routine configuration**
- **[FR-1.1]** `ActivityLibraryFragment` selection cap and banner · `RoutineSequencingFragment` row layout and Confirm guard · `OnboardingViewModel.toggleActivity` — all `== 3` guards become `1..3`. `ActivityGridAdapter` swaps "block taps on unselected cards" for a visible **max reached** affordance. No data change (`activity_sequence` is JSONB).
- **[FR-1.2]** duration options are resolved per step — chosen option's **duration in seconds** stored on each `activity_sequence` entry (no migration; missing key falls back to `activity_library.default_duration_minutes`). `hydrateActivitySequence` prefers the stored value; `getTotalDurationMinutes()` and `total_duration_minutes` recompute. Sequencing row shows label **and** derived minutes.
- **[FR-1.4]** `RoutineViewModel.setupSession` switches each step to its shortest preset — **no budget parameter** · `quick_mode` marker on `routine_sessions` *(needs a migration)* · Quick as a second action beside Begin on the in-window routine home.

> *The Quick action on `RoutineHomeFragment` itself is listed under **§2.1**, where it lives.*

**From Priority 4 — band fit**
- **[FR-4.1]** the setup instruction screen gains band-fit copy.

**From Priority 5 — onboarding restructure**
- **[FR-5.2]** ❌ `HealthEducationFragment` is **retired**.
- **[FR-5.2]** the `onboarding_step` remap **changes shape**:

  | Step | Now |
  |---|---|
  | 1 | Activity Library |
  | 2 | Routine Sequencing |
  | 3 | **Health Grant** |
  | 4 | **Setup instructions** |
  | 5 | Summary |

  Still **5 stored steps** — resume logic and `updateStep` call shape are unchanged; only the fragments behind steps **3 and 4 swap**.
- **[FR-5.2]** ⚠️ **Skip is removed from both health screens.** `HealthGrantFragment` loses its skip control **and** warning popup; the instruction screen keeps **only Continue**. `SkipHealthBottomSheet` loses both callers and is **deleted**.
- **[FR-5.6]** `OnboardingSummaryFragment` gains the daily-habits card.

---

### §1.3 — Health Connect Permission Setup

**FRs:** FR-4.1 · FR-5.2

- **[FR-4.1]** `HealthSettingsFragment` gains band-fit copy — same text as the instruction screen, shown regardless of permission state.
- **[FR-5.2]** `HealthSettingsFragment` gains an **entry point to the instruction screen** (a user who granted then revoked must be able to return to it).

---

### §1.4 — Settings

**FRs:** FR-5.2 · FR-3.1 (link target)

- **[FR-5.2]** the health section gains an entry point to the **help center** — now the *primary home* for setup depth, not an add-on.
- **[help center]** build the **Sleep Data Capturing** section first. FR-3.1's `NoData` message ends with *"Still nothing? Troubleshooting guide"* — that link lands here.

---

## Module 2 — Gamified Nightly Engagement

### §2.1 — Nightly Routine Execution

**FRs:** FR-2.1 · FR-2.2 · FR-2.3 · FR-1.4

**From Priority 1**
- **[FR-1.4]** `RoutineHomeFragment` in-window actions — the Quick action.

**From Priority 2 — session durability**
- **[FR-2.1 / 2.2 / 2.3]** `checkRecoveryState` bucket logic **changes shape** — the 5–60 rule now applies **on both process paths**, not only after process death; a gap of 60 minutes or more is handled by the new away timer rather than the in-memory session timer.
- **[FR-2.1 / 2.3]** ⚠️ `RoutineViewModel` moves from **two in-memory countdowns to two persisted clocks**.
- **[FR-2.1]** `RoutinePersistenceHelper` gains **three fields**: in-session elapsed · away-since · step-start instant.
- **[FR-2.2]** `ResumeRoutineDialogFragment` gains the **reason line** on the 5–60 dialog.
- **[FR-2.2]** `MainActivity` resume dialog and 8-hour morning cleanup.

> **Known starter task:** `checkRecoveryState` currently has an `InProgress` early-return that **DC-06 / Option E removes**.

---

### §2.2 — Gamification: Rewards, Companion, Sleep Shop *(morning recap lives here)*

**FRs:** FR-3.1 · FR-4.3

- **[FR-3.1]** the morning recap carries the sync state **and its remedy as one message**; `CompanionViewModel`'s inline sync result is no longer discarded.
- **[FR-4.3]** the recap must fire on **no-data nights** with different content — today it does not fire at all.
- **[FR-4.3 / DC-13]** ⚠️ it must fire a **second time with the score** if data for that date arrives later. The stamp becomes *"what was last shown for this date"* rather than *"shown"* — **at most two emissions per date**.

---

## Module 3 — Sleep Quality Monitoring

### §3.1 — Health Connect Integration and Sleep Data Retrieval

**FRs:** FR-3.1 · FR-3.2

- **[FR-3.1]** `SleepSyncManager.SyncResult` becomes **user-visible**; the `PermissionDenied` quiet no-op becomes a **remedy shown with the state**, rather than a branch reached only after a tap.
- **[FR-3.2]** `SleepSyncManager.syncSessionDate` gains **one-sync-in-flight** behaviour — two rapid taps must not produce a duplicate request or duplicate upsert.
- **[FR-5.2]** 📝 **unchanged.** FR-3.1's message has no launch path at all, so nothing reaches the sync layer.

> **Known starter tasks:**
> - FR-3.1 needs **no new data structure** — `SyncResult` already carries all five states. The work is presentation only.
> - The `PermissionDenied` **quiet no-op must become a remedy shown with the state**, rather than a branch reached only after a tap.

⚠️ **Constraint:** no empty `sleep_records` rows are ever fabricated, and every sync outcome remains **non-fatal** to the surrounding flow.

---

## Module 4 — Routine Auditing & Analytics

### §4.1 — Personal Analytics Dashboard

**FRs:** FR-3.1 · FR-3.2 · FR-4.3 · FR-4.4

- **[FR-3.1]** the Last Night panel and the thirty-day trend placeholder gain a sync-state line **that also carries the remedy**.
- **[FR-3.2]** the **Sync** control renders on the dashboard.
- **[FR-4.3]** the Last Night panel, dashboard and insight comparison gain a **no-data presentation path**.
- **[FR-4.4]** `NO_DATA` nights render as a **distinct absence** — never a zero-length bar and never a pass.
- **[FR-5.1 ❌]** split-by-brand reporting is **dropped** — there is no brand to split by, and the column never shipped.
- **[Priority 1]** 📝 `BedtimeAdherenceCalculator` is **unaffected** — it judges sleep onset against target bedtime, independent of whether the routine ran.
- **[Priority 1]** 📝 **Nothing changes for skip.** No `SKIPPED` status, no fifth completion-cell state, no new penalty branch, no overwrite guard.

⚠️ **Constraints:**
- Never fabricate a sleep score; `NO_DATA` is never coerced into a pass or a fail.
- The weight-redistribution rule applies only to missing *signals* **within a night that has data** — never to manufacture a score from no data.

### §4.2 — Routine and Sleep Data Auditing

📝 **No recorded ripple.** The reconciliation audit is unchanged — with no row written it re-pulls that night for **14 days**, and attribution keys on session **END** time. This is why FR-3.1's `NoData` message has **one wording at all times of day**.

---

## Part 2 — Architectural Design

### §2.6 — Background Processing and Scheduling

**FRs:** FR-3.5

- **[FR-3.5]** new notification delivery path on the **existing morning sleep-score channel** — confirmed by DC-07. Conditional on missing data only, and **configured once** for sharing with FR-5.5.

### §2.7 — Application Update Mechanism

**FRs:** FR-2.4 · FR-2.5

- **[FR-2.4]** `UpdateChecker` gating and `UpdateFlowDialogFragment` state machine gain a **new dependency on §2.1** (routine persistence).
- **[FR-2.4]** `MainActivity.scheduleUpdateCheck()` gates on `RoutinePersistenceHelper.hasActiveSession()`; `UpdateFlowDialogFragment` barred from **OFFER** and **PERMISSION** while a session is active.
- **[FR-2.5]** 📝 **regression test only** — the resume cache and `routine_sessions` row must survive an APK install. No new machinery; the exposure is first-post-update launch logic clearing state.

> ⚠️ **Architectural coupling:** `UpdateChecker` now depends on routine persistence state. **This is a genuine SDD structure change, not only a code change.**

---

## Cross-cutting

### `main_graph` host

- 📝 **Nothing new.** FR-3.6 (the persistent banner) was **cut**, so no banner view is added at the host and no active-session gate is needed for one. ⚠️ This **removed one of the known starter tasks.**

### Schema

- 📝 **No change.** The non-wearer field was cut with FR-4.5.
- 📝 **No change.** `watch_brand` was cut with FR-5.1.
- **Only migration in the whole refactor:** `quick_mode` on `routine_sessions` (FR-1.4).

### Streak rule

📝 **No change needed.** There is no skip, so nothing new to decide — first-miss grace, then reset on the second consecutive miss or after 14 days of inactivity.

### Section 4 correction to carry

GO1's **75% is bedtime adherence**, not routine completion — measured as *falling asleep within 30 minutes of target bedtime*, from watch data. Routine completion is the *intervention*; sleep onset is the *outcome*.

---

## Constraints to preserve (check these in review)

| # | Constraint | From |
|---|---|---|
| 1 | No empty `sleep_records` rows are ever fabricated | Priority 3 |
| 2 | Every sync outcome stays non-fatal — a visible failure never blocks the dashboard or recap | Priority 3 |
| 3 | Never fabricate a sleep score; `NO_DATA` is never coerced into a pass or a fail | Priority 4 |
| 4 | Never display a verified tick for a precondition Noctra did not check | Priority 5 |
| 5 | Store deep links keep manual instructions visible alongside them | Priority 5 |
| 6 | No update check, offer, or install prompt while a routine session is actively running | Priority 2 |
| 7 | Band-fit guidance never prompts, never blocks, never gates advancement | Priority 4 |

---

## Known starter tasks

| # | Task | Lands in |
|---|---|---|
| 1 | `offerResume` hardcodes `totalSteps = 3` — must become FR-1.1's `1..3` | §1.2 / §2.1 |
| 2 | `checkRecoveryState` `InProgress` early-return — removed by DC-06 / Option E | §2.1 |
| 3 | `PermissionDenied` quiet no-op — remedy shown with state | §3.1 |
| 4 | FR-3.1 presentation work — **no new data structure needed** | §3.1 / §4.1 |

> ~~A fifth task (the FR-3.6 banner view at `main_graph`) was removed when FR-3.6 was cut.~~

---

## Priority → section map

| Priority | Sections touched |
|---|---|
| **1** — Relax routine length | §1.2 · §2.1 · §4.1 |
| **2** — Session durability | §2.1 · §2.2 · §2.7 |
| **3** — Sleep sync visibility | §2.2 · §2.6 · §3.1 · §4.1 |
| **4** — Sleep data honesty | §1.2 · §1.3 · §2.2 · §4.1 |
| **5** — Setup restructure | §1.2 · §1.3 · §1.4 · §3.1 (no change) · §4.1 (dropped) |
| **6** | *removed from the refactoring set* |
| **7** — Streak visibility | *not started* |
| **8** | *not started* |
