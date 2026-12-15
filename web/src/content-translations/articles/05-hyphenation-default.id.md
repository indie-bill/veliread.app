---
title: "Why automatic hyphenation is off until you ask for it"
summary: "Justified text in a narrow column needs hyphenation to avoid rivers. Automatic hyphenation needs a language it can trust, and a document does not always have one. The default is ragged right, and here is the reasoning."
date: "2026-10-14"
order: 5
readingMinutes: 7
language: "id"
---

Buka artikel PDF yang ditata ulang menjadi satu kolom di ponsel dan lihat tepi kanannya. Jika teksnya rata kanan-kiri dan pemisahan kata mati, Anda akan melihat gejala klasik: beberapa baris berurutan dengan celah besar antar kata, membentuk sungai diagonal pucat di paragraf. Itu terlihat seperti kesalahan karena memang begitu.

Perbaikannya adalah pemisahan kata. Mengaktifkannya secara bawaan adalah langkah yang jelas, dan kami tidak melakukannya. Inilah alasannya.

## Apa yang dibutuhkan pemisahan kata agar berfungsi

Mesin pemisahan kata butuh tiga hal: bahasa, sekumpulan pola atau kamus untuk bahasa itu, dan cara memutuskan bahasa sebuah rentetan teks.

Yang ketiga yang sulit. File punya tag bahasa di metadatanya, dan tag itu sering salah: konverter mengeluarkan `en` untuk semuanya, karya terjemahan mempertahankan bahasa sumber, dan PDF akademik rutin memuat tiga bahasa dalam satu dokumen — badan berbahasa Inggris, abstrak berbahasa Jerman, epigraf berbahasa Prancis. Aliran teks hasil tata ulang tidak membawa informasi bahasa per paragraf, karena PDF aslinya jarang juga.

Pisahkan teks Inggris dengan pola Jerman dan Anda tidak mendapat tingkat kesalahan kecil. Anda mendapat kata yang dipotong di tempat yang bukan batas suku kata, beberapa kali per halaman, dengan cara yang langsung terlihat bagi penutur bahasa itu dan mustahil diperbaiki tanpa membuka aslinya.

## Berapa biaya salah

Teks rata kiri dengan beberapa baris longgar adalah ketidaksempurnaan estetika. Dokumen di mana setiap baris keempat memotong kata secara salah adalah cacat membaca: ia mengganggu mata tepat saat mata bergerak paling cepat.

Ada biaya kedua yang hanya muncul kemudian: tanda hubung lunak berpindah. Salin bagian dengan pemisahan kata aktif dari dokumen hasil tata ulang dan Anda bisa membawa karakter pemutus tak terlihat ke aplikasi lain, di mana ia entah tampil sebagai kotak atau diam-diam merusak pencarian. Ini kelas bug yang dikenal dan menjemukan, dan sepenuhnya bisa dihindari dengan tidak menyisipkan tanda hubung kecuali pembaca memintanya.

## Komprominya

Pemisahan kata adalah pengaturan per dokumen, diekspos di pengaturan teks, mati secara bawaan.

Saat aktif, bahasanya dari metadata dokumen jika ada, dan dari lokal sistem jika tidak. Tidak ada heuristik deteksi — menebak bahasa paragraf dari frekuensi karakter benar sebagian besar waktu dan salah secara spektakuler pada teks pendek, yang justru tempat tanda hubung salah terlihat paling buruk.

Saat mati, perataan tetap berfungsi; celahnya saja yang dibiarkan lebih besar. Pada lebar sempit itu pertukaran nyata, dan terserah pembaca.

## Poin yang lebih luas

Ini keputusan yang sama dengan zona ketuk dan sorotan, diterapkan pada teks: bawaannya harus keadaan yang gagal dengan anggun. Pemisahan kata mati menghasilkan baris agak longgar. Pemisahan kata aktif dengan kamus salah menghasilkan kata yang terlihat rusak yang tidak bisa didiagnosis pembaca dan tidak bisa dimatikan per paragraf.

Pembaca harus memulai dari cara gagal yang bisa dipahami orang. Segala hal lain adalah pengaturan.

## Bagaimana dengan aksara yang tidak memisahkan kata

Tionghoa, Jepang, dan Korea tidak memotong kata pada tanda hubung; mereka memotong baris antar karakter, dengan aturan tentang karakter mana yang tidak boleh memulai atau mengakhiri baris. Menerapkan kamus pemisahan Latin ke teks CJK tidak menghasilkan apa pun yang berguna dan menghasilkan sejumlah kerusakan.

Jadi pengaturannya sadar-bahasa alih-alih global: berlaku untuk bahasa yang punya pola di mesin dan diabaikan untuk sisanya. Terdengar jelas dan mudah salah, karena bahasa dokumen dan bahasa paragraf di dalamnya adalah pertanyaan berbeda, dan hanya yang pertama punya jawaban.

## Satu-satunya kasus kami menimpa bawaan

Ada tepat satu situasi di mana pemisahan kata diaktifkan tanpa diminta: PDF yang ditata ulang ke lebar sangat sempit, di perangkat yang melaporkan layar kecil, dengan teks rata kanan-kiri.

Dalam kasus itu sungainya bukan soal estetika; jarak antarbaris runtuh menjadi kanal vertikal yang bisa dikenali dan paragrafnya sulit dipindai. Penimpaan hanya berlaku pada tampilan hasil tata ulang — tidak pernah pada EPUB, di mana tipografi file itu sendiri dihormati — dan terlihat di pengaturan, sehingga pembaca yang tidak menyukainya bisa melihat bahwa itu aktif dan mematikannya.

## Mengapa tidak mendeteksi bahasa

Karena deteksi justru bagian yang gagal diam-diam.

Keterangan tiga baris berbahasa Prancis di dalam artikel berbahasa Inggris terlalu pendek untuk diklasifikasikan model frekuensi karakter apa pun, dan klasifikasi salah memisahkannya dengan buruk. Bahasa dari metadata, jika ada, setidaknya klaim dari orang yang membuat file; bahasa yang ditebak adalah klaim kami, dan saat salah tak seorang pun bisa mengatakan mengapa teksnya terlihat rusak.

Catatan berikutnya tentang mendengarkan: mengapa teks-ke-ucapan adalah masalah izin sebelum menjadi masalah suara.
