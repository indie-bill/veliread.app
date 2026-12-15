---
title: "The margin note has a budget, and a highlight does not"
description: "A printed margin holds four words, and that limit is what makes marginalia useful. An electronic highlight has no limit at all, which is why a marked-up book often ends up less useful than an unmarked one."
category: "Reading Craft"
pubDate: "2026-11-10"
authorNote: "Compared a year of marginalia on paper and on screen before choosing the four highlight colours the reader now ships."
readingMinutes: 9
related: ["inspection-reading-without-a-table-of-contents"]
---

Há uma razão para as marginalia de leitores sérios terem o aspecto que têm: poucas palavras, uma seta, um ponto de interrogação, uma remissão de página. Não porque esses leitores fossem lacônicos, mas porque a margem tem uns dezoito milímetros de largura e o lápis tem a largura de uma palavra. O meio impunha um orçamento, e o orçamento forçava um juízo — se você não conseguia dizer em quatro palavras, ainda não tinha decidido o que pensava.

A anotação eletrônica removeu o orçamento e não o substituiu.

## O que um destaque realmente registra

Destacar uma frase parece capturar uma ideia. Captura um local. A frase já está no livro; a marca diz "esta importou", e é só isso que diz. Se importou por ser a tese, por contradizer o capítulo anterior ou por ser lindamente escrita — nada disso está no destaque.

No papel, a margem absorve essa informação. Uma linha vertical ao lado de um parágrafo significa "a passagem inteira"; uma palavra significa "esta afirmação específica"; um ponto de interrogação significa "não acredito nisto"; uma remissão cruzada significa "compare com o capítulo 4". A notação é uma língua particular minúscula, e ela existe porque o espaço forçou você a inventá-la.

Um marca-texto com quatro cores é a aproximação eletrônica, e ele falha exatamente no ponto em que importa: a quarta cor não tem significado combinado, então depois de cem páginas você não lembra se o laranja queria dizer "importante" ou "discordo".

## O experimento que fizemos em nós mesmos

Pegamos um livro longo e argumentativo — um brochura de 380 páginas, lido uma vez no papel e uma vez como EPUB — e comparamos as notas um mês depois.

No papel: quarenta e uma marcas, das quais trinta e uma eram uma linha na margem e uma palavra. Relidas em cinco minutos, o argumento se reconstruía.

Na tela: cento e doze destaques em quatro cores, mais nove notas digitadas. Relidos em vinte e cinco minutos, e a reconstrução era pior — os destaques não distinguiam as afirmações do autor das passagens citadas para refutação, porque o sistema de cores não tinha como expressar essa distinção.

O número de marcas subiu por um fator de duas vezes e meia e a quantidade de entendimento caiu. Esse é o modo de falha de remover um orçamento: o custo de marcar caiu a zero, então marcar deixou de ser uma decisão.

## O que mudamos, e o que nos recusamos a mudar

A primeira mudança foi fazer as quatro cores significarem algo fixo e dizer o que significam na interface, para que o leitor não invente um código particular que vai esquecer. As nossas são: afirmação, discordância, citação e "voltar a isto".

A segunda mudança foi fazer do campo de nota o objeto principal e do destaque a âncora. Um destaque sem nota é um marcador; um destaque com quatro palavras ao lado é uma nota de margem, e as quatro palavras são as que sobrevivem a um mês.

A terceira coisa que tentamos e removemos foi um aviso que pedia uma nota toda vez que você destacava. Estava certo no espírito e interrompia a leitura, que é a única coisa que uma ferramenta de anotação não pode fazer. O acordo é que o campo de nota fica aberto e em foco quando o destaque é criado, para digitar ficar a um gesto de distância em vez de dois, e ignorá-lo não custa nada.

## O que acontece com as marcas depois

Um sistema de anotação só é tão bom quanto a segunda leitura, e a segunda leitura é onde as marginalia eletrônicas são mais fracas.

Um livro de papel com marginalia é autossuficiente: você o abre e as notas estão lá, na sua letra, na posição que ocupavam quando você as fez. O registro e o contexto são o mesmo objeto.

Uma anotação eletrônica é um registro num banco de dados, indexado a um intervalo de texto. Três coisas podem acontecer com ela que não podem acontecer com uma marca de lápis:

O livro pode ser substituído. Uma edição nova, um novo download, uma conversão entre formatos — e os intervalos não resolvem mais. A anotação sobrevive como texto sem lugar para apontar, o que é pior do que perdê-la, porque ela aparece na lista e não faz nada quando tocada.

O sistema de leitura pode mudar. Um destaque posicionado por um deslocamento de caractere sobrevive a uma mudança de fonte; um posicionado por retângulos não sobrevive. Isso é invisível até alguém girar o telefone.

A exportação pode achatá-la. Todo formato de anotação que sai do aplicativo é ou texto puro ou um arquivo de marcação com a taxonomia removida, porque "afirmação" e "discordância" são significados que este leitor atribuiu e nenhum formato de intercâmbio os conhece.

A resposta de design é guardar a anotação como intervalo de texto mais uma geometria em cache, e tratar a geometria como dica que pode ser descartada. Isso custa uma nova medição toda vez que o layout muda, e é o único jeito de as marcas sobreviverem à segunda leitura — que é a única leitura para a qual elas existem.

## A lista é o índice

Uma consequência da taxonomia acima é que a lista de anotações deixa de ser uma lista de citações e passa a ser um índice do seu próprio argumento com o livro.

Ordenada por posição, ela se lê como um sumário que você escreveu. Ordenada por cor, ela agrupa por função: todos os lugares em que você discordou, todos os lugares a que você quis voltar. Nenhuma visão é melhor; elas respondem a perguntas diferentes, e um leitor que só tem uma delas tem uma lista chapada de texto sem forma.

A regra com que ficamos é que a lista mostra a nota quando existe e o texto marcado quando não existe — nunca os dois, porque os dois são uma parede de texto num telefone. A nota é a coisa que você escreveu, e é mais curta.

## O contra-argumento, que está em parte certo

Há um argumento real a favor do destaque sem atrito: alguns leitores marcam primeiro e sintetizam depois, e para eles uma marca de baixo custo é uma primeira passagem útil. A pesquisa sobre tomada de notas costuma apoiar a ideia de que o ato de decidir o que registrar importa mais do que o registro em si, o que argumenta a favor do atrito, mas também apoia a ideia de que uma segunda passagem por marcas baratas pode substituir uma primeira passagem de marcas caras.

Não temos evidência forte o bastante para resolver isso. O que temos é uma observação clara da nossa própria leitura: quando marcar é grátis, a gente marca tudo, e um livro em que tudo está marcado é um livro sem marcas.

## O que isso não resolve

Não torna as anotações portáveis. Exportar destaques para outro aplicativo perde a semântica de cor, porque "afirmação" é um significado que este leitor atribui, não uma propriedade do formato do arquivo. O texto e a nota sobrevivem à exportação; a taxonomia não.

Também não funciona bem para livros que você lê uma vez e nunca retoma, em que o aparato inteiro é custo fixo. Marginalia é para textos com os quais você pretende discutir.

O recurso que isso produziu no OmniShelf é deliberadamente pequeno: quatro cores de destaque nomeadas, um campo de nota que abre junto com o destaque e uma lista de anotações ordenada por posição em vez de por data. Essa última escolha é a que as pessoas notam — a pergunta é "o que eu marquei neste capítulo", não "o que eu marquei na terça passada".
