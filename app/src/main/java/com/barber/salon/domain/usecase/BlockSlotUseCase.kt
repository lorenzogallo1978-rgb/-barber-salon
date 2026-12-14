package com.barber.salon.domain.usecase

import com.barber.salon.data.repository.AppointmentRepository
import java.time.LocalDate
import java.time.LocalTime

/**
 * حجب فترة زمنية أو حجب يوم كامل من قبل صاحب الصالون (إجازة/وقت خاص).
 */
class BlockSlotUseCase(
    private val appointmentRepository: AppointmentRepository
) {

    suspend fun blockSingleSlot(
        date: LocalDate,
        startTime: LocalTime,
        endTime: LocalTime,
        reason: String = "محجوب من إدارة الصالون",
        barberId: String = "barber_salah_main"
    ) {
        appointmentRepository.blockSlot(
            date = date,
            startTime = startTime,
            endTime = endTime,
            reason = reason,
            barberId = barberId
        )
    }

    suspend fun blockEntireDay(
        date: LocalDate,
        openingTime: LocalTime,
        closingTime: LocalTime,
        reason: String = "إجازة الصالون",
        slotDurationMinutes: Int = 30,
        barberId: String = "barber_salah_main"
    ) {
        var current = openingTime
        while (current.plusMinutes(slotDurationMinutes.toLong()) <= closingTime) {
            val end = current.plusMinutes(slotDurationMinutes.toLong())
            appointmentRepository.blockSlot(
                date = date,
                startTime = current,
                endTime = end,
                reason = reason,
                barberId = barberId
            )
            current = end
        }
    }

    suspend fun unblockSlot(slotId: String) {
        appointmentRepository.unblockSlot(slotId)
    }
}
