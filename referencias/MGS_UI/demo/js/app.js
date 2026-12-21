'use strict'
let selected=0,locked=location.hash==='#login'
function profile(){
  dialog('Minha conta',`<div class="item">${person(currentUser().name)}<p>${currentUser().role} · Perfil de demonstração</p></div>
  <div class="actions">${act('logout','Trocar perfil','switcher')}${act('logout','Sair','door')}</div>`)
}
function notifications(){
  db.read=true
  save()
  render()
  dialog('Notificações',db.list.slice(0,4).map(r=>`<button data-do="detail" data-id="tickets:${r.id}" class="jump"><span>${esc(r.title)}<small>${formatId(r.id)} · ${esc(r.status)}</small></span>${icon('right',16)}</button>`).join('')||empty('Nenhuma notificação'))
}
function settings(){
  return title('Configurações','Preferências salvas neste navegador.')+
    `<section class="box"><h2>Listagens</h2><div class="item split"><label for="size">Registros por página</label>
    <select id="size">${options([5,10,20,50],db.pageSize)}</select></div></section>
    <section class="box pad"><h2>Dados de demonstração</h2>
    <div class="item split"><p>Restaure os cadastros, o histórico e as preferências iniciais.</p>
    ${editable()?act('resetData','Restaurar dados','reset','danger'):badge('Somente administrador','gray')}</div></section>`
}
function audit(){
  return title('Auditoria','Alterações nos cadastros desta demonstração.',act('auditCSV','Exportar CSV','down'))+
    `<div class="box"><h2>Histórico de alterações</h2>${db.logs.length?
    table(['Data e hora','Responsável','Ação','Registro'],db.logs.map(r=>`<tr><td>${dayText(r.time)} · ${timeText(r.time)}</td><td>${person(r.by)}</td><td>${esc(r.action)}</td><td>${esc(r.detail)}</td></tr>`).join('')):
    empty('Ainda não há alterações','Crie ou edite uma solicitação para registrar a primeira atividade.',goLink('solicitacoes','Abrir solicitações'))}</div>`
}
const pages=[
  {group:'Gestão',name:'Visão geral',id:'inicio',icon:'home',view:dashboard,mount:mountPeriod},
  {group:'Gestão',name:'Solicitações',id:'solicitacoes',icon:'log',view:()=>listing('tickets'),mount:mountList},
  {group:'Gestão',name:'Colaboradores',id:'colaboradores',icon:'people',view:()=>listing('people'),mount:mountList},
  {group:'Gestão',name:'Relatórios',id:'relatorios',icon:'bars',view:reports,mount:mountPeriod},
  {group:'Interface',name:'Componentes',id:'componentes',icon:'layers',view:components},
  {group:'Interface',name:'Formulários',id:'formularios',icon:'form',view:formPage,mount:mountForm},
  {group:'Interface',name:'Ícones',id:'icones',icon:'box',view:iconsPage,mount:mountIcons},
  {group:'Interface',name:'Páginas',id:'paginas',icon:'panel',view:examples},
  {group:'Sistema',name:'Auditoria',id:'auditoria',icon:'shield',view:audit},
  {group:'Sistema',name:'Configurações',id:'configuracoes',icon:'gear',view:settings,
    mount(){ $('size').onchange=e=>{
      db.pageSize=Number(e.target.value);filters.tickets.page=filters.people.page=1
      if(save())toast('Preferência salva.')
    }}},
  {group:'Sistema',name:'Documentação',id:'guia',icon:'book',view:guide},
  {name:'Entrar',id:'login',hidden:true,full:true,view:loginPage},
  ...['403','404','500','vazia'].map(id=>({name:id==='vazia'?'Página em branco':'Erro '+id,id,hidden:true,view:()=>samplePage(id)}))
]
const handlers={
  ...listHandlers,...catalogHandlers,profile,notifications,
  choose:id=>{selected=Number(id);render()},
  enter:()=>{locked=false;account=selected;if(location.hash==='#inicio')render();else location.hash='inicio'},
  logout:()=>{locked=true;selected=account;location.hash='login'},
  auditCSV:()=>db.logs.length?csv('auditoria',['Data','Hora','Responsável','Ação','Registro'],
    db.logs.map(r=>[dayText(r.time),timeText(r.time),r.by,r.action,r.detail])):toast('Nenhuma alteração registrada.'),
  resetData:()=>editable()&&confirmAction('Restaurar demonstração?','Os dados inseridos neste navegador serão apagados.',()=>{
    db=seed();period=7;filters.tickets=blankFilters();filters.people=blankFilters()
    const ok=save();render();if(ok)toast('Dados restaurados.')
  },'Restaurar')
}
MGS.start({
  brand:'MGS',product:'UI',pages,handlers,user:currentUser,
  locked:()=>locked,login:loginPage,
  tools:()=>`<span class="notify ${db.read?'':'unread'}">${tool('notifications','Notificações','bell')}</span>
    <span class="divider"></span>${goLink('guia','Guia','book','link guideBtn')}`
})
