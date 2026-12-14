package com.barber.salon.domain.model

import java.time.LocalDate
import java.time.LocalTime

/**
 * حالة الفترة الزمنية للموعد.
 */
enum class SlotAvailability {
    AVAILABLE,       // متاح للحجز
    RESERVED,        // محجوز (قيد الانتظار أو مؤكد)
    BLOCKED,         // محجوب بقرار صاحب الصالون
    PAST             // وقت مضى وانتهى
}

/**
 * تمثيل فترة زمنية مدتها 30 دقيقة.
 */
data class TimeSlot(
    val date: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val barberId: String = "barber_salah_main",
    val availability: SlotAvailability = SlotAvailability.AVAILABLE,
    val reasonIfUnavailable: String? = null
) {
    val lockKey: String
        get() = "${date}_${startTime}_$barberId"
}
