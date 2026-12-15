---
title: "Standard Ebooks versus the Gutenberg EPUB: where the difference is visible"
description: "Two editions of the same public-domain novel, one transcribed and one re-edited. The typographic gap is real, but it only shows up on certain screens and in certain reading modes — and the metadata difference matters more than the fonts."
category: "Where to Read"
pubDate: "2026-11-09"
authorNote: "Read the same chapter in both editions on three devices, which is how this comparison started."
readingMinutes: 9
related: ["gutenberg-three-books"]
---

Os dois são gratuitos, os dois são legais, os dois são de domínio público, e para um título como *Middlemarch* eles vão te dar um arquivo com as mesmas palavras na mesma ordem. A diferença está no que envolve as palavras, e é o tipo de diferença que ou é invisível ou é imediatamente óbvia, dependendo de onde você lê.

Lemos o mesmo capítulo do mesmo romance nas duas edições em três aparelhos e anotamos o que mudava.

## O que o Standard Ebooks realmente faz

O projeto pega textos de domínio público — muitas vezes do próprio Gutenberg, às vezes de escaneamentos do Internet Archive — e os reedita: grafia consistente conforme o período da edição, erros de transcrição corrigidos, marcação semântica moderna, uma folha de rosto desenhada e uma folha de estilo consistente em todo o catálogo.

Esse último ponto é o que as pessoas subestimam. Os EPUBs do Gutenberg foram produzidos ao longo de décadas por voluntários diferentes com ferramentas diferentes; a marcação interna vai de cuidadosa a quase inexistente. Os arquivos do Standard Ebooks são estruturalmente idênticos entre si, o que significa que um leitor pode fazer suposições sobre eles — sobre onde ficam as quebras de capítulo, sobre se a ênfase está marcada, sobre se existe uma folha de rosto.

## Onde a diferença é invisível

Num telefone de 6 polegadas no tamanho de texto padrão, com a folha de estilo do editor sobrescrita, os dois arquivos são quase indistinguíveis.

Isso nos surpreendeu. Esperávamos que a edição desenhada parecesse diferente. Não parece, porque naquele tamanho e naquela largura de coluna as configurações de tipografia do próprio leitor dominam: você já escolheu uma fonte, um tamanho, uma margem e uma altura de linha, e essas escolhas apagam a maior parte do que o editor definiu.

Se você lê num telefone com as suas próprias configurações — que é o que quase todo mundo faz —, o argumento tipográfico a favor do Standard Ebooks em boa parte se evapora.

## Onde fica óbvio

Três condições mudam a resposta.

**Uma tela grande com a formatação do editor ativada.** Num tablet de 10 polegadas ou num leitor de mesa, a edição desenhada aparece imediatamente: uma folha de rosto de verdade, epígrafes recuadas corretamente, verso composto como verso, quebras de cena como marca centralizada em vez de três linhas em branco. O arquivo do Gutenberg no mesmo tamanho parece um documento, porque é um.

**Poesia e drama.** É onde as edições só de transcrição quebram. As quebras de verso na poesia e as rubricas no drama são estruturais, e um arquivo que as codifica como parágrafos com `<br>` vai se rediagramar em algo que já não é um poema. O Standard Ebooks as marca semanticamente, então elas sobrevivem a uma mudança de fonte.

**Qualquer texto com notas.** Notas de rodapé que são links de verdade no fim de um capítulo, contra notas renderizadas como números entre colchetes com o texto num bloco no fim do arquivo.

## A parte que importa mais que a tipografia

Consistência de metadados. Todo lançamento do Standard Ebooks tem capa, título limpo, nome de autor consistente, data de publicação da edição original e uma lista de assuntos.

Os metadados do Gutenberg são um registro bibliográfico escrito por um catalogador, e são precisos de um jeito que não ajuda uma interface de biblioteca. Os nomes dos autores aparecem em formas variantes; o campo "título" às vezes inclui o subtítulo e às vezes não; as datas de publicação se referem ao ebook, não ao livro.

Para um leitor com quarenta livros, isso é cosmético. Para um leitor com quatrocentos, decide se a estante é utilizável: ordenar por autor divide um romancista em três grafias, e buscar um título falha porque o registro contém o subtítulo primeiro.

## O que realmente recomendaríamos

Use o Standard Ebooks quando o título existe lá e você pretende lê-lo como livro — a edição é melhor, a estrutura é confiável e, num tablet ou com os estilos do editor ativados, ele parece um livro publicado.

Use o Gutenberg quando o título não está no catálogo do Standard Ebooks (que é muito menor, cerca de mil títulos contra setenta e cinco mil), quando você quer uma transcrição específica de uma edição específica, ou quando precisa de texto puro para processamento.

Não suponha que a versão do Standard Ebooks é um *texto* melhor. É uma *edição* melhor de um texto que os dois projetos tiraram da mesma fonte de domínio público. Se você está citando, verifique a que edição a citação se refere; nenhum dos dois arquivos diz isso por si só.

## A questão da capa, que não é cosmética

Uma quantidade surpreendente da diferença entre as duas edições é a capa.

Os EPUBs do Gutenberg normalmente não têm imagem de capa nenhuma, ou têm uma gerada com o título numa fonte padrão. O Standard Ebooks encomenda um desenho consistente para todo o catálogo: o mesmo layout, o mesmo tratamento tipográfico, uma cor diferente por gênero.

Numa grade de biblioteca, isso decide se uma estante parece uma coleção ou uma pasta de arquivos. A arte da capa é como um leitor reconhece um livro num relance, e uma capa gerada só é reconhecível pelo texto do título — o que significa que você lê a estante em vez de escaneá-la.

Não esperávamos que isso importasse tanto quanto importou. Quando pusemos quarenta títulos de domínio público numa estante, os que tinham capas desenhadas foram os que a gente abriu, e o efeito não era estético — era de navegação.

Há um limite para até onde esse argumento vai. Uma capa não faz um texto melhor, e pagar por design não substitui edição. O Standard Ebooks faz as duas coisas, e é por isso que a comparação volta sempre à mesma conclusão: a diferença é trabalho editorial, e as partes visíveis são as que são fáceis de fotografar.

## Os detalhes que decidem se um arquivo se comporta

Além da tipografia, três diferenças estruturais aparecem no uso diário.

**Links internos.** As notas de rodapé do Standard Ebooks são links que saltam para uma nota e voltam. As do Gutenberg muitas vezes são números entre colchetes com o texto no fim do arquivo, então seguir uma significa perder o seu lugar. Num telefone essa é a diferença entre usar as notas e ignorá-las.

**Metadados de idioma.** Todo arquivo do Standard Ebooks declara o idioma, que é o que permite a um sistema de leitura escolher um dicionário de hifenização e um corretor ortográfico. Os arquivos do Gutenberg frequentemente o omitem, e um idioma omitido é a razão de a hifenização automática se comportar de modo estranho em alguns títulos de domínio público.

**Marcação semântica.** Os títulos de capítulo são marcados como cabeçalhos em vez de parágrafos estilizados. Isso soa como arrumação doméstica, mas é o que faz o sumário do próprio leitor, o "ir para capítulo" e a tabela de conteúdo funcionarem. Um arquivo com parágrafos estilizados tem um sumário com uma entrada.

## Onde isso para

Esta comparação é sobre prosa, poesia e drama em língua inglesa do cânone ocidental. Não diz nada sobre PDFs escaneados, sobre livros ilustrados ou sobre os muitos títulos do Gutenberg em outros idiomas, onde a situação editorial é outra vez diferente.

Também não resolve a questão de qual guardar. Guardamos os dois para um punhado de títulos — a edição do Standard Ebooks para ler, o texto puro do Gutenberg para pesquisar —, e essa redundância é ela mesma uma pequena admissão de que nenhum dos dois é completo.

O recurso que isso produziu no OmniShelf é sem glamour: a biblioteca prefere os metadados embutidos no EPUB ao nome do arquivo, e quando dois arquivos reivindicam o mesmo título e autor ela mantém os dois e marca o duplicado, em vez de escolher um em silêncio.
