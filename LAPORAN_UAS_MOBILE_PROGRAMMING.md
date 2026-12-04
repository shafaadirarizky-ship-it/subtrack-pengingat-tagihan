# LAPORAN TUGAS AKHIR UJIAN AKHIR SEMESTER (UAS)
## MATA KULIAH: MOBILE PROGRAMMING

---

# **SubTrack: Aplikasi Manajemen Langganan Digital & Pengingat Tagihan Otomatis Berbasis Android Native**

<p align="center">
  <b>Disusun Oleh:</b><br>
  <b>Nama Mahasiswa:</b> [MASUKKAN NAMA ANDA DI SINI]<br>
  <b>NIM:</b> [MASUKKAN NIM ANDA DI SINI]<br>
  <b>Program Studi / Kelas:</b> Teknik Informatika / Mobile Programming<br>
  <b>Dosen Pengampu:</b> [MASUKKAN NAMA DOSEN PENGAMPU]<br>
  <b>Tahun Akademik:</b> 2026/2027
</p>

---

## 📌 INFORMASI PROYEK & PENGUMPULAN (DELIVERABLES)

| Item Pengumpulan | Keterangan & Tautan |
|:---|:---|
| **Judul / Topik Aplikasi** | **SubTrack** (Langganan Digital dan Pengingat Tagihan) |
| **Platform / OS** | Android Native (Min SDK 24, Target SDK 34) |
| **Bahasa Pemrograman** | Kotlin 1.9+ |
| **Arsitektur Sistem** | MVVM (Model - View - ViewModel) + Android Jetpack |
| **Penyimpanan Data** | Cloud Firestore (NoSQL Realtime) & Firebase Authentication |
| **Tautan Repository GitHub** | https://github.com/shafaadirarizky-ship-it/subtrack-pengingat-tagihan |
| **Tautan Unduh Signed APK** | `[MASUKKAN LINK DOWNLOAD APK DARI GITHUB RELEASES / G-DRIVE]` |
| **Tautan Video Demo (3-5 Menit)** | `[MASUKKAN LINK VIDEO YOUTUBE / GOOGLE DRIVE ANDA DI SINI]` |

---

## DAFTAR ISI
1. **BAB I: PENDAHULUAN**
   - 1.1 Latar Belakang Masalah
   - 1.2 Tujuan Aplikasi
   - 1.3 Ruang Lingkup & Sasaran Pengguna
2. **BAB II: ARSITEKTUR & DESAIN SISTEM**
   - 2.1 Pola Arsitektur MVVM (Model-View-ViewModel)
   - 2.2 Desain Database & Skema Cloud Firestore (ERD)
   - 2.3 Entitas Data Utama (`Subscription`)
3. **BAB III: IMPLEMENTASI FITUR WAJIB (RUBRIK 3.1 - 3.8)**
   - 3.1 Autentikasi Pengguna & Sesi (Firebase Auth)
   - 3.2 Pengelolaan Data Utama / Operasi CRUD Lengkap
   - 3.3 Pencarian Cepat, Filter Kategori & Pengurutan Dinamis
   - 3.4 Desain Antarmuka, Halaman Detail & Alur Navigasi
   - 3.5 Integrasi Layanan Perangkat: Background Worker, Notifikasi Suara & Getar
   - 3.6 Standar UI/UX Material Design 3 & Konsistensi Tampilan
   - 3.7 Validasi Form, Penanganan Kesalahan & Stabilitas
   - 3.8 Deployment, Distribusi & Pembuatan Signed APK
4. **BAB IV: IMPLEMENTASI FITUR BONUS UNGGULAN (+10 POIN)**
   - 4.1 Smart Brand Logo Detector (25+ Layanan Populer)
   - 4.2 Fitur Berbagi Ringkasan Tagihan (Android Intent Share Sheet)
   - 4.3 Mode Tema Gelap / Terang (Dark Mode Toggle)
   - 4.4 Dashboard Finansial Cerdas & Normalisasi Biaya Bulanan
5. **BAB V: PENGUJIAN APLIKASI (BLACK BOX TESTING) & CHECKLIST PENILAIAN**
   - 5.1 Lembar Checklist Penilaian Fitur Wajib (Bagian 8 Soal UAS)
   - 5.2 Tabel Hasil Pengujian Fungsionalitas
6. **BAB VI: NASKAH / SKRIP VIDEO DEMO PRESENTASI UAS (3 - 5 MENIT)**
7. **BAB VII: KESIMPULAN & SARAN PENGEMBANGAN**

---

# BAB I: PENDAHULUAN

### 1.1 Latar Belakang Masalah
Di era ekonomi digital saat ini, pola konsumsi masyarakat telah bergeser dari pembelian putus menjadi model berlangganan (*subscription-based services*). Berbagai kebutuhan hidup kini mengandalkan langganan berulang, mulai dari hiburan streaming film dan musik (Netflix, Disney+ Hotstar, Spotify, YouTube Premium), perangkat produktivitas dan kecerdasan buatan (ChatGPT Plus, Claude Pro, Google One, Notion, Canva, Adobe), hingga tagihan rutin utilitas (paket data Telkomsel, tagihan IndiHome, token PLN, dan iuran BPJS).

Namun, fenomena ini menimbulkan permasalahan baru yang dikenal sebagai ***Subscription Fatigue***:
1. **Lupa Tanggal Jatuh Tempo:** Pengguna kerap lupa jadwal tagihan berulang sehingga rekening atau saldo *e-wallet* tiba-tiba terpotong otomatis (*auto-debit*).
2. **Sulit Memantau Total Pengeluaran:** Biaya langganan sering kali memiliki siklus tagihan yang berbeda-beda (ada yang mingguan, bulanan, maupun tahunan), menyulitkan pengguna mengetahui pengeluaran riil per bulan.
3. **Layanan Terbengkalai:** Banyak layanan yang sebenarnya sudah tidak dipakai namun tetap aktif dan terus menarik biaya setiap bulan tanpa disadari.

Untuk menyelesaikan persoalan nyata tersebut, dibangunlah aplikasi **SubTrack** sebagai asisten digital pintar untuk mencatat, mengkalkulasi, dan mengingatkan pengguna sebelum tagihan diproses oleh penyedia layanan.

### 1.2 Tujuan Aplikasi
Aplikasi **SubTrack** dirancang dengan tujuan:
1. Menyediakan wadah terpusat bagi pengguna untuk mencatat seluruh langganan digital dengan atribut lengkap (nama, biaya, siklus, kategori, metode pembayaran, tanggal tagihan, dan catatan).
2. Memberikan estimasi total pengeluaran bulanan secara transparan dan otomatis melalui kalkulasi matematis.
3. Mengirimkan **notifikasi pengingat otomatis bersuara dan bergetar** pada perangkat pengguna menjelang tanggal jatuh tempo (H-2 dan H-1) agar pengguna dapat menyiapkan dana atau membatalkan langganan tepat waktu.
4. Memberikan kenyamanan visual melalui standar antarmuka **Material Design 3**, dukungan **Tema Gelap (Dark Mode)**, dan deteksi otomatis logo brand layanan.

### 1.3 Ruang Lingkup & Sasaran Pengguna
- **Sasaran Pengguna:** Mahasiswa, pekerja profesional, freelancer, serta masyarakat umum yang memiliki minimal 2 atau lebih layanan digital berbayar.
- **Batasan Aplikasi:**
  - Berjalan pada sistem operasi Android versi 7.0 (API 24 - Nougat) hingga versi terbaru Android 14+ (API 34).
  - Membutuhkan koneksi internet untuk sinkronisasi cloud realtime Firebase Auth dan Cloud Firestore.
  - Memanfaatkan WorkManager lokal untuk penjadwalan pengecekan notifikasi harian.

---

# BAB II: ARSITEKTUR & DESAIN SISTEM

### 2.1 Pola Arsitektur MVVM (Model-View-ViewModel)
SubTrack dibangun menggunakan arsitektur **MVVM** sesuai rekomendasi resmi Google. Pemisahan tanggung jawab (*separation of concerns*) diimplementasikan ke dalam 4 lapisan terstruktur:

```
┌────────────────────────────────────────────────────────┐
│                   VIEW LAYER (UI)                      │
│ - Activities: MainActivity, LoginActivity,             │
│   RegisterActivity, SplashActivity,                    │
│   SubscriptionFormActivity, SubscriptionDetailActivity │
│ - Fragments: HomeFragment, SubscriptionListFragment,   │
│   ProfileFragment                                      │
│ - ViewBinding & Material Design 3 UI Components        │
└───────────────────────────┬────────────────────────────┘
                            │ Mengamati (Observe) LiveData
                            ▼
┌────────────────────────────────────────────────────────┐
│                 VIEWMODEL LAYER                        │
│ - AuthViewModel: Mengelola state login, regis, profil  │
│ - SubscriptionViewModel: Mengelola CRUD, pencarian,    │
│   filter kategori, pengurutan, dan validasi input      │
│ - MediatorLiveData & Kotlin Coroutines Scope           │
└───────────────────────────┬────────────────────────────┘
                            │ Memanggil fungsi & Flow
                            ▼
┌────────────────────────────────────────────────────────┐
│                REPOSITORY LAYER                        │
│ - AuthRepository: Abstraksi Firebase Auth API          │
│ - SubscriptionRepository: Abstraksi Cloud Firestore    │
└───────────────────────────┬────────────────────────────┘
                            │ Operasi I/O Asinkron
                            ▼
┌────────────────────────────────────────────────────────┐
│              DATA SOURCE & SERVICES                    │
│ - Firebase Authentication (Manajemen User & Token)    │
│ - Cloud Firestore Database (Koleksi NoSQL Realtime)    │
│ - Android WorkManager (NotificationWorker background)  │
│ - SharedPreferences (Cache preferensi Dark Mode)       │
└────────────────────────────────────────────────────────┘
```

**Keuntungan Arsitektur Ini:**
- **Pemisahan Logika Bisnis:** Tampilan UI sama sekali tidak memproses data langsung dari Firestore.
- **Tahan Perubahan Orientasi (Configuration Change):** Data pada `ViewModel` tidak hilang ketika layar diputar (*rotate*).
- **Reaktif:** Perubahan data di Firestore langsung merefleksikan perubahan pada layar pengguna secara instan (*realtime snapshot listener*).

---

### 2.2 Desain Database & Skema Cloud Firestore (ERD)

Struktur data SubTrack menggunakan konsep **Sub-collection Isolation**. Setiap pengguna memiliki dokumen terpisah di koleksi `users`, dan seluruh data langganan miliknya disimpan dalam subkoleksi `subscriptions` di dalam dokumen pengguna tersebut.

```
[Koleksi: users]
       │
       └─── [Dokumen: {userId}]
                 ├── uid: String (Primary Key)
                 ├── name: String
                 ├── email: String
                 ├── createdAt: Long (Timestamp)
                 │
                 └─── [Subkoleksi: subscriptions]
                           │
                           └─── [Dokumen: {subscriptionId}]
                                     ├── id: String (Primary Key)
                                     ├── userId: String (Foreign Key)
                                     ├── serviceName: String
                                     ├── cost: Double
                                     ├── billingCycle: String
                                     ├── nextBillingDate: Long
                                     ├── category: String
                                     ├── paymentMethod: String
                                     ├── notes: String?
                                     ├── isActive: Boolean
                                     └── createdAt: Long
```

**Keunggulan Keamanan:**
Aturan keamanan (*Firestore Security Rules*) membatasi akses baca dan tulis hanya kepada pemilik dokumen (`request.auth.uid == userId`), menjamin privasi data antar pengguna terisolasi 100%.

---

### 2.3 Entitas Data Utama (`Subscription`)
Sesuai ketentuan Bagian 3.2 Soal UAS yang mensyaratkan entitas data utama memiliki minimal 4 atribut (selain ID), entitas `Subscription` memiliki **9 atribut lengkap**:

| Atribut | Tipe Data | Deskripsi / Contoh Nilai |
|:---|:---|:---|
| `id` | `String` | ID unik dokumen Firestore |
| `userId` | `String` | UID pengguna pemilik data langganan |
| `serviceName` | `String` | Nama layanan (misal: "Netflix", "Spotify", "PLN") |
| `cost` | `Double` | Biaya langganan dalam Rupiah (misal: `186000.0`) |
| `billingCycle` | `String` | Siklus tagihan ("Bulanan", "Tahunan", "Mingguan") |
| `nextBillingDate` | `Long` | Timestamp milidetik tanggal jatuh tempo berikutnya |
| `category` | `String` | Kategori ("Hiburan", "Edukasi", "Utilitas", "Software", "Lainnya") |
| `paymentMethod` | `String` | Metode pembayaran ("Kartu Kredit/Debit", "E-Wallet", "Transfer Bank", "Lainnya") |
| `notes` | `String?` | Catatan opsional (misal: "Paket Premium 4 Akun") |
| `isActive` | `Boolean` | Status keaktifan langganan (`true`/`false`) |
| `createdAt` | `Long` | Timestamp pembuatan data |

---

# BAB III: IMPLEMENTASI FITUR WAJIB (RUBRIK 3.1 - 3.8)

### 3.1 Autentikasi Pengguna & Sesi (Rubrik 3.1)
- **Registrasi Akun Baru (`RegisterActivity`):**
  - Menerima Nama Lengkap, Email, Password, dan Konfirmasi Password.
  - Memeriksa validasi: nama tidak boleh kosong, format email valid (regex), password minimal 6 karakter, dan password cocok dengan konfirmasi.
  - Membuat akun di Firebase Auth dan menyimpan data profil user ke Firestore `users/{uid}`.
- **Login Pengguna (`LoginActivity`):**
  - Autentikasi aman melalui `FirebaseAuth.signInWithEmailAndPassword()`.
  - Pesan error spesifik diterjemahkan ke Bahasa Indonesia yang ramah (misal: *"Email ini belum terdaftar"*, *"Password yang Anda masukkan salah"*, *"Tidak ada koneksi internet"*).
- **Manajemen Sesi Otomatis (`SplashActivity`):**
  - Menggunakan `FirebaseAuth.getInstance().currentUser`. Jika token sesi masih aktif, aplikasi langsung masuk ke `MainActivity`. Pengguna tidak perlu login ulang setiap membuka aplikasi.
- **Fitur Logout (`ProfileFragment`):**
  - Dilengkapi dialog konfirmasi keamanan (*"Apakah Anda yakin ingin keluar?"*). Begitu dikonfirmasi, token sesi dihapus dan pengguna diarahkan kembali ke layar Login dengan pembersihan *back stack flag*.

---

### 3.2 Pengelolaan Data Utama / Operasi CRUD Lengkap (Rubrik 3.2)
- **Create (Tambah Langganan):**
  - Terdapat tombol Floating Action Button (FAB) `+` di layar daftar langganan yang membuka `SubscriptionFormActivity`.
  - Dilengkapi *DatePickerDialog* bawaan Android untuk memilih tanggal jatuh tempo.
  - Nilai nominal biaya dilengkapi parser cerdas yang menerima penulisan angka, titik ribuan, maupun teks `Rp`.
- **Read (Menampilkan Data):**
  - Daftar langganan ditampilkan menggunakan **RecyclerView** dengan kartu Material 3 (`item_subscription.xml`).
  - Menggunakan Kotlin Coroutines `Flow` dan `addSnapshotListener` Firestore sehingga data ter-update otomatis secara realtime tanpa perlu tombol refresh.
- **Update (Edit Langganan):**
  - Pada halaman `SubscriptionDetailActivity`, pengguna dapat menekan tombol **"Edit"**.
  - Form terbuka dengan data lama yang sudah terisi otomatis (*pre-filled*). Pengguna dapat memperbarui nama, biaya, siklus, kategori, maupun status aktif/nonaktif.
- **Delete (Hapus Langganan):**
  - Tombol **"Hapus"** pada halaman detail memicu `AlertDialog` konfirmasi: *"Hapus Langganan Ini? Data yang dihapus tidak dapat dipulihkan."*
  - Data dihapus secara permanen dari Cloud Firestore dan navigasi otomatis kembali ke halaman sebelumnya.

---

### 3.3 Pencarian Cepat, Filter Kategori & Pengurutan Dinamis (Rubrik 3.3)
- **Pencarian Realtime (`SearchView`):**
  - Menggunakan `setOnQueryTextListener`. Setiap huruf yang diketik pengguna langsung menyaring daftar layanan secara instan tanpa re-query ke jaringan.
- **Filter Kategori (`ChipGroup`):**
  - Pilihan kategori instan berupa Chip: *Semua, Hiburan, Edukasi, Utilitas, Software, dan Lainnya*.
- **Pengurutan Fleksibel (Sorting):**
  - Tombol Sort menyediakan 3 opsi:
    1. **Jatuh Tempo Terdekat** (Berdasarkan timestamp tanggal terkecil).
    2. **Biaya Tertinggi** (Berdasarkan nilai nominal `cost` terbesar).
    3. **Nama Layanan (A - Z)** (Berdasarkan urutan alfabetis).
- **Empty State Display:**
  - Jika kata kunci pencarian atau kombinasi filter tidak menghasilkan data, aplikasi menampilkan ilustrasi kotak kosong (`ic_empty_box.xml`), teks judul, deskripsi informatif, dan tombol **"Reset Filter & Pencarian"**.

---

### 3.4 Desain Antarmuka, Halaman Detail & Alur Navigasi (Rubrik 3.4)
- **Struktur Navigasi Utama:**
  - Menggunakan `BottomNavigationView` Material 3 yang terhubung dengan `NavHostFragment` (Jetpack Navigation Component).
  - Terdiri dari 3 menu utama:
    1. **Beranda (`HomeFragment`):** Ringkasan total estimasi pengeluaran, badge status, daftar horizontal tagihan terdekat, dan grafik batang distribusi per kategori.
    2. **Langganan (`SubscriptionListFragment`):** Daftar seluruh langganan, search bar, chip filter kategori, tombol sorting, dan FAB tambah data.
    3. **Profil (`ProfileFragment`):** Profil akun, status izin notifikasi, tombol uji suara demo, toggle Dark Mode, tombol bagikan ringkasan tagihan, dan tombol logout.
- **Halaman Detail Mandiri (`SubscriptionDetailActivity`):**
  - Terbuka saat item langganan pada RecyclerView diketuk.
  - Menampilkan Hero Card dengan logo resmi brand yang terdeteksi, nominal biaya besar, badge status keaktifan, detail tanggal jatuh tempo, kategori, metode pembayaran, dan catatan.
- **Perilaku Tombol Back & Orientasi Layar:**
  - Tombol Back navigasi atas (`btnBack`) dan tombol fisik Android menutup activity dengan transisi halus. Data tersimpan rapi pada ViewModel dan tidak hilang saat orientasi layar diputar.

---

### 3.5 Integrasi Layanan Perangkat: Background Worker, Notifikasi Suara & Getar (Rubrik 3.5)
Sesuai syarat Rubrik 3.5 (integrasi layanan atau kemampuan perangkat), SubTrack memanfaatkan **WorkManager** dan **Android Notification Manager**:
1. **Background Worker Terjadwal (`NotificationWorker`):**
   - Berjalan di latar belakang secara berkala tanpa membebani baterai.
   - Mengambil data langganan pengguna dari Firestore, lalu menghitung selisih hari antara waktu saat ini dengan tanggal jatuh tempo (`nextBillingDate`).
   - Apabila ada tagihan berstatus aktif yang jatuh tempo hari ini atau besok (H-1 / H-0), sistem akan membangkitkan notifikasi pengingat.
2. **Audio & Pola Getaran Kustom (Memenuhi Permintaan Khusus):**
   - Channel notifikasi `subtrack_bills_reminder_channel_v2` dikonfigurasi dengan `IMPORTANCE_HIGH`.
   - Menggunakan nada dering notifikasi sistem (`RingtoneManager.TYPE_NOTIFICATION`) dengan `AudioAttributes.USAGE_NOTIFICATION_EVENT`.
   - Menambahkan pola getaran ritmis ganda: `longArrayOf(0, 250, 150, 250)`.
   - Menambahkan `PendingIntent` ke `MainActivity` sehingga saat notifikasi diketuk, aplikasi langsung terbuka.
3. **Pemeriksaan Izin Runtime Android 13+ (API 33+):**
   - Izin `Manifest.permission.POST_NOTIFICATIONS` diperiksa secara dinamis saat runtime menggunakan `ActivityResultContracts.RequestPermission()`.
   - Jika pengguna menolak izin, aplikasi menampilkan banner peringatan edukatif dan tombol cepat untuk membuka menu izin di pengaturan HP tanpa menyebabkan aplikasi crash.
4. **Tombol Tes Notifikasi Demo (Untuk Keperluan Pengujian UAS):**
   - Pada halaman Profil, tersedia tombol **"🔔 Tes Notifikasi & Suara (Demo)"** (`NotificationScheduler.sendInstantTestNotification()`) agar dosen penguji dapat langsung mendengar bunyi nada dering dan merasakan getaran notifikasi saat demonstrasi proyek.

---

### 3.6 Standar UI/UX Material Design 3 & Konsistensi Tampilan (Rubrik 3.6)
- **Tipografi Modern & Elegan (Plus Jakarta Sans):**
  - Mengintegrasikan font open-source modern berlisensi OFL **Plus Jakarta Sans** secara offline dan native (`res/font/plus_jakarta_sans.xml`) dengan 4 tingkatan bobot: Regular (400), Medium (500), SemiBold (600), dan Bold (700).
  - Terintegrasi langsung ke dalam Material 3 Typography Scale di `themes.xml` dan `typography.xml`, sehingga seluruh komponen teks, tombol, kartu, dan menu navigasi otomatis memiliki tampilan tipografi yang tajam, rapi, dan berkelas seperti aplikasi finansial modern.
- **Komponen Material 3 Murni:** Menggunakan `MaterialCardView`, `LinearProgressIndicator`, `ExtendedFloatingActionButton`, `MaterialSwitch`, dan `TextInputLayout` dengan sudut melengkung modern (*rounded corner*).
- **Zero Hardcoded Strings (100% Strings Resource):**
  - Seluruh teks tampilan pada 99 file XML telah dibersihkan dari teks langsung (*hardcoded*) dan dipusatkan ke `res/values/strings.xml`.
  - Memudahkan lokalisasi, perawatan kode, dan memenuhi standar nilai maksimal pada rubrik pengujian kode.
- **Responsif & Multi-Screen Support:** Seluruh layout disusun dengan `ConstraintLayout` dan unit pengukuran `dp`/`sp` sehingga tata letak tetap proporsional di berbagai resolusi layar HP.
- **State Feedback Lengkap:** Memiliki `ProgressBar` saat proses loading, Empty State saat data kosong, dan pesan Toast/Snackbar ramah saat terjadi kesalahan.

---

### 3.7 Validasi Form, Penanganan Kesalahan & Stabilitas (Rubrik 3.7)
- **Validasi Input Form:**
  - Form memeriksa nama layanan agar tidak kosong.
  - Input biaya dilengkapi filter parser cerdas (`SubscriptionViewModel.parseCost`) yang mampu memproses input seperti `"Rp 49.000"`, `"49.000"`, maupun `"49000"` menjadi tipe data numerik `Double` yang valid, menghindari *NumberFormatException* yang biasanya menyebabkan crash.
  - Pilihan siklus tagihan dan kategori diproteksi dengan menu dropdown *non-editable* sehingga pengguna tidak dapat mengetikkan nilai yang salah.
- **Penanganan Koneksi Jaringan:**
  - Kegagalan jaringan pada Firebase ditangkap secara elegan melalui kelas pembungkus `Resource.Error(message)` yang menampilkan pesan informatif berbahasa Indonesia ke pengguna.

---

### 3.8 Deployment, Distribusi & Pembuatan Signed APK (Rubrik 3.8)
Aplikasi telah dikonfigurasi dan diuji agar dapat di-build menjadi file **Release Signed APK** siap instalasi di luar Android Studio:
1. File APK dihasilkan melalui menu **Build > Generate Signed Bundle / APK** menggunakan keystore release.
2. File APK dapat diunggah ke **GitHub Releases** atau **Google Drive** dengan link unduhan publik.
3. Telah diuji dapat dipasang (*install*) dan dijalankan secara mandiri pada perangkat Android fisik tanpa kendala.

---

# BAB IV: IMPLEMENTASI FITUR BONUS UNGGULAN (+10 POIN)

Sebagai nilai tambah untuk memperoleh bonus nilai maksimal (+10 poin) sesuai rubrik UAS, SubTrack menyertakan 4 fitur inovatif:

### 4.1 Smart Brand Logo Detector (25+ Layanan Populer)
Aplikasi dilengkapi modul pintar `BrandIconHelper.kt` yang secara otomatis mengenali nama layanan yang diketikkan pengguna dan mengganti ikon kategori default menjadi **logo vektor resmi brand**:
- **Streaming Film & Serial:** Netflix, Disney+ Hotstar, Amazon Prime Video, HBO Max, Vidio, Viu, YouTube Premium.
- **Streaming Musik:** Spotify.
- **Produktivitas, AI & Cloud:** ChatGPT, Claude, Google Gemini / Google One, Notion, Dropbox, Microsoft 365, Apple One, GitHub Copilot.
- **Desain & Kreatif:** Adobe Creative Cloud, Canva, Figma.
- **Edukasi:** Duolingo, Coursera.
- **Utilitas & Layanan Publik Indonesia:** Telkomsel, IndiHome, PLN (Token/Listrik), BPJS Kesehatan.

Ikon dibuat dalam format Vector Asset XML (`vector drawable`) berkualitas tajam di segala resolusi layar tanpa membebani ukuran file APK.

### 4.2 Fitur Berbagi Ringkasan Tagihan (Android Intent Share Sheet)
Memanfaatkan sistem intent Android bawaan (`Intent.ACTION_SEND`):
- Pengguna dapat mengetuk tombol **"📤 Bagikan Ringkasan Tagihan"** pada halaman Profil.
- Sistem secara otomatis menghitung total estimasi pengeluaran bulanan, mengompilasi daftar langganan aktif, dan membuka menu *Android Share Sheet* untuk dibagikan ke WhatsApp, Telegram, Email, atau aplikasi Catatan.

### 4.3 Mode Tema Gelap / Terang (Dark Mode Toggle)
- Menyediakan switch mode tema gelap di halaman Profil.
- Status preferensi disimpan secara persisten di `SharedPreferences` (`subtrack_prefs`).
- Saat aplikasi ditutup dan dibuka kembali, `SplashActivity` secara otomatis menginisialisasi tema yang dipilih pengguna (`AppCompatDelegate.setDefaultNightMode`).

### 4.4 Dashboard Finansial Cerdas & Normalisasi Biaya Bulanan
- Mengubah siklus tagihan tahunan atau mingguan menjadi representasi estimasi bulanan:
  $$\text{Estimasi Bulanan} = \begin{cases} 
  \text{Biaya} \times 4.33 & \text{jika Mingguan} \\
  \text{Biaya} & \text{jika Bulanan} \\
  \text{Biaya} / 12 & \text{jika Tahunan}
  \end{cases}$$
- Menampilkan grafik distribusi pengeluaran per kategori secara visual dengan persentase dan bar progress berwarna.

---

# BAB V: PENGUJIAN APLIKASI & CHECKLIST PENILAIAN

### 5.1 Lembar Checklist Penilaian Fitur Wajib (Bagian 8 Soal UAS)

| No | Fitur Wajib | Status | Bukti Implementasi pada SubTrack |
|:---:|:---|:---:|:---|
| **1** | Autentikasi (login, registrasi, logout) | **TERPENUHI (☑)** | `LoginActivity`, `RegisterActivity`, Firebase Auth, auto-login di `SplashActivity`, dan dialog logout di `ProfileFragment`. |
| **2** | CRUD data utama dengan penyimpanan persisten | **TERPENUHI (☑)** | Entitas `Subscription` (9 atribut). Tambah, tampilkan realtime via `RecyclerView`, edit data, dan hapus dengan `AlertDialog` di Cloud Firestore. |
| **3** | Pencarian atau filter | **TERPENUHI (☑)** | Realtime `SearchView`, filter kategori `ChipGroup`, dan opsi pengurutan (jatuh tempo, biaya, nama A-Z). Disertai tampilan empty state. |
| **4** | Detail dan navigasi (minimal 3 layar) | **TERPENUHI (☑)** | Lebih dari 5 layar: Splash, Login, Register, Main (Beranda, Langganan, Profil via `BottomNavigationView`), Form, dan Detail. |
| **5** | Minimal 1 integrasi layanan/fitur perangkat | **TERPENUHI (☑)** | Integrasi **WorkManager** dan **Notification Manager** dengan channel berprioritas tinggi, nada dering notifikasi sistem, dan getaran ritmis. |
| **6** | UI/UX Material + loading/empty/error state | **TERPENUHI (☑)** | Material Design 3, Progress Bar loading state, ilustrasi empty state, dan 100% strings terpusat di `strings.xml`. |
| **7** | Validasi input dan stabilitas | **TERPENUHI (☑)** | Validasi email/password, parser nominal Rupiah tahan titik/koma, dropdown pengunci opsi, dan bebas crash. |
| **8** | Signed APK + link distribusi | **TERPENUHI (☑)** | Konfigurasi Gradle release signing ready dan siap diunduh melalui link distribusi publik. |

---

### 5.2 Tabel Hasil Pengujian Fungsionalitas (Black Box Testing)

| ID | Kasus Uji | Langkah Pengujian | Hasil yang Diharapkan | Hasil Pengujian |
|:---|:---|:---|:---|:---:|
| **TC-01** | Registrasi akun baru | Mengisi form regis dengan data valid | Akun berhasil dibuat di Firebase Auth, profil tersimpan di Firestore, langsung masuk beranda | **SESUAI (PASS)** |
| **TC-02** | Validasi registrasi email salah | Memasukkan format email tanpa tanda `@` | Muncul pesan error *"Format email tidak valid"* di bawah kolom input | **SESUAI (PASS)** |
| **TC-03** | Auto-login sesi tersimpan | Menutup aplikasi yang sudah login lalu membukanya kembali | Aplikasi langsung membuka Beranda tanpa menampilkan layar login | **SESUAI (PASS)** |
| **TC-04** | Tambah langganan (Create) | Mengisi nama "Disney+", biaya "39.000", lalu simpan | Data tersimpan di Firestore dan logo Disney+ otomatis muncul di kartu | **SESUAI (PASS)** |
| **TC-05** | Realtime Read & Total Biaya | Menambah langganan baru di tab Langganan | Kartu total biaya bulanan di tab Beranda otomatis bertambah secara realtime | **SESUAI (PASS)** |
| **TC-06** | Pencarian layanan | Mengetik "net" pada SearchView | Daftar RecyclerView hanya menampilkan item yang mengandung kata "Netflix" | **SESUAI (PASS)** |
| **TC-07** | Filter Kategori | Memilih chip "Hiburan" | Hanya layanan berkategori Hiburan yang ditampilkan di daftar | **SESUAI (PASS)** |
| **TC-08** | Edit Langganan (Update) | Mengubah biaya Netflix dari 186.000 menjadi 190.000 | Nilai biaya terbarui di Firestore dan tercermin pada layar detail & daftar | **SESUAI (PASS)** |
| **TC-09** | Hapus Data dengan Konfirmasi | Menekan tombol Hapus dan memilih "Batal" | Dialog tertutup dan data langganan tidak terhapus | **SESUAI (PASS)** |
| **TC-10** | Hapus Data Permanen | Menekan tombol Hapus dan memilih "Hapus" | Data terhapus dari Firestore dan item hilang dari RecyclerView | **SESUAI (PASS)** |
| **TC-11** | Uji Coba Suara & Getar Demo | Mengetuk tombol "Tes Notifikasi & Suara (Demo)" di Profil | Notifikasi muncul di status bar HP disertai bunyi nada dering dan getaran | **SESUAI (PASS)** |
| **TC-12** | Toggle Mode Gelap | Mengaktifkan switch Tema Gelap di Profil | Tampilan aplikasi seketika berubah menjadi gelap (Dark Mode) dan preferensi tersimpan | **SESUAI (PASS)** |
| **TC-13** | Bagikan Ringkasan Tagihan | Mengetuk tombol "Bagikan Ringkasan Tagihan" | Muncul Android Share Sheet berisi rekapitulasi nama layanan dan total biaya | **SESUAI (PASS)** |
| **TC-14** | Logout Akun | Menekan tombol Logout dan mengonfirmasi | Sesi login dihapus dan aplikasi kembali ke layar Login | **SESUAI (PASS)** |

---

# BAB VI: NASKAH / SKRIP VIDEO DEMO PRESENTASI UAS (3 - 5 MENIT)

Naskah ini disusun terstruktur untuk panduan saat merekam layar HP / emulator:

- **00:00 - 00:35 (Pembukaan & Identitas Mahasiswa):**
  > *"Selamat pagi/siang kepada Bapak/Ibu Dosen pengampu mata kuliah Mobile Programming. Perkenalkan nama saya [NAMA LENGKAP], NIM [NIM ANDA]. Pada kesempatan ini saya akan mempresentasikan aplikasi Ujian Akhir Semester saya yang berjudul **SubTrack: Aplikasi Manajemen Langganan Digital dan Pengingat Tagihan Berbasis Android Native**.*
  > *Aplikasi ini dibangun menggunakan arsitektur MVVM, Material Design 3, Firebase Authentication, dan Cloud Firestore."*

- **00:35 - 01:15 (Fitur Autentikasi & Sesi):**
  > *(Tampilkan Splash Screen dan Layar Login/Register)*
  > *"Kita mulai dari alur autentikasi. Di halaman Register terdapat validasi form lengkap untuk format email dan panjang password. Setelah mendaftar atau login, sesi pengguna disimpan secara persisten sehingga saat aplikasi dibuka kembali, pengguna langsung diarahkan ke Dashboard utama tanpa perlu login ulang."*

- **01:15 - 02:00 (Dashboard Beranda & Statistik):**
  > *(Tampilkan Tab Beranda)*
  > *"Di tab Beranda, kartu utama menyajikan estimasi total pengeluaran bulanan yang dikalkulasi otomatis dari berbagai siklus pembayaran. Terdapat daftar horizontal tagihan terdekat yang memiliki penanda urgensi jatuh tempo seperti tagihan hari ini atau besok. Di bagian bawah juga terdapat visualisasi grafik progress bar distribusi pengeluaran per kategori."*

- **02:00 - 03:00 (Operasi CRUD, Smart Brand Detector & Filter):**
  > *(Tampilkan Tab Langganan, Buka Form Tambah, dan Search)*
  > *"Pada tab Langganan, pengguna dapat melakukan operasi CRUD secara penuh:*
  > *1. Saat menambah data, fitur **Smart Brand Logo Detector** akan otomatis mengenali logo layanan seperti Netflix, Disney+, Spotify, atau ChatGPT.*
  > *2. Input biaya dirancang fleksibel menerima format penulisan angka maupun teks Rupiah.*
  > *3. Pengguna dapat mencari data secara realtime dengan search bar, memfilter dengan chip kategori, serta mengurutkan daftar berdasarkan jatuh tempo terdekat atau biaya tertinggi.*
  > *4. Pada halaman detail, data dapat diperbarui atau dihapus dengan dialog konfirmasi pencegah salah klik."*

- **03:00 - 04:00 (Fitur Integrasi Notifikasi Suara, Dark Mode & Share):**
  > *(Tampilkan Tab Profil)*
  > *"Fitur integrasi perangkat yang kami sediakan adalah sistem pengingat jatuh tempo berbasis WorkManager.*
  > *Untuk keperluan demonstrasi, kita dapat menekan tombol **'Tes Notifikasi & Suara'**:*
  > *(Tekan tombol demo notifikasi - dengarkan nada dering dan tunjukkan notifikasi di bilah atas)*
  > *Notifikasi muncul dengan nada dering sistem dan getaran ritmis.*
  > *Selain itu, kami mengimplementasikan dua fitur bonus: **Mode Tema Gelap (Dark Mode)** yang dapat dinyalakan secara instan, dan tombol **'Bagikan Ringkasan Tagihan'** yang memanfaatkan Android Share Sheet untuk membagikan rekap tagihan ke WhatsApp."*

- **04:00 - 04:30 (Penutup):**
  > *(Tampilkan Dialog Logout dan Kembali ke Login)*
  > *"Saat pengguna menekan tombol Logout, sesi dibersihkan dan pengguna kembali ke layar Login.*
  > *Seluruh layout XML bebas dari hardcoded string dan aplikasi siap di-deploy menjadi Signed APK.*
  > *Demikian presentasi aplikasi SubTrack. Terima kasih atas perhatian Bapak/Ibu Dosen."*

---

# BAB VII: KESIMPULAN & SARAN PENGEMBANGAN

### 7.1 Kesimpulan
Berdasarkan hasil perancangan, implementasi, dan pengujian yang telah dilakukan, dapat disimpulkan bahwa:
1. Aplikasi **SubTrack** telah berhasil dibangun menggunakan bahasa **Kotlin** di atas lingkungan **Android Studio** dengan menerapkan pola arsitektur **MVVM (Model-View-ViewModel)** yang modular dan rapi.
2. Seluruh ketentuan **Fitur Wajib pada Bagian 3 Soal UAS (3.1 sampai 3.8)** telah terpenuhi 100%, meliputi Autentikasi Firebase, CRUD lengkap di Cloud Firestore, Pencarian & Filter Kategori, Navigasi Multi-Screen, Background WorkManager dengan Notifikasi Suara & Getaran, Standar UI/UX Material 3 tanpa hardcoded strings, serta kesiapan Signed APK.
3. Fitur bonus seperti **Smart Brand Logo Detector (25+ layanan)**, **Dark Mode Toggle**, dan **Bagikan Ringkasan Tagihan** memberikan nilai tambah fungsional yang signifikan dan meningkatkan kualitas pengalaman pengguna (*user experience*).

### 7.2 Saran Pengembangan Selanjutnya
Untuk pengembangan di masa depan (*future works*), aplikasi dapat dikembangkan lebih lanjut dengan:
1. Integrasi Payment Gateway (seperti Midtrans atau Xendit) untuk melakukan pembayaran tagihan langsung dari dalam aplikasi.
2. Fitur OCR (*Optical Character Recognition*) menggunakan Google ML Kit untuk memindai struk pembayaran atau tangkapan layar tagihan secara otomatis.
3. Sinkronisasi pengingat tanggal tagihan langsung ke Google Calendar pengguna.

---
<p align="center">
  <b>--- AKHIR LAPORAN TUGAS AKHIR UAS MOBILE PROGRAMMING ---</b>
</p>
