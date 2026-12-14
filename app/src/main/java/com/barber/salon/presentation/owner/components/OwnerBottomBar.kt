package com.barber.salon.presentation.owner.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.barber.salon.presentation.navigation.Screen

@Composable
fun OwnerBottomBar(
    currentRoute: String?,
    pendingCount: Int,
    onNavigateToRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(modifier = modifier) {
        NavigationBarItem(
            selected = currentRoute == Screen.Dashboard.route,
            onClick = { onNavigateToRoute(Screen.Dashboard.route) },
            icon = { Icon(Icons.Default.CalendarMonth, contentDescription = "مواعيد اليوم") },
            label = { Text("المواعيد") }
        )

        NavigationBarItem(
            selected = currentRoute == Screen.PendingRequests.route,
            onClick = { onNavigateToRoute(Screen.PendingRequests.route) },
            icon = {
                BadgedBox(badge = {
                    if (pendingCount > 0) {
                        Badge { Text(pendingCount.toString()) }
                    }
                }) {
                    Icon(Icons.Default.Notifications, contentDescription = "الطلبات الجديدة")
                }
            },
            label = { Text("الطلبات") }
        )

        NavigationBarItem(
            selected = currentRoute == Screen.ScheduleSettings.route,
            onClick = { onNavigateToRoute(Screen.ScheduleSettings.route) },
            icon = { Icon(Icons.Default.Settings, contentDescription = "الجدول والإجازات") },
            label = { Text("الإعدادات") }
        )
    }
}
