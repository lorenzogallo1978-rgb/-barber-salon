package com.barber.salon.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.barber.salon.di.ServiceLocator

class BookingViewModelFactory(
    private val context: Context? = null
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass != BookingViewModel::class.java) {
            throw IllegalArgumentException(
                "Unknown ViewModel class: ${modelClass.name}"
            )
        }

        return BookingViewModel(
            appointmentRepository =
                ServiceLocator.provideAppointmentRepository(context),
            salonSettingsRepository =
                ServiceLocator.provideSalonSettingsRepository(context),
            generateAvailableSlotsUseCase =
                ServiceLocator.provideGenerateAvailableSlotsUseCase(context),
            requestBookingUseCase =
                ServiceLocator.provideRequestBookingUseCase(context),
            confirmAppointmentUseCase =
                ServiceLocator.provideConfirmAppointmentUseCase(context),
            rejectAppointmentUseCase =
                ServiceLocator.provideRejectAppointmentUseCase(context),
            cancelAppointmentUseCase =
                ServiceLocator.provideCancelAppointmentUseCase(context),
            blockSlotUseCase =
                ServiceLocator.provideBlockSlotUseCase(context)
        ) as T
    }
}
