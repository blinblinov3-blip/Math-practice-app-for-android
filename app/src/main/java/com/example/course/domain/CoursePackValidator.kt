package com.example.course.domain

import com.example.domain.math.ExactExpr
import com.example.domain.math.PreSubmitCopy
import com.example.domain.math.Rational

/**
 * Structural and mathematical checks for a course pack. Every rule here exists so that a content mistake fails
 * a unit test instead of reaching a learner. [CourseLeakAudit] holds the no-answer-before-submit rules.
 */
object CoursePackValidator {

    val knownFigures = setOf("tiling", "squares-pattern", "staircase", "grid-outline", "grid-cells", "rect-arrangements", "pattern-blocks", "glossary-area")

    fun validate(pack: CoursePack, files: CourseFiles? = null): List<String> {
        val errors = mutableListOf<String>()
        val skillIds = pack.course.skills.map { it.id }.toSet()
        for (p in pack.problems.values) {
            val sizes = p.variabilization.mapValues { it.value.size }
            if (sizes.values.toSet().size > 1) errors += "${p.id}: variabilization lists differ in length $sizes"
            if (p.steps.isEmpty()) errors += "${p.id}: no steps"
            if (p.license.isBlank() || p.oer.isBlank()) errors += "${p.id}: missing oer/license"
            for (s in p.steps) {
                if (s.skillId !in skillIds) errors += "${s.id}: unknown skill ${s.skillId}"
                if (s.tier !in 1..3) errors += "${s.id}: tier ${s.tier} not in 1..3"
                s.figure?.let { if (it.type !in knownFigures) errors += "${s.id}: unknown figure ${it.type}"; if (it.alt.isBlank()) errors += "${s.id}: figure without alt text" }
                val ids = s.pathway.map { it.id }
                if (ids.toSet().size != ids.size) errors += "${s.id}: duplicate hint ids"
                if (s.pathway.none { !it.bottomOut }) errors += "${s.id}: needs at least one hint that is not the answer"
                val firstBottom = s.pathway.indexOfFirst { it.bottomOut }
                if (firstBottom >= 0 && s.pathway.drop(firstBottom).any { !it.bottomOut }) errors += "${s.id}: bottom-out hint must come last"
                s.pathway.forEach { h ->
                    h.dependencies.forEach { d -> if (d !in ids) errors += "${s.id}: ${h.id} depends on unknown $d" }
                    if (h.kind == PathwayEntry.Kind.SCAFFOLD && h.scaffoldAnswers.isEmpty()) errors += "${s.id}: scaffold ${h.id} has no answer"
                    if (h.kind == PathwayEntry.Kind.SCAFFOLD && h.bottomOut) errors += "${s.id}: scaffold ${h.id} cannot be bottom-out"
                }
                for (v in 0 until p.variantCount) {
                    val item = try { CourseItem.resolve(p, s, v) } catch (e: Exception) { errors += "${s.id} v$v: ${e.message}"; continue }
                    errors += validateItem(item, pack).map { "${s.id} v$v: $it" }
                }
            }
        }
        for (sk in pack.course.skills) {
            val steps = pack.checkProblems(sk.id).flatMap { it.steps }.filter { it.skillId == sk.id }
            val howTiers = steps.filter { it.track == Track.HOW }.map { it.tier }.toSet()
            if (howTiers.size < MasteryRule.MIN_TIERS) errors += "${sk.id}: How questions on only ${howTiers.size} tier(s); mastery needs ${MasteryRule.MIN_TIERS}"
            if (steps.count { it.track == Track.WHY } < MasteryRule.MIN_CORRECT_WHY) errors += "${sk.id}: fewer than ${MasteryRule.MIN_CORRECT_WHY} Why questions"
            if (pack.bkt[sk.id] == null) errors += "${sk.id}: no BKT parameters"
        }
        for (lesson in pack.lessons.values) {
            if (lesson.sectionsFor(LessonPath.SHORT).none { s -> s.blocks.any { it is Block.Check } }) errors += "${lesson.id}: Short path has no check"
            if (lesson.sectionsFor(LessonPath.FULL).none { s -> s.blocks.any { it is Block.Check } }) errors += "${lesson.id}: Full path has no check"
            if (lesson.sectionsFor(LessonPath.SHORT).firstOrNull()?.id != lesson.sectionsFor(LessonPath.FULL).firstOrNull()?.id) errors += "${lesson.id}: both paths must start with the warm-up"
            lesson.skills.forEach { if (it !in skillIds) errors += "${lesson.id}: unknown skill $it" }
            for (sec in lesson.sections) for (b in sec.blocks) when (b) {
                is Block.Item -> {
                    val p = pack.problems[b.problemId]
                    if (p == null) errors += "${lesson.id}/${sec.id}: unknown problem ${b.problemId}"
                    else if (p.role != ProblemRole.EXPLORE) errors += "${lesson.id}/${sec.id}: ${b.problemId} is not an explore problem"
                }
                is Block.Figure -> if (b.figure.type !in knownFigures) errors += "${lesson.id}: unknown figure ${b.figure.type}"
                is Block.Jsx -> files?.let { f -> if (runCatching { f.read("course/jsx/${b.page}") }.isFailure) errors += "${lesson.id}: missing jsx page ${b.page}" }
                is Block.Challenge -> b.jsx?.let { j -> files?.let { f -> if (runCatching { f.read("course/jsx/${j.page}") }.isFailure) errors += "${lesson.id}: missing jsx page ${j.page}" } }
                is Block.Pick -> b.choices.forEach { c -> if (b.feedback[c].isNullOrBlank()) errors += "${lesson.id}: pick ${b.id} has no feedback for $c" }
                else -> Unit
            }
        }
        return errors
    }

    private fun validateItem(item: CourseItem, pack: CoursePack): List<String> {
        val e = mutableListOf<String>()
        val s = item.step
        if (item.answers.isEmpty()) e += "no answer"
        when (s.type) {
            StepType.TEXT_BOX -> {
                item.answers.forEach { if (Rational.parse(it) == null) e += "answer '$it' is not an exact number" }
                if (!item.isCorrect(CourseResponse.Typed(item.answers.first()))) e += "grader rejects its own answer"
            }
            StepType.MULTIPLE_CHOICE -> {
                if (item.answers.size != 1 || item.answers.first() !in item.choices) e += "answer must be exactly one of the choices"
                if (item.choices.toSet().size != item.choices.size) e += "duplicate choices"
                if (!item.isCorrect(CourseResponse.Choice(item.answers.first()))) e += "grader rejects its own answer"
            }
            StepType.MULTIPLE_SELECT -> {
                if (!item.choices.containsAll(item.answers)) e += "select-all answers must be choices"
                if (item.answers.size >= item.choices.size) e += "select-all must have at least one wrong choice"
                if (!item.isCorrect(CourseResponse.Multi(item.answers.toSet()))) e += "grader rejects its own answer"
            }
        }
        val numericAnswer = if (s.type == StepType.TEXT_BOX) Rational.parse(item.answers.first()) else null
        for (m in item.misconceptions) {
            if (m.feedback.isBlank()) e += "empty misconception feedback"
            m.rule.eediId?.let { if (it !in pack.eedi.misconceptions) e += "Eedi misconception $it is not in the bundled subset" }
            when (m.rule.whenKind) {
                MisconceptionRule.When.ANSWER -> {
                    val v = m.value
                    if (v == null) e += "answer rule without value"
                    else if (numericAnswer != null) {
                        val r = Rational.parse(v)
                        if (r == null) e += "misconception value '$v' is not a number"
                        if (r == numericAnswer) e += "misconception value $v equals the answer"
                    } else {
                        if (v !in item.choices) e += "misconception choice '$v' is not a choice"
                        if (v in item.answers) e += "misconception choice '$v' is the answer"
                    }
                }
                MisconceptionRule.When.SELECTED -> if (m.value !in item.choices || m.value in item.answers) e += "selected-rule '${m.value}' must be a wrong choice"
                MisconceptionRule.When.MISSED -> if (m.value !in item.answers) e += "missed-rule '${m.value}' must be a correct choice"
                MisconceptionRule.When.ONLY_ONE -> if (item.answers.size < 2) e += "onlyOne rule on a single-answer item"
            }
        }
        for (h in item.hints.filter { it.kind == PathwayEntry.Kind.SCAFFOLD }) {
            val t = h.scaffoldType
            if (t == StepType.TEXT_BOX) {
                val r = Rational.parse(h.scaffoldAnswers.first())
                if (r == null) e += "scaffold ${h.id} answer is not a number"
                if (r != null && numericAnswer != null && r == numericAnswer) e += "scaffold ${h.id} answer equals the item's answer"
                if (!ScaffoldGrader.isCorrect(h, h.scaffoldAnswers.first())) e += "scaffold ${h.id}: grader rejects its own answer"
            } else if (h.scaffoldAnswers.any { it !in h.scaffoldChoices }) e += "scaffold ${h.id} answer is not one of its choices"
            if (h.scaffoldAnswers.any { a -> item.answers.any { it.equals(a, ignoreCase = true) } }) e += "scaffold ${h.id} answer equals the item's answer"
        }
        for (w in item.workedSteps) if (ExactExpr.eval(w.expr) == null) e += "worked step '${w.expr}' does not evaluate"
        if (numericAnswer != null && item.workedSteps.isNotEmpty() && item.workedSteps.none { ExactExpr.eval(it.expr) == numericAnswer }) {
            e += "no worked step evaluates to the answer"
        }
        if (item.explanation.isBlank()) e += "no explanation"
        e += CourseLeakAudit.leaks(item)
        return e
    }
}

/**
 * No answer before submit. For every variant of every question (check and explore), nothing a learner can see
 * before pressing Check may give the answer away:
 *  - the shared [PreSubmitCopy] rules (no worked computation or stated result in hints, formulas or prompts);
 *  - a numeric answer may not appear as a number in any pre-submit text unless the prompt itself states that number;
 *  - a choice answer may not appear in a pre-submit hint next to a verdict ("covers the most", "is larger", …);
 *  - bottom-out hints, misconception feedback, worked steps and the explanation are never in [CourseItem.preSubmitTexts].
 */
object CourseLeakAudit {
    private val number = Regex("""(?<![0-9/.])\d+(?:\.\d+)?(?:/\d+)?(?![0-9/.])""")
    private val verdict = Regex("""(?i)\b(cover(s)? (the )?most|cover(s)? more|is larger|are larger|is bigger|the answer|is true|are true|is correct|correct answer|so the)\b""")

    fun leaks(item: CourseItem): List<String> {
        val out = mutableListOf<String>()
        PreSubmitCopy.leaks(item.asMathProblem()).forEach { out += "PreSubmitCopy: ${it.field}: ${it.detail}" }
        val texts = item.preSubmitTexts()
        when (item.type) {
            StepType.TEXT_BOX -> {
                val answers = item.answers.mapNotNull { Rational.parse(it) }.toSet()
                val givens = numbersIn(item.prompt)
                for ((field, text) in texts) {
                    for (n in numbersIn(text)) if (n in answers && n !in givens) out += "$field shows the answer $n: \"$text\""
                }
            }
            else -> for ((field, text) in texts.filter { it.first.startsWith("hint:") }) {
                for (a in item.answers) if (text.contains(a, ignoreCase = true) && verdict.containsMatchIn(text)) out += "$field points at the answer '$a': \"$text\""
            }
        }
        val pre = texts.joinToString("\n") { it.second }
        item.hints.filter { it.bottomOut }.forEach { if (it.text in pre) out += "bottom-out hint ${it.id} is visible before submit" }
        if (item.explanation.isNotBlank() && item.explanation in pre) out += "explanation is visible before submit"
        return out
    }

    fun numbersIn(text: String): Set<Rational> {
        val t = text.replace("½", " 1/2").replace("¾", " 3/4").replace("¼", " 1/4")
        return number.findAll(t).mapNotNull { Rational.parse(it.value) }.toSet()
    }
}
