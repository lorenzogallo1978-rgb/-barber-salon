package com.barber.salon.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.barber.salon.data.local.entity.AppointmentEntity
import com.barber.salon.data.model.AppointmentStatus
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface AppointmentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: AppointmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(appointments: List<AppointmentEntity>)

    @Update
    suspend fun updateAppointment(appointment: AppointmentEntity)

    @Query("UPDATE appointments SET status = :status, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: String, status: AppointmentStatus, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM appointments WHERE id = :id")
    fun getAppointmentById(id: String): Flow<AppointmentEntity?>

    @Query("SELECT * FROM appointments WHERE date = :date ORDER BY start_time ASC")
    fun getAppointmentsForDate(date: LocalDate): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointments WHERE status = 'PENDING' ORDER BY date ASC, start_time ASC")
    fun getPendingAppointments(): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointments WHERE date >= :fromDate AND status != 'CANCELLED' ORDER BY date ASC, start_time ASC")
    fun getUpcomingAppointments(fromDate: LocalDate): Flow<List<AppointmentEntity>>

    @Query("DELETE FROM appointments WHERE id = :id")
    suspend fun deleteById(id: String)
}
