package com.barber.salon.di

import android.content.Context
import com.barber.salon.data.repository.AppointmentRepositoryImpl
import com.barber.salon.data.repository.SalonSettingsRepositoryImpl
import com.barber.salon.domain.repository.AppointmentRepository
import com.barber.salon.domain.repository.SalonSettingsRepository
import com.barber.salon.domain.usecase.BlockSlotUseCase
import com.barber.salon.domain.usecase.CancelAppointmentUseCase
import com.barber.salon.domain.usecase.ConfirmAppointmentUseCase
import com.barber.salon.domain.usecase.GenerateAvailableSlotsUseCase
import com.barber.salon.domain.usecase.RejectAppointmentUseCase
import com.barber.salon.domain.usecase.RequestBookingUseCase

object ServiceLocator {

    @Volatile
    private var appointmentRepositoryInstance: AppointmentRepository? = null

    @Volatile
    private var salonSettingsRepositoryInstance: SalonSettingsRepository? = null

    fun provideAppointmentRepository(context: Context? = null): AppointmentRepository {
        return appointmentRepositoryInstance ?: synchronized(this) {
            appointmentRepositoryInstance ?: AppointmentRepositoryImpl().also {
                appointmentRepositoryInstance = it
            }
        }
    }

    fun provideAppointmentRepository(): AppointmentRepository = provideAppointmentRepository(null)

    fun provideSalonSettingsRepository(context: Context? = null): SalonSettingsRepository {
        return salonSettingsRepositoryInstance ?: synchronized(this) {
            salonSettingsRepositoryInstance ?: SalonSettingsRepositoryImpl().also {
                salonSettingsRepositoryInstance = it
            }
        }
    }

    fun provideSalonSettingsRepository(): SalonSettingsRepository = provideSalonSettingsRepository(null)

    fun provideGenerateAvailableSlotsUseCase(context: Context? = null): GenerateAvailableSlotsUseCase {
        return GenerateAvailableSlotsUseCase(
            appointmentRepository = provideAppointmentRepository(context),
            salonSettingsRepository = provideSalonSettingsRepository(context)
        )
    }

    fun provideGenerateAvailableSlotsUseCase(): GenerateAvailableSlotsUseCase =
        provideGenerateAvailableSlotsUseCase(null)

    fun provideRequestBookingUseCase(context: Context? = null): RequestBookingUseCase {
        return RequestBookingUseCase(
            appointmentRepository = provideAppointmentRepository(context),
            salonSettingsRepository = provideSalonSettingsRepository(context)
        )
    }

    fun provideRequestBookingUseCase(): RequestBookingUseCase =
        provideRequestBookingUseCase(null)

    fun provideConfirmAppointmentUseCase(context: Context? = null): ConfirmAppointmentUseCase {
        return ConfirmAppointmentUseCase(provideAppointmentRepository(context))
    }

    fun provideConfirmAppointmentUseCase(): ConfirmAppointmentUseCase =
        provideConfirmAppointmentUseCase(null)

    fun provideRejectAppointmentUseCase(context: Context? = null): RejectAppointmentUseCase {
        return RejectAppointmentUseCase(provideAppointmentRepository(context))
    }

    fun provideRejectAppointmentUseCase(): RejectAppointmentUseCase =
        provideRejectAppointmentUseCase(null)

    fun provideCancelAppointmentUseCase(context: Context? = null): CancelAppointmentUseCase {
        return CancelAppointmentUseCase(provideAppointmentRepository(context))
    }

    fun provideCancelAppointmentUseCase(): CancelAppointmentUseCase =
        provideCancelAppointmentUseCase(null)

    fun provideBlockSlotUseCase(context: Context? = null): BlockSlotUseCase {
        return BlockSlotUseCase(provideAppointmentRepository(context))
    }

    fun provideBlockSlotUseCase(): BlockSlotUseCase =
        provideBlockSlotUseCase(null)
}
