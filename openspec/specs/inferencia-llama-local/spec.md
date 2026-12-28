# inferencia-llama-local Specification

## Purpose

TBD - created by archiving change conectar-llama-local-via-litellm. Update Purpose after archive.

## Requirements

### Requirement: Autorização do Llama local no servidor
O servidor SHALL autorizar cada envio ao Llama local usando o colaborador autenticado e a permissão persistida para o destino `LLAMA_LOCAL`, antes de qualquer chamada ao gateway. A decisão MUST NOT depender de dados enviados pelo cliente.

#### Scenario: Colaborador com permissão envia mensagem
- **WHEN** um colaborador autenticado com a permissão `LLAMA_LOCAL` liberada envia uma mensagem válida
- **THEN** o servidor encaminha a mensagem ao gateway e devolve a resposta

#### Scenario: Colaborador sem permissão
- **WHEN** um colaborador autenticado sem a permissão `LLAMA_LOCAL` envia uma mensagem
- **THEN** o servidor responde com acesso negado e não chama o gateway

#### Scenario: Colaborador não provisionado
- **WHEN** uma identidade autenticada sem registro de colaborador envia uma mensagem
- **THEN** o servidor responde com acesso negado e não chama o gateway

#### Scenario: Requisição sem autenticação ou sem CSRF
- **WHEN** a requisição chega sem sessão autenticada ou sem token CSRF válido
- **THEN** o servidor a rejeita e não chama o gateway

### Requirement: Rota e modelo definidos pelo servidor
O servidor SHALL enviar ao gateway apenas o alias estável `llama-local`, com endereço e credencial vindos de configuração do servidor. O cliente MUST NOT conseguir escolher URL, modelo ou parâmetros do gateway.

#### Scenario: Cliente tenta indicar modelo ou endereço
- **WHEN** a requisição traz campos de modelo, URL ou parâmetros do gateway
- **THEN** o servidor ignora ou rejeita esses campos e usa somente o alias `llama-local` configurado

#### Scenario: Mensagem inválida
- **WHEN** a mensagem está vazia ou excede o tamanho máximo configurado
- **THEN** o servidor rejeita a requisição sem chamar o gateway

### Requirement: Falha do Llama local não vai para rota externa
O sistema SHALL tratar Ollama e LiteLLM indisponíveis ou lentos como falha do destino local. Nenhuma falha do Llama local MUST resultar em requisição a Gemini, nuvem ou outra rota externa, e a configuração do LiteLLM MUST NOT declarar destino alternativo para o alias `llama-local`.

#### Scenario: Ollama indisponível
- **WHEN** o gateway devolve erro porque o Ollama não responde
- **THEN** o servidor responde ao colaborador com erro de indisponibilidade do destino local e nenhuma requisição externa é feita

#### Scenario: Tempo limite excedido
- **WHEN** o gateway não responde dentro do tempo limite configurado
- **THEN** o servidor encerra a chamada, responde com erro de tempo esgotado e não repete a chamada automaticamente

#### Scenario: Configuração sem fallback
- **WHEN** a configuração do LiteLLM do projeto é validada
- **THEN** o alias `llama-local` aponta somente ao endereço do Ollama configurado, sem lista de alternativas

### Requirement: Registro sem conteúdo
O servidor SHALL registrar para cada chamada apenas metadados: colaborador, destino, modelo efetivo, resultado, duração e identificador de correlação. O servidor MUST NOT gravar o texto das mensagens, das respostas, nem credenciais, em logs ou no banco.

#### Scenario: Chamada concluída
- **WHEN** uma chamada termina com sucesso ou erro
- **THEN** existe um registro com os metadados e nenhum texto de mensagem ou resposta

#### Scenario: Erro do gateway com corpo
- **WHEN** o gateway devolve um erro que contém trechos da mensagem
- **THEN** o log do servidor guarda somente o código e a categoria do erro

### Requirement: Estado de disponibilidade na home
A home do colaborador SHALL mostrar "Integração disponível" para o Llama local somente quando a verificação de saúde do gateway e do modelo `llama-local` tiver sucesso recente, e "Integração indisponível" nos demais casos. Os outros destinos MUST continuar como indisponíveis. A disponibilidade MUST NOT substituir o estado de acesso liberado ou não liberado.

#### Scenario: Gateway saudável e acesso liberado
- **WHEN** a verificação de saúde tem sucesso e o colaborador tem acesso liberado
- **THEN** a home mostra "Acesso liberado" e "Integração disponível" para o Llama local

#### Scenario: Gateway fora do ar
- **WHEN** a verificação de saúde falha
- **THEN** a home mostra "Integração indisponível" para o Llama local e o restante da página continua funcionando

#### Scenario: Acesso não liberado com gateway saudável
- **WHEN** a verificação de saúde tem sucesso e o colaborador não tem acesso liberado
- **THEN** a home mostra "Acesso não liberado" e não oferece envio ao Llama local

### Requirement: Provedor simulado não vale como integração real
Testes automatizados SHALL usar um servidor simulado do gateway com dados fictícios. O resultado simulado MUST NOT ser apresentado como integração real verificada com o Ollama.

#### Scenario: Teste com servidor simulado
- **WHEN** os testes de inferência rodam sem o Ollama real
- **THEN** o relatório do change indica que a integração real está não verificada
