package com.spendings.data.security

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/** Unlock lives in memory. Leaving the app or killing the process locks it again. */
@Singleton
class PinSession @Inject constructor() {
    private val unlockedFlag = MutableStateFlow(false)
    val unlocked: StateFlow<Boolean> = unlockedFlag

    private val locks = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val lockEvents: SharedFlow<Unit> = locks

    fun unlock() {
        unlockedFlag.value = true
    }

    fun lock() {
        unlockedFlag.value = false
        locks.tryEmit(Unit)
    }
}
