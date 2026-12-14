package com.barber.salon.domain.usecase

import com.barber.salon.data.local.entity.AppointmentEntity
import com.barber.salon.data.model.AppointmentStatus
import com.barber.salon.data.remote.RemoteBookingDataSource
import com.barber.salon.data.repository.AppointmentRepository
import com.barber.salon.domain.model.BookingResult

/**
 * تأكيد الموعد من قبل صاحب الصالون مع التحقق من الخادم وتحديث الحالة إلى CONFIRMED.
 */
class ConfirmAppointmentUseCase(
    private val appointmentRepository: AppointmentRepository,
    private val remoteDataSource: RemoteBookingDataSource? = null
) {

    suspend operator fun invoke(appointment: AppointmentEntity): BookingResult {
        val lockKey = "${appointment.date}_${appointment.startTime}_${appointment.barberId}"

        // التحقق وتأكيد القفل على الخادم أولاً
        if (remoteDataSource != null) {
            val serverResult = remoteDataSource.confirmAppointmentOnServer(appointment.id, lockKey)
            if (serverResult !is BookingResult.Success) {
                return serverResult
            }
        }

        // تحديث قاعدة البيانات المحلية
        val updatedAppointment = appointment.copy(
            status = AppointmentStatus.CONFIRMED,
            updatedAt = System.currentTimeMillis(),
            isSynced = true
        )
        appointmentRepository.saveAppointmentLocally(updatedAppointment)

        return BookingResult.Success(updatedAppointment)
    }
}
