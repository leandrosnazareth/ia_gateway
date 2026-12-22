# Proposal

## Why

A prova atual do JCEF ainda não mede se conteúdo da página pode sair por interação, arquivos ou canais de rede em segundo plano, nem se recursos de mídia são solicitados. Esses caminhos precisam de evidência local e reproduzível antes de serem habilitados no navegador corporativo.

## What Changes

- Estender o harness local com casos sintéticos para digitação, clipboard, arraste, seleção de arquivo/upload, requisições em segundo plano e WebSocket.
- Verificar solicitações de áudio, câmera e captura de tela; documentar o resultado observável de cada permissão no JCEF real.
- Registrar para cada canal o comportamento observado e o estado: controlado, bloqueado ou sem evidência; canais sem controle comprovado permanecem indisponíveis.
- Registrar o bypass WebSocket já observado no JCEF 152 como canal não suportado e impedir que a prova seja considerada aprovada para produção enquanto não houver controle verificável.
- Manter todos os destinos em loopback, usar conteúdo fictício e não registrar valores digitados, conteúdo do clipboard ou bytes de arquivos.
- Atualizar testes, smoke test e README com evidência do Windows/JCEF e pendências de plataforma.

## Capabilities

### New Capabilities

- `jcef-sensitive-channel-control`: controle e evidência de canais de entrada, transferência e comunicação em segundo plano no navegador JCEF.

### Modified Capabilities

Nenhuma. O projeto ainda não possui especificações base em `openspec/specs/`.

## Impact

- Fase 00, item 3, e critérios da Fase 04 em `PROMPT_MGS_AI.md`.
- Harness e adaptador em `browser/src/main/java/br/com/mgs/ai/browser/`, além dos testes e `browser/README.md`.
- JCEF/CEF 152 incluído na prova; validação real depende de execução gráfica Windows. Ubuntu segue pendente. Não requer credenciais, serviços externos nem tráfego de provedores.
