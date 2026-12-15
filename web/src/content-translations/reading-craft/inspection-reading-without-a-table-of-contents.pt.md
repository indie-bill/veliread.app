---
title: "Inspection reading without a table of contents"
description: "Adler's second reading level assumes you can flip to the contents page. On a phone the contents page is a scrolling menu, and the chapter you want is often not in it at all. What survives, and what we changed."
category: "Reading Craft"
pubDate: "2026-11-03"
authorNote: "Spent two weeks timing how long it takes to reach a chapter on a phone before changing the outline panel described here."
readingMinutes: 8
related: ["marginalia-budget"]
---

A leitura de inspeção é o nível que ninguém ensina e todo mundo usa. Você tem um livro sobre o qual não sabe se quer ler. Gasta dez minutos com ele: folha de rosto, prefácio, sumário, índice, um parágrafo do meio de dois capítulos. Aí você decide. Adler chamou isso de arte de pegar a essência antes de se comprometer, e o método inteiro se apoia num fato físico — o de que o aparato de um livro está arranjado para que o olho possa percorrê-lo depressa.

Esse aparato é exatamente o que um telefone destrói, e a destruição não é uniforme.

## Para que servia a página de sumário

Um sumário impresso é um retângulo único. Doze capítulos cabem numa página, e a forma da lista — o comprimento dos títulos dos capítulos, onde as partes quebram, quais capítulos têm subseções — é informação que você absorve sem ler. Você consegue ver que o livro tem o peso no começo, ou que um capítulo tem três vezes o comprimento dos outros, antes de ter lido uma palavra de qualquer um deles.

Num telefone de 6,7 polegadas, o documento de navegação de um EPUB é renderizado como uma lista com rolagem. Num tamanho de texto confortável, uma tela cabe umas onze linhas. Um livro de quinze capítulos com subseções dá trinta e cinco linhas. Então a leitura de inspeção vira uma rolagem: você vê as primeiras onze, desliza, vê as onze seguintes, e perdeu a forma.

Medimos o custo do jeito menos científico disponível: de uma abertura a frio de um PDF de 320 páginas até ter a frase de abertura do capítulo cinco na tela, usando o sumário embutido. A primeira versão da nossa visão de sumário levava catorze segundos. Depois de achatá-la numa coluna única com a profundidade preservada visualmente em vez de estruturalmente, a mesma tarefa levou seis.

Seis segundos não são um triunfo. É a diferença entre um método que você usa e um método que você pula.

## O capítulo que não está na lista

Aqui é onde o método clássico e o formato de arquivo discordam mais seriamente.

A leitura de inspeção de Adler manda olhar o índice e escolher verbetes para amostrar. Muitos EPUBs não têm índice nenhum — a edição impressa tinha um, a edição digital o descartou porque não dava para fazê-lo funcionar como lista de links. Muitos PDFs não têm sumário: livros escaneados não têm nenhum por construção, e boa parte da literatura nascida digital tem um sumário que nomeia "Capítulo 1" até "Capítulo 12" e nada mais.

Um PDF acadêmico dos últimos vinte anos costuma ter um sumário de verdade, porque o sistema de composição que o produziu emite um automaticamente. Um escaneamento de um livro de bolso de 1962 não tem, e nunca vai ter.

Então a leitura de inspeção num aparelho se divide em dois casos que quase não têm nada em comum. No primeiro, você tem uma estrutura de navegação e o problema é apresentá-la de forma compacta. No segundo, você não tem estrutura, e o único jeito de sobrevoar o livro é percorrê-lo às cegas olhando as páginas.

## A gente achou que a interface era o problema

A primeira versão do painel de sumário era uma árvore de verdade: partes, capítulos, subseções, expansíveis. Era precisa e era lenta de escanear, porque uma árvore na largura de um telefone gasta a maior parte do espaço horizontal com recuo.

Supusemos que o conserto era uma árvore melhor. O conserto era parar de desenhar uma árvore e renderizar o sumário como uma lista única com recuo, em que a profundidade é expressa pelo tamanho da fonte e por um fio fino, não por espaço em branco à esquerda. A estrutura continua lá; o espaço que ela ocupa, não.

A segunda suposição que tivemos de abandonar era que o leitor quer saltar para um capítulo. Ele quer saltar para um *ponto do argumento*, que muitas vezes é uma seção dentro de um capítulo. Um sumário em nível de capítulo torna a leitura de inspeção impossível num livro cujos capítulos têm quarenta páginas. É por isso que a lista mantém as entradas de subseção visíveis em vez de recolhê-las sob o pai.

## O que o formato de arquivo realmente promete

Vale ser preciso sobre o que um leitor pode esperar, porque os dois formatos dominantes prometem coisas diferentes e nenhum dos dois promete um sumário utilizável.

Um arquivo EPUB 3 contém um documento de navegação: uma lista estruturada de links para os lugares que a editora decidiu que eram navegáveis. É obrigatório na especificação e opcional na prática, porque os arquivos EPUB 2 que formam a maior parte do acervo de domínio público são anteriores a ele. Quando um conversor gera um a partir de marcação antiga, o resultado muitas vezes é uma lista de todo título do arquivo, incluindo "Capítulo" como um título e o nome do capítulo como outro separado — o que produz um sumário com o dobro de entradas do que de capítulos e sem jeito de saber qual é qual.

Um PDF contém um dicionário de sumário opcional: uma árvore de títulos apontando para números de página. Não é obrigatório, e livros escaneados nunca têm um. Quando existe, é quase sempre preciso, porque foi escrito pelo mesmo software que diagramou as páginas.

A consequência prática é que a qualidade da leitura de inspeção num aparelho depende de que tipo de arquivo você por acaso baixou, e o arquivo não avisa antes de você abrir. Duas edições do mesmo livro, baixadas do mesmo lugar em dias diferentes, podem se comportar de modo completamente diferente.

Consideramos detectar o sumário na importação e rotular os livros que não têm nenhum, para o leitor saber o que está recebendo. Não entregamos, porque o rótulo era preciso e inútil: saber de antemão que um livro não tem sumário não muda o que você faz com ele.

## O que isso não resolve

Três limites honestos.

Não ajuda com ficção, porque ficção não tem um argumento a inspecionar. O primeiro capítulo é a amostra; é para isso que a amostra serve.

Não reconstrói um sumário ausente. Se um PDF escaneado não tem marcadores, o leitor pode oferecer miniaturas de página e nada mais inteligente; produzir um sumário a partir de um escaneamento exige OCR e um chute, e um chute errado é pior do que um painel vazio, porque te manda para a página errada com confiança.

E não substitui o índice. Um índice remissivo de verdade é um mapa de *conceitos*, e buscar uma palavra não é a mesma operação — a busca encontra a string, o índice encontra a ideia sob um título que o autor escolheu. Nada num aplicativo de leitura consegue inventar isso.

## A pequena decisão que isso produziu

A única mudança que ficou de tudo isso é sem glamour: o painel de sumário abre numa largura fixa, coluna única, com entradas de subseção mostradas por padrão, e ele lembra até que profundidade você foi.

Esse é o recurso inteiro. Não é um repensar da leitura de inspeção. É o reconhecimento de que o método precisa da forma inteira de um livro visível num relance, e de que uma lista com rolagem de trinta e cinco linhas não consegue oferecer isso a menos que toda linha tenha a mesma largura.

Se você quer a outra metade deste argumento — o que acontece quando você começa a marcar o texto que inspecionou —, ela está na nota seguinte, sobre anotação e o tamanho de uma margem.
