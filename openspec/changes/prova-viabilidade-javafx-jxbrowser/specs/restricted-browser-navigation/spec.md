# Spec Delta

## Purpose

Define navegação desktop restrita para o ia_gateway, começando com uma prova local que demonstra carregamento controlado e decisão de acesso antes de evoluir para o navegador completo.

## ADDED Requirements

### Requirement: Exibir conteúdo web dentro da janela desktop
O cliente desktop SHALL exibir uma página interna de teste dentro da própria janela do ia_gateway e SHALL apresentar falha de inicialização de forma visível quando o mecanismo de navegação não puder iniciar.

#### Scenario: Página interna de teste é carregada
- **WHEN** a aplicação desktop de prova inicia com o mecanismo de navegação disponível
- **THEN** a página interna controlada é exibida dentro da janela desktop

#### Scenario: Mecanismo de navegação indisponível
- **WHEN** o mecanismo JCEF não inicia por falha de inicialização ou indisponibilidade de dependência nativa
- **THEN** a prova informa que o navegador real não está disponível e não declara a validação como concluída

### Requirement: Permitir ou negar destinos de navegação por política
A navegação SHALL avaliar o destino solicitado contra uma política explícita de teste e SHALL negar destinos que não estejam autorizados.

#### Scenario: Destino autorizado
- **WHEN** o usuário solicita um destino incluído na lista permitida da prova
- **THEN** o conteúdo desse destino é carregado na janela do navegador

#### Scenario: Destino não autorizado
- **WHEN** o usuário solicita um destino ausente da lista permitida
- **THEN** a navegação é bloqueada e a página externa não é carregada

#### Scenario: Redirecionamento para destino não autorizado
- **WHEN** um destino permitido redireciona para um destino não autorizado
- **THEN** a navegação final é bloqueada antes de exibir o destino não autorizado
