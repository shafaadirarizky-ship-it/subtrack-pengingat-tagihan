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

## 🌟 4. Fitur Bonus Unggulan (+10 Poin UAS)

1. **Smart Brand Logo Detector (25+ Layanan Populer):**
   - Mendeteksi otomatis logo brand saat pengguna mengetik nama layanan:
     - Streaming: *Netflix, Disney+ Hotstar, Spotify, YouTube Premium, Amazon Prime, HBO Max, Vidio, Viu*.
     - AI & Produktivitas: *ChatGPT Plus, Claude Pro, Google One/Gemini, Notion, Dropbox, Microsoft 365, Apple One, GitHub Copilot*.
     - Desain: *Adobe Creative Cloud, Canva Pro, Figma*.
     - Utilitas Indonesia: *Telkomsel, IndiHome, PLN Listrik, BPJS Kesehatan*.
     - Edukasi: *Duolingo Plus, Coursera*.
2. **Share Ringkasan Tagihan (Android Intent Share Sheet):**
   - Fitur sekali klik di tab Profil untuk membagikan ringkasan tagihan bulanan ke WhatsApp, Telegram, Gmail, atau Catatan melalui `Intent.ACTION_SEND`.
3. **Switch Tema Gelap (Dark Mode Toggle):**
   - Mendukung peralihan manual Tema Terang/Gelap di halaman Profil yang disimpan persisten di `SharedPreferences`.
4. **Smart Currency & Input Parser:**
   - Input biaya toleran terhadap pengetikan format Indonesia (e.g. `Rp 39.000`, `39.000`, atau `39000`), sehingga tidak terjadi crash atau validasi gagal.

---

## 🗄️ 5. Skema Basis Data (Cloud Firestore)

Struktur data dirancang mengikuti prinsip *subcollection isolation* demi keamanan dan privasi data tiap user:

```
artifacts/
├── users/ (Koleksi Utama)
│   └── {userId}/ (Dokumen User)
│       ├── uid: String
│       ├── name: String
│       ├── email: String
│       ├── createdAt: Long (Timestamp)
│       │
│       └── subscriptions/ (Subkoleksi Langganan)
│           └── {subscriptionId}/ (Dokumen Langganan)
│               ├── id: String
│               ├── userId: String
│               ├── serviceName: String
│               ├── cost: Double
│               ├── billingCycle: String ("Bulanan", "Tahunan", "Mingguan")
│               ├── nextBillingDate: Long (Timestamp Millis)
│               ├── category: String ("Hiburan", "Edukasi", "Utilitas", "Software", "Lainnya")
│               ├── paymentMethod: String ("Kartu Kredit/Debit", "E-Wallet", "Transfer Bank", "Lainnya")
│               ├── notes: String?
│               ├── isActive: Boolean
│               └── createdAt: Long
```

---

## 📱 6. Panduan Build & Generate Signed APK

Untuk memenuhi pengumpulan tugas akhir UAS berupa file APK:

### A. Debug APK (Untuk Pengujian di Emulator / Perangkat Langsung)
1. Buka project di **Android Studio**.
2. Klik menu **Build** > **Build Bundle(s) / APK(s)** > **Build APK(s)**.
3. Tunggu hingga Gradle selesai meng-compile.
4. Klik tautan **locate** pada notifikasi di pojok kanan bawah. File tersimpan di:
   `app/build/outputs/apk/debug/app-debug.apk`

### B. Release Signed APK (Standar Pengumpulan Tugas Akhir)
1. Pada Android Studio, klik menu **Build** > **Generate Signed Bundle / APK...**
2. Pilih opsi **APK**, lalu klik **Next**.
3. Pada isian *Key store path*:
   - Klik **Create new...** jika belum memiliki keystore.
   - Isi folder penyimpanan (contoh: simpan file `keystore.jks` di Desktop atau folder proyek).
   - Masukkan password keystore dan password key (contoh: `subtrack123`).
   - Masukkan data First and Last Name (Nama Anda).
   - Klik **OK**.
4. Pilih build variant: **release**.
5. Centang tanda tangan **V1 (Jar Signature)** dan **V2 (Full APK Signature)** jika diminta.
6. Klik **Finish**. File APK Release Anda siap dikumpulkan di:
   `app/release/app-release.apk`

---

## 🎥 7. Skrip / Naskah Presentasi Demo Video UAS (3 - 5 Menit)

Gunakan naskah berikut saat merekam layar HP / emulator untuk tugas video presentasi UAS:

### **Bagian 1: Pembukaan (0:00 - 0:40)**
> *"Halo, selamat pagi/siang kepada Bapak/Ibu Dosen pengampu mata kuliah Mobile Programming. Perkenalkan nama saya [NAMA LENGKAP] dengan NIM [NIM ANDA]. Pada kesempatan ini, saya akan mempresentasikan hasil proyek Ujian Akhir Semester saya yang berjudul **SubTrack: Aplikasi Manajemen Langganan Digital dan Pengingat Tagihan Berbasis Android Native Kotlin**."*
> 
> *"Aplikasi ini dibangun menggunakan arsitektur MVVM, Material Design 3, Firebase Authentication untuk autentikasi pengguna, dan Cloud Firestore sebagai database realtime."*

### **Bagian 2: Autentikasi Pengguna & Sesi (0:40 - 1:20)**
> *(Tampilkan Splash Screen dan Halaman Login/Register)*  
> *"Kita mulai dari halaman pembuka. Di sini terdapat validasi form yang lengkap. Jika kita mengosongkan input atau salah memasukkan format email atau password kurang dari 6 karakter, sistem akan menampilkan pesan error validasi.*  
> *Sekarang saya mendemokan registrasi akun baru / login dengan akun yang sudah terdaftar. Begitu berhasil masuk, sesi login disimpan sehingga jika aplikasi ditutup dan dibuka kembali, pengguna langsung diarahkan ke Dashboard utama tanpa harus login ulang."*

### **Bagian 3: Dashboard Ringkasan & Tagihan Jatuh Tempo (1:20 - 2:00)**
> *(Tampilkan Tab Beranda)*  
> *"Pada tab Beranda, aplikasi menyajikan ringkasan finansial pengguna: kartu gradien menampilkan estimasi total pengeluaran bulanan yang dikonversi secara cerdas dari berbagai siklus langganan, jumlah langganan aktif, serta daftar horizontal tagihan terdekat yang memiliki indikator hari jatuh tempo, seperti tagihan hari ini atau besok.*  
> *Di bagian bawah juga terdapat visualisasi grafik progress bar distribusi pengeluaran berdasarkan kategori layanan."*

### **Bagian 4: Manajemen Langganan (CRUD, Smart Brand Logo & Filter) (2:00 - 3:00)**
> *(Tampilkan Tab Langganan, Tambah Data, dan Search)*  
> *"Selanjutnya di tab Langganan, terdapat operasi CRUD lengkap:*  
> *1. **Create:** Saat saya menekan tombol Tambah, lalu mengetikkan 'Netflix' atau 'Disney+', fitur **Smart Brand Logo Detector** akan langsung mendeteksi ikon resmi brand secara otomatis.*  
> *2. **Format Biaya Fleksibel:** Pengguna dapat mengetikkan angka dengan format Rupiah tanpa khawatir error format angka.*  
> *3. **Search & Filter:** Pengguna dapat mencari langganan secara instan dengan search bar, menyaring berdasarkan kategori chip (Hiburan, Utilitas, Software, dll), serta mengurutkan daftar berdasarkan jatuh tempo terdekat atau biaya tertinggi.*  
> *4. **Update & Delete:** Kita bisa masuk ke detail langganan untuk mengubah data atau menghapusnya dengan konfirmasi dialog pencegah salah klik."*

### **Bagian 5: Notifikasi Pengingat Bersuara, Dark Mode & Share (3:00 - 4:15)**
> *(Tampilkan Tab Profil)*  
> *"Fitur utama berikutnya adalah sistem notifikasi pengingat jatuh tempo. Aplikasi memanfaatkan background worker yang memeriksa tagihan pada H-2 dan H-1.*  
> *Di halaman Profil, kita memiliki tombol **'Tes Notifikasi & Suara'** untuk keperluan demo pengujian. Mari kita klik:*  
> *(Klik tombol demo, perdengarkan nada dering dan tampilkan notifikasi di status bar)*  
> *Dapat kita lihat dan dengar, notifikasi berhasil muncul di bilah Android dengan nada dering dan getaran ritmis.*  
> 
> *Sebagai fitur bonus tambahan, kami juga menyediakan:*  
> *1. **Mode Tema Gelap (Dark Mode):** Pengguna dapat mengubah tampilan aplikasi menjadi gelap secara instan.*  
> *2. **Bagikan Ringkasan Tagihan:** Menampilkan Android Share Sheet untuk membagikan rekapitulasi pengeluaran ke WhatsApp atau catatan dengan format teks rapi."*

### **Bagian 6: Penutup (4:15 - 4:45)**
> *"Terakhir, saat pengguna keluar akun melalui tombol Logout, data sesi akan dibersihkan dan kembali ke halaman Login.*  
> *Seluruh kode telah mengikuti kaidah Clean Architecture MVVM, bebas hardcoded string pada layout XML, dan siap di-build menjadi APK Release.*  
> *Demikian presentasi aplikasi SubTrack untuk tugas UAS Mobile Programming ini. Terima kasih atas perhatian Bapak/Ibu Dosen."*

---

## 👨‍💻 Kontributor
- **Pengembang:** Mahasiswa Mobile Programming
- **Aplikasi:** SubTrack (Langganan Digital & Pengingat Tagihan)
- **Tahun Akademik:** 2026/2027
