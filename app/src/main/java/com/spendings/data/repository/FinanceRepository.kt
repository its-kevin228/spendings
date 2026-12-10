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
                currentCycle = SalaryCycle.containing(today, settings.payday),
                expenses = expenses.map { it.toDomain() },
                savings = savings.map { it.toDomain() },
            )
        }.distinctUntilChanged()
    }

    fun refreshClock() {
        clock.value = LocalDate.now()
    }

    /**
     * Records the two cycles before the current one, once.
     * The current salary is credited only when the user presses payday.
     */
    suspend fun ensureReservations(today: LocalDate = LocalDate.now()) = reservationMutex.withLock {
        val settings = preferences.current()
        val current = SalaryCycle.containing(today, settings.payday)
        if (!preferences.isOpeningSeeded()) {
            preferences.setTrackingSinceIfMissing(today)
            if (settings.minimumSavings > 0L) {
                listOf(1, 2).forEach { monthsBack ->
                    val cycle = current.shift(-monthsBack, settings.payday)
                    if (savingsDao.findReserved(cycle.id) == null) {
                        savingsDao.insert(reservedEntry(cycle, settings.minimumSavings))
                    }
                }
            }
            preferences.setOpeningSeeded()
        }
        clearAutomaticCurrentReservation(current)
    }

    private suspend fun clearAutomaticCurrentReservation(current: SalaryCycle) {
        if (preferences.isPaydayManual()) return
        savingsDao.findReserved(current.id)?.let { savingsDao.deleteById(it.id) }
        preferences.setPaydayManual()
    }

    suspend fun receivePayday(today: LocalDate = LocalDate.now()): FinanceFailure? = reservationMutex.withLock {
        val settings = preferences.current()
        if (settings.minimumSavings < 0L) return@withLock FinanceFailure.SavingsNegative
        if (settings.minimumSavings > settings.monthlySalary) return@withLock FinanceFailure.SavingsExceedSalary
        val cycle = SalaryCycle.containing(today, settings.payday)
        if (savingsDao.findReserved(cycle.id) != null) return@withLock FinanceFailure.PaydayAlreadyReceived
        savingsDao.insert(reservedEntry(cycle, settings.minimumSavings))
        null
    }

    suspend fun addExpense(draft: ExpenseDraft): FinanceFailure? {
        validateExpense(draft)?.let { return it }
        val cycle = cycleFor(draft.date)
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
            cycleId = cycleFor(draft.date).id,
        )
        return null
    }

    suspend fun deleteExpense(id: Long) {
        expenseDao.deleteById(id)
    }

    suspend fun addExtraSavings(amount: Long): FinanceFailure? {
        if (amount <= 0L || amount > MAX_MONEY) return FinanceFailure.InvalidAmount
        val today = LocalDate.now()
        val cycle = cycleFor(today)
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
        val payday = preferences.current().payday
        val aligned = SalaryCycle.fromStoredId(cycleId, payday) ?: return FinanceFailure.InvalidAmount
        val start = aligned.start
        val matchesPayday = SalaryCycle.containing(start, payday).id == cycleId
        val alreadyStored = savingsDao.findByCycleAndKind(cycleId, SavingsKind.RESERVED.name).isNotEmpty() ||
            savingsDao.findByCycleAndKind(cycleId, SavingsKind.EXTRA.name).isNotEmpty()
        if (!matchesPayday && !alreadyStored) return FinanceFailure.InvalidAmount
        val cycle = aligned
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
        payday: Int,
        language: String,
    ): FinanceFailure? {
        if (salary <= 0L || salary > MAX_MONEY) return FinanceFailure.SalaryNotPositive
        if (minimum < 0L) return FinanceFailure.SavingsNegative
        if (minimum > salary) return FinanceFailure.SavingsExceedSalary
        if (goal <= 0L || goal > MAX_MONEY) return FinanceFailure.GoalNotPositive
        if (payday !in SalaryCycle.MIN_PAYDAY..SalaryCycle.MAX_PAYDAY) return FinanceFailure.InvalidPayday
        val previous = preferences.current()
        if (previous.payday != payday) {
            reservationMutex.withLock {
                realignCycles(previous.payday, payday)
            }
        }
        preferences.update(salary, minimum, goal, payday, language)
        if (previous.minimumSavings != minimum) {
            applyMinimumToCurrentCycle(minimum)
        } else if (previous.payday != payday) {
            ensureReservations()
        }
        return null
    }

    private fun validateExpense(draft: ExpenseDraft): FinanceFailure? {
        if (draft.amount <= 0L || draft.amount > MAX_MONEY) return FinanceFailure.InvalidAmount
        if (draft.date.isAfter(LocalDate.now())) return FinanceFailure.FutureDate
        return null
    }

    private suspend fun cycleFor(date: LocalDate): SalaryCycle {
        return SalaryCycle.containing(date, preferences.current().payday)
    }

    /**
     * Moves existing rows onto the new payday grid.
     * The open cycle keeps its reserved amount, so changing the payday does not
     * create a second minimum for the cycle that is already underway.
     */
    private suspend fun realignCycles(oldPayday: Int, newPayday: Int) {
        val today = LocalDate.now()
        val oldCurrent = SalaryCycle.containing(today, oldPayday)
        val newCurrent = SalaryCycle.containing(today, newPayday)
        val movedId = if (oldCurrent.id != newCurrent.id) {
            val openReserved = savingsDao.findReserved(oldCurrent.id)
            val alreadyThere = savingsDao.findReserved(newCurrent.id)
            if (openReserved != null && alreadyThere == null) {
                savingsDao.updatePlacement(openReserved.id, newCurrent.id, newCurrent.start.toEpochDay())
                openReserved.id
            } else {
                null
            }
        } else {
            null
        }
        expenseDao.listAll().forEach { entity ->
            val date = LocalDate.ofEpochDay(entity.epochDay)
            val cycleId = SalaryCycle.containing(date, newPayday).id
            if (cycleId != entity.cycleId) expenseDao.updateCycleId(entity.id, cycleId)
        }
        savingsDao.listAll().forEach { entity ->
            if (entity.id == movedId) return@forEach
            val date = LocalDate.ofEpochDay(entity.epochDay)
            val cycleId = SalaryCycle.containing(date, newPayday).id
            if (cycleId != entity.cycleId) {
                savingsDao.updatePlacement(entity.id, cycleId, entity.epochDay)
            }
        }
        savingsDao.listAll()
            .filter { it.kind == SavingsKind.RESERVED.name }
            .groupBy { it.cycleId }
            .values
            .forEach { rows ->
                if (rows.size <= 1) return@forEach
                val keep = rows.maxWith(compareBy({ it.amount }, { it.id }))
                rows.filter { it.id != keep.id }.forEach { savingsDao.deleteById(it.id) }
            }
    }

    private suspend fun applyMinimumToCurrentCycle(minimum: Long) {
        val cycle = cycleFor(LocalDate.now())
        val reserved = savingsDao.findReserved(cycle.id) ?: return
        if (minimum <= 0L) {
            savingsDao.deleteById(reserved.id)
            return
        }
        if (reserved.amount != minimum) {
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
