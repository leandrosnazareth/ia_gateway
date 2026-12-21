# Tasks

## 1. Módulo e adaptadores

- [x] 1.1 Criar o projeto Maven independente em `browser/` com Java 21, JavaFX e ponto de entrada desktop; verificar que o wrapper compila o módulo sem depender de `sistema/`.
- [x] 1.2 Consultar a documentação oficial do JCEF/CEF e do empacotamento Maven para fixar versões compatíveis; registrar origem dos artefatos, licenças de componentes e bloqueios por plataforma em `browser/README.md`, sem adicionar segredos.
- [x] 1.3 Definir a interface do mecanismo de navegação e um adaptador simulado para desenvolvimento/testes; executar os testes da política e confirmar que a simulação se identifica como simulada.

## 2. Prova de navegação com JavaFX e JCEF

- [x] 2.1 Implementar o adaptador JCEF, integrar o componente Swing por `SwingNode` e abrir a página local de teste; executar a aplicação e registrar separadamente o resultado com Chromium real ou o bloqueio por dependência nativa.
- [x] 2.2 Aplicar política local de destinos com negação por padrão; comprovar na janela que um destino permitido abre, um negado não abre e um redirecionamento para destino negado é bloqueado.
- [x] 2.3 Tratar falha de inicialização com mensagem visível; provocar indisponibilidade do adaptador e confirmar que a interface não declara a prova real como aprovada.

## 3. Prova de transferência controlada

- [x] 3.1 Criar página controlada e receptor HTTP instrumentado limitados a loopback, usando conteúdo sintético; iniciar ambos e confirmar que o receptor informa contagem de requisições sem registrar conteúdo sensível.
- [x] 3.2 Implementar o fluxo de liberação explícita no harness; executar primeiro sem liberação e verificar zero requisições com conteúdo, depois liberar e verificar uma transferência contabilizada.
- [x] 3.3 Simular estado de política indisponível e comprovar que o conteúdo permanece retido e que o receptor não contabiliza transferência.

## 4. Evidências e limites

- [x] 4.1 Documentar comandos de execução, resultados reais e simulados, plataforma verificada, licença pendente e canais não cobertos em `browser/README.md`; seguir os comandos documentados em uma execução limpa do módulo.
- [x] 4.2 Revisar que página e receptor usam apenas loopback, que nenhum segredo foi adicionado e que a prova não habilita navegação geral nem contato com provedores externos; confirmar por inspeção dos arquivos e configuração.
