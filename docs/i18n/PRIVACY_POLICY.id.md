# Kebijakan Privasi — SaponiLab

**Tanggal Berlaku:** 27 Desember 2026  
**Aplikasi:** SaponiLab (`com.northfield.saponilab`)  
**Pengembang:** Northfield Software LTD  
**Alamat Terdaftar:** 89 Queens Head Road, Birmingham, Inggris Raya  
**Email Kontak:** maanindersinghsidhu@gmail.com

---

## 1. Arsitektur yang Diprioritaskan Offline

SaponiLab dirancang sebagai buku besar formulasi sabun dan lilin botani yang **diprioritaskan offline**. Semua fitur inti—termasuk perhitungan alkali saponifikasi (NaOH, KOH, hibrida alkali ganda), pemprofilan asam lemak 86 minyak, penskalaan beban wangi lilin, hitung mundur rak pengeringan, perhitungan COGS satuan, widget layar beranda Glance, cadangan CSV/JSON, dan kartu kerja yang dapat dicetak—beroperasi secara lokal di perangkat Android Anda tanpa memerlukan koneksi internet atau akun pengguna.

## 2. Data yang Disimpan Secara Lokal di Perangkat Anda

Secara default, formulasi yang Anda simpan, spesifikasi minyak/lilin kustom, tanggal mulai pengeringan, dan preferensi studio (nama merek studio, satuan massa/suhu, simbol mata uang, dan pengaturan tema) disimpan secara eksklusif dalam penyimpanan lokal Android (database Room SQLite dan Jetpack DataStore) di dalam sandbox aplikasi pribadi SaponiLab.

- **Zero SDK Iklan:** SaponiLab tidak berisi jaringan iklan pihak ketiga atau pelacak perilaku.
- **Zero Penjualan Data:** Northfield Software LTD tidak pernah menjual, menyewakan, atau membagikan formulasi atau informasi pribadi Anda kepada broker data.

## 3. Pemindai Dokumen SDS & IFRA AI Opsional (Atelier Pro)

Jika Anda membuka **Atelier Pro** dan memilih untuk mengurai Lembar Data Keselamatan (SDS) pemasok, kutipan sertifikat IFRA, atau faktur bahan:

- **Pemilihan Foto Tanpa Izin Luas:** SaponiLab menggunakan Pemilih Foto Android sistem (`PickVisualMedia`), sehingga aplikasi tidak pernah meminta akses luas ke perpustakaan foto atau penyimpanan kamera Anda.
- **Pemrosesan Sementara:** Hanya kutipan teks atau foto dokumen tertentu yang Anda kirimkan secara eksplisit yang ditransmisikan melalui TLS ke **Firebase AI Logic (Gemini 2.5 Flash)** semata-mata untuk mengekstrak bidang keamanan formulasi terstruktur (beban aman kulit maksimum, beban lilin, titik nyala, dan biaya satuan). SaponiLab tidak menyimpan gambar SDS yang diunggah di server eksternal.

## 4. Cadangan Studio Cloud Opsional & Sinkronisasi Multi-Perangkat (Atelier Pro)

Sinkronisasi cloud benar-benar bersifat **opsional**:

- Jika Anda memilih **Masuk dengan Google** melalui Android Credential Manager, SaponiLab mengotentikasi akun Anda melalui **Firebase Authentication** menggunakan penyewa Identity Platform terisolasi (`saponi-lab-4km8q`).
- Saat Anda mengetuk **Cadangkan ke Cloud**, catatan batch yang Anda simpan dienkripsi dalam perjalanan (HTTPS/TLS) dan disimpan di bawah ID pengguna yang diautentikasi (`users/{uid}/batches`) dalam database Cloud Firestore yang terisolasi (`saponi-lab`).
- Anda dapat keluar kapan saja dari **Atelier Pro -> Sinkronisasi Cloud Studio Opsional** atau meminta penghapusan permanen catatan yang disinkronkan cloud dengan mengirim email ke `maanindersinghsidhu@gmail.com`.

## 5. Google Play Billing

Langganan opsional **Atelier Pro** dan pembukaan kunci seumur hidup diproses langsung oleh **Google Play Billing**. Northfield Software LTD tidak pernah menerima atau menyimpan nomor kartu kredit, detail bank, atau kredensial pembayaran Anda.

## 6. Hak Anda & Penghapusan Data

- **Data Lokal:** Anda dapat menghapus masing-masing batch yang disimpan di dalam ruang kerja Pengeringan & Biaya atau menghapus semua data aplikasi lokal kapan saja melalui **Pengaturan Android -> Aplikasi -> SaponiLab -> Penyimpanan -> Hapus Data** (atau dengan menghapus instalasi aplikasi).
- **Data Cloud & Permintaan:** Untuk meminta akses ke atau penghapusan data cadangan cloud opsional, atau untuk pertanyaan privasi apa pun di bawah UK GDPR / EU GDPR / CCPA, hubungi **Northfield Software LTD** di `maanindersinghsidhu@gmail.com`.
