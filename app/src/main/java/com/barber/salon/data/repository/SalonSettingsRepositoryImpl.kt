package com.barber.salon.data.repository

import com.barber.salon.data.local.dao.SalonSettingsDao
import com.barber.salon.domain.model.SalonSettings
import com.barber.salon.domain.repository.SalonSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class SalonSettingsRepositoryImpl(
    private val salonSettingsDao: SalonSettingsDao? = null
) : SalonSettingsRepository {

    private val settingsState = MutableStateFlow(SalonSettings())

    override fun getSalonSettings(): Flow<SalonSettings> {
        return settingsState
    }

    override suspend fun getSettingsOnce(): SalonSettings {
        return settingsState.value
    }

    override suspend fun saveSalonSettings(settings: SalonSettings): Result<Unit> {
        settingsState.value = settings
        return Result.success(Unit)
    }

    override suspend fun initializeDefaultSettingsIfEmpty(): Result<Unit> {
        return Result.success(Unit)
    }
}
