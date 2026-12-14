package com.barber.salon.data.model

/**
 * حالات الموعد المعتمدة في النظام بالكامل.
 */
enum class AppointmentStatus(val arabicTitle: String) {
    PENDING("بانتظار التأكيد"),
    CONFIRMED("مؤكد"),
    REJECTED("مرفوض"),
    CANCELLED("ملغى");

    companion object {
        fun fromString(value: String): AppointmentStatus {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: PENDING
        }
    }
}
