# MGS UI · Template corporativo 1.0

Base em HTML, CSS e JavaScript puro, derivada do painel do MGS AI v6. Os ícones SVG e estilos estão no pacote. Não há CDN, bibliotecas de interface ou compilação obrigatória.

## Por onde começar

| Objetivo | Arquivo ou pasta |
|---|---|
| Conhecer a interface | [demo/index.html](demo/index.html) |
| Criar um sistema | Copie a pasta [base](base) para seu repositório |
| Copiar componentes | Abra **Interface → Componentes** na demonstração |
| Criar uma tela nova | [Tutorial de desenvolvimento](docs/DESENVOLVIMENTO.md) e [módulo Produtos](exemplos/produtos.js) |
| Integrar com um projeto Java | [Exemplo com Spring Boot e Thymeleaf](docs/SPRING.md) |
| Conferir o pacote | [Testes](tests/verificar.cjs) |

Extraia o ZIP antes de abrir os arquivos. Os dois projetos funcionam separados. Abra o `index.html` da pasta desejada em um navegador atual. Para testar persistência e cópia de código em uma origem HTTP estável, prefira o Docker.

## Executar com Docker

No diretório deste README, com Docker e o plugin Compose instalados, execute

```sh
docker compose up -d --build
```

Abra [http://localhost:8081](http://localhost:8081). O serviço usa um contêiner Nginx, com acesso local. A porta 8081 permite manter a demonstração do MGS AI na 8080.

Para servir a base mínima, copie `.env.example` para `.env` e defina `MGS_PASTA=base`. Você também pode trocar `MGS_PORTA`. Execute novamente o comando de inicialização após trocar o projeto ou editar os arquivos. A imagem contém apenas a pasta escolhida.

```sh
docker compose config
docker compose ps
docker compose logs --tail=50 web
docker compose down
```

Os comandos acima exibem a configuração, consultam o serviço, mostram os registros e encerram o contêiner, nessa ordem. Se preferir testar sem Docker e tiver Python 3, use `python -m http.server 8081 --bind 127.0.0.1 --directory demo`. No Linux, o executável pode se chamar `python3`.

## Roteiro de demonstração

1. Em **Visão geral**, mude o período. Clique em um cartão, em uma data no gráfico ou na legenda de situação para abrir a lista filtrada. Em **Solicitações**, clique em **Limpar** para ver todos os registros.
2. Inclua uma solicitação. Clique no assunto para ver detalhes e editar. Teste a busca, a ordenação, a paginação e a exportação. O CSV inclui todas as páginas filtradas.
3. Em **Colaboradores**, tente repetir um e-mail ou excluir uma pessoa com solicitações vinculadas. Para manter o histórico, edite a situação para **Inativo**. A pessoa sai da lista de novos solicitantes.
4. Confira os eventos em **Auditoria**. No perfil, selecione **Trocar perfil** e escolha Ana Ribeiro para navegar em modo de consulta. Alex Silva permite editar os cadastros. A demonstração inicia como Alex.
5. Use **Ctrl+K** ou **⌘K** para buscar uma página. Explore **Componentes**, **Formulários**, **Ícones** e **Páginas**. A tela de login também está em **Páginas**.
6. Em **Configurações**, ajuste o tamanho da página ou restaure os exemplos iniciais. Restaurar substitui as alterações locais da demonstração.

## Como interpretar os dados

Os períodos consideram o dia atual e os dias anteriores, conforme o relógio do navegador. O gráfico agrupa solicitações pela data de criação. A curva verde mostra quantas das solicitações criadas em cada dia já estão concluídas. A tabela por departamento usa o departamento registrado no chamado. Os dados iniciais são criados no primeiro acesso. Para gerar um novo período de exemplo, restaure os dados.

A demonstração usa `localStorage` na chave `mgs-ui:demo:v1`. Se o navegador impedir a gravação, as alterações continuam em memória somente na aba atual. A base mínima exibe um registro temporário, sem persistência. O formulário de fornecedor serve apenas para revisão e não transmite arquivos.

**Use dados fictícios.** Login, troca de perfil e histórico são exemplos visuais. Não há autenticação AD, autorização real, banco, API ou trilha de auditoria protegida. A aplicação volta ao perfil administrador ao abrir diretamente o painel. Para produção, conecte os controles ao servidor.

## Validação

Com Node.js 20 ou mais recente, execute `node tests/verificar.cjs` na raiz. O script usa apenas módulos nativos. Ele confere referências de arquivos, renderização das rotas em um DOM simulado, ações, filtros, métricas e o exemplo de produtos. Para verificar os fluxos no navegador, siga o roteiro acima.
