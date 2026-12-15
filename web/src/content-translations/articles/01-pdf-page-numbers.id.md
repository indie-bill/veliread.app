---
title: "A PDF on a phone does not lose resolution — it loses the page number"
summary: "Reflow makes a two-column paper readable on a six-inch screen and quietly destroys the only thing a citation depends on: the page. What we do about it, and what we refuse to do."
date: "2026-10-07"
order: 1
readingMinutes: 9
language: "id"
---

Setiap aplikasi pembaca mengiklankan reflow. Argumennya sederhana dan benar: PDF ditata untuk kertas, ponsel bukan kertas, jadi teksnya ditata ulang menjadi satu kolom yang pas di layar. Pada artikel jurnal dua kolom, bedanya dramatis. Tanpa reflow, Anda mencubit dan menggeser halaman yang dirancang untuk A4; dengan reflow, Anda membaca seperti membaca hal lain.

Biayanya hampir tidak pernah disebut, dan bukan biaya visual.

## Apa sebenarnya nomor halaman

Dalam PDF, halaman adalah objek fisik. Halaman 214 adalah persegi panjang berdimensi tetap, dan semua yang dibutuhkan sebuah kutipan — "lihat hlm. 214, kolom kedua" — bergantung pada persegi panjang itu ada dan stabil. Dua orang dengan ponsel berbeda, ukuran font berbeda, dan margin berbeda tetap akan sepakat tentang apa yang ada di halaman 214, karena halaman 214 tidak dihitung. Ia disimpan.

Reflow menghitung halaman. Ia mengambil aliran teks, mengukurnya terhadap layar dan font saat ini, dan menghasilkan urutan halaman baru yang tidak ada hubungannya dengan aslinya. Pada ponsel 6 inci dengan ukuran nyaman, artikel 300 halaman bisa menjadi 900. Pengalaman membaca membaik pesat. Kutipannya menjadi tak bermakna: "hlm. 214" pada tampilan reflow ada di sekitar halaman 640, dan akan jadi nomor lain di perangkat berikutnya, dan nomor lain lagi jika pembaca mengubah ukuran font.

Ini bukan bug aplikasi tertentu. Ini adalah reflow *itu sendiri*. Pertanyaannya adalah apa yang harus dilakukan pembaca.

## Keputusan

Kami mempertahankan model halaman asli sebagai sumber kebenaran, bahkan saat teks ditampilkan dengan reflow.

Konkretnya: pembaca tahu dari halaman asli mana setiap paragraf hasil tata ulang berasal. Indikator kemajuan, markah, dan kolom "buka halaman" semuanya berbicara dalam nomor halaman asli, bukan yang dihitung. Karena itu penghitung halaman di bagian bawah dokumen dengan reflow menampilkan sesuatu yang agak aneh — ia tidak menghitung halaman yang Anda balik — tetapi menampilkan nomor yang akan Anda tulis dalam catatan kaki.

Alternatifnya adalah yang dilakukan sebagian besar pembaca: menampilkan nomor yang dihitung karena itulah yang dilihat pembaca di layar. Lebih intuitif selama sepuluh detik dan tidak berguna untuk semua keperluan yang dimiliki nomor halaman.

## Di mana ini jadi tidak nyaman

Setengah langkah lebih buruk daripada salah satu ekstrem.

Jika kutipan mengatakan halaman 214 dan pembaca melompat ke "halaman 214" dokumen reflow, ia mendarat di tempat yang salah. Jadi lompatan harus diselesaikan terhadap paginasi asli lalu diterjemahkan kembali ke posisi reflow — yang berarti lompatan bisa mendarat di tengah paragraf alih-alih di atas halaman, karena pemisah halaman asli terjadi di tengah kalimat yang kemudian dipindahkan reflow.

Kami menerimanya. Lompatan yang meleset satu baris bisa dipulihkan; lompatan yang mendarat empat puluh halaman jauhnya tidak.

Kasus tidak nyaman kedua adalah gambar. Gambar dalam artikel dua kolom ditambatkan ke kolom, dan reflow memindahkan teks di sekitarnya. Sebagian pembaca menambatkan ulang gambar ke paragraf yang merujuknya, yang biasanya benar dan kadang katastrofik: lempeng satu halaman penuh yang semula muncul setelah daftar rujukan ditarik ke tengah bagian 3, dan pembaca menyimpulkan dokumennya rusak.

Aturan kami konservatif: gambar tetap dekat posisi aslinya di halaman, dan jika itu berarti gambar muncul setelah teks yang membahasnya, biarlah. Mengikuti rujukan "lihat Gbr. 4" ke belakang adalah keterampilan membaca normal. Merekonstruksi dokumen yang diam-diam ditata ulang bukan.

## Apa yang reflow lakukan pada pemisahan kata

Reflow satu kolom menyempitkan lebar baris, dan lebar sempit dengan teks rata kanan-kiri menghasilkan sungai ruang kosong kecuali pemisahan kata aktif. Sebagian besar sistem mengaktifkannya otomatis.

Kami tidak, secara bawaan. Pemisahan otomatis hanya sebaik kamus bahasa di belakangnya, dan artikel berbahasa Inggris dengan abstrak berbahasa Jerman akan memisahkan kata Jerman secara salah selama pembaca tidak menyadarinya. Teks rata kiri dengan beberapa baris longgar adalah kerugian estetika kecil; dokumen di mana setiap baris keempat memotong kata di tempat yang salah adalah masalah membaca.

Pengaturannya ada, hanya mati sampai diminta.

## Yang tidak akan kami lakukan

Kami tidak akan menomori ulang dokumen lalu menyebutnya halaman.

Ada godaan, saat reflow sudah bagus, untuk menyajikan paginasi hasil tata ulang sebagai paginasi dokumen — menyembunyikan yang asli sepenuhnya, seperti pengolah kata menyembunyikan perbedaan draf dan cetak coba. Itu membuat antarmuka lebih sederhana dan diam-diam merusak satu-satunya kontrak yang dimiliki PDF dengan dunia luar: bahwa halaman 214 adalah tempat yang bisa Anda tunjuk.

Pembaca yang tidak bisa dikutip adalah penampil. Kami mencoba membangun yang lain.

## Catatan tentang dua mesin

OmniShelf membawa dua mesin PDF, dan pilihannya bukan kosmetik. Satu adalah implementasi rujukan yang dipakai sebagian besar pembaca sumber terbuka; yang lain lebih cepat pada grafik vektor kompleks tetapi berbeda dalam menangani penggantian font dan dalam apa yang diungkapkannya tentang posisi teks.

Reflow membutuhkan jenis informasi kedua — posisi karakter, bukan hanya glif — jadi jalur reflow dan jalur rendering biasa tidak selalu sepakat tentang di mana sebuah baris berakhir. Ketika tidak sepakat, model halaman asli menang, karena itulah yang menjadi dasar kutipan. Ini invarian kecil, ditegakkan di satu tempat, dan itulah alasan nomor halaman di sudut bisa dipercaya.

Catatan berikutnya tentang rak itu sendiri: mengapa novel dan artikel pindaian berbagi satu kisi, dan berapa biayanya.
