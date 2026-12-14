package com.barber.salon.di

import android.content.Context
import com.barber.salon.data.local.BarberDatabase
import com.barber.salon.data.remote.LocalFallbackRemoteDataSource
import com.barber.salon.data.remote.RemoteBookingDataSource
import com.barber.salon.data.repository.AppointmentRepository
import com.barber.salon.data.repository.AppointmentRepositoryImpl
import com.barber.salon.data.repository.SalonSettingsRepository
import com.barber.salon.data.repository.SalonSettingsRepositoryImpl
import com.barber.salon.domain.usecase.BlockSlotUseCase
import com.barber.salon.domain.usecase.CancelAppointmentUseCase
import com.barber.salon.domain.usecase.ConfirmAppointmentUseCase
import com.barber.salon.domain.usecase.GenerateAvailableSlotsUseCase
import com.barber.salon.domain.usecase.RejectAppointmentUseCase
import com.barber.salon.domain.usecase.RequestBookingUseCase

/**
 * مزود التبعيات المركزي (Clean Service Locator) لإنشاء الكائنات وضمان قابلية الاختبار.
 */
object ServiceLocator {

    @Volatile
    private var database: BarberDatabase? = null

    @Volatile
    private var remoteDataSource: RemoteBookingDataSource? = null

    @Volatile
    private var appointmentRepository: AppointmentRepository? = null

    @Volatile
    private var settingsRepository: SalonSettingsRepository? = null

    fun provideDatabase(context: Context): BarberDatabase {
        return database ?: synchronized(this) {
            database ?: BarberDatabase.getDatabase(context).also { database = it }
        }
    }

    fun provideRemoteDataSource(): RemoteBookingDataSource {
        return remoteDataSource ?: synchronized(this) {
            remoteDataSource ?: LocalFallbackRemoteDataSource().also { remoteDataSource = it }
        }
    }

    fun provideAppointmentRepository(context: Context): AppointmentRepository {
        return appointmentRepository ?: synchronized(this) {
            val db = provideDatabase(context)
            appointmentRepository ?: AppointmentRepositoryImpl(
                appointmentDao = db.appointmentDao(),
                blockedSlotDao = db.blockedSlotDao()
            ).also { appointmentRepository = it }
        }
    }

    fun provideSalonSettingsRepository(context: Context): SalonSettingsRepository {
        return settingsRepository ?: synchronized(this) {
            val db = provideDatabase(context)
            settingsRepository ?: SalonSettingsRepositoryImpl(
                salonSettingsDao = db.salonSettingsDao()
            ).also { settingsRepository = it }
        }
    }

    fun provideGenerateAvailableSlotsUseCase(): GenerateAvailableSlotsUseCase {
        return GenerateAvailableSlotsUseCase()
    }

    fun provideRequestBookingUseCase(context: Context): RequestBookingUseCase {
        return RequestBookingUseCase(
            appointmentRepository = provideAppointmentRepository(context),
            remoteDataSource = provideRemoteDataSource()
        )
    }

    fun provideConfirmAppointmentUseCase(context: Context): ConfirmAppointmentUseCase {
        return ConfirmAppointmentUseCase(
            appointmentRepository = provideAppointmentRepository(context),
            remoteDataSource = provideRemoteDataSource()
        )
    }

    fun provideRejectAppointmentUseCase(context: Context): RejectAppointmentUseCase {
        return RejectAppointmentUseCase(
            appointmentRepository = provideAppointmentRepository(context),
            remoteDataSource = provideRemoteDataSource()
        )
    }

    fun provideCancelAppointmentUseCase(context: Context): CancelAppointmentUseCase {
        return CancelAppointmentUseCase(
            appointmentRepository = provideAppointmentRepository(context),
            remoteDataSource = provideRemoteDataSource()
        )
    }

    fun provideBlockSlotUseCase(context: Context): BlockSlotUseCase {
        return BlockSlotUseCase(
            appointmentRepository = provideAppointmentRepository(context)
        )
    }
}
