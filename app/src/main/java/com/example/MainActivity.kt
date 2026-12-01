package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.domain.model.StandardChecklistTracker
import com.example.ui.screens.CurriculumScreen
import com.example.ui.screens.FoundationalLessonScreen
import com.example.ui.components.PilotStandardLessonDialog
import com.example.ui.screens.InteractiveLessonScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsBottomSheet
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.AxiomTheme
import com.example.ui.viewmodel.AxiomViewModel
import com.example.ui.viewmodel.MathProblemViewModel
import dagger.hilt.android.AndroidEntryPoint

private sealed class TopDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Today : TopDestination(
        route = "today",
        label = "Today",
        selectedIcon = Icons.Rounded.Calculate,
        unselectedIcon = Icons.Outlined.Calculate
    )

    data object Practice : TopDestination(
        route = "practice",
        label = "Practice",
        selectedIcon = Icons.Rounded.FitnessCenter,
        unselectedIcon = Icons.Outlined.FitnessCenter
    )

    data object Lessons : TopDestination(
        route = "lessons",
        label = "Lessons",
        selectedIcon = Icons.AutoMirrored.Rounded.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook
    )

    data object Progress : TopDestination(
        route = "progress",
        label = "Progress",
        selectedIcon = Icons.Rounded.BarChart,
        unselectedIcon = Icons.Outlined.BarChart
    )
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AxiomViewModel = viewModel()
            val mathProblemViewModel: MathProblemViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            AxiomTheme(themeMode = uiState.themeMode) {
                AxiomAppRoot(
                    viewModel = viewModel,
                    mathProblemViewModel = mathProblemViewModel
                )
            }
        }
    }
}

@Composable
private fun AxiomAppRoot(
    viewModel: AxiomViewModel,
    mathProblemViewModel: MathProblemViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val problemUiState by mathProblemViewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    var showSettings by remember { mutableStateOf(false) }

    val destinations = remember {
        listOf(
            TopDestination.Today,
            TopDestination.Practice,
            TopDestination.Lessons,
            TopDestination.Progress
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = TopDestination.Today.route
                    ) {
                        composable(TopDestination.Today.route) {
                            TodayScreen(
                                uiState = uiState,
                                problemUiState = problemUiState,
                                onSelectProblem = mathProblemViewModel::selectProblemIndex,
                                onDraftChange = mathProblemViewModel::updateDraftInput,
                                onSelectChoice = mathProblemViewModel::selectChoice,
                                onToggleHint = mathProblemViewModel::toggleHint,
                                onSubmitAnswer = mathProblemViewModel::submitAnswer,
                                onNextProblem = mathProblemViewModel::advanceToNextProblem,
                                onOpenLesson = viewModel::openLesson,
                                onStartBonus = mathProblemViewModel::startBonusProblem,
                                onExitBonus = mathProblemViewModel::exitBonusMode,
                                onDismissPromotion = mathProblemViewModel::dismissPromotionBanner,
                                onOpenSettings = { showSettings = true },
                                onReadLessonFirst = { codes ->
                                    viewModel.openLessonForStandards(codes)
                                },
                                onOpenPracticeMode = {
                                    viewModel.selectPracticeTier(uiState.currentTier)
                                    navController.navigate(TopDestination.Practice.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                        composable(TopDestination.Practice.route) {
                            PracticeScreen(
                                uiState = uiState,
                                onSelectPracticeTier = viewModel::selectPracticeTier,
                                onSelectModeType = viewModel::selectPracticeModeType,
                                onSelectStandard = viewModel::selectPracticeStandard,
                                onSubmitStandardOption = viewModel::submitStandardPracticeOption,
                                onAdvanceStandardPractice = viewModel::advanceStandardPractice,
                                onStartStandardReplay = viewModel::startStandardPracticeReplay,
                                onUpdateProgressionDraft = viewModel::updatePracticeProgressionDraft,
                                onSelectProgressionChoice = viewModel::selectPracticeProgressionChoice,
                                onToggleProgressionHint = viewModel::togglePracticeProgressionHint,
                                onSubmitProgressionAnswer = viewModel::submitPracticeProgressionAnswer,
                                onNextProgressionProblem = viewModel::nextPracticeProgressionProblem,
                                onGoToDailyProblems = {
                                    navController.navigate(TopDestination.Today.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onOpenLesson = viewModel::openLesson,
                                onDismissPromotion = viewModel::dismissPromotionBanner,
                                onOpenPilotStandard = viewModel::openPilotLesson,
                                onSelectPilotStandard = viewModel::selectPilotStandard,
                                onPilotDraftChange = viewModel::updatePilotPracticeDraft,
                                onSelectPilotChoice = viewModel::selectPilotPracticeChoice,
                                onSubmitPilotPractice = viewModel::submitPilotPractice,
                                onAdvancePilotPractice = viewModel::advancePilotPractice
                            )
                        }
                        composable(TopDestination.Lessons.route) {
                            CurriculumScreen(
                                uiState = uiState,
                                onSelectTier = { tier ->
                                    viewModel.selectActiveTier(tier, openLessonAfter = true)
                                    mathProblemViewModel.clearTransientAttemptState()
                                    navController.navigate(TopDestination.Today.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onOpenTierLesson = { tier ->
                                    viewModel.openLesson(tier)
                                },
                                onOpenPilotStandard = viewModel::openPilotLesson,
                                onSelectHighSchoolTrack = viewModel::setHighSchoolTrack,
                                onOpenFoundation = viewModel::openFoundation
                            )
                        }
                        composable(TopDestination.Progress.route) {
                            ProgressScreen(
                                uiState = uiState,
                                onPracticeTier = { tier ->
                                    viewModel.selectPracticeTier(tier)
                                    navController.navigate(TopDestination.Practice.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // Fullscreen Interactive Lesson overlay
        AnimatedVisibility(
            visible = uiState.showLessonModal,
            enter = fadeIn() + slideInVertically { it / 8 },
            exit = fadeOut() + slideOutVertically { it / 8 }
        ) {
            BackHandler(enabled = uiState.showLessonModal) {
                viewModel.closeLesson(markCompleted = false)
            }
            val activeStandardProgress = uiState.standardProgressByModule[uiState.activeLesson.id].orEmpty()
            val completedStandardCodes = remember(activeStandardProgress) {
                activeStandardProgress.filterValues { it.isCompleted }.keys
            }
            val lessonCoverage = remember(
                uiState.activeLesson.tier,
                uiState.highSchoolTrack,
                uiState.recentAttempts,
                uiState.tierProgressMap,
                activeStandardProgress
            ) {
                StandardChecklistTracker.computeTierCoverage(
                    tier = uiState.activeLesson.tier,
                    track = uiState.highSchoolTrack,
                    attempts = uiState.recentAttempts,
                    tierProgress = uiState.tierProgressMap[uiState.activeLesson.tier.level],
                    completedStandardCodes = completedStandardCodes,
                    standardProgressMap = activeStandardProgress,
                    requireThreeStepMastery = true
                )
            }
            if (uiState.showPilotLesson) {
                val pilotStandard = uiState.allPilotStandards.firstOrNull {
                    it.code == uiState.activePilotStandardCode
                }
                if (pilotStandard != null) {
                    PilotStandardLessonDialog(
                        standard = pilotStandard,
                        progress = uiState.masteryProgressByCode[pilotStandard.code],
                        sourceAttribution = uiState.masterySourceAttribution,
                        onDismiss = viewModel::closePilotLesson,
                        onOpened = viewModel::openPilotLesson,
                        onTryGuided = {
                            viewModel.startPilotGuided(pilotStandard.code)
                        }
                    )
                }
            }
            InteractiveLessonScreen(
                lesson = uiState.activeLesson,
                isPreProblemBriefing = uiState.lessonNeedsAttention,
                onCompleteLesson = { viewModel.closeLesson(markCompleted = true) },
                onDismiss = { viewModel.closeLesson(markCompleted = false) },
                highSchoolTrack = uiState.highSchoolTrack,
                coverage = lessonCoverage,
                savedProgress = uiState.lessonProgressMap[uiState.activeLesson.id],
                standardProgress = activeStandardProgress,
                initiallyExpandedStandardCodes = uiState.lessonFocusStandardCodes,
                onStandardHowToOpened = viewModel::markStandardHowToOpened,
                onSaveProgress = { p1, p2, checkIdx, passed ->
                    viewModel.saveLessonInteraction(
                        lesson = uiState.activeLesson,
                        param1 = p1,
                        param2 = p2,
                        selectedCheckIndex = checkIdx,
                        checkpointPassed = passed
                    )
                }
            )
        }

        // Fullscreen Foundational Theory Lesson overlay
        AnimatedVisibility(
            visible = uiState.showFoundationModal && uiState.activeFoundation != null,
            enter = fadeIn() + slideInVertically { it / 8 },
            exit = fadeOut() + slideOutVertically { it / 8 }
        ) {
            val foundation = uiState.activeFoundation
            if (foundation != null) {
                BackHandler(enabled = uiState.showFoundationModal) {
                    viewModel.closeFoundation(markReviewed = false)
                }
                FoundationalLessonScreen(
                    foundation = foundation,
                    onCompleteReview = { viewModel.closeFoundation(markReviewed = true) },
                    onDismiss = { viewModel.closeFoundation(markReviewed = false) }
                )
            }
        }

        if (showSettings) {
            SettingsBottomSheet(
                uiState = uiState,
                onDismiss = { showSettings = false },
                onThemeChange = viewModel::setThemeMode,
                onSelectHighSchoolTrack = viewModel::setHighSchoolTrack,
                onUpdateReminders = viewModel::updateReminderSettings,
                onSendTestReminder = viewModel::sendTestReminderNotification,
                onResetProgress = {
                    viewModel.resetProgress()
                    mathProblemViewModel.clearTransientAttemptState()
                }
            )
        }
    }
}
