package com.spendings.ui.pin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spendings.data.security.PinRepository
import com.spendings.data.security.PinSession
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class PinLockViewModel @Inject constructor(
    private val repository: PinRepository,
    private val session: PinSession,
) : ViewModel() {
    val configured: StateFlow<Boolean?> = repository.configured
        .map<Boolean, Boolean?> { value -> value }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val unlocked: StateFlow<Boolean> = session.unlocked

    private val awaiting = MutableStateFlow(false)
    val awaitingConfirm: StateFlow<Boolean> = awaiting

    private var pendingCreate: String? = null
    private val entry = PinEntry(viewModelScope) { pin -> onComplete(pin) }
    val pad: StateFlow<PinPadState> = entry.pad

    init {
        viewModelScope.launch {
            session.lockEvents.collect {
                pendingCreate = null
                awaiting.value = false
                entry.resetFailures()
                entry.clear()
            }
        }
    }

    fun onDigit(digit: Char) = entry.onDigit(digit)

    fun onDelete() = entry.onDelete()

    fun cancelConfirm() {
        pendingCreate = null
        awaiting.value = false
        entry.clear()
    }

    private suspend fun onComplete(pin: String) {
        if (session.unlocked.value) return
        val pending = pendingCreate
        if (pending == null && !repository.hasPin()) {
            pendingCreate = pin
            awaiting.value = true
            entry.clear()
            return
        }
        if (pending != null) {
            if (pending != pin) {
                pendingCreate = null
                awaiting.value = false
                entry.mismatch()
            } else {
                repository.save(pin)
                pendingCreate = null
                awaiting.value = false
                entry.resetFailures()
                session.unlock()
                entry.clear()
            }
            return
        }
        if (repository.verify(pin)) {
            entry.resetFailures()
            session.unlock()
            entry.clear()
        } else {
            entry.reject()
        }
    }
}
