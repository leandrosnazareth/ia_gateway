# Servidor ia_gateway

O servidor requer Java 21. O perfil `local` Ã© o padrÃ£o e usa H2 persistente em `sistema/data/`, sem exigir PostgreSQL ou um provedor OIDC para iniciar. Sem OIDC, as rotas protegidas permanecem negadas, exceto quando a tarefa local do VS Code ativa o perfil `dev-login`.

## Executar localmente no Windows

No PowerShell, na pasta `sistema`:

```powershell
$env:SPRING_PROFILES_ACTIVE = 'local'
./mvnw.cmd spring-boot:run
```

O perfil local jÃ¡ Ã© o padrÃ£o, entÃ£o `SPRING_PROFILES_ACTIVE` pode ser omitido. As migraÃ§Ãµes Flyway sÃ£o aplicadas ao arquivo H2 na inicializaÃ§Ã£o; o arquivo Ã© mantido entre reinicializaÃ§Ãµes e nÃ£o deve ser versionado.

### Iniciar pelo VS Code sem digitar comando

No VS Code, abra **Executar e Depurar**, selecione **ia_gateway: iniciar local (login de desenvolvimento)** e pressione **F5**. A aplicação abrirá `http://localhost:8080` com o login local preenchido: usuário `admin.local` e senha `admin`.

TambÃ©m estÃ¡ disponÃ­vel **Terminal â†’ Run Task... â†’ ia_gateway: iniciar local pelo Maven**, que inicia o mesmo perfil sem abrir o navegador automaticamente.

Esse login só é ativado pela configuração local do VS Code e o servidor fica vinculado a `127.0.0.1`. O primeiro login cria o colaborador local de desenvolvimento; não use esse perfil fora da máquina local.

## Configurar OIDC no Windows

O perfil `oidc` ativa o login OAuth2/OIDC. Defina os valores fornecidos pelo ambiente na sessÃ£o PowerShell e ative os dois perfis:

```powershell
$env:OIDC_ISSUER_URI = '<issuer-uri-do-ambiente>'
$env:OIDC_CLIENT_ID = '<client-id-do-ambiente>'
$env:OIDC_CLIENT_SECRET = '<segredo-fornecido-fora-do-repositorio>'
$env:SPRING_PROFILES_ACTIVE = 'local,oidc'
./mvnw.cmd spring-boot:run
```

O cliente OIDC deve permitir o callback `http://localhost:8080/login/oauth2/code/keycloak` e emitir a funÃ§Ã£o `ADMIN` no claim `roles` ou `realm_access.roles` para administradores. O primeiro login cria o registro local do colaborador. NÃ£o salve credenciais reais neste arquivo, nos arquivos `application*.properties` ou no Git.

A lista de colaboradores contÃ©m somente pessoas que concluÃ­ram o primeiro login OIDC. A permissÃ£o de Llama local Ã© persistida e auditada, mas ainda nÃ£o estÃ¡ ligada a uma rota de inferÃªncia; nÃ£o hÃ¡ chamada ao Ollama nesta etapa.

## PreparaÃ§Ã£o para PostgreSQL

O perfil `postgres` lÃª a URL e as credenciais das variÃ¡veis `IA_GATEWAY_DB_URL`, `IA_GATEWAY_DB_USERNAME` e `IA_GATEWAY_DB_PASSWORD`. Ative-o apenas quando o banco e os valores forem fornecidos pelo ambiente:

```powershell
$env:IA_GATEWAY_DB_URL = '<jdbc-url-fornecida-pelo-ambiente>'
$env:IA_GATEWAY_DB_USERNAME = '<usuario-fornecido-pelo-ambiente>'
$env:IA_GATEWAY_DB_PASSWORD = '<segredo-fornecido-pelo-ambiente>'
$env:SPRING_PROFILES_ACTIVE = 'postgres,oidc'
./mvnw.cmd spring-boot:run
```

O perfil PostgreSQL estÃ¡ preparado, mas a migraÃ§Ã£o e a operaÃ§Ã£o contra PostgreSQL ainda precisam de validaÃ§Ã£o de integraÃ§Ã£o antes de serem consideradas concluÃ­das.

## Testes

Os testes usam H2 em memÃ³ria e configuraÃ§Ãµes OIDC sintÃ©ticas, sem conexÃ£o a um provedor. Eles nÃ£o comprovam integraÃ§Ã£o real com PostgreSQL, Keycloak ou Ollama.

Com Java 21 selecionado em `JAVA_HOME`, execute:

```powershell
./mvnw.cmd test
```

## EvidÃªncias do portal inicial

- `./mvnw.cmd test` concluiu com **17 testes aprovados** neste incremento. A suíte usou H2 e runtime Java 25.0.4 com compilação `--release 21`; não valida integração real com PostgreSQL, Keycloak/AD ou Ollama.
- Uma base H2 nova recebeu as tabelas de colaborador, permissÃ£o e auditoria pela migraÃ§Ã£o Flyway V1.
- Uma base H2 persistente temporÃ¡ria iniciou vazia, recebeu a V1, preservou um registro sintÃ©tico apÃ³s reinÃ­cio e voltou a iniciar com o esquema atualizado.
- A suÃ­te atual cobre provisionamento e ciclo sintÃ©tico de concessÃ£o/revogaÃ§Ã£o para Camila, alÃ©m da autorizaÃ§Ã£o administrativa e dos estados da listagem.
- NÃ£o foi validada conexÃ£o real com PostgreSQL, Keycloak/AD ou Ollama; essas integraÃ§Ãµes continuam pendentes.

## CorrespondÃªncia com as referÃªncias

- A página do colaborador mostra o estado persistido de acesso ao Llama separado da integração ainda indisponível. Conversas, demais destinos e proteção de mensagens seguem sem serviços integrados e aparecem indisponíveis.
- A visÃ£o geral administrativa preserva a hierarquia de indicadores, atividade recente e atalhos para mÃ³dulos. Os indicadores e eventos aparecem como indisponÃ­veis; nÃ£o hÃ¡ valores demonstrativos.
- A navegaÃ§Ã£o usa a estrutura e os estilos do MGS UI. Nesta etapa somente InÃ­cio e VisÃ£o geral tÃªm rotas; os outros mÃ³dulos administrativos ficam identificados como etapas futuras.
- Ainda falta uma comparaÃ§Ã£o visual em execuÃ§Ã£o autenticada com o protÃ³tipo lado a lado. A verificaÃ§Ã£o atual cobriu os templates, recursos e estados renderizados pelos testes MVC; o ajuste visual em navegador permanece como revisÃ£o pendente.
