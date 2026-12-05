# 8.1 pilot: one IM lesson

The app ships one complete lesson, IM 6–8 Math Grade 6 Unit 1 Lesson 1 "Tiling the Plane", inside the
Today / Lessons / Test / Endless / Progress shell (8.0 had a Practice tab; 8.1 split it into Test and Endless). The 7.x Grade 6 pack is retired (code kept, switched off by
`BuildConfig.COURSE_PILOT` / `CoursePilot.enabled`).

Source of truth for content: `tools/course/author_lesson_6_1_1.py` (generates `lesson.json`, the content pool,
`course.json`, `skillModel.json`, `bktParams.json`; asserts arithmetic and distractors).
`tools/course/build_eedi_subset.py` builds the Eedi subset.

## Content format (OATutor content pool + extensions)

`content-pool/<problemId>/<problemId>.json` (title, body, `variabilization`, `oer`, `license`) and
`steps/<stepId>/<stepId>.json` (`stepBody`, `stepAnswer`, `problemType` TextBox / MultipleChoice /
MultipleSelect, `answerType`, choices) with `tutoring/<stepId>DefaultPathway.json` (hints and scaffolds,
`dependencies`, as in OATutor). Extensions: `track` (how/why), `tier` (1–3), `figure` (drawn by the app),
`unit`, `misconceptions` (`answer`/`selected`/`missed`/`onlyOne` rules with feedback and an Eedi id),
`workedSteps` (expressions traced after submit), `explanation`, and `bottomOut` on pathway entries.

Rules enforced by `CoursePackValidator` and `CourseLeakAudit` (tests run them over every variant):
bottom-out hints come last and are locked until after Check; a numeric answer never appears in pre-submit
text unless the prompt itself gives it; hints never pair a choice with a verdict word; scaffold answers never
equal the question's answer; explanation and worked steps are post-submit only.

## Lesson

Sections: Warm-up (both, 2 min), Explore (Full, 15), Key idea and rules (both, 2), Check (both, 5),
Wrap-up (Full, 2), Summary (both, 1). Short ≈ 10 min, Full ≈ 27 min. The chooser is shown every time the
lesson opens, with the last path preselected. Both paths end with the same check: 3 How + 2 Why. The check is for learning: it updates the BKT evidence
but never changes mastery. Finishing the lesson unlocks its Test.

## Mastery (BKT), per skill and per track

Skills: `g6.1.1.tile-compare`, `g6.1.1.area-meaning`; each has a How and a Why track.
Parameters: p(L0) 0.10, p(T) 0.10, p(S) 0.10, p(G) 0.25 for choice/select, 0.15 for typed.
A hinted answer counts as incorrect (OATutor convention). Mastered when: How ≥ 0.95 and Why ≥ 0.95, at least
5 answers, correct How on at least 2 tiers, and at least 2 correct Why answers (no-hint answers only).

## Test (decides mastery)

One Test per lesson, unlocked once the lesson is done. Constants in `domain/MasteryTest.kt` (`TestConfig`).

* Adaptive: at least `MIN_HOW` 5 How and `MIN_WHY` 2 Why questions, at most `MAX_QUESTIONS` 12. After the
  minimums it stops as soon as every skill is decided: MASTERED (the rule above holds and the skill had at least
  one How and one Why question in this Test) or NOT_MASTERED (even all-correct answers to the unused questions
  can't reach the rule within the remaining budget). Undecided at the limit counts as not mastered.
* The Test starts from the stored evidence capped at `START_CAP` 0.90, so its own answers decide: from the cap one
  clean correct answer passes 0.95 and one wrong answer drops to about 0.56.
* Questions: never the same problem twice in one Test, no two problems that give each other away
  (`Planner.conflicts`), missing How tiers first, then the least-seen variant. When the remaining slots only just
  cover the minimums, only those tracks are asked.
* No hints (`HINTS_IN_TEST` false). No verdict until the end. Then: the score, each skill's result
  (Mastered / Still mastered / Not mastered any more / Not mastered yet) and a review of every question with its
  answer, feedback, worked steps, explanation and the (folded) hints. Grading is the same exact grading as lessons.
* `RETAKE_IMMEDIATELY`: if not mastered, "Retake with new questions" is offered straight away.
* Leaving part-way asks first; nothing changes (answers are stored as attempts but mastery is only applied at
  the end).
* Mastery transitions at the end: newly mastered → `masteredAt` + FSRS card rated Good; mastered and passed →
  Good (+1 successful review); mastered and failed → demoted (FSRS Again, +1 lapse); not mastered and failed →
  no change.

With the 6.1.1 pool (9 How and 13 Why check items; 8.1 added the Why items w9–w13) a learner who answered the lesson check
correctly masters both skills in about 11 questions; all-wrong stops at the minimum 7.

## Mastery checks (FSRS-6)

java-fsrs default weights, desired retention 0.95, no learning/relearning steps, fuzz off. A mastered skill's
card says when it is due; Today then shows a review Test for that lesson (`REVIEW_MIN_HOW` 3 How +
`REVIEW_MIN_WHY` 2 Why, at most `REVIEW_MAX_QUESTIONS` 10). Mastery never decays silently: it changes only when a
Test or review Test is taken. Display: Not started / Learning / Mastered plus a progress bar, never a percentage
(`domain/MasteryDisplay.kt`).

## Endless (tier only)

Constants in `domain/Endless.kt` (`EndlessConfig`). Questions only from completed lessons, one after another, with
hints and immediate feedback. One overall tier (`SCOPE_OVERALL`; stored as DataStore key `endless_<scope>`, so per-topic
tiers only need a new scope): Beginner → Novice → Intermediate → Advanced → Elite. Elite stays locked
(`ELITE_UNLOCKED` false) until Grades 7–8 exist. Each level serves its own content tiers (Beginner 1–2 …
Advanced 3–2). A clean correct answer earns 20 points (±10 per tier above/below the level's target, at least 5),
a hinted one 5, a wrong one costs 10; 100 points moves up a level. The tier drops only after
`DEMOTE_AFTER_MISSES` 3 misses in a row (landing at 50 points). The screen shows the level name and a bar, never
the number. Endless never changes BKT or mastery. Every third question is a Why question (`HOW_PER_WHY` 2); no problem
repeats within 4.

## Hints after Check

After a correct answer the hints fold behind "Show hints (n)"; after a wrong answer (lessons and Endless) they stay
open. In the Test review they start folded. The bottom-out hint stays locked until Check.

## Session rules

* Lesson check: BKT evidence only; never changes mastery.
* Test / review Test: see above; the only thing that moves mastery.
* Endless: Endless tier only.
* Explore items: graded exactly, never scored.

## PhET download

The pinned PhET build is downloaded on request and checked against its pinned size and SHA-256. 8.0 failed on
every device because Cloudflare's edge injects its Web Analytics beacon (361 bytes, before `</body>`) when the
request's `Accept` includes `text/html`, which HttpURLConnection's default does. 8.1 sends `Accept: */*` and a
User-Agent; if the beacon is still injected, exactly that one script tag is removed and the size and hash are
checked again. Anything else is rejected. Failures are logged with tag `PhetDownload`.

## Upgrade from 8.0

Mastery, BKT evidence and FSRS cards are kept. Old "practice", "skill_check" and "review" attempt rows still load.
The Endless tier is new (DataStore, no Room migration) and starts at Beginner. A reset also clears Endless.

## Upgrade from 7.x

On first launch of 8.0, if any old learner data exists (answers, standards, lessons, sessions, placement,
streak), a notice explains the change. "Not now" keeps everything and keeps the course locked; the notice
returns on the next launch. "Continue" goes through the 3-step safe reset (typed RESET plus a 5 s countdown).
Only then is everything erased (`clearAllTables` + learner preferences); the theme is kept. A fresh install
gets no notice. Room migration 20→21 only adds the four course tables.
