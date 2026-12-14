package com.barber.salon.data.remote.dto

import com.barber.salon.data.local.entity.AppointmentEntity
import com.barber.salon.data.local.entity.BlockedSlotEntity
import com.barber.salon.data.local.entity.SalonSettingsEntity
import com.barber.salon.data.model.AppointmentStatus
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * تمثيل مستند الحجز في Cloud Firestore.
 * مسار المجموعة السحابية: /appointments/{appointmentId}
 */
data class AppointmentFirestoreDto(
    val id: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val barberId: String = "barber_salah_main",
    val date: String = "", // بصيغة ISO: YYYY-MM-DD
    val startTime: String = "", // بصيغة ISO: HH:mm
    val endTime: String = "", // بصيغة ISO: HH:mm
    val status: String = AppointmentStatus.PENDING.name,
    val notes: String? = null,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
) {
    fun toEntity(isSynced: Boolean = true): AppointmentEntity {
        return AppointmentEntity(
            id = id,
            customerId = customerId,
            customerName = customerName,
            customerPhone = customerPhone,
            barberId = barberId,
            date = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE),
            startTime = LocalTime.parse(startTime, DateTimeFormatter.ISO_LOCAL_TIME),
            endTime = LocalTime.parse(endTime, DateTimeFormatter.ISO_LOCAL_TIME),
            status = AppointmentStatus.fromString(status),
            notes = notes,
            createdAt = createdAt,
            updatedAt = updatedAt,
            isSynced = isSynced
        )
    }

    companion object {
        fun fromEntity(entity: AppointmentEntity): AppointmentFirestoreDto {
            return AppointmentFirestoreDto(
                id = entity.id,
                customerId = entity.customerId,
                customerName = entity.customerName,
                customerPhone = entity.customerPhone,
                barberId = entity.barberId,
                date = entity.date.format(DateTimeFormatter.ISO_LOCAL_DATE),
                startTime = entity.startTime.format(DateTimeFormatter.ISO_LOCAL_TIME),
                endTime = entity.endTime.format(DateTimeFormatter.ISO_LOCAL_TIME),
                status = entity.status.name,
                notes = entity.notes,
                createdAt = entity.createdAt,
                updatedAt = entity.updatedAt
            )
        }
    }
}

/**
 * تمثيل قفل الموعد الذري في Cloud Firestore.
 * مسار المجموعة السحابية: /slot_locks/{date_startTime_barberId}
 * هذا المستند هو جوهر منع الحجز المكرر سحابياً؛ حيث يمثل المفتاح الفريد المركب.
 */
data class SlotLockFirestoreDto(
    val lockKey: String = "", // مثال: 2025-05-20_14:30_barber_salah_main
    val appointmentId: String = "",
    val barberId: String = "barber_salah_main",
    val date: String = "",
    val startTime: String = "",
    val status: String = AppointmentStatus.PENDING.name,
    val lockedAt: Long = 0L,
    val expiresAt: Long = 0L // وقت انتهاء القفل التلقائي للطلبات المعلقة غير المؤكدة
)

/**
 * تمثيل الفترة المحجوبة من قبل صاحب الصالون.
 * مسار المجموعة السحابية: /blocked_slots/{slotId}
 */
data class BlockedSlotFirestoreDto(
    val id: String = "",
    val barberId: String = "barber_salah_main",
    val date: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val reason: String = "حجب من إدارة الصالون",
    val createdAt: Long = 0L
) {
    fun toEntity(): BlockedSlotEntity {
        return BlockedSlotEntity(
            id = id,
            barberId = barberId,
            date = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE),
            startTime = LocalTime.parse(startTime, DateTimeFormatter.ISO_LOCAL_TIME),
            endTime = LocalTime.parse(endTime, DateTimeFormatter.ISO_LOCAL_TIME),
            reason = reason,
            createdAt = createdAt
        )
    }

    companion object {
        fun fromEntity(entity: BlockedSlotEntity): BlockedSlotFirestoreDto {
            return BlockedSlotFirestoreDto(
                id = entity.id,
                barberId = entity.barberId,
                date = entity.date.format(DateTimeFormatter.ISO_LOCAL_DATE),
                startTime = entity.startTime.format(DateTimeFormatter.ISO_LOCAL_TIME),
                endTime = entity.endTime.format(DateTimeFormatter.ISO_LOCAL_TIME),
                reason = entity.reason,
                createdAt = entity.createdAt
            )
        }
    }
}

/**
 * تمثيل إعدادات الصالون في Cloud Firestore.
 * مسار المستند: /settings/salon_profile
 */
data class SalonSettingsFirestoreDto(
    val salonName: String = "صالون صلاح للحلاقة الرجالية",
    val timezone: String = "Europe/Istanbul",
    val openingTime: String = "10:00",
    val closingTime: String = "22:00",
    val slotDurationMinutes: Int = 30,
    val isTemporarilyClosed: Boolean = false,
    val closedDates: List<String> = emptyList(),
    val bookingWebUrl: String = "https://barber-salah.web.app"
) {
    fun toEntity(): SalonSettingsEntity {
        return SalonSettingsEntity(
            id = 1,
            salonName = salonName,
            timezone = timezone,
            openingTime = LocalTime.parse(openingTime, DateTimeFormatter.ISO_LOCAL_TIME),
            closingTime = LocalTime.parse(closingTime, DateTimeFormatter.ISO_LOCAL_TIME),
            slotDurationMinutes = slotDurationMinutes,
            isTemporarilyClosed = isTemporarilyClosed,
            closedDatesJson = closedDates.joinToString(prefix = "[", postfix = "]") { "\"$it\"" },
            bookingWebUrl = bookingWebUrl
        )
    }
}
