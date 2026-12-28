## Context

O código da Fase 07 para o Llama local existe e passou nos testes com gateway simulado. O Ollama roda em um servidor separado que ainda não está disponível. Este change é só de verificação e fixação de versão.

## Goals / Non-Goals

**Goals:**
- Fixar e registrar a versão do LiteLLM.
- Provar o caminho completo com o Ollama real.
- Confirmar saúde, log sem conteúdo e proteção da porta.

**Non-Goals:**
- Qualquer função nova.
- Operar ou instalar o Ollama.

## Decisions

**1. Verificação em ordem.** Primeiro o Ollama sozinho, depois o LiteLLM, depois o servidor `sistema`. Cada etapa só começa se a anterior passou. Assim a causa de uma falha fica clara.

**2. `isHealthy()` segue o gateway real.** Hoje usa `healthy_endpoints` de `/health?model=llama-local`. Se a versão fixada responder diferente, ajustar o cliente e o teste `LiteLlmClientTest` juntos.

**3. Teste real separado.** `LiteLlmRealGatewayIT` usa `IA_GATEWAY_REAL_URL` e `IA_GATEWAY_REAL_KEY` do ambiente. Nada disso vai para o repositório.

**4. Evidência sem conteúdo.** O registro do change guarda versão, data, resultado e o que foi conferido. Nenhuma mensagem, resposta, endereço interno ou chave.

## Risks / Trade-offs

- [Infraestrutura atrasa] -> Este change fica parado e o `sistema` continua mostrando "Integração indisponível", que é o comportamento correto.
- [Versão do LiteLLM muda opções do `config.yaml`] -> Validar o arquivo na versão fixada antes de aceitar.

## Open Questions

- Qual versão do LiteLLM será homologada.
- Qual modelo Llama está instalado no Ollama.
- Como a porta do Ollama é protegida.
