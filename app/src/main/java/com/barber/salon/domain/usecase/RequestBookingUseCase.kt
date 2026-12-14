package com.barber.salon.domain.usecase

import com.barber.salon.domain.model.Appointment
import com.barber.salon.domain.model.AppointmentStatus
import com.barber.salon.domain.repository.AppointmentRepository
import com.barber.salon.domain.repository.SalonSettingsRepository
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class RequestBookingUseCase(
    val appointmentRepository: AppointmentRepository,
    val salonSettingsRepository: SalonSettingsRepository? = null
) {
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    suspend operator fun invoke(appointment: Appointment): Result<String> {
        val validated = appointment.copy(
            status = AppointmentStatus.PENDING,
            createdAt = if (appointment.createdAt == 0L) System.currentTimeMillis() else appointment.createdAt
        )
        return appointmentRepository.createAppointment(validated)
    }

    suspend operator fun invoke(
        clientName: String,
        clientPhone: String,
        date: String,
        timeSlot: String,
        notes: String? = null
    ): Result<String> {
        val appointment = Appointment(
            clientName = clientName,
            clientPhone = clientPhone,
            date = date,
            timeSlot = timeSlot,
            status = AppointmentStatus.PENDING,
            notes = notes,
            createdAt = System.currentTimeMillis()
        )
        return appointmentRepository.createAppointment(appointment)
    }

    suspend operator fun invoke(
        customerName: String,
        customerPhone: String,
        date: LocalDate,
        startTime: LocalTime,
        notes: String? = null,
        barberId: String = "default"
    ): Result<String> {
        val appointment = Appointment(
            clientName = customerName,
            clientPhone = customerPhone,
            date = date.format(dateFormatter),
            timeSlot = startTime.format(timeFormatter),
            status = AppointmentStatus.PENDING,
            notes = notes,
            createdAt = System.currentTimeMillis()
        )
        return appointmentRepository.createAppointment(appointment)
    }
}
