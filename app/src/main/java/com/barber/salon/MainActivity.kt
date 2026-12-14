package com.barber.salon

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.barber.salon.data.repository.AppointmentRepositoryImpl
import com.barber.salon.data.repository.SalonSettingsRepositoryImpl
import com.barber.salon.presentation.navigation.Screen
import com.barber.salon.presentation.owner.OwnerUiEvent
import com.barber.salon.presentation.owner.OwnerViewModel
import com.barber.salon.presentation.owner.OwnerViewModelFactory
import com.barber.salon.presentation.owner.components.OwnerBottomBar
import com.barber.salon.presentation.owner.dashboard.DashboardScreen
import com.barber.salon.presentation.owner.detail.AppointmentDetailScreen
import com.barber.salon.presentation.owner.pending.PendingRequestsScreen
import com.barber.salon.presentation.owner.settings.ScheduleSettingsScreen
import com.barber.salon.ui.theme.BarberSalonTheme
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {

    private val appointmentRepository by lazy { AppointmentRepositoryImpl() }
    private val salonSettingsRepository by lazy { SalonSettingsRepositoryImpl() }

    private val ownerViewModel: OwnerViewModel by viewModels {
        OwnerViewModelFactory(appointmentRepository, salonSettingsRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BarberSalonTheme {
                MainAppScreen(
                    viewModel = ownerViewModel,
                    onShareLink = { url ->
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, "رابط حجز المواعيد في صالون الحلاقة:\n$url")
                            type = "text/plain"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, "مشاركة رابط الحجز")
                        startActivity(shareIntent)
                    }
                )
            }
        }
    }
}

@Composable
fun MainAppScreen(
    viewModel: OwnerViewModel,
    onShareLink: (String) -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val dashboardState by viewModel.dashboardState.collectAsState()
    val pendingState by viewModel.pendingState.collectAsState()
    val scheduleState by viewModel.scheduleState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collectLatest { event ->
            when (event) {
                is OwnerUiEvent.ShareBookingLink -> onShareLink(event.url)
                is OwnerUiEvent.NavigateToDetail -> navController.navigate(Screen.AppointmentDetail.createRoute(event.appointmentId))
                is OwnerUiEvent.ShowSnackbar -> { /* Handled in screens */ }
            }
        }
    }

    val isTopLevelDestination = currentRoute in listOf(
        Screen.Dashboard.route,
        Screen.PendingRequests.route,
        Screen.ScheduleSettings.route
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (isTopLevelDestination) {
                OwnerBottomBar(
                    currentRoute = currentRoute,
                    pendingCount = pendingState.pendingAppointments.size,
                    onNavigateToRoute = { route ->
                        navController.navigate(route) {
                            popUpTo(Screen.Dashboard.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    state = dashboardState,
                    onDateChange = { viewModel.onDateSelected(it) },
                    onAppointmentClick = { appointmentId ->
                        navController.navigate(Screen.AppointmentDetail.createRoute(appointmentId))
                    },
                    onConfirmAppointment = { viewModel.confirmAppointment(it) },
                    onRejectAppointment = { viewModel.rejectAppointment(it) },
                    onCancelAppointment = { viewModel.cancelAppointment(it) },
                    onShareLinkClick = { viewModel.shareBookingLink() },
                    onClearMessages = { viewModel.clearMessages() }
                )
            }

            composable(Screen.PendingRequests.route) {
                PendingRequestsScreen(
                    state = pendingState,
                    onAppointmentClick = { appointmentId ->
                        navController.navigate(Screen.AppointmentDetail.createRoute(appointmentId))
                    },
                    onConfirmAppointment = { viewModel.confirmAppointment(it) },
                    onRejectAppointment = { viewModel.rejectAppointment(it) },
                    onClearMessages = { viewModel.clearMessages() }
                )
            }

            composable(Screen.ScheduleSettings.route) {
                ScheduleSettingsScreen(
                    state = scheduleState,
                    onToggleDayClosure = { date, isClosed ->
                        viewModel.toggleDayClosure(date, isClosed)
                    },
                    onBlockSlot = { date, slot, reason ->
                        viewModel.blockSlot(date, slot, reason)
                    },
                    onClearMessages = { viewModel.clearMessages() }
                )
            }

            composable(Screen.AppointmentDetail.route) { backStackEntry ->
                val appointmentId = backStackEntry.arguments?.getString("appointmentId")
                val appointment = dashboardState.appointmentsForSelectedDate.find { it.id == appointmentId }
                    ?: pendingState.pendingAppointments.find { it.id == appointmentId }

                AppointmentDetailScreen(
                    appointment = appointment,
                    onBackClick = { navController.popBackStack() },
                    onConfirmClick = {
                        appointmentId?.let { viewModel.confirmAppointment(it) }
                        navController.popBackStack()
                    },
                    onRejectClick = {
                        appointmentId?.let { viewModel.rejectAppointment(it) }
                        navController.popBackStack()
                    },
                    onCancelClick = {
                        appointmentId?.let { viewModel.cancelAppointment(it) }
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
