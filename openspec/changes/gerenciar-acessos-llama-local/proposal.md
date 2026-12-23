# Proposal

## Why

O portal já tem a estrutura inicial, mas ainda não possui cadastro persistente de colaboradores nem uma tela para administrar o acesso individual ao Llama local. Esta mudança cria a base para que o administrador conceda e revogue esse acesso com decisão no servidor e trilha de auditoria, usando H2 no ambiente local enquanto a migração para PostgreSQL fica preparada para etapa posterior.

## What Changes

- Registrar localmente o colaborador autenticado no primeiro login OIDC, usando o `sub` como identificador estável e atualizando os dados de perfil recebidos.
- Implementar listagem administrativa de colaboradores com busca e filtro pelo acesso ao Llama local.
- Permitir concessão e revogação da permissão individual de uso do Llama local, negando por padrão e consultando o estado persistido no servidor.
- Registrar cada alteração de permissão com administrador responsável, colaborador afetado, horário UTC, justificativa e valores anterior e novo.
- Usar H2 no perfil local de desenvolvimento e em memória nos testes; manter o esquema versionado por Flyway e compatível com uma migração futura para PostgreSQL.
- Testar registro de colaborador, concessão, revogação, acesso negado por padrão e segregação de administrador.

Ficam fora desta mudança a integração real com diretório AD/Keycloak para listar usuários antes do primeiro login, sincronização de grupos, permissões de outros destinos, créditos e uma chamada real ao Ollama. Como ainda não existe rota de inferência, os testes verificarão a decisão do serviço de autorização; a ligação dessa decisão ao fluxo de chamadas será feita na etapa de inferência.

## Capabilities

### New Capabilities

- `colaborador-permissoes`: registro de colaboradores autenticados e gestão auditada de permissões individuais para o destino Llama local.

### Modified Capabilities

Nenhuma. O inventário atual não contém especificações base existentes.

## Impact

- **Fases 02 e 05 do `PROMPT_MGS_AI.md`**: modelo de usuário e permissão, negação por padrão, listagem e filtros administrativos, alteração auditada e preparação do aceite de liberar Llama para Camila e revogar depois.
- **Servidor**: `sistema/`, Spring Security/OIDC, Spring MVC/Thymeleaf, Spring Data JPA e Flyway; dependência H2 passa a estar disponível no perfil local e de teste. PostgreSQL continua como destino de migração.
- **Identidade**: depende de OIDC fornecer `sub` estável, nome e e-mail; departamento é opcional. Não requer credencial administrativa do Keycloak/AD.
- **Limites de evidência**: integração de login poderá ser testada com principal OIDC controlado em teste. H2 não comprova compatibilidade operacional com PostgreSQL; a conexão real e a integração com Ollama ficam pendentes.
