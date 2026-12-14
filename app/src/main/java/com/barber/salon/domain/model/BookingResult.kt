package com.barber.salon.domain.model

import com.barber.salon.data.local.entity.AppointmentEntity

/**
 * النتيجة الناتجة عن أي عملية حجز أو تعديل حالة الموعد.
 */
sealed class BookingResult {
    data class Success(val appointment: AppointmentEntity) : BookingResult()
    data class SlotAlreadyBooked(val message: String = "هذا الموعد تم حجزه للتو من زبون آخر. يرجى اختيار موعد بديل.") : BookingResult()
    data class OutsideWorkingHours(val message: String = "الموعد المطلوب خارج ساعات العمل الرسمية لصالون صلاح.") : BookingResult()
    data class SlotInThePast(val message: String = "لا يمكن حجز موعد في وقت قد مضى.") : BookingResult()
    data class SalonClosed(val message: String = "الصالون مغلق في هذا اليوم.") : BookingResult()
    data class NetworkOrServerError(val message: String) : BookingResult()
}
