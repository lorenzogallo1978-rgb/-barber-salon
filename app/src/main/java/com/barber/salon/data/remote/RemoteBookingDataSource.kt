package com.barber.salon.data.remote

import com.barber.salon.data.remote.dto.AppointmentFirestoreDto
import com.barber.salon.data.remote.dto.BlockedSlotFirestoreDto
import com.barber.salon.data.remote.dto.SlotLockFirestoreDto
import com.barber.salon.domain.model.BookingResult
import java.time.LocalDate

/**
 * واجهة الاتصال بالخدمة السحابية لإجراء المعاملات الذرية (Cloud Firestore / Cloud Functions).
 * توفر طبقة عزل كاملة تضمن عدم توقف البناء الأولي في حال عدم وجود مفاتيح الربط المباشرة.
 */
interface RemoteBookingDataSource {

    suspend fun requestBookingAtomic(
        appointmentDto: AppointmentFirestoreDto,
        lockKey: String
    ): BookingResult

    suspend fun confirmAppointmentOnServer(
        appointmentId: String,
        lockKey: String
    ): BookingResult

    suspend fun rejectAppointmentOnServer(
        appointmentId: String,
        lockKey: String,
        reason: String?
    ): BookingResult

    suspend fun cancelAppointmentOnServer(
        appointmentId: String,
        lockKey: String,
        reason: String?
    ): BookingResult

    suspend fun fetchSlotLocksForDate(
        date: LocalDate,
        barberId: String = "barber_salah_main"
    ): List<SlotLockFirestoreDto>

    suspend fun fetchBlockedSlotsForDate(
        date: LocalDate,
        barberId: String = "barber_salah_main"
    ): List<BlockedSlotFirestoreDto>
}
