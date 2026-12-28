# Proposal

## Why

O servidor aceita hoje qualquer número de chamadas ao Llama local ao mesmo tempo e não limita o tamanho da resposta. O Ollama é um servidor separado e pequeno, então muitas chamadas juntas podem travá-lo para todos. A Fase 07 pede limite de simultâneas, fila local e limites de tokens antes de abrir o chat.

## What Changes

- Limitar chamadas simultâneas ao Llama local no servidor, com um limite global e um limite por colaborador.
- Colocar o excedente em uma fila local com tamanho máximo e tempo máximo de espera. Fila cheia ou espera esgotada devolve erro claro de carga ("ocupado"), sem chamar o gateway.
- Limitar os tokens de resposta por chamada, definido pelo servidor, nunca pelo cliente.
- Registrar o tempo de espera na fila junto dos metadados da chamada, sem conteúdo.
- Manter a regra existente: sem repetição automática e sem rota externa.

Ficam fora: limites de tokens por grupo e por período (dependem de grupos e créditos, Fase 08), streaming, cancelamento pelo colaborador, métricas em painel, Gemini, chat com interface.

## Capabilities

### New Capabilities

- `controle-carga-llama-local`: limite de simultâneas, fila local limitada e teto de tokens por chamada para o Llama local.

### Modified Capabilities

Nenhuma.

## Impact

- **Fase 07 do `PROMPT_MGS_AI.md`, item 3**: parte de limite de simultâneas, fila, fila cheia e limite de tokens individuais por chamada. Os limites por grupo ficam para a Fase 08.
- **Código**: `LlamaInferenceService`, `InferenceProperties`, novo componente de controle de carga, migração V3 com a coluna de espera, `LlamaInferenceController` (resposta 429), `LiteLlmClient` (envio do teto de tokens).
- **Dependências externas**: nenhuma para os testes com gateway simulado. Os valores finais de limite dependem da capacidade do servidor do Ollama, ainda não conhecida.
