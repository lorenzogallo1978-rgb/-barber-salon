package com.barber.salon.data.repository

import com.barber.salon.domain.model.SalonSettings
import com.barber.salon.domain.repository.SalonSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class SalonSettingsRepositoryImpl : SalonSettingsRepository {

    private val settingsState = MutableStateFlow(SalonSettings())

    override fun getSalonSettings(): Flow<SalonSettings> {
        return settingsState
    }

    override suspend fun saveSalonSettings(settings: SalonSettings): Result<Unit> {
        settingsState.value = settings
        return Result.success(Unit)
    }
}
