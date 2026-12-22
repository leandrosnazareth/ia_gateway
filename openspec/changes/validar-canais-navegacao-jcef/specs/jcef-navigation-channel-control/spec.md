# Spec Delta

## Purpose

Define como a prova JavaFX + JCEF trata caminhos de navegação que podem abrir conteúdo fora da página principal, criar janelas ou gravar arquivos. Os resultados devem ser observáveis e não podem ser confundidos com cobertura de canais ainda não testados.

## ADDED Requirements

### Requirement: Aplicar a política de origem a frames e redirecionamentos
A prova SHALL aplicar a lista de origens HTTP(S) permitidas a navegações principais, subframes e cada destino alcançado por redirecionamento, negando por padrão qualquer origem fora da lista.

#### Scenario: Subframe para origem permitida
- **WHEN** a página de teste navega um subframe para uma origem HTTP(S) permitida
- **THEN** o conteúdo permitido pode ser exibido no subframe

#### Scenario: Subframe ou redirecionamento para origem negada
- **WHEN** um subframe ou redirecionamento tenta alcançar uma origem que não está na lista permitida
- **THEN** a navegação é bloqueada antes de exibir conteúdo dessa origem

### Requirement: Negar criação de janelas auxiliares
A prova SHALL negar a criação de janelas auxiliares solicitadas pelo conteúdo web até que uma política específica para esse comportamento seja definida e validada.

#### Scenario: Página solicita pop-up
- **WHEN** o conteúdo da página solicita abrir uma nova janela ou pop-up
- **THEN** nenhuma janela de navegador auxiliar é criada e a tentativa é identificável no resultado da prova

### Requirement: Negar downloads
A prova SHALL negar downloads iniciados pelo conteúdo web e SHALL evitar criar ou salvar arquivos como resultado de uma tentativa negada.

#### Scenario: Conteúdo inicia download
- **WHEN** a página de teste inicia um download
- **THEN** o download é negado, nenhum arquivo é gravado e o resultado da tentativa pode ser verificado

### Requirement: Negar esquemas fora de HTTP e HTTPS
A prova SHALL negar navegações para esquemas locais, inline ou de protocolo externo, incluindo `file:`, `data:` e esquemas de aplicação, sem iniciar o recurso de destino.

#### Scenario: Navegação usa esquema não permitido
- **WHEN** uma navegação principal, subframe ou redirecionamento solicita um esquema diferente de HTTP ou HTTPS
- **THEN** o destino não é aberto e a tentativa é identificada como negada

#### Scenario: Conteúdo tenta abrir protocolo externo
- **WHEN** a página solicita um protocolo que poderia iniciar uma aplicação do sistema operacional
- **THEN** a aplicação externa não é iniciada e a navegação é negada
