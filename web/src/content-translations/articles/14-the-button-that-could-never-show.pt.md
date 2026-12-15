---
title: "The button that could never show"
summary: "A row promising to turn off ads in exchange for a video survived the fork for months, invisible because the flag that feeds it always says no. Hidden is not gone: dead monetisation is a promise waiting to contradict itself, and removing it is part of keeping the promise."
date: "2026-10-28"
order: 14
readingMinutes: 6
language: "pt"
---

Um leitor gratuito sem anúncios faz uma promessa, e um código faz isso milhares de vezes: toda linha que poderia mostrar um anúncio, todo gancho que poderia contar um clique, todo stub que já esperou por uma rede. A maioria deles está morta no momento em que o fork acontece — protegida por uma flag que sempre resulta em falso. Código morto não aparece na interface, então por muito tempo ninguém olhou para ele.

## A linha

O rodapé do leitor carregava uma linha: assista a um vídeo curto, desligue os anúncios por três horas. Ela morava em dois layouts, com ícone próprio, texto próprio, método de vinculação próprio, manipulador de clique próprio ligado a um callback de recompensa. Nada disso podia jamais aparecer, porque a decisão que a governa — `isShowAdsInApp` — retorna falso incondicionalmente nesta build. A linha era uma promessa que o produto já tinha quebrado, conservada em âmbar.

## A reversão

A história esperada é que coisas escondidas continuem escondidas. O risco real é mais sutil: uma mudança futura na flag, um refactor inocente da proteção, um teste que exercita o ramo — qualquer uma dessas coisas teria feito a linha aparecer, e o aparecimento teria sido um bug que ninguém lembrava ser possível. Escondido não é ido. É adiado.

A remoção foi mecânica: dois blocos de layout, uma vinculação, dois pontos de chamada, dois campos. A parte interessante é o que ficou. O método de recompensa em si permanece como stub, porque a política de sem anúncios mora naquela flag, e o stub é a única fonte da verdade da política. Remover a interface e manter o portão é o mesmo movimento de remover os sintomas e manter o diagnóstico.

## O que isso não resolve

Há outros resíduos da mesma forma: cartões promocionais de outros aplicativos, strings que descrevem recursos que a build não tem, entradas em menus que não levam a lugar nenhum. Cada um precisa da mesma auditoria — o que teria de se tornar verdade para isto aparecer, e quem notaria. A auditoria não tem glamour. É a diferença entre uma promessa implementada e uma promessa afirmada.

## A decisão de produto

"Sem anúncios" é uma afirmação de produto. Em código, é propriedade da árvore inteira, não das telas que por acaso renderizam. Um leitor que não consegue mostrar um anúncio, nem por acidente, mantém a promessa melhor do que um que apenas escolhe não mostrar.
