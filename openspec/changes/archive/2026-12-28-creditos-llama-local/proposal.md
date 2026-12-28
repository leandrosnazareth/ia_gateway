# Proposal

## Why

O Llama local já responde, mas não há controle de uso: qualquer colaborador autorizado pode enviar sem limite no mês. A Fase 08 pede créditos internos com reserva antes da chamada, para que duas chamadas disputando o último crédito não gerem saldo negativo. O chat com interface (Fase 09) depende disso.

## What Changes

- Criar uma carteira de créditos do Llama local por colaborador e por mês, com cota inicial configurável. A carteira do mês é criada no primeiro uso.
- Guardar saldo disponível, reservado e consumido como números inteiros, sem decimais.
- Reservar o custo antes de chamar o gateway, depois da autorização, da validação e da vaga no controle de carga.
- Liquidar a reserva quando a chamada conclui. Liberar a reserva quando a falha prova que não houve uso. Cobrar e marcar "uso incerto" quando o resultado é incerto (tempo esgotado ou resposta inválida), sem repetir a chamada.
- Recusar com 402 e `CREDITS_EXHAUSTED` quando não há saldo, sem chamar o gateway.
- Gravar um razão de lançamentos (reserva, liquidação, liberação) por chamada, sem conteúdo, idempotente por carteira, chamada e tipo.
- Cobrar uma tarifa fixa por envio local, configurável (valor inicial fictício de 1 crédito).

Ficam fora: extrato e pedido de crédito na interface, aprovação e ajuste por administrador, cotas por grupo, carteira corporativa, tarifas versionadas, renovação além da criação mensal, reconciliação automática de uso incerto, idempotência de reenvio pelo cliente (vem com o chat) e exibição do saldo na home.

## Capabilities

### New Capabilities

- `creditos-llama-local`: carteira mensal por colaborador, reserva antes da chamada, liquidação ou liberação conforme o desfecho, razão de lançamentos e recusa por falta de saldo.

### Modified Capabilities

Nenhuma.

## Impact

- **Fase 08 do `PROMPT_MGS_AI.md`**, itens 1 e 2 em parte. Aceite: duas requisições disputando o último crédito não geram saldo negativo; repetição de liquidação e falha de rede não duplicam débito. Ficam para depois o extrato, o pedido e a aprovação (item 3) e os grupos.
- **Código**: novo pacote `credits` (entidades, repositórios, serviço), migração V4, ajuste em `LlamaInferenceService`, `InferenceException` e `LlamaInferenceController`, propriedades de créditos, testes.
- **Dependências externas**: nenhuma. Os valores de cota e tarifa são fictícios de desenvolvimento e precisam de decisão do negócio antes de produção.
- **Decisão pendente do negócio**: cobrar ou não o uso incerto. Este change propõe cobrar, para não deixar reserva presa.
