# Proposal

## Why

O change `conectar-llama-local-via-litellm` foi provado só com um gateway simulado. Falta confirmar que o servidor, o LiteLLM e o Ollama real funcionam juntos, e fixar a versão homologada do LiteLLM. Isso depende de infraestrutura que ainda não existe e foi adiado de propósito.

## What Changes

- Fixar no Compose a versão homologada do LiteLLM, sem `latest`, e registrar qual versão foi validada.
- Confirmar o formato real da resposta de `GET /health?model=llama-local` na versão fixada e ajustar `LiteLlmClient.isHealthy()` se for diferente.
- Executar `LiteLlmRealGatewayIT` contra o LiteLLM e o Ollama reais, com texto fictício.
- Confirmar que `turn_off_message_logging` tem efeito na versão fixada.
- Registrar como a porta do Ollama é protegida e confirmar que só o host do LiteLLM chega a ela.
- Registrar no change o que foi verificado de verdade e o que continua não verificado.

Ficam fora: novas funções, limite de carga, créditos, chat e Gemini.

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

- `inferencia-llama-local`: adiciona a exigência de verificação real do gateway e do modelo antes de declarar a integração verificada.

## Impact

- **Fase 07 do `PROMPT_MGS_AI.md`**: aceite "falha do Ollama não resulta em requisição externa" e prova real do Llama local.
- **Código**: `infra/compose.yaml`, `infra/.env.example`, possível ajuste em `LiteLlmClient.isHealthy()`, registro de evidências.
- **Dependências externas, não presumidas**: servidor do Ollama com o modelo instalado, rota de rede até ele, chave do LiteLLM, versão homologada do LiteLLM, proteção da porta do Ollama. Este change só começa quando elas existirem.
