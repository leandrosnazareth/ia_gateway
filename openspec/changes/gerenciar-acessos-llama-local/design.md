# Design

## Context

Ver `proposal.md` para motivação e `specs/colaborador-permissoes/spec.md` para o contrato observável. O portal atual autentica com Spring Security/OIDC quando configurado, mas não possui entidade de colaborador, esquema Flyway, repositório de permissões ou rotas de inferência. O módulo `sistema/` hoje exige URL de banco externo; H2 está somente no escopo de testes.

## Goals / Non-Goals

**Goals:**

- Armazenar em banco local os colaboradores que já concluíram login OIDC.
- Permitir a administradores consultar a lista e alterar apenas a permissão individual de Llama local neste incremento.
- Garantir consistência entre permissão atual e auditoria da alteração, com revogação observada na decisão seguinte.
- Permitir execução local com H2 persistente e manter migrações que possam ser aplicadas futuramente em PostgreSQL.

**Non-Goals:**

- Consultar o diretório ou a API administrativa do Keycloak/AD para localizar pessoas antes do primeiro login.
- Armazenar credenciais OIDC ou usar atributos de perfil como prova de autorização administrativa.
- Implementar uma chamada ao Ollama, gateway LiteLLM, cobrança de créditos ou política de dados nesta mudança.
- Declarar a compatibilidade final com PostgreSQL validada apenas por testes H2.

## Decisions

### Identificar o registro local pelo `sub` OIDC

Após autenticação OIDC bem-sucedida, um serviço de provisionamento cria ou atualiza o colaborador identificado por `sub`. Nome e e-mail podem ser atualizados pelas claims disponíveis; departamento é opcional. A operação de login não escreve nem redefine permissões. A unicidade do identificador e a atualização transacional evitam duplicatas quando logins simultâneos chegam.

Alternativa considerada: chamar a API administrativa do Keycloak para importar o diretório. Foi descartada neste incremento porque exige credencial de serviço e configuração de realm ainda indisponíveis; o registro só passa a existir depois do primeiro login, como decidido pelo usuário.

### Guardar a permissão individual separada do perfil

Uma relação persistida por colaborador e destino representa acesso ao Llama local. A ausência de linha equivale a negado. O serviço de autorização recebe a identidade autenticada e consulta a permissão atual a cada decisão, sem cache de autorização, para que uma revogação afete imediatamente a próxima decisão. A rota futura de inferência deverá chamar esse serviço antes de qualquer encaminhamento ao Ollama.

Alternativa considerada: guardar um booleano de acesso no próprio registro de colaborador. Foi descartada porque mistura identidade com política por destino e torna mais difícil ampliar permissões sem mudar o modelo de pessoa.

### Auditar alteração e permissão na mesma transação

Cada operação administrativa exige justificativa não vazia, valida a permissão efetiva do ator no servidor e atualiza a permissão junto com um evento append-only contendo ator, alvo, destino, instante UTC e estado anterior/novo. A alteração e o evento são gravados na mesma transação para que não exista concessão sem trilha correspondente. O registro não inclui conversa nem conteúdo protegido.

Alternativa considerada: registrar auditoria somente em log de aplicação. Foi descartada porque log operacional não fornece vínculo transacional nem consulta estruturada por colaborador.

### Usar H2 persistente localmente e H2 em memória nos testes

O perfil local usará H2 em arquivo sob `sistema/data/`, com diretório ignorado pelo Git; isso preserva as concessões entre reinicializações e não requer serviço PostgreSQL para abrir a aplicação. O perfil de teste usará H2 em memória. Flyway controla o esquema em ambos. As migrações evitarão recursos específicos de H2 e usarão tipos e restrições suportados pelo PostgreSQL, mas a troca para PostgreSQL exigirá executar novamente testes de integração contra PostgreSQL antes de ser considerada validada.

Alternativa considerada: H2 em memória para o perfil local. Foi descartada porque apagar o estado a cada reinício faria permissões parecerem não persistentes.

### Manter tela, API MVC e domínio com responsabilidades separadas

O controlador MVC fornecerá a lista paginada e receberá comandos CSRF-protegidos de conceder/revogar. Um serviço de domínio validará alvo, ator, justificativa e transição; repositórios persistirão pessoa, permissão e auditoria. A listagem usará busca por nome/departamento, filtro de acesso e ordenação permitida no servidor, sem carregar todo o diretório para filtrar no navegador.

Alternativa considerada: editar permissões em estado JavaScript ou no cliente. Foi descartada porque o cliente não é fonte confiável de autorização.

## Risks / Trade-offs

- [H2 e PostgreSQL podem divergir em sintaxe, locks ou isolamento] → limitar as migrações a tipos e comandos comuns, usar concorrência otimista e manter teste de PostgreSQL como requisito antes da migração.
- [O registro local só conhece quem já entrou no portal] → mostrar estado vazio explícito e explicar que a pessoa deve concluir o primeiro login; não semear colaboradores em runtime.
- [Não há rota de inferência existente] → testar concessão, revogação e negação do serviço de autorização; documentar que bloquear uma chamada real ao Ollama depende da etapa que integrar esse serviço antes do encaminhamento.
- [Arquivo H2 local pode conter nomes e permissões de desenvolvimento] → manter `sistema/data/` fora do Git e usar somente contas e dados de teste nesse perfil.

## Migration Plan

1. Adicionar o perfil local com H2 em arquivo, o perfil de teste com H2 em memória e as dependências Flyway/H2 necessárias.
2. Criar migrações para colaboradores, permissões por destino e eventos de alteração, incluindo chaves, índices e concorrência.
3. Provisionar o registro local no primeiro login OIDC sem alterar concessões existentes.
4. Implementar consulta paginada e operações administrativas de concessão/revogação com justificativa e auditoria atômica.
5. Verificar os fluxos com dados sintéticos e registrar que PostgreSQL e Ollama ainda não foram exercitados.

Reversão: desativar as novas rotas e retornar ao portal anterior. O arquivo H2 local deve ser preservado para recuperação durante revisão; remoção ou migração de dados será uma operação explícita separada. Antes da futura migração para PostgreSQL, fazer backup do arquivo, aplicar as mesmas migrações em PostgreSQL e validar integridade e permissões em ambiente isolado.
