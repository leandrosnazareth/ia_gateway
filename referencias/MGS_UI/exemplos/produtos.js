// Carregue antes de js/app.js e registre Produtos.page e Produtos.handlers.
'use strict'
const Produtos = (() => {
  const estoque = [
    {id:1, nome:'Monitor', quantidade:12},
    {id:2, nome:'Teclado', quantidade:30},
    {id:3, nome:'Mouse', quantidade:16}
  ]

  function view() {
    const linhas = estoque.map(p => `<tr>
      <td>${p.id}</td><td>${MGS.esc(p.nome)}</td><td>${p.quantidade}</td>
      <td>${MGS.act('verProduto', 'Detalhes', 'right', 'link', p.id)}</td>
    </tr>`).join('')
    return MGS.title('Produtos', 'Itens disponíveis em estoque',
      MGS.act('exportarProdutos', 'Exportar CSV', 'down')) +
      '<div class="box"><h2>Estoque</h2>' +
      MGS.table(['Código','Produto','Quantidade',''], linhas) + '</div>'
  }

  const handlers = {
    verProduto(id) {
      const p = estoque.find(item => item.id === Number(id))
      if (p) MGS.dialog(p.nome, `<p class="pad">Estoque atual de ${p.quantidade} unidades.</p>`)
    },
    exportarProdutos() {
      MGS.csv('estoque',['Código','Produto','Quantidade'],
        estoque.map(p => [p.id,p.nome,p.quantidade]))
    }
  }

  return {
    page: {group:'Gestão', id:'produtos', name:'Produtos', icon:'box', view},
    handlers
  }
})()
