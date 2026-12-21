# Noctra — Integration, System and Regression Testing

*Deliverable: `04_Testing_and_Quality_Assurance/02_Integration_System_and_Regression_Testing/`*
*Companion to `STD - Noctra (2).md`. Records the tests that sit above plain functional testing: integration tests (the app against external systems), system tests (complete journeys across modules), and regression runs after defect fixes.*
*Owner: Tester B (per `TEST-PLAN-Noctra-1.md`). This document also holds the **master Defect Log** for integration/system/regression findings; defects found in functional testing are logged in doc 01 §4, defects found during performance testing in doc 03 §8.*

---

## 1. Introduction and Scope

**Purpose.** This document covers three testing levels: integration tests (Noctra against Supabase, Health Connect, WorkManager/AlarmManager, GitHub Releases, Gadgetbridge), system tests (five end-to-end journeys, E2E-1 to E2E-5), and regression tests (the 10-test smoke pack plus re-verification of every logged defect).

**Scope this cycle.** 10 non-functional integration/reliability/security test cases from STD Appendix A.2, 5 system E2E scenarios defined in `TEST-PLAN-Noctra-1.md` §7, the 10-test regression pack (§7 of this document) and a retest row for every defect logged in any deliverable.

**Relationship to other deliverables.** Per-feature functional results live in `01_Functional_Testing_Results.md`; performance timings live in `03_Performance_Test_Report.md`. Where a functional test also demonstrates an integration point, this document cross-references it through the Integration Coverage Matrix (§3) instead of duplicating the result.

**Evidence standard.** Same as doc 01: every result carries **Expected** (from the STD), **Actual — the concrete observed value**, **Verdict** against the acceptance criteria, and an **artifact that displays the value** (embedded inline under a caption stating that value), plus the **device used**. A screenshot showing only that a test was conducted is not sufficient. Stage raw captures in `_staging/TC-ID/`, embed them, delete `_staging` before submission. The STD stays plain text.

---

## 2. Test Environment

| Element | Configuration |
| :--- | :--- |
| Emulator | *AVD 1: Pixel 9 Pro, API 37 Google Play (Health Connect present); AVD 2: API 28 AOSP (no Health Connect — min-SDK smoke)* |
| Physical phone | *model ______, Android ______, wearable paired via Gadgetbridge (Tester B)* |
| Build under test | *`com.noctra.app`, versionName ______* |
| Boundary tooling | *`adb logcat`, network capture (HTTPS check), Supabase SQL editor + Auth/PostgREST logs, GitHub Releases API, WorkManager worker logs* |
| Test accounts | *Account A (emulator), Account B (phone), disposable account* |
| Test period | *______* |

---

## 3. Integration Coverage Matrix

*Each external boundary → the test case that covers it → the document where its result lives. Results are not duplicated here.*

| Integration Boundary | Covering Test Case(s) | Result Lives In |
| :--- | :--- | :--- |
| Supabase Auth (register / login / reset) | TC-101-1, TC-104-1, TC-107-1, TC-108-1 | 01 (Module 1) |
| Health Connect — permission grant | TC-201-1, TC-201-3, TC-201-4, TC-202-1 | 01 (Module 1) |
| Health Connect — sleep/HR read & sync | TC-216-1, TC-216-2, TC-216-3, TC-214-1, TC-215-1/-02/-04 | 01 (Module 3) |
| Wearable data source (Gadgetbridge) | TC-135-1, TC-216-1, E2E-2 | 01 (Module 3), 02 (E2E-2) |
| GitHub Releases API (update check) | TC-156-1, TC-156-2, TC-158-1 | 01 (Module 1) |
| GitHub Releases — download / checksum / install | E2E-5 | 02 |
| WorkManager / AlarmManager background | TC-220-1, TC-207-1, TC-125-2, TC-120-1 | 02 (§4), 01 (toggle) |
| Supabase security — Row Level Security | TC-149-1 | 02 (§4) |
| Supabase security — session token storage | TC-3.5.7 | 02 (§4) |
| Supabase security — HTTPS transport | TC-3.5.8 | 02 (§4) |
| Offline behavior (ConnectivityMonitor) | TC-101-5 (Module 1), TC-124-3 (Module 2); repeats deferred per §1.2.10 | 01 |
| PostgREST writes (routine / reward / inventory) | TC-124-1, TC-139-1, TC-140-1 | 01 (Module 2) |
| System notifications (morning sleep score) | TC-217-1, TC-218-1 | 01 (Module 3) |
| Full cross-module journeys | E2E-1 – E2E-5 | 02 (§5) |

---

## 4. Integration and Reliability Results

*Expected results are from STD Appendix A.2. Fill Actual with the concrete observed value (logcat excerpt, SQL output, HTTP status), Verdict, and the embedded evidence with its caption.*

### 4.1 Security

| TC ID | Test Name | Expected Result (STD) | Actual Result | Verdict | Evidence (caption: the value it proves) | Device |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC-149-1 | RLS – No Cross-User Access | Access denied for other users |  |  |  | Emulator (API 37) |
| TC-3.5.7 | Session Token Storage | Private storage only; not in logs |  |  |  | Emulator (API 37) |
| TC-3.5.8 | HTTPS Communication | All traffic over HTTPS |  |  |  | Emulator (API 37) |

### 4.2 Reliability

| TC ID | Test Name | Expected Result (STD) | Actual Result | Verdict | Evidence (caption: the value it proves) | Device |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC-220-1 | WorkManager Background Scheduling | Workers execute at scheduled times |  |  |  | Phone |
| TC-207-1 | Worker Retry / Backoff | Failed retried; others complete |  |  |  | Phone |
| TC-125-1 | Reward / Inventory Consistency | One equipped outfit; no mismatch |  |  |  | Phone |
| TC-125-2 | Streak Accuracy Across Missed Nights | Warning flag / reset correct |  |  |  | Phone |
| TC-127-1 | In-App Update Check | Check runs; deferred during session |  |  |  | Phone |
| TC-3.5.14 | Offline Audioscape Playback | Audio plays offline |  |  |  | Phone |
| TC-3.5.15 | Three-Part Error Messages | Three-part, dismissible messages |  |  |  | Phone |

---

## 5. System End-to-End Scenarios (E2E-1 – E2E-5)

*Per scenario: entry point, full path taken, the state observed at each step, the artifact captured at each step, verdict, device used. One artifact per hop at minimum; embed them inline with captions.*

| ID | Journey | Entry Point | Steps Covered | Owner / Device | Full Path & States Observed | Artifacts at Each Hop | Verdict |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| E2E-1 | First-run journey | Register screen | Register → OTP → bedtime → routine select/sequence → Health Connect grant → setup instructions → summary → home | B / phone |  |  |  |
| E2E-2 | Full night cycle | Companion home | Start routine → complete → rewards/streak → morning sleep sync → sleep score → analytics next day | B / phone |  |  |  |
| E2E-3 | Social cycle | Add-friend sheet (emulator) | Send request (emulator) → accept (phone) → leaderboard populated → decline path → refresh | Joint / both devices |  |  |  |
| E2E-4 | Account lifecycle | Login screen | Logout → login → edit profile → Delete Account attempt (disabled state per TC-110-1) → register a fresh account | A / emulator |  |  |  |
| E2E-5 | Update journey | App launched (older build) | Update offered → download → checksum → install → PENDING session survives → resume | A / emulator |  |  |  |

---

## 6. Defect Tracking Log

*Master defect log for this document. Add a row immediately on failure; fill corrective action and retest after the fix, and cross-reference the retest in §7 if a full regression run is required. Functional defects: doc 01 §4. Performance defects: doc 03 §8.*

| Defect ID | TC ID | Device | Steps to Reproduce | Expected vs Actual | Severity | Corrective Action | Retest Result |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
|  |  |  |  |  |  |  |  |

---

## 7. Regression Pack and Retests

### 7.1 Smoke pack (10 tests, run on final day — both devices where possible)

*All 10 must pass before sign-off. Running the set on both devices doubles as an emulator-vs-phone consistency check.*

| # | TC ID | Test Name | Expected Result (STD) | Device | Emulator Run | Phone Run |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | TC-104-1 | Login – Valid, Onboarded | Route to CompanionFragment | Emulator (API 37) |  |  |
| 2 | TC-116-1 | Select Activities – Min Bound (1) | Continue enabled | Emulator (API 37) |  |  |
| 3 | TC-122-1 | Start Routine – Valid In-Window | PENDING row; timer starts | Phone |  |  |
| 4 | TC-124-1 | Complete Routine – Valid Completion | COMPLETED; tokens \= 100×mult; streak \+1 | Phone |  |  |
| 5 | TC-216-1 | Sync Sleep Data – Success | One sync; Synced state; no duplicate | Phone |  |  |
| 6 | TC-135-1 | View Companion – Valid Return | Stage, XP, tokens, Lottie rendered | Phone |  |  |
| 7 | TC-139-1 | Purchase Shop Item – Sufficient Tokens | Balance decremented; inventory row | Emulator (API 37) |  |  |
| 8 | TC-142-1 | View Leaderboard – Populated | Ranked by streak; top 10 | Emulator + phone (joint) |  |  |
| 9 | TC-156-1 | App Updates – Available | Update offer; download; checksum verified | Emulator (API 37) |  |  |
| 10 | TC-301-1 | Analytics Dashboard – Populated | All sections from one snapshot | Emulator (API 37) |  |  |

*Run the pack on **both devices** where the flow is feasible (the Device column shows the assigned primary); rows 5 and 6 depend on Health Connect / wearable data and are phone-only. A pack run is `Met` only if every executed cell matches the expected result.*

### 7.2 Defect retests

*One row per defect logged anywhere (01 §4, 02 §6, 03 §8), retested after the corrective action:*

| INC ID | Original TC | Fix Verified On | Retest Result | Full Regression Needed? |
| :--- | :--- | :--- | :--- | :--- |
|  |  |  |  |  |

---

## 8. Summary and Conclusion

| Category | Count |
| :--- | :--- |
| Integration/reliability/security NFR tests executed (§4) | 10 |
| System E2E scenarios executed (§5) | 5 |
| Regression pack tests executed (§7.1) | 10 |
| Defects logged in this document (§6) | *____* |
| Defects retested to pass (§7.2) | *____* |

**Conclusion.** *____ (state boundary coverage from the matrix in §3, E2E outcomes, regression 10/10 status, and any residual risk)*
