package com.example.course.domain

/**
 * Course content format v2 (docs/COURSE_PILOT.md). A course has units and lessons; a lesson has sections whose
 * blocks are shown on the Short path, the Full path or both; graded questions live in an OATutor-format content
 * pool (problems, steps, hint/scaffold pathways) with a few documented extension fields.
 */
data class Course(
    val id: String,
    val schemaVersion: Int,
    val title: String,
    val edition: String,
    val units: List<CourseUnit>,
    val skills: List<CourseSkill>,
    val credit: String,
    val misconceptionsPath: String
) {
    fun skill(id: String): CourseSkill = skills.first { it.id == id }
}

data class CourseUnit(val id: String, val title: String, val lessons: List<LessonRef>)
data class LessonRef(val id: String, val title: String, val path: String)

data class CourseSkill(
    val id: String,
    val title: String,
    val description: String,
    val lessonId: String,
    val eediConstructs: List<String>
)

enum class LessonPath(val key: String, val label: String) {
    SHORT("short", "Short"), FULL("full", "Full");

    companion object {
        fun of(key: String?): LessonPath? = entries.firstOrNull { it.key == key }
    }
}

data class Lesson(
    val id: String,
    val unitId: String,
    val unitTitle: String,
    val number: Int,
    val title: String,
    val studentGoal: String,
    val learningTargets: List<String>,
    val learningGoals: List<String>,
    val standardsBuildingOn: List<String>,
    val standardsBuildingTowards: List<String>,
    val skills: List<String>,
    val source: LessonSource,
    val checkHow: Int,
    val checkWhy: Int,
    val sections: List<LessonSection>
) {
    fun sectionsFor(path: LessonPath): List<LessonSection> = sections.filter { path in it.paths }
    fun minutesFor(path: LessonPath): Int = sectionsFor(path).sumOf { it.minutes }
}

data class LessonSource(
    val title: String,
    val url: String,
    val practiceUrl: String,
    val license: String,
    val licenseUrl: String,
    val notice: String,
    val changes: String
)

data class LessonSection(
    val id: String,
    val title: String,
    val paths: Set<LessonPath>,
    val minutes: Int,
    val blocks: List<Block>
)

/** A figure drawn by the app (never an IM image). [props] are already variabilized for an item variant. */
data class FigureSpec(val type: String, val props: Map<String, Any?>, val alt: String) {
    fun string(key: String): String? = props[key]?.toString()
    fun int(key: String): Int? = props[key]?.toString()?.toIntOrNull()
}

sealed interface Block {
    data class Text(val text: String, val source: String, val revealAfter: String? = null) : Block
    data class Figure(val figure: FigureSpec) : Block
    data class Pick(val id: String, val prompt: String, val choices: List<String>, val feedback: Map<String, String>, val afterPick: String) : Block
    data class Jsx(val page: String, val heightDp: Int, val alt: String) : Block
    data class Item(val problemId: String) : Block
    data class Phet(val sim: String, val optional: Boolean, val text: String) : Block
    data class Challenge(val title: String, val text: String, val jsx: Jsx?) : Block
    data class KeyIdea(val text: String) : Block
    data class Rules(val rules: List<Rule>) : Block
    data class Glossary(val terms: List<Term>) : Block
    data class Check(val text: String) : Block
    data class Reflect(val id: String, val prompt: String, val note: String) : Block
}

data class Rule(val rule: String, val why: String, val source: String)
data class Term(val term: String, val definition: String, val figure: FigureSpec?)

// ------------------------------------------------------------------------------------------------------------
// OATutor content pool
// ------------------------------------------------------------------------------------------------------------

enum class ProblemRole { CHECK, EXPLORE }

data class OatProblem(
    val id: String,
    val title: String,
    val body: String,
    /** OATutor variabilization: each variable has one value per variant; all lists have the same length. */
    val variabilization: Map<String, List<String>>,
    val oer: String,
    val license: String,
    val lessonId: String,
    val role: ProblemRole,
    val source: String,
    val sourceNote: String,
    val steps: List<OatStep>
) {
    val variantCount: Int get() = variabilization.values.firstOrNull()?.size ?: 1
}

enum class StepType(val key: String) {
    TEXT_BOX("TextBox"), MULTIPLE_CHOICE("MultipleChoice"), MULTIPLE_SELECT("MultipleSelect");

    companion object {
        fun of(key: String): StepType = entries.firstOrNull { it.key == key }
            ?: throw IllegalArgumentException("Unsupported problemType '$key'")
    }
}

data class OatStep(
    val id: String,
    val problemId: String,
    val title: String,
    val body: String,
    val answers: List<String>,
    val type: StepType,
    val answerType: String,
    val choices: List<String>,
    val skillId: String,
    val track: Track,
    val tier: Int,
    val figure: FigureSpec?,
    val unit: String?,
    val misconceptions: List<MisconceptionRule>,
    val workedSteps: List<WorkedStep>,
    val explanation: String,
    val pathway: List<PathwayEntry>
)

data class WorkedStep(val label: String, val expr: String)

data class PathwayEntry(
    val id: String,
    val kind: Kind,
    val title: String,
    val text: String,
    val dependencies: List<String>,
    /** Answer-revealing ("bottom-out") hint: locked until the learner has submitted. */
    val bottomOut: Boolean,
    val scaffoldType: StepType? = null,
    val scaffoldAnswers: List<String> = emptyList(),
    val scaffoldChoices: List<String> = emptyList()
) {
    enum class Kind { HINT, SCAFFOLD }
}

data class MisconceptionRule(
    val whenKind: When,
    val value: String?,
    val eediId: String?,
    val source: String,
    val feedback: String
) {
    enum class When(val key: String) {
        ANSWER("answer"), SELECTED("selected"), MISSED("missed"), ONLY_ONE("onlyOne");

        companion object {
            fun of(key: String) = entries.firstOrNull { it.key == key } ?: throw IllegalArgumentException("Unknown misconception rule '$key'")
        }
    }
}

data class EediMisconception(
    val identifier: String,
    val publisherId: String,
    val description: String,
    val constructs: List<EediConstruct>
)

data class EediConstruct(val identifier: String, val publisherId: String, val description: String)

data class EediSubset(
    val source: String,
    val license: String,
    val attribution: String,
    val misconceptions: Map<String, EediMisconception>
)

/** Everything loaded for the pilot. */
data class CoursePack(
    val course: Course,
    val lessons: Map<String, Lesson>,
    val problems: Map<String, OatProblem>,
    val bkt: Map<String, BktParams>,
    val eedi: EediSubset
) {
    fun steps(): List<OatStep> = problems.values.flatMap { it.steps }
    fun checkProblems(skillId: String? = null): List<OatProblem> = problems.values.filter { p ->
        p.role == ProblemRole.CHECK && (skillId == null || p.steps.any { it.skillId == skillId })
    }.sortedBy { it.id }
    fun bktFor(skillId: String): BktParams = bkt[skillId] ?: BktParams()
}
