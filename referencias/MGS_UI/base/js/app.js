'use strict'
// Este é o ponto de partida do seu sistema. Renomeie a marca ao final do arquivo.
const usuario = {name: 'Alex Silva', role: 'Administrador'}

function inicio() {
  return MGS.title('Início', 'Área de trabalho') +
    `<section class="box">
      <h2>Meu sistema</h2>
      <p class="pad">Bem-vindo, ${MGS.esc(usuario.name)}.</p>
      <div class="btns pad">
        ${MGS.goLink('modulo', 'Abrir módulo', 'layers', 'primary')}
      </div>
    </section>`
}

function modulo() {
  return MGS.title('Meu módulo', 'Cadastros e consultas') +
    `<section class="box">
      ${MGS.empty('Nenhum registro', 'Comece incluindo o primeiro registro.',
        MGS.act('novo', 'Novo registro', 'plus', 'primary'))}
    </section>`
}

// Inclua novos objetos no array para montar o menu e as rotas.
const pages = [
  {group: 'Sistema', id: 'inicio', name: 'Início', icon: 'home', view: inicio},
  {group: 'Sistema', id: 'modulo', name: 'Meu módulo', icon: 'layers', view: modulo}
]

// Registre aqui as ações dos botões criados com MGS.act e MGS.tool.
const handlers = {
  profile() {
    MGS.dialog('Minha conta', '<div class="pad">' + MGS.person(usuario.name) + '</div>')
  },
  novo() {
    MGS.dialog('Novo registro', `<form id="cadastro">
      <label>Nome<input required name="nome" maxlength="80" pattern=".*[^ ].*" autofocus></label>
      <p class="pad">Este exemplo exibe o registro até você mudar de página.</p>
      ${MGS.actions('Adicionar')}
    </form>`)
    MGS.$('cadastro').onsubmit = event => {
      event.preventDefault()
      const nome = event.target.elements.nome.value.trim()
      if (!nome) return
      // Troque a atualização visual pela chamada ao seu serviço.
      MGS.$('out').innerHTML = MGS.title('Meu módulo', 'Cadastros e consultas') +
        '<section class="box"><h2>Registros</h2>' +
        MGS.table(['Nome'], '<tr><td>' + MGS.esc(nome) + '</td></tr>') + '</section>'
      MGS.close()
      MGS.toast('Registro adicionado à visualização.')
    }
  }
}

MGS.start({
  brand: 'MGS',
  product: 'Base',
  user: () => usuario,
  pages,
  handlers
})
