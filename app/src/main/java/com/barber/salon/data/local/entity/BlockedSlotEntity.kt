package com.barber.salon.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalTime

/**
 * جدول الفترات المحجوبة يدوياً من قبل صاحب الصالون (إجازات أو أوقات مستقطعة).
 */
@Entity(
    tableName = "blocked_slots",
    indices = [
        Index(value = ["date", "start_time", "barber_id"], unique = true)
    ]
)
data class BlockedSlotEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "barber_id")
    val barberId: String = "barber_salah_main",

    @ColumnInfo(name = "date")
    val date: LocalDate,

    @ColumnInfo(name = "start_time")
    val startTime: LocalTime,

    @ColumnInfo(name = "end_time")
    val endTime: LocalTime,

    @ColumnInfo(name = "reason")
    val reason: String = "حجب من إدارة الصالون",

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
