# Design

## Context

A prova atual usa um servidor HTTP local, marcadores sintéticos, contadores sem conteúdo e smoke test visual no JCEF 152. Ela já cobre navegação, download e alguns esquemas; ainda não há harness para WebSocket, transferência por arquivo/clipboard nem solicitações de mídia. Consulte `proposal.md` e `specs/jcef-sensitive-channel-control/spec.md` para motivação e comportamento exigido.

## Goals / Non-Goals

**Goals:**

- Ampliar o harness sem adicionar tráfego externo, dados reais ou dependências de provedores.
- Medir cada canal de forma independente no Chromium real e classificar evidência observável.
- Manter recursos de mídia negados e canais sem controle verificável indisponíveis.
- Registrar o bypass WebSocket observado como impeditivo de aprovação para produção, sem alegar que o adaptador o bloqueou.

**Non-Goals:**

- Liberar uploads, clipboard, mídia ou conexões externas para uso de produção.
- Tratar eventos JavaScript sintéticos como prova de controle de entrada nativa do Windows.
- Validar política corporativa, dispositivos físicos, Ubuntu ou provedores de IA nesta change.

## Decisions

1. **Usar receptores locais separados por canal.** A página de teste e os receptores ficam em `127.0.0.1` com portas efêmeras. HTTP mede contagens sem ler ou persistir corpos; WebSocket usa um receptor mínimo de loopback que confirma apenas handshake e número de mensagens. Isso evita dependência externa e separa as vias de transporte.

2. **Separar execução automatizada de evidência interativa.** O smoke automatiza fluxos que não exigem interação nativa. Digitação, clipboard, arraste e seletor de arquivos só serão considerados cobertos quando houver uma ação real ou callback nativo observável no Windows; disparar eventos DOM não basta. Quando a sessão gráfica ou API do JCEF não permitir medição confiável, documentar “sem evidência” e manter o canal indisponível.

3. **Não solicitar mídia sem uma negação configurada.** A prova verifica primeiro se a binding aceita configurar preferências de bloqueio. Só quando essa configuração puder ser confirmada são exercitados microfone e câmera; captura de tela requer gesto real e fica em roteiro interativo. Se a configuração não for suportada, nenhuma solicitação de hardware é feita e os canais ficam sem evidência e sem aprovação para produção.

4. **Medir resultado sem registrar conteúdo.** Receptores validam apenas se houve tentativa e quantas mensagens/bytes atravessaram o limite; os corpos são descartados sem log, arquivo ou retorno de conteúdo. Marcadores aleatórios de teste não incluem valores pessoais.

5. **Classificar os resultados sem inferência otimista.** Cada canal recebe estado `controlado`, `bloqueado` ou `sem evidência`, junto à plataforma e versão testadas. Ausência de callback, timeout ou falha do harness não equivale a bloqueio. A matriz do README deixa explícito que evidência Windows não comprova Ubuntu.

6. **Tratar o WebSocket observado como bypass.** No JCEF 152, o smoke real confirmou que o handshake WebSocket chega ao receptor sem callback Java de bloqueio. A change registra esse resultado como não suportado e impede a aprovação do navegador para produção. Bloqueio estrutural por proxy ou integração nativa fica fora deste incremento e exige uma decisão arquitetural própria.

Alternativas consideradas: usar mocks para todas as interações (rejeitado porque não demonstra comportamento do Chromium real); enviar dados para um serviço remoto (rejeitado por privacidade e reprodutibilidade); inferir bloqueio por ausência de erro na página (rejeitado porque não comprova o que o receptor recebeu).

## Risks / Trade-offs

- [Interações do clipboard, arraste e seletor variam por sessão e desktop] → separar a execução manual da automatizada e não marcar canal coberto sem ação observável.
- [Uma dependência WebSocket pode ampliar o projeto da prova] → preferir receptor mínimo baseado em APIs do JDK; qualquer dependência adicional precisa de justificativa e versão fixa.
- [Callbacks de permissão podem variar entre versões CEF/JCEF] → fixar a versão da prova e registrar quando a decisão não puder ser observada.
- [Um receptor pode acidentalmente expor conteúdo] → descartar corpos no ponto de leitura e testar/documentar somente contagens e estados.

## Migration Plan

Não há migração de dados. Implementar no módulo isolado `browser/`, executar testes automatizados e smoke real com JDK 21 em sessão gráfica Windows, atualizar a matriz do README e validar OpenSpec. Em caso de falha, reverter somente o harness e manter os canais sem evidência indisponíveis. Ubuntu permanece pendente.
