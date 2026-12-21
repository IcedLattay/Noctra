# Noctra — Outlines for the Three Testing Deliverables

*Draft for team review. Test case IDs follow the updated STD (TC-gnn-k). Owners follow the Test Execution Plan, except where marked.*

---

## 01 Functional Testing Results

**Folder:** `01_Functional_Testing_Results/Functional_Testing_Results.md`
**Owner:** not named in the plan. Suggested: each tester writes up the results they ran, and one person merges them at the end.

1. **Introduction and scope**
   - Purpose of the document and reference to the STD
   - The 87 functional cases executed this cycle (35 deferred and excluded, each recorded as Deferred in STD A.2)
2. **Test environment**
   - Emulator and physical phone details, build version
   - Test accounts and seed data approach
3. **Results by module**
   - One block per module (Modules 1 to 4)
   - Each result row: TC ID, test name, device, expected result, actual result (concrete observed value), verdict, embedded evidence with a caption stating the value it proves
4. **Defect Tracking Log**
   - Defect ID (INC-xxx), TC ID, device, steps to reproduce, expected vs actual, severity, corrective action, retest result
5. **Summary and conclusion**
   - Counts of passed, failed and deferred cases
   - Open issues

---

## 02 Integration, System and Regression Testing

**Folder:** `02_Integration_System_and_Regression_Testing/Integration_System_and_Regression_Testing.md`
**Owner:** Tester B (per the plan; includes the master defect log)

1. **Introduction and scope**
2. **Test environment**
3. **Integration Coverage Matrix**
   - Each external boundary (Health Connect, GitHub Releases, WorkManager, Supabase security rules, offline behavior)
   - The covering test case ID
   - The document where its result lives
4. **Integration and reliability results**
   - Security: TC-149-1 (RLS), TC-3.5.7 (token storage), TC-3.5.8 (HTTPS)
   - Reliability: TC-220-1 (WorkManager), TC-207-1 (retry/backoff), TC-125-1 (reward consistency), TC-125-2 (streak accuracy), TC-127-1 (update check), TC-3.5.14 (offline audioscape), TC-3.5.15 (three-part errors)
5. **System end-to-end scenarios (E2E-1 to E2E-5)**
   - Per scenario: entry point, full path taken, state observed at each step, artifact at each step, verdict, device used
6. **Defect Tracking Log**
7. **Regression pack and retests**
   - The 10-test smoke set, run on both devices where possible
   - Retest result for every logged defect
8. **Summary and conclusion**

---

## 03 Performance Test Report

**Folder:** `03_Performance_Testing_Report/Performance_Test_Report.md`
**Owner:** Tester A (per the plan), using timings captured by Tester B on the physical phone

1. **Introduction and objectives**
2. **Test environment**
   - Physical phone model (required: emulator timings are not representative)
3. **Performance requirements**
   - App launch within 3 s (TC-167-1)
   - Screen transitions within 300 ms (TC-164-1)
   - Leaderboard refresh within 3 s (TC-144-1)
   - Companion Lottie animation within 1 s (TC-137-1)
   - Status feedback states (TC-165-1)
4. **Method and workload**
   - How each timing was measured and how many runs were taken
5. **Results**
   - Table of measured values against each threshold
6. **Analysis**
   - Where the app meets or misses each threshold
7. **Supplementary emulator numbers**
   - Clearly labeled as supplementary
8. **Defect Tracking Log**
9. **Conclusion**

---

## Decisions needed before testing starts

1. **Owner of 01.** If Tester A writes 01 and 03 while Tester B writes 02, A carries more writing than B. Splitting 01 by tester avoids that.
2. **Throughput and error rate in 03.** The plan's definition of done asks 03 to state workload, response times, throughput and error rate, but the five performance tests only measure timings. Either repeat each timing test several times and report the pass rate as the error rate, or state that throughput does not apply to this app.
3. **Anything the instructor said informally** about these three documents should be added to the outlines above.
