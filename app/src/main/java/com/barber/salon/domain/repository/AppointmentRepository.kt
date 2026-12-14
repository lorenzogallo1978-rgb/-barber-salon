package com.barber.salon.domain.repository

import com.barber.salon.domain.model.Appointment
import com.barber.salon.domain.model.AppointmentStatus
import kotlinx.coroutines.flow.Flow

interface AppointmentRepository {
    fun getAppointmentsForDate(date: String): Flow<List<Appointment>>
    fun getPendingAppointments(): Flow<List<Appointment>>
    fun getAppointmentById(id: String): Flow<Appointment?>
    suspend fun updateAppointmentStatus(appointmentId: String, status: AppointmentStatus): Result<Unit>
    suspend fun blockSlot(date: String, timeSlot: String, reason: String): Result<Unit>
    suspend fun createAppointment(appointment: Appointment): Result<String>
}
