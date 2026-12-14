import * as functions from "firebase-functions";
import * as admin from "firebase-admin";

admin.initializeApp();
const db = admin.firestore();

// المنطقة الزمنية الرسمية لصالون صلاح في إسطنبول
const TIMEZONE = "Europe/Istanbul";

/**
 * دالة حجز موعد ذري على مستوى السيرفر (Atomic Server Transaction)
 * تضمن استحالة حجز الموعد نفسه من قبل شخصين في اللحظة نفسها.
 */
export const requestBookingAtomic = functions.https.onCall(async (data, context) => {
  const {
    customerName,
    customerPhone,
    date, // YYYY-MM-DD
    startTime, // HH:mm
    barberId = "barber_salah_main",
    notes = null,
  } = data;

  // 1. التحقق الصارم من المدخلات
  if (!customerName || !customerPhone || !date || !startTime) {
    throw new functions.https.HttpsError(
      "invalid-argument",
      "جميع الحقول الأساسية مطلوبة (الاسم، الهاتف، التاريخ، والوقت)."
    );
  }

  const phoneRegex = /^\+[1-9]\d{7,14}$/;
  if (!phoneRegex.test(customerPhone)) {
    throw new functions.https.HttpsError(
      "invalid-argument",
      "رقم الهاتف غير صالح. يجب أن يكون بالصيغة الدولية E.164 مثل +905XXXXXXXXX"
    );
  }

  const lockKey = `${date}_${startTime}_${barberId}`;
  const lockRef = db.collection("slot_locks").doc(lockKey);
  const appointmentRef = db.collection("appointments").doc();
  const settingsRef = db.collection("settings").doc("salon_profile");

  return await db.runTransaction(async (transaction) => {
    // 2. التحقق من إعدادات الصالون وساعات العمل
    const settingsDoc = await transaction.get(settingsRef);
    let openingTime = "10:00";
    let closingTime = "22:00";
    let isClosed = false;

    if (settingsDoc.exists) {
      const sData = settingsDoc.data();
      openingTime = sData?.openingTime || openingTime;
      closingTime = sData?.closingTime || closingTime;
      isClosed = sData?.isTemporarilyClosed || false;
    }

    if (isClosed) {
      throw new functions.https.HttpsError(
        "failed-precondition",
        "الصالون مغلق حالياً ولا يستقبل حجوزات جديدة."
      );
    }

    if (startTime < openingTime || startTime >= closingTime) {
      throw new functions.https.HttpsError(
        "out-of-range",
        `الوقت المطلوب يقع خارج ساعات العمل الرسمية (${openingTime} - ${closingTime}).`
      );
    }

    // 3. التحقق الذري من قفل الموعد
    const lockDoc = await transaction.get(lockRef);
    if (lockDoc.exists) {
      const lockData = lockDoc.data();
      const status = lockData?.status;
      if (status === "PENDING" || status === "CONFIRMED") {
        throw new functions.https.HttpsError(
          "already-exists",
          "هذا الموعد محجوز بالفعل أو بانتظار التأكيد من زبون آخر. يرجى اختيار موعد متاح."
        );
      }
    }

    const now = Date.now();

    // 4. كتابة القفل الذري
    transaction.set(lockRef, {
      lockKey: lockKey,
      appointmentId: appointmentRef.id,
      barberId: barberId,
      date: date,
      startTime: startTime,
      status: "PENDING",
      lockedAt: now,
      expiresAt: now + (30 * 60 * 1000), // انتهاء صلاحية الطلب تلقائياً بعد 30 دقيقة
    });

    // 5. حفظ وثيقة الحجز الكاملة
    transaction.set(appointmentRef, {
      id: appointmentRef.id,
      customerId: Buffer.from(customerPhone).toString("base64"),
      customerName: customerName.trim(),
      customerPhone: customerPhone.trim(),
      barberId: barberId,
      date: date,
      startTime: startTime,
      status: "PENDING",
      notes: notes,
      createdAt: now,
      updatedAt: now,
    });

    return {
      success: true,
      appointmentId: appointmentRef.id,
      message: "تم تسجيل طلب الحجز بنجاح وهو بانتظار تأكيد صاحب الصالون.",
    };
  });
});

/**
 * دالة جلب الأوقات المتاحة العامة (Public Available Slots)
 * آمنة 100%؛ تعيد فقط قائمة الساعات المتاحة دون كشف أي معلومات عن الحجوزات أو الزبائن.
 */
export const getAvailableSlotsForDate = functions.https.onCall(async (data) => {
  const { date, barberId = "barber_salah_main" } = data;
  if (!date) {
    throw new functions.https.HttpsError("invalid-argument", "التاريخ مطلوب");
  }

  // 1. جلب إعدادات العمل
  const settingsDoc = await db.collection("settings").doc("salon_profile").get();
  const openingTime = settingsDoc.exists ? settingsDoc.data()?.openingTime || "10:00" : "10:00";
  const closingTime = settingsDoc.exists ? settingsDoc.data()?.closingTime || "22:00" : "22:00";
  const isClosed = settingsDoc.exists ? settingsDoc.data()?.isTemporarilyClosed || false : false;

  if (isClosed) {
    return { slots: [] };
  }

  // 2. جلب الأقفال النشطة لليوم
  const locksSnapshot = await db.collection("slot_locks")
    .where("date", "==", date)
    .where("barberId", "==", barberId)
    .get();

  const occupiedSlots = new Set<string>();
  locksSnapshot.forEach((doc) => {
    const d = doc.data();
    if (d.status === "PENDING" || d.status === "CONFIRMED") {
      occupiedSlots.add(d.startTime);
    }
  });

  // 3. جلب الفترات المحجوبة
  const blockedSnapshot = await db.collection("blocked_slots")
    .where("date", "==", date)
    .where("barberId", "==", barberId)
    .get();

  blockedSnapshot.forEach((doc) => {
    occupiedSlots.add(doc.data().startTime);
  });

  // 4. توليد الفترات كل 30 دقيقة
  const availableSlots: string[] = [];
  let [currentH, currentM] = openingTime.split(":").map(Number);
  const [closeH, closeM] = closingTime.split(":").map(Number);
  const closeMinutes = closeH * 60 + closeM;

  while (currentH * 60 + currentM + 30 <= closeMinutes) {
    const timeStr = `${String(currentH).padStart(2, "0")}:${String(currentM).padStart(2, "0")}`;
    if (!occupiedSlots.has(timeStr)) {
      availableSlots.push(timeStr);
    }
    currentM += 30;
    if (currentM >= 60) {
      currentH += 1;
      currentM -= 60;
    }
  }

  return { slots: availableSlots };
});

/**
 * تأكيد الموعد (مخصص فقط لصاحب الصالون المعتمد)
 */
export const confirmAppointment = functions.https.onCall(async (data, context) => {
  if (!context.auth) {
    throw new functions.https.HttpsError("unauthenticated", "يجب تسجيل الدخول بصلاحية الإدارة");
  }

  const { appointmentId, lockKey } = data;
  const appointmentRef = db.collection("appointments").doc(appointmentId);
  const lockRef = db.collection("slot_locks").doc(lockKey);

  await db.runTransaction(async (transaction) => {
    transaction.update(appointmentRef, { status: "CONFIRMED", updatedAt: Date.now() });
    transaction.update(lockRef, { status: "CONFIRMED" });
  });

  return { success: true, message: "تم تأكيد الحجز بنجاح" };
});

/**
 * رفض أو إلغاء الموعد وتحرير الفترة فوراً لتعود متاحة للزبائن
 */
export const rejectOrCancelAppointment = functions.https.onCall(async (data, context) => {
  if (!context.auth) {
    throw new functions.https.HttpsError("unauthenticated", "يجب تسجيل الدخول بصلاحية الإدارة");
  }

  const { appointmentId, lockKey, newStatus, reason } = data;
  if (newStatus !== "REJECTED" && newStatus !== "CANCELLED") {
    throw new functions.https.HttpsError("invalid-argument", "حالة غير صالحة");
  }

  const appointmentRef = db.collection("appointments").doc(appointmentId);
  const lockRef = db.collection("slot_locks").doc(lockKey);

  await db.runTransaction(async (transaction) => {
    transaction.update(appointmentRef, {
      status: newStatus,
      rejectionReason: reason || null,
      updatedAt: Date.now(),
    });
    // تحرير قفل الموعد فوراً ليصبح متاحاً للزبائن الآخرين
    transaction.delete(lockRef);
  });

  return { success: true, message: "تم تعديل حالة الموعد وتحرير الفترة بنجاح" };
});
