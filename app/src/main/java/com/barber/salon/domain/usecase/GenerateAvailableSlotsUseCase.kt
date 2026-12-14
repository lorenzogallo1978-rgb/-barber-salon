package com.barber.salon.domain.usecase

import com.barber.salon.data.local.entity.AppointmentEntity
import com.barber.salon.data.local.entity.BlockedSlotEntity
import com.barber.salon.data.local.entity.SalonSettingsEntity
import com.barber.salon.data.model.AppointmentStatus
import com.barber.salon.domain.model.SlotAvailability
import com.barber.salon.domain.model.TimeSlot
import com.barber.salon.domain.util.DateTimeUtils
import java.time.LocalDate
import java.time.LocalTime

/**
 * الاستخدام المسؤول عن توليد المواعيد كل 30 دقيقة:
 * - البداية الافتراضية: 10:00 صباحاً
 * - الإغلاق الافتراضي: 10:00 مساءً (22:00)
 * - آخر موعد يبدأ: 9:30 مساءً (21:30) وينتهي 10:00 مساءً.
 * - استبعاد الأوقات المنتهية في الماضي.
 * - حجب المواعيد المحجوزة أو المحجوبة بقرار الصالون.
 */
class GenerateAvailableSlotsUseCase {

    operator fun invoke(
        date: LocalDate,
        settings: SalonSettingsEntity,
        existingAppointments: List<AppointmentEntity>,
        blockedSlots: List<BlockedSlotEntity>,
        barberId: String = "barber_salah_main"
    ): List<TimeSlot> {

        if (settings.isTemporarilyClosed) {
            return emptyList()
        }

        val slots = mutableListOf<TimeSlot>()
        val slotDuration = settings.slotDurationMinutes.toLong()
        var currentStart = settings.openingTime
        val closingTime = settings.closingTime

        // الفترات المشغولة بحجوزات قائمة (PENDING أو CONFIRMED فقط، بينما REJECTED أو CANCELLED تعتبر محررة ومتاحة)
        val occupiedStartTimes = existingAppointments
            .filter { it.barberId == barberId && (it.status == AppointmentStatus.PENDING || it.status == AppointmentStatus.CONFIRMED) }
            .map { it.startTime }
            .toSet()

        // الفترات المحجوبة بقرار الإدارة
        val blockedStartTimes = blockedSlots
            .filter { it.barberId == barberId }
            .map { it.startTime }
            .toSet()

        // التوليد الصارم للفترات بحيث لا يتجاوز نهاية الموعد وقت الإغلاق (22:00)
        while (currentStart.plusMinutes(slotDuration) <= closingTime) {
            val currentEnd = currentStart.plusMinutes(slotDuration)

            val availability = when {
                DateTimeUtils.isSlotInPast(date, currentStart) -> SlotAvailability.PAST
                blockedStartTimes.contains(currentStart) -> SlotAvailability.BLOCKED
                occupiedStartTimes.contains(currentStart) -> SlotAvailability.RESERVED
                else -> SlotAvailability.AVAILABLE
            }

            val reason = when (availability) {
                SlotAvailability.PAST -> "انتهى الوقت المحدد"
                SlotAvailability.BLOCKED -> "محجوب من إدارة الصالون"
                SlotAvailability.RESERVED -> "محجوز مسبقاً"
                SlotAvailability.AVAILABLE -> null
            }

            slots.add(
                TimeSlot(
                    date = date,
                    startTime = currentStart,
                    endTime = currentEnd,
                    barberId = barberId,
                    availability = availability,
                    reasonIfUnavailable = reason
                )
            )

            currentStart = currentStart.plusMinutes(slotDuration)
        }

        return slots
    }
}
