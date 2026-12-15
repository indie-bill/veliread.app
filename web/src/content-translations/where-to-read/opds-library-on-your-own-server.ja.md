---
title: "How to set up an OPDS library on your own server"
description: "OPDS is a catalogue format, not a store: a plain feed of books that any compatible reader can browse. Here is a working setup with Calibre-Web, what the reader sees, and the security details that matter."
category: "Where to Read"
pubDate: "2026-12-04"
authorNote: "Runs one on a home server and reads from it on the commute."
readingMinutes: 9
related: ["epub-mobi-azw3-which-to-keep", "choosing-an-android-ebook-reader"]
---

OPDS は Open Publication Distribution System の略で、本とそのダウンロードリンクを並べる Atom フィードだ。「書店」から支払い、アカウント、推薦を除いた部分で、リーダーが閲覧できるカタログにすぎない。

なぜ手間をかけるか。ファイルのフォルダを、どこからでも届くライブラリに変えるからだ。表紙、著者、シリーズ付きで、何も企業に送らずに。

## 必要なもの

- つけっぱなしの機械。自宅サーバー、NAS、小さな VPS
- 一つのディレクトリに入れた本
- OPDS を話すサーバーアプリ一つ
- OPDS カタログを追加できるリーダー（OmniShelf、KOReader、Moon+ ほか複数）

## Calibre-Web で五分の設定

Calibre-Web が最も一般的な選択だ。Calibre ライブラリを HTTP で提供し、安定したパスで OPDS を公開する。

```
# 1. ライブラリの場所
mkdir -p ~/books

# 2. 起動（Docker を示す。Python インストールも同じ）
docker run -d --name calibre-web \
  -p 8083:8083 \
  -e PUID=1000 -e PGID=1000 \
  -v ~/calibre-library:/config \
  -v ~/books:/books \
  --restart unless-stopped \
  technosoft2000/calibre-web
```

`http://あなたのサーバー:8083` を開き、ウィザードを終え、ライブラリを `/books` に向ける。OPDS カタログはここにある。

```
http://あなたのサーバー:8083/opds
```

Web UI なしでカタログだけ欲しいなら、COPS がより軽い代替だ。Calibre のフォルダを OPDS として提供し、それ以外は何もしない。それを求める人もいる。

## リーダーに追加する

リーダーで「カタログを追加」（または「OPDS」）を選び、上の URL を入力する。サーバーがパスワードの後ろにあるなら、カタログの項目に同じユーザー名とパスワードを入れる。リーダーは閲覧できるリストを表示する。著者別、シリーズ別、新しい順。

本を取得するとリーダー自身のストレージにダウンロードされ、オフラインで使えるまま残る。スマートフォンのカタログの要点だ。

## 実際に重要なセキュリティの細部

**TLS なしで開いたインターネットに露出するな。** 証明書付きのリバースプロキシの後ろに置き（Caddy と Traefik なら数行）、パスワードを要求せよ。認証なしで応答するライブラリのエンドポイントは、開いたファイルサーバーだ。

**アプリ自体で認証を有効にせよ。** Calibre-Web にはユーザーとゲストモードがあり、ゲストは無効のままにせよ。

**個人利用なら VPN か Tailscale を選べ。** サーバーが自分専用なら、プライベートなオーバーレイネットワークは露出するものが何もなく、更新する証明書もないことを意味する。

**ライブラリのディレクトリをバックアップせよ、コンテナではなく。** コンテナは使い捨てで、本とデータベースはそうではない。

## よくある問題

**リーダーが空のカタログを表示する。** ほとんどは末尾のスラッシュの問題だ。サーバーによっては `/opds/` を公開し `/opds` をリダイレクトし、一部のリーダーはそのリダイレクトを追わない。スラッシュを足せ。

**表紙がない。** Calibre はメタデータから表紙を生成する。ファイルを手で追加したなら、サーバーでメタデータのダウンロードを一度実行せよ。

**大きなファイルでダウンロードが失敗する。** 一部のプロキシにサイズ上限がある。リーダーではなくプロキシで上限を上げよ。

## これが読者にとって重要な理由

プライベートな OPDS カタログは店の反対だ。推薦も錠も、他人の機械のアカウントもない。ライブラリをクラウドサービスに渡さずにデバイス間で読む唯一の方法でもある。対応するリーダー——良いものが複数ある——が、自宅のライブラリを本当に可搬にする。
