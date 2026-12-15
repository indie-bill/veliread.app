---
title: "What 'find my books' actually requires from Android"
summary: "A reader has to index files it did not create, in folders it did not choose, across storage it does not own. The storage APIs were designed for the opposite case, and the gap between them is where the broad-file-access permission lives."
date: "2026-10-19"
order: 7
readingMinutes: 9
language: "pt"
---

A primeira tela de um leitor é uma mentira até estar povoada. Antes de a biblioteca ter alguma coisa, o aplicativo é uma casca com um menu. Tudo o que o leitor veio buscar depende de uma operação — encontrar os livros que já estão no aparelho — e essa operação é a coisa mais difícil de fazer corretamente no aplicativo.

## A forma do problema

Os livros chegam a um telefone de maneiras que o aplicativo não controla. Um arquivo baixado de um navegador cai em Downloads. Um livro enviado por um mensageiro cai na pasta daquele aplicativo. Um cartão SD carrega uma biblioteca copiada de um notebook dois anos atrás. Uma pasta sincronizada espelha o que uma máquina de mesa decidiu pôr nela.

O leitor tem de enumerar tudo isso, identificar quais arquivos são livros, extrair capas e metadados e manter o resultado estável entre execuções. Tem de fazer isso sem pedir ao leitor que aponte cada pasta, porque um leitor com seiscentos livros em nove pastas não vai.

## O que as APIs modernas oferecem, e por que não basta

O Storage Access Framework é a resposta sancionada. O leitor pede ao usuário que escolha um diretório por um seletor do sistema e recebe uma concessão de URI persistível para aquela árvore.

Três propriedades fazem dele um encaixe ruim aqui:

**As concessões são por árvore, escolhidas uma de cada vez.** Nove pastas significam nove passagens pelo seletor do sistema, e o seletor é um navegador de arquivos — o usuário tem de navegar até cada pasta manualmente, que é exatamente o trabalho que a biblioteca deveria eliminar.

**A enumeração é limitada à árvore.** Uma concessão cobre um diretório e seus descendentes. Duas pastas sem relação não têm ancestral comum que o aplicativo possa percorrer, então não há uma passagem única que produza a biblioteca. Há N passagens, uma por concessão.

**Não existe caminho estável.** O aplicativo recebe um URI de documento, não um caminho. Código que abre arquivos por caminho — e um motor de renderização escrito em C é esse código — não pode usá-lo sem antes copiar o arquivo para o armazenamento do aplicativo. Copiar um PDF escaneado de 300MB para lê-lo não é uma gambiarra; é outro produto.

O MediaStore é a outra resposta sancionada, e é ainda mais estreito: ele indexa mídia. Conteúdo audiovisual, imagens e — em versões recentes — documentos de tipos reconhecidos. Os formatos com que um leitor realmente se importa estão em grande parte ausentes. EPUB, FB2, MOBI, CBZ, DJVU e DOCX não são tipos de mídia no sentido da plataforma, então uma biblioteca construída sobre o MediaStore não encontra nada.

## O que o acesso amplo a arquivos compra

Caminhos diretos. A capacidade de enumerar, abrir e indexar arquivos onde eles já estão, sem copiá-los e sem um seletor por pasta.

Essa é toda a justificativa, e vale enunciá-la sem rodeios porque a permissão é séria: ela dá acesso a todo arquivo que o usuário pode ler. O jeito honesto de segurá-la é usá-la o mínimo possível e dizer isso na declaração:

- A varredura filtra por extensão e tipo de conteúdo. Só formatos de livro digital e documento são lidos.
- As escritas vão para a pasta de livros que o usuário escolhe e para o diretório do próprio aplicativo. Nada mais é modificado.
- Nenhum arquivo é enviado. Não há servidor para onde enviá-lo.

## O que acontece sem a permissão

O aplicativo continua funcionando, e isso importa para a revisão e para leitores que recusam.

Arquivos abertos a partir de outro aplicativo — um gerenciador de arquivos, um download do navegador, uma folha de compartilhamento — chegam como concessão de URI e abrem normalmente. A biblioteca também pode ser apontada para uma pasta pelo seletor do sistema, e essa pasta é indexada. O que se perde é a varredura automática: o leitor tem de abrir os livros um a um, ou apontar o aplicativo para cada pasta.

É uma degradação de verdade, e é por isso que a permissão é pedida. Não é uma degradação que quebra o aplicativo, e essa é a linha que uma permissão tem de passar.

## A questão da manutenção

O acesso amplo a arquivos é uma permissão que o Google audita, e a auditoria não é formalidade. A declaração tem de nomear um recurso concreto, explicar por que APIs mais estreitas falham e vir acompanhada de uma gravação. Se uma versão futura do Android tornar prática a enumeração de árvores por diretórios sem relação, a justificativa desaparece e a permissão deve ser removida em vez de reargumentada.

Uma permissão defendida porque é conveniente é uma permissão que vai acabar sendo tirada, com razão.

A próxima nota é sobre a lista de formatos em si: por que trinta e quatro extensões não é um recurso.
