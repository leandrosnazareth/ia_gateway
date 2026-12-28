# controle-carga-llama-local Specification

## Purpose

TBD - created by archiving change limitar-carga-llama-local. Update Purpose after archive.

## Requirements

### Requirement: Limite de chamadas simultâneas ao Llama local
O servidor SHALL limitar o número de chamadas simultâneas ao gateway do Llama local, com um limite global e um limite por colaborador, ambos definidos na configuração do servidor.

#### Scenario: Chamadas dentro do limite
- **WHEN** o número de chamadas em andamento está abaixo dos limites global e do colaborador
- **THEN** a chamada segue ao gateway sem esperar

#### Scenario: Colaborador acima do próprio limite
- **WHEN** um colaborador já tem o máximo de chamadas em andamento e envia outra
- **THEN** a nova chamada espera na fila ou é recusada, e as chamadas dos outros colaboradores não são afetadas

#### Scenario: Limite global atingido
- **WHEN** o limite global está ocupado e um colaborador envia uma chamada
- **THEN** a chamada entra na fila local

### Requirement: Fila local limitada
O servidor SHALL manter uma fila local com tamanho máximo e tempo máximo de espera. Quando a fila está cheia ou a espera esgota, o servidor MUST recusar a chamada com erro de carga e MUST NOT chamar o gateway.

#### Scenario: Chamada atendida depois de esperar
- **WHEN** uma chamada espera na fila e uma vaga abre antes do tempo máximo
- **THEN** a chamada segue ao gateway e o tempo de espera é registrado

#### Scenario: Fila cheia
- **WHEN** a fila já tem o número máximo de chamadas esperando
- **THEN** o servidor responde "ocupado" de imediato e o gateway não é chamado

#### Scenario: Espera esgotada
- **WHEN** a chamada espera mais que o tempo máximo
- **THEN** o servidor responde "ocupado" e retira a chamada da fila

#### Scenario: Vaga liberada em qualquer desfecho
- **WHEN** uma chamada termina com sucesso, erro ou tempo esgotado
- **THEN** a vaga é liberada e a próxima chamada da fila pode seguir

### Requirement: Recusa por carga não gera rota externa nem repetição
Uma recusa por carga SHALL ser reportada ao colaborador como indisponibilidade temporária. O servidor MUST NOT repetir a chamada automaticamente e MUST NOT usar rota externa.

#### Scenario: Servidor ocupado
- **WHEN** o servidor recusa a chamada por fila cheia ou espera esgotada
- **THEN** a resposta indica que o destino está ocupado e nenhuma requisição é feita a outro destino

### Requirement: Teto de tokens de resposta definido pelo servidor
O servidor SHALL enviar ao gateway um teto de tokens de resposta vindo da configuração. O cliente MUST NOT conseguir alterar esse teto.

#### Scenario: Teto enviado ao gateway
- **WHEN** uma chamada autorizada segue ao gateway
- **THEN** a requisição ao gateway leva o teto configurado de tokens de resposta

#### Scenario: Cliente tenta mudar o teto
- **WHEN** a requisição do cliente traz um campo de limite de tokens
- **THEN** o servidor rejeita a requisição e não chama o gateway

### Requirement: Espera registrada sem conteúdo
O registro de cada chamada SHALL incluir o tempo de espera na fila e MUST NOT incluir texto de mensagens ou respostas.

#### Scenario: Chamada que esperou
- **WHEN** uma chamada espera na fila e é concluída
- **THEN** o registro tem a duração e o tempo de espera, sem conteúdo

#### Scenario: Chamada recusada por carga
- **WHEN** uma chamada é recusada por carga
- **THEN** o registro tem o resultado de recusa e o tempo esperado, sem conteúdo
