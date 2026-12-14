import { initializeApp } from "https://www.gstatic.com/firebasejs/10.8.0/firebase-app.js";
import { 
    getFirestore, 
    collection, 
    addDoc, 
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

// تهيئة تطبيق Firebase وقاعدة البيانات
const app = initializeApp(firebaseConfig);
const db = getFirestore(app);

// أوقات عمل محل صلاح العبدالله: من 10:00 صباحاً إلى 10:00 مساءً بفواصل 30 دقيقة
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

// ضبط التاريخ ليكون اليوم كحد أدنى وعرض المواعيد فوراً
function initDatePicker() {
    const today = new Date();
    const yyyy = today.getFullYear();
    const mm = String(today.getMonth() + 1).padStart(2, '0');
    const dd = String(today.getDate()).padStart(2, '0');
    const minDate = `${yyyy}-${mm}-${dd}`;
    
    dateInput.min = minDate;
    dateInput.value = minDate;
    
    // عرض الأوقات فوراً دون انتظار أي شبكة
    renderSlots(minDate);
}

// عرض شبكة الأوقات مع التحقق من المحجوز منها
async function renderSlots(dateStr) {
    selectedSlot = null;
    selectedTimeDisplay.classList.add("hidden");
    slotsContainer.innerHTML = "";
    noSlotsAlert.classList.add("hidden");

    // 1. رسم جميع الأزرار فوراً لتكون ظاهرة أمام العميل
    const slotButtons = {};
    ALL_SLOTS.forEach(time => {
        const button = document.createElement("button");
        button.type = "button";
        button.textContent = time;
        button.className = "slot-btn py-2.5 px-2 text-sm font-bold rounded-xl border border-slate-200 text-slate-700 bg-slate-50 hover:bg-amber-100 hover:border-amber-400 transition-all text-center";
        
        button.addEventListener("click", () => {
            // إزالة التحديد عن أي زر آخر
            document.querySelectorAll(".slot-btn").forEach(btn => {
                btn.classList.remove("bg-amber-500", "text-slate-950", "border-amber-500", "shadow-md");
                btn.classList.add("bg-slate-50", "text-slate-700", "border-slate-200");
            });
            // تحديد الزر الحالي
            button.classList.remove("bg-slate-50", "text-slate-700", "border-slate-200");
            button.classList.add("bg-amber-500", "text-slate-950", "border-amber-500", "shadow-md");
            
            selectedSlot = time;
            selectedTimeText.textContent = time;
            selectedTimeDisplay.classList.remove("hidden");
        });

        slotsContainer.appendChild(button);
        slotButtons[time] = button;
    });

    // 2. فحص الحجوزات الموجودة في قاعدة البيانات لتعطيل المحجوز منها
    try {
        const appointmentsRef = collection(db, "appointments");
        // استعلام بسيط لا يحتاج إلى فهارس مركبة ليعمل 100% بدون أخطاء
        const q = query(appointmentsRef, where("date", "==", dateStr));
        const snapshot = await getDocs(q);

        let bookedCount = 0;
        snapshot.forEach(doc => {
            const data = doc.data();
            const status = data.status || "";
            // إذا كان الموعد معلق أو مؤكد أو محظور فهو غير متاح
            if (["PENDING", "CONFIRMED", "BLOCKED"].includes(status)) {
                if (data.timeSlot && slotButtons[data.timeSlot]) {
                    const btn = slotButtons[data.timeSlot];
                    btn.disabled = true;
                    btn.classList.remove("bg-slate-50", "hover:bg-amber-100", "text-slate-700");
                    btn.classList.add("bg-slate-200", "text-slate-400", "border-slate-200", "cursor-not-allowed", "line-through");
                    btn.title = "هذا الموعد محجوز مسبقاً";
                    bookedCount++;
                }
            }
        });

        if (bookedCount >= ALL_SLOTS.length) {
            noSlotsAlert.classList.remove("hidden");
        }
    } catch (error) {
        console.warn("Firestore query notice (slots still available for selection):", error);
    }
}

// تغيير التاريخ
dateInput.addEventListener("change", (e) => {
    if (e.target.value) {
        renderSlots(e.target.value);
    }
});

// إرسال الحجز
bookingForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    if (!selectedSlot) {
        alert("يرجى الضغط على أحد الأوقات لاختيار وقت الحجز أولاً.");
        return;
    }

    const name = clientNameInput.value.trim();
    const phone = clientPhoneInput.value.trim();
    const notes = clientNotesInput.value.trim();
    const date = dateInput.value;

    if (!name || !phone) {
        alert("يرجى كتابة الاسم ورقم الهاتف.");
        return;
    }

    // تفعيل حالة التحميل للزر
    submitBtn.disabled = true;
    submitSpinner.classList.remove("hidden");
    submitText.textContent = "جاري تأكيد الحجز...";

    try {
        const appointmentsRef = collection(db, "appointments");

        // إرسال بيانات الحجز كطلب معلق PENDING
        const docRef = await addDoc(appointmentsRef, {
            clientName: name,
            clientPhone: phone,
            date: date,
            timeSlot: selectedSlot,
            status: "PENDING",
            notes: notes,
            createdAt: serverTimestamp()
        });

        // عرض بطاقة التأكيد للعميل
        document.getElementById("summary-date").textContent = date;
        document.getElementById("summary-time").textContent = selectedSlot;
        document.getElementById("summary-name").textContent = name;
        document.getElementById("summary-phone").textContent = phone;
        document.getElementById("summary-ref").textContent = docRef.id.slice(0, 8).toUpperCase();

        bookingSection.classList.add("hidden");
        successSection.classList.remove("hidden");

    } catch (error) {
        console.error("Booking error:", error);
        alert("حدث خطأ أثناء حفظ الحجز: تأكد من تفعيل قواعد الأمان (Rules) بالضغط على Publish في Firebase.");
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

// تشغيل النظام عند فتح الصفحة
document.addEventListener("DOMContentLoaded", () => {
    initDatePicker();
});
