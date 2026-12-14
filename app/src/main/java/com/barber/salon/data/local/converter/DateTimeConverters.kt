package com.barber.salon.data.local.converter

import androidx.room.TypeConverter
import com.barber.salon.data.model.AppointmentStatus
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * محولات الأنواع لتخزين التواريخ والأوقات والحالات كقيم نصية قياسية متوافقة مع SQLite.
 */
class DateTimeConverters {

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val timeFormatter = DateTimeFormatter.ISO_LOCAL_TIME

    @TypeConverter
    fun fromLocalDate(value: LocalDate?): String? {
        return value?.format(dateFormatter)
    }

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? {
        return value?.let { LocalDate.parse(it, dateFormatter) }
    }

    @TypeConverter
    fun fromLocalTime(value: LocalTime?): String? {
        return value?.format(timeFormatter)
    }

    @TypeConverter
    fun toLocalTime(value: String?): LocalTime? {
        return value?.let { LocalTime.parse(it, timeFormatter) }
    }

    @TypeConverter
    fun fromAppointmentStatus(status: AppointmentStatus?): String? {
        return status?.name
    }

    @TypeConverter
    fun toAppointmentStatus(value: String?): AppointmentStatus? {
        return value?.let { AppointmentStatus.fromString(it) }
    }
}
