package com.barber.salon.domain.usecase

import com.barber.salon.data.local.entity.AppointmentEntity
import com.barber.salon.data.local.entity.CustomerEntity
import com.barber.salon.data.local.entity.SalonSettingsEntity
import com.barber.salon.data.model.AppointmentStatus
import com.barber.salon.data.remote.RemoteBookingDataSource
import com.barber.salon.data.remote.dto.AppointmentFirestoreDto
import com.barber.salon.data.repository.AppointmentRepository
import com.barber.salon.domain.model.BookingResult
import com.barber.salon.domain.util.DateTimeUtils
import com.barber.salon.domain.util.PhoneValidator
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

/**
 * حالة الاستخدام المسؤولة عن تقديم طلب حجز جديد.
 * تتحقق من:
 * 1. صحة الاسم ورقم الهاتف بالصيغة الدولية E.164.
 * 2. عدم كون الموعد في الماضي أو خارج ساعات العمل الرسمية.
 * 3. حجز القفل الذري على السيرفر أولاً لمنع التعارض قبل الحفظ المحلي.
 */
class RequestBookingUseCase(
    private val appointmentRepository: AppointmentRepository,
    private val remoteDataSource: RemoteBookingDataSource? = null
) {

    suspend operator fun invoke(
        customerName: String,
        customerPhone: String,
        date: LocalDate,
        startTime: LocalTime,
        settings: SalonSettingsEntity,
        barberId: String = "barber_salah_main",
        notes: String? = null
    ): BookingResult {

        // 1. التحقق من صحة الاسم
        val nameValidation = PhoneValidator.validateCustomerName(customerName)
        if (!nameValidation.isValid) {
            return BookingResult.NetworkOrServerError((nameValidation as com.barber.salon.domain.model.ValidationResult.Error).message)
        }

        // 2. التحقق من صحة الهاتف وتنسيقه E.164
        val (phoneValidation, formattedPhone) = PhoneValidator.validateAndFormatPhone(customerPhone)
        if (!phoneValidation.isValid) {
            return BookingResult.NetworkOrServerError((phoneValidation as com.barber.salon.domain.model.ValidationResult.Error).message)
        }

        // 3. التحقق من إغلاق الصالون
        if (settings.isTemporarilyClosed) {
            return BookingResult.SalonClosed()
        }

        // 4. التحقق من ساعات العمل (10:00 إلى 22:00 والمدة 30 دقيقة)
        val endTime = startTime.plusMinutes(settings.slotDurationMinutes.toLong())
        if (startTime < settings.openingTime || endTime > settings.closingTime) {
            return BookingResult.OutsideWorkingHours()
        }

        // 5. التحقق من أن الموعد ليس في الماضي
        if (DateTimeUtils.isSlotInPast(date, startTime)) {
            return BookingResult.SlotInThePast()
        }

        val appointmentId = UUID.randomUUID().toString()
        val customerId = UUID.randomUUID().toString()
        val lockKey = "${date}_${startTime}_$barberId"

        val appointmentEntity = AppointmentEntity(
            id = appointmentId,
            customerId = customerId,
            customerName = customerName.trim(),
            customerPhone = formattedPhone,
            barberId = barberId,
            date = date,
            startTime = startTime,
            endTime = endTime,
            status = AppointmentStatus.PENDING,
            notes = notes,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            isSynced = false
        )

        // 6. الحجز الذري في السيرفر أولاً لمنع التكرار (Server-First Atomic Guarantee)
        if (remoteDataSource != null) {
            val remoteDto = AppointmentFirestoreDto.fromEntity(appointmentEntity)
            val serverResult = remoteDataSource.requestBookingAtomic(remoteDto, lockKey)
            if (serverResult !is BookingResult.Success) {
                return serverResult
            }
        }

        // 7. بعد نجاح قفل الخادم، نحفظ الموعد محلياً في الذاكرة المؤقتة
        appointmentRepository.saveAppointmentLocally(appointmentEntity)

        return BookingResult.Success(appointmentEntity)
    }
}
