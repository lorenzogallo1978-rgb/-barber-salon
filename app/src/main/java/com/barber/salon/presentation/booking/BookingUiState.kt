package com.barber.salon.presentation.booking

import com.barber.salon.data.local.entity.AppointmentEntity
import com.barber.salon.data.local.entity.SalonSettingsEntity
import com.barber.salon.domain.model.TimeSlot
import java.time.LocalDate

/**
 * تمثيل الحالة الشاملة لشاشات الحجز ولوحة التحكم.
 */
data class BookingUiState(
    val isLoading: Boolean = false,
    val selectedDate: LocalDate = LocalDate.now(),
    val settings: SalonSettingsEntity? = null,
    val availableSlots: List<TimeSlot> = emptyList(),
    val pendingAppointments: List<AppointmentEntity> = emptyList(),
    val todayAppointments: List<AppointmentEntity> = emptyList(),
    val upcomingAppointments: List<AppointmentEntity> = emptyList(),
    val userMessage: String? = null,
    val errorMessage: String? = null
)
