package com.example.myapplication.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.SmsRepository
import com.example.myapplication.data.local.TransactionEntity
import com.example.myapplication.data.sms.TransactionCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class MonthKey(val year: Int, val month0: Int) {

    fun shifted(deltaMonths: Int): MonthKey {
        val calendar = calendarStartOfMonth()
        calendar.add(Calendar.MONTH, deltaMonths)
        return MonthKey(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH))
    }

    fun rangeMillis(): LongRange {
        val start = calendarStartOfMonth().timeInMillis
        val endCalendar = calendarStartOfMonth()
        endCalendar.add(Calendar.MONTH, 1)
        return start until endCalendar.timeInMillis
    }

    private fun calendarStartOfMonth(): Calendar = Calendar.getInstance().apply {
        clear()
        set(year, month0, 1)
    }

    companion object {
        fun current(): MonthKey {
            val calendar = Calendar.getInstance()
            return MonthKey(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH))
        }
    }
}

data class CategoryTotal(
    val category: TransactionCategory,
    val totalMinor: Long
)

data class MonthSummary(
    val label: String,
    val spentMinor: Long,
    val receivedMinor: Long,
    val transactions: List<TransactionEntity>,
    val categoryTotals: List<CategoryTotal>
)

class SpendViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SmsRepository(application)

    private val monthKey = MutableStateFlow(MonthKey.current())
    private val syncing = MutableStateFlow(false)

    val isSyncing: StateFlow<Boolean> = syncing

    val summary: StateFlow<MonthSummary?> = combine(
        repository.observeAll(),
        monthKey
    ) { transactions, key ->
        val range = key.rangeMillis()
        val inMonth = transactions.filter { it.timestampMillis in range }
            .sortedByDescending { it.timestampMillis }
        val formatter = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH)
        val categoryTotals = inMonth
            .filter { !it.isCredit }
            .groupBy { runCatching { TransactionCategory.valueOf(it.category) }.getOrDefault(TransactionCategory.Other) }
            .map { (category, txns) -> CategoryTotal(category, txns.sumOf { it.amountMinor }) }
            .sortedByDescending { it.totalMinor }
        MonthSummary(
            label = formatter.format(range.first),
            spentMinor = inMonth.filter { !it.isCredit }.sumOf { it.amountMinor },
            receivedMinor = inMonth.filter { it.isCredit }.sumOf { it.amountMinor },
            transactions = inMonth,
            categoryTotals = categoryTotals
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    fun previousMonth() { monthKey.value = monthKey.value.shifted(-1) }

    fun nextMonth() { monthKey.value = monthKey.value.shifted(1) }

    fun refresh() {
        if (syncing.value) return
        viewModelScope.launch {
            syncing.value = true
            runCatching { repository.sync() }
            syncing.value = false
        }
    }

    fun clearAll() {
        viewModelScope.launch { runCatching { repository.clear() } }
    }
}
