package com.barber.salon.presentation.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barber.salon.data.local.entity.AppointmentEntity
import com.barber.salon.data.model.AppointmentStatus
import com.barber.salon.domain.util.DateTimeUtils
import com.barber.salon.ui.theme.CharcoalBackground
import com.barber.salon.ui.theme.CharcoalSurface
import com.barber.salon.ui.theme.GoldPrimary
import com.barber.salon.ui.theme.StatusConfirmed
import com.barber.salon.ui.theme.StatusRejected
import com.barber.salon.ui.theme.TextPrimary
import com.barber.salon.ui.theme.TextSecondary

/**
 * بطاقة عرض تفاصيل الحجز مع أزرار التحكم والربط المباشر.
 */
@Composable
fun AppointmentCard(
    appointment: AppointmentEntity,
    onConfirm: (AppointmentEntity) -> Unit,
    onReject: (AppointmentEntity, reason: String?) -> Unit,
    onCancel: (AppointmentEntity, reason: String?) -> Unit,
    onSendWhatsApp: ((AppointmentEntity) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showRejectDialog by remember { mutableStateOf(false) }
    var isCancelAction by remember { mutableStateOf(false) }

    if (showRejectDialog) {
        RejectReasonDialog(
            title = if (isCancelAction) "إلغاء الموعد" else "رفض طلب الحجز",
            onConfirm = { reason ->
                if (isCancelAction) {
                    onCancel(appointment, reason.ifBlank { null })
                } else {
                    onReject(appointment, reason.ifBlank { null })
                }
                showRejectDialog = false
            },
            onDismiss = { showRejectDialog = false }
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // الصف العلوي: الاسم والحالة
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = GoldPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = appointment.customerName,
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 18.sp),
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
                StatusBadge(status = appointment.status)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // الهاتف
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    tint = TextSecondary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = appointment.customerPhone,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // التاريخ والوقت
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = TextSecondary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = appointment.date.toString(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = GoldPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${DateTimeUtils.formatToDisplay(appointment.startTime)} - ${DateTimeUtils.formatToDisplay(appointment.endTime)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = GoldPrimary
                    )
                }
            }

            if (!appointment.notes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "ملاحظات: ${appointment.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // أزرار الإجراءات حسب الحالة
            when (appointment.status) {
                AppointmentStatus.PENDING -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onConfirm(appointment) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = StatusConfirmed),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = TextPrimary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تأكيد", color = TextPrimary)
                        }

                        OutlinedButton(
                            onClick = {
                                isCancelAction = false
                                showRejectDialog = true
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRejected),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = StatusRejected)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("رفض", color = StatusRejected)
                        }
                    }
                }

                AppointmentStatus.CONFIRMED -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (onSendWhatsApp != null) {
                            Button(
                                onClick = { onSendWhatsApp(appointment) },
                                modifier = Modifier.weight(1.2f),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("تأكيد واتساب", color = CharcoalBackground, fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                isCancelAction = true
                                showRejectDialog = true
                            },
                            modifier = Modifier.weight(0.8f),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRejected),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("إلغاء", color = StatusRejected)
                        }
                    }
                }

                AppointmentStatus.REJECTED, AppointmentStatus.CANCELLED -> {
                    // الحالة منتهية، لا توجد إجراءات إضافية
                }
            }
        }
    }
}
