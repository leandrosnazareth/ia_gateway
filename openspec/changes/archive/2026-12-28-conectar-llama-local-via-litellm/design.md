## Context

Hoje o servidor (`sistema/`, Spring Boot 4, Java 21) já tem colaborador, permissão por destino (`LlamaAccessAuthorizationService`, destino `LLAMA_LOCAL`) e a home com estados de acesso. Não há cliente HTTP para gateway, não há `infra/` e não há registro de chamadas de inferência.

O Ollama com o modelo local roda em um servidor separado. O LiteLLM fica neste projeto. A arquitetura decidida exige um serviço Java único de inferência, LiteLLM como gateway e nenhum fallback do destino local para nuvem.

```
Colaborador --> sistema (Spring) --> LiteLLM (este projeto) --[rede interna]--> Ollama (servidor separado)
                 | autentica
                 | autoriza LLAMA_LOCAL
                 | registra metadados
```

## Goals / Non-Goals

**Goals:**
- Enviar uma mensagem do colaborador autorizado ao `llama-local` e devolver a resposta completa.
- Isolar falhas do destino local, sem rota externa e sem repetição automática.
- Mostrar disponibilidade real na home.
- Deixar a configuração do LiteLLM e do endereço do Ollama explícita, versionada e sem segredos.

**Non-Goals:**
- Chat com interface, histórico, streaming, créditos, fila, limite de simultâneas, agentes, anexos.
- Gemini corporativo, IAs pessoais, Keycloak real, Nginx.
- Instalar ou operar o Ollama no servidor separado.

## Decisions

**1. O servidor chama o LiteLLM, nunca o Ollama.** O LiteLLM concentra roteamento e métricas futuras. Alternativa descartada: chamada direta ao Ollama, mais simples hoje, mas contraria a arquitetura e obrigaria refazer a Fase 07 depois.

**2. API compatível com OpenAI do LiteLLM.** O cliente usa `POST {base}/v1/chat/completions` com `model: llama-local`, sem streaming, e `GET {base}/health/readiness` mais uma chamada leve ao modelo para saúde. Pacote novo `...sistema.inference` com:
- `LlamaInferenceService`: serviço único. Ordem: resolver colaborador, autorizar, validar mensagem, chamar o gateway, registrar metadados.
- `LiteLlmClient`: adaptador HTTP isolado atrás de interface, para que testes troquem o gateway por um servidor simulado.
- `InferenceProperties` (`@ConfigurationProperties`, prefixo `ia-gateway.inference`): `base-url`, `api-key`, `model-alias`, `connect-timeout`, `read-timeout`, `max-message-chars`, `health-ttl`.

Cliente HTTP: `RestClient` do Spring, sem dependência nova. Se a implementação concluir que precisa de outra biblioteca, isso volta ao usuário antes de instalar.

**3. Endpoint.** `POST /api/llama/mensagens`, corpo `{ "mensagem": "..." }`, resposta `{ "resposta": "...", "correlacao": "..." }`. Usa a cadeia de segurança existente: exige sessão e CSRF. O corpo aceita só `mensagem`; campos extras são rejeitados. Erros: 403 sem permissão, 400 mensagem inválida, 503 destino indisponível, 504 tempo esgotado.

**4. Sem repetição automática.** Uma chamada que expira pode já ter gerado uso no modelo. O serviço faz uma tentativa e devolve erro. Não há retry. A decisão sobre nova tentativa fica com o colaborador.

**5. Sem fallback.** `infra/litellm/config.yaml` declara `llama-local` com `model: ollama_chat/<modelo>` e `api_base: os.environ/OLLAMA_BASE_URL`, sem `fallbacks`, sem `router` alternativo e sem outro modelo. O modelo exato e a versão do LiteLLM são parâmetros a validar na implementação, contra a versão fixada. Um teste lê o arquivo e falha se houver `fallbacks` ou outro destino para o alias.

**6. Segredos e rede.** `OLLAMA_BASE_URL`, `LITELLM_MASTER_KEY` e a chave usada pelo servidor vêm de variáveis de ambiente, nunca do repositório. O Compose sobe só o LiteLLM, com imagem de versão fixa. O Ollama não tem login próprio: a proteção da porta (firewall, rede interna ou proxy com chave) é responsabilidade do servidor separado e fica registrada como dependência externa não verificada.

**7. Registro sem conteúdo.** Tabela `inference_call_audit` (migração Flyway) com colaborador, destino, modelo efetivo, resultado, duração em ms, correlação e data. Nenhum campo de texto livre. Logs usam só categoria e código HTTP. Desligar o registro de prompts no LiteLLM na configuração (`turn_off_message_logging`) e validar na versão fixada.

**8. Saúde na home.** `LlamaGatewayHealth` consulta o gateway com cache curto (`health-ttl`, padrão 30 s) e timeout baixo, para a home não travar. A home usa o resultado para a coluna de disponibilidade do Llama local. Falha da consulta vira "indisponível", nunca erro de página.

**9. Testes.** Servidor simulado (por exemplo `MockRestServiceServer` ou servidor HTTP embutido do JDK, sem dependência nova) para sucesso, erro 5xx, timeout e recusa de conexão. Testes MVC para 403, CSRF, campos extras. Teste que prova que, na falha, nenhum outro host é contatado. Teste real contra o Ollama fica em perfil separado, desligado por padrão, e depende da dependência externa.

## Risks / Trade-offs

- [Ollama real não verificado] -> Marcar como bloqueado por dependência e manter o teste real separado; não declarar integração real com base no simulado.
- [Porta do Ollama exposta sem login] -> Documentar a exigência e deixar o servidor do LiteLLM como único cliente permitido; verificação fica com a infraestrutura.
- [Versão do LiteLLM muda nomes de opções] -> Fixar a versão e validar `config.yaml` na versão escolhida antes de aceitar.
- [Resposta completa sem streaming demora com modelos grandes] -> `read-timeout` configurável; streaming entra na Fase 09.
- [Sem limite de simultâneas neste incremento] -> Aceito para uso de desenvolvimento; limite e fila ficam para o próximo change da Fase 07.

## Migration Plan

1. Migração Flyway cria `inference_call_audit`. Reversível por nova migração, sem dados de conteúdo.
2. Sem as propriedades de inferência, o servidor sobe e a home mostra "Integração indisponível" para o Llama local.
3. Reverter o change remove o endpoint e a coluna de disponibilidade; a tabela de metadados pode ficar.

## Open Questions

- Qual modelo Llama e qual versão do Ollama estão instalados no servidor separado.
- Qual versão do LiteLLM foi homologada.
- Como a porta do Ollama é protegida (firewall, rede interna ou proxy com chave).
- Tamanho máximo de mensagem e tempos limite padrão (valores iniciais propostos nas tarefas, ajustáveis por configuração).
