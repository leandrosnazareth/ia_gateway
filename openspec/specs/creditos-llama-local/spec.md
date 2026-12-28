# creditos-llama-local Specification

## Purpose

TBD - created by archiving change creditos-llama-local. Update Purpose after archive.

## Requirements

### Requirement: Carteira mensal do Llama local por colaborador
O servidor SHALL manter uma carteira de créditos do Llama local por colaborador e por mês, com cota inicial vinda da configuração, e MUST criá-la no primeiro uso do mês. Saldo disponível, reservado e consumido MUST ser números inteiros. O saldo disponível é a cota menos o consumido e o reservado.

#### Scenario: Primeiro uso do mês
- **WHEN** um colaborador autorizado envia a primeira mensagem do mês
- **THEN** o servidor cria a carteira do mês com a cota configurada e segue com a reserva

#### Scenario: Dois primeiros usos ao mesmo tempo
- **WHEN** duas chamadas do mesmo colaborador tentam criar a carteira do mês ao mesmo tempo
- **THEN** existe uma só carteira para o colaborador e o mês

#### Scenario: Mudança de mês
- **WHEN** a primeira chamada de um novo mês chega
- **THEN** o servidor usa uma carteira nova com a cota cheia e não mexe na do mês anterior

### Requirement: Reserva antes da chamada
O servidor SHALL reservar o custo do envio na carteira depois da autorização, da validação e da vaga no controle de carga, e antes de chamar o gateway. A reserva MUST ser uma operação atômica que só acontece se houver saldo disponível.

#### Scenario: Saldo suficiente
- **WHEN** o saldo disponível cobre o custo do envio
- **THEN** o valor passa de disponível para reservado e a chamada segue ao gateway

#### Scenario: Saldo insuficiente
- **WHEN** o saldo disponível é menor que o custo
- **THEN** o servidor responde 402 com `CREDITS_EXHAUSTED` e o gateway não é chamado

#### Scenario: Disputa pelo último crédito
- **WHEN** duas chamadas simultâneas disputam o último crédito disponível
- **THEN** só uma reserva tem sucesso, a outra é recusada e o saldo nunca fica negativo

#### Scenario: Recusa antes da reserva
- **WHEN** a chamada é negada, inválida ou recusada por carga
- **THEN** nenhuma reserva é criada

### Requirement: Liquidação, liberação e uso incerto
O servidor SHALL liquidar a reserva quando a chamada conclui com sucesso, liberá-la quando a falha prova que não houve uso, e liquidá-la marcando "uso incerto" quando o resultado é incerto. O servidor MUST NOT repetir a chamada para resolver a incerteza.

#### Scenario: Chamada concluída
- **WHEN** o gateway devolve a resposta
- **THEN** a reserva vira consumo e o reservado volta ao valor anterior

#### Scenario: Falha sem uso
- **WHEN** o gateway recusa a conexão, devolve erro de servidor ou rejeita a requisição
- **THEN** a reserva é liberada, o consumo não muda e o saldo disponível volta ao valor anterior

#### Scenario: Resultado incerto
- **WHEN** a chamada termina por tempo esgotado ou resposta inválida
- **THEN** a reserva é liquidada, o lançamento é marcado "uso incerto" e nenhuma nova chamada é feita

### Requirement: Razão de lançamentos idempotente e sem conteúdo
O servidor SHALL gravar no razão um lançamento por reserva, liquidação e liberação de cada chamada, com carteira, correlação, tipo, valor e hora, e MUST NOT gravar texto de mensagem ou resposta. Repetir a mesma operação para a mesma chamada MUST NOT alterar o saldo de novo.

#### Scenario: Liquidação repetida
- **WHEN** a liquidação da mesma chamada é pedida duas vezes
- **THEN** o saldo muda uma vez e existe um só lançamento de liquidação

#### Scenario: Liberação depois de liquidação
- **WHEN** uma liberação é pedida para uma chamada já liquidada
- **THEN** o saldo não muda e o pedido é ignorado

#### Scenario: Razão sem conteúdo
- **WHEN** os lançamentos de uma chamada são lidos
- **THEN** contêm só identificadores, tipo, valor e hora

### Requirement: Tarifa fixa configurável
O servidor SHALL cobrar uma tarifa fixa por envio local, definida na configuração do servidor. O cliente MUST NOT conseguir alterar o custo ou a cota.

#### Scenario: Tarifa configurada
- **WHEN** a tarifa é 1 crédito e uma chamada conclui
- **THEN** o consumo da carteira aumenta em 1

#### Scenario: Cliente tenta mudar o custo
- **WHEN** a requisição traz um campo de custo, cota ou saldo
- **THEN** o servidor rejeita a requisição e não reserva nada
