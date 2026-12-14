package com.barber.salon.domain.repository

import com.barber.salon.data.local.entity.AppointmentEntity
import com.barber.salon.data.local.entity.BlockedSlotEntity
import com.barber.salon.domain.model.Appointment
import com.barber.salon.domain.model.AppointmentStatus
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface AppointmentRepository {
    // دوال تطبيق صاحب الصالون (المرحلة 3)
    fun getAppointmentsForDate(date: String): Flow<List<Appointment>>
    fun getPendingAppointments(): Flow<List<Appointment>>
    fun getAppointmentById(id: String): Flow<Appointment?>
    suspend fun updateAppointmentStatus(appointmentId: String, status: AppointmentStatus): Result<Unit>
    suspend fun blockSlot(date: String, timeSlot: String, reason: String): Result<Unit>
    suspend fun createAppointment(appointment: Appointment): Result<String>

    // دوال صفحة الحجز وحالات الاستخدام (المرحلة 2)
    fun getAppointmentsForDate(date: LocalDate): Flow<List<AppointmentEntity>>
    fun getUpcomingAppointments(): Flow<List<AppointmentEntity>>
    fun getBlockedSlotsForDate(date: LocalDate): Flow<List<BlockedSlotEntity>>
    fun getBlockedSlotsForDate(date: String): Flow<List<BlockedSlotEntity>>

    suspend fun blockSlot(
        date: LocalDate,
        startTime: String,
        endTime: String = "",
        barberId: String = "default_barber",
        reason: String = ""
    ): Result<Unit>

    suspend fun unblockSlot(blockedSlotId: String): Result<Unit>
    suspend fun unblockSlot(id: Long): Result<Unit>

    suspend fun saveAppointmentLocally(appointment: Appointment): Result<Unit>
    suspend fun saveAppointmentLocally(appointment: AppointmentEntity): Result<Unit>
}
