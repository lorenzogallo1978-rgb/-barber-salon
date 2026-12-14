package com.barber.salon.domain.repository

import com.barber.salon.domain.model.Appointment
import com.barber.salon.domain.model.AppointmentStatus
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalTime

interface AppointmentRepository {
    fun getAppointmentsForDate(date: String): Flow<List<Appointment>>
    fun getAppointmentsForDate(date: LocalDate): Flow<List<Appointment>>
    fun getUpcomingAppointments(fromDate: LocalDate): Flow<List<Appointment>>
    fun getPendingAppointments(): Flow<List<Appointment>>
    fun getAppointmentById(id: String): Flow<Appointment?>
    suspend fun createAppointment(appointment: Appointment): Result<String>
    suspend fun saveAppointmentLocally(appointment: Appointment): Result<Unit>
    suspend fun updateAppointmentStatus(appointmentId: String, status: AppointmentStatus): Result<Unit>
    suspend fun blockSlot(date: String, timeSlot: String, reason: String): Result<Unit>
    suspend fun blockSlot(
        date: LocalDate,
        startTime: LocalTime,
        endTime: LocalTime,
        barberId: String,
        reason: String
    ): Result<Unit>
    suspend fun unblockSlot(slotId: String): Result<Unit>
    suspend fun unblockSlot(slotId: Long): Result<Unit>
}
