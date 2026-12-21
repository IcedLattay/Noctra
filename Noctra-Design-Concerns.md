# Noctra — Design Concerns

Open design questions that need a team decision before the related requirement can be finalised.

**How this relates to `Noctra Design Changes & Requirements.md`:**
- Every concern names the FR it blocks (`DC-xx → FR-x.x`)
- When a concern closes, its **outcome** is written into that FR's entry in the changes document
- Discussion itself stays here — only the conclusion moves across
- Concerns never copy into the changes document; requirements never copy into here

**How to read a concern (for the meeting):**
Each concern now opens with a **CONTEXT** block before the question. It answers three things in plain language:
1. **What the requirement actually is** — what it will do for the user
2. **Where it came from** — the tester finding and the goal it serves
3. **How the question arises** — the chain of reasoning that turns the requirement into a decision

Read the CONTEXT first, then DECISION NEEDED. The CONTEXT is a summary pointer only — the full requirement wording stays in the changes document, per the rule above.

**Status key:** 🔴 Open · 🟡 Awaiting team · 🟢 Decided · ⚪ Withdrawn (cut)

---

## Index

| ID | FR | Decision needed | Status |
|---|---|---|---|
| DC-01 | FR-1.2 | When duration changes, does the activity's content adapt or do the repetitions change? | 🟢 Decided — content-anchored presets |
| DC-02 | FR-1.4 | Does a Quick Routine earn full rewards or reduced ones? | 🟢 Decided — full rewards |
| DC-03 | FR-1.5 | ~~What does `SKIPPED` do to the streak?~~ — no longer needed, skip button was cut | ⚪ Withdrawn |
| DC-04 | FR-1.4 | How does the Quick Routine decide which activities run and at what duration? | 🟢 Decided — shortest duration options for every activity, no budgets and no dropping of activities |
| DC-05 | FR-2.1, FR-2.2, FR-2.3 | Is the wind-down a chain (a gap breaks it) or a checklist (each step counts)? | 🟢 Decided — **B**, chain but explained, applied on both the alive and killed path |
| DC-06 | FR-2.2, FR-2.4 | Which time rule bounds an in-progress session? | 🟢 Decided — **option E** (the team's two-timer design); B struck |
| DC-07 | FR-3.1, FR-3.5 | Should sync status and the vendor-app reminder be in-app only, or in-app plus a morning notification? | 🟢 Decided — in-app plus a morning notification (B) |
| DC-08 | FR-4.2, FR-4.3 | Should a night without sleep data earn XP, given the companion otherwise cannot evolve? | ⚪ Withdrawn — ruled irrelevant (validation requires watch wear) |
| DC-09 | FR-4.5 | How should declared non-wearers be counted in GO2's ≥80% capture measurement? | ⚪ Withdrawn — ruled irrelevant (no non-wearers in validation) · FR-4.5 cut |
| DC-10 | FR-5.1 | How should Noctra determine the user's watch brand: detect, ask, or both? | ⚪ **Withdrawn** — superseded by the Priority 5 restructure; both consumers of the brand are gone |
| DC-11 | FR-5.2 | Should setup guide content be static in the app or server-delivered? | 🟢 Decided — static in the app, built as a list of steps (C); **narrowed to a single generic list** by the restructure |
| DC-12 | FR-5.2 | Should setup use Gadgetbridge instead of the watch maker's own app? | 🟢 **Decided — B**, switch to Gadgetbridge |
| DC-13 | FR-4.3 | If the recap already said "no data" and the data arrives later, should it fire again? | 🟢 Decided — **B**, re-fire once when the state changes |

**Suggested order for the meeting** — two pairs must be decided in sequence:

1. **DC-06 first, then DC-05.** DC-06 sets the outer time boundary a session operates within; DC-05 decides what happens inside it. *(Both now decided — the ordering note is kept for the record. DC-06 → option E, the two-timer design; DC-05 → option A, applied on both paths.)*
2. **DC-10 first, then DC-11.** DC-10 produces the brand value; DC-11 decides where that brand's guide content lives. *(Both are now decided — the note is kept for the record.)*
3. **DC-07, DC-08, DC-09** are independent — any order works.
4. ~~**DC-11 has a missing input, not just a decision:** the team's orientation checklist document. Please bring it.~~ **Resolved by DC-12:** the checklist documented the Huawei/Health Sync sequence, which Gadgetbridge replaces. **It is no longer needed.**
5. ~~**DC-12 cannot be decided in the meeting alone** — it needs someone to run Gadgetbridge on the testers' actual watches first. The decision follows the test.~~ **Now decided: the team has chosen Gadgetbridge (Option B).** The device test is no longer a gate; the known issues listed under DC-12 are accepted risks to watch.

---
---

## DC-01 — Activity content vs. editable duration

**FR-1.2** · **Status:** 🟢 Decided

**CONTEXT — what the requirement is**
- **FR-1.2 lets the user choose how long each activity lasts.** Today every duration is fixed (5–15 minutes each, read-only, taken from the activity library). This requirement makes each one a choice.
- **It came from Priority 1 — "Routine is too long."** The tester said: *"A fixed 30-minute routine is too long on nights when I am already tired."* Letting people shorten individual activities is one of the three ways we fix that (fewer activities, shorter activities, Quick Routine).
- **The requirement itself was easy. The problem is what "longer/shorter" means for three specific activities.** Slow-Paced Breathing, Progressive Muscle Relaxation and Bedtime Stretching are not free-form — they are built from a fixed piece of content (a repeating breath cycle, a repeat cycle, five specific stretches). So a duration choice immediately raises a question the requirement doesn't answer: when the minutes change, does the *content* change or does the *count* change?

**DECISION NEEDED**
When a user changes an activity's duration, should the activity's content adapt to fill the time, or should the number of repetitions change?

**WHY IT MATTERS**
Three of our activities are built from a fixed amount of content:
- **Slow-Paced Breathing** — repeating 4-7-8 cycle (~19s)
- **Progressive Muscle Relaxation** — repeating tense 5s / release 10s cycle (~15s)
- **Bedtime Stretching** — five specific stretches, ~2.5 min of holds

If we stretch the content to fit a longer duration, the guided technique becomes wrong — a 30-minute breathing setting would imply holding the breath for 40+ seconds, which is no longer the 4-7-8 method and is uncomfortable for beginners. It also breaks the on-screen instruction, which is static text reading *"Inhale for 4, hold for 7, exhale for 8."*

**OPTIONS**
- **A)** Fix the segments, vary the repetition count ← recommended
- **B)** Fix the repetition count, vary the segment lengths
- **C)** Leave the content untouched; only the timer changes

**OUR LEAN**
**A.** The technique and the instruction text stay correct, and the total lands close to the chosen duration (9 cycles at 3 min = ~2:51). Accept small slack by stopping at the last complete cycle rather than cutting a breath in half.

**AFFECTED**
Breathing, Progressive Muscle Relaxation, Bedtime Stretching. The other seven activities are open-ended (journaling, reading, showering) or file-length-bound (audio) and are unaffected.

**RELATED**
Duration needs per-activity **minimum and maximum** bounds, not a single global floor — Stretching needs ≥3 min for all five stretches, Breathing should cap around 15 min.

**DECISION**
🟢 **Resolved — adopt content-anchored presets in each activity's natural unit (Option A, refined).**

Duration is no longer free-edited in minutes. Each activity offers a small set of options authored to fit its content, expressed in the unit the activity actually has — cycles for Breathing, muscle groups for PMR, stretches for Stretching, minutes for everything else. Minutes are shown as a **derived** value and remain the unit for the routine total.

*Justification:*
- **The technique stays correct.** Fixing the segments keeps the 4-7-8 method intact and the on-screen instruction (*"Inhale for 4, hold for 7, exhale for 8"*) honest. Option B would stretch a 19-second cycle to fit an arbitrary duration, breaking both.
- **Bad values become impossible.** Presets are authored to be sensible; free editing cannot guarantee that even with min/max bounds (a 30-minute breathing setting ≈ 95 cycles).
- **Fits GO1's "low-cognitive-load" requirement.** Three tappable options is less cognitive load than a slider for a tired user at 11 PM.
- **It removes the question rather than managing it.** Content authored to fit leaves no content-vs-duration gap to defend later.

*Consequences carried into FR-1.2:*
- FR-1.2 reworded from free editing to **option selection**.
- Store step durations in **seconds**; round the total **up** when computing the routine window, so the window never opens late and the routine never runs past target bedtime.
- Audio options are capped at the file's own length.

---
---

## DC-02 — Rewards for the Quick Routine

**FR-1.4** · **Status:** 🟢 Decided

**CONTEXT — what the requirement is**
- **FR-1.4 adds a "Quick Routine" button** on the routine home screen for tired nights — a shorter version of tonight's routine, using the activities the user already saved, with no second routine to configure.
- **It came from Priority 1, same finding as FR-1.2** — *"a fixed 30-minute routine is too long on nights when I am already tired."* Testers explicitly asked for *"a Quick Routine (5 to 10 minutes)."*
- **The requirement says Quick exists. It does not say what Quick pays.** That is the gap. Rewards are the core of GO1's engagement loop (Dream Tokens, streak multiplier, morning XP), so a shorter routine earning a different amount is a real design choice — not a detail.
- **The question arises because both answers have a cost.** Pay less and we penalise exactly the tired-night users the feature exists for. Pay the same and a user could run the shortest possible routine every night for maximum reward-per-minute.

**DECISION NEEDED**
Does completing a Quick Routine earn the same rewards as a full routine, or a reduced amount?

**WHY IT MATTERS**
Rewards are the core of GO1's gamified engagement. If Quick pays less, the users we built it for — the tired-night users — are penalised for using the feature meant to keep them in the loop. If Quick pays full, a user could run the shortest possible routine every night for maximum reward-per-minute.

The second risk is weaker than it sounds: **GO1 measures sleep onset within 30 minutes of target bedtime, not effort.** A user who does a short routine and falls asleep on time has achieved the objective.

**OPTIONS**
- **A)** Full rewards — identical to a full routine ← recommended
- **B)** Reduced rewards (e.g. 50% tokens, full XP)
- **C)** Full tokens, but no streak multiplier growth

**OUR LEAN**
**A.** It is a genuine completion, and reduced rewards would penalise exactly the retention case the feature exists for. Note that this makes **FR-1.2's duration editing** the more interesting lever — a user who shortens their routine still does the full routine, so effort is self-regulated through configuration rather than through reward cuts.

**AFFECTED**
`RewardCalculationUseCase` (base 100 tokens × streak multiplier), morning sleep-tier XP settlement, `RoutineCompletionOverlayFragment`.

**DECISION**
🟢 **Resolved — Option A: full rewards, identical to a full routine.**

*Justification:*
- **It is a genuine completion.** The user ran their routine end to end; only the durations differ.
- **Reduced rewards would penalise exactly the retention case the feature exists for** — the tired-night users Quick Routine was built to keep in the loop.
- **The exploitation risk is weaker than it looks.** GO1 measures sleep onset within 30 minutes of target bedtime, not effort. A user who runs a short routine and falls asleep on time has met the objective; there is no reward available to game that the objective does not already reward.
- **Effort stays self-regulated through configuration.** With FR-1.2's duration editing, a user who shortens their routine still performs the full routine — the lever is the duration choice, not a reward cut.

*Consequence carried into FR-1.4:*
- Quick Routine pays the base 100 Dream Tokens × the streak multiplier, with **no `quick_mode` reduction anywhere** in `RewardCalculationUseCase`.

---
---

## DC-03 — Effect of `SKIPPED` on the streak

**FR-1.5** · **Status:** ⚪ Withdrawn — the skip feature was cut

**CONTEXT — what the requirement was**
- **FR-1.5 would have added a "Skip tonight" button**, recording the night as `SKIPPED` rather than `MISSED`, so the audit and streak logic could tell a deliberate non-performance from an unexplained gap.
- **It came from Priority 1.** One tester asked to be able to skip a routine, alongside the shortening features.
- **The requirement has since been cut** — see the DECISION block below. The context is kept only so the withdrawal is traceable, and so this entry doesn't read as an unexplained gap in the sequence.

**DECISION NEEDED**
When a user skips a night, what happens to their streak?

**WHY IT MATTERS**
This determines whether "skip" is a genuine pressure-release valve or just a relabelled failure. Testers asked for a skip *because* they wanted relief from streak pressure — so a skip that still resets the streak doesn't solve their problem. But a skip that never costs anything lets a user hold a frozen streak indefinitely, which hollows out the mechanic and weakens GO3's requirement of four weeks of continuous use.

**OPTIONS**
- **A)** Neutral — streak neither grows nor resets, it just holds
  Kindest, but skippable forever.
- **B)** Counts as a miss — routes through the existing `applyMissPenalty`
  Honest, but barely different from failing — the thing testers pushed back against.
- **C)** Neutral for one consecutive skip, miss on the second ← recommended
  Gives the tired-night escape hatch while keeping the streak meaningful. Bounded by the existing big-gap rule, which already zeroes a streak after 14 days.

**OUR LEAN**
**C.** *(never applied — the feature was cut before this was actioned)*

**AFFECTED**
~~`RewardCalculationUseCase.applyMissPenalty` (needs a `SKIPPED` branch), `ReconciliationAuditUseCase.determineStatus` (must not flip a closed `SKIPPED` row to `MISSED`), the dashboard's completion cells (fifth visual state), `InsightGenerationUseCase` (exclude skipped nights alongside pending), `RoutineHomeState` and the `hasCompletedSessionForDate` gate.~~
**No longer applies — none of these changes are needed.**

**DEPENDENCY**
Was blocking **FR-1.5**. No longer applies — FR-1.5 was cut.

**DECISION**
⚪ **Withdrawn — we are not building a skip button.**

*In plain terms:* there is no skip feature, so there is no rule left to decide. **The options above were never chosen.**

*Why it was cut:*

- **The complaint was that the routine was too long.** The tester said: *"A fixed 30-minute routine is too long on nights when I am already tired."* Skip does not make anything shorter — it takes the routine away. **Shortening answers the complaint.**
- **Users can already shorten a routine three ways:** pick fewer activities (FR-1.1), pick shorter durations (FR-1.2), or tap Quick (FR-1.4). The shortest possible routine is about **1.5 minutes** — cheaper than finding a skip button.
- **Only one tester asked for a skip**, and they asked for it alongside the shortening features.
- **It would have cost a lot to build:** a new status value, changes in many parts of the code, a new screen and confirmation box, and a guard so the nightly audit does not overwrite it.
- **It would have behaved almost the same as the existing "missed" rule anyway.** We compared them side by side: **both keep the streak on the first occurrence and reset on the second.** So skip would have added framing, but very little real difference.

*What we rely on instead:*

The existing **first-miss grace** already gives users one free night per streak. That is the safety net.

⚠️ **This makes Priority 7 more important.** Testers asked for *"maybe a grace night"* — and they already had one, without knowing it. With skip gone, that hidden grace is now the only relief available, so **telling users about it matters more than ever.**

*Consequences:*

- **FR-1.5 is removed.** It is recorded as a **cut**, not as a decision.
- **There is no `SKIPPED` status anywhere in the system.**
- No fifth dashboard cell, no new status branches, no overwrite guard, no skip button on screen.
- **The streak rule is unchanged:** first miss keeps the streak, a second consecutive miss resets it, and 14 days with no activity resets it.

---
---

## DC-04 — How the Quick Routine decides what runs

**FR-1.4** · **Status:** 🟢 Decided

**CONTEXT — what the requirement is**
- **Same requirement as DC-02 — FR-1.4, the Quick Routine button.** DC-02 settled *what it pays*; this one settles *what actually runs* when the user taps it.
- **The tension:** a routine is a user-authored *sequence* — they chose these activities and this order. Quick has to be shorter, but "shorter" means either removing steps or shortening them, and only the user knows which step is disposable. Their ordering is the only signal we have about that.
- **The concrete example used throughout this concern:**
  > `Breathing 10 → Journaling 5 → Reading 15`, target ~10 min
  >
  > A naive "keep what fits" rule drops **Reading** — or, arranged differently, drops **breathing**, arguably the least disposable activity of the three. Getting this wrong silently deletes a step the user deliberately chose.

**DECISION NEEDED**
When a user starts a Quick Routine, how does the system decide which activities run and at what duration?

**WHY IT MATTERS**
The routine is a user-authored *sequence* — they chose the activities and their order. A Quick Routine must be shorter without destroying that sequence, and it must reliably land near the time target testers asked for (5–10 minutes). The risk on the other side is dropping the wrong step: in one arrangement (`Reading → Journaling → Breathing`), truncation drops **breathing** — arguably the least disposable activity of the three. There is no way for us to know which step is disposable; only the user does, and they have already told us via their ordering.

**OPTIONS**

**A) Prefix truncation** — select the longest initial run of activities that fits the budget; each runs its full configured duration.
> `Breathing 10 → Journaling 5 → Reading 15`, budget 10 → **Breathing only** (10 min). Journaling *and* Reading dropped.
> *Simple to explain, reliably hits the budget — but discards whole steps and can discard the most valuable one.*

**B) Shortest duration options for every activity** — keep the full list, switch each activity to its quickest preset if it isn't already.
> `Breathing 10 → Journaling 5 → Reading 15`, budget 10 → **all three** (1.5 + 3 + 10 = **14.5 min**).
> *Preserves the routine's shape and never drops anything — but blows the budget, because Reading's quickest option is still 10 minutes.*

**C) Hybrid** — run every activity at its shortest option; only if the total still exceeds the budget, drop activities **from the end** until it fits. Never fewer than one step, never cut an activity short.
> `Breathing 10 → Journaling 5 → Reading 15`, budget 10 → drop Reading → **Breathing + Journaling, 4.5 min** ✓
> `Breathing 10 → Journaling 5`, budget 10 → **both, 4.5 min** ✓
> `Reading 25 → Breathing 3`, budget 10 → drop Breathing → **Reading, 10 min** ✓
> *Keeps the shape whenever possible, still honours the time target as a fallback.*

**OUR LEAN**
**C.** Option B is the better *primary* rule — preserving the sequence matters more than hitting an exact minute count, and it is a smaller change (only the duration option changes, not the activity list). Option A is the better *fallback* — without it, "Quick" makes no time promise at all. Dropping from the **end** rather than the start keeps the user's first step, which is the anchor of the ritual.

**ALSO REQUIRED WHICHEVER OPTION WINS**
Show the plan before starting — e.g. *"Quick tonight — Breathing + Journaling · ~8 min"* with Start/Cancel. A dropped step must never be a surprise.

**AFFECTED**
`RoutineHomeFragment` (in-window Quick action), `RoutineViewModel.setupSession` (budget parameter and step selection), the `quick_mode` marker on `routine_sessions`, and the preset options established by **DC-01**.

**DEPENDENCY**
Blocks **FR-1.4**. FR-1.4's wording is currently ambiguous — it reads as though an activity could be cut short mid-execution, which no option does.

**DECISION**
🟢 **Resolved — Option B: shortest duration options for every activity. No time budget, and no activities are dropped.**

*What this means concretely:*
> `Breathing 10 → Journaling 5 → Reading 15` → Quick runs **all three**, each switched to its shortest preset (1.5 + 3 + 10 = **14.5 min**).
> No truncation. No budget. Nothing dropped.

*Consequences carried into FR-1.4:*
- Quick Routine keeps the user's **complete activity sequence**. It changes only the duration option of each step.
- There is **no time budget parameter** — `RoutineViewModel.setupSession` needs no budget argument, and the 5–10 minute target testers asked for is *not* enforced as a hard limit.
- `quick_mode` still marks the session, but **nothing about the step list differs** from a normal run.
- ⚠️ **FR-1.4's current wording must be rewritten.** It reads as though an activity could be cut short mid-execution, which option B never does.

*On the pre-start preview:* the "show the plan before starting" requirement was stated as applying *whichever option wins*, so it stands — but **its original rationale no longer applies.** With option B nothing is dropped, so there is no surprise to prevent; the preview can only communicate that durations will be shortened (e.g. *"Quick tonight — all three, shortest durations · ~14.5 min"*). Whether it is still worth building is open.

*Justification (supplied by the team):*
- **An activity the user carefully picked should not be removed from their routine.** Option C drops steps from the end when the budget cannot be met — the user chose that order for a reason, and taking steps away defeats it.
- **A time budget adds a rule without adding value.** Shortening *every* activity to its quickest option is already enough to give the user a fast way through their routine; capping the total on top of that buys little.
- **It keeps the routine's shape intact.** Quick changes only the durations — the sequence the user authored runs exactly as written.

> **✅ Confirmed by the team: B over C.** The earlier relay read "C over B," but the reasoning described B on all three counts — and the team has now confirmed B directly. Option C is formally rejected: **there is no time budget and no activity is ever dropped.**
> *Consequence accepted:* Quick makes **no promise about landing in 5–10 minutes.** The `Breathing 10 → Journaling 5 → Reading 15` example runs **14.5 min**. Testers' 5–10 minute ask is satisfied only in the sense that the durations are all shortened — the total is not capped.

---
---

## DC-05 — Is the wind-down a chain or a checklist?

**FR-2.1 + FR-2.2 + FR-2.3** · **Status:** 🟢 Decided

**CONTEXT — what the requirements are**
All three sit under **Priority 2 — "Active routine is not protected."** The tester findings were: *"Updates shouldn't interrupt active routines or reset user progress"* and *"the timer should keep running when the app is in the background."*

| FR | What it asks for | Why it's blocked |
|---|---|---|
| **FR-2.1** | Save *when the session started* and *when the current step started*, not just the step number | Whether we need these at all depends on DC-06 |
| **FR-2.2** | When the user comes back to an interrupted routine, resume it sensibly — and never silently throw away steps they already completed | Cannot be worded until we know whether a gap breaks the sequence |
| **FR-2.3** | Keep the timer honest across backgrounding and app restarts, by reading real timestamps instead of an in-memory countdown | Only needed if we count time away; falls away entirely under the checklist option |

- **What happens today:** if you leave a routine and come back, `checkRecoveryState` sorts the gap into three buckets — under 5 minutes resumes where you were, 5–60 minutes **silently restarts at activity one**, over 60 minutes abandons the session.
- **How the question arises:** that 5–60 minute bucket is the suspicious one. It discards progress without saying anything, which from the user's side looks identical to *"the app lost my progress."* But whether discarding is correct depends on what a routine *is* — and that is a product question, not a code question. Until it's answered, none of the three requirements can be written.

**DECISION NEEDED**
When a user returns to an in-progress routine after being away, does the gap **break** the wind-down sequence, or does it **resume** where it left off?

**WHY IT MATTERS**
The routine is not a checklist — it is a sequence that progressively lowers arousal, each step building on the last. If a user leaves for 40 minutes and does something else, that state has dissipated. Returning to "step 3 of 3" gives the *record* of a wind-down without the *effect* of one.

Three consequences of getting this wrong:
- **The user doesn't actually wind down** — boxes ticked, benefit not delivered.
- **The dashboard counts it as a completion night**, polluting the insight that compares routine-completion nights against non-completion nights *(GO3)*.
- **GO1 is unaffected** — it measures sleep onset from the watch, so an ineffective routine still shows up honestly as poor adherence.

**OPTIONS**

**A) Chain — a gap breaks the sequence**
When the gap exceeds a threshold, restart from the first activity. Preserves the wind-down's integrity.
> *But today this happens **silently**, which reads to the user as "the app lost my progress" — most likely why it feels like a defect.*

**B) Chain, but explained** ← recommended
Same restart, but the app says why — e.g. *"You were away for a while — the wind-down has cooled down. Let's start fresh."*
> *The behaviour becomes intentional rather than mysterious, and the wind-down's integrity is preserved.*

**C) Checklist — each step counts whenever it was done**
Resume at the step the user left; steps before it retained; time away not counted.
> *Simplest, smallest change, and closest to existing behaviour (the current <5-minute bucket with the threshold removed). Cost: admits fragmented routines as completions, weakening the completion-vs-non-completion insight.*

**Nested under whichever option wins:**
1. **The gap threshold.** Today's 5 minutes is very tight — the wind-down effect does not die that fast.
2. **On return to the step you left:** preserve the remaining time, or reset to full? *(Today it resets to full, quietly giving back the time spent away.)*

**OUR LEAN**
**B.** The wind-down's integrity matters more than convenience, so both A and B are preferable to C. But a silent reset is indistinguishable from a bug from the user's side — explaining it converts a perceived defect into a designed behaviour.

**HONEST NOTE**
Testers never complained about this rule. Their two complaints were *"updates shouldn't interrupt active routines"* and *"the timer should keep running in the background."* Connecting those to the recovery buckets was an **inference made during analysis**, not tester feedback.

**AFFECTED**
`checkRecoveryState` (the three buckets), `RoutineViewModel` timer ownership, `ResumeRoutineDialogFragment`, `completeSession`, the completion cells in §4.1, and `InsightGenerationUseCase`.

**DEPENDENCY**
Gates **FR-2.1, FR-2.2, FR-2.3**. Settle **DC-06** first — it defines the outer boundary within which this rule operates.

**DECISION**
🟢 **Resolved — Option B: a 5–60 minute gap breaks the sequence. Restart at activity 1, on BOTH paths, with the dialog explaining why.**

*What this means concretely:*
> Return after **under 5 minutes** → resume at the **exact step**, unchanged: silent if the process survived, resume dialog if Android killed it.
> Return after **5–60 minutes** → **restart at activity 1**, whether the process survived or was killed.
> Return after **over 60 minutes** → session cleared by the away timer (see DC-06).

*Why both paths — the substance of this decision:*
> Today the rule runs **only** when the process was killed. `checkRecoveryState` early-returns while the in-memory session is still alive, so a surviving process silently keeps the user's place. **The same 20-minute absence gives two different answers, chosen by whether Android happened to kill the app.** Applying A uniformly removes that — one rule, one answer.

*Consequences carried into FR-2.1 / FR-2.2 / FR-2.3:*
- FR-2.2's rule becomes **uniform across process lifetimes** — there is no separate alive-path behaviour to specify.
- ⚠️ **Cost accepted:** the surviving-process path **loses a convenience it has today.** Backgrounding for 20 minutes currently returns you to your exact step for free; under this decision it will not.
- ⚠️ The progress loss is now **deliberate and visible rather than accidental** — `pendingResumeStepIndex = 0` on both paths, and the existing dialog already renders it as *"Resume at Step 1 of N."*

*Rejected:*
- **C (checklist)** — no tester feedback asked for it; the "wind-down must be contiguous" argument was already flagged in this concern as *an inference made during analysis, not feedback.* It would also make a fragmented routine count as a full completion, weakening GO3's completion-vs-non-completion contrast.

*Justification (supplied by the team):*
- **Nobody asked to change the rule.** The validation record contains no complaint about the 5–60 restart — testers cannot see internal buckets.
- **Consistency beats accidental convenience.** Two answers to one question is not a defensible design, even when one answer happens to favour the user.

*Why the reason line (A → B):*
> **✅ Confirmed by the team.** Option A alone would have restarted **silently** — which is precisely the complaint this concern opened with (*"from the user's side looks identical to the app lost my progress"*). B differs from A by **one line of copy on a dialog that already exists**: today it already renders *"Resume at Step 1 of N"* and *"Away for ~N min"*, so the restart is visible but unexplained. The line adds the **reason**:
>
> > *"You were away a while, so the wind-down has cooled. Let's start fresh."*

*Finding note:* the tester line *"keep the timer running in the background"* has been **disregarded by the team.** Priority 2's remaining work is therefore driven by internal consistency, not by that request.

---
---

## DC-06 — Which rule bounds an abandoned session

**FR-2.2 + FR-2.4** · **Status:** 🟢 Decided

**CONTEXT — what the requirements are**
- **FR-2.4 (already final)** says update prompts must never interrupt a running routine — each is *"deferred until the session completes **or the routine window closes**."* Note the bolded phrase: **that phrase is the whole question.** It names a boundary but never defines which clock sets it.
- **FR-2.2 (blocked)** is where an interrupted routine resumes — the requirement DC-05 also gates. DC-06 sets the *outer edge* of the rule; DC-05 decides what happens *inside* it.
- **Where it came from:** Priority 2, the tester complaint that updates interrupt active routines. Fixing that meant adding deferral logic — and deferral needs an "until when."
- **How the question arises:** the system already has **three different clocks** all claiming to define when a session is over, and they disagree (table below). Rather than pick one quietly, this is being put to the team — because whichever clock wins becomes the single definition of "tonight is over," and FR-2.2, FR-2.4 and FR-2.1 all key off it.

**DECISION NEEDED**
Three separate time rules govern a session today. Which one should be the single bound on an in-progress session?

**WHY IT MATTERS**
The rules disagree with each other, so the system can behave inconsistently depending on which fires first:

| Rule | Threshold | Effect |
|---|---|---|
| Session timer (in-memory) | 60 min from session start | Cache cleared, session `Exited` |
| Cache-gap heuristic (recovery) | >60 min since last activity | Safety-net cleanup, session abandoned |
| Morning cleanup (`MainActivity.onResume`) | 8 hours | Clears stale cache, routes to analytics |

The first two overlap and conflict — one counts from *session start*, the other from *last activity*, so a resumed session can hit one and not the other. FR-2.4 also needs a definite answer, since updates are to be deferred "until the session completes **or the routine window closes**."

*(The 8-hour morning cleanup has a different purpose — day-rollover housekeeping — and should stay regardless of this decision.)*

**OPTIONS**

**A) Keep all three as they are**
> No work. *The conflict remains; recovery behaviour stays unpredictable.*

**B) The routine window close is the single bound** — `target bedtime + 60 minutes`
> *Recommended.* The window is already the system's own definition of "tonight is over" — a routine started at 21:30 has no legitimate claim at 00:30. It also gives FR-2.4 an exact phrase to key on.

**C) A single fixed 60 minutes from session start**
> Simplest to implement; the session timer already does this. *But it ignores the window entirely, and would end a routine that is still legitimately inside its window.*

**D) The inactivity rule is the bound** ← *raised by the team, not in the original set*
> A session ends when the user has been away longer than the threshold — which is **exactly what `checkRecoveryState` already does.** FR-2.4's gate reads the persisted cache, and the inactivity rule is what clears it, so no new machinery is needed.
> *Rewords FR-2.4 as "until the session completes or is abandoned." Behaviour-based, not clock-based — it gives no definition of "tonight is over."*

> ⚠️ **Correction to WHY IT MATTERS, from the team's review:** options **B and C do not actually race.** The session timer is *in-memory* and lives only while the process is alive; the cache-gap check runs *once per process on resume* from a persisted timestamp — i.e. after process death. They take turns rather than overlap. And because last activity cannot precede session start, if both were ever live the session timer would always reach zero first. The "conflict" was overstated.

**OUR LEAN**
**B.** It removes a heuristic that conflicts with the session timer, and it composes cleanly with FR-2.4's deferral rule. The in-memory session timer then becomes what it should have been — a foreground safety net rather than an expiry authority.

**AFFECTED**
`checkRecoveryState`, the 60-minute session timer in `RoutineViewModel`, `MainActivity` morning cleanup (unchanged), `RoutineWindowProvider`, and the update deferral condition in FR-2.4.

**DEPENDENCY**
Blocks the final wording of **FR-2.2** and **FR-2.4**.

> **Update from FR-2.4's rewording:** FR-2.4 no longer says *"or the routine window closes"* — that was option B's language. It now ends deferral on **completion, app termination, or the resume dialog being offered**, so **FR-2.4 no longer presumes any of these options.**
>
> It is still gated here for one reason only: **condition 3's threshold.** How long "away" is before a session is abandoned rather than offered back is exactly what this decision sets. Pick option D (the inactivity rule) and that threshold is the existing one; pick B and the cache-clearing behaviour changes.

**DECISION**
🟢 **Resolved — Option E: the team's two-timer design. Both timers persisted.**

*The design:*

| Timer | Counts | Runs while | On expiry |
|---|---|---|---|
| **In-session** | 60 min of time actually inside the session | the session is in the foreground | session destroyed |
| **Away** | 60 min of continuous absence | the app is backgrounded or killed | session destroyed → user lands on the routine home |

> **Either** timer expiring destroys the session. The away timer **resets on return**; the in-session timer's behaviour while backgrounded is the one open confirmation below.

*Why this is the right answer — it fixes the actual defect:*
> The original premise of this concern ("three clocks conflict") was **overstated**, on the team's own correction: the session timer is in-memory and lives only while the process is alive, while the cache-gap check runs once per process after death — *they take turns rather than race.* And #1 and #2 are **one rule with two delivery mechanisms**, not two rules: both call `onSafetyNetExpired()`, and `lastActivity` can never precede session start, so the gap check can never fire before the session timer would have.
>
> **The real defect was that the outcome depended on whether Android killed the process.** Persisting both timers removes that: the check now runs on every return, alive or killed, and gives the same answer.

*Rejected:*
- **B (routine window close)** — ❌ **struck.** The window governs **opening**, never closing — `isTimeInWindow` gates Begin and nothing else. B's only hook was FR-2.4's old phrase *"or the routine window closes,"* and FR-2.4 has since been reworded to drop it.
- **A (keep all three)** — the conflict was already disproved, so "keep them" no longer names a decision.
- **C (fixed 60 from session start)** — superseded; E keeps a total cap but makes it survive process death.
- **D (inactivity only)** — ❌ it **drops the ceiling** on session length. Nothing would then stop an actively-used session running for hours.

*Consequences carried into FR-2.1 / FR-2.2 / FR-2.3:*
- **FR-2.1's wording must change.** It currently says *persist session start and step start.* E needs **in-session elapsed** and an **away-since timestamp** instead. The **step start is still required** — it is what lets the activity timer be reconstructed after a cold start rather than restarted.
- **FR-2.3 survives, with a rewritten rationale.** Its stated justification was the tester line *"keep the timer running in the background,"* now disregarded. It remains necessary because **the away timer cannot exist without persisted clock instants.**
- **FR-2.4 is unaffected** — already final, and already free of any presumption about which bound wins.

> **✅ Confirmed by the team: the in-session timer PAUSES while backgrounded.** It accumulates only time actually spent inside the session, so a session is capped at **60 minutes of real use** rather than 60 minutes of wall-clock.
> *Rejected — reset:* giving each visit a fresh 60 would let a user background for 55 minutes, return, background again… indefinitely, and the in-session clock would never expire. That defeats the ceiling the timer exists to provide.

---
---

## DC-07 — How should sync status and the vendor-app reminder be delivered?

**FR-3.1 + FR-3.5** · **Status:** 🟢 Decided · ✍️ *wording later set by **DC-12** — the app to open is **Gadgetbridge**, not a watch maker's app*

**CONTEXT — what the requirements are**
- **FR-3.1 (already final)** shows the user the sync outcome. The app already computes one of five results every time it syncs — `Synced`, `NoData`, `PermissionDenied`, `HealthConnectUnavailable`, `Failed` — and **has never shown any of them.** This requirement is pure presentation: stop throwing the answer away.
- **FR-3.5 (blocked)** is the morning reminder to open the watch's health app. It exists because of a hard platform limit: **Noctra cannot make the watch sync.** Data only reaches Noctra after the vendor app pushes it into Health Connect. The single action that unblocks the pipeline is *the user opening their watch's health app* — and that has to reach them before they open Noctra.
- **Where it came from:** Priority 3 — *"Sleep data is slow to sync or does not show up."* Tester: *"I have to open and close the app to see if the data has synced."*
- **How the question arises:** FR-3.1 and the FR-3.6 banner both live **inside** the app, so they only ever reach someone who already opened it. The tester's complaint is solved by those two. But the deeper problem — a user who never opens Noctra — isn't. Only a notification reaches them, and a notification has a real cost: fatigue, and a second daily message alongside the wind-down alarm. That trade-off is what needs deciding.

**DECISION NEEDED**
Where does the user see the sync state, and should the morning reminder to open the watch's health app be a **notification** or **in-app only**?

**WHY IT MATTERS**
The tester's complaint was *"I have to open and close the app to see if the data has synced"* — the state was invisible. But there is a second, harder problem underneath it: **a user who never opens Noctra cannot be helped by anything inside Noctra.** The one action that actually unblocks the pipeline (open the vendor health app) has to reach them *before* they open ours.

Placement matters too — the inline sync already runs on the first open of the companion tab, which is the natural moment to show status. But a status you only see after opening the app can't prompt someone who hasn't opened it.

**OPTIONS**

**A) In-app only — dashboard, morning recap, and the FR-3.6 banner**
> No new notification work. The persistent banner keeps the state visible across the main surfaces, so the tester's *"open and close to check"* workaround is largely addressed **without** any notification.
> *Still cannot reach a user who never opens Noctra.*

**B) In-app + morning notification** ← recommended
> A short notification on the existing morning channel telling the user to open their watch's health app. Reaches users who haven't opened Noctra.
> *Channels and the `POST_NOTIFICATIONS` permission already exist, so no new permission work. Risk: notification fatigue — this would be a second daily notification alongside the wind-down alarm.*

**C) Dedicated sync status surface** — a screen or banner with last-synced time, state, retry, and vendor-app link
> Most complete, most work.
> *Only worth it if A or B proves insufficient in testing.*

**OUR LEAN**
**B**, with two safeguards: keep the notification short, and send it **only when data is actually missing** — never on nights where the sync already succeeded. It is the only option that reaches the user at the moment the problem exists. Hold **C** back until testing shows A+B are insufficient.

**AFFECTED**
§2.6 (notification channels and delivery), §3.1 (`SyncResult` surfacing), §4.1 (Last Night panel and trend placeholder), §2.2 (morning recap), the `main_graph` banner surface (FR-3.6), `CompanionViewModel`.

**DEPENDENCY**
Gates **FR-3.5** only. FR-3.1, FR-3.2 and FR-3.6 all work in-app regardless of this decision and can be finalised without it.

**DECISION**
🟢 **Resolved — Option B: in-app surfaces plus a morning notification.**

*Justification:*
- **It is the only option that reaches a user who never opens Noctra.** The single action that unblocks sync is the user opening their watch's health app — and an in-app message can only ever reach someone who already opened ours. Option A leaves that person untouched.
- **It costs almost nothing to build.** Both notification channels are already registered at app startup, and `POST_NOTIFICATIONS` is already requested after onboarding — so there is no new permission work.
- **The safeguards from our lean apply:** the notification stays **short**, and it is sent **only when data is actually missing** — never on a night where the sync already succeeded. That keeps it a signal rather than a daily nag.
- **Option C is held back** until testing shows A + B are insufficient. A dedicated status surface is the most complete answer and the most work; there is no evidence yet that it is needed.

*Consequences carried into FR-3.5:*
- FR-3.5 is finalised **as a notification** on the existing morning sleep-score channel, not as in-app only.
- **§2.6** gains the delivery path (this was already flagged as pending DC-07 in Priority 3's ripple effects).
- **FR-5.5:** the channel and trigger are configured **once** and shared with the setup instruction screen — never separately.
- **FR-3.6's banner and FR-3.1's message are unaffected** — they are in-app surfaces and were never alternatives to this. The banner reaches a user who opened Noctra; the notification reaches one who hasn't. Both now exist.
  > ⚠️ **Superseded since:** **FR-3.6 (the banner) was cut.** DC-07's answer stands — in-app **plus** morning notification — but the in-app side is now **FR-3.1 only** (dashboard + morning recap). Nothing about the notification changes.

*Note:* FR-3.1, FR-3.2 and FR-3.6 were already final and are unchanged by this — DC-07 gated only FR-3.5. *(Since amended: **FR-3.6 was later cut** — see the note above. FR-3.1 and FR-3.2 stand.)*

---
---

## DC-08 — Should a night without sleep data earn any XP?

**FR-4.2 + FR-4.3** · **Status:** ⚪ Withdrawn — question ruled irrelevant

**CONTEXT — what the requirements are**
Both sit under **Priority 4 — "Wearing the watch to sleep is uncomfortable."** *6 of 15 testers* named watch wear as the main thing that could stop them using Noctra every night.

- **FR-4.2** says a night with **no sleep record is a normal, supported state** — not an error. Routine, Dream Tokens, streak, Sleep Shop and the profile all keep working, and analytics must not coerce the night into a pass or a fail. *(Most of this already works; it's written down as a requirement so a later refactor doesn't break it.)*
- **FR-4.3** says the app must **say so out loud** — tell the user that sleep scoring, sleep-based XP and sleep insights are unavailable *tonight*, instead of showing an empty screen. Today a no-data night produces **no morning recap at all**, which is indistinguishable from the app being broken.
- **How the question arises:** FR-4.2 says the system "continues as normal" without sleep data — but that isn't quite true, and the gap is the companion. **XP is written only on a morning sleep record, and the routine deliberately pays no XP.** So a user who never wears a watch earns Dream Tokens forever and **XP never** — and since XP drives companion evolution, their companion is frozen permanently. The requirement as drafted quietly promises something the code doesn't deliver. Fixing it means paying XP for a night nobody measured, which collides with XP meaning "your sleep was measured."

**DECISION NEEDED**
When a user completes their routine on a night with no sleep record, should they earn XP at all?

**WHY IT MATTERS**
This is the single biggest consequence of Priority 4, and it is not visible from the Section 4 draft.

XP is the only currency that drives companion evolution, and XP is paid **exclusively** by the morning sleep tier — `xp_accrued` is written only on a sleep record, and the routine deliberately pays no XP. So a user who doesn't wear a watch earns Dream Tokens forever and XP never. **Their companion is frozen at whatever stage it reached.**

6 of 15 testers named watch wear as their main barrier. If those users get no companion progress at all, a core reward loop is closed to **40% of the sample** — and it is closed *silently*, with no message explaining why.

The constraint on the other side is real: GO2 structurally requires genuine sleep data. Paying sleep-derived XP for a night with no sleep would be paying for a measurement nobody took.

**OPTIONS**

**A) No XP on a no-data night** *(current behaviour)*
> Companion stalls for non-wearers. Honest — XP keeps meaning "your sleep was measured, and here is the result."
> *Silent, and a large cohort loses a core reward with no explanation.*

**B) Routine-based XP on a no-data night**
> XP for routine completion and a hit target bedtime, instead of sleep quality.
> *XP stops meaning sleep. The tier thresholds (160 / 80 / −100) would need a second, unrelated scale, and the recap would show a number not comparable to any other night.*

**C) A fixed, clearly-labelled no-data XP, lower than any sleep tier** ← recommended
> A flat amount, explicitly presented as **not a sleep measurement** — earned for completing the routine and hitting the target bedtime, i.e. the GO1 signals we genuinely have.
> *Needs careful wording so it never looks like a sleep score.*

**D) Decouple companion evolution from XP**
> A separate progression path for non-wearers.
> *Two systems to build, explain, and balance. Most work by a distance.*

**OUR LEAN**
**C**, with three safeguards:
1. The amount is **fixed and flat** — no tiering, no dependence on anything unmeasured.
2. It is labelled in the recap as **routine credit, never as sleep XP**, and never shown on the sleep-score gauge.
3. It does **not** write to `sleep_records` or create a row where none exists.

> **Note on GO2 integrity:** GO2 measures *capture rate* (nights with a record ÷ active nights). **XP is not in that formula**, so paying XP does not touch GO2's measurement. What it touches is the *meaning* of XP.

**AFFECTED**
§4.1 XP settlement (`xp_accrued` semantics and the settlement path) · §2.2 morning recap · companion evolution · `reward_ledger` (§1.4).

**DEPENDENCY**
Gates the wording of **FR-4.2** and the XP portion of **FR-4.3**. FR-4.1, FR-4.4 and FR-4.5 are unaffected and can be finalised without it.

**DECISION**
⚪ **Withdrawn — the question was ruled irrelevant. No XP change is introduced; current behaviour stands.**

*The team's reasoning:*

- **The finding behind it is a validation concern, not an MVP concern.** "Wearing the watch to sleep is uncomfortable" is about whether we can measure against **GO2** — not about a defect in the product itself.
- **The problem does not arise during validation**, because participants are required to wear their smartwatches. If everyone wears a watch, there are no no-data nights caused by non-wear, and the companion never stalls.
- **Therefore no rule is needed** for paying XP on a night with no sleep record.

*Consequences:*

- **No routine-credit XP is built.** `xp_accrued` continues to be written only on a sleep record; the routine continues to pay no XP.
- **FR-4.2 was removed as unnecessary** — it stated behaviour the app already has, so it never belonged as a requirement. Its two-column table lives in Priority 4's *What the system does today*, and the companion-not-evolving fact is recorded there and here.
- **FR-4.3 becomes final** — its existing wording already says sleep-based XP is unavailable tonight, which is now the correct and final wording.
- **FR-4.1 (band-fit guidance) and FR-4.4 (analytics stay honest) are unaffected.**

⚠️ **Honest record — this finding is scoped out, not solved.** 6 of 15 testers named watch wear as their main barrier to nightly use. Requiring participants to wear watches means the case doesn't appear in the measurement; it does not mean the barrier is gone. **FR-4.1's band-fit guidance remains the partial mitigation.** If this project moves past validation toward real users, DC-08 should be reopened — the silent companion stasis is still real behaviour in the code.

*Original options (never chosen):* A no XP · B routine-based XP · C fixed labelled no-data XP · D decouple evolution from XP.

---
---

## DC-09 — How should non-wearers be counted in GO2's capture measurement?

**FR-4.5** · **Status:** ⚪ Withdrawn — question ruled irrelevant

**CONTEXT — what the requirement is**
- **FR-4.5 lets a user declare "I don't wear a watch to bed,"** and saves that choice as a field on `user_profiles`. Without it, the app cannot tell a deliberate non-wearer apart from a broken watch or a revoked permission — so it would be guessing, and guessing misclassifies people.
- **Where it came from:** Priority 4, the same 6-of-15 watch-wear finding. Some users genuinely cannot wear a watch overnight; the app currently has no way to know that.
- **Note what this requirement does *not* do:** it changes **no runtime behaviour**. Non-wearers still get `NO_DATA` nights — nothing is fabricated to make them look like contributors. The flag only affects how numbers are *reported*.
- **How the question arises:** the flag exists to feed **GO2 — ≥80% nightly sleep data capture among active users**, calculated as *nights with a sleep record ÷ active nights*. A committed non-wearer contributes **0% every night while remaining an active user.** So this single counting choice can push GO2's result either way — including them makes the objective harder through no fault of the feature, excluding them makes it easier by removing precisely the people the feature cannot help. Both are defensible; neither should be decided quietly, and it must be declared *before* results are seen rather than after.

**DECISION NEEDED**
GO2 requires **≥80% nightly sleep data capture among active users**. If a user declares they will not wear a watch, do they stay in that denominator, leave it, or get reported both ways?

**WHY IT MATTERS**
This is a measurement-validity decision, and it will be read as one.

GO2's formula is *nights with a sleep record ÷ active nights*. A committed non-wearer contributes **0% every night while remaining an active user**. Including them makes the objective harder to reach through no fault of the feature; excluding them makes it easier by removing precisely the people the feature cannot help.

Neither is wrong on its own. **What is wrong is doing it quietly.** This has to be declared before results are seen, or it reads as moving the goalposts after the fact.

There is a second, subtler risk: if the app *tells* users they are excluded, it hands them permission to stop trying — which could reduce wear rate among people who would otherwise have tolerated it.

**OPTIONS**

**A) Count everyone** — denominator = all active users
> The strictest reading of "among active users." Non-wearers drag it down.
> *The objective then measures watch tolerance as much as it measures Noctra's sync reliability.*

**B) Exclude declared non-wearers, report them separately**
> Denominator = users who intend to wear a watch. Captures whether the pipeline works for people using it as designed. *(This is the Section 4 draft's implied position.)*
> *Must be pre-declared and the excluded group must still be reported, or it looks like cherry-picking.*

**C) Report both figures, exclude no one** ← recommended
> Publish the capture rate for **all active users** *and* for **wearers only**, side by side, always.
> *Two numbers to explain; slightly more work in reporting.*

**OUR LEAN**
**C.** It removes the argument entirely — nothing is hidden, and the reader can see both the pipeline's reliability *and* the wear-rate problem. It also avoids the trap in option B, where an exclusion quietly becomes a reason not to report the harder number.

Whichever is chosen, the decision must be written down **before** the four-week measurement period, not after.

**AFFECTED**
Section 4 measurement plan (field 8 of Priority #4) · FR-4.5 · any reporting of capture rate. **No runtime behaviour changes** — this affects how numbers are reported, not what the app does.

**DEPENDENCY**
Gates the final wording of **FR-4.5**. FR-4.1 through FR-4.4 are unaffected.

**DECISION**
⚪ **Withdrawn — answered by the same reasoning that closed DC-08.**

*The team's reasoning:*

If validation participants are required to wear their watches, **there are no declared non-wearers during the measurement period.** The denominator question — count them, exclude them, or report both — never arises, because the group it applies to does not exist in the study.

*Consequences:*

- **No counting rule is needed for GO2.** The capture rate is measured over watch-wearing participants as-is.
- **Nothing about the measurement changes** — GO2's formula (*nights with a record ÷ active nights*) stays exactly as written.
- ⚠️ **FR-4.5's fate needs confirming — see the note below.**

⚠️ **Open question on FR-4.5:** that requirement exists for one purpose only — letting a user declare non-wearer status **so GO2's reporting can account for them.** With the counting question gone, the declaration has no consumer during validation. **Should FR-4.5 be cut, the way FR-1.5 was?** Or kept as a schema field for use beyond this phase? This is not yet decided.

*Original options (never chosen):* A count everyone · B exclude and report separately · C report both figures.

---
---

## DC-10 — How should Noctra determine the user's watch brand?

**FR-5.1** · **Status:** ⚪ **Withdrawn — superseded by the Priority 5 restructure**

> ### ⚠️ This decision was withdrawn after it was made
>
> **DC-10 was closed 🟢 (Option D: detect, pre-select, confirm).** That answer was correct for the question as asked. **The question no longer exists.**
>
> **What killed it:** Priority 5 was restructured. The per-brand guided setup became a **generic instruction screen** — one step list for every user — so *which guide to show* no longer needs a brand. Gadgetbridge pairs many brands directly, which removes the reason the app had to know in the first place.
>
> **Every consumer is gone:**
> - ~~which guide to show~~ → the guide is generic
> - ~~FR-3.4's vendor-app launch~~ → FR-3.4 was dissolved into FR-3.1, whose message has no launch path
> - ~~split by watch brand~~ → nothing left to split by, and the column never shipped
>
> **What is withdrawn with it:** the `watch_brand` column on `user_profiles` — a schema change that would have shipped with a single discriminating value and no reader.
>
> **Reopen condition:** only if **DC-12 lands on the vendor path** rather than Gadgetbridge *and* setup steps turn out to differ materially by brand. If so, reopen **DC-10 together with FR-5.1 and FR-5.2** — not one without the others.
>
> ✅ **That condition can no longer trigger.** DC-12 chose **Gadgetbridge**, which is brand-agnostic — so there is no brand to store and no picker to rebuild. FR-5.1 stays cut permanently unless the path itself is reversed.
>
> *Full record: `Noctra Design Changes & Requirements.md`, Priority 5.*

**Original context, kept for the record:**

**CONTEXT — what the requirement is**
- **FR-5.1 finds out which watch the user owns and saves it** as a new `watch_brand` field on `user_profiles`. Today **no brand exists anywhere in the data model** — the app genuinely does not know what watch its user has.
- **Where it came from:** Priority 5 — *"Huawei setup is complicated."* Huawei users needed two extra apps (Huawei Health and Health Sync) plus account settings, and some hit package conflicts that pushed them to sideload from Huawei's own store. The fix is a per-brand setup guide — and a guide needs to know the brand.
- **Why it must be stored on the server, not locally:** the measurement plan reports onboarding completion and setup failures **split by watch brand**, which is a query across all users. A local preference would be invisible to that query.
- **It has a second consumer, which is the easy thing to miss:** FR-3.4 (the "open your watch's health app" prompt, already final) currently **guesses** — it tries every known vendor package in turn because it can't know the brand. A stored brand fixes that too, so this decision improves Priority 3 as well as Priority 5. *(**Since withdrawn** — FR-3.4 is now a plain message with no launch button, so Priority 3 no longer uses the brand. The brand's remaining consumers are FR-5.2's guide selection and split-by-brand reporting.)*
- **How the question arises:** we need the value, and there are three ways to get it — detect it, ask for it, or both. Each fails differently. Detection finds nothing for a first-time user who hasn't installed anything yet — *which is exactly the person the guide exists for*. Asking adds friction and can be answered wrong, silently showing the wrong guide. So the choice is about which failure we'd rather have.

**DECISION NEEDED**
How should Noctra find out what watch the user owns: **detect** it from installed applications, **ask** them directly, or **both**?

**WHY IT MATTERS**
The app currently has no idea what watch its user owns — there is no brand field anywhere in `user_profiles`. Everything in Priority 5 (which guide to show, which vendor app to launch) and part of Priority 3 depends on answering this.

It also feeds measurement: the plan requires onboarding completion and setup failures **reported split by watch brand**, so whatever is chosen must produce a stored, queryable value.

The tricky case is the user who owns a watch but has **not yet installed its companion app** — which is precisely the person the setup guide exists for. Detection finds nothing for them.

**OPTIONS**

**A) Detect from installed vendor packages**
> Zero UI, zero friction — one `PackageManager` query per known vendor app.
> *Finds nothing for a first-time user with nothing installed — the exact audience for this feature. Ambiguous when more than one is present.*

**B) Ask with a brand picker, placed inside the guide rather than as a new onboarding step**
> Certain, one tap, and users do know what watch they own.
> *Adds a screen; the user must recognise their brand name; a wrong selection silently shows the wrong guide.*

**C) Add brand selection as a new onboarding step**
> Most visible, hardest to skip.
> *`onboarding_step` is a stored int with a cold-start resume remap table (1–5 → destinations). Adding a step changes that table and the resume logic — and adds friction to a flow that already offers a skip path.* **(Now superseded: the restructure removed skip from both health screens, so there is no skip path left in onboarding.)**

**D) Detect, pre-select, and let the user confirm** ← recommended
> Run the package query, pre-select whatever it finds, show the full list for confirmation. Detection works → one tap. Nothing detected → the list is already open, so still one tap.
> *Two mechanisms instead of one.*

**OUR LEAN**
**D.** Detection costs a single query and removes a step in the common case, while confirmation guarantees we never silently show the wrong guide.

The stronger argument for D: the stored brand has a **second consumer**. FR-3.4 currently launches vendor apps by trying every known package precisely because Noctra can't know the brand — a confirmed brand fixes that too. So this decision isn't only about the guide. *(**Since withdrawn** — FR-3.4 lost its launch button; the decision still stands on the guide and on reporting.)*

**AFFECTED**
§1.2 onboarding · §1.3 health settings · §1.4 settings · `user_profiles` schema · ~~FR-3.4's vendor-app launch~~ *(dissolved — FR-3.1 has no launch path)* · the split-by-brand measurement plan.

**DEPENDENCY**
Gates **FR-5.1**. FR-5.2 uses the resulting value to pick guide content but its structure is independent; FR-5.3, FR-5.4 and FR-5.5 are unaffected.

**DECISION**
🟢 **Resolved — Option D: detect, pre-select, and let the user confirm — placed at the head of the setup guide.**

*How it was reached:* the team first chose **C** (a brand picker as a new onboarding step), then asked what **D** would add. Clarified that **D is not a placement — it is a behaviour**: detection plus pre-selection sits on top of whichever placement is chosen. The team then moved to **D**, keeping **C's placement**.

> ⚠️ **Placement later revised by the onboarding merge** (recorded after this decision was closed): the setup guide was folded into onboarding, replacing *Health Education*, so a separate picker step became redundant. The picker now sits at the **head of the guide** — which is **option B's placement carrying option D's behaviour**. The behaviour decision is unchanged; only where the picker lives moved.

*What happens:*
1. The picker sits at the **head of the setup guide**, which is onboarding step 3 in place of *Health Education*.
2. One `PackageManager` query per known vendor app runs on entry.
3. Whatever is detected arrives **already selected**; the full list is shown for confirmation.
4. **Nothing detected → the list is simply open.** Still one tap. This is the first-time-user-who-owns-nothing-installed case — the exact audience the guide exists for — and they just tap their brand.
5. The user can always override the pre-selection, and the choice is persisted to `user_profiles.watch_brand`.

*Justification:*
- **Detection costs a single query** and removes a step in the common case; confirmation guarantees we never silently show the wrong guide. Neither A nor B alone gives both.
- **A alone fails for the person the feature exists for** — a user with nothing installed yet. **B alone adds a screen everyone must pass through** even when we already know the answer.
- ~~**The stored brand has a second consumer.** FR-3.4 currently tries every known vendor package because Noctra can't know the brand. A confirmed brand fixes that too — so this decision pays off in Priority 3 as well.~~ **Withdrawn after the fact:** FR-3.4 became a **plain message with no launch button**, so Priority 3 no longer uses the brand. The decision itself is unaffected — its remaining justification stands on the guide (FR-5.2) and split-by-brand reporting.
- **It produces a stored, queryable value**, which the measurement plan needs for reporting split by watch brand.

*Consequences carried into FR-5.1:*
- **No new onboarding step — onboarding stays at 5 stored steps.** The picker lives inside the guide and the guide replaces *Health Education*, so the remap keeps its exact shape: `1 → Activity Library, 2 → Routine Sequencing, 3 → Setup Guide, 4 → Health Grant, 5 → Summary`. Only the fragment behind step 3 changes.
- **Cost: none.** Originally this decision was expected to move the remap table, the `updateStep` calls and the resume logic — that was its main stated expense. The onboarding merge removed it entirely.
- **Schema:** `user_profiles` gains `watch_brand`.
- **Rejected:** A (detect only — fails for the guide's core audience), B's *behaviour* (ask only, no pre-fill — forces a screen when detection already knows; note B's *placement* was later adopted), C-on-its-own (ask only, no pre-fill — the version originally picked before D was clarified).

---
---

## DC-11 — Where does setup guide content live, and who keeps it correct?

**FR-5.2** · **Status:** 🟢 Decided — **narrowed by the Priority 5 restructure**

> ### ⚠️ This decision was narrowed after it was made
>
> **DC-11's answer stands (Option C: static in the app, structured as a list of steps, one generic screen rendering whichever list it is handed).** What changed is the *scope*: the restructure removed **per-brand lists**.
>
> - **There is now exactly one list**, shipped with the build. No brand branching, no picker, no second list to maintain.
> - **The step schema still has to be designed** before the first list is written — that cost was never removed, only the branching around it.
> - **Adding a brand later means adding a list again**, which is the same cheap change DC-11 was built for. If that day comes, DC-11 does not need re-deciding.
>
> **Also narrowed:** the missing-input warning below (the orientation checklist) now **depends on DC-12**. It matters only if the vendor path wins; under Gadgetbridge the checklist is no longer an input to this decision.
>
> ✅ **Resolved by DC-12:** the team chose **Gadgetbridge**, so the orientation checklist is **no longer an input** — the step list is the four-step Gadgetbridge path, not the Huawei/Health Sync sequence.
>
> *Full record: `Noctra Design Changes & Requirements.md`, Priority 5.*

**CONTEXT — what the requirement is**
- **FR-5.2 moves the setup instructions *into* the app** — one generic, step-by-step guide (originally: for the user's specific watch), each step naming the action and offering a deep link to the right app or store listing. Today setup knowledge lives **entirely outside the system**: an orientation session plus a checklist document, which a user has no access to at 11 PM when setup fails.
- **Where it came from:** Priority 5 — *"Huawei setup is complicated."* Tester: *"I had to download another health app just to connect my Huawei Health app to Noctra."*
- **Why it carries weight:** setup failure blocks **all three objectives at once** — no setup means no sleep data (GO2), and no sleep data means no nightly loop (GO1). This isn't a cosmetic screen.
- **How the question arises:** the guide is *content* — Huawei changes their app, Health Sync changes its connection flow, store listings move, and a wrong step doesn't cause a visual bug, it causes **setup failure**. So the real question underneath is *who fixes a wrong step, and how fast.* Shipping an app update is slow but needs no infrastructure; server content is fast but adds fetching, caching, offline handling, and a way for content to drift from what the app actually does.
- ⚠️ **Separate from this decision — a missing input, not a design question:** FR-5.2 also needs **the team's actual orientation checklist document.** The step list currently in the requirement was reconstructed from the validation finding, not read from the source. Please bring it — this FR can't be finalised without it regardless of how DC-11 is decided.
  > ✅ **Moot since DC-12:** the team chose **Gadgetbridge**, which replaces the entire Huawei/Health Sync sequence the checklist documented. **FR-5.2 is now final with a three-step Gadgetbridge list, and the checklist is no longer an input to this project.**

**DECISION NEEDED**
Is the per-brand guide **hardcoded into the app**, or **delivered from the server**?

**WHY IT MATTERS**
This content goes wrong. Huawei changes their application, Health Sync changes its connection flow, store listings move. A wrong step doesn't produce a cosmetic bug — it produces **setup failure**, and setup failure blocks all three objectives at once: no setup means no sleep data (GO2), and no sleep data means no nightly loop (GO1).

So the real question is **who fixes a wrong step, and how fast.**

Static content is corrected by shipping an update. Noctra already has a self-update pipeline outside the Play Store, so updates are possible — but a user has to accept one, and the team may not be able to ship on the day Huawei changes something.

Server content is corrected by editing a row, with no release. But it adds fetching, caching, offline behaviour, and a place for content to disagree with what the app actually does.

**OPTIONS**

**A) Static in the app**
> No new infrastructure. The guide works offline, matches the app exactly, and ships with the version that was tested.
> *Any correction needs a release; four brands means four code surfaces to maintain.*

**B) Server-delivered from Supabase**
> Correct a wrong step by editing a row — fastest response to vendor changes.
> *New fetch path, caching and offline handling, and content can drift from app behaviour with no compile-time check either way.*

**C) Static for Huawei now, structured as data so it can move later** ← recommended
> Keep the first guide in code while there is exactly one of it, but represent it as a **list of steps** — each with an action, an optional deep link, and a checkable flag — rather than as a hardcoded screen.
> *Defers the delivery decision rather than making it.*

**OUR LEAN**
**C**, and inclined to stay static through the MVP. The reason: there is only one guide, the self-update pipeline already exists, and adding a server content path for four weeks of measurement is machinery the project does not yet need.

**The safeguard is the structure, not the delivery.** If a guide is a data list rather than a screen, moving to server delivery later changes *where the list comes from* rather than requiring a rewrite. That part should be decided now regardless of this concern's outcome.

**AFFECTED**
§1.2 / §1.3 guide host · any new content-fetch path · offline behaviour · §2.7 self-update pipeline (indirectly).

**DEPENDENCY**
Gates **FR-5.2's implementation shape**. FR-5.1, FR-5.3, FR-5.4 and FR-5.5 are unaffected.

**DECISION**
🟢 **Resolved — Option C: static in the app, structured as a list of steps.**

*What this means:* guide content ships with the build — **no server, no content-fetch path** — but it is stored as **data**, not as a hand-built screen.

- Each brand contributes **its own list of steps**, however long it needs to be.
- Each step carries a few fields: **text**, an **optional deep link**, and an **optional checkable flag**.
- One **generic screen** renders whichever list it is handed. It does not know or care which brand it is drawing.

*Justification (supplied by the team):*
- **It's more efficient.** Adding a second brand means adding a list — not new screen code and a new layout.
- **Moving to server delivery later changes only where the list comes from.** The rendering screen stays untouched. Option A would mean rebuilding every guide.
- **There is only one guide right now**, so the delivery decision stays deferred rather than premature — which was option C's whole point.

*Rejected:*
- **A (hardcoded screen)** — the same delivery answer, but every future brand and any later server move would mean rebuilding the screens.
- **B (server-delivered)** — adds a fetch path, caching, offline handling, and a place for content to disagree with app behaviour, all to serve one guide during four weeks of measurement.

*Consequences carried into FR-5.2:*
- FR-5.2's implementation shape is **a static guide rendered from a list of steps**.
- **The step schema must be designed up front:** text, optional deep link, optional checkable flag. Small, but it has to exist before the first guide is written.
- **No content-fetch path.** §2.7's self-update pipeline remains the correction route for a wrong step.
- ~~⚠️ **FR-5.2 is still provisional** — it also awaits **the team's orientation checklist document**, a missing input rather than a design question. The step list in the FR was reconstructed from the validation finding, not read from the source.~~
  > ✅ **Resolved:** DC-12 chose **Gadgetbridge**, so FR-5.2's step set is now written directly (three steps) and the FR is **final**. The orientation checklist is no longer an input.

---

---

## DC-12 — Should setup use Gadgetbridge instead of the watch maker's own app?

**FR-5.2 · Status:** 🟢 **Decided — Option B, Gadgetbridge**

> ### ✅ Closed by team decision
>
> **The team has decided to go forward with Gadgetbridge.** Setup pairs the watch straight to Gadgetbridge, which writes sleep data into Health Connect — replacing **both** the watch maker's app **and** Health Sync.
>
> **What this unblocks:** FR-5.2's step content, the help-center article content, and the wording of FR-3.1 / FR-3.5 (*"open your watch's health app"* → *"open Gadgetbridge"*). It also **closes DC-10's reopen condition for good** — with Gadgetbridge there is no brand to store, so the brand picker stays cut.
>
> **Device test:** run, and it passed — **sleep data landed in Health Connect**. Confirmed on **Huawei**; install required **sideloading**. Issue #6453 and the first-night-after-pairing problem are **not yet re-verified**.

**CONTEXT — what the requirement is**
- **Priority 5's finding: setting up a Huawei watch was too hard.** Testers needed two extra apps (Huawei Health and Health Sync) plus a few account settings — *even after* an orientation session and a checklist.
- Almost all of that difficulty lives **outside Noctra**. Noctra cannot make it shorter; until now the plan was only to make it *legible*.
- While looking for a way around it we found **Gadgetbridge** — a free, open-source Android app that pairs with many watches **directly** and writes sleep data straight into Health Connect.
- That would replace **both** the watch maker's app **and** Health Sync.
- **How the question arises:** every setup instruction written so far assumes the watch maker's path. If Gadgetbridge works, those instructions are wrong — and two apps too long. Priority 5 cannot be finished until this is settled.

**DECISION NEEDED**
Should setup use **Gadgetbridge** (pair straight to the watch, write to Health Connect), or keep the **watch maker's app + Health Sync** path?

**WHY IT MATTERS**
It decides what the setup screen says, what the help center articles say, and what the morning notification tells people to open.

Gadgetbridge removes two apps, an account, and a page of account settings — the exact things testers complained about. But it puts a third-party open-source app in the middle of the data pipeline: **if it breaks, Noctra gets no sleep data.**

**OPTIONS**

**A) Keep the watch maker's app + Health Sync**
> What has already been written up: install the vendor app → sign in → account settings → install Health Sync → connect → grant → open the vendor app to sync.
> *Proven, no new dependency. But it is the exact thing testers found too hard, and nothing inside Noctra makes it shorter.*

**B) Switch to Gadgetbridge**
> Install Gadgetbridge → pair the watch → turn on Health Connect export → grant Noctra permission.
> *Four steps instead of seven. No vendor account, no account settings, no package conflicts.*
> *But device support is uneven, sleep-sync bugs are open right now, and it is usually installed from F-Droid or GitHub rather than the Play Store — which risks bringing back sideloading friction.*

**C) Offer both paths**
> The setup article lets the user choose whichever fits their watch.
> *Covers watches Gadgetbridge does not support. But it is two setups to write, test and keep alive.*

**OUR LEAN**
**B — but only after a short test on the actual test devices.**

This cannot be settled by reading. Someone should:
1. Install Gadgetbridge on two or three of the testers' real watches
2. Pair it and sleep one night
3. Confirm the sleep data lands in Health Connect

If it lands → **B**. If it doesn't → **A**, which is already fully written up.

**One reassurance:** GO2 only needs sleep **duration, heart rate and movement** — *not* sleep stages. Gadgetbridge's weakest area on Huawei is sleep stages, so the risk is smaller than it first looks.

**Known issues to check during that test**
- **Issue #6453** — a Huawei GT 4 wrote only a single sleep segment to Health Connect (open as of July 2026).
- Gadgetbridge's own note: *the night after first pairing may not be picked up* in sleep sync.
- Whether Gadgetbridge is installable from the Play Store on the test devices, or needs sideloading.

**AFFECTED**
FR-5.2 (the actual setup steps) · the help center articles · **FR-3.1 / FR-3.5 wording** — *"open your watch's health app"* becomes *"open Gadgetbridge"* *(FR-3.6's wording is moot — the banner was cut)* · Priority 5's finding itself.

**DEPENDENCY**
Blocks the Priority 5 rewrite. FR-3.x wording can stay as written until this closes.

It also decides **DC-10's fate**: Gadgetbridge makes setup mostly brand-agnostic, so the brand value may have no consumer left. If A is chosen instead, brand may matter again.

**DECISION**
🟢 **Option B — switch to Gadgetbridge.**

*Justification:* Gadgetbridge removes **exactly** what the testers complained about — two extra apps, a vendor account, and a page of account settings — and replaces them with one install and a pair. It also makes setup **brand-agnostic**, which is what makes the restructure to a single generic instruction screen (and the withdrawal of the brand picker, DC-10) coherent rather than merely convenient. Finally, the data requirement is modest: GO2 needs sleep **duration, heart rate and movement**, *not* sleep stages — and sleep stages are where Gadgetbridge is weakest on Huawei, so the practical risk is smaller than it first looks.

*Device test — run, and it passed:*
- ✅ **Sleep data landed in Health Connect.** This was the gate on the decision, and it cleared.
- **Watch confirmed: Huawei** — the only brand verified so far. Other brands remain untested.
- ⚠️ **Install was by sideloading** — no Play Store install on the test device. That makes sideloading the **known** path rather than an open question, and it is real friction for the audience (see FR-5.2).

*Risks still open after the test:*
- **Issue #6453** — a Huawei GT 4 wrote only a single sleep segment to Health Connect (open as of July 2026). **Not yet re-verified.**
- Gadgetbridge's own note: *the night after first pairing may not be picked up* in sleep sync. **Not yet re-verified.**
- A third-party open-source app now sits in the middle of the data pipeline — **if it stops working, Noctra gets no sleep data.** This one is permanent; it is what the choice means.

*What follows from it:* the orientation checklist and the Huawei/Health Sync sequence **cease to be inputs to this project**. FR-5.2's step set becomes the three-step Gadgetbridge path (the fourth step DC-12 originally listed — granting Noctra's permission — is onboarding step 3, which happens before the instruction screen opens). DC-10's reopen condition can no longer trigger, and DC-11's checklist dependency is resolved.

---

## DC-13 — If the recap already said "no data" and the data arrives later, should it fire again?

**FR-4.3** · **Status:** 🟢 Decided

**CONTEXT — what the requirement is**
- **FR-4.3 makes the morning recap fire on nights with no sleep record**, saying what is unavailable (sleep score, XP) and what to do about it.
- **Where it came from:** today `CompanionViewModel` emits the recap only *"when last night's record exists"* — so on a no-data night the user gets nothing at all, which looks exactly like a broken app.
- **How the question arises:** the recap is stamped **by date** — once it has shown for a date it cannot fire again that day. That stamp is what stops it nagging on every resume. But it has a side effect: if the recap said "no data" at 8 AM, and the user then opened their watch app and data arrived at 10 AM, **the recap never comes back.** The score exists, the user did exactly what the message asked, and the app says nothing. They would only find the score by navigating to the Progress dashboard.

**DECISION NEEDED**
When a recap has already shown a no-data message for a date, and sleep data for that date arrives later, should the recap fire again?

**WHY IT MATTERS**
The recap is the main way a sleep score reaches the user — the moment with the gauge and the XP line. Delivering "no data" and then never delivering the actual score is a broken promise.

**OPTIONS**

**A) Accept it** — the stamp stays date-only. The score is still on the dashboard for anyone who navigates there. No second popup, ever.

**B) Re-fire once, when the state changes** — stamp the recap with *what was last shown for that date* instead of merely *that something was shown*.
- Shown "no data" → a record later arrives → **fire again with the score**
- Shown a score → never fires again for that date
- "No data" never re-fires on its own, so it still cannot nag

**C) Never stamp no-data recaps** — the recap would re-fire on every resume until data arrives. Too noisy.

**OUR LEAN**
**B.** The second popup lands at the moment the user has just fixed their sync — it is good news, not a nag. And it is safe: sleep records are never deleted, so the state can change only once (no-data → score). That means **at most two recaps per date**, and the second is only ever an upgrade.

**AFFECTED**
FR-4.3 (the stamp rule plus two acceptance criteria) · `CompanionViewModel` recap emission · §2.2 of the SDD.

**DEPENDENCY**
None — independent of DC-12. It changes only *when the recap is shown*, never what is captured or what XP is awarded: `xp_accrued` is written only when a sleep record exists, so a record arriving late computes XP normally, the first time.

**DECISION**
🟢 **Option B — re-fire once, when the state changes.**

*Justification:* the recap's job is to deliver the score. The no-data message is a substitute, not the deliverable — so once the real thing exists, it should be delivered. The date stamp's purpose was always to prevent repetition, and re-firing on a genuine state change is not repetition.
