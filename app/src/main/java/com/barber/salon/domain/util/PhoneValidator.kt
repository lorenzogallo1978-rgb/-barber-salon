package com.barber.salon.domain.util

import com.barber.salon.domain.model.ValidationResult

/**
 * التحقق من وتنسيق أرقام الهواتف وفق المعيار الدولي E.164.
 */
object PhoneValidator {

    private val E164_REGEX = Regex("^\\+[1-9]\\d{7,14}$")

    /**
     * التحقق من الاسم.
     */
    fun validateCustomerName(name: String): ValidationResult {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> ValidationResult.Error("يرجى إدخال اسم الزبون")
            trimmed.length < 3 -> ValidationResult.Error("يجب أن يحتوي الاسم على 3 أحرف على الأقل")
            trimmed.length > 50 -> ValidationResult.Error("اسم الزبون طويل جداً")
            else -> ValidationResult.Success
        }
    }

    /**
     * التحقق والتنسيق الدولي E.164 (يدعم الأرقام التركية والسعودية والدولية).
     */
    fun validateAndFormatPhone(rawPhone: String, defaultCountryCode: String = "+90"): Pair<ValidationResult, String> {
        val cleaned = rawPhone.replace(" ", "").replace("-", "").replace("(", "").replace(")", "").trim()

        if (cleaned.isEmpty()) {
            return Pair(ValidationResult.Error("يرجى إدخال رقم الهاتف"), "")
        }

        val formatted = when {
            cleaned.startsWith("+") -> cleaned
            cleaned.startsWith("00") -> "+" + cleaned.substring(2)
            cleaned.startsWith("0") -> defaultCountryCode + cleaned.substring(1)
            else -> defaultCountryCode + cleaned
        }

        return if (E164_REGEX.matches(formatted)) {
            Pair(ValidationResult.Success, formatted)
        } else {
            Pair(
                ValidationResult.Error("رقم الهاتف غير صالح. يرجى التأكد من كتابة الرقم مع مفتاح الدولة الصحيح مثل: +905XXXXXXXXX"),
                formatted
            )
        }
    }
}
