package com.spendings.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spendings.data.repository.FinanceRepository
import com.spendings.domain.finance.FinanceSnapshot
import com.spendings.domain.model.Completion
import com.spendings.domain.model.ExpenseDraft
import com.spendings.domain.model.FinanceFailure
import com.spendings.worker.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface FinanceUiState {
    data object Loading : FinanceUiState
    data class Ready(val snapshot: FinanceSnapshot) : FinanceUiState
    data object Error : FinanceUiState
}

sealed interface FinanceEvent {
    data class Failed(val failure: FinanceFailure) : FinanceEvent
    data class Completed(val kind: Completion) : FinanceEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FinanceViewModel @Inject constructor(
    private val repository: FinanceRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {
    private val retry = MutableStateFlow(0)
    private val eventsChannel = Channel<FinanceEvent>(Channel.BUFFERED)
    private val savingFlag = MutableStateFlow(false)

    val saving: StateFlow<Boolean> = savingFlag
    val events: Flow<FinanceEvent> = eventsChannel.receiveAsFlow()

    val state: StateFlow<FinanceUiState> = retry.flatMapLatest {
        flow {
            repository.ensureReservations()
            emitAll(repository.observe())
        }.map<FinanceSnapshot, FinanceUiState> { FinanceUiState.Ready(it) }
            .catch { emit(FinanceUiState.Error) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FinanceUiState.Loading)

    fun retry() {
        retry.update { it + 1 }
    }

    fun onForeground() {
        viewModelScope.launch {
            repository.refreshClock()
            repository.ensureReservations()
        }
    }

    fun addExpense(draft: ExpenseDraft) {
        launchWrite {
            val failure = repository.addExpense(draft)
            if (failure == null) {
                eventsChannel.send(FinanceEvent.Completed(Completion.Expense))
            } else {
                eventsChannel.send(FinanceEvent.Failed(failure))
            }
        }
    }

    fun updateExpense(id: Long, draft: ExpenseDraft) {
        launchWrite {
            val failure = repository.updateExpense(id, draft)
            if (failure == null) {
                eventsChannel.send(FinanceEvent.Completed(Completion.ExpenseUpdated))
            } else {
                eventsChannel.send(FinanceEvent.Failed(failure))
            }
        }
    }

    fun deleteExpense(id: Long) {
        viewModelScope.launch { repository.deleteExpense(id) }
    }

    fun receivePayday() {
        launchWrite {
            val failure = repository.receivePayday()
            if (failure == null) {
                eventsChannel.send(FinanceEvent.Completed(Completion.Payday))
            } else {
                eventsChannel.send(FinanceEvent.Failed(failure))
            }
        }
    }

    fun addExtraSavings(amount: Long) {
        launchWrite {
            val failure = repository.addExtraSavings(amount)
            if (failure == null) {
                eventsChannel.send(FinanceEvent.Completed(Completion.Savings))
            } else {
                eventsChannel.send(FinanceEvent.Failed(failure))
            }
        }
    }

    fun deleteExtraSavings(id: Long) {
        viewModelScope.launch { repository.deleteExtraSavings(id) }
    }

    fun updateCycleAmounts(cycleId: String, reserved: Long, extra: Long) {
        launchWrite {
            val failure = repository.updateCycleAmounts(cycleId, reserved, extra)
            if (failure == null) {
                eventsChannel.send(FinanceEvent.Completed(Completion.SavingsUpdated))
            } else {
                eventsChannel.send(FinanceEvent.Failed(failure))
            }
        }
    }

    fun saveSettings(salary: Long, minimum: Long, goal: Long, payday: Int, language: String) {
        launchWrite {
            val failure = repository.updateSettings(salary, minimum, goal, payday, language)
            if (failure == null) {
                ReminderScheduler.schedule(context, payday)
                eventsChannel.send(FinanceEvent.Completed(Completion.Settings))
            } else {
                eventsChannel.send(FinanceEvent.Failed(failure))
            }
        }
    }

    private fun launchWrite(block: suspend () -> Unit) {
        if (savingFlag.value) return
        viewModelScope.launch {
            savingFlag.value = true
            try {
                block()
            } finally {
                savingFlag.value = false
            }
        }
    }
}
