package com.barber.salon.presentation.navigation

sealed class Screen(val route: String, val titleResName: String) {
    object Dashboard : Screen(
        route = "owner_dashboard",
        titleResName = "مواعيد اليوم"
    )

    object PendingRequests : Screen(
        route = "owner_pending_requests",
        titleResName = "الطلبات الجديدة"
    )

    object ScheduleSettings : Screen(
        route = "owner_schedule_settings",
        titleResName = "أوقات العمل والإجازات"
    )

    object AppointmentDetail : Screen(
        route = "owner_appointment_detail/{appointmentId}",
        titleResName = "تفاصيل الموعد"
    ) {
        fun createRoute(appointmentId: String): String {
            return "owner_appointment_detail/$appointmentId"
        }
    }
}
