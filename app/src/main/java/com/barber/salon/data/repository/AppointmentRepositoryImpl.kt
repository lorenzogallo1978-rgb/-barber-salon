package com.barber.salon.data.repository

import com.barber.salon.data.local.dao.AppointmentDao
import com.barber.salon.data.local.dao.BlockedSlotDao
import com.barber.salon.data.local.entity.AppointmentEntity
import com.barber.salon.data.local.entity.BlockedSlotEntity
import com.barber.salon.domain.model.Appointment
import com.barber.salon.domain.model.AppointmentStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

class AppointmentRepositoryImpl(
    private val appointmentDao: AppointmentDao? = null,
    private val blockedSlotDao: BlockedSlotDao? = null
) : AppointmentRepository {

    private val appointmentsState = MutableStateFlow<List<Appointment>>(emptyList())
    private val blockedSlotsState = MutableStateFlow<List<BlockedSlotEntity>>(emptyList())

    override fun getAppointmentsForDate(date: String): Flow<List<Appointment>> {
        return appointmentsState.map { list ->
            list.filter { it.date == date }
        }
    }

    override fun getAppointmentsForDate(date: LocalDate): Flow<List<AppointmentEntity>> {
        val dateString = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
        return appointmentsState.map { list ->
            list.filter { it.date == dateString }.map { it.toEntity() }
        }
    }

    override fun getPendingAppointments(): Flow<List<Appointment>> {
        return appointmentsState.map { list ->
            list.filter { it.status == AppointmentStatus.PENDING }
        }
    }

    override fun getUpcomingAppointments(): Flow<List<AppointmentEntity>> {
        return appointmentsState.map { list ->
            list.map { it.toEntity() }
        }
    }

    override fun getAppointmentById(id: String): Flow<Appointment?> {
        return appointmentsState.map { list ->
            list.firstOrNull { it.id == id }
        }
    }

    override fun getBlockedSlotsForDate(date: LocalDate): Flow<List<BlockedSlotEntity>> {
        val dateString = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
        return getBlockedSlotsForDate(dateString)
    }

    override fun getBlockedSlotsForDate(date: String): Flow<List<BlockedSlotEntity>> {
        return blockedSlotsState.map { list ->
            list.filter { it.date == date }
        }
    }

    override suspend fun updateAppointmentStatus(appointmentId: String, status: AppointmentStatus): Result<Unit> {
        val currentList = appointmentsState.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == appointmentId }
        return if (index != -1) {
            val updated = currentList[index].copy(status = status)
            currentList[index] = updated
            appointmentsState.value = currentList
            Result.success(Unit)
        } else {
            Result.failure(Exception("الموعد غير موجود"))
        }
    }

    override suspend fun blockSlot(date: String, timeSlot: String, reason: String): Result<Unit> {
        val currentList = appointmentsState.value.toMutableList()
        val blockedAppointment = Appointment(
            id = UUID.randomUUID().toString(),
            clientName = "إدارة الصالون",
            clientPhone = "0000000000",
            date = date,
            timeSlot = timeSlot,
            status = AppointmentStatus.BLOCKED,
            notes = reason
        )
        currentList.add(blockedAppointment)
        appointmentsState.value = currentList
        return Result.success(Unit)
    }

    override suspend fun blockSlot(
        date: LocalDate,
        startTime: String,
        endTime: String,
        barberId: String,
        reason: String
    ): Result<Unit> {
        val dateString = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
        blockSlot(dateString, startTime, reason)

        val currentBlocked = blockedSlotsState.value.toMutableList()
        val newSlot = BlockedSlotEntity(
            id = System.currentTimeMillis(),
            date = dateString,
            startTime = startTime,
            endTime = endTime,
            barberId = barberId,
            reason = reason
        )
        currentBlocked.add(newSlot)
        blockedSlotsState.value = currentBlocked
        return Result.success(Unit)
    }

    override suspend fun unblockSlot(blockedSlotId: String): Result<Unit> {
        val currentList = appointmentsState.value.toMutableList()
        currentList.removeAll { it.id == blockedSlotId }
        appointmentsState.value = currentList
        return Result.success(Unit)
    }

    override suspend fun unblockSlot(id: Long): Result<Unit> {
        val currentBlocked = blockedSlotsState.value.toMutableList()
        currentBlocked.removeAll { it.id == id }
        blockedSlotsState.value = currentBlocked
        return Result.success(Unit)
    }

    override suspend fun createAppointment(appointment: Appointment): Result<String> {
        val currentList = appointmentsState.value.toMutableList()
        val id = if (appointment.id.isBlank()) UUID.randomUUID().toString() else appointment.id
        val newAppointment = appointment.copy(id = id)
        currentList.add(newAppointment)
        appointmentsState.value = currentList
        return Result.success(id)
    }

    override suspend fun saveAppointmentLocally(appointment: Appointment): Result<Unit> {
        createAppointment(appointment)
        return Result.success(Unit)
    }

    override suspend fun saveAppointmentLocally(appointment: AppointmentEntity): Result<Unit> {
        val domain = Appointment(
            id = appointment.id,
            clientName = appointment.clientName,
            clientPhone = appointment.clientPhone,
            date = appointment.date,
            timeSlot = appointment.timeSlot,
            status = appointment.status,
            notes = appointment.notes,
            createdAt = appointment.createdAt
        )
        createAppointment(domain)
        return Result.success(Unit)
    }

    private fun Appointment.toEntity(): AppointmentEntity {
        return AppointmentEntity(
            id = this.id,
            clientName = this.clientName,
            clientPhone = this.clientPhone,
            date = this.date,
            timeSlot = this.timeSlot,
            status = this.status,
            notes = this.notes,
            createdAt = this.createdAt
        )
    }
}
