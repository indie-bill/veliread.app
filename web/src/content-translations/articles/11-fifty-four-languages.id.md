---
title: "Fifty-four languages and the line count that rules them"
summary: "Adding a language to this app is not adding a directory. It is translating 724 lines and landing every one of them at the same line number as the English, because the build refuses any file that disagrees. The rule looks bureaucratic. It caught things a reviewer would have missed."
date: "2026-10-23"
order: 11
readingMinutes: 6
language: "id"
---

Setiap alur lokalisasi punya momen ketika seseorang bertanya apakah aplikasi bisa "sekadar jatuh ke bahasa Inggris" untuk bahasa yang tidak dikenalnya. Punya kami tidak bisa, dan alasannya jumlah baris.

Skrip build menyusuri setiap `values-*/strings.xml` dan membandingkan panjangnya dengan master bahasa Inggris. Satu file dengan 723 baris melawan 724 menggagalkan build dengan satu kalimat: *values-zh-rTW/strings.xml punya 723 baris, values/strings.xml (en) punya 724.* Tanpa diff, tanpa petunjuk baris mana. Hanya hitungannya.

## Apa yang tidak dikatakan aturannya

Aturannya tidak mengatakan apa pun tentang kualitas. File bisa lulus dengan setiap string tak diterjemahkan, bahasa Inggris ditempel, asalkan barisnya cocok. Itulah seluruh alasan proyek membawa aturan kedua yang tak tertulis: jangan pernah menempel bahasa Inggris ke file terjemahan. Mesin bisa memeriksa hitungannya; hanya manusia yang bisa memeriksa bahwa bahasa Telugu untuk *ukuran font* bukan diam-diam bahasa Inggris untuk *ukuran font*.

Jadi menambah bahasa berarti menghasilkan terjemahan nyata dan lengkap dari 724 baris — setiap nama pengaturan, setiap pesan kesalahan, setiap deskripsi aksesibilitas — dan mendaratkan setiap baris tepat di posisi kembarannya dalam bahasa Inggris, karena pengembang berikutnya yang membandingkan file membacanya berdampingan, dan baris yang bergeser adalah baris yang tak akan pernah dipelihara siapa pun.

## Pembalikannya

Kami mengira bagian tersulit mengirim dua belas bahasa lagi adalah mekanismenya: mendaftarkan kode, memutar pemilih, menguji peralihannya. Itu memakan satu sore dan berhasil pertama kali, diverifikasi dengan mengatur perangkat ke bahasa Bengali dan menonton tabnya berubah. Bagian tersulitnya adalah terjemahannya sendiri: dua belas file, 8.688 baris, masing-masing harus terjemahan dan bukan placeholder.

Dua belas penerjemah paralel bisa melakukannya — satu file masing-masing, diperiksa terhadap aturan yang sama — dan kegagalan yang menarik bukan salah terjemahan. Itu placeholder format. String seperti *"Halaman %1$s dari %2$s"* yang diterjemahkan dengan argumen tertukar, atau dengan satu hilang, merender sampah atau merusak string terformat. Kami memvalidasi urutan `%` setiap baris terhadap bahasa Inggris sebelum apa pun di-commit. Setiap file kembali bersih, yang entah tanda instruksinya bagus atau tanda validasinya terlalu lemah. Build adalah hakim terakhirnya, dan build lulus.

## Apa yang tidak diselesaikannya

Aturan jumlah baris tidak bisa menilai nada. Bahasa Jerman memakai *Sie* formal; bahasa Portugis di sini adalah Brasil, *tela* bukan *ecrã*; layanan terjemahan mesin akan dengan senang menghasilkan keduanya dan menyebutnya cakupan. Aturannya menjamin struktur, bukan suara. Siapa pun yang menambah bahasa ke kode ini mewarisi dua kewajiban: hitungannya, yang diperiksa build, dan suaranya, yang tak diperiksa apa pun kecuali pembaca bahasa itu.

## Keputusan produknya

Aplikasi pembaca entah berbicara suatu bahasa atau tidak. Cadangan jujur ke bahasa Inggris adalah keputusan produk; halaman pengaturan yang setengah diterjemahkan adalah cacat. Aturan jumlah baris ada untuk membuat perbedaannya terlihat — file yang tidak cocok adalah file yang belum selesai, dan build mengatakannya atas nama setiap pengguna yang akan bertemu setengah yang belum selesai itu.
