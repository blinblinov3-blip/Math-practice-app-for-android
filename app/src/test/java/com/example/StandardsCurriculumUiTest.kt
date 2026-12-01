package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.local.ProblemAttemptEntity
import com.example.data.local.StandardLessonProgressEntity
import com.example.domain.curriculum.FoundationalLessonsCatalog
import com.example.domain.curriculum.LessonCatalog
import com.example.domain.model.HighSchoolTrack
import com.example.domain.model.MathTier
import com.example.ui.screens.CurriculumScreen
import com.example.ui.theme.AxiomTheme
import com.example.ui.viewmodel.AxiomUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StandardsCurriculumUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun curriculumScreenShowsStandardBadgesThreeStepChecklistAndTrackToggle() {
        var selectedTrack by mutableStateOf(HighSchoolTrack.CCSSM_TRADITIONAL)
        val tier1Lesson = LessonCatalog.lessonForTier(MathTier.GRADE_6_CCSSM, HighSchoolTrack.CCSSM_TRADITIONAL)

        var stdProgressMap by mutableStateOf(
            mapOf(
                tier1Lesson.id to mapOf(
                    "6.RP" to StandardLessonProgressEntity(
                        moduleId = tier1Lesson.id,
                        standardCode = "6.RP",
                        tierLevel = 1,
                        highSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL.name,
                        masteryCount = 1,
                        isCompleted = false
                    )
                )
            )
        )

        val attempts = listOf(
            ProblemAttemptEntity(
                attemptKey = "att1",
                epochDay = 20500L,
                problemIndex = 0,
                problemId = "p1",
                tierLevel = 1,
                topicTag = "[6.RP] Unit Rate Pricing",
                prompt = "",
                formulaDisplay = "",
                userAnswer = "5",
                correctAnswer = "5",
                isCorrect = true,
                isBonus = false,
                timestampMillis = 1L
            )
        )

        var openedFoundationId: String? = null
        val foundations = FoundationalLessonsCatalog.modules.mapIndexed { idx, item ->
            if (idx == 0) item.copy(isReviewed = true) else item
        }

        composeTestRule.setContent {
            AxiomTheme {
                CurriculumScreen(
                    uiState = AxiomUiState(
                        isLoading = false,
                        currentTier = MathTier.GRADE_6_CCSSM,
                        highSchoolTrack = selectedTrack,
                        recentAttempts = attempts,
                        standardProgressByModule = stdProgressMap,
                        cachedFoundations = foundations
                    ),
                    onSelectTier = {},
                    onOpenTierLesson = {},
                    onSelectHighSchoolTrack = { selectedTrack = it },
                    onOpenFoundation = { openedFoundationId = it }
                )
            }
        }

        composeTestRule.waitForIdle()

        // Merged Lessons header and Foundational Principles & Theories appear at the top
        composeTestRule.onNodeWithTag("lessons_header")
            .assertIsDisplayed()
            .assertTextContains("Lessons")
        composeTestRule.onNodeWithTag("foundations_section")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("foundations_reviewed_summary")
            .performScrollTo()
            .assertTextContains("1/5 Reviewed")
        foundations.forEach { foundation ->
            composeTestRule.onNodeWithTag("foundation_card_${foundation.id}")
                .performScrollTo()
                .assertIsDisplayed()
        }
        composeTestRule.onNodeWithTag("foundation_status_${foundations[0].id}")
            .performScrollTo()
            .assertTextContains("Reviewed · Offline")
        composeTestRule.onNodeWithTag("open_foundation_${foundations[0].id}")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        assertEquals(foundations[0].id, openedFoundationId)

        // Tier 1 displays CCSSM 6.RP-SP badge and 0/5 Topics Covered while 6.RP is at partial 1/3 mastery
        composeTestRule.onNodeWithTag("standard_badge_tier_1")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("CCSSM 6.RP–SP")
        composeTestRule.onNodeWithTag("checklist_content_tier_1")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("topic_coverage_tier_1")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("0/5 Topics Covered")
        composeTestRule.onNodeWithTag("checklist_mastery_6.RP")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("1/3")

        // Reaching 3/3 mastery marks 6.RP covered and updates checklist to 1/5 Topics Covered
        stdProgressMap = mapOf(
            tier1Lesson.id to mapOf(
                "6.RP" to StandardLessonProgressEntity(
                    moduleId = tier1Lesson.id,
                    standardCode = "6.RP",
                    tierLevel = 1,
                    highSchoolTrack = HighSchoolTrack.CCSSM_TRADITIONAL.name,
                    masteryCount = 3,
                    isCompleted = true
                )
            )
        )
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("topic_coverage_tier_1")
            .performScrollTo()
            .assertTextContains("1/5 Topics Covered")

        // Collapse Tier 1 checklist
        composeTestRule.onNodeWithTag("checklist_toggle_tier_1")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("checklist_content_tier_1").assertDoesNotExist()

        // Grades 9-11 track toggle defaults to CCSSM Traditional
        composeTestRule.onNodeWithTag("standard_badge_tier_4")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("CCSSM Alg I")

        // Switch to IB Mathematics track and verify Grades 9-11 badges & titles update live
        composeTestRule.onNodeWithTag("track_toggle_ib")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("standard_badge_tier_4")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("IB MYP 4–5")
        composeTestRule.onNodeWithTag("standard_badge_tier_6")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("IB DP AA")

        // Grade 12 CAIE 9231 and University ABET/NCEES badges render
        composeTestRule.onNodeWithTag("standard_badge_tier_7")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("CAIE 9231 P1")
        composeTestRule.onNodeWithTag("standard_badge_tier_16")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("ABET Advanced")
    }
}
