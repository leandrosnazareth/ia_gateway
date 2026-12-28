## 1. Pré-requisitos externos (bloqueio: infraestrutura)

- [ ] 1.1 Confirmar com o responsável a versão homologada do LiteLLM, o modelo Llama instalado e o endereço do servidor do Ollama. Não presumir; registrar as respostas sem endereços internos.
- [ ] 1.2 Confirmar como a porta do Ollama é protegida e que só o host do LiteLLM chega a ela.

## 2. Fixar a versão

- [ ] 2.1 Definir `LITELLM_IMAGE_TAG` com a versão homologada no ambiente de implantação e registrar a versão no change. Não usar `latest`.
- [ ] 2.2 Validar `infra/litellm/config.yaml` na versão fixada e ajustar se alguma opção mudou.

## 3. Verificar em ordem (Fase 07, aceite)

- [ ] 3.1 Subir o LiteLLM pelo `infra/compose.yaml` e conferir que ele alcança o Ollama.
- [ ] 3.2 Conferir o formato real de `GET /health?model=llama-local` e ajustar `LiteLlmClient.isHealthy()` e `LiteLlmClientTest` se for diferente.
- [ ] 3.3 Executar `LiteLlmRealGatewayIT` com `IA_GATEWAY_REAL_URL` e `IA_GATEWAY_REAL_KEY` e texto fictício.
- [ ] 3.4 Enviar uma mensagem fictícia pelo `sistema` com um colaborador autorizado e conferir a resposta e o registro de metadados.
- [ ] 3.5 Parar o Ollama e conferir que o `sistema` responde 503 e que nenhuma requisição externa sai.
- [ ] 3.6 Inspecionar os registros do LiteLLM e do `sistema` e confirmar que não há texto de mensagem nem de resposta.
- [ ] 3.7 Testar de outro host que a porta do Ollama não aceita conexão.

## 4. Registro

- [ ] 4.1 Registrar no fim do change o que foi verificado de verdade, o que segue não verificado e a versão do LiteLLM, sem endereços internos, chaves nem conteúdo.
