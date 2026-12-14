package com.barber.salon.data.repository

import com.barber.salon.data.local.entity.AppointmentEntity
import com.barber.salon.data.local.entity.BlockedSlotEntity
import com.barber.salon.data.model.AppointmentStatus
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalTime

/**
 * واجهة مستودع الحجوزات والفترات المحجوبة.
 */
interface AppointmentRepository {

    fun getAppointmentsForDate(date: LocalDate): Flow<List<AppointmentEntity>>

    fun getPendingAppointments(): Flow<List<AppointmentEntity>>

    fun getUpcomingAppointments(fromDate: LocalDate): Flow<List<AppointmentEntity>>

    fun getAppointmentById(id: String): Flow<AppointmentEntity?>

    suspend fun saveAppointmentLocally(appointment: AppointmentEntity)

    suspend fun updateAppointmentStatus(id: String, status: AppointmentStatus)

    fun getBlockedSlotsForDate(date: LocalDate): Flow<List<BlockedSlotEntity>>

    suspend fun blockSlot(
        date: LocalDate,
        startTime: LocalTime,
        endTime: LocalTime,
        reason: String,
        barberId: String = "barber_salah_main"
    )

    suspend fun unblockSlot(slotId: String)
}
