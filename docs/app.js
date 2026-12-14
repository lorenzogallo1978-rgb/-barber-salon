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

// المواعيد المتاحة للصالون: من 10:00 صباحاً إلى 10:00 مساءً بفواصل 30 دقيقة
const ALL_SLOTS = [
    "10:00", "10:30", "11:00", "11:30",
    "12:00", "12:30", "13:00", "13:30",
    "14:00", "14:30", "15:00", "15:30",
    "16:00", "16:30", "17:00", "17:30",
    "18:00", "18:30", "19:00", "19:30",
    "20:00", "20:30", "21:00", "21:30"
];

// عناصر واجهة المستخدم
const dateInput = document.getElementById("booking-date");
const slotsContainer = document.getElementById("slots-container");
const slotsLoading = document.getElementById("slots-loading");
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

// ضبط أدنى تاريخ للاختيار ليكون اليوم
function initDatePicker() {
    const today = new Date();
    const yyyy = today.getFullYear();
    const mm = String(today.getMonth() + 1).padStart(2, '0');
    const dd = String(today.getDate()).padStart(2, '0');
    const minDate = `${yyyy}-${mm}-${dd}`;
    
    dateInput.min = minDate;
    dateInput.value = minDate;
    loadSlotsForDate(minDate);
}

// جلب المواعيد المحجوزة لتاريخ معين وعرض المتاح
async function loadSlotsForDate(dateStr) {
    selectedSlot = null;
    slotsContainer.innerHTML = "";
    slotsLoading.classList.remove("hidden");
    noSlotsAlert.classList.add("hidden");

    try {
        const appointmentsRef = collection(db, "appointments");
        // جلب الحجوزات النشطة التي تحجز الوقت
        const q = query(
            appointmentsRef, 
            where("date", "==", dateStr),
            where("status", "in", ["PENDING", "CONFIRMED", "BLOCKED"])
        );
        
        const snapshot = await getDocs(q);
        const bookedSlots = new Set();
        snapshot.forEach(doc => {
            const data = doc.data();
            if (data.timeSlot) {
                bookedSlots.add(data.timeSlot);
            }
        });

        slotsLoading.classList.add("hidden");

        let availableCount = 0;
        ALL_SLOTS.forEach(time => {
            const isBooked = bookedSlots.has(time);
            const button = document.createElement("button");
            button.type = "button";
            button.textContent = time;
            button.className = "slot-btn py-2 px-1 text-sm font-semibold rounded-lg border text-center transition-all duration-150";

            if (isBooked) {
                button.classList.add("disabled");
                button.disabled = true;
                button.title = "الموعد محجوز مسبقاً";
            } else {
                availableCount++;
                button.addEventListener("click", () => {
                    document.querySelectorAll(".slot-btn").forEach(btn => btn.classList.remove("selected"));
                    button.classList.add("selected");
                    selectedSlot = time;
                });
            }

            slotsContainer.appendChild(button);
        });

        if (availableCount === 0) {
            noSlotsAlert.classList.remove("hidden");
        }

    } catch (error) {
        console.error("Error loading slots:", error);
        slotsLoading.classList.add("hidden");
        alert("حدث خطأ أثناء تحميل الأوقات المتاحة، يرجى المحاولة مرة أخرى.");
    }
}

// تغيير التاريخ
dateInput.addEventListener("change", (e) => {
    if (e.target.value) {
        loadSlotsForDate(e.target.value);
    }
});

// إرسال الحجز
bookingForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    if (!selectedSlot) {
        alert("يرجى اختيار الوقت المناسب للحجز أولاً.");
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

    // تأكيد الحجز وإظهار مؤشر التحميل
    submitBtn.disabled = true;
    submitSpinner.classList.remove("hidden");
    submitText.textContent = "جاري إرسال الحجز...";

    try {
        // التحقق مرة أخرة لضمان عدم وجود حجز مزدوج
        const appointmentsRef = collection(db, "appointments");
        const conflictQuery = query(
            appointmentsRef,
            where("date", "==", date),
            where("timeSlot", "==", selectedSlot),
            where("status", "in", ["PENDING", "CONFIRMED", "BLOCKED"])
        );
        const conflictSnap = await getDocs(conflictQuery);

        if (!conflictSnap.empty) {
            alert("عذراً، هذا الموعد تم حجزه للتو من قبل عميل آخر. يرجى اختيار موعد آخر.");
            loadSlotsForDate(date);
            submitBtn.disabled = false;
            submitSpinner.classList.add("hidden");
            submitText.textContent = "تأكيد طلب الحجز";
            return;
        }

        // إنشاء الحجز بحالة معلقة PENDING
        const docRef = await addDoc(appointmentsRef, {
            clientName: name,
            clientPhone: phone,
            date: date,
            timeSlot: selectedSlot,
            status: "PENDING",
            notes: notes,
            createdAt: serverTimestamp()
        });

        // عرض شاشة النجاح وتفاصيل الحجز
        document.getElementById("summary-date").textContent = date;
        document.getElementById("summary-time").textContent = selectedSlot;
        document.getElementById("summary-name").textContent = name;
        document.getElementById("summary-phone").textContent = phone;
        document.getElementById("summary-ref").textContent = docRef.id.slice(0, 8).toUpperCase();

        bookingSection.classList.add("hidden");
        successSection.classList.remove("hidden");

    } catch (error) {
        console.error("Error creating appointment:", error);
        alert("حدث خطأ أثناء حفظ الحجز: " + error.message);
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

// تشغيل الصفحة عند التحميل
document.addEventListener("DOMContentLoaded", () => {
    initDatePicker();
});
