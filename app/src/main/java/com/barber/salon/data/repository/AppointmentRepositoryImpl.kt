package com.barber.salon.data.repository

import com.barber.salon.data.local.dao.AppointmentDao
import com.barber.salon.data.local.dao.BlockedSlotDao
import com.barber.salon.domain.model.Appointment
import com.barber.salon.domain.model.AppointmentStatus
import com.barber.salon.domain.repository.AppointmentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID

class AppointmentRepositoryImpl(
    private val appointmentDao: AppointmentDao? = null,
    private val blockedSlotDao: BlockedSlotDao? = null
) : AppointmentRepository {

    private val appointmentsState = MutableStateFlow<List<Appointment>>(emptyList())
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    override fun getAppointmentsForDate(date: String): Flow<List<Appointment>> {
        return appointmentsState.map { list ->
            list.filter { it.date == date }
        }
    }

    override fun getAppointmentsForDate(date: LocalDate): Flow<List<Appointment>> {
        return getAppointmentsForDate(date.format(dateFormatter))
    }

    override fun getUpcomingAppointments(fromDate: LocalDate): Flow<List<Appointment>> {
        val fromDate_string = fromDate.format(dateFormatter)
        return appointmentsState.map { list ->
            list.filter { it.date >= fromDate_string }
                .sortedWith(compareBy({ it.date }, { it.timeSlot }))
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

    override suspend fun createAppointment(appointment: Appointment): Result<String> {
        return try {
            val isConflicted = appointmentsState.value.any { existing ->
                existing.date == appointment.date &&
                    existing.timeSlot == appointment.timeSlot &&
                    (
                        existing.status == AppointmentStatus.PENDING ||
                            existing.status == AppointmentStatus.CONFIRMED ||
                            existing.status == AppointmentStatus.BLOCKED
                        )
            }
            if (isConflicted) {
                Result.failure(IllegalStateException("هذا الموعد محجوز بالفعل"))
            } else {
                val newId = appointment.id.ifBlank { UUID.randomUUID().toString() }
                appointmentsState.value = appointmentsState.value + appointment.copy(id = newId)
                Result.success(newId)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveAppointmentLocally(appointment: Appointment): Result<Unit> {
        return createAppointment(appointment).map { }
    }

    override suspend fun updateAppointmentStatus(appointmentId: String, status: AppointmentStatus): Result<Unit> {
        return try {
            val currentList = appointmentsState.value.toMutableList()
            val index = currentList.indexOfFirst { it.id == appointmentId }
            if (index == -1) {
                Result.failure(IllegalStateException("الموعد غير موجود"))
            } else {
                currentList[index] = currentList[index].copy(status = status)
                appointmentsState.value = currentList
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun blockSlot(date: String, timeSlot: String, reason: String): Result<Unit> {
        return createAppointment(
            Appointment(
                clientName = "إدارة الصالون",
                clientPhone = "",
                date = date,
                timeSlot = timeSlot,
                status = AppointmentStatus.BLOCKED,
                notes = reason.ifBlank { "موعد محجوب من قبل الإدارة" }
            )
        ).map { }
    }

    override suspend fun blockSlot(
        date: LocalDate,
        startTime: LocalTime,
        endTime: LocalTime,
        barberId: String,
        reason: String
    ): Result<Unit> {
        return try {
            val dateString = date.format(dateFormatter)
            var currentTime = startTime
            while (currentTime.isBefore(endTime)) {
                blockSlot(dateString, currentTime.format(timeFormatter), reason)
                currentTime = currentTime.plusMinutes(30)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun unblockSlot(slotId: String): Result<Unit> {
        appointmentsState.value = appointmentsState.value.filterNot { it.id == slotId }
        return Result.success(Unit)
    }

    override suspend fun unblockSlot(slotId: Long): Result<Unit> {
        return unblockSlot(slotId.toString())
    }
}
