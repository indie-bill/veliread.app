---
title: "Standard Ebooks versus the Gutenberg EPUB: where the difference is visible"
description: "Two editions of the same public-domain novel, one transcribed and one re-edited. The typographic gap is real, but it only shows up on certain screens and in certain reading modes — and the metadata difference matters more than the fonts."
category: "Where to Read"
pubDate: "2026-11-09"
authorNote: "Read the same chapter in both editions on three devices, which is how this comparison started."
readingMinutes: 9
related: ["gutenberg-three-books"]
---

Keduanya gratis, keduanya legal, keduanya domain publik, dan untuk judul seperti *Middlemarch* keduanya akan memberi Anda file dengan kata yang sama dalam urutan yang sama. Bedanya ada pada apa yang mengelilingi kata-katanya, dan itu jenis perbedaan yang entah tak terlihat atau langsung jelas tergantung di mana Anda membaca.

Kami membaca bab yang sama dari novel yang sama di kedua edisi di tiga perangkat dan mencatat apa yang berubah.

## Apa yang sebenarnya dilakukan Standard Ebooks

Proyeknya mengambil teks domain publik — sering dari Gutenberg sendiri, kadang dari pindaian Internet Archive — dan mengeditnya ulang: ejaan konsisten sesuai periode edisinya, kesalahan transkripsi yang dikoreksi, markah semantik modern, halaman judul yang didesain, dan satu stylesheet konsisten di seluruh katalognya.

Poin terakhir itu yang diremehkan orang. EPUB Gutenberg dihasilkan selama puluhan tahun oleh sukarelawan berbeda dengan alat berbeda; markah internalnya berkisar dari cermat sampai nyaris tak ada. File Standard Ebooks secara struktural identik satu sama lain, artinya pembaca bisa membuat asumsi tentangnya — tentang di mana pemisah babnya, apakah penekanannya ditandai, apakah halaman judulnya ada.

## Di mana bedanya tak terlihat

Di ponsel 6 inci pada ukuran teks bawaan, dengan stylesheet penerbitnya ditimpa, kedua filenya nyaris tak bisa dibedakan.

Ini mengejutkan kami. Kami mengira edisi yang didesain akan terasa berbeda. Ia tidak, karena pada ukuran dan lebar kolom itu, pengaturan tipografi pembacanya sendiri yang mendominasi: Anda sudah memilih font, ukuran, margin, dan tinggi baris, dan pilihan itu menghapus sebagian besar yang ditetapkan penerbitnya.

Jika Anda membaca di ponsel dengan pengaturan Anda sendiri — yang dilakukan hampir semua orang — argumen tipografis untuk Standard Ebooks sebagian besar menguap.

## Di mana ia menjadi jelas

Tiga kondisi mengubah jawabannya.

**Layar besar dengan format penerbitnya diaktifkan.** Di tablet 10 inci atau pembaca desktop, edisi yang didesain langsung terlihat: halaman judul yang benar, epigraf yang diindentasi dengan tepat, puisi yang ditata sebagai puisi, pemisah adegan sebagai tanda di tengah alih-alih tiga baris kosong. File Gutenberg pada ukuran yang sama tampak seperti dokumen, karena memang begitu.

**Puisi dan drama.** Di sinilah edisi hanya-transkripsi rusak. Pemisah baris dalam puisi dan label penutur dalam drama bersifat struktural, dan file yang mengodekannya sebagai paragraf dengan `<br>` akan ditata ulang menjadi sesuatu yang bukan puisi lagi. Standard Ebooks menandainya secara semantik, jadi mereka bertahan dari perubahan font.

**Teks apa pun dengan catatan.** Catatan kaki yang merupakan tautan sebenarnya di akhir bab, melawan catatan yang dirender sebagai angka dalam kurung dengan teksnya di blok akhir filenya.

## Bagian yang lebih penting daripada tipografi

Konsistensi metadata. Setiap rilis Standard Ebooks punya sampul, judul bersih, nama penulis konsisten, tanggal terbit edisi aslinya, dan daftar subjek.

Metadata Gutenberg adalah catatan bibliografis yang ditulis pengatalog, dan ia akurat dengan cara yang tak membantu antarmuka pustaka. Nama penulis muncul dalam bentuk varian; kolom "judul" kadang memuat subjudulnya dan kadang tidak; tanggal terbitnya merujuk ebook-nya, bukan bukunya.

Untuk pembaca dengan empat puluh buku, itu kosmetik. Untuk pembaca dengan empat ratus, itu menentukan apakah raknya bisa dipakai: menyortir berdasarkan penulis memecah satu novelis menjadi tiga ejaan, dan mencari judul gagal karena catatannya memuat subjudulnya dulu.

## Apa yang sebenarnya kami rekomendasikan

Pakai Standard Ebooks saat judulnya ada di sana dan Anda berniat membacanya sebagai buku — editannya lebih baik, strukturnya andal, dan di tablet atau dengan gaya penerbitnya diaktifkan, ia tampak seperti buku terbitan.

Pakai Gutenberg saat judulnya tidak ada di katalog Standard Ebooks (jauh lebih kecil, sekitar seribu judul melawan tujuh puluh lima ribu), saat Anda ingin transkripsi tertentu dari edisi tertentu, atau saat Anda butuh teks polos untuk diproses.

Jangan menganggap versi Standard Ebooks adalah *teks* yang lebih baik. Itu *edisi* yang lebih baik dari teks yang kedua proyeknya ambil dari sumber domain publik yang sama. Jika Anda mengutip, periksa edisi mana yang dirujuk kutipannya; tak satu pun filenya memberi tahu itu sendiri.

## Pertanyaan sampulnya, yang bukan kosmetik

Jumlah mengejutkan dari perbedaan kedua edisi ada pada sampulnya.

EPUB Gutenberg biasanya tak punya gambar sampul sama sekali, atau yang dihasilkan dengan judul dalam huruf baku. Standard Ebooks memesan desain konsisten untuk seluruh katalognya: tata letak sama, perlakuan huruf sama, warna berbeda per genre.

Di kisi pustaka, ini menentukan apakah sebuah rak tampak seperti koleksi atau folder file. Sampul adalah cara pembaca mengenali buku sekilas, dan sampul yang dihasilkan hanya bisa dikenali dari teks judulnya — yang berarti Anda membaca raknya alih-alih memindainya.

Kami tak mengira ini akan sepenting kenyataannya. Saat kami menaruh empat puluh judul domain publik di rak, yang punya sampul didesain itulah yang kami buka, dan efeknya bukan estetis — melainkan navigasional.

Ada batas sejauh mana argumen ini berlaku. Sampul tidak membuat teks lebih baik, dan membayar desain bukan pengganti pengeditan. Standard Ebooks melakukan keduanya, itulah sebabnya perbandingannya selalu kembali ke kesimpulan yang sama: bedanya adalah kerja editorial, dan bagian yang terlihat adalah yang mudah difoto.

## Detail yang menentukan apakah file berperilaku

Di luar tipografi, tiga perbedaan struktural muncul dalam pemakaian harian.

**Tautan internal.** Catatan kaki Standard Ebooks adalah tautan yang melompat ke catatan dan kembali. Punya Gutenberg sering angka dalam kurung dengan teksnya di akhir file, jadi mengikutinya berarti kehilangan tempat. Di ponsel itu perbedaan antara memakai catatannya dan mengabaikannya.

**Metadata bahasa.** Setiap file Standard Ebooks mendeklarasikan bahasanya, yang memungkinkan sistem baca memilih kamus pemisahan kata dan pemeriksa ejaan. File Gutenberg sering menghilangkannya, dan bahasa yang dihilangkan adalah mengapa pemisahan kata otomatis berperilaku aneh pada sebagian judul domain publik.

**Markah semantik.** Judul babnya ditandai sebagai heading alih-alih paragraf bergaya. Itu terdengar seperti kerapian rumah, tetapi itulah yang membuat garis besar pembacanya sendiri, "lompat ke bab", dan daftar isinya berfungsi sama sekali. File dengan paragraf bergaya memiliki garis besar dengan satu entri.

## Di mana ini berhenti

Perbandingan ini tentang prosa, puisi, dan drama berbahasa Inggris dari kanon Barat. Ia tak mengatakan apa pun tentang PDF pindaian, buku bergambar, atau banyak judul Gutenberg dalam bahasa lain, di mana situasi editorialnya berbeda lagi.

Ia juga tidak memutuskan pertanyaan mana yang disimpan. Kami menyimpan keduanya untuk beberapa judul — edisi Standard Ebooks untuk membaca, teks polos Gutenberg untuk mencari — dan redundansi itu sendiri adalah pengakuan kecil bahwa tak satu pun lengkap.

Fitur yang dihasilkan ini di OmniShelf tidak berglamor: pustakanya lebih memilih metadata yang tersemat di EPUB daripada nama filenya, dan saat dua file mengklaim judul dan penulis yang sama, ia menyimpan keduanya dan menandai duplikatnya alih-alih diam-diam memilih satu.
