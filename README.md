# SubTrack - Kelola Langganan Digital & Pengingat Tagihan 🚀
> **Proyek Ujian Akhir Semester (UAS) - Pemrograman Aplikasi Perangkat Bergerak (Mobile Programming)**  
> **Platform:** Android Native (Kotlin) | **Arsitektur:** MVVM (Model-View-ViewModel) | **UI Standard:** Material Design 3

---

## 📌 1. Deskripsi Aplikasi
**SubTrack** adalah aplikasi mobile Android native berbasis Kotlin yang dirancang untuk membantu pengguna mengontrol, mencatat, dan mengelola seluruh layanan langganan digital (seperti streaming, AI tools, SaaS produktivitas, utilitas bulanan) serta menerima **notifikasi pengingat jatuh tempo otomatis bersuara & bergetar** sebelum tagihan dipotong dari rekening pengguna.

Aplikasi terhubung langsung ke **Firebase Authentication** untuk sistem autentikasi aman multi-user, dan **Cloud Firestore** untuk sinkronisasi data langganan secara realtime antar perangkat.

---

## 🏗️ 2. Arsitektur & Teknologi (Tech Stack)

Aplikasi dibangun mengikuti standar resmi *Modern Android Architecture* yang direkomendasikan Google:

```
┌──────────────────────────────────────────────────────────┐
│                   UI Layer (View)                        │
│  Activities, Fragments, ViewBinding, Material 3 Widgets  │
└────────────────────────────┬─────────────────────────────┘
                             │ Observes LiveData / State
                             ▼
┌──────────────────────────────────────────────────────────┐
│                   ViewModel Layer                        │
│     AuthViewModel & SubscriptionViewModel (Coroutine)    │
└────────────────────────────┬─────────────────────────────┘
                             │ Calls Repository / Flow
                             ▼
┌──────────────────────────────────────────────────────────┐
│                  Repository Layer                        │
│       AuthRepository & SubscriptionRepository            │
└────────────────────────────┬─────────────────────────────┘
                             │ Data Operations
                             ▼
┌──────────────────────────────────────────────────────────┐
│                   Data Source Layer                      │
│   Firebase Auth, Cloud Firestore, WorkManager, SharedPref│
└──────────────────────────────────────────────────────────┘
```

- **Bahasa Pemrograman:** Kotlin 1.9+
- **Pola Desain:** MVVM (Model - View - ViewModel)
- **Komponen Android Jetpack:**
  - **ViewBinding:** Menghilangkan `findViewById`, tipe data aman & null-safe.
  - **Lifecycle & ViewModel:** Menjaga integritas data saat orientasi layar berganti.
  - **LiveData & MediatorLiveData:** Reaktif, menggabungkan pencarian, filter kategori, dan sorting tanpa re-query ke server.
  - **WorkManager (`NotificationWorker`):** Background task terjadwal untuk pengecekan tagihan jatuh tempo.
  - **Navigation Component:** Navigasi antar Fragment dengan BottomNavigationView.
- **Backend & Cloud:**
  - **Firebase Authentication:** Registrasi akun, Login aman, manajemen sesi pengguna.
  - **Cloud Firestore:** Database NoSQL realtime dengan subkoleksi terisolasi per pengguna (`users/{uid}/subscriptions/{subId}`).
- **Desain UI & Tipografi:**
  - **Tipografi Premium:** Menggunakan font modern **Plus Jakarta Sans** (Regular 400, Medium 500, SemiBold 600, Bold 700) yang terintegrasi secara offline & native di seluruh aplikasi via Material 3 Typography Scale.
  - 100% Menggunakan **Material Design 3 (Material3 DayNight)**.
  - Kompatibel dengan Tema Gelap (**Dark Mode**) dan Tema Terang (**Light Mode**).
  - 0% Hardcoded Strings pada file XML Layout (seluruh teks menggunakan `@string/` di `strings.xml`).

---

## 📋 3. Matriks Kesesuaian Rubrik Penilaian UAS

| No | Kriteria Rubrik Penilaian UAS | Status | Implementasi pada SubTrack |
|:---|:---|:---:|:---|
| **3.1** | **Autentikasi Pengguna (Firebase Auth)** | ✅ 100% | Registrasi, Login, Validasi input email/password, Pesan error berbahasa Indonesia, sesi auto-login di `SplashActivity`. |
| **3.2** | **Operasi CRUD Lengkap (Cloud Firestore)** | ✅ 100% | - **Create:** Form tambah langganan lengkap (Nama, Biaya, Siklus, Kategori, Metode Bayar, Catatan, Tanggal).<br>- **Read:** Realtime snapshot listener di Home & List.<br>- **Update:** Edit data langganan yang sudah ada.<br>- **Delete:** Hapus data dengan konfirmasi `AlertDialog`. |
| **3.3** | **Pencarian, Filter Kategori & Pengurutan** | ✅ 100% | - **Search:** `SearchView` realtime memfilter nama layanan.<br>- **Filter:** ChipGroup (Semua, Hiburan, Edukasi, Utilitas, Software, Lainnya).<br>- **Sorting:** Dropdown BottomSheet/Dialog (Jatuh tempo terdekat, Biaya tertinggi, Nama A-Z). |
| **3.4** | **Pengingat Jatuh Tempo (Notifikasi)** | ✅ 100% | Background task WorkManager mengecek tagihan H-2 dan H-1 jatuh tempo, menampilkan status card dan tombol uji coba demo suara instan. |
| **3.5** | **Audio & Vibrasi Notifikasi** | ✅ 100% | `NotificationChannel` dengan `IMPORTANCE_HIGH`, nada dering default `RingtoneManager.TYPE_NOTIFICATION`, `AudioAttributes.USAGE_NOTIFICATION_EVENT`, serta getaran ritmis ganda. |
| **3.6** | **Penyajian Data & Dashboard Statistik** | ✅ 100% | Ringkasan estimasi total pengeluaran bulanan (dikonversi otomatis dari mingguan/tahunan), kartu tagihan terdekat, dan bar progress visual distribusi per kategori. |
| **3.7** | **Standar UI/UX Material 3 & Clean Layout** | ✅ 100% | Seluruh layout XML menggunakan komponen Material3, kartu fintech gradien elegan, tidak ada hardcoded strings (100% `strings.xml`), adaptive dark/light mode. |
| **3.8** | **Arsitektur MVVM & Kerapihan Kode** | ✅ 100% | Pemisahan tegas package `data`, `ui`, `notification`, dan `util`. Menggunakan Kotlin Coroutines, State Resource, dan Clean Code. |

---

## 👨‍💻 Kontributor
- **Pengembang:** Mahasiswa Mobile Programming
- **Aplikasi:** SubTrack (Langganan Digital & Pengingat Tagihan)
- **Tahun Akademik:** 2026/2027
