# Design

## Context

Consulte `proposal.md` para a motivação e as duas specs delta para os resultados observáveis esperados. A pasta `browser/` não contém código. Há um esqueleto Spring independente em `sistema/`, que não deve receber dependência do navegador nem dos binários proprietários.

## Goals / Non-Goals

**Goals:**

- Confirmar inicialização do JavaFX com Chromium real por JCEF quando os artefatos nativos da plataforma estiverem disponíveis.
- Exercitar política de navegação em destinos locais controlados, incluindo redirecionamento para destino negado.
- Medir no receptor HTTP local se o fluxo de teste entregou conteúdo antes ou depois da liberação.
- Manter o núcleo da prova executável com adaptador simulado quando os binários nativos JCEF estiverem indisponíveis, reportando essa diferença.

**Non-Goals:**

- Entregar o navegador corporativo completo, abas independentes, login, OIDC, portal ou empacotadores.
- Afirmar cobertura de digitação, colagem, arraste, upload, iframes, WebSockets, áudio, compartilhamento de tela ou qualquer canal ainda não testado.
- Permitir navegação geral na internet ou distribuir os binários nativos sem revisar suas licenças e avisos.

## Decisions

### Módulo desktop isolado em `browser/`

Criar um projeto Maven independente para a prova, com Java 21 e JavaFX. O ponto de entrada JavaFX coordena janela e ciclo de vida; a integração JCEF fica atrás de uma interface pequena de mecanismo/sessão de navegador. JCEF expõe um componente Swing, portanto a prova o hospeda via `SwingNode` e coordena o ciclo de vida sem bloquear a thread JavaFX ou a Event Dispatch Thread do Swing. Isso mantém o servidor separado dos binários nativos do navegador.

**Alternativas consideradas:** colocar a prova em `sistema/`, usar JavaFX WebView ou manter JxBrowser. A primeira mistura desktop com o servidor, JavaFX WebView não satisfaz a decisão por Chromium embutido e JxBrowser requer uma licença comercial/evaluation que não está disponível para este projeto.

### Política de destinos explícita e deny-by-default

Configurar uma lista curta de origens locais de teste e avaliar esquema, host e porta do destino antes de navegar. Reavaliar cada navegação observada, inclusive a URL final após redirecionamento. Não usar correspondência textual parcial de URL. Nesta prova, destinos externos à lista são negados.

**Alternativa considerada:** liberar qualquer URL e bloquear somente hosts conhecidos. Isso não demonstra a regra de negação por padrão definida para o produto.

### Receptor local separado do conteúdo web

Executar uma página controlada e um receptor instrumentado apenas em loopback. O harness mantém o conteúdo de teste fora do receptor até receber uma liberação explícita; antes disso, o receptor não pode contabilizar payload. Após a liberação, encaminha um identificador/conteúdo sintético e contabiliza a requisição. A evidência usa contagem e estado, sem texto sensível.

O resultado demonstra o comportamento do fluxo controlado do harness. Não comprova que formulários arbitrários de sites, scripts, uploads ou canais indiretos estejam interceptados; cada um exige prova específica antes de qualquer habilitação.

**Alternativa considerada:** expor uma ponte JavaScript privilegiada à página. Rejeitada porque uma página externa não deve obter acesso direto a funções privilegiadas do desktop.

### Adaptador real e adaptador de prova

Definir uma porta comum para o mecanismo de navegação e manter implementações real (JCEF) e simulada para cenários automatizáveis. A simulação não conta como prova com Chromium. Fixar versões compatíveis somente após confirmar requisitos do Maven, plataforma e documentação do JCEF/CEF; registrar as licenças dos componentes nativos e não tratar a ausência de licença JxBrowser como um requisito do novo fluxo.

**Alternativa considerada:** espalhar chamadas JCEF pela UI. Rejeitada porque acopla a moldura JavaFX a APIs nativas, dificulta testes e torna atualizações do Chromium mais arriscadas.

## Risks / Trade-offs

- **[Artefatos JCEF/CEF, dependências nativas ou distribuição indisponíveis] →** manter o adaptador isolado, validar a parte simulada e marcar a prova com Chromium real como bloqueada, sem alegar aceite completo.
- **[Integração SwingNode apresenta problemas de foco, renderização ou concorrência entre threads] →** manter toda alteração JavaFX na thread JavaFX e criação/uso do componente Swing na Event Dispatch Thread; registrar incompatibilidades observadas como bloqueios da prova.
- **[Política da prova cobre só navegação principal] →** usar somente origens locais e declarar explicitamente canais ainda não cobertos; não inferir segurança de tráfego de subrecursos.
- **[O teste de transferência cobre apenas o harness controlado] →** registrar as fronteiras do experimento e não habilitar sites pessoais ou uso produtivo com base nessa evidência.
- **[Dependências JavaFX variam por plataforma] →** fixar versões e documentar a plataforma efetivamente verificada; não declarar suporte multiplataforma sem execução em cada alvo.

## Migration Plan

Não há migração de dados nem alteração do servidor. Criar e executar o módulo isolado em `browser/`; se os artefatos nativos JCEF não puderem ser resolvidos, manter o resultado como pendente. A remoção do protótipo consiste em excluir somente o módulo da prova, sem afetar `sistema/`.
