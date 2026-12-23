# Proposal

## Why

O servidor ainda não oferece páginas para o colaborador nem para a administração, embora o protótipo v6 já defina os fluxos e a organização esperados. Esta mudança inicia a conversão fiel do protótipo em páginas Thymeleaf integradas ao sistema, com os componentes do MGS UI e sem tratar os dados simulados como dados de produção.

## What Changes

- Criar uma estrutura visual compartilhada para o portal, baseada no MGS UI 1.0 e nos padrões de navegação e conteúdo do protótipo v6.
- Criar a página inicial do colaborador e a visão geral administrativa, seguindo seus fluxos e hierarquia visual do protótipo.
- Definir respostas explícitas para dados indisponíveis e proteger as rotas administrativas no servidor; a demonstração de troca de perfil não será fonte de autenticação ou autorização.
- Preparar as páginas para evolução incremental dos módulos existentes no protótipo: colaboradores, IAs externas, IA local, créditos, agentes, proteção de dados, auditoria, dispositivos, relatórios e configurações.
- Manter a moldura e a barra do navegador no cliente desktop; as páginas web não duplicarão esses controles.

Fora desta mudança ficam a implementação completa dos módulos administrativos, integrações reais com Keycloak/AD e provedores de IA, e qualquer uso dos dados simulados como estado persistente.

## Capabilities

### New Capabilities

- `portal-web`: páginas autenticadas do colaborador e da administração com layout compartilhado, conteúdo inicial e estados de indisponibilidade claros.

### Modified Capabilities

Nenhuma. O inventário atual não contém especificações base existentes.

## Impact

- **Fase 05 do `PROMPT_MGS_AI.md`**: início das páginas administrativas e do colaborador, componentes compartilhados, separação MVC e critérios de segurança de rotas. Esta mudança cobre o layout e as duas páginas iniciais; os módulos restantes serão mudanças posteriores.
- **Referências**: `referencias/prototipo` v6 como referência funcional e visual principal; `referencias/MGS_UI` 1.0 como fonte de estilos e componentes reutilizáveis.
- **Servidor**: estrutura atual em `sistema/`, com Spring Boot, Thymeleaf, MVC, JPA e H2; ela diverge da arquitetura-alvo Java 21/PostgreSQL/Flyway/Spring Security registrada no contexto OpenSpec. O desenho deverá identificar o alinhamento necessário sem presumir disponibilidade de infraestrutura ou identidade corporativa.
- **Dependências externas**: configuração real de Keycloak/OIDC, AD e banco PostgreSQL pode depender de infraestrutura, credenciais e homologação ainda não verificadas. Até estarem disponíveis, páginas e rotas não poderão apresentar conteúdo demonstrativo como dado real nem conceder acesso por troca de perfil.
