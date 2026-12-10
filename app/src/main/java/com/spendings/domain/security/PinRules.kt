package com.spendings.domain.security

object PinRules {
    const val LENGTH = 4

    fun isValid(pin: String): Boolean = pin.length == LENGTH && pin.all { it.isDigit() }
}
