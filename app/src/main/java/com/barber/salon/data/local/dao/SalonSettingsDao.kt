package com.barber.salon.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.barber.salon.data.local.entity.SalonSettingsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SalonSettingsDao {

    @Query("SELECT * FROM salon_settings WHERE id = 1 LIMIT 1")
    fun getSettings(): Flow<SalonSettingsEntity?>

    @Query("SELECT * FROM salon_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsOnce(): SalonSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: SalonSettingsEntity)
}
