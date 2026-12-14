package com.barber.salon.di

import android.content.Context
import com.barber.salon.data.repository.AppointmentRepositoryImpl
import com.barber.salon.data.repository.SalonSettingsRepositoryImpl
import com.barber.salon.domain.repository.AppointmentRepository
import com.barber.salon.domain.repository.SalonSettingsRepository

object ServiceLocator {

    @Volatile
    private var appointmentRepositoryInstance: AppointmentRepository? = null

    @Volatile
    private var salonSettingsRepositoryInstance: SalonSettingsRepository? = null

    fun provideAppointmentRepository(context: Context): AppointmentRepository {
        return appointmentRepositoryInstance ?: synchronized(this) {
            appointmentRepositoryInstance ?: AppointmentRepositoryImpl().also {
                appointmentRepositoryInstance = it
            }
        }
    }

    fun provideSalonSettingsRepository(context: Context): SalonSettingsRepository {
        return salonSettingsRepositoryInstance ?: synchronized(this) {
            salonSettingsRepositoryInstance ?: SalonSettingsRepositoryImpl().also {
                salonSettingsRepositoryInstance = it
            }
        }
    }
}
