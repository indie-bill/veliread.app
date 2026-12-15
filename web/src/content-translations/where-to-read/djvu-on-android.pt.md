---
title: "DJVU on Android: the format that scans better than PDF"
description: "DJVU exists because scanned pages are images, not text, and PDF stores them badly. The format is smaller, faster on old phones, and supported by fewer readers than it deserves."
category: "Where to Read"
pubDate: "2026-11-17"
authorNote: "Kept DJVU support in the fork because scanned academic books still arrive in this format."
readingMinutes: 7
related: ["choosing-an-android-ebook-reader"]
---

Um arquivo DJVU é um livro escaneado codificado para o jeito como os escaneamentos realmente são: muito papel branco, pouca tinta e um fundo que se repete. O formato foi projetado na AT&T nos anos 1990 exatamente para isso, e para um certo tipo de livro ainda vence o PDF num telefone por uma margem larga.

## Onde o DJVU ainda ganha

Um livro acadêmico escaneado de 300 páginas em PDF costuma ter de 60 a 200 MB. O mesmo livro em DJVU costuma ter de 5 a 20 MB, e as páginas renderizam mais rápido num aparelho antigo porque o decodificador faz menos trabalho. Num telefone com 3 GB de RAM e um chip intermediário, essa diferença é a diferença entre um livro utilizável e um indicador de progresso girando.

O DJVU também lida melhor com camadas de texto num caso específico: o OCR aplicado a uma página escaneada pode ser guardado junto da imagem, então o livro continua pesquisável sem ser recomposto.

## Onde ele perde

Em quase todo o resto. Não há jeito mainstream de criar um arquivo DJVU — você precisa do `djvulibre` e de um fluxo de escaneamento. Editar não é uma coisa que existe. A seleção de texto só funciona quando há uma camada de OCR, e mesmo assim o layout do texto não é preservado. E o número de aplicativos Android que o abrem é pequeno, que é o problema real do formato.

## Que leitores Android abrem DJVU

O Librera e seu fork OmniShelf abrem DJVU, usando um decodificador nativo. O KOReader tem suporte na maioria das builds. O Moon+ Reader não. Se o DJVU faz parte da sua biblioteca, essa única linha estreita a escolha para dois ou três aplicativos.

## Converter DJVU para PDF

É possível, e é uma escolha razoável se você precisar usar um leitor sem suporte a DJVU — a ferramenta usual é o `ddjvu`, do djvulibre:

```
ddjvu -format=pdf -quality=85 book.djvu book.pdf
```

Espere o arquivo crescer de três a dez vezes. As páginas escaneadas passam a ser guardadas como imagens com compressão menos eficiente, que é exatamente o problema que o DJVU foi inventado para resolver.

## Quando o telefone é o aparelho errado para o arquivo

Um escaneamento A4 de 300 páginas não é confortável numa tela de 6 polegadas, seja qual for o formato. Se você lê DJVU com regularidade, um aparelho de tinta eletrônica ou um tablet vai te servir melhor do que qualquer aplicativo de telefone — o formato está bem, a tela é a restrição. Para uso ocasional, um leitor que abre DJVU sem converter basta.
