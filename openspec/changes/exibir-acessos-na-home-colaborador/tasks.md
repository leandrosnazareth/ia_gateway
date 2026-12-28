# Tasks

## 1. Conectar a home ao estado persistido — Fases 02 e 05

- [x] 1.1 Resolver o colaborador autenticado pelo assunto OIDC ou pelo assunto local de desenvolvimento, negando por padrão quando o registro não existir.
- [x] 1.2 Montar os estados do destino Llama com base na permissão persistida e manter os demais destinos explicitamente indisponíveis.
- [x] 1.3 Ajustar o template para distinguir acesso não liberado, acesso autorizado com integração indisponível e integração ainda não disponível, sem ação de inferência.

- [x] 1.4 Compartilhar a resolução de identidade entre a home e a operação administrativa, preservando o assunto OIDC e o prefixo `local-dev:` do perfil local.

## 2. Verificar estados da home

- [x] 2.1 Cobrir com testes MVC colaborador sem permissão, colaborador autorizado e identidade sem registro local e concessão feita por `admin.local`.
- [x] 2.2 Executar as verificações aplicáveis do módulo e registrar limites: nenhuma integração real de IA ou PostgreSQL será exercitada.
