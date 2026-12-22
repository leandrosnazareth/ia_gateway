# Proposal

## Why

A prova com Chromium/JCEF 152.0.6 não observou callbacks de negação nas tentativas de navegação `file:` e `data:`. A Fase 04 do `PROMPT_MGS_AI.md` exige restringir o navegador por esquema, host e porta; esta change precisa comprovar se a política nativa do Chromium impede esses destinos antes de abrir o conteúdo.

## What Changes

- Investigar e provar, no Chromium real, os caminhos de navegação por link, JavaScript e subframe para `file:` e `data:`.
- Implementar ou confirmar uma barreira de navegação no runtime JCEF/Chromium que negue esses esquemas antes de renderizar ou ler o destino.
- Se a versão fixada não expuser um ponto de bloqueio verificável, avaliar a menor mudança de runtime ou arquitetura que preserve a negação por padrão; não declarar cobertura com base em bloqueio tardio ou ausência de janela.
- Expandir o smoke para falhar se qualquer variante de navegação não gerar uma decisão de bloqueio observável.

## Capabilities

### New Capabilities

- `jcef-scheme-navigation-control`: controle de navegação para esquemas locais e inline antes da abertura do destino.

### Modified Capabilities

Nenhuma. O repositório ainda não tem uma especificação base em `openspec/specs/`; o delta aprovado da change anterior permanece em aberto.

## Impact

- `browser/src/main/java/br/com/mgs/ai/browser/engine/JcefBrowserEngine.java`
- `browser/src/main/java/br/com/mgs/ai/browser/BrowserProbeApplication.java`
- `browser/src/main/java/br/com/mgs/ai/browser/probe/LocalProbeServer.java`
- `browser/src/test/java/` e `browser/README.md`
- Dependência JCEF/CEF fixada em `browser/pom.xml`, somente se a investigação provar que a versão atual não oferece o callback necessário e uma versão compatível oferecer.
