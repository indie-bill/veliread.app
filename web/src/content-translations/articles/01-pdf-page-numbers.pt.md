---
title: "A PDF on a phone does not lose resolution — it loses the page number"
summary: "Reflow makes a two-column paper readable on a six-inch screen and quietly destroys the only thing a citation depends on: the page. What we do about it, and what we refuse to do."
date: "2026-10-07"
order: 1
readingMinutes: 9
language: "pt"
---

Todo aplicativo de leitura anuncia o reflow. O argumento é simples e verdadeiro: um PDF é diagramado para papel, um telefone não é papel, então o texto é rediagramado numa coluna única que cabe na tela. Num artigo de periódico em duas colunas, a diferença é dramática. Sem isso, você fica ampliando e arrastando uma página projetada para A4; com isso, você lê do mesmo jeito que lê qualquer outra coisa.

O custo quase nunca é mencionado, e não é visual.

## O que um número de página realmente é

Num PDF, uma página é um objeto físico. A página 214 é um retângulo de dimensões fixas, e tudo de que uma citação precisa — "ver p. 214, segunda coluna" — depende de esse retângulo existir e ser estável. Duas pessoas com telefones diferentes, fontes de tamanhos diferentes e margens diferentes ainda vão concordar sobre o que está na página 214, porque a página 214 não é calculada. Ela é armazenada.

O reflow calcula páginas. Ele pega o fluxo de texto, mede contra a tela e a fonte atuais e produz uma nova sequência de páginas que não tem nada a ver com a original. Num telefone de 6 polegadas com um tamanho confortável, um artigo de 300 páginas pode virar 900. A experiência de leitura melhora enormemente. A citação perde o sentido: "p. 214" na visão com reflow fica em algum ponto perto da página 640, e será outro número no próximo aparelho, e outro ainda se o leitor mudar o tamanho da fonte.

Isso não é um bug de um aplicativo específico. É o que o reflow *é*. A pergunta é o que um leitor deve fazer a respeito.

## A decisão

Mantemos o modelo de página original como fonte da verdade, mesmo quando o texto é exibido com reflow.

Concretamente: o leitor sabe de qual página original veio cada parágrafo rediagramado. O indicador de progresso, o marcador e o campo "ir para a página" falam todos em números de página originais, não nos calculados. Por isso o contador de páginas no rodapé de um documento com reflow mostra algo um pouco estranho — ele não conta as páginas que você está virando — mas mostra o número que você escreveria numa nota de rodapé.

A alternativa é o que a maioria dos leitores faz: mostrar o número calculado porque é o que o leitor vê na tela. É mais intuitivo por dez segundos e inútil para todos os fins que um número de página tem.

## Onde isso fica desconfortável

Meias medidas são piores do que qualquer um dos extremos aqui.

Se a citação diz página 214 e o leitor salta para a "página 214" do documento com reflow, ele cai no lugar errado. Então o salto tem de ser resolvido contra a paginação original e depois traduzido de volta para a posição com reflow — o que significa que um salto pode cair no meio de um parágrafo em vez do topo de uma página, porque a quebra de página original aconteceu no meio de uma frase que o reflow moveu depois.

Aceitamos isso. Um salto que cai uma linha fora é recuperável; um salto que cai quarenta páginas longe não é.

O segundo caso desconfortável são as figuras. Uma figura num artigo de duas colunas está ancorada a uma coluna, e o reflow move o texto em volta dela. Alguns leitores reancoram as figuras ao parágrafo que as cita, o que geralmente está certo e ocasionalmente é catastrófico: uma prancha de página inteira que aparecia depois das referências é puxada para o meio da seção 3, e o leitor conclui que o documento está corrompido.

Nossa regra é conservadora: as figuras ficam perto da posição original na página, e se isso significa que uma figura aparece depois do texto que a discute, paciência. Seguir uma referência "ver Fig. 4" para trás é uma habilidade normal de leitura. Reconstruir um documento que foi reorganizado em silêncio não é.

## O que o reflow faz com a hifenização

O reflow de coluna única estreita a medida, e uma medida estreita com texto justificado produz rios de espaço em branco, a menos que a hifenização esteja ligada. A maioria dos sistemas liga automaticamente.

Nós não ligamos, por padrão. A hifenização automática só é tão boa quanto o dicionário do idioma por trás dela, e um artigo em inglês com um resumo em alemão vai hifenizar o alemão errado durante todo o tempo que o leitor levar para perceber. Texto alinhado à esquerda com algumas linhas frouxas é uma perda estética pequena; um documento em que cada quarta linha quebra uma palavra no lugar errado é um problema de leitura.

A configuração existe, só está desligada até ser pedida.

## O que não vamos fazer

Não vamos renumerar o documento e chamar isso de página.

Existe uma tentação, quando o reflow está bom, de apresentar a paginação rediagramada como a paginação do documento — de esconder a original por completo, do jeito que um editor de texto esconde a diferença entre um rascunho e uma prova. Isso deixa a interface mais simples e quebra em silêncio o único contrato que um PDF tem com o mundo exterior: que a página 214 é um lugar que você pode apontar.

Um leitor que não pode ser citado é um visualizador. Estamos tentando construir a outra coisa.

## Uma nota sobre os dois motores

O OmniShelf carrega dois motores de PDF, e a escolha não é cosmética. Um é a implementação de referência usada pela maioria dos leitores de código aberto; o outro é mais rápido em gráficos vetoriais complexos, mas difere na forma como trata a substituição de fontes e no que expõe sobre o posicionamento do texto.

O reflow precisa do segundo tipo de informação — posições de caractere, não apenas glifos — então o caminho do reflow e o caminho de renderização simples nem sempre concordam sobre onde uma linha termina. Quando discordam, o modelo de página original vence, porque é dele que a citação depende. É um invariante pequeno, aplicado num só lugar, e é a razão pela qual o número de página no canto pode ser confiado.

A próxima nota é sobre a estante em si: por que um romance e um artigo escaneado compartilham uma grade, e quanto isso custa.
