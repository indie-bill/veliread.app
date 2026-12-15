---
title: "How to set up an OPDS library on your own server"
description: "OPDS is a catalogue format, not a store: a plain feed of books that any compatible reader can browse. Here is a working setup with Calibre-Web, what the reader sees, and the security details that matter."
category: "Where to Read"
pubDate: "2026-12-04"
authorNote: "Runs one on a home server and reads from it on the commute."
readingMinutes: 9
related: ["epub-mobi-azw3-which-to-keep", "choosing-an-android-ebook-reader"]
---

OPDS significa Open Publication Distribution System: um feed Atom que lista livros e os links para baixá-los. É a parte de "uma livraria" sem pagamentos, contas e recomendações — só um catálogo que o seu leitor consegue folhear.

Por que se dar ao trabalho? Porque transforma uma pasta de arquivos numa biblioteca alcançável de qualquer lugar, com capas, autores e séries, sem enviar nada para uma empresa.

## O que você precisa

- Uma máquina que fica ligada: um servidor doméstico, um NAS ou um VPS pequeno
- Os seus livros num único diretório
- Um aplicativo servidor que fale OPDS
- Um leitor que consiga adicionar um catálogo OPDS (OmniShelf, KOReader, Moon+ e vários outros)

## A configuração de cinco minutos com o Calibre-Web

O Calibre-Web é a escolha mais comum: ele serve uma biblioteca do Calibre por HTTP e expõe o OPDS num caminho estável.

```
# 1. um lugar para a biblioteca
mkdir -p ~/books

# 2. execute (Docker mostrado; uma instalação em Python funciona igual)
docker run -d --name calibre-web \
  -p 8083:8083 \
  -e PUID=1000 -e PGID=1000 \
  -v ~/calibre-library:/config \
  -v ~/books:/books \
  --restart unless-stopped \
  technosoft2000/calibre-web
```

Abra `http://seu-servidor:8083`, conclua o assistente, aponte a biblioteca para `/books`. O catálogo OPDS fica em:

```
http://seu-servidor:8083/opds
```

Se você quer o catálogo sem a interface web, o COPS é uma alternativa mais leve: ele serve uma pasta do Calibre como OPDS e nada mais, que é exatamente o que algumas pessoas querem.

## Adicionando a um leitor

No leitor, escolha "Adicionar catálogo" (ou "OPDS") e digite o URL acima. Se o servidor está atrás de uma senha, digite o mesmo usuário e senha na entrada do catálogo. O leitor vai mostrar uma lista navegável: por autor, por série, por mais recente.

Buscar um livro o baixa para o armazenamento do próprio leitor, onde ele continua disponível offline — que é o ponto de um catálogo num telefone.

## Os detalhes de segurança que realmente importam

**Não o exponha à internet aberta sem TLS.** Coloque-o atrás de um proxy reverso com certificado (Caddy e Traefik fazem isso em poucas linhas) e exija uma senha. Um endpoint de biblioteca que responde sem autenticação é um servidor de arquivos aberto.

**Ative a autenticação no próprio aplicativo.** O Calibre-Web tem usuários e um modo visitante; mantenha o visitante desativado.

**Prefira uma VPN ou o Tailscale para uso pessoal.** Se o servidor é só para você, uma rede sobreposta privada significa que não há nada a expor e nenhum certificado a renovar.

**Faça backup do diretório da biblioteca, não do contêiner.** O contêiner é descartável; os livros e o banco de dados não são.

## Problemas comuns

**O leitor mostra um catálogo vazio.** Quase sempre é questão de barra final no caminho: alguns servidores expõem `/opds/` e redirecionam `/opds`, e alguns leitores não seguem esse redirecionamento. Acrescente a barra.

**Faltam capas.** O Calibre gera capas a partir dos metadados. Se os seus arquivos foram adicionados à mão, rode o download de metadados uma vez no servidor.

**Downloads falham em arquivos grandes.** Alguns proxies têm limite de tamanho. Aumente o limite no proxy, não no leitor.

## Por que isso importa para leitores

Um catálogo OPDS privado é o oposto de uma loja: sem recomendações, sem bloqueio, sem conta na máquina de outra pessoa. É também o único jeito de ler entre aparelhos sem entregar a biblioteca a um serviço de nuvem. Leitores que o suportam — e há vários bons — tornam uma biblioteca doméstica genuinamente portátil.
