package com.barber.salon.domain.usecase

import com.barber.salon.domain.model.AppointmentStatus
import com.barber.salon.domain.repository.AppointmentRepository

class RejectAppointmentUseCase(
    private val appointmentRepository: AppointmentRepository
) {
    suspend operator fun invoke(appointmentId: String): Result<Unit> {
        return appointmentRepository.updateAppointmentStatus(appointmentId, AppointmentStatus.REJECTED)
    }
}
