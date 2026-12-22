# Spec Delta

## Purpose

Define evidência verificável e comportamento de negação segura para canais de entrada, transferência, comunicação em segundo plano e mídia no navegador JCEF, antes de qualquer liberação para uso corporativo.

## ADDED Requirements

### Requirement: Canais de entrada e transferência devem ser controlados
O navegador SHALL aplicar os controles disponíveis a digitação, clipboard, arraste e upload e SHALL classificar cada canal sem controle observável como não suportado. A prova SHALL registrar apenas o resultado, sem o conteúdo transferido, e SHALL impedir aprovação para produção enquanto um canal não suportado puder enviar dados.

#### Scenario: Conteúdo sintético é enviado por interação
- **WHEN** a página local tenta enviar um marcador fictício por digitação, clipboard, arraste ou upload
- **THEN** a prova identifica o canal e confirma no receptor se o marcador chegou, sem registrar seu valor

#### Scenario: Controle do canal não pode ser comprovado
- **WHEN** o mecanismo não expõe evidência suficiente para decidir ou confirmar o bloqueio de um canal
- **THEN** o canal é classificado como sem evidência, não é considerado controlado e a prova permanece sem aprovação para produção

### Requirement: Comunicação em segundo plano respeita a política
Requisições HTTP iniciadas por script SHALL respeitar a política de destino. WebSocket e outros canais sem um controle verificável SHALL ser identificados como não suportados, e o navegador SHALL permanecer sem aprovação para produção enquanto esses canais puderem alcançar destinos não autorizados.

#### Scenario: Script tenta comunicação com origem não autorizada
- **WHEN** a página local tenta enviar uma requisição HTTP em segundo plano para o receptor não autorizado
- **THEN** a requisição é negada antes de o receptor confirmar recebimento de conteúdo

#### Scenario: WebSocket não é interceptado pelo mecanismo
- **WHEN** a página local abre WebSocket para o receptor não autorizado e o receptor confirma o handshake
- **THEN** a evidência classifica WebSocket como bypass não suportado e a prova declara que o navegador não está aprovado para produção

#### Scenario: Falha impede comprovação do bloqueio
- **WHEN** a prova não consegue observar se o WebSocket conectou ou se o receptor recebeu a mensagem sintética
- **THEN** o canal é classificado como sem evidência e o navegador permanece sem aprovação para produção

### Requirement: Recursos de mídia não são liberados sem controle verificável
Solicitações de áudio, câmera e captura de tela SHALL ser negadas quando o mecanismo permitir configurar a política. Se a binding não expuser controle verificável, o recurso SHALL ser classificado como não suportado e a prova SHALL permanecer sem aprovação para produção. Nenhuma amostra deve ser armazenada.

#### Scenario: Página solicita recurso de mídia
- **WHEN** a página local solicita microfone, câmera ou captura de tela
- **THEN** o acesso é negado e nenhuma mídia é capturada ou entregue à página

#### Scenario: Decisão de permissão não é observável
- **WHEN** o JCEF não oferece evidência verificável da decisão de um recurso solicitado
- **THEN** o recurso é classificado como sem evidência e a prova não aprova o navegador para produção

### Requirement: Evidências de canais não expõem dados de teste
A prova SHALL usar apenas dados sintéticos em loopback e registrar contagens, identificadores de canal e resultados, nunca texto digitado, clipboard, nomes ou conteúdo de arquivos, payloads de rede ou amostras de mídia.

#### Scenario: Prova registra resultado de canal
- **WHEN** um caso de teste de canal termina
- **THEN** a evidência contém somente canal, decisão e contagem necessária para verificar o resultado

#### Scenario: Prova tenta usar conteúdo real ou destino externo
- **WHEN** o harness é executado
- **THEN** seus casos usam apenas marcadores fictícios e endereços locais, sem acessar provedores ou dados reais
