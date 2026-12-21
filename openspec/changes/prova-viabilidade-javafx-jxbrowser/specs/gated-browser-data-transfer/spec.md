# Spec Delta

## Purpose

Estabelece a garantia de que conteúdo de teste destinado a uma página externa não chega ao receptor antes de uma liberação explícita, usando um ambiente local instrumentado.

## ADDED Requirements

### Requirement: Reter conteúdo de teste até liberação explícita
O fluxo de teste SHALL impedir que conteúdo restrito alcance o receptor instrumentado até que a prova registre uma liberação explícita para aquele conteúdo.

#### Scenario: Conteúdo ainda não liberado
- **WHEN** o conteúdo de teste é preparado e o receptor local está ativo, mas a liberação não ocorreu
- **THEN** o receptor não recebe o conteúdo

#### Scenario: Conteúdo liberado
- **WHEN** o conteúdo de teste recebe uma liberação explícita
- **THEN** o receptor local pode receber esse conteúdo e contabiliza a chegada

#### Scenario: Liberação ou estado da política indisponível
- **WHEN** a prova não consegue confirmar a liberação vigente
- **THEN** o conteúdo permanece retido e o receptor não recebe os dados

### Requirement: Evidenciar transferências no receptor de teste
O ambiente de prova SHALL permitir verificar, por contagem de requisições e resultado, se algum conteúdo de teste chegou ao receptor antes da liberação.

#### Scenario: Nenhuma transferência antes da liberação
- **WHEN** o fluxo é executado sem liberar o conteúdo
- **THEN** a evidência mostra zero requisições com conteúdo no receptor

#### Scenario: Transferência após liberação
- **WHEN** o fluxo é executado após liberar o conteúdo
- **THEN** a evidência distingue a requisição autorizada das tentativas anteriores
