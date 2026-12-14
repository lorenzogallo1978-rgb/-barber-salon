package com.barber.salon.presentation.dashboard

import com.barber.salon.domain.model.Appointment
import com.barber.salon.domain.model.SalonSettings

data class OwnerUiState(
    val todayAppointments: List<Appointment> = emptyList(),
    val pendingAppointments: List<Appointment> = emptyList(),
    val upcomingAppointments: List<Appointment> = emptyList(),
    val appointments: List<Appointment> = emptyList(),
    val selectedAppointment: Appointment? = null,
    val settings: SalonSettings = SalonSettings(),
    val selectedDate: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    // توافق عكسي مع أي شاشة تستخدم الأسماء الأخرى
    val pendingRequests: List<Appointment> get() = pendingAppointments
    val salonSettings: SalonSettings get() = settings
}
