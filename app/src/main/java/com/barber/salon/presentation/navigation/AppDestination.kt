package com.barber.salon.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * تعريف وجهات التنقل داخل تطبيق صاحب الصالون.
 */
sealed class AppDestination(val route: String, val title: String, val icon: ImageVector? = null) {
    data object Login : AppDestination("login", "تسجيل الدخول")
    data object Dashboard : AppDestination("dashboard", "مواعيد اليوم", Icons.Default.CalendarToday)
    data object PendingRequests : AppDestination("pending_requests", "طلبات جديدة", Icons.Default.Notifications)
    data object BlockSlots : AppDestination("block_slots", "حجب المواعيد", Icons.Default.Block)
    data object Settings : AppDestination("settings", "الإعدادات والمشاركة", Icons.Default.Settings)

    companion object {
        val bottomNavItems = listOf(Dashboard, PendingRequests, BlockSlots, Settings)
    }
}
