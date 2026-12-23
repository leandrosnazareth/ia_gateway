# Tasks

## 1. H2 local e esquema versionado â€” Fases 01 e 02

- [x] 1.1 Configurar perfil local padrÃ£o com H2 em arquivo em `sistema/data/` e manter configuraÃ§Ã£o PostgreSQL em perfil separado; verificar com `./mvnw.cmd spring-boot:run` que a aplicaÃ§Ã£o inicia sem `IA_GATEWAY_DB_URL` quando executada no perfil local.
- [x] 1.2 Adicionar suporte Flyway/H2 e criar migraÃ§Ã£o portÃ¡vel para colaborador, permissÃ£o por destino e auditoria; verificar que as migraÃ§Ãµes sÃ£o aplicadas ao banco H2 limpo e que `sistema/data/` estÃ¡ ignorado pelo Git.
- [x] 1.3 Atualizar instruÃ§Ãµes Windows para perfis local/OIDC e futura configuraÃ§Ã£o PostgreSQL; verificar que nenhuma credencial real ou valor local de usuÃ¡rio Ã© salvo na documentaÃ§Ã£o.

## 2. Registro local do colaborador â€” Fases 02 e 03

- [x] 2.1 Criar entidade e repositÃ³rio de colaborador com `sub` OIDC Ãºnico e dados de perfil opcionais; verificar restriÃ§Ã£o de unicidade e consulta por nome/departamento.
- [x] 2.2 Registrar ou atualizar o colaborador apÃ³s login OIDC bem-sucedido sem alterar sua permissÃ£o; verificar com testes que login repetido atualiza perfil sem duplicar nem conceder acesso.
- [x] 2.3 Implementar testes de usuÃ¡rio sintÃ©tico para primeiro login, login repetido, departamento ausente e colisÃ£o/concorÂ­rÃªncia de criaÃ§Ã£o; verificar que nenhum dado de demonstraÃ§Ã£o entra no perfil local.

## 3. PermissÃ£o efetiva e auditoria â€” Fases 02 e 05

- [x] 3.1 Implementar serviÃ§o de autorizaÃ§Ã£o local com negaÃ§Ã£o padrÃ£o e consulta ao estado atual persistido; verificar que colaborador sem permissÃ£o Ã© negado e colaborador concedido Ã© autorizado.
- [x] 3.2 Implementar comando administrativo de conceder/revogar com justificativa obrigatÃ³ria e validaÃ§Ã£o de papel no servidor; verificar que usuÃ¡rio sem `ROLE_ADMIN` recebe negaÃ§Ã£o ao chamar a operaÃ§Ã£o diretamente.
- [x] 3.3 Persistir a alteraÃ§Ã£o de permissÃ£o e evento de auditoria na mesma transaÃ§Ã£o com ator, alvo, destino, horÃ¡rio UTC, justificativa e antes/depois; verificar rollback de ambos se a gravaÃ§Ã£o de auditoria falhar.
- [x] 3.4 Testar sequÃªncia de concessÃ£o, decisÃ£o autorizada, revogaÃ§Ã£o e nova decisÃ£o negada; verificar que a decisÃ£o nÃ£o usa estado em cache e que nÃ£o existe chamada real ao Ollama neste incremento.

## 4. AdministraÃ§Ã£o de colaboradores no portal â€” Fase 05

- [ ] 4.1 Criar tela MVC de colaboradores com busca por nome/departamento, filtro de acesso local, ordenaÃ§Ã£o permitida e paginaÃ§Ã£o do servidor; verificar resultados e estado vazio com dados H2 de teste.
- [ ] 4.2 Criar aÃ§Ã£o de conceder/revogar Llama com justificativa e feedback de resultado; verificar no teste MVC que um administrador consegue alterar e um colaborador comum nÃ£o consegue, inclusive por POST direto.
- [ ] 4.3 Aplicar os fragmentos e estilos MGS UI existentes sem carregar o roteador do protÃ³tipo; verificar navegaÃ§Ã£o, CSRF, labels acessÃ­veis e indicaÃ§Ã£o clara de acesso atual.
- [ ] 4.4 Documentar que a pessoa precisa concluir o primeiro login OIDC antes de aparecer e que a permissÃ£o ainda nÃ£o estÃ¡ ligada a uma rota de inferÃªncia; verificar a documentaÃ§Ã£o com a implementaÃ§Ã£o entregue.

## 5. EvidÃªncias e limite de migraÃ§Ã£o â€” Fases 02 e 05

- [ ] 5.1 Executar build e testes automatizados em Java 21 com H2, incluindo o aceite sintÃ©tico de conceder e revogar para Camila; registrar comandos e resultados sem dados reais.
- [ ] 5.2 Verificar a aplicaÃ§Ã£o a partir de banco H2 vazio e reinicializaÃ§Ã£o com a mesma base local; registrar que persistÃªncia PostgreSQL, login em Keycloak real e chamada ao Ollama permanecem pendentes.
