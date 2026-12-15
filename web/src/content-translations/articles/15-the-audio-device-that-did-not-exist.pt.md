---
title: "The audio device that did not exist"
summary: "For weeks every text-to-speech test failed with the same error, and every reading of the error blamed a missing Bluetooth route. The real problem was one boot flag: the emulator had been started with audio disabled, and a device that was never there cannot disconnect."
date: "2026-10-30"
order: 15
readingMinutes: 5
language: "pt"
---

O erro dizia *Áudio Bluetooth desconectado*, no idioma da localidade em que o aparelho por acaso estava configurado. Ele aparecia toda vez que a leitura em voz alta do leitor tentava tocar, e estava errado de um jeito específico e instrutivo: nada tinha se desconectado, porque nada nunca tinha se conectado. O emulador em que os testes rodavam tinha sido inicializado com o subsistema de áudio desligado, e a mensagem de erro era a coisa mais próxima que o aplicativo conseguia dizer sobre um dispositivo de áudio que não existia.

## O caminho longo

O painel estava verificado — seleção de voz, velocidade, tom, volume, o botão de reproduzir. O motor estava verificado — ele escolhia a voz certa para o idioma do sistema. A única coisa que continuava falhando era a reprodução em si, e a falha apontava para o Bluetooth, então muito tempo foi para o caminho do Bluetooth: o receptor que para de ler quando um fone se desconecta, o estado da sessão de mídia, o foco de áudio. Nada disso era o problema.

O problema era uma flag na linha de comando do emulador. Inicializá-lo com o interruptor de áudio trouxe um dispositivo de alto-falante à existência — visível no dump de áudio como uma única linha —, e o mesmo toque que sempre falhava chegou a um estado de reprodução: velocidade um, sem erro, e a pequena barra de reproduzir e pausar que o aplicativo desenha na página apareceu pela primeira vez.

## A reversão

A expectativa era que um erro persistente significasse um defeito persistente. A realidade é que uma mensagem de erro é um relato sobre o mundo como o programa o viu, e um programa rodando numa máquina sem dispositivo de áudio vê um mundo em que áudio é impossível. A mensagem era verdadeira sobre aquele mundo e inútil sobre o real. Toda sessão de depuração passada dentro do mundo da mensagem foi passada no mundo errado.

## O que isso não resolve

O estado de reprodução foi observado, mas o som não foi ouvido — não há ouvido neste ambiente de teste, e uma máquina de estados chegando a *reproduzindo* não é o mesmo que uma frase chegando a uma pessoa. A única afirmação restante — que soa bem — pertence a um teste em aparelho. Tudo o que a máquina conseguiu confirmar, ela agora tem.

## A decisão de produto

Quando um ambiente de teste reporta a mesma falha por semanas, audite o ambiente antes de auditar o código. A flag de inicialização custou mais do que qualquer um dos caminhos de código que ela parecia incriminar, e o conserto não estava no código.
