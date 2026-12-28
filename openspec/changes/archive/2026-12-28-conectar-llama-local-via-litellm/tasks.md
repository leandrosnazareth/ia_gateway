## 1. Infraestrutura do gateway (Fase 07, itens 1 e 4)

- [x] 1.1 Criar `infra/litellm/config.yaml` com o alias `llama-local` apontando a `OLLAMA_BASE_URL` por variável de ambiente, sem `fallbacks` e sem outro destino, com o registro de mensagens desligado.
- [x] 1.2 Criar `infra/compose.yaml` com o serviço LiteLLM, chave mestra por variável de ambiente, sem Ollama e sem `latest`. A tag da imagem é a variável obrigatória `LITELLM_IMAGE_TAG`. Fixar a versão homologada foi movido para o change `validar-llama-local-real`.
- [x] 1.3 Criar `infra/.env.example` só com nomes de variáveis e valores fictícios, e adicionar o `.env` real ao `.gitignore`.

## 2. Configuração e cliente HTTP (Fase 07, itens 2 e 3)

- [x] 2.1 Criar `InferenceProperties` com `base-url`, `api-key`, `model-alias`, tempos limite, `max-message-chars` e `health-ttl`, com valores iniciais seguros e sem segredos no repositório.
- [x] 2.2 Criar a interface do gateway e `LiteLlmClient` com `RestClient`, enviando só o alias configurado e sem streaming.
- [x] 2.3 Mapear falhas do gateway (recusa, 5xx, timeout) para categorias de erro sem repetir a chamada e sem copiar corpo de erro para o log.

## 3. Serviço único de inferência (Fase 07, item 2)

- [x] 3.1 Criar `LlamaInferenceService` com a ordem: resolver colaborador, autorizar `LLAMA_LOCAL`, validar mensagem, chamar o gateway, registrar metadados.
- [x] 3.2 Criar a migração Flyway e a entidade `inference_call_audit`, sem campo de texto livre, e o repositório.
- [x] 3.3 Registrar correlação por chamada e devolvê-la na resposta.

## 4. Endpoint (Fase 05 e 07)

- [x] 4.1 Criar `POST /api/llama/mensagens` com corpo restrito a `mensagem`, rejeitando campos extras, com respostas 400, 403, 503 e 504.
- [x] 4.2 Confirmar que o endpoint exige sessão e CSRF na cadeia de segurança existente, sem abrir exceção em `PortalSecurityConfig`.

## 5. Disponibilidade na home

- [x] 5.1 Criar `LlamaGatewayHealth` com cache curto e tempo limite baixo, que nunca lança erro para a página.
- [x] 5.2 Ajustar `PortalController` e `portal/home.html` para mostrar "Integração disponível" ou "Integração indisponível" do Llama local, mantendo os outros destinos como estão e o estado de acesso separado.

## 6. Testes e evidências (aceite da Fase 07)

- [x] 6.1 Testes de unidade do serviço com gateway simulado: sucesso, sem permissão, colaborador não provisionado, mensagem vazia e longa.
- [x] 6.2 Testes do cliente com servidor simulado: 5xx, timeout, recusa de conexão, sem repetição e sem contato com outro host.
- [x] 6.3 Testes MVC: 403 sem permissão, rejeição sem CSRF, rejeição de campos extras e cenários da home com e sem saúde.
- [x] 6.4 Teste que lê `infra/litellm/config.yaml` e falha se houver `fallbacks` ou outro destino para `llama-local`.
- [x] 6.5 Teste que confirma que logs e registros não contêm o texto da mensagem nem da resposta.
- [x] 6.6 Escrever o teste real contra o Ollama em perfil separado, desligado por padrão (`LiteLlmRealGatewayIT`). Executá-lo com o servidor real foi movido para o change `validar-llama-local-real`.
- [x] 6.7 Registrar no fim do change o que foi implementado, o que foi só simulado e o que está bloqueado por dependência externa.

## Registro de evidências

- **Implementado e compilado** (`mvnw -DskipTests compile` e `test-compile` sem erro): `infra/`, pacote `inference`, migração `V2`, endpoint, ajuste da home.
- **Testes executados pelo usuário em 2026-12-28, todos passaram** (resultado informado por ele): `LiteLlmClientTest`, `LlamaGatewayHealthTest`, `LiteLlmConfigTest`, `LlamaInferenceMvcTests`. Todos usam gateway simulado com dados fictícios e não provam integração real.
- **Não verificado**: formato da resposta de `GET /health?model=llama-local` na versão do LiteLLM que será fixada; a checagem usa `healthy_endpoints` e deve ser validada.
- **Adiado para `validar-llama-local-real`, por dependência externa**: versão homologada do LiteLLM, servidor do Ollama, modelo, rota de rede, chave e proteção da porta, e a execução de `LiteLlmRealGatewayIT` (desligado sem `IA_GATEWAY_REAL_URL`).
