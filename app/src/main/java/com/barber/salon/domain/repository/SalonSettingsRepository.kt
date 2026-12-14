
package com.barber.salon.domain.repository

import com.barber.salon.domain.model.SalonSettings
import kotlinx.coroutines.flow.Flow

interface SalonSettingsRepository {
    fun getSalonSettings(): Flow<SalonSettings>
    suspend fun saveSalonSettings(settings: SalonSettings): Result<Unit>
    suspend fun initializeDefaultSettingsIfEmpty(): Result<Unit>
    suspend fun getSettingsOnce(): SalonSettings
}
