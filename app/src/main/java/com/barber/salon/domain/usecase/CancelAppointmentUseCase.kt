package com.barber.salon.domain.usecase

import com.barber.salon.data.local.entity.AppointmentEntity
import com.barber.salon.data.model.AppointmentStatus
import com.barber.salon.data.remote.RemoteBookingDataSource
import com.barber.salon.data.repository.AppointmentRepository
import com.barber.salon.domain.model.BookingResult

/**
 * إلغاء موعد مؤكد أو معلق مع تحرير الفترة فوراً لتعود متاحة للزبائن.
 * السجل يحتفظ بحالة CANCELLED مع عدم الحذف.
 */
class CancelAppointmentUseCase(
    private val appointmentRepository: AppointmentRepository,
    private val remoteDataSource: RemoteBookingDataSource? = null
) {

    suspend operator fun invoke(appointment: AppointmentEntity, cancellationReason: String? = null): BookingResult {
        val lockKey = "${appointment.date}_${appointment.startTime}_${appointment.barberId}"

        if (remoteDataSource != null) {
            val serverResult = remoteDataSource.cancelAppointmentOnServer(appointment.id, lockKey, cancellationReason)
            if (serverResult !is BookingResult.Success) {
                return serverResult
            }
        }

        val updatedAppointment = appointment.copy(
            status = AppointmentStatus.CANCELLED,
            notes = if (cancellationReason.isNullOrBlank()) appointment.notes else "${appointment.notes.orEmpty()} [سبب الإلغاء: $cancellationReason]".trim(),
            updatedAt = System.currentTimeMillis(),
            isSynced = true
        )
        appointmentRepository.saveAppointmentLocally(updatedAppointment)

        return BookingResult.Success(updatedAppointment)
    }
}
