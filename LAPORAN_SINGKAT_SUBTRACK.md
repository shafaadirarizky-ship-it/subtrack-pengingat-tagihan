# LAPORAN SINGKAT PROYEK UAS MOBILE PROGRAMMING
## **SubTrack — Aplikasi Manajemen Langganan Digital & Pengingat Tagihan**

| Keterangan | Detail |
| :--- | :--- |
| **Nama Mahasiswa** | Shafa *(lengkapi NIM & Kelas)* |
| **Platform & Teknologi** | Android Native (Kotlin, Min SDK 24, Target SDK 35, Material 3) |
| **Arsitektur** | MVVM (*Model–View–ViewModel*) + Jetpack Navigation + WorkManager |
| **Database & Auth** | Firebase Authentication & Cloud Firestore (dengan *Offline Persistence*) |
| **Repository GitHub** | https://github.com/shafaadirarizky-ship-it/subtrack-pengingat-tagihan |
| **Link Download APK** | *(Tempel link GitHub Releases / Google Drive Anda di sini)* |

---

## 1. Deskripsi Aplikasi

**SubTrack** adalah aplikasi mobile Android berbasis Kotlin untuk membantu pengguna mencatat, memantau, dan mengendalikan seluruh pengeluaran langganan digital (seperti Netflix, Spotify, Disney+, ChatGPT, iCloud, dan lainnya) beserta pengingat tanggal jatuh tempo tagihan secara otomatis.

### Fitur Utama Aplikasi:
1. **Autentikasi & Sesi Pengguna:** Registrasi, login, auto-session, dan logout menggunakan **Firebase Authentication** dengan validasi form input serta terjemahan pesan error ke Bahasa Indonesia.
2. **Dashboard Ringkasan Finansial (`HomeFragment`):**
   - Menampilkan total proyeksi pengeluaran bulanan (konversi otomatis siklus Mingguan, Bulanan, Triwulan, dan Tahunan) dengan animasi hitung naik (`ValueAnimator`).
   - Kartu statistik cepat (**Tagihan Terdekat** & **Langganan Aktif**), daftar **3 Tagihan Mendatang**, serta grafik batang distribusi pengeluaran per kategori.
3. **Manajemen Langganan CRUD + Pencarian & Filter (`SubscriptionListFragment`):**
   - Tambah, lihat, edit, dan hapus langganan dengan sinkronisasi *realtime* ke Cloud Firestore.
   - Pencarian instan (`SearchView`), filter kategori (`ChipGroup`), dan pengurutan (*Jatuh Tempo Terdekat*, *Biaya Tertinggi*, *Nama A–Z*).
   - **Smart Brand Logo Detector (`BrandIconHelper`):** Mendeteksi nama layanan secara otomatis dan menampilkan ikon brand yang sesuai.
4. **Halaman Detail & Aksi Cepat (`SubscriptionDetailActivity`):**
   - **Tandai Sudah Dibayar (1-Klik):** Memajukan `nextBillingDate` 1 siklus ke depan secara otomatis dan menjadwalkan ulang notifikasi.
   - **Unduh Kartu Ringkasan (PDF):** Membuat bukti/kartu ringkasan tagihan berformat `.pdf` menggunakan `PdfDocument` dan menyimpannya ke folder **Downloads** perangkat melalui `MediaStore`.
5. **Pengingat Tagihan Otomatis (`NotificationScheduler` & `NotificationWorker`):**
   - Menggunakan **WorkManager** di latar belakang dengan saluran notifikasi prioritas tinggi, getaran, dan audio *chime* kustom (`res/raw/notif_chime.wav`).
6. **Profil & Pengaturan (`ProfileFragment`):**
   - Toggle **Dark Mode** persisten (`SharedPreferences`), tombol **Bagikan Ringkasan Tagihan** (Android Share Sheet), dan tombol **Tes Notifikasi**.

---

## 2. Desain UI/UX

Aplikasi mengadopsi gaya visual **"Playful Flat Mascot Illustration (Blue Edition)"** dengan prinsip **Material Design 3**:

- **Palet Warna (Light Mode):**
  - *Background Utama (Canvas):* Warm Off-White / Cream (`#FAF7EE`)
  - *Aksen Utama & Maskot:* Gradasi Biru Cerah ke Biru Royal (`#60A5FA` → `#2563EB` → `#1E3A8A`)
  - *Teks Utama & Tombol Primer:* Deep Navy (`#0B132B`)
  - *Aksen Sekunder:* Sky Blue (`#93C5FD`) & Surface Putih (`#FFFFFF`) dengan border halus (`#E2E8F0`)
- **Dark Mode:** Latar Deep Navy (`#0B132B`), Surface (`#16203D`), dan aksen Sky Blue (`#60A5FA`) agar tetap nyaman dibaca.
- **Tipografi:** Menggunakan font global **Plus Jakarta Sans** (Regular, Medium, SemiBold, Bold) dengan hierarki skala tipografi Material 3.
- **Komponen & Aset Visual:**
  - Tombol dan input berbentuk *pill* membulat (`22dp`–`28dp`).
  - Karakter maskot vektor biru mengintip (`ic_mascot_peeking`, `ic_mascot_face`) dan bentuk geometris minimalis (`ic_geometric_top`) pada layar Splash, Login, Register, Dashboard, Detail, Form, dan Profil.
  - Navigasi utama memakai `BottomNavigationView` (**Beranda**, **Langganan**, **Profil**) dengan ikon *rounded* yang berubah dari *outline* menjadi *filled* saat aktif.

---

## 3. Struktur Data (ERD & Koleksi Cloud Firestore)

Data disimpan secara persisten di **Cloud Firestore** dengan fitur *offline persistence* (`setPersistenceEnabled(true)`), menggunakan pola subkoleksi per pengguna agar isolasi data terjaga:

```
firestore (root)
└── users (Collection)
    └── {uid} (Document - User)
        ├── uid: String
        ├── name: String
        ├── email: String
        ├── createdAt: Long
        └── subscriptions (Subcollection)
            └── {subscriptionId} (Document - Subscription)
                ├── id: String (@DocumentId)
                ├── userId: String
                ├── serviceName: String
                ├── cost: Double
                ├── billingCycle: String      // "Mingguan" | "Bulanan" | "Triwulan" | "Tahunan"
                ├── nextBillingDate: Long   // Timestamp milidetik
                ├── category: String        // "Hiburan" | "Edukasi" | "Utilitas" | "Software" | "Lainnya"
                ├── paymentMethod: String   // "Kartu Kredit" | "Debit" | "E-Wallet" | dll.
                ├── notes: String?          // Opsional
                └── isActive: Boolean
```

### Diagram Relasi (ERD):

```mermaid
erDiagram
    USERS ||--o{ SUBSCRIPTIONS : "memiliki (1..N)"
    USERS {
        string uid PK
        string name
        string email
        long createdAt
    }
    SUBSCRIPTIONS {
        string id PK
        string userId FK
        string serviceName
        double cost
        string billingCycle
        long nextBillingDate
        string category
        string paymentMethod
        string notes
        boolean isActive
    }
```

---

## 4. Screenshot Aplikasi

> *Petunjuk: Ambil screenshot dari emulator/HP, simpan di folder `screenshots/`, lalu ganti placeholder di bawah ini.*

| Layar | Screenshot | Keterangan |
| :--- | :---: | :--- |
| **1. Login & Register** | `![Login](screenshots/login.png)` | Kanvas cream dengan maskot mengintip & form register bergradasi biru. |
| **2. Beranda (Dashboard)** | `![Home](screenshots/home.png)` | Total pengeluaran bulanan, statistik cepat, tagihan mendatang, & grafik kategori. |
| **3. Daftar Langganan** | `![List](screenshots/list.png)` | Pencarian, filter kategori *pill*, pengurutan, & deteksi ikon brand otomatis. |
| **4. Detail & Unduh PDF** | `![Detail](screenshots/detail.png)` | Info lengkap, tombol **Tandai Sudah Dibayar**, Edit, Hapus, & **Unduh PDF**. |
| **5. Form Tambah / Edit** | `![Form](screenshots/form.png)` | Input terstruktur dengan pemilih tanggal & validasi form. |
| **6. Profil & Dark Mode** | `![Profile](screenshots/profile.png)` | Info akun, mode gelap, bagikan ringkasan, & tes notifikasi suara kustom. |
| **7. Notifikasi Pengingat** | `![Notif](screenshots/notification.png)` | Notifikasi WorkManager dengan suara *chime* modern. |
