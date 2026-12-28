# HearthCycle (Indonesian)

**Jadwal pemeliharaan rumah musiman, pengatur waktu masa pakai HVAC &amp; anoda, dan binder nomor seri peralatan — dibangun dengan prioritas offline untuk pemilik rumah.**

## Fitur Utama
- **Almanak Zona Sistem &amp; Perawatan Musiman:** Lacak pemeliharaan Musim Semi, Musim Panas, Musim Gugur, dan Musim Dingin di HVAC &amp; Udara, Pipa &amp; Air, Atap &amp; Eksterior, serta Kelistrikan &amp; Keselamatan.
- **Notifikasi Pemeliharaan yang Dapat Ditindaklanjuti:** Pengingat mencakup filter yang tepat dan spesifikasi bahan habis pakai (misalnya, `16x25x1 MERV 11`) dengan tombol **Tandai Selesai** dan **Tunda 7h** satu ketukan langsung di laci notifikasi.
- **Pengukur Sisa Usia Pakai (RUL):** Pantau usia peralatan dan perkiraan tahun penggantian untuk tungku, batang anoda pemanas air, atap arsitektural, and pompa sump Anda.
- **Binder Spesifikasi Peralatan &amp; Portabilitas CSV/JSON:** Simpan nomor model, nomor seri, catatan garansi, dan ekspor cadangan CSV atau JSON portabel kapan saja tanpa penguncian.
- **Widget Beranda Jetpack Glance:** Lihat 3 pekerjaan rumah tangga Anda berikutnya langsung di layar beranda Android Anda.
- **HearthCycle Pro (Opsional):** Buka kunci OCR pelat nama CameraX Gemini 2.5 Flash, sinkronisasi cloud rumah tangga multi-properti, Dossier Layanan Rumah PDF Pembeli/Penjualan Kembali bermerek, dan perkiraan CapEx 10 tahun.

## Jaminan Privasi
- Pelacakan pemeliharaan inti, pengukur masa pakai, pengingat, dan cadangan CSV/JSON berjalan **100% offline** tanpa iklan dan tanpa pendaftaran wajib.
- Masuk Google opsional dan Sinkronisasi Cloud Firebase secara ketat bersifat opsional di bawah Pengaturan.

## Bangun dari Sumber
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## Lisensi
Apache License 2.0 — Northfield Software LTD (`maanindersinghsidhu@gmail.com`).