package com.barber.salon.domain.usecase

import com.barber.salon.domain.model.Appointment
import com.barber.salon.domain.model.AppointmentStatus
import com.barber.salon.domain.repository.AppointmentRepository
import com.barber.salon.domain.repository.SalonSettingsRepository
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class RequestBookingUseCase(
    private val appointmentRepository: AppointmentRepository,
    private val salonSettingsRepository: SalonSettingsRepository
) {
    suspend operator fun invoke(
        clientName: String,
        clientPhone: String,
        date: LocalDate,
        timeSlot: String
    ): Result<Unit> {
        return try {
            if (clientName.trim().length < 2) {
                return Result.failure(IllegalArgumentException("يرجى إدخال الاسم الكامل"))
            }

            val digitsOnly = clientPhone.filter { it.isDigit() }
            if (digitsOnly.length < 7 || digitsOnly.length > 15) {
                return Result.failure(IllegalArgumentException("رقم الهاتف غير صالح"))
            }

            val settings = salonSettingsRepository.getSettingsOnce()
            val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
            val dateString = date.format(DateTimeFormatter.ISO_LOCAL_DATE)

            if (settings.holidays.contains(dateString)) {
                return Result.failure(IllegalArgumentException("الصالون مغلق في هذا اليوم"))
            }

            val slotTime = LocalTime.parse(timeSlot, timeFormatter)
            val openTime = LocalTime.parse(settings.openTime, timeFormatter)
            val closeTime = LocalTime.parse(settings.closeTime, timeFormatter)
            val lastStartTime = closeTime.minusMinutes(settings.slotDurationMinutes.toLong())

            if (slotTime.isBefore(openTime) || slotTime.isAfter(lastStartTime)) {
                return Result.failure(IllegalArgumentException("الموعد المطلوب خارج ساعات العمل"))
            }

            appointmentRepository.createAppointment(
                Appointment(
                    clientName = clientName.trim(),
                    clientPhone = clientPhone.trim(),
                    date = dateString,
                    timeSlot = timeSlot,
                    status = AppointmentStatus.PENDING
                )
            ).map { }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
