package com.barber.salon.data.repository

import com.barber.salon.data.local.dao.AppointmentDao
import com.barber.salon.data.local.dao.BlockedSlotDao
import com.barber.salon.data.local.entity.AppointmentEntity
import com.barber.salon.data.local.entity.BlockedSlotEntity
import com.barber.salon.data.model.AppointmentStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

/**
 * التطبيق الفعلي لمستودع الحجوزات مع إدارة الذاكرة المحلية والتهيئة للتزامن السحابي.
 */
class AppointmentRepositoryImpl(
    private val appointmentDao: AppointmentDao,
    private val blockedSlotDao: BlockedSlotDao
) : AppointmentRepository {

    override fun getAppointmentsForDate(date: LocalDate): Flow<List<AppointmentEntity>> {
        return appointmentDao.getAppointmentsForDate(date)
    }

    override fun getPendingAppointments(): Flow<List<AppointmentEntity>> {
        return appointmentDao.getPendingAppointments()
    }

    override fun getUpcomingAppointments(fromDate: LocalDate): Flow<List<AppointmentEntity>> {
        return appointmentDao.getUpcomingAppointments(fromDate)
    }

    override fun getAppointmentById(id: String): Flow<AppointmentEntity?> {
        return appointmentDao.getAppointmentById(id)
    }

    override suspend fun saveAppointmentLocally(appointment: AppointmentEntity) = withContext(Dispatchers.IO) {
        appointmentDao.insertAppointment(appointment)
    }

    override suspend fun updateAppointmentStatus(id: String, status: AppointmentStatus) = withContext(Dispatchers.IO) {
        appointmentDao.updateStatus(id = id, status = status, updatedAt = System.currentTimeMillis())
    }

    override fun getBlockedSlotsForDate(date: LocalDate): Flow<List<BlockedSlotEntity>> {
        return blockedSlotDao.getBlockedSlotsForDate(date)
    }

    override suspend fun blockSlot(
        date: LocalDate,
        startTime: LocalTime,
        endTime: LocalTime,
        reason: String,
        barberId: String
    ) = withContext(Dispatchers.IO) {
        val blockedSlot = BlockedSlotEntity(
            id = UUID.randomUUID().toString(),
            barberId = barberId,
            date = date,
            startTime = startTime,
            endTime = endTime,
            reason = reason,
            createdAt = System.currentTimeMillis()
        )
        blockedSlotDao.insertBlockedSlot(blockedSlot)
    }

    override suspend fun unblockSlot(slotId: String) = withContext(Dispatchers.IO) {
        blockedSlotDao.deleteBlockedSlot(slotId)
    }
}
