---
title: "EPUB vs MOBI vs AZW3: which one should you keep"
description: "Three formats, one is a container of web pages, one is a 1990s Palm document, one is Amazon's version of the first. What each stores, who can open it, and when converting is worth the trouble."
category: "Where to Read"
pubDate: "2026-11-24"
authorNote: "Opens all three daily and has opinions about which one survives a decade."
readingMinutes: 7
related: ["kindle-books-on-android", "choosing-an-android-ebook-reader"]
---

Se você está reconstruindo uma biblioteca e só pode guardar um formato, guarde **EPUB**. Tudo abaixo explica por quê, e o que você perde.

## O que cada formato realmente é

**EPUB** é um arquivo ZIP de XHTML, CSS e imagens com um manifesto. O texto se rediagrama: o mesmo arquivo fica certo num telefone, num tablet e num leitor de tinta eletrônica. Suporta fontes embutidas, SVG, notas de rodapé e — no EPUB 3 — áudio e matemática. É um padrão aberto mantido pelo W3C, e é por isso que nenhuma empresa sozinha consegue retirar o suporte.

**MOBI** é um formato da era Palm, adotado pela Mobipocket e depois pela Amazon. É um binário único com HTML dentro, controle de estilo mínimo e limites conhecidos em imagens e tabelas. A Amazon o descontinuou para novas compras anos atrás.

**AZW3** é o sucessor do MOBI na Amazon: essencialmente Mobipocket com melhor suporte a CSS e fontes embutidas. É um MOBI melhor, não um padrão portável. Fora do ecossistema da Amazon, o suporte depende de leitores que o engenham ao contrário — muitos conseguem, bem o bastante para que arquivos AZW3 sem proteção abram normalmente em aplicativos de terceiros.

## A comparação prática

| | EPUB | MOBI | AZW3 |
|---|---|---|---|
| Rediagrama para qualquer tela | sim | sim, mais ou menos | sim |
| Fontes embutidas | sim | limitado | sim |
| Tabelas e layout complexo | bom | ruim | melhor |
| Notas de rodapé e pop-ups | sim | complicado | sim |
| Padrão aberto | sim | não | não |
| Suporte dos leitores no Android | universal | amplo | amplo |
| Risco de perder o suporte | o menor | o maior | médio |

## O que "converter" realmente custa

Converter entre formatos de texto rediagramável costuma ser sem perdas o bastante para ninguém notar. Converter MOBI para EPUB com o Calibre mantém capítulos, notas de rodapé e imagens; as principais perdas são as escolhas exatas de estilo e às vezes o sumário. Converter no outro sentido é onde a qualidade cai: recursos do EPUB que o MOBI não consegue expressar são descartados em silêncio.

Livros de layout fixo — quadrinhos, livros de receita, infantis com texto como imagem — são outra questão. Converter esses normalmente significa rasterizar páginas, e é por isso que os formatos de quadrinho existem separadamente (ver o guia de CBZ).

## Quando converter, e quando não

**Converta** se você tem uma pilha de arquivos MOBI e quer uma biblioteca num formato só, ou se o seu leitor preferido lida melhor com EPUB.

**Não converta** se o livro é de layout fixo, se é um escaneamento (mantenha PDF ou DJVU) ou se o arquivo já abre corretamente — converter é um risco que você corre sem ganho.

**Nunca converta** uma compra protegida por DRM com uma ferramenta de terceiros: a conversão exige quebrar o bloqueio, o que é uma questão legal separada do suporte ao formato.

## O teste dos dez anos

Pergunte qual arquivo ainda abre em 2036. O EPUB, como padrão do W3C com dezenas de implementações independentes, é a aposta mais segura. Um arquivo MOBI depende da tolerância continuada de uma única empresa a um formato velho — e a Amazon já parou de vendê-los.

Se você está escolhendo o que arquivar, escolha EPUB. Guarde o original como backup, e mantenha instalado um leitor que foi projetado em torno de arquivos abertos em vez de uma loja.
