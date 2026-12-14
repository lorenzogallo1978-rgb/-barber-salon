package com.barber.salon.domain.usecase

import com.barber.salon.data.local.entity.AppointmentEntity
import com.barber.salon.data.model.AppointmentStatus
import com.barber.salon.data.remote.RemoteBookingDataSource
import com.barber.salon.data.repository.AppointmentRepository
import com.barber.salon.domain.model.BookingResult

/**
 * رفض الموعد مع تحرير قفله فوراً ليصبح متاحاً للزبائن الآخرين.
 * لا يتم حذف السجل بل يتم تغيير حالته إلى REJECTED حفظاً للأرشيف وسجل التغييرات.
 */
class RejectAppointmentUseCase(
    private val appointmentRepository: AppointmentRepository,
    private val remoteDataSource: RemoteBookingDataSource? = null
) {

    suspend operator fun invoke(appointment: AppointmentEntity, reason: String? = null): BookingResult {
        val lockKey = "${appointment.date}_${appointment.startTime}_${appointment.barberId}"

        // تحرير القفل على الخادم ونقل الحالة إلى REJECTED
        if (remoteDataSource != null) {
            val serverResult = remoteDataSource.rejectAppointmentOnServer(appointment.id, lockKey, reason)
            if (serverResult !is BookingResult.Success) {
                return serverResult
            }
        }

        val updatedAppointment = appointment.copy(
            status = AppointmentStatus.REJECTED,
            notes = if (reason.isNullOrBlank()) appointment.notes else "${appointment.notes.orEmpty()} [سبب الرفض: $reason]".trim(),
            updatedAt = System.currentTimeMillis(),
            isSynced = true
        )
        appointmentRepository.saveAppointmentLocally(updatedAppointment)

        return BookingResult.Success(updatedAppointment)
    }
}
