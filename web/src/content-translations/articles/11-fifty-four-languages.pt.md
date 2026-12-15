---
title: "Fifty-four languages and the line count that rules them"
summary: "Adding a language to this app is not adding a directory. It is translating 724 lines and landing every one of them at the same line number as the English, because the build refuses any file that disagrees. The rule looks bureaucratic. It caught things a reviewer would have missed."
date: "2026-10-23"
order: 11
readingMinutes: 6
language: "pt"
---

Todo fluxo de localização tem um momento em que alguém pergunta se o aplicativo poderia "simplesmente cair para o inglês" nos idiomas que não conhece. O nosso não pode, e a razão é uma contagem de linhas.

O script de build percorre cada `values-*/strings.xml` e compara o comprimento com o mestre em inglês. Um arquivo com 723 linhas contra 724 falha o build com uma única frase: *values-zh-rTW/strings.xml tem 723 linhas, values/strings.xml (en) tem 724.* Nenhum diff, nenhuma dica sobre qual linha. Só a contagem.

## O que a regra não diz

A regra não diz nada sobre qualidade. Um arquivo pode passar com todas as strings não traduzidas, inglês colado, desde que as linhas batam. É justamente por isso que o projeto carrega uma segunda regra, não escrita: nunca cole inglês num arquivo de tradução. A máquina consegue verificar a contagem; só um humano consegue verificar que o télugo para *tamanho da fonte* não é silenciosamente o inglês para *tamanho da fonte*.

Então acrescentar um idioma significa produzir uma tradução real e completa de 724 linhas — cada nome de configuração, cada mensagem de erro, cada descrição de acessibilidade — e fazer cada linha cair exatamente na posição da sua gêmea em inglês, porque o próximo desenvolvedor a comparar os arquivos os lê lado a lado, e uma linha que se deslocou é uma linha que ninguém vai manter.

## A reversão

Esperávamos que a parte difícil de entregar mais doze idiomas fosse o mecanismo: registrar códigos, ligar o seletor, testar a troca. Isso levou uma tarde e funcionou de primeira, verificado pondo um aparelho em bengali e vendo as abas mudarem. A parte difícil foi a tradução em si: doze arquivos, 8.688 linhas, cada uma das quais tinha de ser uma tradução e não um marcador de posição.

Doze tradutores trabalhando em paralelo dariam conta — um arquivo cada, verificado contra as mesmas regras —, e a falha interessante não foi uma tradução errada. Foram os marcadores de formatação. Uma string como *"Página %1$s de %2$s"* traduzida com os argumentos trocados, ou com um deles perdido, renderiza lixo ou quebra uma string formatada. Validamos as sequências de `%` de cada linha contra o inglês antes de qualquer coisa ser commitada. Todo arquivo voltou limpo, o que ou é sinal de que as instruções eram boas ou de que a validação era fraca demais. O build é o juiz final, e o build passou.

## O que isso não resolve

A regra da contagem de linhas não consegue julgar o tom. O alemão usa o formal *Sie*; o português aqui é brasileiro, *tela* e não *ecrã*; um serviço de tradução automática vai produzir os dois alegremente e chamar de cobertura. A regra garante estrutura, não voz. Quem acrescenta um idioma a este código herda as duas obrigações: a contagem, que o build verifica, e a voz, que nada verifica a não ser um leitor do idioma.

## A decisão de produto

Um aplicativo de leitura ou fala um idioma, ou não fala. Um fallback honesto para o inglês é uma decisão de produto; uma página de configurações meio traduzida é um defeito. A regra da contagem de linhas existe para tornar a diferença visível — um arquivo que não bate é um arquivo que não está pronto, e o build diz isso em nome de todo usuário que teria encontrado a metade inacabada.
