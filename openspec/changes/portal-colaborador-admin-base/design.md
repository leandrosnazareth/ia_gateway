# Design

## Context

Ver `proposal.md` para motivação e `specs/portal-web/spec.md` para os comportamentos exigidos. O módulo `sistema/` contém a aplicação Spring Boot inicial e Thymeleaf, mas atualmente usa Java 25 e H2 e não possui páginas, controladores ou recursos web do portal. A arquitetura do projeto determina Java 21, PostgreSQL, Flyway e Spring Security com identidade OIDC planejada via Keycloak. O protótipo v6 usa roteamento e dados em memória no navegador; o MGS UI documenta o uso de templates MVC e fragmentos Thymeleaf.

## Goals / Non-Goals

**Goals:**

- Estabelecer páginas renderizadas no servidor com uma estrutura comum, preservando o conteúdo e a navegação do protótipo.
- Separar shell compartilhado, páginas por área e estilos específicos, permitindo que os demais módulos sejam adicionados sem copiar o roteador demonstrativo.
- Fazer com que toda rota administrativa seja negada quando autenticação ou autorização válida não estiver disponível.
- Exibir consultas reais quando conectadas e estados vazios ou indisponíveis quando os serviços ainda não estiverem integrados.

**Non-Goals:**

- Reimplementar nesta mudança todas as telas do protótipo ou seu estado local de demonstração.
- Realizar integração homologada com AD, Keycloak, PostgreSQL, provedores de IA ou infraestrutura corporativa sem configuração e evidências disponíveis.
- Incluir a barra do navegador no HTML ou acoplar o servidor aos recursos nativos do JCEF.

## Decisions

### Usar MVC e Thymeleaf para as páginas do portal

O servidor renderizará as páginas por controladores MVC e templates Thymeleaf. O layout, cabeçalho/menu e elementos comuns serão fragmentos compartilhados; o conteúdo de colaborador e administração ficará em templates separados. Os estilos e recursos necessários do MGS UI serão copiados para recursos estáticos do servidor, mantendo os estilos específicos de cada página separados dos componentes compartilhados. Isso segue `referencias/MGS_UI/docs/SPRING.md` e não carrega `dist/browser.js`, `dist/admin.js` ou outro roteador do protótipo.

Alternativa considerada: servir integralmente a aplicação JavaScript do protótipo e acrescentar endpoints JSON. Foi descartada para este primeiro incremento porque o guia do template define integração Thymeleaf para páginas MVC e porque o controle das rotas e dados precisa ficar no servidor.

### Tratar protótipo como contrato visual e de fluxo, não como repositório de estado

A hierarquia, rótulos, atalhos e padrões visuais das páginas iniciais serão derivados do protótipo. Dados fixos, troca de perfil e ações simuladas não serão copiados para execução de produção. Consultas serão fornecidas por serviços do servidor; na ausência destes, o modelo MVC distinguirá estado vazio válido de falha ou integração pendente.

Alternativa considerada: apresentar os exemplos existentes para acelerar a tela. Foi descartada porque os dados fictícios poderiam ser interpretados como atividade real.

### Aplicar autorização no servidor com negação padrão

As rotas de administração serão protegidas pela configuração de segurança do servidor, com regras de acesso ligadas à identidade autenticada e à permissão administrativa. Esconder o menu não conta como proteção. Se o provedor de identidade não estiver configurado, as rotas protegidas não devem se tornar públicas. A implementação deve manter autenticação, autorização e confiança do dispositivo como decisões distintas.

Alternativa considerada: liberar a área por perfil escolhido na interface, como no protótipo. Foi descartada por ser apenas uma conveniência demonstrativa sem valor de segurança.

### Resolver a divergência de plataforma antes de declarar o portal executável

As tarefas devem alinhar o módulo `sistema/` ao Java 21 e introduzir as dependências de persistência e segurança compatíveis com a arquitetura definida. A conexão PostgreSQL e o OIDC devem ser configuráveis sem segredos versionados. A ausência de serviço ou configuração local deve ser registrada como dependência não verificada; nenhuma integração deve ser descrita como homologada apenas porque a aplicação compila.

Alternativa considerada: manter Java 25/H2 nesta mudança e considerar a estrutura de páginas finalizada. Foi descartada porque deixaria o resultado incompatível com a arquitetura definida e sem um caminho de autorização de produção.

### Manter a moldura do navegador sob responsabilidade do desktop

O HTML do portal conterá apenas navegação e conteúdo da aplicação. Controles de abas, endereço e navegação externa continuam pertencendo ao cliente JavaFX/JCEF; o atalho de administração abre a rota web interna no conteúdo do navegador.

## Risks / Trade-offs

- [Keycloak, PostgreSQL e credenciais de integração podem não estar disponíveis no ambiente de desenvolvimento] → implementar configuração externa e negação padrão; documentar como não verificada qualquer integração que não possa ser exercitada.
- [A migração Java 25/H2 para Java 21/PostgreSQL pode afetar o build ou a execução local] → tratar a mudança de plataforma como tarefa explícita e revisar os comandos de execução e versões antes de integrar as páginas.
- [A fidelidade visual pode divergir ao converter a navegação JavaScript para MVC] → comparar estados e hierarquia com o protótipo e reaproveitar os componentes do MGS UI, sem copiar o roteador.
- [Uma consulta indisponível pode parecer uma lista vazia] → modelos e templates devem distinguir ausência legítima de registros de erro ou integração não configurada.

## Migration Plan

1. Alinhar o módulo servidor com o baseline Java e dependências definidos pelo projeto, mantendo configurações locais sem credenciais versionadas.
2. Integrar os recursos estáticos do MGS UI e estabelecer os fragmentos de layout e as rotas protegidas.
3. Construir as duas páginas iniciais com serviços e estados de dados explícitos.
4. Verificar os fluxos e a renderização local; registrar integrações externas que permanecerem sem configuração como pendentes, sem declarar homologação.

Reversão: remover os templates, fragmentos, recursos estáticos e dependências adicionados pela change; manter a estrutura anterior do módulo servidor. Não há migração de dados de produção prevista.

## Open Questions

- O endereço e as configurações OIDC do Keycloak para desenvolvimento ainda não foram identificados; a autenticação integrada dependerá desses valores fornecidos fora do repositório.
- A disponibilidade de uma instância PostgreSQL local para execução e validação ainda precisa ser confirmada no ambiente de desenvolvimento.
