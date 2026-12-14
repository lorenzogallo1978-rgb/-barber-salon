package com.barber.salon.data.remote

import com.barber.salon.data.model.AppointmentStatus
import com.barber.salon.data.remote.dto.AppointmentFirestoreDto
import com.barber.salon.data.remote.dto.BlockedSlotFirestoreDto
import com.barber.salon.data.remote.dto.SlotLockFirestoreDto
import com.barber.salon.domain.model.BookingResult
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate

/**
 * تطبيق محلي ذري آمن الخيوط (Thread-Safe Atomic Source)
 * يُستخدم للاختبارات وللبناء السحابي في GitHub Actions دون مفاتيح خارجية.
 * يحاكي بدقة متناهية سلوك Firestore runTransaction لمنع حجز الموعد نفسه مرتين.
 */
class LocalFallbackRemoteDataSource : RemoteBookingDataSource {

    private val mutex = Mutex()
    private val locksMap = mutableMapOf<String, SlotLockFirestoreDto>()
    private val appointmentsMap = mutableMapOf<String, AppointmentFirestoreDto>()
    private val blockedSlotsMap = mutableMapOf<String, BlockedSlotFirestoreDto>()

    override suspend fun requestBookingAtomic(
        appointmentDto: AppointmentFirestoreDto,
        lockKey: String
    ): BookingResult = mutex.withLock {
        val existingLock = locksMap[lockKey]
        if (existingLock != null) {
            val isOccupied = existingLock.status == AppointmentStatus.PENDING.name ||
                    existingLock.status == AppointmentStatus.CONFIRMED.name
            if (isOccupied) {
                return BookingResult.SlotAlreadyBooked("الموعد المطلوب محجوز بالفعل. يرجى اختيار موعد آخر.")
            }
        }

        // إنشاء القفل الذري
        val newLock = SlotLockFirestoreDto(
            lockKey = lockKey,
            appointmentId = appointmentDto.id,
            barberId = appointmentDto.barberId,
            date = appointmentDto.date,
            startTime = appointmentDto.startTime,
            status = AppointmentStatus.PENDING.name,
            lockedAt = System.currentTimeMillis(),
            expiresAt = System.currentTimeMillis() + (30 * 60 * 1000) // انتهاء تلقائي بعد 30 دقيقة إذا لم يؤكد
        )

        locksMap[lockKey] = newLock
        appointmentsMap[appointmentDto.id] = appointmentDto

        return BookingResult.Success(appointmentDto.toEntity(isSynced = true))
    }

    override suspend fun confirmAppointmentOnServer(
        appointmentId: String,
        lockKey: String
    ): BookingResult = mutex.withLock {
        val appointment = appointmentsMap[appointmentId]
            ?: return BookingResult.NetworkOrServerError("تعذر العثور على الموعد في الخادم")

        val updatedAppointment = appointment.copy(
            status = AppointmentStatus.CONFIRMED.name,
            updatedAt = System.currentTimeMillis()
        )
        appointmentsMap[appointmentId] = updatedAppointment

        val lock = locksMap[lockKey]
        if (lock != null) {
            locksMap[lockKey] = lock.copy(status = AppointmentStatus.CONFIRMED.name)
        }

        return BookingResult.Success(updatedAppointment.toEntity(isSynced = true))
    }

    override suspend fun rejectAppointmentOnServer(
        appointmentId: String,
        lockKey: String,
        reason: String?
    ): BookingResult = mutex.withLock {
        val appointment = appointmentsMap[appointmentId]
            ?: return BookingResult.NetworkOrServerError("تعذر العثور على الموعد في الخادم")

        val updatedAppointment = appointment.copy(
            status = AppointmentStatus.REJECTED.name,
            notes = if (reason.isNullOrBlank()) appointment.notes else "${appointment.notes.orEmpty()} [سبب الرفض: $reason]".trim(),
            updatedAt = System.currentTimeMillis()
        )
        appointmentsMap[appointmentId] = updatedAppointment

        // تحرير القفل فوراً ليعود الموعد متاحاً للزبائن الآخرين
        locksMap.remove(lockKey)

        return BookingResult.Success(updatedAppointment.toEntity(isSynced = true))
    }

    override suspend fun cancelAppointmentOnServer(
        appointmentId: String,
        lockKey: String,
        reason: String?
    ): BookingResult = mutex.withLock {
        val appointment = appointmentsMap[appointmentId]
            ?: return BookingResult.NetworkOrServerError("تعذر العثور على الموعد في الخادم")

        val updatedAppointment = appointment.copy(
            status = AppointmentStatus.CANCELLED.name,
            notes = if (reason.isNullOrBlank()) appointment.notes else "${appointment.notes.orEmpty()} [سبب الإلغاء: $reason]".trim(),
            updatedAt = System.currentTimeMillis()
        )
        appointmentsMap[appointmentId] = updatedAppointment

        // تحرير القفل فوراً ليعود الموعد متاحاً للزبائن الآخرين
        locksMap.remove(lockKey)

        return BookingResult.Success(updatedAppointment.toEntity(isSynced = true))
    }

    override suspend fun fetchSlotLocksForDate(
        date: LocalDate,
        barberId: String
    ): List<SlotLockFirestoreDto> = mutex.withLock {
        val dateString = date.toString()
        return locksMap.values.filter { it.date == dateString && it.barberId == barberId }
    }

    override suspend fun fetchBlockedSlotsForDate(
        date: LocalDate,
        barberId: String
    ): List<BlockedSlotFirestoreDto> = mutex.withLock {
        val dateString = date.toString()
        return blockedSlotsMap.values.filter { it.date == dateString && it.barberId == barberId }
    }
}
