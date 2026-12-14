package com.barber.salon.data.repository

import com.barber.salon.data.local.dao.AppointmentDao
import com.barber.salon.data.local.dao.BlockedSlotDao
import com.barber.salon.domain.model.Appointment
import com.barber.salon.domain.model.AppointmentStatus
import com.barber.salon.domain.repository.AppointmentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID

class AppointmentRepositoryImpl(
    private val appointmentDao: AppointmentDao? = null,
    private val blockedSlotDao: BlockedSlotDao? = null
) : AppointmentRepository {

    private val appointmentsState = MutableStateFlow<List<Appointment>>(emptyList())

    override fun getAppointmentsForDate(date: String): Flow<List<Appointment>> {
        return appointmentsState.map { list ->
            list.filter { it.date == date }
        }
    }

    override fun getPendingAppointments(): Flow<List<Appointment>> {
        return appointmentsState.map { list ->
            list.filter { it.status == AppointmentStatus.PENDING }
        }
    }

    override fun getAppointmentById(id: String): Flow<Appointment?> {
        return appointmentsState.map { list ->
            list.firstOrNull { it.id == id }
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
        val isAlreadyBooked = currentList.any { 
            it.date == date && it.timeSlot == timeSlot && (it.status == AppointmentStatus.CONFIRMED || it.status == AppointmentStatus.PENDING) 
        }
        if (isAlreadyBooked) {
            return Result.failure(Exception("الموعد محجوز مسبقاً من قبل زبون"))
        }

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

    override suspend fun createAppointment(appointment: Appointment): Result<String> {
        val currentList = appointmentsState.value.toMutableList()
        val id = if (appointment.id.isBlank()) UUID.randomUUID().toString() else appointment.id
        val newAppointment = appointment.copy(id = id)
        currentList.add(newAppointment)
        appointmentsState.value = currentList
        return Result.success(id)
    }
}
