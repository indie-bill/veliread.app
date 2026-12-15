---
title: "A highlight that disappears on an e-ink screen"
summary: "Colour highlighters are chosen on a colour screen and read on a greyscale one. The palette has to survive a luminance conversion, or the annotation becomes a slightly darker paragraph."
date: "2026-10-12"
order: 3
readingMinutes: 8
language: "pt"
---

As cores de destaque são escolhidas num editor, num monitor brilhante, ao lado de texto branco numa página branca. Elas são lidas num telefone à luz do dia, num telefone à noite com o brilho em quatro por cento e — para um número significativo de leitores — numa tela de tinta eletrônica que não tem cor alguma.

O último caso é o que decide a paleta, porque a escala de cinza é implacável de um jeito específico: ela não falha em voz alta. Um destaque amarelo em saturação total vira um cinza claro muito próximo do fundo da página. Parece bem no editor. No aparelho é invisível, e o leitor conclui que o destaque não foi salvo.

## O que a escala de cinza realmente preserva

Um painel de tinta eletrônica mapeia cor para luminância, e o mapeamento é mais ou menos perceptual: o verde contribui mais, o azul menos. Isso significa que duas cores com o mesmo *valor* RGB podem acabar com cinzas muito diferentes — um azul saturado e um amarelo saturado não estão à mesma distância do papel depois que a cor some.

A consequência prática para um marca-texto: a escolha não pode ser feita pela matiz. Tem de ser feita pela diferença de luminância entre o destaque e a página, e essa diferença tem de ser grande o bastante para ser vista num relance numa tela reflexiva com luz ruim.

Três restrições decorrem disso, e elas conflitam:

- O destaque tem de ser visivelmente mais escuro (ou mais claro, no modo escuro) que a página.
- O texto em cima dele tem de continuar legível, o que limita o quanto ele pode escurecer.
- O destaque não pode ser tão forte que uma página com vinte deles se torne ilegível.

## A paleta que escolhemos

Quatro cores, todas dessaturadas, todas escolhidas pelo valor de cinza e não pela matiz: um âmbar suave, um verde brando, um azul empoeirado e um violeta-acinzentado neutro. Em cor, são distinguíveis. Em escala de cinza, mapeiam para quatro níveis claramente separados.

O teste é mecânico: converta a página para escala de cinza, olhe de um metro de distância e pergunte se as frases marcadas são encontráveis sem caçar. Se duas das quatro colapsam no mesmo cinza, uma delas é substituída — mesmo que seja a mais bonita do conjunto.

Há uma segunda regra, menos óbvia: os destaques são desenhados *sob* o texto, nunca sobre ele. Desenhar um retângulo translúcido sobre os glifos fica melhor numa maquete e arruína o antialiasing num painel de baixa densidade, porque o texto é composto duas vezes. Sob o texto, as bordas dos glifos ficam nítidas e o destaque se comporta como um marca-texto no papel.

## O modo escuro é um problema diferente

Inverter a página não inverte o destaque de modo sensato. Um amarelo pálido que se lê como destaque no branco vira um bloco brilhante no quase-preto, e o texto em cima dele — que agora é claro — perde contraste.

Então a paleta é definida duas vezes: uma para superfícies claras, outra para escuras, com as variantes escuras deslocadas para o meio da faixa de luminância em vez de simplesmente invertidas. A regra é a mesma nos dois casos: o destaque tem de ser distinguível da página e não pode competir com o texto pela atenção.

## Por que não deixar o leitor escolher qualquer cor

Porque um seletor de cores livre garante que alguém vai escolher um destaque invisível no aparelho dele e não vai entender por quê. Uma paleta fixa, verificada contra escala de cinza, modo escuro e luz do dia, é um recurso menor e melhor.

A paleta não é uma questão de gosto. É o conjunto de cores que ainda funciona quando o monitor deixa de cooperar — o que, na tinta eletrônica, é sempre.

## Por que a cor é guardada como nome, não como valor

Uma anotação no formato de arquivo carrega uma cor, e a implementação mais simples guarda o que o leitor escolheu — um triplo de vermelho, verde e azul — e o desenha de volta tal e qual.

Isso quebra no momento em que a paleta muda, o que vai acontecer, porque uma paleta é uma decisão de design e decisões de design são revisitadas. Todo destaque feito sob a paleta antiga fica órfão: uma cor que não existe mais na interface, que não pode ser selecionada de novo e que não terá variante de modo escuro.

Então o valor guardado é um espaço, não uma cor: "a segunda cor de destaque". O espaço mapeia para um valor claro e um valor escuro no momento de desenhar. Reajustar a paleta atualiza todo destaque existente em todo livro, incluindo os feitos anos atrás, porque nada no arquivo registrava o RGB antigo.

O custo é que exportar anotações para outro aplicativo perde a cor exata — o nome do espaço só tem sentido aqui. É uma troca justa por uma paleta que pode ser consertada depois do fato.

## A barra de anotações

Destaques só são úteis se puderem ser encontrados de novo. Uma página de marcas sem índice é decoração.

A lista de anotações é ordenada por posição, não por data, porque a pergunta que um leitor faz é "o que eu marquei neste capítulo", não "o que eu marquei na terça passada". Ela mostra o texto destacado e a linha ao redor, para que uma marca que se deslocou — porque o livro foi rediagramado, ou porque o destaque foi feito num motor de renderização diferente — possa ser reconhecida mesmo quando a posição é aproximada.

A próxima nota é sobre gestos: por que uma zona de toque que funciona bem num tablet falha num telefone segurado com uma mão.
