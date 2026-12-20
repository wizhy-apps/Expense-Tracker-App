package com.wizhy.expensetracker

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.wizhy.expensetracker.data.preferences.UserPreferences
import com.wizhy.expensetracker.domain.model.TransactionType
import com.wizhy.expensetracker.ui.components.WizhyErrorBanner
import com.wizhy.expensetracker.ui.components.WizhyNotchedBottomBar
import com.wizhy.expensetracker.ui.navigation.WizhyDestination
import com.wizhy.expensetracker.ui.screens.add_edit.AddEditTransactionScreen
import com.wizhy.expensetracker.ui.screens.add_edit.AddEditTransactionViewModel
import com.wizhy.expensetracker.ui.screens.applock.AppLockScreen
import com.wizhy.expensetracker.ui.screens.budget.BudgetScreen
import com.wizhy.expensetracker.ui.screens.budget.BudgetViewModel
import com.wizhy.expensetracker.ui.screens.dashboard.DashboardScreen
import com.wizhy.expensetracker.ui.screens.dashboard.DashboardViewModel
import com.wizhy.expensetracker.ui.screens.export_backup.ExportBackupScreen
import com.wizhy.expensetracker.ui.screens.onboarding.OnboardingScreen
import com.wizhy.expensetracker.ui.screens.recurring.RecurringScreen
import com.wizhy.expensetracker.ui.screens.settings.AboutPrivacyScreen
import com.wizhy.expensetracker.ui.screens.settings.AccountsScreen
import com.wizhy.expensetracker.ui.screens.settings.AppLockSettingsScreen
import com.wizhy.expensetracker.ui.screens.settings.CategoriesScreen
import com.wizhy.expensetracker.ui.screens.settings.CurrencySettingsScreen
import com.wizhy.expensetracker.ui.screens.settings.EditProfileScreen
import com.wizhy.expensetracker.ui.screens.settings.SettingsScreen
import com.wizhy.expensetracker.ui.screens.statistics.StatisticsScreen
import com.wizhy.expensetracker.ui.screens.statistics.StatisticsViewModel
import com.wizhy.expensetracker.ui.screens.transactions.TransactionDetailScreen
import com.wizhy.expensetracker.ui.screens.transactions.TransactionDetailViewModel
import com.wizhy.expensetracker.ui.screens.transactions.TransactionsScreen
import com.wizhy.expensetracker.ui.screens.transactions.TransactionsViewModel
import com.wizhy.expensetracker.ui.theme.ThemeMode
import com.wizhy.expensetracker.ui.theme.WizhyExpenseTheme
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as WizhyApplication).container

        setContent {
            val prefs by container.preferencesRepository.preferences
                .collectAsStateWithLifecycle(initialValue = UserPreferences())
            val errorMessage by container.errorHandler.errorMessage
                .collectAsStateWithLifecycle()
            val scope = rememberCoroutineScope()
            var isUnlocked by rememberSaveable { mutableStateOf(false) }

            WizhyExpenseTheme(themeMode = prefs.themeMode) {
                when {
                    prefs.appLockEnabled && !isUnlocked -> {
                        AppLockScreen(
                            pinHash = prefs.pinHash,
                            pinSalt = prefs.pinSalt,
                            biometricEnabled = prefs.biometricEnabled,
                            onUnlocked = { isUnlocked = true },
                        )
                    }
                    !prefs.onboardingCompleted -> {
                        OnboardingScreen(
                            container = container,
                            onCompleted = { isUnlocked = true },
                        )
                    }
                    else -> {
                        WizhyAppShell(
                            container = container,
                            preferences = prefs,
                            errorMessage = errorMessage,
                            onDismissError = container.errorHandler::clearError,
                            onThemeModeSelected = { mode ->
                                scope.launch {
                                    runCatching { container.preferencesRepository.setThemeMode(mode) }
                                        .onFailure { container.errorHandler.reportError("Unable to save theme preference.") }
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WizhyAppShell(
    container: AppContainer,
    preferences: UserPreferences,
    errorMessage: String?,
    onDismissError: () -> Unit,
    onThemeModeSelected: (ThemeMode) -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isPrimaryTab = WizhyDestination.bottomNavItems.any { it.route == currentRoute }
    val colors = WizhyTheme.colors

    Scaffold(
        containerColor = colors.backgroundPrimary,
        bottomBar = {
            if (isPrimaryTab) {
                WizhyNotchedBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { destination ->
                        navController.navigate(destination.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onAddClick = {
                        navController.navigate(WizhyDestination.addTransactionRoute())
                    },
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (errorMessage != null) {
                WizhyErrorBanner(
                    message = errorMessage,
                    onDismiss = onDismissError,
                    modifier = Modifier.padding(
                        horizontal = WizhySpacing.lg,
                        vertical = WizhySpacing.sm,
                    ),
                )
            }
            NavHost(
                navController = navController,
                startDestination = WizhyDestination.HOME.route,
                modifier = Modifier.weight(1f),
            ) {
                composable(WizhyDestination.HOME.route) {
                    val vm: DashboardViewModel = viewModel(
                        factory = DashboardViewModel.Factory(
                            container.accountRepository,
                            container.categoryRepository,
                            container.transactionRepository,
                            container.budgetRepository,
                            container.preferencesRepository,
                        ),
                    )
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    DashboardScreen(
                        uiState = state,
                        onMonthSelected = vm::selectMonth,
                        onTogglePeriodScope = vm::togglePeriodScope,
                        onQuickAddTransaction = { type ->
                            navController.navigate(WizhyDestination.addTransactionRoute(type))
                        },
                        onTransactionClick = { txId ->
                            navController.navigate(WizhyDestination.detailTransactionRoute(txId))
                        },
                        onViewAllTransactions = {
                            navController.navigate(WizhyDestination.TRANSACTIONS.route) {
                                launchSingleTop = true
                            }
                        },
                        onOpenReport = {
                            navController.navigate(WizhyDestination.STATISTICS.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenSettings = {
                            navController.navigate(WizhyDestination.SETTINGS.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenAccounts = { navController.navigate(WizhyDestination.ACCOUNTS_ROUTE) },
                        onOpenRecurring = { navController.navigate(WizhyDestination.RECURRING_ROUTE) },
                        onOpenExportBackup = { navController.navigate(WizhyDestination.EXPORT_BACKUP_ROUTE) },
                        onOpenAppLock = { navController.navigate(WizhyDestination.APP_LOCK_SETTINGS_ROUTE) },
                    )
                }

                composable(WizhyDestination.TRANSACTIONS.route) {
                    val vm: TransactionsViewModel = viewModel(
                        factory = TransactionsViewModel.Factory(
                            container.accountRepository,
                            container.categoryRepository,
                            container.transactionRepository,
                        ),
                    )
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    TransactionsScreen(
                        uiState = state,
                        onQueryChange = vm::setQuery,
                        onTypeSelected = vm::setType,
                        onAccountSelected = vm::setAccount,
                        onCategorySelected = vm::setCategory,
                        onSortSelected = vm::setSortOrder,
                        onClearFilters = vm::clearFilters,
                        onTransactionClick = { txId ->
                            navController.navigate(WizhyDestination.detailTransactionRoute(txId))
                        },
                        onAddTransactionClick = {
                            navController.navigate(WizhyDestination.addTransactionRoute())
                        },
                    )
                }

                composable(WizhyDestination.STATISTICS.route) {
                    val vm: StatisticsViewModel = viewModel(
                        factory = StatisticsViewModel.Factory(
                            container.transactionRepository,
                            container.categoryRepository,
                            container.preferencesRepository,
                        ),
                    )
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    StatisticsScreen(
                        uiState = state,
                        onBack = {
                            navController.navigate(WizhyDestination.HOME.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onMonthSelected = vm::selectMonth,
                        onSelectExpenseTab = vm::selectExpenseTab,
                        onSetDonutMode = vm::setDonutMode,
                        onSelectSlice = vm::selectSlice,
                    )
                }

                composable(WizhyDestination.BUDGET.route) {
                    val vm: BudgetViewModel = viewModel(
                        factory = BudgetViewModel.Factory(
                            container.budgetRepository,
                            container.goalRepository,
                            container.categoryRepository,
                            container.transactionRepository,
                            container.preferencesRepository,
                        ),
                    )
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    BudgetScreen(
                        uiState = state,
                        onBack = {
                            navController.navigate(WizhyDestination.HOME.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenRecurring = { navController.navigate(WizhyDestination.RECURRING_ROUTE) },
                        onCreateGoal = vm::createGoal,
                        onAddGoalContribution = vm::addGoalContribution,
                        onDeleteGoal = vm::deleteGoal,
                        onCreateBudget = vm::createBudget,
                        onDeleteBudget = vm::deleteBudget,
                        onDismissError = vm::clearError,
                    )
                }

                composable(WizhyDestination.SETTINGS.route) {
                    val scope = rememberCoroutineScope()
                    SettingsScreen(
                        preferences = preferences,
                        onThemeModeSelected = onThemeModeSelected,
                        onOpenEditProfile = { navController.navigate(WizhyDestination.EDIT_PROFILE_ROUTE) },
                        onOpenAccounts = { navController.navigate(WizhyDestination.ACCOUNTS_ROUTE) },
                        onOpenCategories = { navController.navigate(WizhyDestination.CATEGORIES_ROUTE) },
                        onOpenCurrency = { navController.navigate(WizhyDestination.CURRENCY_SETTINGS_ROUTE) },
                        onOpenRecurring = { navController.navigate(WizhyDestination.RECURRING_ROUTE) },
                        onOpenExportBackup = { navController.navigate(WizhyDestination.EXPORT_BACKUP_ROUTE) },
                        onOpenAppLock = { navController.navigate(WizhyDestination.APP_LOCK_SETTINGS_ROUTE) },
                        onOpenAboutPrivacy = { navController.navigate(WizhyDestination.ABOUT_PRIVACY_ROUTE) },
                        onDeleteAllData = {
                            scope.launch {
                                container.backupRepository.deleteAllUserData()
                                container.preferencesRepository.clearAllPreferences()
                            }
                        },
                    )
                }

                composable(WizhyDestination.ACCOUNTS_ROUTE) {
                    AccountsScreen(
                        container = container,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(WizhyDestination.EDIT_PROFILE_ROUTE) {
                    val scope = rememberCoroutineScope()
                    EditProfileScreen(
                        preferences = preferences,
                        onSave = { first, last, email, avatarPath, updateAvatar ->
                            scope.launch {
                                container.preferencesRepository.updateProfile(
                                    firstName = first,
                                    lastName = last,
                                    email = email,
                                    avatarPath = avatarPath,
                                    updateAvatar = updateAvatar,
                                )
                            }
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(WizhyDestination.CATEGORIES_ROUTE) {
                    CategoriesScreen(
                        container = container,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(WizhyDestination.CURRENCY_SETTINGS_ROUTE) {
                    val scope = rememberCoroutineScope()
                    CurrencySettingsScreen(
                        currentCurrencyCode = preferences.defaultCurrencyCode,
                        onSelectCurrency = { code ->
                            scope.launch { container.preferencesRepository.setDefaultCurrency(code) }
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(WizhyDestination.APP_LOCK_SETTINGS_ROUTE) {
                    val scope = rememberCoroutineScope()
                    AppLockSettingsScreen(
                        preferences = preferences,
                        onSetPinLock = { pin, bio ->
                            scope.launch { container.preferencesRepository.setPinLock(pin, bio) }
                        },
                        onToggleBiometric = { enabled ->
                            scope.launch { container.preferencesRepository.setBiometricEnabled(enabled) }
                        },
                        onDisableAppLock = {
                            scope.launch { container.preferencesRepository.disableAppLock() }
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(WizhyDestination.ABOUT_PRIVACY_ROUTE) {
                    AboutPrivacyScreen(
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(WizhyDestination.RECURRING_ROUTE) {
                    RecurringScreen(
                        container = container,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(WizhyDestination.EXPORT_BACKUP_ROUTE) {
                    ExportBackupScreen(
                        container = container,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(
                    route = WizhyDestination.ADD_TRANSACTION_ROUTE,
                    arguments = listOf(
                        navArgument("type") {
                            type = NavType.StringType
                            defaultValue = TransactionType.EXPENSE.name
                        },
                    ),
                ) { entry ->
                    val typeArg = entry.arguments?.getString("type")
                    val initialType = runCatching { TransactionType.valueOf(typeArg ?: "") }
                        .getOrDefault(TransactionType.EXPENSE)
                    val vm: AddEditTransactionViewModel = viewModel(
                        factory = AddEditTransactionViewModel.Factory(
                            editingTransactionId = null,
                            initialType = initialType,
                            accountRepository = container.accountRepository,
                            categoryRepository = container.categoryRepository,
                            transactionRepository = container.transactionRepository,
                            preferencesRepository = container.preferencesRepository,
                        ),
                    )
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    AddEditTransactionScreen(
                        uiState = state,
                        onTypeChange = vm::setType,
                        onAmountChange = vm::setAmount,
                        onAccountSelect = vm::setAccount,
                        onDestinationAccountSelect = vm::setDestinationAccount,
                        onCategorySelect = vm::setCategory,
                        onDescriptionChange = vm::setDescription,
                        onNotesChange = vm::setNotes,
                        onTagsChange = vm::setTags,
                        onDateChange = vm::setDate,
                        onCreateQuickAccount = vm::createQuickAccount,
                        onCreateQuickCategory = { name -> vm.createQuickCategory(name) },
                        onSave = vm::save,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(
                    route = WizhyDestination.EDIT_TRANSACTION_ROUTE,
                    arguments = listOf(navArgument("transactionId") { type = NavType.LongType }),
                ) { entry ->
                    val txId = entry.arguments?.getLong("transactionId") ?: 0L
                    val vm: AddEditTransactionViewModel = viewModel(
                        factory = AddEditTransactionViewModel.Factory(
                            editingTransactionId = txId,
                            initialType = TransactionType.EXPENSE,
                            accountRepository = container.accountRepository,
                            categoryRepository = container.categoryRepository,
                            transactionRepository = container.transactionRepository,
                            preferencesRepository = container.preferencesRepository,
                        ),
                    )
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    AddEditTransactionScreen(
                        uiState = state,
                        onTypeChange = vm::setType,
                        onAmountChange = vm::setAmount,
                        onAccountSelect = vm::setAccount,
                        onDestinationAccountSelect = vm::setDestinationAccount,
                        onCategorySelect = vm::setCategory,
                        onDescriptionChange = vm::setDescription,
                        onNotesChange = vm::setNotes,
                        onTagsChange = vm::setTags,
                        onDateChange = vm::setDate,
                        onCreateQuickAccount = vm::createQuickAccount,
                        onCreateQuickCategory = { name -> vm.createQuickCategory(name) },
                        onSave = vm::save,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(
                    route = WizhyDestination.DETAIL_TRANSACTION_ROUTE,
                    arguments = listOf(navArgument("transactionId") { type = NavType.LongType }),
                ) { entry ->
                    val txId = entry.arguments?.getLong("transactionId") ?: 0L
                    val vm: TransactionDetailViewModel = viewModel(
                        factory = TransactionDetailViewModel.Factory(
                            transactionId = txId,
                            transactionRepository = container.transactionRepository,
                            accountRepository = container.accountRepository,
                            categoryRepository = container.categoryRepository,
                        ),
                    )
                    val state by vm.uiState.collectAsStateWithLifecycle()
                    TransactionDetailScreen(
                        uiState = state,
                        onEdit = { id ->
                            navController.navigate(WizhyDestination.editTransactionRoute(id))
                        },
                        onDelete = vm::delete,
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}
