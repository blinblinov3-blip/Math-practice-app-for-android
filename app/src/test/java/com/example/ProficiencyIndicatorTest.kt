package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.example.domain.model.MathTier
import com.example.ui.components.AdaptiveMasteryBar
import com.example.ui.components.computeOverallProficiency
import com.example.ui.theme.AxiomTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ProficiencyIndicatorTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun proficiencyBarUpdatesInRealTimeFromBasicAlgebraToUniversityLevel() {
        var tier by mutableStateOf(MathTier.GRADE_6_CCSSM)
        var consecutive by mutableIntStateOf(0)

        composeTestRule.setContent {
            AxiomTheme {
                AdaptiveMasteryBar(
                    currentTier = tier,
                    consecutiveCorrect = consecutive
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("proficiency_spectrum_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("proficiency_level_badge")
            .assertIsDisplayed()
            .assertTextContains("LEVEL 1/16 · CCSSM 6.RP–SP")
        composeTestRule.onNodeWithTag("proficiency_spectrum_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("within_tier_mastery_bar").assertIsDisplayed()
        composeTestRule.onNodeWithText("CCSSM 6–8").assertIsDisplayed()
        composeTestRule.onNodeWithText("ABET / NCEES").assertIsDisplayed()

        // Progress within Grade 6 CCSSM increases proficiency monotonically
        val baseFraction = computeOverallProficiency(MathTier.GRADE_6_CCSSM, 0)
        consecutive = 3
        composeTestRule.waitForIdle()
        val midFraction = computeOverallProficiency(MathTier.GRADE_6_CCSSM, 3)
        assertTrue(midFraction > baseFraction)
        composeTestRule.onNodeWithTag("proficiency_spectrum_bar").assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.ProgressBarRangeInfo,
                ProgressBarRangeInfo(current = midFraction, range = 0f..1f)
            )
        )

        // Advancing to University Calculus & Fourier PDEs updates level badge and progress bar in real time
        tier = MathTier.UNI_CALCULUS
        consecutive = 2
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("proficiency_level_badge")
            .assertTextContains("LEVEL 11/16 · ABET · NCEES MATH")

        tier = MathTier.UNI_FOURIER_PDES
        consecutive = MathTier.UNI_FOURIER_PDES.masteryTarget
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("proficiency_level_badge")
            .assertTextContains("LEVEL 16/16 · ABET ADVANCED")
        composeTestRule.onNodeWithTag("proficiency_spectrum_bar").assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.ProgressBarRangeInfo,
                ProgressBarRangeInfo(current = 1f, range = 0f..1f)
            )
        )
    }
}
