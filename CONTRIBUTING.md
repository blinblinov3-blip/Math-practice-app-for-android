# Contributing content (any grade, any level)

Every generator, lesson and standard is checked automatically by
`app/src/test/java/com/example/GeneratorPropertyTest.kt`. It discovers every standard and
sub-skill in every catalog under `app/src/main/assets/curriculum/`, so a new grade is tested
the moment its JSON and generators exist. Run it before committing:

    ./gradlew testDebugUnitTest --offline --tests com.example.GeneratorPropertyTest

## Grade packs

All content now lives in **grade packs** (`app/src/main/assets/packs/`). A new grade, or a
whole new curriculum, is a new pack: a `manifest.json` plus a `content.json` with standards,
lessons, problem templates, conceptual items, formulas and optional GeoGebra applets – no
Kotlin needed. See [docs/GRADE_PACKS.md](docs/GRADE_PACKS.md) for the format and the
step-by-step "Adding a pack" guide. Every pack is checked by `PackValidator` and by the
grade-agnostic suites (`GeneratorPropertyTest`, `MathAccuracyAuditTest`, `AnswerRevealTest`).

* Standard codes must be unique across all packs (progress is keyed by code + pack id).
* Write math in student-facing text as `$…$` LaTeX (rendered offline with KaTeX).
* Keep `docs/THIRD_PARTY.md` up to date when adding a library or asset.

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

## Exact math and rounding (every generator, every grade)

A learner must never be marked wrong for a correct answer, or right for a wrong one. These rules are enforced by
`MathAccuracyAuditTest` (it audits every generator, all grades, many seeds) and `AnswerGraderTest`.

- **No integer division in an answer.** `base * height / 2` on `Int` silently truncates (7 × 5 / 2 became 17, the
  right answer is 17.5). Use `MasteryNumberFormat.exact(num, den)` (exact decimal or reduced fraction) or the exact
  `Rational` / `ExactExpr` helpers in `domain/math`, or choose parameters so the division is whole and say so.
  Never build an answer from `Double` arithmetic and print it raw.
- **Rounding is always stated.** If an answer is rounded, the question text must say how:
  "Round to the nearest tenth / hundredth / whole number / cent." If the answer is an exact value that has no finite
  decimal (2/3, 16/9), the question must ask for a fraction or give a rounding place; the sanitize guard appends
  "Give an exact fraction … or round to the nearest hundredth." when a generator forgets, but the generator should
  state it itself. A stored answer with more decimals than the stated place is a bug.
- **Exact grading, tolerance only when rounding is asked.** `AnswerGrader` compares exact rationals, so 17.5, 17.50,
  35/2, 17 1/2 and "17.5 cm²" are the same answer and 17 is not. Do not add rounded decimal aliases ("0.1111" for 1/9,
  "2.5" for everything): equivalent forms are accepted automatically. A named place ("nearest tenth") accepts the exact
  answer and the correctly rounded one; "approximately" allows half a unit in the answer's last place.
- **Show your work exactly.** Every `a op b = c` written in `formulaDisplay` or `solutionSteps` is recomputed with exact
  arithmetic by the audit; the written steps must be true.
- Add the new generator's arithmetic to nothing else: the audit and grading checks pick it up automatically from the
  catalog. If a generator needs a prompt wording the checks do not know, extend `MathAudit` rather than skipping it.

## Never show the answer before the learner submits

A problem must not give away its answer. This is enforced by `AnswerRevealTest` (every generator, many seeds)
and a Compose test on the problem screen.

- [ ] `formulaDisplay` is a general relationship (`A = b × h`, `4x = 16`), never the worked computation
      (`11×4=44`, `(1/2)×7×5=17.5`). Put the arithmetic in `solutionSteps`, which appear only after Check Answer.
- [ ] `hint` names a strategy ("Area = base × height"), never the numeric result, and is shown only after
      Show Hint. `PreSubmitCopy` strips a leaking formula or hint sentence as a last-line net; write them correctly
      yourself.
- [ ] The prompt, visuals, graphs, tables, labels, accessibility text and placeholder text must not contain the
      computed answer (numbers that are givens in the prompt are fine). Multiple-choice options may include the
      correct choice.
