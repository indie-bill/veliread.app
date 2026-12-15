---
title: "Why automatic hyphenation is off until you ask for it"
summary: "Justified text in a narrow column needs hyphenation to avoid rivers. Automatic hyphenation needs a language it can trust, and a document does not always have one. The default is ragged right, and here is the reasoning."
date: "2026-10-14"
order: 5
readingMinutes: 7
language: "pt"
---

Abra um artigo em PDF rediagramado numa coluna única no telefone e olhe a borda direita. Se o texto estiver justificado e a hifenização estiver desligada, você vai ver o sintoma clássico: várias linhas seguidas com vãos enormes entre as palavras, formando rios diagonais pálidos pelo parágrafo. Parece um erro porque é um.

A correção é a hifenização. Ligá-la por padrão seria o movimento óbvio, e não fizemos isso. Eis por quê.

## O que a hifenização precisa para funcionar

Um motor de hifenização precisa de três coisas: um idioma, um conjunto de padrões ou um dicionário para esse idioma, e um jeito de decidir em que idioma está um trecho de texto.

A terceira é a difícil. Um arquivo tem uma etiqueta de idioma nos metadados, e a etiqueta erra com frequência: conversores emitem `en` para tudo, obras traduzidas mantêm o idioma de origem, e PDFs acadêmicos costumam conter três idiomas num mesmo documento — um corpo em inglês, um resumo em alemão, uma epígrafe em francês. O fluxo de texto rediagramado não carrega informação de idioma por parágrafo, porque o PDF original raramente carrega também.

Hifenize texto em inglês com padrões alemães e você não obtém uma taxa pequena de erro. Obtém palavras quebradas em lugares que não são fronteiras silábicas, várias vezes por página, de um jeito imediatamente visível para qualquer falante do idioma e impossível de consertar sem abrir o original.

## Quanto custa errar

Texto alinhado à esquerda com algumas linhas frouxas é uma imperfeição estética. Um documento em que cada quarta linha quebra uma palavra errado é um defeito de leitura: interrompe o olho no exato momento em que o olho está se movendo mais rápido.

Há um segundo custo que só aparece depois: hífens suaves viajam. Copie um trecho com a hifenização ligada de um documento rediagramado e você pode levar caracteres invisíveis de quebra para dentro de outro aplicativo, onde eles ou aparecem como quadrados ou quebram a busca em silêncio. É uma classe de bug conhecida e maçante, e é inteiramente evitável não inserindo hífens a menos que o leitor tenha pedido por eles.

## O acordo

A hifenização é uma configuração por documento, exposta nas configurações de texto, desligada por padrão.

Quando está ligada, o idioma vem dos metadados do documento, se existirem, e da localidade do sistema, se não existirem. Não há heurística de detecção — adivinhar o idioma de um parágrafo pela frequência de caracteres acerta na maioria das vezes e erra espetacularmente em textos curtos, que é justamente onde um hífen errado fica pior.

Quando está desligada, a justificação continua funcionando; os vãos é que podem ficar maiores. Numa medida estreita isso é uma troca de verdade, e é do leitor a decisão.

## O ponto mais amplo

Esta é a mesma decisão das zonas de toque e dos destaques, aplicada ao texto: o padrão tem de ser o estado que falha com elegância. Hifenização desligada produz linhas um pouco frouxas. Hifenização ligada com o dicionário errado produz palavras visivelmente quebradas que o leitor não consegue diagnosticar nem desligar por parágrafo.

Um leitor deve ter como padrão o modo de falha que uma pessoa consegue entender. Todo o resto é configuração.

## E as escritas que não hifenizam

Chinês, japonês e coreano não quebram palavras em hífens; quebram linhas entre caracteres, com regras sobre quais caracteres não podem começar ou terminar uma linha. Aplicar um dicionário de hifenização latino a texto CJK não produz nada útil e produz certa quantidade de dano.

A configuração, portanto, está ciente do idioma em vez de ser global: aplica-se aos idiomas para os quais o motor tem padrões e é ignorada para os outros. Parece óbvio e é fácil de errar, porque o idioma de um documento e o idioma de um parágrafo dentro dele são perguntas diferentes, e só a primeira tem resposta.

## O único caso em que sobrepomos o padrão

Existe exatamente uma situação em que a hifenização é ligada sem ser pedida: um PDF rediagramado numa medida muito estreita, num aparelho que reporta uma tela pequena, com texto justificado.

Nesse caso os rios não são uma questão estética; o espaçamento entre linhas colapsa em canais verticais reconhecíveis e o parágrafo fica difícil de escanear. A sobreposição se aplica só à visão rediagramada — nunca a um EPUB, em que a tipografia do próprio arquivo é respeitada — e fica visível nas configurações, para que um leitor que não goste dela possa ver que está ligada e desligá-la.

## Por que não detectar o idioma

Porque a detecção é justamente a parte que falha em silêncio.

Uma legenda de três linhas em francês dentro de um artigo em inglês é curta demais para qualquer modelo de frequência de caracteres classificar, e uma classificação errada a hifeniza mal. O idioma dos metadados, quando existe, é ao menos uma afirmação de quem produziu o arquivo; um idioma adivinhado é uma afirmação nossa, e quando ela está errada ninguém consegue dizer por que o texto parece quebrado.

A próxima nota é sobre escuta: por que a leitura em voz alta é um problema de permissão antes de ser um problema de voz.
