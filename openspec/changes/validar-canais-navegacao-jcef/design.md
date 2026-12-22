# Design

## Context

Veja `proposal.md` e `specs/jcef-navigation-channel-control/spec.md`. O adaptador atual registra `CefRequestHandlerAdapter.onBeforeBrowse` e consulta a política de origem; o smoke cobre a página local, navegação direta e redirecionamento. Não há callbacks de ciclo de vida de pop-up ou download registrados hoje. A prova disponível e o alvo imediato são Windows 11 com JCEF real; o harness já usa servidores locais e dados sintéticos.

## Goals / Non-Goals

**Goals:**

- Ligar as decisões da política aos pontos de callback do JCEF que controlam navegações, pop-ups e downloads.
- Exercitar os casos com Chromium real e confirmar o efeito observável, inclusive ausência de janela, arquivo ou processo externo.
- Fazer a prova falhar se um caminho não puder ser interceptado ou verificado com a versão fixada.

**Non-Goals:**

- Permitir pop-ups ou downloads, ainda que para uma origem aprovada.
- Validar transferência de dados, clipboard, upload, WebSocket, mídia, permissões de hardware, políticas do servidor ou Ubuntu.
- Tratar bloqueio de uma URL de navegação como controle suficiente de sub-recursos de rede em geral.

## Decisions

### Aplicar negação por padrão nos pontos de navegação do JCEF

Manter `NavigationPolicy` como fonte única da decisão de destino. O callback de navegação deve avaliar URL, esquema, origem e porta em cada tentativa que possa mudar o documento, incluindo subframes e redirecionamentos. URLs malformadas e esquemas diferentes de HTTP(S) são negados. Recursos de subframe usados pelo harness devem estar na origem local permitida; requisições de imagem, script ou outros sub-recursos não serão descritas como protegidas por esta capacidade.

**Alternativas consideradas:** verificar apenas o campo de endereço da janela, o que não cobre navegações disparadas pelo conteúdo; ou tratar todo pedido de rede como navegação, o que excede esta change e não constitui política completa de rede.

### Negar pop-ups e downloads antes de criar recursos

Registrar handlers de ciclo de vida e download do JCEF. O handler de pop-up deve cancelar a criação, sem criar um segundo `CefBrowser`. O handler de download deve cancelar a transferência sem selecionar caminho de destino. A validação só é aprovada se o teste observar tentativa negada e comprovar que nenhum arquivo surgiu. Se a versão JCEF/CEF fixada não der uma forma verificável de cancelar antes da gravação, registrar o canal como não coberto e manter a prova reprovada, sem confiar apenas em ausência de UI.

**Alternativas consideradas:** redirecionar pop-ups para a janela principal, o que pode mudar a semântica e escapar do caso testado; ou depender de um diálogo/prompt padrão de download, o que não fornece negação automática.

### Confirmar o resultado no Chromium real

Expandir a página e o receptor de teste locais para acionar cada caso com conteúdo inofensivo. O harness deve usar diretórios temporários isolados para detectar gravações e evidência local de callback para tentativas de pop-up, download e protocolo. O smoke reporta PASS somente quando as tentativas esperadas foram observadas e os efeitos proibidos não ocorreram. Testes do adaptador simulado não contam como evidência JCEF.

**Alternativas consideradas:** usar só testes unitários da política, que não exercitam os callbacks nativos, ou abrir URLs públicas, que adiciona rede externa e resultados não determinísticos.

### Não iniciar handlers de protocolo do sistema

Esquemas `file:`, `data:` e protocolos de aplicação não satisfazem a política HTTP(S) e devem ser negados pelo callback de navegação. Os cenários que tentam protocolo externo devem usar uma URI inofensiva e confirmar que nenhum processo do sistema operacional foi iniciado.

**Alternativas consideradas:** abrir protocolos externos pelo sistema, o que cruza a fronteira de segurança da prova, ou permitir `file:` para conveniência, o que amplia acesso ao sistema de arquivos sem política dedicada.

## Risks / Trade-offs

- [JCEF/CEF pode alterar ou não expor um callback de cancelamento confiável para determinado canal] → testar a versão real fixada; se o efeito não puder ser confirmado, manter o canal bloqueado/não coberto e não marcar o critério como aprovado.
- [Callbacks podem ocorrer em threads Swing/CEF diferentes] → manter handlers curtos, thread-safe e sem atualizar JavaFX diretamente; publicar apenas evidências para a interface/teste por mecanismo concorrente seguro.
- [O harness prova somente os eventos artificiais criados por ele] → descrever os canais e cenários exatos no README; não extrapolar para tráfego de produção, downloads arbitrários ou sub-recursos gerais.
- [A prova nativa depende do Windows e de binários JCEF disponíveis] → manter resultados simulados separados e registrar bloqueio quando a execução real não puder ocorrer.

## Migration Plan

Não há migração de dados nem compatibilidade externa. Atualizar o módulo da prova, rodar `mvnw -B clean verify` e o smoke com Chromium real no Windows. Reverter a change removendo os novos handlers e casos do harness; conservar a política restritiva existente.
