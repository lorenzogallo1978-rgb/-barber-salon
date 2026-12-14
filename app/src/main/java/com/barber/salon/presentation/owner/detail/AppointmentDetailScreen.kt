package com.barber.salon.presentation.detail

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barber.salon.domain.model.Appointment
import com.barber.salon.domain.model.AppointmentStatus
import com.barber.salon.presentation.util.WhatsAppHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentDetailScreen(
    appointmentId: String,
    viewModel: AppointmentDetailViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(appointmentId) {
        viewModel.loadAppointment(appointmentId)
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "تفاصيل الموعد",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "رجوع"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                when (val state = uiState) {
                    is AppointmentDetailUiState.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    is AppointmentDetailUiState.Error -> {
                        Text(
                            text = state.message,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(16.dp)
                        )
                    }

                    is AppointmentDetailUiState.Success -> {
                        val appointment = state.appointment
                        AppointmentContent(
                            appointment = appointment,
                            onConfirm = { viewModel.updateStatus(appointment.id, AppointmentStatus.CONFIRMED) },
                            onReject = { viewModel.updateStatus(appointment.id, AppointmentStatus.REJECTED) },
                            onSendWhatsAppConfirmation = {
                                WhatsAppHelper.sendConfirmationMessage(
                                    context = context,
                                    clientName = appointment.clientName,
                                    clientPhone = appointment.clientPhone,
                                    date = appointment.date,
                                    timeSlot = appointment.timeSlot
                                )
                            },
                            onSendWhatsAppRejection = {
                                WhatsAppHelper.sendRejectionMessage(
                                    context = context,
                                    clientName = appointment.clientName,
                                    clientPhone = appointment.clientPhone,
                                    date = appointment.date,
                                    timeSlot = appointment.timeSlot
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppointmentContent(
    appointment: Appointment,
    onConfirm: () -> Unit,
    onReject: () -> Unit,
    onSendWhatsAppConfirmation: () -> Unit,
    onSendWhatsAppRejection: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // حالة الموعد الحالية
        StatusHeaderCard(status = appointment.status)

        // بيانات العميل والموعد
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "معلومات الحجز",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                DetailRow(icon = Icons.Default.Person, label = "اسم العميل", value = appointment.clientName)
                DetailRow(icon = Icons.Default.Phone, label = "رقم الهاتف", value = appointment.clientPhone)
                DetailRow(icon = Icons.Default.CalendarToday, label = "تاريخ الموعد", value = appointment.date)
                DetailRow(icon = Icons.Default.Schedule, label = "وقت الموعد", value = appointment.timeSlot)

                if (appointment.notes.isNotBlank()) {
                    DetailRow(icon = Icons.Default.Notes, label = "ملاحظات العميل", value = appointment.notes)
                }
            }
        }

        // أزرار التحكم والإجراءات
        ActionButtonsSection(
            status = appointment.status,
            onConfirm = onConfirm,
            onReject = onReject,
            onSendWhatsAppConfirmation = onSendWhatsAppConfirmation,
            onSendWhatsAppRejection = onSendWhatsAppRejection
        )
    }
}

@Composable
private fun StatusHeaderCard(status: AppointmentStatus) {
    val (statusText, statusBg, statusColor) = when (status) {
        AppointmentStatus.PENDING -> Triple("بانتظار موافقتك", Color(0xFFFFF7ED), Color(0xFFEA580C))
        AppointmentStatus.CONFIRMED -> Triple("موعد مؤكد", Color(0xFFECFDF5), Color(0xFF059669))
        AppointmentStatus.REJECTED -> Triple("موعد مرفوض", Color(0xFFFEF2F2), Color(0xFFDC2626))
        AppointmentStatus.CANCELLED -> Triple("ملغي من العميل", Color(0xFFF1F5F9), Color(0xFF64748B))
        AppointmentStatus.BLOCKED -> Triple("وقت محجوب", Color(0xFFEDE9FE), Color(0xFF7C3AED))
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = statusBg
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "حالة الطلب:",
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = Color(0xFF334155)
            )
            Text(
                text = statusText,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = statusColor
            )
        }
    }
}

@Composable
private fun DetailRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ActionButtonsSection(
    status: AppointmentStatus,
    onConfirm: () -> Unit,
    onReject: () -> Unit,
    onSendWhatsAppConfirmation: () -> Unit,
    onSendWhatsAppRejection: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // زر فتح واتساب لإرسال رسالة التأكيد
        Button(
            onClick = onSendWhatsAppConfirmation,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Send,
                contentDescription = null,
                tint = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "إرسال تأكيد الحجز عبر واتساب",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 15.sp
            )
        }

        // أزرار القبول والرفض في حال كان الموعد معلقاً
        if (status == AppointmentStatus.PENDING) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onConfirm,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669))
                ) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("قبول الموعد", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onReject,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626))
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("رفض الطلب", fontWeight = FontWeight.Bold)
                }
            }
        }

        // إمكانية إرسال اعتذار عبر واتساب إذا تم الرفض
        if (status == AppointmentStatus.REJECTED) {
            OutlinedButton(
                onClick = onSendWhatsAppRejection,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("إرسال رسالة اعتذار للعميل عبر واتساب", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
