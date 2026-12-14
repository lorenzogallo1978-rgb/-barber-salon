package com.barber.salon.presentation.owner

import com.barber.salon.domain.model.Appointment
import com.barber.salon.domain.model.SalonSettings
import java.time.LocalDate

data class OwnerDashboardUiState(
    val isLoading: Boolean = false,
    val selectedDate: LocalDate = LocalDate.now(),
    val appointmentsForSelectedDate: List<Appointment> = emptyList(),
    val pendingAppointmentsCount: Int = 0,
    val salonSettings: SalonSettings? = null,
    val userMessage: String? = null,
    val errorMessage: String? = null
)

data class OwnerPendingUiState(
    val isLoading: Boolean = false,
    val pendingAppointments: List<Appointment> = emptyList(),
    val actionInProgressId: String? = null,
    val userMessage: String? = null,
    val errorMessage: String? = null
)

data class OwnerScheduleUiState(
    val isLoading: Boolean = false,
    val salonSettings: SalonSettings = SalonSettings(),
    val blockedSlotsForDate: List<String> = emptyList(),
    val selectedDate: LocalDate = LocalDate.now(),
    val isDayClosed: Boolean = false,
    val isSaving: Boolean = false,
    val userMessage: String? = null,
    val errorMessage: String? = null
)

sealed interface OwnerUiEvent {
    data class ShowSnackbar(val message: String) : OwnerUiEvent
    data class NavigateToDetail(val appointmentId: String) : OwnerUiEvent
    data class ShareBookingLink(val url: String) : OwnerUiEvent
}
