# DompetKu — Android

Aplikasi pencatat keuangan native Android menggunakan Kotlin + Jetpack Compose.

## Fitur
- Dashboard saldo, pemasukan, dan pengeluaran.
- Tambah transaksi pemasukan/pengeluaran dan kategori.
- Riwayat transaksi dengan tombol hapus per transaksi.
- Laporan bulanan dengan filter bulan/tahun dan pengeluaran per kategori.
- Budget Masak dan Budget Bebas dengan progres, sisa anggaran, serta peringatan jika melewati batas.
- Tabungan terkunci dengan PIN 4–6 angka, tambah tabungan, dan penarikan setelah verifikasi PIN.
- Data disimpan secara lokal di HP (tanpa akun/internet).

## Membuat APK dari HP menggunakan AndroidIDE
1. Instal AndroidIDE dari sumber resminya dan buka aplikasinya.
2. Ekstrak `DompetKuAndroid.zip` ke penyimpanan HP.
3. Di AndroidIDE pilih **Open Project** lalu pilih folder `DompetKuAndroid` (folder yang berisi `settings.gradle.kts`).
4. Tunggu proses sinkronisasi Gradle dan pemasangan komponen SDK jika diminta. Internet diperlukan pada proses pertama.
5. Jika folder proyek belum memiliki file `gradlew`, buka Terminal di AndroidIDE pada folder proyek dan jalankan `gradle wrapper --gradle-version 8.9`.
6. Jalankan `./gradlew assembleDebug` dari Terminal, atau gunakan menu Build AndroidIDE untuk membuat APK.
7. Setelah berhasil, APK ada di `app/build/outputs/apk/debug/app-debug.apk`.
8. Buka APK tersebut dari File Manager, izinkan instalasi dari sumber ini jika Android meminta, lalu instal.

Minimum Android 6.0 (API 23). Proyek ini adalah source project Android; APK belum dikompilasi di lingkungan ini karena Android SDK/Gradle tidak tersedia di sini.
