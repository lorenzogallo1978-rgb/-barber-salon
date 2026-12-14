package com.barber.salon.presentation.dashboard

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
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class OwnerViewModel(
    private val appointmentRepository: AppointmentRepository,
    private val salonSettingsRepository: SalonSettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OwnerUiState())
    val uiState: StateFlow<OwnerUiState> = _uiState.asStateFlow()

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    init {
        loadInitialData()
    }

    fun loadInitialData() {
        val todayStr = LocalDate.now().format(dateFormatter)
        _uiState.update { it.copy(selectedDate = todayStr, isLoading = true) }
        loadAppointmentsForDate(todayStr)
        loadPendingAppointments()
        loadSalonSettings()
        loadUpcomingAppointments()
    }

    fun loadAppointmentsForDate(dateStr: String) {
        viewModelScope.launch {
            appointmentRepository.getAppointmentsForDate(dateStr)
                .catch { e -> _uiState.update { it.copy(errorMessage = e.message, isLoading = false) } }
                .collect { list ->
                    val todayStr = LocalDate.now().format(dateFormatter)
                    _uiState.update { current ->
                        if (dateStr == todayStr) {
                            current.copy(
                                todayAppointments = list,
                                appointments = list,
                                isLoading = false
                            )
                        } else {
                            current.copy(
                                appointments = list,
                                isLoading = false
                            )
                        }
                    }
                }
        }
    }

    fun loadPendingAppointments() {
        viewModelScope.launch {
            appointmentRepository.getPendingAppointments()
                .catch { e -> _uiState.update { it.copy(errorMessage = e.message) } }
                .collect { pendingList ->
                    _uiState.update { it.copy(pendingAppointments = pendingList) }
                }
        }
    }

    fun loadUpcomingAppointments() {
        viewModelScope.launch {
            val today = LocalDate.now()
            appointmentRepository.getUpcomingAppointments(today)
                .catch { e -> _uiState.update { it.copy(errorMessage = e.message) } }
                .collect { upcomingList ->
                    _uiState.update { it.copy(upcomingAppointments = upcomingList) }
                }
        }
    }

    fun loadSalonSettings() {
        viewModelScope.launch {
            salonSettingsRepository.getSalonSettings()
                .catch { e -> _uiState.update { it.copy(errorMessage = e.message) } }
                .collect { settings ->
                    _uiState.update { it.copy(settings = settings) }
                }
        }
    }

    fun confirmAppointment(appointmentId: String) {
        viewModelScope.launch {
            val result = appointmentRepository.updateAppointmentStatus(appointmentId, AppointmentStatus.CONFIRMED)
            if (result.isFailure) {
                _uiState.update { it.copy(errorMessage = result.exceptionOrNull()?.message ?: "فشل تأكيد الموعد") }
            } else {
                _uiState.update { it.copy(successMessage = "تم تأكيد الموعد بنجاح") }
            }
        }
    }

    fun rejectAppointment(appointmentId: String) {
        viewModelScope.launch {
            val result = appointmentRepository.updateAppointmentStatus(appointmentId, AppointmentStatus.REJECTED)
            if (result.isFailure) {
                _uiState.update { it.copy(errorMessage = result.exceptionOrNull()?.message ?: "فشل رفض الموعد") }
            } else {
                _uiState.update { it.copy(successMessage = "تم رفض الموعد بنجاح") }
            }
        }
    }

    fun cancelAppointment(appointmentId: String) {
        viewModelScope.launch {
            val result = appointmentRepository.updateAppointmentStatus(appointmentId, AppointmentStatus.CANCELLED)
            if (result.isFailure) {
                _uiState.update { it.copy(errorMessage = result.exceptionOrNull()?.message ?: "فشل إلغاء الموعد") }
            } else {
                _uiState.update { it.copy(successMessage = "تم إلغاء الموعد بنجاح") }
            }
        }
    }

    fun blockSlot(date: String, timeSlot: String, reason: String = "محجوز من الحلاق") {
        viewModelScope.launch {
            val result = appointmentRepository.blockSlot(date, timeSlot, reason)
            if (result.isFailure) {
                _uiState.update { it.copy(errorMessage = result.exceptionOrNull()?.message ?: "فشل حظر الموعد") }
            } else {
                _uiState.update { it.copy(successMessage = "تم حظر الموعد بنجاح") }
            }
        }
    }

    fun unblockSlot(slotId: String) {
        viewModelScope.launch {
            val result = appointmentRepository.unblockSlot(slotId)
            if (result.isFailure) {
                _uiState.update { it.copy(errorMessage = result.exceptionOrNull()?.message ?: "فشل إلغاء حظر الموعد") }
            } else {
                _uiState.update { it.copy(successMessage = "تم إلغاء حظر الموعد") }
            }
        }
    }

    fun saveSalonSettings(newSettings: SalonSettings) {
        viewModelScope.launch {
            val result = salonSettingsRepository.saveSalonSettings(newSettings)
            if (result.isFailure) {
                _uiState.update { it.copy(errorMessage = result.exceptionOrNull()?.message ?: "فشل حفظ الإعدادات") }
            } else {
                _uiState.update { it.copy(settings = newSettings, successMessage = "تم حفظ الإعدادات بنجاح") }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
