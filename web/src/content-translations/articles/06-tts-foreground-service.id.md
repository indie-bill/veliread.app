---
title: "Listening with the screen off is a policy problem before it is a voice problem"
summary: "Text-to-speech on Android 14 stopped being a matter of calling a synthesiser. It became a foreground-service declaration, a required demonstration video, and a decision about what happens when the user locks the phone."
date: "2026-10-15"
order: 6
readingMinutes: 8
language: "id"
---

Teks-ke-ucapan terdengar seperti fitur kecil: serahkan string ke suara sistem, tunggu selesai, serahkan string berikutnya. Masalah menariknya bukan suaranya. Melainkan apa yang terjadi sembilan puluh detik kemudian, saat pembaca memasukkan ponsel ke saku.

## Saat layar mati

Android tidak menjaga proses aplikasi tetap hidup tanpa batas begitu ia berada di latar belakang. Layanan baca yang menyintesis paragraf demi paragraf, dari sudut pandang sistem, adalah aplikasi yang tidak lagi dipakai — dan ia akan dihentikan, biasanya di tengah bab, tanpa kesalahan yang bisa dilihat pembaca.

Perbaikannya adalah layanan latar depan: komponen yang memberi tahu sistem "pekerjaan ini terlihat pengguna dan harus berlanjut", dengan harga notifikasi permanen. Untuk pembaca itu justru pertukaran yang tepat. Notifikasi dengan tombol putar dan judul buku berguna, tidak mengganggu, dan itu harga untuk terus membaca keras saat layar mati.

## Apa yang berubah di Android 14

Mulai Android 14, layanan latar depan harus mendeklarasikan *jenis* pekerjaan yang dilakukannya, dan jenisnya harus dibenarkan. "Pemutaran media" adalah salah satu jenisnya, dan membaca buku keras adalah pemutaran media dalam arti yang dimaksud platform: konten terdengar, dikendalikan pengguna, diharapkan berlanjut saat aplikasi tidak di layar.

Deklarasinya bukan kotak centang di manifes. Itu formulir di konsol toko yang menanyakan tugas mana izin itu dipakai, dan — untuk jenis ini — mengharuskan video pendek yang memperlihatkan fiturnya dipakai. Alasannya masuk akal: izinnya bisa disalahgunakan, dan rekaman perilaku sebenarnya lebih sulit dipalsukan daripada satu paragraf prosa.

Konsekuensi praktisnya, fiturnya kini punya biaya pemeliharaan di luar kode. Setiap kali deklarasi berubah, videonya harus direkam ulang. Biaya itu dibayar sekali per siklus rilis, yang dapat diterima; itu tidak akan dapat diterima jika fiturnya marginal.

## Mengapa kami mempertahankannya

Karena alternatifnya bukan "teks-ke-ucapan tanpa notifikasi". Itu teks-ke-ucapan yang berhenti saat Anda mengunci ponsel. Mendengarkan buku, bagi sebagian besar orang, adalah aktivitas yang dilakukan dengan layar mati — di tempat tidur, saat berjalan, saat mengemudi. Implementasi yang hanya berfungsi dengan layar menyala adalah demonstrasi fitur, bukan fiturnya.

Ada biaya baterai, dan itu nyata: sintesis plus keluaran audio menjaga CPU tetap bangun selama bacaan berlanjut. Mitigasinya sama dengan platform: notifikasi bisa dibuang, tombol berhenti ada di dalamnya, dan layanan berakhir saat buku berakhir atau saat pembaca menghentikannya.

## Bagian yang tidak diperingatkan siapa pun

Tiga detail memakan waktu lebih banyak daripada sintesisnya.

Yang pertama adalah ikon notifikasi. Ikon notifikasi kecil diperlakukan sebagai masker alfa: sistem mengabaikan warnanya dan hanya memakai bentuknya. Ikon yang digambar dengan hati-hati menjadi gumpalan abu-abu kecuali dirancang sebagai siluet sejak awal. Punya kami adalah empat persegi panjang berdiri di atas batang, digambar putih di atas transparan, dan terbaca benar pada 24dp.

Yang kedua adalah fokus audio. Aplikasi baca yang terus berbicara saat panggilan masuk adalah bug; aplikasi baca yang berhenti sejenak karena bunyi notifikasi dan tidak pernah melanjutkan lebih buruk. Layanan meminta fokus, berhenti saat kehilangannya, dan melanjutkan saat mendapatkannya kembali — kecuali selama panggilan, di mana ia tetap berhenti sampai pembaca memintanya.

Yang ketiga adalah batas kalimat. Memberi sintesiser satu halaman penuh menghasilkan satu ujaran tanpa cara melewati kalimat, menyorot frasa saat ini, atau melanjutkan dari tempat yang tepat setelah jeda. Teksnya dipisah menjadi kalimat dulu, diantrekan, dan posisi antrean itulah yang digeser tombol berikutnya/sebelumnya di notifikasi. Antrean itu juga yang memungkinkan "lanjutkan dari tempat saya berhenti mendengar", yang posisinya berbeda dari "tempat saya berhenti membaca" — perbedaan yang disimpan aplikasi secara terpisah.

## Aturannya

Fitur yang hanya berfungsi selama pengguna melihat layar belum selesai. Jika untuk selesai ia butuh izin platform, izin itu bagian dari fiturnya — dan begitu pula dokumen yang menjaganya.

Catatan berikutnya tentang pemindaian pustaka: apa yang sebenarnya dituntut "temukan buku saya" dari Android.
