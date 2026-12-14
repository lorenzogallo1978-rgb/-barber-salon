package com.barber.salon.data.remote

import com.barber.salon.domain.model.Appointment
import com.barber.salon.domain.model.AppointmentStatus
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreService(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val appointmentsCollection = firestore.collection("appointments")
    private val publicSlotsCollection = firestore.collection("public_slots")

    /**
     * الاستماع اللحظي لكافة المواعيد لتحديث شاشة الحلاق فوراً
     */
    fun observeAppointments(): Flow<List<Appointment>> = callbackFlow {
        val listenerRegistration = appointmentsCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }

            if (snapshot != null) {
                val appointments = snapshot.documents.mapNotNull { doc ->
                    val clientName = doc.getString("clientName") ?: return@mapNotNull null
                    val clientPhone = doc.getString("clientPhone") ?: return@mapNotNull null
                    val date = doc.getString("date") ?: return@mapNotNull null
                    val timeSlot = doc.getString("timeSlot") ?: return@mapNotNull null
                    val statusStr = doc.getString("status") ?: AppointmentStatus.PENDING.name
                    val status = try {
                        AppointmentStatus.valueOf(statusStr)
                    } catch (e: Exception) {
                        AppointmentStatus.PENDING
                    }
                    val notes = doc.getString("notes") ?: ""

                    Appointment(
                        id = doc.id,
                        clientName = clientName,
                        clientPhone = clientPhone,
                        date = date,
                        timeSlot = timeSlot,
                        status = status,
                        notes = notes
                    )
                }
                trySend(appointments)
            }
        }

        awaitClose {
            listenerRegistration.remove()
        }
    }

    /**
     * تحديث حالة الموعد مع تحرير الوقت تلقائياً للزبائن في حال الرفض أو الإلغاء
     * مع الاحتفاظ التام بسجل الحجز في الأرشيف دون حذفه
     */
    suspend fun updateAppointmentStatus(appointmentId: String, status: AppointmentStatus): Result<Unit> = runCatching {
        val docRef = appointmentsCollection.document(appointmentId)
        val snapshot = docRef.get().await()

        val date = snapshot.getString("date") ?: ""
        val timeSlot = snapshot.getString("timeSlot") ?: ""

        // 1. تحديث حالة الموعد في سجل الحجوزات
        docRef.update("status", status.name).await()

        // 2. تحديث جدول الأوقات العام لحماية المزامنة الفورية
        if (date.isNotBlank() && timeSlot.isNotBlank()) {
            val slotKey = "${date}_${timeSlot.replace(':', '-')}"
            val slotDocRef = publicSlotsCollection.document(slotKey)

            when (status) {
                // في حال الرفض أو الإلغاء: يُعاد فتح الوقت فوراً لأي زبون آخر
                AppointmentStatus.REJECTED, AppointmentStatus.CANCELLED -> {
                    val updateData = mapOf(
                        "date" to date,
                        "timeSlot" to timeSlot,
                        "isBooked" to false
                    )
                    slotDocRef.set(updateData, SetOptions.merge()).await()
                }

                // في حال التأكيد أو التعليق أو الحجب: يظل الوقت محجوزاً
                AppointmentStatus.CONFIRMED, AppointmentStatus.PENDING, AppointmentStatus.BLOCKED -> {
                    val updateData = mapOf(
                        "date" to date,
                        "timeSlot" to timeSlot,
                        "isBooked" to true
                    )
                    slotDocRef.set(updateData, SetOptions.merge()).await()
                }
            }
        }
    }

    /**
     * حجب موعد محدد يدوياً من قبل الحلاق
     */
    suspend fun blockSlot(date: String, timeSlot: String): Result<Unit> = runCatching {
        val slotKey = "${date}_${timeSlot.replace(':', '-')}"
        val slotDocRef = publicSlotsCollection.document(slotKey)

        val blockData = mapOf(
            "date" to date,
            "timeSlot" to timeSlot,
            "isBooked" to true
        )
        slotDocRef.set(blockData, SetOptions.merge()).await()

        // تسجيل الحجب في المواعيد أيضاً
        val blockAppointment = mapOf(
            "clientName" to "محجوب من الحلاق",
            "clientPhone" to "-",
            "date" to date,
            "timeSlot" to timeSlot,
            "status" to AppointmentStatus.BLOCKED.name,
            "notes" to "تم إغلاق هذا الوقت يدوياً"
        )
        appointmentsCollection.add(blockAppointment).await()
    }
}
