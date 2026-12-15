---
title: "OmniShelf——这张引文背后的阅读器"
description: "你打开了一张分享的引文卡片。生成它的应用是一款免费开源的 Android 阅读器：34 种格式、离线文本转语音、没有广告、没有应用内购买、没有追踪。"
eyebrow: "分享卡片"
---

# 有人与你分享了一段引文

它由 **OmniShelf** 生成——一款 Android 上免费的电子书与文档阅读器。卡片在发送者的手机上渲染，用的书就在那部手机里——生成它没有上传任何东西，发送它也没有上传任何东西。

## 它是什么

一款为你已拥有的书准备的阅读器。它打开 34 种文件类型——PDF、EPUB、MOBI、AZW3、FB2、DJVU、漫画压缩包 CBZ 和 CBR、DOCX、ODT、RTF、Markdown、纯文本等——并支持离线阅读，文本转语音覆盖 55 种语言。

没有广告，没有应用内购买，没有订阅，没有账号，也没有任何形式的追踪代码。应用不含分析 SDK，也不读取广告 ID。你的书、你的高亮和你的阅读进度都留在手机上；本项目不运营任何服务器。源码以 AGPL-3.0 公开，以上种种都可以核查，而不必凭信。

## 五种卡片版式

你打开的这张是五分之一。它们跟随你阅读时所用主题，各自以不同的排布呈现原文、日期和一行小小的署名。

<figure>
  <img src="/shots/card-date.jpg" width="480" height="640" alt="浅色引文卡片：大字日期、原文和 OmniShelf 署名" loading="lazy" />
  <figcaption>日期——你读到它的那天，以大字呈现。</figcaption>
</figure>

<figure>
  <img src="/shots/card-quote.jpg" width="480" height="640" alt="深色引文卡片：引号、原文和二维码" loading="lazy" />
  <figcaption>引文——深色，以原文为主。</figcaption>
</figure>

<figure>
  <img src="/shots/card-spine.jpg" width="480" height="640" alt="深色引文卡片：红色书脊与竖排日期" loading="lazy" />
  <figcaption>书脊——为长段落设计的非对称卡片。</figcaption>
</figure>

<figure>
  <img src="/shots/card-frame.jpg" width="480" height="640" alt="带边框的浅色引文卡片：文字居中，署名在页脚" loading="lazy" />
  <figcaption>边框——带边框的卡片，文字居中。</figcaption>
</figure>

每张卡片的角落都有一个指向本页的二维码——你就是这样来到这里的。

## 它擅长什么

- 文本转语音，用设备自己的语音，不需要网络
- 日间、夜间、羊皮纸与自定义主题，字型与间距可精细调节
- 高亮、笔记和书签，书架上还有“继续阅读”卡片
- 五个书架，四种版式，即时搜索，OPDS 目录
- 55 种界面语言，跟随手机的语言

## 它不做什么

- 不支持 DRM：Adobe、Kindle 和 LCP 的书打不开
- 没有跨设备同步：没有账号，也就没有可供同步的服务器
- 没有 iOS 版
- 没有云书库，没有推荐，没有社交信息流

## 获取

- [Google Play](https://play.google.com/store/apps/details?id=cc.omnishelf.reader)——正常的安装方式，更新由 Play 负责
- [从发布页获取 APK](/apk/)——已签名，公布 SHA-256，适合没有 Play 的手机
- [源码](https://github.com/tt7247129-sys/omnishelf)——AGPL-3.0

## 做你自己的卡片

阅读时长按一个词，打开选择面板，选择**分享引文**。五种版式，卡片采用你阅读时所用主题，文字上没有水印，也不需要账号。

如果你正在几款阅读器之间犹豫，[对比页](/compare/)写明了每款竞争者更强的地方——其余问题请看 [FAQ](/faq/)。
