---
title: "What a reader should say when the file will not open"
summary: "An inherited error dialog offered to hand the book to a different app — one sold by the upstream author. It looked helpful. It was a sales funnel wearing an error message."
date: "2026-10-21"
order: 9
readingMinutes: 7
language: "pt"
---

Todo leitor tem um diálogo para o arquivo que não consegue abrir. É a tela menos projetada do aplicativo e a que as pessoas veem no pior momento: elas acabaram de tentar ler alguma coisa e falharam.

O nosso herdou um diálogo ruim, e levamos um tempo para perceber por que ele era ruim.

## O que o diálogo fazia

Quando um documento falhava ao abrir — um download corrompido, um formato que o motor não conseguia analisar, um arquivo que já havia derrubado o aplicativo na tentativa anterior —, o aplicativo mostrava uma mensagem e oferecia duas opções.

A primeira era tentar de novo. Razoável.

A segunda oferecia abrir o arquivo em outro aplicativo, descrito como um leitor mais novo do mesmo autor. Se aquele aplicativo não estivesse instalado, a segunda opção virava um link para a página dele na loja.

Leia de novo: o caminho de erro para um arquivo que o aplicativo não conseguia abrir era também um anúncio de um produto pago do mesmo desenvolvedor.

Ninguém escreveu isso como uma decisão cínica. Foi acrescentado, de forma plausível, como uma saída de emergência útil — este arquivo não funcionou aqui, talvez funcione lá. Mas o efeito é o que importa: um momento de falha virou um momento de monetização, num aplicativo cuja proposta inteira é não fazer isso.

## Por que sobreviveu ao rebranding

Porque não era um banner nem um botão de compra. Era um diálogo sobre falha, enterrado numa classe com o nome daquele outro aplicativo, e só aparecia quando alguma coisa dava errado — o que, durante testes com arquivos bem formados, nunca acontecia.

Essa é a forma geral dos problemas herdados: o código que te constrange é o código que roda no caminho infeliz, porque o caminho feliz é o que todo mundo testa.

## O que ele faz agora

O diálogo relata a falha, oferece uma nova tentativa e para.

Nenhuma oferta de terceiros, nenhum link para a loja, nenhuma sugestão de que o problema do leitor seria resolvido instalando outra coisa. Se o arquivo derrubou o aplicativo na última vez, a mensagem diz isso explicitamente, porque "falhou" e "nos matou na última vez" são fatos diferentes, e o segundo muda o que um leitor sensato faz em seguida.

Três detalhes tornam o novo diálogo mais útil do que o antigo:

**Ele distingue os modos de falha.** Um arquivo que lançou uma exceção durante a análise, um arquivo que produziu zero páginas e um arquivo que derrubou o processo são três problemas diferentes com três causas prováveis diferentes. A mensagem nomeia qual aconteceu.

**Ele mantém a nova tentativa.** Algumas falhas são passageiras — um arquivo que ainda está sendo escrito por outro aplicativo, um volume de armazenamento momentaneamente indisponível.

**Ele não finge saber por quê.** O diálogo não adivinha que o arquivo está corrompido, porque normalmente não sabe. Ele diz que o documento não pôde ser aberto, que é a única afirmação que o código consegue sustentar.

## O ciclo de crash

Existe uma versão pior do mesmo caminho: um arquivo que não apenas falha ao abrir, mas derruba o processo enquanto o abre. Os parsers nativos fazem disso uma categoria real, não teórica.

Se o aplicativo tenta de novo automaticamente na execução seguinte — porque o livro era o último aberto —, o resultado é um crash a cada inicialização, sem jeito de entrar no aplicativo para desligar o recurso. É assim que um único arquivo malformado vira uma desinstalação.

A proteção é um pequeno registro escrito antes de o arquivo ser analisado e apagado depois que a abertura dá certo. Se o registro ainda estiver lá na execução seguinte, o arquivo derrubou o aplicativo na última vez: o leitor é avisado, a reabertura automática é pulada e o livro é marcado na biblioteca para não ser tocado de novo por acidente.

Duas linhas de estado persistente, escritas no único lugar em que o aplicativo não pode se dar ao luxo de ser esperto. É o código menos elegante do leitor e a razão de um único arquivo ruim não custar ao usuário a biblioteca dele.

## O que a mensagem se recusa a dizer

Não diz que o arquivo está corrompido, porque o aplicativo não sabe disso. Um arquivo que falha na análise pode estar truncado, criptografado, protegido por senha ou perfeitamente válido de um jeito que o parser não implementa.

Não sugere que outro aplicativo talvez o abra, porque isso é um anúncio vestido de conselho e porque a resposta honesta é que o leitor já tem o aplicativo que deveria dar conta.

Não pede desculpas. Uma mensagem de erro que gasta a primeira frase em sentimentos gasta a única frase em outra coisa que não a falha.

## A regra por trás disso

O caminho infeliz é onde os valores de um produto ficam visíveis, porque ninguém está olhando numa demonstração.

Um aplicativo que promete nenhuma publicidade tem de significar nenhuma publicidade no diálogo de erro, nenhuma publicidade no aviso de atualização que não existe e nenhuma publicidade no estado vazio que sugere o que ler em seguida. Cada um desses é um lugar onde um modelo de negócio normalmente vazaria, e cada um deles tem de ser verificado deliberadamente em vez de suposto.

Encontramos o nosso lendo as strings, não usando o aplicativo. Essa é a lição desconfortável: o caminho feliz é bem testado, e os valores moram em todo o resto.
