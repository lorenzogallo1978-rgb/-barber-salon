package com.barber.salon.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.barber.salon.data.model.AppointmentStatus
import java.time.LocalDate
import java.time.LocalTime

/**
 * جدول الحجوزات في التخزين المحلي (Room Cache).
 * يشمل فهرساً فريداً لمنع تكرار الموعد محلياً للحلاق نفسه في الوقت ذاته.
 */
@Entity(
    tableName = "appointments",
    indices = [
        Index(value = ["date", "start_time", "barber_id"], unique = true),
        Index(value = ["status"]),
        Index(value = ["customer_id"]),
        Index(value = ["date"])
    ]
)
data class AppointmentEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "customer_id")
    val customerId: String,

    @ColumnInfo(name = "customer_name")
    val customerName: String,

    @ColumnInfo(name = "customer_phone")
    val customerPhone: String,

    @ColumnInfo(name = "barber_id")
    val barberId: String = "barber_salah_main",

    @ColumnInfo(name = "date")
    val date: LocalDate,

    @ColumnInfo(name = "start_time")
    val startTime: LocalTime,

    @ColumnInfo(name = "end_time")
    val endTime: LocalTime,

    @ColumnInfo(name = "status")
    val status: AppointmentStatus,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "is_synced")
    val isSynced: Boolean = false
)
