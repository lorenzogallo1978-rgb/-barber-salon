package com.barber.salon.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barber.salon.data.local.entity.AppointmentEntity
import com.barber.salon.presentation.booking.BookingUiState
import com.barber.salon.presentation.common.AppointmentCard
import com.barber.salon.ui.theme.CharcoalBackground
import com.barber.salon.ui.theme.CharcoalSurface
import com.barber.salon.ui.theme.CharcoalSurfaceVariant
import com.barber.salon.ui.theme.GoldPrimary
import com.barber.salon.ui.theme.StatusConfirmed
import com.barber.salon.ui.theme.StatusPending
import com.barber.salon.ui.theme.TextPrimary
import com.barber.salon.ui.theme.TextSecondary

/**
 * شاشة لوحة تحكم صاحب الصالون: مواعيد اليوم والمواعيد القادمة مع إحصائيات سريعة.
 */
@Composable
fun DashboardScreen(
    uiState: BookingUiState,
    onConfirm: (AppointmentEntity) -> Unit,
    onReject: (AppointmentEntity, reason: String?) -> Unit,
    onCancel: (AppointmentEntity, reason: String?) -> Unit,
    onSendWhatsApp: (AppointmentEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("مواعيد اليوم (${uiState.todayAppointments.size})", "المواعيد القادمة (${uiState.upcomingAppointments.size})")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CharcoalBackground)
            .padding(16.dp)
    ) {
        // بطاقات إحصائيات سريعة
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatsCard(
                title = "مواعيد اليوم",
                count = uiState.todayAppointments.size.toString(),
                modifier = Modifier.weight(1f),
                accentColor = GoldPrimary
            )
            StatsCard(
                title = "طلبات بالانتظار",
                count = uiState.pendingAppointments.size.toString(),
                modifier = Modifier.weight(1f),
                accentColor = StatusPending
            )
            StatsCard(
                title = "مؤكدة لاحقاً",
                count = uiState.upcomingAppointments.size.toString(),
                modifier = Modifier.weight(1f),
                accentColor = StatusConfirmed
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // شريط التبويب بين مواعيد اليوم والمواعيد القادمة
        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = CharcoalSurface,
            contentColor = GoldPrimary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                    color = GoldPrimary
                )
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTabIndex == index) GoldPrimary else TextSecondary
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = GoldPrimary)
            }
        } else {
            val displayList = if (selectedTabIndex == 0) uiState.todayAppointments else uiState.upcomingAppointments

            if (displayList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (selectedTabIndex == 0) "لا توجد مواعيد مسجلة لهذا اليوم حتى الآن" else "لا توجد مواعيد قادمة مجدولة",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(items = displayList, key = { it.id }) { appointment ->
                        AppointmentCard(
                            appointment = appointment,
                            onConfirm = onConfirm,
                            onReject = onReject,
                            onCancel = onCancel,
                            onSendWhatsApp = onSendWhatsApp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatsCard(
    title: String,
    count: String,
    modifier: Modifier = Modifier,
    accentColor: androidx.compose.ui.graphics.Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = count, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = accentColor)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = title, fontSize = 12.sp, color = TextSecondary, textAlign = TextAlign.Center)
        }
    }
}
