# Tasks

## 1. Receptores e canais de rede em segundo plano

- [x] 1.1 Estender o harness com receptores loopback que contem tentativas HTTP em segundo plano e handshake/mensagens WebSocket sem persistir payloads; comprovar contagem e descarte em testes unitários.
- [ ] 1.2 Exercitar fetch/beacon e WebSocket no smoke JCEF com destino não autorizado; comprovar que o receptor fica sem conteúdo e que timeout ou falha é classificado como “sem evidência”.
- [ ] 1.3 Documentar no README os passos, contadores e estado de cobertura de requisições em segundo plano e WebSocket; conferir que os comandos de reprodução usam somente loopback.

## 2. Interação e transferência de dados

- [ ] 2.1 Criar casos com marcador fictício para digitação e envio por formulário, medindo somente a contagem no receptor; comprovar em testes que o harness não registra o marcador.
- [ ] 2.2 Exercitar clipboard, arraste e seletor/upload com interação real no Windows e arquivo temporário sintético; registrar resultado individual por canal e manter como “sem evidência” quando o controle não puder ser observado.
- [ ] 2.3 Implementar ou configurar bloqueio para canais de transferência que não tenham controle demonstrável; verificar que não há entrega ao receptor e documentar limitações da evidência automatizada.
- [ ] 2.4 Documentar procedimentos manuais reproduzíveis e estados de cobertura de digitação, clipboard, arraste e upload no README; confirmar que nenhum dado ou arquivo real é necessário.

## 3. Permissões de mídia

- [ ] 3.1 Adicionar tentativas locais de microfone, câmera e captura de tela com evidência apenas do tipo e decisão; comprovar que nenhuma amostra ou stream é mantida.
- [ ] 3.2 Negar por padrão cada solicitação de mídia no adaptador JCEF e verificar no smoke real que a página não obtém stream; se a decisão não for observável, classificar o canal como “sem evidência” e indisponível.
- [ ] 3.3 Adicionar testes do resultado de permissão e atualizar a matriz do README com versão JCEF, plataforma, evidência e pendências por recurso.

## 4. Integração e validação

- [ ] 4.1 Integrar os novos casos ao harness sem alterar a evidência existente de navegação; verificar que as contagens dos receptores seguem em zero para canais negados.
- [ ] 4.2 Executar `mvnw -B clean verify` com JDK 21 e o smoke JCEF em sessão gráfica Windows; registrar resultados reais separadamente de testes simulados e deixar qualquer canal sem evidência bloqueado.
- [ ] 4.3 Executar `openspec validate validar-canais-dados-e-permissoes-jcef --strict` e conferir `git diff --check` antes de marcar a change pronta.

