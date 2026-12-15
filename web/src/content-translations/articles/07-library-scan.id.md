---
title: "What 'find my books' actually requires from Android"
summary: "A reader has to index files it did not create, in folders it did not choose, across storage it does not own. The storage APIs were designed for the opposite case, and the gap between them is where the broad-file-access permission lives."
date: "2026-10-19"
order: 7
readingMinutes: 9
language: "id"
---

Layar pertama sebuah pembaca adalah dusta sampai ia terisi. Sebelum pustaka berisi apa pun, aplikasinya adalah cangkang dengan menu. Semua yang pembaca datang untuk cari bergantung pada satu operasi — menemukan buku yang sudah ada di perangkat — dan operasi itulah yang paling sulit dilakukan dengan benar di aplikasi.

## Bentuk masalahnya

Buku tiba di ponsel dengan cara yang tidak dikendalikan aplikasi. File yang diunduh dari peramban mendarat di Unduhan. Buku yang dikirim lewat aplikasi pesan mendarat di folder aplikasi itu. Kartu SD membawa pustaka yang disalin dari laptop dua tahun lalu. Folder tersinkron mencerminkan apa pun yang diputuskan mesin desktop untuk diletakkan di sana.

Pembaca harus menyebutkan semua itu, mengenali file mana yang buku, mengekstrak sampul dan metadata, dan menjaga hasilnya stabil antar peluncuran. Ia harus melakukannya tanpa meminta pembaca menunjuk setiap folder, karena pembaca dengan enam ratus buku di sembilan folder tidak akan melakukannya.

## Apa yang ditawarkan API modern, dan mengapa tidak cukup

Storage Access Framework adalah jawaban yang disahkan. Pembaca meminta pengguna memilih direktori lewat pemilih sistem, dan menerima hibah URI yang bisa dipersistenkan untuk pohon itu.

Tiga sifat membuatnya tidak cocok di sini:

**Hibahnya per pohon, dipilih satu per satu.** Sembilan folder berarti sembilan kali lewat pemilih sistem, dan pemilihnya adalah peramban file — pengguna harus menavigasi ke setiap folder secara manual, yang justru pekerjaan yang seharusnya dihapus pustaka.

**Penyebutannya terbatas pada pohon.** Hibah mencakup satu direktori dan turunannya. Dua folder tanpa hubungan tidak punya leluhur bersama yang boleh dijelajahi aplikasi, jadi tidak ada satu lintasan yang menghasilkan pustaka. Ada N lintasan, satu per hibah.

**Tidak ada jalur stabil.** Aplikasi menerima URI dokumen, bukan jalur. Kode yang membuka file lewat jalur — dan mesin rendering yang ditulis dalam C adalah kode itu — tidak bisa memakainya tanpa menyalin file ke penyimpanan aplikasi dulu. Menyalin PDF pindaian 300MB untuk membacanya bukan akal-akalan; itu produk lain.

MediaStore adalah jawaban sah lainnya, dan bahkan lebih sempit: ia mengindeks media. Konten audiovisual, gambar, dan — di versi terbaru — dokumen jenis yang dikenali. Format yang benar-benar dipedulikan pembaca sebagian besar tidak ada. EPUB, FB2, MOBI, CBZ, DJVU, dan DOCX bukan jenis media dalam arti platform, jadi pustaka yang dibangun di atas MediaStore tidak menemukan apa pun.

## Apa yang dibeli akses file luas

Jalur langsung. Kemampuan menyebutkan, membuka, dan mengindeks file di tempatnya sudah berada, tanpa menyalinnya dan tanpa pemilih per folder.

Itulah seluruh justifikasinya, dan layak dinyatakan terus terang karena izinnya serius: ia memberi akses ke setiap file yang bisa dibaca pengguna. Cara jujur memegangnya adalah memakainya sesedikit mungkin dan mengatakannya dalam deklarasi:

- Pemindaian menyaring berdasarkan ekstensi dan jenis konten. Hanya format buku elektronik dan dokumen yang dibaca.
- Penulisan menuju folder buku yang dipilih pengguna dan direktori aplikasi sendiri. Tidak ada yang lain diubah.
- Tidak ada file yang diunggah. Tidak ada server untuk mengunggahnya.

## Apa yang terjadi tanpa izin

Aplikasi tetap berfungsi, dan itu penting untuk peninjauan dan bagi pembaca yang menolak.

File yang dibuka dari aplikasi lain — pengelola file, unduhan peramban, lembar berbagi — tiba sebagai hibah URI dan terbuka normal. Pustaka juga bisa diarahkan ke folder lewat pemilih sistem, dan folder itu diindeks. Yang hilang adalah pemindaian otomatis: pembaca harus membuka buku satu per satu, atau mengarahkan aplikasi ke setiap folder.

Itu degradasi nyata, dan itulah mengapa izinnya diminta. Itu bukan degradasi yang merusak aplikasi, dan itulah garis yang harus dilalui sebuah izin.

## Pertanyaan pemeliharaan

Akses file luas adalah izin yang diaudit Google, dan auditnya bukan formalitas. Deklarasinya harus menyebut fitur konkret, menjelaskan mengapa API yang lebih sempit gagal, dan disertai rekaman. Jika rilis Android mendatang membuat penyebutan pohon di direktori tanpa hubungan menjadi praktis, justifikasinya hilang dan izinnya harus dicabut alih-alih diperdebatkan ulang.

Izin yang dipertahankan karena nyaman adalah izin yang pada akhirnya akan dicabut, dan itu benar.

Catatan berikutnya tentang daftar format itu sendiri: mengapa tiga puluh empat ekstensi bukan sebuah fitur.
