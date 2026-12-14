package com.barber.salon.presentation.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barber.salon.domain.model.Appointment
import com.barber.salon.domain.model.AppointmentStatus
import com.barber.salon.domain.model.SalonSettings
import com.barber.salon.domain.repository.AppointmentRepository
import com.barber.salon.domain.repository.SalonSettingsRepository
import com.barber.salon.domain.usecase.BlockSlotUseCase
import com.barber.salon.domain.usecase.CancelAppointmentUseCase
import com.barber.salon.domain.usecase.ConfirmAppointmentUseCase
import com.barber.salon.domain.usecase.GenerateAvailableSlotsUseCase
import com.barber.salon.domain.usecase.RejectAppointmentUseCase
import com.barber.salon.domain.usecase.RequestBookingUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class BookingViewModel(
    val appointmentRepository: AppointmentRepository,
    val salonSettingsRepository: SalonSettingsRepository,
    val generateAvailableSlotsUseCase: GenerateAvailableSlotsUseCase? = null,
    val requestBookingUseCase: RequestBookingUseCase? = null,
    val confirmAppointmentUseCase: ConfirmAppointmentUseCase? = null,
    val rejectAppointmentUseCase: RejectAppointmentUseCase? = null,
    val cancelAppointmentUseCase: CancelAppointmentUseCase? = null,
    val blockSlotUseCase: BlockSlotUseCase? = null
) : ViewModel() {

    constructor(
        appointmentRepository: AppointmentRepository,
        settingsRepository: SalonSettingsRepository,
        generateSlotsUseCase: GenerateAvailableSlotsUseCase,
        requestBookingUseCase: RequestBookingUseCase,
        confirmAppointmentUseCase: ConfirmAppointmentUseCase,
        rejectAppointmentUseCase: RejectAppointmentUseCase,
        cancelAppointmentUseCase: CancelAppointmentUseCase,
        blockSlotUseCase: BlockSlotUseCase
    ) : this(
        appointmentRepository = appointmentRepository,
        salonSettingsRepository = settingsRepository,
        generateAvailableSlotsUseCase = generateSlotsUseCase,
        requestBookingUseCase = requestBookingUseCase,
        confirmAppointmentUseCase = confirmAppointmentUseCase,
        rejectAppointmentUseCase = rejectAppointmentUseCase,
        cancelAppointmentUseCase = cancelAppointmentUseCase,
        blockSlotUseCase = blockSlotUseCase
    )

    private val _availableSlots = MutableStateFlow<List<String>>(emptyList())
    val availableSlots: StateFlow<List<String>> = _availableSlots.asStateFlow()

    private val _settings = MutableStateFlow(SalonSettings())
    val settings: StateFlow<SalonSettings> = _settings.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            salonSettingsRepository.getSalonSettings()
                .catch { e -> _errorMessage.value = e.message }
                .collect { s -> _settings.value = s }
        }
    }

    fun loadAvailableSlots(date: LocalDate) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val slots = generateAvailableSlotsUseCase?.invoke(date) ?: emptyList()
                _availableSlots.value = slots
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "حدث خطأ أثناء تحميل الفترات المتاحة"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadAvailableSlots(dateStr: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val slots = generateAvailableSlotsUseCase?.invoke(dateStr) ?: emptyList()
                _availableSlots.value = slots
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "حدث خطأ أثناء تحميل الفترات المتاحة"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun requestBooking(
        clientName: String,
        clientPhone: String,
        date: String,
        timeSlot: String,
        notes: String? = null,
        onSuccess: (String) -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val appointment = Appointment(
                clientName = clientName,
                clientPhone = clientPhone,
                date = date,
                timeSlot = timeSlot,
                status = AppointmentStatus.PENDING,
                notes = notes
            )
            val result = if (requestBookingUseCase != null) {
                requestBookingUseCase.invoke(appointment)
            } else {
                appointmentRepository.createAppointment(appointment)
            }

            _isLoading.value = false
            result.fold(
                onSuccess = { appointmentId -> onSuccess(appointmentId) },
                onFailure = { error -> onError(error.message ?: "فشل تقديم طلب الحجز") }
            )
        }
    }

    fun requestBooking(
        customerName: String,
        customerPhone: String,
        date: LocalDate,
        startTime: LocalTime,
        notes: String? = null,
        onSuccess: (String) -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        val dateStr = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
        val timeStr = startTime.format(DateTimeFormatter.ofPattern("HH:mm"))
        requestBooking(customerName, customerPhone, dateStr, timeStr, notes, onSuccess, onError)
    }
}
