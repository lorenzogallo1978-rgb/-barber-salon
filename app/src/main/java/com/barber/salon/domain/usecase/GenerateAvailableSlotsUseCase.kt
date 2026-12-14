package com.barber.salon.domain.usecase

import com.barber.salon.domain.model.Appointment
import com.barber.salon.domain.model.AppointmentStatus
import com.barber.salon.domain.model.BlockedSlot
import com.barber.salon.domain.model.SalonSettings
import com.barber.salon.domain.model.TimeSlot
import com.barber.salon.domain.repository.AppointmentRepository
import com.barber.salon.domain.repository.SalonSettingsRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class GenerateAvailableSlotsUseCase(
    val appointmentRepository: AppointmentRepository? = null,
    val salonSettingsRepository: SalonSettingsRepository? = null
) {
    constructor(
        salonSettingsRepo: SalonSettingsRepository,
        appointmentRepo: AppointmentRepository
    ) : this(appointmentRepo, salonSettingsRepo)

    constructor() : this(null, null)

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    suspend operator fun invoke(date: LocalDate): List<String> {
        val dateStr = date.format(dateFormatter)
        return invoke(dateStr)
    }

    suspend operator fun invoke(dateStr: String): List<String> {
        val bookedAppointments = appointmentRepository?.getAppointmentsForDate(dateStr)?.first()
            ?.filter { it.status == AppointmentStatus.CONFIRMED || it.status == AppointmentStatus.PENDING || it.status == AppointmentStatus.BLOCKED }
            ?.map { it.timeSlot }
            ?.toSet() ?: emptySet()

        val allSlots = generateAllDaySlots()
        return allSlots.filter { slot -> !bookedAppointments.contains(slot) }
    }

    operator fun invoke(
        date: LocalDate,
        settings: SalonSettings,
        existingAppointments: List<Appointment>,
        blockedSlots: List<BlockedSlot> = emptyList()
    ): List<TimeSlot> {
        val bookedTimes = existingAppointments
            .filter { it.status == AppointmentStatus.CONFIRMED || it.status == AppointmentStatus.PENDING || it.status == AppointmentStatus.BLOCKED }
            .map { it.timeSlot }
            .toSet()

        val blockedTimes = blockedSlots.map { it.timeSlot }.toSet()
        val slots = mutableListOf<TimeSlot>()
        var current = LocalTime.of(10, 0)
        val end = LocalTime.of(22, 0)

        while (current.isBefore(end)) {
            val next = current.plusMinutes(30)
            val timeStr = current.format(timeFormatter)
            val isAvail = !bookedTimes.contains(timeStr) && !blockedTimes.contains(timeStr)
            slots.add(TimeSlot(startTime = current, endTime = next, isAvailable = isAvail, time = timeStr))
            current = next
        }
        return slots
    }

    private fun generateAllDaySlots(): List<String> {
        val slots = mutableListOf<String>()
        var current = LocalTime.of(10, 0)
        val end = LocalTime.of(22, 0)
        while (current.isBefore(end)) {
            slots.add(current.format(timeFormatter))
            current = current.plusMinutes(30)
        }
        return slots
    }
}
