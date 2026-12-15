---
title: "What counts as done"
summary: "A project is done when the remaining work is someone else's: a real device, a real ear, a store account. The ledger that says so - every claim pointing at its measurement - is what makes the word done mean anything."
date: "2026-11-02"
order: 16
readingMinutes: 6
language: "pt"
---

Todo projeto de software chega a um momento em que o código deixa de ser o gargalo. Os recursos funcionam, os testes passam, os documentos estão escritos — e o que resta é uma lista de coisas que não podem ser feitas de um terminal: ouvir a leitura em voz alta por um alto-falante de verdade, olhar um PDF chinês com olhos humanos, conseguir doze testadores que instalem a build fechada por duas semanas, apertar o botão de enviar numa conta que pertence a outra pessoa.

Chamar esse momento de "pronto" parece trapaça, e chamá-lo de "não pronto" também é trapaça. Os dois erram do mesmo jeito: tratam a palavra como fato sobre o código quando ela é na verdade uma afirmação sobre quem consegue fazer o que resta.

## O registro

A forma honesta da palavra é um registro. Toda afirmação sobre o produto mora numa tabela com a medição por trás: a ordem de tabulação confirmada por um dump de hierarquia, o contraste do modo noturno medido em catorze para um a partir de pixels crus, a identidade do pacote lida de volta do manifesto, a curva de memória depois de uma sessão de leitura. Ao lado das afirmações verificadas mora uma tabela mais curta das não verificáveis — as coisas que uma máquina nesta sala não consegue confirmar —, e cada linha diz exatamente por quê.

Um registro não é a mesma coisa que uma lista de verificação. Uma lista pergunta se uma caixa pode ser marcada. Um registro grava em que a marcação se baseou, para que, quando uma afirmação se revelar errada, quem lê consiga ver qual medição estava ruim em vez de começar de novo.

## A reversão

A dificuldade esperada de terminar era técnica — um bug difícil, uma biblioteca faltando, um penhasco de desempenho. A dificuldade real foi resistir a dois finais mais fáceis. Um diz "está tudo verificado" quando metade da evidência é inferência. O outro diz "nada pode ser verificado aqui" e deixa o trabalho inacabado por princípio. O registro é o caminho entre os dois: verificado onde a verificação é possível, nomeado onde não é, e um documento de entrega que diz sem rodeios quais dos passos restantes pertencem a um humano.

## O que isso não resolve

Um registro não torna o trabalho restante menor. Os doze testadores ainda precisam instalar a build. A loja ainda precisa do vídeo e do keystore. O que o registro muda é só isto: ninguém precisa rederivar o que se sabe e o que não se sabe, e ninguém consegue converter em silêncio uma suposição em fato mais tarde.

## A decisão de produto

Entregue quando as afirmações que você faz tiverem evidência, e escreva as afirmações que você não está fazendo. Essa é a diferença inteira entre uma promessa e um chute, e é uma decisão de produto como qualquer outra.
