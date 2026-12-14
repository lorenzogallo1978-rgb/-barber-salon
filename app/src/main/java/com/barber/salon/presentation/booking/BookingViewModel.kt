package com.barber.salon.presentation.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barber.salon.domain.model.Appointment
import com.barber.salon.domain.model.AppointmentStatus
import com.barber.salon.domain.model.SalonSettings
import com.barber.salon.domain.repository.AppointmentRepository
import com.barber.salon.domain.repository.SalonSettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class BookingViewModel(
    private val appointmentRepository: AppointmentRepository,
    private val salonSettingsRepository: SalonSettingsRepository
) : ViewModel() {

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    private val _uiState = MutableStateFlow(BookingUiState())
    val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

    init {
        loadSalonName()
        onDateSelected(LocalDate.now())
    }

    private fun loadSalonName() {
        viewModelScope.launch {
            try {
                val settings = salonSettingsRepository.getSettingsOnce()
                _uiState.update { it.copy(salonName = settings.salonName) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "تعذر تحميل إعدادات الصالون") }
            }
        }
    }

    fun onDateSelected(date: LocalDate) {
        _uiState.update {
            it.copy(
                selectedDate = date,
                isLoading = true,
                errorMessage = null,
                successMessage = null,
                isBookingSuccess = false
            )
        }
        viewModelScope.launch {
            try {
                val settings = salonSettingsRepository.getSettingsOnce()
                val dateString = date.format(dateFormatter)

                val isHoliday = settings.holidays.contains(dateString)
                val isWorkingDay = settings.workingDays.isEmpty() ||
                    settings.workingDays.contains(date.dayOfWeek.value)

                if (isHoliday || !isWorkingDay) {
                    _uiState.update { it.copy(isLoading = false, availableSlots = emptyList()) }
                    return@launch
                }

                val takenSlots = appointmentRepository
                    .getAppointmentsForDate(dateString)
                    .first()
                    .filter { appointment ->
                        appointment.status == AppointmentStatus.PENDING ||
                            appointment.status == AppointmentStatus.CONFIRMED ||
                            appointment.status == AppointmentStatus.BLOCKED
                    }
                    .map { it.timeSlot }
                    .toSet()

                val allSlots = generateSlots(settings)
                val filteredByTime = if (date.isEqual(LocalDate.now())) {
                    val now = LocalTime.now()
                    allSlots.filter { slot ->
                        LocalTime.parse(slot, timeFormatter).isAfter(now)
                    }
                } else {
                    allSlots
                }

                val availableSlots = filteredByTime.filter { it !in takenSlots }
                _uiState.update { it.copy(isLoading = false, availableSlots = availableSlots) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "تعذر تحميل المواعيد المتاحة")
                }
            }
        }
    }

    private fun generateSlots(settings: SalonSettings): List<String> {
        val openTime = LocalTime.parse(settings.openTime, timeFormatter)
        val closeTime = LocalTime.parse(settings.closeTime, timeFormatter)
        val stepMinutes = settings.slotDurationMinutes.toLong().coerceAtLeast(1)
        val slots = mutableListOf<String>()
        var currentTime = openTime
        while (currentTime.isBefore(closeTime)) {
            slots.add(currentTime.format(timeFormatter))
            currentTime = currentTime.plusMinutes(stepMinutes)
        }
        return slots
    }

    fun submitBooking(clientName: String, clientPhone: String, timeSlot: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBookingSubmitting = true, errorMessage = null) }
            val result = appointmentRepository.createAppointment(
                Appointment(
                    clientName = clientName.trim(),
                    clientPhone = clientPhone.trim(),
                    date = _uiState.value.selectedDate.format(dateFormatter),
                    timeSlot = timeSlot,
                    status = AppointmentStatus.PENDING
                )
            )
            _uiState.update { current ->
                if (result.isSuccess) {
                    current.copy(
                        isBookingSubmitting = false,
                        isBookingSuccess = true,
                        successMessage = "تم استلام طلب الحجز بنجاح، وهو الآن بانتظار تأكيد صاحب الصالون",
                        availableSlots = current.availableSlots - timeSlot
                    )
                } else {
                    current.copy(
                        isBookingSubmitting = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "تعذر إنشاء طلب الحجز"
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
