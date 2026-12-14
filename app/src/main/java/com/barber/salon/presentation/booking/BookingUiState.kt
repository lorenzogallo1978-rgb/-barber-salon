package com.barber.salon.presentation.booking

import java.time.LocalDate

data class BookingUiState(
    val isLoading: Boolean = false,
    val selectedDate: LocalDate = LocalDate.now(),
    val availableSlots: List<String> = emptyList(),
    val salonName: String = "",
    val isBookingSubmitting: Boolean = false,
    val isBookingSuccess: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)
