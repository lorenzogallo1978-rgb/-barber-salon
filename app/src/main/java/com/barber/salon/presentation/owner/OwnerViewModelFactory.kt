package com.barber.salon.presentation.owner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.barber.salon.domain.repository.AppointmentRepository
import com.barber.salon.domain.repository.SalonSettingsRepository

class OwnerViewModelFactory(
    private val appointmentRepository: AppointmentRepository,
    private val salonSettingsRepository: SalonSettingsRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OwnerViewModel::class.java)) {
            return OwnerViewModel(appointmentRepository, salonSettingsRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
