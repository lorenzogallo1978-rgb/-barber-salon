package com.barber.salon.presentation.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.barber.salon.MainActivity

object NotificationHelper {

    const val CHANNEL_ID = "barber_appointments_channel"
    private const val CHANNEL_NAME = "حجوزات محل صلاح العبدالله"
    private const val CHANNEL_DESC = "تنبيهات فورية عند وصول طلبات حجز جديدة"

    /**
     * إنشاء قناة الإشعارات (مطلوبة لإصدارات أندرويد 8.0 فما فوق)
     */
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESC
                enableVibration(true)
                enableLights(true)
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * إظهار إشعار فوري بوجود طلب حجز جديد
     */
    fun showNewBookingNotification(
        context: Context,
        notificationId: Int,
        clientName: String,
        date: String,
        timeSlot: String
    ) {
        // التحقق من صلاحية الإشعارات لأندرويد 13 فما فوق
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        }

        // عند الضغط على الإشعار يفتح التطبيق
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("🔔 حجز جديد: $clientName")
            .setContentText("طلب حجز موعد يوم $date الساعة $timeSlot")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "قام العميل $clientName بطلب حجز جديد في محل صلاح العبدالله للحلاقة.\nالتاريخ: $date\nالساعة: $timeSlot\nاضغط للاطلاع على التفاصيل والرد عبر واتساب."
                )
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        } catch (e: SecurityException) {
            // يتم تجاهله بأمان في حال عدم منح الصلاحية
        }
    }
}
