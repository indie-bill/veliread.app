---
title: "Proving a screen is readable without looking at it"
summary: "A hierarchy dump tells you what is on the screen, never what it looks like. When the tooling cannot view a screenshot, the contrast of a label becomes a number you can measure from raw pixels - and the measurement caught a 1.8:1 failure that every earlier check had missed."
date: "2026-10-26"
order: 12
readingMinutes: 6
language: "pt"
---

Testar a interface de um leitor sem um par de olhos significa resolver, repetidas vezes, a pergunta do que um screenshot pode e não pode dizer. Por muito tempo a resposta aqui era simples: o dump da hierarquia carrega todo texto, todo controle, toda descrição. O que ele não carrega é cor.

Então, quando alguém perguntou se a mensagem da estante vazia continua legível no modo noturno, a resposta honesta era "provavelmente". O tema diz fundo preto, o tema da plataforma diz texto claro, e probabilidade não é verificação.

## A medição

A tela tem 1080 por 1920. O dump dá os limites exatos do título. Um screenshot dá os pixels. Entre os dois cabe um script muito curto: pegue a faixa dentro dos limites, pegue a faixa ao lado, compare a luminância. Os pixels dos glifos do título mediram 179 sobre um fundo de 0. Isso dá uma razão de contraste de mais ou menos catorze para um. Não "provavelmente legível" — legível, medido.

O mesmo script, apontado para o cartão de continuar lendo no tema claro, retornou 1,8 para 1. O rótulo verde estava sobre um cartão translúcido em cima de uma barra verde: a cor da marca tinha anulado a cor da marca, e nenhuma verificação anterior notou, porque nenhuma verificação anterior olhava cor. O conserto foi parar de pintar o rótulo de verde e deixá-lo herdar a cor de texto do tema, que é a única cor que o design já garante nos dois modos.

## A reversão

A expectativa era que a parte difícil do teste visual fossem os olhos. A descoberta real é que uma medição pequena e chata pega falhas que os olhos teriam precisado de sorte para ver — um rótulo uma vez e oito mais claro do que o fundo parece erro de impressão, não descuido. E a medição escala: uma vez que o script existe, toda questão futura de cor fica a uma execução de distância, incluindo as que ninguém perguntou ainda.

## O que isso não resolve

A amostragem de pixels mede texto contra o fundo dele. Ela não diz nada sobre o texto ser as palavras certas, sobre um glifo ser um quadrado de tofu ou sobre um layout ser bonito. Uma tela pode passar em toda medição de contraste e ainda estar errada. A medição é um piso, não uma revisão.

## A decisão de produto

Um aplicativo de leitura é, em grande parte, texto sobre um fundo. O contraste é a única propriedade visual que determina se o produto funciona para uma fatia grande dos usuários. Ele merece o mesmo tratamento de toda outra afirmação no código: verificada, com um número, ou não afirmada.
