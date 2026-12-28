# Spec Delta

## Purpose

Apresentar ao colaborador os destinos configurados e o estado efetivo de autorização conhecido pelo servidor, distinguindo permissão de disponibilidade de integração.

## ADDED Requirements

### Requirement: Home apresenta o estado efetivo do acesso a destinos
O sistema SHALL montar os estados dos destinos da home a partir da identidade autenticada e das permissões persistidas no servidor, sem apresentar destinos sem integração como utilizáveis.

#### Scenario: Colaborador não possui permissão para o Llama local
- **WHEN** um colaborador autenticado abre a home sem uma permissão ativa para o Llama local
- **THEN** a página identifica que o acesso ao Llama não foi liberado
- **AND** não oferece uma ação para iniciar inferência local

#### Scenario: Colaborador possui permissão para o Llama local, mas a integração não existe
- **WHEN** um colaborador com permissão ativa abre a home enquanto a integração do Llama não está disponível
- **THEN** a página distingue acesso autorizado de integração indisponível
- **AND** não apresenta o destino como pronto para uso

#### Scenario: Registro local do colaborador não é encontrado
- **WHEN** o servidor não encontra o registro persistido da identidade autenticada
- **THEN** a home nega por padrão o estado de acesso ao Llama
- **AND** não revela ou presume uma permissão local

#### Scenario: Outros destinos ainda não têm autorização ou integração conectadas
- **WHEN** a home apresenta destinos sem serviço e política de autorização integrados
- **THEN** identifica a integração como indisponível
- **AND** não afirma que o destino está autorizado ou utilizável

