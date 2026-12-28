## ADDED Requirements

### Requirement: Integração real verificada antes de ser declarada
O projeto SHALL tratar a integração com o Llama local como verificada somente depois de um teste contra o LiteLLM e o Ollama reais, com versão do LiteLLM fixa e registrada. Resultados com gateway simulado MUST NOT ser apresentados como verificação real.

#### Scenario: Teste real com gateway e modelo disponíveis
- **WHEN** o teste real roda com `IA_GATEWAY_REAL_URL` definida, o gateway saudável e o modelo instalado
- **THEN** a verificação de saúde tem sucesso e uma mensagem fictícia recebe uma resposta não vazia

#### Scenario: Teste real sem infraestrutura
- **WHEN** `IA_GATEWAY_REAL_URL` não está definida
- **THEN** o teste real não roda e o registro do change mantém a integração real como não verificada

#### Scenario: Versão do gateway fixa
- **WHEN** o Compose do gateway é validado
- **THEN** a imagem do LiteLLM usa uma versão fixa e registrada, sem a tag `latest`

### Requirement: Porta do Ollama não exposta a outros clientes
A infraestrutura SHALL permitir que apenas o host do LiteLLM alcance a porta do Ollama, e o change MUST registrar como isso foi verificado.

#### Scenario: Acesso de outro host
- **WHEN** um host que não é o do LiteLLM tenta conectar à porta do Ollama
- **THEN** a conexão é recusada ou descartada

### Requirement: Registro de mensagens desligado no gateway real
O LiteLLM real SHALL não registrar o texto de mensagens e respostas, e a verificação MUST ser feita na versão fixada.

#### Scenario: Conferência dos registros do gateway
- **WHEN** uma mensagem fictícia é enviada e os registros do LiteLLM são inspecionados
- **THEN** o texto da mensagem e da resposta não aparece nos registros
