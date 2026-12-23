# Spec Delta

## Purpose

O portal web oferece ao colaborador e à administração páginas coerentes com os fluxos do MGS AI, com navegação compartilhada e apresentação clara do estado dos dados e das permissões.

## ADDED Requirements

### Requirement: Portal apresenta áreas de colaborador e administração
O sistema SHALL apresentar uma área inicial do colaborador e uma visão geral administrativa, seguindo a organização visual e os fluxos equivalentes do protótipo ia_gateway v6.

#### Scenario: Colaborador acessa sua área inicial
- **WHEN** um colaborador autenticado e autorizado abre o portal
- **THEN** o sistema apresenta a área inicial do colaborador com os recursos disponíveis para sua identidade e permissões

#### Scenario: Administrador acessa a visão geral
- **WHEN** um administrador autenticado e autorizado abre a área administrativa
- **THEN** o sistema apresenta a visão geral administrativa dentro do conteúdo web do navegador
- **AND** a página não duplica a barra ou a moldura do navegador desktop

### Requirement: Portal compartilha navegação e identidade visual
As páginas do portal SHALL reutilizar uma estrutura de navegação e identidade visual coerente com o MGS UI 1.0, adaptada aos fluxos e rótulos do protótipo ia_gateway v6.

#### Scenario: Navegação mantém o contexto da área atual
- **WHEN** o usuário abre uma página de colaborador ou de administração
- **THEN** o portal identifica a área e a página atual na navegação compartilhada
- **AND** oferece somente destinos compatíveis com as permissões efetivas do usuário

### Requirement: Portal informa o estado real dos dados
O sistema SHALL distinguir dados reais, indisponíveis e ainda não integrados, sem apresentar dados ou ações simulados do protótipo como estado de produção.

#### Scenario: Fonte de dados indisponível
- **WHEN** uma página não consegue obter os dados necessários de uma fonte configurada
- **THEN** a página informa que os dados estão indisponíveis e não exibe valores de demonstração como se fossem reais

#### Scenario: Recurso ainda não integrado
- **WHEN** o usuário abre uma seção cujo serviço ainda não está integrado
- **THEN** o sistema informa que o recurso está indisponível e identifica a dependência de integração quando conhecida

### Requirement: Área administrativa exige autorização no servidor
O sistema SHALL verificar no servidor a autenticação e a autorização administrativa em cada requisição protegida, sem confiar em controles de interface ou troca de perfil demonstrativa.

#### Scenario: Usuário sem autorização solicita rota administrativa
- **WHEN** um usuário não autorizado solicita diretamente uma rota administrativa
- **THEN** o servidor nega o acesso e não retorna conteúdo protegido

#### Scenario: Identidade não autenticada solicita rota protegida
- **WHEN** uma requisição sem identidade autenticada solicita uma rota protegida
- **THEN** o servidor não concede acesso ao conteúdo nem às operações da rota
