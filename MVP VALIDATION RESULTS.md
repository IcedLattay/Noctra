# Noctra MVP Validation — Results & Verification

**Primary data source:** `Noctra MVP Validation Survey(1-15).xlsx` (Microsoft Forms export, 15 responses)
**Secondary data source:** `Noctra Post-Study System Usability Questionnaire (PSSUQ)(1-16).xlsx` (16 responses)
**Framework:** `Validation_Framework_Model.md` (ISO 9241-11 + GQM)
**Status:** ✅ **All figures below are computed directly from the Forms Excel exports.**

---

## 1. Why This File Was Rebuilt

The original `MVP Results.md` and `PSSUQ RESULTS.md` are PDF-to-text extractions in which **every Likert chart was reduced to its legend and axis only**:

```
@1 02 03 04 05        ← legend (scale 1–5)
100% o% 100%          ← axis (0% … 100%)
```

As a result, the previous version of this report was based on **unverifiable numbers**. All 33 MVP Likert items and all 16 PSSUQ items have now been recomputed from the raw Excel exports.

### Corrections made to the previous report

| Objective | Previously reported | **Actual (from Excel)** | Change |
| :---- | :---- | :---- | :---- |
| **GO3.1** Sleep-timing consistency | ≈62% — **Borderline** | **66.7%** (10/15) — **PASSED** | ❌ **Verdict corrected** |
| GO1.1 Bedtime adherence | ≈30% | 33.3% (5/15) | figure corrected |
| GO1.2 Social/gamified | ≈27% | 30.8% (4/13) | figure corrected |
| GO1.3 Streak continuation | ≈79% | 80.0% (12/15) | figure corrected |
| GO2.1 Sleep data capture | 92.9% | 92.9% (13/14) | ✅ confirmed exact |
| GO2.2 Data integrity | ≈80% | 80.0% (12/15) | ✅ confirmed exact |
| GO3.2 Logged-data accuracy | ≈85% | 88.3% (53/60) | figure corrected |
| GO3.3 Dashboard speed | ≈87% | 86.7% (13/15) | ✅ confirmed |

> **Root cause of the GO3.1 error:** the reported 62% equals `10/16 = 62.5%` — the **PSSUQ's n=16 was used instead of the MVP's n=15**. The correct value is `10/15 = 66.7%`, which clears the 65% threshold.

---

## 2. Objective Results Table (verified)

| Objective | Verdict | Actual vs Target | Gap | Evidence |
| :---- | :---- | :---- | :---- | :---- |
| **GO1.1** Bedtime adherence | ❌ **Not passed** | **33.3%** vs 70% (Q12.2) | **−36.7 pts** | Q12.2 = 5/15. Only failing item — Q3.4, Q4.1, Q8.2, Q13.2 all pass. |
| **GO1.2** Social/gamified routine completion | ❌ **Not passed** | **30.8%** vs 60% (Q9.1) | **−29.2 pts** | Q9.1 4/13, Q9.2 6/13, Q4.3 9/15 all fail. Q4.2 and Q10 pass. |
| **GO1.3** Streak continuation | ✅ **Passed** | **80.0%** vs 65% (Q4.4) | **+15.0 pts** | Q4.4 = 12/15 |
| **GO2.1** Sleep data capture | ✅ **Passed** | **92.9%** vs 70% (Q5) | **+22.9 pts** | Q5 = 13/14, Q6 = 14/14 |
| **GO2.2** Data integrity | ✅ **Passed** | **80.0%** vs 70% (Q7.1–Q7.2) | **+10.0 pts** | Q7.1 = 12/15, Q7.2 = 12/15 |
| **GO3.1** Sleep-timing consistency | ✅ **Passed** *(corrected)* | **66.7%** vs 65% (Q8.5) | **+1.7 pts** | Q8.1–Q8.5 all ≥65%; Q11.1→Q11.2 improved for 9/15 = 60.0% |
| **GO3.2** Logged-data accuracy | ✅ **Passed** | **88.3%** vs 70% (Q8.1–Q8.4) | **+18.3 pts** | Q8.1 86.7%, Q8.2 86.7%, Q8.3 86.7%, Q8.4 93.3% |
| **GO3.3** Dashboard speed | ⚠️ **Passed on proxy — not validated** | **86.7%** vs 80% (Q14.1) | **+6.7 pts** | Q14.1 = 13/15, **but Q14.1 measures navigability, not speed.** |

**Summary: 6 passed, 2 not passed, 1 of the passes is on a proxy measure only.**

### Caveat on GO3.3
The framework requires *"dashboard generated within 3 seconds per request."* Q14.1 asks *"I could navigate the app without asking for help"* — a **different construct**. GO3.3 requires a **timed measurement** (stopwatch or Android profiler) and remains **unvalidated** regardless of the 86.7% figure.

### Caveat on the two failures
GO1.1 and GO1.2 fail on **attitude items**, but their SMART targets are behavioural (adherence *rate*, completion *rate*). The Likert result is a warning signal, not the definitive metric — see §6.

---

## 3. Item-Level Evidence

**"≥4" = respondents who answered Agree or Strongly Agree.** Denominators exclude skipped items.

### GO1.1 — Bedtime adherence (threshold ≥70% per item; Q13.2 ≥60%)

| Item | Question | n | ≥4 | **%** | Threshold | Result |
| :---- | :---- | :---- | :---- | :---- | :---- | :---- |
| Q3.4 | Setting a target bedtime felt clear and straightforward | 15 | 14 | **93.3%** | ≥70% | ✅ PASS |
| Q4.1 | Step-by-step routine guidance was easy to follow at night | 15 | 14 | **93.3%** | ≥70% | ✅ PASS |
| Q8.2 | Bedtime adherence chart helped me see whether I was sleeping on time | 15 | 13 | **86.7%** | ≥70% | ✅ PASS |
| **Q12.2** | **How often did you hit or get near your target bedtime** | **15** | **5** | **33.3%** | **≥70%** | ❌ **FAIL** |
| Q13.2 | Noctra helped me go to bed closer to my target bedtime | 15 | 12 | **80.0%** | ≥60% | ✅ PASS |

> **GO1.1 fails on Q12.2 alone.** Users find the app clear and the dashboard useful, but they do not actually reach their target bedtime.

### GO1.2 — Social/gamified routine completion

| Item | Question | n | ≥4 | **%** | Threshold | Result |
| :---- | :---- | :---- | :---- | :---- | :---- | :---- |
| Q4.2 | Earning Dream Tokens/XP motivated me to complete the routine | 15 | 11 | **73.3%** | ≥65% | ✅ PASS |
| **Q4.3** | **The virtual companion made me want to maintain my streak** | **15** | **9** | **60.0%** | **≥65%** | ❌ **FAIL** |
| **Q9.1** | **Seeing friends' streaks would motivate me to complete my routine** | **13** | **4** | **30.8%** | **≥60%** | ❌ **FAIL** |
| **Q9.2** | **A private leaderboard feels more encouraging than a public ranking** | **13** | **6** | **46.2%** | **≥60%** | ❌ **FAIL** |
| Q10 | I understand how to add a friend by email *(Yes/No)* | 14 | 12 | **85.7%** | ≥60% | ✅ PASS |

> **3 of 5 items fail.** Rewards (tokens/XP) work; **social features do not** — and Q9.2 shows users actively prefer a *private* leaderboard.

### GO1.3 — Streak continuation

| Item | n | ≥4 | **%** | Threshold | Result |
| :---- | :---- | :---- | :---- | :---- | :---- |
| Q4.4 — I understood how my streak works and what happens if I miss a night | 15 | 12 | **80.0%** | ≥65% | ✅ **PASS** |

### GO2.1 — Sleep data capture (Yes/No)

| Item | Yes | No | skipped | **Yes %** | Threshold | Result |
| :---- | :---- | :---- | :---- | :---- | :---- | :---- |
| Q5 — Able to pair smartwatch and grant permissions | 13 | 1 | 1 | **92.9%** | ≥70% | ✅ PASS |
| Q6 — Saw composite sleep quality score next morning | 14 | 0 | 1 | **100.0%** | ≥70% | ✅ PASS |

### GO2.2 — Data integrity

| Item | n | ≥4 | **%** | Threshold | Result |
| :---- | :---- | :---- | :---- | :---- | :---- |
| Q7.1 — Sleep quality score felt believable based on my night | 15 | 12 | **80.0%** | ≥70% | ✅ PASS |
| Q7.2 — Understood what the score means without a manual | 15 | 12 | **80.0%** | ≥70% | ✅ PASS |

### GO3.1 — Sleep-timing consistency

| Item | n | ≥4 | **%** | Threshold | Result |
| :---- | :---- | :---- | :---- | :---- | :---- |
| Q8.1 — 7-day sleep quality line chart was easy to read | 15 | 13 | **86.7%** | ≥65% | ✅ PASS |
| Q8.2 — Bedtime adherence chart helped see if sleeping on time | 15 | 13 | **86.7%** | ≥65% | ✅ PASS |
| Q8.3 — Routine completion cells made weekly pattern obvious | 15 | 13 | **86.7%** | ≥65% | ✅ PASS |
| Q8.4 — Last Night card showed most recent sleep score clearly | 15 | 14 | **93.3%** | ≥65% | ✅ PASS |
| **Q8.5** | **30-day sleep quality trend helped see if sleep was improving** | **15** | **10** | **66.7%** | **≥65%** | ✅ **PASS — zero margin** |
| Q11.1→Q11.2 | Sleep quality BEFORE → DURING (paired) | 15 | 9 improved | **60.0%** | ≥60% | ✅ **PASS — zero margin** |

**Paired sleep-quality change:** mean **2.93 → 3.73** (Δ **+0.80**); 9 improved, 6 unchanged, **0 worsened**.

> GO3.1 passes, but **Q8.5 sits at exactly 10 of the 10 required**, and the paired improvement sits at exactly 9 of 9 required. **Both have zero margin** — one more non-passing response flips the objective.

### GO3.2 — Logged-data accuracy

| Item | n | ≥4 | **%** | Threshold | Result |
| :---- | :---- | :---- | :---- | :---- | :---- |
| Q8.1 — 7-day line chart easy to read | 15 | 13 | **86.7%** | ≥70% | ✅ PASS |
| Q8.2 — Bedtime adherence chart clear | 15 | 13 | **86.7%** | ≥70% | ✅ PASS |
| Q8.3 — Routine completion cells obvious | 15 | 13 | **86.7%** | ≥70% | ✅ PASS |
| Q8.4 — Last Night card clear | 15 | 14 | **93.3%** | ≥70% | ✅ PASS |
| **Blended** | **60** | **53** | **88.3%** | ≥70% | ✅ **PASS** |

### GO3.3 — Dashboard speed (proxy only)

| Item | n | ≥4 | **%** | Threshold | Result |
| :---- | :---- | :---- | :---- | :---- | :---- |
| Q14.1 — Could navigate the app without asking for help | 15 | 13 | **86.7%** | ≥80% | ✅ PASS (proxy) |
| *Timed test ≤3 s per request* | — | — | **not measured** | ≤3 s | ⚠️ **NOT VALIDATED** |

### Denominators to watch

| Items | n | Skipped |
| :---- | :---- | :---- |
| Q9.1, Q9.2 | **13** | 2 |
| Q5, Q6, Q10 | **14** | 1 |
| All other closed items | **15** | 0 |

---

## 4. Cross-Checks Against the Raw Survey

| Source figure | Computed | Status |
| :---- | :---- | :---- |
| Q1 eligibility: Yes 14 / No 1 | 93.3% (n=15) | ✅ |
| Q2 nights struggling: 5 / 8 / 2 (1-2 / 3-4 / 5-7) | sums to 15 | ✅ |
| Q5: Yes 13 / No 1 | 92.9% (n=14) | ✅ |
| Q6: Yes 14 / No 0 | 100% (n=14) | ✅ |
| Q10: Yes 12 / No 2 | 85.7% (n=14) | ✅ |
| Q15 open-ended: 6 (40%) | 6/15 = 40.0% | ✅ |
| Q16 open-ended: 7 (47%) | 7/15 = 46.7% | ✅ |
| Q17 open-ended: 9 (60%) | 9/15 = 60.0% | ✅ |
| Q18 open-ended: 5 (33%) | 5/15 = 33.3% | ✅ |
| Q19 open-ended: 4 (27%) | 4/15 = 26.7% | ✅ |
| Q20 open-ended: 4 (31%) | 4/13 = 30.8% | ✅ |

All Yes/No and open-ended percentages in the original file were correct.

---

## 5. Numerical Requirements to Hit Each Objective

**Definition:** a respondent *meets* a Likert item when they answer **4 or 5**.
**Formula:** `required = ROUNDUP(threshold × N)`.

### 5.1 Quick reference — required respondents per threshold

| Threshold | N=15 (now) | N=16 | N=20 | N=25 | **N=30** | N=40 | N=50 |
| :---- | :---- | :---- | :---- | :---- | :---- | :---- | :---- |
| ≥60% | 9 | 10 | 12 | 15 | **18** | 24 | 30 |
| ≥65% | 10 | 11 | 13 | 17 | **20** | 27 | 33 |
| ≥70% | 11 | 12 | 14 | 18 | **21** | 28 | 35 |
| ≥80% | 12 | 13 | 16 | 20 | **24** | 32 | 40 |
| ≥95% | 15 | 16 | 19 | 24 | **29** | 38 | 48 |

### 5.2 Per-objective requirements — with current standing

| Objective | Items that must pass | Threshold | **Now (n=15)** | **N=20** | **N=30** |
| :---- | :---- | :---- | :---- | :---- | :---- |
| **GO1.1** | Q3.4, Q4.1, Q8.2, Q12.2 ≥4 | ≥70% **each** | 11 each — **Q12.2 at 5 ❌** | 14 each | **21 each** |
| | Q13.2 ≥4 | ≥60% | 9 — ✅ 12 | 12 | **18** |
| **GO1.2** | Q4.2, Q4.3 ≥4 | ≥65% **each** | 10 each — **Q4.3 at 9 ❌** | 13 each | **20 each** |
| | Q9.1, Q9.2 ≥4 | ≥60% **each** | 8 each (of 13) — **4 and 6 ❌** | 12 each | **18 each** |
| | Q10 "Yes" | ≥60% | 9 — ✅ 12 | 12 | **18** |
| **GO1.3** | Q4.4 ≥4 | ≥65% | 10 — ✅ 12 | 13 | **20** |
| **GO2.1** | Q5, Q6 "Yes" | ≥70% **each** | 10 each (of 14) — ✅ 13, 14 | 14 each | **21 each** |
| **GO2.2** | Q7.1, Q7.2 ≥4 | ≥70% **each** | 11 each — ✅ 12, 12 | 14 each | **21 each** |
| **GO3.1** | Q8.1–Q8.5 ≥4 | ≥65% **each** | 10 each — ✅ 13,13,13,14,**10** | 13 each | **20 each** |
| | Q11.2 > Q11.1 | ≥60% improve | 9 — ✅ **9 (exactly)** | 12 | **18** |
| **GO3.2** | Q8.1–Q8.4 ≥4 | ≥70% **each** | 11 each — ✅ 13,13,13,14 | 14 each | **21 each** |
| **GO3.3** | Q14.1 ≥4 **+ timed test** | ≥80% **&** ≤3 s | 12 — ✅ 13 **+ timing missing** | 16 | **24** |
| **PSSUQ** (n=16) | each subscale rated ≥4 | ≥70% | 11 — ✅ 11,11,14,12 | 14 | **12 of 16** |

### 5.3 Minimum sample size (or the percentages are noise)

| N | Margin of error (95% CI, worst case) |
| :---- | :---- |
| 15 (current MVP) | **±25.3 pts** |
| 16 (current PSSUQ) | ±24.5 pts |
| 20 | ±21.9 pts |
| 25 | ±19.6 pts |
| **30** | **±17.9 pts** |
| 50 | ±13.9 pts |
| 100 | ±9.8 pts |

At N=15 a measured 66.7% could genuinely be 41%. **N ≥ 30** is the practical minimum for a defensible pass/fail; **N ≥ 50** for panel defense.

---

## 6. What It Would Take to Achieve the Objectives

### 6.1 More respondents alone will NOT fix GO1.1 or GO1.2

| Objective | Current pass rate | Rate needed | At N=30 you'd get | Shortfall |
| :---- | :---- | :---- | :---- | :---- |
| GO1.1 (Q12.2) | **33.3%** | 70% | ~10 of 30 — need **21** | **−11 respondents' worth** |
| GO1.2 (Q9.1) | **30.8%** | 60% | ~9 of 30 — need **18** | **−9 respondents' worth** |

Sampling more people at the *current* rate reproduces the same failure. **The pass rate itself must rise by +36.7 and +29.2 points** — that is a product change, not a sample-size change.

### 6.2 GO1.1 — bedtime adherence (gap −36.7 pts)

Only **Q12.2** fails; setup (Q3.4 93.3%), guidance (Q4.1 93.3%) and the adherence chart (Q8.2 86.7%) are strong. Users *understand* the feature but don't *reach* the target.

What respondents said (Q16–Q19):
- *"bedtime reminder that pops up 30 minutes before my target time"*
- *"I would like the bedtime routine time to be editable… a fixed 30-minute routine is too long"*
- *"a 'Quick Routine' feature (like 5–10 minutes) for nights when I am already exhausted"*
- *"customizable reminders… reminded me to start winding down around 30 minutes before"*
- *"the routine is too long"* / *"be able to skip a routine"*
- *"Updates shouldn't interrupt active routines or reset user progress"*

**Actions:** make target bedtime editable → add a 30-minute pre-bedtime reminder/haptic nudge → add a Quick Routine (2–3 steps) and skippable steps → stop app updates from resetting an active routine.

**Re-test gate (N=30):** Q3.4, Q4.1, Q8.2, Q12.2 each ≥21/30; Q13.2 ≥18/30.

### 6.3 GO1.2 — social/gamified completion (gap −29.2 pts)

Tokens/XP pass (Q4.2 73.3%) but the **companion streak (Q4.3 60.0%)** and **both social items fail** (Q9.1 30.8%, Q9.2 46.2%).

What respondents said:
- *"The leaderboard… forces people to see my sleep data. Forced competitiveness would not allow me to relax."*
- *"Probably the pressure of keeping up a streak."*
- *"A private leaderboard feels more encouraging than a public ranking"* — only 46.2% agreed, i.e. the preference itself is contested.

**Actions:** default the leaderboard to **private with opt-in friend rooms**; expose **streaks only**, never raw sleep data; make companion streaks visible as *progress toward outfits* rather than as a penalty risk.

**Re-test gate (N=30):** Q4.2, Q4.3 ≥20/30; Q9.1, Q9.2 ≥18/30; Q10 ≥18/30.

### 6.4 GO3.1 — protect a zero-margin pass

Q8.5 (66.7%) and the paired improvement (60.0%) each sit at **exactly the minimum**. One more non-passing response flips the objective to FAIL.

**Actions:** show an explicit up/down verdict on the 30-day trend with a week-1 comparison, so Q8.5 is unambiguous.

**Re-test gate (N=30):** Q8.1–Q8.5 each ≥20/30; ≥18/30 must improve Q11.2 over Q11.1.

### 6.5 GO3.3 — actually measure it

**Actions:** run a timed test — request each dashboard view 10× on a mid-range Android device, record mean and p95 load time.

**Re-test gate:** p95 **≤3 s** *and* Q14.1 ≥24/30.

### 6.6 PSSUQ — attack the weakest items

Overall **4.20/5**, **81.2%** rated 4–5. Subscale means: System Usefulness **4.20**, Information Quality **4.04**, Interface Quality **4.42**, Overall Satisfaction **4.25**.

Weakest items:
| Item | % rated 4–5 |
| :---- | :---- |
| *The system gave error messages that clearly told me how to fix problems* | **62.5%** |
| *I felt comfortable using this system* | **68.8%** |
| *I believe I could become productive quickly using this system* | **68.8%** |

**Actions:** add actionable in-app error messages (Q17 flagged the Huawei setup: *"I had to download another health app just to connect my Huawei Health app to Noctra"*), and add the **FAQs tab** explicitly requested in Q19.

**Re-test gate (n=16):** ≥11 respondents per subscale with a mean ≥4.

---

## 7. Pass Gate for Any Re-test

> An objective is **achieved** only if **(a)** every mapped item meets its threshold with **N ≥ 30 valid respondents**, and **(b)** for behavioural objectives (GO1.2, GO1.3, GO2.1, GO2.2, GO3.1, GO3.2) the corresponding **app-analytics metric** meets the original SMART target. Any single item below threshold = **Not passed**, regardless of the blended average.

### Outstanding measurement gaps (do these regardless)

1. **GO3.3 has never been measured.** Q14.1 is a navigability item, not a timing item. Replace it with a timed test.
2. **GO1.2 and GO1.3 SMART targets are behavioural** (completion-rate comparison; streak-retention rate) and cannot be proven by Likert at all — add analytics instrumentation.
3. **Thresholds in this table are the framework's *Expected Measurement* values, not the original SMART targets.** GO2.2 and GO3.2 have SMART targets of **≥95%**; measured at 80% and 88.3% they would **not** pass against those. Either restore the 95% bar or formally document the 70% operationalization as a deviation.
