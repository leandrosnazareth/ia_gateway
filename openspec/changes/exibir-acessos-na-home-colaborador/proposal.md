# Proposal

## Why

A home do colaborador ainda apresenta os destinos como uma lista estática e não reflete a permissão individual persistida para o Llama local. Isso pode esconder a diferença entre falta de autorização e falta de integração, então a página precisa consultar o estado efetivo no servidor.

## What Changes

- Resolver o registro persistido do colaborador autenticado e consultar sua permissão atual para o Llama local.
- Mostrar estados distintos para acesso local negado, acesso local concedido com integração pendente e destinos sem integração disponível.
- Manter a autorização no servidor e não transformar um cartão com acesso concedido em uma rota de inferência.
- Verificar o estado da home com e sem permissão local.

Ficam fora deste incremento a conexão com Ollama, Gemini, LiteLLM ou IAs pessoais, conversas, créditos, agentes, anexos e configuração de outros destinos.

## Capabilities

### New Capabilities

- `portal-colaborador`: apresentação na home dos destinos e do estado de acesso efetivo do colaborador.

### Modified Capabilities

Nenhuma. A permissão efetiva de Llama já tem requisito próprio; este incremento a consome na home.

## Impact

- **Fases 02 e 05 do `PROMPT_MGS_AI.md`**: autorização por recurso e início do colaborador com acesso restrito.
- **Servidor**: controller e template Thymeleaf da home, repositório de colaboradores, serviço de autorização local e testes MVC.
- **Dependências**: o colaborador precisa estar provisionado no banco local. A integração com provedores e PostgreSQL não faz parte desta mudança.
