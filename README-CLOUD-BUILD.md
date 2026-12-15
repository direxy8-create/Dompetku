# Build APK lewat browser (GitHub Actions)

1. Buat repository baru di https://github.com/new (nama: DompetKu; pilih Private jika diinginkan).
2. Ekstrak ZIP proyek ini. Unggah seluruh isi folder `DompetKuAndroid` ke repository GitHub dengan menu **Add file → Upload files**. Pastikan folder `.github/workflows` ikut terunggah dan file `build-apk.yml` berada di dalamnya.
3. Buka tab **Actions** di repository. Jika diminta, pilih **I understand my workflows, go ahead and enable them**.
4. Pilih workflow **Build DompetKu APK**, tekan **Run workflow**, lalu **Run workflow** sekali lagi.
5. Tunggu sampai proses selesai dengan tanda centang hijau.
6. Buka hasil run tersebut, gulir ke **Artifacts**, lalu unduh **DompetKu-APK**.
7. Ekstrak file ZIP artifact dan instal `app-debug.apk` di POCO X7 Pro. Jika Android meminta, izinkan Chrome/File Manager memasang aplikasi dari sumber tersebut.

Catatan: GitHub Actions membangun APK debug yang dapat dipasang untuk penggunaan pribadi. Jangan bagikan APK debug sebagai rilis publik.
