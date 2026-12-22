# Spec Delta

## Purpose

Define evidência verificável e comportamento de negação segura para canais de entrada, transferência, comunicação em segundo plano e mídia no navegador JCEF, antes de qualquer liberação para uso corporativo.

## ADDED Requirements

### Requirement: Canais de entrada e transferência devem ser controlados
O navegador SHALL bloquear ou controlar digitação, clipboard, arraste e upload de arquivos conforme a política ativa. Um canal sem evidência de controle SHALL permanecer indisponível, e a prova SHALL registrar apenas o resultado, sem o conteúdo transferido.

#### Scenario: Conteúdo sintético é enviado por interação
- **WHEN** a página local tenta enviar um marcador fictício por digitação, clipboard, arraste ou upload
- **THEN** a prova identifica o canal e confirma no receptor se o marcador chegou, sem registrar seu valor

#### Scenario: Controle do canal não pode ser comprovado
- **WHEN** o mecanismo não expõe evidência suficiente para decidir ou confirmar o bloqueio de um canal
- **THEN** o canal é classificado como sem evidência e permanece indisponível para páginas no navegador da prova

### Requirement: Comunicação em segundo plano respeita a política
Requisições iniciadas por script, incluindo WebSocket, SHALL ser avaliadas pela política de destino. A prova SHALL distinguir conexão negada, conexão permitida e ausência de evidência sem registrar payloads.

#### Scenario: Script tenta comunicação com origem não autorizada
- **WHEN** a página local tenta enviar uma requisição em segundo plano ou abrir um WebSocket para o receptor não autorizado
- **THEN** a conexão é negada antes de o receptor confirmar recebimento de conteúdo

#### Scenario: Falha impede comprovação do bloqueio
- **WHEN** a prova não consegue observar o resultado da conexão ou do receptor
- **THEN** o canal é classificado como sem evidência e não é considerado seguro para liberação

### Requirement: Recursos de mídia negam acesso sem autorização explícita
Solicitações de áudio, câmera e captura de tela SHALL ser negadas por padrão. A prova SHALL registrar somente a decisão e o tipo de recurso, sem capturar ou armazenar mídia.

#### Scenario: Página solicita recurso de mídia
- **WHEN** a página local solicita microfone, câmera ou captura de tela
- **THEN** o acesso é negado e nenhuma mídia é capturada ou entregue à página

#### Scenario: Decisão de permissão não é observável
- **WHEN** o JCEF não oferece evidência verificável da decisão de um recurso solicitado
- **THEN** o recurso é classificado como sem evidência e permanece indisponível

### Requirement: Evidências de canais não expõem dados de teste
A prova SHALL usar apenas dados sintéticos em loopback e registrar contagens, identificadores de canal e resultados, nunca texto digitado, clipboard, nomes ou conteúdo de arquivos, payloads de rede ou amostras de mídia.

#### Scenario: Prova registra resultado de canal
- **WHEN** um caso de teste de canal termina
- **THEN** a evidência contém somente canal, decisão e contagem necessária para verificar o resultado

#### Scenario: Prova tenta usar conteúdo real ou destino externo
- **WHEN** o harness é executado
- **THEN** seus casos usam apenas marcadores fictícios e endereços locais, sem acessar provedores ou dados reais
