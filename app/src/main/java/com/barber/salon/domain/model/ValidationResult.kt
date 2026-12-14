package com.barber.salon.domain.model

/**
 * نتيجة التحقق من صحة المدخلات.
 */
sealed class ValidationResult {
    data object Success : ValidationResult()
    data class Error(val message: String) : ValidationResult()

    val isValid: Boolean
        get() = this is Success
}
