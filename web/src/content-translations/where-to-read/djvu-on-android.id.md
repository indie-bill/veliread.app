---
title: "DJVU on Android: the format that scans better than PDF"
description: "DJVU exists because scanned pages are images, not text, and PDF stores them badly. The format is smaller, faster on old phones, and supported by fewer readers than it deserves."
category: "Where to Read"
pubDate: "2026-11-17"
authorNote: "Kept DJVU support in the fork because scanned academic books still arrive in this format."
readingMinutes: 7
related: ["choosing-an-android-ebook-reader"]
---

File DJVU adalah buku pindaian yang dikodekan untuk cara pindaian sebenarnya terlihat: sebagian besar kertas putih, sedikit tinta, dan latar yang berulang. Formatnya dirancang di AT&T pada 1990-an tepat untuk ini, dan untuk jenis buku tertentu ia masih mengalahkan PDF di ponsel dengan selisih lebar.

## Di mana DJVU masih menang

Buku akademik 300 halaman hasil pindaian sebagai PDF sering 60 sampai 200MB. Buku yang sama sebagai DJVU biasanya 5 sampai 20MB, dan halamannya dirender lebih cepat di perangkat lama karena dekodernya bekerja lebih sedikit. Di ponsel dengan RAM 3GB dan chip kelas menengah, selisih itu adalah perbedaan antara buku yang bisa dipakai dan indikator kemajuan yang berputar.

DJVU juga menangani lapisan teks lebih baik dalam satu kasus tertentu: OCR yang diterapkan pada halaman pindaian bisa disimpan di samping gambarnya, jadi bukunya tetap bisa dicari tanpa ditata ulang.

## Di mana ia kalah

Hampir di semua tempat lain. Tak ada cara arus utama membuat file DJVU — Anda butuh `djvulibre` dan alur pemindaian. Mengedit bukan sesuatu yang ada. Pemilihan teks hanya berfungsi saat lapisan OCR ada, dan bahkan begitu tata letak teksnya tidak dipertahankan. Dan jumlah aplikasi Android yang membukanya kecil, yang merupakan masalah nyata formatnya.

## Pembaca Android mana yang membuka DJVU

Librera dan fork-nya OmniShelf keduanya membuka DJVU, memakai dekoder native. KOReader mendukungnya di sebagian besar build. Moon+ Reader tidak. Jika DJVU bagian dari pustaka Anda, satu baris itu mempersempit pilihannya menjadi dua atau tiga aplikasi.

## Mengonversi DJVU ke PDF

Mungkin, dan pilihan wajar jika Anda harus memakai pembaca tanpa dukungan DJVU — alat biasanya `ddjvu` dari djvulibre:

```
ddjvu -format=pdf -quality=85 book.djvu book.pdf
```

Perkirakan filenya tumbuh tiga sampai sepuluh kali. Halaman pindaiannya kini disimpan sebagai gambar dengan kompresi kurang efisien, yang justru masalah yang DJVU diciptakan untuk menyelesaikannya.

## Saat ponsel adalah perangkat yang salah untuk filenya

Pindaian A4 300 halaman tidak nyaman di layar 6 inci, apa pun formatnya. Jika Anda membaca DJVU secara rutin, perangkat tinta elektronik atau tablet akan melayani Anda lebih baik daripada aplikasi ponsel apa pun — formatnya baik, layarnya yang menjadi kendala. Untuk pemakaian sesekali, pembaca yang membuka DJVU tanpa konversi cukup.
