package com.example

import com.example.data.local.ProblemAttemptEntity
import com.example.data.local.StandardLessonProgressEntity
import com.example.data.local.TierProgressEntity
import com.example.domain.curriculum.CurriculumRepository
import com.example.domain.curriculum.LessonCatalog
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathStage
import com.example.domain.model.MathTier
import com.example.domain.model.ProblemComplexity
import com.example.domain.model.StandardChecklistTracker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumUnitTest {

    @Test
    fun allTiersAndTracksHaveInteractiveLessonsAndAllVariantsValidate() {
        val epochDay = 20410L
        assertEquals(16, MathTier.entries.size)
        assertEquals(3, MathTier.entries.count { it.stage == MathStage.MIDDLE_SCHOOL })
        assertEquals(3, MathTier.entries.count { it.stage == MathStage.HIGH_SCHOOL })
        assertEquals(4, MathTier.entries.count { it.stage == MathStage.A_LEVEL_FURTHER })
        assertEquals(6, MathTier.entries.count { it.stage == MathStage.UNIVERSITY })

        val aLevelFirstIndex = MathTier.entries.indexOfFirst { it.stage == MathStage.A_LEVEL_FURTHER }
        val universityFirstIndex = MathTier.entries.indexOfFirst { it.stage == MathStage.UNIVERSITY }
        assertTrue(aLevelFirstIndex in 1 until universityFirstIndex)

        HighSchoolTrack.entries.forEach { track ->
            MathTier.entries.forEach { tier ->
                val lesson = LessonCatalog.lessonForTier(tier, track)
                assertEquals(tier, lesson.tier)
                assertEquals(tier.displayStandardBadge(track), lesson.standardBadge)
                assertEquals(tier.standardTopics(track), lesson.standardTopics)
                assertTrue(lesson.checkOptions.size >= 4)
                assertTrue(lesson.checkCorrectIndex in lesson.checkOptions.indices)

                val daily = CurriculumRepository.generateDailyProblems(tier, epochDay, highSchoolTrack = track)
                assertEquals(CurriculumRepository.DAILY_PROBLEM_COUNT, daily.size)
                if (tier.level > 1) {
                    assertTrue(daily[0].topicTag.contains("Warm-Up"))
                }

                (0..6).forEach { variant ->
                    val problem = CurriculumRepository.generateProblemVariant(
                        tier = tier,
                        variantIndex = variant,
                        seed = epochDay + variant,
                        highSchoolTrack = track
                    )
                    assertEquals(tier, problem.tier)
                    assertTrue(problem.solutionSteps.isNotEmpty())
                    assertTrue(
                        "Expected correctAnswer '${problem.correctAnswer}' to validate for ${problem.id}",
                        CurriculumRepository.isAnswerCorrect(problem, problem.correctAnswer)
                    )
                }
            }
        }
    }

    @Test
    fun allStandardCodesAreCoveredByVariantsAndChecklistTracker() {
        val epochDay = 20415L
        HighSchoolTrack.entries.forEach { track ->
            MathTier.entries.forEach { tier ->
                val expectedTopics = tier.standardTopics(track)
                val attempts = mutableListOf<ProblemAttemptEntity>()
                (0..7).forEach { variant ->
                    val problem = CurriculumRepository.generateProblemVariant(
                        tier = tier,
                        variantIndex = variant,
                        seed = epochDay + variant,
                        highSchoolTrack = track
                    )
                    attempts.add(
                        ProblemAttemptEntity(
                            attemptKey = "att_${track.name}_${tier.level}_$variant",
                            epochDay = epochDay,
                            problemIndex = variant % 4,
                            problemId = problem.id,
                            tierLevel = tier.level,
                            topicTag = problem.topicTag,
                            prompt = problem.prompt,
                            formulaDisplay = problem.formulaDisplay,
                            userAnswer = problem.correctAnswer,
                            correctAnswer = problem.correctAnswer,
                            isCorrect = true,
                            isBonus = false,
                            timestampMillis = 1000L + variant
                        )
                    )
                }

                val missedTopics = expectedTopics.filter { topic ->
                    attempts.none { StandardChecklistTracker.matchesStandardTopic(it.topicTag, topic) }
                }
                assertTrue(
                    "Expected generated variants to touch every standard topic for $tier ($track), missing: ${
                        missedTopics.map { it.code }
                    }",
                    missedTopics.isEmpty()
                )

                val attemptedOnly = StandardChecklistTracker.computeTierCoverage(
                    tier = tier,
                    track = track,
                    attempts = attempts,
                    tierProgress = TierProgressEntity(
                        tierLevel = tier.level,
                        solvedCount = 10,
                        correctCount = 10,
                        unlocked = true,
                        mastered = true
                    )
                )
                assertEquals(expectedTopics.size, attemptedOnly.totalCount)
                assertEquals(
                    "Correct attempts or tier mastery must not mark standards covered without 3/3",
                    0,
                    attemptedOnly.coveredCount
                )

                val masteredProgress = expectedTopics.associate { topic ->
                    topic.code to StandardLessonProgressEntity(
                        moduleId = "mod_${tier.level}",
                        standardCode = topic.code,
                        tierLevel = tier.level,
                        highSchoolTrack = track.name,
                        masteryCount = 3,
                        isCompleted = true
                    )
                }
                val coverage = StandardChecklistTracker.computeTierCoverage(
                    tier = tier,
                    track = track,
                    attempts = emptyList(),
                    tierProgress = TierProgressEntity(
                        tierLevel = tier.level,
                        solvedCount = 10,
                        correctCount = 10,
                        unlocked = true,
                        mastered = true
                    ),
                    standardProgressMap = masteredProgress
                )
                assertEquals(expectedTopics.size, coverage.totalCount)
                assertEquals(
                    "Expected all standard topics covered at 3/3 for $tier ($track), missing: ${
                        coverage.topics.filter { !it.isCovered }.map { it.topic.code }
                    }",
                    coverage.totalCount,
                    coverage.coveredCount
                )
            }
        }
    }

    @Test
    fun allTiersGenerateValidMultiStepAndCombinedConceptProblems() {
        val seeds = listOf(101L, 202L, 303L, 404L)
        HighSchoolTrack.entries.forEach { track ->
            MathTier.entries.forEach { tier ->
                seeds.forEach { seed ->
                    (0..1).forEach { variant ->
                        val multiStep = CurriculumRepository.generateMultiStepVariant(
                            tier = tier,
                            variantIndex = variant,
                            seed = seed + variant,
                            highSchoolTrack = track
                        )
                        assertEquals(tier, multiStep.tier)
                        assertEquals(ProblemComplexity.MULTI_STEP, multiStep.complexity)
                        assertTrue(
                            "Expected >= 4 solution steps for ${multiStep.id}, got ${multiStep.solutionSteps.size}",
                            multiStep.solutionSteps.size >= 4
                        )
                        assertTrue(
                            "Expected multi-step answer '${multiStep.correctAnswer}' to validate for ${multiStep.id}",
                            CurriculumRepository.isAnswerCorrect(multiStep, multiStep.correctAnswer)
                        )

                        val synthesis = CurriculumRepository.generateCombinedConceptVariant(
                            tier = tier,
                            variantIndex = variant,
                            seed = seed + variant,
                            maxLearnedTierLevel = tier.level,
                            highSchoolTrack = track
                        )
                        assertEquals(tier, synthesis.tier)
                        assertEquals(ProblemComplexity.SYNTHESIS, synthesis.complexity)
                        assertTrue(
                            "Expected >= 2 combined concepts for ${synthesis.id}",
                            synthesis.combinedConcepts.size >= 2
                        )
                        assertTrue(
                            "Expected >= 4 solution steps for ${synthesis.id}, got ${synthesis.solutionSteps.size}",
                            synthesis.solutionSteps.size >= 4
                        )
                        assertTrue(
                            "Expected synthesis answer '${synthesis.correctAnswer}' to validate for ${synthesis.id}",
                            CurriculumRepository.isAnswerCorrect(synthesis, synthesis.correctAnswer)
                        )
                    }
                }
            }
        }
    }

    @Test
    fun dailyAndBonusProblemsEscalateInStepsAndCombineConceptsAsUnderstandingGrows() {
        val epochDay = 20450L
        MathTier.entries.forEach { tier ->
            val baseline = CurriculumRepository.generateDailyProblems(tier, epochDay, consecutiveCorrect = 0)
            val multiStepRamp = CurriculumRepository.generateDailyProblems(tier, epochDay, consecutiveCorrect = 2)
            val synthesisRamp = CurriculumRepository.generateDailyProblems(tier, epochDay, consecutiveCorrect = 4)

            assertTrue(baseline.all { it.complexity == ProblemComplexity.STANDARD })
            assertTrue(multiStepRamp.any { it.complexity == ProblemComplexity.MULTI_STEP })
            assertTrue(synthesisRamp.any { it.complexity == ProblemComplexity.SYNTHESIS && it.combinedConcepts.isNotEmpty() })

            val baselineSteps = baseline.sumOf { it.solutionSteps.size }
            val escalatedSteps = synthesisRamp.sumOf { it.solutionSteps.size }
            assertTrue(
                "Expected escalated problem set for $tier ($escalatedSteps steps) to exceed baseline ($baselineSteps steps)",
                escalatedSteps > baselineSteps
            )

            val bonusEscalated = CurriculumRepository.generateBonusProblem(
                tier = tier,
                seed = 777L,
                consecutiveCorrect = 4,
                maxLearnedTierLevel = tier.level
            )
            assertTrue(bonusEscalated.complexity != ProblemComplexity.STANDARD)
            assertTrue(bonusEscalated.solutionSteps.size >= 4)
        }
    }

    @Test
    fun allTiersGenerateValidRealWorldScenarioExtractionProblemsAcrossAllEscalationLevels() {
        val seeds = listOf(111L, 222L, 333L, 444L)
        val validDomains = setOf("Finance", "Physics", "Engineering", "Data Modeling")

        HighSchoolTrack.entries.forEach { track ->
            val domainsSeen = mutableSetOf<String>()
            MathTier.entries.forEach { tier ->
                seeds.forEach { seed ->
                    (0..1).forEach { slotOffset ->
                        (0..2).forEach { escalationLevel ->
                            val scenario = CurriculumRepository.generateScenarioVariant(
                                tier = tier,
                                slotOffset = slotOffset,
                                escalationLevel = escalationLevel,
                                seed = seed + slotOffset + escalationLevel,
                                highSchoolTrack = track
                            )
                            assertEquals(tier, scenario.tier)
                            assertTrue(scenario.isScenarioExtraction)
                            assertTrue(scenario.scenarioDomain in validDomains)
                            domainsSeen.add(scenario.scenarioDomain!!)
                            assertTrue(scenario.formulaDisplay.isNotBlank())
                            assertTrue(
                                "Expected scenario answer '${scenario.correctAnswer}' to validate for ${scenario.id}",
                                CurriculumRepository.isAnswerCorrect(scenario, scenario.correctAnswer)
                            )
                            when (escalationLevel) {
                                0 -> {
                                    assertEquals(ProblemComplexity.STANDARD, scenario.complexity)
                                    assertTrue(scenario.solutionSteps.size >= 2)
                                }
                                1 -> {
                                    assertEquals(ProblemComplexity.MULTI_STEP, scenario.complexity)
                                    assertTrue(
                                        "Expected >= 3 derivation steps with distractor filtering for ${scenario.id}",
                                        scenario.solutionSteps.size >= 3
                                    )
                                }
                                2 -> {
                                    assertEquals(ProblemComplexity.SYNTHESIS, scenario.complexity)
                                    assertTrue(
                                        "Expected >= 2 combined concepts for ${scenario.id}",
                                        scenario.combinedConcepts.size >= 2
                                    )
                                    assertTrue(scenario.solutionSteps.size >= 3)
                                }
                            }
                        }
                    }
                }
            }
            assertEquals(validDomains, domainsSeen)
        }
    }

    @Test
    fun dailySetHasSixProblemsWithEscalatingScenarioSlotsFiveAndSix() {
        val epochDay = 20460L
        MathTier.entries.forEach { tier ->
            val baseline = CurriculumRepository.generateDailyProblems(tier, epochDay, consecutiveCorrect = 0)
            val mid = CurriculumRepository.generateDailyProblems(tier, epochDay, consecutiveCorrect = 2)
            val high = CurriculumRepository.generateDailyProblems(tier, epochDay, consecutiveCorrect = 4)

            assertEquals(6, baseline.size)
            assertEquals(6, mid.size)
            assertEquals(6, high.size)

            // Slots 1..4 are core non-scenario problems; slots 5..6 are scenario extraction problems
            assertTrue(baseline.take(4).none { it.isScenarioExtraction })
            assertTrue(baseline.drop(4).all { it.isScenarioExtraction && it.complexity == ProblemComplexity.STANDARD })
            assertTrue(mid.drop(4).all { it.isScenarioExtraction && it.complexity == ProblemComplexity.MULTI_STEP })
            assertTrue(
                high.drop(4).all {
                    it.isScenarioExtraction &&
                        it.complexity == ProblemComplexity.SYNTHESIS &&
                        it.combinedConcepts.size >= 2
                }
            )
        }
    }

    @Test
    fun numericEvaluatorHandlesFractionsDecimalsAndWhitespace() {
        val problem = CurriculumRepository.generateProblemVariant(MathTier.GRADE_11_HS, 2, 20411L)
        assertTrue(CurriculumRepository.isAnswerCorrect(problem, problem.correctAnswer))
        assertTrue(CurriculumRepository.isAnswerCorrect(problem, " ${problem.correctAnswer} "))
        assertFalse(CurriculumRepository.isAnswerCorrect(problem, ""))
        assertFalse(CurriculumRepository.isAnswerCorrect(problem, "99999"))
    }

    @Test
    fun everyLessonCoversAllItsStandardsWithMiniLessonsAndQuickChecks() {
        val entries = LessonCatalog.allModuleEntries()
        assertEquals(19, entries.size)

        entries.forEach { (track, lesson) ->
            val expectedCodes = lesson.standardTopics.map { it.code }
            val actualCodes = lesson.standardLessons.map { it.standardCode }
            assertEquals(
                "Expected mini-lessons for every standard in ${lesson.id} ($track)",
                expectedCodes,
                actualCodes
            )

            lesson.standardLessons.forEachIndexed { idx, mini ->
                assertEquals(lesson.standardTopics[idx].title, mini.title)
                assertTrue("Missing summary for ${mini.standardCode}", mini.summary.isNotBlank())
                assertTrue("Missing formula for ${mini.standardCode}", mini.keyFormula.isNotBlank())
                assertTrue("Missing miniExample problem for ${mini.standardCode}", mini.miniExample.problem.isNotBlank())
                assertTrue("Missing miniExample steps for ${mini.standardCode}", mini.miniExample.steps.isNotEmpty())
                assertTrue("Missing miniExample conclusion for ${mini.standardCode}", mini.miniExample.conclusion.isNotBlank())

                assertTrue("Need >= 2 regular checks for ${mini.standardCode}", mini.regularChecks.size >= 2)
                assertTrue("Need >= 2 increased checks for ${mini.standardCode}", mini.increasedChecks.size >= 2)
                assertTrue("Need >= 2 maximum checks for ${mini.standardCode}", mini.maximumChecks.size >= 2)

                listOf(
                    com.example.domain.model.StandardCheckDifficulty.REGULAR to mini.regularChecks,
                    com.example.domain.model.StandardCheckDifficulty.INCREASED to mini.increasedChecks,
                    com.example.domain.model.StandardCheckDifficulty.MAXIMUM to mini.maximumChecks
                ).forEach { (expectedDiff, pool) ->
                    assertEquals(
                        "Duplicate prompts in ${expectedDiff.name} pool for ${mini.standardCode}",
                        pool.size,
                        pool.map { it.question }.distinct().size
                    )
                    pool.forEach { chk ->
                        assertEquals(expectedDiff, chk.difficulty)
                        assertTrue("Missing question for ${mini.standardCode}", chk.question.isNotBlank())
                        assertTrue("Need >= 3 options for ${mini.standardCode}", chk.options.size >= 3)
                        assertTrue(
                            "Invalid correctIndex for ${mini.standardCode}",
                            chk.correctIndex in chk.options.indices
                        )
                        assertTrue("Missing explanation for ${mini.standardCode}", chk.explanation.isNotBlank())
                    }
                }

                // Escalation selects Regular (0) -> Increased (1) -> Maximum (2), and variantOffset rotates cleanly
                assertEquals(
                    com.example.domain.model.StandardCheckDifficulty.REGULAR,
                    mini.activeCheck(masteryCount = 0, variantOffset = 0).difficulty
                )
                assertEquals(
                    com.example.domain.model.StandardCheckDifficulty.INCREASED,
                    mini.activeCheck(masteryCount = 1, variantOffset = 0).difficulty
                )
                assertEquals(
                    com.example.domain.model.StandardCheckDifficulty.MAXIMUM,
                    mini.activeCheck(masteryCount = 2, variantOffset = 0).difficulty
                )
                assertFalse(
                    "Variant rotation should produce a fresh prompt on retry for ${mini.standardCode}",
                    mini.activeCheck(masteryCount = 0, variantOffset = 0).question ==
                        mini.activeCheck(masteryCount = 0, variantOffset = 1).question
                )
            }

            // Passing a single standard via completedStandardCodes marks only that standard covered
            val firstCode = expectedCodes.first()
            val singleCoverage = StandardChecklistTracker.computeTierCoverage(
                tier = lesson.tier,
                track = track,
                attempts = emptyList(),
                tierProgress = null,
                completedStandardCodes = setOf(firstCode)
            )
            assertEquals(1, singleCoverage.coveredCount)
            assertTrue(singleCoverage.topics.first { it.topic.code == firstCode }.checkedViaLesson)
        }
    }
}
