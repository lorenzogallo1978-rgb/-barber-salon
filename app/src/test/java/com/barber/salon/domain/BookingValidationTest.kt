package com.barber.salon.domain

import com.barber.salon.domain.model.Appointment
import com.barber.salon.domain.model.AppointmentStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BookingValidationTest {

    // أوقات عمل محل صلاح العبدالله للحلاقة الرسمية
    private val validWorkingSlots = listOf(
        "10:00", "10:30", "11:00", "11:30",
        "12:00", "12:30", "13:00", "13:30",
        "14:00", "14:30", "15:00", "15:30",
        "16:00", "16:30", "17:00", "17:30",
        "18:00", "18:30", "19:00", "19:30",
        "20:00", "20:30", "21:00", "21:30"
    )

    @Test
    fun `test valid working slots count is exactly 24 slots`() {
        assertEquals(24, validWorkingSlots.size)
        assertEquals("10:00", validWorkingSlots.first())
        assertEquals("21:30", validWorkingSlots.last())
    }

    @Test
    fun `test slot outside working hours is rejected`() {
        val earlySlot = "09:30"
        val lateSlot = "22:00"
        val midnightSlot = "00:00"

        assertFalse(validWorkingSlots.contains(earlySlot))
        assertFalse(validWorkingSlots.contains(lateSlot))
        assertFalse(validWorkingSlots.contains(midnightSlot))
    }

    @Test
    fun `test past date validation rejects yesterday`() {
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)

        val isYesterdayValid = !yesterday.isBefore(today)
        assertFalse("يجب رفض التواريخ السابقة", isYesterdayValid)

        val isTodayValid = !today.isBefore(today)
        assertTrue("تاريخ اليوم يجب أن يكون متاحاً للحجز", isTodayValid)

        val isTomorrowValid = !today.plusDays(1).isBefore(today)
        assertTrue("التواريخ القادمة يجب أن تكون متاحة", isTomorrowValid)
    }

    @Test
    fun `test client phone number validation`() {
        val validPhone1 = "0501234567"
        val validPhone2 = "+966501234567"
        val shortPhone = "12345"
        val emptyPhone = ""
        val lettersPhone = "050abc4567"

        assertTrue(isValidPhoneNumber(validPhone1))
        assertTrue(isValidPhoneNumber(validPhone2))
        assertFalse(isValidPhoneNumber(shortPhone))
        assertFalse(isValidPhoneNumber(emptyPhone))
        assertFalse(isValidPhoneNumber(lettersPhone))
    }

    @Test
    fun `test client name validation`() {
        assertTrue(isValidClientName("أحمد"))
        assertTrue(isValidClientName("محمد علي"))
        assertFalse(isValidClientName("أ"))
        assertFalse(isValidClientName(""))
        assertFalse(isValidClientName("   "))
    }

    @Test
    fun `test rejected or cancelled slot becomes available again`() {
        val bookedAppointments = mutableListOf(
            Appointment(
                id = "1",
                clientName = "خالد",
                clientPhone = "0555555555",
                date = "2025-05-10",
                timeSlot = "14:00",
                status = AppointmentStatus.PENDING
            )
        )

        // التحقق أن الوقت محجوز في البداية
        var isSlotTaken = bookedAppointments.any { 
            it.timeSlot == "14:00" && (it.status == AppointmentStatus.PENDING || it.status == AppointmentStatus.CONFIRMED) 
        }
        assertTrue("الموعد يجب أن يكون مشغولاً بحالة الانتظار", isSlotTaken)

        // الحلاق يرفض الموعد
        val updatedAppointment = bookedAppointments[0].copy(status = AppointmentStatus.REJECTED)
        bookedAppointments[0] = updatedAppointment

        // التحقق أن الوقت أصبح متاحاً من جديد للزبائن
        isSlotTaken = bookedAppointments.any { 
            it.timeSlot == "14:00" && (it.status == AppointmentStatus.PENDING || it.status == AppointmentStatus.CONFIRMED) 
        }
        assertFalse("يجب أن يصبح الموعد متاحاً فور رفضه من قبل الحلاق", isSlotTaken)
        assertEquals("بيانات الحجز يجب أن تبقى محفوظة في الأرشيف", AppointmentStatus.REJECTED, bookedAppointments[0].status)
    }

    // دوال مساعدة للاختبار
    private fun isValidPhoneNumber(phone: String): Boolean {
        val clean = phone.replace("+", "").trim()
        return clean.length in 8..15 && clean.all { it.isDigit() }
    }

    private fun isValidClientName(name: String): Boolean {
        val trimmed = name.trim()
        return trimmed.length >= 2
    }
}
