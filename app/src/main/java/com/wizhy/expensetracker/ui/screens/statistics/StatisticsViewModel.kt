package com.wizhy.expensetracker.ui.screens.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.data.preferences.UserPreferencesRepository
import com.wizhy.expensetracker.data.repository.CategoryRepository
import com.wizhy.expensetracker.data.repository.TransactionRepository
import com.wizhy.expensetracker.domain.model.TransactionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import kotlin.math.roundToInt

data class ReportCategoryItem(
    val categoryId: Long?,
    val name: String,
    val iconName: String,
    val colorHex: Long,
    val amountMinor: Long,
    val percentOfTotal: Int,
    val vsLastMonthPercent: Int?,
)

data class ReportUiState(
    val currencyCode: String = "INR",
    val selectedMonth: YearMonth = YearMonth.now(),
    val isExpenseTab: Boolean = true,
    val showDonutChart: Boolean = true,
    val totalAmountMinor: Long = 0L,
    val categories: List<ReportCategoryItem> = emptyList(),
    val selectedCategoryIndex: Int? = null,
)

class StatisticsViewModel(
    transactionRepository: TransactionRepository,
    categoryRepository: CategoryRepository,
    preferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val selectedMonth = MutableStateFlow(YearMonth.now())
    private val isExpenseTab = MutableStateFlow(true)
    private val showDonutChart = MutableStateFlow(true)
    private val selectedCategoryIndex = MutableStateFlow<Int?>(null)

    private val fallbackPalette = listOf(
        0xFF8B5CF6L,
        0xFF2E90FAL,
        0xFF22C55EL,
        0xFFF97316L,
        0xFFEC4899L,
        0xFF14B8A6L,
        0xFF6366F1L,
    )

    val uiState: StateFlow<ReportUiState> = combine(
        transactionRepository.observeAll(),
        categoryRepository.observeAll(),
        preferencesRepository.preferences,
        selectedMonth,
        isExpenseTab,
        showDonutChart,
        selectedCategoryIndex,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val transactions = values[0] as List<TransactionEntity>
        @Suppress("UNCHECKED_CAST")
        val allCategories = values[1] as List<CategoryEntity>
        val prefs = values[2] as com.wizhy.expensetracker.data.preferences.UserPreferences
        val month = values[3] as YearMonth
        val expenseSelected = values[4] as Boolean
        val donutMode = values[5] as Boolean
        val activeSlice = values[6] as Int?

        val targetType = if (expenseSelected) TransactionType.EXPENSE else TransactionType.INCOME
        val zone = ZoneId.systemDefault()
        val prevMonth = month.minusMonths(1)
        val categoriesById = allCategories.associateBy { it.id }

        val currentSums = mutableMapOf<Long?, Long>()
        val prevSums = mutableMapOf<Long?, Long>()

        transactions.forEach { tx ->
            if (tx.type != targetType || tx.currencyCode != prefs.defaultCurrencyCode) return@forEach
            val txMonth = YearMonth.from(Instant.ofEpochMilli(tx.dateEpochMs).atZone(zone).toLocalDate())
            when (txMonth) {
                month -> currentSums[tx.categoryId] = (currentSums[tx.categoryId] ?: 0L) + tx.amountMinor
                prevMonth -> prevSums[tx.categoryId] = (prevSums[tx.categoryId] ?: 0L) + tx.amountMinor
            }
        }

        val total = currentSums.values.sum()
        val items = currentSums.entries
            .sortedByDescending { it.value }
            .mapIndexed { idx, (catId, amount) ->
                val cat = catId?.let { categoriesById[it] }
                val pct = if (total > 0L) ((amount.toFloat() / total.toFloat()) * 100f).roundToInt() else 0
                val prevAmt = prevSums[catId] ?: 0L
                val deltaPct = if (prevAmt > 0L) {
                    (((amount - prevAmt).toFloat() / prevAmt.toFloat()) * 100f).roundToInt()
                } else {
                    null
                }
                ReportCategoryItem(
                    categoryId = catId,
                    name = cat?.name ?: if (expenseSelected) "Other" else "Other Income",
                    iconName = cat?.iconName ?: "category",
                    colorHex = fallbackPalette[idx % fallbackPalette.size],
                    amountMinor = amount,
                    percentOfTotal = pct,
                    vsLastMonthPercent = deltaPct,
                )
            }

        ReportUiState(
            currencyCode = prefs.defaultCurrencyCode,
            selectedMonth = month,
            isExpenseTab = expenseSelected,
            showDonutChart = donutMode,
            totalAmountMinor = total,
            categories = items,
            selectedCategoryIndex = activeSlice?.takeIf { it in items.indices } ?: if (items.isNotEmpty()) 0 else null,
        )
    }.flowOn(Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReportUiState(),
    )

    fun selectMonth(month: YearMonth) {
        selectedMonth.value = month
        selectedCategoryIndex.value = null
    }

    fun selectExpenseTab(isExpense: Boolean) {
        isExpenseTab.value = isExpense
        selectedCategoryIndex.value = null
    }

    fun setDonutMode(isDonut: Boolean) {
        showDonutChart.value = isDonut
    }

    fun selectSlice(index: Int) {
        selectedCategoryIndex.value = if (selectedCategoryIndex.value == index) null else index
    }

    class Factory(
        private val transactionRepository: TransactionRepository,
        private val categoryRepository: CategoryRepository,
        private val preferencesRepository: UserPreferencesRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StatisticsViewModel(
                transactionRepository,
                categoryRepository,
                preferencesRepository,
            ) as T
        }
    }
}
