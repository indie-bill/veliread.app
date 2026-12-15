---
title: "The shelf that insisted on being full"
summary: "A fresh install, an empty Downloads folder, and the library still showed one book. The empty state everyone designs for is unreachable when the app quietly plants a sample on the shelf — and the fix was not a better empty screen, it was removing the book nobody asked for."
date: "2026-10-22"
order: 10
readingMinutes: 6
language: "id"
---

Aplikasi pembaca harus punya jawaban untuk hari ia bertemu orang yang tidak punya buku. Semua orang merancang jawaban itu: ilustrasi, kalimat, tombol. Punya kami ada di kode selama berminggu-minggu sebelum kami bisa melihatnya. Raknya tidak pernah cukup lama kosong untuk merendernya.

## Rak satu buku

Ujinya sederhana. Ambil pemasangan baru di emulator bersih, beri folder Unduhan yang kosong, buka pustaka, dan pastikan keadaan kosong muncul. Itu tidak pernah muncul. Lencana hitungannya menyebut 1. Kisinya menampilkan kartu. Judulnya *Alice's Adventures in Wonderland*.

Kami menghapus filenya. Masih 1. Kami membersihkan data aplikasi. Masih 1. Kami menghapus direktori profil yang dijaga aplikasi di penyimpanan bersama, karena aplikasi ini menyimpan pengaturannya di luar kotak pasirnya sendiri dan bertahan dari pemasangan ulang dengan cara itu. Masih 1, dan kini filenya muncul kembali di disk, byte demi byte, dengan stempel waktu baru.

Bukunya lahir kembali di setiap peluncuran.

## Apa yang sebenarnya terjadi

Pekerja pemindaian punya cadangan untuk pemindaian yang tidak mengembalikan apa pun: ia membongkar sampel bawaan dari aset aplikasi sendiri, menyalinnya ke folder sementara aplikasi, dan mengindeksnya. Logika dari hulu, diwarisi borongan. Bagi fork, itu punya satu efek terlihat dan satu efek tak terlihat.

Efek terlihatnya, setiap pengguna baru menerima buku yang tidak pernah mereka unduh. Tidak berbahaya, kata orang, kecuali pustaka adalah tempat orang mengurasi, dan buku yang muncul entah dari mana terbaca sebagai bug meski disengaja.

Efek tak terlihatnya lebih penting. Keadaan kosong kami terpasang pada "daftarnya kosong", dan daftarnya tidak akan pernah bisa kosong. Setiap uji layar kosong adalah uji benihnya. Kami telah memverifikasi layar yang tidak ada di produksi.

## Pembalikannya

Kami mengira keadaan kosong tinggal satu baris kode dari selesai. Ia justru dua minggu dan satu pengejaran akar masalah, dan pekerjaan yang benar-benar penting adalah penghapusan: membuang blok penaburan sepenuhnya. Raknya kini tetap kosong saat kosong, keadaan kosongnya dirender, dan ia membawa satu aksi — *Tambahkan folder* — yang justru satu-satunya yang dibutuhkan orang tanpa buku berikutnya.

Ada kebiasaan di sini yang layak disebut. Saat keadaan yang dirancang tak terjangkau, pertanyaan pertama seharusnya bukan "mengapa desainnya salah" melainkan "apa yang menahan keadaan tetap terbuka". Kami memperbaiki layar kosong dua kali sebelum menemukan penaburnya. Tak satu pun perbaikannya bisa diamati.

## Apa yang tidak diselesaikannya

Rak kosong bukan satu-satunya keadaan di mana pembaca bisa terdampar. Kelas bug yang sama — cadangan yang mengisi keadaan yang ingin dikosongkan perancang — bisa hidup di tab markah, di hasil pencarian, di daftar terbaru. Kami menemukan dan memperbaiki varian pencariannya dalam lintasan yang sama: pencarian tanpa hasil menampilkan pesan "tidak ada buku", memberi tahu orang dengan pustaka penuh bahwa bukunya hilang. Prinsipnya sama. Keadaannya hanya berbeda sampai Anda melihatnya.

## Keputusan produknya

Aplikasi pembaca tidak perlu menanam buku untuk bersikap ramah. Rak yang mengatakan apa yang dibutuhkannya — satu folder, satu ketukan — lebih ramah daripada yang mengarang konten. Setiap cadangan "membantu" yang menambah data yang tidak diminta orang layak mendapat audit yang sama: keadaan apa yang ditahannya terbuka, dan siapa yang meminta datanya.
