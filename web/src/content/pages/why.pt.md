---
title: "Por que OmniShelf — um leitor construído em torno de uma estante"
description: "A discordância de design por trás do OmniShelf: por que formato é uma propriedade do arquivo e não uma vida de leitura, por que removemos publicidade e contas, e o que cada uma dessas decisões custou."
eyebrow: "Por que OmniShelf"
---

# A discordância é sobre onde a leitura começa

A maioria dos aplicativos de leitura parte do arquivo. Você escolhe um formato, depois um arquivo, depois um modo de leitura. O OmniShelf parte do leitor: você pega o livro em que já estava. Todo o resto do aplicativo decorre dessa inversão, incluindo as partes inconvenientes.

## Formato é uma propriedade de um arquivo, não de uma vida de leitura

Uma estante que separa PDF de EPUB é uma estante organizada pelas pessoas que a construíram, não pela pessoa que a usa. A leitura real é mista. Uma semana pode conter um artigo digitalizado, um romance comprado, um texto de domínio público tirado de um catálogo, e um quadrinho que alguém lhe mandou. Não são quatro atividades. São uma noite.

Juntá-los é fácil de desenhar e difícil de construir. Um PDF tem páginas fixas: a página é a unidade, e a página 214 significa o mesmo retângulo de papel em qualquer aparelho. Um EPUB não tem página alguma até o sistema de leitura decidir um tamanho de tela, um tamanho de fonte e uma margem, e então fabricá-los. Uma estante que guarda os dois precisa armazenar duas noções diferentes de “onde eu parei” e apresentá-las como um indicador de progresso que não mente.

Escolhemos manter os dois modelos por baixo e unificar apenas o que o leitor vê: a capa, o título, a posição, o caminho de volta. O custo é que algumas operações são deliberadamente específicas de formato — refluxo de texto existe para PDFs e não tem sentido para EPUBs — e a interface precisa admitir isso em vez de fingir o contrário.

## O que removemos é o argumento

O OmniShelf não tem publicidade, compras no aplicativo, assinatura, conta e nem análise. Isso costuma ser apresentado como uma virtude. É melhor entendido como uma restrição que estávamos dispostos a aceitar.

Publicidade não é um retângulo na parte de baixo de uma tela. É uma redução permanente da área de leitura, paga em cada página de cada livro, e introduz um incentivo que corre contra o leitor: quanto mais tempo você fica em uma tela, mais estoque é vendido, e a forma mais confiável de manter alguém em uma tela é não terminar o capítulo. Um convite à compra é pior de outro jeito — transforma um recurso ausente em um momento de venda.

Removê-los também removeu uma classe de bug difícil de ver de fora: caminhos de código que existem apenas para decidir se mostram um anúncio, e as máquinas de estado que vêm com eles. O que sobra é menor, e é auditável. Você pode ler todo o código-fonte do aplicativo e confirmar que nada é enviado a lugar nenhum.

## Offline é o padrão, não um modo

Um leitor que exige uma conexão para abrir um arquivo que você já tem não é um leitor. O OmniShelf lê do armazenamento local, indexa pastas locais e renderiza sem rede. Catálogos online (OPDS) existem, mas são uma forma de encontrar livros, não de lê-los: depois que um arquivo é baixado, ele se comporta exatamente como um arquivo que sempre esteve lá.

É por isso que o aplicativo pede amplo acesso a arquivos, e é a única justificativa honesta para isso. Uma biblioteca precisa ser encontrada onde ela já vive — em Downloads, no armazenamento removível, em um diretório que um computador sincroniza — sem pedir ao leitor que reautorize cada pasta por um seletor do sistema a cada inicialização. Se uma versão futura puder encontrar livros com um acesso mais restrito, a permissão deve ser removida, não defendida.

## Tipografia não é decoração

A velocidade e a compreensão de leitura mudam com o comprimento de linha, entrelinha e hifenização. Um leitor que entrega uma fonte e uma margem pede a cada leitor que se adapte aos padrões de quem escreveu o aplicativo. O OmniShelf expõe margens, espaçamento de linha, alinhamento, hifenização e escolha de fonte, e entrega uma família serifada como padrão, porque é isso que textos longos usam em quase todo o resto.

Os padrões importam mais que os controles. A maioria das pessoas nunca abre o painel de configurações, então a primeira página precisa ser legível como entregue: uma medida que não atravessa toda a largura de um celular, entrelinha suficiente para que as linhas não colidam, e hifenização desligada por padrão, porque a hifenização automática em um idioma que ela não entende produz texto pior que uma margem direita irregular.

## O que o aplicativo não fará

Ele não vai pedir que você crie uma conta. Não vai sincronizar a sua biblioteca para um servidor que operemos, porque não operamos um. Não vai mostrar a você um feed de recomendações, porque um feed de recomendações é um produto de publicidade com uma interface de leitura anexada.

Ele também não vai fingir que todo formato é igualmente bom. Um quadrinho renderizado como documento refluível é um quadrinho pior; um PDF digitalizado forçado em uma única coluna é um papel pior. Onde um formato tem uma forma nativa de ser lido, essa é a padrão, e as alternativas são oferecidas, não impostas.

## Para quem isto é

Alguém com uma pasta de livros que não comprou de uma única loja. Alguém que lê um artigo de manhã e um romance à noite e não quer pensar em qual aplicativo abrir. Alguém que notou que a experiência de leitura degrada um pouco a cada ano, conforme o modelo de negócio por trás do aplicativo se torna mais importante que a leitura.

Se esse é você, o aplicativo é gratuito e o código é público. Se não é, há excelentes leitores que vão vender uma assinatura a você e recomendar livros; eles só resolvem um problema diferente.
