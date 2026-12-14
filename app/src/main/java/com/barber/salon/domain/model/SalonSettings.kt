package com.barber.salon.domain.model

data class SalonSettings(
    val salonName: String = "صالون صلاح الراقي",
    val openTime: String = "10:00",
    val closeTime: String = "22:00",
    val slotDurationMinutes: Int = 30,
    val workingDays: List<Int> = listOf(1, 2, 3, 4, 5, 6, 7),
    val holidays: List<String> = emptyList(),
    val bookingWebUrl: String = "https://barber-salon.web.app"
)
