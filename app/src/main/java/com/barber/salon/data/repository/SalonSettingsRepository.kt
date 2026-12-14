package com.barber.salon.data.repository

import com.barber.salon.data.local.entity.SalonSettingsEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalTime

/**
 * واجهة مستودع إعدادات وأوقات عمل الصالون.
 */
interface SalonSettingsRepository {

    fun getSettings(): Flow<SalonSettingsEntity?>

    suspend fun getSettingsOnce(): SalonSettingsEntity

    suspend fun updateWorkingHours(openingTime: LocalTime, closingTime: LocalTime)

    suspend fun updateTemporaryClosure(isClosed: Boolean)

    suspend fun updateSalonName(name: String)

    suspend fun initializeDefaultSettingsIfEmpty()
}
