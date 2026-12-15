---
title: "CBZ and CBR on Android: what the format is and which readers open it"
description: "A CBZ is a ZIP file of images with a misleading name. That explains both why comic readers on phones look strange and why some apps refuse to open a file that is, technically, a valid archive."
category: "Where to Read"
pubDate: "2026-11-13"
authorNote: "Added comic archive support so that image-only CBZ files open without converting them first."
readingMinutes: 7
related: ["choosing-an-android-ebook-reader"]
---

Arquivos de quadrinhos são o formato mais mal compreendido no Android. Um CBZ é um arquivo ZIP de imagens, opcionalmente com um `ComicInfo.xml` descrevendo a série, renomeando um `.zip` para `.cbz`. Um CBR é a mesma coisa num arquivo RAR. Não há DRM, nem índice, nem sumário — só páginas, em ordem alfabética.

Essa simplicidade é a razão de os arquivos de quadrinhos serem portáveis e de os leitores discordarem sobre eles.

## Por que alguns aplicativos recusam um arquivo válido

Três razões, todas comuns:

**O filtro de extensão.** Um aplicativo que só reconhece `epub`, `pdf` e `txt` não vai mostrar o arquivo de jeito nenhum, mesmo que conseguisse abri-lo como um ZIP de imagens.

**A ordem das páginas.** Os arquivos são lidos em ordem de classificação natural, então `page10.png` vem antes de `page2.png` numa ordenação numérica ingênua. Bons leitores ordenam naturalmente; os ruins mostram as páginas numa ordem que parece aleatória.

**A memória.** Um quadrinho de 200 páginas com 2.000 pixels de largura não é um documento; é um álbum de fotos. Leitores que decodificam toda página para a memória ficam sem ela. Leitores que decodificam uma página de cada vez não ficam.

## O que verificar antes de se comprometer com um leitor

Abra um quadrinho com pelo menos 20 páginas e verifique quatro coisas:

1. Ele aparece na lista de arquivos sem renomear a extensão?
2. As páginas estão na ordem certa?
3. Virar página para frente e para trás continua instantâneo depois da décima página?
4. Ele lembra a página em que você parou, por arquivo?

O quarto ponto é onde a maioria dos leitores falha em silêncio. Um quadrinho é lido em muitas sessões curtas; se o leitor sempre começa na página um, você vai parar de usá-lo.

## Converter, em vez disso?

Converter CBZ para PDF não resolve nada num telefone — você troca um formato bem compreendido por um mais pesado. Converter para EPUB é pior: quadrinhos não são texto, e o contêiner EPUB de layout fixo acrescenta uma especificação sem acrescentar um recurso.

A única conversão que vale a pena é renomear `.cbr` para `.cbz` quando o arquivo é na verdade um ZIP mal rotulado por uma ferramenta velha. Verifique com qualquer visualizador de arquivos: se abrir como um ZIP normal, renomeie.

## Que leitores Android dão conta de quadrinhos

Moon+ Reader, KOReader, Librera e OmniShelf abrem CBZ e CBR. As diferenças estão na ordem das páginas, na velocidade de virada com imagens grandes e em se o leitor lembra o seu lugar por arquivo. Num telefone, a tela é pequena o bastante para que um leitor que ajusta a página à largura e deixa você tocar duas vezes para ampliar costuma ser mais confortável do que um com navegação elaborada quadro a quadro.

Se a sua biblioteca é de quadrinhos *e* de livros, escolha o leitor que faz bem as duas coisas em vez de instalar dois — trocar de aplicativo por causa de um formato é atrito que você paga em toda sessão.
