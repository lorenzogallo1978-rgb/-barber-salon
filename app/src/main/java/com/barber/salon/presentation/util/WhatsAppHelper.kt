package com.barber.salon.presentation.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object WhatsAppHelper {

    /**
     * فتح محادثة واتساب مع العميل وتجهيز رسالة التأكيد
     */
    fun sendConfirmationMessage(
        context: Context,
        clientName: String,
        clientPhone: String,
        date: String,
        timeSlot: String
    ) {
        // تنظيف رقم الهاتف من المسافات وعلامة الزائد والأقواس
        val cleanPhone = sanitizePhoneNumber(clientPhone)

        if (cleanPhone.isBlank()) {
            Toast.makeText(context, "رقم الهاتف غير صالح للإرسال عبر واتساب", Toast.LENGTH_SHORT).show()
            return
        }

        // نص رسالة التأكيد الرسمية لمحل صلاح العبدالله للحلاقة
        val messageText = """
            مرحباً بك أخي $clientName،
            تم تأكيد موعدك بنجاح في محل صلاح العبدالله للحلاقة ✂️
            
            📅 التاريخ: $date
            ⏰ الوقت: $timeSlot
            
            ننتظر تشريفك لنا في الموعد المحدد، أهلاً وسهلاً بك!
        """.trimIndent()

        try {
            val encodedMessage = URLEncoder.encode(messageText, StandardCharsets.UTF_8.toString())
            // الرابط القياسي الموصى به رسمياً من واتساب
            val waUri = Uri.parse("https://wa.me/$cleanPhone?text=$encodedMessage")
            
            val intent = Intent(Intent.ACTION_VIEW, waUri).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)

        } catch (e: ActivityNotFoundException) {
            // خطة بديلة: إذا لم يتم العثور على تطبيق متصفح أو واتساب، نفتح قائمة المشاركة العادية
            openGenericShare(context, messageText)
        } catch (e: Exception) {
            Toast.makeText(context, "تعذر فتح واتساب: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * فتح محادثة واتساب لتنبيه العميل بالاعتذار عن الموعد
     */
    fun sendRejectionMessage(
        context: Context,
        clientName: String,
        clientPhone: String,
        date: String,
        timeSlot: String
    ) {
        val cleanPhone = sanitizePhoneNumber(clientPhone)

        if (cleanPhone.isBlank()) {
            Toast.makeText(context, "رقم الهاتف غير صالح للإرسال", Toast.LENGTH_SHORT).show()
            return
        }

        val messageText = """
            مرحباً بك أخي $clientName،
            نعتذر منك بخصوص طلب الحجز في محل صلاح العبدالله للحلاقة ليوم $date الساعة $timeSlot، نأسف لعدم إمكانية استقبال هذا الموعد نظراً لامتلاء الجدول.
            
            يمكنك اختيار موعد آخر مناسب عبر رابط الحجز. شكراً لتفهمك!
        """.trimIndent()

        try {
            val encodedMessage = URLEncoder.encode(messageText, StandardCharsets.UTF_8.toString())
            val waUri = Uri.parse("https://wa.me/$cleanPhone?text=$encodedMessage")
            
            val intent = Intent(Intent.ACTION_VIEW, waUri).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            openGenericShare(context, messageText)
        }
    }

    /**
     * إزالة أي رموز غير رقمية من الهاتف
     */
    private fun sanitizePhoneNumber(phone: String): String {
        return phone.replace(Regex("[^0-9]"), "")
    }

    /**
     * مشاركة النص عبر التطبيقات المتاحة كخطة بديلة (Fallback)
     */
    private fun openGenericShare(context: Context, message: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val chooser = Intent.createChooser(shareIntent, "مشاركة تفاصيل الموعد عبر تطبيق آخر")
        chooser.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(chooser)
    }
}
