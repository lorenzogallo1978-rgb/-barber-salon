package com.barber.salon.domain.usecase

import com.barber.salon.domain.repository.AppointmentRepository
import java.time.LocalDate
import java.time.LocalTime

class BlockSlotUseCase(
    private val appointmentRepository: AppointmentRepository
) {
    suspend operator fun invoke(
        date: LocalDate,
        startTime: LocalTime,
        endTime: LocalTime,
        barberId: String = "default_barber",
        reason: String = ""
    ): Result<Unit> {
        return appointmentRepository.blockSlot(date, startTime, endTime, barberId, reason)
    }
}
