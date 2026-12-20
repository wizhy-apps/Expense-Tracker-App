package com.wizhy.expensetracker.ui.screens.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wizhy.expensetracker.data.local.entity.BudgetEntity
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.preferences.UserPreferencesRepository
import com.wizhy.expensetracker.data.repository.BudgetRepository
import com.wizhy.expensetracker.data.repository.CategoryRepository
import com.wizhy.expensetracker.data.repository.GoalRepository
import com.wizhy.expensetracker.data.repository.TransactionRepository
import com.wizhy.expensetracker.domain.calculator.BudgetCalculator
import com.wizhy.expensetracker.domain.calculator.BudgetProgress
import com.wizhy.expensetracker.domain.calculator.GoalProgress
import com.wizhy.expensetracker.domain.calculator.GoalProgressCalculator
import com.wizhy.expensetracker.domain.model.BudgetPeriodType
import com.wizhy.expensetracker.domain.model.CategoryType
import com.wizhy.expensetracker.domain.model.MoneyCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class BudgetUiState(
    val primaryCurrencyCode: String = "INR",
    val goals: List<GoalProgress> = emptyList(),
    val activeBudgets: List<BudgetProgress> = emptyList(),
    val previousPeriodHistory: List<BudgetProgress> = emptyList(),
    val expenseCategories: List<CategoryEntity> = emptyList(),
    val errorMessage: String? = null,
)

class BudgetViewModel(
    private val budgetRepository: BudgetRepository,
    private val goalRepository: GoalRepository,
    categoryRepository: CategoryRepository,
    transactionRepository: TransactionRepository,
    preferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val errorFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<BudgetUiState> = combine(
        budgetRepository.observeAll(),
        goalRepository.observeActive(),
        categoryRepository.observeByType(CategoryType.EXPENSE),
        transactionRepository.observeAll(),
        preferencesRepository.preferences,
        errorFlow,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val budgets = values[0] as List<BudgetEntity>
        @Suppress("UNCHECKED_CAST")
        val goals = values[1] as List<com.wizhy.expensetracker.data.local.entity.GoalEntity>
        @Suppress("UNCHECKED_CAST")
        val expenseCategories = values[2] as List<CategoryEntity>
        @Suppress("UNCHECKED_CAST")
        val transactions = values[3] as List<com.wizhy.expensetracker.data.local.entity.TransactionEntity>
        val prefs = values[4] as com.wizhy.expensetracker.data.preferences.UserPreferences
        val error = values[5] as String?

        val categoriesMap = expenseCategories.associateBy { it.id }
        val today = LocalDate.now()

        val activeProgress = budgets
            .filter { it.isActive }
            .map { budget ->
                BudgetCalculator.evaluateProgress(
                    budget = budget,
                    transactions = transactions,
                    categoriesById = categoriesMap,
                    referenceDate = today,
                )
            }

        val goalProgressList = goals.map { GoalProgressCalculator.evaluate(it) }

        val historyProgress = budgets
            .filter { it.periodType != BudgetPeriodType.CUSTOM || !it.isActive }
            .map { budget ->
                val prevRef = when (budget.periodType) {
                    BudgetPeriodType.WEEKLY -> today.minusWeeks(1)
                    BudgetPeriodType.MONTHLY -> today.minusMonths(1)
                    BudgetPeriodType.CUSTOM -> today
                }
                BudgetCalculator.evaluateProgress(
                    budget = budget,
                    transactions = transactions,
                    categoriesById = categoriesMap,
                    referenceDate = prevRef,
                )
            }

        BudgetUiState(
            primaryCurrencyCode = prefs.defaultCurrencyCode,
            goals = goalProgressList,
            activeBudgets = activeProgress,
            previousPeriodHistory = historyProgress,
            expenseCategories = expenseCategories,
            errorMessage = error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BudgetUiState(),
    )

    fun createGoal(
        name: String,
        targetInput: String,
        savedInput: String,
        currencyCode: String,
        iconName: String,
        colorHex: Long,
        targetDateEpochMs: Long? = null,
    ) {
        val targetMinor = MoneyCalculator.parseToMinorUnits(targetInput, currencyCode)
        val savedMinor = MoneyCalculator.parseToMinorUnits(savedInput.ifBlank { "0" }, currencyCode, allowZero = true)
        if (targetMinor == null) {
            errorFlow.value = "Enter a valid positive target amount."
            return
        }
        if (savedMinor == null) {
            errorFlow.value = "Enter a valid saved amount."
            return
        }
        viewModelScope.launch {
            goalRepository.createGoal(
                name = name,
                targetAmountMinor = targetMinor,
                savedAmountMinor = savedMinor,
                currencyCode = currencyCode,
                iconName = iconName,
                colorHex = colorHex,
                targetDateEpochMs = targetDateEpochMs,
            ).onSuccess {
                errorFlow.value = null
            }.onFailure { err ->
                errorFlow.value = err.message ?: "Unable to create goal."
            }
        }
    }

    fun addGoalContribution(goalId: Long, amountInput: String, currencyCode: String) {
        val deltaMinor = MoneyCalculator.parseToMinorUnits(amountInput, currencyCode)
        if (deltaMinor == null) {
            errorFlow.value = "Enter a valid positive contribution."
            return
        }
        viewModelScope.launch {
            goalRepository.addContribution(goalId, deltaMinor)
                .onSuccess { errorFlow.value = null }
                .onFailure { err -> errorFlow.value = err.message ?: "Unable to update goal." }
        }
    }

    fun deleteGoal(goalId: Long) {
        viewModelScope.launch {
            goalRepository.deleteGoal(goalId)
        }
    }

    fun createBudget(
        name: String,
        categoryId: Long?,
        periodType: BudgetPeriodType,
        amountInput: String,
        currencyCode: String,
        startEpochMs: Long,
        endEpochMs: Long?,
        thresholdsCsv: String,
    ) {
        val amountMinor = MoneyCalculator.parseToMinorUnits(amountInput, currencyCode)
        if (amountMinor == null) {
            errorFlow.value = "Enter a valid positive budget amount."
            return
        }
        viewModelScope.launch {
            budgetRepository.createBudget(
                name = name,
                categoryId = categoryId,
                periodType = periodType,
                amountMinor = amountMinor,
                currencyCode = currencyCode,
                startDateEpochMs = startEpochMs,
                endDateEpochMs = endEpochMs,
                alertThresholdsCsv = thresholdsCsv,
            ).onSuccess {
                errorFlow.value = null
            }.onFailure { err ->
                errorFlow.value = err.message ?: "Unable to save budget."
            }
        }
    }

    fun deleteBudget(id: Long) {
        viewModelScope.launch {
            budgetRepository.deleteBudget(id)
        }
    }

    fun clearError() {
        errorFlow.value = null
    }

    class Factory(
        private val budgetRepository: BudgetRepository,
        private val goalRepository: GoalRepository,
        private val categoryRepository: CategoryRepository,
        private val transactionRepository: TransactionRepository,
        private val preferencesRepository: UserPreferencesRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BudgetViewModel(
                budgetRepository,
                goalRepository,
                categoryRepository,
                transactionRepository,
                preferencesRepository,
            ) as T
        }
    }
}
