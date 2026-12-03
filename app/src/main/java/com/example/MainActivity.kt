package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.runtime.LaunchedEffect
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
import com.example.ui.screens.CurriculumScreen
import com.example.ui.screens.LessonRoutes
import com.example.ui.screens.NonPilotStandardLessonScreen
import com.example.ui.screens.StandardLessonHubScreen
import com.example.ui.screens.SubSkillLessonScreen
import com.example.ui.screens.findNonPilotMiniLesson
import com.example.ui.screens.findNonPilotTitle
import com.example.ui.screens.PlacementScreen
import com.example.ui.screens.ResetFlowScreen
import com.example.ui.screens.ResetSummary
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsBottomSheet
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.AxiomTheme
import com.example.ui.viewmodel.AxiomViewModel
import com.example.ui.viewmodel.MathProblemViewModel
import com.example.ui.viewmodel.PlacementViewModel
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

private const val PLACEMENT_ROUTE = "placement"
private const val STATS_ROUTE = "stats"
private const val RESET_ROUTE = "reset"

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (!com.example.course.CoursePilot.enabled) com.example.ui.math.KatexPool.prewarm(this)
        setContent {
            if (com.example.course.CoursePilot.enabled) {
                // 8.0 pilot: the new course shell. Its Hilt view model is created here, above every NavHost.
                val courseViewModel: com.example.course.ui.CourseViewModel = viewModel()
                val courseUi by courseViewModel.ui.collectAsStateWithLifecycle()
                AxiomTheme(themeMode = courseUi.themeMode) {
                    com.example.course.ui.CourseApp(courseViewModel)
                }
                return@setContent
            }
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
    val currentRoute = currentDestination?.route
    val hideChrome = LessonRoutes.isDetailRoute(currentRoute) || currentRoute == PLACEMENT_ROUTE || currentRoute == STATS_ROUTE || currentRoute == RESET_ROUTE
    val placementViewModel: PlacementViewModel = viewModel()
    // Hilt view models must be created with the activity as owner (its factory knows Hilt). Calling
    // viewModel() inside a navigation destination uses the back-stack entry's plain factory and crashes
    // ("Cannot create an instance of StatsViewModel"), which broke the Lessons, Progress and Stats tabs.
    val statsViewModel: com.example.ui.viewmodel.StatsViewModel = viewModel()
    val placementState by placementViewModel.state.collectAsStateWithLifecycle()
    // Offer the optional placement test once, on first launch for a brand-new learner.
    LaunchedEffect(placementState.offerOnLaunch) {
        if (placementState.offerOnLaunch == true && currentRoute != PLACEMENT_ROUTE) {
            navController.navigate(PLACEMENT_ROUTE)
        }
    }
    var showSettings by remember { mutableStateOf(false) }

    val destinations = remember {
        listOf(
            TopDestination.Today,
            TopDestination.Practice,
            TopDestination.Lessons,
            TopDestination.Progress
        )
    }

    // One answer pad for the whole app: it replaces the bottom bar while a free-response answer is open.
    val answerPad = remember { com.example.ui.components.AnswerPadController() }
    androidx.activity.compose.BackHandler(enabled = answerPad.active != null) { answerPad.closeAny() }

    androidx.compose.runtime.CompositionLocalProvider(com.example.ui.components.LocalAnswerPad provides answerPad) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (answerPad.active != null) {
                    com.example.ui.components.AnswerPadDock(answerPad)
                } else if (!useNavigationRail && !hideChrome) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        destinations.forEach { dest ->
                            val selected = if (dest.route == TopDestination.Lessons.route) {
                                currentDestination?.hierarchy?.any { it.route == dest.route } == true ||
                                    currentRoute?.startsWith("lessons/") == true
                            } else {
                                currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            }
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
                if (useNavigationRail && !hideChrome) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        destinations.forEach { dest ->
                            val selected = if (dest.route == TopDestination.Lessons.route) {
                                currentDestination?.hierarchy?.any { it.route == dest.route } == true ||
                                    currentRoute?.startsWith("lessons/") == true
                            } else {
                                currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            }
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
                                onOpenLesson = { navController.navigate(TopDestination.Lessons.route) },
                                onStartBonus = mathProblemViewModel::startBonusProblem,
                                onExitBonus = mathProblemViewModel::exitBonusMode,
                                onDismissPromotion = mathProblemViewModel::dismissPromotionBanner,
                                onOpenSettings = { showSettings = true },
                                onOpenLessonLink = { link ->
                                    val route = if (!link.subSkillId.isNullOrBlank()) {
                                        LessonRoutes.subSkill(link.subSkillId!!)
                                    } else {
                                        LessonRoutes.standard(link.standardCode)
                                    }
                                    navController.navigate(route)
                                },
                                onToggleDailyBrief = viewModel::setDailyBriefExpanded,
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
                                onOpenLesson = { navController.navigate(TopDestination.Lessons.route) },
                                onDismissPromotion = viewModel::dismissPromotionBanner
                            )
                        }
                        composable(TopDestination.Lessons.route) {
                            val ruleResults by statsViewModel.ruleResults.collectAsStateWithLifecycle()
                            LaunchedEffect(Unit) { statsViewModel.refresh() }
                            val todayNeeds = remember(problemUiState.dailyProblems, uiState.masteryProgressByCode, uiState.allPilotStandards, uiState.standardProgressByModule) {
                                val curriculum = com.example.domain.curriculum.DailyLessonSupport.curriculumFrom(uiState.allPilotStandards)
                                val opened = uiState.standardProgressByModule.values.flatMap { rows ->
                                    rows.values.mapNotNull { row -> row.standardCode.takeIf { row.howToOpenedAtMillis != null } }
                                }.toSet()
                                com.example.domain.curriculum.DailyLessonSupport.linksForProblems(
                                    problemUiState.dailyProblems.filterNot { it.isSubmitted }.map { it.problem },
                                    curriculum,
                                    uiState.highSchoolTrack
                                ).filterNot {
                                    com.example.domain.curriculum.DailyLessonSupport.isLessonRead(it, uiState.masteryProgressByCode, opened)
                                }.map { it.navigationKey }
                            }
                            CurriculumScreen(
                                uiState = uiState,
                                todayNeeds = todayNeeds,
                                ruleResults = ruleResults,
                                onSelectTier = { tier ->
                                    viewModel.selectActiveTier(tier, openLessonAfter = false)
                                    mathProblemViewModel.clearTransientAttemptState()
                                    navController.navigate(TopDestination.Today.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onOpenTierLesson = { },
                                onOpenPilotStandard = { code ->
                                    navController.navigate(LessonRoutes.standard(code))
                                },
                                onOpenSubSkill = { id ->
                                    navController.navigate(LessonRoutes.subSkill(id))
                                },
                                onOpenStandard = { code ->
                                    navController.navigate(LessonRoutes.standard(code))
                                },
                                onSelectHighSchoolTrack = viewModel::setHighSchoolTrack
                            )
                        }
                        composable(LessonRoutes.STANDARD) { entry ->
                            val code = LessonRoutes.decodeArg(entry.arguments?.getString("standardCode"))
                            val pilot = uiState.allPilotStandards.firstOrNull { it.code == code }
                            if (pilot != null) {
                                StandardLessonHubScreen(
                                    standard = pilot,
                                    progress = uiState.masteryProgressByCode[pilot.code],
                                    onBack = { navController.popBackStack() },
                                    onOpenSubSkill = { id ->
                                        navController.navigate(LessonRoutes.subSkill(id))
                                    }
                                )
                            } else {
                                NonPilotStandardLessonScreen(
                                    standardCode = code,
                                    miniLesson = findNonPilotMiniLesson(code, uiState.highSchoolTrack),
                                    titleFallback = findNonPilotTitle(code, uiState.highSchoolTrack),
                                    onBack = { navController.popBackStack() },
                                    onOpened = viewModel::markStandardHowToOpened
                                )
                            }
                        }
                        composable(LessonRoutes.SUBSKILL) { entry ->
                            val id = LessonRoutes.decodeArg(entry.arguments?.getString("subSkillId"))
                            val skill = uiState.allPilotStandards.flatMap { it.subSkills }.firstOrNull { it.id == id }
                            val standard = skill?.let { s ->
                                uiState.allPilotStandards.firstOrNull { it.code == s.standardCode }
                            }
                            if (skill != null && standard != null) {
                                SubSkillLessonScreen(
                                    standard = standard,
                                    subSkill = skill,
                                    onBack = { navController.popBackStack() },
                                    onLessonOpened = viewModel::markSubSkillLessonOpened,
                                    allProgress = uiState.masteryProgressByCode,
                                    onOpenStandard = { code ->
                                        navController.navigate(LessonRoutes.standard(code))
                                    }
                                )
                            } else {
                                NonPilotStandardLessonScreen(
                                    standardCode = id,
                                    miniLesson = findNonPilotMiniLesson(id, uiState.highSchoolTrack),
                                    titleFallback = findNonPilotTitle(id, uiState.highSchoolTrack),
                                    onBack = { navController.popBackStack() },
                                    onOpened = viewModel::markStandardHowToOpened
                                )
                            }
                        }
                        composable(PLACEMENT_ROUTE) {
                            PlacementScreen(
                                state = placementState,
                                onStart = { placementViewModel.start() },
                                onSkip = {
                                    placementViewModel.skip()
                                    navController.popBackStack()
                                },
                                onDraftChange = placementViewModel::updateDraft,
                                onSubmit = placementViewModel::submit,
                                onFinishNow = placementViewModel::finishNow,
                                onDone = {
                                    placementViewModel.reset()
                                    mathProblemViewModel.clearTransientAttemptState()
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable(RESET_ROUTE) {
                            val progressByCode = uiState.masteryProgressByCode
                            ResetFlowScreen(
                                summary = ResetSummary(
                                    standardsStarted = progressByCode.values.count {
                                        it.stage != com.example.domain.mastery.MasteryStage.NOT_STARTED || it.lessonOpened
                                    },
                                    standardsMastered = progressByCode.values.count {
                                        it.stage.isAtLeast(com.example.domain.mastery.MasteryStage.MASTERED)
                                    },
                                    answers = uiState.totalAttempts,
                                    currentStreak = uiState.currentStreak
                                ),
                                onCancel = { navController.popBackStack() },
                                onConfirmReset = {
                                    viewModel.resetProgress(onDone = { placementViewModel.recheckOffer() })
                                    mathProblemViewModel.clearTransientAttemptState()
                                    navController.navigate(TopDestination.Practice.route) {
                                        popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                        composable(STATS_ROUTE) {
                            StatsScreen(
                                viewModel = statsViewModel,
                                onBack = { navController.popBackStack() },
                                onOpenPlacement = { navController.navigate(PLACEMENT_ROUTE) },
                                practiceHistory = {
                                    com.example.ui.components.PracticeHistorySection(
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
                            )
                        }
                        composable(TopDestination.Progress.route) {
                            val stats by statsViewModel.stats.collectAsStateWithLifecycle()
                            LaunchedEffect(Unit) { statsViewModel.refresh() }
                            ProgressScreen(
                                uiState = uiState,
                                stats = stats,
                                understanding = stats?.understanding,
                                onOpenStats = { navController.navigate(STATS_ROUTE) },
                                onOpenPlacement = {
                                    placementViewModel.reset()
                                    navController.navigate(PLACEMENT_ROUTE)
                                },
                                onOpenLesson = { subSkillId ->
                                    navController.navigate(LessonRoutes.subSkill(subSkillId))
                                }
                            )
                        }
                    }
                }
            }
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
                onOpenReset = { navController.navigate(RESET_ROUTE) },
                onOpenPlacement = {
                    placementViewModel.reset()
                    navController.navigate(PLACEMENT_ROUTE)
                },
                onOpenStats = { navController.navigate(STATS_ROUTE) }
            )
        }
    }
}
