# SaponiLab

**SaponiLab** (`com.northfield.saponilab`) adalah buku besar apotek botani yang diprioritaskan offline dan kalkulator formulasi presisi yang dibangun untuk pembuat sabun artisan dan pembuat lilin.

---

## Fitur Utama

### 1. Kalkulator Saponifikasi (Sabun)
- **Dukungan NaOH, KOH & Alkali-Ganda**: Formulasikan batch proses dingin dan panas dengan presisi kimia mutlak.
- **85+ Minyak Dasar**: Basis data minyak komprehensif dengan pemprofilan asam lemak otomatis.
- **Radar Kualitas Batang 6-Sumbu**: Visualisasikan karakteristik batang secara instan (kekerasan, pembersihan, pengkondisian, berbusa, krim, indeks yodium).
- **Superfat & Diskon Air**: Rasio air-ke-minyak dan persentase superfat yang sepenuhnya dapat disesuaikan.

### 2. Studio Formulasi Lilin
- **Perhitungan Beban Wangi**: Rasio lilin-ke-wangi yang tepat ($W = T / (1 + f)$).
- **Penskalaan Multi-Wadah**: Skalakan bobot lilin dan sumbu secara mulus di beberapa cetakan.
- **Panduan Suhu Tuang Lilin**: Data referensi di 14+ keluarga lilin (kedelai, lilin lebah, parafin, kelapa, sawit).

### 3. Kekuatan Super Android Asli
- **Widget Hitung Mundur Rak Pengeringan (Glance)**: Pantau hitung mundur pengeringan untuk batch sabun dan lilin aktif langsung di layar beranda Anda.
- **Ubin Pengaturan Cepat**: Langsung luncurkan pengatur waktu batch.
- **Pintasan Aplikasi**: Mulai cepat formulasi sabun atau lilin baru dari peluncur Anda.

### 4. Alat Bisnis & Ekspor
- **Buku Besar COGS Batch**: Lacak biaya satuan minyak, alkali, minyak wangi, dan kemasan.
- **Harga Margin**: Hitung harga grosir dan eceran dengan markup yang disarankan.
- **Ekspor**: Ekspor formula dan catatan batch ke CSV, JSON, dan kartu kerja yang dapat dicetak.

### 5. Atelier Pro (Peningkatan Opsional)
- **Pemindai SDS & IFRA AI**: Didukung oleh Gemini 2.5 Flash untuk mengurai lembar keselamatan wewangian.
- **Lembar INCI Studio Bermerek**: Hasilkan lembar formulasi PDF profesional.
- **Sinkronisasi Multi-Perangkat**: Cadangan cloud aman melalui Firebase Firestore.

---

## Privasi & Jaminan Offline
- **100% Diprioritaskan Offline**: Perhitungan inti dan buku besar batch tidak memerlukan koneksi internet.
- **Bebas Iklan**: Ruang kerja artisan yang bersih dan bebas gangguan.
- **Tanpa Masuk Paksa**: Gunakan secara instan tanpa batasan pendaftaran akun.

---

## Membangun dari Sumber

```bash
# Klon atau buka repositori di D:\App Factory\apps\saponi-lab
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

---

## Lisensi
Dilisensikan di bawah **Lisensi Apache 2.0**. Dikembangkan oleh **Northfield Software LTD**.
