package com.barber.salon.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalTime

/**
 * إعدادات الصالون المحفوظة محلياً (صف واحد فقط برقم 1).
 */
@Entity(tableName = "salon_settings")
data class SalonSettingsEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: Int = 1,

    @ColumnInfo(name = "salon_name")
    val salonName: String = "صالون صلاح للحلاقة الرجالية",

    @ColumnInfo(name = "timezone")
    val timezone: String = "Europe/Istanbul",

    @ColumnInfo(name = "opening_time")
    val openingTime: LocalTime = LocalTime.of(10, 0),

    @ColumnInfo(name = "closing_time")
    val closingTime: LocalTime = LocalTime.of(22, 0),

    @ColumnInfo(name = "slot_duration_minutes")
    val slotDurationMinutes: Int = 30,

    @ColumnInfo(name = "is_temporarily_closed")
    val isTemporarilyClosed: Boolean = false,

    @ColumnInfo(name = "closed_dates_json")
    val closedDatesJson: String = "[]",

    @ColumnInfo(name = "booking_web_url")
    val bookingWebUrl: String = "https://barber-salah.web.app"
)
