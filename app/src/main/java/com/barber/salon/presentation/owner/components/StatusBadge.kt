package com.barber.salon.presentation.owner.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barber.salon.domain.model.AppointmentStatus

@Composable
fun StatusBadge(
    status: AppointmentStatus,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, textColor, label) = when (status) {
        AppointmentStatus.PENDING -> Triple(
            Color(0xFFFFF3CD),
            Color(0xFF856404),
            "بانتظار التأكيد"
        )
        AppointmentStatus.CONFIRMED -> Triple(
            Color(0xFFD4EDDA),
            Color(0xFF155724),
            "مؤكد"
        )
        AppointmentStatus.REJECTED -> Triple(
            Color(0xFFF8D7DA),
            Color(0xFF721C24),
            "مرفوض"
        )
        AppointmentStatus.CANCELLED -> Triple(
            Color(0xFFE2E3E5),
            Color(0xFF383D41),
            "ملغى"
        )
        AppointmentStatus.BLOCKED -> Triple(
            Color(0xFFD1ECF1),
            Color(0xFF0C5460),
            "محجوب"
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
