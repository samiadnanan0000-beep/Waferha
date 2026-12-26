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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.SavingsGoal
import com.example.data.model.GoalPreset
import com.example.ui.WaffirhaViewModel
import com.example.ui.components.AddIncomeSheet
import com.example.ui.components.AddOrEditGoalSheet
import com.example.ui.components.AddSavingSheet
import com.example.ui.components.AddWithdrawalSheet
import com.example.ui.components.GoalGuardianDialog
import com.example.ui.navigation.Routes
import com.example.ui.navigation.bottomNavItems
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.LedgerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WelcomeSetupDialog
import com.example.ui.theme.WaffirhaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: WaffirhaViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            WaffirhaTheme(themeMode = state.settings.themeMode) {
                WaffirhaApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun WaffirhaApp(viewModel: WaffirhaViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val guardianAnalysis by viewModel.guardianAnalysis.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Routes.HOME
    val snackbarHostState = remember { SnackbarHostState() }

    var showIncomeSheet by remember { mutableStateOf(false) }
    var showWithdrawalSheet by remember { mutableStateOf(false) }
    var savingPreselectedGoalId by remember { mutableStateOf<Long?>(null) }
    var showSavingSheet by remember { mutableStateOf(false) }
    var showGoalSheet by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<SavingsGoal?>(null) }
    var initialGoalPreset by remember { mutableStateOf(GoalPreset.CAR) }

    LaunchedEffect(Unit) {
        viewModel.feedbackMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (currentRoute == Routes.GOALS) {
                    FloatingActionButton(
                        onClick = {
                            editingGoal = null
                            initialGoalPreset = GoalPreset.CAR
                            showGoalSheet = true
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_add_goal")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "إضافة هدف")
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        bottomNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.labelAr
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.labelAr,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag(item.testTag)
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
                if (useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        bottomNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.labelAr
                                    )
                                },
                                label = { Text(item.labelAr, maxLines = 1) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp)
                    ) {
                        composable(Routes.HOME) {
                            DashboardScreen(
                                state = state,
                                onAddIncome = { showIncomeSheet = true },
                                onAddSaving = { goalId ->
                                    savingPreselectedGoalId = goalId
                                    showSavingSheet = true
                                },
                                onAddWithdrawal = { showWithdrawalSheet = true },
                                onOpenGoals = { navigateTo(Routes.GOALS) },
                                onOpenLedger = { navigateTo(Routes.LEDGER) },
                                onQuickAddGoal = { preset ->
                                    editingGoal = null
                                    initialGoalPreset = preset
                                    showGoalSheet = true
                                },
                                onDeleteTransaction = viewModel::deleteTransaction
                            )
                        }
                        composable(Routes.GOALS) {
                            GoalsScreen(
                                state = state,
                                onAddGoal = { preset ->
                                    editingGoal = null
                                    initialGoalPreset = preset
                                    showGoalSheet = true
                                },
                                onEditGoal = { goal ->
                                    editingGoal = goal
                                    initialGoalPreset = GoalPreset.fromKey(goal.presetKey)
                                    showGoalSheet = true
                                },
                                onDepositToGoal = { goalId ->
                                    savingPreselectedGoalId = goalId
                                    showSavingSheet = true
                                },
                                onSetPrimary = viewModel::setPrimaryGoal,
                                onDeleteGoal = viewModel::deleteGoal
                            )
                        }
                        composable(Routes.LEDGER) {
                            LedgerScreen(
                                state = state,
                                onDeleteTransaction = viewModel::deleteTransaction,
                                onDeleteTemptation = viewModel::deleteTemptation
                            )
                        }
                        composable(Routes.INSIGHTS) {
                            InsightsScreen(state = state)
                        }
                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                settings = state.settings,
                                onCurrencyChange = viewModel::updateCurrency,
                                onFunPercentChange = viewModel::updateFunBudgetPercent,
                                onStrictModeChange = viewModel::updateStrictMode,
                                onPauseSecondsChange = viewModel::updatePauseSeconds,
                                onMonthlyIncomeTargetChange = viewModel::updateMonthlyIncomeTarget,
                                onPersonalMottoChange = viewModel::updatePersonalMotto,
                                onThemeModeChange = viewModel::updateThemeMode,
                                onClearAllData = viewModel::clearAllData
                            )
                        }
                    }
                }
            }
        }
    }

    // First-launch setup dialog
    if (!state.isLoading && !state.settings.hasCompletedOnboarding) {
        WelcomeSetupDialog(
            onComplete = { currency, income, funPct, preset, name, target ->
                viewModel.completeOnboardingSetup(currency, income, funPct, preset, name, target)
            },
            onSkip = viewModel::skipOnboarding
        )
    }

    // Action Bottom Sheets
    if (showIncomeSheet) {
        AddIncomeSheet(
            currency = state.settings.currencySymbol,
            goals = state.goals,
            defaultFunPercent = state.settings.funBudgetPercent,
            onDismiss = { showIncomeSheet = false },
            onSubmit = { title, amt, cat, note, autoSave, goalId ->
                showIncomeSheet = false
                viewModel.addIncome(title, amt, cat, note, autoSave, goalId)
            }
        )
    }

    if (showWithdrawalSheet) {
        AddWithdrawalSheet(
            currency = state.settings.currencySymbol,
            primaryGoal = state.metrics.primaryGoal,
            onDismiss = { showWithdrawalSheet = false },
            onRequestCheck = { request ->
                showWithdrawalSheet = false
                viewModel.requestWithdrawalCheck(request)
            }
        )
    }

    if (showSavingSheet) {
        AddSavingSheet(
            currency = state.settings.currencySymbol,
            goals = state.goals,
            preselectedGoalId = savingPreselectedGoalId,
            onDismiss = { showSavingSheet = false },
            onSubmit = { title, amt, cat, goalId, note ->
                showSavingSheet = false
                viewModel.addSaving(title, amt, cat, goalId, note)
            }
        )
    }

    if (showGoalSheet) {
        AddOrEditGoalSheet(
            currency = state.settings.currencySymbol,
            existingGoal = editingGoal,
            initialPreset = initialGoalPreset,
            onDismiss = { showGoalSheet = false },
            onSave = { id, name, target, saved, preset, note, makePrimary ->
                showGoalSheet = false
                viewModel.saveGoal(id, name, target, saved, preset, note, makePrimary)
            }
        )
    }

    // SIGNATURE FEATURE: Goal-Guardian Interception Dialog
    guardianAnalysis?.let { analysis ->
        GoalGuardianDialog(
            analysis = analysis,
            settings = state.settings,
            onDismiss = viewModel::dismissGuardian,
            onCancelAndSave = viewModel::cancelAndSaveInstead,
            onConfirmWithdrawal = viewModel::confirmGuardianWithdrawal
        )
    }
}
