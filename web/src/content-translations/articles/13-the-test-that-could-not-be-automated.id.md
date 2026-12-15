---
title: "The test that could not be automated"
summary: "Four stages, each needing a beat the device could not guarantee, and a permission prompt that hijacked every tap. The bookmark flow works - it is verified by hand. What failed was the attempt to make the machine say so, and the honest move was to let the gate stay smaller."
date: "2026-10-27"
order: 13
readingMinutes: 6
language: "id"
---

Suite asap adalah janji: setiap jalannya hijau mengatakan jalur ini masih berfungsi. Begitu sebuah pemeriksaan gagal karena alasan yang bukan produknya, janjinya pecah dengan cara terburuk — jalannya melaporkan bug di tempat yang tak ada, dan orang yang membaca laporannya belajar tidak memercayainya.

Alur markah mengajarkan ini dalam empat tahap.

## Alurnya

Menambahkan markah di pembaca butuh empat langkah: tekan lama sebuah kata, buka panel pilihan dengan tombol titik tiga, ketuk baris markah, konfirmasi di dialog yang menyebut halamannya. Setiap langkah diverifikasi dengan tangan dulu. Setiap langkah berfungsi.

Mengotomatiskannya berarti mengemudikan keempatnya dengan waktu tetap di emulator yang baru selesai menjalankan sisa suite. Pilihannya butuh tekan lama yang harus mendarat di teks; panelnya butuh sejenak untuk terbuka; dialognya butuh iramanya sendiri. Lewatkan satu irama dan ketukan berikutnya mendarat di hal yang salah — dan kegagalannya terlihat persis seperti produk lupa cara menambah markah.

## Pembajakannya

Ada kegagalan kedua yang sama sekali tidak ada hubungannya dengan aplikasi. Ketukan salah sebelumnya telah meluncurkan asisten pencarian, dan ia mulai meminta akses kontak. Permintaannya kembali setiap kali ditutup, dan setiap ketukan suite selama itu terbuka masuk ke permintaan alih-alih ke aplikasi. Di emulator tanpa root tak ada cara bersih menyingkirkan pemintanya; lingkarannya harus ditutup dengan memberi izin dan membiarkannya diberikan.

Lingkungan uji yang bisa dibajak dialog izin bukan tempat untuk pemeriksaan peka waktu.

## Keputusannya

Pemeriksaannya dicabut, dan alasannya ditulis di samping tempat ia seharusnya tinggal. Alurnya tetap terverifikasi — dengan tangan, langkah demi langkah, dengan buktinya di buku catatan. Gerbang yang selalu merah lebih buruk daripada tanpa gerbang: orang berhenti membaca laporannya, dan satu-satunya kegagalan nyata akhirnya bersembunyi di antara kebisingan.

Ada bentuk umum di sini. Otomatisasi bernilai sejauh kegagalannya bisa dipercaya maknanya. Saat kegagalan bisa berarti "produknya rusak" atau "perangkatnya lelah" dengan kemungkinan sama, pemeriksaannya milik kolom manual sampai lingkungannya bisa membedakan keduanya.

## Apa yang tidak diselesaikannya

Memensiunkan pemeriksaan tidak sama dengan menutup jalurnya. Alur markah kini punya tekanan otomatis lebih sedikit daripada sebelas pemeriksaan lain, dan itu celah nyata. Ia akan tertutup saat suite berjalan di perangkat di mana tekan lama adalah tekan lama dan permintaan izin adalah peristiwa yang suite itu sendiri buka.

## Keputusan produknya

Suite ada untuk menangkap regresi, bukan untuk menghasilkan angka hijau. Gerbang jujur yang lebih kecil mengalahkan yang lebih besar yang berbohong. Setiap pemeriksaan mendapat tempatnya dengan gagal hanya saat produknya memang pantas.
