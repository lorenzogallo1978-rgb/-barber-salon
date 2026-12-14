package com.barber.salon.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.barber.salon.di.ServiceLocator
import com.barber.salon.presentation.booking.BookingViewModel

/**
 * مصنع إنشاء كائن BookingViewModel بجميع حالات الاستخدام المعتمدة.
 */
class BookingViewModelFactory(private val context: Context) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BookingViewModel::class.java)) {
            val appointmentRepo = ServiceLocator.provideAppointmentRepository(context)
            val settingsRepo = ServiceLocator.provideSalonSettingsRepository(context)
            val generateSlotsUseCase = ServiceLocator.provideGenerateAvailableSlotsUseCase()
            val requestBookingUseCase = ServiceLocator.provideRequestBookingUseCase(context)
            val confirmUseCase = ServiceLocator.provideConfirmAppointmentUseCase(context)
            val rejectUseCase = ServiceLocator.provideRejectAppointmentUseCase(context)
            val cancelUseCase = ServiceLocator.provideCancelAppointmentUseCase(context)
            val blockSlotUseCase = ServiceLocator.provideBlockSlotUseCase(context)

            return BookingViewModel(
                appointmentRepository = appointmentRepo,
                settingsRepository = settingsRepo,
                generateSlotsUseCase = generateSlotsUseCase,
                requestBookingUseCase = requestBookingUseCase,
                confirmAppointmentUseCase = confirmUseCase,
                rejectAppointmentUseCase = rejectUseCase,
                cancelAppointmentUseCase = cancelUseCase,
                blockSlotUseCase = blockSlotUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
