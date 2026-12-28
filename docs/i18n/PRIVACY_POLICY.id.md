# Kebijakan Privasi — HearthCycle

**Tanggal Efektif:** 28 Desember 2026  
**Pengembang:** Northfield Software LTD (Maani Singh)  
**Alamat:** 89 Queens Head Road, Birmingham, UK  
**Kontak:** maanindersinghsidhu@gmail.com  
**URL Web:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hearth-cycle

## 1. Penyimpanan Data Berbasis Lokal (Local-First)
HearthCycle menyimpan properti rumah Anda, tugas pemeliharaan musiman, nomor model/seri peralatan, spesifikasi bahan habis pakai, dan catatan servis secara lokal di perangkat Anda menggunakan Android Room dan DataStore. Anda dapat menggunakan jadwal pemeliharaan offline lengkap, pengukur masa pakai, pemberitahuan lokal, dan ekspor CSV/JSON tanpa membuat akun.

## 2. Sinkronisasi Cloud &amp; Autentikasi Opsional (Pro)
Jika Anda memilih untuk masuk dengan Google di Pengaturan, HearthCycle menggunakan Firebase Authentication (terisolasi penyewa) dan Cloud Firestore secara ketat untuk menyinkronkan catatan rumah tangga Anda di seluruh perangkat Anda. Anda dapat keluar kapan saja.

## 3. Pemindai Pelat Nama CameraX &amp; Gemini 2.5 Flash Opsional (Pro)
Akses kamera (`android.permission.CAMERA`) diminta hanya saat Anda membuka Pemindai Spesifikasi Pelat Peringkat. Foto yang Anda ambil atau pilih dianalisis hanya pada tindakan eksplisit Anda untuk mengekstrak produsen, model, nomor seri, dan dimensi filter, dan tidak digunakan untuk iklan.

## 4. Pemberitahuan
Izin pemberitahuan (`android.permission.POST_NOTIFICATIONS`) digunakan semata-mata untuk mengirimkan pengingat pemeliharaan lokal dengan tindakan "Tandai Selesai" dan "Tunda 7h".

## 5. Tanpa Iklan &amp; Tanpa Pelacak Pihak Ketiga
HearthCycle tidak berisi SDK periklanan dan tidak ada pelacak analitik perilaku pihak ketiga.

## 6. Portabilitas &amp; Penghapusan Data
Anda dapat mengekspor binder lengkap Anda ke CSV atau JSON kapan saja, menghapus sistem atau tugas individual di dalam aplikasi, atau mengirim email ke `maanindersinghsidhu@gmail.com` untuk permintaan penghapusan data akun cloud.