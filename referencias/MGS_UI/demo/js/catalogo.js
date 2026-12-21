'use strict'
// Exemplos executáveis e os trechos que os produzem.
function snippet(code){
  return `<div class="snippet"><div class="between"><small>Exemplo de uso</small>${act('copyCode','Copiar','copy','link')}</div><pre><code>${esc(code)}</code></pre></div>`
}
function demo(label,html,code){
  return `<article class="box sample"><h2>${esc(label)}</h2><div class="preview">${html}</div>${snippet(code)}</article>`
}
const palette=[['Navegação','#101f3c'],['Principal','#2655d8'],['Sucesso','#068576'],['Atenção','#f2a536'],['Erro','#b43344'],['Secundária','#6345bc']]
function components(){
  return title('Componentes','Experimente os controles e copie os exemplos para a sua página.')+`
  <section class="box"><h2>Paleta de cores</h2><div class="palette">${palette.map(([label,hex])=>`<button data-do="copy" data-id="${hex}" title="Copiar ${hex}"><i style="background:${hex}"></i>${label}<small>${hex}</small></button>`).join('')}</div></section>
  <div class="grid two pad">
    ${demo('Botões',`<div class="btns">${act('saved','Salvar','check','primary')}${act('popup','Detalhes','file')}${act('confirm','Excluir','trash','danger')}<button disabled>Inativo</button></div>`,
    "MGS.act('saved', 'Salvar', 'check', 'primary')\nMGS.act('popup', 'Detalhes', 'file')\nMGS.act('confirm', 'Excluir', 'trash', 'danger')\n// Registre as ações em handlers.")}
    ${demo('Situações e avatares',`<div class="btns">${statusList.map(statusBadge).join('')}</div><div class="row pad">${person('Ana Ribeiro')}${avatar('Bruno Costa','green')}</div>`,
    "MGS.badge('Concluída', 'green')\nMGS.person('Ana Ribeiro')\nMGS.avatar('Bruno Costa', 'green')")}
    ${demo('Indicador',card('Pedidos em aberto',24,'Atualizado hoje','log','purple'),
    "MGS.card('Pedidos em aberto', 24,\n  'Atualizado hoje', 'log', 'purple')")}
    ${demo('Progresso',`<label for="progress">Processamento · <b id="progressValue">65%</b></label><div id="bar">${bar(65)}</div><input aria-label="Percentual" id="progress" type="range" value="65" oninput="document.getElementById('bar').innerHTML=MGS.bar(+this.value);document.getElementById('progressValue').textContent=this.value+'%'">`,
    "MGS.bar(65) // valor de 0 a 100")}
    ${demo('Notificações e diálogos',`<div class="btns">${act('saved','Notificação','bell')}${act('popup','Abrir modal','panel')}${act('confirm','Confirmação','warn')}</div>`,
    "MGS.toast('Alterações salvas.')\nMGS.dialog('Detalhes', '<p>Registro ativo</p>')\nMGS.confirmAction('Excluir?', 'Confirme a exclusão.',\n  () => MGS.toast('Exemplo confirmado.'))")}
    ${demo('Avisos','<div class="notice">Confira os dados antes de continuar.</div><div class="check red">Preencha os campos obrigatórios.</div>',
    '<div class="notice">Confira os dados antes de continuar.</div>\n<div class="check red">Preencha os campos obrigatórios.</div>')}
    ${demo('Tabela simples',table(['Produto','Qtd.'],'<tr><td>Monitor</td><td>2</td></tr>'),
    "MGS.table(['Produto', 'Qtd.'],\n  '<tr><td>Monitor</td><td>2</td></tr>')")}
    ${demo('Estados da tela',`<div id="states">${empty('Nenhum resultado','Limpe os filtros para recomeçar.',act('loading','Simular busca','find'))}</div>`,
    "MGS.empty('Nenhum resultado',\n  'Limpe os filtros para recomeçar.',\n  MGS.act('loading', 'Simular busca', 'find'))")}
  </div>`
}
function iconsPage(){
  return title('Ícones','Clique em um ícone para copiar a chamada JavaScript.')+`
    <section class="box"><label class="searchField">${icon('find')}<input id="iconSearch" type="search" aria-label="Buscar ícone" placeholder="Filtrar pelo nome do ícone"></label>
    <div id="iconGrid"></div>${snippet("MGS.icon('people', 24)")}</section>`
}
function mountIcons(){
  const draw=()=>{
    const keys=Object.keys(MGS.paths).filter(k=>fold(k).includes(fold($('iconSearch').value))).sort()
    $('iconGrid').innerHTML=keys.length?`<div class="iconGrid">${keys.map(k=>`<button data-do="copy" data-id="MGS.icon('${k}', 20)">${icon(k,24)}<small>${k}</small></button>`).join('')}</div>`:empty('Nenhum ícone encontrado')
  }
  $('iconSearch').oninput=draw;draw()
}
function formPage(){
  return title('Formulários','Exemplo de validação, máscaras e revisão. Use apenas dados fictícios.')+`
  <form id="exampleForm" class="box"><h2>Cadastro de fornecedor</h2>
  <div class="formGrid">
    <label>Razão social *<input required name="Empresa" minlength="3" maxlength="70" value="Exemplo Serviços Ltda."></label>
    <label>E-mail *<input type="email" required name="E-mail" value="contato@exemplo.test"></label>
    <label>Telefone *<input id="phone" name="Telefone" type="tel" inputmode="numeric" maxlength="15" required value="(31) 90000-0000"></label>
    <label>Departamento<select name="Departamento">${options(departments,'Compras')}</select></label>
    <label>Valor mensal *<input id="cash" inputmode="numeric" name="Valor" required value="R$ 1.250,00"></label>
    <label>Vencimento *<input type="date" required name="Vencimento" value="2026-12-31"></label>
    <label class="span2">Observações<textarea rows="3" name="Observações" placeholder="Informações adicionais" maxlength="500"></textarea></label>
    <label class="span2">Documento de exemplo<input type="file" id="fileExample"><small id="fileHelp">Apenas o nome será exibido na revisão.</small></label>
    <fieldset><legend>Tipo de contrato</legend>
    <label><input type="radio" name="Tipo" value="Mensal" checked> Mensal</label>
    <label><input type="radio" name="Tipo" value="Anual"> Anual</label></fieldset>
    <label class="checks"><input type="checkbox" name="Ativo" value="Sim" checked> Fornecedor ativo</label>
  </div>
  <div class="actions"><button type="reset">Restaurar exemplo</button><button class="primary">Revisar cadastro</button></div>
  </form><div class="box pad"><h2>Campo com validação nativa</h2>${snippet('<label>E-mail *<input type="email" required name="email"></label>')}</div>`
}
function mountForm(){
  const phone=$('phone'),cash=$('cash'),form=$('exampleForm')
  phone.oninput=()=>{
    const n=phone.value.replace(/\D/g,'').slice(0,11)
    phone.value=(n.length>2?'('+n.slice(0,2)+') ':'')+(n.length>2?n.slice(2):n).replace(/(\d{4,5})(\d{4})$/,'$1-$2')
    phone.setCustomValidity(n.length<10?'Informe DDD e telefone.':'')
  }
  cash.oninput=()=>{
    const num=cash.value.replace(/\D/g,'').slice(0,12)
    cash.value=num?(Number(num)/100).toLocaleString('pt-BR',{style:'currency',currency:'BRL'}):''
  }
  form.onreset=()=>phone.setCustomValidity('')
  form.onsubmit=e=>{
    e.preventDefault()
    const fields=Object.fromEntries(new FormData(form))
    fields.Ativo=fields.Ativo||'Não'
    fields.Vencimento=fields.Vencimento.split('-').reverse().join('/')
    fields.Documento=$('fileExample').files[0]?.name||'Sem anexo'
    dialog('Revisar cadastro',Object.entries(fields).map(([k,v])=>`<div class="between kv"><span>${esc(k)}</span><b>${esc(v)||'—'}</b></div>`).join('')+
      `<p class="sub pad">Este exemplo não grava dados.</p><div class="actions">${act('dismiss','Voltar')}${act('formDone','Confirmar','','primary')}</div>`)
  }
}
function examples(){
  const routes=[['login','Login corporativo','lock'],['vazia','Página em branco','file'],['403','403 · Acesso restrito','shield'],['404','404 · Página não encontrada','find'],['500','500 · Erro interno','warn'],['inicio','Painel de indicadores','home'],['solicitacoes','Listagem e cadastro','list'],['relatorios','Relatório','bars']]
  return title('Páginas','Abra um modelo para ver o comportamento da interface.')+
    `<div class="grid two">${routes.map(([id,label,ico])=>`<a class="box between pageExample" href="#${id}"><span class="row"><i class="sq">${icon(ico)}</i>${label}</span>${icon('right')}</a>`).join('')}</div>`
}
function samplePage(id){
  const text={
    '403':['Acesso restrito','Solicite acesso ao administrador do sistema.'],
    '404':['Página não encontrada','Verifique o endereço informado.'],
    '500':['Erro interno','Não foi possível concluir a operação. Tente novamente mais tarde.']
  }
  if(id==='vazia')return title('Nova página','Use esta estrutura para criar um módulo.',goLink('paginas','Voltar aos exemplos'))+
    '<section class="box"><h2>Conteúdo</h2><p class="pad">Substitua esta seção pelo conteúdo do módulo.</p></section>'
  return `<section class="box errorPage"><strong>${id}</strong><h1>${text[id][0]}</h1><p>${text[id][1]}</p>
    <div class="btns pad">${goLink('paginas','Voltar aos exemplos','','secondary')}${goLink('inicio','Ir ao início','','primary')}</div></section>`
}
function guide(){
  return title('Documentação','MGS UI · Versão 1.0')+`
  <section class="box prose"><h2>Comece pela pasta base</h2><p>Abra base/index.html. A estrutura já inclui navegação, cabeçalho, diálogo e notificações. Para consultar todas as telas, abra demo/index.html.</p>
  <h3>1. Personalize o sistema</h3><p>Edite brand e product em js/app.js. Substitua marca.svg e ajuste css/tema.css. Os estilos originais do painel ficam em css/admin.css.</p>
  <h3>2. Crie uma página</h3><p>Adicione a função abaixo em js/app.js, antes de MGS.start. Registre o objeto seguinte no array pages.</p>
  ${snippet("function produtos(){\n  return MGS.title('Produtos', 'Catálogo da empresa') +\n    '<section class=\"box\"><h2>Estoque</h2>' +\n    MGS.act('atualizar', 'Atualizar', 'reset', 'primary') +\n    '</section>'\n}")}
  ${snippet("{ group: 'Gestão', id: 'produtos', name: 'Produtos', icon: 'box', view: produtos },")}
  <h3>3. Ligue a ação ao botão</h3><p>Inclua a função no objeto handlers. Para configurar campos após a criação da página, use mount no registro da rota.</p>
  ${snippet("atualizar: () => MGS.toast('Estoque atualizado.'),")}
  <h3>4. Use os exemplos</h3><p>Em js/cadastros.js, siga a sequência listing, mountList, filtered e editRecord. O arquivo js/dados.js concentra os exemplos e a persistência local. Para integrar seu servidor, substitua as leituras e gravações de demonstração por chamadas à sua API.</p>
  <h3>5. Prepare a integração</h3><p>Use MGS.esc para valores externos ao criar HTML. Login, permissões e auditoria são simulações. Implemente os controles reais no servidor. Os dados de teste ficam neste navegador e podem ser restaurados em Configurações.</p>
  <div class="btns pad">${goLink('componentes','Componentes','layers','primary')}${goLink('formularios','Formulários','form')}${goLink('icones','Ícones','box')}</div></section>`
}
const catalogHandlers={
  copy,copyCode:(_,el)=>copy(el.closest('.snippet').querySelector('code').textContent),
  saved:()=>toast('Alterações salvas.'),
  popup:()=>dialog('Detalhes','<p class="pad">O registro está ativo.</p>'+`<div class="actions">${act('dismiss','Fechar','','primary')}</div>`),
  confirm:()=>confirmAction('Excluir exemplo?','Esta ação é apenas uma demonstração.',()=>toast('Exemplo confirmado.'),'Excluir'),
  formDone:()=>{MGS.close();toast('Simulação concluída. Nenhum dado foi salvo.')},
  loading:()=>{
    const el=$('states')
    el.innerHTML='<p role="status">Consultando registros…</p>'
    setTimeout(()=>{el.innerHTML=empty('Busca concluída','Nenhum registro encontrado.',act('loading','Simular busca','find'))},900)
  }
}
