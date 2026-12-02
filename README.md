# HABITRA

Aplikasi pelacak kebiasaan pribadi untuk Android yang dibangun tanpa akun, tanpa server, dan tanpa gamifikasi.

Kebanyakan *habit tracker* memperlakukan penggunanya seperti mesin pencetak streak: sekali bolong, angka kembali ke nol, lalu muncul rasa malas untuk membuka aplikasi lagi. Habitra berangkat dari cara kerja yang lebih masuk akal. Fokusnya ada pada dua hal: menjaga ritme harian lewat target mini saat hari sedang berat, dan menghitung konsistensi jangka panjang menggunakan *Exponential Moving Average* (EMA) agar satu hari terlewat tidak langsung menghancurkan progres berminggu-minggu.

Semua data tinggal di perangkat melalui SQLite (Room). Tidak ada login, tidak ada pelacak analitik, dan tidak ada koneksi internet yang dibutuhkan untuk menjalankan fungsi utamanya.

---

## Cara Kerja Sistemnya

Daripada menumpuk daftar tugas panjang dari pagi sampai malam, Habitra membagi kebiasaan ke dalam blok rutinitas (*Pagi*, *Siang*, *Sore*, *Malam*) dan mengaitkannya dengan identitas yang ingin dibangun.

- **Target Mini & Target Ideal.** Setiap kebiasaan punya dua ambang batas. Kalau target idealmu membaca 20 halaman sehari tapi malam itu mata sudah berat, membaca 2 halaman (target mini) tetap dihitung sah dengan bobot skor `0.75` berbanding `1.0` untuk target ideal.
- **Skor Kekuatan Kebiasaan (EMA).** `HabitStrengthCalculator` memakai faktor pemulusan `0.15` untuk menghitung otomatisitas kebiasaan dari rentang `0%` sampai `100%`. Hari yang terlewat menurunkan skor secara bertahap, jadi kebiasaan yang sudah dibangun 30 hari tidak langsung terasa sia-sia gara-gara satu hari yang berantakan.
- **Identity Vote.** Setiap penyelesaian kebiasaan menyumbang satu poin suara untuk identitas terkait, sehingga catatan harian terasa seperti akumulasi bukti diri ketimbang sekadar mencentang kotak.
- **Estetika AMOLED Tanpa Distraksi.** Kanvas utama memakai hitam murni `#000000`, kartu `#101010`, permukaan elevasi `#191919`, garis tepi `#242424`, dan aksen hijau zamrud `#76D6A0` yang hanya muncul saat aksi selesai. Ukuran huruf minimum dikunci di `14sp` ke atas supaya tetap nyaman dibaca.

---

## Status Proyek Saat Ini

Sprint frontend MVP v1.0 sudah berjalan: enam layar utama terhubung ke Room lewat ViewModel dan `HabitRepository`, tanpa framework DI.

Yang sudah ada di kode:
- Skema database Room v3: `Habit`, `HabitLog` (dengan `identityIdSnapshot`), `Identity`, dan `AppSettings` satu baris, lengkap dengan `Migration` 1→2 dan 2→3.
- `HabitRepository` sebagai satu pintu tulis/baca, dengan `withTransaction` untuk perubahan counter dan level completion.
- `EffectiveDateProvider` (custom day reset, default 03:00) dan `HabitStrengthCalculator` (EMA, current streak, best streak) yang diuji lewat unit test JVM.
- Layar: Hari Ini (kartu binary & counter, blok rutinitas yang bisa dilipat, empty state), Tambah/Edit Habit (validasi inline), Dashboard (overview, identity scorecard, heatmap 90 hari, habit strength, pattern analytics), Detail Kebiasaan (streak, distribusi, kalender bulanan), dan Pengaturan (day reset, reminder switch, arsip).
- Navigasi type-safe `NavHost`; bottom bar hanya muncul di tiga tab utama.

Yang menyusul berikutnya: pengingat lokal via WorkManager, ekspor/impor cadangan JSON, layar kelola identitas, dan heatmap 365 hari (v1.1).

---

## Teknologi & Struktur Kode

Proyek ini memakai modul tunggal (*single-module*) dengan pemisahan paket per lapisan (`core`, `data`, `domain`, `ui`):

| Komponen | Versi / Detail |
|---|---|
| Bahasa & JDK | Kotlin `2.0.21` · Java `21` |
| UI | Jetpack Compose (BOM `2024.11.00`) · Material 3 |
| Target SDK | Android 15 (API `35`) · Minimum Android 8.0 (API `26`) |
| Persistensi | Room `2.6.1` via KSP `2.0.21-1.0.28` |
| Navigasi & Asinkron | Navigation Compose `2.8.4` · Coroutines `1.9.0` · Kotlinx Serialization `1.7.3` |
| Build Tool | AGP `8.7.3` · Gradle `8.11.1` (Version Catalog di `gradle/libs.versions.toml`) |

```text
app/src/main/java/com/habitra/app/
├── core/designsystem/   # Token warna AMOLED, tipografi >= 14sp, HabitraTooltip
├── data/local/          # HabitraDatabase, DAO, dan Entity Room
├── domain/              # Model, enum blok rutinitas, HabitValidator, HabitStrengthCalculator
└── ui/                  # NavDestination, HabitraBottomNav, TodayScreen, DashboardScreen, SettingsScreen
```

---

## Setup Setelah Clone di Device Baru

File konfigurasi lokal seperti `local.properties`, folder cache `.gradle/`, dan hasil build tidak ikut disimpan di repositori. Setelah melakukan clone di komputer baru, Gradle Wrapper (`gradlew`) akan otomatis mengunduh Gradle `8.11.1` beserta seluruh dependensi di `gradle/libs.versions.toml` saat build pertama dijalankan.

```bash
git clone <url-repositori-ini>
cd habitra
```

Pilih salah satu alur sesuai editor yang kamu pakai:

**Pakai Android Studio:** Buka folder `habitra` lewat menu *Open*. Android Studio akan membuatkan `local.properties` otomatis dan menawarkan unduhan Android SDK Platform `35` jika belum terpasang di mesin tersebut.

**Pakai VS Code, Antigravity, atau Terminal:** Pastikan JDK `21` dan Android SDK (`platforms;android-35`, `build-tools;35.0.0`, serta `platform-tools`) sudah terpasang. Setelah itu, set `ANDROID_HOME` di environment sistem atau buat file `local.properties` di root proyek:

```properties
sdk.dir=/path/ke/Android/Sdk
```

Untuk verifikasi awal, jalankan kompilasi debug dari terminal:

```bash
./gradlew assembleDebug
```

Hasil kompilasi tersimpan di `app/build/outputs/apk/debug/app-debug.apk`. Jika ingin langsung memasangnya ke emulator atau ponsel yang terhubung lewat ADB, jalankan `./gradlew installDebug`.
