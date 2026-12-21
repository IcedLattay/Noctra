# Noctra — Refactoring Build Order

**What this is:** the sequence to build the 18 final FRs in, grouped into five waves.

The changes doc is organised by **priority** — the order the problems were *found*. This is the order the **code** needs to change. Some FRs cannot be built until others exist.

**Companion documents**
| | |
|---|---|
| What must the system do | `Noctra Design Changes & Requirements.md` — FRs + ACs |
| Where does my change land | `Noctra SDD Delta - Changes by Section.md` |
| Why was it decided | `Noctra Design Concerns.md` — DCs |

> ⚠️ **`Noctra-SDD-revised.md` still describes the old design.** Use it for structure and naming only; behaviour comes from the FRs.

---

## Dependency map

```
FR-2.1 ──▶ FR-2.3 ──▶ FR-2.2 ──▶ FR-2.4
   │                                │
   └──────────▶ FR-2.5 (verify)     │

FR-1.1 ─┐
         ├──▶ FR-1.4
FR-1.2 ─┘         │
   │              │
   └──▶ FR-1.3 (verify)

FR-3.1 ──▶ FR-3.2
   │
   ├──▶ FR-3.5
   └──▶ FR-4.3

FR-5.2 ──▶ FR-4.1   (second band-fit surface)
FR-5.5 = constraint on FR-5.2, FR-5.6, FR-3.x

Independent: FR-4.4 (verify) · help center content
```

---

## Wave 1 — State & rules

**Delivers:** nothing visible. Timers stop depending on whether Android killed the process.
**Risk:** highest — this is the logic everything else sits on.

| FR | What actually changes | Depends on |
|---|---|---|
| **FR-2.1** | `RoutinePersistenceHelper` gains 3 fields: in-session elapsed · away-since · step-start instant | — |
| **FR-2.3** | `RoutineViewModel` moves from **two in-memory countdowns to two persisted clocks** | FR-2.1 |
| **FR-2.2** | `checkRecoveryState` bucket logic reworked — 5–60 rule applies **on both process paths**; `ResumeRoutineDialogFragment` gains the **reason line** | FR-2.1, FR-2.3 |
| **FR-2.4** | `MainActivity.scheduleUpdateCheck()` gates on `hasActiveSession()`; `UpdateFlowDialogFragment` barred from OFFER/PERMISSION while active | FR-2.2 (the 60-min threshold) |
| **FR-2.5** | *verification only* — regression test: state survives an APK install | FR-2.1 |
| **FR-4.4** | *verification only* — regression tests: `NO_DATA` never coerced | — |

**Starter task covered:** `checkRecoveryState`'s `InProgress` early-return is removed by DC-06 / Option E.

> ⚠️ **Architectural coupling created here:** `UpdateChecker` (§2.7) now depends on routine persistence state (§2.1). This is an SDD structure change, not only a code change.

**Exit criteria**
- [ ] Both timers reconstruct identically after backgrounding, process death, and relaunch
- [ ] A 5–60 min gap restarts at activity 1 **on both paths**, with the reason line shown
- [ ] A 60+ min gap shows no dialog; routine home explains why
- [ ] No update prompt appears while a session is running
- [ ] FR-2.5 and FR-4.4 regression tests pass

---

## Wave 2 — Routine configuration & Quick

**Delivers:** users can build 1–3 activity routines, pick durations, and run a short version tonight.

| FR | What actually changes | Depends on |
|---|---|---|
| **FR-1.1** | `OnboardingViewModel.toggleActivity`, Activity Library Continue guard, Routine Sequencing Confirm guard — `== 3` → `1..3`. `ActivityGridAdapter` swaps silent blocking for a **max reached** affordance | — |
| **FR-1.2** | Chosen duration (in **seconds**) stored on each `activity_sequence` entry — no migration, missing key falls back to library default. `hydrateActivitySequence` prefers stored value; `getTotalDurationMinutes()` recomputes | — |
| **FR-1.3** | *verification only* — window still derives from total duration after FR-1.2's changes | FR-1.2 |
| **FR-1.4** | `RoutineHomeFragment` gains a second action beside Begin · `RoutineViewModel.setupSession` switches each step to its shortest preset (**no budget param**) · `quick_mode` on `routine_sessions` | FR-1.1, FR-1.2 |

**Starter task covered:** `offerResume` hardcodes `totalSteps = 3` → must become FR-1.1's `1..3`.

> ⚠️ **`quick_mode` is the only schema migration in the entire refactor.**

**Exit criteria**
- [ ] 1, 2 and 3 activities all complete onboarding correctly
- [ ] Old routines (no duration key) hydrate exactly as before
- [ ] Window and wind-down alarm move when duration changes
- [ ] Quick runs every activity at its shortest preset and pays full reward
- [ ] `Begin` behaves exactly as it does today

---

## Wave 3 — Sync & no-data surfacing

**Delivers:** the user can finally *see* whether sleep data arrived, and what to do about it.

| FR | What actually changes | Depends on |
|---|---|---|
| **FR-3.1** | **Presentation only — no new data structure.** `SyncResult` becomes user-visible on the Progress dashboard and morning recap, **remedy shown with the state** | — |
| **FR-3.2** | Sync control on both surfaces; `syncSessionDate` gains **one-sync-in-flight** | FR-3.1 |
| **FR-3.5** | Morning notification on the **existing** morning channel, sent only when data is missing; wording shared with FR-3.1 | FR-3.1 |
| **FR-4.3** | Recap **fires on no-data nights** (today it doesn't fire at all); DC-13: re-fires **once** when no-data → score, stamp = *what was last shown for this date* | FR-3.1 |

**Starter tasks covered:**
- `PermissionDenied` quiet no-op → **remedy shown with the state**
- FR-3.1 presentation work — **no new data structure needed**

> ⚠️ **Constraints:** no empty `sleep_records` rows · every sync outcome stays non-fatal · one `NoData` wording at all times of day · at most **two** recap emissions per date.

**Exit criteria**
- [ ] All five outcomes render distinctly, each with its remedy visible without tapping
- [ ] Two rapid Sync taps produce exactly one request
- [ ] No-data night produces a recap; a later record for that date produces a second with the score
- [ ] Notification and dashboard never disagree about the state

---

## Wave 4 — Onboarding restructure

**Delivers:** a walk-through health setup with no skip, a generic instruction screen, and band-fit guidance.

| FR | What actually changes | Depends on |
|---|---|---|
| **FR-5.2** | `HealthEducationFragment` **retired** · remap `3 → Health Grant, 4 → Setup instructions, 5 → Summary` (still 5 steps) · **skip removed** from both health screens · `SkipHealthBottomSheet` **deleted** · new instruction screen with the 3 Gadgetbridge steps | — |
| **FR-4.1** | Band-fit copy on the instruction screen **and** `HealthSettingsFragment` | FR-5.2 (first surface) |
| **FR-5.6** | Daily-habits card on `OnboardingSummaryFragment` | FR-5.2 (skip removal makes Summary the only path) |
| **FR-5.5** | *constraint* — Priority 5 builds **no** sync message, status line or notification of its own | FR-3.1 |

**Constraints:** no screen can be skipped ≠ permission cannot be denied · no verified tick for an unverified precondition · install instructions are **primary content** (sideload confirmed).

> ⚠️ **This wave changes cold-start resume routing** — verify step 3/4 landing after the fragment swap.

**Exit criteria**
- [ ] Onboarding runs 5 steps in order; cold-start resume lands on the right one
- [ ] `SkipHealthBottomSheet` is deleted, not left as dead code
- [ ] Instruction screen shows exactly the 3 Gadgetbridge steps, Continue only
- [ ] Band-fit text reachable from both surfaces
- [ ] Summary card appears on every path into step 5

---

## Wave 5 — Content

**Delivers:** the troubleshooting depth that no static screen can carry.

| Item | Detail |
|---|---|
| **Help center entry point** | Settings → health section |
| **Sleep Data Capturing** *(build first)* | How do I start sleep data capturing? · What if I don't set up sleep data capturing? · No sleep data getting captured |
| **FR-3.1's link target** | `NoData` message → *"Still nothing? Troubleshooting guide"* lands here |
| Remaining categories | Your Routine · Streaks & Rewards *(Priority 7)* · Notifications *(Priority 6)* · Sleep Insights · Account · Shleepy Companion |

**Content is Gadgetbridge-oriented** (DC-12). The orientation checklist and Huawei/Health Sync sequence are **no longer inputs**.

**Exit criteria**
- [ ] Help center reachable from Settings
- [ ] Sleep Data Capturing section complete and Gadgetbridge-accurate
- [ ] FR-3.1's troubleshooting link resolves to the right article

---

## Start here — first three tasks

1. **FR-2.1** — add the three fields to `RoutinePersistenceHelper`. Nothing else in Wave 1 can start until this lands, and it's the smallest change in the wave.
2. **FR-1.1** — flip the `== 3` guards to `1..3`. Fully independent, touches four files, and clears a starter task.
3. **FR-4.4** — write the `NO_DATA` regression tests *before* touching analytics. Establishes the baseline so Wave 3 can't silently break it.

---

## Rules of the road

1. **ACs are the definition of done.** Not a suggestion — tick them in the PR.
2. **Finish a wave before starting the next one's dependent items.** Independent items may be pulled forward.
3. **Fold the delta into the SDD section as you touch it.** Don't save the SDD revision for the end — that's how design gets reverse-engineered from code.
4. **The changes doc stays the source of truth** until the SDD catches up.
5. **Check the constraints list** in `Noctra SDD Delta - Changes by Section.md` at review time.

---

## Status

| | |
|---|---|
| FRs final | **18** — all with ACs |
| Waves defined | 5 |
| Waves started | **0** |
| Open design decisions | **0** |
| Outstanding | Priorities 7 & 8 not started · SDD + SRS not revised |
