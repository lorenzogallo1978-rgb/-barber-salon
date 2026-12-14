package com.barber.salon.domain.model

data class Appointment(
    val id: String = "",
    val clientName: String = "",
    val clientPhone: String = "",
    val date: String = "", // الصيغة: YYYY-MM-DD
    val timeSlot: String = "", // الصيغة: HH:mm (مثال 10:00, 10:30)
    val status: AppointmentStatus = AppointmentStatus.PENDING,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
