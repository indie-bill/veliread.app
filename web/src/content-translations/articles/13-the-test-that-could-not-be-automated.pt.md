---
title: "The test that could not be automated"
summary: "Four stages, each needing a beat the device could not guarantee, and a permission prompt that hijacked every tap. The bookmark flow works - it is verified by hand. What failed was the attempt to make the machine say so, and the honest move was to let the gate stay smaller."
date: "2026-10-27"
order: 13
readingMinutes: 6
language: "pt"
---

Uma suíte de fumaça é uma promessa: toda execução verde diz que estes caminhos ainda funcionam. No momento em que uma verificação falha por motivos que não são do produto, a promessa quebra do pior jeito — a execução reporta um bug onde não há nenhum, e as pessoas que leem o relatório aprendem a desconfiar dele.

O fluxo de marcadores ensinou isso em quatro etapas.

## O fluxo

Acrescentar um marcador no leitor leva quatro passos: pressione uma palavra por muito tempo, abra o painel de seleção com o botão de reticências, toque na linha de marcador, confirme num diálogo que nomeia a página. Cada passo foi verificado à mão primeiro. Cada passo funciona.

Automatizar isso significava pilotar os quatro com tempos fixos num emulador que tinha acabado de rodar o resto da suíte. A seleção precisa de um toque longo que tem de cair sobre o texto; o painel precisa de um instante para se abrir; o diálogo precisa do próprio compasso. Perca um compasso e o toque seguinte cai na coisa errada — e a falha se parece exatamente com o produto ter esquecido como se acrescenta marcador.

## O sequestro

Houve uma segunda falha que não tinha nada a ver com o aplicativo. Um toque errado anterior tinha aberto o assistente de busca, e ele começou a pedir acesso aos contatos. O pedido voltava toda vez que era dispensado, e todo toque da suíte enquanto ele estava aberto ia para o pedido em vez de ir para o aplicativo. Num emulador sem root não havia jeito limpo de tirar o solicitante; o laço tinha de ser fechado concedendo a permissão e deixando-a concedida.

Um ambiente de teste que pode ser tomado por um diálogo de permissão não é lugar para verificações sensíveis a tempo.

## A decisão

A verificação foi removida, e o motivo está escrito ao lado de onde ela teria morado. O fluxo continua verificado — à mão, passo a passo, com a evidência no registro. Um portão sempre vermelho é pior do que portão nenhum: as pessoas param de ler o relatório, e a única falha real acaba escondida no meio do ruído.

Há uma forma geral aqui. A automação vale o que as falhas dela podem ser confiadas a significar. Quando uma falha pode significar "o produto quebrou" ou "o aparelho estava cansado" com igual probabilidade, a verificação pertence à coluna manual até o ambiente conseguir distinguir as duas.

## O que isso não resolve

Aposentar uma verificação não é o mesmo que cobrir o caminho. O fluxo de marcadores agora tem menos pressão automatizada sobre ele do que as outras onze verificações, e isso é uma lacuna real. Ela vai fechar quando a suíte rodar num aparelho em que um toque longo é um toque longo e um pedido de permissão é um evento que a própria suíte abre.

## A decisão de produto

A suíte existe para pegar regressões, não para produzir um número verde. Um portão honesto menor vence um maior que mente. Toda verificação conquista seu lugar falhando só quando o produto merece.
