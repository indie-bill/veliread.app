---
title: "Listening with the screen off is a policy problem before it is a voice problem"
summary: "Text-to-speech on Android 14 stopped being a matter of calling a synthesiser. It became a foreground-service declaration, a required demonstration video, and a decision about what happens when the user locks the phone."
date: "2026-10-15"
order: 6
readingMinutes: 8
language: "pt"
---

A leitura em voz alta parece um recurso pequeno: entregue uma string à voz do sistema, espere ela terminar, entregue a próxima string. O problema interessante não é a voz. É o que acontece noventa segundos depois, quando o leitor guarda o telefone no bolso.

## O momento em que a tela apaga

O Android não mantém o processo de um aplicativo vivo indefinidamente quando ele vai para segundo plano. Um serviço de leitura que sintetiza parágrafo após parágrafo é, do ponto de vista do sistema, um aplicativo que não está mais sendo usado — e ele será encerrado, geralmente no meio de um capítulo, sem um erro que o leitor possa ver.

A correção é um serviço em primeiro plano: um componente que diz ao sistema "este trabalho é visível para o usuário e deve continuar", ao preço de uma notificação permanente. Para um leitor, essa é exatamente a troca certa. Uma notificação com um botão de reproduzir e o título do livro é útil, não intrusiva, e é o preço de continuar lendo em voz alta com a tela apagada.

## O que mudou no Android 14

A partir do Android 14, um serviço em primeiro plano tem de declarar *que tipo* de trabalho está fazendo, e o tipo tem de ser justificado. "Reprodução de mídia" é um dos tipos, e ler um livro em voz alta é reprodução de mídia no sentido que a plataforma dá: conteúdo audível, controlado pelo usuário, que se espera que continue enquanto o aplicativo não está na tela.

A declaração não é uma caixinha no manifesto. É um formulário no console da loja que pergunta para que tarefa a permissão é usada e — para este tipo — exige um vídeo curto mostrando o recurso em uso. O raciocínio é sólido: a permissão é abusável, e uma gravação do comportamento real é mais difícil de falsificar do que um parágrafo de prosa.

A consequência prática é que o recurso agora tem um custo de manutenção além do código. Toda vez que a declaração muda, o vídeo tem de ser gravado de novo. Esse custo é pago uma vez por ciclo de release, o que é aceitável; não seria aceitável se o recurso fosse marginal.

## Por que mantivemos

Porque a alternativa não é "leitura em voz alta sem notificação". É leitura em voz alta que para quando você bloqueia o telefone. Ouvir um livro é, para a maioria das pessoas, uma atividade feita com a tela apagada — na cama, numa caminhada, ao dirigir. Uma implementação que só funciona com a tela acesa é uma demonstração de um recurso, não o recurso.

Há um custo de bateria, e ele é real: a síntese mais a saída de áudio mantêm a CPU acordada enquanto a leitura continua. A mitigação é a mesma da plataforma: a notificação pode ser dispensada, o botão de parar está nela, e o serviço termina quando o livro termina ou quando o leitor o interrompe.

## As partes sobre as quais ninguém avisa

Três detalhes custaram mais tempo do que a síntese em si.

O primeiro é o ícone da notificação. Um ícone pequeno de notificação é tratado como máscara alfa: o sistema ignora a cor e usa só a forma. Um ícone desenhado com cuidado vira uma mancha cinza a menos que seja projetado como silhueta desde o início. O nosso são quatro retângulos apoiados numa barra, desenhados em branco sobre transparente, e ele se lê corretamente a 24dp.

O segundo é o foco de áudio. Um aplicativo de leitura que continua falando quando chega uma ligação é um bug; um aplicativo de leitura que pausa por causa do som de uma notificação e nunca retoma é pior. O serviço pede o foco, pausa quando o perde e retoma quando o recupera — exceto durante uma ligação, em que fica pausado até o leitor pedir.

O terceiro é a fronteira de frase. Alimentar um sintetizador com uma página inteira produz um único enunciado sem jeito de pular uma frase, destacar a frase atual ou retomar do lugar certo depois de uma pausa. O texto é dividido em frases primeiro, enfileirado, e a posição na fila é o que os botões de avançar e voltar da notificação movem. Essa fila é também o que torna possível "retomar de onde parei de ouvir", que é uma posição diferente de "onde parei de ler" — uma distinção que o aplicativo guarda separadamente.

## A regra

Um recurso que só funciona enquanto o usuário está olhando para a tela não está pronto. Se para ficar pronto ele precisa de uma permissão da plataforma, a permissão faz parte do recurso — e também faz parte a papelada que a mantém.

A próxima nota é sobre a varredura da biblioteca: o que "encontrar meus livros" realmente exige do Android.
