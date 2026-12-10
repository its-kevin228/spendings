package com.spendings.data.repository

import com.spendings.data.local.entity.ExpenseEntity
import com.spendings.data.local.entity.SavingsEntryEntity
import com.spendings.domain.model.Expense
import com.spendings.domain.model.ExpenseCategory
import com.spendings.domain.model.SavingsEntry
import com.spendings.domain.model.SavingsKind
import java.time.LocalDate

fun ExpenseEntity.toDomain(): Expense {
    return Expense(
        id = id,
        amount = amount,
        category = runCatching { ExpenseCategory.valueOf(category) }.getOrDefault(ExpenseCategory.OTHER),
        date = LocalDate.ofEpochDay(epochDay),
        note = note,
        cycleId = cycleId,
    )
}

fun SavingsEntryEntity.toDomain(): SavingsEntry {
    return SavingsEntry(
        id = id,
        amount = amount,
        date = LocalDate.ofEpochDay(epochDay),
        cycleId = cycleId,
        kind = runCatching { SavingsKind.valueOf(kind) }.getOrDefault(SavingsKind.EXTRA),
    )
}
