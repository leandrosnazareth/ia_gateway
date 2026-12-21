# Desenvolvimento com MGS UI

## Estrutura comum

| Arquivo | Responsabilidade |
|---|---|
| `index.html` | Regiões da página, diálogo, notificação e ordem dos scripts |
| `marca.svg` | Marca do menu e ícone da aba |
| `css/admin.css` | Estilos do painel original do MGS AI |
| `css/ui.css` | Navegação, tabelas, campos, catálogo e ajustes responsivos |
| `css/tema.css` | Variáveis da marca, carregadas por último |
| `js/ui.js` | Objeto MGS, ícones, navegação, diálogos e funções de interface |
| `js/app.js` | Identidade do produto, usuário, rotas e ações do sistema |

A pasta `demo` adiciona os estilos e a ilustração do login original, os dados locais, gráficos, telas de cadastro e catálogo interativo. Não copie as regras de negócio do exemplo para a base se não precisar delas.

## Personalize a base

1. Duplique `base` e abra o seu `index.html`. Execute o projeto sem modificar a ordem dos scripts com `defer`.
2. Troque `brand` e `product` no final de `js/app.js`. Ajuste o título inicial e a cor `theme-color` do HTML. Substitua `marca.svg`, preservando uma proporção próxima a 36 × 40.
3. Edite `--navy`, `--blue`, `--hover` e `--canvas` em `css/tema.css`. Os tons específicos de algumas etiquetas, gráficos e ícones são definidos nos componentes. Em **Componentes**, clique na cor para copiar seu código.
4. Remova as páginas de exemplo que não quiser manter. A primeira posição de `pages` é a rota padrão. Mantenha pelo menos uma página. Se trocar `inicio`, atualize os links que usam essa chave.

## Adicione o módulo de produtos

O arquivo `exemplos/produtos.js` já implementa uma página com tabela, detalhes em modal e exportação CSV. Para adicioná-lo à base, copie esse arquivo para `base/js/produtos.js`.

No `head` de `base/index.html`, carregue os scripts nesta ordem

```html
<script defer src="js/ui.js"></script>
<script defer src="js/produtos.js"></script>
<script defer src="js/app.js"></script>
```

Em `base/js/app.js`, logo antes da chamada final a `MGS.start`, acrescente

```js
pages.push(Produtos.page)
Object.assign(handlers, Produtos.handlers)
```

Recarregue e abra **Gestão → Produtos**. Clique em **Detalhes** na linha de Monitor. O saldo de exemplo é de 12 unidades. O botão **Exportar CSV** gera a planilha com os três itens. Se estiver usando Docker, reconstrua a imagem da pasta `base`.

## Contrato de uma página

```js
const pagina = {
  id: 'fornecedores',
  group: 'Cadastros',
  name: 'Fornecedores',
  icon: 'building',
  view() {
    return MGS.title('Fornecedores', 'Consulte empresas cadastradas.') +
      '<section class="box">' +
      '<label>Empresa <input id="empresa" maxlength="80"></label>' +
      '<p id="resultado" class="pad"></p></section>'
  },
  mount() {
    MGS.$('empresa').oninput = event => {
      MGS.$('resultado').textContent = event.target.value
    }
  }
}
pages.push(pagina)
```

A função `view` retorna HTML. A função opcional `mount` é chamada depois da inserção no documento. Ao trocar de rota, o conteúdo anterior é substituído. Guarde os dados fora do DOM. Use identificadores únicos, sem espaços, de preferência em minúsculas sem acento. A rota acima é `#fornecedores`. As propriedades opcionais `hidden: true` e `full: true` ocultam a rota do menu e apresentam uma página fora do painel, respectivamente.

## API dos componentes

| Uso | Exemplo |
|---|---|
| Localizar um elemento | `MGS.$('resultado')` |
| Escapar valor externo em HTML | `MGS.esc(nome)` |
| Ícone SVG | `MGS.icon('cal', 18)` |
| Etiqueta | `MGS.badge('Ativo', 'green')` |
| Avatar e nome | `MGS.person('Ana Ribeiro', 'blue')` |
| Botão de ação | `MGS.act('editar', 'Editar', 'edit', 'primary', 12)` |
| Botão só com ícone | `MGS.tool('editar', 'Editar fornecedor', 'edit', 12)` |
| Link entre páginas | `MGS.goLink('inicio', 'Voltar')` |
| Cabeçalho | `MGS.title('Pedidos', 'Pedidos do mês', botao)` |
| Indicador | `MGS.card('Pedidos', 12, 'Hoje', 'log', 'blue')` |
| Tabela | `MGS.table(['Código', 'Nome'], linhasHTML)` |
| Barra de progresso | `MGS.bar(65)` |
| Sem dados | `MGS.empty('Lista vazia', 'Crie um registro.', botao)` |
| Diálogo | `MGS.dialog('Detalhes', corpoHTML, true)` |
| Ações de formulário | `MGS.actions('Salvar')` |
| Notificação temporária | `MGS.toast('Registro salvo.')` |
| Fechar diálogo | `MGS.close()` |
| Recriar a página atual | `MGS.render()` |
| Exportar | `MGS.csv('itens', ['Nome'], [['Monitor']])` |

Use valores fixos para nomes de ações, classes e ícones. Ações recebem o identificador como texto e o elemento acionado como segundo argumento. Para editar o registro 12, registre o manipulador antes de iniciar o aplicativo

```js
handlers.editar = (id, botao) => {
  MGS.dialog('Editar fornecedor', '<p>Registro ' + MGS.esc(id) + '</p>')
}
```

Para confirmação de exclusão, use uma função que atualize o modelo e depois chame `MGS.render()`. Os textos do título e da mensagem da confirmação já são escapados.

```js
MGS.confirmAction('Excluir?', 'Esta operação remove o registro.', () => {
  MGS.toast('Exclusão confirmada.')
}, 'Excluir')
```

## Integração e testes

As funções que recebem HTML, como `table`, `title`, `badge`, `card` e o corpo de `dialog`, aceitam marcação intencional. Para dados externos em texto ou atributos comuns entre aspas, prefira `textContent` ou aplique `MGS.esc` a cada valor antes da interpolação. Valide URLs e tipos separadamente. Não insira conteúdo externo em nomes de ações, estilos ou scripts.

A busca da lista e a paginação da demonstração operam em memória. Com muitos registros, mova filtros, ordenação, totais e paginação para a API. Defina autorização por operação no servidor e trate respostas de validação e indisponibilidade. A exportação deve respeitar os mesmos filtros e acessos.

Para revisar uma página nova, teste com teclado, menu recolhido, textos longos, dados vazios, falha de gravação e perfil de consulta. Verifique se URLs diretas funcionam após recarregar e se é possível fechar o diálogo com Esc.
