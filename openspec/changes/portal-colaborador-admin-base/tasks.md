# Tasks

## 1. Alinhar a base do servidor — Fase 05

- [x] 1.1 Alinhar o módulo `sistema/` ao Java 21 e às dependências previstas para MVC, Thymeleaf, Security, JPA, Flyway e PostgreSQL; verificar que o wrapper e os metadados do build declaram o baseline esperado.
- [x] 1.2 Externalizar configuração de banco e OIDC sem incluir credenciais; verificar que a aplicação não abre rotas administrativas quando a identidade não está configurada ou autenticada.
- [x] 1.3 Remover o H2 de execução de produção e documentar a configuração local necessária para PostgreSQL e OIDC; verificar que os exemplos não contêm segredos e identificam integrações externas não exercitadas como pendentes.

## 2. Criar a estrutura compartilhada do portal — Fase 05

- [x] 2.1 Integrar os recursos estáticos selecionados do MGS UI em `sistema/src/main/resources/static/mgs/`, preservando estilos compartilhados e estilos de página separados; verificar referências e carregamento dos recursos pelas páginas MVC.
- [x] 2.2 Criar fragmentos Thymeleaf para a estrutura visual e navegação, usando rotas MVC e identidade do usuário autenticado; verificar que nenhuma página carrega o roteador JavaScript do protótipo.
- [x] 2.3 Definir o tratamento comum de estados carregando, vazio, indisponível e erro sem inserir dados fictícios; verificar cada estado por renderização ou teste MVC do template.

## 3. Implementar as páginas iniciais — Fase 05

- [x] 3.1 Implementar a página inicial do colaborador, reproduzindo a hierarquia e os atalhos equivalentes ao protótipo e limitando as opções às permissões do servidor; verificar a renderização para identidade autenticada e cada estado de dados previsto.
- [x] 3.2 Implementar a visão geral administrativa com a hierarquia visual e os destinos correspondentes ao protótipo, sem métricas simuladas; verificar a renderização com dados consultados ou estado indisponível explícito.
- [x] 3.3 Proteger cada rota administrativa no servidor e verificar que acesso direto sem autenticação ou sem permissão não retorna conteúdo protegido.
- [x] 3.4 Confirmar que as páginas não duplicam controles da moldura desktop e não importam código de navegação do protótipo; verificar referências nos templates e recursos web.

## 4. Consolidar evidências do incremento — Fase 05

- [x] 4.1 Executar as verificações de build e MVC aplicáveis ao módulo e registrar os comandos e resultados; identificar separadamente o que foi exercitado com serviços reais e o que continua sem configuração de Keycloak ou PostgreSQL.
- [x] 4.2 Comparar as duas páginas implementadas com o protótipo v6 e o MGS UI 1.0 e registrar diferenças visuais ou funcionais pendentes antes de marcar o incremento concluído.
