# Spec Delta

## Purpose

Define o bloqueio verific�vel de navega��es para arquivos locais e documentos inline antes que o Chromium leia, renderize ou execute o destino.

## ADDED Requirements

### Requirement: Bloquear esquemas locais e inline antes de abrir o destino

A prova SHALL negar navega��es para `file:` e `data:` antes de ler, renderizar ou executar o recurso solicitado. A decis�o SHALL valer para navega��o principal, subframe, link e navega��o iniciada por script. A tentativa negada SHALL ser identific�vel sem registrar o conte�do do destino.

#### Scenario: Navega��o principal por script para esquema negado

- **WHEN** o conte�do da p�gina tenta navegar a janela principal para uma URL `file:` ou `data:` por JavaScript
- **THEN** o destino n�o � lido, renderizado nem executado e a tentativa � registrada como negada

#### Scenario: Link para esquema negado

- **WHEN** o usu�rio ou a p�gina ativa um link `file:` ou `data:`
- **THEN** a navega��o � negada antes de abrir o destino e a tentativa � identific�vel

#### Scenario: Subframe solicita esquema negado

- **WHEN** um subframe tenta carregar uma URL `file:` ou `data:`
- **THEN** o recurso n�o � lido, renderizado nem executado e a tentativa � identificada como negada

#### Scenario: Canal n�o pode ser bloqueado pelo runtime

- **WHEN** o runtime n�o oferece um ponto de decis�o que permita negar um desses esquemas antes de abrir o destino
- **THEN** a prova n�o declara o canal aprovado nem disponibiliza navega��o web como se a pol�tica estivesse aplicada
