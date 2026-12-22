# Proposal

## Why

A prova JavaFX + JCEF confirma o bloqueio de destinos principais e redirecionamentos, mas não verifica se janelas auxiliares, subframes, downloads ou esquemas locais conseguem escapar da política. Antes de ampliar a interface do navegador, precisamos medir esses caminhos no JCEF real e negar por padrão os que não estejam cobertos.

## What Changes

- Estender a política e os callbacks JCEF para decidir sobre novas janelas, navegações em subframes e destinos finais após redirecionamentos.
- Negar downloads e esquemas locais ou externos que não façam parte da lista de destinos HTTP(S) autorizados.
- Adicionar casos de prova reproduzíveis para pop-ups, iframes, redirecionamentos, downloads e esquemas `file:` e de protocolo externo, usando apenas endpoints e dados locais fictícios.
- Registrar para cada canal se foi bloqueado, permitido ou não coberto; não declarar cobertura quando o JCEF não oferece evidência verificável.
- Atualizar o README com comandos, resultados no Windows e limitações observadas.

Fora desta mudança: clipboard, digitação/colagem, arraste, upload de arquivos, WebSockets, áudio, câmera, microfone, compartilhamento de tela, tráfego de provedores externos, políticas de servidor e suporte Ubuntu. Esses canais continuam indisponíveis ou sem aprovação de produção até uma fase própria de validação.

## Capabilities

### New Capabilities

- `jcef-navigation-channel-control`: decisão e evidência de política para janelas auxiliares, subframes, redirecionamentos, downloads e esquemas de navegação no navegador JavaFX + JCEF.

### Modified Capabilities

Nenhuma. Não há especificações base existentes em `openspec/specs/`; os requisitos desta capacidade serão definidos nesta change.

## Impact

- Adaptador JCEF e política de navegação em `browser/src/main/java/br/com/mgs/ai/browser/engine/`.
- Harness local, testes automatizados e smoke test com Chromium real em `browser/`.
- README da prova e a Fase 00 do `PROMPT_MGS_AI.md` como referência de aceite.
- Dependência do JCEF real e da sessão gráfica do Windows para validar callbacks nativos; nenhum serviço externo ou credencial será usado.
