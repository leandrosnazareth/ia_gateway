'use strict'
// Duas telas de cadastro compartilham busca, filtros, paginação e exportação.
const types={
  tickets:{single:'solicitação',title:'Solicitações',desc:'Consulte e acompanhe as demandas dos departamentos.',states:statusList},
  people:{single:'pessoa',title:'Colaboradores',desc:'Gerencie os colaboradores e seus departamentos.',states:['Ativo','Inativo']}
}
const blankFilters=()=>({query:'',status:'',area:'',page:1,days:0,day:null,sort:'recent'})
const filters={tickets:blankFilters(),people:blankFilters()}
const currentKind=()=>location.hash==='#colaboradores'?'people':'tickets'
const stateOf=p=>p.active?'Ativo':'Inativo'
const newButton=kind=>editable()?act('add',kind==='people'?'Novo colaborador':'Nova solicitação','plus','primary',kind):''
const viewButton=(kind,id,text)=>act('detail',text,'','link cellLink',kind+':'+id)
function ticketTable(rows,compact=false){
  if(!rows.length)return empty('Nenhuma solicitação encontrada','Altere os filtros ou crie uma solicitação.')
  const head=['Código','Solicitação','Solicitante',compact?'Data':'Departamento','Situação','']
  return table(head,rows.map(r=>`<tr>
    <td class="mut">${formatId(r.id)}</td>
    <td>${viewButton('tickets',r.id,r.title)}</td>
    <td>${person(getPerson(r.person).name,['blue','purple','green','gray'][r.person%4])}</td>
    <td>${compact?dayText(r.created):esc(r.area)}</td><td>${statusBadge(r.status)}</td>
    <td>${tool('detail','Detalhes de '+formatId(r.id),'right','tickets:'+r.id)}</td></tr>`).join(''))
}
function peopleTable(rows){
  if(!rows.length)return empty('Nenhum colaborador encontrado','Tente outro nome ou departamento.')
  return table(['Colaborador','E-mail','Departamento','Situação',''],rows.map(p=>`<tr>
    <td><div class="row">${avatar(p.name)}${viewButton('people',p.id,p.name)}</div></td>
    <td>${esc(p.email)}</td><td>${esc(p.area)}</td>
    <td>${badge(stateOf(p),p.active?'green':'gray')}</td>
    <td>${tool('detail','Detalhes de '+p.name,'right','people:'+p.id)}</td></tr>`).join(''))
}
function filtered(kind){
  const f=filters[kind],tickets=kind==='tickets'
  const data=tickets?db.list:db.people
  const result=data.filter(r=>{
    const terms=tickets?[formatId(r.id),r.title,r.category,getPerson(r.person).name]:[r.name,r.email]
    return (!f.status||f.status===(tickets?r.status:stateOf(r)))&&
      (!f.area||f.area===r.area)&&(!f.days||r.created>=dayStart(f.days-1))&&
      (f.day===null||sameDay(r.created,f.day))&&fold(terms.join(' ')).includes(fold(f.query.trim()))
  })
  if(f.sort==='az')result.sort((a,b)=>(a.title||a.name).localeCompare(b.title||b.name,'pt-BR'))
  if(f.sort==='old')result.reverse()
  return result
}
function listing(kind){
  const f=filters[kind],t=types[kind]
  const range=f.days?'Últimos '+f.days+' dias':f.day!==null?dayText(dayStart(f.day)):''
  return title(t.title,t.desc,`<div class="btns">${act('exportRows','Exportar CSV','down')}${newButton(kind)}</div>`)+
    `<div class="box">
    <div class="btns filters">
      <label class="searchField">${icon('find',17)}<input id="query" type="search" value="${esc(f.query)}" aria-label="Buscar" placeholder="${kind==='tickets'?'Código, assunto ou solicitante':'Nome ou e-mail'}"></label>
      <select id="area" aria-label="Departamento"><option value="">Todos os departamentos</option>${options(departments,f.area)}</select>
      <select id="status" aria-label="Situação"><option value="">Todas as situações</option>${options(t.states,f.status)}</select>
      ${act('clearFilters','Limpar','','link')}</div>
    <div class="between pad"><div class="row"><b id="count" aria-live="polite"></b>${range?badge(range,'blue'):''}</div>
      <select id="sort" aria-label="Ordenação"><option value="recent">Mais recentes</option><option value="old">Mais antigos</option><option value="az">Ordem alfabética</option></select></div>
    <div id="results"></div></div>`
}
function refreshTable(){
  const kind=currentKind(),rows=filtered(kind),f=filters[kind]
  const total=Math.ceil(rows.length/db.pageSize)
  f.page=Math.max(1,Math.min(total,f.page))
  const start=(f.page-1)*db.pageSize
  const items=rows.slice(start,start+db.pageSize)
  $('count').textContent=rows.length+(rows.length===1?' registro':' registros')
  $('results').innerHTML=(kind==='tickets'?ticketTable:peopleTable)(items)+(total>1?`
    <div class="split pager">
      <span>${start+1}–${start+items.length} de ${rows.length}</span>
      <div class="row"><button data-do="paginate" data-id="-1" ${f.page===1?'disabled':''}>Anterior</button>${f.page} / ${total}
      <button data-do="paginate" data-id="1" ${f.page===total?'disabled':''}>Próxima</button></div></div>`:'')
}
function mountList(){
  const f=filters[currentKind()]
  $('sort').value=f.sort
  for(const key of ['query','area','status','sort']){
    $(key).addEventListener(key==='query'?'input':'change',e=>{
      f[key]=e.target.value;f.page=1;refreshTable()
    })
  }
  refreshTable()
}
function openList(extra){
  filters.tickets={...blankFilters(),...extra}
  if(location.hash==='#solicitacoes')render()
  else location.hash='solicitacoes'
}
function exportRows(){
  const kind=currentKind(),rows=filtered(kind)
  if(!rows.length)return toast('Nenhum registro para exportar.')
  if(kind==='people')csv('colaboradores',['Nome','E-mail','Departamento','Situação'],rows.map(p=>[p.name,p.email,p.area,stateOf(p)]))
  else csv('solicitacoes',['Código','Solicitação','Solicitante','Departamento','Data','Categoria','Situação','Observações'],
    rows.map(r=>[formatId(r.id),r.title,getPerson(r.person).name,r.area,dayText(r.created),r.category,r.status,r.notes]))
}
function details(code){
  const [kind,id]=code.split(':'),ticket=kind==='tickets'
  const r=ticket?findTicket(id):getPerson(id)
  if(!r)return
  const pairs=ticket?[['Assunto',r.title],['Solicitante',getPerson(r.person).name],['Departamento',r.area],
    ['Categoria',r.category],['Data',dayText(r.created)],['Situação',r.status],['Observações',r.notes||'—']]:
    [['Nome',r.name],['E-mail',r.email],['Departamento',r.area],['Situação',stateOf(r)]]
  const footer=editable()?act('remove','Excluir','trash','danger',code)+act('edit','Editar','edit','primary',code):act('dismiss','Fechar')
  dialog(ticket?formatId(r.id):'Colaborador',pairs.map(([key,val])=>`<div class="between kv"><span>${key}</span><b>${esc(val)}</b></div>`).join('')+`<div class="actions">${footer}</div>`)
}
function editRecord(kind,id){
  if(!editable())return toast('Perfil de consulta.')
  const ticket=kind==='tickets',r=(ticket?findTicket(id):getPerson(id))||{}
  const available=db.people.filter(p=>p.active||p.id===r.person)
  if(ticket&&!available.length)return toast('Ative um colaborador antes de cadastrar a solicitação.')
  const fields=ticket?`
    <label class="span2">Assunto *<input autofocus name="title" value="${esc(r.title)}" placeholder="Ex. Acesso à intranet" maxlength="80" required></label>
    <label>Solicitante *<select name="person">${available.map(p=>`<option value="${p.id}" ${r.person===p.id?'selected':''}>${esc(p.name)}</option>`).join('')}</select></label>
    <label>Categoria<select name="category">${options(categories,r.category)}</select></label>
    <label class="span2">Situação<select name="status">${options(statusList,r.status||'Pendente')}</select></label>
    <label class="span2">Observações<textarea name="notes" rows="3" maxlength="500">${esc(r.notes)}</textarea></label>`:`
    <label class="span2">Nome *<input autofocus name="name" required maxlength="70" value="${esc(r.name)}"></label>
    <label class="span2">E-mail *<input name="email" type="email" required maxlength="110" value="${esc(r.email)}"></label>
    <label>Departamento<select name="area">${options(departments,r.area)}</select></label>
    <label>Situação<select name="active">${options(types.people.states,r.id?stateOf(r):'Ativo')}</select></label>`
  dialog(ticket?(id?'Editar solicitação':'Nova solicitação'):(id?'Editar colaborador':'Novo colaborador'),`<form id="record">
    <div class="formGrid">${fields}</div><p class="formError" role="alert" id="error"></p>
    ${actions(id?'Salvar alterações':'Cadastrar')}</form>`,true)
  $('record').onsubmit=e=>{
    e.preventDefault()
    if(!editable())return
    const values=Object.fromEntries(new FormData(e.target))
    for(const k in values)values[k]=values[k].trim()
    if((values.name??values.title).length<3)return $('error').textContent='Informe pelo menos 3 caracteres.'
    const list=ticket?db.list:db.people
    if(ticket){
      values.person=Number(values.person)
      values.area=values.person===r.person?r.area:getPerson(values.person).area
      values.created=r.created||Date.now()
    }else{
      values.active=values.active==='Ativo'
      if(list.some(p=>p.id!==r.id&&fold(p.email)===fold(values.email)))return $('error').textContent='Este e-mail já está cadastrado.'
    }
    if(!id){
      r.id=1+list.reduce((max,row)=>Math.max(max,row.id),db[ticket?'lastTicket':'lastPerson']||0)
      db[ticket?'lastTicket':'lastPerson']=r.id
      list.unshift(r)
    }
    Object.assign(r,values)
    if(ticket)db.read=false
    const saved=save(id?'Alteração':'Cadastro',ticket?formatId(r.id):r.name)
    filters[kind]=blankFilters()
    if(kind==='tickets'&&location.hash!=='#solicitacoes'){MGS.close();location.hash='solicitacoes'}
    else render()
    if(saved)toast(id?'Alterações salvas.':'Cadastro realizado.')
  }
}
function removeRecord(code){
  if(!editable())return
  const [kind,id]=code.split(':'),ticket=kind==='tickets'
  if(!ticket&&db.list.some(t=>t.person===Number(id))){
    dialog('Colaborador vinculado','<p class="pad">Há solicitações vinculadas a este colaborador. Você pode inativá-lo para preservar o histórico.</p>'+`<div class="actions">${act('edit','Editar colaborador','edit','primary',code)}</div>`)
    return
  }
  const list=ticket?db.list:db.people
  const index=list.findIndex(x=>x.id===Number(id))
  if(index<0)return
  const label=ticket?formatId(list[index].id):list[index].name
  confirmAction('Excluir registro?','O registro '+label+' será removido desta demonstração.',()=>{
    list.splice(index,1)
    const saved=save('Exclusão',label)
    render()
    if(saved)toast('Registro excluído.')
  },'Excluir')
}
const listHandlers={
  add:kind=>editRecord(kind), edit:code=>editRecord(...code.split(':')),remove:removeRecord,
  detail:details,exportRows,clearFilters:()=>{filters[currentKind()]=blankFilters();render()},
  paginate:n=>{filters[currentKind()].page+=Number(n);refreshTable();$('query').focus()},
  byStatus:n=>openList({days:period,status:statusList[n]||''}),daily:n=>openList({day:Number(n)}),
  reportCSV:()=>csv('relatorio-'+period+'-dias',reportColumns,reportRows())
}
