# Contributing content (any grade, any level)

Every generator, lesson and standard is checked automatically by
`app/src/test/java/com/example/GeneratorPropertyTest.kt`. It discovers every standard and
sub-skill in every catalog under `app/src/main/assets/curriculum/`, so a new grade is tested
the moment its JSON and generators exist. Run it before committing:

    ./gradlew testDebugUnitTest --offline --tests com.example.GeneratorPropertyTest

## Checklist for a new standard / sub-skill

**Lesson (JSON)**
- [ ] `lesson.explanation`, `recap`, `watchOut` (≥1), `workedExample` filled; no placeholder text; no sentence over ~45 words.
- [ ] `rulesAndWhy` on the standard: at least 2 rules, each with a non-empty `why`
      (state the rule *and* the reason it works, so a learner can handle variations).
- [ ] `teachingOrder`, `unit`, `unitTitle`, `prerequisites`; `requiresStandards` only names real codes; no cycles.
- [ ] Copy the JSON to `app/src/test/resources/curriculum/` (a test checks the copies match).

**Procedural generator (`RpMasteryGenerators` / `Grade6MasteryGenerators`)**
- [ ] Use `MasteryNumberFormat.exact(num, den)` for any quotient: never `a.toDouble() / b` printed raw.
      It gives a terminating decimal or a reduced fraction, never 2.6667 or NaN.
- [ ] Use `fraction`, `trimNumber`, `money` / `moneyAliases` for display; no `.0`, no unreduced fractions.
- [ ] Choice items: 3–5 distinct options, the correct answer exactly once, every distractor tagged
      with a misconception id and explanation, and no distractor equal to (or accepted as) the answer.
      Pick parameters so a distractor formula cannot collide with the answer (e.g. avoid `x = 1`, `rate = 1`).
- [ ] BASIC / MEDIUM / HARD produce visibly different numbers or structure; 40 seeds give real variety.
- [ ] MIXED_CHECK and REVIEW items carry no hint.

**Understanding items (`ConceptualGenerators`)**
- [ ] At least 3 templates using at least 2 concept types (why, valid step, property, allowed move,
      spot the error, transfer, always/sometimes/never).
- [ ] Multiple choice, every wrong option tagged with the misconception it reveals plus a short explanation.
- [ ] Each template varies across seeds at every difficulty.

`GeneratorGuards.sanitize` is a last-line safety net (dedupes options, re-adds a missing answer,
drops a "distractor" that equals the answer). It is not a substitute for a correct generator:
the property test runs on raw generator output.

The only standards exempt from the Rules & why / understanding-item requirement are the three
legacy Grade 7 RP pilot standards (`LEGACY_WITHOUT_CONCEPTUAL_CONTENT`); that list is frozen and
the test fails if it grows.
