package com.spendings.data.repository

import com.spendings.data.local.dao.ExpenseDao
import com.spendings.data.local.dao.SavingsDao
import com.spendings.data.local.entity.ExpenseEntity
import com.spendings.data.local.entity.SavingsEntryEntity
import com.spendings.data.preferences.PreferencesRepository
import com.spendings.domain.cycle.SalaryCycle
import com.spendings.domain.finance.FinanceSnapshot
import com.spendings.domain.model.ExpenseDraft
import com.spendings.domain.model.FinanceFailure
import com.spendings.domain.model.MAX_MONEY
import com.spendings.domain.model.SavingsKind
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class FinanceRepository @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val savingsDao: SavingsDao,
    private val preferences: PreferencesRepository,
) {
    private val clock = MutableStateFlow(LocalDate.now())
    private val reservationMutex = Mutex()

    fun observe(): Flow<FinanceSnapshot> {
        return combine(
            clock,
            preferences.settings,
            expenseDao.observeAll(),
            savingsDao.observeAll(),
        ) { today, settings, expenses, savings ->
            FinanceSnapshot(
                today = today,
                settings = settings,
                currentCycle = SalaryCycle.containing(today),
                expenses = expenses.map { it.toDomain() },
                savings = savings.map { it.toDomain() },
            )
        }.distinctUntilChanged()
    }

    fun refreshClock() {
        clock.value = LocalDate.now()
    }

    suspend fun ensureReservations(today: LocalDate = LocalDate.now()) = reservationMutex.withLock {
        val settings = preferences.current()
        if (settings.minimumSavings <= 0L) return@withLock
        val stored = settings.trackingSince
        val origin = if (stored != null) {
            stored
        } else {
            preferences.setTrackingSinceIfMissing(today)
            today
        }
        for (cycle in SalaryCycle.cyclesBetween(origin, today)) {
            if (savingsDao.findReserved(cycle.id) == null) {
                savingsDao.insert(
                    SavingsEntryEntity(
                        amount = settings.minimumSavings,
                        epochDay = cycle.start.toEpochDay(),
                        cycleId = cycle.id,
                        kind = SavingsKind.RESERVED.name,
                        createdAt = System.currentTimeMillis(),
                    ),
                )
            }
        }
    }

    suspend fun addExpense(draft: ExpenseDraft): FinanceFailure? {
        validateExpense(draft)?.let { return it }
        val cycle = SalaryCycle.containing(draft.date)
        expenseDao.insert(
            ExpenseEntity(
                amount = draft.amount,
                category = draft.category.name,
                epochDay = draft.date.toEpochDay(),
                note = draft.note.trim().take(140),
                cycleId = cycle.id,
                createdAt = System.currentTimeMillis(),
            ),
        )
        return null
    }

    suspend fun updateExpense(id: Long, draft: ExpenseDraft): FinanceFailure? {
        validateExpense(draft)?.let { return it }
        expenseDao.update(
            id = id,
            amount = draft.amount,
            category = draft.category.name,
            epochDay = draft.date.toEpochDay(),
            note = draft.note.trim().take(140),
            cycleId = SalaryCycle.containing(draft.date).id,
        )
        return null
    }

    suspend fun deleteExpense(id: Long) {
        expenseDao.deleteById(id)
    }

    suspend fun addExtraSavings(amount: Long): FinanceFailure? {
        if (amount <= 0L || amount > MAX_MONEY) return FinanceFailure.InvalidAmount
        val today = LocalDate.now()
        val cycle = SalaryCycle.containing(today)
        savingsDao.insert(
            SavingsEntryEntity(
                amount = amount,
                epochDay = today.toEpochDay(),
                cycleId = cycle.id,
                kind = SavingsKind.EXTRA.name,
                createdAt = System.currentTimeMillis(),
            ),
        )
        return null
    }

    suspend fun deleteExtraSavings(id: Long) {
        val entry = savingsDao.findById(id) ?: return
        if (entry.kind != SavingsKind.EXTRA.name) return
        savingsDao.deleteById(id)
    }

    /**
     * Replaces the reserved and extra amounts of one cycle.
     * A reserved amount of zero is stored, so the automatic minimum is not recreated later.
     * An extra amount of zero removes the extra entries.
     */
    suspend fun updateCycleAmounts(cycleId: String, reserved: Long, extra: Long): FinanceFailure? {
        if (reserved < 0L || extra < 0L || reserved > MAX_MONEY || extra > MAX_MONEY) {
            return FinanceFailure.InvalidAmount
        }
        val start = runCatching { LocalDate.parse(cycleId) }.getOrNull() ?: return FinanceFailure.InvalidAmount
        val cycle = SalaryCycle.containing(start)
        if (cycle.id != cycleId) return FinanceFailure.InvalidAmount
        reservationMutex.withLock {
            val existing = savingsDao.findReserved(cycle.id)
            if (existing == null) {
                savingsDao.insert(reservedEntry(cycle, reserved))
            } else if (existing.amount != reserved) {
                savingsDao.updateAmount(existing.id, reserved)
            }
            savingsDao.findByCycleAndKind(cycle.id, SavingsKind.EXTRA.name).forEach {
                savingsDao.deleteById(it.id)
            }
            if (extra > 0L) {
                savingsDao.insert(
                    SavingsEntryEntity(
                        amount = extra,
                        epochDay = cycle.start.toEpochDay(),
                        cycleId = cycle.id,
                        kind = SavingsKind.EXTRA.name,
                        createdAt = System.currentTimeMillis(),
                    ),
                )
            }
        }
        return null
    }

    suspend fun updateSettings(
        salary: Long,
        minimum: Long,
        goal: Long,
        language: String,
    ): FinanceFailure? {
        if (salary <= 0L || salary > MAX_MONEY) return FinanceFailure.SalaryNotPositive
        if (minimum < 0L) return FinanceFailure.SavingsNegative
        if (minimum > salary) return FinanceFailure.SavingsExceedSalary
        if (goal <= 0L || goal > MAX_MONEY) return FinanceFailure.GoalNotPositive
        val previous = preferences.current()
        preferences.update(salary, minimum, goal, language)
        if (previous.minimumSavings != minimum) {
            applyMinimumToCurrentCycle(minimum)
        }
        return null
    }

    private fun validateExpense(draft: ExpenseDraft): FinanceFailure? {
        if (draft.amount <= 0L || draft.amount > MAX_MONEY) return FinanceFailure.InvalidAmount
        if (draft.date.isAfter(LocalDate.now())) return FinanceFailure.FutureDate
        return null
    }

    private suspend fun applyMinimumToCurrentCycle(minimum: Long) {
        val cycle = SalaryCycle.containing(LocalDate.now())
        if (minimum <= 0L) {
            savingsDao.findReserved(cycle.id)?.let { savingsDao.deleteById(it.id) }
            return
        }
        ensureReservations()
        val reserved = savingsDao.findReserved(cycle.id)
        if (reserved != null && reserved.amount != minimum) {
            savingsDao.updateAmount(reserved.id, minimum)
        }
    }

    private fun reservedEntry(cycle: SalaryCycle, amount: Long) = SavingsEntryEntity(
        amount = amount,
        epochDay = cycle.start.toEpochDay(),
        cycleId = cycle.id,
        kind = SavingsKind.RESERVED.name,
        createdAt = System.currentTimeMillis(),
    )
}
