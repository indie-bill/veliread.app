---
title: "EPUB vs MOBI vs AZW3: which one should you keep"
description: "Three formats, one is a container of web pages, one is a 1990s Palm document, one is Amazon's version of the first. What each stores, who can open it, and when converting is worth the trouble."
category: "Where to Read"
pubDate: "2026-11-24"
authorNote: "Opens all three daily and has opinions about which one survives a decade."
readingMinutes: 7
related: ["kindle-books-on-android", "choosing-an-android-ebook-reader"]
---

ライブラリを作り直していて一つの形式しか保てないなら、**EPUB** を保て。以下がその理由と、失うものを説明する。

## 各形式は実際に何か

**EPUB** は XHTML、CSS、画像とマニフェストの ZIP アーカイブだ。テキストはリフローし、同じファイルがスマートフォン、タブレット、電子ペーパーで正しく見える。埋め込みフォント、SVG、脚注、そして EPUB 3 では音声と数式をサポートする。W3C が維持するオープン標準で、だから一社だけがサポートを撤回できない。

**MOBI** は Palm 時代の形式で、Mobipocket に、そして Amazon に採用された。中に HTML を持つ単一バイナリで、スタイル制御は最小、画像と表に既知の制限がある。Amazon は数年前に新規購入向けに廃止した。

**AZW3** は Amazon の MOBI の後継だ。本質的に Mobipocket で、CSS サポートと埋め込みフォントが良い。より良い MOBI で、可搬な標準ではない。Amazon のエコシステムの外では、サポートはリーダーがリバースエンジニアリングすることに依存し、多くが十分うまくやるので、保護されていない AZW3 は第三者アプリで問題なく開く。

## 実用の比較

| | EPUB | MOBI | AZW3 |
|---|---|---|---|
| どの画面にもリフロー | 可 | おおよそ可 | 可 |
| 埋め込みフォント | 可 | 限定的 | 可 |
| 表と複雑なレイアウト | 良好 | 貧弱 | より良い |
| 脚注とポップアップ | 可 | ぎこちない | 可 |
| オープン標準 | 可 | 不可 | 不可 |
| Android のリーダー対応 | 普遍的 | 広い | 広い |
| サポート喪失のリスク | 最小 | 最大 | 中 |

## 「変換」が実際に何を費やすか

リフロー可能なテキスト形式間の変換は、たいてい誰も気づかないほど無損失だ。Calibre で MOBI を EPUB にすると章、脚注、画像が保たれる。主な損失は正確なスタイルの選択と、時には目次だ。逆方向が質の落ちる場所で、MOBI が表現できない EPUB の機能が静かに落とされる。

固定レイアウトの本——コミック、料理本、テキストが画像の絵本——は別問題だ。それらの変換はたいていページのラスタライズを意味し、コミック形式が別に存在する理由でもある（CBZ ガイド参照）。

## 変換すべきとき、すべきでないとき

**変換せよ。** MOBI が山ほどあり一つのライブラリを一つの形式にしたいなら、あるいは選んだリーダーが EPUB を最もよく扱うなら。

**変換するな。** 本が固定レイアウト、スキャン（PDF か DJVU を保て）、すでに正しく開くなら。変換は利得のないリスクだ。

**決して変換するな。** DRM 保護された購入品を第三者ツールで。変換は錠を破る必要があり、それは形式サポートとは別の法的問題だ。

## 十年テスト

2036 年にもまだ開くファイルはどれかと問え。独立した実装が数十ある W3C 標準の EPUB が最も安全な賭けだ。MOBI ファイルは一社が古い形式への寛容を続けるかに依存し、Amazon はすでに販売をやめた。

何をアーカイブするか選ぶなら EPUB を選べ。元をバックアップとして保ち、店ではなくオープンなファイルを軸に設計されたリーダーを入れておけ。
