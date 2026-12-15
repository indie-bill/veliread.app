---
title: "The left-edge tap zone that a one-handed reader cannot reach"
summary: "Page-turn zones are designed on a tablet and used on a phone. At 360dp wide, a 20% edge strip is eleven millimetres of glass under the base of your thumb — which is why the default changed."
date: "2026-10-13"
order: 4
readingMinutes: 7
language: "id"
---

Zona ketuk tampak seperti fitur paling sederhana di sebuah pembaca: strip kiri mundur, strip kanan maju, tengah membuka menu. Lalu Anda memakainya di ponsel, dengan satu tangan, di dalam bus, dan menemukan bahwa geometrinya dirancang untuk perangkat yang tidak dipegang siapa pun seperti itu.

## Aritmatikanya

Ponsel tipikal melaporkan lebar sekitar 360 sampai 412 piksel independen kerapatan. Ambil 360. Zona tepi 20 persen adalah 72dp. Pada kerapatan standar itu sekitar 11 milimeter kaca — kira-kira selebar ibu jari, diukur dari bingkai ke dalam.

Sekarang pegang ponsel dengan tangan kanan. Pangkal ibu jari bersandar dekat sudut kanan bawah dan ibu jari menyapu busur yang pusatnya sudut itu. Sudut kiri atas adalah titik terjauh dari busur itu: satu-satunya tempat di layar yang tidak bisa Anda jangkau tanpa mengubah pegangan.

Taruh zona "halaman sebelumnya" di sana dan dua hal terjadi. Pembaca berhenti memakainya dan menggeser sebagai gantinya, atau mereka mengubah pegangan di setiap balik ke belakang, yang justru gerakan yang seharusnya dihemat zona itu.

## Mengapa zona itu ada

Karena menggeser punya cara gagalnya sendiri. Geseran horizontal pada halaman teks bersaing dengan pemilihan teks, dengan gulir horizontal di PDF yang diperbesar, dan dengan gestur kembali sistem di tepi layar. Ketukan tidak ambigu: ia mengenai zona atau tidak.

Jadi zonanya layak dipertahankan. Pertanyaannya di mana mereka pergi dan seberapa lebar.

## Apa yang kami ubah

Lebar tepi bawaan kini lebih sempit dari sebelumnya, dan zonanya dicerminkan secara vertikal alih-alih membentang setinggi penuh.

Alasannya: di ponsel, pita terjangkau adalah dua pertiga bawah. Zona yang membentang setinggi penuh menaruh sebagian besar areanya di tempat ibu jari tidak ada dan — lebih buruk — menaruh sebagiannya di bawah telapak saat ponsel dipegang longgar. Zona yang hanya menempati pita bawah lebih kecil, lebih mudah dikenai dengan sengaja, dan jauh lebih sulit dikenai tanpa sengaja.

Pita vertikal juga menyelesaikan keluhan lama tentang strip atas: pada ponsel dengan notch atau kamera punch-hole, tepi atas adalah area gestur sistem di sebagian perangkat, dan ketukan tidak pernah mencapai aplikasi.

## Balik tak sengaja lebih buruk daripada balik terlewat

Balik terlewat berbiaya satu geseran. Balik tak sengaja berbiaya tempat pembaca di paragraf, dan — jika mereka tidak segera sadar — satu menit membaca ulang dengan bingung.

Jadi zonanya bias ke arah melewatkan alih-alih menembak: ketukan harus mendarat di dalam pita, bukan dekat tepinya, dan ketukan yang datang dalam beberapa ratus milidetik setelah gulir dibuang alih-alih ditafsirkan. Aturan terakhir ada karena gestur gulir yang berakhir dengan jari terangkat, secara geometris, adalah ketukan di titik tempat jari berhenti bergerak.

## Mengapa bisa dikonfigurasi

Karena jawaban yang benar bergantung pada tangan, perangkat, dan casing. Ponsel 6 inci dalam casing tipis dan tablet 10 inci dalam sarung berpenutup bukan alat yang sama, dan persentase yang sama menghasilkan strip 11 mm di satu dan 40 mm di lainnya.

Nilai bawaannya adalah tebakan yang tepat untuk sebagian besar ponsel. Pengaturannya ada untuk pembaca yang tebakannya salah, dan lebarnya diekspos dalam persentase alih-alih milimeter karena aplikasi tidak bisa tahu lebar fisik layar.

## Aturan yang dihasilkan

Interaksi apa pun yang dilakukan pembaca lebih dari seratus kali per buku harus dinilai pada geometri tangan, bukan geometri tata letak. Balik halaman, kecerahan, dan gestur menu semuanya memenuhi syarat. Sisanya — pengaturan yang disentuh sekali — bisa dirancang di monitor desktop dan tak ada yang akan menyadarinya.

## Bagaimana dengan tangan lainnya

Pembaca kidal memegang ponsel dengan tangan kiri dan mudah menjangkau tepi kiri. Setiap bawaan yang mengasumsikan tangan kanan salah untuk kira-kira satu dari sepuluh pembaca, dan salah dengan cara yang tak terlihat jika Anda hanya menguji dengan tangan sendiri.

Karena itu zonanya simetris: pita yang sama di kedua tepi, dicerminkan vertikal. Satu-satunya asimetri adalah mana yang maju, dan itu mengikuti arah baca bukan tangan — buku kiri-ke-kanan maju di tepi kanan, apakah pembacanya tangan kanan atau kidal.

Untuk aksara kanan-ke-kiri pemetaannya berbalik, yang merupakan perilaku benar dan sumber bug yang mengejutkan umum di pembaca yang mengodekan "kanan berarti berikutnya" secara tetap.

## Perangkap ketuk ganda

Satu lagi cara gagal yang layak dicatat: ketuk ganda.

Dalam tampilan dua halaman atau diperbesar, ketuk ganda berarti "perbesar". Dalam tampilan satu halaman ia tidak berarti apa-apa, jadi ia jatuh ke apa pun yang dilakukan penangan ketuk tunggal — yaitu balik halaman. Hasilnya, pembaca yang mengetuk dua kali cepat, seperti orang lakukan saat antarmuka terasa lambat, membalik dua halaman dan kehilangan tempat.

Perbaikannya adalah menahan aksi ketuk tunggal selama jendela ketuk ganda sebelum menjalankannya. Itu menambah sekitar 250 milidetik latensi pada setiap balik halaman, yang terdengar tak dapat diterima dan tidak: balik halaman toh dianimasikan, dan jeda yang dirasakan lebih kecil daripada gangguan alternatifnya.

Catatan berikutnya tentang teksnya sendiri: mengapa pemisahan kata otomatis mati sampai Anda memintanya.
