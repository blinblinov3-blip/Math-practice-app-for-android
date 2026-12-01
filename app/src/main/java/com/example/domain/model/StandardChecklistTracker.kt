package com.example.domain.model

import com.example.data.local.ProblemAttemptEntity
import com.example.data.local.StandardLessonProgressEntity
import com.example.data.local.TierProgressEntity

data class TopicCoverageItem(
    val topic: StandardTopic,
    val attemptCount: Int,
    val correctCount: Int,
    val isCovered: Boolean,
    val checkedViaLesson: Boolean = false,
    val masteryCount: Int = 0
)

data class TierStandardCoverage(
    val tier: MathTier,
    val topics: List<TopicCoverageItem>,
    val coveredCount: Int,
    val totalCount: Int
) {
    val coverageFraction: Float
        get() = if (totalCount == 0) 0f else (coveredCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
}

object StandardChecklistTracker {

    fun computeTierCoverage(
        tier: MathTier,
        track: HighSchoolTrack,
        attempts: List<ProblemAttemptEntity>,
        tierProgress: TierProgressEntity?,
        completedStandardCodes: Set<String> = emptySet(),
        standardProgressMap: Map<String, StandardLessonProgressEntity> = emptyMap(),
        requireThreeStepMastery: Boolean = false
    ): TierStandardCoverage {
        val topics = tier.standardTopics(track)
        val tierAttempts = attempts.filter { it.tierLevel == tier.level }
        val items = topics.map { topic ->
            val matching = tierAttempts.filter { attempt ->
                matchesStandardTopic(attempt.topicTag, topic)
            }
            val correctCount = matching.count { it.isCorrect }
            val persisted = standardProgressMap[topic.code]
            val checkedInLesson = topic.code in completedStandardCodes || persisted?.isCompleted == true
            val mastery = when {
                checkedInLesson -> 3
                persisted != null -> persisted.masteryCount.coerceIn(0, 3)
                else -> 0
            }
            // Coverage is only earned through per-standard 3/3 mastery (isCompleted).
            // Tier-level masteryTarget must not mark individual standards covered.
            // requireThreeStepMastery is retained for call-site compatibility.
            val isCovered = checkedInLesson || mastery >= 3
            TopicCoverageItem(
                topic = topic,
                attemptCount = matching.size,
                correctCount = correctCount,
                isCovered = isCovered,
                checkedViaLesson = checkedInLesson,
                masteryCount = mastery
            )
        }

        return TierStandardCoverage(
            tier = tier,
            topics = items,
            coveredCount = items.count { it.isCovered },
            totalCount = items.size
        )
    }

    fun matchingStandardsForProblem(
        problem: MathProblem,
        track: HighSchoolTrack
    ): List<StandardTopic> {
        val topics = problem.tier.standardTopics(track)
        val direct = topics.filter { topic ->
            matchesStandardTopic(problem.topicTag, topic) ||
                problem.combinedConcepts.any { concept -> matchesStandardTopic(concept, topic) }
        }
        if (direct.isNotEmpty()) return direct
        if (problem.topicTag.startsWith("Warm-Up", ignoreCase = true)) {
            return emptyList()
        }
        return emptyList()
    }


    fun unreadHowToStandardCodes(
        problem: MathProblem,
        track: HighSchoolTrack,
        standardProgressMap: Map<String, StandardLessonProgressEntity>
    ): List<String> {
        return matchingStandardsForProblem(problem, track).map { it.code }.filter { code ->
            standardProgressMap[code]?.howToOpenedAtMillis == null
        }
    }

    fun matchesStandardTopic(topicTag: String, topic: StandardTopic): Boolean {
        if (topicTag.contains("[${topic.code}]", ignoreCase = true)) return true
        if (topicTag.contains(topic.code, ignoreCase = true)) return true
        val keywords = topic.title.split(" ", ",", "&", "/", "(", ")")
            .map { it.trim() }
            .filter { it.length >= 5 }
        return keywords.any { kw -> topicTag.contains(kw, ignoreCase = true) }
    }
}

