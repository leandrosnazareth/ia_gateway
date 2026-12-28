## 1. Configuração (Fase 07, item 3)

- [x] 1.1 Adicionar a `InferenceProperties` os campos `maxConcurrent` (2), `maxConcurrentPerEmployee` (1), `queueSize` (10), `queueWait` (10s) e `maxResponseTokens` (1024), com validação de valores positivos.
- [x] 1.2 Atualizar os testes existentes que constroem `InferenceProperties` para o novo construtor.

## 2. Controle de carga

- [x] 2.1 Criar `LlamaLoadControl` com semáforo global justo, semáforo por colaborador e contador de espera, devolvendo uma permissão com o tempo esperado.
- [x] 2.2 Recusar de imediato quando a fila está cheia e após `queueWait` quando a espera esgota.
- [x] 2.3 Liberar as duas vagas em `try/finally` e remover do mapa as entradas por colaborador ociosas.

## 3. Serviço e endpoint

- [x] 3.1 Integrar o controle em `LlamaInferenceService`, depois da autorização e da validação, e antes de chamar o gateway.
- [x] 3.2 Adicionar o motivo `BUSY` a `InferenceException` e responder 429 com `Retry-After` no controlador, sem chamar o gateway.
- [x] 3.3 Enviar `max_tokens` com `maxResponseTokens` em `LiteLlmClient`. Manter o corpo do endpoint restrito a `mensagem`.

## 4. Registro

- [x] 4.1 Criar a migração `V3__add_queue_wait_to_inference_call_audit.sql` com `queue_wait_ms BIGINT NOT NULL DEFAULT 0`.
- [x] 4.2 Gravar o tempo de espera e o resultado `BUSY` em `InferenceCallAudit`, sem conteúdo.

## 5. Testes e evidências

- [x] 5.1 Teste de `LlamaLoadControl`: dentro do limite, limite por colaborador, limite global, fila cheia, espera esgotada e liberação após erro.
- [x] 5.2 Teste de duas chamadas simultâneas disputando a última vaga, com gateway simulado lento, e conferir que só uma passa por vez.
- [x] 5.3 Teste MVC: 429 com `Retry-After`, gateway não chamado quando ocupado, rejeição de campo de limite de tokens.
- [x] 5.4 Teste que `LiteLlmClient` envia `max_tokens` com o valor configurado.
- [x] 5.5 Teste que o registro tem o tempo de espera e nenhum texto de mensagem ou resposta.
- [x] 5.6 Registrar no fim do change o que foi simulado, os valores iniciais sem medida real e o limite por servidor. Não rodar os testes sem pedido do usuário.

## Registro de evidências

- **Implementado e compilado** (`mvnw -DskipTests test-compile` sem erro): `LlamaLoadControl`, propriedades de carga, motivo `BUSY` com resposta 429 e `Retry-After`, `max_tokens` enviado ao gateway, migração `V3` e coluna `queue_wait_ms`.
- **Testes escritos, ainda não executados** (execução não foi solicitada): `LlamaLoadControlTest`, `LlamaInferenceBusyMvcTests`, e os ajustes em `LiteLlmClientTest` e `LlamaInferenceMvcTests`. Todos usam gateway simulado.
- **Valores iniciais sem medida real**: 2 simultâneas no total, 1 por colaborador, fila de 10, espera de 10 s, 1024 tokens. Dependem da capacidade do Ollama.
- **Limite conhecido**: o controle é em memória. Com mais de um servidor `sistema`, cada um limita sozinho.
- **Fora deste change**: limites de tokens por grupo e por período (Fase 08).
