---
title: "Choosing an Android ebook reader: four apps, one honest table"
description: "Moon+ Reader, KOReader, Librera and OmniShelf solve different problems. A comparison written by someone who builds one of them, with the rows that do not flatter the author's own app."
category: "Where to Read"
pubDate: "2026-11-11"
authorNote: "Builds OmniShelf, and lists its weaknesses in the table below because a comparison that hides them is an advertisement."
readingMinutes: 9
related: ["cbz-cbr-comics-on-android", "djvu-on-android"]
---

Há quatro leitores Android que valem instalar, e eles não são intercambiáveis. As páginas de comparação de sempre listam cada leitor como tendo "muitos formatos, muitos recursos", o que não diz nada a um leitor. Esta aqui se organiza em torno da pergunta que as pessoas realmente fazem: *qual destes eu ainda vou estar usando em seis meses?*

## A versão curta

- **Moon+ Reader** — o maior número de recursos, incluindo opções que ninguém mais tem. Pago para a versão completa, código fechado, e mostra publicidade na versão gratuita.
- **KOReader** — feito para aparelhos de tinta eletrônica e para leitores que gostam de configurar tudo. Excelente numa tela tipo Kindle, esquisito num telefone.
- **Librera** — o maior número de formatos e a maior localização, gratuito, hoje de código fechado, e a interface acumulou uma década de recursos.
- **OmniShelf** — um fork do Librera com a interface reconstruída. Gratuito, de código aberto, sem anúncios, com menos recursos do que o Moon+.

## O que realmente difere

| | Moon+ | KOReader | Librera | OmniShelf |
|---|---|---|---|---|
| Preço | grátis com anúncios; o pago os remove | grátis | grátis | grátis |
| Código | fechado | aberto | fechado | aberto (AGPLv3) |
| Formatos | muitos | muitos | 34 | 34 |
| Suporte a PDF | forte, com reflow | básico | forte | forte |
| Quadrinhos CBZ / CBR | sim | sim | sim | sim |
| DJVU | não | sim | sim | sim |
| Leitura em voz alta offline | sim | limitada | sim | sim |
| Destaques e notas | sim | sim | sim | sim |
| Sincronização na nuvem | sim, paga | por plugins | não | não |
| Idiomas da interface | ~10 | ~20 | mais de 30 | 54 |
| Anúncios ou rastreadores | anúncios na versão gratuita | nenhum | nenhum | nenhum |
| Complexidade | alta | muito alta | alta | média |

Se uma linha importa mais do que o resto para você, você já sabe a resposta. As linhas abaixo são as que decidem isso para a maioria das pessoas.

## A linha que mais importa: o que você lê

Se a sua biblioteca é em boa parte de romances em EPUB, todo aplicativo da tabela dá conta e você deveria escolher pela interface e pelo preço. Se ela tem PDFs escaneados, verifique se o aplicativo os renderiza sem travar; a renderização de PDF é a primeira coisa que quebra num telefone. Se ela tem quadrinhos, o suporte a CBZ e CBR não é opcional — e um leitor que lista o formato mas se recusa a abrir um arquivo com páginas só de imagem é pior que inútil.

## A linha que as pessoas esquecem: o que o aplicativo envia

Um leitor não precisa da internet. Precisa do seu armazenamento. Qualquer aplicativo que peça acesso à rede para abrir um arquivo local está pedindo uma permissão de que não precisa, e nenhum item da tabela acima a exige — a exceção é a sincronização na nuvem, que você pode simplesmente não usar.

## Onde cada um ganha

**Moon+ Reader** ganha em opções: dicionários, vozes de TTS, temas, gestos e um modo de reflow para PDFs que os outros aplicativos não têm. Se você quer o número máximo de botões, é este.

**KOReader** ganha numa tela de tinta eletrônica. O tratamento da virada de página, a tipografia e a integração com dicionário foram projetados em torno de um aparelho que atualiza devagar. Num telefone OLED ele parece uma ferramenta feita para outra máquina.

**Librera** ganha em amplitude: a lista de formatos é longa, a localização é profunda, e ele tem recursos acumulados ao longo de muitos anos, do recorte de página às vozes de leitura em voz alta. A interface é o custo: a gaveta, o cabeçalho e as barras flutuantes se sobrepõem, o que levou ao fork descrito na próxima seção.

**OmniShelf** ganha em exatamente três coisas: nenhum código de publicidade ou rastreamento, uma interface reconstruída em torno de uma barra por tela e 54 idiomas de interface. Perde em recursos — não há sincronização na nuvem, nem reflow de PDF, nem sistema de plugins.

## Por que existe um fork do Librera

Porque a interface é onde os leitores desistem. A gaveta mais o cabeçalho do Librera põem duas camadas de navegação numa tela só, e as barras tingidas deixavam os ícones quase invisíveis. São problemas consertáveis, e a licença AGPL permite que um fork os conserte. O resultado não é um aplicativo melhor que o Moon+ em recursos. É um aplicativo menor que um leitor com uma biblioteca local simples em EPUB consegue usar sem ver um anúncio nem conceder uma permissão.

## Como decidir em dez minutos

1. Instale dois deles, não quatro.
2. Abra os mesmos três arquivos: o seu EPUB mais comum, o seu PDF escaneado mais pesado e um CBZ se você lê quadrinhos.
3. Use cada um por uma noite.
4. Apague aquele em que você pensou na interface enquanto lia. O melhor leitor é aquele que você para de notar.
