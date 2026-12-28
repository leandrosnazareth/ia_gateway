## 1. Banco e entidades (Fase 08, itens 1 e 2)

- [x] 1.1 Criar a migração `V4__create_credit_wallet_and_ledger.sql` com `credit_wallet` (cota, consumido, reservado, restrição única por colaborador, tipo e início do período) e `credit_ledger` (carteira, correlação, tipo, valor, motivo, hora, restrição única por carteira, correlação e tipo), sem coluna de texto livre.
- [x] 1.2 Criar as entidades `CreditWallet` e `CreditLedgerEntry` e seus repositórios, com as atualizações condicionais `@Modifying` de reservar, liquidar e liberar.

## 2. Configuração

- [x] 2.1 Criar `CreditProperties` (`ia-gateway.credits.local-monthly-quota` 100 e `local-cost-per-send` 1), com validação de valores positivos, e registrá-la na configuração.
- [x] 2.2 Garantir que um `Clock` esteja disponível para o mês corrente e possa ser trocado nos testes.

## 3. Serviço de créditos

- [x] 3.1 Criar `CreditService.reserve` com criação da carteira do mês sob demanda, tolerante a corrida, e reserva atômica que falha sem saldo.
- [x] 3.2 Criar `CreditService.settle` e `CreditService.release`, idempotentes pelo razão, com liberação ignorada depois de liquidação.
- [x] 3.3 Marcar o motivo `UNCERTAIN` ao liquidar uso incerto.

## 4. Integração no fluxo de inferência

- [x] 4.1 Chamar `reserve` em `LlamaInferenceService` depois da vaga de carga e antes do gateway, e recusar com `CREDITS_EXHAUSTED` quando não houver saldo, sem chamar o gateway.
- [x] 4.2 Liquidar no sucesso, liberar em `UNAVAILABLE` e `REJECTED`, e liquidar como incerto em `TIMEOUT` e `INVALID_RESPONSE`, sempre fora de transação aberta e com a vaga de carga liberada no fim.
- [x] 4.3 Adicionar o motivo `CREDITS_EXHAUSTED` a `InferenceException`, responder 402 em `LlamaInferenceController` e gravar o resultado em `inference_call_audit`.
- [x] 4.4 Manter o corpo do endpoint restrito a `mensagem`, rejeitando campos de custo, cota ou saldo.

## 5. Testes e evidências (aceite da Fase 08)

- [x] 5.1 Teste do `CreditService`: criação da carteira, reserva com e sem saldo, liquidação, liberação e mudança de mês com `Clock` fixo.
- [x] 5.2 Teste de concorrência: várias chamadas disputando o último crédito, só uma reserva passa e o saldo nunca fica negativo.
- [x] 5.3 Teste de idempotência: liquidar duas vezes, liberar depois de liquidar e liberar duas vezes não mudam o saldo de novo.
- [x] 5.4 Teste MVC com gateway simulado: sucesso consome o custo, falha sem uso libera, tempo esgotado liquida como incerto, sem saldo responde 402 sem chamar o gateway, e campos de custo são rejeitados.
- [x] 5.5 Teste de que o razão e os registros não contêm texto de mensagem nem de resposta.
- [x] 5.6 Registrar no fim do change o que foi simulado, os valores fictícios de cota e tarifa, a decisão pendente sobre uso incerto e o limite de reserva presa. Não rodar os testes sem pedido do usuário.

## Registro de evidências

- **Implementado e compilado** (`mvnw -DskipTests test-compile` sem erro): migração `V4`, pacote `credits` (carteira, razão, serviço, propriedades), integração em `LlamaInferenceService`, resposta 402 em `LlamaInferenceController`.
- **Testes escritos, ainda não executados** (execução não foi solicitada): `CreditServiceTest` (inclui disputa concorrente e mudança de mês) e `LlamaInferenceCreditsMvcTests`. Usam gateway simulado.
- **Decisão tomada**: uso incerto (tempo esgotado e resposta inválida) é cobrado e marcado `UNCERTAIN`, como proposto. Falhas sem uso (`UNAVAILABLE` e `REJECTED`) devolvem o crédito.
- **Valores fictícios**: cota mensal 100 e tarifa 1. Precisam de decisão do negócio.
- **Limites conhecidos**: se o servidor cair entre reservar e fechar, a reserva fica presa até existir reconciliação. Extrato, pedido, aprovação, grupos e idempotência de reenvio do cliente ficam fora.
