# Proposal

## Why

A home do colaborador já mostra se o acesso ao Llama local foi liberado, mas a integração continua indisponível: o servidor não consegue enviar uma pergunta a um modelo. O Ollama com o modelo local roda em um servidor separado, então o servidor do `ia_gateway` precisa alcançá-lo por API, passando pelo LiteLLM e pela autorização que já existe.

## What Changes

- Adicionar ao servidor um serviço Java único de inferência para o destino Llama local. Ele resolve o colaborador autenticado, confere a permissão `LLAMA_LOCAL` no servidor e só então chama o LiteLLM.
- Chamar o LiteLLM por HTTP, usando o alias estável `llama-local`. O cliente não escolhe URL, modelo nem parâmetros do gateway.
- Configurar o LiteLLM do projeto para encaminhar `llama-local` ao Ollama no servidor separado, por endereço e credencial vindos de variáveis de ambiente. Nenhum destino de nuvem é configurado para esse alias.
- Expor um endpoint autenticado e protegido por CSRF que recebe uma mensagem e devolve a resposta completa, sem streaming.
- Tratar indisponibilidade com limites de tempo, resposta de erro clara e sem repetir automaticamente chamadas de resultado incerto. Falha do Ollama nunca gera chamada a rota externa.
- Registrar metadados de cada chamada (colaborador, destino, modelo efetivo, resultado, duração, correlação), sem conteúdo de mensagens ou respostas.
- Atualizar a home para mostrar "Integração disponível" ou "Integração indisponível" conforme a saúde do gateway.
- Adicionar `infra/` com a configuração do LiteLLM e um Docker Compose com versão fixa, sem tag `latest`, sem Ollama.

Ficam fora deste incremento: chat com interface e histórico, streaming SSE, créditos e limites por grupo, fila local, agentes, anexos, análise de sensibilidade (o destino local homologado é a exceção prevista), Gemini corporativo, IAs pessoais, Keycloak real, Nginx e o provisionamento do servidor do Ollama.

## Capabilities

### New Capabilities

- `inferencia-llama-local`: envio autorizado de mensagens ao Llama local pelo LiteLLM, com falha isolada, registro sem conteúdo e estado de disponibilidade na home.

### Modified Capabilities

Nenhuma. Os requisitos de permissão e da home ainda estão em changes não arquivados; este incremento só os consome.

## Impact

- **Fases do `PROMPT_MGS_AI.md`**: Fase 07, itens 1 a 4 em parte (alias do Llama local, serviço único de inferência, timeouts e indisponibilidade, sem registro de conteúdo). Aceite: teste com provedor falso passa pelo LiteLLM e falha do Ollama não gera requisição externa. Ficam para depois: fila, limite de simultâneas, limites de tokens, Gemini.
- **Servidor**: novo pacote de inferência, cliente HTTP, propriedades de configuração, endpoint, ajuste em `PortalController` e `portal/home.html`, testes com servidor falso.
- **Infra**: novo `infra/` com `litellm/config.yaml` e Compose do LiteLLM.
- **Dependências externas, não presumidas**: servidor do Ollama com o modelo instalado, rota de rede do host do LiteLLM até ele, credencial do LiteLLM, versão homologada do LiteLLM. Testes contra o Ollama real ficam separados dos testes com provedor falso e dependem desses itens.
- **Estado de verificação**: nada disto existe hoje. Resultados com servidor falso não provam integração real.
