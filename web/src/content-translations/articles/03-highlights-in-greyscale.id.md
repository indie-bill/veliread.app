---
title: "A highlight that disappears on an e-ink screen"
summary: "Colour highlighters are chosen on a colour screen and read on a greyscale one. The palette has to survive a luminance conversion, or the annotation becomes a slightly darker paragraph."
date: "2026-10-12"
order: 3
readingMinutes: 8
language: "id"
---

Warna sorotan dipilih di editor, di monitor terang, di samping teks putih di halaman putih. Warna itu dibaca di ponsel saat siang, di ponsel saat malam dengan kecerahan empat persen, dan — bagi sejumlah pembaca yang berarti — di layar tinta elektronik yang tidak punya warna sama sekali.

Kasus terakhir yang menentukan palet, karena skala abu-abu kejam dengan cara tertentu: ia tidak gagal dengan berisik. Sorotan kuning pada saturasi penuh berubah menjadi abu-abu terang yang sangat dekat dengan latar halaman. Di editor terlihat baik. Di perangkat tak terlihat, dan pembaca menyimpulkan sorotan tidak tersimpan.

## Apa yang sebenarnya dipertahankan skala abu-abu

Panel tinta elektronik memetakan warna ke luminansi, dan pemetaannya kira-kira perseptual: hijau menyumbang paling banyak, biru paling sedikit. Artinya dua warna dengan *nilai* RGB sama bisa berakhir dengan abu-abu sangat berbeda — biru pekat dan kuning pekat tidak berada pada jarak yang sama dari kertas saat warnanya hilang.

Konsekuensi praktis untuk penyorot: pilihannya tidak bisa dibuat pada hue. Harus dibuat pada selisih luminansi antara sorotan dan halaman, dan selisih itu harus cukup besar untuk terlihat sekilas di layar reflektif dengan cahaya buruk.

Tiga batasan mengikuti, dan semuanya saling bertentangan:

- Sorotan harus terlihat lebih gelap (atau lebih terang, di mode gelap) daripada halaman.
- Teks di atasnya harus tetap terbaca, yang membatasi seberapa gelap ia bisa.
- Sorotan tidak boleh begitu kuat sehingga halaman berisi dua puluh sorotan menjadi tak terbaca.

## Palet yang kami pilih

Empat warna, semuanya diredam, semuanya dipilih karena nilai abu-abunya bukan hue-nya: amber redup, hijau lembut, biru berdebu, dan yang keungu-abu-abuan netral. Dalam warna, mereka bisa dibedakan. Dalam skala abu-abu, mereka memetakan ke empat tingkat yang jelas terpisah.

Ujinya mekanis: ubah halaman ke skala abu-abu, lihat dari jarak satu meter, dan tanyakan apakah kalimat yang ditandai bisa ditemukan tanpa mencari. Jika dua dari empat menyatu menjadi abu-abu yang sama, salah satunya diganti — meski ia paling cantik di antara keempatnya.

Ada aturan kedua yang kurang jelas: sorotan digambar *di bawah* teks, tidak pernah di atasnya. Menggambar persegi panjang tembus pandang di atas glif terlihat lebih baik di mockup dan merusak antialiasing di panel berkerapatan rendah, karena teks dikomposit dua kali. Di bawah teks, tepi glif tetap tajam dan sorotan berperilaku seperti spidol di atas kertas.

## Mode gelap adalah masalah berbeda

Membalik halaman tidak membalik sorotan secara masuk akal. Kuning pucat yang terbaca sebagai sorotan di atas putih menjadi blok bercahaya di atas hampir hitam, dan teks di atasnya — yang kini terang — kehilangan kontras.

Jadi palet didefinisikan dua kali: sekali untuk permukaan terang, sekali untuk gelap, dengan varian gelap digeser ke tengah rentang luminansi alih-alih sekadar dibalik. Aturannya sama di kedua kasus: sorotan harus bisa dibedakan dari halaman dan tidak boleh bersaing dengan teks untuk perhatian.

## Mengapa tidak membiarkan pembaca memilih warna apa pun

Karena pemilih warna bebas menjamin seseorang akan memilih sorotan yang tak terlihat di perangkatnya dan tidak akan mengerti mengapa. Palet tetap yang sudah diperiksa terhadap skala abu-abu, mode gelap, dan cahaya siang adalah fitur lebih kecil dan lebih baik.

Palet bukan soal selera. Itu kumpulan warna yang masih berfungsi saat layar berhenti bekerja sama — yang, di tinta elektronik, selalu.

## Mengapa warna disimpan sebagai nama, bukan nilai

Anotasi dalam format file membawa warna, dan implementasi paling sederhana menyimpan apa pun yang dipilih pembaca — tiga seri merah, hijau, biru — lalu menggambarnya kembali apa adanya.

Itu rusak saat palet berubah, yang pasti terjadi, karena palet adalah keputusan desain dan keputusan desain ditinjau ulang. Setiap sorotan yang dibuat dengan palet lama menjadi yatim: warna yang tidak lagi ada di antarmuka, tidak bisa dipilih lagi, dan tidak akan punya varian mode gelap.

Jadi nilai yang disimpan adalah slot, bukan warna: "warna sorotan kedua". Slot dipetakan ke nilai terang dan nilai gelap saat menggambar. Menyetel ulang palet memperbarui setiap sorotan yang ada di setiap buku, termasuk yang dibuat bertahun-tahun lalu, karena tidak ada yang tercatat di file tentang RGB lama.

Biayanya adalah mengekspor anotasi ke aplikasi lain kehilangan warna persisnya — nama slot hanya bermakna di sini. Itu pertukaran yang wajar untuk palet yang bisa diperbaiki setelah fakta.

## Bilah anotasi

Sorotan hanya berguna jika bisa ditemukan lagi. Halaman berisi tanda tanpa indeks adalah dekorasi.

Daftar anotasi diurutkan berdasarkan posisi, bukan tanggal, karena pertanyaan pembaca adalah "apa yang saya tandai di bab ini", bukan "apa yang saya tandai Selasa lalu". Ia menampilkan teks yang disorot dan baris sekitarnya, sehingga tanda yang bergeser — karena buku ditata ulang, atau karena sorotan dibuat di mesin rendering berbeda — bisa dikenali meski posisinya perkiraan.

Catatan berikutnya tentang gestur: mengapa zona ketuk yang berfungsi baik di tablet gagal di ponsel yang dipegang satu tangan.
