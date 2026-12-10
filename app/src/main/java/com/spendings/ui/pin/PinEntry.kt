package com.spendings.ui.pin

import com.spendings.domain.security.PinRules
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PinPadState(
    val digits: String = "",
    val error: PinError? = null,
    val busy: Boolean = false,
)

enum class PinError {
    Wrong,
    Mismatch,
    Cooldown,
}

/**
 * Four-digit entry with a short pause after repeated wrong codes.
 * [onPin] runs only when four digits have been entered.
 */
internal class PinEntry(
    private val scope: CoroutineScope,
    private val onPin: suspend (String) -> Unit,
) {
    private val state = MutableStateFlow(PinPadState())
    val pad: StateFlow<PinPadState> = state.asStateFlow()
    private var failures = 0
    private var cooldownUntil = 0L

    fun onDigit(digit: Char) {
        if (!digit.isDigit()) return
        val current = state.value
        if (current.busy) return
        if (System.currentTimeMillis() < cooldownUntil) {
            state.value = PinPadState(error = PinError.Cooldown)
            return
        }
        val next = current.digits + digit
        if (next.length < PinRules.LENGTH) {
            state.value = PinPadState(digits = next)
            return
        }
        state.value = PinPadState(digits = next, busy = true)
        scope.launch {
            try {
                onPin(next)
            } finally {
                state.update { it.copy(busy = false) }
            }
        }
    }

    fun onDelete() {
        val current = state.value
        if (current.busy || current.digits.isEmpty()) return
        state.value = current.copy(digits = current.digits.dropLast(1), error = null)
    }

    fun clear() {
        state.value = PinPadState()
    }

    fun reject() {
        failures += 1
        if (failures >= MAX_FAILURES) {
            failures = 0
            cooldownUntil = System.currentTimeMillis() + COOLDOWN_MS
            state.value = PinPadState(error = PinError.Cooldown)
        } else {
            state.value = PinPadState(error = PinError.Wrong)
        }
    }

    fun mismatch() {
        state.value = PinPadState(error = PinError.Mismatch)
    }

    fun resetFailures() {
        failures = 0
        cooldownUntil = 0L
    }

    private companion object {
        const val MAX_FAILURES = 5
        const val COOLDOWN_MS = 30_000L
    }
}
