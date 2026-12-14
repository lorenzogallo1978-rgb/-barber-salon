package com.barber.salon.domain.model

import java.time.LocalTime

data class TimeSlot(
    val startTime: LocalTime = LocalTime.of(10, 0),
    val endTime: LocalTime = LocalTime.of(10, 30),
    val isAvailable: Boolean = true,
    val time: String = startTime.toString().take(5)
) {
    override fun toString(): String = time
}
