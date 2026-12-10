package com.spendings.ui.pin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spendings.data.security.PinRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow

enum class PinChangeStep {
    Current,
    New,
    Confirm,
    Done,
}

@HiltViewModel
class PinChangeViewModel @Inject constructor(
    private val repository: PinRepository,
) : ViewModel() {
    private val stepState = MutableStateFlow(PinChangeStep.Current)
    val step: StateFlow<PinChangeStep> = stepState.asStateFlow()

    private var pendingNew: String? = null
    private val entry = PinEntry(viewModelScope) { pin -> onComplete(pin) }
    val pad: StateFlow<PinPadState> = entry.pad

    private val savedChannel = Channel<Unit>(Channel.BUFFERED)
    val saved = savedChannel.receiveAsFlow()

    fun onDigit(digit: Char) = entry.onDigit(digit)

    fun onDelete() = entry.onDelete()

    fun stepBack(): Boolean {
        return when (stepState.value) {
            PinChangeStep.Confirm -> {
                pendingNew = null
                stepState.value = PinChangeStep.New
                entry.clear()
                true
            }
            PinChangeStep.New -> {
                stepState.value = PinChangeStep.Current
                entry.clear()
                true
            }
            PinChangeStep.Current, PinChangeStep.Done -> false
        }
    }

    private suspend fun onComplete(pin: String) {
        when (stepState.value) {
            PinChangeStep.Current -> {
                if (repository.verify(pin)) {
                    entry.resetFailures()
                    stepState.value = PinChangeStep.New
                    entry.clear()
                } else {
                    entry.reject()
                }
            }
            PinChangeStep.New -> {
                pendingNew = pin
                stepState.value = PinChangeStep.Confirm
                entry.clear()
            }
            PinChangeStep.Confirm -> {
                if (pendingNew != pin) {
                    pendingNew = null
                    stepState.value = PinChangeStep.New
                    entry.mismatch()
                } else {
                    repository.save(pin)
                    pendingNew = null
                    stepState.value = PinChangeStep.Done
                    entry.clear()
                    savedChannel.send(Unit)
                }
            }
            PinChangeStep.Done -> Unit
        }
    }
}
