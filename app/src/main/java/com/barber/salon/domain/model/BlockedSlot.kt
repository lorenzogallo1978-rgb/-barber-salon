package com.barber.salon.domain.model

data class BlockedSlot(
    val id: String = "",
    val date: String = "",
    val timeSlot: String = "",
    val reason: String = "محجوز",
    val barberId: String = "default"
)
