---
title: "The audio device that did not exist"
summary: "For weeks every text-to-speech test failed with the same error, and every reading of the error blamed a missing Bluetooth route. The real problem was one boot flag: the emulator had been started with audio disabled, and a device that was never there cannot disconnect."
date: "2026-10-30"
order: 15
readingMinutes: 5
language: "id"
---

Kesalahannya berbunyi *Audio Bluetooth terputus*, dalam bahasa lokal apa pun yang kebetulan diatur di perangkat. Ia muncul setiap kali teks-ke-ucapan pembaca mencoba memutar, dan ia salah dengan cara tertentu dan instruktif: tidak ada yang terputus, karena tidak ada yang pernah tersambung. Emulator yang menjalankan ujinya telah dinyalakan dengan subsistem audionya dimatikan, dan pesan kesalahannya adalah hal terdekat yang bisa dikatakan aplikasi tentang perangkat audio yang tidak ada.

## Jalan memutar panjang

Panelnya terverifikasi — pemilihan suara, kecepatan, nada, volume, tombol putar. Mesinnya terverifikasi — ia memilih suara yang benar untuk bahasa sistem. Satu-satunya yang terus gagal adalah pemutaran itu sendiri, dan kegagalannya menunjuk ke Bluetooth, jadi banyak waktu masuk ke jalur Bluetooth: penerima yang berhenti membaca saat headset terputus, status sesi media, fokus audio. Tak satu pun itu masalahnya.

Masalahnya adalah satu bendera di baris perintah emulator. Menyalakannya dengan sakelar audio memunculkan perangkat pengeras suara — terlihat di dump audio sebagai satu baris — dan ketukan yang sama yang selalu gagal mencapai status memutar: kecepatan satu, tanpa kesalahan, dan bilah putar/jeda kecil yang digambar aplikasi di halaman muncul untuk pertama kalinya.

## Pembalikannya

Ekspektasinya kesalahan yang gigih berarti cacat yang gigih. Kenyataannya, pesan kesalahan adalah laporan tentang dunia sebagaimana dilihat programnya, dan program yang berjalan di mesin tanpa perangkat audio melihat dunia di mana audio mustahil. Pesannya jujur tentang dunia itu dan tak berguna tentang yang nyata. Setiap sesi debugging yang dihabiskan di dalam dunia pesannya dihabiskan di dunia yang salah.

## Apa yang tidak diselesaikannya

Status memutar teramati, tetapi suaranya tidak terdengar — tak ada telinga di lingkungan uji ini, dan mesin status yang mencapai *memutar* tidak sama dengan kalimat yang tiba pada seseorang. Satu-satunya klaim yang tersisa — bahwa suaranya benar — milik uji di perangkat. Segala yang bisa dikonfirmasi mesin, kini sudah dimilikinya.

## Keputusan produknya

Saat lingkungan uji melaporkan kegagalan yang sama selama berminggu-minggu, audit lingkungannya sebelum mengaudit kodenya. Bendera boot itu berbiaya lebih dari jalur kode apa pun yang tampaknya dituduhnya, dan perbaikannya sama sekali tidak ada di basis kode.
