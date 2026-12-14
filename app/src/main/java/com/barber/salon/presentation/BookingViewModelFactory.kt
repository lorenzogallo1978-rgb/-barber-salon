package com.barber.salon.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.barber.salon.di.ServiceLocator
import com.barber.salon.presentation.booking.BookingViewModel

class BookingViewModelFactory(
    private val context: Context? = null
) : ViewModelProvider.Factory {

    constructor() : this(null)

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BookingViewModel::class.java)) {
            val appointmentRepo = ServiceLocator.provideAppointmentRepository(context)
            val settingsRepo = ServiceLocator.provideSalonSettingsRepository(context)
            val generateSlotsUseCase = ServiceLocator.provideGenerateAvailableSlotsUseCase(context)
            val requestBookingUseCase = ServiceLocator.provideRequestBookingUseCase(context)
            val confirmAppointmentUseCase = ServiceLocator.provideConfirmAppointmentUseCase(context)
            val rejectAppointmentUseCase = ServiceLocator.provideRejectAppointmentUseCase(context)
            val cancelAppointmentUseCase = ServiceLocator.provideCancelAppointmentUseCase(context)
            val blockSlotUseCase = ServiceLocator.provideBlockSlotUseCase(context)

            return BookingViewModel(
                appointmentRepository = appointmentRepo,
                salonSettingsRepository = settingsRepo,
                generateAvailableSlotsUseCase = generateSlotsUseCase,
                requestBookingUseCase = requestBookingUseCase,
                confirmAppointmentUseCase = confirmAppointmentUseCase,
                rejectAppointmentUseCase = rejectAppointmentUseCase,
                cancelAppointmentUseCase = cancelAppointmentUseCase,
                blockSlotUseCase = blockSlotUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
