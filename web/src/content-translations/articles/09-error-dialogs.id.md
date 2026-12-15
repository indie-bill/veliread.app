---
title: "What a reader should say when the file will not open"
summary: "An inherited error dialog offered to hand the book to a different app — one sold by the upstream author. It looked helpful. It was a sales funnel wearing an error message."
date: "2026-10-21"
order: 9
readingMinutes: 7
language: "id"
---

Setiap pembaca punya dialog untuk file yang tidak bisa dibukanya. Itu layar yang paling sedikit dirancang di aplikasi dan yang dilihat orang di saat terburuk mereka: mereka baru saja mencoba membaca sesuatu dan gagal.

Punya kami mewarisi dialog yang buruk, dan butuh waktu untuk menyadari mengapa itu buruk.

## Apa yang dulu dilakukan dialognya

Saat dokumen gagal terbuka — unduhan rusak, format yang tidak bisa diurai mesin, file yang telah menjatuhkan aplikasi pada percobaan sebelumnya — aplikasi menampilkan pesan dan menawarkan dua opsi.

Yang pertama coba lagi. Wajar.

Yang kedua menawarkan membuka file di aplikasi lain, dijelaskan sebagai pembaca yang lebih baru dari penulis yang sama. Jika aplikasi itu tidak terpasang, opsi kedua menjadi tautan ke halaman tokonya.

Baca lagi: jalur kesalahan untuk file yang tidak bisa dibuka aplikasi juga iklan untuk produk berbayar dari pengembang yang sama.

Tidak ada yang menulis itu sebagai keputusan sinis. Itu ditambahkan, secara masuk akal, sebagai pintu darurat yang membantu — file ini tidak berfungsi di sini, mungkin berfungsi di sana. Tetapi efeknya yang penting: momen kegagalan menjadi momen monetisasi, di aplikasi yang seluruh proposisinya adalah tidak melakukan itu.

## Mengapa ia bertahan dari rebranding

Karena itu bukan spanduk atau tombol beli. Itu dialog tentang kegagalan, terkubur di kelas bernama aplikasi lain itu, dan hanya muncul saat ada yang salah — yang, selama pengujian dengan file yang terbentuk baik, tidak pernah terjadi.

Ini bentuk umum masalah warisan: kode yang membuat Anda malu adalah kode yang berjalan di jalur malang, karena jalur bahagia adalah yang diuji semua orang.

## Apa yang dilakukannya sekarang

Dialog melaporkan kegagalan, menawarkan coba lagi, dan berhenti.

Tanpa tawaran pihak ketiga, tanpa tautan toko, tanpa saran bahwa masalah pembaca akan teratasi dengan memasang hal lain. Jika file menjatuhkan aplikasi terakhir kali, pesannya mengatakannya secara eksplisit, karena "gagal" dan "menjatuhkan kami terakhir kali" adalah fakta berbeda, dan yang kedua mengubah apa yang dilakukan pembaca waras berikutnya.

Tiga detail membuat dialog baru lebih berguna daripada yang lama:

**Ia membedakan cara gagal.** File yang melempar pengecualian saat penguraian, file yang menghasilkan nol halaman, dan file yang menjatuhkan prosesnya adalah tiga masalah berbeda dengan tiga kemungkinan penyebab berbeda. Pesannya menyebut yang mana yang terjadi.

**Ia mempertahankan coba lagi.** Sebagian kegagalan bersifat sementara — file yang masih ditulis aplikasi lain, volume penyimpanan yang sesaat tidak tersedia.

**Ia tidak berpura-pura tahu mengapa.** Dialog tidak menebak bahwa file itu rusak, karena biasanya tidak tahu. Ia mengatakan dokumennya tidak bisa dibuka, yang merupakan satu-satunya klaim yang bisa didukung kodenya.

## Lingkaran crash

Ada versi yang lebih buruk dari jalur yang sama: file yang bukan hanya gagal dibuka, tetapi menjatuhkan prosesnya saat membukanya. Parser native menjadikan ini kategori nyata, bukan teoretis.

Jika aplikasi mencoba lagi otomatis pada peluncuran berikutnya — karena bukunya yang terakhir dibuka — hasilnya crash di setiap mulai, tanpa cara masuk ke aplikasi untuk mematikan fiturnya. Begitulah satu file cacat menjadi pemasangan ulang.

Pelindungnya adalah catatan kecil yang ditulis sebelum file diurai dan dihapus setelah buka berhasil. Jika catatannya masih ada pada peluncuran berikutnya, file itu menjatuhkan aplikasi terakhir kali: pembaca diberi tahu, pembukaan otomatis dilewati, dan buku itu ditandai di pustaka agar tidak tersentuh lagi tanpa sengaja.

Dua baris status persisten, ditulis di satu-satunya tempat di mana aplikasi tidak bisa berlagak pintar. Itu kode yang paling tidak elegan di pembaca dan alasan satu file buruk tidak menghabiskan pustaka pengguna.

## Apa yang menolak dikatakan pesannya

Ia tidak mengatakan filenya rusak, karena aplikasi tidak tahu itu. File yang gagal diurai mungkin terpotong, terenkripsi, dilindungi kata sandi, atau benar-benar valid dengan cara yang tidak diimplementasikan parser.

Ia tidak menyarankan aplikasi lain mungkin bisa membukanya, karena itu iklan berkedok nasihat, dan karena jawaban jujurnya adalah pembaca sudah punya aplikasi yang seharusnya.

Ia tidak meminta maaf. Pesan kesalahan yang menghabiskan kalimat pertamanya untuk perasaan menghabiskan satu-satunya kalimatnya untuk hal selain kegagalan.

## Aturan di baliknya

Jalur malang adalah tempat nilai sebuah produk terlihat, karena tak ada yang mengawasinya di demo.

Aplikasi yang menjanjikan tanpa iklan harus berarti tanpa iklan di dialog kesalahan, tanpa iklan di undangan peningkatan yang tidak ada, dan tanpa iklan di keadaan kosong yang menyarankan apa yang dibaca berikutnya. Masing-masing tempat di mana model bisnis biasanya bocor, dan masing-masing harus diperiksa dengan sengaja alih-alih diasumsikan.

Punya kami kami temukan dengan membaca string, bukan dengan memakai aplikasinya. Itu pelajaran yang tidak nyaman: jalur bahagia teruji dengan baik, dan nilainya hidup di semua tempat lain.
