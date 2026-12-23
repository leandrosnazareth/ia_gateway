# Spec Delta

## Purpose

Registrar colaboradores autenticados e permitir que administradores gerenciem, com auditoria e negação por padrão, o acesso individual ao destino Llama local.

## ADDED Requirements

### Requirement: Colaborador autenticado é registrado pelo identificador OIDC
O sistema SHALL manter um registro local do colaborador autenticado, identificado pelo `sub` estável do OIDC, sem criar registros duplicados em logins posteriores.

#### Scenario: Primeiro login OIDC de colaborador
- **WHEN** uma pessoa conclui o primeiro login OIDC com `sub` válido
- **THEN** o sistema cria um registro local associado a esse `sub` e guarda os atributos de perfil disponíveis
- **AND** o registro inicia sem permissão para usar o Llama local

#### Scenario: Login posterior do mesmo colaborador
- **WHEN** uma pessoa já registrada conclui novo login com o mesmo `sub`
- **THEN** o sistema atualiza os atributos de perfil disponíveis sem duplicar a pessoa nem alterar suas permissões

### Requirement: Administrador consulta colaboradores e acesso local
O sistema SHALL permitir a um administrador consultar colaboradores registrados, pesquisar por nome ou departamento e filtrar pelo estado de acesso ao Llama local.

#### Scenario: Pesquisa e filtro de acesso
- **WHEN** um administrador pesquisa colaboradores e seleciona um filtro de acesso local
- **THEN** o sistema retorna somente registros reais que correspondem aos critérios e mostra o estado persistido da permissão

#### Scenario: Lista sem colaboradores registrados
- **WHEN** ainda não existe colaborador registrado pelo login OIDC
- **THEN** o sistema apresenta uma lista vazia explicativa e não cria pessoas de demonstração

### Requirement: Administrador concede ou revoga acesso individual ao Llama local
O sistema SHALL permitir que somente um administrador autorizado conceda ou revogue a permissão individual de um colaborador para o destino Llama local.

#### Scenario: Administrador concede permissão
- **WHEN** um administrador autorizado concede acesso local a um colaborador registrado
- **THEN** o sistema persiste a permissão concedida e a apresenta como ativa

#### Scenario: Administrador revoga permissão
- **WHEN** um administrador autorizado revoga o acesso local de um colaborador
- **THEN** o sistema persiste a revogação e a próxima decisão de autorização para esse colaborador é negada

#### Scenario: Pessoa sem papel administrativo tenta alterar permissão
- **WHEN** uma pessoa sem papel administrativo envia diretamente uma operação de concessão ou revogação
- **THEN** o servidor nega a operação e mantém a permissão sem alteração

### Requirement: Acesso ao Llama local é negado por padrão e reavaliado
O sistema SHALL autorizar o destino Llama local somente quando o colaborador autenticado possuir uma permissão individual ativa e SHALL consultar o estado efetivo em cada nova decisão de autorização.

#### Scenario: Colaborador sem concessão solicita autorização local
- **WHEN** o serviço avalia o acesso local de um colaborador sem permissão ativa
- **THEN** o serviço nega a autorização

#### Scenario: Permissão revogada antes de uma nova decisão
- **WHEN** o acesso de um colaborador é revogado e ocorre uma nova decisão de autorização
- **THEN** o serviço nega a autorização sem reutilizar um estado de permissão anterior

### Requirement: Alterações de acesso são auditadas sem conteúdo protegido
O sistema SHALL registrar cada concessão ou revogação com ator, alvo, horário UTC, justificativa e estado anterior e novo, sem registrar mensagens, credenciais, tokens ou conteúdo protegido.

#### Scenario: Concessão ou revogação registrada
- **WHEN** um administrador conclui uma alteração de acesso local
- **THEN** o sistema grava um evento de auditoria associado à mesma alteração, incluindo responsável, colaborador, horário, justificativa e diferença

#### Scenario: Tentativa negada não altera nem audita uma concessão concluída
- **WHEN** uma operação administrativa é recusada por falta de autorização
- **THEN** a permissão permanece inalterada e nenhum evento é apresentado como alteração concluída
