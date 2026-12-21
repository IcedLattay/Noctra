# Noctra — Test Execution Plan (2 testers, 2–3 days, mixed devices)

*Companion document to `STD - Noctra.md`. The STD contains the test procedures, inputs, expected outputs, and acceptance criteria (plain text). This plan defines who executes what, on what schedule, and where the actual results and evidence are filed under `04_Testing_and_Quality_Assurance/`.*

*IDs: test cases are referenced by their STD Test Case ID (TC-gnn-k). The case numbers in STD Section 3 (3.1 to 3.122) are positions in the document only.*

**Device reality:** Tester A (you) has **only an Android Studio emulator**. Tester B (group member) has a **physical Android phone** (+ wearable). The division below is built around that constraint.

---

## 1. Scope at a Glance

| Item | Count |
| :--- | :--- |
| Functional test cases (STD Section 3, cases 3.1–3.122) | 122 defined — **87 executed this cycle**, 35 formally deferred (see list below; each recorded as `Deferred` in STD A.2 with a one-line justification) |
| NFR tests (tracked in STD Appendix A.2 and A.4) | 15 |
| **STD test items to execute** | **102** |
| System E2E scenarios added by this plan (E2E-1 – E2E-5) | 5 |
| **Grand total to execute** | **107** |

### Formally deferred this cycle (35)

*Deferred under STD §1.2.10 risk-based prioritization. Every SRS requirement that has mapped test cases retains at least one executed test case (see STD A.4). The six requirements with no mapped test case are justified in the untested-requirements table of A.4.*

| Reason group | Test cases (IDs) | Count |
| :--- | :--- | :--- |
| Offline repeats — single shared ConnectivityMonitor pattern, one offline pass retained per module | TC-104-5, TC-107-4, TC-113-3, TC-114-3, TC-122-5, TC-135-5, TC-138-2, TC-310-1 | 8 |
| Validation repeats — same inline/button-disabled pattern already executed in a sibling test | TC-101-3, TC-104-4, TC-107-2, TC-108-3, TC-108-4, TC-113-2, TC-145-5 | 7 |
| Symmetric OFF/Cancel — mirror state of the executed ON/Valid case | TC-109-2, TC-110-2, TC-120-2, TC-219-2 | 4 |
| Costly staging — seed/asset/permission staging disproportionate to risk | TC-116-5, TC-147-1, TC-157-1, TC-201-2, TC-202-2, TC-215-3 | 6 |
| Low-risk edge states — empty/edge UI states with the core path executed | TC-111-2, TC-116-4, TC-119-2, TC-120-3, TC-216-4, TC-217-2 | 6 |
| Not executable as specified / staging unavailable — invalid input unreachable (TC-114-2), no remove affordance (TC-117-2), no tester write path to Health Connect + D+1 clock staging (TC-135-3), 30-day dual-group seed for read-only output (TC-307-1) | TC-114-2, TC-117-2, TC-135-3, TC-307-1 | 4 |
| **Total** | | **35** |

*Also reframed (not deferred): **TC-110-1 Delete Account** now verifies the disabled state — SDD §1.4 keeps Delete Account disabled with an explanation, so the cascade path is not reachable in this build (see STD A.4 untested-requirements table).*

---

## 2. Device Rules (read first)

### Hard rules

| Rule | Reason |
| :--- | :--- |
| **All Health Connect tests → Tester B (phone)** | TC-201-1, TC-201-3, TC-201-4, TC-202-1 (TC-201-2 and TC-202-2 deferred), all of Module 3 (TC-212 to TC-218) require Health Connect with sleep/HR data. The emulator only has this if it runs a Google Play image — and it still has **no wearable feeding it data**. |
| **All wearable / real sleep-data tests → Tester B (phone)** | Gadgetbridge + band pairing, companion sleep card (TC-135-1), full night cycle (E2E-2) need a real paired device or last night's real data. |
| **Performance tests (TC-137-1, TC-144-1, TC-164-1, TC-165-1, TC-167-1) → measured on Tester B's phone** | Emulator timings are not representative (host CPU, JIT, no thermal throttling) — numbers would be indefensible in the report. A may run emulator timings only as supplementary data, clearly labeled. |
| **Anything needing two devices at once → emulator + phone together** | Friend/leaderboard tests: Account A on the emulator, Account B on the phone. This works perfectly with your setup. |

### Emulator advantages (use them)

| Advantage | Tests that benefit |
| :--- | :--- |
| Easy clock control (Settings → Date & time, or adb) | **3:59 AM / 4:00 AM boundary tests** (TC-122-8, TC-122-9, TC-124-4, TC-124-5) — run these on the emulator at night while Tester B sleeps; no need to stay up until 4 AM |
| `adb exec-out screencap` + `adb logcat -d` | Bulk evidence capture, faster than manual phone screenshots |
| API 28 AOSP image without Health Connect | **TC-201-4 (Health Connect not installed)** — natural fit; also min-SDK (API 28) compatibility smoke per STD §2.3 |
| Snapshot / reset | Fresh-account state for onboarding tests without re-seeding |

### Emulator setup (Day 0 / first hour)

1. **AVD 1 (primary):** Pixel-class device, **Google Play image, API 34 or later** (in use: Pixel 9 Pro, **API 37** Google Play) — gives you Health Connect for UI-state checks, notifications, and general functional testing.
2. **AVD 2 (secondary):** **API 28 AOSP image** — min-SDK compliance smoke + the "Health Connect not installed" scenario.
3. Install the Noctra APK (`com.noctra.app`) on both; confirm `adb logcat` capture.
4. Disable automatic date & time on AVD 1 (needed for boundary tests).
5. Emulator performance numbers: **record, but label as supplementary** — the report uses phone numbers.

### Phone setup (Tester B, Day 0 / first hour)

1. Developer options → USB debugging (for `adb logcat` evidence).
2. Install APK; install/verify **Health Connect**; pair wearable (Gadgetbridge + brand app syncing).
3. Grant Noctra sleep + heart-rate read permissions.
4. "Stay awake while charging" enabled (night tests).
5. Confirm synthetic-data fallback: if the wearable can't produce a signal, STD §2.3 permits synthetic sleep/HR injection — agree the method before Day 1.

### Contingency: no Health Connect on the emulator

- TC-150-1 / TC-152-1 (setup instructions, onboarding summary badge): the badge still renders showing *not-granted* status — execute and record actual state. If the TC strictly requires a granted badge, borrow the phone for those two tests (30 min slot).
- If synthetic sleep-data injection proves impossible on the phone too, Module 3 falls back to: real night of wearable data on Day 1 → execute Day 2 morning (already the plan).

---

## 3. Team Division

### Tester A — emulator — 54 items (52 STD + 2 E2E)

| Area | Test Cases | Count | Result Folder |
| :--- | :--- | :--- | :--- |
| Auth & onboarding core (minus Health Connect grant; deferrals applied) | TC-101-1, TC-101-2, TC-101-4, TC-101-5, TC-104-1 … TC-104-3, TC-107-1, TC-107-3, TC-108-1, TC-108-2, TC-114-1, TC-116-1 … TC-116-3, TC-117-1, TC-119-1, TC-119-3, TC-150-1, TC-152-1 | 20 | 01 |
| Settings & toggles | TC-115-1, TC-120-1, TC-219-1 | 3 | 01 |
| Account & help | TC-109-1, TC-110-1 (disabled-state), TC-154-1, TC-156-1, TC-156-2, TC-158-1 | 6 | 01 |
| Profile | TC-111-1, TC-113-1 | 2 | 01 |
| Module 4 — Analytics (SQL-seeded data, no Health Connect needed) | TC-301-1, TC-301-2, TC-302-1, TC-306-1, TC-308-1, TC-309-1 | 6 | 01 |
| Module 2 — Streak rules & shop *(moved from B; SQL token/streak seeds only; leaderboard pinned-rank case needs 11+ SQL-seeded ranked users)* | TC-131-1, TC-139-1 … TC-139-3, TC-140-1, TC-140-2, TC-143-1 | 7 | 01 |
| Performance NFR *(executed on the phone, see Rule 3)* | TC-137-1, TC-144-1, TC-164-1, TC-165-1, TC-167-1 | 5 | 03 |
| Security NFR (device-agnostic: PostgREST call, logcat, network capture) | TC-149-1, TC-3.5.7, TC-3.5.8 | 3 | 02 |
| System E2E | E2E-4 (account lifecycle), E2E-5 (update journey) | 2 | 02 |
| **Total** | | **54** | |

*Tester A drafts the **03_Performance_Testing_Report** (using timings captured by B on the phone).*

### Tester B — physical phone — 52 items (50 STD + 2 E2E)

| Area | Test Cases | Count | Result Folder |
| :--- | :--- | :--- | :--- |
| Health Connect permissions | TC-201-1, TC-201-3, TC-201-4, TC-202-1 | 4 | 01 |
| Module 2 — Gamified Nightly Engagement (incl. companion + wearable sync; deferrals applied) | TC-122-1 … TC-122-4, TC-122-6 … TC-122-9, TC-123-1, TC-124-1 … TC-124-7, TC-135-1, TC-135-2, TC-135-4, TC-136-1, TC-138-1, TC-142-1, TC-142-2, TC-145-1 … TC-145-4, TC-146-1, TC-148-1 | 29 | 01 |
| Module 3 — Sleep Quality (Health Connect data) | TC-212-1, TC-214-1, TC-215-1, TC-215-2, TC-215-4, TC-216-1 … TC-216-3, TC-217-1, TC-218-1 | 10 | 01 |
| Reliability / external NFR | TC-125-1, TC-125-2, TC-127-1, TC-207-1, TC-220-1, TC-3.5.14, TC-3.5.15 | 7 | 02 |
| System E2E | E2E-1 (first-run journey incl. Health Connect), E2E-2 (full night cycle) | 2 | 02 |
| **Total** | | **52** | |

*Tester B drafts the **02_Integration_System_and_Regression_Testing** deliverable (including the master Defect Log) and captures the performance timings for A's report.*

### Joint (scheduled together)

| Area | Test Cases | Count | Result Folder |
| :--- | :--- | :--- | :--- |
| Friend / leaderboard tests (emulator + phone, one account each) | TC-142-1, TC-142-2, TC-145-1 … TC-145-4, TC-146-1, TC-148-1 | 8 *(in B's count, both present)* | 01 |
| System E2E | E2E-3 (social cycle) | 1 | 02 |
| Final regression pack + sign-off | Section 8 | ~10 | 02 |

---

## 4. Where Results Go — `04_Testing_and_Quality_Assurance/`

```
04_Testing_and_Quality_Assurance/
├── 01_Functional_Testing_Results/
│   └── Functional_Testing_Results.md            ← one self-contained document,
│                                                  evidence embedded inline
├── 02_Integration_System_and_Regression_Testing/
│   └── Integration_System_and_Regression_Testing.md
└── 03_Performance_Testing_Report/
    └── Performance_Test_Report.md
```

*Each folder holds exactly one document. Screenshots, SQL outputs, and Logcat excerpts are pasted **inside** the document next to the result they prove, under a caption stating the value shown. There are no separate evidence files in the final deliverable.* While testing, stage raw captures in `04_Testing_and_Quality_Assurance/_staging/TC-ID/` and delete `_staging` before submission once everything is embedded.

### Decision rule — which folder does a result go to?

1. **Does it measure a timing / load / throughput / error-rate metric?** → **03_Performance_Testing_Report**
2. **Is it an external-boundary test (Health Connect, GitHub Releases API, WorkManager/background, RLS/HTTPS/token security, offline), a cross-module end-to-end scenario, or any regression/retest run?** → **02_Integration_System_and_Regression_Testing**
3. **Everything else — single-feature UI/logic verification from STD Section 3?** → **01_Functional_Testing_Results**

### Exact mapping

| Source | Tests | Destination |
| :--- | :--- | :--- |
| STD Section 3 (87 executed functional TCs; 35 deferred per A.2) | Module 1–4 test cases | **01** |
| STD NFR — performance | TC-167-1 (launch ≤3 s), TC-164-1 (transitions ≤300 ms), TC-144-1 (leaderboard refresh ≤3 s), TC-137-1 (Lottie ≤1 s), TC-165-1 (status feedback timing) | **03** |
| STD NFR — security boundary | TC-149-1 (RLS), TC-3.5.7 (token storage), TC-3.5.8 (HTTPS) | **02** |
| STD NFR — reliability / system | TC-220-1 (WorkManager), TC-207-1 (retry/backoff), TC-125-1 (reward consistency), TC-125-2 (streak accuracy), TC-127-1 (update check), TC-3.5.14 (offline audioscape), TC-3.5.15 (three-part errors) | **02** |
| New system scenarios | E2E-1 – E2E-5 (Section 7) | **02** |
| Regression pack + defect retests | Section 8 | **02** |
| Defect / issue log, corrective actions, retest results | Found during functional testing → doc 01 §4; during integration/system/regression → doc 02 §6; during performance → doc 03 §8 | **the document where the defect was found** |

**Cross-referencing:** the functional results in **01** double as integration evidence for boundary points (e.g., TC-216-1 shows the Health Connect sync integration). In **02**, include an *Integration Coverage Matrix* (integration point → covering TC ID → document where its result lives) instead of duplicating results.

### Evidence rules (per submission requirements)

> **A screenshot showing a test was conducted is NOT sufficient evidence.** Every result entry must contain all four:

| # | Element | Example |
| :--- | :--- | :--- |
| 1 | **Expected** (from STD) | `session_date = previous day (D-1)` |
| 2 | **Actual — concrete observed value** | `session_date = 2026-12-10 when run at 03:59 on 2026-12-11` |
| 3 | **Verdict against acceptance criteria** | `Met — matches expected` / `Not met — INC-004` |
| 4 | **Artifact that displays the value** | SQL row output, logcat excerpt with timestamps, annotated screenshot highlighting the value, timing measurement with number |

- Evidence is **embedded directly in the document** next to the Actual result: paste the screenshot under a caption that states the value it proves, and paste SQL results and Logcat excerpts as quoted text blocks.
- Stage raw captures while testing in `_staging/TC-ID/` (named by TC ID), embed them, then delete `_staging` before submission.
- **Record the device for every result** (e.g., `Device: Pixel 9 Pro API 37 / emulator API 37`) — performance results must state `Device: physical phone (model)`.
- The **STD stays plain text** — no evidence goes into `STD - Noctra.md`. STD Appendix A.2 keeps only the summary row; its Evidence column points to this document (e.g., `see 01 Functional Testing Results, TC-122-8`).

---

## 5. Schedule — 3-Day Plan (compressible to 2)

*Parallel on two devices: A on emulator, B on phone.*

### Day 1 — Setup, Module 1, settings, joint social session, Module 2 night run

| Time | Tester A (emulator) | Tester B (phone) |
| :--- | :--- | :--- |
| 08:00–09:00 | **Joint:** AVD + phone setup, 3 accounts created, SQL seed data, smoke test (login → home → companion → profile) | same |
| 09:00–12:30 | TC-101-1, TC-101-2, TC-101-4, TC-101-5, TC-104-1 … TC-104-3, TC-107-1, TC-107-3, TC-108-1, TC-108-2, TC-114-1, TC-116-1 … TC-116-3, TC-117-1, TC-119-1, TC-119-3 (18 TCs after deferrals: register, login, reset, bedtime, activities, sequence, edit) | TC-201-1, TC-201-3, TC-201-4 + TC-202-1 (4 Health Connect TCs); TC-135-1, TC-135-2, TC-135-4, TC-136-1, TC-138-1 (companion, 5 TCs) |
| 12:30–13:30 | Break | Break |
| 13:30–15:30 | TC-150-1, TC-152-1 (2) + TC-115-1, TC-120-1, TC-219-1 (3) + TC-109-1, TC-110-1, TC-154-1, TC-156-1, TC-156-2, TC-158-1 (6) = 11 TCs, plus TC-131-1, TC-139-1 … TC-139-3, TC-140-1, TC-140-2 (6 moved from B) = 17 TCs | Seed streak values via SQL (2/3/6/7/13/14); prep Module 3 morning state |
| 15:30–16:30 | **Joint session:** friend + leaderboard tests — TC-142-1, TC-142-2, TC-145-1 … TC-145-4, TC-146-1, TC-148-1 (8 TCs), emulator = Account A, phone = Account B | same |
| 16:30–18:00 | TC-111-1, TC-113-1 (2 TCs) + E2E-4 (account lifecycle); draft 03 report skeleton | **Capture perf timings on phone: TC-137-1, TC-144-1, TC-164-1, TC-165-1, TC-167-1** (send numbers to A) |
| 18:00–19:00 | Dinner | Dinner |
| 19:00–23:00 | *(rest — emulator free for B)* | TC-122-1 … TC-122-4, TC-122-6 … TC-122-9, TC-123-1 (9 TCs), TC-124-1 … TC-124-7 (7) — start/complete routine tests inside the routine window |
| 23:00–23:30 | **Boundary tests on the emulator** (B drives, A's AVD): TC-122-8, TC-122-9, TC-124-4, TC-124-5 via clock change (auto-time off → 03:59 → run → 04:00 → run; record method as evidence). Fallback: real 03:59/04:00 runs on the phone | same |

### Day 2 — Module 3 (morning), Module 4, NFR, system E2E

| Time | Tester A (emulator) | Tester B (phone) |
| :--- | :--- | :--- |
| 07:00–08:00 | Prep: SQL-seed 30-day sleep history for analytics, and 11+ ranked friend accounts for the leaderboard pinned-rank test | TC-217-1, TC-218-1 (morning notification — needs prior-night state) |
| 08:00–09:30 | TC-143-1 (leaderboard, user pinned outside top 10) | TC-216-1 … TC-216-3 (sleep sync); **09:00: provisional-score check (TC-214-1)** |
| 09:30–12:00 | Module 4: TC-301-1, TC-301-2, TC-302-1, TC-306-1, TC-308-1, TC-309-1 (6 TCs; fresh account for <14-day placeholder) | TC-212-1, TC-214-1, TC-215-1, TC-215-2, TC-215-4 (5 sleep score states) |
| 12:00–13:00 | Break | Break |
| 13:00–15:30 | Security NFR: TC-149-1 (PostgREST cross-user call), TC-3.5.7 (logcat token check), TC-3.5.8 (HTTPS capture) + **E2E-5** (update journey) | Reliability NFR: TC-125-1, TC-125-2, TC-127-1, TC-207-1, TC-220-1, TC-3.5.14, TC-3.5.15 (workers, consistency, streak accuracy, update check, audioscape, error messages) |
| 15:30–17:00 | Compile 03 report from B's phone timings (add supplementary emulator numbers if useful) | E2E-2 prep (night cycle); cross-check Module 3 results |
| **17:00** | — | **finalized-score check (TC-214-1, ~5:00 PM re-finalization)** |
| 17:00–18:00 | **Both:** record defects found so far in the Defect Tracking Log of the relevant document (01 §4 / 02 §6 / 03 §8) | same |
| 19:00–21:00 | **Joint:** E2E-1 (B drives phone, full first-run journey), E2E-3 (social cycle); start E2E-2 night cycle | same |
| 21:00–22:00 | Draft 03 Performance Test Report | Draft integration/system/regression document |

### Day 3 — Defect retest, regression, packaging

| Time | Activity (both) |
| :--- | :--- |
| 08:00–10:00 | Retest every defect logged (corrective actions verified); record results in the same Defect Tracking Log row, cross-checked in 02's regression suite |
| 10:00–11:30 | Run the **regression pack** (Section 8) — A on emulator, B on phone, both accounts |
| 11:30–13:00 | Gap check: every STD A.4 REQ row has an executed test, except the six requirements listed as untested in A.4; no empty Actual/Status cells in results docs |
| 13:00–15:00 | Package deliverables: three self-contained documents with all evidence embedded; delete `_staging` |
| 15:00–16:00 | Cross-review (A reviews B's files, B reviews A's), sign-off |

### Compressing to 2 days

- **Move** Day 3 morning (retest + regression) → **Day 2, 21:00–23:00**.
- **Move** report drafting → in-progress during every evening block (write each result immediately after execution — do not batch).
- **Merge** E2E-4/E2E-5 into Day 2 afternoon gaps.
- Result: Day 1 = setup + Module 1 + settings + social + night routine; Day 2 = Module 3 morning + Module 4 + NFR + E2E + retest + regression + packaging. Viable **only if** results are written as you go and SQL seeds are prepared the night before.

---

## 6. Per-Test Workflow (repeat for every test case)

1. **Read** the STD test case: Purpose → Inputs → Expected Outputs → Procedure.
2. **Set preconditions** (account state, network, clock, permissions, seeded data, **correct device**).
3. **Execute** the procedure steps exactly as written.
4. **Capture evidence per Section 4 rules** — the artifact must show the *value*, not just the screen.
5. **Compare** Actual vs Expected → verdict against acceptance criteria.
6. **Write the result immediately** into the correct document (01/02/03), embedding the evidence inline, with all four evidence elements + device used.
7. **If Fail:** add a row to the Defect Tracking Log of the document you are working in (01 §4, 02 §6, or 03 §8) with ID INC-xxx, TC ID, device, steps to reproduce, expected vs actual, severity, and corrective action. **Retest** after the fix and record the result in the same row, cross-referencing it in 02's regression suite if a full regression run is needed.
8. **STD update (end of day, plain text only):** fill A.2 Actual/Status columns as a summary index; Evidence column = pointer to QA folder. Log runs in A.1; incidents in A.3.

---

## 7. System E2E Scenarios (new — filed in 02)

| ID | Journey | Steps covered | Owner / Device |
| :--- | :--- | :--- | :--- |
| E2E-1 | First-run journey | Register → OTP → bedtime → routine select/sequence → Health Connect grant → setup instructions → summary → home | B / phone |
| E2E-2 | Full night cycle | Start routine → complete → rewards/streak → morning sleep sync → sleep score → analytics next day | B / phone |
| E2E-3 | Social cycle | Send request (emulator) → accept (phone) → leaderboard populated → decline path → refresh | Joint / both devices |
| E2E-4 | Account lifecycle | Logout → login → edit profile → Delete Account attempt (disabled state per TC-110-1) → register a fresh account | A / emulator |
| E2E-5 | Update journey | Update offered → download → checksum → install → PENDING session survives → resume | A / emulator |

*Each E2E result: entry point, full path taken, actual states observed at each hop, artifacts at each hop, verdict, device used.*

---

## 8. Regression Pack (run on final day — filed in 02)

Smoke set re-run after all fixes; all must pass before sign-off. Run the full set on **both devices** where possible (A on emulator, B on phone — this doubles as an emulator-vs-phone consistency check):

1. TC-104-1 Login valid → correct destination
2. TC-116-1 Routine select minimum bound
3. TC-122-1 Start routine in window
4. TC-124-1 Complete routine → ledger row written
5. TC-216-1 Sleep sync success *(phone)*
6. TC-135-1 Companion renders with data *(phone)*
7. TC-139-1 Shop purchase with sufficient tokens
8. TC-142-1 Leaderboard populated
9. TC-156-1 Update check runs outside session
10. TC-301-1 Analytics dashboard populated

---

## 9. Coordination Points (must be scheduled together)

1. **Friend/leaderboard session** (8 TCs) — Day 1, 15:30–16:30; emulator = Account A, phone = Account B.
2. **Performance slot** — Day 1, 16:30–18:00: B captures TC-137-1, TC-144-1, TC-164-1, TC-165-1, TC-167-1 timings on the phone and sends the numbers to A for the 03 report.
3. **Night boundary tests** — Day 1, 23:00: B uses A's emulator (A resting) for the clock-change tests; fallback is real 03:59/04:00 runs on the phone.
4. **Sleep-data dependency:** B pairs the wearable on Day 0 so a real night of data exists for Day 2 morning; if not possible, inject synthetic sleep data per STD §2.3 before Day 1's night session.
5. **Delete Account (TC-110-1, A):** disabled-state test — use the disposable account only and verify that no data is deleted; never the shared friend account.
6. **Shared Supabase:** both write seeds/results — announce before running SQL UPDATEs so you don't overwrite each other's test data.

---

## 10. Test-Data Shortcuts (avoid waiting days)

| Need | Shortcut | Device |
| :--- | :--- | :--- |
| Streak tiers 3/7/14 (TC-124-6) | Set `streak_count` via SQL (2/3/6/7/13/14), then complete one routine | phone |
| Shop purchase / equip (TC-139-1 … TC-139-3, TC-140-1, TC-140-2 — Tester A) | Set `token_balance` via SQL, then buy and equip on the emulator | emulator |
| 3:59 / 4:00 AM session date (TC-122-8, TC-122-9, TC-124-4, TC-124-5) | Disable auto-time, set clock manually; document method as evidence. Real-time fallback only if the app rejects the changed clock | **emulator (easiest)** |
| Morning notification without a real night (TC-217-1, TC-218-1) | Leave sleep data missing + toggle ON; run at morning hour | phone |
| Provisional vs finalized score (TC-214-1) | Run at ~09:00 (provisional) and ~17:00 (finalized) on Day 2 | phone |
| 14-day analytics placeholder (TC-306-1) | Fresh account with <14 days of seeded rows | either |
| 30-day trend (TC-301-1) | Seed 30 days of `sleep_records` via SQL | either |
| Missed-night streak behavior (TC-125-2) | Seed missed `routine_sessions` rows, trigger/await `MissedSessionCheckerWorker` | either |
| RLS cross-user access (TC-149-1) | PostgREST request as User A for User B's row → expect 403/empty | either |
| Offline (any "No internet" TC) | Airplane mode (phone) / emulator network off in extended controls; Logcat must show **no** network attempt | either |
| Health Connect not installed (TC-201-4) | Use the API 28 AOSP image — no Health Connect present | **emulator** |

---

## 11. Definition of Done

- [ ] All 107 results written into the three documents with the four evidence elements (expected, concrete actual value, verdict, value-showing artifact) + device used, evidence embedded inline (the 35 deferred TCs are recorded as Deferred in STD A.2 and need no result entries)
- [ ] Performance results (03) sourced from **physical phone** measurements, with workload, response times, throughput, and error rate stated
- [ ] Defect Tracking Logs complete (01 §4, 02 §6, 03 §8): every defect with corrective action + retest result
- [ ] Regression pack: 10/10 pass after fixes (both devices where applicable)
- [ ] Integration Coverage Matrix in 02 cross-references every external boundary
- [ ] STD A.2 filled as plain-text summary index (no evidence files in the STD)
- [ ] Both testers cross-review and sign off
