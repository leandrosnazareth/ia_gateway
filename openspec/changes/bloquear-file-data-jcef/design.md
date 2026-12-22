# Design

## Context

Veja `proposal.md` e `specs/jcef-scheme-navigation-control/spec.md`. O adaptador JCEF 152.0.6 já consulta `onBeforeBrowse`, `onOpenURLFromTab` e `getResourceRequestHandler`; o smoke real, porém, não observou esses callbacks para as navegações de teste `file:` e `data:`. O callback `onProtocolExecution` cobre protocolos desconhecidos, mas não substitui controle dos esquemas internos. A prova usa Java 21, JavaFX e Chromium local em Windows 11.

## Goals / Non-Goals

**Goals:**

- Determinar quais caminhos de navegação chegam a um ponto de decisão anterior à abertura do destino.
- Implementar bloqueio verificável de `file:` e `data:` nas navegações principais, links, scripts e subframes.
- Manter a prova indisponível quando o runtime não conseguir aplicar o controle exigido.

**Non-Goals:**

- Permitir ou sanitizar acesso a arquivos locais.
- Usar JavaScript injetado como fronteira de segurança.
- Trocar JavaFX/JCEF por JxBrowser, JavaFX WebView ou Electron.
- Declarar cobertura com base em callback tardio, URL trocada após o carregamento ou ausência de resposta do receptor.

## Decisions

### Testar cada origem da navegação isoladamente

O harness terá tentativas separadas por `location.assign`, ativação de link e subframe, com casos `file:` e `data:`. O caso `file:` usará um HTML sintético em arquivo temporário fora do workspace; o teste registra apenas se esse arquivo foi carregado/executado e o apaga ao fechar o receptor. O smoke registra a tentativa e o resultado, sem armazenar conteúdo de página.

**Alternativas consideradas:** manter uma única ação que muda a URL da janela e deixa os outros casos sem evidência; ou usar URLs públicas, que introduz rede e resultados não determinísticos.

### Aceitar somente um ponto de bloqueio anterior à abertura

Aceitar o callback CEF/JCEF ou uma política nativa do Chromium somente quando a prova real mostrar que o destino não foi carregado nem executado. Ausência de callback, isoladamente, não prova bloqueio. `onLoadStart`, mudança de endereço e retorno para a página anterior são tardios e não aprovam o requisito. CSP `navigate-to` e guardas JavaScript também não serão aceitos como fronteira do navegador.

**Alternativas consideradas:** atualizar JCEF/CEF apenas se uma versão compatível trouxer um ponto de controle confiável; ou manter a versão atual e desabilitar a capacidade de navegação restrita até que o bloqueio por callback ou política Chromium possa ser provado. Não afrouxar a especificação para acomodar a falta de evidência.

### Falhar de forma fechada se o runtime não puder aplicar o bloqueio

Se não houver mecanismo de bloqueio anterior à abertura, a aplicação apresentará o mecanismo JCEF como indisponível para navegação restrita e não carregará a página como se a política estivesse ativa. O smoke retornará falha explícita com o canal sem suporte comprovado.

**Alternativas consideradas:** aceitar o risco porque `file:` aponta para um caminho inexistente ou porque `data:` não usa rede; isso não satisfaz a regra de negação por padrão.

## Risks / Trade-offs

- [A versão fixada pode não expor callback para `file:`/`data:` mesmo quando o Chromium recusa a navegação internamente] → testar o efeito real para cada origem e manter a prova indisponível se não houver evidência de que o destino permaneceu fechado.
- [A atualização de JCEF/CEF pode mudar APIs e compatibilidade nativa] → alterar a dependência apenas com teste Windows real, `clean verify` e registro de versões.
- [A automação de links pode depender de ativação real do Chromium] → separar a evidência do acionamento do evento de bloqueio e falhar quando o acionamento não ocorrer.

## Migration Plan

Não há migração de dados. Implementar no módulo `browser`, executar `mvnw -B clean verify` e o smoke real no Windows 11. Se o controle exigir uma nova versão JCEF, registrar a combinação Java, JavaFX, JCEF/CEF e Chromium. O rollback remove o novo ponto de controle e preserva a prova fechada; não restaura navegação sem verificação.
