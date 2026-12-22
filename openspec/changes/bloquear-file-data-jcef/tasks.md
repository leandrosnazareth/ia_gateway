# Tasks

## 1. Prova isolada dos caminhos de navegação

- [x] 1.1 Expandir o harness para testar `file:` e `data:` separadamente por link, `location.assign` e subframe; registrar apenas tentativa, tipo de acionamento e callback.
- [x] 1.2 Inspecionar a API e o código-fonte da versão JCEF/CEF fixada para identificar callbacks chamados antes de ler ou renderizar esquemas internos; registrar evidência por caminho.

## 2. Bloqueio e falha fechada

- [x] 2.1 Provar bloqueio anterior à abertura por callback JCEF ou política nativa do Chromium nos seis caminhos de teste, sem JavaScript injetado como fronteira de segurança.
- [x] 2.2 Diante da ausência de callback JCEF específico, validar o efeito da política Chromium real; trocar runtime ou falhar fechada se a prova de efeito não passar.
- [x] 2.3 Fazer o smoke reprovar se um destino local/inline carregar ou executar, se a página principal não permanecer controlada, ou se o arquivo sintético não for removido ao encerrar.

## 3. Verificação e documentação

- [x] 3.1 Executar o smoke com Chromium real no Windows 11 e registrar resultados separados para link, script e subframe, sem contar o adaptador simulado como evidência.
- [x] 3.2 Atualizar `browser/README.md` com a combinação Java/JavaFX/JCEF/Chromium, comandos, resultados por caso e limitações remanescentes.
- [x] 3.3 Executar `mvnw -B clean verify`, inspecionar os caminhos do harness e validar `openspec validate bloquear-file-data-jcef --strict`.
