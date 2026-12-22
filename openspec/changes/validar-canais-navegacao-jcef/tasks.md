# Tasks

## 1. Harness local para os canais

- [x] 1.1 Estender a página e os endpoints de teste para reproduzir navegação em subframe, tentativa de pop-up, redirecionamento, download e esquemas não permitidos; verificar que todos os alvos usam loopback/dados inofensivos e que o harness registra somente estado e contagem.
- [x] 1.2 Criar testes automatizados para política de origem, esquemas HTTP(S), URLs inválidas e alvos de subframe; verificar com `mvnw -B test` que destinos externos e esquemas locais/inline são negados.

## 2. Handlers e evidência JCEF

- [x] 2.1 Implementar no adaptador JCEF os handlers necessários para negar pop-ups e downloads antes de criar janela ou gravar arquivo; verificar por teste/inspeção que estado e callbacks não expõem conteúdo de página nem acessam JavaFX diretamente.
- [x] 2.2 Expandir o smoke test para exercer todos os casos da especificação e falhar quando callback esperado não ocorrer; executar `mvnw -B '-Dbrowser.smoke=true' javafx:run` com Chromium real e confirmar ausência de janela auxiliar, arquivo baixado e processo externo.
- [x] 2.3 Documentar comandos, resultados individuais por canal, dependências nativas, avisos e canais não cobertos em `browser/README.md`; verificar que os passos registrados reproduzem a execução no Windows 11.

## 3. Verificação integrada

- [x] 3.1 Executar `mvnw -B clean verify` e o smoke test JCEF real no Windows 11; registrar sucesso ou bloqueio específico sem contar o modo simulado como evidência real.
- [x] 3.2 Inspecionar os endpoints, URLs e caminhos de saída do harness para confirmar loopback, ausência de segredos e de protocolos/processos externos; verificar `openspec validate validar-canais-navegacao-jcef --strict`.
