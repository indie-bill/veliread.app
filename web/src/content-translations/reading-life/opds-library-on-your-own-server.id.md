---
title: "How to set up an OPDS library on your own server"
description: "OPDS is a catalogue format, not a store: a plain feed of books that any compatible reader can browse. Here is a working setup with Calibre-Web, what the reader sees, and the security details that matter."
category: "Where to Read"
pubDate: "2026-12-04"
authorNote: "Runs one on a home server and reads from it on the commute."
readingMinutes: 9
related: ["epub-mobi-azw3-which-to-keep", "choosing-an-android-ebook-reader"]
---

OPDS singkatan dari Open Publication Distribution System: umpan Atom yang mendaftar buku dan tautan untuk mengunduhnya. Itu bagian dari "toko buku" yang dilucuti pembayaran, akun, dan rekomendasinya — hanya katalog yang bisa dijelajahi pembaca Anda.

Untuk apa repot-repot? Karena ia mengubah folder file menjadi pustaka yang bisa dijangkau dari mana saja, dengan sampul, penulis, dan seri, tanpa mengunggah apa pun ke perusahaan.

## Yang Anda butuhkan

- Mesin yang tetap menyala: server rumah, NAS, atau VPS kecil
- Buku Anda dalam satu direktori
- Satu aplikasi server yang berbicara OPDS
- Pembaca yang bisa menambahkan katalog OPDS (OmniShelf, KOReader, Moon+ dan beberapa lainnya)

## Penyiapan lima menit dengan Calibre-Web

Calibre-Web adalah pilihan paling umum: ia melayani pustaka Calibre lewat HTTP dan mengekspos OPDS di jalur yang stabil.

```
# 1. tempat untuk pustakanya
mkdir -p ~/books

# 2. jalankan (Docker ditunjukkan; instalasi Python berfungsi sama)
docker run -d --name calibre-web \
  -p 8083:8083 \
  -e PUID=1000 -e PGID=1000 \
  -v ~/calibre-library:/config \
  -v ~/books:/books \
  --restart unless-stopped \
  technosoft2000/calibre-web
```

Buka `http://server-anda:8083`, selesaikan wizard-nya, arahkan pustakanya ke `/books`. Katalog OPDS-nya ada di:

```
http://server-anda:8083/opds
```

Jika Anda ingin katalognya tanpa antarmuka web, COPS adalah alternatif yang lebih ringan: ia melayani folder Calibre sebagai OPDS dan tidak lebih, yang justru diinginkan sebagian orang.

## Menambahkannya ke pembaca

Di pembaca, pilih "Tambahkan katalog" (atau "OPDS"), dan masukkan URL di atas. Jika servernya di balik kata sandi, masukkan nama pengguna dan kata sandi yang sama di entri katalognya. Pembacanya akan menampilkan daftar yang bisa dijelajahi: berdasarkan penulis, seri, terbaru.

Mengambil buku mengunduhnya ke penyimpanan pembaca sendiri, di mana ia tetap tersedia offline — itulah inti katalog di ponsel.

## Detail keamanan yang benar-benar penting

**Jangan mengeksposnya ke internet terbuka tanpa TLS.** Taruh di balik proksi balik dengan sertifikat (Caddy dan Traefik melakukannya dalam beberapa baris), dan wajibkan kata sandi. Endpoint pustaka yang menjawab tanpa autentikasi adalah server file terbuka.

**Aktifkan autentikasi di aplikasinya sendiri.** Calibre-Web punya pengguna dan mode tamu; biarkan tamunya mati.

**Pilih VPN atau Tailscale untuk penggunaan pribadi.** Jika servernya hanya untuk Anda, jaringan lapisan pribadi berarti tak ada yang perlu diekspos dan tak ada sertifikat yang harus diperbarui.

**Cadangkan direktori pustakanya, bukan kontainernya.** Kontainernya sekali pakai; buku dan basis datanya tidak.

## Masalah umum

**Pembacanya menampilkan katalog kosong.** Hampir selalu soal garis miring di akhir: sebagian server mengekspos `/opds/` dan mengalihkan `/opds`, dan sebagian pembaca tidak mengikuti pengalihannya. Tambahkan garis miringnya.

**Sampulnya hilang.** Calibre menghasilkan sampul dari metadatanya. Jika file Anda ditambahkan dengan tangan, jalankan sekali unduhan metadata di servernya.

**Unduhan gagal pada file besar.** Sebagian proksi punya batas ukuran. Naikkan batasnya di proksi, bukan di pembacanya.

## Mengapa ini penting bagi pembaca

Katalog OPDS pribadi adalah kebalikan toko: tanpa rekomendasi, tanpa kunci, tanpa akun di mesin orang lain. Itu juga satu-satunya cara membaca antar perangkat tanpa menyerahkan pustakanya ke layanan cloud. Pembaca yang mendukungnya — dan ada beberapa yang bagus — membuat pustaka rumah benar-benar portabel.
