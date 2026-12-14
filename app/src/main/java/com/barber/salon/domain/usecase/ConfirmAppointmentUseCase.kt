package com.barber.salon.domain.usecase

import com.barber.salon.domain.model.AppointmentStatus
import com.barber.salon.domain.repository.AppointmentRepository

class ConfirmAppointmentUseCase(
    private val appointmentRepository: AppointmentRepository
) {
    suspend operator fun invoke(appointmentId: String): Result<Unit> {
        return appointmentRepository.updateAppointmentStatus(appointmentId, AppointmentStatus.CONFIRMED)
    }
}
