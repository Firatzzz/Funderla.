<p align="center">
  <img src="docs/assets/funderla-logo.png" width="112" alt="Logo Funderla" />
</p>

<h1 align="center">Funderla</h1>

<p align="center">
  <strong>Keuangan pribadi yang rapi, aman, dan sepenuhnya offline.</strong><br/>
  Catat transaksi, kelola tagihan, capai target tabungan, dan ekspor laporan —<br/>
  semuanya dari satu aplikasi Android.
</p>

<p align="center">
  <a href="https://github.com/Firatzzz/Funderla./actions/workflows/build-apk.yml">
    <img src="https://github.com/Firatzzz/Funderla./actions/workflows/build-apk.yml/badge.svg?branch=main" alt="Build" />
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&amp;logoColor=white" alt="Android" />
  <img src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&amp;logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&amp;logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Architecture-MVVM-6A3BB8" alt="MVVM" />
  <img src="https://img.shields.io/badge/Offline--First-100%25-1F9D55" alt="Offline first" />
</p>

<p align="center">
  <a href="#fitur-utama"><strong>Fitur</strong></a> ·
  <a href="#tangkapan-layar"><strong>Tangkapan Layar</strong></a> ·
  <a href="#mulai-menjalankan"><strong>Mulai</strong></a> ·
  <a href="#arsitektur"><strong>Arsitektur</strong></a> ·
  <a href="#build--test"><strong>Build &amp; Test</strong></a>
</p>

---

## Ringkasan

**Funderla** adalah aplikasi manajemen keuangan pribadi untuk Android yang dibangun dengan **Kotlin** dan **Jetpack Compose**. Aplikasi ini menggabungkan antarmuka **Material 3** yang bersih dengan penyimpanan lokal yang persisten, keamanan PIN 6 digit, lokalisasi **Bahasa Indonesia/English**, statistik pengeluaran interaktif, manajemen tagihan, target tabungan, notifikasi, serta ekspor laporan **PDF**.

Tidak ada backend, tidak ada iklan, dan tidak ada data yang dikirim ke server — **semua data tetap di perangkat**.

> Data pada tangkapan layar adalah data demo. Aplikasi baru dimulai dengan saldo nol dan riwayat kosong.

## Fitur Utama

| Modul | Kemampuan |
| --- | --- |
| **Onboarding & Keamanan** | Isi nama, pilih foto profil, tentukan bahasa, dan atur PIN 6 digit opsional. PIN diminta saat aplikasi dibuka dan dapat diubah atau dinonaktifkan dari halaman profil. |
| **Beranda** | Sapaan dinamis sesuai waktu, kartu saldo dengan mode sembunyikan, aksi cepat **Transfer / Top Up / Bayar / Minta** lewat bottom sheet, ringkasan statistik–tabungan–tagihan, pusat notifikasi, dan menu pengaturan cepat. |
| **Statistik** | Pengeluaran per bulan, pemilih bulan, filter kategori, grafik pengeluaran harian yang interaktif, daftar transaksi terbaru, dan **ekspor PDF**. |
| **Eksplorasi & Tagihan** | Pencarian kategori layanan, filter tagihan belum dibayar, tambah/hapus tagihan, pembayaran tagihan dengan dialog konfirmasi, dan tambah transaksi baru. |
| **Target Finansial** | Tab **Target Tabungan** dan **Tabungan Bersama**, buat/hapus target, tambah dana, progress bar, serta pilihan warna target. |
| **Profil & Pengaturan** | Edit nama dan foto profil, notifikasi instan, PIN keamanan, mode gelap, pilihan bahasa, dan logout dengan reset data. |
| **Data & Laporan** | Persistensi pengaturan dan data keuangan dengan **DataStore**, notifikasi status bar + inbox dalam aplikasi, serta laporan PDF dengan ringkasan dan tabel transaksi. |

## Tangkapan Layar

| Beranda | Statistik | Eksplorasi |
| :---: | :---: | :---: |
| <img src="docs/screenshots/beranda.jpeg" width="240" alt="Beranda Funderla" /> | <img src="docs/screenshots/statistik.jpeg" width="240" alt="Statistik Funderla" /> | <img src="docs/screenshots/eksplorasi.jpeg" width="240" alt="Eksplorasi Funderla" /> |
| Saldo, aksi cepat, dan ringkasan keuangan | Grafik harian, filter kategori, dan ekspor PDF | Pencarian layanan dan manajemen tagihan |

| Target Finansial | Profil | Menu Pengaturan |
| :---: | :---: | :---: |
| <img src="docs/screenshots/target.jpeg" width="240" alt="Target Finansial Funderla" /> | <img src="docs/screenshots/profil.jpeg" width="240" alt="Profil Funderla" /> | <img src="docs/screenshots/pengaturan.jpeg" width="240" alt="Menu pengaturan Funderla" /> |
| Buat target dan pantau progres tabungan | Akun terverifikasi dan pengaturan keamanan | Notifikasi, PIN, mode gelap, dan profil |

### Laporan PDF

<p align="center">
  <img src="docs/screenshots/laporan-pdf.jpeg" width="300" alt="Contoh laporan transaksi PDF Funderla" />
  <br/>
  <sub>Riwayat transaksi diekspor ke PDF lengkap dengan ringkasan saldo, pengeluaran bulanan, dan total transaksi.</sub>
</p>

## Teknologi

| Kategori | Detail |
| --- | --- |
| **Bahasa** | Kotlin 2.0.21 |
| **UI** | Jetpack Compose, Material 3, Material Icons Extended |
| **Arsitektur** | MVVM — `ViewModel` + `StateFlow` |
| **Navigasi** | Navigation Compose |
| **Penyimpanan** | DataStore Preferences untuk pengaturan dan snapshot data keuangan |
| **Asinkron** | Kotlin Coroutines & Flow |
| **Laporan** | Android `PdfDocument` + Storage Access Framework |
| **Notifikasi** | `NotificationCompat`, notification channel, dan izin `POST_NOTIFICATIONS` |
| **Build** | AGP 8.7.2, Gradle 8.9, JDK 17 |
| **Kompatibilitas** | Android 8.0+ (`minSdk 26`), `targetSdk`/`compileSdk` 35 |
| **Pengujian** | JUnit 4 dan `kotlinx-coroutines-test` |
| **CI/CD** | GitHub Actions — unit test, build APK debug, dan upload artifact |

## Arsitektur

```mermaid
flowchart LR
    UI["Jetpack Compose UI<br/>Screens & Components"] --> VM["AppViewModel<br/>StateFlow + events"]
    VM --> SR["SettingsRepository"]
    VM --> AR["AppDataRepository"]
    SR --> DS[("Preferences DataStore")]
    AR --> DS
    VM --> NH["Notification Helper"]
    VM --> PDF["PDF Export Helper"]
```

Alur data dibuat sederhana dan satu arah:

1. **UI Compose** mengamati `StateFlow` dari `AppViewModel`.
2. Aksi pengguna dikirim ke ViewModel untuk memvalidasi dan memperbarui state.
3. Perubahan penting dipersistensikan ke **DataStore** melalui repository.
4. `FunderlaApp` menyediakan dependensi aplikasi, sementara `MainActivity` menangani edge-to-edge, tema, izin notifikasi, dan observasi event.

Pemisahan repository membuat pengaturan pengguna dan snapshot data keuangan dapat disimpan secara independen, sehingga data tetap bertahan setelah aplikasi ditutup atau proses dihentikan.

## Mulai Menjalankan

### Prasyarat

- **Android Studio** Ladybug (2024.2.1) atau lebih baru
- **JDK 17**
- **Android SDK 35**
- Emulator atau perangkat fisik dengan **Android 8.0 (API 26)** ke atas

### Clone repository

```bash
git clone https://github.com/Firatzzz/Funderla..git
cd "Funderla."
```

### Jalankan dari Android Studio

1. Buka folder proyek di Android Studio.
2. Tunggu proses **Gradle sync** selesai.
3. Pilih konfigurasi `app` dan tekan **Run ▶** pada emulator atau perangkat fisik.

### Build APK debug

```bash
./gradlew assembleDebug
```

APK akan tersedia di:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### Unduh APK dari GitHub Actions

Setiap push ke branch `main` akan menjalankan workflow build. Buka:

**Actions → Build Funderla Debug APK → run terbaru → Artifacts → `funderla-debug-apk`**

[![Buka GitHub Actions](https://img.shields.io/badge/GitHub%20Actions-Build%20APK-6A3BB8?logo=github&logoColor=white)](https://github.com/Firatzzz/Funderla./actions/workflows/build-apk.yml)

## Build & Test

Jalankan seluruh unit test:

```bash
./gradlew testDebugUnitTest
```

Cakupan pengujian saat ini meliputi:

- state awal aplikasi dan persistensi data setelah proses dibuat ulang;
- format mata uang Rupiah;
- notifikasi untuk tagihan, target, dan transaksi;
- lokalisasi antarmuka ke Bahasa Inggris;
- alur onboarding, PIN, nama, dan foto profil;
- pemulihan tanggal transaksi serta pengelompokan grafik harian.

Workflow CI di [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml) akan menjalankan unit test, membangun APK debug, dan mengunggah artifact dengan masa simpan 30 hari.

## Struktur Proyek

```text
.
├── app/
│   └── src/
│       ├── main/java/com/funderla/
│       │   ├── data/
│       │   │   ├── AppDataStore.kt
│       │   │   ├── SettingsDataStore.kt
│       │   │   ├── MockRepository.kt
│       │   │   └── models/
│       │   ├── export/
│       │   │   └── PdfExportHelper.kt
│       │   ├── notifications/
│       │   │   └── FunderlaNotificationHelper.kt
│       │   ├── ui/
│       │   │   ├── components/
│       │   │   ├── navigation/
│       │   │   ├── screens/
│       │   │   └── theme/
│       │   ├── viewmodel/
│       │   │   └── AppViewModel.kt
│       │   ├── FunderlaApp.kt
│       │   └── MainActivity.kt
│       └── test/java/com/funderla/
│           ├── AppViewModelTest.kt
│           └── TransactionDateUtilsTest.kt
├── docs/
│   ├── assets/
│   └── screenshots/
├── PRD/
└── .github/workflows/build-apk.yml
```

## Roadmap

- [x] Onboarding, profil, dan PIN lock 6 digit
- [x] Persistensi data lokal dan notifikasi
- [x] Statistik pengeluaran harian dan ekspor PDF
- [x] Lokalisasi Bahasa Indonesia/English
- [x] Mode gelap dan pengaturan akun
- [ ] Sinkronisasi cloud dan multi-perangkat
- [ ] Unlock biometrik
- [ ] Tagihan berulang dan pengingat terjadwal
- [ ] Ekspor CSV/Excel
- [ ] Widget beranda dan budget alert

## Kontribusi

Kontribusi, ide, dan laporan bug sangat diterima. Silakan buka **issue** untuk berdiskusi, atau fork repository ini dan ajukan **pull request**.

Untuk perubahan besar, buka issue terlebih dahulu agar arah implementasinya bisa dibahas bersama.

## Lisensi

Proyek ini dibuat untuk keperluan pembelajaran dan portofolio. Belum ada lisensi open source yang ditetapkan; untuk penggunaan komersial atau distribusi ulang, silakan hubungi pemilik repositori.

---

<div align="center">
  <sub>Dibuat dengan Kotlin, Jetpack Compose, dan perhatian pada detail.</sub>
  <br/>
  <a href="https://github.com/Firatzzz">@Firatzzz</a>
</div>
