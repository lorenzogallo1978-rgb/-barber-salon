package com.barber.salon.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.barber.salon.data.local.entity.BlockedSlotEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface BlockedSlotDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlockedSlot(slot: BlockedSlotEntity)

    @Query("SELECT * FROM blocked_slots WHERE date = :date ORDER BY start_time ASC")
    fun getBlockedSlotsForDate(date: LocalDate): Flow<List<BlockedSlotEntity>>

    @Query("DELETE FROM blocked_slots WHERE id = :id")
    suspend fun deleteBlockedSlot(id: String)

    @Query("DELETE FROM blocked_slots WHERE date < :date")
    suspend fun clearPastBlockedSlots(date: LocalDate)
}
