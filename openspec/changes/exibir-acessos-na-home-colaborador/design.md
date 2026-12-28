# Design

## Context

A home é renderizada por `PortalController` e `templates/portal/home.html`. A lista atual de destinos é constante e todos recebem o mesmo status. O serviço `LlamaAccessAuthorizationService` já consulta a permissão persistida por ID do colaborador; o handler de login OIDC usa o `sub` como identidade e o login de desenvolvimento provisiona o assunto `local-dev:<username>`.

## Decisions

### Resolver identidade e permissão no servidor

O serviço de resolução usa o `sub` para um principal OIDC e `local-dev:<username>` para o `UserDetails` do login local, conforme o assunto adotado pelo provisionamento. Se o registro não existir, a permissão é considerada negada. O controller consulta a permissão ativa de Llama a cada carregamento da home.

A mesma resolução de identidade será usada pela operação administrativa de permissões. Assim, `admin.local` poderá conceder acesso no perfil de desenvolvimento, e a próxima carga da home consultará a permissão salva para esse colaborador. A resolução OIDC continua baseada exclusivamente no `sub`; autenticações sintéticas de teste podem usar diretamente o assunto provisionado.

### Expor autorização e disponibilidade como estados separados

Cada destino recebe dados de apresentação explícitos. Para Llama local, a permissão persistida determina se o acesso está liberado; a disponibilidade continua marcada como indisponível enquanto não houver integração de inferência. Outros destinos permanecem indisponíveis e sem afirmação de autorização, pois ainda não há política de acesso implementada para eles.

Os cartões seguem sem ação de envio ou navegação para inferência. Um estado autorizado não significa que o serviço esteja operacional.

## Risks / Trade-offs

- A home pode ser aberta antes de existir um registro local; a resposta será negar o acesso local até que o provisionamento ocorra.
- O login de desenvolvimento representa somente um colaborador local e não prova a integração OIDC/AD real.
- A disponibilidade de provedores não será detectada nesta mudança; o status será explicitamente indisponível.

## Verification

Testes MVC devem cobrir acesso local negado, acesso concedido com integração indisponível e registro ausente. Não há chamadas a provedores externos.
