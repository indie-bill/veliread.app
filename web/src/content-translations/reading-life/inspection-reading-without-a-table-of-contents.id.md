---
title: "Inspection reading without a table of contents"
description: "Adler's second reading level assumes you can flip to the contents page. On a phone the contents page is a scrolling menu, and the chapter you want is often not in it at all. What survives, and what we changed."
category: "Reading Craft"
pubDate: "2026-11-03"
authorNote: "Spent two weeks timing how long it takes to reach a chapter on a phone before changing the outline panel described here."
readingMinutes: 8
related: ["marginalia-budget"]
---

Membaca inspeksi adalah tingkat yang tak diajarkan siapa pun dan dipakai semua orang. Anda punya buku yang belum yakin ingin dibaca. Anda menghabiskan sepuluh menit: halaman judul, prakata, daftar isi, indeks, satu paragraf dari tengah dua bab. Lalu Anda memutuskan. Adler menyebutnya seni menangkap inti sebelum berkomitmen, dan seluruh metodenya bersandar pada satu fakta fisik — bahwa perangkat sebuah buku ditata agar mata bisa melintasinya cepat.

Perangkat itulah yang dihancurkan ponsel, dan penghancurannya tidak seragam.

## Untuk apa halaman daftar isi dulu

Daftar isi cetak adalah satu persegi panjang. Dua belas bab muat di satu halaman, dan bentuk daftarnya — seberapa panjang judul bab, di mana bagian terpisah, bab mana yang punya subbagian — adalah informasi yang Anda serap tanpa membacanya. Anda bisa melihat bukunya berat di depan, atau satu bab tiga kali lebih panjang dari yang lain, sebelum membaca satu kata pun dari keduanya.

Di ponsel 6,7 inci, dokumen navigasi EPUB dirender sebagai daftar bergulir. Pada ukuran teks nyaman, satu layar muat sekitar sebelas baris. Buku lima belas bab dengan subbagian jadi tiga puluh lima baris. Jadi membaca inspeksi menjadi guliran: Anda melihat sebelas pertama, menggeser, melihat sebelas berikutnya, dan kehilangan bentuknya.

Kami mengukur biayanya dengan cara paling tidak ilmiah yang ada: dari buka dingin PDF 320 halaman sampai kalimat pembuka bab lima di layar, memakai garis besar bawaan. Versi pertama tampilan garis besar kami butuh empat belas detik. Setelah diratakan menjadi satu kolom dengan kedalaman dipertahankan secara visual alih-alih struktural, tugas yang sama butuh enam.

Enam detik bukan kemenangan. Itu perbedaan antara metode yang Anda pakai dan yang Anda lewati.

## Bab yang tidak ada di daftar

Di sini metode klasik dan format file lebih serius berselisih.

Membaca inspeksi Adler menyuruh Anda melihat indeks dan memilih entri untuk dicicipi. Banyak EPUB tidak punya indeks sama sekali — edisi cetaknya punya, edisi digitalnya membuangnya karena tak bisa dibuat berfungsi sebagai daftar tautan. Banyak PDF tidak punya garis besar: buku pindaian tidak punya sama sekali menurut konstruksinya, dan banyak sekali literatur lahir-digital punya garis besar yang menyebut "Bab 1" sampai "Bab 12" dan tidak lebih.

PDF akademik dua puluh tahun terakhir biasanya punya garis besar yang layak, karena sistem tata letak yang menghasilkannya memancarkannya otomatis. Pindaian buku saku 1962 tidak, dan tak akan pernah.

Jadi membaca inspeksi di perangkat terbelah menjadi dua kasus yang hampir tak punya kesamaan. Di yang pertama, Anda punya struktur navigasi dan masalahnya menyajikannya dengan padat. Di yang kedua, Anda tak punya struktur, dan satu-satunya cara mensurvei bukunya adalah menyapu lewatnya dan melihat halamannya.

## Kami mengira antarmukanya masalahnya

Versi pertama panel garis besar adalah pohon yang layak: bagian, bab, subbagian, bisa diperluas. Akurat dan lambat dipindai, karena pohon selebar ponsel menghabiskan sebagian besar ruang horizontalnya untuk indentasi.

Kami mengira perbaikannya pohon yang lebih baik. Perbaikannya berhenti menggambar pohon dan merender garis besarnya sebagai satu daftar berindentasi di mana kedalaman diekspresikan oleh ukuran huruf dan garis tipis, bukan oleh ruang kosong di kiri. Strukturnya masih ada; ruang yang ditempatinya tidak.

Asumsi kedua yang harus kami lepaskan adalah pembaca ingin melompat ke bab. Mereka ingin melompat ke *titik dalam argumen*, yang sering bagian di dalam bab. Garis besar tingkat bab membuat membaca inspeksi mustahil di buku yang babnya empat puluh halaman. Itu sebabnya daftarnya menjaga entri subbagian tetap terlihat alih-alih melipatnya di bawah induknya.

## Apa yang sebenarnya dijanjikan format file

Layak untuk tepat tentang apa yang bisa diharapkan pembaca, karena dua format dominan menjanjikan hal berbeda dan tak satu pun menjanjikan garis besar yang bisa dipakai.

File EPUB 3 memuat dokumen navigasi: daftar terstruktur tautan ke tempat yang diputuskan penerbit bisa dinavigasi. Wajib dalam spesifikasi dan opsional dalam praktik, karena file EPUB 2 yang membentuk sebagian besar korpus domain publik mendahuluinya. Saat konverter menghasilkannya dari markah lama, hasilnya sering daftar setiap judul di file, termasuk "Bab" sebagai satu judul dan judul babnya sebagai yang lain terpisah — yang menghasilkan garis besar dengan dua kali lipat entri daripada bab dan tanpa cara mengetahui mana yang mana.

PDF memuat kamus garis besar opsional: pohon judul yang menunjuk nomor halaman. Itu tidak wajib, dan buku pindaian tak pernah punya. Saat ada, ia hampir selalu akurat, karena ditulis perangkat lunak yang sama yang menata halamannya.

Konsekuensi praktisnya, kualitas membaca inspeksi di perangkat bergantung pada jenis file yang kebetulan Anda unduh, dan filenya tidak memberi tahu sebelum Anda membukanya. Dua edisi buku yang sama, diunduh dari tempat yang sama pada hari berbeda, bisa berperilaku sepenuhnya berbeda.

Kami mempertimbangkan mendeteksi garis besarnya saat impor dan menandai buku yang tidak punya, agar pembaca tahu apa yang didapat. Kami tidak mengirimkannya, karena labelnya akurat dan tak berguna: tahu sebelumnya bahwa buku tidak punya daftar isi tidak mengubah apa yang Anda lakukan dengannya.

## Apa yang tidak diselesaikannya

Tiga batas jujur.

Ia tidak membantu fiksi, karena fiksi tidak punya argumen untuk diinspeksi. Bab pertama adalah sampelnya; untuk itulah sampel.

Ia tidak merekonstruksi garis besar yang hilang. Jika PDF pindaian tidak punya markah, pembaca bisa menawarkan thumbnail halaman dan tak ada yang lebih pintar; menghasilkan daftar isi dari pindaian butuh OCR dan tebakan, dan tebakan yang salah lebih buruk daripada panel kosong, karena mengirim Anda ke halaman salah dengan percaya diri.

Dan ia tidak menggantikan indeks. Indeks belakang buku yang sungguhan adalah peta *konsep*, dan mencari kata bukan operasi yang sama — pencarian menemukan stringnya, indeks menemukan idenya di bawah judul yang dipilih penulisnya. Tak ada di aplikasi baca yang bisa mengarang itu.

## Keputusan kecil yang dihasilkannya

Satu perubahan yang kami simpan dari semua ini tidak berglamor: panel garis besar terbuka pada lebar tetap, satu kolom, dengan entri subbagian ditampilkan secara bawaan, dan ia mengingat seberapa dalam Anda masuk.

Itulah seluruh fiturnya. Itu bukan pemikiran ulang membaca inspeksi. Itu pengakuan bahwa metodenya butuh bentuk utuh sebuah buku terlihat dalam satu pandangan, dan bahwa daftar bergulir tiga puluh lima baris tidak bisa menyediakannya kecuali setiap barisnya selebar sama.

Jika Anda ingin separuh lain argumen ini — apa yang terjadi saat Anda mulai menandai teks yang Anda inspeksi — ada di catatan berikutnya tentang anotasi dan ukuran sebuah margin.
