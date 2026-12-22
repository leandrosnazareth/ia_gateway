# Tasks

## 1. Receptores e canais de rede em segundo plano

- [x] 1.1 Criar receptores loopback HTTP e WebSocket que contem requisições, handshakes e mensagens sem persistir payloads; comprovar contagens e descarte em testes unitários.
- [x] 1.2 Exercitar fetch/beacon e WebSocket no smoke JCEF; comprovar HTTP bloqueado e registrar o WebSocket recebido como bypass não suportado, sem aprovar a prova para produção.
- [x] 1.3 Documentar no README comandos, contadores, versões e estado de cobertura de HTTP e WebSocket; verificar que os destinos usam somente loopback.

## 2. Interação e transferência de dados

- [x] 2.1 Adicionar marcador sintético em campo de texto e envio para outra origem; comprovar no smoke que a política bloqueia a requisição e o receptor fica em zero.
- [x] 2.2 Criar probes para clipboard, arraste e seletor/upload; registrar cada callback e classificar como sem evidência os caminhos nativos que o smoke não observou.
- [x] 2.3 Implementar cancelamento de seletor de arquivo, arraste externo e atalho Ctrl+V quando os callbacks são invocados; verificar que canais sem evidência não são declarados controlados e deixam a prova sem aprovação de produção.
- [x] 2.4 Documentar no README os procedimentos e estados separados para envio HTTP sintético, digitação nativa, clipboard, arraste e upload, sem usar conteúdo real.

## 3. Permissões de mídia

- [x] 3.1 Adicionar probes locais de microfone, câmera e captura de tela que registram somente tipo e decisão; não solicitar hardware quando a preferência de negação não puder ser confirmada.
- [x] 3.2 Consultar e tentar configurar preferências de negação antes de qualquer solicitação; verificar no JCEF 152 que câmera, microfone e tela retornam não suportados e que nenhuma captura é iniciada.
- [x] 3.3 Atualizar a matriz do README com os resultados por recurso, JCEF e plataforma, diferenciando bloqueado de sem evidência.

## 4. Integração e validação

- [x] 4.1 Integrar os casos ao harness e verificar que HTTP e formulário para outra origem deixam os receptores em zero, enquanto o WebSocket bypass é contado sem guardar o payload.
- [x] 4.2 Executar `mvnw -B clean verify` com JDK 21 e o smoke JCEF em sessão gráfica Windows; registrar resultados reais separados de simulações e as lacunas observadas.
- [x] 4.3 Executar `openspec validate validar-canais-dados-e-permissoes-jcef --strict` e conferir `git diff --check` antes de concluir a change.

