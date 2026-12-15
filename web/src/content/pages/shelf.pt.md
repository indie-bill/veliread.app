---
title: "Estante — o que está nela, e o que mudou"
description: "O estado do leitor OmniShelf: testes fechados na Google Play, o que está pronto, o que não está, e um changelog curto das decisões que o alteraram."
eyebrow: "Estante"
---

# O que está na estante

Um aplicativo, em testes fechados. Esta página é o estado honesto dele — o que funciona, o que
ainda não, e o que mudou recentemente. Não é uma lista de recursos; a listagem na loja tem isso.

## O aplicativo

O OmniShelf para Android, versão 1.0.0, está em testes fechados na Google Play. Quando o
período de testes terminar, será publicado publicamente, gratuito, sem publicidade e sem
compras. Se você é um dos testadores, instale pelo link de convite que você recebeu, em vez de
buscar na loja — uma faixa fechada é invisível para a busca até que ela abra.

O código-fonte é público e a licença é a AGPLv3:
[github.com/tt7247129-sys/omnishelf](https://github.com/tt7247129-sys/omnishelf).

## O que funciona hoje

Abrir e ler EPUB, PDF, MOBI, AZW3, FB2, DJVU, CBZ/CBR, DOCX, ODT, RTF, Markdown,
HTML e texto simples. Uma única biblioteca que os mistura. Progresso de leitura que sobrevive a uma
reinicialização. Destaques, notas, favoritos, conversão de texto em fala com a voz do aparelho e navegação em
catálogos OPDS. Modo noturno, margens ajustáveis, espaçamento e alinhamento.

## O que não está pronto

A sincronização na nuvem não é oferecida, de propósito: exigiria uma conta, e uma conta
significaria que o aplicativo guarda algo sobre você. O comportamento do widget em launchers incomuns não
foi testado. Alguns layouts da direita para a esquerda ainda quebram no modo de página dupla. Isso está registrado
aqui em vez de descoberto por um avaliador.

## Mudanças

### Novembro de 2026 — os testes fechados começam

A versão 1.0.0 está em testes fechados na Google Play. O leitor está completo o bastante para ler
com ele: EPUB, PDF, MOBI, CBZ, TTS, destaques, favoritos e um navegador de catálogos OPDS. Não
está completo o bastante para ser chamado de pronto, e é por isso que a faixa de testes existe.

### Novembro de 2026 — a entrada de aplicativo pago foi removida

Uma entrada de menu herdada abria um leitor pago diferente do autor original, rotulada
com o nosso próprio nome. Ela foi embora, junto com a linha de configurações e o método por trás dela.
Nenhum caminho no aplicativo agora leva a uma compra.

### Novembro de 2026 — as pastas deixaram de se chamar Librera

A remarca não alcançou os caminhos construídos por concatenação de strings: a pasta de sincronização, a
pasta de rascunho do TTS e o nome da folha de estilos ainda levavam o nome antigo para o sistema de arquivos
visível. Agora se leem OmniShelf.
