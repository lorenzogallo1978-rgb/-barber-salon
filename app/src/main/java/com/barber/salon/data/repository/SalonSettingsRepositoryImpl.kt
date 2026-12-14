package com.barber.salon.data.repository

import com.barber.salon.data.local.dao.SalonSettingsDao
import com.barber.salon.data.local.entity.SalonSettingsEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.LocalTime

/**
 * التطبيق الفعلي لمستودع إعدادات الصالون، مع تثبيت إعدادات صالون صلاح كقيم افتراضية.
 */
class SalonSettingsRepositoryImpl(
    private val salonSettingsDao: SalonSettingsDao
) : SalonSettingsRepository {

    override fun getSettings(): Flow<SalonSettingsEntity?> {
        return salonSettingsDao.getSettings()
    }

    override suspend fun getSettingsOnce(): SalonSettingsEntity = withContext(Dispatchers.IO) {
        salonSettingsDao.getSettingsOnce() ?: createDefaultSettings().also {
            salonSettingsDao.saveSettings(it)
        }
    }

    override suspend fun updateWorkingHours(openingTime: LocalTime, closingTime: LocalTime) = withContext(Dispatchers.IO) {
        val current = getSettingsOnce()
        val updated = current.copy(
            openingTime = openingTime,
            closingTime = closingTime
        )
        salonSettingsDao.saveSettings(updated)
    }

    override suspend fun updateTemporaryClosure(isClosed: Boolean) = withContext(Dispatchers.IO) {
        val current = getSettingsOnce()
        val updated = current.copy(isTemporarilyClosed = isClosed)
        salonSettingsDao.saveSettings(updated)
    }

    override suspend fun updateSalonName(name: String) = withContext(Dispatchers.IO) {
        val current = getSettingsOnce()
        val updated = current.copy(salonName = name)
        salonSettingsDao.saveSettings(updated)
    }

    override suspend fun initializeDefaultSettingsIfEmpty() = withContext(Dispatchers.IO) {
        if (salonSettingsDao.getSettingsOnce() == null) {
            salonSettingsDao.saveSettings(createDefaultSettings())
        }
    }

    private fun createDefaultSettings(): SalonSettingsEntity {
        return SalonSettingsEntity(
            id = 1,
            salonName = "صالون صلاح للحلاقة الرجالية",
            timezone = "Europe/Istanbul",
            openingTime = LocalTime.of(10, 0),
            closingTime = LocalTime.of(22, 0),
            slotDurationMinutes = 30,
            isTemporarilyClosed = false,
            closedDatesJson = "[]",
            bookingWebUrl = "https://barber-salah.web.app"
        )
    }
}
