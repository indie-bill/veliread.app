---
title: "The shelf that insisted on being full"
summary: "A fresh install, an empty Downloads folder, and the library still showed one book. The empty state everyone designs for is unreachable when the app quietly plants a sample on the shelf — and the fix was not a better empty screen, it was removing the book nobody asked for."
date: "2026-10-22"
order: 10
readingMinutes: 6
language: "pt"
---

Um aplicativo de leitura deveria ter uma resposta para o dia em que encontra uma pessoa que não tem livro nenhum. Todo mundo projeta essa resposta: uma ilustração, uma frase, um botão. A nossa existiu no código por semanas antes de a gente conseguir vê-la. A estante não ficava vazia tempo suficiente para renderizá-la.

## A estante de um livro só

O teste era simples. Pegue uma instalação nova num emulador limpo, dê a ela uma pasta Downloads sem nada dentro, abra a biblioteca e confirme que o estado vazio aparece. Ele nunca aparecia. O contador dizia 1. A grade mostrava um cartão. O título era *Alice no País das Maravilhas*.

Apagamos o arquivo. Continuava 1. Limpamos os dados do aplicativo. Continuava 1. Apagamos o diretório de perfil que o aplicativo mantém no armazenamento compartilhado, porque este aplicativo guarda as configurações fora da própria sandbox e sobrevive a uma desinstalação desse jeito. Continuava 1, e agora o arquivo tinha reaparecido no disco, byte por byte, com um carimbo de data novo.

O livro estava renascendo a cada inicialização.

## O que estava realmente acontecendo

O trabalhador de varredura tinha um plano B para uma varredura que não retorna nada: ele desempacotava uma amostra embarcada dos próprios assets do aplicativo, copiava para a pasta temporária do aplicativo e a indexava. Lógica da origem, herdada em bloco. Para o fork, isso tinha um efeito visível e um invisível.

O efeito visível é que todo usuário novo recebia um livro que nunca baixou. Inofensivo, diria alguém, exceto que uma biblioteca é um lugar que uma pessoa organiza, e um livro aparecendo do nada se lê como bug mesmo quando é intencional.

O efeito invisível importava mais. Nosso estado vazio estava ligado a "a lista está vazia", e a lista nunca podia estar vazia. Todo teste da tela vazia era um teste da semente no lugar. A gente vinha verificando uma tela que não existia em produção.

## A reversão

Esperávamos que o estado vazio estivesse a uma linha de código de estar pronto. Estava, em vez disso, a duas semanas e uma caça à causa raiz de distância, e o trabalho que realmente importou foi uma remoção: tirar o bloco de semeadura por completo. A estante agora fica vazia quando está vazia, o estado vazio é renderizado e ele carrega uma única ação — *Adicionar uma pasta* —, que é a única coisa de que uma pessoa sem livros realmente precisa em seguida.

Há um hábito aqui que vale nomear. Quando um estado projetado é inalcançável, a primeira pergunta não deveria ser "por que o design está errado", mas "o que está mantendo o estado aberto". Consertamos a tela vazia duas vezes antes de encontrar o semeador. Nenhum dos consertos era observável.

## O que isso não resolve

Uma estante vazia não é o único estado em que um leitor pode ficar encalhado. A mesma classe de bug — um plano B que preenche um estado que o projetista queria vazio — pode morar na aba de marcadores, nos resultados de busca, na lista de recentes. Encontramos e consertamos a variante da busca na mesma passagem: uma busca sem resultados mostrava a mensagem de "nenhum livro", dizendo a uma pessoa com uma biblioteca cheia que os livros dela tinham sumido. O princípio é o mesmo. Os estados só são diferentes até você olhar.

## A decisão de produto

Um aplicativo de leitura não precisa plantar livros para ser simpático. Uma estante que diz do que precisa — uma pasta, um toque — é mais simpática do que uma que inventa conteúdo. Todo plano B "útil" que acrescenta dados que a pessoa não pediu merece a mesma auditoria: que estado ele mantém aberto, e quem pediu os dados.
