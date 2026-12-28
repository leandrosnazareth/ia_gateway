## Context

`LlamaInferenceService.send` hoje faz: resolver colaborador, autorizar, validar, pegar vaga no `LlamaLoadControl`, chamar o gateway, registrar metadados em `inference_call_audit`. Não existe carteira nem razão. Banco: PostgreSQL em produção, H2 em desenvolvimento e teste, migrações Flyway (V1 a V3).

## Goals / Non-Goals

**Goals:**
- Reserva atômica antes da chamada, sem saldo negativo sob concorrência.
- Liquidar ou liberar em todo desfecho, sem lançamentos duplicados.
- Razão sem conteúdo.

**Non-Goals:**
- Tela de extrato, pedidos e aprovação, ajuste administrativo, grupos, carteira corporativa, tarifas versionadas, reconciliação automática, idempotência de reenvio do cliente, saldo na home.

## Decisions

**1. Inteiros e UPDATE condicional.** A carteira guarda `quota`, `consumed` e `reserved` como `BIGINT`. A reserva é uma única instrução, atômica no banco e igual em H2 e PostgreSQL:
`UPDATE credit_wallet SET reserved = reserved + :n WHERE wallet_id = :id AND quota - consumed - reserved >= :n`
Linhas afetadas igual a 1 significa sucesso; 0 significa sem saldo. Alternativa descartada: bloqueio otimista com `@Version` e repetição, que complica o código e ainda precisa de tentativas.

**2. Liquidar e liberar também são condicionais.**
`... SET reserved = reserved - :n, consumed = consumed + :n WHERE wallet_id = :id AND reserved >= :n` (liquidar) e `... SET reserved = reserved - :n WHERE ... AND reserved >= :n` (liberar). O saldo nunca fica negativo nem passa da cota.

**3. Idempotência pelo razão.** `credit_ledger` tem restrição única em (`wallet_id`, `correlation_id`, `entry_type`). A operação grava primeiro o lançamento. Se a restrição falhar, a operação já aconteceu e não mexe no saldo. Tudo na mesma transação curta. Liberar depois de liquidar é ignorado: o serviço lê os lançamentos da correlação e só libera se houver reserva sem liquidação.

**4. Carteira criada sob demanda.** `credit_wallet` tem restrição única em (`employee_id`, `wallet_type`, `period_start`). O primeiro uso tenta inserir. Se a restrição acusar corrida, relê e segue. O mês é o primeiro dia do mês no fuso do servidor, por `Clock` injetável para os testes.

**5. Lugar no fluxo.** Depois da vaga no `LlamaLoadControl` e antes do gateway, para não prender reserva enquanto a chamada espera na fila. O `try/finally` existente decide liquidar ou liberar:
- sucesso: liquidar;
- falha com `UNAVAILABLE` ou `REJECTED`: liberar;
- `TIMEOUT` ou `INVALID_RESPONSE`: liquidar com marca "uso incerto". Decisão pendente do negócio: cobrar o incerto evita reserva presa e dupla chamada; a alternativa é uma reserva pendente com reconciliação, que fica para depois.

**6. Transações curtas, nunca durante a chamada.** Reserva, liquidação e liberação são cada uma uma transação própria (`@Transactional` no serviço de créditos). O gateway é chamado fora de qualquer transação.

**7. Novo pacote `credits`.** `CreditWallet`, `CreditLedgerEntry`, repositórios com as consultas `@Modifying`, `CreditService` com `reserve`, `settle`, `release`. Propriedades `ia-gateway.credits.local-monthly-quota` (padrão 100) e `local-cost-per-send` (padrão 1), positivas. Valores fictícios.

**8. Erro novo.** Motivo `CREDITS_EXHAUSTED` em `InferenceException`, resposta 402 com a correlação. O registro em `inference_call_audit` ganha o resultado `CREDITS_EXHAUSTED`.

**9. Migração V4.** Cria `credit_wallet` e `credit_ledger`. `credit_ledger` não tem coluna de texto livre; `entry_type` aceita `RESERVE`, `SETTLE`, `RELEASE` e `reason` aceita `NORMAL` ou `UNCERTAIN`.

## Risks / Trade-offs

- [Cobrar uso incerto pode cobrar de quem não recebeu resposta] -> Marca `UNCERTAIN` no razão para revisão; a decisão final é do negócio.
- [Reserva presa se o servidor cair entre reservar e liquidar] -> Fica registrado como reserva sem liquidação; a reconciliação automática fica para depois. Registrar como limite conhecido.
- [Cota e tarifa fictícias] -> Configuráveis; precisam de decisão do negócio antes de produção.
- [Mesmo usuário cria carteira em duas corridas] -> A restrição única resolve; o teste cobre.

## Migration Plan

1. V4 só cria tabelas novas. Reversível por nova migração.
2. Sem as propriedades de crédito, valem os padrões.
3. Reverter o change remove o uso da carteira no fluxo; as tabelas ficam sem uso.

## Open Questions

- Cobrar ou não o uso incerto.
- Valor real da cota mensal e da tarifa.
- Quem pode ajustar saldo e como (próximo change).
