# Noctra — Refactoring Team Brief

**Three people · five waves · 18 FRs · 0 open decisions**

Hand this to each person along with the doc pack below. Their own brief is in section 3.

---

## 1. What to provide

### The doc pack — in this read order

| # | File | What it answers | Read when |
|---|---|---|---|
| **1** | `Noctra Refactoring - Build Order.md` | *What order, and what's my area?* | **First** |
| **2** | `Noctra SDD Delta - Changes by Section.md` | *What changes where?* | Before each FR |
| **3** | `Noctra Design Changes & Requirements.md` | *What exactly must I build, and how do I know it's done?* | While building |
| **4** | `Noctra Design Concerns.md` | *Why was it decided this way?* | Only if asked |
| **5** | `Noctra-SDD-revised.md` | *What does this file/section look like today?* | Structure & naming only |

> ⚠️ **Doc 5 is stale.** It describes the **pre-refactor** system. Use it for class names, section structure and diagrams — **never for behaviour.** If it disagrees with doc 3, **doc 3 wins.**

### Also hand over

- The repo, with a `refactor/*` branch convention already agreed
- The **constraints to preserve** list (bottom of doc 2) — this is the review checklist
- This brief

---

## 2. The rules (same for everyone)

1. **The ACs are the definition of done.** Not a suggestion — tick every one in the PR.
2. **Fold your SDD section into the same PR.** Doc 2 tells you which section. Usually a few lines.
3. **One branch per FR.** `refactor/<FR-id>-<short-slug>` — e.g. `refactor/fr-2.1-timer-fields`.
4. **Check the constraints list at review.** Seven standing rules; breaching one is a blocker.
5. **Changes doc wins over the SDD** until the SDD is caught up.
6. **Coordinate before touching a shared file** (owners in section 4).

### The loop

```
Pick an FR → send the prompt below → AI builds → YOU run the ACs
→ merge with the SDD edit → next FR
```

### The prompt — send one per FR

Fill the `‹…›` placeholders. They come from **two lookups**: the FR's entry in the SDD Delta (gives you files *and* the SDD section), and the FR block itself in the changes doc.

```
You are working in the Noctra Android app (Kotlin/Android).

BRANCH: refactor/<fr-id>-<slug>   e.g. refactor/fr-2.1-timer-fields

SCOPE — only touch these files:
  ‹files from the SDD Delta entry for this FR›
  DO NOT EDIT: ‹any shared file you don't own — name the owner›

READ IN ORDER:
  1. ‹this section of Noctra SDD Delta - Changes by Section.md›
  2. ‹the full FR block from Noctra Design Changes & Requirements.md›
     (statement · In practice · spec · Acceptance criteria)
  3. ‹the constraints list — bottom of the SDD Delta›

⚠️ Noctra-SDD-revised.md describes the OLD design.
   Use it for class names and structure ONLY — never for behaviour.
   If it disagrees with the FR, the FR wins.

TASK: ‹one sentence — what you're building›

DONE = every Acceptance Criterion demonstrated by actually running it.
       If an AC cannot be demonstrated, say so — do not claim it.
       Update ‹the SDD section named in the Delta› in the same change.
```

### What the human checks — all five, every PR

- [ ] **ACs** — every one *ran* (a test passed) or was *observed* (you opened the app and saw it). **"The AI said ✅" does not count.**
- [ ] **Constraints** — the 7-item list not breached
- [ ] **Shared files** — untouched, or the named owner approved
- [ ] **SDD section** — updated *and* it matches what was actually built
- [ ] **No cut FRs** — didn't accidentally build one of the 9

### Definition of done

- [ ] All five checks above pass
- [ ] Build order status updated

---

## 3. Your brief

### A — Logic & routine

**Area:** §2.1 Nightly Routine Execution · §2.7 Update Mechanism · routine configuration in §1.2

**Owns:** `MainActivity` *(everyone routes changes through you)* · `OnboardingViewModel.toggleActivity`

**FRs, in order:**

| # | FR | What you're changing | Starter task |
|---|---|---|---|
| 1 | **FR-2.1** | `RoutinePersistenceHelper` + 3 fields: in-session elapsed · away-since · step-start instant | ← **start here** |
| 2 | **FR-2.3** | `RoutineViewModel`: two in-memory countdowns → two persisted clocks | |
| 3 | **FR-2.2** | `checkRecoveryState` rework (5–60 on both paths) · `ResumeRoutineDialogFragment` reason line | ✅ clears one |
| 4 | **FR-2.4** | `scheduleUpdateCheck()` gates on `hasActiveSession()` · update dialogs barred mid-session | |
| 5 | **FR-2.5** | Regression test: state survives an APK install | |
| 6 | **FR-1.1** | `== 3` → `1..3` in three guards · `ActivityGridAdapter` max-reached affordance | ✅ clears one |
| 7 | **FR-1.2** | Duration stored per `activity_sequence` entry (seconds, JSONB, no migration) | |
| 8 | **FR-1.3** | Regression test: window still derives from total duration | |
| 9 | **FR-1.4** | `RoutineHomeFragment` Quick action · `setupSession` shortest presets · `quick_mode` migration | |

> **FR-4.4 (`NO_DATA` regression tests) belongs to B** — it tests analytics, which B owns. Not yours.

> ⚠️ **`quick_mode` is the only schema migration in the entire refactor.**
> ⚠️ **You create an architectural coupling:** `UpdateChecker` (§2.7) now depends on routine persistence (§2.1). Flag it in the PR — it's an SDD structure change, not just code.

**First task:** FR-2.1. Three fields. Everything else in Wave 1 waits on it.

**You are the critical path.** Waves 2–5 don't block on you, but nothing in *your own* area can start until FR-2.1 and FR-2.3 land.

---

### B — Sync & analytics

**Area:** §3.1 Health Connect Integration · §4.1 Personal Analytics Dashboard · §2.2 morning recap · §2.6 background processing

**Owns:** `AnalyticsDashboardFragment` · the shared sync-state view

**FRs, in order:**

| # | FR | What you're changing | Notes |
|---|---|---|---|
| 1 | **FR-4.4** | Regression tests for `NO_DATA` honesty | ← **start here** — set the baseline *before* touching analytics |
| 2 | **FR-3.1** | Surface `SyncResult` on dashboard + recap, **remedy shown with the state** | **No new data structure** |
| 3 | **FR-3.2** | Sync control · one-sync-in-flight | needs FR-3.1 |
| 4 | **FR-4.3** | Recap fires on no-data nights · DC-13 re-fires once on no-data → score | needs FR-3.1 |
| 5 | **FR-3.5** | Morning notification on the existing channel, only when data missing | needs FR-3.1's wording |

**Starter tasks you clear:**
- `PermissionDenied` quiet no-op → remedy shown with the state
- FR-3.1 presentation work → **no new data structure needed**

> ⚠️ **Constraints that will bite you:**
> - No empty `sleep_records` rows ever fabricated
> - Every sync outcome stays non-fatal — never block the dashboard or recap
> - **One `NoData` wording at all times of day** — no wake-up-window branching
> - **At most two recap emissions per date**, and the second only on no-data → score
> - Notification and dashboard must **never disagree**

**First task:** FR-4.4. You're independent of A and C — you can start today.

---

### C — Onboarding & content

**Area:** §1.2 Routine Configuration & Onboarding · §1.3 Health Connect Permission Setup · §1.4 Settings

**Owns:** `OnboardingViewModel.updateStep` *(A owns `toggleActivity` — same file, coordinate)*

**FRs, in order:**

| # | FR | What you're changing | Notes |
|---|---|---|---|
| 1 | **FR-5.2** | New generic instruction screen (3 Gadgetbridge steps) | ← **start here** — it's a new file, nothing depends on it |
| 2 | **FR-5.2** | Remap `3 → Health Grant, 4 → Setup instructions` · retire `HealthEducationFragment` · delete `SkipHealthBottomSheet` | ⚠️ coordinate with A on `MainActivity` |
| 3 | **FR-4.1** | Band-fit copy on instruction screen + `HealthSettingsFragment` | needs FR-5.2's screen |
| 4 | **FR-5.6** | Daily-habits card on `OnboardingSummaryFragment` | needs skip removal |
| 5 | **FR-5.5** | *constraint* — Priority 5 builds no sync surface of its own | needs B's FR-3.1 |
| 6 | **Content** | Help center entry from Settings · **Sleep Data Capturing** section first | independent |

**Constraints that will bite you:**
- **No screen can be skipped ≠ permission cannot be denied** — the OS permission stays refuseable
- **No verified tick** for a precondition Noctra didn't check
- Install instructions are **primary content, not a fallback** — sideloading is the confirmed path
- Onboarding **stays at 5 stored steps** — only the fragments behind 3 and 4 swap
- Cold-start resume must land on the right step after the swap — **test this**

**First task:** the instruction screen itself. Do the remap second, after checking with A.

---

## 4. Shared files — name the owner

| File | Owner | Note |
|---|---|---|
| **`MainActivity`** | **A** | C's cold-start routing change and A's update-check gate both land here — C routes through A |
| **`OnboardingViewModel`** | **A** (`toggleActivity`) / **C** (`updateStep`) | different methods, same file — say something before you push |
| **`AnalyticsDashboardFragment`** | **B** | A's FR-4.4 chart test goes through B |
| **`WindDownNotificationScheduler`** | **A** | B's FR-3.5 follows the existing pattern rather than rewriting it |

Everything else is owned outright.

---

## 5. Day 1 checklist

**You (lead):**
- [ ] Confirm the three area assignments and shared-file owners
- [ ] Set up the repo + `refactor/*` branch convention
- [ ] Send each person their brief + the doc pack
- [ ] Start the SRS revision in parallel — Priorities 1–5 are ready and nothing blocks it

**Each person:**
- [ ] Read docs 1 → 3 in order
- [ ] Read the constraints list (doc 2, bottom)
- [ ] Pick up your first task
- [ ] Confirm your shared-file owners before touching anything shared

**All three, together:**
- [ ] Agree: **ACs = done**, and **the SDD edit ships in the same PR**

---

## 6. What is *not* in scope

| | Status |
|---|---|
| Priorities 7 & 8 | not started — separate track, blocks nothing |
| SDD full revision | folded into each PR, section by section |
| SRS revision | parallel track, led by you |
| FR-1.5 / 3.3 / 3.4 / 3.6 / 4.2 / 4.5 / 5.1 / 5.3 / 5.4 | **cut** — do not build them |
