---
title: "Thirty-four formats is not a feature, it is a promise about failure"
summary: "A format list is usually read as a score. It is better read as a statement about which parsers will run on your file, which of them are native code, and how the app behaves when the file is malformed."
date: "2026-10-20"
order: 8
readingMinutes: 8
language: "id"
---

Setiap aplikasi pembaca menerbitkan daftar format yang didukung, dan setiap daftar dibaca dengan cara yang sama: makin panjang makin baik. Angkanya diperlakukan sebagai skor kemampuan, seolah membuka empat puluh format berbeda secara berarti dari membuka tiga puluh.

Itu bukan skor. Itu pernyataan tentang parser mana yang akan berjalan pada file Anda, dan masing-masing parser itu punya cara gagalnya sendiri.

## Apa yang sebenarnya dihitung angka itu

Hitung ekstensinya dan satu pembaca akan melaporkan tiga puluh empat. Hitung mesin di belakangnya dan angkanya mendekati delapan belas, karena beberapa format berbagi parser: mesin yang sama membaca MOBI, AZW, AZW3, AZW4, PDB, dan PRC; mesin lain membaca CBZ dan CBR karena keduanya arsip penuh gambar.

Ekstensi itu murah. Satu parser yang menangani enam varian Kindle menghasilkan enam entri di daftar untuk satu bagian rekayasa. Itu tidak tidak jujur — itu enam format nyata yang mungkin dimiliki pembaca — tetapi menjelaskan mengapa angkanya tumbuh lebih cepat daripada kemampuannya.

## Empat jenis dokumen

Di balik daftar itu ada empat masalah yang benar-benar berbeda, dan perilakunya sama sekali tidak serupa:

**Dokumen tata letak tetap.** PDF, XPS, DJVU, arsip komik. Halamannya unitnya. Zoom, potong, dan kualitas rendering penting; reflow adalah transformasi opsional yang harus bisa dibalik, karena tata letak asli adalah identitas dokumen.

**Dokumen yang bisa ditata ulang.** EPUB, FB2, MOBI. Tidak ada halaman sampai pembaca membuatnya. Tipografi, pemisahan kata, dan pelacakan kemajuan adalah seluruh pengalamannya, dan CSS file itu sendiri bisa bertengkar dengan pengaturan aplikasi.

**Dokumen kantor.** DOCX, DOC, ODT, RTF. Dikonversi menjadi sesuatu yang terbaca, tidak dirender setia. DOCX dengan tabel kompleks tidak akan terlihat seperti di Word, dan berpura-pura sebaliknya adalah beban dukungan.

**Kontainer dan teks polos.** ZIP, TXT, HTML, Markdown. Sepele untuk diurai dan mudah salah secara halus — pengodean, akhir baris, dan fakta bahwa ZIP mungkin berisi buku atau mungkin berisi sesuatu yang sama sekali lain.

## Mengapa sebagian format bersyarat

Dukungan DOCX bergantung pada level API Android, karena pustaka konversinya membutuhkannya. Di perangkat lama formatnya sekadar tidak ada di daftar aplikasi — tidak rusak, tidak gagal diam-diam, tetapi tidak ditawarkan.

Itu perilaku yang benar dan tidak populer. Pengguna di ponsel lama membaca "DOCX" di halaman toko, memasang, dan menemukan formatnya tidak ada. Alternatifnya — menawarkannya dan gagal saat dibuka — lebih buruk, tetapi hanya sedikit.

Perbaikan jujurnya adalah mengatakannya di tempat daftarnya muncul: DOCX memerlukan Android 8 atau lebih baru. Itu satu kalimat di deskripsi toko dan satu baris di catatan ini, dan itu satu-satunya tempat batasannya terlihat.

## Kode native mengubah risikonya

Beberapa parser adalah pustaka native: kode C yang dikompilasi per arsitektur, membaca format file dengan sejarah panjang sampel cacat. Bug parser di Java melempar pengecualian. Bug parser di C bisa menjatuhkan seluruh proses.

Itulah mengapa pembaca membuka dokumen secara defensif: buka yang gagal menghasilkan dialog dan coba lagi, bukan crash yang mengembalikan pengguna ke layar utama tanpa penjelasan. Itu juga mengapa aplikasi mencatat bahwa sebuah file menjatuhkannya terakhir kali dan memperingatkan sebelum mencoba lagi.

Daftar format, dibaca begini, adalah daftar parser yang bisa jatuh. Tiga puluh empat bukan pameran; itu tiga puluh empat kesempatan bagi file cacat untuk menemukan bug.

## Untuk apa daftar itu tidak boleh dipakai

Itu tidak boleh menjadi hal pertama di halaman toko, dan tidak boleh menjadi alasan memilih satu pembaca daripada yang lain, karena format yang benar-benar dibaca kebanyakan orang — EPUB, PDF, dan satu arsip komik — didukung oleh setiap pembaca serius.

Daftarnya penting di tepian: pustaka FB2 yang diwarisi seseorang, pindaian DJVU sebuah buku yang tidak pernah didigitalkan dengan benar, AZW3 yang dibeli pada 2012. File itulah yang menentukan apakah sebuah pembaca berguna bagi orang tertentu, dan itulah alasan daftarnya panjang.

## Format yang hanya berfungsi jika pustaka native ada

DJVU dan MOBI adalah contoh paling jelas. Keduanya diurai pustaka C yang dikompilasi untuk setiap arsitektur CPU, dan keduanya alasan ukuran unduhan aplikasi berbeda per arsitektur alih-alih satu file universal.

Build yang menghilangkan pustaka itu tidak gagal dengan anggun di titik pemakaian. Ia gagal di titik pemasangan, atau mengirim antarmuka yang menawarkan format yang tidak bisa dibukanya. Jawaban proyeknya adalah mengirim setiap mesin di setiap build dan menerima ukurannya, karena pembaca yang membuka "sebagian besar" format adalah pembaca yang daftar formatnya adalah tebakan.

Keputusan itu punya biaya yang mudah dinyatakan: paket universalnya sekitar seratus tiga puluh megabyte, sekitar tujuh puluh di antaranya pustaka native untuk empat arsitektur CPU. Pengiriman per perangkat lewat toko memangkasnya ke arsitektur yang benar-benar dimiliki perangkat, dan itu satu-satunya alasan ukurannya bisa diterima.

## Apa yang terjadi saat format dicabut

Setiap format yang dibawa berbiaya pemeliharaan: parser yang harus terus dikompilasi, sekumpulan sampel cacat untuk diuji, dan jalur rendering untuk diverifikasi di setiap rilis.

Saat format dicabut — karena pustakanya tidak terpelihara, atau karena ia jatuh pada cukup banyak file sehingga mengirimnya lebih buruk daripada tidak — langkah jujurnya adalah mengatakannya di catatan rilis alih-alih meninggalkan ekstensinya di daftar dan membiarkannya gagal saat dibuka.

Ini belum terjadi di proyek ini. Itu akan terjadi. Daftarnya adalah liabilitas sekaligus aset, dan memperlakukannya sebagai papan skor membuat pencabutan akhirnya terasa seperti kemunduran alih-alih pemeliharaan.

Catatan berikutnya tentang ujung lain risiko itu: apa yang dilakukan aplikasi saat file tidak terbuka sama sekali.
