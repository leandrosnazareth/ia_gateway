## Context

O fluxo atual é `LlamaInferenceService.send`: resolver colaborador, autorizar, validar, chamar o gateway uma vez, registrar. Não há controle de carga. O Ollama roda em um servidor separado de capacidade ainda desconhecida.

## Goals / Non-Goals

**Goals:**
- Proteger o Ollama de excesso de chamadas.
- Dar resposta rápida e clara quando estiver cheio.
- Limitar o tamanho da resposta por chamada.

**Non-Goals:**
- Limites por grupo ou por período, créditos, streaming, cancelamento, painel de métricas.

## Decisions

**1. Controle em memória, no próprio servidor.** Um componente `LlamaLoadControl` usa dois semáforos justos: um global e um por colaborador (mapa com limpeza das entradas ociosas). Alternativa descartada: fila externa ou banco, que é exagero para um único servidor. Limite: com mais de um servidor `sistema`, cada um limita sozinho. Isso é aceito agora e registrado como limite conhecido.

**2. Fila limitada.** Um contador atômico de esperando. Se `esperando >= queue-size`, recusa na hora. Senão espera até `queue-wait` em `tryAcquire`. Esgotou, recusa. A ordem de aquisição é global primeiro e por colaborador depois, para um colaborador acima do limite não prender vagas globais.

**3. Liberação garantida.** `try/finally` libera os dois semáforos em qualquer desfecho, inclusive erro e tempo esgotado.

**4. Erro de carga.** Novo motivo `BUSY` em `InferenceException`. O controlador responde 429 com `Retry-After` curto e corpo `{"erro":"BUSY","correlacao":...}`. Sem repetição automática.

**5. Teto de tokens.** `InferenceProperties.maxResponseTokens` (padrão inicial 1024) enviado como `max_tokens` por `LiteLlmClient`. O corpo do endpoint continua aceitando só `mensagem`, então o cliente não altera o teto.

**6. Registro.** Migração V3 adiciona `queue_wait_ms BIGINT NOT NULL DEFAULT 0` a `inference_call_audit`. Resultado `BUSY` é gravado também.

**7. Valores iniciais configuráveis.** `max-concurrent` 2, `max-concurrent-per-employee` 1, `queue-size` 10, `queue-wait` 10s. São chutes de desenvolvimento. Os valores reais dependem da capacidade do Ollama e ficam para a verificação real.

## Risks / Trade-offs

- [Limite por servidor, não por cluster] -> Aceito com um único servidor. Registrar no change.
- [Valores iniciais sem base de medida] -> Configuráveis; ajustar depois do teste real.
- [Memória do mapa por colaborador cresce] -> Remover a entrada quando o semáforo volta ao máximo.
- [Espera longa trava a requisição HTTP] -> `queue-wait` curto e limite de fila.

## Migration Plan

1. Migração V3 só adiciona coluna com valor padrão. Reversível por nova migração.
2. Sem as novas propriedades, valem os padrões acima.
3. Reverter o change remove o controle e deixa a coluna sem uso.

## Open Questions

- Capacidade real do Ollama, que define os limites finais.
- Se o limite por colaborador deve ser 1 ou mais.
