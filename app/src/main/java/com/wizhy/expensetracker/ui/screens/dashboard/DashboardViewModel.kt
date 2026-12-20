package com.wizhy.expensetracker.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wizhy.expensetracker.data.local.entity.AccountEntity
import com.wizhy.expensetracker.data.local.entity.BudgetEntity
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.data.preferences.UserPreferences
import com.wizhy.expensetracker.data.preferences.UserPreferencesRepository
import com.wizhy.expensetracker.data.repository.AccountRepository
import com.wizhy.expensetracker.data.repository.AccountWithBalance
import com.wizhy.expensetracker.data.repository.BudgetRepository
import com.wizhy.expensetracker.data.repository.CategoryRepository
import com.wizhy.expensetracker.data.repository.TransactionRepository
import com.wizhy.expensetracker.domain.calculator.BudgetCalculator
import com.wizhy.expensetracker.domain.calculator.BudgetProgress
import com.wizhy.expensetracker.domain.calculator.CategorySpendingSummary
import com.wizhy.expensetracker.domain.calculator.DashboardCalculator
import com.wizhy.expensetracker.domain.calculator.DashboardPeriod
import com.wizhy.expensetracker.domain.model.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

data class DailyTransactionGroup(
    val date: LocalDate,
    val netTotalMinor: Long,
    val transactions: List<TransactionEntity>,
)

data class DashboardUiState(
    val primaryCurrencyCode: String = "INR",
    val selectedMonth: YearMonth = YearMonth.now(),
    val filterForSelectedPeriod: Boolean = true,
    val netBalanceByCurrency: Map<String, Long> = emptyMap(),
    val periodIncomeByCurrency: Map<String, Long> = emptyMap(),
    val periodExpenseByCurrency: Map<String, Long> = emptyMap(),
    val weeklyDeltaMinor: Long = 0L,
    val accounts: List<AccountWithBalance> = emptyList(),
    val accountsById: Map<Long, AccountEntity> = emptyMap(),
    val categoriesById: Map<Long, CategoryEntity> = emptyMap(),
    val categoryBreakdown: List<CategorySpendingSummary> = emptyList(),
    val budgetSummaries: List<BudgetProgress> = emptyList(),
    val budgetAlerts: List<BudgetProgress> = emptyList(),
    val groupedTransactions: List<DailyTransactionGroup> = emptyList(),
    val hasAnyTransactions: Boolean = false,
    val userDisplayName: String = "Wizhy User",
    val avatarPath: String? = null,
)

class DashboardViewModel(
    accountRepository: AccountRepository,
    categoryRepository: CategoryRepository,
    transactionRepository: TransactionRepository,
    budgetRepository: BudgetRepository,
    preferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val selectedMonth = MutableStateFlow(YearMonth.now())
    private val filterForPeriod = MutableStateFlow(true)

    val uiState: StateFlow<DashboardUiState> = combine(
        preferencesRepository.preferences,
        accountRepository.observeAccountsWithBalances(includeArchived = false),
        accountRepository.observeNetBalancesByCurrency(),
        categoryRepository.observeAll(),
        transactionRepository.observeAll(),
        budgetRepository.observeActive(),
        selectedMonth,
        filterForPeriod,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val prefs = values[0] as UserPreferences
        @Suppress("UNCHECKED_CAST")
        val accounts = values[1] as List<AccountWithBalance>
        @Suppress("UNCHECKED_CAST")
        val netBalances = values[2] as Map<String, Long>
        @Suppress("UNCHECKED_CAST")
        val categories = values[3] as List<CategoryEntity>
        @Suppress("UNCHECKED_CAST")
        val transactions = values[4] as List<TransactionEntity>
        @Suppress("UNCHECKED_CAST")
        val budgets = values[5] as List<BudgetEntity>
        val month = values[6] as YearMonth
        val onlyForPeriod = values[7] as Boolean

        val categoriesMap = categories.associateBy { it.id }
        val accountsMap = accounts.associate { it.account.id to it.account }
        val startOfMonth = month.atDay(1)
        val endOfMonth = month.atEndOfMonth()

        val range = DashboardCalculator.dateRangeForPeriod(
            period = DashboardPeriod.CUSTOM,
            customStart = startOfMonth,
            customEnd = endOfMonth,
        )
        val summary = DashboardCalculator.summarize(
            transactions = transactions,
            categories = categoriesMap,
            range = range,
            primaryCurrencyCode = prefs.defaultCurrencyCode,
        )

        val zone = ZoneId.systemDefault()
        val today = LocalDate.now()
        val thisWeekStart = today.minusDays(6)
        val lastWeekStart = today.minusDays(13)
        val lastWeekEnd = today.minusDays(7)

        fun netForRange(start: LocalDate, end: LocalDate): Long {
            var total = 0L
            transactions.forEach { tx ->
                if (tx.currencyCode != prefs.defaultCurrencyCode) return@forEach
                val d = Instant.ofEpochMilli(tx.dateEpochMs).atZone(zone).toLocalDate()
                if (!d.isBefore(start) && !d.isAfter(end)) {
                    when (tx.type) {
                        TransactionType.INCOME -> total += tx.amountMinor
                        TransactionType.EXPENSE -> total -= tx.amountMinor
                        TransactionType.TRANSFER -> Unit
                    }
                }
            }
            return total
        }

        val weeklyDelta = netForRange(thisWeekStart, today) - netForRange(lastWeekStart, lastWeekEnd)

        val allBudgetProgress = budgets.map { b ->
            BudgetCalculator.evaluateProgress(
                budget = b,
                transactions = transactions,
                categoriesById = categoriesMap,
            )
        }
        val alerts = allBudgetProgress.filter { it.percentageUsed >= 75 }

        val sourceTxs = if (onlyForPeriod) summary.filteredTransactions else transactions
        val groups = sourceTxs
            .sortedByDescending { it.dateEpochMs }
            .take(20)
            .groupBy { Instant.ofEpochMilli(it.dateEpochMs).atZone(zone).toLocalDate() }
            .entries
            .sortedByDescending { it.key }
            .map { (date, list) ->
                val dayNet = list.fold(0L) { acc, tx ->
                    if (tx.currencyCode != prefs.defaultCurrencyCode) {
                        acc
                    } else {
                        when (tx.type) {
                            TransactionType.INCOME -> acc + tx.amountMinor
                            TransactionType.EXPENSE -> acc - tx.amountMinor
                            TransactionType.TRANSFER -> acc
                        }
                    }
                }
                DailyTransactionGroup(
                    date = date,
                    netTotalMinor = dayNet,
                    transactions = list,
                )
            }

        DashboardUiState(
            primaryCurrencyCode = prefs.defaultCurrencyCode,
            selectedMonth = month,
            filterForSelectedPeriod = onlyForPeriod,
            netBalanceByCurrency = netBalances,
            periodIncomeByCurrency = summary.periodIncomeByCurrency,
            periodExpenseByCurrency = summary.periodExpenseByCurrency,
            weeklyDeltaMinor = weeklyDelta,
            accounts = accounts,
            accountsById = accountsMap,
            categoriesById = categoriesMap,
            categoryBreakdown = summary.categoryBreakdown,
            budgetSummaries = allBudgetProgress.take(3),
            budgetAlerts = alerts,
            groupedTransactions = groups,
            hasAnyTransactions = transactions.isNotEmpty(),
            userDisplayName = prefs.displayName,
            avatarPath = prefs.avatarPath,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(),
    )

    fun selectMonth(month: YearMonth) {
        selectedMonth.value = month
    }

    fun togglePeriodScope() {
        filterForPeriod.value = !filterForPeriod.value
    }

    class Factory(
        private val accountRepository: AccountRepository,
        private val categoryRepository: CategoryRepository,
        private val transactionRepository: TransactionRepository,
        private val budgetRepository: BudgetRepository,
        private val preferencesRepository: UserPreferencesRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DashboardViewModel(
                accountRepository,
                categoryRepository,
                transactionRepository,
                budgetRepository,
                preferencesRepository,
            ) as T
        }
    }
}
