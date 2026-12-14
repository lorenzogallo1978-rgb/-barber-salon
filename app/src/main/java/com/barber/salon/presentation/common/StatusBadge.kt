package com.barber.salon.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barber.salon.data.model.AppointmentStatus
import com.barber.salon.ui.theme.StatusCancelled
import com.barber.salon.ui.theme.StatusConfirmed
import com.barber.salon.ui.theme.StatusPending
import com.barber.salon.ui.theme.StatusRejected

/**
 * شارة ملونة لتمثيل حالة الحجز بوضوح في واجهات صاحب الصالون.
 */
@Composable
fun StatusBadge(status: AppointmentStatus, modifier: Modifier = Modifier) {
    val (backgroundColor, textColor, label) = when (status) {
        AppointmentStatus.PENDING -> Triple(StatusPending.copy(alpha = 0.2f), StatusPending, "بانتظار التأكيد")
        AppointmentStatus.CONFIRMED -> Triple(StatusConfirmed.copy(alpha = 0.2f), StatusConfirmed, "مؤكد")
        AppointmentStatus.REJECTED -> Triple(StatusRejected.copy(alpha = 0.2f), StatusRejected, "مرفوض")
        AppointmentStatus.CANCELLED -> Triple(StatusCancelled.copy(alpha = 0.2f), Color.LightGray, "ملغى")
    }

    Box(
        modifier = modifier
            .background(color = backgroundColor, shape = RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelLarge
        )
    }
}
