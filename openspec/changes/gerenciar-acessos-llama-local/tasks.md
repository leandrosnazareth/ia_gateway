# Tasks

## 1. H2 local e esquema versionado — Fases 01 e 02

- [ ] 1.1 Configurar perfil local padrão com H2 em arquivo em `sistema/data/` e manter configuração PostgreSQL em perfil separado; verificar com `./mvnw.cmd spring-boot:run` que a aplicação inicia sem `IA_GATEWAY_DB_URL` quando executada no perfil local.
- [ ] 1.2 Adicionar suporte Flyway/H2 e criar migração portável para colaborador, permissão por destino e auditoria; verificar que as migrações são aplicadas ao banco H2 limpo e que `sistema/data/` está ignorado pelo Git.
- [ ] 1.3 Atualizar instruções Windows para perfis local/OIDC e futura configuração PostgreSQL; verificar que nenhuma credencial real ou valor local de usuário é salvo na documentação.

## 2. Registro local do colaborador — Fases 02 e 03

- [ ] 2.1 Criar entidade e repositório de colaborador com `sub` OIDC único e dados de perfil opcionais; verificar restrição de unicidade e consulta por nome/departamento.
- [ ] 2.2 Registrar ou atualizar o colaborador após login OIDC bem-sucedido sem alterar sua permissão; verificar com testes que login repetido atualiza perfil sem duplicar nem conceder acesso.
- [ ] 2.3 Implementar testes de usuário sintético para primeiro login, login repetido, departamento ausente e colisão/concor­rência de criação; verificar que nenhum dado de demonstração entra no perfil local.

## 3. Permissão efetiva e auditoria — Fases 02 e 05

- [ ] 3.1 Implementar serviço de autorização local com negação padrão e consulta ao estado atual persistido; verificar que colaborador sem permissão é negado e colaborador concedido é autorizado.
- [ ] 3.2 Implementar comando administrativo de conceder/revogar com justificativa obrigatória e validação de papel no servidor; verificar que usuário sem `ROLE_ADMIN` recebe negação ao chamar a operação diretamente.
- [ ] 3.3 Persistir a alteração de permissão e evento de auditoria na mesma transação com ator, alvo, destino, horário UTC, justificativa e antes/depois; verificar rollback de ambos se a gravação de auditoria falhar.
- [ ] 3.4 Testar sequência de concessão, decisão autorizada, revogação e nova decisão negada; verificar que a decisão não usa estado em cache e que não existe chamada real ao Ollama neste incremento.

## 4. Administração de colaboradores no portal — Fase 05

- [ ] 4.1 Criar tela MVC de colaboradores com busca por nome/departamento, filtro de acesso local, ordenação permitida e paginação do servidor; verificar resultados e estado vazio com dados H2 de teste.
- [ ] 4.2 Criar ação de conceder/revogar Llama com justificativa e feedback de resultado; verificar no teste MVC que um administrador consegue alterar e um colaborador comum não consegue, inclusive por POST direto.
- [ ] 4.3 Aplicar os fragmentos e estilos MGS UI existentes sem carregar o roteador do protótipo; verificar navegação, CSRF, labels acessíveis e indicação clara de acesso atual.
- [ ] 4.4 Documentar que a pessoa precisa concluir o primeiro login OIDC antes de aparecer e que a permissão ainda não está ligada a uma rota de inferência; verificar a documentação com a implementação entregue.

## 5. Evidências e limite de migração — Fases 02 e 05

- [ ] 5.1 Executar build e testes automatizados em Java 21 com H2, incluindo o aceite sintético de conceder e revogar para Camila; registrar comandos e resultados sem dados reais.
- [ ] 5.2 Verificar a aplicação a partir de banco H2 vazio e reinicialização com a mesma base local; registrar que persistência PostgreSQL, login em Keycloak real e chamada ao Ollama permanecem pendentes.
