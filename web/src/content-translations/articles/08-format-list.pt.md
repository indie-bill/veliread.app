---
title: "Thirty-four formats is not a feature, it is a promise about failure"
summary: "A format list is usually read as a score. It is better read as a statement about which parsers will run on your file, which of them are native code, and how the app behaves when the file is malformed."
date: "2026-10-20"
order: 8
readingMinutes: 8
language: "pt"
---

Todo aplicativo de leitura publica uma lista de formatos suportados, e toda lista é lida do mesmo jeito: mais longa é melhor. O número é tratado como uma nota de capacidade, como se abrir quarenta formatos fosse significativamente diferente de abrir trinta.

Não é uma nota. É uma afirmação sobre quais parsers vão rodar no seu arquivo, e cada um desses parsers tem o próprio modo de falha.

## O que o número realmente conta

Conte as extensões e um leitor vai reportar trinta e quatro. Conte os motores por trás delas e o número fica mais perto de dezoito, porque vários formatos compartilham um parser: o mesmo motor lê MOBI, AZW, AZW3, AZW4, PDB e PRC; outro lê CBZ e CBR porque os dois são arquivos compactados cheios de imagens.

Extensões são baratas. Um único parser que dá conta de seis variantes Kindle produz seis entradas na lista por uma peça de engenharia. Isso não é desonesto — são seis formatos reais que um leitor pode ter —, mas explica por que o número cresce mais rápido do que a capacidade.

## As quatro espécies de documento

Por trás da lista há quatro problemas genuinamente diferentes, e eles não se comportam nada parecido:

**Documentos de layout fixo.** PDF, XPS, DJVU, arquivos de quadrinhos. A página é a unidade. Zoom, recorte e qualidade de renderização importam; o reflow é uma transformação opcional que tem de ser reversível, porque o layout original é a identidade do documento.

**Documentos rediagramáveis.** EPUB, FB2, MOBI. Não existe página até o leitor fabricar uma. Tipografia, hifenização e acompanhamento de progresso são a experiência inteira, e o CSS do próprio arquivo pode brigar com as configurações do aplicativo.

**Documentos de escritório.** DOCX, DOC, ODT, RTF. Convertidos em algo legível, não renderizados fielmente. Um DOCX com tabelas complexas não vai parecer o que era no Word, e fingir o contrário é um fardo de suporte.

**Contêineres e texto puro.** ZIP, TXT, HTML, Markdown. Triviais de analisar e fáceis de errar sutilmente — codificação, quebras de linha e o fato de que um ZIP pode conter um livro ou pode conter algo completamente diferente.

## Por que alguns formatos são condicionais

O suporte a DOCX depende de um nível de API do Android, porque a biblioteca de conversão precisa dele. Em aparelhos mais antigos o formato simplesmente não está na lista do aplicativo — não quebrado, não falhando em silêncio, mas não oferecido.

Esse é o comportamento correto e é impopular. Um usuário num telefone antigo lê "DOCX" na página da loja, instala e descobre que o formato não está lá. A alternativa — oferecer e falhar no momento de abrir — é pior, mas só um pouco.

O conserto honesto é dizer isso onde a lista aparece: DOCX exige Android 8 ou mais recente. É uma frase na descrição da loja e uma linha nesta nota, e é o único lugar em que a restrição é visível.

## Código nativo muda o risco

Vários parsers são bibliotecas nativas: código C compilado por arquitetura, lendo um formato de arquivo com um histórico longo de amostras malformadas. Um bug de parser em Java lança uma exceção. Um bug de parser em C pode derrubar o processo inteiro.

É por isso que o leitor abre documentos de forma defensiva: uma abertura que falha produz um diálogo e uma nova tentativa, não um crash que devolve o usuário à tela inicial sem explicação. É também por isso que o aplicativo registra que um arquivo o derrubou na última vez e avisa antes de tentar de novo.

A lista de formatos, lida assim, é uma lista de parsers que podem cair. Trinta e quatro não é um troféu; são trinta e quatro oportunidades de um arquivo malformado encontrar um bug.

## Para que a lista não deve servir

Não deve ser a primeira coisa numa página de loja, e não deve ser o motivo para escolher um leitor em vez de outro, porque os formatos que a maioria das pessoas realmente lê — EPUB, PDF e um arquivo de quadrinhos — são suportados por todo leitor sério.

A lista importa nas bordas: a biblioteca FB2 que alguém herdou, o escaneamento DJVU de um livro que nunca foi digitalizado direito, o AZW3 comprado em 2012. Esses são os arquivos que decidem se um leitor é útil para uma pessoa específica, e são a razão de a lista ser longa.

## Os formatos que só funcionam se uma biblioteca nativa estiver presente

DJVU e MOBI são os exemplos mais claros. Os dois são analisados por bibliotecas C compiladas para cada arquitetura de CPU, e os dois são a razão de o tamanho do download do aplicativo variar por arquitetura em vez de ser um único arquivo universal.

Uma build que omite essas bibliotecas não falha com elegância no ponto de uso. Ela falha no ponto de instalação, ou entrega uma interface que oferece um formato que não consegue abrir. A resposta do projeto é entregar todos os motores em todas as builds e aceitar o tamanho, porque um leitor que abre "a maioria" dos formatos é um leitor cuja lista de formatos é um chute.

Essa decisão tem um custo fácil de enunciar: o pacote universal tem uns cento e trinta megabytes, cerca de setenta dos quais são bibliotecas nativas para quatro arquiteturas de CPU. A entrega por aparelho pela loja corta isso para a arquitetura que o aparelho realmente tem, e é a única razão de o tamanho ser aceitável.

## O que acontece quando um formato é retirado

Todo formato carregado custa manutenção: um parser a manter compilando, um conjunto de amostras malformadas contra as quais testar, e um caminho de renderização a verificar em cada release.

Quando um formato é retirado — porque a biblioteca não tem manutenção, ou porque ele cai em arquivos suficientes para que entregá-lo seja pior do que não entregar — o movimento honesto é dizer isso nas notas de release em vez de deixar a extensão na lista e deixá-la falhar no momento de abrir.

Isso ainda não aconteceu neste projeto. Vai acontecer. A lista é um passivo tanto quanto um ativo, e tratá-la como placar faz com que a eventual remoção pareça uma regressão em vez de manutenção.

A próxima nota é sobre o outro extremo desse risco: o que o aplicativo faz quando um arquivo não abre de jeito nenhum.
