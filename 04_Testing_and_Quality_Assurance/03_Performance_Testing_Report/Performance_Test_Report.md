# Noctra — Performance Test Report

*Deliverable: `04_Testing_and_Quality_Assurance/03_Performance_Testing_Report/`*
*Records the five non-functional performance tests from STD Section 3 / Appendix A.2 (TC-gnn-k IDs). All timings are measured on the **physical phone**; emulator numbers may appear only in §7, clearly labeled as supplementary. Evidence is embedded inline.*
*Owner: Tester A (per `TEST-PLAN-Noctra-1.md`), using timings captured by Tester B on the physical phone (Day 1, 16:30–18:00 performance slot).*

---

## 1. Introduction and Objectives

**Purpose.** Verify that Noctra meets its performance thresholds as specified in the SRS non-functional requirements and stated in STD Appendix A.2: app launch, screen transitions, leaderboard refresh, companion animation, and status feedback states.

**Objectives.**

1. Measure each timing under a defined workload on the physical phone, with repeated runs.
2. Compare every measured value against its threshold and state a verdict per test.
3. Report the pass rate across runs, and state where throughput applies or does not.
4. File any threshold miss as a defect in §8 with a corrective action and retest.

**Scope note (throughput and error rate).** This app is a single-user mobile client; no server-side load test is in scope, so **throughput (requests/sec) does not apply** — it is explicitly stated as *N/A* rather than left blank. The **error rate** is reported as the **pass rate across repeated runs** of each timing test (runs within threshold ÷ total runs).

---

## 2. Test Environment

| Element | Configuration |
| :--- | :--- |
| Device under test | *physical phone, model ______, Android ______ (required — emulator timings are not representative)* |
| Supplementary device | *emulator API 37 (results labeled supplementary, §7 only)* |
| Build under test | *`com.noctra.app`, versionName ______* |
| Network | *normal Wi-Fi, ______ Mbps; no throttling unless a test states otherwise* |
| Measurement tools | *adb Logcat timestamps, Android Studio profiler, stopwatch / video frame count, Supabase API logs* |
| Test period | *______ (Day 1, 16:30–18:00 performance slot; repeats as needed)* |

---

## 3. Performance Requirements

| TC ID | Performance Requirement | Threshold (STD A.2) |
| :--- | :--- | :--- |
| TC-167-1 | App launch — correct start destination after cold start | ≤ 3 seconds |
| TC-164-1 | Screen transition — Navigation Component transition after user tap | ≤ 300 ms |
| TC-144-1 | Leaderboard refresh — updated list after manual pull-to-refresh | ≤ 3 seconds |
| TC-137-1 | Companion Lottie animation — load and play; evolution transition | ≤ 1 second; no frame drops |
| TC-165-1 | Status feedback — loading / success / error / retry states appear on the covered flows | states shown (qualitative) |

---

## 4. Method and Workload

| TC ID | How Measured | Runs | Workload / Preconditions |
| :--- | :--- | :--- | :--- |
| TC-167-1 | Logcat timestamp of process start → start destination rendered; 5 cold starts | 5 | app killed between runs; logged-in state; normal Wi-Fi |
| TC-164-1 | Logcat/profiler: tap timestamp → transition settled; 5 taps across fixed screens | 5 | same navigation route each run; warm app |
| TC-144-1 | Logcat/profiler: refresh gesture → list re-rendered; 5 refreshes | 5 | 11+ ranked friend accounts seeded (SQL); normal Wi-Fi |
| TC-137-1 | Video frame count / profiler: animation trigger → first full frame; 5 plays | 5 | companion screen with Lottie asset cached |
| TC-165-1 | Visual check of loading/success/error/retry states on each covered flow | 1 per flow | flows: registration, login, routine completion, morning sync, friend request |

- Every run is recorded individually (raw values in the table below); report **min / median / max** and the **pass rate** (runs within threshold ÷ total runs).
- Raw captures staged in `_staging/TC-ID/`, embedded here with captions, then deleted before submission.
- **Throughput: N/A** (see §1 scope note).

---

## 5. Results

*Fill each run with the measured value and its unit; state the verdict per threshold. Evidence = the timing artifact (logcat excerpt with timestamps, profiler screenshot, video frame count) embedded next to the row under a caption stating the measured value.*

| TC ID | Threshold | Run 1 | Run 2 | Run 3 | Run 4 | Run 5 | Min / Median / Max | Pass Rate | Verdict | Evidence (caption: the measured value) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC-167-1 | ≤ 3 s |  |  |  |  |  |  |  |  |  |
| TC-164-1 | ≤ 300 ms |  |  |  |  |  |  |  |  |  |
| TC-144-1 | ≤ 3 s |  |  |  |  |  |  |  |  |  |
| TC-137-1 | ≤ 1 s |  |  |  |  |  |  |  |  |  |
| TC-165-1 | states shown |  |  |  |  |  |  |  |  |  |

*Device for every row: physical phone (model ______).*

---

## 6. Analysis

*Per threshold: meets or misses; worst observed value; margin against the threshold; any pattern (first run vs later runs, cold vs warm). Link a miss to its INC ID in §8.*

| TC ID | Meets Threshold? | Worst Observed | Margin | Notes |
| :--- | :--- | :--- | :--- | :--- |
| TC-167-1 |  |  |  |  |
| TC-164-1 |  |  |  |  |
| TC-144-1 |  |  |  |  |
| TC-137-1 |  |  |  |  |
| TC-165-1 |  |  |  |  |

---

## 7. Supplementary Emulator Numbers

*Clearly labeled as supplementary — emulator timings are host-dependent and are never used for the verdicts in §5/§6.*

| TC ID | Threshold | Emulator Runs (5) | Min / Median / Max | Note |
| :--- | :--- | :--- | :--- | :--- |
| TC-167-1 | ≤ 3 s |  |  | supplementary only |
| TC-164-1 | ≤ 300 ms |  |  | supplementary only |
| TC-144-1 | ≤ 3 s |  |  | supplementary only |
| TC-137-1 | ≤ 1 s |  |  | supplementary only |
| TC-165-1 | states shown |  |  | supplementary only |

---

## 8. Defect Tracking Log

*One row per threshold miss or performance anomaly found in this report. Retest after the corrective action on the same phone.*

| Defect ID | TC ID | Device | Steps to Reproduce | Expected vs Actual | Severity | Corrective Action | Retest Result |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
|  |  |  |  |  |  |  |  |

---

## 9. Conclusion

*State whether all five performance requirements are met on the physical phone, the pass rates achieved, whether any threshold was missed (and its INC status), and the throughput N/A justification:*

- *____*
