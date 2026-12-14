// ==========================================================================
// إعدادات Firebase — استبدل القيم التالية ببيانات مشروعك من Firebase Console
// Project Settings -> General -> Your apps -> Web app
// ==========================================================================
const firebaseConfig = {
    apiKey: "ضع_هنا_apiKey_من_لوحة_فيربيز",
    authDomain: "ضع_هنا_authDomain_من_لوحة_فيربيز",
    projectId: "ضع_هنا_projectId_من_لوحة_فيربيز",
    storageBucket: "ضع_هنا_storageBucket_من_لوحة_فيربيز",
    messagingSenderId: "ضع_هنا_messagingSenderId_من_لوحة_فيربيز",
    appId: "ضع_هنا_appId_من_لوحة_فيربيز"
};

if (!firebase.apps.length) {
    firebase.initializeApp(firebaseConfig);
}
const db = firebase.firestore();

// ==========================================================================
// عناصر واجهة المستخدم
// ==========================================================================
const salonNameEl = document.getElementById("salonName");
const bookingDateInput = document.getElementById("bookingDate");
const selectedDateDisplay = document.getElementById("selectedDateDisplay");
const selectedSlotBadge = document.getElementById("selectedSlotBadge");
const slotsGrid = document.getElementById("slotsGrid");
const slotsLoader = document.getElementById("slotsLoader");

const clientNameInput = document.getElementById("clientName");
const clientPhoneInput = document.getElementById("clientPhone");
const clientNotesInput = document.getElementById("clientNotes");

const errorBanner = document.getElementById("errorBanner");
const submitBookingBtn = document.getElementById("submitBookingBtn");
const submitSpinner = document.getElementById("submitSpinner");

const bookingSection = document.getElementById("bookingSection");
const successSection = document.getElementById("successSection");
const newBookingBtn = document.getElementById("newBookingBtn");

const successAppointmentId = document.getElementById("successAppointmentId");
const successClientName = document.getElementById("successClientName");
const successDate = document.getElementById("successDate");
const successTime = document.getElementById("successTime");
const currentYearEl = document.getElementById("currentYear");

// ==========================================================================
// حالة الصفحة
// ==========================================================================
let state = {
    selectedDate: "",
    selectedTimeSlot: "",
    bookedSlots: new Set(),
    isSubmitting: false
};

// كل فترات اليوم: من 10:00 صباحاً إلى 21:30 مساءً بفاصل 30 دقيقة
const ALL_DAY_SLOTS = [
    "10:00", "10:30", "11:00", "11:30",
    "12:00", "12:30", "13:00", "13:30",
    "14:00", "14:30", "15:00", "15:30",
    "16:00", "16:30", "17:00", "17:30",
    "18:00", "18:30", "19:00", "19:30",
    "20:00", "20:30", "21:00", "21:30"
];

// ==========================================================================
// دوال الوقت والتاريخ
// ==========================================================================
function getTodayString() {
    const today = new Date();
    const yyyy = today.getFullYear();
    const mm = String(today.getMonth() + 1).padStart(2, '0');
    const dd = String(today.getDate()).padStart(2, '0');
    return `${yyyy}-${mm}-${dd}`;
}

function formatArabicDate(dateStr) {
    if (!dateStr) return "";
    const parts = dateStr.split("-");
    const year = Number(parts[0]);
    const month = Number(parts[1]);
    const day = Number(parts[2]);
    const date = new Date(year, month - 1, day);
    return date.toLocaleDateString("ar-EG", {
        weekday: "long",
        year: "numeric",
        month: "long",
        day: "numeric"
    });
}

function isSlotInThePast(dateStr, timeSlotStr) {
    const todayStr = getTodayString();
    if (dateStr > todayStr) return false;
    if (dateStr < todayStr) return true;

    const now = new Date();
    const currentMinutes = now.getHours() * 60 + now.getMinutes();
    const timeParts = timeSlotStr.split(":");
    const slotMinutes = Number(timeParts[0]) * 60 + Number(timeParts[1]);

    return slotMinutes <= currentMinutes;
}

// ==========================================================================
// رسائل الخطأ
// ==========================================================================
function showError(message) {
    if (!message) {
        errorBanner.textContent = "";
        errorBanner.classList.add("hidden");
    } else {
        errorBanner.textContent = message;
        errorBanner.classList.remove("hidden");
        errorBanner.scrollIntoView({ behavior: "smooth", block: "center" });
    }
}

// ==========================================================================
// جلب اسم الصالون والفترات المحجوزة
// ==========================================================================
async function loadSalonSettings() {
    try {
        const doc = await db.collection("salon").doc("settings").get();
        if (doc.exists) {
            const data = doc.data();
            if (data.salonName) {
                salonNameEl.textContent = data.salonName;
            }
        }
    } catch (e) {
        console.warn("استخدام اسم الصالون الافتراضي:", e);
    }
}

async function loadBookedSlotsForDate(dateStr) {
    state.bookedSlots.clear();
    state.selectedTimeSlot = "";
    selectedSlotBadge.textContent = "لم يتم الاختيار";
    selectedSlotBadge.className = "text-xs bg-slate-700 px-2 py-0.5 rounded text-slate-300";

    slotsLoader.classList.remove("hidden");
    slotsGrid.innerHTML = "";

    try {
        // الزبون يرى الفترات المحجوزة فقط دون أي بيانات شخصية للعملاء
        const snapshot = await db.collection("appointments")
            .where("date", "==", dateStr)
            .get();

        snapshot.forEach(doc => {
            const app = doc.data();
            if (app.status === "CONFIRMED" || app.status === "PENDING" || app.status === "BLOCKED") {
                state.bookedSlots.add(app.timeSlot);
            }
        });
    } catch (err) {
        console.error("خطأ أثناء جلب الفترات المحجوزة:", err);
        showError("تعذر تحميل جدول المواعيد. تأكد من نشر قواعد Firestore من لوحة التحكم ثم أعد تحديث الصفحة.");
    } finally {
        slotsLoader.classList.add("hidden");
        renderSlotsGrid();
    }
}

// ==========================================================================
// رسم شبكة الفترات
// ==========================================================================
function renderSlotsGrid() {
    slotsGrid.innerHTML = "";

    ALL_DAY_SLOTS.forEach(slot => {
        const isBooked = state.bookedSlots.has(slot);
        const isPast = isSlotInThePast(state.selectedDate, slot);
        const isUnavailable = isBooked || isPast;

        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = `slot-btn ${isUnavailable ? "disabled" : ""}`;

        let label = "متاح";
        if (isPast) {
            label = "فات";
        } else if (isBooked) {
            label = "محجوز";
        }

        btn.innerHTML = `
            <span class="text-xs font-bold">${slot}</span>
            <span class="text-[10px] ${isUnavailable ? "text-slate-500" : "text-amber-400 font-semibold"}">${label}</span>
        `;

        if (!isUnavailable) {
            btn.addEventListener("click", () => {
                const allButtons = document.querySelectorAll(".slot-btn");
                allButtons.forEach(b => b.classList.remove("selected"));
                btn.classList.add("selected");
                state.selectedTimeSlot = slot;
                selectedSlotBadge.textContent = slot;
                selectedSlotBadge.className = "text-xs bg-brand-gold text-brand-dark font-bold px-2.5 py-0.5 rounded";
                showError("");
            });
        }

        slotsGrid.appendChild(btn);
    });
}

// ==========================================================================
// إرسال طلب الحجز
// ==========================================================================
async function submitBooking() {
    if (state.isSubmitting) return;

    const name = clientNameInput.value.trim();
    const phoneRaw = clientPhoneInput.value.trim();
    const notes = clientNotesInput.value.trim();
    const phoneDigits = phoneRaw.replace(/\D/g, "");

    if (!name || name.length < 2) {
        showError("يرجى كتابة الاسم الكريم بشكل صحيح (حرفين على الأقل).");
        clientNameInput.focus();
        return;
    }

    if (name.length > 60) {
        showError("الاسم طويل جداً، يرجى اختصاره.");
        clientNameInput.focus();
        return;
    }

    if (!phoneDigits || phoneDigits.length < 8 || phoneDigits.length > 15) {
        showError("يرجى إدخال رقم جوال صحيح (8 أرقام على الأقل) للتواصل وتأكيد الحجز.");
        clientPhoneInput.focus();
        return;
    }

    if (!state.selectedDate) {
        showError("يرجى اختيار يوم الحجز.");
        return;
    }

    if (!state.selectedTimeSlot) {
        showError("يرجى اختيار الوقت المناسب من الفترات المتاحة أعلاه.");
        return;
    }

    showError("");
    setLoadingState(true);

    try {
        // فحص نهائي: هل حُجبت الفترة للتو أثناء تعبئة النموذج؟
        const conflictQuery = await db.collection("appointments")
            .where("date", "==", state.selectedDate)
            .where("timeSlot", "==", state.selectedTimeSlot)
            .get();

        let conflictExists = false;
        conflictQuery.forEach(doc => {
            const s = doc.data().status;
            if (s === "CONFIRMED" || s === "PENDING" || s === "BLOCKED") {
                conflictExists = true;
            }
        });

        if (conflictExists) {
            showError("نعتذر! هذه الفترة أصبحت محجوزة الآن. يرجى اختيار وقت آخر.");
            await loadBookedSlotsForDate(state.selectedDate);
            setLoadingState(false);
            return;
        }

        const newAppointment = {
            clientName: name,
            clientPhone: phoneDigits,
            date: state.selectedDate,
            timeSlot: state.selectedTimeSlot,
            status: "PENDING",
            notes: notes || null,
            createdAt: firebase.firestore.FieldValue.serverTimestamp()
        };

        const docRef = await db.collection("appointments").add(newAppointment);

        successAppointmentId.textContent = docRef.id.substring(0, 8).toUpperCase();
        successClientName.textContent = name;
        successDate.textContent = formatArabicDate(state.selectedDate);
        successTime.textContent = state.selectedTimeSlot;

        bookingSection.classList.add("hidden");
        successSection.classList.remove("hidden");
        window.scrollTo({ top: 0, behavior: "smooth" });

    } catch (err) {
        console.error("خطأ أثناء إرسال الحجز:", err);
        showError("تعذر إرسال طلب الحجز حالياً. يرجى التحقق من اتصال الإنترنت والمحاولة ثانية.");
    } finally {
        setLoadingState(false);
    }
}

function setLoadingState(loading) {
    state.isSubmitting = loading;
    submitBookingBtn.disabled = loading;
    if (loading) {
        submitSpinner.classList.remove("hidden");
    } else {
        submitSpinner.classList.add("hidden");
    }
}

function resetBookingForm() {
    clientNameInput.value = "";
    clientPhoneInput.value = "";
    clientNotesInput.value = "";
    state.selectedTimeSlot = "";
    selectedSlotBadge.textContent = "لم يتم الاختيار";
    selectedSlotBadge.className = "text-xs bg-slate-700 px-2 py-0.5 rounded text-slate-300";

    successSection.classList.add("hidden");
    bookingSection.classList.remove("hidden");

    loadBookedSlotsForDate(state.selectedDate);
}

// ==========================================================================
// التهيئة عند فتح الصفحة
// ==========================================================================
function initApp() {
    currentYearEl.textContent = new Date().getFullYear();

    const todayStr = getTodayString();
    state.selectedDate = todayStr;

    bookingDateInput.min = todayStr;
    bookingDateInput.value = todayStr;
    selectedDateDisplay.textContent = formatArabicDate(todayStr);

    bookingDateInput.addEventListener("change", (e) => {
        let val = e.target.value;
        if (!val || val < todayStr) {
            showError("لا يمكن حجز موعد في تاريخ ماضٍ.");
            val = todayStr;
            bookingDateInput.value = todayStr;
        } else {
            showError("");
        }
        state.selectedDate = val;
        selectedDateDisplay.textContent = formatArabicDate(val);
        loadBookedSlotsForDate(state.selectedDate);
    });

    submitBookingBtn.addEventListener("click", submitBooking);
    newBookingBtn.addEventListener("click", resetBookingForm);

    loadSalonSettings();
    loadBookedSlotsForDate(todayStr);
}

document.addEventListener("DOMContentLoaded", initApp);
