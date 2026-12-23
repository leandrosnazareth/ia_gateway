# Servidor ia_gateway

O servidor requer Java 21. O perfil `local` é o padrão e usa H2 persistente em `sistema/data/`, sem exigir PostgreSQL ou um provedor OIDC para iniciar. Quando não há cliente OIDC configurado, as rotas protegidas permanecem negadas.

## Executar localmente no Windows

No PowerShell, na pasta `sistema`:

```powershell
$env:SPRING_PROFILES_ACTIVE = 'local'
./mvnw.cmd spring-boot:run
```

O perfil local já é o padrão, então `SPRING_PROFILES_ACTIVE` pode ser omitido. As migrações Flyway são aplicadas ao arquivo H2 na inicialização; o arquivo é mantido entre reinicializações e não deve ser versionado.

## Configurar OIDC no Windows

O perfil `oidc` ativa o login OAuth2/OIDC. Defina os valores fornecidos pelo ambiente na sessão PowerShell e ative os dois perfis:

```powershell
$env:OIDC_ISSUER_URI = '<issuer-uri-do-ambiente>'
$env:OIDC_CLIENT_ID = '<client-id-do-ambiente>'
$env:OIDC_CLIENT_SECRET = '<segredo-fornecido-fora-do-repositorio>'
$env:SPRING_PROFILES_ACTIVE = 'local,oidc'
./mvnw.cmd spring-boot:run
```

O cliente OIDC deve permitir o callback `http://localhost:8080/login/oauth2/code/keycloak` e emitir a função `ADMIN` no claim `roles` ou `realm_access.roles` para administradores. O primeiro login cria o registro local do colaborador. Não salve credenciais reais neste arquivo, nos arquivos `application*.properties` ou no Git.

A lista de colaboradores contém somente pessoas que concluíram o primeiro login OIDC. A permissão de Llama local é persistida e auditada, mas ainda não está ligada a uma rota de inferência; não há chamada ao Ollama nesta etapa.

## Preparação para PostgreSQL

O perfil `postgres` lê a URL e as credenciais das variáveis `IA_GATEWAY_DB_URL`, `IA_GATEWAY_DB_USERNAME` e `IA_GATEWAY_DB_PASSWORD`. Ative-o apenas quando o banco e os valores forem fornecidos pelo ambiente:

```powershell
$env:IA_GATEWAY_DB_URL = '<jdbc-url-fornecida-pelo-ambiente>'
$env:IA_GATEWAY_DB_USERNAME = '<usuario-fornecido-pelo-ambiente>'
$env:IA_GATEWAY_DB_PASSWORD = '<segredo-fornecido-pelo-ambiente>'
$env:SPRING_PROFILES_ACTIVE = 'postgres,oidc'
./mvnw.cmd spring-boot:run
```

O perfil PostgreSQL está preparado, mas a migração e a operação contra PostgreSQL ainda precisam de validação de integração antes de serem consideradas concluídas.

## Testes

Os testes usam H2 em memória e configurações OIDC sintéticas, sem conexão a um provedor. Eles não comprovam integração real com PostgreSQL, Keycloak ou Ollama.

Com Java 21 selecionado em `JAVA_HOME`, execute:

```powershell
./mvnw.cmd test
```

## Evidências do portal inicial

- `./mvnw.cmd verify` concluiu em Java 21 com **14 testes aprovados**, incluindo acesso anônimo, provisionamento OIDC sintético, corrida de criação, concessão/revogação de Camila sintética, auditoria e rotas MVC.
- Uma base H2 nova recebeu as tabelas de colaborador, permissão e auditoria pela migração Flyway V1.
- Uma base H2 persistente temporária iniciou vazia, recebeu a V1, preservou um registro sintético após reinício e voltou a iniciar com o esquema atualizado.
- A suíte atual cobre provisionamento e ciclo sintético de concessão/revogação para Camila, além da autorização administrativa e dos estados da listagem.
- Não foi validada conexão real com PostgreSQL, Keycloak/AD ou Ollama; essas integrações continuam pendentes.

## Correspondência com as referências

- A página do colaborador preserva a saudação, os cartões de ambientes e as áreas de conversas recentes e proteção do protótipo. Conversas e destinos aparecem como indisponíveis até integração; nomes, saldos e históricos simulados foram omitidos.
- A visão geral administrativa preserva a hierarquia de indicadores, atividade recente e atalhos para módulos. Os indicadores e eventos aparecem como indisponíveis; não há valores demonstrativos.
- A navegação usa a estrutura e os estilos do MGS UI. Nesta etapa somente Início e Visão geral têm rotas; os outros módulos administrativos ficam identificados como etapas futuras.
- Ainda falta uma comparação visual em execução autenticada com o protótipo lado a lado. A verificação atual cobriu os templates, recursos e estados renderizados pelos testes MVC; o ajuste visual em navegador permanece como revisão pendente.
