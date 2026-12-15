---
title: "Proving a screen is readable without looking at it"
summary: "A hierarchy dump tells you what is on the screen, never what it looks like. When the tooling cannot view a screenshot, the contrast of a label becomes a number you can measure from raw pixels - and the measurement caught a 1.8:1 failure that every earlier check had missed."
date: "2026-10-26"
order: 12
readingMinutes: 6
language: "id"
---

Menguji antarmuka pembaca tanpa sepasang mata berarti memecahkan, berulang kali, pertanyaan tentang apa yang bisa dan tidak bisa diceritakan tangkapan layar. Lama jawabannya di sini sederhana: dump hierarki membawa setiap teks, setiap kontrol, setiap deskripsi. Yang tidak dibawanya adalah warna.

Jadi saat seseorang bertanya apakah pesan rak kosong tetap terbaca di mode malam, jawaban jujurnya adalah "mungkin". Temanya menyebut latar hitam, tema platform menyebut teks terang, dan kemungkinan bukan verifikasi.

## Pengukurannya

Layarnya 1080 kali 1920. Dump memberi batas persis judulnya. Tangkapan layar memberi pikselnya. Di antaranya ada skrip sangat pendek: ambil pita di dalam batas, ambil pita di sebelahnya, bandingkan luminansinya. Piksel glif judulnya terukur 179 di atas latar 0. Itu rasio kontras sekitar empat belas banding satu. Bukan "mungkin terbaca" — terbaca, terukur.

Skrip yang sama, diarahkan ke kartu lanjutkan membaca di tema terang, mengembalikan 1,8 banding 1. Label hijau duduk di kartu tembus pandang di atas bilah hijau: warna merek telah membatalkan warna merek, dan tak ada pemeriksaan sebelumnya yang menyadarinya, karena tak ada pemeriksaan sebelumnya yang melihat warna. Perbaikannya berhenti mengecat label hijau dan membiarkannya mewarisi warna teks tema, satu-satunya warna yang sudah dijamin desain di kedua mode.

## Pembalikannya

Ekspektasinya bagian tersulit pengujian visual adalah mata. Temuan sebenarnya, pengukuran kecil yang membosankan menangkap kegagalan yang butuh keberuntungan untuk dilihat mata — label yang satu koma delapan kali lebih terang dari latarnya tampak seperti salah cetak, bukan kelalaian. Dan pengukurannya berskala: begitu skripnya ada, setiap pertanyaan warna di masa depan tinggal satu eksekusi jauhnya, termasuk yang belum ditanyakan siapa pun.

## Apa yang tidak diselesaikannya

Pengambilan sampel piksel mengukur teks terhadap latarnya. Ia tidak mengatakan apa pun tentang apakah teksnya kata yang benar, apakah glifnya kotak tofu, atau apakah tata letaknya indah. Layar bisa lulus setiap pengukuran kontras dan tetap salah. Pengukurannya adalah lantai, bukan tinjauan.

## Keputusan produknya

Aplikasi baca sebagian besar adalah teks di atas latar. Kontras adalah satu-satunya sifat visual yang menentukan apakah produknya berfungsi sama sekali bagi sebagian besar penggunanya. Ia layak mendapat perlakuan yang sama dengan setiap klaim lain di kode: diverifikasi, dengan angka, atau tidak diklaim.
