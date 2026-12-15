---
title: "CBZ and CBR on Android: what the format is and which readers open it"
description: "A CBZ is a ZIP file of images with a misleading name. That explains both why comic readers on phones look strange and why some apps refuse to open a file that is, technically, a valid archive."
category: "Where to Read"
pubDate: "2026-11-13"
authorNote: "Added comic archive support so that image-only CBZ files open without converting them first."
readingMinutes: 7
related: ["choosing-an-android-ebook-reader"]
---

コミックアーカイブは Android で最も誤解されている形式だ。CBZ は画像の ZIP アーカイブで、任意でシリーズを記述する `ComicInfo.xml` を含み、`.zip` を `.cbz` に改名したものだ。CBR は同じものを RAR アーカイブに入れたものだ。DRM も索引も目次もない。ただページがあり、アルファベット順に並ぶ。

その単純さが、コミックアーカイブが可搬である理由であり、読者がそれについて意見を異にする理由だ。

## 一部のアプリが有効なアーカイブを拒む理由

三つの理由、どれもよくある。

**拡張子フィルター。** `epub`、`pdf`、`txt` だけを認識するアプリは、画像の ZIP として開けるのに、ファイルをまったく表示しない。

**ページ順。** アーカイブは自然な並び順で読まれ、素朴な数値ソートでは `page10.png` が `page2.png` より前に来る。良いリーダーは自然に並べ、悪いリーダーはランダムに見える順で表示する。

**メモリ。** 幅 2,000 ピクセルの 200 ページのコミックは文書ではなく写真アルバムだ。すべてのページをメモリにデコードするリーダーは不足し、一ページずつデコードするリーダーは不足しない。

## リーダーを選ぶ前に確かめること

少なくとも 20 ページのコミックを開き、四つを確かめる。

1. 拡張子を変えずにファイル一覧に現れるか。
2. ページは正しい順か。
3. 十ページ目以降も前後のページ送りが即座か。
4. ファイルごとに止めたページを覚えるか。

四点目が、大半のリーダーが静かに失敗する場所だ。コミックは短い時間で何度も読まれる。リーダーが常に一ページ目から始めるなら、使わなくなる。

## 変換した方がいいのか

CBZ を PDF に変換してもスマートフォンでは何も解決しない。よく理解された形式を、より重い形式と交換するだけだ。EPUB への変換はさらに悪い。コミックはテキストではなく、固定レイアウトの EPUB コンテナは機能を足さず仕様を足す。

価値のある変換は一つだけだ。アーカイブが古いツールに誤ってラベル付けられた ZIP であるとき、`.cbr` を `.cbz` に改名すること。任意のアーカイブビューアで確かめ、普通の ZIP として開くなら改名せよ。

## どの Android リーダーがコミックを扱うか

Moon+ Reader、KOReader、Librera、OmniShelf はすべて CBZ と CBR を開く。違いはページ順、大きな画像でのページ送り速度、ファイルごとに位置を覚えるかどうかだ。スマートフォンでは画面が十分小さいので、ページを幅に合わせ、ダブルタップでズームできるリーダーの方が、精巧なコマ割りナビゲーションのあるものより快適なことが多い。

ライブラリがコミック*と*本なら、二つインストールするのではなく、両方をうまくやるリーダーを選べ。形式のためにアプリを切り替えるのは、セッションごとに払う摩擦だ。
