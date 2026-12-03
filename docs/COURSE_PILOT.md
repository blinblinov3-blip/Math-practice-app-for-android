# 8.0 pilot: one IM lesson

The app ships one complete lesson, IM 6–8 Math Grade 6 Unit 1 Lesson 1 "Tiling the Plane", inside the
Today / Lessons / Progress / Practice shell. The 7.x Grade 6 pack is retired (code kept, switched off by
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
lesson opens, with the last path preselected. Both paths end with the same check: 3 How + 2 Why.

## Mastery (BKT), per skill and per track

Skills: `g6.1.1.tile-compare`, `g6.1.1.area-meaning`; each has a How and a Why track.
Parameters: p(L0) 0.10, p(T) 0.10, p(S) 0.10, p(G) 0.25 for choice/select, 0.15 for typed.
A hinted answer counts as incorrect (OATutor convention). Mastered when: How ≥ 0.95 and Why ≥ 0.95, at least
5 answers, correct How on at least 2 tiers, and at least 2 correct Why answers (no-hint answers only).

## Reviews (FSRS-6)

java-fsrs default weights, desired retention 0.95, no learning/relearning steps, fuzz off.
Rating: Again if any answer in the session was wrong, Hard if all correct but hints were used, else Good.
Stages: Not started → Learned (lesson done) → Practiced (a later session) → Mastered → Retained
(FSRS Review state, stability ≥ 30 days, ≥ 2 successful reviews).

## Session rules

* Lesson check / skill check: BKT update; mastery granted when the rule above holds (FSRS card starts, rated Good).
* Review (due card): 1 How + 1 Why, rated together at the end; a wrong answer demotes the skill.
* Practice (5 mixed): never promotes; a wrong answer on a mastered skill demotes it (BKT wrong + FSRS Again).
* Explore items: graded exactly, never scored.

## Upgrade from 7.x

On first launch of 8.0, if any old learner data exists (answers, standards, lessons, sessions, placement,
streak), a notice explains the change. "Not now" keeps everything and keeps the course locked; the notice
returns on the next launch. "Continue" goes through the 3-step safe reset (typed RESET plus a 5 s countdown).
Only then is everything erased (`clearAllTables` + learner preferences); the theme is kept. A fresh install
gets no notice. Room migration 20→21 only adds the four course tables.
