---
title: "CBZ and CBR on Android: what the format is and which readers open it"
description: "A CBZ is a ZIP file of images with a misleading name. That explains both why comic readers on phones look strange and why some apps refuse to open a file that is, technically, a valid archive."
category: "Where to Read"
pubDate: "2026-11-13"
authorNote: "Added comic archive support so that image-only CBZ files open without converting them first."
readingMinutes: 7
related: ["choosing-an-android-ebook-reader"]
---

Arsip komik adalah format yang paling disalahpahami di Android. CBZ adalah arsip ZIP berisi file gambar, opsional dengan `ComicInfo.xml` yang mendeskripsikan serinya, hasil mengganti nama `.zip` menjadi `.cbz`. CBR adalah hal yang sama dalam arsip RAR. Tak ada DRM, tak ada indeks, tak ada daftar isi — hanya halaman, dalam urutan abjad.

Kesederhanaan itulah alasan arsip komik portabel dan alasan pembaca tidak sepakat tentangnya.

## Mengapa sebagian aplikasi menolak arsip yang valid

Tiga alasan, semuanya umum:

**Saringan ekstensi.** Aplikasi yang hanya mengenali `epub`, `pdf`, dan `txt` tidak akan menampilkan filenya sama sekali, meski bisa membukanya sebagai ZIP berisi gambar.

**Urutan halaman.** Arsip dibaca dalam urutan sortir alami, jadi `page10.png` lebih dulu daripada `page2.png` dalam sortir numerik naif. Pembaca yang baik menyortir secara alami; yang buruk menampilkan halaman dalam urutan yang tampak acak.

**Memori.** Komik 200 halaman selebar 2.000 piksel bukan dokumen; itu album foto. Pembaca yang mendekode setiap halaman ke memori kehabisan memori. Yang mendekode satu halaman sekaligus tidak.

## Apa yang harus diperiksa sebelum berkomitmen pada pembaca

Buka komik dengan setidaknya 20 halaman dan periksa empat hal:

1. Apakah ia muncul di daftar file tanpa mengganti nama ekstensinya?
2. Apakah halamannya dalam urutan yang benar?
3. Apakah membalik halaman maju dan mundur tetap instan setelah halaman kesepuluh?
4. Apakah ia mengingat halaman tempat Anda berhenti, per file?

Poin keempat adalah tempat sebagian besar pembaca gagal diam-diam. Komik dibaca lewat banyak sesi singkat; jika pembaca selalu mulai di halaman satu, Anda akan berhenti memakainya.

## Haruskah dikonversi saja?

Mengonversi CBZ ke PDF tidak menyelesaikan apa pun di ponsel — Anda menukar format yang dipahami baik dengan yang lebih berat. Mengonversi ke EPUB lebih buruk: komik bukan teks, dan kontainer EPUB tata letak tetap menambah spesifikasi tanpa menambah fitur.

Satu-satunya konversi yang layak adalah mengganti nama `.cbr` menjadi `.cbz` saat arsipnya sebenarnya ZIP yang salah dilabeli alat lama. Periksa dengan penampil arsip apa pun: jika terbuka sebagai ZIP normal, ganti namanya.

## Pembaca Android mana yang menangani komik

Moon+ Reader, KOReader, Librera, dan OmniShelf semuanya membuka CBZ dan CBR. Perbedaannya ada pada urutan halaman, kecepatan balik halaman dengan gambar besar, dan apakah pembaca mengingat tempat Anda per file. Di ponsel, layarnya cukup kecil sehingga pembaca yang menyesuaikan halaman ke lebar dan membiarkan Anda mengetuk dua kali untuk memperbesar biasanya lebih nyaman daripada yang punya navigasi panel-demi-panel yang rumit.

Jika pustaka Anda komik *dan* buku, pilih pembaca yang melakukan keduanya dengan baik alih-alih memasang dua — berpindah aplikasi untuk satu format adalah gesekan yang Anda bayar di setiap sesi.
