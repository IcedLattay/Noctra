## **CEBU INSTITUTE OF TECHNOLOGY**

**UNIVERSITY**

COLLEGE OF COMPUTER STUDIES

# 

# 

## 

## 

# **Validation Framework/Model**

## *for*

## **Noctra**

## Members:

## Escasinas, Luezyl Dominic C. Lao, Hilary Danne C.  Guimoc, Earl John G. Estrada, Julianna Carmel Estela, Gerard Grant M.

# 

**1\. Selected Framework / Model**

**Primary Framework: ISO 9241-11** \- Usability: Effectiveness, Efficiency, and Satisfaction    
**Supporting Model: Goal–Question–Metric (GQM)**

**ISO 9241-11**  
ISO 9241-11 defines usability in terms of three criteria:

* **Effectiveness**: The accuracy and completeness with which users achieve specified goals.  
* **Efficiency**: The resources expended in relation to the accuracy and completeness of goals achieved.  
* **Satisfaction**: The freedom from discomfort and positive attitudes toward the use of the product.


  **Goal–Question–Metric (GQM)**

  GQM is a structured approach that connects evaluation goals to measurable metrics through the hierarchy:

* **Goal**: An objective to be achieved (e.g., improve bedtime adherence).  
* **Question**: A question that determines whether the goal is met (e.g., Did users complete their routine on time?).  
* **Metric**: A measurable value that answers the question (e.g., percentage of nights with sleep onset within 30 minutes of target bedtime).

**2\. Why This Framework Is Appropriate for Noctra**

Noctra is a behavioral habit-formation application for Filipino college students. Its core function is not entertainment or general productivity, but to change a specific behavior (pre-sleep routine adherence) and measure a physiological outcome (sleep quality). Therefore, a generic usability questionnaire alone is insufficient.

ISO 9241-11 ensures we evaluate whether users can actually perform the core tasks (configure a routine, complete it nightly, interpret sleep data) without too much effort or errors. GQM ensures every question in our validation instrument is tied to a SMART objective from the Software Proposal, so the validation produces evidence and not just opinions, about whether the system achieves its intended outcomes.

Using both frameworks together provides:

* **Effectiveness**: Did users complete routines and understand their sleep data?  
* **Efficiency**: Could they do it quickly and without errors?  
* **Satisfaction**: Will they continue using it?  
* **Traceability**: Every questionnaire item maps to a specific SMART objective.

**3\. Mapping SMART Objectives to Evaluation Criteria**

The table below maps each SMART objective from the Software Proposal to its evaluation criterion (construct), the corresponding Microsoft Form item(s), and the expected measurement threshold.

| SMART Objective | Evaluation Criteria / Construct | Form Item(s) | Expected Measurement |
| :---- | :---- | :---- | :---- |
| GO1.1 Achieve ≥75% bedtime adherence rate among active users | Effectiveness \- Users can configure a target bedtime and adhere to it | Q3.4, Q4.1, Q8.2, Q12.2, Q13.2 | ≥70% rate Q3.4, Q4.1, Q8.2 as 4 or 5; ≥60% rate Q13.2 as 4 or 5 |
| GO1.2 Increase nightly routine completion rate by ≥20% among users in the friend-group leaderboard room vs. users completing routines independently | Effectiveness \- Gamified routine completion via social motivation | Q8, Q9, Q10 | ≥65% rate Q4.2-Q4.3 as 4 or 5; ≥60% rate Q9.1-Q10 as 4 or 5 |
| GO1.3 Achieve streak continuation rate of ≥70% among users who completed ≥3 consecutive routines | Effectiveness: Users understand and are motivated by streak mechanics | Q9, Q10 | ≥65% rate Q9.1-Q4.4 as 4 or 5 |
| GO2.1 Achieve ≥80% nightly sleep data capture rate among active users within the first month | Effectiveness: Users can pair smartwatch and grant permissions; sleep data is captured | Q5, Q12 | ≥70% answer "Yes" to Q5-Q12 |
| GO2.2 Maintain ≥95% data integrity (≤5% missing/unreadable nightly sessions) | Effectiveness: Sleep data records are accurate and complete | Q13, Q14 | ≥70% rate Q7.1-Q7.2 as 4 or 5 |
| GO3.1 Achieve ≥20% improvement in sleep-timing consistency (reduction in variance between target and actual sleep onset) over 4 weeks | Effectiveness: Users can see adherence trends over time | Q8.1-Q8.5, Q11.1-Q11.2, Q12.1-Q12.2 | ≥65% rate Q8.1-Q8.5 as 4 or 5; self-reported sleep quality improves from Q11.1 to Q11.2 |
| GO3.2 Maintain ≥95% accuracy of logged routine and sleep data in analytics summaries | Effectiveness: Dashboard data matches user experience | Q15, Q17, Q18 | ≥70% rate Q8.1-Q8.4 as 4 or 5 |
| GO3.3 Generate each user's visual analytics dashboard and progress reports within 3 seconds per request | Efficiency: System responds quickly | Q14.1, Q20 | ≥80% rate Q14.1 as 4 or 5; qualitative feedback in Q20 mentions speed/loading |

**4\. Questionnaire Items Grouped by Objective**

| Form Item | Question Summary | Type | Maps to Objective |
| :---- | :---- | :---- | :---- |
| Q1 | Filipino college student currently enrolled? | Yes/No | Context (eligibility) |
| Q2 | Nights per week struggling to go to bed at intended time | 1-5 | GO1 (baseline sleep problem) |
| Q3.1 | Able to select 3 pre-sleep activities that fit my nightly environment | 1-5 | GO1 (routine setup)  |
| Q3.2 | Activity descriptions and durations helped build a realistic routine | 1-5 | GO1 (routine setup)  |
| Q3.3 | Understood how to reorder activities before confirming | 1-5 | GO1 (routine setup)  |
| Q3.4 | Setting a target bedtime felt clear and straightforward | 1-5 | GO1 (bedtime configuration) |
| Q4.1 | 	Step-by-step routine guidance was easy to follow at night | 1-5 | GO1 (routine execution) |
| Q4.2 | Earning Dream Tokens/XP motivated me to complete the routine | 1-5 | GO1 (gamified engagement) |
| Q4.3 | Virtual companion made me want to maintain my streak | 1-5 | GO1 (companion engagement) |
| Q4.4 | Understood how my streak works and what happens if I miss a night | 1-5 | GO1 (streak mechanics) |
| Q5 | Able to pair smartwatch and grant sleep/HR/movement permissions | Yes/No | GO2 (data capture)  |
| Q6 | Saw composite sleep quality score the morning after wearing watch | Yes/No | GO2 (data capture)  |
| Q7.1 | Sleep quality score (Good/Moderate/Poor) felt believable | 1-5 | GO2 (data integrity) |
| Q7.2 | Understood what the sleep quality score means without reading a manual | 1-5 | GO2 (data integrity)  |
| Q8.1 | 7-day sleep quality line chart was easy to read | 1-5 | GO3 (analytics clarity)  |
| Q8.2 | Bedtime adherence chart helped see if sleeping on time	  | 1–5 | GO1 & GO3 |
| Q8.3 | Routine completion cells (green/yellow/red) made weekly routine pattern obvious	  | 1–5 | GO1 & GO3  |
| Q8.4 | Last Night card showed most recent sleep score clearly | 1–5 | GO3 (analytics clarity) |
| Q8.5 | 30-day sleep quality trend helped see if sleep was improving	 | 1–5 | GO3 (trend visibility) |
| Q8.6 | Would check this dashboard regularly if Noctra available on phone long-term	 | 1–5 | General satisfaction / continued use |
| Q9.1 | Seeing friends' streaks would motivate me to complete my routine |  | GO1 (social motivation) |
| Q9.2 | Private leaderboard feels more encouraging than public ranking | 1–5 | GO1 (social preference) |
| Q10 | Understand how to add a friend by email	 | 1–5 | GO1 (social feature access) |
| Q11.1 | Sleep quality BEFORE using Noctra (1–5) | 1–5 | Pre-intervention baseline  |
| Q11.2 | Sleep quality DURING the week of using Noctra (1–5)	 | 1–5 | GO3 (self-reported change) |
| Q12.1 | How often did you struggle to fall asleep (1–5) | 1–5 | GO3 (sleep onset difficulty) |
| Q12.2 | How often did you hit or get near your target bedtime (1–5) | 1–5 | GO1 (adherence self-report) |
| Q13.1 | Following Noctra routine helped fall asleep more easily | 1–5 | GO1 & GO2 |
| Q13.2 | Noctra helped go to bed closer to target bedtime | 1–5 | GO1 (bedtime adherence) |
| Q14.1 | Could navigate the app without asking for help | 1–5 | General usability |
| Q14.2 | App felt appropriate for a Filipino college student's living situation | 1–5 | 1–5	General satisfaction / cultural fit |
| Q14.3 | Would use Noctra if available on phone tonight | 1–5 | Behavioral intention  |
| Q14.4 | Believe Noctra could help students like me sleep earlier	 | 1–5 | GO1 & GO3 (perceived impact) |

**Open-Ended Questions (Qualitative Evidence)**

| Form Item | Question | Maps to Objective | Purpose |
| :---- | :---- | :---- | :---- |
| Q15 | What did you like most  about using Noctra?  | GO1, GO3 | Identify high-value features to retain |
| Q16 | What is the one thing that would stop you from using Noctra nightly? | GO1, GO3 | Identify critical barriers to adoption |
| Q17 | Did anything confuse you during setup or routine execution? | GO1 (routine setup & execution) | Identify UI/UX friction points |
| Q18 | What would make you more likely to go to bed at your target time? | GO1, GO3 | Identify behavior-change levers |
| Q19 | What is one thing we could improve to make Noctra easier or more pleasant to use?  | All objectives | Identify feature-specific pain points  |
| Q20 | Any other comments or suggestions? | All objectives | General qualitative feedback |

**5\. Respondent / User Type Mapping**

Respondent type for this MVP validation: End User only (Filipino college students with Android phones).

The following respondent types were not included in this round:

* Customer (e.g., school administrator paying for deployment)  
* Subject Matter Expert (sleep specialist, HCI researcher)  
* Decision Maker (campus wellness officer, program director)

| Respondent Type | Included in MVP Validation? | Form Sections / Questions Assigned |
| :---- | :---- | :---- |
| End User | Yes  | Q1–Q20 (all applicable based on device ownership) |
| SME | No | Not included |
| Decision Maker | No | Not included |
| Customer  | No | Not included |

**7\. Alignment Summary**

| Framework Element	 | Noctra Application |
| :---- | :---- |
| Goal (GQM) | Improve bedtime adherence and sleep quality among Filipino college  |
| Question (GQM) | Can users configure, complete, and understand their pre-sleep routine and sleep data without confusion? |
| Metric (GQM) | Likert-scale ratings (1–5), task success (Yes/No), open-ended thematic feedback. |
| ISO 9241-11 Effectiveness	 | Users complete onboarding, routine execution, and dashboard interpretation without assistance. |
| ISO 9241-11 Efficiency | Users complete setup and nightly routines quickly; dashboard loads within 3 seconds. |
| ISO 9241-11 Satisfaction | Users indicate intent to continue using Noctra and recommend it to peers. |

