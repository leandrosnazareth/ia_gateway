# Servidor ia_gateway

O servidor requer Java 21, PostgreSQL e um provedor OIDC compatível com Keycloak para autenticação. H2 existe somente no escopo de testes; ele não é usado como banco de execução do servidor.

## Configuração local no Windows

Configure as variáveis na sessão PowerShell antes de iniciar a aplicação. Os valores abaixo são exemplos locais e não devem ser reutilizados em ambientes compartilhados:

```powershell
$env:IA_GATEWAY_DB_URL = 'jdbc:postgresql://localhost:5432/ia_gateway'
$env:IA_GATEWAY_DB_USERNAME = '<usuario-local-do-postgresql>'
$env:IA_GATEWAY_DB_PASSWORD = '<senha-local-do-postgresql>'
$env:OIDC_ISSUER_URI = 'http://localhost:8080/realms/ia-gateway'
$env:OIDC_CLIENT_ID = '<client-id-configurado-no-keycloak>'
$env:OIDC_CLIENT_SECRET = '<segredo-configurado-no-keycloak>'
```

Ative a configuração OIDC definindo `$env:SPRING_PROFILES_ACTIVE = 'oidc'` na mesma sessão PowerShell antes de iniciar. O cliente OIDC deve permitir o callback `http://localhost:8080/login/oauth2/code/keycloak` e emitir a função `ADMIN` no claim `roles` ou `realm_access.roles` para administradores.

Depois, na pasta `sistema`, execute `./mvnw.cmd spring-boot:run`.

Se PostgreSQL ou Keycloak não estiverem configurados, a integração permanece pendente. Não use troca de perfil, conta demonstrativa nem dados do protótipo para contornar essa condição. Nenhum segredo deve ser salvo neste arquivo, em `application.properties` ou no Git.

## Testes

Os testes usam banco H2 efêmero e valores OIDC locais sem conexão a um provedor. Esses testes validam a aplicação e seus controles, não comprovam integração real com PostgreSQL ou Keycloak.

## Evidências do portal inicial

- Com Java 21 selecionado em `JAVA_HOME`, `./mvnw.cmd test` concluiu com **5 testes aprovados**, incluindo acesso anônimo, colaborador sem papel administrativo, renderização das páginas e os quatro estados compartilhados.
- Os testes de persistência usam somente H2 em escopo de teste. Não foi validada conexão com PostgreSQL nem com Keycloak/AD; essas dependências continuam pendentes de configuração e homologação.

## Correspondência com as referências

- A página do colaborador preserva a saudação, os cartões de ambientes e as áreas de conversas recentes e proteção do protótipo. Conversas e destinos aparecem como indisponíveis até integração; nomes, saldos e históricos simulados foram omitidos.
- A visão geral administrativa preserva a hierarquia de indicadores, atividade recente e atalhos para módulos. Os indicadores e eventos aparecem como indisponíveis; não há valores demonstrativos.
- A navegação usa a estrutura e os estilos do MGS UI. Nesta etapa somente Início e Visão geral têm rotas; os outros módulos administrativos ficam identificados como etapas futuras.
- Ainda falta uma comparação visual em execução autenticada com o protótipo lado a lado. A verificação atual cobriu os templates, recursos e estados renderizados pelos testes MVC; o ajuste visual em navegador permanece como revisão pendente.
