package com.barber.salon.presentation.owner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barber.salon.domain.model.Appointment
import com.barber.salon.domain.model.AppointmentStatus
import com.barber.salon.domain.model.SalonSettings
import com.barber.salon.domain.repository.AppointmentRepository
import com.barber.salon.domain.repository.SalonSettingsRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class OwnerViewModel(
    private val appointmentRepository: AppointmentRepository,
    private val salonSettingsRepository: SalonSettingsRepository
) : ViewModel() {

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    private val _dashboardState = MutableStateFlow(OwnerDashboardUiState())
    val dashboardState: StateFlow<OwnerDashboardUiState> = _dashboardState.asStateFlow()

    private val _pendingState = MutableStateFlow(OwnerPendingUiState())
    val pendingState: StateFlow<OwnerPendingUiState> = _pendingState.asStateFlow()

    private val _scheduleState = MutableStateFlow(OwnerScheduleUiState())
    val scheduleState: StateFlow<OwnerScheduleUiState> = _scheduleState.asStateFlow()

    private val _uiEvents = MutableSharedFlow<OwnerUiEvent>()
    val uiEvents: SharedFlow<OwnerUiEvent> = _uiEvents.asSharedFlow()

    init {
        loadSalonSettings()
        observePendingAppointments()
        loadAppointmentsForDate(LocalDate.now())
    }

    private fun loadSalonSettings() {
        viewModelScope.launch {
            salonSettingsRepository.getSalonSettings()
                .catch { e ->
                    _dashboardState.update { it.copy(errorMessage = "فشل في تحميل الإعدادات: ${e.localizedMessage}") }
                }
                .collectLatest { settings ->
                    _dashboardState.update { it.copy(salonSettings = settings) }
                    _scheduleState.update { it.copy(salonSettings = settings) }
                }
        }
    }

    private fun observePendingAppointments() {
        viewModelScope.launch {
            _pendingState.update { it.copy(isLoading = true) }
            appointmentRepository.getPendingAppointments()
                .catch { e ->
                    _pendingState.update {
                        it.copy(isLoading = false, errorMessage = "تعذر تحميل الطلبات الجديدة: ${e.localizedMessage}")
                    }
                }
                .collectLatest { pendingList ->
                    _pendingState.update {
                        it.copy(
                            isLoading = false,
                            pendingAppointments = pendingList,
                            errorMessage = null
                        )
                    }
                    _dashboardState.update {
                        it.copy(pendingAppointmentsCount = pendingList.size)
                    }
                }
        }
    }

    fun onDateSelected(date: LocalDate) {
        _dashboardState.update { it.copy(selectedDate = date) }
        loadAppointmentsForDate(date)
    }

    fun loadAppointmentsForDate(date: LocalDate) {
        val dateString = date.format(dateFormatter)
        viewModelScope.launch {
            _dashboardState.update { it.copy(isLoading = true) }
            appointmentRepository.getAppointmentsForDate(dateString)
                .catch { e ->
                    _dashboardState.update {
                        it.copy(isLoading = false, errorMessage = "تعذر تحميل مواعيد التاريخ المحدد: ${e.localizedMessage}")
                    }
                }
                .collectLatest { appointments ->
                    _dashboardState.update {
                        it.copy(
                            isLoading = false,
                            appointmentsForSelectedDate = appointments.sortedBy { appt -> appt.timeSlot },
                            errorMessage = null
                        )
                    }
                }
        }
    }

    fun confirmAppointment(appointmentId: String) {
        updateAppointmentStatus(appointmentId, AppointmentStatus.CONFIRMED, "تم تأكيد الموعد بنجاح")
    }

    fun rejectAppointment(appointmentId: String) {
        updateAppointmentStatus(appointmentId, AppointmentStatus.REJECTED, "تم رفض الموعد وإعادة إتاحته")
    }

    fun cancelAppointment(appointmentId: String) {
        updateAppointmentStatus(appointmentId, AppointmentStatus.CANCELLED, "تم إلغاء الموعد وإعادة إتاحته")
    }

    private fun updateAppointmentStatus(appointmentId: String, newStatus: AppointmentStatus, successMessage: String) {
        viewModelScope.launch {
            _pendingState.update { it.copy(actionInProgressId = appointmentId) }
            val result = appointmentRepository.updateAppointmentStatus(appointmentId, newStatus)
            _pendingState.update { it.copy(actionInProgressId = null) }

            if (result.isSuccess) {
                _uiEvents.emit(OwnerUiEvent.ShowSnackbar(successMessage))
                loadAppointmentsForDate(_dashboardState.value.selectedDate)
            } else {
                val error = result.exceptionOrNull()?.localizedMessage ?: "فشل تحديث حالة الموعد على الخادم"
                _uiEvents.emit(OwnerUiEvent.ShowSnackbar("خطأ: $error"))
            }
        }
    }

    fun blockSlot(date: LocalDate, timeSlot: String, reason: String) {
        val dateString = date.format(dateFormatter)
        viewModelScope.launch {
            _scheduleState.update { it.copy(isSaving = true) }
            val result = appointmentRepository.blockSlot(
                date = dateString,
                timeSlot = timeSlot,
                reason = reason.ifBlank { "محجوب من قبل الإدارة" }
            )
            _scheduleState.update { it.copy(isSaving = false) }

            if (result.isSuccess) {
                _uiEvents.emit(OwnerUiEvent.ShowSnackbar("تم حجب الموعد $timeSlot بنجاح"))
                loadAppointmentsForDate(_dashboardState.value.selectedDate)
            } else {
                val error = result.exceptionOrNull()?.localizedMessage ?: "تعذر حجب الموعد"
                _uiEvents.emit(OwnerUiEvent.ShowSnackbar("خطأ: $error"))
            }
        }
    }

    fun toggleDayClosure(date: LocalDate, shouldClose: Boolean) {
        val dateString = date.format(dateFormatter)
        viewModelScope.launch {
            _scheduleState.update { it.copy(isSaving = true) }
            val currentSettings = _scheduleState.value.salonSettings
            val updatedHolidays = currentSettings.holidays.toMutableList()

            if (shouldClose) {
                if (!updatedHolidays.contains(dateString)) {
                    updatedHolidays.add(dateString)
                }
            } else {
                updatedHolidays.remove(dateString)
            }

            val updatedSettings = currentSettings.copy(holidays = updatedHolidays)
            val result = salonSettingsRepository.saveSalonSettings(updatedSettings)
            _scheduleState.update { it.copy(isSaving = false) }

            if (result.isSuccess) {
                val msg = if (shouldClose) "تم إغلاق اليوم $dateString بالكامل" else "تم إلغاء إغلاق اليوم $dateString"
                _uiEvents.emit(OwnerUiEvent.ShowSnackbar(msg))
            } else {
                val error = result.exceptionOrNull()?.localizedMessage ?: "تعذر تحديث جدول الإجازات"
                _uiEvents.emit(OwnerUiEvent.ShowSnackbar("خطأ: $error"))
            }
        }
    }

    fun shareBookingLink() {
        val link = _dashboardState.value.salonSettings?.bookingWebUrl
            ?: "https://salon-booking.web.app"
        viewModelScope.launch {
            _uiEvents.emit(OwnerUiEvent.ShareBookingLink(link))
        }
    }

    fun clearMessages() {
        _dashboardState.update { it.copy(userMessage = null, errorMessage = null) }
        _pendingState.update { it.copy(userMessage = null, errorMessage = null) }
        _scheduleState.update { it.copy(userMessage = null, errorMessage = null) }
    }
}
