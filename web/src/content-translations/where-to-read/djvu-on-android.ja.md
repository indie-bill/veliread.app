---
title: "DJVU on Android: the format that scans better than PDF"
description: "DJVU exists because scanned pages are images, not text, and PDF stores them badly. The format is smaller, faster on old phones, and supported by fewer readers than it deserves."
category: "Where to Read"
pubDate: "2026-11-17"
authorNote: "Kept DJVU support in the fork because scanned academic books still arrive in this format."
readingMinutes: 7
related: ["choosing-an-android-ebook-reader"]
---

DJVU ファイルは、スキャンが実際にどう見えるかに合わせて符号化されたスキャン本だ。ほとんど白い紙、少しのインク、繰り返す背景。形式は 1990 年代に AT&T でまさにこのために設計され、ある種の本ではスマートフォン上で PDF に大きな差で勝つ。

## DJVU がまだ勝つ場所

300 ページの学術書のスキャンを PDF にすると、しばしば 60 から 200MB になる。同じ本を DJVU にすると典型的に 5 から 20MB で、デコーダの仕事が少ないので古い端末でもページが速く描画される。3GB の RAM とミドルレンジのチップのスマートフォンでは、その差は使える本と回り続ける進捗表示の差だ。

DJVU は一つの特定のケースでテキスト層もよく扱う。スキャンしたページに適用した OCR を画像の隣に保存でき、本を組み直さずに検索可能なままにできる。

## 負ける場所

ほぼ他のすべて。DJVU ファイルを作る一般的な手段はなく、`djvulibre` とスキャンの流れが要る。編集というものがない。テキスト選択は OCR 層があるときだけ機能し、それでもテキストのレイアウトは保たれない。開ける Android アプリの数は少なく、それが形式の本当の問題だ。

## どの Android リーダーが DJVU を開くか

Librera とそのフォーク OmniShelf はネイティブデコーダで DJVU を開く。KOReader はほとんどのビルドで対応する。Moon+ Reader はしない。DJVU がライブラリの一部なら、その一行が選択を二つか三つのアプリに絞る。

## DJVU を PDF に変換する

可能で、DJVU 対応のないリーダーを使わざるをえないなら妥当な選択だ。よく使う道具は djvulibre の `ddjvu`。

```
ddjvu -format=pdf -quality=85 book.djvu book.pdf
```

ファイルが三倍から十倍に育つと予想せよ。スキャンしたページは圧縮効率の悪い画像として保存され、それはまさに DJVU が解決するために発明された問題だ。

## スマートフォンがそのファイルに間違ったデバイスであるとき

300 ページの A4 スキャンは、形式にかかわらず 6 インチの画面では快適でない。DJVU を定期的に読むなら、電子ペーパーのデバイスかタブレットがどんなスマートフォンのアプリより役に立つ。形式は良く、画面が制約だ。時々の利用なら、変換せずに DJVU を開くリーダーで足りる。
