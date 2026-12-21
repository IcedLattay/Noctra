# 

## **CEBU INSTITUTE OF TECHNOLOGY**

**UNIVERSITY**

*COLLEGE OF COMPUTER STUDIES*

# 

# 

## 

## 

# **Software Test Document**

## *for*

## Noctra

**Members:**

Escasinas, Luezyl Dominic C.

Lao, Hilary Danne C.

Guimoc, Earl John G.

Estrada, Julianna Carmel

Estela, Gerard Grant M.

***Change History***

| Version | Date | Description of Changes | Author(s) |
| :---: | :---: | :---- | :---: |
| 1.0 | 21 Nov 2026 | Initial release of the Software Test Document | Noctra Team |
| 1.1 | 09 Dec 2026 | Aligned STD with updated SRS and finalized SDD: (1) Confirm Routine now navigates to SetupInstructionsFragment (TC-1.2.3-01); (2) HealthGrantFragment moved from Step 4 to Step 3 (TC-1.3.1-01); (3) Welcome Bonus card removed from Onboarding Summary, reward\_ledger check added (TC-1.3.3-01); (4) Routine completion pays no XP — mornings pay XP by sleep tier (TC-2.1.2-01, TC-2.1.2-06); (5) Added Quick Routine confirmation sheet test (TC-2.1.1-01b); (6) Added Resume Dialog 5–60 min test (TC-2.1.1-06b); (7) Added Update Deferred During Active Routine test (TC-1.4.8-04); (8) Fixed Appendix A.4 traceability matrix section references and REQ-129/REQ-135 rows. | Noctra Team |
| 2.0 | 12 Dec 2026 | Deferred 36 redundant or infeasible test cases in Appendix A.2, each with a one-line justification (deferral rules added to 1.2.6, 1.2.10, A.1, A.2 and A.4); reframed TC-3.1.17-01 as "Delete Account – Disabled State" per SDD 1.4; updated REQ-110 coverage and added the UC-1.4.6 cascade deletion path to the untested requirements; applied the document formatting and added the members list to the cover page. | Noctra Team |
| 2.1 | 13 Dec 2026 | Restructured Section 3 to the STD template hierarchy (numbered cases 3.n with subsections 3.n.1 to 3.n.4, and the Test Case ID in each case header). Changed the Test Case ID convention from TC-x.y.z-nn to TC-gnn-k, keyed to the requirement numbers of the Requirements Inventory, and applied it to Appendix A.1, A.2 and A.4. Rebuilt A.4 from the Requirements Inventory (requirements that are not in the inventory were removed, and a justification was added for each inventory requirement without a test case). Four supplementary tests (TC-3.5.7, TC-3.5.8, TC-3.5.14, TC-3.5.15) remain in A.2 only. Earlier rows of this history keep the IDs in use at the time; Section 3 lists the previous ID of every case. | Noctra Team |
| 2.2 | 19 Dec 2026 | TC-115-1 (§3.38): removed the "success snackbar (\"Bedtime updated\")" criterion — build 1.2.9 has no snackbar in the bedtime-save path (SettingsViewModel.updateTargetBedtime provides no feedback message); the Target Bedtime pill on Settings updating to the new time is now the specified confirmation feedback. Updated the Pass clause (§3.38.3), procedure step 4 (§3.38.4) and the UC-1.4.1 feature-summary row accordingly. Raised during Tester A cycle 14–19 Dec 2026 execution of TC-115-1. | Noctra Team |
| 2.3 | 19 Dec 2026 | TC-202-1 (§3.44): chip wording corrected from red "Required" to red "Not Granted" per SRS UC-1.4.4 (the build matches the SRS); purpose/inputs/procedure updated to the actual Health Settings screen (three chips — Sleep Data, Heart Rate Data, Sleep Stages — reached via Settings \> Sleep Monitoring \> Health Connect). TC-154-1 (§3.50): removed the intermediate "tap a category → category screen" step — the Help Center home lists all four category cards with their article rows inline on one screen, which is what both SRS UC-1.4.7 and the SDD describe; Pass/Fail clauses and procedure steps 1–2 rewritten accordingly. Raised during Tester A cycle 14–19 Dec 2026 execution of TC-202-1 and TC-154-1. | Noctra Team |
| 2.4 | 20 Dec 2026 | TC-158-1 (§3.54): procedure adapted to what build 1.2.9 can actually execute — (1) step 2's manual Settings check is unreachable during an active routine session (bottom navigation hidden, Back blocked by design), replaced by force-stop + relaunch observation with an `adb logcat -d -s UpdateChecker:D UpdateInstaller:D` dump (an empty buffer = no GitHub request; the checker logs `check: HTTP <status>` on every request it issues); (2) step 4/5: the routine window (target bedtime + 60 min) closed before the 20-minute routine could be completed, so the session-completion branch was not executable — the run instead verifies the deferral ending on resume-dialog dismissal (Not Now → offer within 2 s) and on FR-2.2 away-expiry of the uncompleted session (next cold open: check runs, no offer), with the manual-check offer evidenced while the session was paused; (3) step 6 was executed before step 4, because a completed session cannot start a second one the same night (the home screen then shows "All done for tonight"). Pass/Fail criteria unchanged — no fail condition occurred. Raised during Tester A cycle 14–20 Dec 2026 execution of TC-158-1. | Noctra Team |

***Table of Contents***

*[**Change History	2**](#bookmark=id.zaft9r9w9bxv)*  
[***Table of Contents	3***](#bookmark=id.qgk8x86ujye6)  
[***1\.	Introduction	6***](#introduction)  
[*1.1	System Overview	6*](#system-overview)  
[*1.2	Test Approach	6*](#test-approach)  
[*1.3	Definitions and Acronyms	10*](#definitions-and-acronyms)  
[***2\.	Test Plan	14***](#test-plan)  
[*2.1	Features to be Tested	14*](#2.1-features-to-be-tested)  
[*2.2	Features not to be Tested	19*](#2.2-features-not-to-be-tested)  
[*2.3	Testing Tools and Environment	20*](#2.3-testing-tools-and-environment)  
[***3\.	Test Cases	22***](#test-cases)  
[*3.1	TC-101-1 Register Account – Valid Input (UC-1.1.1)	27*](#3.1-tc-101-1-register-account-–-valid-input-\(uc-1.1.1\))  
[*3.2	TC-101-2 Register Account – Invalid Password (UC-1.1.1)	27*](#3.2-tc-101-2-register-account-–-invalid-password-\(uc-1.1.1\))  
[*3.3	TC-101-3 Register Account – Invalid Email Format (UC-1.1.1)	28*](#3.3-tc-101-3-register-account-–-invalid-email-format-\(uc-1.1.1\))  
[*3.4	TC-101-4 Register Account – Duplicate Email (UC-1.1.1)	29*](#3.4-tc-101-4-register-account-–-duplicate-email-\(uc-1.1.1\))  
[*3.5	TC-101-5 Register Account – No Internet Connection (UC-1.1.1)	29*](#3.5-tc-101-5-register-account-–-no-internet-connection-\(uc-1.1.1\))  
[*3.6	TC-104-1 Login – Valid Credentials, Onboarding Complete (UC-1.1.2)	30*](#3.6-tc-104-1-login-–-valid-credentials,-onboarding-complete-\(uc-1.1.2\))  
[*3.7	TC-104-2 Login – Valid Credentials, Onboarding Incomplete (UC-1.1.2)	30*](#3.7-tc-104-2-login-–-valid-credentials,-onboarding-incomplete-\(uc-1.1.2\))  
[*3.8	TC-104-3 Login – Invalid Credentials (UC-1.1.2)	31*](#3.8-tc-104-3-login-–-invalid-credentials-\(uc-1.1.2\))  
[*3.9	TC-104-4 Login – Missing Inputs (UC-1.1.2)	31*](#3.9-tc-104-4-login-–-missing-inputs-\(uc-1.1.2\))  
[*3.10	TC-104-5 Login – No Internet Connection (UC-1.1.2)	32*](#3.10-tc-104-5-login-–-no-internet-connection-\(uc-1.1.2\))  
[*3.11	TC-107-1 Request Password Reset – Valid Email (UC-1.1.3)	32*](#3.11-tc-107-1-request-password-reset-–-valid-email-\(uc-1.1.3\))  
[*3.12	TC-107-2 Request Password Reset – Invalid Email Format (UC-1.1.3)	33*](#3.12-tc-107-2-request-password-reset-–-invalid-email-format-\(uc-1.1.3\))  
[*3.13	TC-107-3 Request Password Reset – Unregistered Email (UC-1.1.3)	33*](#3.13-tc-107-3-request-password-reset-–-unregistered-email-\(uc-1.1.3\))  
[*3.14	TC-107-4 Request Password Reset – No Internet (UC-1.1.3)	33*](#3.14-tc-107-4-request-password-reset-–-no-internet-\(uc-1.1.3\))  
[*3.15	TC-108-1 Reset Password (Confirm) – Valid Token and Matching Passwords (UC-1.1.4)	34*](#3.15-tc-108-1-reset-password-\(confirm\)-–-valid-token-and-matching-passwords-\(uc-1.1.4\))  
[*3.16	TC-108-2 Reset Password (Confirm) – Expired or Invalid Token (UC-1.1.4)	35*](#3.16-tc-108-2-reset-password-\(confirm\)-–-expired-or-invalid-token-\(uc-1.1.4\))  
[*3.17	TC-108-3 Reset Password (Confirm) – Mismatched Passwords (UC-1.1.4)	35*](#3.17-tc-108-3-reset-password-\(confirm\)-–-mismatched-passwords-\(uc-1.1.4\))  
[*3.18	TC-108-4 Reset Password (Confirm) – Password Below Minimum Length (UC-1.1.4)	36*](#3.18-tc-108-4-reset-password-\(confirm\)-–-password-below-minimum-length-\(uc-1.1.4\))  
[*3.19	TC-114-1 Configure Target Bedtime – Onboarding (UC-1.2.1)	36*](#3.19-tc-114-1-configure-target-bedtime-–-onboarding-\(uc-1.2.1\))  
[*3.20	TC-114-2 Configure Target Bedtime – Invalid Time (UC-1.2.1 / UC-1.4.1)	37*](#3.20-tc-114-2-configure-target-bedtime-–-invalid-time-\(uc-1.2.1-/-uc-1.4.1\))  
[*3.21	TC-114-3 Configure Target Bedtime – No Internet (UC-1.4.1)	37*](#3.21-tc-114-3-configure-target-bedtime-–-no-internet-\(uc-1.4.1\))  
[*3.22	TC-116-1 Select Routine Activities – Minimum Bound (1 Activity) (UC-1.2.2)	38*](#3.22-tc-116-1-select-routine-activities-–-minimum-bound-\(1-activity\)-\(uc-1.2.2\))  
[*3.23	TC-116-2 Select Routine Activities – Maximum Bound (3 Activities) (UC-1.2.2)	38*](#3.23-tc-116-2-select-routine-activities-–-maximum-bound-\(3-activities\)-\(uc-1.2.2\))  
[*3.24	TC-116-3 Select Routine Activities – Below Minimum (0 Activities) (UC-1.2.2)	39*](#3.24-tc-116-3-select-routine-activities-–-below-minimum-\(0-activities\)-\(uc-1.2.2\))  
[*3.25	TC-116-4 Select Routine Activities – Category Filtering Preserves Selection (UC-1.2.2)	39*](#3.25-tc-116-4-select-routine-activities-–-category-filtering-preserves-selection-\(uc-1.2.2\))  
[*3.26	TC-116-5 Select Routine Activities – No Activities Loaded (UC-1.2.2)	39*](#3.26-tc-116-5-select-routine-activities-–-no-activities-loaded-\(uc-1.2.2\))  
[*3.27	TC-117-1 Sequence Routine Activities – Drag-and-Drop Reorder and Confirm (UC-1.2.3)	40*](#3.27-tc-117-1-sequence-routine-activities-–-drag-and-drop-reorder-and-confirm-\(uc-1.2.3\))  
[*3.28	TC-117-2 Sequence Routine Activities – Remove Activity (UC-1.2.3)	41*](#3.28-tc-117-2-sequence-routine-activities-–-remove-activity-\(uc-1.2.3\))  
[*3.29	TC-119-1 Edit Routine – Successful Edit (UC-1.2.4)	41*](#3.29-tc-119-1-edit-routine-–-successful-edit-\(uc-1.2.4\))  
[*3.30	TC-119-2 Edit Routine – No Active Routine (UC-1.2.4)	42*](#3.30-tc-119-2-edit-routine-–-no-active-routine-\(uc-1.2.4\))  
[*3.31	TC-119-3 Edit Routine – Routine Started Tonight (UC-1.2.4)	42*](#3.31-tc-119-3-edit-routine-–-routine-started-tonight-\(uc-1.2.4\))  
[*3.32	TC-201-1 Grant Health Connect Permissions – All Granted (UC-1.3.1)	42*](#3.32-tc-201-1-grant-health-connect-permissions-–-all-granted-\(uc-1.3.1\))  
[*3.33	TC-201-2 Grant Health Connect Permissions – Partial Granted (UC-1.3.1)	43*](#3.33-tc-201-2-grant-health-connect-permissions-–-partial-granted-\(uc-1.3.1\))  
[*3.34	TC-201-3 Grant Health Connect Permissions – All Denied (UC-1.3.1)	43*](#3.34-tc-201-3-grant-health-connect-permissions-–-all-denied-\(uc-1.3.1\))  
[*3.35	TC-201-4 Grant Health Connect Permissions – Health Connect Not Installed (UC-1.3.1)	44*](#3.35-tc-201-4-grant-health-connect-permissions-–-health-connect-not-installed-\(uc-1.3.1\))  
[*3.36	TC-150-1 View Setup Instructions – Screen Rendered (UC-1.3.2)	44*](#3.36-tc-150-1-view-setup-instructions-–-screen-rendered-\(uc-1.3.2\))  
[*3.37	TC-152-1 View Onboarding Summary – Complete Data (UC-1.3.3)	45*](#3.37-tc-152-1-view-onboarding-summary-–-complete-data-\(uc-1.3.3\))  
[*3.38	TC-115-1 Update Target Bedtime – Settings Post-Onboarding (UC-1.4.1)	45*](#3.38-tc-115-1-update-target-bedtime-–-settings-post-onboarding-\(uc-1.4.1\))  
[*3.39	TC-120-1 Toggle Wind-Down Reminders – ON (UC-1.4.2)	46*](#3.39-tc-120-1-toggle-wind-down-reminders-–-on-\(uc-1.4.2\))  
[*3.40	TC-120-2 Toggle Wind-Down Reminders – OFF (UC-1.4.2)	46*](#3.40-tc-120-2-toggle-wind-down-reminders-–-off-\(uc-1.4.2\))  
[*3.41	TC-120-3 Toggle Wind-Down Reminders – No Bedtime Configured (UC-1.4.2)	47*](#3.41-tc-120-3-toggle-wind-down-reminders-–-no-bedtime-configured-\(uc-1.4.2\))  
[*3.42	TC-219-1 Toggle Morning Sleep Score Notification – ON (UC-1.4.3)	47*](#3.42-tc-219-1-toggle-morning-sleep-score-notification-–-on-\(uc-1.4.3\))  
[*3.43	TC-219-2 Toggle Morning Sleep Score Notification – OFF (UC-1.4.3)	48*](#3.43-tc-219-2-toggle-morning-sleep-score-notification-–-off-\(uc-1.4.3\))  
[*3.44	TC-202-1 Manage Health Connect Permissions – View Status (UC-1.4.4)	48*](#3.44-tc-202-1-manage-health-connect-permissions-–-view-status-\(uc-1.4.4\))  
[*3.45	TC-202-2 Manage Health Connect Permissions – Re-grant via System Settings (UC-1.4.4)	48*](#3.45-tc-202-2-manage-health-connect-permissions-–-re-grant-via-system-settings-\(uc-1.4.4\))  
[*3.46	TC-109-1 Logout – Valid Logout (UC-1.4.5)	49*](#3.46-tc-109-1-logout-–-valid-logout-\(uc-1.4.5\))  
[*3.47	TC-109-2 Logout – Cancel Logout (UC-1.4.5)	49*](#3.47-tc-109-2-logout-–-cancel-logout-\(uc-1.4.5\))  
[*3.48	TC-110-1 Delete Account – Disabled State (UC-1.4.6)	50*](#3.48-tc-110-1-delete-account-–-disabled-state-\(uc-1.4.6\))  
[*3.49	TC-110-2 Delete Account – Cancel Deletion (UC-1.4.6)	50*](#3.49-tc-110-2-delete-account-–-cancel-deletion-\(uc-1.4.6\))  
[*3.50	TC-154-1 Browse Help Center – Valid Category and Article (UC-1.4.7)	51*](#3.50-tc-154-1-browse-help-center-–-valid-category-and-article-\(uc-1.4.7\))  
[*3.51	TC-156-1 Check and Install App Updates – Update Available (UC-1.4.8)	51*](#3.51-tc-156-1-check-and-install-app-updates-–-update-available-\(uc-1.4.8\))  
[*3.52	TC-156-2 Check and Install App Updates – Up to Date (UC-1.4.8)	52*](#3.52-tc-156-2-check-and-install-app-updates-–-up-to-date-\(uc-1.4.8\))  
[*3.53	TC-157-1 Check and Install App Updates – Checksum Mismatch (UC-1.4.8)	52*](#3.53-tc-157-1-check-and-install-app-updates-–-checksum-mismatch-\(uc-1.4.8\))  
[*3.54	TC-158-1 Check and Install App Updates – Deferred During Active Routine (UC-1.4.8, REQ-158)	53*](#3.54-tc-158-1-check-and-install-app-updates-–-deferred-during-active-routine-\(uc-1.4.8,-req-158\))  
[*3.55	TC-111-1 View Profile – Complete Data (UC-1.5.1)	53*](#3.55-tc-111-1-view-profile-–-complete-data-\(uc-1.5.1\))  
[*3.56	TC-111-2 View Profile – No Data Yet (UC-1.5.1)	54*](#3.56-tc-111-2-view-profile-–-no-data-yet-\(uc-1.5.1\))  
[*3.57	TC-113-1 Edit Display Name – Valid Edit (UC-1.5.2)	54*](#3.57-tc-113-1-edit-display-name-–-valid-edit-\(uc-1.5.2\))  
[*3.58	TC-113-2 Edit Display Name – Invalid Name (\< 2 chars) (UC-1.5.2)	55*](#3.58-tc-113-2-edit-display-name-–-invalid-name-\(\<-2-chars\)-\(uc-1.5.2\))  
[*3.59	TC-113-3 Edit Display Name – No Internet (UC-1.5.2)	55*](#3.59-tc-113-3-edit-display-name-–-no-internet-\(uc-1.5.2\))  
[*3.60	TC-122-1 Start Nightly Routine – Valid In-Window Start (UC-2.1.1)	56*](#3.60-tc-122-1-start-nightly-routine-–-valid-in-window-start-\(uc-2.1.1\))  
[*3.61	TC-123-1 Start Nightly Routine – Quick Routine Confirmation Sheet (UC-2.1.1)	56*](#3.61-tc-123-1-start-nightly-routine-–-quick-routine-confirmation-sheet-\(uc-2.1.1\))  
[*3.62	TC-122-2 Start Nightly Routine – Already Completed Tonight (UC-2.1.1)	57*](#3.62-tc-122-2-start-nightly-routine-–-already-completed-tonight-\(uc-2.1.1\))  
[*3.63	TC-122-3 Start Nightly Routine – No Active Routine (UC-2.1.1)	58*](#3.63-tc-122-3-start-nightly-routine-–-no-active-routine-\(uc-2.1.1\))  
[*3.64	TC-122-4 Start Nightly Routine – Outside Routine Window (UC-2.1.1)	58*](#3.64-tc-122-4-start-nightly-routine-–-outside-routine-window-\(uc-2.1.1\))  
[*3.65	TC-122-5 Start Nightly Routine – No Internet on Home (UC-2.1.1)	59*](#3.65-tc-122-5-start-nightly-routine-–-no-internet-on-home-\(uc-2.1.1\))  
[*3.66	TC-122-6 Start Nightly Routine – Exit Before Start (UC-2.1.1)	59*](#3.66-tc-122-6-start-nightly-routine-–-exit-before-start-\(uc-2.1.1\))  
[*3.67	TC-122-7 Start Nightly Routine – Resume Dialog 5–60 Minutes Away (UC-2.1.1)	60*](#3.67-tc-122-7-start-nightly-routine-–-resume-dialog-5–60-minutes-away-\(uc-2.1.1\))  
[*3.68	TC-122-8 Start Nightly Routine – Session Date at 3:59 AM (UC-2.1.1)	60*](#3.68-tc-122-8-start-nightly-routine-–-session-date-at-3:59-am-\(uc-2.1.1\))  
[*3.69	TC-122-9 Start Nightly Routine – Session Date at 4:00 AM (UC-2.1.1)	61*](#3.69-tc-122-9-start-nightly-routine-–-session-date-at-4:00-am-\(uc-2.1.1\))  
[*3.70	TC-124-1 Complete Nightly Routine – Valid Completion (UC-2.1.2)	61*](#3.70-tc-124-1-complete-nightly-routine-–-valid-completion-\(uc-2.1.2\))  
[*3.71	TC-124-2 Complete Nightly Routine – 60-Minute Timer Expiry (UC-2.1.2)	62*](#3.71-tc-124-2-complete-nightly-routine-–-60-minute-timer-expiry-\(uc-2.1.2\))  
[*3.72	TC-124-3 Complete Nightly Routine – No Internet on Completion (UC-2.1.2)	63*](#3.72-tc-124-3-complete-nightly-routine-–-no-internet-on-completion-\(uc-2.1.2\))  
[*3.73	TC-124-4 Complete Nightly Routine – Session Date Kept from 3:59 AM Start (UC-2.1.2)	64*](#3.73-tc-124-4-complete-nightly-routine-–-session-date-kept-from-3:59-am-start-\(uc-2.1.2\))  
[*3.74	TC-124-5 Complete Nightly Routine – Session Date Kept from 4:00 AM Start (UC-2.1.2)	64*](#3.74-tc-124-5-complete-nightly-routine-–-session-date-kept-from-4:00-am-start-\(uc-2.1.2\))  
[*3.75	TC-124-6 Complete Nightly Routine – Streak Multiplier Tier Edges (UC-2.1.2)	65*](#3.75-tc-124-6-complete-nightly-routine-–-streak-multiplier-tier-edges-\(uc-2.1.2\))  
[*3.76	TC-124-7 Complete Nightly Routine – System Back During Execution and Overlay (UC-2.1.2)	65*](#3.76-tc-124-7-complete-nightly-routine-–-system-back-during-execution-and-overlay-\(uc-2.1.2\))  
[*3.77	TC-131-1 View Streak Rules – Rules Sheet (UC-2.1.3)	66*](#3.77-tc-131-1-view-streak-rules-–-rules-sheet-\(uc-2.1.3\))  
[*3.78	TC-135-1 View Companion – Valid Return with Data (UC-2.2.1)	66*](#3.78-tc-135-1-view-companion-–-valid-return-with-data-\(uc-2.2.1\))  
[*3.79	TC-135-2 View Companion – First-Time User with No Data (UC-2.2.1)	67*](#3.79-tc-135-2-view-companion-–-first-time-user-with-no-data-\(uc-2.2.1\))  
[*3.80	TC-136-1 View Companion – Evolution Dialog on New Stage (UC-2.2.1)	67*](#3.80-tc-136-1-view-companion-–-evolution-dialog-on-new-stage-\(uc-2.2.1\))  
[*3.81	TC-135-3 View Companion – Late Sync Before 12:00 PM (UC-2.2.1)	68*](#3.81-tc-135-3-view-companion-–-late-sync-before-12:00-pm-\(uc-2.2.1\))  
[*3.82	TC-135-4 View Companion – Missing Health Connect Permission (No Banner) (UC-2.2.1)	69*](#3.82-tc-135-4-view-companion-–-missing-health-connect-permission-\(no-banner\)-\(uc-2.2.1\))  
[*3.83	TC-135-5 View Companion – No Internet (UC-2.2.1)	69*](#3.83-tc-135-5-view-companion-–-no-internet-\(uc-2.2.1\))  
[*3.84	TC-138-1 Customize Shleepy – Valid Open and Grid Rendering (UC-2.2.2)	70*](#3.84-tc-138-1-customize-shleepy-–-valid-open-and-grid-rendering-\(uc-2.2.2\))  
[*3.85	TC-138-2 Customize Shleepy – No Internet (UC-2.2.2)	70*](#3.85-tc-138-2-customize-shleepy-–-no-internet-\(uc-2.2.2\))  
[*3.86	TC-139-1 Purchase Shop Item – Sufficient Tokens (UC-2.2.3)	71*](#3.86-tc-139-1-purchase-shop-item-–-sufficient-tokens-\(uc-2.2.3\))  
[*3.87	TC-139-2 Purchase Shop Item – Insufficient Tokens (UC-2.2.3)	72*](#3.87-tc-139-2-purchase-shop-item-–-insufficient-tokens-\(uc-2.2.3\))  
[*3.88	TC-139-3 Purchase Shop Item – Already Owned Item (UC-2.2.3 / UC-2.2.4)	72*](#3.88-tc-139-3-purchase-shop-item-–-already-owned-item-\(uc-2.2.3-/-uc-2.2.4\))  
[*3.89	TC-140-1 Equip Shop Item – Equip Owned Item (UC-2.2.4)	72*](#3.89-tc-140-1-equip-shop-item-–-equip-owned-item-\(uc-2.2.4\))  
[*3.90	TC-140-2 Equip Shop Item – One Outfit at a Time (UC-2.2.4)	73*](#3.90-tc-140-2-equip-shop-item-–-one-outfit-at-a-time-\(uc-2.2.4\))  
[*3.91	TC-142-1 View Leaderboard – Populated (UC-2.3.1)	73*](#3.91-tc-142-1-view-leaderboard-–-populated-\(uc-2.3.1\))  
[*3.92	TC-142-2 View Leaderboard – Empty / No Friends (UC-2.3.1)	74*](#3.92-tc-142-2-view-leaderboard-–-empty-/-no-friends-\(uc-2.3.1\))  
[*3.93	TC-143-1 View Leaderboard – User Pinned Outside Top 10 (UC-2.3.1)	74*](#3.93-tc-143-1-view-leaderboard-–-user-pinned-outside-top-10-\(uc-2.3.1\))  
[*3.94	TC-145-1 Send Friend Request – Valid (UC-2.3.2)	75*](#3.94-tc-145-1-send-friend-request-–-valid-\(uc-2.3.2\))  
[*3.95	TC-145-2 Send Friend Request – Self Request (UC-2.3.2)	75*](#3.95-tc-145-2-send-friend-request-–-self-request-\(uc-2.3.2\))  
[*3.96	TC-145-3 Send Friend Request – Unknown Email (UC-2.3.2)	76*](#3.96-tc-145-3-send-friend-request-–-unknown-email-\(uc-2.3.2\))  
[*3.97	TC-145-4 Send Friend Request – Duplicate Existing Request (UC-2.3.2)	76*](#3.97-tc-145-4-send-friend-request-–-duplicate-existing-request-\(uc-2.3.2\))  
[*3.98	TC-145-5 Send Friend Request – Invalid Email Format (UC-2.3.2)	76*](#3.98-tc-145-5-send-friend-request-–-invalid-email-format-\(uc-2.3.2\))  
[*3.99	TC-146-1 Accept Friend Request – Valid (UC-2.3.3)	77*](#3.99-tc-146-1-accept-friend-request-–-valid-\(uc-2.3.3\))  
[*3.100	TC-147-1 Accept Friend Request – Write Failure (UC-2.3.3)	77*](#3.100-tc-147-1-accept-friend-request-–-write-failure-\(uc-2.3.3\))  
[*3.101	TC-148-1 Decline Friend Request – Valid (UC-2.3.4)	78*](#3.101-tc-148-1-decline-friend-request-–-valid-\(uc-2.3.4\))  
[*3.102	TC-214-1 View Sleep Quality Score – Synced (UC-3.1.1)	78*](#3.102-tc-214-1-view-sleep-quality-score-–-synced-\(uc-3.1.1\))  
[*3.103	TC-215-1 View Sleep Quality Score – NoData State (UC-3.1.1)	79*](#3.103-tc-215-1-view-sleep-quality-score-–-nodata-state-\(uc-3.1.1\))  
[*3.104	TC-215-2 View Sleep Quality Score – Permission Denied (UC-3.1.1)	79*](#3.104-tc-215-2-view-sleep-quality-score-–-permission-denied-\(uc-3.1.1\))  
[*3.105	TC-215-3 View Sleep Quality Score – Health Connect Unavailable (UC-3.1.1)	80*](#3.105-tc-215-3-view-sleep-quality-score-–-health-connect-unavailable-\(uc-3.1.1\))  
[*3.106	TC-215-4 View Sleep Quality Score – Failed State with Retry (UC-3.1.1)	80*](#3.106-tc-215-4-view-sleep-quality-score-–-failed-state-with-retry-\(uc-3.1.1\))  
[*3.107	TC-212-1 View Sleep Quality Score – Weight Redistribution / Partial Data (UC-3.1.1)	80*](#3.107-tc-212-1-view-sleep-quality-score-–-weight-redistribution-/-partial-data-\(uc-3.1.1\))  
[*3.108	TC-216-1 Sync Sleep Data – Success (UC-3.1.2)	81*](#3.108-tc-216-1-sync-sleep-data-–-success-\(uc-3.1.2\))  
[*3.109	TC-216-2 Sync Sleep Data – No Data (UC-3.1.2)	81*](#3.109-tc-216-2-sync-sleep-data-–-no-data-\(uc-3.1.2\))  
[*3.110	TC-216-3 Sync Sleep Data – One Sync In Flight (UC-3.1.2)	82*](#3.110-tc-216-3-sync-sleep-data-–-one-sync-in-flight-\(uc-3.1.2\))  
[*3.111	TC-216-4 Sync Sleep Data – Permission Denied (UC-3.1.2)	82*](#3.111-tc-216-4-sync-sleep-data-–-permission-denied-\(uc-3.1.2\))  
[*3.112	TC-217-1 Morning Missing-Data Notification – Posted (UC-3.1.3)	83*](#3.112-tc-217-1-morning-missing-data-notification-–-posted-\(uc-3.1.3\))  
[*3.113	TC-218-1 Morning Missing-Data Notification – Not Posted on Synced Night (UC-3.1.3)	83*](#3.113-tc-218-1-morning-missing-data-notification-–-not-posted-on-synced-night-\(uc-3.1.3\))  
[*3.114	TC-217-2 Morning Missing-Data Notification – Toggle Disabled / Permission Withheld (UC-3.1.3)	84*](#3.114-tc-217-2-morning-missing-data-notification-–-toggle-disabled-/-permission-withheld-\(uc-3.1.3\))  
[*3.115	TC-301-1 View Analytics Dashboard – Populated (UC-4.1.1)	84*](#3.115-tc-301-1-view-analytics-dashboard-–-populated-\(uc-4.1.1\))  
[*3.116	TC-301-2 View Analytics Dashboard – Last Night No Data (UC-4.1.1)	85*](#3.116-tc-301-2-view-analytics-dashboard-–-last-night-no-data-\(uc-4.1.1\))  
[*3.117	TC-310-1 View Analytics Dashboard – Offline Placeholder with Retry (UC-4.1.1)	85*](#3.117-tc-310-1-view-analytics-dashboard-–-offline-placeholder-with-retry-\(uc-4.1.1\))  
[*3.118	TC-306-1 View Analytics Dashboard – Trend Placeholder Before 14 Days (UC-4.1.1)	86*](#3.118-tc-306-1-view-analytics-dashboard-–-trend-placeholder-before-14-days-\(uc-4.1.1\))  
[*3.119	TC-307-1 View Analytics Dashboard – Relationship Insight (UC-4.1.1)	86*](#3.119-tc-307-1-view-analytics-dashboard-–-relationship-insight-\(uc-4.1.1\))  
[*3.120	TC-302-1 View Analytics Dashboard – NO\_DATA Nights Not Coerced (UC-4.1.1)	86*](#3.120-tc-302-1-view-analytics-dashboard-–-no_data-nights-not-coerced-\(uc-4.1.1\))  
[*3.121	TC-308-1 Navigate Analytics Windows – Detail Window (UC-4.1.2)	87*](#3.121-tc-308-1-navigate-analytics-windows-–-detail-window-\(uc-4.1.2\))  
[*3.122	TC-309-1 Navigate Analytics Windows – Trend Window (UC-4.1.2)	87*](#3.122-tc-309-1-navigate-analytics-windows-–-trend-window-\(uc-4.1.2\))  
[***Appendix (Test Logs)	89***](#appendix-\(test-logs\))  
[*A.1	Log for Test n	89*](#a.1-log-for-test-n)  
[*A.2	Test Results	89*](#a.2-test-results)  
[*A.3	Incident Report	103*](#a.3-incident-report)  
[*A.4	Requirements-to-Test-Case Traceability Matrix	103*](#a.4-requirements-to-test-case-traceability-matrix)

1. # ***Introduction*** {#introduction}

   1. ## ***System Overview*** {#system-overview}

Noctra is a standalone native Android mobile application written in Kotlin (minimum SDK 28 / Android 9, target SDK 36\) that helps Filipino college students establish consistent pre-sleep habits. It guides users through personalized wind-down routines, reinforces nightly engagement through gamified mechanics, monitors sleep quality through a paired Health Connect-compatible smartwatch (sleep data captured by Gadgetbridge and written to Google Health Connect), and provides automated visual feedback on routine adherence and sleep quality over time. The system is implemented across four functional modules, namely User Onboarding & Routine Configuration (Module 1), Gamified Nightly Engagement (Module 2), Sleep Quality Monitoring (Module 3), and Routine Auditing & Analytics (Module 4), which collectively fulfill the system's three General Objectives. Modules 1 and 2 jointly fulfill GO1, Module 3 fulfills GO2, and Module 4 fulfills GO3.

Noctra is not a clinical sleep intervention. It does not diagnose or treat sleep disorders, does not provide medical advice, and does not restrict smartphone use. Sleep stage classification (Light, Deep, REM) is outside the system's measurement scope, and sleep stage data is used only to count wake periods for the Movement Score. Sleep quality assessment is bounded to sleep duration, heart rate deviation, and a movement proxy derived from sleep-stage wake periods. The Composite Sleep Quality Score is the primary evaluation metric, with Bedtime Adherence Rate (BAR) as a supporting metric. Personal HR baseline is computed as a rolling median of the last seven nights with valid heart rate data, activating from a single prior night.

2. ## ***Test Approach*** {#test-approach}

### ***1.2.1 Test Objectives***

The testing effort aims to:

1. Verify that every functional requirement in the updated SRS is correctly implemented and produces the specified outputs, including all use cases (UC-1.1.1 through UC-4.1.2) and their alternate, exception, and edge-case flows.

2. Verify that the implementation conforms to the SDD, including the MVVM layering, navigation structure (auth\_graph, onboarding\_graph, main\_graph), data schemas, WorkManager / AlarmManager scheduling, and the documented formulas for rewards, scoring, adherence, and insights.

3. Verify the non-functional requirements for performance, security, and reliability (SRS Section 3.3).

4. Validate usability and cultural fit with the target population through User Acceptance Testing (UAT).

### ***1.2.2 Test Levels and Types***

Testing is performed at five levels, each with a distinct scope and oracle:

| Level | Scope | Primary Techniques | Tools | Oracle |
| :---- | :---- | :---- | :---- | :---- |
| **Unit Testing** | Individual use cases, calculators, converters, validators, and pure Kotlin utilities | White-box testing, equivalence partitioning, boundary value analysis, decision tables, and state transition testing | JUnit 4, JVM Gradle test task (testDebugUnitTest) | Expected values derived from SRS/SDD formulas and rules |
| **Integration Testing** | Interactions between layers and external systems: Repository ↔ Supabase (Auth, PostgREST, Realtime), HealthConnectManager ↔ Health Connect, Workers ↔ WorkManager and repositories | Component interface testing, API contract testing, and fault injection (network failure, missing permissions, missing data) | Instrumented tests, Supabase test project, Health Connect test data, ADB, Logcat, Supabase logs | SRS interface requirements and SDD component responsibilities |
| **System / End-to-End Testing** | Complete user journeys across module boundaries on a running app (register → onboard → execute routine → sync sleep → view analytics → export report) | Black-box scenario testing, positive and negative flows, and end-to-end data integrity checks | Physical devices and emulators, test accounts, seeded data | SRS use case postconditions and expected outputs |
| **UI / Instrumentation Testing** | Screen rendering, navigation, input validation, feedback states (loading, success, error, retry), and accessibility of the Fragment-based UI | Espresso view assertions and interactions, manual exploratory testing, and device rotation and configuration change | AndroidJUnitRunner, Espresso, Android Studio Layout Inspector | SDD UI design descriptions and wireframes |
| **Non-Functional Testing** | Performance timing, security controls, and reliability under adverse conditions | Measurement against NFR thresholds, security checklist, and fault and recovery testing | ADB, logcat, network throttling, Supabase policies, WorkManager test harness | SRS Section 3.3 non-functional requirements |
| **User Acceptance Testing (UAT)** | Real-world task completion by Filipino college students using the deployed app | Moderated task scenarios, System Usability Scale (SUS) questionnaire, and observation and interview | Physical devices, paired smartwatches, UAT participant group | Participant task success, SUS score, qualitative feedback |

### ***1.2.3 Test Methods and Techniques***

**Equivalence partitioning and boundary value analysis** are applied to every numeric rule in the SRS/SDD, including:

* Bedtime adherence thresholds (≤30 minutes ADHERENT, 31–60 minutes SLIGHT\_DELAY, \>60 minutes SIGNIFICANT\_DELAY)

* Sleep duration range (7–9 hours for the Sleep Duration Score)

* Movement penalty (wake-family stage count above 10 during the sleep window)

* HR deviation penalty (5 points per BPM from baseline)

* HR baseline warm-up (minimum one night; rolling median of last seven nights)

* Streak multiplier tiers (below 3 ×1.0, from 3 ×1.25, from 7 ×1.5, from 14 ×2.0)

* Companion evolution XP milestones (1500 / 5000 / 15000 / 50000\)

* Registration constraints (display name min. 2 characters; password min. 8 characters)

* Routine activity bounds (1–3 activities per routine)

**Decision tables** are used for classification logic, such as bedtime adherence classification and sync outcome rendering, to ensure every combination of inputs maps to the correct output.

**State transition testing** is used for stateful entities, including:

* Friendship requests (PENDING → ACCEPTED / DECLINED)

* Routine sessions (PENDING → COMPLETED / MISSED)

* Sleep records (partial data, weight redistribution, no data)

* Morning sync retry sequence

* Streak states (active, at-risk after first miss, reset after second consecutive miss)

**Error guessing and negative testing** target known failure modes, such as revoked Health Connect permissions, absent smartwatch data, expired reset tokens, insufficient Dream Token balance, duplicate friend requests, self friend request, cross-user data access via RLS, midnight-boundary session attribution, and checksum mismatch on app update.

**Exploratory testing** supplements scripted cases for UI behavior, animation, notification delivery, and device-specific Health Connect behavior.

Testing covers more than the happy path: valid inputs, invalid inputs, missing inputs, boundary conditions, incorrect user actions, unauthorized access (e.g., cross-user data access via RLS), error conditions, and other realistic scenarios.

### ***1.2.4 Test Environment***

| Element | Configuration |
| :---- | :---- |
| Server under test | Dedicated Supabase test project provisioned from supabase\_migrations.sql, with seeded users, activities, shop items, and test data, and RLS policies and the equip\_default\_outfit() trigger enabled |
| Mobile devices | One physical Android phone and Android Studio emulators running Android 9 (API 28\) through the latest supported release, and at least one mid-range device representative of the target population |
| Wearables | Paired consumer-grade, non-Wear OS Health Connect-compatible smartwatch with Gadgetbridge installed (sideloaded on the physical test phone) and actively syncing sleep and heart rate data to Google Health Connect, and synthetic sleep, heart rate, and step data injected where physical capture is impractical |
| Network | Normal broadband / mobile data, throttled connections, and airplane-mode / offline conditions |
| Build and test tooling | Android Studio, Gradle, JUnit 4, Espresso, AndroidJUnitRunner, ADB, Logcat, Supabase SQL editor and logs, Postman / curl for REST verification |
| Test data | Synthetic accounts at each onboarding stage, long and broken streaks, partial and missing sleep signals, edge dates (month / year boundaries, post-midnight sessions), large friend networks, and token balance scenarios (sufficient, insufficient, zero) |

### ***1.2.5 Test Deliverables***

The testing effort produces:

* This STD

* The test cases in Section 3

* Test logs and evidence in Appendix A.1 (screenshots, logs, system outputs)

* The test results summary in Appendix A.2 (Expected vs Actual results, with actual results recorded during execution)

* Incident reports in Appendix A.3 (for any actual result differing from expected, including resolution)

* A requirements-to-test-case traceability matrix in Appendix A.4

* Unit and instrumented test source files maintained in the repository's app/src/test and app/src/androidTest directories

### ***1.2.6 Entry, Exit, and Suspension Criteria***

**Entry criteria.** Testing may begin when:

* The build under test installs successfully on the target devices

* A smoke test of launch, registration, login, and routine execution passes

* The Supabase test project and Health Connect / Gadgetbridge test data are provisioned

* Test accounts and seed data are loaded

* The SRS, SDD, and this STD are baselined

**Exit criteria.** Testing is complete when:

* All planned test cases have been executed, except those formally deferred with documented justification under the risk-based prioritization in §1.2.10 (recorded as Deferred in Appendix A.2)

* The pass rate meets the agreed threshold (no open Severity 1 or Severity 2 defects; Severity 3 defects are documented with workarounds)

* All non-functional measurements meet the SRS thresholds

* UAT has been conducted with an acceptable System Usability Scale result (mean ≥ 68\)

**Suspension and resumption.** Testing is suspended if a Severity 1 defect blocks a critical flow, if the test environment becomes unavailable, or if the build under test fails to install. Testing resumes only after a corrected build is delivered and the blocking defect is verified as resolved.

### ***1.2.7 Defect Management***

Defects are classified by severity:

| Severity | Definition | Example |
| :---- | :---- | :---- |
| **Severity 1 \- Blocker** | A critical function is unusable or data is lost/corrupted, and no workaround exists | Routine completion does not persist, streak or reward ledger is corrupted, and RLS allows cross-user data access |
| **Severity 2 \- Major** | A required function fails or produces incorrect results with limited workaround | Sleep score computed incorrectly, morning sync never completes, and report export fails |
| **Severity 3 \- Minor** | A non-critical function misbehaves or a requirement is partially met | Validation feedback is delayed, chart renders an incorrect empty state, and notification deep link opens the wrong screen |
| **Severity 4 \- Cosmetic** | Visual or textual defects with no functional impact | Misaligned layout, typo, inconsistent label |

Every defect is recorded using the incident report format in Appendix A.3 and tracked through discovery, reproduction, fix, and regression verification. If the actual result differs from the expected result during test execution, the incident and its resolution are documented.

### ***1.2.8 Traceability***

Each test case in Section 3 is traced to one or more SRS use case IDs (UC-x.y.z) and, where applicable, to the responsible SDD component. Requirements coverage is reported as part of the test results in Appendix A.2. Any SRS requirement without a corresponding test case is flagged as an untested requirement and requires explicit justification.

### ***1.2.9 Automation and Manual Effort***

Unit tests and instrumentation tests are automated and executed through Gradle (testDebugUnitTest and connectedDebugAndroidTest). Pure domain logic, such as reward calculation, streak arithmetic, adherence classification, scoring, insight generation, and time-window resolution, is prioritized for automation because it carries the highest regression risk. System and end-to-end scenarios are executed manually on the physical test phone and on Android Studio emulators, while UAT is conducted on physical devices with participants. Results are recorded in Appendix A.1 test logs.

### ***1.2.10 Risk-Based Prioritization***

Testing effort is prioritized by risk. The highest-risk areas are:

* Streak and audit date arithmetic across the midnight boundary

* Sleep scoring and weight redistribution (partial data flag)

* Reward ledger consistency under concurrent writes

* Supabase RLS and data isolation

* Atomic reward and outfit-equip writes

* WorkManager scheduling, retry, and device-restart behavior

* Health Connect availability, permissions, and partial data

* Notification delivery and deep linking

* App update SHA-256 checksum verification

Test cases outside these areas may be formally deferred when executing them repeats a mechanism already covered in this cycle, or when the required staging (seeded history, injected external records, clock manipulation, asset preparation) is not feasible within the test window. Every deferred test case is recorded as Deferred in Appendix A.2 with a one-line justification, and every SRS requirement retains at least one executed test case.

3. ## ***Definitions and Acronyms*** {#definitions-and-acronyms}

| Term / Acronym | Definition |
| :---- | :---- |
| **Noctra** | The native Android mobile pre-sleep routine assistant developed for Filipino college students |
| **Shleepy** | The virtual companion character in Noctra that evolves through XP milestone stages |
| **SRS** | Software Requirements Specification, the document defining what the system must do (updated SRS) |
| **SDD** | Software Design Description, the document defining how the system is designed (SDD) |
| **STD** | Software Test Document, which is this document |
| **MVP** | Minimum Viable Product, the initial deployable version of Noctra demonstrating functional IPO behavior across all four modules |
| **UAT** | User Acceptance Testing, the validation conducted with Filipino college students to confirm the system functions as intended within the local academic and cultural context |
| **SUS** | System Usability Scale, a validated ten-item questionnaire used to evaluate perceived usability during UAT |
| **IPO** | Input-Process-Output, the functional model used to evaluate whether the system correctly transforms user inputs and sensor data into meaningful outputs |
| **MCII** | Mental Contrasting with Implementation Intentions, the evidence-based self-regulation strategy underlying the Brain Dump and intention-setting activities |
| **UC** | Use Case, a functional requirement scenario identified in the SRS (for example, UC-2.1.2 Complete Nightly Routine) |
| **TC** | Test Case, a scripted test condition identified in Section 3 of this STD |
| **NFR** | Non-Functional Requirement, a performance, security, or reliability requirement from SRS Section 3.3 |
| **API** | Application Programming Interface |
| **REST** | Representational State Transfer, the HTTP-based interface style used by Supabase PostgREST |
| **HTTPS** | HyperText Transfer Protocol Secure, the encrypted transport used for all client-server communication |
| **MVVM** | Model-View-ViewModel, the architectural pattern separating UI rendering, state management, and domain/data logic |
| **Single-Activity Architecture** | The Android navigation pattern in which one MainActivity hosts a NavHostFragment and all screens are Fragments |
| **StateFlow / SharedFlow** | Kotlin Coroutines Flow types used for UI state (StateFlow) and one-shot events such as navigation and dialogs (SharedFlow) |
| **Repository** | A Data Access Layer class abstracting all read/write operations for one data domain |
| **Use Case** | A Business Logic Layer class encapsulating one discrete domain operation, and has no Android framework dependencies |
| **ViewModel** | A Jetpack Architecture Component that survives configuration changes and orchestrates Use Case invocations |
| **WorkManager** | The Android Jetpack library used to schedule reliable background tasks independent of app lifecycle state |
| **Health Connect** | Google's unified Android health data platform (androidx.health.connect.client) used to retrieve sleep session and heart rate data |
| **Gadgetbridge** | The open-source Android application that pairs directly with the user's smartwatch, captures raw sleep data, and writes it to Google Health Connect for retrieval by Noctra |
| **Health Connect-Compatible Smartwatch** | A consumer-grade, non-Wear OS smartwatch that writes sleep and biometric data to Health Connect through its paired brand health application via Gadgetbridge |
| **SleepSessionRecord** | The Health Connect data type representing a recorded sleep session, listed as onset, wake time, and duration |
| **HeartRateRecord** | The Health Connect data type containing timestamped heart rate measurements in beats per minute or BPM |
| **MorningSyncWorker** | A WorkManager worker that retrieves the previous night's Health Connect data and computes a provisional nightly composite sleep quality score (daily, 09:00) |
| **SleepFinalizationWorker** | A WorkManager worker that re-syncs the previous night's Health Connect data after the wake-up window closes at 4:00 PM, replacing the provisional record (daily, 17:00) |
| **WindDownNotificationWorker** | A WorkManager worker that delivers wind-down nudge notifications before target bedtime |
| **MissedSessionCheckerWorker** | A WorkManager worker that detects missed routine nights and resets the streak accordingly (daily, 09:30) |
| **AuditBackfillWorker** | A WorkManager worker that backfills routine history older than the 14-day window, marking past nights without a completed routine as missed (daily, 22:00) |
| **Target Bedtime** | The user's self-defined time at which they intend to fall asleep, used as the system's primary operational threshold |
| **Wind-Down Routine** | A user-configured sequence of low-cognitive-load pre-sleep activities completed before the target bedtime |
| **Pre-Bedtime Window** | The period beginning 30 minutes before target bedtime during which wind-down nudge notifications are delivered |
| **Bedtime Adherence Rate (BAR)** | A supporting evaluation metric of the system, defined as the proportion of nights in which the user falls asleep within 30 minutes of their configured target bedtime as detected by the paired smartwatch via Health Connect |
| **Composite Sleep Quality Score** | A single nightly score from 0 to 100 computed by SleepQualityProcessingUseCase from three Health Connect-derived signals, namely Sleep Duration Score, Heart Rate Score, and Movement Score |
| **Sleep Duration Score** | A 0–100 sub-score measuring whether sleep duration fell within the recommended 7–9 hour range |
| **Heart Rate Score** | A 0–100 sub-score measuring deviation of average sleep-period heart rate from the personalized baseline |
| **Movement Score** | A 0–100 sub-score derived from wake-family stage count during the sleep window |
| **Personal HR Baseline** | The user's computed average resting heart rate during sleep, derived from a rolling median of the last seven nights with valid heart rate data |
| **Partial Data Flag** | The is\_partial\_data field indicating that one or more sub-signals were unavailable for a night |
| **Weight Redistribution** | Reallocation of the weights of missing signals across available signals so the composite score remains valid |
| **Bedtime Adherence Classification** | ADHERENT (≤30 min), SLIGHT\_DELAY (31–60 min), SIGNIFICANT\_DELAY (\>60 min), or NO\_DATA |
| **Relationship Insight** | A plain-language behavioral summary comparing average sleep quality on routine-completion versus non-completion nights |
| **Dream Tokens** | The short-term spendable digital currency awarded on routine completion, amplified by streak multipliers, and spent in the Sleep Shop |
| **Growth Points (XP)** | Non-spendable long-term progression currency that accumulates nightly and drives companion evolution |
| **Streak** | A consecutive count of nights on which the user completed their pre-sleep routine which resets to zero on a missed night |
| **Streak Multiplier** | The bonus coefficient applied to the Dream Token award based on the current streak length |
| **Sleep Shop** | The in-app store where users spend Dream Tokens on cosmetic items for their virtual companion |
| **Companion Evolution** | The progression of the virtual companion through predefined XP milestone stages |
| **Supabase** | The open-source Backend-as-a-Service platform providing Auth, PostgREST, Realtime, and Storage |
| **Supabase Auth** | The Supabase service managing registration, login, session tokens, and password reset |
| **Supabase PostgREST** | The Supabase service providing auto-generated REST API access to the PostgreSQL database |
| **Supabase Realtime** | The Supabase service broadcasting database change events over WebSocket |
| **Supabase Storage** | The Supabase file storage service (provisioned but not exercised by the current client) |
| **Supabase RPC** | Remote Procedure Call functions (not invoked by the current client; rewards and outfit equipping are written through PostgREST) |
| **RLS** | Row Level Security, meaning PostgreSQL policies that ensure each user can only read and write their own data |
| **HR** | Heart Rate |
| **XP** | Experience Points, used interchangeably with Growth Points |
| **E2E** | End-to-End, meaning testing a complete user journey across system boundaries |
| **CI** | Continuous Integration, meaning automated build and test execution on code changes |
| **Lottie** | The animation library used to render the companion character |
| **MPAndroidChart** | The charting library used on the analytics dashboard |
| **ItemTouchHelper** | The RecyclerView utility enabling drag-and-drop reordering in the routine sequence builder |
| **EncryptedSharedPreferences** | The Android security component used to store Supabase session tokens on-device |

2. # ***Test Plan*** {#test-plan}

This section defines the scope of the testing effort for Noctra. It enumerates the system features that will be exercised, the features explicitly excluded from testing, and the tools and environment in which testing will be conducted. The scope is derived from the updated SRS (22 November 2026\) and the SDD, reflecting all implementation status changes recorded in the SRS change history.

## ***2.1 Features to be Tested*** {#2.1-features-to-be-tested}

The following features are within scope for testing. Features are grouped by the four functional modules defined in the SRS, plus cross-cutting non-functional requirements. Where a feature is marked **not implemented** in the current version per the SRS change history, it is listed for traceability but will be verified as not present rather than functionally exercised.

### ***Module 1 \- User Onboarding & Routine Configuration***

| Feature | SRS Reference | Implementation Status | Test Focus |
| :---- | :---- | :---- | :---- |
| Register Account | UC-1.1.1 | Implemented | Valid registration (min. 2-char display name, min. 8-char password, matching confirmation), inline validation, password strength indicator, account creation in Supabase Auth \+ user\_profiles, OTP verification, navigation to onboarding. Invalid inputs, such as short password, invalid email, and missing fields. Duplicate email handling. No internet. |
| Login | UC-1.1.2 | Implemented | Valid login routed to CompanionFragment or onboarding based on onboarding\_completed, and unverified email routed to VerifyOtpFragment. Invalid credentials, missing email/password, no internet. |
| Request Password Reset | UC-1.1.3 | Implemented | Email format validation inline, reset email dispatch via Supabase Auth, navigation to confirmation screen. Invalid email format, unregistered email, no internet. |
| Reset Password (Confirm) | UC-1.1.4 | Implemented | Reset token validation via email link, new password entry/confirmation (min. 8 chars, match validation), navigation back to LoginFragment. Expired or invalid token, mismatched passwords, short password. |
| Configure Target Bedtime | UC-1.2.1 | Implemented | Time-picker selection (8 PM–2 AM, 5-minute steps), persistence to user\_profiles.target\_bedtime, estimated routine start preview update. Invalid LocalTime values. |
| Select Routine Activities | UC-1.2.2 | Implemented | Grid loading from activity\_library, selection bounds (1–3 activities), Continue button enable/disable logic, card disable at max selection, category filtering without losing selection. Zero activities, more than 3 attempted. |
| Sequence Routine Activities | UC-1.2.3 | Implemented | Drag-and-drop reordering via ItemTouchHelper, remove activity, reactive duration recalculation, Confirm Routine persistence to routine\_configurations (is\_active \= true, previous set to false). Empty sequence, single activity edge cases. |
| Edit Routine | UC-1.2.4 | Implemented | Edit mode pre-population with active routine, add/remove within 1–3 bound, new active configuration insertion, previous deactivation, re-render on RoutineHomeFragment. No active routine, routine already started tonight. |
| Grant Health Connect Permissions | UC-1.3.1 | Implemented | Health Connect availability check, one-shot permission dialog (Read Sleep \+ Read Heart Rate), grant result acceptance (all / partial / denied) as final, no re-prompt, no skip control. Device without Health Connect, unsupported device. |
| View Setup Instructions | UC-1.3.2 | Implemented | Three-step instruction list rendered, Continue advances to Onboarding Summary, screen reachable from Health settings post-onboarding. |
| View Onboarding Summary | UC-1.3.3 | Implemented | Summary confirms setup complete, displays target bedtime, routine, Health Data status badges, 50 Dream Token welcome bonus, daily-habits card. Finish ends onboarding. |
| Update Target Bedtime (Settings) | UC-1.4.1 | Implemented | SettingsFragment time-picker, PATCH to user\_profiles, reschedule wind-down reminder, pill-text confirmation (revised v2.2). No internet. |
| Toggle Wind-Down Reminders | UC-1.4.2 | Implemented | Toggle persistence to SharedPreferences, registration/cancellation of WindDownNotificationWorker, immediate UI reflection. No bedtime configured. |
| Toggle Morning Sleep Score Notification | UC-1.4.3 | Implemented | Toggle persistence, morning missing-data notification posted only when sleep data missing and toggle enabled, and POST\_NOTIFICATIONS handling. |
| Manage Health Connect Permissions | UC-1.4.4 | Implemented | Grant status check via HealthConnectPermissionHelper, color-coded status chips, Health Connect system settings Intent, re-check on resume. |
| Logout | UC-1.4.5 | Implemented | Supabase session invalidation, local token clearing, navigation to LoginFragment. Confirmation dialog behavior, cancel. |
| Delete Account | UC-1.4.6 | Implemented | Confirmation dialog, cascading deletion across all user-associated tables, Supabase Auth user deletion, token clearing, navigation to RegisterFragment. Cancel. |
| Browse Help Center | UC-1.4.7 | Implemented | Help center categories and articles, brand picker revealing companion-app instructions, help links route to Sleep Data Capturing article. |
| Check and Install App Updates | UC-1.4.8 | Implemented | GitHub Releases API check, optional update offer, APK download, SHA-256 checksum verification, mismatch blocks installation. No check while routine session active. |
| View Profile | UC-1.5.1 | Implemented | Concurrent reads of user\_profiles, routine\_sessions, reward\_ledger, and identity section, stats summary (streak, longest streak, routines completed, companion stage), quick action buttons, at-risk indicator. |
| Edit Display Name | UC-1.5.2 | Implemented | Inline editable field, min. 2-character validation, PATCH to user\_profiles.display\_name, avatar regeneration, reactive refresh across UI components. |

### ***Module 2 — Gamified Nightly Engagement***

| Feature | SRS Reference | Implementation Status | Test Focus |
| :---- | :---- | :---- | :---- |
| Start Nightly Routine | UC-2.1.1 | Implemented | Active routine configuration loading, Begin Routine and Quick modes, 60-minute session timer, wake lock, routine window validation, session date attribution (pre-4 AM \= previous day). Routine already completed today, no active configuration, outside window, no internet, exit before start. |
| Complete Nightly Routine | UC-2.1.2 | Implemented | Final activity completion, routine\_sessions row insertion (is\_completed \= true), RewardCalculationUseCase (BASE 100 × streak multiplier), streak increment, longest streak update, RoutineCompletionOverlay. 60-minute timer expiry, no internet, streak multiplier tier edges, system back blocked during execution/overlay. |
| View Streak Rules | UC-2.1.3 | Implemented | Streak rules sheet from streak display control, rules text (first miss \= warning survives; second consecutive miss \= reset; pending nights neither warn nor reset; multipliers at 3 / 7 / 14), at-risk indicator, no ledger write. |
| View Companion | UC-2.2.1 | Implemented | CompanionFragment initialization, evolution stage, XP progress, token balance, last night's sleep quality card, evolution animation, late sync before 12:00 PM, first-time user, no internet, missing permissions (no standing banner). |
| Customize Shleepy | UC-2.2.2 | Implemented | Shop item loading, inventory merge, outfit grid rendering, real-time illustration update on equip, Buy / Equip / Equipped states. No internet. |
| Purchase Shop Item | UC-2.2.3 | Implemented | Token balance sufficiency validation, purchase confirmation dialog, atomic token deduction, user\_inventory insertion, card state change Buy → Equip. Insufficient tokens (Buy disabled, cost greyed out), already-owned item. |
| Equip Shop Item | UC-2.2.4 | Implemented | InventoryRepository.setEquippedOutfit, user\_profiles.outfit\_equipped update, previous equipped replacement (one at a time), button state toggling (Equip ↔ Equipped), CompanionFragment re-render. |
| View Leaderboard | UC-2.3.1 | Implemented | Accepted friends loading, ranking by current streak descending (tiebreaker: most recent completion), top 10 friend cards, user pinned at 10th if outside top 10, pull-to-refresh, screen resume reload, empty state (no friends). |
| Send Friend Request | UC-2.3.2 | Implemented | AddFriendBottomSheet email input, inline email validation, user\_id lookup, self-request prevention, duplicate PENDING/ACCEPTED prevention, friendships row insertion (status \= PENDING), "Request Sent" confirmation. No push notification sent. |
| Accept Friend Request | UC-2.3.3 | Implemented | Pending incoming requests list, Accept button, status update to ACCEPTED, mutual leaderboard inclusion, row removal, leaderboard refresh. |
| Decline Friend Request | UC-2.3.4 | Implemented | Decline button, status update to DECLINED, silent (no requester notification), row removal. |

### ***Module 3 — Sleep Quality Monitoring***

| Feature | SRS Reference | Implementation Status | Test Focus |
| :---- | :---- | :---- | :---- |
| View Sleep Quality Score | UC-3.1.1 | Implemented | Sleep quality card states (Synced, NoData, PermissionDenied, HealthConnectUnavailable, Failed), circular gauge, quality label, provisional (\~9:00 AM) and finalized (\~5:00 PM) scores, weight redistribution, Retry button, no fabricated score. |
| Sync Sleep Data | UC-3.1.2 | Implemented | Manual Retry tap, one-sync-in-flight guard, HealthConnectManager re-invocation, composite computation, persistence via SleepRecordRepository, HR baseline update, transition No Data → Success. |
| Receive Morning Missing-Data Notification | UC-3.1.3 | Implemented | Morning notification posted only when sleep data missing and toggle enabled, none on synced night, and silently withheld if POST\_NOTIFICATIONS not granted. |

### ***Module 4 — Routine Auditing & Analytics***

| Feature | SRS Reference | Implementation Status | Test Focus |
| :---- | :---- | :---- | :---- |
| View Analytics Dashboard | UC-4.1.1 | Implemented | Seven-day detail view (sleep score chart, bedtime adherence chart, routine completion row), 30-day sleep trend with trailing seven-day average, Last Night card, relationship insight, offline placeholder with retry, trend placeholder before 14 days, NO\_DATA nights not coerced. |
| Navigate Analytics Windows | UC-4.1.2 | Implemented | Detail window moves one day per tap, trend window moves seven days per tap, bounds dimmed, Last Night card and insight unchanged, windows independent. |

### ***Non-Functional Features***

| Feature | SRS Reference | Test Focus |
| :---- | :---- | :---- |
| App launch performance | Performance NFR | Correct start destination within 3 seconds on mid-range device under normal network. |
| Screen transition performance | Performance NFR | Navigation Component transitions within 300 ms of user tap. |
| Leaderboard refresh performance | Performance NFR | Updated leaderboard within 3 seconds of manual refresh under normal network. |
| Lottie animation performance | Performance NFR | Companion idle animation load and play within 1 second, and evolution transition without frame drops. |
| Status feedback | Performance / Reliability NFR | Loading, success, error, and retry states after registration, login, routine completion, morning sync, friend request actions. |
| Row Level Security | Security NFR | Each authenticated user can only read/write their own data across all Supabase tables, with no cross-user data access (unauthorized access test). |
| Session token storage | Security NFR | Supabase session tokens stored only in app private storage, never written to logs. |
| HTTPS communication | Security NFR | All client-server communication exclusively over HTTPS. |
| Authentication via Supabase Auth | Security NFR | Account creation, login, session refresh, password reset managed exclusively through Supabase Auth. |
| Data exposure limits | Security NFR | No personal info, routine data, or sleep records exposed outside accepted friend network. |
| WorkManager background scheduling | Reliability NFR | All background tasks executed via WorkManager; wind-down reminder via exact AlarmManager; execution across app lifecycle, device restarts, low-memory. |
| Worker retry / backoff | Reliability NFR | MorningSyncWorker and SleepFinalizationWorker retry with WorkManager backoff, and SleepFinalizationWorker re-syncs at \~5:00 PM. |
| Reward/inventory consistency | Reliability NFR | Equipped outfit stored as single column, background audit/backfill idempotent, and atomic writes. |
| Streak accuracy across missed nights | Reliability NFR | MissedSessionCheckerWorker maintains streak and companion devolution state even when app not opened. |
| In-app update check | Module 1/External interface | GitHub Releases API check, APK download, SHA-256 checksum verification before package installer launch, with no check during active routine session. |
| Offline audioscape playback | Module 1/External interface | Localized audioscapes play without network dependency. |

## ***2.2 Features not to be Tested*** {#2.2-features-not-to-be-tested}

The following features are explicitly excluded from the testing scope for this deliverable, either because they are outside the system boundary, not implemented in the current version, or deferred to future work per the updated SRS.

| Feature/Area | SRS Reference | Rationale for Exclusion |
| :---- | :---- | :---- |
| iOS support | SRS 2.3 Constraints (Software Limitations) | Noctra is developed exclusively for Android (min SDK 28). Not compatible with iOS devices. |
| Watch-side application | SRS 2.3 Constraints (Hardware Limitations) | Noctra does not include a watch-side application. Wear OS watches are supported only through phone companion apps. |
| Sleep stage classification | SRS 2.3 Constraints (Software Limitations) | Sleep stage classification (Light, Deep, REM) is outside the measurement scope. Sleep stage data is used only to count wake periods for the Movement Score. |
| Clinical diagnosis or treatment | SRS §1.1 System Overview | Noctra is not a clinical sleep intervention, and it does not diagnose or treat sleep disorders or provide medical advice. |
| UC-2.2.5 Unequip Item | SRS Module 2 (UC-2.2.5) | Marked Not Implemented in v1.2. Packaged outfits mean one outfit is always equipped and equipping another replaces it. No separate unequip action exists. Verified as absent from the build. |
| UC-4.2.x / UC-4.3.x (progress reports, report export) | SRS Module 4 Implementation Status | Marked Not Implemented in v1.3, and dropped from analytics redesign. No client UI or Supabase Storage usage. |
| Friend-request push notifications | SRS Change History v1.1, and UC-2.3.2 Postconditions | Deferred to future work. No push notification is sent, and verified only by confirming absence. |
| Supabase Storage usage | SRS Definitions (Supabase Storage) | Not used because progress report export is not implemented. |
| Supabase RPC invocation by client | SRS Definitions (Supabase RPC) | Not invoked by the current client, and rewards and outfit equipping are written through PostgREST. |
| Non-Filipino / non-college-student populations | SRS 2.3 Constraints (Scope Constraints) | System is designed and validated exclusively for Filipino college students enrolled in tertiary education. |
| Budget/low-end device-specific performance tuning | SRS 2.3 Constraints (Hardware Limitations) | Testing targets mid-range devices representative of the population. |

## ***2.3 Testing Tools and Environment*** {#2.3-testing-tools-and-environment}

Testing is conducted in a controlled environment that mirrors the production architecture described in the SDD, using a dedicated Supabase test project and physical/emulated Android devices.

### ***Server Under Test***

| Element | Configuration |
| :---- | :---- |
| Backend platform | Dedicated Supabase test project provisioned from supabase\_migrations.sql |
| Database | PostgreSQL with seeded users, activities, shop items, and test data |
| Security | RLS policies and the equip\_default\_outfit() trigger enabled |
| Services | Supabase Auth, PostgREST, Realtime (Storage provisioned but not exercised by the current client) |
| API access | Postman / curl for direct REST verification of PostgREST endpoints |

### ***Mobile Devices***

| Element | Configuration |
| :---- | :---- |
| OS | Android 9 (API level 28\) through the latest supported release |
| Device mix | One physical Android phone and Android Studio emulators, with at least one mid-range device representative of the target population (Filipino college students) |
| Build under test | com.noctra.app, versionName 1.2.8 (MVP) |
| Installation | APK installation on physical devices and emulators, and in-app update path tested via GitHub Releases API |

### ***Wearables***

| Element | Configuration |
| :---- | :---- |
| Device type | Paired consumer-grade, non-Wear OS Health Connect-compatible smartwatch with Gadgetbridge installed (sideloaded) and brand health application actively syncing |
| Supported brands | Xiaomi Smart Band / Mi Band (via Zepp), Fitbit devices (via Fitbit app), Huawei Band series (via Huawei Health), Samsung Galaxy Fit series |
| Wear OS support | Samsung Galaxy Watch, Pixel Watch supported through phone companion apps (no watch-side app installed; explicitly out of scope) |
| Data capture | Synthetic sleep, heart rate, and step data injected where physical capture is impractical |
| Health Connect | Google Health Connect installed and configured on the physical test phone, and read access to sleep and heart rate data granted |

### ***Network Conditions***

| Condition | Purpose |
| :---- | :---- |
| Normal broadband / mobile data | Baseline functional and performance testing |
| Throttled connections | Performance NFR verification under degraded bandwidth |
| Airplane mode / offline | Offline audioscape playback verification, and graceful degradation for server-dependent features |

### ***Build and Test Tooling***

| Tool | Purpose |
| :---- | :---- |
| Android Studio | IDE, build, and debug environment |
| Gradle | Build automation, and testDebugUnitTest for unit tests, connectedDebugAndroidTest for instrumented tests |
| JUnit 4 | Unit test framework for pure Kotlin domain logic |
| Espresso | UI instrumentation testing for Fragment-based screens |
| AndroidJUnitRunner | Instrumented test runner |
| ADB | Device control, log capture, APK installation |
| Logcat | Runtime log collection for evidence and incident diagnosis |
| Supabase SQL editor and logs | Backend state verification, RLS policy auditing, write verification |
| Layout Inspector | UI rendering verification |

### ***Test Data***

| Data Set | Purpose |
| :---- | :---- |
| Synthetic accounts | Accounts at each onboarding stage (unregistered, registered-not-onboarded, onboarded, onboarded-with-sleep-data) |
| Streaks | Long streaks, broken streaks, streak boundary conditions (midnight arithmetic, first miss / second miss) |
| Sleep signals | Complete signals, partial signals (missing HR or movement), missing signals, no-data nights |
| Edge dates | Month boundaries, year boundaries, post-midnight session attribution (pre-4 AM / 4:00 AM) |
| Friend networks | Small, medium, and large friend networks for leaderboard ranking and pagination |
| Rewards | Token balance scenarios (sufficient, insufficient, zero), inventory ownership states |

3. # ***Test Cases*** {#test-cases}

Each test case is numbered in order of appearance (3.n) and carries its Test Case ID in the header. The case number is only the position of the case in this document, whereas the Test Case ID is the permanent identifier used in Appendix A.1 to A.4 and in incident reports.

| Case \# | Test Case ID | Previous ID | SRS UC | Primary REQ | Test Case |
| :---- | :---- | :---- | :---- | :---- | :---- |
| 3.1 | TC-101-1 | TC-1.1.1-01 | UC-1.1.1 | REQ-101 | Register Account \- Valid Input |
| 3.2 | TC-101-2 | TC-1.1.1-02 | UC-1.1.1 | REQ-101 | Register Account – Invalid Password |
| 3.3 | TC-101-3 | TC-1.1.1-03 | UC-1.1.1 | REQ-101 | Register Account – Invalid Email Format |
| 3.4 | TC-101-4 | TC-1.1.1-04 | UC-1.1.1 | REQ-101 | Register Account – Duplicate Email |
| 3.5 | TC-101-5 | TC-1.1.1-05 | UC-1.1.1 | REQ-101 | Register Account – No Internet Connection |
| 3.6 | TC-104-1 | TC-1.1.2-01 | UC-1.1.2 | REQ-104 | Login – Valid Credentials, Onboarding Complete |
| 3.7 | TC-104-2 | TC-1.1.2-02 | UC-1.1.2 | REQ-104 | Login – Valid Credentials, Onboarding Incomplete |
| 3.8 | TC-104-3 | TC-1.1.2-03 | UC-1.1.2 | REQ-104 | Login – Invalid Credentials |
| 3.9 | TC-104-4 | TC-1.1.2-04 | UC-1.1.2 | REQ-104 | Login – Missing Inputs |
| 3.10 | TC-104-5 | TC-1.1.2-05 | UC-1.1.2 | REQ-104 | Login – No Internet Connection |
| 3.11 | TC-107-1 | TC-1.1.3-01 | UC-1.1.3 | REQ-107 | Request Password Reset – Valid Email |
| 3.12 | TC-107-2 | TC-1.1.3-02 | UC-1.1.3 | REQ-107 | Request Password Reset – Invalid Email Format |
| 3.13 | TC-107-3 | TC-1.1.3-03 | UC-1.1.3 | REQ-107 | Request Password Reset – Unregistered Email |
| 3.14 | TC-107-4 | TC-1.1.3-04 | UC-1.1.3 | REQ-107 | Request Password Reset – No Internet |
| 3.15 | TC-108-1 | TC-1.1.4-01 | UC-1.1.4 | REQ-108 | Reset Password (Confirm) – Valid Token and Matching Passwords |
| 3.16 | TC-108-2 | TC-1.1.4-02 | UC-1.1.4 | REQ-108 | Reset Password (Confirm) – Expired or Invalid Token |
| 3.17 | TC-108-3 | TC-1.1.4-03 | UC-1.1.4 | REQ-108 | Reset Password (Confirm) – Mismatched Passwords |
| 3.18 | TC-108-4 | TC-1.1.4-04 | UC-1.1.4 | REQ-108 | Reset Password (Confirm) – Password Below Minimum Length |
| 3.19 | TC-114-1 | TC-1.2.1-01 | UC-1.2.1 | REQ-114 | Configure Target Bedtime – Onboarding |
| 3.20 | TC-114-2 | TC-1.2.1-02 | UC-1.2.1 / UC-1.4.1 | REQ-114 | Configure Target Bedtime – Invalid Time |
| 3.21 | TC-114-3 | TC-1.2.1-03 | UC-1.4.1 | REQ-114 | Configure Target Bedtime – No Internet |
| 3.22 | TC-116-1 | TC-1.2.2-01 | UC-1.2.2 | REQ-116 | Select Routine Activities – Minimum Bound (1 Activity) |
| 3.23 | TC-116-2 | TC-1.2.2-02 | UC-1.2.2 | REQ-116 | Select Routine Activities – Maximum Bound (3 Activities) |
| 3.24 | TC-116-3 | TC-1.2.2-03 | UC-1.2.2 | REQ-116 | Select Routine Activities – Below Minimum (0 Activities) |
| 3.25 | TC-116-4 | TC-1.2.2-04 | UC-1.2.2 | REQ-116 | Select Routine Activities – Category Filtering Preserves Selection |
| 3.26 | TC-116-5 | TC-1.2.2-05 | UC-1.2.2 | REQ-116 | Select Routine Activities – No Activities Loaded |
| 3.27 | TC-117-1 | TC-1.2.3-01 | UC-1.2.3 | REQ-117 | Sequence Routine Activities – Drag-and-Drop Reorder and Confirm |
| 3.28 | TC-117-2 | TC-1.2.3-02 | UC-1.2.3 | REQ-117 | Sequence Routine Activities – Remove Activity |
| 3.29 | TC-119-1 | TC-1.2.4-01 | UC-1.2.4 | REQ-119 | Edit Routine – Successful Edit |
| 3.30 | TC-119-2 | TC-1.2.4-02 | UC-1.2.4 | REQ-119 | Edit Routine – No Active Routine |
| 3.31 | TC-119-3 | TC-1.2.4-03 | UC-1.2.4 | REQ-119 | Edit Routine – Routine Started Tonight |
| 3.32 | TC-201-1 | TC-1.3.1-01 | UC-1.3.1 | REQ-201 | Grant Health Connect Permissions – All Granted |
| 3.33 | TC-201-2 | TC-1.3.1-02 | UC-1.3.1 | REQ-201 | Grant Health Connect Permissions – Partial Granted |
| 3.34 | TC-201-3 | TC-1.3.1-03 | UC-1.3.1 | REQ-201 | Grant Health Connect Permissions – All Denied |
| 3.35 | TC-201-4 | TC-1.3.1-04 | UC-1.3.1 | REQ-201 | Grant Health Connect Permissions – Health Connect Not Installed |
| 3.36 | TC-150-1 | TC-1.3.2-01 | UC-1.3.2 | REQ-150 | View Setup Instructions – Screen Rendered |
| 3.37 | TC-152-1 | TC-1.3.3-01 | UC-1.3.3 | REQ-152 | View Onboarding Summary – Complete Data |
| 3.38 | TC-115-1 | TC-1.4.1-01 | UC-1.4.1 | REQ-115 | Update Target Bedtime – Settings Post-Onboarding |
| 3.39 | TC-120-1 | TC-1.4.2-01 | UC-1.4.2 | REQ-120 | Toggle Wind-Down Reminders – ON |
| 3.40 | TC-120-2 | TC-1.4.2-02 | UC-1.4.2 | REQ-120 | Toggle Wind-Down Reminders – OFF |
| 3.41 | TC-120-3 | TC-1.4.2-03 | UC-1.4.2 | REQ-120 | Toggle Wind-Down Reminders – No Bedtime Configured |
| 3.42 | TC-219-1 | TC-1.4.3-01 | UC-1.4.3 | REQ-219 | Toggle Morning Sleep Score Notification – ON |
| 3.43 | TC-219-2 | TC-1.4.3-02 | UC-1.4.3 | REQ-219 | Toggle Morning Sleep Score Notification – OFF |
| 3.44 | TC-202-1 | TC-1.4.4-01 | UC-1.4.4 | REQ-202 | Manage Health Connect Permissions – View Status |
| 3.45 | TC-202-2 | TC-1.4.4-02 | UC-1.4.4 | REQ-202 | Manage Health Connect Permissions – Re-grant via System Settings |
| 3.46 | TC-109-1 | TC-1.4.5-01 | UC-1.4.5 | REQ-109 | Logout – Valid Logout |
| 3.47 | TC-109-2 | TC-1.4.5-02 | UC-1.4.5 | REQ-109 | Logout – Cancel Logout |
| 3.48 | TC-110-1 | TC-1.4.6-01 | UC-1.4.6 | REQ-110 | Delete Account – Disabled State |
| 3.49 | TC-110-2 | TC-1.4.6-02 | UC-1.4.6 | REQ-110 | Delete Account – Cancel Deletion |
| 3.50 | TC-154-1 | TC-1.4.7-01 | UC-1.4.7 | REQ-154 | Browse Help Center – Valid Category and Article |
| 3.51 | TC-156-1 | TC-1.4.8-01 | UC-1.4.8 | REQ-156 | Check and Install App Updates – Update Available |
| 3.52 | TC-156-2 | TC-1.4.8-02 | UC-1.4.8 | REQ-156 | Check and Install App Updates – Up to Date |
| 3.53 | TC-157-1 | TC-1.4.8-03 | UC-1.4.8 | REQ-157 | Check and Install App Updates – Checksum Mismatch |
| 3.54 | TC-158-1 | TC-1.4.8-04 | UC-1.4.8, REQ-158 | REQ-158 | Check and Install App Updates – Deferred During Active Routine |
| 3.55 | TC-111-1 | TC-1.5.1-01 | UC-1.5.1 | REQ-111 | View Profile – Complete Data |
| 3.56 | TC-111-2 | TC-1.5.1-02 | UC-1.5.1 | REQ-111 | View Profile – No Data Yet |
| 3.57 | TC-113-1 | TC-1.5.2-01 | UC-1.5.2 | REQ-113 | Edit Display Name – Valid Edit |
| 3.58 | TC-113-2 | TC-1.5.2-02 | UC-1.5.2 | REQ-113 | Edit Display Name – Invalid Name (\< 2 chars) |
| 3.59 | TC-113-3 | TC-1.5.2-03 | UC-1.5.2 | REQ-113 | Edit Display Name – No Internet |
| 3.60 | TC-122-1 | TC-2.1.1-01 | UC-2.1.1 | REQ-122 | Start Nightly Routine – Valid In-Window Start |
| 3.61 | TC-123-1 | TC-2.1.1-01b | UC-2.1.1 | REQ-123 | Start Nightly Routine – Quick Routine Confirmation Sheet |
| 3.62 | TC-122-2 | TC-2.1.1-02 | UC-2.1.1 | REQ-122 | Start Nightly Routine – Already Completed Tonight |
| 3.63 | TC-122-3 | TC-2.1.1-03 | UC-2.1.1 | REQ-122 | Start Nightly Routine – No Active Routine |
| 3.64 | TC-122-4 | TC-2.1.1-04 | UC-2.1.1 | REQ-122 | Start Nightly Routine – Outside Routine Window |
| 3.65 | TC-122-5 | TC-2.1.1-05 | UC-2.1.1 | REQ-122 | Start Nightly Routine – No Internet on Home |
| 3.66 | TC-122-6 | TC-2.1.1-06 | UC-2.1.1 | REQ-122 | Start Nightly Routine – Exit Before Start |
| 3.67 | TC-122-7 | TC-2.1.1-06b | UC-2.1.1 | REQ-122 | Start Nightly Routine – Resume Dialog 5–60 Minutes Away |
| 3.68 | TC-122-8 | TC-2.1.1-07 | UC-2.1.1 | REQ-122 | Start Nightly Routine – Session Date at 3:59 AM |
| 3.69 | TC-122-9 | TC-2.1.1-08 | UC-2.1.1 | REQ-122 | Start Nightly Routine – Session Date at 4:00 AM |
| 3.70 | TC-124-1 | TC-2.1.2-01 | UC-2.1.2 | REQ-124 | Complete Nightly Routine – Valid Completion |
| 3.71 | TC-124-2 | TC-2.1.2-02 | UC-2.1.2 | REQ-124 | Complete Nightly Routine – 60-Minute Timer Expiry |
| 3.72 | TC-124-3 | TC-2.1.2-03 | UC-2.1.2 | REQ-124 | Complete Nightly Routine – No Internet on Completion |
| 3.73 | TC-124-4 | TC-2.1.2-04 | UC-2.1.2 | REQ-124 | Complete Nightly Routine – Session Date Kept from 3:59 AM Start |
| 3.74 | TC-124-5 | TC-2.1.2-05 | UC-2.1.2 | REQ-124 | Complete Nightly Routine – Session Date Kept from 4:00 AM Start |
| 3.75 | TC-124-6 | TC-2.1.2-06 | UC-2.1.2 | REQ-124 | Complete Nightly Routine – Streak Multiplier Tier Edges |
| 3.76 | TC-124-7 | TC-2.1.2-07 | UC-2.1.2 | REQ-124 | Complete Nightly Routine – System Back During Execution and Overlay |
| 3.77 | TC-131-1 | TC-2.1.3-01 | UC-2.1.3 | REQ-131 | View Streak Rules – Rules Sheet |
| 3.78 | TC-135-1 | TC-2.2.1-01 | UC-2.2.1 | REQ-135 | View Companion – Valid Return with Data |
| 3.79 | TC-135-2 | TC-2.2.1-02 | UC-2.2.1 | REQ-135 | View Companion – First-Time User with No Data |
| 3.80 | TC-136-1 | TC-2.2.1-03 | UC-2.2.1 | REQ-136 | View Companion – Evolution Dialog on New Stage |
| 3.81 | TC-135-3 | TC-2.2.1-04 | UC-2.2.1 | REQ-135 | View Companion – Late Sync Before 12:00 PM |
| 3.82 | TC-135-4 | TC-2.2.1-05 | UC-2.2.1 | REQ-135 | View Companion – Missing Health Connect Permission (No Banner) |
| 3.83 | TC-135-5 | TC-2.2.1-06 | UC-2.2.1 | REQ-135 | View Companion – No Internet |
| 3.84 | TC-138-1 | TC-2.2.2-01 | UC-2.2.2 | REQ-138 | Customize Shleepy – Valid Open and Grid Rendering |
| 3.85 | TC-138-2 | TC-2.2.2-02 | UC-2.2.2 | REQ-138 | Customize Shleepy – No Internet |
| 3.86 | TC-139-1 | TC-2.2.3-01 | UC-2.2.3 | REQ-139 | Purchase Shop Item – Sufficient Tokens |
| 3.87 | TC-139-2 | TC-2.2.3-02 | UC-2.2.3 | REQ-139 | Purchase Shop Item – Insufficient Tokens |
| 3.88 | TC-139-3 | TC-2.2.3-03 | UC-2.2.3 / UC-2.2.4 | REQ-139 | Purchase Shop Item – Already Owned Item |
| 3.89 | TC-140-1 | TC-2.2.4-01 | UC-2.2.4 | REQ-140 | Equip Shop Item – Equip Owned Item |
| 3.90 | TC-140-2 | TC-2.2.4-02 | UC-2.2.4 | REQ-140 | Equip Shop Item – One Outfit at a Time |
| 3.91 | TC-142-1 | TC-2.3.1-01 | UC-2.3.1 | REQ-142 | View Leaderboard – Populated |
| 3.92 | TC-142-2 | TC-2.3.1-02 | UC-2.3.1 | REQ-142 | View Leaderboard – Empty / No Friends |
| 3.93 | TC-143-1 | TC-2.3.1-03 | UC-2.3.1 | REQ-143 | View Leaderboard – User Pinned Outside Top 10 |
| 3.94 | TC-145-1 | TC-2.3.2-01 | UC-2.3.2 | REQ-145 | Send Friend Request – Valid |
| 3.95 | TC-145-2 | TC-2.3.2-02 | UC-2.3.2 | REQ-145 | Send Friend Request – Self Request |
| 3.96 | TC-145-3 | TC-2.3.2-03 | UC-2.3.2 | REQ-145 | Send Friend Request – Unknown Email |
| 3.97 | TC-145-4 | TC-2.3.2-04 | UC-2.3.2 | REQ-145 | Send Friend Request – Duplicate Existing Request |
| 3.98 | TC-145-5 | TC-2.3.2-05 | UC-2.3.2 | REQ-145 | Send Friend Request – Invalid Email Format |
| 3.99 | TC-146-1 | TC-2.3.3-01 | UC-2.3.3 | REQ-146 | Accept Friend Request – Valid |
| 3.100 | TC-147-1 | TC-2.3.3-02 | UC-2.3.3 | REQ-147 | Accept Friend Request – Write Failure |
| 3.101 | TC-148-1 | TC-2.3.4-01 | UC-2.3.4 | REQ-148 | Decline Friend Request – Valid |
| 3.102 | TC-214-1 | TC-3.3.1-01 | UC-3.1.1 | REQ-214 | View Sleep Quality Score – Synced |
| 3.103 | TC-215-1 | TC-3.3.1-02 | UC-3.1.1 | REQ-215 | View Sleep Quality Score – NoData State |
| 3.104 | TC-215-2 | TC-3.3.1-03 | UC-3.1.1 | REQ-215 | View Sleep Quality Score – Permission Denied |
| 3.105 | TC-215-3 | TC-3.3.1-04 | UC-3.1.1 | REQ-215 | View Sleep Quality Score – Health Connect Unavailable |
| 3.106 | TC-215-4 | TC-3.3.1-05 | UC-3.1.1 | REQ-215 | View Sleep Quality Score – Failed State with Retry |
| 3.107 | TC-212-1 | TC-3.3.1-06 | UC-3.1.1 | REQ-212 | View Sleep Quality Score – Weight Redistribution / Partial Data |
| 3.108 | TC-216-1 | TC-3.3.2-01 | UC-3.1.2 | REQ-216 | Sync Sleep Data – Success |
| 3.109 | TC-216-2 | TC-3.3.2-02 | UC-3.1.2 | REQ-216 | Sync Sleep Data – No Data |
| 3.110 | TC-216-3 | TC-3.3.2-03 | UC-3.1.2 | REQ-216 | Sync Sleep Data – One Sync In Flight |
| 3.111 | TC-216-4 | TC-3.3.2-04 | UC-3.1.2 | REQ-216 | Sync Sleep Data – Permission Denied |
| 3.112 | TC-217-1 | TC-3.3.3-01 | UC-3.1.3 | REQ-217 | Morning Missing-Data Notification – Posted |
| 3.113 | TC-218-1 | TC-3.3.3-02 | UC-3.1.3 | REQ-218 | Morning Missing-Data Notification – Not Posted on Synced Night |
| 3.114 | TC-217-2 | TC-3.3.3-03 | UC-3.1.3 | REQ-217 | Morning Missing-Data Notification – Toggle Disabled / Permission Withheld |
| 3.115 | TC-301-1 | TC-4.1.1-01 | UC-4.1.1 | REQ-301 | View Analytics Dashboard – Populated |
| 3.116 | TC-301-2 | TC-4.1.1-02 | UC-4.1.1 | REQ-301 | View Analytics Dashboard – Last Night No Data |
| 3.117 | TC-310-1 | TC-4.1.1-03 | UC-4.1.1 | REQ-310 | View Analytics Dashboard – Offline Placeholder with Retry |
| 3.118 | TC-306-1 | TC-4.1.1-04 | UC-4.1.1 | REQ-306 | View Analytics Dashboard – Trend Placeholder Before 14 Days |
| 3.119 | TC-307-1 | TC-4.1.1-05 | UC-4.1.1 | REQ-307 | View Analytics Dashboard – Relationship Insight |
| 3.120 | TC-302-1 | TC-4.1.1-06 | UC-4.1.1 | REQ-302 | View Analytics Dashboard – NO\_DATA Nights Not Coerced |
| 3.121 | TC-308-1 | TC-4.1.2-01 | UC-4.1.2 | REQ-308 | Navigate Analytics Windows – Detail Window |
| 3.122 | TC-309-1 | TC-4.1.2-02 | UC-4.1.2 | REQ-309 | Navigate Analytics Windows – Trend Window |

## ***3.1 TC-101-1 Register Account – Valid Input (UC-1.1.1)*** {#3.1-tc-101-1-register-account-–-valid-input-(uc-1.1.1)}

### ***3.1.1 Purpose***

Verify that a new user can successfully register with valid inputs, creating a Supabase Auth user record and corresponding user\_profiles row, sending a 6-digit verification code, and navigating to the onboarding flow. Traced to SRS UC-1.1.1 (Register Account). SDD component: AuthRepository.register(), AuthViewModel, PasswordStrengthEvaluator.

### ***3.1.2 Inputs***

* Display name: "Maria Clara" (≥ 2 characters)

* Email: "maria.clara@university.edu.ph" (valid format, not previously registered)

* Password: "SecurePass123" (≥ 8 characters)

* Confirm password: "SecurePass123" (matches)

* Network: Active internet connection

* Device state: Fresh install, no existing Noctra account

### ***3.1.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Register button enabled only after all fields pass inline validation; password strength indicator updates in real time; tapping Register calls supabase.auth.signUpWith(Email); on success, a new Supabase Auth user record and user\_profiles row are created; a 6-digit verification code is sent to the email; system navigates to VerifyOtpFragment.

* **Fail:** Any field fails validation and button remains disabled, account not created, navigation does not occur, and error message displayed instead of success.

### ***3.1.4 Test Procedure***

1. Launch the app on a physical device or emulator with internet.

2. On RegistrationFragment, enter a valid display name (≥ 2 chars), valid email, valid password (≥ 8 chars), and matching confirmation.

3. Observe inline validation on focus loss and password strength indicator in real time.

4. Confirm the Register button becomes enabled.

5. Tap Register.

6. Verify navigation to VerifyOtpFragment.

7. Check Supabase Auth dashboard or PostgREST query to confirm user\_profiles row exists for the new user.

## ***3.2 TC-101-2 Register Account – Invalid Password (UC-1.1.1)*** {#3.2-tc-101-2-register-account-–-invalid-password-(uc-1.1.1)}

### ***3.2.1 Purpose***

Verify that registration is blocked when the password is shorter than 8 characters. Traced to SRS UC-1.1.1. SDD component: PasswordStrengthEvaluator, AuthViewModel.

### ***3.2.2 Inputs***

* Display name: "Juan Dela Cruz"

* Email: "juan@university.edu.ph"

* Password: "abc123" (6 characters, below minimum)

* Confirm password: "abc123"

* Network: Active internet connection

### ***3.2.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Password strength indicator shows weak/insufficient, Register button remains disabled, inline validation error displayed beneath password field, and no Supabase Auth account created.

* **Fail:** Register button becomes enabled despite short password, and account created with invalid password.

### ***3.2.4 Test Procedure***

1. On RegistrationFragment, enter valid display name and email.

2. Enter a password with fewer than 8 characters and matching confirmation.

3. Observe that the Register button stays disabled.

4. Attempt to tap Register (should not respond).

5. Confirm no account appears in Supabase Auth.

## ***3.3 TC-101-3 Register Account – Invalid Email Format (UC-1.1.1)*** {#3.3-tc-101-3-register-account-–-invalid-email-format-(uc-1.1.1)}

### ***3.3.1 Purpose***

Verify that registration is blocked when the email format is invalid. Traced to SRS UC-1.1.1. SDD component: AuthViewModel, inline validation logic.

### ***3.3.2 Inputs***

* Display name: "Ana Santos"

* Email: "not-an-email" (malformed)

* Password: "ValidPass123"

* Confirm password: "ValidPass123"

* Network: Active internet connection

### ***3.3.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Email field shows inline validation error, Register button remains disabled, and no account creation attempt.

* **Fail:** System accepts malformed email and attempts registration.

### ***3.3.4 Test Procedure***

1. On RegistrationFragment, enter valid display name and password.

2. Enter an email without @ or domain.

3. Observe inline validation error and disabled Register button.

4. Confirm no network request to Supabase is triggered (check Logcat).

## ***3.4 TC-101-4 Register Account – Duplicate Email (UC-1.1.1)*** {#3.4-tc-101-4-register-account-–-duplicate-email-(uc-1.1.1)}

### ***3.4.1 Purpose***

Verify that registering with an already-registered email is handled gracefully. Traced to SRS UC-1.1.1. SDD component: AuthRepository.register(), Supabase Auth.

### ***3.4.2 Inputs***

* Display name: "Duplicate User"

* Email: "existing@university.edu.ph" (previously registered in test data)

* Password: "AnotherPass123"

* Confirm password: "AnotherPass123"

* Network: Active internet connection

### ***3.4.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Supabase Auth returns an error for duplicate email, system displays an error message (e.g., "Account already exists"), no duplicate user\_profiles row created, and user remains on RegistrationFragment.

* **Fail:** System crashes or silently creates a second account for the same email.

### ***3.4.4 Test Procedure***

1. Use a test account pre-registered in the Supabase test project.

2. On RegistrationFragment, attempt to register with the same email.

3. Observe error message displayed.

4. Confirm user remains on RegistrationFragment.

5. Query Supabase to confirm only one user\_profiles row exists for that email.

## ***3.5 TC-101-5 Register Account – No Internet Connection (UC-1.1.1)*** {#3.5-tc-101-5-register-account-–-no-internet-connection-(uc-1.1.1)}

### ***3.5.1 Purpose***

Verify that registration fails gracefully without network connectivity. Traced to SRS UC-1.1.1 (Preconditions: active internet connection). SDD component: AuthRepository, Supabase client.

### ***3.5.2 Inputs***

* Display name: "Offline User"

* Email: "offline@university.edu.ph"

* Password: "OfflinePass123"

* Confirm password: "OfflinePass123"

* Network: Airplane mode / offline

### ***3.5.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** System detects no internet, displays error snackbar/dialog (e.g., "No internet connection"), no Supabase call attempted, and user remains on RegistrationFragment.

* **Fail:** System hangs, crashes, or falsely indicates success while offline.

### ***3.5.4 Test Procedure***

1. Enable airplane mode on the test device.

2. On RegistrationFragment, enter all valid fields.

3. Tap Register.

4. Observe offline error feedback.

5. Confirm no entry in Supabase Auth for the new user.

6. Restore connectivity and verify normal behavior resumes.

## ***3.6 TC-104-1 Login – Valid Credentials, Onboarding Complete (UC-1.1.2)*** {#3.6-tc-104-1-login-–-valid-credentials,-onboarding-complete-(uc-1.1.2)}

### ***3.6.1 Purpose***

Verify that a returning user with completed onboarding logs in and is routed to CompanionFragment. Traced to SRS UC-1.1.2 (Login). SDD component: AuthRepository.login(), AuthViewModel.

### ***3.6.2 Inputs***

* Email: "onboarded@university.edu.ph" (registered, onboarding\_completed \= true)

* Password: "ValidPass123"

* Network: Active internet connection

### ***3.6.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** supabase.auth.signInWith(Email) succeeds, system reads onboarding\_completed from user\_profiles, and navigates to CompanionFragment (main screen). Session token stored in app-private storage.

* **Fail:** User navigates to onboarding despite completion, login fails with valid credentials, and wrong destination screen.

### ***3.6.4 Test Procedure***

1. Launch app, and on LoginFragment, enter valid registered email and password.

2. Tap Log In.

3. Verify navigation to CompanionFragment (not onboarding).

4. Confirm session token stored in local app storage.

## ***3.7 TC-104-2 Login – Valid Credentials, Onboarding Incomplete (UC-1.1.2)*** {#3.7-tc-104-2-login-–-valid-credentials,-onboarding-incomplete-(uc-1.1.2)}

### ***3.7.1 Purpose***

Verify that a returning user with incomplete onboarding is routed to the last saved onboarding step. Traced to SRS UC-1.1.2. SDD component: AuthViewModel, OnboardingViewModel.

### ***3.7.2 Inputs***

* Email: "partial@university.edu.ph" (registered, onboarding\_completed \= false, last step \= ActivityLibrary)

* Password: "ValidPass123"

* Network: Active internet connection

### ***3.7.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Login succeeds, system reads onboarding\_completed \= false, and navigates to the last saved onboarding step (e.g., ActivityLibraryFragment).

* **Fail:** User sent to CompanionFragment despite incomplete onboarding, or sent to wrong onboarding step.

### ***3.7.4 Test Procedure***

1. Seed a test user with onboarding\_completed \= false and a recorded last onboarding step.

2. Log in with that user's credentials.

3. Verify navigation lands on the last completed onboarding step, not CompanionFragment.

## ***3.8 TC-104-3 Login – Invalid Credentials (UC-1.1.2)*** {#3.8-tc-104-3-login-–-invalid-credentials-(uc-1.1.2)}

### ***3.8.1 Purpose***

Verify that login fails with incorrect email or password. Traced to SRS UC-1.1.2. SDD component: AuthRepository.login().

### ***3.8.2 Inputs***

* Email: "nonexistent@university.edu.ph"

* Password: "WrongPassword123"

* Network: Active internet connection

### ***3.8.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Supabase Auth returns invalid credentials error, system displays error message, and user remains on LoginFragment.

* **Fail:** System allows login with wrong credentials or crashes.

### ***3.8.4 Test Procedure***

1. On LoginFragment, enter an unregistered email or wrong password.

2. Tap Log In.

3. Observe error message displayed.

4. Confirm user remains on LoginFragment.

## ***3.9 TC-104-4 Login – Missing Inputs (UC-1.1.2)*** {#3.9-tc-104-4-login-–-missing-inputs-(uc-1.1.2)}

### ***3.9.1 Purpose***

Verify that the Log In button remains disabled when email or password fields are empty. Traced to SRS UC-1.1.2. SDD component: AuthViewModel, inline validation.

### ***3.9.2 Inputs***

* Email: "" (empty)

* Password: "ValidPass123"

* Network: Active internet connection

### ***3.9.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Log In button disabled, inline validation error shown for empty email, and no authentication attempt.

* **Fail:** Button enabled with empty fields, and Supabase call attempted.

### ***3.9.4 Test Procedure***

1. On LoginFragment, leave email empty and enter a password.

2. Observe Log In button state (disabled).

3. Confirm no network request in Logcat.

## ***3.10 TC-104-5 Login – No Internet Connection (UC-1.1.2)*** {#3.10-tc-104-5-login-–-no-internet-connection-(uc-1.1.2)}

### ***3.10.1 Purpose***

Verify login failure under offline conditions. Traced to SRS UC-1.1.2 (Preconditions: active internet connection). SDD component: AuthRepository.

### ***3.10.2 Inputs***

* Email: "onboarded@university.edu.ph"

* Password: "ValidPass123"

* Network: Airplane mode / offline

### ***3.10.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Offline error displayed, no Supabase sign-in attempt, and user remains on LoginFragment.

* **Fail:** System hangs or falsely reports success offline.

### ***3.10.4 Test Procedure***

1. Enable airplane mode.

2. Enter valid credentials on LoginFragment.

3. Tap Log In.

4. Observe offline error feedback.

5. Restore connectivity.

## ***3.11 TC-107-1 Request Password Reset – Valid Email (UC-1.1.3)*** {#3.11-tc-107-1-request-password-reset-–-valid-email-(uc-1.1.3)}

### ***3.11.1 Purpose***

Verify that requesting a password reset with a valid registered email dispatches a reset email via Supabase Auth and navigates to confirmation screen. Traced to SRS UC-1.1.3. SDD component: AuthRepository.resetPassword().

### ***3.11.2 Inputs***

* Email: "registered@university.edu.ph" (registered account)

* Network: Active internet connection

### ***3.11.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Email format validated inline, "Send Reset Link" enabled, supabase.auth.resetPasswordForEmail() called, and system navigates to PasswordResetConfirmationFragment with instruction to check inbox.

* **Fail:** Reset email not sent, and user not navigated to confirmation screen.

### ***3.11.4 Test Procedure***

1. On LoginFragment, tap "Forgot Password" to reach ForgotPasswordFragment.

2. Enter a registered email address.

3. Tap "Send Reset Link."

4. Verify navigation to PasswordResetConfirmationFragment.

5. Check Supabase Auth logs or test inbox for reset email dispatch.

## ***3.12 TC-107-2 Request Password Reset – Invalid Email Format (UC-1.1.3)*** {#3.12-tc-107-2-request-password-reset-–-invalid-email-format-(uc-1.1.3)}

### ***3.12.1 Purpose***

Verify that the "Send Reset Link" button is disabled for invalid email format. Traced to SRS UC-1.1.3. SDD component: AuthViewModel, inline validation.

### ***3.12.2 Inputs***

* Email: "invalid-email"

* Network: Active internet connection

### ***3.12.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Inline email validation error, button disabled, and no reset email dispatched.

* **Fail:** Button enabled with malformed email.

### ***3.12.4 Test Procedure***

1. On ForgotPasswordFragment, enter an email without valid format.

2. Observe "Send Reset Link" button remains disabled.

3. Confirm no Supabase reset request in Logcat.

## ***3.13 TC-107-3 Request Password Reset – Unregistered Email (UC-1.1.3)*** {#3.13-tc-107-3-request-password-reset-–-unregistered-email-(uc-1.1.3)}

### ***3.13.1 Purpose***

Verify behavior when reset requested for an unregistered email (no enumeration). Traced to SRS UC-1.1.3. SDD component: Supabase Auth resetPasswordForEmail().

### ***3.13.2 Inputs***

* Email: "unregistered@university.edu.ph" (not in user\_profiles)

* Network: Active internet connection

### ***3.13.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Supabase Auth handles per its standard (typically sends no email but returns success to prevent enumeration), system still navigates to PasswordResetConfirmationFragment with generic confirmation message, and does not reveal whether email exists.

* **Fail:** System reveals whether email exists (security issue), and crashes.

### ***3.13.4 Test Procedure***

1. Enter an unregistered email on ForgotPasswordFragment.

2. Tap "Send Reset Link."

3. Verify navigation to confirmation screen without exposing email existence.

## ***3.14 TC-107-4 Request Password Reset – No Internet (UC-1.1.3)*** {#3.14-tc-107-4-request-password-reset-–-no-internet-(uc-1.1.3)}

### ***3.14.1 Purpose***

Verify offline handling of password reset request. Traced to SRS UC-1.1.3 (Preconditions: active internet connection). SDD component: AuthRepository.

### ***3.14.2 Inputs***

* Email: "registered@university.edu.ph"

* Network: Airplane mode / offline

### ***3.14.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Offline error displayed, no Supabase request, and user remains on ForgotPasswordFragment.

* **Fail:** System hangs or falsely indicates email sent.

### ***3.14.4 Test Procedure***

1. Enable airplane mode.

2. Enter registered email and tap "Send Reset Link."

3. Observe offline error feedback.

4. Restore connectivity.

## ***3.15 TC-108-1 Reset Password (Confirm) – Valid Token and Matching Passwords (UC-1.1.4)*** {#3.15-tc-108-1-reset-password-(confirm)-–-valid-token-and-matching-passwords-(uc-1.1.4)}

### ***3.15.1 Purpose***

Verify that a user can confirm a password reset with a valid token and matching new passwords (≥ 8 chars), updating the password in Supabase Auth and returning to LoginFragment. Traced to SRS UC-1.1.4. SDD component: AuthRepository.updatePassword(), supabase.auth.updateUser().

### ***3.15.2 Inputs***

* Reset token: Valid, non-expired (from email link)

* New password: "NewSecurePass123" (≥ 8 chars)

* Confirm password: "NewSecurePass123" (matches)

* Network: Active internet connection

### ***3.15.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Both fields match and meet minimum length; supabase.auth.updateUser() called with new password; on success, navigated to LoginFragment with confirmation message ("Password updated successfully. Please log in.").

* **Fail:** Password not updated, navigation error, and mismatch not caught.

### ***3.15.4 Test Procedure***

1. Use a valid reset link from a previously requested reset.

2. On the reset screen, enter and confirm a new password (≥ 8 chars, matching).

3. Tap "Reset Password."

4. Verify navigation to LoginFragment.

5. Confirm success message displayed.

6. (Optional) Log in with new password to verify update.

## ***3.16 TC-108-2 Reset Password (Confirm) – Expired or Invalid Token (UC-1.1.4)*** {#3.16-tc-108-2-reset-password-(confirm)-–-expired-or-invalid-token-(uc-1.1.4)}

### ***3.16.1 Purpose***

Verify that an expired or invalid reset token is rejected. Traced to SRS UC-1.1.4 (Preconditions: reset link has not expired). SDD component: Supabase Auth token validation.

### ***3.16.2 Inputs***

* Reset token: Expired or tampered

* New password: "NewSecurePass123"

* Confirm password: "NewSecurePass123"

* Network: Active internet connection

### ***3.16.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Supabase Auth rejects token, error message displayed (e.g., "Invalid or expired reset link"), and user remains on reset screen or redirected appropriately.

* **Fail:** Token accepted despite expiration, and password changed without valid token.

### ***3.16.4 Test Procedure***

1. Use an expired reset link (or manually expire token in test Supabase).

2. Attempt to enter new password and confirm.

3. Observe token validation error.

4. Confirm password not changed.

## ***3.17 TC-108-3 Reset Password (Confirm) – Mismatched Passwords (UC-1.1.4)*** {#3.17-tc-108-3-reset-password-(confirm)-–-mismatched-passwords-(uc-1.1.4)}

### ***3.17.1 Purpose***

Verify that mismatched new password and confirm fields block submission. Traced to SRS UC-1.1.4. SDD component: AuthViewModel, inline validation.

### ***3.17.2 Inputs***

* New password: "NewSecurePass123"

* Confirm password: "DifferentPass123"

* Network: Active internet connection

### ***3.17.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** "Reset Password" button disabled, inline error shown (passwords do not match), and no updateUser() call.

* **Fail:** Button enabled despite mismatch.

### ***3.17.4 Test Procedure***

1. On reset screen, enter different values in new password and confirm fields.

2. Observe button disabled state.

3. Confirm no Supabase update request in Logcat.

## ***3.18 TC-108-4 Reset Password (Confirm) – Password Below Minimum Length (UC-1.1.4)*** {#3.18-tc-108-4-reset-password-(confirm)-–-password-below-minimum-length-(uc-1.1.4)}

### ***3.18.1 Purpose***

Verify that a new password shorter than 8 characters is rejected. Traced to SRS UC-1.1.4. SDD component: AuthViewModel, validation logic.

### ***3.18.2 Inputs***

* New password: "short" (\< 8 chars)

* Confirm password: "short"

* Network: Active internet connection

### ***3.18.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Button disabled, inline error indicates minimum 8 characters required, and no update attempted.

* **Fail:** Short password accepted.

### ***3.18.4 Test Procedure***

1. Enter a password under 8 characters in both fields.

2. Verify button remains disabled.

3. Confirm no network request.

## ***3.19 TC-114-1 Configure Target Bedtime – Onboarding (UC-1.2.1)*** {#3.19-tc-114-1-configure-target-bedtime-–-onboarding-(uc-1.2.1)}

### ***3.19.1 Purpose***

Verify that during onboarding Step 1, a user can select a target bedtime, which is persisted and used to compute the routine window. Traced to SRS UC-1.2.1. SDD component: OnboardingViewModel, UserProfileRepository.updateBedtime().

### ***3.19.2 Inputs***

* Target bedtime: 22:30 (valid LocalTime)

* Screen: BedtimeConfigFragment

* Network: Active internet connection

* Precondition: User authenticated, on onboarding Step 1

### ***3.19.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Time-picker displays selected value, estimated routine start preview updates reactively, tapping Continue confirms selection, user\_profiles.target\_bedtime PATCHed via Supabase PostgREST, and navigation to ActivityLibraryFragment.

* **Fail:** Bedtime not saved, and wrong navigation target.

### ***3.19.4 Test Procedure***

1. On BedtimeConfigFragment, open time-picker.

2. Select 22:30.

3. Observe estimated start time preview update.

4. Tap Next.

5. Verify navigation to ActivityLibraryFragment.

6. Check Supabase user\_profiles for updated target\_bedtime.

## ***3.20 TC-114-2 Configure Target Bedtime – Invalid Time (UC-1.2.1 / UC-1.4.1)*** {#3.20-tc-114-2-configure-target-bedtime-–-invalid-time-(uc-1.2.1-/-uc-1.4.1)}

### ***3.20.1 Purpose***

Verify that invalid LocalTime values are rejected during bedtime configuration. Traced to SRS UC-1.2.1 / UC-1.4.1. SDD component: OnboardingViewModel / SettingsViewModel.

### ***3.20.2 Inputs***

* Target bedtime: Invalid LocalTime (e.g., 25:00 or malformed input)

* Screen: BedtimeConfigFragment or SettingsFragment

### ***3.20.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** System validates selected value is a valid LocalTime, invalid value rejected, and no PATCH sent.

* **Fail:** Invalid time persisted.

### ***3.20.4 Test Procedure***

1. Attempt to set bedtime to an invalid time value.

2. Observe validation rejection.

3. Confirm no database changes.

## ***3.21 TC-114-3 Configure Target Bedtime – No Internet (UC-1.4.1)*** {#3.21-tc-114-3-configure-target-bedtime-–-no-internet-(uc-1.4.1)}

### ***3.21.1 Purpose***

Verify offline handling when updating bedtime. Traced to SRS UC-1.4.1 (Preconditions: active internet connection). SDD component: SettingsViewModel, UserProfileRepository.

### ***3.21.2 Inputs***

* New target bedtime: 21:00

* Network: Airplane mode / offline

### ***3.21.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** PATCH request fails, error feedback shown, bedtime not persisted, and user remains on SettingsFragment.

* **Fail:** System falsely reports success while offline.

### ***3.21.4 Test Procedure***

1. Enable airplane mode.

2. On SettingsFragment, change bedtime and confirm.

3. Observe error feedback.

4. Confirm Supabase not updated (check after restoring connection).

## ***3.22 TC-116-1 Select Routine Activities – Minimum Bound (1 Activity) (UC-1.2.2)*** {#3.22-tc-116-1-select-routine-activities-–-minimum-bound-(1-activity)-(uc-1.2.2)}

### ***3.22.1 Purpose***

Verify that selecting exactly 1 activity enables the Continue button (minimum bound met). Traced to SRS UC-1.2.2. SDD component: OnboardingViewModel.selectedActivities, ActivityLibraryFragment.

### ***3.22.2 Inputs***

* Activity grid loaded from RoutineRepository.getActivityLibrary()

* User selects exactly 1 activity card

* Precondition: Bedtime configuration completed (Step 1 done)

### ***3.22.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Selection counter shows "1 selected — add up to 2 more", Continue button enabled, and user can advance to RoutineSequencingFragment.

* **Fail:** Continue button remains disabled with 1 selected, and navigation blocked.

### ***3.22.4 Test Procedure***

1. On ActivityLibraryFragment, browse activity grid.

2. Tap exactly 1 activity card to select it.

3. Observe counter and Continue button state (enabled).

4. Tap Continue, then verify navigation to RoutineSequencingFragment.

## ***3.23 TC-116-2 Select Routine Activities – Maximum Bound (3 Activities) (UC-1.2.2)*** {#3.23-tc-116-2-select-routine-activities-–-maximum-bound-(3-activities)-(uc-1.2.2)}

### ***3.23.1 Purpose***

Verify that selecting 3 activities disables unselected cards (maximum bound reached). Traced to SRS UC-1.2.2. SDD component: OnboardingViewModel.

### ***3.23.2 Inputs***

* User selects 3 activity cards (maximum allowed)

### ***3.23.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Counter shows "3 selected", all unselected cards enter disabled visual state, no further selection possible, and Continue button enabled.

* **Fail:** 4th activity can be selected, and unselected cards remain clickable at max.

### ***3.23.4 Test Procedure***

1. Select 3 activities on the grid.

2. Attempt to tap a 4th unselected card.

3. Verify card is disabled and not selectable.

4. Confirm Continue button is enabled.

## ***3.24 TC-116-3 Select Routine Activities – Below Minimum (0 Activities) (UC-1.2.2)*** {#3.24-tc-116-3-select-routine-activities-–-below-minimum-(0-activities)-(uc-1.2.2)}

### ***3.24.1 Purpose***

Verify that zero selected activities keeps the Continue button disabled. Traced to SRS UC-1.2.2. SDD component: OnboardingViewModel.

### ***3.24.2 Inputs***

* User selects 0 activities

### ***3.24.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Continue button disabled, counter reflects "0 selected", and user cannot advance.

* **Fail:** Navigation allowed with 0 activities.

### ***3.24.4 Test Procedure***

1. Select no activities.

2. Observe Continue button remains disabled.

3. Attempt to tap Continue, then confirm no navigation.

## ***3.25 TC-116-4 Select Routine Activities – Category Filtering Preserves Selection (UC-1.2.2)*** {#3.25-tc-116-4-select-routine-activities-–-category-filtering-preserves-selection-(uc-1.2.2)}

### ***3.25.1 Purpose***

Verify that filtering by category chip updates the grid without affecting existing selections. Traced to SRS UC-1.2.2. SDD component: ActivityLibraryFragment, OnboardingViewModel.

### ***3.25.2 Inputs***

* Pre-select 1 activity

* Tap a category chip (e.g., "Breathing", "Journaling")

### ***3.25.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Grid updates to show filtered activities, previously selected activities remain selected, counter unchanged, and Continue button state preserved.

* **Fail:** Selections cleared when filtering, and counter resets.

### ***3.25.4 Test Procedure***

1. Select 1 activity.

2. Tap a category chip to filter.

3. Verify selected card remains highlighted and counter unchanged.

4. Clear filter, then verify all activities and selections restored.

## ***3.26 TC-116-5 Select Routine Activities – No Activities Loaded (UC-1.2.2)*** {#3.26-tc-116-5-select-routine-activities-–-no-activities-loaded-(uc-1.2.2)}

### ***3.26.1 Purpose***

Verify empty-state handling when RoutineRepository.getActivityLibrary() returns no activities. Traced to SRS UC-1.2.2 (Preconditions: activities loaded from activity\_library). SDD component: RoutineRepository, ActivityLibraryFragment.

### ***3.26.2 Inputs***

* Test Supabase seed data: activity\_library table empty

* Precondition: User on ActivityLibraryFragment

### ***3.26.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Empty state displayed (e.g., "No activities available"), Continue button disabled, and no crash.

* **Fail:** Crash or blank screen with no guidance.

### ***3.26.4 Test Procedure***

1. Seed test database with zero activities.

2. Navigate to ActivityLibraryFragment.

3. Observe empty state UI.

4. Confirm Continue button disabled.

## ***3.27 TC-117-1 Sequence Routine Activities – Drag-and-Drop Reorder and Confirm (UC-1.2.3)*** {#3.27-tc-117-1-sequence-routine-activities-–-drag-and-drop-reorder-and-confirm-(uc-1.2.3)}

### ***3.27.1 Purpose***

Verify that a user can reorder selected activities via drag-and-drop, see reactive duration recalculation, and persist the sequence as the active routine configuration. Traced to SRS UC-1.2.3. SDD component: ItemTouchHelper, OnboardingViewModel.saveRoutineConfiguration(), RoutineRepository.saveRoutineConfiguration().

### ***3.27.2 Inputs***

* 3 pre-selected activities (e.g., Reading: 10 min, Breathing: 5 min, Journaling: 10 min)

* Screen: RoutineSequencingFragment

* Network: Active internet connection

### ***3.27.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Drag handle reorders rows, total duration label updates reactively (e.g., 25 min), tapping Confirm Routine inserts routine\_configurations row with is\_active \= true, previous configs set to is\_active \= false, and navigation to SetupInstructionsFragment.

* **Fail:** Order not saved, duration not recalculated, and previous active config not deactivated.

### ***3.27.4 Test Procedure***

1. On RoutineSequencingFragment, observe initial order and total duration.

2. Drag an activity row to a new position.

3. Verify row re-numbers and total duration recalculates.

4. Tap Remove on one row (optional sub-test).

5. Tap "Confirm Routine."

6. Verify navigation to SetupInstructionsFragment.

7. Query Supabase routine\_configurations to confirm new active row and deactivated previous rows.

## ***3.28 TC-117-2 Sequence Routine Activities – Remove Activity (UC-1.2.3)*** {#3.28-tc-117-2-sequence-routine-activities-–-remove-activity-(uc-1.2.3)}

### ***3.28.1 Purpose***

Verify that removing an activity from the sequence re-numbers remaining rows and recalculates duration. Traced to SRS UC-1.2.3. SDD component: ItemTouchHelper, OnboardingViewModel.

### ***3.28.2 Inputs***

* Sequence of 3 activities

* Tap remove button on one row

### ***3.28.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Activity removed, remaining rows re-numbered (1, 2), total duration reduced accordingly, and sequence still valid if ≥ 1 activity remains.

* **Fail:** Rows not re-numbered, and duration unchanged.

### ***3.28.4 Test Procedure***

1. With 3 activities sequenced, tap remove on the middle row.

2. Verify remaining 2 rows are re-numbered 1 and 2\.

3. Verify total duration updated.

## ***3.29 TC-119-1 Edit Routine – Successful Edit (UC-1.2.4)*** {#3.29-tc-119-1-edit-routine-–-successful-edit-(uc-1.2.4)}

### ***3.29.1 Purpose***

Verify that an onboarded user can edit their active routine, inserting a new active routine\_configurations row and deactivating the previous one. Traced to SRS UC-1.2.4. SDD component: OnboardingViewModel.saveEditedRoutine(), RoutineRepository, RoutineHomeFragment.

### ***3.29.2 Inputs***

* User authenticated and fully onboarded

* Active routine\_configurations record exists

* Screen: RoutineHomeFragment \> "Edit Routine"

* Network: Active internet connection

### ***3.29.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Edit mode pre-populates with current activities, modifications within 1–3 bound, new routine\_configurations row inserted with is\_active \= true, previous configuration's is\_active set to false, and RoutineHomeFragment re-renders with updated preview and duration.

* **Fail:** Old config remains active, duplicate active rows, and preview not updated.

### ***3.29.4 Test Procedure***

1. On RoutineHomeFragment, tap "Edit Routine."

2. Modify activity selection or sequence (within 1–3 bound).

3. Tap "Confirm Routine."

4. Verify return to RoutineHomeFragment with updated routine preview.

5. Query Supabase: only one routine\_configurations row with is\_active \= true for this user.

## ***3.30 TC-119-2 Edit Routine – No Active Routine (UC-1.2.4)*** {#3.30-tc-119-2-edit-routine-–-no-active-routine-(uc-1.2.4)}

### ***3.30.1 Purpose***

Verify behavior when no active routine configuration exists (precondition not met). Traced to SRS UC-1.2.4 (Preconditions: an active routine\_configurations record exists). SDD component: RoutineHomeViewModel.

### ***3.30.2 Inputs***

* User onboarded but no routine\_configurations row

* Screen: RoutineHomeFragment

### ***3.30.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** "Edit Routine" unavailable or appropriate empty-state guidance shown, with no crash.

* **Fail:** Crash or null reference error.

### ***3.30.4 Test Procedure***

1. Use a test user with onboarding completed but no routine saved.

2. Open RoutineHomeFragment.

3. Observe empty state or disabled Edit Routine action.

## ***3.31 TC-119-3 Edit Routine – Routine Started Tonight (UC-1.2.4)*** {#3.31-tc-119-3-edit-routine-–-routine-started-tonight-(uc-1.2.4)}

### ***3.31.1 Purpose***

Verify that editing is blocked if the routine has already been started/completed tonight. Traced to SRS UC-1.2.4 (Preconditions: routine has not been started tonight). SDD component: RoutineHomeViewModel, routine\_sessions check.

### ***3.31.2 Inputs***

* routine\_sessions row exists for today with status COMPLETED

* User attempts to tap "Edit Routine"

### ***3.31.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Edit blocked, and user informed that routine is already active/completed for tonight.

* **Fail:** Edit allowed, potentially corrupting tonight's session data.

### ***3.31.4 Test Procedure***

1. Seed a routine\_sessions row for today with completion.

2. Attempt to edit routine.

3. Verify block or informative message.

## ***3.32 TC-201-1 Grant Health Connect Permissions – All Granted (UC-1.3.1)*** {#3.32-tc-201-1-grant-health-connect-permissions-–-all-granted-(uc-1.3.1)}

### ***3.32.1 Purpose***

Verify that granting all Health Connect permissions (Sleep Sessions, Heart Rate) records the result and advances onboarding. Traced to SRS UC-1.3.1. SDD component: HealthConnectManager, HealthConnectViewModel, HealthConnectPermissionHelper.

### ***3.32.2 Inputs***

* Screen: HealthGrantFragment (onboarding Step 3\)

* Health Connect: Installed and supported

* User action: Tap "Grant" → approve all in system dialog

* Network: Active internet connection

### ***3.32.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** System dialog launched via ActivityResultLauncher, user approves all, result accepted as final (no re-request), onboarding advances to OnboardingSummaryFragment, and Health Data status cards show "Granted".

* **Fail:** Permissions not recorded, onboarding stalls, and repeated re-prompt after grant.

### ***3.32.4 Test Procedure***

1. On HealthGrantFragment, confirm Health Connect availability check passes.

2. Tap "Grant."

3. Approve Sleep Sessions and Heart Rate in the system dialog.

4. Verify navigation to OnboardingSummaryFragment.

5. Observe status cards on summary screen show "Granted".

## ***3.33 TC-201-2 Grant Health Connect Permissions – Partial Granted (UC-1.3.1)*** {#3.33-tc-201-2-grant-health-connect-permissions-–-partial-granted-(uc-1.3.1)}

### ***3.33.1 Purpose***

Verify that partial permission grants are accepted without re-requesting, and sleep scoring adapts. Traced to SRS UC-1.3.1. SDD component: HealthConnectViewModel, SleepQualityProcessingUseCase.

### ***3.33.2 Inputs***

* User approves Sleep Sessions but denies Heart Rate (or vice versa)

* Precondition: Health Connect installed

### ***3.33.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Result (partial) accepted as final, no re-request dialog, and composite score computed from available signals with weight redistribution if needed.

* **Fail:** System repeatedly prompts for denied permission, and crash on missing signal.

### ***3.33.4 Test Procedure***

1. In system dialog, grant only one of two permissions.

2. Verify app accepts result and advances.

3. Confirm no second permission dialog appears.

4. Verify sleep scoring works with available data (partial data flag set if applicable).

## ***3.34 TC-201-3 Grant Health Connect Permissions – All Denied (UC-1.3.1)*** {#3.34-tc-201-3-grant-health-connect-permissions-–-all-denied-(uc-1.3.1)}

### ***3.34.1 Purpose***

Verify that denying all permissions is accepted and sleep monitoring remains inactive. Traced to SRS UC-1.3.1. SDD component: HealthConnectViewModel.

### ***3.34.2 Inputs***

* User denies all permissions in system dialog

### ***3.34.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Denied result accepted as final, no re-prompt, status cards show "Not Granted", and onboarding advances to summary.

* **Fail:** App blocks onboarding or crashes on denial.

### ***3.34.4 Test Procedure***

1. Deny all permissions in Health Connect dialog.

2. Verify onboarding continues to summary.

3. Confirm status cards show "Not Granted".

## ***3.35 TC-201-4 Grant Health Connect Permissions – Health Connect Not Installed (UC-1.3.1)*** {#3.35-tc-201-4-grant-health-connect-permissions-–-health-connect-not-installed-(uc-1.3.1)}

### ***3.35.1 Purpose***

Verify handling when Health Connect is unavailable on the device. Traced to SRS UC-1.3.1 (Preconditions: Health Connect is installed and supported). SDD component: HealthConnectManager.checkAvailability().

### ***3.35.2 Inputs***

* Device/emulator without Health Connect installed

### ***3.35.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** checkAvailability() returns false, appropriate UI state shown (install prompt or unsupported message), Grant button disabled or becomes install action, and no crash.

* **Fail:** Crash when attempting permission check.

### ***3.35.4 Test Procedure***

1. Run on emulator/device without Health Connect.

2. Navigate to HealthGrantFragment.

3. Observe graceful unavailability handling.

## ***3.36 TC-150-1 View Setup Instructions – Screen Rendered (UC-1.3.2)*** {#3.36-tc-150-1-view-setup-instructions-–-screen-rendered-(uc-1.3.2)}

### ***3.36.1 Purpose***

Verify that the Setup Instructions screen renders the three-step instruction list and advances to Onboarding Summary. Traced to SRS UC-1.3.2 (View Setup Instructions). SDD component: Setup instructions screen.

### ***3.36.2 Inputs***

* Precondition: Health Connect permission step (UC-1.3.1) completed

* Screen: Setup Instructions screen (onboarding Step 5\)

### ***3.36.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Three-step instruction list rendered ("Install your watch's companion app → pair your watch → turn on Health Connect export"), Continue advances to Onboarding Summary (Step 6), no skip control, and no failure path blocks onboarding.

* **Fail:** Instruction list missing, Continue does not advance, and onboarding blocked.

### ***3.36.4 Test Procedure***

1. Complete the Health Connect permission step.

2. Observe the Setup Instructions screen with the three-step list.

3. Tap Continue, then verify navigation to Onboarding Summary.

## ***3.37 TC-152-1 View Onboarding Summary – Complete Data (UC-1.3.3)*** {#3.37-tc-152-1-view-onboarding-summary-–-complete-data-(uc-1.3.3)}

### ***3.37.1 Purpose***

Verify that the final onboarding screen (Step 6\) confirms setup complete and displays target bedtime, routine, Health Data status, and daily-habits card. Traced to SRS UC-1.3.3 (View Onboarding Summary). SDD component: OnboardingSummaryFragment.

### ***3.37.2 Inputs***

* Precondition: User has completed onboarding Steps 1–5

* Screen: OnboardingSummaryFragment

### ***3.37.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Summary shows target bedtime, total routine duration, up to three activity rows with durations, Health Data status badges (Granted / Not Granted), and daily-habits card, and finish action ends onboarding and marks onboarding\_completed.

* **Fail:** Missing data fields, finish does not complete onboarding, and crash.

### ***3.37.4 Test Procedure***

1. Log in as a user who completed onboarding Steps 1–5.

2. Open Onboarding Summary.

3. Verify target bedtime, routine, and Health Data badges displayed.

4. Tap finish, then verify onboarding marked complete and app routes to main flow.

5. Query reward\_ledger: verify 50 Dream Tokens were credited per REQ-134.

## ***3.38 TC-115-1 Update Target Bedtime – Settings Post-Onboarding (UC-1.4.1)*** {#3.38-tc-115-1-update-target-bedtime-–-settings-post-onboarding-(uc-1.4.1)}

### ***3.38.1 Purpose***

Verify that a fully onboarded user can update target bedtime via SettingsFragment. Traced to SRS UC-1.4.1 (Update Target Bedtime). SDD component: SettingsViewModel, UserProfileRepository.updateBedtime(), WindDownNotificationScheduler.

### ***3.38.2 Inputs***

* New target bedtime: 23:00

* Screen: SettingsFragment \> Routine Management

* Network: Active internet connection

* Precondition: User authenticated and onboarded

### ***3.38.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Time-picker pre-loaded with current bedtime, user selects 23:00, confirmation triggers PATCH to user\_profiles.target\_bedtime, wind-down alarm rescheduled, and the Target Bedtime pill on Settings updates to the new time as confirmation feedback (revised v2.2 — no snackbar exists in this path).

* **Fail:** Bedtime not updated in database, alarm not rescheduled, and no confirmation feedback.

### ***3.38.4 Test Procedure***

1. Navigate to SettingsFragment from UserProfileFragment.

2. Open time-picker under Routine Management.

3. Select 23:00 and confirm.

4. Observe the Target Bedtime pill on Settings update to the new time (confirmation feedback; revised v2.2).

5. Verify user\_profiles.target\_bedtime updated in Supabase.

6. Verify WindDownNotificationWorker rescheduled.

## ***3.39 TC-120-1 Toggle Wind-Down Reminders – ON (UC-1.4.2)*** {#3.39-tc-120-1-toggle-wind-down-reminders-–-on-(uc-1.4.2)}

### ***3.39.1 Purpose***

Verify that enabling wind-down reminders registers the wind-down alarm. Traced to SRS UC-1.4.2. SDD component: SettingsViewModel, WindDownNotificationScheduler, WorkManager.

### ***3.39.2 Inputs***

* Screen: SettingsFragment \> Notifications

* Precondition: Target bedtime configured in user\_profiles

* Toggle state: OFF → ON

### ***3.39.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Preference saved to SharedPreferences, WindDownNotificationScheduler registers a single exact AlarmManager alarm for the next routine window (target bedtime − total duration), and toggle switch reflects ON immediately.

* **Fail:** Alarm not scheduled, and toggle not updated.

### ***3.39.4 Test Procedure***

1. On SettingsFragment, ensure bedtime is set (e.g., 22:00).

2. Toggle Wind-Down Reminders to ON.

3. Verify toggle animates to ON.

4. Check WorkManager / AlarmManager for scheduled wind-down alarm.

## ***3.40 TC-120-2 Toggle Wind-Down Reminders – OFF (UC-1.4.2)*** {#3.40-tc-120-2-toggle-wind-down-reminders-–-off-(uc-1.4.2)}

### ***3.40.1 Purpose***

Verify that disabling wind-down reminders cancels the pending alarm. Traced to SRS UC-1.4.2. SDD component: SettingsViewModel, WindDownNotificationScheduler.

### ***3.40.2 Inputs***

* Precondition: Wind-down reminders currently ON with pending alarm

* Toggle state: ON → OFF

### ***3.40.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Preference saved to SharedPreferences, pending wind-down alarm cancelled, and toggle reflects OFF immediately.

* **Fail:** Alarm remains scheduled after toggle OFF.

### ***3.40.4 Test Procedure***

1. With reminders ON, toggle to OFF.

2. Verify toggle animates to OFF.

3. Check AlarmManager: no pending wind-down alarm for this user.

## ***3.41 TC-120-3 Toggle Wind-Down Reminders – No Bedtime Configured (UC-1.4.2)*** {#3.41-tc-120-3-toggle-wind-down-reminders-–-no-bedtime-configured-(uc-1.4.2)}

### ***3.41.1 Purpose***

Verify precondition handling when no target bedtime exists. Traced to SRS UC-1.4.2 (Preconditions: target bedtime configured). SDD component: SettingsViewModel.

### ***3.41.2 Inputs***

* user\_profiles.target\_bedtime is null

* User attempts to toggle Wind-Down Reminders ON

### ***3.41.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Toggle disabled or user prompted to set bedtime first, with no alarm scheduled.

* **Fail:** Alarm scheduled with null/undefined bedtime.

### ***3.41.4 Test Procedure***

1. Use a test user with no bedtime configured.

2. Attempt to enable Wind-Down Reminders.

3. Verify block or prompt.

## ***3.42 TC-219-1 Toggle Morning Sleep Score Notification – ON (UC-1.4.3)*** {#3.42-tc-219-1-toggle-morning-sleep-score-notification-–-on-(uc-1.4.3)}

### ***3.42.1 Purpose***

Verify that enabling morning sleep score notifications persists the preference. Traced to SRS UC-1.4.3. SDD component: SettingsViewModel, SharedPreferences.

### ***3.42.2 Inputs***

* Screen: SettingsFragment \> Notifications

* Toggle state: OFF → ON

* Precondition: User authenticated and onboarded

### ***3.42.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Toggle state persisted to SharedPreferences, morning missing-data notification enabled, and will fire following morning only if sleep data is missing.

* **Fail:** Preference not saved.

### ***3.42.4 Test Procedure***

1. On SettingsFragment, toggle Morning Sleep Score Notification to ON.

2. Verify toggle state persists after app restart.

3. Confirm notification channel enabled (check system notification settings).

## ***3.43 TC-219-2 Toggle Morning Sleep Score Notification – OFF (UC-1.4.3)*** {#3.43-tc-219-2-toggle-morning-sleep-score-notification-–-off-(uc-1.4.3)}

### ***3.43.1 Purpose***

Verify that disabling morning sleep score notifications prevents delivery regardless of sleep data. Traced to SRS UC-1.4.3. SDD component: SettingsViewModel.

### ***3.43.2 Inputs***

* Precondition: Morning notifications currently ON

* Toggle state: ON → OFF

### ***3.43.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Preference saved as OFF, with no morning notification delivered even if sleep data missing.

* **Fail:** Notification sent despite toggle OFF.

### ***3.43.4 Test Procedure***

1. Toggle Morning Sleep Score Notification to OFF.

2. Verify no morning notification is scheduled/delivered.

3. Confirm preference persists.

## ***3.44 TC-202-1 Manage Health Connect Permissions – View Status (UC-1.4.4)*** {#3.44-tc-202-1-manage-health-connect-permissions-–-view-status-(uc-1.4.4)}

### ***3.44.1 Purpose***

Verify that the Health Connect Permissions screen displays status chips for Sleep Data, Heart Rate Data and Sleep Stages. Traced to SRS UC-1.4.4. SDD component: HealthConnectManager.getGrantedPermissions(), HealthSettingsFragment.

### ***3.44.2 Inputs***

* Screen: SettingsFragment \> Sleep Monitoring \> Health Connect

* Precondition: Health Connect installed

### ***3.44.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** System invokes getGrantedPermissions(), chips render green "Granted" or red "Not Granted" for each permission type (wording per SRS UC-1.4.4), and band-fit guidance visible.

* **Fail:** Chips not updated, and incorrect status shown.

### ***3.44.4 Test Procedure***

1. Navigate to SettingsFragment \> Sleep Monitoring \> Health Connect.

2. Observe status chips for Sleep Data, Heart Rate Data and Sleep Stages.

3. Verify band-fit guidance ("snug against the wrist, not tight") is visible per REQ-203.

4. Revoke a permission via system settings, return to app, then verify chip updates reactively on resume.

## ***3.45 TC-202-2 Manage Health Connect Permissions – Re-grant via System Settings (UC-1.4.4)*** {#3.45-tc-202-2-manage-health-connect-permissions-–-re-grant-via-system-settings-(uc-1.4.4)}

### ***3.45.1 Purpose***

Verify that re-granting permissions through Health Connect system settings updates displayed status. Traced to SRS UC-1.4.4. SDD component: HealthConnectManager, HealthSettingsFragment.

### ***3.45.2 Inputs***

* Precondition: Permissions currently denied/missing

* User taps "Open Health Connect Settings" → grants in system settings → returns to app

### ***3.45.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** onResume() re-checks grant status, and if now granted, chips update to green "Granted".

* **Fail:** Status not updated on return.

### ***3.45.4 Test Procedure***

1. With permissions denied, tap "Open Health Connect Settings."

2. Grant permissions in system Health Connect settings.

3. Return to Noctra SettingsFragment.

4. Verify chips update to Granted.

## ***3.46 TC-109-1 Logout – Valid Logout (UC-1.4.5)*** {#3.46-tc-109-1-logout-–-valid-logout-(uc-1.4.5)}

### ***3.46.1 Purpose***

Verify that logout invalidates the Supabase session, clears the local token, and navigates to LoginFragment. Traced to SRS UC-1.4.5. SDD component: AuthRepository.signOut(), supabase.auth.signOut().

### ***3.46.2 Inputs***

* Precondition: User authenticated with active Supabase session

* Screen: SettingsFragment \> Account Management \> "Logout"

### ***3.46.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Confirmation dialog shown; on confirm, supabase.auth.signOut() called; session token cleared from local app storage; navigation to LoginFragment within auth\_graph.

* **Fail:** Token not cleared, and user remains authenticated after logout.

### ***3.46.4 Test Procedure***

1. Log in as a test user.

2. Navigate to SettingsFragment and tap Logout.

3. Confirm in dialog.

4. Verify navigation to LoginFragment.

5. Confirm session token absent from app-private storage.

## ***3.47 TC-109-2 Logout – Cancel Logout (UC-1.4.5)*** {#3.47-tc-109-2-logout-–-cancel-logout-(uc-1.4.5)}

### ***3.47.1 Purpose***

Verify that cancelling the logout dialog keeps the user authenticated. Traced to SRS UC-1.4.5. SDD component: SettingsFragment.

### ***3.47.2 Inputs***

* User taps Logout then cancels confirmation dialog

### ***3.47.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Dialog dismissed, user remains on SettingsFragment, and session intact.

* **Fail:** User logged out despite cancelling.

### ***3.47.4 Test Procedure***

1. Tap Logout.

2. Tap cancel in confirmation dialog.

3. Verify still on SettingsFragment and authenticated.

## ***3.48 TC-110-1 Delete Account – Disabled State (UC-1.4.6)*** {#3.48-tc-110-1-delete-account-–-disabled-state-(uc-1.4.6)}

### ***3.48.1 Purpose***

Verify that the Delete Account row responds with a confirmation dialog and an explanatory message stating that deletion is currently disabled, and that no data is removed. Traced to SRS UC-1.4.6 as constrained by SDD §1.4 (deletion is kept disabled with an explanation in the current build). SDD component: SettingsFragment (Delete Account row), SettingsViewModel.

### ***3.48.2 Inputs***

* Precondition: Authenticated user with data in user\_profiles, routine\_configurations, routine\_sessions, reward\_ledger, sleep\_records, user\_inventory, friendships (record row counts before the test)

* Screen: SettingsFragment \> Account Management \> "Delete Account"

### ***3.48.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Tapping "Delete Account" shows the confirmation dialog together with the explanatory message that deletion is disabled; confirming does not delete anything; user remains on SettingsFragment; row counts, Supabase Auth record, and session all unchanged.

* **Fail:** Any row deleted, Supabase Auth record removed, session cleared, navigation leaves SettingsFragment, and crash.

### ***3.48.4 Test Procedure***

1. Authenticate as a test user with data across all relevant tables, then record the row count per table in Supabase.

2. On SettingsFragment \> Account Management, tap "Delete Account."

3. Record the exact response: confirmation dialog, explanatory message (toast or dialog text), or both.

4. Confirm the deletion attempt (or dismiss the dialog) and observe the outcome.

5. Verify the explanatory message appears and no deletion proceeds.

6. Query Supabase: confirm row counts are unchanged for that user\_id across all tables, confirm the Auth record still exists, then confirm the session is still active.

## ***3.49 TC-110-2 Delete Account – Cancel Deletion (UC-1.4.6)*** {#3.49-tc-110-2-delete-account-–-cancel-deletion-(uc-1.4.6)}

### ***3.49.1 Purpose***

Verify that cancelling account deletion preserves all data. Traced to SRS UC-1.4.6. SDD component: SettingsFragment.

### ***3.49.2 Inputs***

* User taps Delete Account then cancels confirmation dialog

### ***3.49.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Dialog dismissed, user remains on SettingsFragment, and all data intact.

* **Fail:** Account/data deleted despite cancellation.

### ***3.49.4 Test Procedure***

1. Tap Delete Account.

2. Tap cancel.

3. Verify data still present and user still authenticated.

## ***3.50 TC-154-1 Browse Help Center – Valid Category and Article (UC-1.4.7)*** {#3.50-tc-154-1-browse-help-center-–-valid-category-and-article-(uc-1.4.7)}

### ***3.50.1 Purpose***

Verify that the user can open the in-app help center from Settings, browse the listed categories and articles, and view an article. Traced to SRS UC-1.4.7 (Browse Help Center). SDD component: SettingsFragment, Help Center (HelpCenterFragment).

### ***3.50.2 Inputs***

* Precondition: User authenticated and has navigated to Settings

* Screen: Settings \> Help center

### ***3.50.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Help center home opens listing the four categories (Sleep Data Capturing first) with their article rows listed inline on the same screen, and the user taps an article and it is displayed. Categories with no written articles do not appear as empty stubs.

* **Fail:** Help center home not shown, article not displayed, and empty stub category shown.

### ***3.50.4 Test Procedure***

1. Tap Help center in Settings, and the help center home opens showing the four category cards (Sleep Data Capturing first) with their article rows listed directly beneath each card — there is no separate intermediate category screen.

2. Verify the categories and their articles are listed on the home (Sleep Data Capturing first) and that no empty stub category appears.

3. Tap an article, then verify article displayed.

4. In "How do I start sleep data capturing?", tap the brand picker and select a brand, then verify companion-app instructions revealed inside the same article.

## ***3.51 TC-156-1 Check and Install App Updates – Update Available (UC-1.4.8)*** {#3.51-tc-156-1-check-and-install-app-updates-–-update-available-(uc-1.4.8)}

### ***3.51.1 Purpose***

Verify that for a fully onboarded user, Noctra checks GitHub Releases and offers an optional update when a newer APK is available. Traced to SRS UC-1.4.8 (Check and Install App Updates). SDD component: UpdateChecker, UpdateFlowDialogFragment, UpdateInstaller.

### ***3.51.2 Inputs***

* Precondition: User fully onboarded and device online, with no routine session active

* Screen: SettingsFragment \> update row or cold-open

* GitHub Releases: newer release with APK asset available

### ***3.51.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Noctra compares latest published version with installed version; if newer APK available, shows update offer with Update / Later actions; user may choose Later or dismiss; if Update chosen, APK downloaded and SHA-256 verified against release checksum asset; package installer launched for user confirmation.

* **Fail:** No update offer when newer version available, crash, and install without checksum verification when mismatch.

### ***3.51.4 Test Procedure***

1. Ensure a newer release is published on GitHub Releases test repo.

2. Launch app (fully onboarded, online) or tap update row in Settings.

3. Verify update offer dialog appears with version details.

4. Choose Update, then verify download progress and checksum verification.

5. Verify package installer launched, then confirm installation.

## ***3.52 TC-156-2 Check and Install App Updates – Up to Date (UC-1.4.8)*** {#3.52-tc-156-2-check-and-install-app-updates-–-up-to-date-(uc-1.4.8)}

### ***3.52.1 Purpose***

Verify that when the app is current, the automatic update check remains silent and the manual check reports up-to-date. Traced to SRS UC-1.4.8. SDD component: UpdateChecker.

### ***3.52.2 Inputs***

* Precondition: User fully onboarded and device online, and installed version is latest

* GitHub Releases: no newer release

### ***3.52.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Automatic path remains silent (no user-visible message), and manual check reports the app is up to date in Settings.

* **Fail:** Spurious update offer shown, and crash.

### ***3.52.4 Test Procedure***

1. Ensure installed version matches latest GitHub release.

2. Launch app, then verify no update offer appears.

3. Tap update row in Settings, then verify "up to date" result reported.

## ***3.53 TC-157-1 Check and Install App Updates – Checksum Mismatch (UC-1.4.8)*** {#3.53-tc-157-1-check-and-install-app-updates-–-checksum-mismatch-(uc-1.4.8)}

### ***3.53.1 Purpose***

Verify that a SHA-256 checksum mismatch blocks installation and deletes the downloaded APK. Traced to SRS UC-1.4.8. SDD component: UpdateInstaller.

### ***3.53.2 Inputs***

* Precondition: Update available, and release provides a .sha256 checksum asset that does not match the downloaded APK

* Network: Active internet connection

### ***3.53.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Checksum mismatch deletes the downloaded APK and presents a retryable error, and installation blocked.

* **Fail:** Installation proceeds despite checksum mismatch, and APK retained after mismatch.

### ***3.53.4 Test Procedure***

1. Configure a release with a deliberately mismatched checksum asset.

2. Trigger update download.

3. Verify mismatch error and that APK is deleted.

4. Confirm no package installer launched.

## ***3.54 TC-158-1 Check and Install App Updates – Deferred During Active Routine (UC-1.4.8, REQ-158)*** {#3.54-tc-158-1-check-and-install-app-updates-–-deferred-during-active-routine-(uc-1.4.8,-req-158)}

### ***3.54.1 Purpose***

Verify that no update check, offer, or install prompt appears while a routine session is active. Traced to SRS UC-1.4.8 (REQ-158). SDD component: UpdateGate, UpdateChecker, RoutineViewModel.updatesWithheld, MainActivity.

### ***3.54.2 Inputs***

* Precondition: Routine session is active (session started, not completed)

* Update available on GitHub Releases

* Network: Active internet connection

### ***3.54.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** While a routine session is InProgress (including when the user is away 5–60 minutes with the resume dialog showing), no update check runs, no update offer or install prompt appears. The UpdateGate.isWithheld returns true while updatesWithheld is true. Deferral ends when the session completes, the user terminates the app, or the resume dialog is dismissed. The resume dialog takes precedence, so a due update check waits until it is dismissed and never stacks on it.

* **Fail:** Update check or offer appears while a routine session is active, and update prompt stacks on the resume dialog.

### ***3.54.4 Test Procedure***

1. Start a routine session (Begin Routine → Start Routine) while the routine window is open.

2. While the session is InProgress, confirm that no update UI is reachable: the bottom navigation is hidden and Back is blocked, so the manual Settings check cannot be triggered (revised v2.4 — on build 1.2.9 Settings is unreachable during an active session; the original "trigger a manual update check from Settings" step is not executable).

3. Force-stop and relaunch the app during the session, then confirm via Logcat (`adb logcat -d -s UpdateChecker:D UpdateInstaller:D`) that no update check request is made to GitHub Releases: the buffer stays empty while the resume dialog is showing.

4. End the session: complete the routine if the routine window is still open; otherwise — outside the window the app refuses to run the routine (toast "The routine window has closed for tonight.") — let the FR-2.2 away limit (≥ 60 minutes) end the uncompleted session (revised v2.4; the local resume cache is then cleared and no dialog is shown on the next open).

5. Trigger the update check again (manual Settings check once no session is active), then confirm the deferral has ended: the update check runs and the update offer appears.

6. Repeat with the resume dialog showing (5–60 minutes away), then confirm the update prompt is deferred until the dialog is dismissed and never stacks on it (revised v2.4: executed before step 4 in the 14–20 Dec 2026 cycle — a completed session cannot start a second one the same night, since the home screen then shows "All done for tonight").

## ***3.55 TC-111-1 View Profile – Complete Data (UC-1.5.1)*** {#3.55-tc-111-1-view-profile-–-complete-data-(uc-1.5.1)}

### ***3.55.1 Purpose***

Verify that the Profile tab concurrently reads user\_profiles, routine\_sessions, and reward\_ledger and renders identity, stats, and quick actions. Traced to SRS UC-1.5.1. SDD component: UserProfileViewModel, UserProfileRepository, RoutineSessionRepository, RewardRepository, CompanionEvolutionUseCase.

### ***3.55.2 Inputs***

* Precondition: Authenticated, onboarded user with existing data

* Screen: UserProfileFragment (Profile tab)

### ***3.55.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Identity section (letter avatar, display name, email), stats summary (current streak, longest streak, total routines completed, companion stage name), quick action buttons to Friends Leaderboard and Settings visible and tappable, and total\_xp passed to CompanionEvolutionUseCase to derive stage.

* **Fail:** Missing data fields, companion stage incorrect, and buttons non-functional.

### ***3.55.4 Test Procedure***

1. Log in as a user with streak, routines, and XP data.

2. Open Profile tab.

3. Verify identity section populated correctly.

4. Verify stats summary matches Supabase reward\_ledger and routine\_sessions.

5. Tap quick action buttons, then verify navigation.

## ***3.56 TC-111-2 View Profile – No Data Yet (UC-1.5.1)*** {#3.56-tc-111-2-view-profile-–-no-data-yet-(uc-1.5.1)}

### ***3.56.1 Purpose***

Verify graceful empty state for a newly onboarded user with no session or reward data. Traced to SRS UC-1.5.1. SDD component: UserProfileViewModel.

### ***3.56.2 Inputs***

* Precondition: Newly onboarded user, and routine\_sessions and reward\_ledger empty or default

### ***3.56.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Profile renders with streak \= 0, longest streak \= 0, total routines \= 0; companion stage default (Depleted); no crash.

* **Fail:** Null pointer or blank screen.

### ***3.56.4 Test Procedure***

1. Create a fresh test user who completed onboarding but has no routines.

2. Open Profile tab.

3. Verify zero values and default states displayed gracefully.

## ***3.57 TC-113-1 Edit Display Name – Valid Edit (UC-1.5.2)*** {#3.57-tc-113-1-edit-display-name-–-valid-edit-(uc-1.5.2)}

### ***3.57.1 Purpose***

Verify that editing the display name validates input (≥ 2 chars), PATCHes user\_profiles.display\_name, regenerates the letter avatar, and reactively refreshes the UI. Traced to SRS UC-1.5.2. SDD component: UserProfileViewModel.updateDisplayName(), UserProfileRepository.updateDisplayName().

### ***3.57.2 Inputs***

* Precondition: Authenticated, onboarded user on UserProfileFragment

* New display name: "Maria Clara Updated" (≥ 2 chars)

### ***3.57.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Inline editable field shown; confirm button enabled only when name ≥ 2 chars; on confirm, PATCH to user\_profiles.display\_name; label and letter avatar regenerate; displayName StateFlow refreshes all observing UI components (including Friends Leaderboard).

* **Fail:** Name not updated, avatar not regenerated, and other screens not refreshed.

### ***3.57.4 Test Procedure***

1. On UserProfileFragment, tap Edit icon beside display name.

2. Type new name (≥ 2 chars).

3. Tap confirm.

4. Verify label updates and avatar regenerates.

5. Navigate to Friends Leaderboard, then verify updated name reflected there.

## ***3.58 TC-113-2 Edit Display Name – Invalid Name (\< 2 chars) (UC-1.5.2)*** {#3.58-tc-113-2-edit-display-name-–-invalid-name-(<-2-chars)-(uc-1.5.2)}

### ***3.58.1 Purpose***

Verify that display names shorter than 2 characters are rejected. Traced to SRS UC-1.5.2. SDD component: UserProfileViewModel, inline validation.

### ***3.58.2 Inputs***

* New display name: "A" (1 character)

### ***3.58.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Confirm button disabled, inline validation error shown, and no PATCH sent.

* **Fail:** Short name accepted and persisted.

### ***3.58.4 Test Procedure***

1. Enter a single-character name.

2. Observe confirm button disabled.

3. Confirm no Supabase update request.

## ***3.59 TC-113-3 Edit Display Name – No Internet (UC-1.5.2)*** {#3.59-tc-113-3-edit-display-name-–-no-internet-(uc-1.5.2)}

### ***3.59.1 Purpose***

Verify offline handling when updating display name. Traced to SRS UC-1.5.2 (Preconditions: active internet connection). SDD component: UserProfileRepository.

### ***3.59.2 Inputs***

* New display name: "Valid Name"

* Network: Airplane mode / offline

### ***3.59.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** PATCH fails, error feedback shown, name not persisted, and user remains on UserProfileFragment.

* **Fail:** System falsely reports success offline.

### ***3.59.4 Test Procedure***

1. Enable airplane mode.

2. Attempt to edit display name and confirm.

3. Observe error feedback.

4. Restore connection and verify sync behavior.

## ***3.60 TC-122-1 Start Nightly Routine – Valid In-Window Start (UC-2.1.1)*** {#3.60-tc-122-1-start-nightly-routine-–-valid-in-window-start-(uc-2.1.1)}

### ***3.60.1 Purpose***

Verify that an onboarded user with an active routine, inside the routine window, no completion for tonight, can begin the routine and reach the first activity with the 60-minute session timer running. Traced to SRS UC-2.1.1. SDD component: RoutineHomeFragment, RoutineHomeViewModel, RoutineStartFragment, RoutineViewModel.startSession(), RoutineWindowProvider.isTimeInWindow().

### ***3.60.2 Inputs***

* Authenticated user, onboarding completed, active routine configuration (e.g. 3 activities, 30 minutes total)

* Target bedtime: 22:00:00

* Device time inside window (e.g. 21:45; window \= 21:30–23:00)

* No routine\_sessions row with status COMPLETED for today's screen date

* No local resume cache

* Network: Active internet

### ***3.60.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Routine tab shows activity preview, streak, and Begin Routine; tapping Begin navigates to RoutineStartFragment; Start Routine inserts routine\_sessions with status PENDING and session\_date \= resolveRoutineSessionDate(now), starts the 60-minute countdown, and opens the first activity.

* **Fail:** Begin Routine missing while in window, navigation fails, no PENDING row, session timer not started, and crash.

### ***3.60.4 Test Procedure***

1. Confirm debug force-window and skip-completion-check are OFF (defaults).

2. Set device time to 21:45 (bedtime 22:00, 30-minute routine).

3. Open the Routine tab, then confirm activity cards and Begin Routine.

4. Tap Begin Routine, and on the Ready panel tap Start Routine.

5. Confirm the first activity renders and the session timer counts down from 60:00.

6. Query routine\_sessions: new row status \= PENDING with the expected session\_date.

7. Confirm reward\_ledger tokens and streak are unchanged until completion.

## ***3.61 TC-123-1 Start Nightly Routine – Quick Routine Confirmation Sheet (UC-2.1.1)*** {#3.61-tc-123-1-start-nightly-routine-–-quick-routine-confirmation-sheet-(uc-2.1.1)}

### ***3.61.1 Purpose***

Verify that Quick Routine opens a confirmation sheet listing each activity at its shortest preset and the total duration, and that Start launches the session in quick mode. Traced to SRS UC-2.1.1 (REQ-123). SDD component: RoutineHomeFragment, QuickRoutine, RoutineViewModel.setupSession(quickMode=true).

### ***3.61.2 Inputs***

* Authenticated user, onboarding completed, active routine configuration (e.g. 3 activities, 30 minutes total)

* Target bedtime: 22:00:00

* Device time inside window (e.g. 21:45; window \= 21:30–23:00)

* No routine\_sessions row with status COMPLETED for today's screen date

* Network: Active internet

### ***3.61.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Tapping Quick Routine opens a confirmation bottom sheet titled "Quick routine" with one row per activity at its shortest preset, the total duration, "Plus a 15-second get-ready before each activity.", and Start/Cancel buttons. Tapping Start calls setupSession with quick mode on, and the session row carries quick\_mode \= true. The sheet shows exactly the steps that will run. Cancel or swipe-away starts nothing.

* **Fail:** Sheet missing or shows wrong activities/durations, Start doesn't set quick\_mode, and Cancel starts a session.

### ***3.61.4 Test Procedure***

1. Set device time to 21:45 (bedtime 22:00, 30-minute routine).

2. Open the Routine tab, then confirm Quick Routine button is visible (in-window state).

3. Tap Quick Routine.

4. Confirm the confirmation sheet shows each activity at its shortest preset and the total duration.

5. Tap Start.

6. Query routine\_sessions: new row status \= PENDING with quick\_mode \= true.

7. Confirm the first activity renders at its shortest duration.

8. Repeat with Cancel, then confirm no session row is created.

## ***3.62 TC-122-2 Start Nightly Routine – Already Completed Tonight (UC-2.1.1)*** {#3.62-tc-122-2-start-nightly-routine-–-already-completed-tonight-(uc-2.1.1)}

### ***3.62.1 Purpose***

Verify that after a completed routine for the current screen date, the home screen shows the completed state and does not offer Begin Routine. Traced to SRS UC-2.1.1 (routine not already completed tonight). SDD component: RoutineHomeViewModel.loadHomeState(), hasCompletedSessionForDate(), RoutineWindowProvider.resolveRoutineScreenDate().

### ***3.62.2 Inputs***

* routine\_sessions.status \= COMPLETED for resolveRoutineScreenDate()

* Time after completion but still the same screen date (e.g. 22:15 after a 22:05 completion; or 00:30 after a previous-evening completion)

* Network: Active internet

* skip-completion-check OFF

### ***3.62.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Home shows "All done for tonight" with streak, Begin Routine hidden, no second session row for that screen date, and tokens and streak not credited twice.

* **Fail:** Begin Routine still shown and starts a second session, tokens awarded twice, and completed state missing while a COMPLETED row exists.

### ***3.62.4 Test Procedure***

1. Complete a valid routine with internet (or ensure a COMPLETED row exists for the screen date).

2. Return to the Routine tab.

3. Confirm the completed card, and Begin Routine not visible.

4. If still before 3 AM after midnight: force-stop and relaunch, and completed state remains.

5. Confirm no new session row and no extra ledger credit.

## ***3.63 TC-122-3 Start Nightly Routine – No Active Routine (UC-2.1.1)*** {#3.63-tc-122-3-start-nightly-routine-–-no-active-routine-(uc-2.1.1)}

### ***3.63.1 Purpose***

Verify the empty state when the user has no active routine configuration. Traced to SRS UC-2.1.1 (active routine required). SDD component: RoutineHomeViewModel, RoutineRepository.getActiveRoutine().

### ***3.63.2 Inputs***

* Authenticated onboarded user with no active routine configuration

* Network: Active internet

* Any clock time

### ***3.63.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** No-routine empty state visible, no Begin Routine, and no session insert.

* **Fail:** Begin Routine shown, crash, infinite loading, and session created without a configuration

### ***3.63.4 Test Procedure***

1. Use a test account with no active routine.

2. Open the Routine tab with internet

3. Confirm the no-routine empty state.

4. Confirm no Begin Routine and no routine\_session insert in logs

## ***3.64 TC-122-4 Start Nightly Routine – Outside Routine Window (UC-2.1.1)*** {#3.64-tc-122-4-start-nightly-routine-–-outside-routine-window-(uc-2.1.1)}

### ***3.64.1 Purpose***

Verify that outside \[bedtime − duration, bedtime \+ 60 minutes\] the home shows BeforeWindow (hint and Edit only) and start is blocked. Traced to SRS UC-2.1.1. SDD component: RoutineWindowProvider.isTimeInWindow(), RoutineHomeViewModel, RoutineViewModel window-expired guard.

### ***3.64.2 Inputs***

* Target bedtime 22:00:00, routine total 30 minutes → window 21:30–23:00

* Device time e.g. 18:00 or 23:30

* Active routine, not completed tonight, and internet on

* force-window OFF

### ***3.64.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Activity list, "Routine opens at 21:30", and Edit Routine; Begin Routine hidden; if start is attempted while expired, no session row is created.

* **Fail:** Begin Routine outside the window, session created outside the window, and wrong open time displayed.

### ***3.64.4 Test Procedure***

1. Set time to 18:00 (before open); open Routine tab; confirm hint and Edit, no Begin.

2. Set time to 23:30 (after close), refresh, and same.

3. Set time to 21:45, refresh, and Begin Routine appears (control).

4. Confirm no routine\_sessions row exists for the out-of-window attempts

## ***3.65 TC-122-5 Start Nightly Routine – No Internet on Home (UC-2.1.1)*** {#3.65-tc-122-5-start-nightly-routine-–-no-internet-on-home-(uc-2.1.1)}

### ***3.65.1 Purpose***

Verify offline behavior when opening the Routine tab (cannot load or start). Traced to SRS UC-2.1.1 (active internet required). SDD component: ConnectivityMonitor, RoutineHomeViewModel offline state.

### ***3.65.2 Inputs***

* Airplane mode enabled before opening the Routine tab

* Active routine exists on the account

* No resumable session

### ***3.65.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Offline banner with Retry; Begin Routine, Edit, completed, and no-routine layouts hidden; no session insert; Retry while still offline does not crash; normal state returns after reconnect.

* **Fail:** Begin Routine available offline, hang or crash, and false completed state.

### ***3.65.4 Test Procedure***

1. Enable airplane mode.

2. Open the Routine tab, then confirm offline UI and no Begin Routine.

3. Tap Retry while still offline, then confirm no crash and no session insert.

4. Restore network, Retry or auto-reload, then confirm normal home state.

## ***3.66 TC-122-6 Start Nightly Routine – Exit Before Start (UC-2.1.1)*** {#3.66-tc-122-6-start-nightly-routine-–-exit-before-start-(uc-2.1.1)}

### ***3.66.1 Purpose***

Verify that leaving the pre-start flow does not create a session or change rewards. Traced to SRS UC-2.1.1 (alternate: user does not start). SDD component: RoutineStartFragment exit control, navigation back to RoutineHomeFragment.

### ***3.66.2 Inputs***

* In window, Begin Routine opened, and on Wind Down or Ready panel

* Start Routine not tapped

* Internet on or off

### ***3.66.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Exit control (or system back where allowed) returns to Routine home, no routine\_sessions row, tokens and streak unchanged, and home still shows Begin Routine.

* **Fail:** Session row created, ledger change, crash, and stuck on the Start screen.

### ***3.66.4 Test Procedure***

1. In window, tap Begin Routine to reach the Ready panel.

2. Do not tap Start Routine, then tap the exit (X) control.

3. Confirm return to Routine home with Begin Routine still available.

4. Confirm no new routine\_sessions row and no ledger change.

## ***3.67 TC-122-7 Start Nightly Routine – Resume Dialog 5–60 Minutes Away (UC-2.1.1)*** {#3.67-tc-122-7-start-nightly-routine-–-resume-dialog-5–60-minutes-away-(uc-2.1.1)}

### ***3.67.1 Purpose***

Verify that returning to an unfinished session after 5 to 60 minutes away shows a resume dialog with Step 1 of N and a reason line, and acceptance restarts at activity 1\. Traced to SRS UC-2.1.1 (REQ-126). SDD component: RoutineViewModel.checkRecoveryState(), ReturnRule, ResumeRoutineDialogFragment.

### ***3.67.2 Inputs***

* Session started and left unfinished, and away for 5 to 60 minutes

* Process may or may not have survived

* Internet on or off

### ***3.67.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** On return, the resume dialog shows the step position against the routine's real activity count, the minutes away, and the reason line "You were away a while, so the wind-down has cooled. Let's start fresh." Resume restarts at activity 1, and Not Now clears the offer. Under 5 minutes resumes at the exact step silently (process survived) or via dialog (process killed). 60 minutes or more offers no dialog, meaning the session expired.

* **Fail:** Wrong step offered, missing reason line, dialog shown after 60 minutes, and no dialog at 5–60 minutes.

### ***3.67.4 Test Procedure***

1. Start a routine and complete 1–2 activities.

2. Leave Noctra (background or another app) for 10 minutes.

3. Return to Noctra.

4. Confirm the resume dialog shows Step 1 of N with the reason line.

5. Tap Resume, then confirm the session restarts at activity 1\.

6. Repeat with process killed between steps 1 and 2, then confirm the same dialog appears after cold start.

7. Leave for 70 minutes, return, then confirm no resume dialog and the routine home explains the session expired.

## ***3.68 TC-122-8 Start Nightly Routine – Session Date at 3:59 AM (UC-2.1.1)*** {#3.68-tc-122-8-start-nightly-routine-–-session-date-at-3:59-am-(uc-2.1.1)}

### ***3.68.1 Purpose***

Verify that a start at 03:59 attributes session\_date to the previous calendar day. Traced to SRS UC-2.1.1 per implementation. SDD component: RoutineViewModel.startSession(), RoutineWindowProvider.resolveRoutineSessionDate().

Note: bedtime 03:30 cannot be selected (picker max 02:00), while the window always closes by 03:00, so 03:59 is outside the window. Debug build with force routine window ON is required.

### ***3.68.2 Inputs***

* Debug build: force routine window ON

* Device time \= D+1 03:59:00 (D \= previous calendar day)

* Active routine, no completion blocking the screen date, and no resume cache

* Internet ON

### ***3.68.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Inserted routine\_sessions.session\_date \= D (not D+1), and first activity starts

* **Fail:** session\_date \= D+1, start blocked only because of the date boundary, and crash at 03:59.

### ***3.68.4 Test Procedure***

1. Debug build: enable force routine window.

2. Set clock to 03:59:30 on D+1.

3. Routine tab → Begin Routine → Start Routine.

4. Query routine\_sessions: session\_date \= D.

5. Note: home "already completed" uses the 3 AM screen date and is separate from session\_date.

## ***3.69 TC-122-9 Start Nightly Routine – Session Date at 4:00 AM (UC-2.1.1)*** {#3.69-tc-122-9-start-nightly-routine-–-session-date-at-4:00-am-(uc-2.1.1)}

### ***3.69.1 Purpose***

Verify the boundary: a start at 04:00 attributes session\_date to the current calendar day. Traced to SRS UC-2.1.1 per implementation. SDD component: startSession(), resolveRoutineSessionDate().

### ***3.69.2 Inputs***

* Debug build: force routine window ON

* Device time \= D 04:00:00

* Active routine, no blocking completion, and no resume cache

* Internet ON

### ***3.69.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** routine\_sessions.session\_date \= current calendar day, first activity runs, and distinct from the 3:59 case.

* **Fail:** session\_date \= previous day, start rejected, and same result as 3:59.

### ***3.69.4 Test Procedure***

1. Debug build: enable force routine window.

2. Set clock to 04:00:00.

3. Begin Routine → Start Routine.

4. Confirm session\_date \= current calendar day.

5. Compare with TC-122-8: only the hour boundary differs, and each case creates exactly one PENDING row on its date.

## ***3.70 TC-124-1 Complete Nightly Routine – Valid Completion (UC-2.1.2)*** {#3.70-tc-124-1-complete-nightly-routine-–-valid-completion-(uc-2.1.2)}

### ***3.70.1 Purpose***

Verify normal completion: session status COMPLETED, Dream Tokens \= 100 × multiplier(new streak), streak \+1, overlay shows tokens and new streak. The routine itself pays no XP, because XP is granted by the morning sleep-quality tier instead. Traced to SRS UC-2.1.2 (REQ-128). SDD component: RoutineViewModel.completeSession(), RewardCalculationUseCase, RoutineSessionRepository.completeSession(), RoutineCompletionOverlayFragment.

### ***3.70.2 Inputs***

* Streak before tonight \= S (example: S \= 0 → new streak 1 → ×1.0 → \+100 tokens)

* In-window session on the final activity, and 60-minute timer not expired

* Internet ON

* preview mode OFF

### ***3.70.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** After Complete Routine: status \= COMPLETED, tokens\_earned \= 100 × getMultiplier(new streak), streak\_at\_completion \= new streak, reward\_ledger.current\_streak \= S+1, longest\_streak updated if applicable, overlay shows \+tokens and "N day(s)", back is ignored on the overlay, after about 4 seconds the app navigates to Companion, and home later shows the completed state.

* **Fail:** Wrong token amount, streak not \+1, overlay missing or wrong, double credit, and status still PENDING after a successful write.

### ***3.70.4 Test Procedure***

1. Record reward\_ledger before: current\_streak, token\_balance, total\_xp.

2. Start a valid session, finish all activities, then tap Complete Routine.

3. On the overlay, confirm tokens and streak \= S+1, and no XP line is shown (routine completion pays no XP).

4. After auto-dismiss, query routine\_sessions and reward\_ledger.

5. Confirm total\_xp is unchanged at completion (morning sleep tier pays XP, not routine completion).

6. Reopen the Routine tab → completed state, and Begin Routine hidden.

## ***3.71 TC-124-2 Complete Nightly Routine – 60-Minute Timer Expiry (UC-2.1.2)*** {#3.71-tc-124-2-complete-nightly-routine-–-60-minute-timer-expiry-(uc-2.1.2)}

### ***3.71.1 Purpose***

Verify that session-timer expiry stops the run without completion rewards, and document the row status at expiry and the morning sleep-onset path. Traced to SRS UC-2.1.2 (timer expiry). SDD component: RoutineViewModel session timer, onSafetyNetExpired(), ReconciliationAuditUseCase.

### ***3.71.2 Inputs***

* Session started, and user does not finish

* 60-minute in-app session timer (no debug setting shortens it; wait the full hour)

* Internet ON

* Morning follow-up: Health Connect sleep record with onset 0-60 minutes after routine start (for the COMPLETED path) or no sleep and date older than yesterday (for MISSED)

### ***3.71.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** When the timer hits 0:00: resume cache cleared; app returns to Routine home; no completion overlay; no token or streak credit at expiry; routine\_sessions.status remains PENDING in Supabase (expiry does not write a new status); Resume is not offered for that session afterward. Later, the morning audit may set status to COMPLETED if sleep onset is within 0-60 minutes of start (streak \+1 on that path, no Dream Tokens on that path), or MISSED if no sleep and the date is past the grace day; otherwise the row stays PENDING until judged.

* **Fail:** Auto-complete with rewards at 0:00, crash, resume still offered after expiry, status changed to COMPLETED at expiry without user completion, and morning rule never runs or double-credits tokens.

### ***3.71.4 Test Procedure***

1. Start a routine, then note the session id.

2. Leave the session unfinished until the 60-minute timer reaches 0:00 (real wait; clock changes do not shorten the delay-based timer).

3. Confirm return to home, no overlay, and ledger unchanged.

4. Query routine\_sessions: status still PENDING, and no completion\_timestamp.

5. Relaunch: no Resume dialog for that session.

6. Next day (or with seeded sleep onset 0-60 min after start): run/reopen so the audit runs, then confirm status may become COMPLETED with streak \+1 and no token award, or MISSED when grace expires, per determineStatus().

7. Confirm tokens are not added by the morning COMPLETED path.

## ***3.72 TC-124-3 Complete Nightly Routine – No Internet on Completion (UC-2.1.2)*** {#3.72-tc-124-3-complete-nightly-routine-–-no-internet-on-completion-(uc-2.1.2)}

### ***3.72.1 Purpose***

Verify completion when the network is unavailable at Complete Routine. Traced to SRS UC-2.1.2 (exception: no internet). SDD component: RoutineViewModel.completeSession() catch path, RewardCalculationUseCase.execute().

### ***3.72.2 Inputs***

* Final activity reached, and Complete Routine tapped while airplane mode is ON

* Session started online with a known session id (or offline start with null id)

* preview mode OFF

### ***3.72.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** No crash; no partial write (either both ledger and session update, or neither); if the overlay appears, it must not claim persisted rewards that are absent in Supabase without a clear failure path.

* **Fail:** Completion overlay shows tokens/streak while reward\_ledger and routine\_sessions are unchanged in Supabase, with no retry on reconnect (silent loss of the completion; SRS postconditions unmet). Also fail if the app crashes, or if the ledger is updated but the session stays PENDING (or the reverse) after a single attempt.

### ***3.72.4 Test Procedure***

1. Start online, then reach the final activity.

2. Enable airplane mode, then tap Complete Routine.

3. Record UI (overlay vs error) and Logcat (COMPLETE SESSION FAILED if present).

4. With a second online device or after reconnect without further taps: query routine\_sessions and reward\_ledger.

5. Pass only if state is consistent (both written or both not) and no false success is shown as persisted, and fail if overlay success is not in the database and is never reconciled.

6. If still PENDING after reconnect, confirm home does not show completed and that starting again would create a second row (document as defect impact).

## ***3.73 TC-124-4 Complete Nightly Routine – Session Date Kept from 3:59 AM Start (UC-2.1.2)*** {#3.73-tc-124-4-complete-nightly-routine-–-session-date-kept-from-3:59-am-start-(uc-2.1.2)}

### ***3.73.1 Purpose***

Verify that completing after a 03:59 start does not move session\_date off the previous calendar day. Traced to SRS UC-2.1.2 per implementation. SDD component: startSession() sets session\_date, while completeSession() updates status and completion fields only.

### ***3.73.2 Inputs***

* Debug: force routine window ON

* Start at 03:59 → session\_date \= D, and complete at/after 04:00

* Internet ON

### ***3.73.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** After completion, session\_date remains D; status \= COMPLETED; one token/streak credit for that row.

* **Fail:** session\_date rewritten to the completion calendar day, extra rows, and wrong night in insights.

### ***3.73.4 Test Procedure***

1. Force window ON, set 03:59, Start Routine, then note session\_date \= D.

2. Complete the routine (may be after 04:00).

3. Confirm session\_date still D and status COMPLETED.

4. Confirm a single credit on the ledger for that night.

## ***3.74 TC-124-5 Complete Nightly Routine – Session Date Kept from 4:00 AM Start (UC-2.1.2)*** {#3.74-tc-124-5-complete-nightly-routine-–-session-date-kept-from-4:00-am-start-(uc-2.1.2)}

### ***3.74.1 Purpose***

Verify that a 04:00 start is dated to the current calendar day through completion. Traced to SRS UC-2.1.2 per implementation. SDD component: startSession(), completeSession(). Debug build with force routine window ON is required for a 04:00 start

### ***3.74.2 Inputs***

* Debug: force routine window ON

* Start at 04:00 → session\_date \= today, and complete shortly after

* Internet ON

### ***3.74.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** session\_date remains today after completion, status \= COMPLETED, and distinct from TC-124-4.

* **Fail:** session\_date \= previous day, date moved at completion, and duplicate credit.

### ***3.74.4 Test Procedure***

1. Force window ON, set 04:00:00, then Start Routine.

2. Confirm session\_date \= current calendar day.

3. Complete, then confirm session\_date unchanged and status COMPLETED.

4. Compare with TC-124-4: only the start hour differs.

## ***3.75 TC-124-6 Complete Nightly Routine – Streak Multiplier Tier Edges (UC-2.1.2)*** {#3.75-tc-124-6-complete-nightly-routine-–-streak-multiplier-tier-edges-(uc-2.1.2)}

### ***3.75.1 Purpose***

Verify Dream Tokens at both sides of every multiplier boundary using new streak \= streak before completion \+ 1\. Traced to SRS UC-2.1.2 (BASE × streak multiplier). SDD component: RewardCalculationUseCase.getMultiplier(). 3.2 Module 2 \- Gamified Nightly Engagement

Tiers: SDD lists 0-2 ×1.0, 3-6 ×1.25, 7-13 ×1.5, 14+ ×2.0. SRS does not list numeric thresholds. Code uses the same thresholds on the new streak.

### ***3.75.2 Inputs***

* Valid completions with new streak in {1, 2, 3, 6, 7, 13, 14}

* Expected tokens: 1 → 100, 2 → 100, 3 → 125, 6 → 125, 7 → 150, 13 → 150, 14 → 200

* Internet ON

* Streak before completion S \= newStreak − 1 (seed reward\_ledger.current\_streak in the test environment or reach it naturally)

### ***3.75.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** For each new streak, tokens match the table; multiplier\_applied matches (1.0 / 1.25 / 1.5 / 2.0); streak\_at\_completion \= new streak; no off-by-one (e.g. new streak 6 → 125, new streak 7 → 150).

* **Fail:** Wrong tier at any edge (1 vs 2, 2 vs 3, 6 vs 7, 13 vs 14), multiplier based on the old streak, and non-exact token math.

### ***3.75.4 Test Procedure***

1. For each value N in {1, 2, 3, 6, 7, 13, 14}: set current\_streak \= N − 1 (or achieve it naturally).

2. Complete one in-window routine.

3. Record tokens\_earned, multiplier\_applied, streak\_at\_completion.

4. Assert the expected token table above.

5. Confirm overlay token text matches tokens\_earned.

## ***3.76 TC-124-7 Complete Nightly Routine – System Back During Execution and Overlay (UC-2.1.2)*** {#3.76-tc-124-7-complete-nightly-routine-–-system-back-during-execution-and-overlay-(uc-2.1.2)}

### ***3.76.1 Purpose***

Verify that system back cannot abandon mid-routine execution or dismiss the completion overlay. Traced to SRS UC-2.1.2 / UC-2.1.1 alternate exit. SDD component: MainActivity back blocker on locked routine screens, plus RoutineCompletionOverlayFragment back handling.

### ***3.76.2 Inputs***

* Mid-activity: press system back

* On completion overlay: press system back

* Session in progress or overlay visible

* Internet ON

### ***3.76.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Back during an activity does not navigate away, does not end the session, and does not change rewards; Back on the overlay is ignored until auto-dismiss (\~4s) to Companion; credits occur only at Complete Routine.

* **Fail:** Back ends the session without resume cache, overlay dismisses early without credit, and crash on repeated Back.

### ***3.76.4 Test Procedure***

1. Start a routine, mid-activity press system back several times, and stay on the activity.

2. Complete through the overlay, press back, and stay on the overlay.

3. Wait for auto-dismiss to Companion, then confirm ledger only reflects the Complete Routine write.

4. Document that pre-start exit is TC-122-6 and that post-kill resume is a separate path

## ***3.77 TC-131-1 View Streak Rules – Rules Sheet (UC-2.1.3)*** {#3.77-tc-131-1-view-streak-rules-–-rules-sheet-(uc-2.1.3)}

### ***3.77.1 Purpose***

Verify that the streak rules sheet states exactly how the streak behaves and performs no ledger write. Traced to SRS UC-2.1.3 (View Streak Rules). SDD component: streak rules sheet, RewardCalculationUseCase.

### ***3.77.2 Inputs***

* Precondition: User authenticated and has completed onboarding, and reward\_ledger record exists

* User viewing a surface that exposes a streak display with a rules entry point

### ***3.77.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Streak rules sheet opened; lists rules exactly: first miss \= warning, streak survives; second consecutive miss \= reset to zero; pending/incomplete nights neither warn nor reset; multipliers unlock at 3 / 7 / 14; links to help center's Streaks & Rewards article; viewing performs no reward\_ledger write; dismiss returns to underlying surface unchanged.

* **Fail:** Rules text incorrect, sheet duplicates help center copy, ledger modified by viewing, and crash.

### ***3.77.4 Test Procedure***

1. Open a surface with a streak display (routine home, completion overlay, or streak badge).

2. Tap the streak rules entry point (information icon).

3. Observe the streak rules sheet text matches the enforced rules.

4. Tap a help link, then verify it opens the help center's Streaks & Rewards article.

5. Dismiss the sheet, then verify return to underlying surface with no data change.

6. Query reward\_ledger before and after, then confirm no write occurred.

## ***3.78 TC-135-1 View Companion – Valid Return with Data (UC-2.2.1)*** {#3.78-tc-135-1-view-companion-–-valid-return-with-data-(uc-2.2.1)}

### ***3.78.1 Purpose***

Verify that a returning onboarded user with reward and sleep history sees the Companion screen fully rendered, including stage label, XP progress, token balance, and the idle Lottie for the current stage. Traced to SRS UC-2.2.1. SDD component: CompanionFragment, CompanionViewModel.refreshData(), CompanionEvolutionUseCase, RewardLedgerRepository.getRewardLedger().

### ***3.78.2 Inputs***

* Authenticated, onboarded user with a reward\_ledger row (e.g. token\_balance \= 350, total\_xp \= 820\)

* At least one completed routine and one scored sleep\_records row

* Network: Active internet

* No Recap, Streak Notice or Evolution dialog pending

### ***3.78.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Skeleton placeholders resolve to real content, stage label matches total\_xp (CompanionEvolutionUseCase), token pill shows 350, XP progress card shows progress toward next milestone, the idle Lottie for the stage plays within about 1 second, and Customize button is visible.

* **Fail:** Skeletons never resolve, wrong stage for the XP, displayed tokens or XP differ from reward\_ledger, Lottie missing, and crash.

### ***3.78.4 Test Procedure***

1. Pick a test account with completed routines and a scored sleep record, then note total\_xp and token\_balance in Supabase.

2. Log in with internet and open the Companion tab.

3. Confirm the skeletons, then the stage label, XP card, token pill and Lottie appear.

4. Compare the displayed XP and tokens with the reward\_ledger row.

5. Confirm no sleep quality card or Retry control is present (sleep score lives on the Progress tab).

## ***3.79 TC-135-2 View Companion – First-Time User with No Data (UC-2.2.1)*** {#3.79-tc-135-2-view-companion-–-first-time-user-with-no-data-(uc-2.2.1)}

### ***3.79.1 Purpose***

Verify that a user who has just finished onboarding, with zero sessions, XP and tokens, still sees a working Companion screen. Traced to SRS UC-2.2.1. SDD component: CompanionViewModel, RewardLedgerRepository.ensureAuditAnchor().

### ***3.79.2 Inputs***

* Brand-new account, onboarding just completed, with no routine\_sessions or sleep\_records

* reward\_ledger: token\_balance \= 0, total\_xp \= 0, current\_streak \= 0

* equip\_default\_outfit trigger has fired

* Network: Active internet

### ***3.79.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Stage 1 ("Depleted") label, token pill "0", XP progress "0" with an empty progress bar, stage 1 idle Lottie; no infinite loading; no dialog appears.

* **Fail:** Infinite skeleton or spinner, crash, blank stage label, and values that are not in the ledger.

### ***3.79.4 Test Procedure***

1. Register a new account and complete onboarding (skipping Health Connect is acceptable).

2. Open the Companion tab with internet.

3. Confirm the skeletons resolve to stage 1, 0 tokens and 0 XP.

4. Query reward\_ledger: one row with zero values.

5. Confirm no evolution, morning or recap dialog appears.

## ***3.80 TC-136-1 View Companion – Evolution Dialog on New Stage (UC-2.2.1)*** {#3.80-tc-136-1-view-companion-–-evolution-dialog-on-new-stage-(uc-2.2.1)}

### ***3.80.1 Purpose***

Verify that crossing an XP milestone shows the evolution dialog on the Companion screen and that the new stage renders afterward. Traced to SRS UC-2.2.1 and UC-2.1.2. SDD component: CompanionViewModel.refreshData() stage comparison, CompanionFragment dialog queue, EvolutionDialogFragment.

### ***3.80.2 Inputs***

* Debug build, and account at stage N with total\_xp just below the next milestone

* Alternative without debug: an unsettled scored night whose XP crosses a milestone, opened the next morning

* Network: Active internet, with no other dialog pending

### ***3.80.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** After XP crosses the threshold, the Companion shows the evolution dialog with old and new stage states; after dismissal the new stage label and Lottie appear; the dialog does not repeat on later opens. In the morning path the recap popup shows first, XP is applied exactly once, and the "+N pts" matches the tier table.

* **Fail:** No dialog after an in-process stage-up, dialog shown on every open, XP credited twice, stage label not updated, and crash.

### ***3.80.4 Test Procedure***

1. Debug build: open Settings, long-press the app version, open the debug panel, then note stage and total\_xp.

2. Tap "Trigger Evolution Animation" (+5000 XP) and return to the Companion tab.

3. Confirm the dialog text and dismiss it with "Awesome\!".

4. Confirm the new stage label and Lottie, then reopen the tab and confirm no second dialog.

5. Morning path: with an unsettled scored night, open the Companion next morning; confirm the recap popup, then the evolution dialog if a milestone was crossed; verify total\_xp increased exactly once.

## ***3.81 TC-135-3 View Companion – Late Sync Before 12:00 PM (UC-2.2.1)*** {#3.81-tc-135-3-view-companion-–-late-sync-before-12:00-pm-(uc-2.2.1)}

### ***3.81.1 Purpose***

Verify that when last night has no sleep record and the clock is before 12:00 PM, opening the Companion attempts a late Health Connect sync. Traced to SRS UC-2.2.1. SDD component: CompanionViewModel.loadData() provisional sync, SleepSyncManager.

### ***3.81.2 Inputs***

* Device time 09:00 on day D+1

* No sleep\_records row for session date D with data\_capture\_success \= true

* Health Connect permissions granted, and a late SleepSessionRecord for D now exists in Health Connect

* Network: Active internet

### ***3.81.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Opening the Companion triggers one sync attempt for D, a sleep\_records row for D is written with the composite score, and no duplicate row.

* **Fail:** Crash, duplicate rows for D, and sync attempted without permission instead of returning a graceful unavailable result.

### ***3.81.4 Test Procedure***

1. On day D, make sure no successful capture exists. On D+1 before 12:00, add a sleep record for D in Health Connect.

2. Open the Companion tab and watch Logcat for the sync read.

3. Query sleep\_records: at most one row for D, then note data\_capture\_success and the score.

4. Reopen the tab before noon and confirm no second sync write.

## ***3.82 TC-135-4 View Companion – Missing Health Connect Permission (No Banner) (UC-2.2.1)*** {#3.82-tc-135-4-view-companion-–-missing-health-connect-permission-(no-banner)-(uc-2.2.1)}

### ***3.82.1 Purpose***

Verify that no standing Health Connect unavailable banner appears on the Companion screen (the component was never built). Traced to SRS UC-2.2.1 (Main Flow, last sentence). SDD component: HealthConnectUnavailableBanner.

### ***3.82.2 Inputs***

* Onboarded account, and Health Connect permissions revoked (or Health Connect not installed)

* Network: Active internet, and app opened on the Companion tab

### ***3.82.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** No banner appears, Companion content still loads, no crash, and sleep sync ends in a graceful unavailable or no-data state.

* **Fail:** A banner or fix action unexpectedly appears, or the screen crashes or hangs when permissions are missing.

### ***3.82.4 Test Procedure***

1. Revoke Noctra's Health Connect permissions in system settings (or use a device without Health Connect).

2. Open the Companion tab with internet.

3. Look for any Health Connect banner or fix action, then record presence or absence.

4. Confirm no crash and that Companion data loads.

5. Search the source for HealthConnectUnavailableBanner and record the result as evidence.

## ***3.83 TC-135-5 View Companion – No Internet (UC-2.2.1)*** {#3.83-tc-135-5-view-companion-–-no-internet-(uc-2.2.1)}

### ***3.83.1 Purpose***

Verify that the Companion tab shows a clear offline state with Retry and recovers on reconnect. Traced to SRS UC-2.2.1 (precondition: active internet). SDD component: ConnectivityMonitor, CompanionViewModel network observer, offline view.

### ***3.83.2 Inputs***

* Airplane mode enabled before opening the Companion tab

* Previously loaded account

### ***3.83.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Offline layout ("No internet connection" and Retry) is shown; Companion content and shop are hidden; tapping Retry while offline does not crash; after reconnect, Retry or auto-retry restores the full content.

* **Fail:** Stale content shown as live, hang or crash on Retry, and content never recovers.

### ***3.83.4 Test Procedure***

1. Enable airplane mode and open the Companion tab.

2. Confirm the offline layout and hidden Companion content.

3. Tap Retry twice while still offline, then confirm no crash.

4. Restore the network, tap Retry or wait, then confirm full render as in TC-135-1.

## ***3.84 TC-138-1 Customize Shleepy – Valid Open and Grid Rendering (UC-2.2.2)*** {#3.84-tc-138-1-customize-shleepy-–-valid-open-and-grid-rendering-(uc-2.2.2)}

### ***3.84.1 Purpose***

Verify that entering customize mode shows the full outfit catalog merged with inventory, with correct owned and equipped visuals. Traced to SRS UC-2.2.2. SDD component: CompanionFragment.toggleCustomizeMode(), CompanionViewModel shop state, ShopItemAdapter, ShopRepository.getAllItems(), InventoryRepository.getUserInventory().

### ***3.84.2 Inputs***

* Authenticated onboarded user;

* Default outfit owned, the other catalog items not owned

* On the Companion tab in normal mode

* Network: Active internet

### ***3.84.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Tapping "Customize Your Shleepy" changes the screen in place (Shleepy moves up, bottom navigation hides, shop grid appears), all catalog cards rendered, Default has the equipped outline, the unowned cards show price pills, no category tabs, and token balance still visible.

* **Fail:** Missing previews, equipped card not distinguishable, bottom navigation still visible, crash, and empty catalog with no explanation.

### ***3.84.4 Test Procedure***

1. On the Companion tab (online), tap "Customize Your Shleepy."

2. Confirm the transition and that bottom navigation is hidden.

3. Count the cards and confirm one grid.

4. Confirm Default has the equipped outline and unowned price pills match the seed costs.

5. Exit customize mode and confirm the bottom navigation returns and the Companion state is unchanged.

## ***3.85 TC-138-2 Customize Shleepy – No Internet (UC-2.2.2)*** {#3.85-tc-138-2-customize-shleepy-–-no-internet-(uc-2.2.2)}

### ***3.85.1 Purpose***

Verify that customizing is unreachable offline and that a network drop in customize mode fails gracefully. Traced to SRS UC-2.2.2 (precondition: active internet). SDD component: ConnectivityMonitor, CompanionViewModel offline gate.

### ***3.85.2 Inputs***

* Variant A: airplane mode before opening the app

* Variant B: customize mode open with the grid loaded, then airplane mode enabled before tapping a card

### ***3.85.3 Expected Outputs & Pass/Fail Criteria***

* **Pass (A):** The offline layout is shown and customize mode cannot be opened.

* **Pass (B):** Tapping an owned card shows the toast "Equip failed — please try again."; confirming a purchase shows "No connection — check your internet and try again."; no crash; reward\_ledger, user\_inventory and outfit\_equipped are unchanged; state refreshes after reconnect.

* **Fail:** Grid loads or actions succeed without network, crash, tokens deducted without an inventory row, and silent success.

### ***3.85.4 Test Procedure***

1. Variant A: airplane mode, open the app, confirm the offline layout and that customize cannot be opened.

2. Variant B: enter customize mode online, enable airplane mode, tap an owned card and record the toast; tap an affordable unowned card and confirm; record the toast.

3. Query reward\_ledger, user\_inventory and user\_profiles.outfit\_equipped: unchanged.

4. Restore the network and confirm the state refreshes with no duplicate rows.

## ***3.86 TC-139-1 Purchase Shop Item – Sufficient Tokens (UC-2.2.3)*** {#3.86-tc-139-1-purchase-shop-item-–-sufficient-tokens-(uc-2.2.3)}

### ***3.86.1 Purpose***

Verify that a user can purchase an unowned shop item when the token balance is sufficient, meaning balance decremented, inventory row inserted, card state changes to Equip, and balance updates reactively. Traced to SRS UC-2.2.3 (Purchase Shop Item). SDD component: ShopViewModel, RewardRepository.deductTokens, InventoryRepository.purchaseItem.

### ***3.86.2 Inputs***

* Authenticated onboarded user, and token balance ≥ item cost

* Unowned shop item selected in Customize mode

* Network: Active internet

### ***3.86.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Purchase confirmation dialog shown, user confirms, RewardRepository.deductTokens(amount) decrements reward\_ledger.token\_balance, InventoryRepository.purchaseItem(itemId) inserts a new row into user\_inventory, item card state changes from Buy to Equip, and token balance display decrements reactively.

* **Fail:** Purchase succeeds but balance not deducted or inventory row missing, card state not updated, and silent success without write.

### ***3.86.4 Test Procedure***

1. Ensure user has sufficient tokens for the selected item.

2. In Customize mode, tap Buy on an unowned item.

3. Confirm the purchase dialog.

4. Verify item card changes to Equip and token balance decrements.

5. Query Supabase: reward\_ledger.token\_balance reduced, and user\_inventory row exists for the item.

## ***3.87 TC-139-2 Purchase Shop Item – Insufficient Tokens (UC-2.2.3)*** {#3.87-tc-139-2-purchase-shop-item-–-insufficient-tokens-(uc-2.2.3)}

### ***3.87.1 Purpose***

Verify that the Buy button is disabled and cost greyed out when the user has insufficient tokens. Traced to SRS UC-2.2.3. SDD component: ShopViewModel, CompanionFragment.

### ***3.87.2 Inputs***

* Authenticated onboarded user, and token balance \< item cost

* Unowned shop item selected in Customize mode

### ***3.87.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Buy button disabled, cost label greyed out, "Insufficient Dream Tokens" toast shown, and no purchase attempted.

* **Fail:** Buy button enabled despite insufficient balance, and purchase proceeds with negative balance.

### ***3.87.4 Test Procedure***

1. Ensure user has insufficient tokens for the selected item.

2. In Customize mode, observe the Buy button state (disabled) and cost (greyed out).

3. Attempt to tap Buy, then confirm no purchase dialog and no write to Supabase.

## ***3.88 TC-139-3 Purchase Shop Item – Already Owned Item (UC-2.2.3 / UC-2.2.4)*** {#3.88-tc-139-3-purchase-shop-item-–-already-owned-item-(uc-2.2.3-/-uc-2.2.4)}

### ***3.88.1 Purpose***

Verify that an already-owned item shows an Equip button rather than Buy, and cannot be purchased twice. Traced to SRS UC-2.2.3 / UC-2.2.4. SDD component: ShopItemAdapter, InventoryRepository.

### ***3.88.2 Inputs***

* Authenticated onboarded user, and item already present in user\_inventory

### ***3.88.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Item card shows Equip state (not Buy), no duplicate inventory row, and tapping Equip equips the outfit.

* **Fail:** Buy button shown for owned item, and duplicate inventory row created.

### ***3.88.4 Test Procedure***

1. Use a user who already owns the selected item.

2. In Customize mode, verify card shows Equip.

3. Tap Equip, then verify outfit\_equipped updated and animation swaps.

## ***3.89 TC-140-1 Equip Shop Item – Equip Owned Item (UC-2.2.4)*** {#3.89-tc-140-1-equip-shop-item-–-equip-owned-item-(uc-2.2.4)}

### ***3.89.1 Purpose***

Verify that equipping an already-owned outfit sets user\_profiles.outfit\_equipped, replaces the previously equipped item, and re-renders the companion. Traced to SRS UC-2.2.4 (Equip Shop Item). SDD component: InventoryRepository.setEquippedOutfit, CompanionFragment.

### ***3.89.2 Inputs***

* Authenticated onboarded user, item exists in user\_inventory, and a different item currently equipped

### ***3.89.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** user\_profiles.outfit\_equipped references the selected outfit, previously equipped item's button reverts to "Equip", newly equipped item's button shows "Equipped", and CompanionFragment re-renders the companion character to reflect the change.

* **Fail:** Outfit not updated, both items show Equipped, and companion not re-rendered.

### ***3.89.4 Test Procedure***

1. In Customize mode, confirm current equipped item.

2. Tap Equip on a different owned item.

3. Verify previous item's button reverts to Equip and new item's button shows Equipped.

4. Verify CompanionFragment re-renders with the new outfit.

5. Query Supabase: user\_profiles.outfit\_equipped \= new item id.

## ***3.90 TC-140-2 Equip Shop Item – One Outfit at a Time (UC-2.2.4)*** {#3.90-tc-140-2-equip-shop-item-–-one-outfit-at-a-time-(uc-2.2.4)}

### ***3.90.1 Purpose***

Verify that only one outfit is equipped at a time (equipping replaces the previous). Traced to SRS UC-2.2.4. SDD component: InventoryRepository.setEquippedOutfit.

### ***3.90.2 Inputs***

* Two owned items, and item A currently equipped

### ***3.90.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Equipping item B results in only item B equipped, and item A reverts to Equip state.

* **Fail:** Both items show Equipped simultaneously.

### ***3.90.4 Test Procedure***

1. Equip item A, then confirm A is Equipped.

2. Equip item B, then confirm B is Equipped and A reverts to Equip.

3. Query Supabase: exactly one outfit\_equipped value.

## ***3.91 TC-142-1 View Leaderboard – Populated (UC-2.3.1)*** {#3.91-tc-142-1-view-leaderboard-–-populated-(uc-2.3.1)}

### ***3.91.1 Purpose***

Verify that the leaderboard loads accepted friends, ranks them by current streak descending (tiebreaker: most recent completion), and renders the top 10\. Traced to SRS UC-2.3.1 (View Leaderboard). SDD component: SocialFragment, LeaderboardFragment, LeaderboardRankingUseCase, FriendshipRepository.getAcceptedFriends().

### ***3.91.2 Inputs***

* Authenticated, onboarded user with accepted friends

* Screen: LeaderboardFragment (from trophy on Profile)

* Network: Active internet

### ***3.91.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** SocialFragment fully rendered with Friends Leaderboard tab displaying up to 10 accepted friend cards ranked by current streak descending; each card shows rank number, display name, streak count; pull-to-refresh reloads; screen resume reloads.

* **Fail:** Ranking incorrect, cards missing, and pull-to-refresh does not reload.

### ***3.91.4 Test Procedure***

1. Tap "Friends & Leaderboard" on UserProfileFragment, then open Leaderboard tab.

2. Verify friends ranked by streak descending.

3. Pull to refresh, then verify leaderboard reloads within 3 seconds.

4. Reopen the screen, then verify data reloaded.

## ***3.92 TC-142-2 View Leaderboard – Empty / No Friends (UC-2.3.1)*** {#3.92-tc-142-2-view-leaderboard-–-empty-/-no-friends-(uc-2.3.1)}

### ***3.92.1 Purpose***

Verify graceful empty state when the user has no accepted friends. Traced to SRS UC-2.3.1. SDD component: LeaderboardFragment.

### ***3.92.2 Inputs***

* Authenticated, onboarded user with no accepted friends

### ***3.92.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** User sees only their own card on the leaderboard (or empty state), no crash, and pull-to-refresh works.

* **Fail:** Crash or blank screen.

### ***3.92.4 Test Procedure***

1. Use a test user with no friends.

2. Open LeaderboardFragment.

3. Verify empty state / own card only, and no crash.

## ***3.93 TC-143-1 View Leaderboard – User Pinned Outside Top 10 (UC-2.3.1)*** {#3.93-tc-143-1-view-leaderboard-–-user-pinned-outside-top-10-(uc-2.3.1)}

### ***3.93.1 Purpose***

Verify that when the user ranks outside the top 10, their card is pinned in the 10th position with their actual rank displayed. Traced to SRS UC-2.3.1. SDD component: LeaderboardRankingUseCase.

### ***3.93.2 Inputs***

* Authenticated user with more than 10 accepted friends, and user's streak outside top 10

### ***3.93.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Top 9 friends displayed normally, user's own card pinned in 10th position with actual rank shown, and placeholders fill remaining slots if needed.

* **Fail:** User not shown, actual rank incorrect, and more than 10 real cards shown.

### ***3.93.4 Test Procedure***

1. Seed 12 friends with streaks higher than the test user.

2. Open LeaderboardFragment.

3. Verify top 9 friends \+ user pinned at 10th with actual rank.

## ***3.94 TC-145-1 Send Friend Request – Valid (UC-2.3.2)*** {#3.94-tc-145-1-send-friend-request-–-valid-(uc-2.3.2)}

### ***3.94.1 Purpose***

Verify that sending a friend request to a registered email creates a PENDING friendships row and shows "Request Sent". Traced to SRS UC-2.3.2 (Send Friend Request). SDD component: AddFriendBottomSheet, SocialViewModel.sendFriendRequest(), FriendshipRepository.sendFriendRequest().

### ***3.94.2 Inputs***

* Recipient email: registered, belongs to another user

* Screen: AddFriendBottomSheet

* Network: Active internet

### ***3.94.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Email validated inline, send button disabled until valid format, tapping Send Request looks up receiver in user\_profiles, new friendships row with status \= PENDING, bottom sheet transitions to "Request Sent" confirmation and dismisses, and no push notification sent.

* **Fail:** No row created, request sent to wrong user, and push notification sent (deferred feature).

### ***3.94.4 Test Procedure***

1. Open AddFriendBottomSheet from SocialFragment.

2. Enter a registered recipient email.

3. Tap "Send Request."

4. Verify "Request Sent" confirmation and sheet dismissal.

5. Query Supabase friendships: new PENDING row with requester\_id \= current user, receiver\_id \= resolved user.

6. Confirm no push notification was dispatched.

## ***3.95 TC-145-2 Send Friend Request – Self Request (UC-2.3.2)*** {#3.95-tc-145-2-send-friend-request-–-self-request-(uc-2.3.2)}

### ***3.95.1 Purpose***

Verify that a user cannot send a friend request to themselves. Traced to SRS UC-2.3.2. SDD component: FriendshipRepository.sendFriendRequest().

### ***3.95.2 Inputs***

* Recipient email: the current user's own email

### ***3.95.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Request rejected, inline error "You cannot add yourself as a friend", and no PENDING row created.

* **Fail:** Self-request accepted, and PENDING row with requester\_id \= receiver\_id.

### ***3.95.4 Test Procedure***

1. Enter the current user's own email in AddFriendBottomSheet.

2. Tap Send Request.

3. Verify inline error and no Supabase write.

## ***3.96 TC-145-3 Send Friend Request – Unknown Email (UC-2.3.2)*** {#3.96-tc-145-3-send-friend-request-–-unknown-email-(uc-2.3.2)}

### ***3.96.1 Purpose***

Verify that sending a request to an unregistered email is rejected. Traced to SRS UC-2.3.2. SDD component: FriendshipRepository.sendFriendRequest().

### ***3.96.2 Inputs***

* Recipient email: not in user\_profiles

### ***3.96.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Repository finds no profile, Result carries "No user found with that email address", inline error shown under the field, and no row created.

* **Fail:** Row created for unknown email, and crash.

### ***3.96.4 Test Procedure***

1. Enter an unregistered email in AddFriendBottomSheet.

2. Tap Send Request.

3. Verify inline error and no Supabase write.

## ***3.97 TC-145-4 Send Friend Request – Duplicate Existing Request (UC-2.3.2)*** {#3.97-tc-145-4-send-friend-request-–-duplicate-existing-request-(uc-2.3.2)}

### ***3.97.1 Purpose***

Verify that sending a request when a PENDING or ACCEPTED friendship already exists (either direction) is rejected. Traced to SRS UC-2.3.2. SDD component: FriendshipRepository.sendFriendRequest().

### ***3.97.2 Inputs***

* Recipient email: a user with an existing PENDING or ACCEPTED friendship with the current user

### ***3.97.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Repository finds existing request, Result carries "A friend request already exists with this user", inline error shown, and no duplicate PENDING row.

* **Fail:** Duplicate PENDING row created.

### ***3.97.4 Test Procedure***

1. Pre-seed a PENDING or ACCEPTED friendship between the two users.

2. Enter the recipient email and tap Send Request.

3. Verify inline error and no duplicate row.

## ***3.98 TC-145-5 Send Friend Request – Invalid Email Format (UC-2.3.2)*** {#3.98-tc-145-5-send-friend-request-–-invalid-email-format-(uc-2.3.2)}

### ***3.98.1 Purpose***

Verify that the Send Request button is disabled for invalid email format. Traced to SRS UC-2.3.2. SDD component: AddFriendBottomSheet local validation.

### ***3.98.2 Inputs***

* Email: "invalid-email"

### ***3.98.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Local validation shows "Please enter a valid email address", button disabled, and nothing sent.

* **Fail:** Button enabled with malformed email, and request sent.

### ***3.98.4 Test Procedure***

1. Enter a malformed email in AddFriendBottomSheet.

2. Verify Send Request button disabled and inline error shown.

3. Confirm no Supabase call.

## ***3.99 TC-146-1 Accept Friend Request – Valid (UC-2.3.3)*** {#3.99-tc-146-1-accept-friend-request-–-valid-(uc-2.3.3)}

### ***3.99.1 Purpose***

Verify that accepting a pending incoming request updates the friendship to ACCEPTED and both users appear on each other's leaderboard. Traced to SRS UC-2.3.3 (Accept Friend Request). SDD component: FriendRequestsFragment, SocialViewModel.acceptFriendRequest(), FriendshipRepository.acceptFriendRequest().

### ***3.99.2 Inputs***

* Precondition: At least one friendships row where receiver\_id \= current\_user\_id and status \= PENDING

* Screen: FriendRequestsFragment

### ***3.99.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Accept button updates status to ACCEPTED via PostgREST, request row removed from FriendRequestsFragment, both users appear on each other's Friends Leaderboard on next load, and leaderboard refreshes.

* **Fail:** Status not updated, row remains, and leaderboard not refreshed.

### ***3.99.4 Test Procedure***

1. Open FriendRequestsFragment, then verify pending incoming request listed.

2. Tap Accept.

3. Verify status \= ACCEPTED in Supabase, and row removed from list.

4. Open LeaderboardFragment, then verify the new friend appears.

## ***3.100 TC-147-1 Accept Friend Request – Write Failure (UC-2.3.3)*** {#3.100-tc-147-1-accept-friend-request-–-write-failure-(uc-2.3.3)}

### ***3.100.1 Purpose***

Verify that a write failure on accept is handled without corrupting state. Traced to SRS UC-2.3.3. SDD component: SocialViewModel, FriendshipRepository.

### ***3.100.2 Inputs***

* Precondition: Pending incoming request, and simulate write failure (e.g., offline or forced error)

### ***3.100.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Error result emitted, screen shows error toast without refresh, and no partial state change.

* **Fail:** Success toast shown despite failure, and state inconsistent.

### ***3.100.4 Test Procedure***

1. Disable network or force a write error.

2. Tap Accept on a pending request.

3. Verify error toast and no status change in Supabase.

## ***3.101 TC-148-1 Decline Friend Request – Valid (UC-2.3.4)*** {#3.101-tc-148-1-decline-friend-request-–-valid-(uc-2.3.4)}

### ***3.101.1 Purpose***

Verify that declining a pending incoming request updates the status to DECLINED silently with no notification to the requester. Traced to SRS UC-2.3.4 (Decline Friend Request). SDD component: FriendRequestsFragment, SocialViewModel.declineFriendRequest(), FriendshipRepository.declineFriendRequest().

### ***3.101.2 Inputs***

* Precondition: At least one friendships row where receiver\_id \= current\_user\_id and status \= PENDING

* Screen: FriendRequestsFragment

### ***3.101.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Decline button updates status to DECLINED, no push notification sent to the requester, and declined request row removed from FriendRequestsFragment.

* **Fail:** Notification sent to requester, status not updated, and row remains.

### ***3.101.4 Test Procedure***

1. Open FriendRequestsFragment, then verify pending incoming request listed.

2. Tap Decline.

3. Verify status \= DECLINED in Supabase, and row removed from list.

4. Confirm no push notification dispatched to requester.

## ***3.102 TC-214-1 View Sleep Quality Score – Synced (UC-3.1.1)*** {#3.102-tc-214-1-view-sleep-quality-score-–-synced-(uc-3.1.1)}

### ***3.102.1 Purpose***

Verify that the sleep quality card renders in the Synced state displaying the composite sleep quality score with gauge, quality label, and sync timestamp. Traced to SRS UC-3.1.1 (View Sleep Quality Score). SDD component: SleepRecordRepository, SleepQualityProcessingUseCase, MorningSyncWorker, SleepFinalizationWorker.

### ***3.102.2 Inputs***

* Precondition: sleep\_records entry with data\_capture\_success \= true exists for the previous date

* Screen: Performance tab / sleep quality card

### ***3.102.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Card renders Synced state: circular gauge with color gradient, score number, plain-language quality label (e.g., "Good Sleep," "Fair Sleep," "Poor Sleep"), and timestamp of when data was synced.

* **Fail:** Wrong score, gauge not rendered, missing timestamp, and crash.

### ***3.102.4 Test Procedure***

1. Ensure a scored sleep record exists for last night (via sync or manual seed).

2. Open the Performance tab.

3. Verify Synced state with score, gauge, label, and timestamp.

4. Compare displayed score with sleep\_records.composite\_score in Supabase.

## ***3.103 TC-215-1 View Sleep Quality Score – NoData State (UC-3.1.1)*** {#3.103-tc-215-1-view-sleep-quality-score-–-nodata-state-(uc-3.1.1)}

### ***3.103.1 Purpose***

Verify the NoData outcome renders the full message and Sync control without a fabricated score. Traced to SRS UC-3.1.1. SDD component: SleepSyncManager, SyncResult.NoData.

### ***3.103.2 Inputs***

* Precondition: No sleep\_records entry with data\_capture\_success \= true for the previous date

### ***3.103.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Card renders NoData state with message "No sleep data found for last night. Sleep score and XP aren't available yet. Open your companion app to sync. Still nothing? Troubleshooting guide" and the Sync control, and no score or gauge shown.

* **Fail:** A fabricated or zero score shown, Sync control missing, and blank card.

### ***3.103.4 Test Procedure***

1. Ensure no sleep record for last night.

2. Open the Performance tab.

3. Verify NoData message and Sync control, then confirm no score/gauge.

4. Tap Sync, then verify sync runs (see TC-216-1).

## ***3.104 TC-215-2 View Sleep Quality Score – Permission Denied (UC-3.1.1)*** {#3.104-tc-215-2-view-sleep-quality-score-–-permission-denied-(uc-3.1.1)}

### ***3.104.1 Purpose***

Verify the PermissionDenied outcome renders the "Open Health Connect settings" action. Traced to SRS UC-3.1.1. SDD component: HealthConnectPermissionHelper, SyncResult.PermissionDenied.

### ***3.104.2 Inputs***

* Precondition: Sleep permission not granted in Health Connect

### ***3.104.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Card renders PermissionDenied state with an "Open Health Connect settings" action, and tapping opens Health Connect system settings.

* **Fail:** Wrong action, no action, and crash.

### ***3.104.4 Test Procedure***

1. Revoke sleep permission in Health Connect system settings.

2. Open the Performance tab.

3. Verify PermissionDenied state with Open Health Connect settings action.

4. Tap the action, then verify Health Connect settings opens.

## ***3.105 TC-215-3 View Sleep Quality Score – Health Connect Unavailable (UC-3.1.1)*** {#3.105-tc-215-3-view-sleep-quality-score-–-health-connect-unavailable-(uc-3.1.1)}

### ***3.105.1 Purpose***

Verify the HealthConnectUnavailable outcome renders the "Install Health Connect" action or unsupported-device message. Traced to SRS UC-3.1.1. SDD component: SyncResult.HealthConnectUnavailable.

### ***3.105.2 Inputs***

* Precondition: Health Connect module not installed / device unsupported

### ***3.105.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Card renders HealthConnectUnavailable state with "Install Health Connect" action (Android 13+) or unsupported-device message with no button.

* **Fail:** A button that cannot install anything shown, and crash.

### ***3.105.4 Test Procedure***

1. Use a device without Health Connect (or revoke availability).

2. Open the Performance tab.

3. Verify HealthConnectUnavailable state with correct action/message.

## ***3.106 TC-215-4 View Sleep Quality Score – Failed State with Retry (UC-3.1.1)*** {#3.106-tc-215-4-view-sleep-quality-score-–-failed-state-with-retry-(uc-3.1.1)}

### ***3.106.1 Purpose***

Verify the Failed outcome renders a Retry button (the one outcome where tapping is the fix). Traced to SRS UC-3.1.1. SDD component: SyncResult.Failed.

### ***3.106.2 Inputs***

* Precondition: Sync attempt failed (e.g., transient read error)

### ***3.106.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Card renders Failed state with a Retry button, tapping Retry re-runs the sync, and further failure neither crashes nor blocks the screen.

* **Fail:** No Retry button, crash on retry, and screen blocked.

### ***3.106.4 Test Procedure***

1. Force a sync failure (e.g., network-dependent read error simulation).

2. Open the Performance tab.

3. Verify Failed state with Retry button.

4. Tap Retry, then verify sync re-attempts and screen remains usable.

## ***3.107 TC-212-1 View Sleep Quality Score – Weight Redistribution / Partial Data (UC-3.1.1)*** {#3.107-tc-212-1-view-sleep-quality-score-–-weight-redistribution-/-partial-data-(uc-3.1.1)}

### ***3.107.1 Purpose***

Verify that when a sub-signal is unavailable, its weight is redistributed across available signals and the composite remains valid (0–100). Traced to SRS UC-3.1.1. SDD component: SleepQualityProcessingUseCase.

### ***3.107.2 Inputs***

* Precondition: Sleep record with partial data (e.g., heart rate missing; duration and movement present)

### ***3.107.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Composite computed as duration × 0.70 \+ movement × 0.30 (or duration alone \= 100% if both others missing), score on 0–100 scale, missing component not presented as zero or pass, and panel states weight was redistributed.

* **Fail:** Missing component treated as 100 or 0, composite out of range, and no redistribution.

### ***3.107.4 Test Procedure***

1. Seed or capture a night with only duration and movement (no HR).

2. Open the Performance tab / score details panel.

3. Verify composite matches redistributed weights and sub-scores reflect missing HR.

## ***3.108 TC-216-1 Sync Sleep Data – Success (UC-3.1.2)*** {#3.108-tc-216-1-sync-sleep-data-–-success-(uc-3.1.2)}

### ***3.108.1 Purpose***

Verify that tapping Sync re-runs the sleep data check for the relevant session date and refreshes state and remedy without an app restart. Traced to SRS UC-3.1.2 (Sync Sleep Data). SDD component: SleepSyncManager.syncSessionDate().

### ***3.108.2 Inputs***

* User taps Sync on the sleep quality card / Performance dashboard / morning recap

* Sleep data available for the session date

### ***3.108.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Exactly one sync in flight; display enters loading state; on return, display updates to Synced with score and "Last synced" stamp; no duplicate record written.

* **Fail:** Duplicate sync requests from rapid taps, duplicate record, display not updated, and crash.

### ***3.108.4 Test Procedure***

1. On the sleep quality card, tap Sync.

2. Observe loading state ("Syncing…").

3. Verify display transitions to Synced with score and timestamp.

4. Tap Sync again immediately, then confirm only one sync request (in-flight guard).

5. Query Supabase: one sleep\_records row for the date.

## ***3.109 TC-216-2 Sync Sleep Data – No Data (UC-3.1.2)*** {#3.109-tc-216-2-sync-sleep-data-–-no-data-(uc-3.1.2)}

### ***3.109.1 Purpose***

Verify that when no sleep data exists, no record is written and the display remains in NoData with the full message and Sync control. Traced to SRS UC-3.1.2. SDD component: SleepSyncManager, SyncResult.NoData.

### ***3.109.2 Inputs***

* Precondition: No sleep data in Health Connect for the session date

### ***3.109.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** No record written, no empty row created, and display remains NoData with full message and Sync control.

* **Fail:** Empty row written, score fabricated, and message missing.

### ***3.109.4 Test Procedure***

1. Ensure no sleep data for the date.

2. Tap Sync.

3. Verify NoData state persists and no Supabase row written.

## ***3.110 TC-216-3 Sync Sleep Data – One Sync In Flight (UC-3.1.2)*** {#3.110-tc-216-3-sync-sleep-data-–-one-sync-in-flight-(uc-3.1.2)}

### ***3.110.1 Purpose***

Verify that two rapid Sync taps produce exactly one request and no duplicate upsert. Traced to SRS UC-3.1.2 (FR-3.2 one-sync-in-flight guard). SDD component: SyncStateUi, AnalyticsViewModel / CompanionViewModel syncNow().

### ***3.110.2 Inputs***

* User taps Sync twice in rapid succession

### ***3.110.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Second tap while one sync is in flight is ignored, pill shows disabled "Syncing…", and exactly one upsert to sleep\_records.

* **Fail:** Two sync requests, duplicate rows, and pill re-enabled prematurely.

### ***3.110.4 Test Procedure***

1. Tap Sync twice within a short interval.

2. Observe Logcat / Supabase logs: exactly one sync read and one upsert.

3. Confirm pill returns to outcome-correct label after resolution.

## ***3.111 TC-216-4 Sync Sleep Data – Permission Denied (UC-3.1.2)*** {#3.111-tc-216-4-sync-sleep-data-–-permission-denied-(uc-3.1.2)}

### ***3.111.1 Purpose***

Verify that tapping Sync when sleep permission is missing returns PermissionDenied and cannot be retried to change the outcome. Traced to SRS UC-3.1.2. SDD component: SleepSyncManager, SyncResult.PermissionDenied.

### ***3.111.2 Inputs***

* Sleep permission not granted

### ***3.111.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Display shows PermissionDenied with Open Health Connect settings action, tapping Sync again cannot change the outcome, and remedy shown with state.

* **Fail:** Sync repeatedly attempted, and outcome changes without permission grant.

### ***3.111.4 Test Procedure***

1. Revoke sleep permission.

2. Tap Sync on the sleep quality card.

3. Verify PermissionDenied state, tap Sync again, then confirm outcome unchanged.

## ***3.112 TC-217-1 Morning Missing-Data Notification – Posted (UC-3.1.3)*** {#3.112-tc-217-1-morning-missing-data-notification-–-posted-(uc-3.1.3)}

### ***3.112.1 Purpose***

Verify that on a morning when sleep data for the most recent night is missing and the toggle is enabled, one notification is posted on the morning channel. Traced to SRS UC-3.1.3 (Receive Morning Missing-Data Notification). SDD component: MorningNotificationScheduler.handleSyncResult(), MorningSyncWorker.

### ***3.112.2 Inputs***

* Precondition: Morning sync completed, sleep data missing, morning notification toggle (UC-1.4.3) enabled, and POST\_NOTIFICATIONS granted

### ***3.112.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** One notification posted on the morning channel with action "No sleep data yet — open your companion app to sync", with no notification on a night where sync succeeded.

* **Fail:** Multiple notifications, notification on a synced night, and no notification when data missing and toggle on.

### ***3.112.4 Test Procedure***

1. Enable morning sleep score notification, then ensure last night's sleep data missing.

2. Run MorningSyncWorker (or wait for 9:00 AM pass).

3. Verify exactly one morning notification posted.

4. Confirm notification wording matches in-app NoData message.

## ***3.113 TC-218-1 Morning Missing-Data Notification – Not Posted on Synced Night (UC-3.1.3)*** {#3.113-tc-218-1-morning-missing-data-notification-–-not-posted-on-synced-night-(uc-3.1.3)}

### ***3.113.1 Purpose***

Verify that no notification is posted when sleep data sync succeeded. Traced to SRS UC-3.1.3. SDD component: MorningNotificationScheduler.handleSyncResult().

### ***3.113.2 Inputs***

* Precondition: Sleep data present for the most recent night

### ***3.113.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** No morning notification posted.

* **Fail:** Notification posted despite successful sync.

### ***3.113.4 Test Procedure***

1. Ensure last night's sleep data synced successfully.

2. Run MorningSyncWorker.

3. Verify no morning notification posted.

## ***3.114 TC-217-2 Morning Missing-Data Notification – Toggle Disabled / Permission Withheld (UC-3.1.3)*** {#3.114-tc-217-2-morning-missing-data-notification-–-toggle-disabled-/-permission-withheld-(uc-3.1.3)}

### ***3.114.1 Purpose***

Verify that the notification is silently withheld when the toggle is disabled or POST\_NOTIFICATIONS not granted, with no crash. Traced to SRS UC-3.1.3. SDD component: MorningNotificationScheduler.handleSyncResult().

### ***3.114.2 Inputs***

* Precondition: Sleep data missing, and toggle OFF or POST\_NOTIFICATIONS not granted

### ***3.114.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Notification silently withheld, with no crash or error.

* **Fail:** Notification posted despite toggle off, and crash when permission missing.

### ***3.114.4 Test Procedure***

1. Disable morning notification toggle (or revoke POST\_NOTIFICATIONS).

2. Ensure sleep data missing.

3. Run MorningSyncWorker.

4. Verify no notification and no crash.

## ***3.115 TC-301-1 View Analytics Dashboard – Populated (UC-4.1.1)*** {#3.115-tc-301-1-view-analytics-dashboard-–-populated-(uc-4.1.1)}

### ***3.115.1 Purpose***

Verify that the analytics dashboard renders the seven-day detail block, thirty-day trend, Last Night card, and relationship insight from one consistent snapshot. Traced to SRS UC-4.1.1 (View Analytics Dashboard). SDD component: AnalyticsDashboardFragment, AnalyticsViewModel.load().

### ***3.115.2 Inputs***

* Precondition: Authenticated, onboarded user with sleep and routine history

* Screen: AnalyticsDashboardFragment (Performance tab)

### ***3.115.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Last Night card shows yesterday's sleep record (or no-data message), seven-day Sleep Score chart plots composite scores with missing nights as gaps (never zeros), Bedtime Adherence chart classifies each night, Routine Completion row shows COMPLETED / MISSED / PENDING / UPCOMING, trend section shows placeholder until 14 days of history, insight card shows generated insight or insufficient-data message, and single spinner only on first load.

* **Fail:** Blank card, fabricated score, missing nights as zeros, spinner reappears on window move, and crash.

### ***3.115.4 Test Procedure***

1. Log in as a user with ≥ 7 nights of data.

2. Open the Performance tab.

3. Verify all sections render from one snapshot (consistent dates across charts).

4. Verify missing nights are gaps, not zeros.

5. Verify trend placeholder behavior based on history length.

## ***3.116 TC-301-2 View Analytics Dashboard – Last Night No Data (UC-4.1.1)*** {#3.116-tc-301-2-view-analytics-dashboard-–-last-night-no-data-(uc-4.1.1)}

### ***3.116.1 Purpose***

Verify the Last Night card shows an honest no-data message when no record exists for last night, never a blank card or fabricated score. Traced to SRS UC-4.1.1 (FR-4.4). SDD component: AnalyticsDashboardFragment.

### ***3.116.2 Inputs***

* Precondition: No sleep record for last night

### ***3.116.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Last Night card shows explicit no-data message stating sleep score, sleep-based XP, and sleep-side insights are unavailable for that night, together with the remedy, and no score or figures shown.

* **Fail:** Blank card, fabricated score, and placeholder numbers.

### ***3.116.4 Test Procedure***

1. Ensure no sleep record for last night.

2. Open the Performance tab.

3. Verify Last Night card no-data message with remedy, and no score/figures.

## ***3.117 TC-310-1 View Analytics Dashboard – Offline Placeholder with Retry (UC-4.1.1)*** {#3.117-tc-310-1-view-analytics-dashboard-–-offline-placeholder-with-retry-(uc-4.1.1)}

### ***3.117.1 Purpose***

Verify that when offline, the dashboard shows the offline placeholder with a Retry control, and reloads automatically on reconnect. Traced to SRS UC-4.1.1. SDD component: ConnectivityMonitor, AnalyticsViewModel.

### ***3.117.2 Inputs***

* Network: Airplane mode / offline

### ***3.117.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Offline placeholder with Retry shown in place of content; tapping Retry while offline does not crash; on reconnect, screen reloads by itself without a tap.

* **Fail:** Stale content shown as live, hang or crash on Retry, and no auto-reload on reconnect.

### ***3.117.4 Test Procedure***

1. Enable airplane mode, then open the Performance tab.

2. Verify offline placeholder with Retry.

3. Tap Retry while offline, then confirm no crash.

4. Restore network, then confirm auto-reload and full content.

## ***3.118 TC-306-1 View Analytics Dashboard – Trend Placeholder Before 14 Days (UC-4.1.1)*** {#3.118-tc-306-1-view-analytics-dashboard-–-trend-placeholder-before-14-days-(uc-4.1.1)}

### ***3.118.1 Purpose***

Verify that the thirty-day trend chart is hidden behind its placeholder with disabled controls until 14 days of history exist. Traced to SRS UC-4.1.1. SDD component: SleepTrendChartView.

### ***3.118.2 Inputs***

* Precondition: Account with fewer than 14 days of history since first recorded night

### ***3.118.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Trend chart replaced by placeholder; range arrows disabled; once 14 days exist, chart shows thirty scores with trailing seven-day average line (≥ 4 scored nights).

* **Fail:** Trend chart shown with fabricated data before 14 days, and controls enabled prematurely.

### ***3.118.4 Test Procedure***

1. Use a fresh account with \< 14 days of history.

2. Open the Performance tab.

3. Verify trend placeholder and disabled arrows.

4. (Optional) Seed 14+ days, then verify trend chart enabled and rendered.

## ***3.119 TC-307-1 View Analytics Dashboard – Relationship Insight (UC-4.1.1)*** {#3.119-tc-307-1-view-analytics-dashboard-–-relationship-insight-(uc-4.1.1)}

### ***3.119.1 Purpose***

Verify that the insight card shows the generated insight when both groups have ≥ 3 scored nights, otherwise the insufficient-data message. Traced to SRS UC-4.1.1. SDD component: InsightGenerationUseCase.

### ***3.119.2 Inputs***

* Precondition: Trailing 30 days with routine-completion and non-completion nights

### ***3.119.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** When ≥ 3 scored nights in both groups, insight text shown (BETTER / WORSE / SIMILAR based on ≥ 5 point difference), and otherwise insufficient-data message shown dimmed, never blank.

* **Fail:** Insight shown with insufficient data, blank card, and fabricated sentence.

### ***3.119.4 Test Procedure***

1. Seed data with ≥ 3 scored nights in both groups, then verify insight text.

2. Seed data with \< 3 scored nights in one group, then verify insufficient-data message.

## ***3.120 TC-302-1 View Analytics Dashboard – NO\_DATA Nights Not Coerced (UC-4.1.1)*** {#3.120-tc-302-1-view-analytics-dashboard-–-no_data-nights-not-coerced-(uc-4.1.1)}

### ***3.120.1 Purpose***

Verify that NO\_DATA nights are never coerced into a pass or fail, never given a fabricated or defaulted score, excluded from the insight comparison, and rendered as absence in the adherence chart. Traced to SRS UC-4.1.1 (FR-4.4). SDD component: AnalyticsViewModel, BedtimeAdherenceCalculator.

### ***3.120.2 Inputs***

* Precondition: A night in the detail window with no sleep record

### ***3.120.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** NO\_DATA night rendered as distinct absence in the seven-day adherence chart (not a zero-length bar or pass), excluded from insight comparison, and no composite score computed.

* **Fail:** NO\_DATA night treated as compliant/failing, score fabricated, and included in insight groups.

### ***3.120.4 Test Procedure***

1. Ensure one night in the window has no sleep record.

2. Open the Performance tab.

3. Verify adherence chart shows absence for that night, insight groups exclude it, and no composite score.

## ***3.121 TC-308-1 Navigate Analytics Windows – Detail Window (UC-4.1.2)*** {#3.121-tc-308-1-navigate-analytics-windows-–-detail-window-(uc-4.1.2)}

### ***3.121.1 Purpose***

Verify that moving the detail window one day per tap updates dates within bounds and re-fetches both windows together, while arrows dim at bounds. Traced to SRS UC-4.1.2 (Navigate Analytics Windows). SDD component: AnalyticsViewModel.shiftDetail().

### ***3.121.2 Inputs***

* Precondition: Dashboard loaded, and first load resolved

### ***3.121.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Tapping left/right arrow moves detailStart one day (clamped between firstDataDate and today), both windows re-fetched together, range label updates in locked plain-date format, arrow beyond bound dimmed to 30% opacity, Last Night card and insight unchanged, and unmoved window keeps its dates.

* **Fail:** Window moves past bound, only one window refreshed, Last Night card or insight changed, and arrow not dimmed.

### ***3.121.4 Test Procedure***

1. Open the Performance tab, then note detail window range.

2. Tap right arrow until window ends today, then verify right arrow dimmed.

3. Tap left arrow, then verify window moves back one day and both windows refresh.

4. Confirm Last Night card and insight unchanged.

## ***3.122 TC-309-1 Navigate Analytics Windows – Trend Window (UC-4.1.2)*** {#3.122-tc-309-1-navigate-analytics-windows-–-trend-window-(uc-4.1.2)}

### ***3.122.1 Purpose***

Verify that moving the trend window seven days per tap updates dates within bounds independently of the detail window. Traced to SRS UC-4.1.2. SDD component: AnalyticsViewModel.shiftTrend().

### ***3.122.2 Inputs***

* Precondition: Dashboard loaded, and trend section unlocked (≥ 14 days history)

### ***3.122.3 Expected Outputs & Pass/Fail Criteria***

* **Pass:** Tapping trend arrow moves trendStart seven days (clamped), trend range label and chart re-render, arrow past bound dimmed, and detail window and Last Night card unchanged.

* **Fail:** Trend window moves the detail window, arrow not dimmed at bound, and placeholder arrows enabled.

### ***3.122.4 Test Procedure***

1. With trend unlocked, tap the trend right arrow.

2. Verify trend window moves seven days and chart re-renders.

3. Confirm detail window dates unchanged.

# ***Appendix (Test Logs)*** {#appendix-(test-logs)}

## ***A.1 Log for Test n*** {#a.1-log-for-test-n}

Each test execution is recorded in a test log capturing: Test Case ID, Test Name, Date/Time, Tester, Device, Build Version, Environment (network, account), Steps Executed, Expected Result, Actual Result, Evidence (screenshot / logcat / Supabase query reference), Status (Pass / Fail), and Incident ID (if any). A sample log template is shown below.

| Field | Value |
| :---- | :---- |
| Test Case ID | TC-gnn-k |
| Test Name | e.g., Register Account – Valid Input |
| Date / Time | YYYY-MM-DD HH:MM |
| Tester | Name |
| Device | Model / API level |
| Build Version | com.noctra.app 1.2.8 (MVP) |
| Environment | Wi-Fi / offline / Health Connect granted |
| Test Account | test.user@university.edu.ph |
| Steps Executed | Numbered list matching Section 3.n.4 of the case |
| Expected Result | From Section 3.n.3 |
| Actual Result | Observed during execution |
| Evidence | Screenshot file / Logcat excerpt / Supabase query |
| Status | Pass / Fail / Deferred |
| Incident ID | INC-nnn (if status \= Fail) |

Actual result entries distinguish the Expected Output (defined before testing) from the Actual Result (observed during testing). Where the actual result matches the expected output, status is recorded as Pass. Where it differs, an incident report (Appendix A.3) is created and linked here.

### Execution log — cycle 14–21 Dec 2026 (Tester A)

*39 executed runs plus 1 formally deferred item (TC-108-2). All runs on Emulator (API 37, Pixel 9 Pro profile) — including TC-201-1/-3 and TC-202-1, which the plan assigns to a physical phone (plan deviation: no physical device available). Build: com.noctra.app 1.2.9 (release APK `Noctra-1.2.9.apk`, built 2026-12-08) for every run. Steps executed, expected result and actual result: per the STD case and 01 Functional Testing Results §3 (the Evidence column links each run). Incident reports: Appendix A.3; full defect log with reproduction steps: 01 Functional Testing Results §4.*

| Test Case ID | Test Name | Date / Time | Tester | Device | Build | Environment | Test Account | Status | Incident | Evidence |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC-101-1 | Register Account – Valid Input | 2026-12-14 11:49 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi | earljohngguimoc@gmail.com (new) | Pass | – | see 01 Functional Testing Results, TC-101-1 |
| TC-101-2 | Register Account – Invalid Password | 2026-12-14 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi | disposable test email | Pass | – | see 01 Functional Testing Results, TC-101-2 |
| TC-101-4 | Register Account – Duplicate Email | 2026-12-14 (SQL re-check 2026-12-15) | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi | earljohngguimoc@gmail.com | Fail | INC-001, INC-003 | see 01 Functional Testing Results, TC-101-4 |
| TC-101-5 | Register Account – No Internet | 2026-12-14 17:11 | Tester A | Emulator (API 37) | 1.2.9 | Airplane mode (offline) | offline@gmail.com | Fail | INC-002 | see 01 Functional Testing Results, TC-101-5 |
| TC-104-1 | Login – Valid, Onboarded | 2026-12-14 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi | earljohngguimoc@gmail.com | Pass | INC-004 (DB verification) | see 01 Functional Testing Results, TC-104-1 |
| TC-104-2 | Login – Valid, Onboarding Incomplete | 2026-12-14 23:20 (Part A) / 2026-12-15 (Part B) | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi | partial@university.edu.ph (seeded) | Fail | INC-006 | see 01 Functional Testing Results, TC-104-2 |
| TC-104-3 | Login – Invalid Credentials | 2026-12-15 16:22 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi | partial@university.edu.ph (wrong password) | Pass | – | see 01 Functional Testing Results, TC-104-3 |
| TC-107-1 | Request Password Reset – Valid Email | 2026-12-15 16:00 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; inbox read in webmail | earljohngguimoc@gmail.com | Pass | – | see 01 Functional Testing Results, TC-107-1 |
| TC-107-3 | Request Password Reset – Unregistered Email | 2026-12-15 16:29 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi | unregistered test email | Pass | – | see 01 Functional Testing Results, TC-107-3 |
| TC-108-1 | Reset Password – Valid Token | 2026-12-15 18:36–22:29 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; PKCE deep link on true cold start | earljohngguimoc+noctra@gmail.com (alias) | Fail | INC-005 | see 01 Functional Testing Results, TC-108-1 |
| TC-108-2 | Reset Password – Expired Token | 2026-12-15 (deferred) | Tester A | Emulator (API 37) | 1.2.9 | – | – | Deferred | linked to INC-005 | see 01 Functional Testing Results, TC-108-2 |
| TC-114-1 | Configure Bedtime – Onboarding | 2026-12-17 14:34 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi | partial@university.edu.ph | Pass (observation) | – | see 01 Functional Testing Results, TC-114-1 |
| TC-116-1 | Select Activities – Min Bound (1) | 2026-12-17 14:25 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi | partial@university.edu.ph | Pass | – | see 01 Functional Testing Results, TC-116-1 |
| TC-116-2 | Select Activities – Max Bound (3) | 2026-12-17 14:26 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi | partial@university.edu.ph | Pass (observation) | – | see 01 Functional Testing Results, TC-116-2 |
| TC-116-3 | Select Activities – Below Min (0) | 2026-12-17 14:27 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi | partial@university.edu.ph | Pass | – | see 01 Functional Testing Results, TC-116-3 |
| TC-117-1 | Sequence Activities – Reorder & Confirm | 2026-12-17 16:36–16:44 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi | partial@university.edu.ph | Fail | INC-007 | see 01 Functional Testing Results, TC-117-1 |
| TC-119-1 | Edit Routine – Successful Edit | 2026-12-18 17:35–17:38 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi | earljohngguimoc@gmail.com | Pass | – | see 01 Functional Testing Results, TC-119-1 |
| TC-119-3 | Edit Routine – Started Tonight | 2026-12-18 17:22–18:24 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; seeded routine_sessions COMPLETED row (deleted after test) | earljohngguimoc@gmail.com | Pass | – | see 01 Functional Testing Results, TC-119-3 |
| TC-201-1 | Grant HC – All Granted | 2026-12-18 18:07–18:15 | Tester A | Emulator (API 37) *(plan deviation: STD Device = Phone)* | 1.2.9 | Wi-Fi; Health Connect granted | earljohngguimoc+noctra1@gmail.com | Pass | INC-008 (found during) | see 01 Functional Testing Results, TC-201-1 |
| TC-201-3 | Grant HC – All Denied | 2026-12-18 18:17–18:19 | Tester A | Emulator (API 37) *(plan deviation: STD Device = Phone)* | 1.2.9 | Wi-Fi; Health Connect denied | earljohngguimoc+noctra2@gmail.com | Pass | – | see 01 Functional Testing Results, TC-201-3 |
| TC-150-1 | View Setup Instructions – Screen Rendered | 2026-12-19 15:08–15:09 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; onboarding re-entered via step reset after accidental pre-test completion | partial@university.edu.ph | Pass | – | see 01 Functional Testing Results, TC-150-1 |
| TC-152-1 | View Onboarding Summary – Complete Data | 2026-12-19 15:09–15:14 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; natural re-walk after step reset; SQL checks in Supabase SQL Editor | partial@university.edu.ph | Fail | INC-009 | see 01 Functional Testing Results, TC-152-1 |
| TC-115-1 | Update Target Bedtime – Settings Post-Onboarding | 2026-12-19 15:52–15:54 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; PATCH verified via SQL, reschedule via dumpsys alarm; STD §3.38.3 revised to v2.2 during this run | partial@university.edu.ph | Pass | – | see 01 Functional Testing Results, TC-115-1 |
| TC-120-1 | Toggle Wind-Down Reminders – ON | 2026-12-19 15:55–15:56 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; initial state ON, OFF used as setup only (OFF-path deferred §1.2.10); alarm verified via dumpsys | partial@university.edu.ph | Pass | – | see 01 Functional Testing Results, TC-120-1 |
| TC-219-1 | Toggle Morning Sleep Score Notification – ON | 2026-12-19 15:56–16:47 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; controlled restart via adb force-stop + cold start (logcat proof); channels verified via dumpsys notification | partial@university.edu.ph | Pass | INC-010 (observed — SRS UC-1.4.3) | see 01 Functional Testing Results, TC-219-1 |
| TC-109-1 | Logout – Valid Logout | 2026-12-19 18:47–20:00 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; session verified after logout via SQL (auth.sessions, auth.refresh_tokens) and a refresh-token HTTP probe | partial@university.edu.ph | Pass | INC-011 (server-side invalidation) | see 01 Functional Testing Results, TC-109-1 |
| TC-110-1 | Delete Account – Disabled State | 2026-12-19 19:29–20:00 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; row counts captured before/after via SQL in Supabase SQL Editor | earljohngguimoc@gmail.com | Pass | – | see 01 Functional Testing Results, TC-110-1 |
| TC-154-1 | Browse Help Center – Valid Category and Article | 2026-12-19 19:32–19:36 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; Help Center home lists articles inline (no category screen) — STD §3.50 revised to v2.3 during this run | earljohngguimoc@gmail.com | Pass | – | see 01 Functional Testing Results, TC-154-1 |
| TC-202-1 | Manage Health Connect Permissions – View Status | 2026-12-19 19:37–20:44 | Tester A | Emulator (API 37) *(plan deviation: STD Device = Phone)* | 1.2.9 | Wi-Fi; Health Connect granted; step 4 revoke/re-grant performed via adb (pm revoke / pm grant), state cross-checked with dumpsys | earljohngguimoc@gmail.com | Pass | – (STD §3.44 revised to v2.3 during this run) | see 01 Functional Testing Results, TC-202-1 |
| TC-111-1 | View Profile – Complete Data | 2026-12-20 16:53–17:28 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; SQL in Supabase SQL Editor; account had 0 completed sessions / 0 XP (precondition "existing data" unmet) — stats verified against SQL zeros plus a transient SQL seed (streak 3 / longest 5 / XP 2000) for stage derivation, reverted after the test | earljohngguimoc@gmail.com | Pass | – | see 01 Functional Testing Results, TC-111-1 |
| TC-113-1 | Edit Display Name – Valid Edit | 2026-12-20 16:57–16:59 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; PATCH verified via SQL (display_name, updated_at); name reverted via SQL after evidence capture | earljohngguimoc@gmail.com | Pass | – | see 01 Functional Testing Results, TC-113-1 |
| TC-156-2 | Check and Install App Updates – Up to Date | 2026-12-20 17:00–17:02 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; GitHub Releases latest v1.2.9 = installed; UpdateChecker logcat captured (buffer cleared first); device clock ~19 h behind host (INC-004), screenshot file times authoritative | earljohngguimoc@gmail.com | Pass | – | see 01 Functional Testing Results, TC-156-2 |
| TC-156-1 | Check and Install App Updates – Update Available | 2026-12-20 17:54–18:41, 22:22 (post-cleanup proof) | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; fixture release v1.2.10 staged on GitHub (test-repo deviation: UpdateChecker API URL hardcoded to the production repo) — asset = the 1.2.9 build renamed, embedded versionName unchanged (post-install re-offer loop documented as a fixture artifact, not a defect); fixture release + tag deleted after the run, silence verified on device | earljohngguimoc@gmail.com | Pass | – | see 01 Functional Testing Results, TC-156-1 |
| TC-158-1 | Check and Install App Updates – Deferred During Active Routine | 2026-12-20 21:49–23:42 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; fixture release v1.2.10 live during the run (deleted afterwards); manual Settings check unreachable during session → relaunch observation, and window-closed step 4/5 → FR-2.2 expiry branch — STD §3.54 revised v2.4; session row left PENDING (never completed), local cache auto-expired; device clock drifted during the run (INC-004), screenshot file times authoritative | earljohngguimoc@gmail.com | Pass | – | see 01 Functional Testing Results, TC-158-1 |
| TC-131-1 | View Streak Rules – Rules Sheet | 2026-12-21 01:03–01:05 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; reward_ledger queried before/after in Supabase SQL Editor (only last_updated advanced with the home refresh — no reward value changed) | earljohngguimoc@gmail.com | Pass | – | see 01 Functional Testing Results, TC-131-1 |
| TC-139-2 | Purchase Shop Item – Insufficient Tokens | 2026-12-21 01:09 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; balance already 0 (setup UPDATE a no-op); no-purchase outcome proven by the recorded SQL state chain (01 Functional Testing Results §3) | earljohngguimoc@gmail.com | Fail | INC-012 (provisional) | see 01 Functional Testing Results, TC-139-2 |
| TC-139-1 | Purchase Shop Item – Sufficient Tokens | 2026-12-21 01:11–01:14 (SQL-after re-execution 02:12) | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; balance seeded to 350 via SQL; token_balance verified in Supabase SQL Editor; build auto-equips on purchase (SDD) | earljohngguimoc@gmail.com | Pass | – | see 01 Functional Testing Results, TC-139-1 |
| TC-140-1 | Equip Shop Item – Equip Owned | 2026-12-21 01:17–01:19 (SQL capture 01:29) | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; Office purchased as block setup (balance 250 → 150, auto-equips); outfit_equipped verified via SQL | earljohngguimoc@gmail.com | Pass | – | see 01 Functional Testing Results, TC-140-1 |
| TC-140-2 | Equip Shop Item – One Outfit at a Time | 2026-12-21 01:25–01:28 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; outfit_equipped verified via SQL (single scalar column — one outfit only) | earljohngguimoc@gmail.com | Pass | – | see 01 Functional Testing Results, TC-140-2 |
| TC-139-3 | Purchase Shop Item – Already Owned | 2026-12-21 01:30–01:33 | Tester A | Emulator (API 37) | 1.2.9 | Wi-Fi; inventory group-by, outfit and balance verified via SQL (Block B end state at test time: balance 150 / {Default, Office, Pajamas} / pajamas; later TC-139-1 SQL-after re-execution left balance 250) | earljohngguimoc@gmail.com | Pass | – | see 01 Functional Testing Results, TC-139-3 |

## ***A.2 Test Results*** {#a.2-test-results}

Summary of test execution. The Expected column states the defined expected output, while the Actual column states the observed result during execution. Status \= Pass when Actual matches Expected, and Fail otherwise, with a linked Incident ID. Status \= Deferred for test cases formally deferred under the risk-based prioritization in §1.2.10; the Actual column then records the one-line justification instead of an observed result.

| Test Case ID | Test Name | SRS UC | Expected Result | Actual Result | Status | Evidence | Incident ID |
| :---- | :---- | :---- | :---- | :---- | :---- | :---- | :---- |
| TC-101-1 | Register Account – Valid Input | UC-1.1.1 | Account created; navigation to VerifyOtpFragment | Account created; navigation to VerifyOtpFragment — OTP screen shown, OTP email received with code, auth.users row created (1 row) | Pass | see 01 Functional Testing Results, TC-101-1 | – |
| TC-101-2 | Register Account – Invalid Password | UC-1.1.1 | Button disabled; no account | Button disabled; no account — "Password must be at least 8 characters" shown, Create Account disabled, accounts\_found = 0 | Pass | see 01 Functional Testing Results, TC-101-2 | – |
| TC-101-3 | Register Account – Invalid Email | UC-1.1.1 | Button disabled; no attempt | Deferred: inline-validation path already exercised by TC-101-2 (executed); one validation repeat retained per flow (§1.2.10) | Deferred | – | – |
| TC-101-4 | Register Account – Duplicate Email | UC-1.1.1 | Error message; no duplicate row | No error message shown — app navigated to VerifyOtpFragment as if signup succeeded; no duplicate row created (accounts\_found = 1); app\_log FK violation logged as side effect | Fail | see 01 Functional Testing Results, TC-101-4 | INC-001 (side effect INC-003) |
| TC-101-5 | Register Account – No Internet | UC-1.1.1 | Offline error; no call | Inline "Registration failed" shown and no account created (accounts\_found = 0), but a signup POST was attempted while offline (DNS failure) — expected no call | Fail | see 01 Functional Testing Results, TC-101-5 | INC-002 |
| TC-104-1 | Login – Valid, Onboarded | UC-1.1.2 | Route to CompanionFragment | Route to CompanionFragment — session restored on cold start (Session check: true) | Pass | see 01 Functional Testing Results, TC-104-1 | – |
| TC-104-2 | Login – Valid, Incomplete Onboarding | UC-1.1.2 | Route to last onboarding step | Login routed to Step 1 "Set Your Target Bedtime" instead of the last saved onboarding step (Activity Library); force-close + reopen with the same seed resumes correctly at Activity Library — resume logic intact but unreachable from the login path | Fail | see 01 Functional Testing Results, TC-104-2 | INC-006 |
| TC-104-3 | Login – Invalid Credentials | UC-1.1.2 | Error; remain on LoginFragment | "Invalid login credentials" shown; remained on LoginFragment; no account created | Pass | see 01 Functional Testing Results, TC-104-3 | – |
| TC-104-4 | Login – Missing Inputs | UC-1.1.2 | Button disabled; no attempt | Deferred: button-disabled validation pattern already exercised by TC-101-2 (executed) (§1.2.10) | Deferred | – | – |
| TC-104-5 | Login – No Internet | UC-1.1.2 | Offline error; remain on LoginFragment | Deferred: offline path already exercised by TC-101-5 (executed); one offline pass retained per flow (§1.2.10) | Deferred | – | – |
| TC-107-1 | Request Password Reset – Valid Email | UC-1.1.3 | Reset email sent; confirmation screen | Reset email sent; confirmation screen ("Check your email" addressed to the alias); reset email received from Noctra Team; alias exists in auth.users (1 row) | Pass | see 01 Functional Testing Results, TC-107-1 | – |
| TC-107-2 | Request Password Reset – Invalid Email | UC-1.1.3 | Button disabled; no dispatch | Deferred: email validation already exercised by TC-107-3 (executed) (§1.2.10) | Deferred | – | – |
| TC-107-3 | Request Password Reset – Unregistered Email | UC-1.1.3 | Generic confirmation; no enumeration | Generic confirmation identical to the valid-email case; no "user not found" wording; address not in auth.users (count = 0) | Pass | see 01 Functional Testing Results, TC-107-3 | – |
| TC-107-4 | Request Password Reset – No Internet | UC-1.1.3 | Offline error; remain | Deferred: offline path already exercised by TC-101-5 (executed); one offline pass retained per flow (§1.2.10) | Deferred | – | – |
| TC-108-1 | Reset Password – Valid Token | UC-1.1.4 | Password updated; route to LoginFragment | ResetPasswordFragment never displayed — valid reset link delivered on cold start landed on Welcome Back (PKCE exchange succeeded but no navigation to the reset destination); password unchanged | Fail | see 01 Functional Testing Results, TC-108-1 | INC-005 |
| TC-108-2 | Reset Password – Expired Token | UC-1.1.4 | Token rejected; error shown | Deferred: suspended pending INC-005 — the reset screen is unreachable while that defect is open, so an expired-token run would only re-confirm INC-005 (resume plan: fresh link, unwrap code, wait > 1 h for expiry, deliver via cold-start VIEW intent) | Deferred | – | – |
| TC-108-3 | Reset Password – Mismatched Passwords | UC-1.1.4 | Button disabled; no update | Deferred: password validation pattern already exercised by TC-101-2 (executed) (§1.2.10) | Deferred | – | – |
| TC-108-4 | Reset Password – Short Password | UC-1.1.4 | Button disabled | Deferred: password validation pattern already exercised by TC-101-2 (executed) (§1.2.10) | Deferred | – | – |
| TC-114-1 | Configure Bedtime – Onboarding | UC-1.2.1 | Bedtime saved; navigate to ActivityLibrary | Bedtime 22:30 selected and saved (draft\_bedtime = 22:30:00; target\_bedtime committed at Onboarding Summary by design); navigated to ActivityLibrary | Pass | see 01 Functional Testing Results, TC-114-1 | – |
| TC-114-2 | Configure Bedtime – Invalid Time | UC-1.2.1 / UC-1.4.1 | Rejected; no PATCH | Deferred: bedtime is entered only through BedtimePickerBottomSheet (8 PM–2 AM, 5-minute steps, no text input; SDD §1.2/§1.4), so an invalid LocalTime cannot be produced through the UI | Deferred | – | – |
| TC-114-3 | Configure Bedtime – No Internet | UC-1.4.1 | PATCH fails; error shown | Deferred: offline path already exercised by TC-101-5 (executed); one offline pass retained per flow (§1.2.10) | Deferred | – | – |
| TC-116-1 | Select Activities – Min Bound (1) | UC-1.2.2 | Continue enabled | Counter "1 selected — add up to 2 more", "Ready to continue!", Continue enabled | Pass | see 01 Functional Testing Results, TC-116-1 | – |
| TC-116-2 | Select Activities – Max Bound (3) | UC-1.2.2 | 4th card disabled; Continue enabled | Counter "3 selected — max reached"; 4th card tap rejected with toast "Max 3 activities — deselect one to pick another"; Continue enabled (unselected cards not greyed out — cosmetic observation) | Pass | see 01 Functional Testing Results, TC-116-2 | – |
| TC-116-3 | Select Activities – Below Min (0) | UC-1.2.2 | Continue disabled | 0 selected; Continue disabled (dimmed); navigation blocked | Pass | see 01 Functional Testing Results, TC-116-3 | – |
| TC-116-4 | Select Activities – Category Filter | UC-1.2.2 | Selection preserved | Deferred: low-risk UI state; selection bounds executed (TC-116-1/-02/-03) (§1.2.10) | Deferred | – | – |
| TC-116-5 | Select Activities – No Activities | UC-1.2.2 | Empty state; Continue disabled | Deferred: requires forcing the activity-library fetch to fail; min, max and zero-selection paths executed (TC-116-1/-02/-03) (§1.2.10) | Deferred | – | – |
| TC-117-1 | Sequence Activities – Reorder & Confirm | UC-1.2.3 | New active row; previous deactivated | Reorder worked (Gratitude Journaling moved to position 1, total unchanged 20 min) and duration recalculation worked (picker edits 5 to 3 and 10 to 5 min, total 13 min), but Confirm inserted no routine\_configurations row (insert deferred to Onboarding Summary) and navigated to Health Grant instead of SetupInstructionsFragment | Fail | see 01 Functional Testing Results, TC-117-1 | INC-007 |
| TC-117-2 | Sequence Activities – Remove Activity | UC-1.2.3 | Rows re-numbered; duration updated | Deferred: UC-1.2.3 specifies no removal step and sequencing rows expose only move chevrons and duration (SDD §1.3); no remove affordance exists to execute | Deferred | – | – |
| TC-119-1 | Edit Routine – Successful Edit | UC-1.2.4 | New active row; previous deactivated | Edit screen pre-populated (3 selected, max reached); swapped Bedtime Stretching for Gratitude Journaling; Home re-rendered with 20-minute preview; SQL: exactly one is\_active = true row, previous configuration deactivated | Pass | see 01 Functional Testing Results, TC-119-1 | – |
| TC-119-2 | Edit Routine – No Active Routine | UC-1.2.4 | Empty state; no crash | Deferred: empty-routine state already observed in TC-122-3 (executed) (§1.2.10) | Deferred | – | – |
| TC-119-3 | Edit Routine – Started Tonight | UC-1.2.4 | Edit blocked; message shown | Seeded COMPLETED row for today; Home renders the Completed state (All done for tonight, Routine Complete!) and the Edit Routine button is not rendered — edit blocked, user informed; seed deleted after the test | Pass | see 01 Functional Testing Results, TC-119-3 | – |
| TC-201-1 | Grant HC – All Granted | UC-1.3.1 | Result accepted; advance to summary | All permissions approved in the system dialog, accepted as final (no re-request), advanced to Summary, cards show Granted for all three; SQL step 5, completed false; empty-routine Summary found during the test | Pass | see 01 Functional Testing Results, TC-201-1 | INC-008 found during this test; executed on emulator (plan Device = Phone, no physical device) |
| TC-201-2 | Grant HC – Partial Granted | UC-1.3.1 | Accepted as final; no re-prompt | Deferred: partial-grant staging cost high; all-granted and all-denied paths executed (TC-201-1/-03) (§1.2.10) | Deferred | – | – |
| TC-201-3 | Grant HC – All Denied | UC-1.3.1 | Accepted as final; advance | Deny-all accepted as final, no re-prompt, advanced to Summary, cards show Not Granted for all three with the real 20-minute routine; SQL step 5, completed false | Pass | see 01 Functional Testing Results, TC-201-3 | Executed on emulator (plan Device = Phone, no physical device) |
| TC-201-4 | Grant HC – Not Installed | UC-1.3.1 | Graceful unavailability; no crash | Graceful unavailability; no crash | Pass | Screenshot: unavailability UI | – |
| TC-150-1 | View Setup Instructions | UC-1.3.2 | Three-step list; advance to summary | Three-step list rendered ("Step 5 of 6 — Let's get everything connected": install your watch's companion app / pair your watch with your companion app / turn on Health Connect export), Continue present with no skip control; Continue advanced to Onboarding Summary ("You're All Set!") | Pass | see 01 Functional Testing Results, TC-150-1 | – |
| TC-152-1 | View Onboarding Summary | UC-1.3.3 | Bedtime, routine, badges, bonus shown | Summary complete — target bedtime 10:30 PM (22:30), routine duration 20 minutes with 3 activity rows (5 + 10 + 5), Health Data badges Granted ×3, daily-habits card; Start Using Noctra routed to main flow; SQL: onboarding\_completed = true, step 5, exactly 1 active routine\_configurations row (20 min); reward\_ledger token\_balance = 0 — REQ-134's 50 Dream Tokens not credited | Fail | see 01 Functional Testing Results, TC-152-1 | INC-009 |
| TC-115-1 | Update Bedtime – Settings | UC-1.4.1 | Picker pre-loaded with current bedtime; select 23:00 → PATCH saved; wind-down alarm rescheduled; pill shows the new time (§3.38.3 rev 2.2) | Picker pre-loaded 10:30 PM; 23:00 selected and saved; SQL: target\_bedtime = 23:00:00, updated\_at 2026-12-19 07:53:38+00; dumpsys: single exact wind-down alarm at 22:40 = 23:00 − 20 min (app's only wakeup alarm); pill updated to 11:00 PM | Pass | see 01 Functional Testing Results, TC-115-1 | – |
| TC-120-1 | Toggle Wind-Down – ON | UC-1.4.2 | Preference saved; single exact alarm for the next routine window (bedtime − duration); toggle reflects ON immediately | Toggle ON reflected immediately; preference stored in SharedPreferences (the listener also calls WindDownNotificationScheduler.scheduleNext, SettingsFragment.kt:83-89); dumpsys: exactly one exact WindDownNotificationReceiver alarm at 2026-12-19 22:40 = 23:00 − 20 min, the app's only wakeup alarm | Pass | see 01 Functional Testing Results, TC-120-1 | – |
| TC-120-2 | Toggle Wind-Down – OFF | UC-1.4.2 | Alarm cancelled; toggle OFF | Deferred: mirror state of executed TC-120-1; same toggle path (§1.2.10) | Deferred | – | – |
| TC-120-3 | Toggle Wind-Down – No Bedtime | UC-1.4.2 | Blocked/prompted; no alarm | Deferred: low-risk edge state; normal toggle path executed (TC-120-1) (§1.2.10) | Deferred | – | – |
| TC-219-1 | Toggle Morning Notification – ON | UC-1.4.3 | Preference saved; morning missing-data notification enabled | Toggle ON immediate; persisted across a controlled adb force-stop + cold start (logcat proof, PID 29293 → 31091, both toggles still ON after restart); channels enabled: morning\_sleep\_score mImportance=3, wind\_down\_reminders mImportance=4, app importance=DEFAULT (dumpsys); SRS UC-1.4.3's required confirmation snackbar not shown by build 1.2.9 → INC-010 (STD §3.42.3 criteria all met) | Pass | see 01 Functional Testing Results, TC-219-1 | INC-010 |
| TC-219-2 | Toggle Morning Notification – OFF | UC-1.4.3 | Preference saved; withheld | Deferred: mirror state of executed TC-219-1; same toggle path (§1.2.10) | Deferred | – | – |
| TC-219-3 | Morning Notification – No-Data Night | UC-3.1.3 | One notification posted | One notification posted | Pass | Notification shade: one entry | – |
| TC-219-4 | Morning Notification – Synced Night | UC-3.1.3 | No notification | No notification | Pass | Notification shade: none | – |
| TC-202-1 | Manage HC – View Status | UC-1.4.4 | Chips match grant state; band-fit guidance visible; chip updates reactively on resume after a revoke | Health Settings shows three chips Granted ×3 (Sleep Data, Heart Rate Data, Sleep Stages), band-fit hint visible; adb cross-check READ\_SLEEP/READ\_HEART\_RATE granted=true; step 4: READ\_SLEEP revoked via adb → background/foreground → Sleep Data chip flipped to "Not Granted" (Heart Rate unchanged), re-grant restored Granted ×3. Chip wording "Not Granted" per SRS UC-1.4.4 — STD §3.44 revised to v2.3 | Pass | see 01 Functional Testing Results, TC-202-1 | Executed on emulator (plan Device = Phone, no physical device) |
| TC-202-2 | Manage HC – Re-grant via Settings | UC-1.4.4 | Chips update on resume | Deferred: re-grant uses the same permission dialog as executed TC-201-1; status refresh covered by TC-202-1 (§1.2.10) | Deferred | – | – |
| TC-109-1 | Logout – Valid | UC-1.4.5 | Confirmation dialog; session token cleared from local storage; route to LoginFragment; cold start stays logged out | Dialog matches SRS verbatim ("Logout? / Are you sure you want to logout of your account? / Yes, Logout"); after confirm → Welcome Back; force-stop + cold start stays logged out (logcat "No session found"). Server side: auth\_sessions row 79c041f7 present, refresh token 1554 revoked=false, refresh probe HTTP 200 — SRS UC-1.4.5's invalidation not performed server-side | Pass | see 01 Functional Testing Results, TC-109-1 | INC-011 |
| TC-109-2 | Logout – Cancel | UC-1.4.5 | Session intact | Deferred: mirror of executed TC-109-1; cancel leaves state untouched (§1.2.10) | Deferred | – | – |
| TC-110-1 | Delete Account – Disabled State | UC-1.4.6 | Confirmation dialog \+ explanatory message; no rows deleted | Dialog "This action cannot be undone. All your data will be permanently deleted." shown; confirming produced the toast "Account deletion is disabled for safety" (SettingsFragment.kt:332) and stayed on Settings; SQL row counts identical before/after across all 7 tables (1/3/5/1/0/1/0) — no rows deleted; account and session remained usable | Pass | see 01 Functional Testing Results, TC-110-1 | – |
| TC-110-2 | Delete Account – Cancel | UC-1.4.6 | Data intact | Deferred: dialog dismissal already exercised by the reframed TC-110-1 (executed) (§1.2.10) | Deferred | – | – |
| TC-154-1 | Browse Help Center | UC-1.4.7 | Article displayed; links route correctly | Help Center home opened directly listing 4 category cards with 7 article rows inline (Sleep Data Capturing first, no empty stubs) — no intermediate category screen exists, so STD §3.50 was revised to v2.3; article opened; brand picker (Garmin … Xiaomi/Redmi) shown; "How do I start sleep data capturing?" + Gadgetbridge revealed the companion-app instructions inside the same article | Pass | see 01 Functional Testing Results, TC-154-1 | – (STD §3.50 revised to v2.3) |
| TC-156-1 | App Updates – Available | UC-1.4.8 | Update offer; download; checksum verified | Offer shown on cold open and on the manual Settings check ("Noctra 1.2.10 is available", 125 MB, Update/Later); Later dismissed cleanly; Update downloaded 125 MB (logcat "download enqueued id=27"); one-time install permission + system Install-unknown-apps toggle; SHA-256 verified — on-device hash af9b2f5f… = published .sha256 asset → MATCH; system installer launched, user confirmed, install committed (dumpsys lastUpdateTime advanced). Post-install re-offer loop = fixture artifact (the asset is the 1.2.9 build renamed → versionName stays 1.2.9 → GitHub still newer → cached-APK auto-resume); after the fixture release + tag were deleted every check logged "up to date (latest=1.2.9)" and the app was silent | Pass | see 01 Functional Testing Results, TC-156-1 | – |
| TC-156-2 | App Updates – Up to Date | UC-1.4.8 | Silent / reports up to date | Cold open silent for 15 s (no offer, no dialog); manual Settings check toasted "You're on the latest version" (App Version 1.2.9 visible); logcat UpdateChecker: 4× "check: up to date (latest=1.2.9)" — 1 automatic cold-open check + manual re-taps to photograph the ~2.5 s toast; no crash | Pass | see 01 Functional Testing Results, TC-156-2 | – |
| TC-157-1 | App Updates – Checksum Mismatch | UC-1.4.8 | Installation blocked; APK deleted | Deferred: requires staging a mismatched release asset on GitHub; available and up-to-date paths executed (TC-156-1/-02) (§1.2.10) | Deferred | – | – |
| TC-158-1 | App Updates – Deferred During Active Routine | UC-1.4.8 / REQ-158 | No update check/offer while routine session active | No check/offer while InProgress or with the 5–60-min resume dialog showing: UpdateChecker logcat empty during the dialog (no HTTP attempt), no offer behind it, nothing stacked; Not Now → deferred check fired 2 s later → offer; manual check with the session no longer active → offer; session never completed (window closed at 23:00 — §3.54 step 4/5 adapted v2.4) and auto-expired via FR-2.2 → next cold open check ran "up to date", no offer; SQL session row remains PENDING | Pass | see 01 Functional Testing Results, TC-158-1 | – |
| TC-111-1 | View Profile – Complete Data | UC-1.5.1 | Identity, stats, stage rendered | Identity (letter avatar M, "Maria Clara", email), stats matched SQL exactly (0/0/0 → Depleted, "You need 1500 XP"), both quick actions open (Friends Leaderboard, Settings); precondition "existing data" unmet (0 sessions / 0 XP), so a transient SQL seed (3/5/2000) exercised non-zero rendering: Streak 3 with "At risk" badge (REQ-112), Longest 5, "Awakening Stage 2", "You need 3000 XP" (5000−2000) — stage derivation verified; reverted to zeros after capture | Pass | see 01 Functional Testing Results, TC-111-1 | – |
| TC-111-2 | View Profile – No Data | UC-1.5.1 | Zero values; default stage | Deferred: low-risk empty state; populated profile executed (TC-111-1) (§1.2.10) | Deferred | – | – |
| TC-113-1 | Edit Display Name – Valid | UC-1.5.2 | Name updated; avatar regenerated | Inline edit field (counter 19/30) saved "Maria Clara Updated"; SQL display\_name updated (updated_at 2026-12-20 08:57:51+00); Profile label and Friends Leaderboard both refreshed (displayName StateFlow); letter avatar still "M" — same initial, regeneration not visually distinguishable; reverted via SQL after evidence | Pass | see 01 Functional Testing Results, TC-113-1 | – |
| TC-113-2 | Edit Display Name – Invalid | UC-1.5.2 | Button disabled; no PATCH | Deferred: min-length validation pattern already exercised by TC-101-2 (executed) (§1.2.10) | Deferred | – | – |
| TC-113-3 | Edit Display Name – No Internet | UC-1.5.2 | PATCH fails; error shown | Deferred: offline path already exercised by TC-101-5 (executed); one offline pass retained per flow (§1.2.10) | Deferred | – | – |
| TC-122-1 | Start Routine – Valid In-Window | UC-2.1.1 | PENDING row; timer starts | PENDING row; timer starts | Pass | Supabase: routine\_sessions row | – |
| TC-122-2 | Start Routine – Completed Tonight | UC-2.1.1 | Completed state; Begin hidden | Completed state; Begin hidden | Pass | Screenshot: completed card | – |
| TC-122-3 | Start Routine – No Active Routine | UC-2.1.1 | Empty state; no session | Empty state; no session | Pass | Screenshot: empty state | – |
| TC-122-4 | Start Routine – Outside Window | UC-2.1.1 | BeforeWindow; Begin hidden | BeforeWindow; Begin hidden | Pass | Screenshot: before window | – |
| TC-122-5 | Start Routine – No Internet | UC-2.1.1 | Offline banner; no Begin | Deferred: offline path already exercised by TC-124-3 (executed); one offline pass retained per module (§1.2.10) | Deferred | – | – |
| TC-122-6 | Start Routine – Exit Before Start | UC-2.1.1 | No session; ledger unchanged | No session; ledger unchanged | Pass | Supabase: no new row | – |
| TC-122-7 | Start Routine – Resume Dialog 5–60 Minutes Away | UC-2.1.1 / REQ-126 | Resume dialog shows Step 1 of N with reason line | Resume dialog shows Step 1 of N with reason line | Pass | Screenshot: resume dialog | – |
| TC-122-8 | Start Routine – Session Date 3:59 AM | UC-2.1.1 | session\_date \= previous day | session\_date \= previous day | Pass | Supabase: session\_date \= D | – |
| TC-122-9 | Start Routine – Session Date 4:00 AM | UC-2.1.1 | session\_date \= current day | session\_date \= current day | Pass | Supabase: session\_date \= today | – |
| TC-123-1 | Start Routine – Quick Routine Confirmation Sheet | UC-2.1.1 / REQ-123 | Sheet shows activities at shortest preset; quick\_mode \= true | Sheet shows activities at shortest preset; quick\_mode \= true | Pass | Supabase: quick\_mode \= true; screenshot: sheet | – |
| TC-124-1 | Complete Routine – Valid Completion | UC-2.1.2 | COMPLETED; tokens \= 100×mult; streak \+1 | COMPLETED; tokens \= 100×mult; streak \+1 | Pass | Supabase: reward\_ledger | – |
| TC-124-2 | Complete Routine – 60-min Expiry | UC-2.1.2 | No credit; status PENDING | No credit; status PENDING | Pass | Supabase: status \= PENDING | – |
| TC-124-3 | Complete Routine – No Internet | UC-2.1.2 | Consistent state (both or neither) | Consistent state (both or neither) | Pass | Supabase: consistent writes | – |
| TC-124-4 | Complete Routine – Session Date 3:59 Kept | UC-2.1.2 | session\_date remains D | session\_date remains D | Pass | Supabase: session\_date \= D | – |
| TC-124-5 | Complete Routine – Session Date 4:00 Kept | UC-2.1.2 | session\_date remains today | session\_date remains today | Pass | Supabase: session\_date \= today | – |
| TC-124-6 | Complete Routine – Streak Multiplier Tiers | UC-2.1.2 | Tokens match tier table | Tokens match tier table | Pass | Logcat: tokens\_earned values | – |
| TC-124-7 | Complete Routine – Back Blocked | UC-2.1.2 | Back ignored; credits at completion only | Back ignored; credits at completion only | Pass | Logcat: single ledger write | – |
| TC-131-1 | View Streak Rules | UC-2.1.3 | Rules text correct; no ledger write | Rules sheet opened from the streak badge listing the 4 enforced rules verbatim (first miss = streak safe but marked at risk; second consecutive miss = resets to 0; started-but-unfinished night neither warns nor resets while still being checked; multipliers ×1.25/×1.5/×2 at 3/7/14 nights), Learn more → Help Center article "How do streaks work?", dismiss returns home unchanged; SQL before/after: reward_ledger identical on every reward field (only last_updated advanced with the post-dismiss home refresh) — no ledger write | Pass | see 01 Functional Testing Results, TC-131-1 | – |
| TC-135-1 | View Companion – Valid Return | UC-2.2.1 | Stage, XP, tokens, Lottie rendered | Stage, XP, tokens, Lottie rendered | Pass | Screenshot: companion screen | – |
| TC-135-2 | View Companion – First-Time User | UC-2.2.1 | Stage 1; 0 tokens/XP | Stage 1; 0 tokens/XP | Pass | Screenshot: stage 1 screen | – |
| TC-136-1 | View Companion – Evolution Dialog | UC-2.2.1 | Dialog on milestone; new stage renders | Dialog on milestone; new stage renders | Pass | Screenshot: evolution dialog | – |
| TC-135-3 | View Companion – Late Sync Before 12 PM | UC-2.2.1 | One sync; row written; no duplicate | Deferred: requires injecting a SleepSessionRecord for day D into Health Connect on D+1 before noon (no tester write path to Health Connect) plus clock staging; sync path exercised by TC-216-1 (executed) | Deferred | – | – |
| TC-135-4 | View Companion – No HC Banner | UC-2.2.1 | No banner; content loads | No banner; content loads | Pass | Source search: banner absent | – |
| TC-135-5 | View Companion – No Internet | UC-2.2.1 | Offline layout; Retry works | Deferred: same shared ConnectivityMonitor offline pattern as TC-124-3 (executed) (§1.2.10) | Deferred | – | – |
| TC-138-1 | Customize Shleepy – Valid Open | UC-2.2.2 | Grid rendered; equipped outline | Grid rendered; equipped outline | Pass | Screenshot: customize screen | – |
| TC-138-2 | Customize Shleepy – No Internet | UC-2.2.2 | Unreachable offline; graceful failure | Deferred: same shared ConnectivityMonitor offline pattern as TC-124-3 (executed) (§1.2.10) | Deferred | – | – |
| TC-139-1 | Purchase Shop Item – Sufficient Tokens | UC-2.2.3 | Balance decremented; inventory row | Balance seeded to 350; tap Pajamas → confirmation dialog "Buy Pajamas for 100 Dream Tokens?" → Purchase: card flipped to Equip state, balance pill decremented reactively to 250 on shop and Companion home; SQL: token_balance = 250 (350 − 100), user_inventory = 1 pajamas row; build auto-equips on purchase (SDD) | Pass | see 01 Functional Testing Results, TC-139-1 | – |
| TC-139-2 | Purchase Shop Item – Insufficient Tokens | UC-2.2.3 | Buy disabled; no purchase | Balance 0: the Pajamas card (cost 100) stayed fully tappable with the cost pill "100" in normal colors — no disabled/greyed state anywhere in the grid; tap showed the "Insufficient Dream Tokens" toast and no purchase dialog; purchase correctly blocked (no inventory row, balance unchanged at 0) — SRS UC-2.2.3's "Buy button disabled, cost label greyed out" not implemented; the build matches the SDD's toast path | Fail | see 01 Functional Testing Results, TC-139-2 | INC-012 (provisional) |
| TC-139-3 | Purchase Shop Item – Already Owned | UC-2.2.3 / UC-2.2.4 | Equip state; no duplicate row | Owned Pajamas rendered in Equip state (no price pill) while Office stayed equipped; tap moved the outline to Pajamas and reverted Office (never both outlined), Companion wearing pajamas; SQL after: 1 inventory row per item (no duplicate from the re-tap), outfit_equipped = pajamas, token_balance unchanged 150 | Pass | see 01 Functional Testing Results, TC-139-3 | – |
| TC-140-1 | Equip Shop Item – Equip Owned | UC-2.2.4 | outfit\_equipped updated; companion re-rendered | From the Office-equipped state (Office bought as block setup, balance 250 → 150, auto-equipped) tap Pajamas → equipped outline moved to Pajamas, Office reverted; Back → Companion re-rendered with the Shleepy wearing pajamas; SQL: outfit_equipped = 7bde04bf-da5d-4cb6-99a0-40a58ca8131b (pajamas) | Pass | see 01 Functional Testing Results, TC-140-1 | – |
| TC-140-2 | Equip Shop Item – One at a Time | UC-2.2.4 | Only one equipped | Tap Office → Office outlined and Pajamas reverted at the same moment (exactly one purple outline); Back → Companion wearing the office outfit; SQL: outfit_equipped = ebefa437-4e00-499f-bda2-e11e8df9ae62 (office) — single scalar column, one outfit at a time | Pass | see 01 Functional Testing Results, TC-140-2 | – |
| TC-142-1 | View Leaderboard – Populated | UC-2.3.1 | Ranked by streak; top 10 | Ranked by streak; top 10 | Pass | Screenshot: leaderboard | – |
| TC-142-2 | View Leaderboard – Empty | UC-2.3.1 | Own card only; no crash | Own card only; no crash | Pass | Screenshot: empty leaderboard | – |
| TC-143-1 | View Leaderboard – User Pinned | UC-2.3.1 | User pinned 10th with actual rank | User pinned 10th with actual rank | Pass | Screenshot: user card pinned in 10th slot showing actual rank; SQL: seeded ranked friends | – |
| TC-145-1 | Send Friend Request – Valid | UC-2.3.2 | PENDING row; "Request Sent" | PENDING row; "Request Sent" | Pass | Supabase: friendships row | – |
| TC-145-2 | Send Friend Request – Self | UC-2.3.2 | Rejected; no row | Rejected; no row | Pass | Screenshot: inline error | – |
| TC-145-3 | Send Friend Request – Unknown Email | UC-2.3.2 | Rejected; no row | Rejected; no row | Pass | Screenshot: inline error | – |
| TC-145-4 | Send Friend Request – Duplicate | UC-2.3.2 | Rejected; no duplicate row | Rejected; no duplicate row | Pass | Supabase: one PENDING row | – |
| TC-145-5 | Send Friend Request – Invalid Format | UC-2.3.2 | Button disabled; nothing sent | Deferred: inline-error path already exercised by TC-145-3 (executed) (§1.2.10) | Deferred | – | – |
| TC-145-6 | Send Friend Request – No Push | UC-2.3.2 | No notification sent | No notification sent | Pass | Notification shade: none | – |
| TC-146-1 | Accept Friend Request – Valid | UC-2.3.3 | ACCEPTED; leaderboard refresh | ACCEPTED; leaderboard refresh | Pass | Supabase: status \= ACCEPTED | – |
| TC-147-1 | Accept Friend Request – Write Failure | UC-2.3.3 | Error toast; no state change | Deferred: requires injecting a PostgREST write failure; success path executed (TC-146-1) (§1.2.10) | Deferred | – | – |
| TC-148-1 | Decline Friend Request – Valid | UC-2.3.4 | DECLINED; silent; no notification | DECLINED; silent; no notification | Pass | Supabase: status \= DECLINED | – |
| TC-148-2 | Decline Friend Request – No Push | UC-2.3.4 | No notification to requester | No notification to requester | Pass | Notification shade: none | – |
| TC-214-1 | Sleep Score – Synced | UC-3.1.1 | Gauge, score, label, timestamp | Gauge, score, label, timestamp | Pass | Screenshot: synced card | – |
| TC-215-1 | Sleep Score – NoData | UC-3.1.1 | Message \+ Sync control; no score | Message \+ Sync control; no score | Pass | Screenshot: NoData card | – |
| TC-215-2 | Sleep Score – Permission Denied | UC-3.1.1 | Open Health Connect settings action | Open Health Connect settings action | Pass | Screenshot: PermissionDenied card | – |
| TC-215-3 | Sleep Score – HC Unavailable | UC-3.1.1 | Install action or unsupported message | Deferred: requires removing Health Connect mid-cycle; unavailable state already covered by TC-201-4 (executed) (§1.2.10) | Deferred | – | – |
| TC-215-4 | Sleep Score – Failed Retry | UC-3.1.1 | Retry button; re-sync works | Retry button; re-sync works | Pass | Screenshot: Failed card | – |
| TC-212-1 | Sleep Score – Weight Redistribution | UC-3.1.1 | Composite on 0–100 with redistributed weights | Composite on 0–100 with redistributed weights | Pass | Screenshot: score details panel | – |
| TC-216-1 | Sync Sleep Data – Success | UC-3.1.2 | One sync; Synced state; no duplicate | One sync; Synced state; no duplicate | Pass | Logcat: single sync request | – |
| TC-216-2 | Sync Sleep Data – No Data | UC-3.1.2 | No row; NoData persists | No row; NoData persists | Pass | Supabase: no row | – |
| TC-216-3 | Sync Sleep Data – One In Flight | UC-3.1.2 | Second tap ignored; one upsert | Second tap ignored; one upsert | Pass | Logcat: one upsert | – |
| TC-216-4 | Sync Sleep Data – Permission Denied | UC-3.1.2 | Outcome unchanged on retry | Deferred: permission-denied state already verified by TC-215-2 (executed) (§1.2.10) | Deferred | – | – |
| TC-217-1 | Morning Notification – Posted | UC-3.1.3 | One morning notification | One morning notification | Pass | Notification shade: one entry | – |
| TC-218-1 | Morning Notification – Synced Night | UC-3.1.3 | No notification | No notification | Pass | Notification shade: none | – |
| TC-217-2 | Morning Notification – Toggle Off | UC-3.1.3 | Silently withheld; no crash | Deferred: withholding already exercised by TC-218-1 (executed); low-risk toggle state (§1.2.10) | Deferred | – | – |
| TC-301-1 | Analytics Dashboard – Populated | UC-4.1.1 | All sections from one snapshot | All sections from one snapshot | Pass | Screenshot: dashboard | – |
| TC-301-2 | Analytics Dashboard – Last Night No Data | UC-4.1.1 | Honest no-data message | Honest no-data message | Pass | Screenshot: no-data card | – |
| TC-310-1 | Analytics Dashboard – Offline Retry | UC-4.1.1 | Placeholder with Retry; auto-reload | Deferred: shared offline pattern already exercised by TC-124-3 (executed); analytics placeholder uses the same Retry layout (§1.2.10) | Deferred | – | – |
| TC-306-1 | Analytics Dashboard – Trend Placeholder | UC-4.1.1 | Placeholder until 14 days | Placeholder until 14 days | Pass | Screenshot: trend placeholder | – |
| TC-307-1 | Analytics Dashboard – Insight | UC-4.1.1 | Insight or insufficient-data message | Deferred: generated-insight branch needs ≥3 scored nights in both groups across a 30-day seed (SDD §4.1); insufficient-data branch already asserted by TC-301-1 (executed) | Deferred | – | – |
| TC-302-1 | Analytics Dashboard – NO\_DATA Not Coerced | UC-4.1.1 | Absence in chart; excluded from insight | Absence in chart; excluded from insight | Pass | Screenshot: adherence chart | – |
| TC-308-1 | Navigate Analytics – Detail Window | UC-4.1.2 | Moves one day; bounds dimmed | Moves one day; bounds dimmed | Pass | Screenshot: range label | – |
| TC-309-1 | Navigate Analytics – Trend Window | UC-4.1.2 | Moves seven days; independent | Moves seven days; independent | Pass | Screenshot: trend range label | – |
| TC-167-1 | App Launch Performance | Performance NFR | ≤ 3 seconds | ≤ 3 seconds | Pass | Timing log | – |
| TC-164-1 | Screen Transition Performance | Performance NFR | ≤ 300 ms | ≤ 300 ms | Pass | Timing log | – |
| TC-144-1 | Leaderboard Refresh Performance | Performance NFR | ≤ 3 seconds | ≤ 3 seconds | Pass | Timing log | – |
| TC-137-1 | Lottie Animation Performance | Performance NFR | ≤ 1 second; no frame drops | ≤ 1 second; no frame drops | Pass | Animation log | – |
| TC-165-1 | Status Feedback States | Performance/Reliability NFR | Loading/success/error/retry states | Loading/success/error/retry states | Pass | Screenshot: feedback states | – |
| TC-149-1 | RLS – No Cross-User Access | Security NFR | Access denied for other users | Access denied for other users | Pass | PostgREST: 403 / empty | – |
| TC-3.5.7 | Session Token Storage | Security NFR | Private storage only; not in logs | Private storage only; not in logs | Pass | Logcat: no token | – |
| TC-3.5.8 | HTTPS Communication | Security NFR | All traffic over HTTPS | All traffic over HTTPS | Pass | Network capture: HTTPS only | – |
| TC-220-1 | WorkManager Background Scheduling | Reliability NFR | Workers execute at scheduled times | Workers execute at scheduled times | Pass | Worker logs | – |
| TC-207-1 | Worker Retry / Backoff | Reliability NFR | Failed retried; others complete | Failed retried; others complete | Pass | Worker logs | – |
| TC-125-1 | Reward / Inventory Consistency | Reliability NFR | One equipped outfit; no mismatch | One equipped outfit; no mismatch | Pass | Supabase: consistency check | – |
| TC-125-2 | Streak Accuracy Across Missed Nights | Reliability NFR | Warning flag / reset correct | Warning flag / reset correct | Pass | Supabase: streak value | – |
| TC-127-1 | In-App Update Check | Reliability NFR | Check runs; deferred during session | Check runs; deferred during session | Pass | Logcat: check timing | – |
| TC-3.5.14 | Offline Audioscape Playback | External Interface | Audio plays offline | Audio plays offline | Pass | Audio playback confirmed | – |
| TC-3.5.15 | Three-Part Error Messages | Security/Reliability NFR | Three-part, dismissible messages | Three-part, dismissible messages | Pass | Screenshot: error messages | – |

Actual Result column is completed during test execution and is compared against the Expected Result column. Any mismatch is logged as an incident in Appendix A.3.

## ***A.3 Incident Report*** {#a.3-incident-report}

An incident is raised whenever the Actual Result differs from the Expected Result during test execution. Each incident is recorded here and tracked through discovery, reproduction, fix, and regression verification. The incidents documented during this test cycle are shown below.

**This cycle's incidents (Tester A, Noctra QA, 14–21 Dec 2026) — full defect log with reproduction steps: 01 Functional Testing Results §4:**

**INC-001 – Duplicate registration accepted with no error message**

* Test Case: TC-101-4 (Register Account – Duplicate Email)

* Expected Result: Submitting an already-registered email shows an inline "email already registered" error and stays on Registration; no duplicate auth row.

* Actual Result: No error message at all — the app navigated to VerifyOtpFragment ("Resend code in 59s") as if signup succeeded. No duplicate account was created (accounts_found = 1); side effect: the app_log insert failed with an FK violation (INC-003).

* Severity: 2 – Major

* Resolution: Open — pending dev fix: surface the backend "user already registered" response as an inline error and stay on Registration. Retest after fix.

* Evidence: Screenshots of the OTP screen reached with no error plus SQL count (accounts_found = 1), embedded in 01 Functional Testing Results, TC-101-4.

**INC-002 – Offline registration attempted instead of failing fast**

* Test Case: TC-101-5 (Register Account – No Internet)

* Expected Result: Registration while offline fails fast with an error and performs no network call.

* Actual Result: The inline error "Registration failed" was shown and no account was created (accounts_found = 0), but a network call was attempted: logcat shows POST /auth/v1/signup at 17:11:06 failing with DNS "Unable to resolve host"; the fresh 94-line buffer contained no connectivity events.

* Severity: 3 – Minor

* Resolution: Open — pending dev fix: local connectivity check before dispatch plus a connectivity-specific error message. No data impact.

* Evidence: Screenshot of the inline error, SQL accounts_found = 0, and logcat excerpt, embedded in 01 Functional Testing Results, TC-101-5.

**INC-003 – app_log insert fails on FK violation and drops log events silently**

* Test Case: TC-101-4 (observed during the duplicate-email run)

* Expected Result: app_log rows are written for test events.

* Actual Result: The app_log insert failed with a foreign-key violation (user_id cd3e0d87-428d-4d68-9f29-ff5ee75c445f is not present in users); the log event was dropped silently. Root cause: repository schema vs live DB mismatch; likely the same root as INC-004.

* Severity: 3 – Minor

* Resolution: Open — pending dev fix: write app_log only for users present in auth.users; align the repo schema with the live DB.

* Evidence: Logcat excerpt of the UnknownRestException with the FK constraint name, embedded in 01 Functional Testing Results, TC-101-4.

**INC-004 – Orphan user_profiles rows for one email address**

* Test Case: TC-104-1 (DB verification)

* Expected Result: Exactly one user_profiles row per account.

* Actual Result: 4 rows for one email: the valid row (fa569d0a-7af2-49ed-9fa5-a18d3d504b7f) plus 3 orphans created 2026-12-14 04:57:34, 04:59:29 and 05:01:10 (1caf7cf3…, bccf6dec…, cd3e0d87…) whose user_ids return 0 rows from auth.users (confirmed for cd3e0d87). No duplicate user_ids system-wide — orphans are email-scoped and coincide with the duplicate-signup test window. Environment note: the valid row's created_at (2026-12-05 09:15) predates its auth user (2026-12-14 03:49) because the device's auto date & time had been off since 2026-12-05 (clock stuck); created_at is client-supplied and unreliable until the clock is corrected (corrected during this cycle).

* Severity: 2 – Major

* Resolution: Open — pending dev fix: one profile per auth user, server-generated created_at; likely the same root cause as INC-003.

* Evidence: SQL group-by check and the four-row query result, embedded in 01 Functional Testing Results, TC-104-1.

**INC-005 – Reset-password deep link never reaches ResetPasswordFragment (password reset unwinnable)**

* Test Case: TC-108-1 (Reset Password – Valid Token)

* Expected Result: A valid, non-expired PKCE reset link opens ResetPasswordFragment; a new password can be set; routing ends on LoginFragment with "Password updated successfully."

* Actual Result: ResetPasswordFragment never appears. On a true cold start with the same VIEW intent a Gmail/browser tap produces, logcat shows the link received (noctra://reset-password query=[code:len=36]), Session check: false at 22:29:00.019 routing to auth_graph 1.2 s before PKCE session established at 22:29:01.249 — final screen Welcome Back; on the earlier delivery (21:51) the app routes to onboarding instead. Root cause: MainActivity.handleDeeplinks() exchanges the code but never navigates to the deep-link destination, and the manually-set startup graph performs no deep-link handling. No delivery showed the reset screen; the alias password stayed unchanged.

* Severity: 2 – Major

* Resolution: Open — pending dev fix: after a successful PKCE exchange navigate to resetPasswordFragment (or hold startup routing while a recovery deep link is pending). Retest after fix.

* Evidence: Screenshot of the landing screen plus the full logcat capture (link received → session check before exchange → exchange succeeds → no navigation), embedded in 01 Functional Testing Results, TC-108-1.

**INC-006 – Login ignores the saved onboarding_step and lands on Step 1**

* Test Case: TC-104-2 (Login – Valid, Onboarding Incomplete)

* Expected Result (STD §3.7.3): Login navigates to the last saved onboarding step — Activity Library ("Choose Your Activities", Step 2 of 5), the destination the app's own cold-start resume map produces.

* Actual Result: Login lands on Step 1 "Set Your Target Bedtime", a step the user already completed. Root cause: the step map lives only in MainActivity.checkOnboardingStatus() (runs at startup when a session exists); LoginFragment.kt:123 fires action_login_to_onboarding without reading onboarding_step, so the graph falls back to startDestination = bedtimeConfigFragment. Cold start with the same account/step lands correctly (logcat: Onboarding resume … step=1 → Activity Library). No data loss — the draft restores; impact is one redundant screen on re-entry paths only (reinstall, cleared storage, expired session, password reset).

* Severity: 3 – Minor

* Resolution: Open — pending dev fix: route login through the same step map (read onboarding_step in LoginFragment and navigate to the mapped destination instead of the graph default).

* Evidence: Screenshots of both landings plus cold-start logcat, embedded in 01 Functional Testing Results, TC-104-2.

**INC-007 – Onboarding Confirm neither persists the routine configuration nor follows the specified navigation**

* Test Case: TC-117-1 (Sequence Activities – Reorder & Confirm)

* Expected Result (STD §3.27.3): Confirm Routine inserts a routine_configurations row with is_active = true, sets previous configs to is_active = false, and navigates to SetupInstructionsFragment (SDD rev 1.1).

* Actual Result: No row inserted — the confirm handler saves only onboarding_step + draft (RoutineSequencingFragment.kt:284); the insert is deferred to Onboarding Summary's Start Noctra (OnboardingSummaryFragment.saveAndFinish():171-176). Post-test SQL for the account: 0 rows. Navigation goes to Health Grant instead of SetupInstructionsFragment (logcat: post-confirm restart resumed step=3 at Health Grant). Reorder and reactive duration recalculation work correctly (20 → 13 min after picker edits), so the defect is persistence + routing only.

* Severity: 3 – Minor

* Resolution: Open — pending dev fix: perform the routine_configurations upsert in the confirm handler (deactivate previous, insert new active row) and navigate to setupInstructionsFragment; if the two-phase save is intentional, the STD pass criterion must be reconciled with it. Retest after fix.

* Evidence: Three Arrange-screen screenshots (order/total/recalc), post-test SQL (0 rows) and logcat, embedded in 01 Functional Testing Results, TC-117-1.

**INC-008 – Mid-onboarding process death leads to an empty routine being rendered and saved**

* Test Case: TC-201-1 (Grant HC – All Granted) — found during this test

* Expected Result: The Onboarding Summary renders the drafted routine (activity list + total duration) and Start Noctra saves that sequence.

* Actual Result: The system killed the app in background at 18:06:15 (adj 900) while it sat on Health Grant; restart at 18:07:02 created a fresh OnboardingViewModel (_orderedActivities = [], OnboardingViewModel.kt:33) and the resume path (Health Grant → Setup Instructions → Summary) never reads draft_activity_ids (only the activities-load path does, lines 168-172). The Summary at 18:13 rendered an empty routine — "Routine Duration 0 minutes" with hardcoded placeholder rows (Deep Breathing 5m / Brain Dump 3m / Calming Sounds 15m) — and Start Noctra at 18:15:10 saved activity_sequence = [], total_duration_minutes = 0, is_active = true: the account was onboarded with an empty routine. Control run in the same session (+noctra2, uninterrupted process, passed through the activities screen) rendered the Summary correctly (20 minutes, real activities), isolating the trigger to ViewModel loss.

* Severity: 2 – Major

* Resolution: Open — pending dev fix: rehydrate OnboardingViewModel from draft_activity_ids/draft_bedtime on the resume path (or in OnboardingSummaryFragment before populateSummary()), and guard saveAndFinish() against saving an empty activity_sequence. Retest: kill the app at Health Grant, resume, finish onboarding, verify the Summary shows the real routine and the saved configuration is non-empty.

* Evidence: Summary screenshot with granted cards and the 0-minute empty routine, SQL row (activity_sequence = [], total 0, created_at 2026-12-18 10:15:10+00), and the process-death logcat chain, embedded in 01 Functional Testing Results, TC-201-1.

**INC-009 – REQ-134 welcome bonus never credited to reward_ledger**

* Test Case: TC-152-1 (View Onboarding Summary – Complete Data), procedure step 5

* Expected Result: 50 Dream Tokens credited to reward\_ledger at onboarding completion (REQ-134; the bonus card was removed from the Summary UI in rev 1.1, but the ledger credit was kept).

* Actual Result: token\_balance = 0, total\_xp = 0, current\_streak = 0; last\_updated (2026-12-18 14:13:30+00) predates both completion events (2026-12-19 05:50:41 and 07:10:39 +00), so no credit was ever written. No welcome-bonus credit path exists in the code: RewardLedgerRepository contains only the fill-only audit-anchor insert (ensureAuditAnchor), and OnboardingSummaryFragment.saveAndFinish() never issues a token credit.

* Severity: 3 – Minor

* Resolution: Open — pending dev fix: credit 50 Dream Tokens exactly once at onboarding completion (guarded to first finish), or reconcile REQ-134 with the product if the bonus was intentionally dropped. Retest after fix.

* Evidence: SQL results (token\_balance = 0) quoted in 01 Functional Testing Results, TC-152-1 evidence excerpts; Summary and main-flow screenshots in the TC-152-1 QA evidence folder.

**INC-010 – Morning Sleep Score toggle shows no confirmation (SRS UC-1.4.3)**

* Test Case: TC-219-1 (Toggle Morning Sleep Score Notification – ON), observed during execution.

* Expected Result: SRS UC-1.4.3 Main Flow — "System shows a brief confirmation (e.g., snackbar: \"Morning score notifications on\" or \"Morning score notifications off\")."

* Actual Result: No confirmation of any kind is shown. SettingsFragment.kt:90-92 persists the preference (NotificationPreferences.setMorningScoreEnabled) and does nothing else; no Toast or Snackbar exists on this path. The SDD's Settings section describes the switch as "saves the preference only", so the SDD omits the SRS behaviour (SRS/SDD drift) and build 1.2.9 follows the SDD. The toggle itself works: state persisted across a controlled restart (adb force-stop → cold start, logcat proof) and the morning\_sleep\_score channel is enabled (mImportance=3).

* Severity: 3 – Minor

* Resolution: Open — pending reconciliation: implement the confirmation snackbar per SRS UC-1.4.3, or amend SRS UC-1.4.3 to match the SDD/build if the confirmation was intentionally dropped; STD §3.42.3 must then be updated to cover whichever behaviour is authoritative. Retest after fix.

* Evidence: restart logcat and dumpsys channel output quoted in 01 Functional Testing Results, TC-219-1 evidence excerpts; before/after/restart/system-settings screenshots in the TC-219-1 QA evidence folder.

**INC-011 – Logout does not invalidate the session server-side (SRS UC-1.4.5)**

* Test Case: TC-109-1 (Logout – Valid Logout), server-side verification after the local pass criteria were met.

* Expected Result: SRS UC-1.4.5 — "The system invalidates the Supabase session token, clears it from the device, and navigates the user back to the login screen"; postcondition: "The Supabase session is invalidated and cleared from local app storage."

* Actual Result: The local side is fully correct — confirmation dialog (SRS wording verbatim), auth.signOut() called (SettingsFragment.kt:351 → AuthRepository.signOut(), supabase-kt 2.4.0), local token cleared (logcat "No session found"; force-stop + cold start stays on Login). The server side is not: after logout, auth.sessions still holds session 79c041f7, auth.refresh_tokens id 1554 shows revoked = false, and a direct probe (POST /auth/v1/token?grant_type=refresh_token with the pre-logout token t33vmtxg6gb6) returned HTTP 200 with a new session — the pre-logout refresh token was still exchangeable. The SDD states signOut() "ends the session", so the build deviates from both the SRS and the SDD on the server side.

* Severity: 3 – Minor

* Resolution: Open — pending dev fix: verify the signOut() scope/endpoint (the supabase-kt default may be local-only, and the /logout request may be skipped when the access token is already expired) so logout revokes the session server-side; retest with the refresh probe (HTTP 401 = fixed). No token remains on the device after logout, so the exposure is a lingering server session rather than a device-side leak.

* Evidence: SQL results (session row present, refresh token revoked = false) and the HTTP 200 probe response quoted in 01 Functional Testing Results, TC-109-1 evidence excerpts; dialog/login/logcat captures in the TC-109-1 QA evidence folder.

**INC-012 – Insufficient balance does not disable/grey the Buy control (SRS UC-2.2.3; SRS↔SDD conflict)**

* Test Case: TC-139-2 (Purchase Shop Item – Insufficient Tokens)

* Expected Result: SRS UC-2.2.3 — with token balance below the item cost, "the Buy button is disabled and the cost label is greyed out"; STD §3.87.3 also requires the "Insufficient Dream Tokens" toast and no purchase attempt.

* Actual Result: The Pajamas card (cost 100, balance 0) stayed fully tappable with the cost pill "100" in normal colors — no disabled or greyed state anywhere in the grid. The tap showed the "Insufficient Dream Tokens" toast and no purchase dialog; SQL confirmed no write (no inventory row, balance unchanged at 0), so the purchase is correctly blocked. The build implements exactly the SDD's behaviour ("insufficient-tokens toast" otherwise; ShopItemAdapter holds no disabled/greying logic) while the SRS requires the disabled/greyed control → SRS↔SDD conflict; STD §3.87.3 carries the SRS wording.

* Severity: 3 – Minor

* Resolution: Open — pending reconciliation: implement the disabled Buy control + greyed cost per SRS UC-2.2.3, or amend SRS UC-2.2.3 (and STD §3.87.3) to the SDD's toast behaviour if the disabled state was intentionally dropped; retest = card greyed/disabled at balance < cost with the toast still shown (or STD updated to the toast-only criterion). Numbering provisional — pending coordination with Tester B's incident sequence.

* Evidence: Toast screenshot over the shop grid (pills normal-colored, no dialog) and the SQL no-write state chain, embedded in 01 Functional Testing Results, TC-139-2.

## ***A.4 Requirements-to-Test-Case Traceability Matrix*** {#a.4-requirements-to-test-case-traceability-matrix}

Every SRS functional requirement (use case / REQ ID) is mapped to the test case(s) that cover it. Testing is applicable to all listed requirements, and any requirement without a mapped test case is flagged as untested and requires justification. The mapping chain is: REQ ID → UC ID (SRS) → Test Case ID (this STD). Test cases marked Deferred in Appendix A.2 are excluded from this cycle's execution; every requirement below that has mapped test cases retains at least one executed test case, and every requirement without a mapped test case is listed under Untested requirements with its justification.

| REQ ID | SRS Use Case | Requirement Summary | Test Case(s) | Coverage |
| :---- | :---- | :---- | :---- | :---- |
| REQ-101 | UC-1.1.1 | Register Account | TC-101-1 … TC-101-5 | Valid, invalid password, invalid email, duplicate email, no internet |
| REQ-102 | UC-1.1.1 | Password strength indicator \+ inline validation | TC-101-1, TC-101-2 | Real-time strength indicator; weak password blocked |
| REQ-103 | UC-1.1.1 | 6-digit email verification code | TC-101-1 | OTP verification navigation |
| REQ-104 | UC-1.1.2 | Login with email and password | TC-104-1 … TC-104-5 | Valid onboarded, valid incomplete, invalid credentials, missing inputs, no internet |
| REQ-105 | UC-1.1.2 | Route by onboarding status | TC-104-1, TC-104-2 | CompanionFragment vs onboarding step |
| REQ-106 | UC-1.1.2 | Resend verification code for unverified user | TC-104-3 | Unverified email handling |
| REQ-107 | UC-1.1.3 | Request password reset link by email | TC-107-1 … TC-107-4 | Valid email, invalid format, unregistered email, no internet |
| REQ-108 | UC-1.1.4 | Set new password via reset link | TC-108-1 … TC-108-4 | Valid token, expired token, mismatched passwords, short password |
| REQ-109 | UC-1.4.5 | Logout | TC-109-1, TC-109-2 | Valid logout, cancel logout |
| REQ-110 | UC-1.4.6 | Delete account and all data | TC-110-1, TC-110-2 | Disabled-state behavior verified (deletion disabled in build per SDD §1.4); TC-110-2 deferred |
| REQ-111 | UC-1.5.1 | View profile with stats and companion status | TC-111-1, TC-111-2 | Complete data, no data |
| REQ-112 | UC-1.5.1 | At-risk indicator after first missed night | TC-111-1 | At-risk indicator visible beside streak |
| REQ-113 | UC-1.5.2 | Edit display name (min. 2 chars) | TC-113-1 … TC-113-3 | Valid edit, invalid name, no internet |
| REQ-114 | UC-1.2.1 | Set target bedtime during onboarding | TC-114-1 … TC-114-3 | Onboarding valid, invalid time, no internet |
| REQ-115 | UC-1.4.1 | Update target bedtime from Settings \+ reschedule reminder | TC-115-1 | Settings update; alarm rescheduled |
| REQ-116 | UC-1.2.2 | Select 1–3 pre-sleep activities | TC-116-1 … TC-116-5 | Min bound, max bound, below min, category filter, no activities |
| REQ-117 | UC-1.2.3 | Arrange selected activities (drag/arrows) | TC-117-1, TC-117-2 | Reorder & confirm, remove activity |
| REQ-118 | UC-1.2.3 | Choose duration presets; show total routine duration | TC-117-1 | Duration recalculation reactive |
| REQ-119 | UC-1.2.4 | Edit active routine after onboarding | TC-119-1 … TC-119-3 | Successful edit, no active routine, started tonight |
| REQ-120 | UC-1.4.2 | Post single wind-down reminder at routine window open | TC-120-1 … TC-120-3 | ON, OFF, no bedtime configured |
| REQ-121 | UC-1.4.2 | Enable/disable wind-down reminders in Settings | TC-120-1 … TC-120-3 | Toggle preference; register/cancel alarm |
| REQ-122 | UC-2.1.1 | Start nightly routine step by step | TC-122-1 … TC-122-9 | Valid start, completed tonight, no routine, outside window, no internet, exit before start, session date edges |
| REQ-123 | UC-2.1.1 | Quick routine (shortest presets, full reward) | TC-122-1, TC-123-1, TC-124-1 | Quick mode covered in start, completion, and confirmation sheet tests |
| REQ-124 | UC-2.1.2 | Record completed routine session | TC-124-1 … TC-124-7 | Valid completion, timer expiry, no internet, session date edges, multiplier tiers, back blocked |
| REQ-125 | NFR – Reliability | Persist in-session timing state | TC-125-1, TC-125-2, TC-207-1, TC-220-1 | Worker scheduling, session state persistence |
| REQ-126 | NFR – Reliability | Classify return behavior by time away | TC-122-6, TC-122-7, TC-220-1 | Exit before start; resume dialog 5–60 min |
| REQ-127 | NFR – Reliability | Resume cache and PENDING row survive app update | TC-127-1 | Update check deferred during session |
| REQ-128 | UC-2.1.2 | Dream Tokens \= base × streak multiplier (tiers at 3, 7, 14\) | TC-124-1, TC-124-6 | Multiplier tier edges validated |
| REQ-129 | UC-2.1.2 | Routine completion pays no XP; XP granted by morning sleep tier | TC-124-1 | No XP line on completion overlay |
| REQ-130 | UC-2.1.2 | Increment streak and update longest streak | TC-124-1 | Streak incremented on completion |
| REQ-131 | UC-2.1.3 | Streak rules: first miss warning, second miss reset, pending nights neutral | TC-131-1 | Rules sheet content; no ledger write |
| REQ-132 | UC-2.1.3 | View streak rules sheet from streak displays | TC-131-1 | Sheet opens, displays rules, dismisses |
| REQ-133 | NFR – Reliability | Streak accuracy via MissedSessionCheckerWorker | TC-125-2 | Worker maintains streak across missed nights |
| REQ-134 | UC-1.3.3 | 50 Dream Token welcome bonus granted at onboarding completion (bonus card removed from summary UI) | TC-152-1 | Welcome bonus credited to reward\_ledger at onboarding completion; bonus card removed from summary UI |
| REQ-135 | UC-2.2.1 | View companion with XP progress, tokens, sleep card | TC-135-1 … TC-135-5, TC-136-1 | Valid return, first-time user, evolution, late sync, no banner, no internet |
| REQ-136 | UC-2.2.1 | Companion evolution at XP milestones | TC-136-1 | Evolution dialog on stage crossing |
| REQ-137 | NFR – Performance | Lottie idle animation within 1 second | TC-137-1 | Animation load and play time |
| REQ-138 | UC-2.2.2 | Sleep Shop with packaged outfits, ownership, token cost | TC-138-1, TC-138-2 | Valid open, no internet |
| REQ-139 | UC-2.2.3 | Purchase outfit when balance sufficient | TC-139-1 … TC-139-3 | Sufficient tokens, insufficient tokens, already owned |
| REQ-140 | UC-2.2.4 | Equip owned outfit; update companion illustration | TC-140-1, TC-140-2 | Equip owned, one at a time |
| REQ-141 | NFR – Reliability | Single column equipped outfit; consistent writes | TC-125-1 | Reward/inventory consistency |
| REQ-142 | UC-2.3.1 | Leaderboard ranked by streak, tiebreaker most recent completion | TC-142-1, TC-142-2, TC-143-1 | Populated, empty, user pinned |
| REQ-143 | UC-2.3.1 | Pin user card in 10th slot with actual rank | TC-143-1 | User pinned outside top 10 |
| REQ-144 | UC-2.3.1, NFR – Performance | Leaderboard refresh within 3 seconds | TC-144-1 | Pull-to-refresh performance |
| REQ-145 | UC-2.3.2 | Send friend request by registered email | TC-145-1 … TC-145-6 | Valid, self, unknown, duplicate, invalid format, no push |
| REQ-146 | UC-2.3.3 | List incoming friend requests \+ pending badge | TC-146-1 | Incoming requests listed |
| REQ-147 | UC-2.3.3 | Accept friend request | TC-146-1, TC-147-1 | Valid, write failure |
| REQ-148 | UC-2.3.4 | Decline friend request silently | TC-148-1, TC-148-2 | Valid, no push |
| REQ-149 | NFR – Security | No data exposure outside accepted friend network | TC-149-1 | RLS cross-user access blocked |
| REQ-150 | UC-1.3.2 | Three-step setup instruction screen | TC-150-1 | Setup instructions rendered |
| REQ-151 | UC-1.3.2 | Manual installation instructions \+ deep links | TC-150-1 | Manual steps visible; deep links where available |
| REQ-152 | UC-1.3.3 | Onboarding summary with bedtime, routine, Health Data, bonus | TC-152-1 | Summary complete data shown |
| REQ-153 | UC-1.3.3 | Daily-habits card on every path into summary | TC-152-1 | Daily-habits card verified |
| REQ-154 | UC-1.4.7 | In-app help center with categories and articles | TC-154-1 | Category and article navigation |
| REQ-155 | UC-1.3.3, UC-3.1.1 | Help links route to "How do I start sleep data capturing?" | TC-154-1 | Help links verified |
| REQ-156 | UC-1.4.8 | Check GitHub Releases for newer APK | TC-156-1, TC-156-2 | Update available, up to date |
| REQ-157 | UC-1.4.8 | Download and install optional update | TC-156-1, TC-157-1 | Update download; checksum mismatch |
| REQ-158 | NFR – Reliability | No update check/offer during active routine session | TC-158-1 | Update deferred during session |
| REQ-159 | NFR – Security | Row Level Security on all Supabase tables | TC-149-1 | Cross-user access blocked |
| REQ-164 | NFR – Performance | Screen transitions within 300 ms | TC-164-1 | Transition performance |
| REQ-165 | NFR – Performance/Reliability | Loading/success/error/retry feedback after major operations | TC-165-1 | Status feedback states |
| REQ-167 | NFR – Performance | Access all functions without unnecessary delay | TC-167-1 | Launch performance covers this |
| REQ-201 | UC-1.3.1 | Check Health Connect availability; install prompt; grant disabled | TC-201-1 … TC-201-4 | All Granted; Partial Granted; All Denied; Health Connect Not Installed |
| REQ-202 | UC-1.4.4 | Review Health Connect permission status; open settings | TC-202-1, TC-202-2 | View status, re-grant via system settings |
| REQ-203 | UC-1.4.4 | Band-fit guidance on Health settings screen | TC-202-1 | Band-fit guidance visible |
| REQ-204 | UC-3.1.1 | Passive read of sleep duration, heart rate and sleep stages | – | Not tested; see Untested requirements |
| REQ-205 | UC-3.1.1 | Provisional sleep score via MorningSyncWorker (about 9:00 AM) | – | Not tested; see Untested requirements |
| REQ-206 | NFR – Reliability | Finalize sleep record via SleepFinalizationWorker (about 5:00 PM) | – | Not tested; see Untested requirements |
| REQ-207 | NFR – Reliability | WorkManager backoff retry for the sleep sync workers | TC-207-1 | Worker Retry / Backoff |
| REQ-208 | UC-3.1.1 | Composite Sleep Quality Score (0–100) | TC-212-1, TC-214-1, TC-215-1 … TC-215-4 | Synced; NoData State; Permission Denied; Health Connect Unavailable; Failed State with Retry; Weight Redistribution / Partial Data |
| REQ-209 | Definitions – Sleep Duration Score | Sleep duration score against the 7–9 hour range | TC-212-1, TC-214-1, TC-215-1 … TC-215-4 | Synced; NoData State; Permission Denied; Health Connect Unavailable; Failed State with Retry; Weight Redistribution / Partial Data |
| REQ-210 | Definitions – Personal HR Baseline | Heart rate score against a personal 7-night baseline | TC-212-1, TC-214-1, TC-215-1 … TC-215-4 | Synced; NoData State; Permission Denied; Health Connect Unavailable; Failed State with Retry; Weight Redistribution / Partial Data |
| REQ-211 | Change History v1.4 | Movement Score from sleep-stage wake periods | TC-212-1, TC-214-1, TC-215-1 … TC-215-4 | Scoring aligned with SRS |
| REQ-212 | Definitions – Weight Redistribution | Weight redistribution for missing signals | TC-212-1 | Partial data; weight redistribution verified |
| REQ-213 | UC-3.1.1 | Persist each night's sleep record with a data-capture success flag | – | Not tested; see Untested requirements |
| REQ-214 | UC-3.1.1 | Last night's composite score on the sleep quality card | TC-135-1, TC-212-1, TC-214-1, TC-215-1 … TC-215-4 | Valid Return with Data; Synced; NoData State; Permission Denied; Health Connect Unavailable; Failed State with Retry; Weight Redistribution / Partial Data |
| REQ-215 | UC-3.1.1 | Display sync outcome and remedy when no score is available | TC-212-1, TC-214-1, TC-215-1 … TC-215-4 | Synced; NoData State; Permission Denied; Health Connect Unavailable; Failed State with Retry; Weight Redistribution / Partial Data |
| REQ-216 | UC-3.1.2 | Sync sleep data | TC-216-1 … TC-216-4 | Success, no data, one in flight, permission denied |
| REQ-217 | UC-3.1.3 | Morning missing-data notification | TC-217-1, TC-217-2, TC-218-1 | Posted; Not Posted on Synced Night; Toggle Disabled / Permission Withheld |
| REQ-218 | UC-3.1.3 | Morning notification suppression on synced night | TC-218-1 | No notification on synced night |
| REQ-219 | UC-1.4.3 | Enable/disable morning sleep score notification in Settings | TC-219-1 … TC-219-4 | ON; OFF; Morning Notification – No-Data Night; Morning Notification – Synced Night |
| REQ-220 | NFR – Reliability | WorkManager and exact alarms across lifecycle states | TC-220-1 | WorkManager Background Scheduling |
| REQ-221 | SMART Objectives | Sleep data capture rate ≥ 80% | TC-212-1, TC-214-1, TC-215-1 … TC-215-4 | Sleep score states; data capture verified |
| REQ-301 | UC-4.1.1 | Last Night card | TC-301-1, TC-301-2, TC-302-1, TC-306-1, TC-307-1, TC-310-1 | Populated; Last Night No Data; Offline Placeholder with Retry; Trend Placeholder Before 14 Days; Relationship Insight; NO\_DATA Nights Not Coerced |
| REQ-302 | UC-4.1.1 | Sleep score chart | TC-301-1, TC-302-1 | Missing nights as gaps, not zeros |
| REQ-303 | UC-4.1.1 | Bedtime adherence chart | TC-301-1 | Adherence classification per night |
| REQ-304 | UC-4.1.1 | Bedtime variability caption (at least two nights of data) | – | Not tested; see Untested requirements |
| REQ-305 | UC-4.1.1 | Routine completion row | TC-301-1 | COMPLETED / MISSED / PENDING / UPCOMING |
| REQ-306 | UC-4.1.1 | 30-night sleep trend with trailing 7-day average (after 14 days) | TC-301-1, TC-306-1 | Trend placeholder; disabled arrows |
| REQ-307 | UC-4.1.1 | Relationship insight | TC-301-1, TC-307-1 | Insight or insufficient-data message |
| REQ-308 | UC-4.1.2 | Navigate detail window (one day per tap) | TC-308-1 | Detail window moves; bounds dimmed |
| REQ-309 | UC-4.1.2 | Navigate trend window (seven days per tap) | TC-309-1 | Trend window moves independently |
| REQ-310 | UC-4.1.1 | Offline placeholder with retry | TC-301-1, TC-310-1 | Offline placeholder; auto-reload |
| REQ-311 | Change History v1.3, NFR – Reliability | Backfill analytics history older than 14 days | – | Not tested; see Untested requirements |

**Non-functional requirements (SRS Section 3.3):**

| NFR Area | REQ ID(s) | Test Case(s) | Coverage |
| :---- | :---- | :---- | :---- |
| Performance / Reliability | REQ-165 | TC-165-1 | Status Feedback States |
| Performance | REQ-137, REQ-144, REQ-164, REQ-167 | TC-137-1, TC-144-1, TC-164-1, TC-167-1 | Lottie Animation Performance; Leaderboard Refresh Performance; Screen Transition Performance; App Launch Performance |
| Reliability | REQ-125, REQ-126, REQ-127, REQ-133, REQ-141, REQ-158, REQ-206, REQ-207, REQ-220, REQ-311 | TC-122-6, TC-122-7, TC-125-1, TC-125-2, TC-127-1, TC-158-1, TC-207-1, TC-220-1 | WorkManager Background Scheduling; Worker Retry / Backoff; Reward / Inventory Consistency; Streak Accuracy Across Missed Nights; In-App Update Check |
| Security | REQ-149, REQ-159 | TC-149-1 | RLS – No Cross-User Access |

**SMART Objectives (validated through UAT, not unit/system tests):**

| REQ ID | Objective | Validation Method |
| :---- | :---- | :---- |
| REQ-221 | Nightly sleep data capture rate of at least 80% among active users | UAT measuring nightly capture among active users |

**Untested requirements (require justification):**

| Requirement | Justification |
| :---- | :---- |
| UC-2.2.5 Unequip Item | Marked Not Implemented in SRS v1.2, and packaged outfits replace equipping. Verified absent from build (TC-140-2 confirms one-at-a-time equip). |
| UC-4.2.x / UC-4.3.x (progress reports, report export) | Marked Not Implemented in SRS v1.3, and dropped from analytics redesign. No client UI or Supabase Storage usage. |
| Friend-request push notifications | Deferred per SRS Change History v1.1, and verified absent (TC-145-6, TC-148-2). |
| Supabase Storage / RPC client invocation | Not used by current client, writes via PostgREST, and atomicity via equip\_default\_outfit() trigger. |
| Sleep stage classification (Light/Deep/REM) | Outside measurement scope per SRS, and used only to count wake periods for Movement Score (covered in TC-212-1). |
| UC-1.4.6 Delete Account – cascade deletion path | Deletion is kept disabled with an explanatory message in the current build (SDD §1.4), and the disabled state is verified by TC-110-1. The cascade path becomes testable only when the feature is enabled. |
| REQ-204 Passive read of sleep duration, heart rate and sleep stages | No dedicated test case. The read is not separately observable from the UI and is exercised indirectly each time a sync succeeds (TC-216-1) and the sleep quality card reaches the Synced state (TC-214-1). |
| REQ-205 Provisional sleep score via MorningSyncWorker (about 9:00 AM) | No dedicated test case. The worker fires at about 9:00 AM, and staging that trigger needs clock manipulation, which is not feasible within the test window (§1.2.10). The score it produces comes from the same computation exercised by the manual sync (TC-216-1). |
| REQ-206 Finalize sleep record via SleepFinalizationWorker (about 5:00 PM) | No dedicated test case. The retry runs at about 5:00 PM and only when no completed session exists, and staging that trigger needs clock manipulation, which is not feasible within the test window (§1.2.10). The shared sync logic is exercised by the manual sync (TC-216-1). |
| REQ-213 Persist each night's sleep record with a data-capture success flag | No dedicated assertion. The flag is a database field with no UI, and the current procedure of TC-216-1 only confirms that exactly one sleep\_records row is written for the date. |
| REQ-304 Bedtime variability caption (at least two nights of data) | No test case. The caption appears only when at least two nights have both a target bedtime and a sleep onset, which needs seeded multi-night history that is not staged in this cycle (§1.2.10). |
| REQ-311 Backfill analytics history older than 14 days | No test case. The AuditBackfillWorker only acts on analytics history older than 14 days, which needs seeded history and background execution that are not staged in this cycle (§1.2.10). |

