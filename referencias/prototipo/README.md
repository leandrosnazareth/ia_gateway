# MGS AI em Docker

Este pacote contém a versão 6 do protótipo interativo do MGS AI. O Nginx serve os arquivos da pasta `dist` em um contêiner Linux. O primeiro build precisa baixar a imagem base se ela ainda não estiver disponível no computador.

## Iniciar

Use o Docker Desktop com contêineres Linux ou o Docker Engine com Docker Compose v2. Abra o terminal na pasta que contém `compose.yaml`, `Dockerfile` e `dist`. Execute

```sh
docker compose up -d --build
```

Abra [http://localhost:8080](http://localhost:8080). Se o navegador não conectar, tente [http://127.0.0.1:8080](http://127.0.0.1:8080).

Se a porta 8080 estiver ocupada, crie um arquivo chamado `.env` ao lado de `compose.yaml` com a linha `MGS_AI_PORT=8090`. Repita o comando acima e acesse [http://localhost:8090](http://localhost:8090).

## Testar a demonstração

1. Escolha **Ana Ribeiro** e clique em **Entrar com AD**. Os dados já estão preenchidos.
2. Abra **Llama local** ou **Gemini corporativo**. Em **Selecionar agente**, escolha **Conciliação Bancária**, **Contas a Pagar e Receber** ou **Triagem e Recrutamento**. Selecione um exemplo e envie.
3. Em **Meus créditos**, confira os saldos separados. As IAs pessoais não consomem créditos.
4. Use **Trocar perfil** e escolha **Camila Rocha** para testar o acesso restrito ou **Alex Silva** para administrar permissões, agentes, créditos e auditoria.

## Testar a proteção de anexos

1. Entre como **Ana Ribeiro** e abra **Gemini corporativo**. Clique em **Anexar** e selecione **Comunicado.pdf**. Repita com **Folha de pagamento.xlsx**.
2. Aguarde o resultado de cada arquivo. O comunicado fica liberado. A planilha bloqueia a mensagem inteira, sem gastar créditos. Remova a planilha pelo botão × e envie o comunicado.
3. Repita a seleção da planilha no **Llama local**. O anexo fica disponível imediatamente para usuários autorizados e o envio continua sujeito ao saldo local.
4. Entre como **Alex Silva** e abra **Auditoria**. Os registros mostram o motivo do bloqueio ou a quantidade de anexos enviados, sem guardar o nome nem o conteúdo dos arquivos na auditoria.

ChatGPT, Gemini pessoal, Claude e Gemini corporativo usam a mesma regra em todos os agentes disponíveis. A análise dos seis exemplos usa trechos fictícios. Também é possível selecionar vários arquivos do computador, arrastar ou colar arquivos em uma conversa. O protótipo busca padrões em texto UTF-8 de até 2 MB por arquivo. Fora do Llama local, arquivos vazios, ilegíveis ou acima do limite ficam bloqueados. Não há OCR, extração real de PDF ou Office, nem garantia de detecção de dados sensíveis. Use somente arquivos de teste. Todos os envios são simulados.

## Operação

| Tarefa | Comando |
|---|---|
| Conferir estado e porta | `docker compose ps` |
| Ver os registros do Nginx | `docker compose logs --tail=50 mgs-ai` |
| Atualizar a imagem após editar arquivos em dist | `docker compose up -d --build` |
| Parar e remover o contêiner | `docker compose down` |

## Limites da demonstração

O acesso padrão é local. Login, usuários, créditos, regras de proteção de dados, auditoria e respostas são simulados no navegador. As alterações são descartadas ao recarregar a página. A demonstração não acessa o AD, bancos de dados, Ollama nem APIs reais. Use apenas os dados fictícios. O login de demonstração não oferece proteção para publicação na internet.

Origem do protótipo publicado — versão 6, revisão `2cc4036651ea90b6ff630eee6c931d60d6a282cc`.
