---
title: "The button that could never show"
summary: "A row promising to turn off ads in exchange for a video survived the fork for months, invisible because the flag that feeds it always says no. Hidden is not gone: dead monetisation is a promise waiting to contradict itself, and removing it is part of keeping the promise."
date: "2026-10-28"
order: 14
readingMinutes: 6
language: "id"
---

Pembaca gratis tanpa iklan membuat satu janji, dan basis kode membuatnya ribuan kali: setiap baris yang bisa menampilkan iklan, setiap kait yang bisa menghitung klik, setiap stub yang pernah menunggu jaringan. Sebagian besar sudah mati saat fork terjadi — dijaga bendera yang selalu bernilai salah. Kode mati tidak muncul di antarmuka, jadi lama tak ada yang melihatnya.

## Barisnya

Footer pembaca membawa satu baris: tonton video pendek, matikan iklan selama tiga jam. Ia ada di dua tata letak, dengan ikonnya, teksnya, metode pengikatnya, penangan kliknya yang terpasang ke callback hadiah. Tak satu pun bisa pernah muncul, karena keputusan yang mengaturnya — `isShowAdsInApp` — mengembalikan salah tanpa syarat di build ini. Barisnya adalah janji yang sudah dilanggar produk, diawetkan dalam amber.

## Pembalikannya

Cerita yang diharapkan adalah hal tersembunyi tetap tersembunyi. Risiko sebenarnya lebih halus: perubahan bendera di masa depan, refaktor pelindung yang polos, uji yang menjalankan cabangnya — salah satu dari ini akan membuat barisnya muncul, dan kemunculannya akan menjadi bug yang tak ada yang ingat mungkin. Tersembunyi bukan hilang. Itu ditunda.

Pencabutannya mekanis: dua blok tata letak, satu pengikat, dua titik panggil, dua kolom. Bagian menariknya apa yang tetap. Metode hadiahnya sendiri bertahan sebagai stub, karena kebijakan tanpa-iklan hidup di bendera itu, dan stub adalah satu-satunya sumber kebenaran kebijakannya. Mencabut antarmukanya dan menjaga gerbangnya adalah langkah yang sama dengan mencabut gejalanya dan menjaga diagnosisnya.

## Apa yang tidak diselesaikannya

Ada residu lain dengan bentuk yang sama: kartu promosi aplikasi lain, string yang mendeskripsikan fitur yang tidak dimiliki build, entri menu yang tak menuju ke mana pun. Masing-masing butuh audit yang sama — apa yang harus menjadi benar agar ini muncul, dan siapa yang akan menyadarinya. Auditnya tidak berglamor. Itu perbedaan antara janji yang diimplementasikan dan janji yang diklaim.

## Keputusan produknya

"Tanpa iklan" adalah klaim produk. Di kode, itu sifat seluruh pohon, bukan layar yang kebetulan dirender. Pembaca yang tidak bisa menampilkan iklan, bahkan tanpa sengaja, menjaga janjinya lebih baik daripada yang sekadar memilih untuk tidak.
