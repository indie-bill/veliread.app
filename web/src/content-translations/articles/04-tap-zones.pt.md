---
title: "The left-edge tap zone that a one-handed reader cannot reach"
summary: "Page-turn zones are designed on a tablet and used on a phone. At 360dp wide, a 20% edge strip is eleven millimetres of glass under the base of your thumb — which is why the default changed."
date: "2026-10-13"
order: 4
readingMinutes: 7
language: "pt"
---

Zonas de toque parecem o recurso mais simples de um leitor: a faixa da esquerda volta, a da direita avança, o meio abre o menu. Aí você usa isso num telefone, com uma mão, num ônibus, e descobre que a geometria foi projetada para um aparelho que ninguém segura desse jeito.

## A aritmética

Um telefone típico reporta uma largura de cerca de 360 a 412 pixels independentes de densidade. Fiquemos com 360. Uma zona de borda de 20% são 72dp. Na densidade padrão, isso dá uns 11 milímetros de vidro — mais ou menos a largura de um polegar, medida da moldura para dentro.

Agora segure o telefone com a mão direita. A base do polegar fica perto do canto inferior direito, e o polegar varre um arco cujo centro é o canto inferior direito. O canto superior esquerdo é o ponto mais distante desse arco: é o único lugar na tela que você não alcança sem mudar a pegada.

Ponha ali a zona de "página anterior" e duas coisas acontecem. Os leitores param de usá-la e passam a deslizar, ou mudam a pegada a cada virada para trás, que é exatamente o movimento que a zona deveria poupar.

## Por que as zonas existem

Porque o deslize tem o próprio modo de falha. Um deslize horizontal numa página de texto compete com a seleção de texto, com a rolagem horizontal num PDF ampliado e com o gesto de voltar do próprio sistema na borda da tela. Um toque é inequívoco: ou acertou uma zona, ou não.

Então as zonas merecem ficar. A pergunta é onde elas vão e qual a largura.

## O que mudamos

A largura padrão da borda agora é menor do que era, e as zonas são espelhadas na vertical em vez de ocupar a altura inteira.

O raciocínio: num telefone, a faixa alcançável são os dois terços inferiores. Uma zona que ocupa a altura inteira põe a maior parte da área onde o polegar não está e — pior — põe parte dela sob a palma quando o telefone é segurado frouxo. Uma zona que ocupa só a faixa inferior é menor, mais fácil de acertar de propósito e muito mais difícil de acertar por acidente.

A faixa vertical também resolve uma queixa antiga sobre a tira do topo: num telefone com notch ou câmera perfurada, a borda superior é área de gesto do sistema em alguns aparelhos, e o toque nunca chega ao aplicativo.

## Virada acidental é pior que virada perdida

Uma virada perdida custa um deslize. Uma virada acidental custa ao leitor o lugar dele no parágrafo e — se ele não perceber na hora — um minuto de releitura confusa.

Então as zonas são enviesadas para errar em vez de disparar: um toque tem de cair dentro da faixa, não perto da borda dela, e um toque que chega poucos milissegundos depois de uma rolagem é descartado em vez de interpretado. Essa última regra existe porque um gesto de rolagem que termina com o dedo levantado é, geometricamente, um toque no ponto onde o dedo parou de se mover.

## Por que é configurável

Porque a resposta correta depende da mão, do aparelho e da capa. Um telefone de 6 polegadas numa capa fina e um tablet de 10 polegadas numa capa com fecho não são o mesmo instrumento, e a mesma porcentagem produz uma faixa de 11mm num e de 40mm no outro.

O padrão é um palpite que vale para a maioria dos telefones. A configuração existe para os leitores para quem o palpite está errado, e as larguras são expostas em porcentagem em vez de milímetros porque o aplicativo não tem como saber a largura física da tela.

## A regra que isso produziu

Qualquer interação que um leitor realiza mais de cem vezes por livro tem de ser avaliada pela geometria da mão, não pela geometria do layout. Virada de página, brilho e o gesto de menu se encaixam todos. O resto — as configurações tocadas uma vez — pode ser desenhado num monitor de mesa e ninguém vai notar.

## E a outra mão

Um leitor canhoto segura o telefone com a mão esquerda e alcança a borda esquerda com facilidade. Todo padrão que assume a mão direita está errado para cerca de um leitor em dez, e está errado de um jeito invisível se você só testar com a própria mão.

As zonas são, portanto, simétricas: a mesma faixa nas duas bordas, espelhadas na vertical. A única assimetria é qual delas avança, e isso segue a direção de leitura, não a mão — um livro da esquerda para a direita avança na borda direita, seja o leitor destro ou canhoto.

Para escritas da direita para a esquerda o mapeamento inverte, o que é o comportamento correto e uma fonte surpreendentemente comum de bugs em leitores que fixam no código que "direita significa próximo".

## A armadilha do toque duplo

Mais um modo de falha que vale registrar: o toque duplo.

Numa visão de duas páginas ou ampliada, um toque duplo significa "aproximar". Numa visão de página única não significa nada, então ele cai no que o manipulador de toque simples faz — que é virar a página. O resultado é que um leitor que toca duas vezes rápido, como as pessoas fazem quando uma interface parece lenta, vira duas páginas e perde o lugar.

A correção é segurar a ação do toque simples durante a janela do toque duplo antes de efetivá-la. Isso acrescenta uns 250 milissegundos de latência a cada virada de página, o que soa inaceitável e não é: a virada é animada de qualquer forma, e o atraso percebido é menor do que o incômodo da alternativa.

A próxima nota é sobre o texto em si: por que a hifenização automática fica desligada até você pedir por ela.
