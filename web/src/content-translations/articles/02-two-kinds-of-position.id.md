---
title: "One shelf, two ideas of where I stopped"
summary: "A PDF knows its pages. An EPUB does not know its pages until the screen decides. Storing both kinds of position in one library is the least visible decision in the app, and the one users notice first when it is wrong."
date: "2026-10-09"
order: 2
readingMinutes: 8
language: "id"
---

Taruh novel dan artikel pindaian di rak yang sama dan Anda mewarisi masalah yang tidak ada hubungannya dengan salah satu file: kedua dokumen tidak sepakat tentang apa itu posisi.

## Dua jenis posisi

Posisi PDF adalah koordinat. Halaman 214, dan di dalamnya sebuah persegi panjang — biasanya bagian atas halaman, kadang sebuah titik di atasnya. Koordinatnya stabil karena halaman adalah objek tersimpan berdimensi tetap. Buka kembali file di perangkat lain dan halaman 214 adalah halaman yang sama.

Posisi EPUB adalah penunjuk ke dalam aliran teks. Jawaban formatnya adalah CFI — ekspresi yang mengidentifikasi lokasi di pohon dokumen konten, semacam jalur menuruni spine, masuk ke file XHTML, lalu ke simpul teks pada offset karakter. Presisi dan sepenuhnya tak terbaca, dan tidak menyebut halaman sama sekali, karena EPUB tidak punya halaman: sistem baca membuatnya dari layar, font, dan margin saat ini.

Jadi pustaka menyimpan dua hal berbeda di kolom yang sama. Untuk PDF, nomor halaman dan offset kecil. Untuk EPUB, string CFI. Keduanya tidak bermakna bagi yang lain.

## Persentase adalah dusta

Solusi jelasnya adalah menormalkan keduanya menjadi persentase dan menampilkannya. Itu yang dilakukan sebagian besar pembaca, dan salah dengan cara yang sulit dibantah sampai Anda melihat orang menggunakannya.

Enam puluh dua persen sebuah novel adalah tempat nyata: Anda membaca sampai akhir bab lalu berhenti. Enam puluh dua persen sebuah PDF adalah aritmatika. Itu tidak memberi tahu apa pun tentang apa yang ada di sana, karena hubungan antara halaman PDF dan isinya sewenang-wenang — halaman 300 dari antologi 480 halaman mungkin tengah cerita pendek, atau kosong, atau lempeng gambar. "62%" adalah bilah kemajuan, bukan posisi; ia menjawab "berapa sisa" dan tidak lebih.

Kami menampilkan persentase di kisi pustaka, karena itu satu-satunya yang bisa dibandingkan antar format secara sekilas. Kami tidak memakainya untuk melanjutkan. Melanjutkan memakai model format itu sendiri.

## Apa yang sebenarnya dilakukan melanjutkan

Untuk PDF: pulihkan halaman, pulihkan zoom dan offset gulir di dalam halaman, pulihkan mode baca. Jika dokumen ditampilkan dengan reflow, terjemahkan halaman asli ke posisi reflow, bukan sebaliknya — halaman asli adalah yang bertahan dari perubahan font.

Untuk EPUB: pulihkan CFI, lalu verifikasi. CFI rapuh dengan cara tertentu: ia menunjuk ke dalam pohon dokumen, dan jika buku dibuat ulang, atau jika konverter menormalkan XHTML antar sesi, CFI yang sama bisa merujuk ke simpul berbeda atau gagal merujuk sama sekali. Jadi pemulihan dua langkah: selesaikan, dan jika gagal, jatuh ke awal bab terdekat dan katakan itu dengan tenang alih-alih membuka di halaman satu.

Bagian tenang itu penting. Pembaca yang diam-diam membuka ulang buku di awal karena penunjuknya kedaluwarsa mengajari pengguna bahwa kemajuan mereka tidak andal. Pembaca yang membuka ulang di atas bab saat ini kehilangan beberapa halaman, bukan seminggu bacaan.

## Di mana kedua model bertabrakan

Anotasi adalah titik tabrakannya.

Sorotan dalam PDF adalah kumpulan persegi panjang di atas halaman tetap. Ia bertahan dari apa pun: halaman tidak pernah berubah, jadi persegi panjangnya tidak pernah bergerak. Sorotan dalam EPUB adalah rentang teks di dalam dokumen yang bisa ditata ulang; jika pembaca mengubah ukuran font, persegi panjang yang mewakili sorotan di layar menjadi tak bermakna, dan rentangnya harus diukur ulang terhadap tata letak baru.

Keduanya disimpan sebagai rentang teks ditambah, untuk PDF, geometri tersimpan. Geometri tersimpan diperlakukan sebagai petunjuk rendering, bukan kebenaran. Saat petunjuk bertentangan dengan tata letak saat ini — yang terjadi setiap kali layar berubah — petunjuknya dibuang dan rentangnya diukur ulang. Itu lebih mahal dan satu-satunya cara sorotan bertahan dari rotasi, ukuran font, dan reflow.

Alternatifnya, menyimpan geometri sebagai kebenaran, menghasilkan bug klasik: putar ponsel dan semua sorotan di buku berada tiga baris di atas teks yang ditandainya.

## Uji yang penting

Pemeriksaan yang kami jalankan sebelum menyebut build selesai bukan "apakah ia mengingat halaman". Melainkan: buka PDF, baca sampai halaman 40, ubah ukuran font, tutup aplikasi, buka lagi, putar perangkat, dan mendarat di paragraf yang sama.

Urutan itu membosankan dan menguji semua keputusan di atas sekaligus. Saat lulus, rak terasa satu benda. Saat gagal, kedua format terasa dua aplikasi yang kebetulan berbagi kisi — yang justru diperhatikan pembaca dalam satu menit.

Catatan berikutnya tentang warna: apa yang terjadi pada sorotan saat layar tidak punya warna.
