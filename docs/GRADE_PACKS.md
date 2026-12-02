# Grade packs

A **grade pack** is everything the app needs to teach one grade: its units, standards and
sub-skills, lessons (with Rules & why), conceptual "why" questions, problem generators,
formulas and optional interactive diagrams. The app core (mastery engine, spaced review,
grading, Progress tab) is grade-agnostic and works over whatever packs are installed.

Shipped today (in `app/src/main/assets/packs/`):

| Pack id | Grade | Status | Content |
|---|---|---|---|
| `ccssm-grade-6` | 6 | `available` | All 29 Grade 6 standards in 8 units (built-in Kotlin generators) |
| `ccssm-grade-7-rp-preview` | 7 | `preview` | The existing 7.RP preview standards (shown as "Coming soon"; no new content) |

A test-only data pack lives in `app/src/test/resources/packs/test-sample-pack/` and is a
complete working example of a pack written purely in JSON.

## Layout

```
assets/packs/
  index.json                 ["ccssm-grade-6", "ccssm-grade-7-rp-preview", ...]
  <pack-id>/
    manifest.json            required
    content.json             data-only packs: standards, templates, conceptual items, formulas, applets
```

`GradePackRegistry.load` reads `index.json`, loads each pack, and skips (with a log line) any
pack that fails to parse, needs a newer app (`minAppVersionCode`) or a newer
`schemaVersion`. One broken pack never takes down the others.

## manifest.json

| Field | Meaning |
|---|---|
| `id` | Unique, stable pack id. Progress rows store it. Never rename a shipped pack. |
| `grade` | Grade number shown in the grade selector. |
| `title`, `subtitle` | Display text. |
| `version` | Pack content version (semver string). |
| `schemaVersion` | Pack format version. Current: **1** (`PackFormat.SCHEMA_VERSION`). |
| `minAppVersionCode` | Oldest app build that can run the pack (11 = app 7.4). |
| `order` | Position in the grade sequence; also the gating order. |
| `status` | `available` (playable) or `preview` (listed as "Coming soon"). |
| `track` | Packs on the same track gate each other in `order` (e.g. `ccssm`). |
| `gate` | `{ "allMastered": true, "retainedFraction": 0.8 }` – what unlocks the **next** pack. |
| `requiresPacks` | Other pack ids whose standards this pack's prerequisites may reference. |
| `plugin` | Optional id of a Kotlin generator plugin (see below). Omit for data-only packs. |
| `curriculum` | Built-in packs only: `{ "files": [...], "grade": 6 }` – reuse existing curriculum JSON filtered by grade. |
| `content` | Data-only packs: the content file (default `content.json`). |
| `formulas`, `applets` | May live in the manifest or in `content.json`. |
| `capabilities` | Informational: `katex`, `geogebra`, `symbolic-answers`. |
| `license` | Content licence / attribution string. |

## Standards, units and lessons

`standards` uses exactly the same schema as `curriculum/grade6_mastery.json` (parsed by
`RpMasteryJson`): `code`, `grade`, `clusterCode`, `clusterTitle`, `officialWording`,
`prerequisites`, `teachingOrder`, `unit`, `unitTitle`, `rulesAndWhy[]` and `subSkills[]` with a
`lesson` (`explanation`, `whyItMatters`, `watchOut[]`, `recap`, `workedExample`,
`realWorldApplication`). Units appear on the Progress tab in `unit` order, standards in
`teachingOrder`.

**Standard codes must be unique across all installed packs** – mastery progress is stored per
standard code, together with the owning `packId` column (Room v20). Use a pack-specific prefix for
non-Common-Core content (e.g. `SAMPLE.5.A.1`).

## Math markup (KaTeX)

Any student-facing string may contain inline math in `$…$`, written in LaTeX
(`$A = \frac{1}{2}bh$`). The app renders it offline with the bundled KaTeX (no network),
shows a plain-text version until rendering is ready or if it fails, and reads a spoken version
to screen readers. The no-answer-leak checks run on the plain form of the markup, so
`$\frac{35}{2}$` counts as 35/2.

## Problem templates (data-only generators)

```json
{
  "id": "add-fractions",
  "subSkill": "SAMPLE.5.A.2.add-fractions",
  "inputType": "NUMERIC",                    // or "CHOICE"
  "params": {
    "a": [1, 5],                             // whole-number range, all difficulties
    "b": { "BASIC": [2, 4], "MEDIUM": [3, 8], "HARD": [5, 12] },
    "k": { "choices": [2.5, 3.5] },          // or per difficulty: {"choices": {"BASIC": [...]}}
    "s": { "expr": "a + b" }                 // derived value
  },
  "constraints": ["a < b", "gcd(a, b) == 1"],
  "prompt": "Add {a}/{b} + {c}/{d}.",
  "answer": "a/b + c/d",                     // exact expression over the params
  "format": { "type": "fraction" },          // "exact" | "decimal" + "places" | "fraction"
  "unit": "cm²",                             // optional accepted unit suffix
  "formula": "a/b + c/d = (ad + cb)/bd",
  "hint": "Rewrite both fractions with a common denominator first.",
  "steps": ["Common denominator: {=lcm(b, d)}", "{a}/{b} + {c}/{d} = {=a/b+c/d|fraction}"],
  "distractors": [
    { "answer": "(a+c)/(b+d)", "misconception": "added_denominators",
      "explanation": "Adding the denominators changes the size of the pieces." }
  ]
}
```

* Expressions use the exact-rational **MathExpr** language: `+ - * / ^ %`, comparisons,
  `&& || !`, `abs min max gcd lcm floor ceil round(x, places) sqrt`. All arithmetic is exact
  fractions – no floating-point error.
* `{name}` inserts a parameter, `{=expr}` a computed value, `{=expr|fraction}` as a fraction.
* `decimal` answers add "Round to the nearest tenth." (etc.) to the prompt automatically;
  `fraction` adds "Give your answer as a fraction in simplest form."
* Constraints are retried up to 300 samples; an unsatisfiable template fails the validator.
* `CHOICE` templates show the answer plus the distractors; each wrong option keeps its
  misconception tag so mistakes show up under "Most-missed mistakes".
* The hint and formula must not reveal the answer: every generated problem passes the shared
  `PreSubmitCopy` / `GeneratorGuards` leak checks.

## Conceptual items

```json
{ "standard": "SAMPLE.5.A.1", "type": "WHY", "params": { "l": [2, 9], "w": [2, 9] },
  "constraints": ["l != w"],
  "prompt": "Why does a {l} by {w} rectangle have an area of {=l*w} square units?",
  "correct": "It has {l} rows of {w} unit squares",
  "why": "Area counts unit squares: {l} rows with {w} in each row.",
  "wrong": [ { "answer": "Because {l} + {w} = {=l+w}", "misconception": "added_sides",
               "explanation": "Adding sides does not count squares." } ] }
```

Each standard needs at least 3 conceptual items covering at least 2 types (e.g. `WHY`,
`WHICH_RULE`, `ERROR_ANALYSIS`). They feed the "Understanding" accuracy on the Progress tab.

## Formulas

```json
{ "id": "triangle-area", "name": "Area of a triangle", "latex": "A = \\frac{1}{2}bh",
  "expression": "1/2*b*h", "variables": { "b": "base", "h": "height" } }
```

`expression` must parse as MathExpr and every variable must be described.

## GeoGebra applets (lessons only)

```json
{ "id": "g6-triangle-area", "title": "Triangle inside a rectangle", "appName": "geometry",
  "subSkills": ["6.G.A.1.triangle-area"],
  "commands": ["A=(0,0)", "B=(6,0)", "C=(2,4)", "t=Polygon(A,B,C)"],
  "caption": "Drag C. The triangle is always half of the rectangle.",
  "fallbackText": "A triangle with base 6 and height 4 sits inside a 6 by 4 rectangle …" }
```

Applets appear only on lesson screens of the listed sub-skills, never in practice, so they
can't reveal an answer before submit. They load on tap from geogebra.org; offline (or after a
12 s timeout) the card shows `fallbackText`. Commands may not use `Execute` or `Delete`.

## Kotlin plugins

Packs that need code implement `ProblemGeneratorPlugin`:

```kotlin
interface ProblemGeneratorPlugin {
    val id: String
    val conceptual: ConceptualItemSource
    fun handles(subSkillId: String): Boolean
    fun procedural(standard, subSkill, difficulty, kind, rng, id): MathProblem
}
```

Register it in `PackPlugins` and name it in the manifest's `plugin`. Grade 6 uses
`builtin.ccssm`, which wraps the existing generators unchanged.

## Answer checking

`AnswerChecker` / `MathEngine` (`domain/math/engine`): numbers, fractions, mixed numbers,
ratios and decimals go through the exact-rational grader exactly as before. Algebraic answers
(`2x+6`, `p = 12m`) are checked for equivalence by the Symja CAS (started lazily on a background
thread); if it is not ready, an exact randomized identity test is used. Instructions such as
"expand", "simplify" or "factor" also require the answer to be in that form.

## Gating

Packs on the same `track` form a chain by `order`. A pack is open when its `status` is
`available` and the previous pack's `gate` is met (Grade 6: all 29 standards mastered and at
least 80% – 24 – retained). The Progress tab shows this as the Grade 7 unlock meter.

## Validation and tests

`PackValidator` runs in `GradePackTest` over every installed pack (and the test sample pack).
It checks manifest fields, unique codes and sub-skill ids, prerequisites that resolve,
unit titles/order, ≥2 Rules & why, ≥3 conceptual items of ≥2 types, complete lessons,
generator sampling (answer accepted by the checker, distinct options with the answer once, no
leaks), formulas and applets. `GeneratorPropertyTest`, `MathAccuracyAuditTest` and
`AnswerRevealTest` iterate over **every pack** automatically.

## Adding a pack

1. Create `assets/packs/<new-id>/manifest.json` (copy the sample pack's manifest) with a new
   `id`, `grade`, `order`, `track` and `status: "preview"` while building it.
2. Write `content.json`: standards with lessons, templates for every sub-skill, conceptual
   items, formulas and (optionally) applets. Use a unique code prefix.
3. Add the id to `assets/packs/index.json`.
4. Run `./gradlew :app:testDebugUnitTest` – the validator and the grade-agnostic suites now
   cover the pack. Fix anything they report.
5. Switch `status` to `available` when it is ready. It unlocks after the previous pack's gate.

No Room migration is needed to add a pack.
