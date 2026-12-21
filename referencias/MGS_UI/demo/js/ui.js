// MGS UI • funções compartilhadas do painel MGS AI
'use strict';
const MGS = (() => {

const paths={home:'M3 3h7v7H3z M14 3h7v7h-7z M3 14h7v7H3z M14 14h7v7h-7z',
  people:'M3 21v-2a5 5 0 0 1 5-5h3a5 5 0 0 1 5 5v2 M13.5 7a4 4 0 1 1-8 0 4 4 0 1 1 8 0 M17 4q6 3 0 7 M18 14q4 1 3 7',
  shield:'M12 2 3.5 5v6q0 7 8.5 11 8.5-4 8.5-11V5z M8 12l3 3 5-6',
  cpu:'M5 5h14v14H5z M9 9h6v6H9z M9 2v3m6-3v3M9 19v3m6-3v3M2 9h3m-3 6h3m14-6h3m-3 6h3',
  log:'M6 3h12v18H6z M9 8h6M9 12h6M9 16h4',
  chat:'M21 14a4 4 0 0 1-4 4H9l-6 4V7a4 4 0 0 1 4-4h10a4 4 0 0 1 4 4z M8 9h8m-8 4h5',
  globe:'M22 12a10 10 0 1 1-20 0 10 10 0 1 1 20 0 M2 12h20M12 2q-9 10 0 20 9-10 0-20',
  block:'M22 12a10 10 0 1 1-20 0 10 10 0 1 1 20 0 M5 5l14 14',
  edit:'M4 16 17 3l4 4-13 13-5 1zM14 6l4 4',
  cal:'M3 5h18v16H3zM7 3v4m10-4v4M3 10h18',
  down:'M12 2v13m-5-5 5 5 5-5M4 15v6h16v-6',
  close:'M6 6 18 18 M18 6 6 18',
  reset:'M3 4v6h6M3 10a9 9 0 1 1 1 7'}
const icon=(k,w=19)=>'<svg width="'+w+'" height="'+w+'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="'+paths[k]+'"/></svg>'
Object.assign(paths,{plus:'M12 5v14M5 12h14',
  door:'M10 3H4v18h6M9 12h12M16 7l5 5-5 5',
  back:'M20 12H4m7-7-7 7 7 7',
  forward:'M4 12h16m-7-7 7 7-7 7',
  house:'m3 10 9-8 9 8v11h-7v-7h-4v7H3z',
  lock:'M5 10h14v11H5zM8 10V7a4 4 0 0 1 8 0v3M12 14v3',
  switcher:'M3 7h17l-4-4M21 17H4l4 4',
  key:'M13 10a5 5 0 1 1 2 2L8 19H5v2H2v-5z',
  file:'M5 2h9l5 5v15H5z M14 2v6h5 M9 12h6 M9 16h6',
  warn:'M12 3 2 21h20L12 3zM12 10v4m0 3v.3'})
Object.assign(paths,{monitor:'M2 4h20v13H2zM12 17v4m-5 0h10',
  bars:'M4 3v18h17M9 17v-5m5 5V4m5 13V8',
  sliders:'M3 7h9m4 0h5M3 17h4m4 0h10M12 5h4v4h-4zM7 15h4v4H7z'})
Object.assign(paths,{bank:'M2 9 12 3l10 6H2z M5 12v6m5-6v6m4-6v6m5-6v6 M3 21h18',
  ledger:'M3 7h17l-4-4m4 4-4 4M21 17H4l4 4m-4-4 4-4',
  agents:'M4 7h16v12H4z M12 3v4M8 12v2m8-2v2M1 11v4m22-4v4'})
Object.assign(paths,{coins:'M3 6a7 3 0 1 0 14 0 7 3 0 1 0-14 0 M3 6v10q0 3 6 3M17 6v3M3 11q2 3 7 2 M22 16a5.5 5.5 0 1 1-11 0 5.5 5.5 0 1 1 11 0',
  panel:'M3 4h18v16H3zM9 4v16',
  find:'M17 10a7 7 0 1 1-14 0 7 7 0 1 1 14 0M15 15l6 6',
  menu:'M3 6h18M3 12h14M3 18h18',
  up:'M12 20V4m-7 7 7-7 7 7',
  folder:'M2 6q0-2 2-2h5l3 3h8q2 0 2 2v10H2z',
  copy:'M8 8h12v13H8z M15 5V3H4v13h1',
  spark:'M12 2Q12 12 22 12Q12 12 12 22Q12 12 2 12Q12 12 12 2Z',
  settings:'M4 7h16M4 17h16M10 4v6M15 14v6',
  downV:'M6 9l6 6 6-6'})
const $=id=>document.getElementById(id)
const fmt=n=>n.toLocaleString('pt-BR')
function menu(open){$('side').classList.toggle('show',open);$('cover').className=open?'veil':''}
function badge(s,c){return '<span class="badge '+c+'">'+s+'</span>'}
function title(t,desc,more=''){return '<div class="title"><div><h1>'+t+'</h1><p>'+desc+'</p></div>'+more+'</div>'}
function card(label,num,info,ico,cls='blue'){return '<div class="card"><div class="between"><span class="label">'+label+'</span><i class="sq '+cls+'">'+icon(ico)+'</i></div><strong>'+num+'</strong><small>'+info+'</small></div>'}
function table(head,rows){return '<div class="tbl"><table><thead><tr>'+head.map(x=>'<th>'+x+'</th>').join('')+'</tr></thead><tbody>'+rows+'</tbody></table></div>'}
function bar(n){return '<div class="bar"><i style="width:'+Math.max(0,Math.min(n,100))+'%"></i></div>'}
let delay;function toast(t){$('toast').textContent=t;$('toast').classList.remove('hidden');clearTimeout(delay);delay=setTimeout(()=>$('toast').classList.add('hidden'),3300)}

Object.assign(paths,{
  bell:'M18 9a6 6 0 0 0-12 0c0 5-2 6-3 8h18c-1-2-3-3-3-8M10 21h4',
  layers:'m12 3 10 5-10 5L2 8z M2 12l10 5 10-5M2 16l10 5 10-5',
  book:'M12 6Q7 3 2 5v14q5-2 10 1 5-3 10-1V5q-5-2-10 1v14',
  form:'M5 3h14v18H5zM8 7h8M8 11h2M13 11h3M8 15h8',
  check:'M22 12a10 10 0 1 1-20 0 10 10 0 1 1 20 0M7 12l3.5 3.5L17 9',
  clock:'M22 12a10 10 0 1 1-20 0 10 10 0 1 1 20 0M12 6v6l4 2',
  right:'m9 6 6 6-6 6', left:'m15 6-6 6 6 6',
  code:'m7 6-6 6 6 6M17 6l6 6-6 6M14 3l-4 18',
  trash:'M3 6h18M6 6l1 15h10l1-15M9 6V3h6v3M10 10v7m4-7v7',
  building:'M4 21V3h11v18M15 9h5v12M2 21h20M8 7h3M8 11h3M8 15h3',
  flow:'M12 2v4M12 18v4M2 12h4M18 12h4M5 5l3 3M16 16l3 3M5 19l3-3M16 8l3-3',
  gear:'M9 5 10 2h4l1 3 3 1 2 2-1 3v2l1 3-2 2-3 1-1 3h-4l-1-3-3-1-2-2 1-3v-2L4 8l2-2zM15 12a3 3 0 1 1-6 0 3 3 0 1 1 6 0',
  list:'M9 6h12M9 12h12M9 18h12M3 6h1M3 12h1M3 18h1',
  box:'m12 2 9 5v10l-9 5-9-5V7zM3 7l9 5 9-5M12 12v10M8 5l8 5',
  mail:'M2 5h20v14H2zM2 5l10 8L22 5',
  info:'M22 12a10 10 0 1 1-20 0 10 10 0 1 1 20 0M12 11v6M12 7v.5'
})

// A API de componentes recebe HTML confiável. Use esc() em todo valor externo.
function esc(value){
  return String(value??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]))
}
const fold=s=>String(s).normalize('NFD').replace(/[\u0300-\u036f]/g,'').toLowerCase()
const initials=name=>name.trim().split(/\s+/).slice(0,2).map(s=>s[0]).join('').toUpperCase()
const avatar=(name,color='blue')=>`<span class="avatar ${color}">${esc(initials(name))}</span>`
const person=(name,color)=>`<span class="row">${avatar(name,color)}${esc(name)}</span>`
const options=(list,sel)=>list.map(s=>`<option ${s===sel?'selected':''}>${esc(s)}</option>`).join('')
const act=(name,label,ico='',cls='',id='')=>`<button type="button" class="${cls}" data-do="${name}" data-id="${esc(id)}">${ico?icon(ico,17):''}${esc(label)}</button>`
const tool=(name,label,ico,id='')=>`<button type="button" class="link tool" data-do="${name}" data-id="${esc(id)}" title="${esc(label)}" aria-label="${esc(label)}">${icon(ico,19)}</button>`
const goLink=(key,label,ico='',cls='link')=>`<a class="button ${cls}" href="#${key}">${ico?icon(ico,18):''}${esc(label)}</a>`
const empty=(label,detail='',action='')=>`<div class="empty">${icon('folder',36)}<h3>${esc(label)}</h3><p>${esc(detail)}</p>${action}</div>`
const close=()=>$('modal').close()
function dialog(heading,html,wide=false){
  const el=$('modal')
  el.classList.toggle('wide',wide)
  el.innerHTML=`<div class="between"><h2 id="modalTitle">${esc(heading)}</h2>${tool('dismiss','Fechar','close')}</div>${html}`
  if(!el.open)el.showModal()
  el.scrollTop=0
  el.querySelector('[autofocus]')?.focus()
}
const actions=(label='Salvar')=>`<div class="actions">${act('dismiss','Cancelar')}<button class="primary" type="submit">${esc(label)}</button></div>`
function confirmAction(heading,message,ok,label='Confirmar'){
  dialog(heading,`<p class="pad">${esc(message)}</p><form>${actions(label)}</form>`)
  $('modal').querySelector('form').onsubmit=e=>{e.preventDefault(); close();ok()}
}
function csv(name,headers,rows){
  const cell=value=>{
    const text=String(value??'')
    return '"'+(/^\s*[=+\-@]/.test(text)?"'":'')+text.replaceAll('"','""')+'"'
  }
  const body=[headers,...rows].map(row=>row.map(cell).join(';')).join('\r\n')
  const a=document.createElement('a')
  a.href=URL.createObjectURL(new Blob(['\uFEFF',body],{type:'text/csv;charset=utf-8'}))
  a.download=name+'.csv'
  a.click()
  setTimeout(()=>URL.revokeObjectURL(a.href),2000)
}
async function copy(text){
  try{await navigator.clipboard.writeText(text);toast('Copiado para a área de transferência.')}
  catch{
    dialog('Copiar conteúdo',`<textarea readonly rows="7">${esc(text)}</textarea><p>Use Ctrl+C ou ⌘C para copiar.</p>`)
    $('modal').querySelector('textarea').select()
  }
}

// A mesma estrutura atende a base mínima e as páginas da demonstração.
let config,slug
const handlers={
  dismiss:close, hideMenu:()=>menu(false), showMenu:()=>menu(true),
  searchPages:()=>{
    dialog('Buscar página','<input id="jump" type="search" autofocus aria-label="Buscar página" placeholder="Digite o nome de uma página"><div id="jumpList"></div>')
    const draw=()=>{
      const pages=config.pages.filter(p=>!p.hidden&&fold(p.name).includes(fold($('jump').value)))
      $('jumpList').innerHTML=pages.map(p=>goLink(p.id,p.name,p.icon,'jump')).join('')||empty('Nenhuma página encontrada')
    }
    $('jump').oninput=draw
    $('jump').onkeydown=e=>{if(e.key==='Enter')$('jumpList').querySelector('a')?.click()}
    draw()
  }
}
function brand(){
  return `<div class="brand"><img width="36" height="40" src="marca.svg" alt=""><div>${esc(config.brand)}<span> ${esc(config.product)}</span></div></div>`
}
function render(){
  const key=location.hash.slice(1)||config.pages[0].id
  const changed=slug!==key
  slug=key
  const page=config.pages.find(p=>p.id===key)||{
    name:'Página não encontrada',
    view:()=>empty('404 · Página não encontrada','Verifique o endereço ou volte ao início.',goLink(config.pages[0].id,'Voltar ao início'))
  }
  close()
  menu(false)
  document.title=page.name+' · '+config.brand+' '+config.product
  const full=page.full||config.locked?.()
  $('layout').hidden=!!full
  $('standalone').hidden=!full
  if(full){
    $('out').replaceChildren()
    $('standalone').innerHTML=(config.locked?.()?config.login:page.view)()
    return
  }
  $('standalone').replaceChildren()
  const user=config.user()
  let group=''
  const items=config.pages.filter(p=>!p.hidden).map(p=>{
    let cap=''
    if(group!==p.group){group=p.group;cap=`<div class="cap">${esc(group)}</div>`}
    return cap+`<a href="#${p.id}" ${key===p.id?'aria-current="page"':''}>${icon(p.icon)}${esc(p.name)}</a>`
  }).join('')
  $('side').innerHTML=brand()+`<nav>${items}</nav>
    <button type="button" class="profile" data-do="profile">${avatar(user.name)}<span>${esc(user.name)}<small>${esc(user.role)}</small></span>${icon('downV',15)}</button>`
  $('top').innerHTML=`<div class="row">
    <button class="link" id="menu" data-do="showMenu" aria-label="Abrir menu">${icon('menu')}</button>
    <span class="mut crumb">${esc(page.group||'Sistema')}</span><span class="crumb mut">${icon('right',14)}</span>
    <b>${esc(page.name)}</b></div>
    <div class="row"><button class="searchBtn" data-do="searchPages" aria-label="Buscar página">${icon('find',17)}<span>Buscar página</span><kbd>Ctrl K</kbd></button>${config.tools?.()||''}</div>`
  $('out').innerHTML=page.view()
  page.mount?.()
  if(changed){window.scrollTo(0,0);$('out').focus({preventScroll:true})}
}
function start(settings){
  config=settings
  Object.assign(handlers,config.handlers)
  window.addEventListener('hashchange',render)
  document.addEventListener('click',e=>{
    const el=e.target.closest('[data-do]')
    if(el&&Object.hasOwn(handlers,el.dataset.do))handlers[el.dataset.do](el.dataset.id,el)
    const anchor=e.target.closest('a[href^="#"]')
    if(anchor&&anchor.hash===location.hash){close();menu(false)}
    if(anchor?.classList.contains('skip')){e.preventDefault();$('out').focus()}
  })
  document.addEventListener('keydown',e=>{
    if(e.key==='Escape')menu(false)
    if((e.ctrlKey||e.metaKey)&&e.key.toLowerCase()==='k'&&!$('layout').hidden&&!$('modal').open){
      e.preventDefault();handlers.searchPages()
    }
  })
  render()
}
return {$,paths,icon,fmt,esc,fold,avatar,person,options,act,tool,goLink,empty,menu,badge,title,card,table,bar,toast,dialog,close,actions,confirmAction,csv,copy,brand,start,render}
})()

