---
title: "One shelf, two ideas of where I stopped"
summary: "A PDF knows its pages. An EPUB does not know its pages until the screen decides. Storing both kinds of position in one library is the least visible decision in the app, and the one users notice first when it is wrong."
date: "2026-10-09"
order: 2
readingMinutes: 8
language: "pt"
---

Coloque um romance e um artigo escaneado na mesma estante e você herda um problema que não tem nada a ver com nenhum dos dois arquivos: os dois documentos não concordam sobre o que é uma posição.

## Duas espécies de posição

Uma posição de PDF é uma coordenada. Página 214 e, dentro dela, um retângulo — tipicamente o topo da página, às vezes um ponto nela. A coordenada é estável porque a página é um objeto armazenado com dimensões fixas. Reabra o arquivo num aparelho diferente e a página 214 é a mesma página.

Uma posição de EPUB é um ponteiro para dentro de um fluxo de texto. A resposta do formato é um CFI — uma expressão que identifica um local na árvore do documento de conteúdo, algo como um caminho que desce pela espinha, entra num arquivo XHTML e então num nó de texto, num deslocamento de caractere. É precisa e completamente ilegível, e não menciona páginas em momento algum, porque um EPUB não tem páginas: o sistema de leitura as fabrica a partir da tela, da fonte e da margem atuais.

Então a biblioteca guarda duas coisas diferentes na mesma coluna. Para PDFs, um número de página e um pequeno deslocamento. Para EPUBs, uma string de CFI. Nenhum dos dois é significativo para o outro.

## A porcentagem é a mentira

A solução óbvia é normalizar os dois numa porcentagem e mostrar isso. É o que a maioria dos leitores faz, e está errado de um jeito difícil de contestar até você ver alguém usar.

Sessenta e dois por cento de um romance é um lugar real: você lê até o fim do capítulo e para. Sessenta e dois por cento de um PDF é aritmética. Não diz nada sobre o que está ali, porque a relação entre as páginas de um PDF e o conteúdo dele é arbitrária — a página 300 de uma antologia de 480 páginas pode ser o meio de um conto, ou uma página em branco, ou uma prancha. "62%" é uma barra de progresso, não uma posição; responde "quanto falta" e nada mais.

Mostramos a porcentagem na grade da biblioteca, porque é a única coisa que pode ser comparada entre formatos num relance. Não a usamos para retomar. Retomar usa o modelo do próprio formato.

## O que retomar realmente faz

Para um PDF: restaurar a página, restaurar o zoom e o deslocamento de rolagem dentro da página, restaurar o modo de leitura. Se o documento está sendo exibido com reflow, traduza a página original para a posição com reflow, e não o contrário — a página original é a coisa que sobrevive a uma mudança de fonte.

Para um EPUB: restaurar o CFI e depois verificá-lo. Um CFI é frágil de um jeito específico: ele aponta para dentro de uma árvore de documento, e se o livro foi regerado, ou se um conversor normalizou o XHTML entre sessões, o mesmo CFI pode resolver para um nó diferente ou não resolver de modo algum. Então a restauração é em duas etapas: resolver e, se a resolução falhar, cair para o início do capítulo mais próximo e dizer isso discretamente em vez de abrir na página um.

A parte discreta importa. Um leitor que reabre um livro em silêncio no começo porque um ponteiro envelheceu ensina ao usuário que o progresso dele não é confiável. Um leitor que reabre no topo do capítulo atual perdeu algumas páginas, não uma semana de leitura.

## Onde os dois modelos colidem

As anotações são o ponto de colisão.

Um destaque num PDF é um conjunto de retângulos sobre uma página fixa. Sobrevive a tudo: a página nunca muda, então os retângulos nunca se movem. Um destaque num EPUB é um intervalo de texto dentro de um documento que pode ser rediagramado; se o leitor muda o tamanho da fonte, os retângulos que representavam o destaque na tela perdem o sentido, e o intervalo tem de ser medido de novo contra o layout novo.

Os dois são guardados como um intervalo de texto mais, no caso do PDF, uma geometria em cache. A geometria em cache é tratada como dica de renderização, nunca como a verdade. Quando a dica discorda do layout atual — o que acontece sempre que a tela muda — a dica é descartada e o intervalo é medido de novo. Isso custa mais e é o único jeito de um destaque sobreviver a rotação, tamanho de fonte e reflow.

A alternativa, guardar a geometria como verdade, produz o bug clássico: gire o telefone e todo destaque no livro fica três linhas acima do texto que marca.

## O teste que importa

A verificação que rodamos antes de dar uma build por pronta não é "ele lembra a página". É: abra um PDF, leia até a página 40, mude o tamanho da fonte, feche o aplicativo, reabra, gire o aparelho e caia no mesmo parágrafo.

Essa sequência é entediante e exercita todas as decisões acima de uma vez. Quando passa, a estante parece uma coisa só. Quando falha, os dois formatos parecem dois aplicativos que por acaso compartilham uma grade — que é exatamente o que um leitor percebe dentro de um minuto.

A próxima nota é sobre cor: o que acontece com um destaque quando a tela não tem nenhuma.
