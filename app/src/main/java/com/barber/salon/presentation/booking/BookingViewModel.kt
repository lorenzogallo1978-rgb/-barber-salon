package com.barber.salon.presentation.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barber.salon.data.local.entity.AppointmentEntity
import com.barber.salon.data.repository.AppointmentRepository
import com.barber.salon.data.repository.SalonSettingsRepository
import com.barber.salon.domain.model.BookingResult
import com.barber.salon.domain.usecase.BlockSlotUseCase
import com.barber.salon.domain.usecase.CancelAppointmentUseCase
import com.barber.salon.domain.usecase.ConfirmAppointmentUseCase
import com.barber.salon.domain.usecase.GenerateAvailableSlotsUseCase
import com.barber.salon.domain.usecase.RejectAppointmentUseCase
import com.barber.salon.domain.usecase.RequestBookingUseCase
import com.barber.salon.domain.util.DateTimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

class BookingViewModel(
    private val appointmentRepository: AppointmentRepository,
    private val settingsRepository: SalonSettingsRepository,
    private val generateSlotsUseCase: GenerateAvailableSlotsUseCase,
    private val requestBookingUseCase: RequestBookingUseCase,
    private val confirmAppointmentUseCase: ConfirmAppointmentUseCase,
    private val rejectAppointmentUseCase: RejectAppointmentUseCase,
    private val cancelAppointmentUseCase: CancelAppointmentUseCase,
    private val blockSlotUseCase: BlockSlotUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookingUiState(selectedDate = DateTimeUtils.currentSalonDate()))
    val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

    init {
        initializeData()
        observeDashboardData()
    }

    private fun initializeData() {
        viewModelScope.launch {
            settingsRepository.initializeDefaultSettingsIfEmpty()
            val settings = settingsRepository.getSettingsOnce()
            _uiState.update { it.copy(settings = settings) }
            refreshSlotsForDate(_uiState.value.selectedDate)
        }
    }

    private fun observeDashboardData() {
        val today = DateTimeUtils.currentSalonDate()

        // مراقبة الطلبات قيد الانتظار
        viewModelScope.launch {
            appointmentRepository.getPendingAppointments().collect { pendingList ->
                _uiState.update { it.copy(pendingAppointments = pendingList) }
            }
        }

        // مراقبة مواعيد اليوم
        viewModelScope.launch {
            appointmentRepository.getAppointmentsForDate(today).collect { todayList ->
                _uiState.update { it.copy(todayAppointments = todayList) }
            }
        }

        // مراقبة المواعيد القادمة
        viewModelScope.launch {
            appointmentRepository.getUpcomingAppointments(today.plusDays(1)).collect { upcomingList ->
                _uiState.update { it.copy(upcomingAppointments = upcomingList) }
            }
        }
    }

    fun onDateSelected(date: LocalDate) {
        _uiState.update { it.copy(selectedDate = date) }
        refreshSlotsForDate(date)
    }

    fun refreshSlotsForDate(date: LocalDate) {
        viewModelScope.launch {
            val settings = _uiState.value.settings ?: settingsRepository.getSettingsOnce()
            val existingAppointments = appointmentRepository.getAppointmentsForDate(date).firstOrNull() ?: emptyList()
            val blockedSlots = appointmentRepository.getBlockedSlotsForDate(date).firstOrNull() ?: emptyList()

            val generatedSlots = generateSlotsUseCase(
                date = date,
                settings = settings,
                existingAppointments = existingAppointments,
                blockedSlots = blockedSlots
            )

            _uiState.update { it.copy(availableSlots = generatedSlots) }
        }
    }

    fun submitBookingRequest(
        customerName: String,
        customerPhone: String,
        date: LocalDate,
        startTime: LocalTime,
        notes: String? = null,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val settings = _uiState.value.settings ?: settingsRepository.getSettingsOnce()

            when (val result = requestBookingUseCase(
                customerName = customerName,
                customerPhone = customerPhone,
                date = date,
                startTime = startTime,
                settings = settings,
                notes = notes
            )) {
                is BookingResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            userMessage = "تم إرسال طلب الحجز بنجاح! بانتظار تأكيد صاحب الصالون."
                        )
                    }
                    refreshSlotsForDate(date)
                    onSuccess()
                }
                is BookingResult.SlotAlreadyBooked -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                    refreshSlotsForDate(date)
                }
                is BookingResult.OutsideWorkingHours -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
                is BookingResult.SlotInThePast -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
                is BookingResult.SalonClosed -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
                is BookingResult.NetworkOrServerError -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun confirmAppointment(appointment: AppointmentEntity) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = confirmAppointmentUseCase(appointment)) {
                is BookingResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, userMessage = "تم تأكيد الموعد بنجاح.")
                    }
                    refreshSlotsForDate(appointment.date)
                }
                is BookingResult.NetworkOrServerError -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
                else -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "تعذر تأكيد الموعد") }
                }
            }
        }
    }

    fun rejectAppointment(appointment: AppointmentEntity, reason: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = rejectAppointmentUseCase(appointment, reason)) {
                is BookingResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, userMessage = "تم رفض الموعد وتحرير الفترة لزبائن آخرين.")
                    }
                    refreshSlotsForDate(appointment.date)
                }
                is BookingResult.NetworkOrServerError -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
                else -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "تعذر رفض الموعد") }
                }
            }
        }
    }

    fun cancelAppointment(appointment: AppointmentEntity, reason: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = cancelAppointmentUseCase(appointment, reason)) {
                is BookingResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, userMessage = "تم إلغاء الموعد وتحرير الفترة للزبائن.")
                    }
                    refreshSlotsForDate(appointment.date)
                }
                is BookingResult.NetworkOrServerError -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
                else -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "تعذر إلغاء الموعد") }
                }
            }
        }
    }

    fun blockSlot(date: LocalDate, startTime: LocalTime, endTime: LocalTime, reason: String) {
        viewModelScope.launch {
            blockSlotUseCase.blockSingleSlot(date, startTime, endTime, reason)
            refreshSlotsForDate(date)
            _uiState.update { it.copy(userMessage = "تم حجب الموعد بنجاح") }
        }
    }

    fun blockFullDay(date: LocalDate, reason: String) {
        viewModelScope.launch {
            val settings = _uiState.value.settings ?: settingsRepository.getSettingsOnce()
            blockSlotUseCase.blockEntireDay(
                date = date,
                openingTime = settings.openingTime,
                closingTime = settings.closingTime,
                reason = reason,
                slotDurationMinutes = settings.slotDurationMinutes
            )
            refreshSlotsForDate(date)
            _uiState.update { it.copy(userMessage = "تم حجب اليوم بالكامل بنجاح") }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(userMessage = null, errorMessage = null) }
    }
}
