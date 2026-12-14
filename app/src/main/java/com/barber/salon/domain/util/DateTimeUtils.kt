package com.barber.salon.domain.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/**
 * وظائف مساعدة لحساب التوقيت الدقيق لصالون صلاح في إسطنبول (GMT+3).
 */
object DateTimeUtils {

    val SALON_ZONE_ID: ZoneId = ZoneId.of("Europe/Istanbul")

    val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    val TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    val DISPLAY_TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("hh:mm a")

    fun currentSalonDateTime(): ZonedDateTime {
        return ZonedDateTime.now(SALON_ZONE_ID)
    }

    fun currentSalonDate(): LocalDate {
        return currentSalonDateTime().toLocalDate()
    }

    fun currentSalonTime(): LocalTime {
        return currentSalonDateTime().toLocalTime()
    }

    fun isSlotInPast(date: LocalDate, startTime: LocalTime): Boolean {
        val slotZonedDateTime = ZonedDateTime.of(date, startTime, SALON_ZONE_ID)
        return slotZonedDateTime.isBefore(currentSalonDateTime())
    }

    fun formatToDisplay(time: LocalTime): String {
        return time.format(DISPLAY_TIME_FORMATTER)
            .replace("AM", "صباحاً")
            .replace("PM", "مساءً")
    }

    fun toEpochMillis(date: LocalDate, time: LocalTime): Long {
        return ZonedDateTime.of(date, time, SALON_ZONE_ID).toInstant().toEpochMilli()
    }
}
