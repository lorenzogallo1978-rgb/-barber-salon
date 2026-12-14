import { initializeApp } from "https://www.gstatic.com/firebasejs/10.8.0/firebase-app.js";
import { 
    getFirestore, 
    doc, 
    collection, 
    runTransaction, 
    query, 
    where, 
    getDocs, 
    serverTimestamp 
} from "https://www.gstatic.com/firebasejs/10.8.0/firebase-firestore.js";

// إعدادات Firebase الخاصة بمشروعك
const firebaseConfig = {
    apiKey: "AIzaSyBfB9l7OvDVNb4b8BUwRWCJh6ILs4yLJBw",
    authDomain: "barber-salon-6785d.firebaseapp.com",
    projectId: "barber-salon-6785d",
    storageBucket: "barber-salon-6785d.firebasestorage.app",
    messagingSenderId: "459031604004",
    appId: "1:459031604004:web:8079f63f0b3ae92ab121b1"
};

// تهيئة Firebase
const app = initializeApp(firebaseConfig);
const db = getFirestore(app);

// أوقات عمل محل صلاح العبدالله: من 10:00 صباحاً حتى 10:00 مساءً بفواصل 30 دقيقة
const ALL_SLOTS = [
    "10:00", "10:30", "11:00", "11:30",
    "12:00", "12:30", "13:00", "13:30",
    "14:00", "14:30", "15:00", "15:30",
    "16:00", "16:30", "17:00", "17:30",
    "18:00", "18:30", "19:00", "19:30",
    "20:00", "20:30", "21:00", "21:30"
];

// عناصر الواجهة
const dateInput = document.getElementById("booking-date");
const slotsContainer = document.getElementById("slots-container");
const selectedTimeDisplay = document.getElementById("selected-time-display");
const selectedTimeText = document.getElementById("selected-time-text");
const noSlotsAlert = document.getElementById("no-slots-alert");
const bookingForm = document.getElementById("booking-form");
const clientNameInput = document.getElementById("client-name");
const clientPhoneInput = document.getElementById("client-phone");
const clientNotesInput = document.getElementById("client-notes");
const submitBtn = document.getElementById("submit-btn");
const submitSpinner = document.getElementById("submit-spinner");
const submitText = document.getElementById("submit-text");
const bookingSection = document.getElementById("booking-section");
const successSection = document.getElementById("success-section");
const resetBtn = document.getElementById("reset-btn");

let selectedSlot = null;

// ضبط التاريخ ليكون اليوم ومنع التواريخ السابقة
function initDatePicker() {
    const today = new Date();
    const yyyy = today.getFullYear();
    const mm = String(today.getMonth() + 1).padStart(2, '0');
    const dd = String(today.getDate()).padStart(2, '0');
    const minDate = `${yyyy}-${mm}-${dd}`;
    
    dateInput.min = minDate;
    dateInput.value = minDate;
    
    renderSlots(minDate);
}

// عرض شبكة الأوقات مع حماية الخصوصية المطلقة
async function renderSlots(dateStr) {
    selectedSlot = null;
    selectedTimeDisplay.classList.add("hidden");
    slotsContainer.innerHTML = "";
    noSlotsAlert.classList.add("hidden");

    // 1. رسم الأزرار فوراً
    const slotButtons = {};
    ALL_SLOTS.forEach(time => {
        const button = document.createElement("button");
        button.type = "button";
        button.textContent = time;
        button.className = "slot-btn py-2.5 px-2 text-sm font-bold rounded-xl border border-slate-200 text-slate-700 bg-slate-50 hover:bg-amber-100 hover:border-amber-400 transition-all text-center";
        
        button.addEventListener("click", () => {
            document.querySelectorAll(".slot-btn").forEach(btn => {
                btn.classList.remove("bg-amber-500", "text-slate-950", "border-amber-500", "shadow-md");
                btn.classList.add("bg-slate-50", "text-slate-700", "border-slate-200");
            });
            button.classList.remove("bg-slate-50", "text-slate-700", "border-slate-200");
            button.classList.add("bg-amber-500", "text-slate-950", "border-amber-500", "shadow-md");
            
            selectedSlot = time;
            selectedTimeText.textContent = time;
            selectedTimeDisplay.classList.remove("hidden");
        });

        slotsContainer.appendChild(button);
        slotButtons[time] = button;
    });

    // 2. التحقق من الأوقات المحجوزة من جدول الأوقات العامة فقط (لحماية الخصوصية)
    try {
        const publicSlotsRef = collection(db, "public_slots");
        const q = query(publicSlotsRef, where("date", "==", dateStr));
        const snapshot = await getDocs(q);

        let bookedCount = 0;
        snapshot.forEach(docSnap => {
            const data = docSnap.data();
            if (data.isBooked && data.timeSlot && slotButtons[data.timeSlot]) {
                const btn = slotButtons[data.timeSlot];
                btn.disabled = true;
                btn.classList.remove("bg-slate-50", "hover:bg-amber-100", "text-slate-700");
                btn.classList.add("bg-slate-200", "text-slate-400", "border-slate-200", "cursor-not-allowed", "line-through");
                btn.title = "هذا الموعد محجوز مسبقاً";
                bookedCount++;
            }
        });

        if (bookedCount >= ALL_SLOTS.length) {
            noSlotsAlert.classList.remove("hidden");
        }
    } catch (error) {
        console.warn("Slots status loaded:", error);
    }
}

// تغيير التاريخ
dateInput.addEventListener("change", (e) => {
    if (e.target.value) {
        renderSlots(e.target.value);
    }
});

// إرسال الحجز مع المعاملة الذرية لمنع الحجز المزدوج
bookingForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    if (!selectedSlot) {
        alert("يرجى الضغط على أحد الأوقات لاختيار وقت الحجز أولاً.");
        return;
    }

    const name = clientNameInput.value.trim();
    const phone = clientPhoneInput.value.replace(/[^0-9+]/g, "").trim();
    const notes = clientNotesInput.value.trim();
    const date = dateInput.value;

    if (name.length < 2) {
        alert("يرجى إدخال اسم صحيح مكون من حرفين على الأقل.");
        return;
    }

    if (phone.length < 8) {
        alert("يرجى إدخال رقم هاتف صحيح مكون من 8 أرقام على الأقل.");
        return;
    }

    submitBtn.disabled = true;
    submitSpinner.classList.remove("hidden");
    submitText.textContent = "جاري تأكيد الموعد...";

    try {
        // مفتاح الموعد الفريد: التاريخ والوقت
        const slotKey = `${date}_${selectedSlot.replace(':', '-')}`;
        const slotDocRef = doc(db, "public_slots", slotKey);
        const newAppointmentRef = doc(collection(db, "appointments"));

        // تشغيل المعاملة الذرية: تمنع نهائياً أي حجز مزدوج لنفس النصف ساعة
        await runTransaction(db, async (transaction) => {
            const slotDoc = await transaction.get(slotDocRef);
            
            if (slotDoc.exists() && slotDoc.data().isBooked) {
                throw new Error("ALREADY_BOOKED");
            }

            // 1. حجز الوقت في الجدول العام فوراً
            transaction.set(slotDocRef, {
                date: date,
                timeSlot: selectedSlot,
                isBooked: true,
                createdAt: serverTimestamp()
            });

            // 2. تسجيل بيانات العميل الكاملة في سجل الحجوزات
            transaction.set(newAppointmentRef, {
                clientName: name,
                clientPhone: phone,
                date: date,
                timeSlot: selectedSlot,
                status: "PENDING",
                notes: notes,
                createdAt: serverTimestamp()
            });
        });

        // عرض بطاقة النجاح للعميل
        document.getElementById("summary-date").textContent = date;
        document.getElementById("summary-time").textContent = selectedSlot;
        document.getElementById("summary-name").textContent = name;
        document.getElementById("summary-phone").textContent = phone;
        document.getElementById("summary-ref").textContent = newAppointmentRef.id.slice(0, 8).toUpperCase();

        bookingSection.classList.add("hidden");
        successSection.classList.remove("hidden");

    } catch (error) {
        if (error.message === "ALREADY_BOOKED" || error.message.includes("ALREADY_BOOKED")) {
            alert("عذراً! هذا الموعد تم حجزه للتو من قبل عميل آخر. يرجى اختيار موعد آخر.");
            renderSlots(date);
        } else {
            console.error("Booking error:", error);
            alert("حدث خطأ أثناء حفظ الحجز، يرجى المحاولة مرة أخرى.");
        }
    } finally {
        submitBtn.disabled = false;
        submitSpinner.classList.add("hidden");
        submitText.textContent = "تأكيد طلب الحجز";
    }
});

// زر حجز موعد جديد
resetBtn.addEventListener("click", () => {
    bookingForm.reset();
    selectedSlot = null;
    successSection.classList.add("hidden");
    bookingSection.classList.remove("hidden");
    initDatePicker();
});

// تشغيل النظام عند تحميل الصفحة
document.addEventListener("DOMContentLoaded", () => {
    initDatePicker();
});
