# Funderla – Aplikasi Manajemen Keuangan Personal (Android)

Aplikasi Android **Funderla** dibangun menggunakan **Kotlin + Jetpack Compose + Material 3** (arsitektur **MVVM** dengan `ViewModel + StateFlow`, **Navigation Compose**, dan **DataStore Preferences**) sesuai dengan dokumen PRD Funderla v1.0.

## Fitur Utama (6 Layar + Splash)

1. **Splash Screen**: Logo Funderla di atas latar lavender `#F1E9FF`, tampil 1,5 detik lalu masuk ke Beranda.
2. **Beranda (Layar 1)**: Sapaan dinamis sesuai waktu, kartu saldo gradien ungu dengan chip **Mata** untuk menyembunyikan saldo, 4 aksi cepat interaktif (**Transfer**, **Top Up**, **Bayar**, **Minta**) melalui bottom sheet, slider kartu **Investasi / Tabungan / Tagihan**, dan CTA ke **Lengkapi Profil**.
3. **Lengkapi Profil & Keamanan (Layar 2)**: Progress bar kelengkapan profil, avatar terverifikasi, kolom pencarian layanan/fitur, kartu **Aman & Terpercaya – Tingkat Premium**, grid **Kategori Hobi/Minat** multi-pilih, switch **Metode Pembayaran Utama**, dan tombol **Simpan & Lanjutkan**.
4. **Statistik (Layar 3)**: Kartu **Pengeluaran Bulan Ini** dengan pemilih bulan, filter kategori bulat (**Belanja**, **Edukasi**, **Hiburan**, **Investasi**), grafik batang vertikal 8 batang interaktif yang teranimasi, dan daftar transaksi terakhir.
5. **Eksplorasi Layanan & Tagihan (Layar 4)**: Pencarian kategori + filter status tagihan, banner promo **Hemat 20%**, grid layanan 4×2, daftar tagihan aktif (**Listrik**, **BPJS**, **Internet & TV Kabel**) dengan pembayaran via dialog konfirmasi, dan tombol **Tambah Transaksi Baru**.
6. **Target Finansial (Layar 5)**: Tab **Target Tabungan** & **Tabungan Bersama**, progress bar teranimasi, bottom sheet **Tambah Dana Target**, kartu **Investasi Masa Depan – Reksa Dana (+12,5% per tahun)**, dan tombol **Lihat Semua Target**.
7. **Profil & Pengaturan (Layar 6)**: Kartu profil **Ahmad Fauzi (Akun Terverifikasi)**, toggle **Notifikasi Instan**, **Keamanan & Biometrik / FaceID**, **Mode Gelap** (langsung mengubah tema dan tersimpan di DataStore), dialog pilihan **Bahasa**, dan dialog konfirmasi **Logout**.

## Struktur Proyek

```text
app/src/main/java/com/funderla/
├── data/
│   ├── models/Models.kt
│   ├── MockRepository.kt
│   └── SettingsDataStore.kt
├── ui/
│   ├── components/
│   ├── navigation/
│   ├── screens/
│   │   ├── splash/
│   │   ├── home/
│   │   ├── profile_setup/
│   │   ├── stats/
│   │   ├── explore/
│   │   ├── goals/
│   │   └── settings/
│   └── theme/
├── viewmodel/AppViewModel.kt
├── FunderlaApp.kt
└── MainActivity.kt
```

## Cara Menjalankan & Build APK

1. Buka folder proyek ini di **Android Studio** (tunggu Gradle sync selesai) dan tekan **Run (▶)** di emulator atau perangkat Android (`minSdk 26`, `targetSdk 35`).
2. Atau unduh **APK debug** hasil build otomatis di tab **Actions → Build Funderla Debug APK → Artifacts (`funderla-debug-apk`)** di repository GitHub ini.
