package com.barber.salon.domain.model

data class Appointment(
    val id: String = "",
    val clientName: String = "",
    val clientPhone: String = "",
    val date: String = "",
    val timeSlot: String = "",
    val status: AppointmentStatus = AppointmentStatus.PENDING,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
