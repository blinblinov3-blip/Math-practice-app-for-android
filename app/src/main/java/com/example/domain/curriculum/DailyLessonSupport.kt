package com.example.domain.curriculum

import com.example.domain.mastery.MasteryCurriculum
import com.example.domain.mastery.MasteryStandard
import com.example.domain.mastery.MasterySubSkill
import com.example.domain.mastery.StandardMasteryProgress
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathProblem
import com.example.domain.model.StandardChecklistTracker
import com.example.domain.model.StandardMiniLesson
import com.example.domain.model.StandardTopic

/**
 * A required or recommended lesson tied to a daily problem.
 * [subSkillId] is set for a dedicated RP sub-skill page; otherwise navigate to [standardCode].
 */
data class RequiredLessonLink(
    val title: String,
    val standardCode: String,
    val subSkillId: String? = null,
    val clusterCode: String? = null
) {
    val codeLabel: String get() = standardCode

    val chipLabel: String get() = "Learn: $title ($codeLabel)"

    val navigationKey: String get() = subSkillId ?: standardCode
}

data class DailyBriefSection(
    val link: RequiredLessonLink,
    val refresher: String,
    val keyRule: String,
    val workedExample: String,
    val watchOut: String
)

data class DailyBrief(
    val epochDay: Long,
    val sections: List<DailyBriefSection>
)

object DailyLessonSupport {

    private val standardShortTitles = mapOf(
        "6.RP.A.1" to "Ratio language",
        "6.RP.A.2" to "Unit rates",
        "6.RP.A.3" to "Ratio and rate problems",
        "6.NS.A.1" to "Dividing fractions",
        "6.NS.B.2" to "Multi-digit division",
        "6.NS.B.3" to "Decimal operations",
        "6.NS.B.4" to "GCF, LCM, and the distributive property",
        "6.NS.C.5" to "Positive and negative numbers",
        "6.NS.C.6" to "Rational numbers on the number line",
        "6.NS.C.7" to "Ordering and absolute value",
        "6.NS.C.8" to "The coordinate plane",
        "6.EE.A.1" to "Whole-number exponents",
        "6.EE.A.2" to "Writing and evaluating expressions",
        "6.EE.A.3" to "Equivalent expressions",
        "6.EE.A.4" to "Identifying equivalent expressions",
        "6.EE.B.5" to "Solutions of equations and inequalities",
        "6.EE.B.6" to "Variables in the real world",
        "6.EE.B.7" to "Solving one-step equations",
        "6.EE.B.8" to "Writing inequalities",
        "6.EE.C.9" to "Dependent and independent variables",
        "6.G.A.1" to "Area of polygons",
        "6.G.A.2" to "Volume of right rectangular prisms",
        "6.G.A.3" to "Polygons on the coordinate plane",
        "6.G.A.4" to "Nets and surface area",
        "6.SP.A.1" to "Statistical questions",
        "6.SP.A.2" to "Distributions",
        "6.SP.A.3" to "Center and variation",
        "6.SP.B.4" to "Dot plots, histograms, and box plots",
        "6.SP.B.5" to "Summarizing numerical data",
        "7.RP.A.1" to "Unit rates from fractions",
        "7.RP.A.2" to "Proportional relationships",
        "7.RP.A.3" to "Percent problems"
    )

    fun linksForProblem(
        problem: MathProblem,
        curriculum: MasteryCurriculum?,
        track: HighSchoolTrack
    ): List<RequiredLessonLink> {
        val meta = problem.masteryMeta
        if (meta != null) {
            val skill = curriculum?.subSkillsById?.get(meta.subSkillId)
            if (skill != null) {
                return listOf(
                    RequiredLessonLink(
                        title = skill.title,
                        standardCode = meta.standardCode,
                        subSkillId = meta.subSkillId,
                        clusterCode = curriculum.standardsByCode[meta.standardCode]?.clusterCode
                    )
                )
            }
            val title = meta.skillTitle?.takeIf { it.isNotBlank() }
                ?: shortTitle(meta.standardCode, meta.subSkillId)
            return listOf(
                RequiredLessonLink(
                    title = title,
                    standardCode = meta.standardCode,
                    subSkillId = null,
                    clusterCode = curriculum?.standardsByCode?.get(meta.standardCode)?.clusterCode
                )
            )
        }
        return StandardChecklistTracker.matchingStandardsForProblem(problem, track)
            .flatMap { topic -> expandTopic(topic, curriculum, track) }
            .distinctBy { it.navigationKey }
    }

    fun linksForProblems(
        problems: List<MathProblem>,
        curriculum: MasteryCurriculum?,
        track: HighSchoolTrack
    ): List<RequiredLessonLink> =
        problems.flatMap { linksForProblem(it, curriculum, track) }.distinctBy { it.navigationKey }

    fun isLessonRead(
        link: RequiredLessonLink,
        masteryProgress: Map<String, StandardMasteryProgress>,
        howToOpenedCodes: Set<String>
    ): Boolean {
        val subId = link.subSkillId
        if (!subId.isNullOrBlank()) {
            val progress = masteryProgress[link.standardCode]
            if (progress?.subSkillProgress?.get(subId)?.lessonOpened == true) return true
            if (progress?.lessonOpened == true) return true
        } else {
            val progress = masteryProgress[link.standardCode]
            if (progress?.lessonOpened == true) return true
            if (progress?.subSkillProgress?.values?.any { it.lessonOpened } == true) return true
        }
        if (link.standardCode in howToOpenedCodes) return true
        val cluster = link.clusterCode
        if (!cluster.isNullOrBlank() && cluster in howToOpenedCodes) return true
        return false
    }

    fun buildDailyBrief(
        epochDay: Long,
        problems: List<MathProblem>,
        curriculum: MasteryCurriculum?,
        track: HighSchoolTrack
    ): DailyBrief {
        val sections = linksForProblems(problems, curriculum, track).map { link ->
            sectionFor(link, curriculum, track)
        }
        return DailyBrief(epochDay = epochDay, sections = sections)
    }

    fun curriculumFrom(standards: List<MasteryStandard>): MasteryCurriculum? {
        if (standards.isEmpty()) return null
        return MasteryCurriculum(
            schemaVersion = 1,
            pilotId = "inline",
            sourceTitle = "",
            sourceUrl = "",
            sourceRetrieved = "",
            standards = standards
        )
    }

    private fun expandTopic(
        topic: StandardTopic,
        curriculum: MasteryCurriculum?,
        track: HighSchoolTrack
    ): List<RequiredLessonLink> {
        val pilots = curriculum?.standards.orEmpty().filter { standard ->
            standard.code == topic.code || standard.clusterCode == topic.code
        }
        if (pilots.isNotEmpty()) {
            return pilots.map { standard ->
                RequiredLessonLink(
                    title = shortTitle(standard.code, standard.officialWording),
                    standardCode = standard.code,
                    clusterCode = standard.clusterCode
                )
            }
        }
        val mini = findMiniLesson(topic.code, track)
        return listOf(
            RequiredLessonLink(
                title = mini?.title ?: topic.title,
                standardCode = topic.code,
                clusterCode = topic.code
            )
        )
    }

    private fun sectionFor(
        link: RequiredLessonLink,
        curriculum: MasteryCurriculum?,
        track: HighSchoolTrack
    ): DailyBriefSection {
        val skill = link.subSkillId?.let { curriculum?.subSkillsById?.get(it) }
            ?: curriculum?.standardsByCode?.get(link.standardCode)?.subSkills?.firstOrNull()
        if (skill != null) {
            return sectionFromSubSkill(link, skill)
        }
        val mini = findMiniLesson(link.standardCode, track)
        return sectionFromMiniLesson(link, mini)
    }

    private fun sectionFromSubSkill(link: RequiredLessonLink, skill: MasterySubSkill): DailyBriefSection {
        val lesson = skill.lesson
        val refresher = firstSentences(
            lesson.chunks.take(3).joinToString(" ").ifBlank { lesson.explanation },
            max = 4
        )
        val keyRule = lesson.recap.ifBlank { firstSentences(lesson.explanation, max = 1) }
        val example = buildString {
            append(lesson.workedExample.problem.trim())
            if (lesson.workedExample.conclusion.isNotBlank()) {
                append(" ")
                append(lesson.workedExample.conclusion.trim())
            }
        }
        val watch = lesson.watchOut.firstOrNull().orEmpty().ifBlank {
            "Watch out: keep the order of the numbers and the units consistent."
        }
        return DailyBriefSection(
            link = link,
            refresher = refresher,
            keyRule = keyRule,
            workedExample = example,
            watchOut = if (watch.startsWith("Watch out", ignoreCase = true)) watch else "Watch out: $watch"
        )
    }

    private fun sectionFromMiniLesson(
        link: RequiredLessonLink,
        mini: StandardMiniLesson?
    ): DailyBriefSection {
        if (mini == null) {
            return DailyBriefSection(
                link = link,
                refresher = "This problem uses ${link.title}. Review the full lesson if you want a slower walkthrough.",
                keyRule = link.title,
                workedExample = "",
                watchOut = "Watch out: read the question carefully and check the units."
            )
        }
        val refresher = firstSentences(mini.summary, max = 4)
        val example = buildString {
            append(mini.miniExample.problem.trim())
            if (mini.miniExample.conclusion.isNotBlank()) {
                append(" ")
                append(mini.miniExample.conclusion.trim())
            }
        }
        val tip = mini.regularChecks.firstOrNull()?.explanation
            ?: "Read the question carefully and check the units."
        return DailyBriefSection(
            link = link,
            refresher = refresher,
            keyRule = mini.keyFormula.ifBlank { firstSentences(mini.summary, max = 1) },
            workedExample = example,
            watchOut = if (tip.startsWith("Watch out", ignoreCase = true)) tip else "Watch out: $tip"
        )
    }

    private fun findMiniLesson(standardCode: String, track: HighSchoolTrack): StandardMiniLesson? {
        com.example.domain.model.MathTier.entries.forEach { tier ->
            val lesson = LessonCatalog.lessonForTier(tier, track)
            lesson.standardLessons.firstOrNull { it.standardCode == standardCode }?.let { return it }
        }
        return null
    }

    private fun shortTitle(standardCode: String, fallback: String?): String {
        standardShortTitles[standardCode]?.let { return it }
        val trimmed = fallback?.substringBefore(".")?.trim().orEmpty()
        return if (trimmed.length in 1..40) trimmed else standardCode
    }

    internal fun firstSentences(text: String, max: Int = 4): String {
        val parts = text.split(Regex("(?<=[.!?])\\s+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (parts.isEmpty()) return text.trim()
        return parts.take(max.coerceAtLeast(1)).joinToString(" ")
    }
}
