package com.barber.salon.data.remote

import com.barber.salon.domain.model.Appointment
import com.barber.salon.domain.model.AppointmentStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FirestoreService {

    private val _appointments = MutableStateFlow<List<Appointment>>(emptyList())

    /**
     * تدفق المواعيد للمزامنة اللحظية مع واجهة التطبيق
     */
    fun observeAppointments(): Flow<List<Appointment>> = _appointments.asStateFlow()

    /**
     * تحديث حالة الموعد (تأكيد / رفض / إلغاء) مع الاحتفاظ التام بالأرشيف
     */
    suspend fun updateAppointmentStatus(
        appointmentId: String,
        status: AppointmentStatus
    ): Result<Unit> = runCatching {
        val currentList = _appointments.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == appointmentId }
        if (index != -1) {
            currentList[index] = currentList[index].copy(status = status)
            _appointments.value = currentList
        }
    }

    /**
     * حجب وقت محدد يدوياً من قبل الحلاق لمنع حجز هذا الوقت
     */
    suspend fun blockSlot(date: String, timeSlot: String): Result<Unit> = runCatching {
        val currentList = _appointments.value.toMutableList()
        val blockedAppointment = Appointment(
            id = "${date}_${timeSlot.replace(':', '-')}",
            clientName = "وقت محجوب",
            clientPhone = "-",
            date = date,
            timeSlot = timeSlot,
            status = AppointmentStatus.BLOCKED,
            notes = "تم حجب الموعد يدوياً"
        )
        currentList.add(blockedAppointment)
        _appointments.value = currentList
    }
}
