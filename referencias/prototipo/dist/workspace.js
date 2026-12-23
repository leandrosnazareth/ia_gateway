
const themes=['gpt','gem','claude','libre','libre']
const appLabels=['ChatGPT','Gemini','Claude','Llama local','Gemini corporativo']
const walletNames=['IA local','IA corporativa']
const price=[0,0,0,1,3],ledger=[],requests=[]
const free=a=>a<3
function pool(i,a){const u=users[i];return a===3?u:u.corp}
function left(i,a){const w=pool(i,a);return Math.max(0,w.quota-w.spent)}
function debit(a){
 if(free(a))return
 const w=pool(signed,a)
 w.spent+=price[a]
 ledger.unshift({who:signed,a,qty:-price[a],act:'Mensagem enviada',at:clock()})
}
function creditLine(a){
 let u=users[signed],w=pool(signed,a),available=allowed(u,a),pending=requests.find(r=>r.who===signed&&r.a===a&&r.state==='Pendente')
 return `<div class="item"><div class="split"><b>${apps[a]}</b>${available?badge(fmt(left(signed,a))+' créditos',a===3?'green':'blue'):badge('Sem acesso','gray')}</div>
 ${available?`${bar(w.spent/w.quota*100)}<div class="sub" style="margin:8px 0">Usados ${fmt(w.spent)} de ${fmt(w.quota)} créditos · ${price[a]} por envio</div>
 ${pending?badge('Solicitação pendente','purple'):`<button class="link" onclick="askMore(${a})">Solicitar créditos</button>`}`:''}</div>`
}
function wallet(){
 const moves=ledger.filter(r=>r.who===signed),mine=requests.filter(r=>r.who===signed)
 dialog('Meus créditos',`<p class="sub pad">Saldos independentes de dezembro. Serviços pessoais não consomem créditos da empresa.</p>${creditLine(3)}${creditLine(4)}
 ${mine.length?'<h3 class="pad">Solicitações</h3>'+mine.map(r=>`<div class="kv between"><span>${apps[r.a]} · +${r.qty}</span><b>${r.state}</b></div>`).join(''):''}
 <h3 class="pad">Movimentações da sessão</h3>${moves.map(m=>`<div class="kv between"><span>${m.at} · ${apps[m.a]}<br>${m.act}</span><b>${m.qty>0?'+':''}${m.qty}</b></div>`).join('')||'<p class="sub">Nenhuma movimentação nesta sessão.</p>'}`)
}
function askMore(a){
 dialog('Solicitar créditos',`<form id="ask"><p class="pad">${apps[a]} · Saldo atual de ${fmt(left(signed,a))}</p>
 <label>Créditos adicionais<select id="qty">${opts([50,100,200],100)}</select></label>
 <label>Justificativa<select id="why"><option>Concluir relatório mensal</option><option>Apoiar projeto interno</option></select></label>
 ${actions('Enviar solicitação')}</form>`)
 $('ask').onsubmit=e=>{e.preventDefault();requests.unshift({who:signed,a,qty:Number($('qty').value),why:$('why').value,state:'Pendente'});wallet()}
}
function decision(n,ok){
 if(signed!==12)return
 const r=requests[n]
 if(r.state!=='Pendente')return
 if(ok){
 if(!allowed(users[r.who],r.a))return toast('Libere o acesso antes de conceder créditos.')
 pool(r.who,r.a).quota+=r.qty
 ledger.unshift({who:r.who,a:r.a,act:'Créditos adicionais',qty:r.qty,at:clock()})
 }
 r.state=ok?'Aprovada':'Recusada'
 save('Solicitação de '+names[r.who]+' · '+apps[r.a]+' · '+r.qty+' créditos · '+r.state)
}
function creditAdmin(){
 return title('Gestão de créditos','Somente Llama local e Gemini corporativo consomem créditos.')+
 `<div class="box"><div class="split"><h2>Solicitações</h2><button onclick="toggle(4)">${enabled[4]?'Suspender':'Reativar'} Gemini corporativo</button></div>
 ${requests.map((r,i)=>`<div class="split item"><div><b>${names[r.who]} · +${r.qty} créditos</b><p>${apps[r.a]} · ${r.why}</p></div>${r.state==='Pendente'?`<div class="btns"><button onclick="decision(${i},false)">Recusar</button><button class="primary" onclick="decision(${i},true)">Aprovar</button></div>`:badge(r.state,r.state==='Aprovada'?'green':'gray')}</div>`).join('')||'<p class="pad">Não há solicitações.</p>'}</div>
 <div class="box pad"><h2>Saldos de dezembro</h2><p class="pad">Tarifas de demonstração de 1 crédito por envio local e 3 por envio corporativo. Mensagens bloqueadas não geram débito.</p>
 ${table(['Colaborador','Saldo local','Saldo corporativo',''],users.map((u,i)=>`<tr><td>${person(i)}</td>${[3,4].map(a=>`<td>${allowed(u,a)?fmt(left(i,a))+' de '+fmt(pool(i,a).quota):'Sem acesso'}</td>`).join('')}<td><button class="link" onclick="edit(${i})">Editar</button></td></tr>`).join(''))}</div>`
}
function shortcuts(){
 const u=users[signed]
 const tile=a=>{
 const ok=allowed(u,a)
 return `<button class="aiTile theme${a}" onclick="openPage(${a})"><span class="logoUnit">${appIcon(a,40)}</span><span class="tileMain"><strong>${appLabels[a]}</strong><small>${!enabled[a]?'Plataforma suspensa':!ok?'Acesso restrito':free(a)?addresses[a]:fmt(left(signed,a))+' créditos disponíveis'}</small></span>${!ok?icon('lock',16):''}</button>`
 }
 return `<div class="homeNew">
 <div class="split"><h2>Minhas IAs pessoais</h2><span class="sub">Sem débito de créditos</span></div><div class="aiTiles">${[0,1,2].map(tile).join('')}</div>
 <div class="split"><h2>IAs da empresa</h2><button class="link" onclick="wallet()">${icon('coins',17)} Meus créditos</button></div>
 <div class="aiTiles inHouse">${[3,4].map(tile).join('')}</div></div>`
}
Object.assign(paths,{coins:'M3 6a7 3 0 1 0 14 0 7 3 0 1 0-14 0 M3 6v10q0 3 6 3M17 6v3M3 11q2 3 7 2 M22 16a5.5 5.5 0 1 1-11 0 5.5 5.5 0 1 1 11 0',panel:'M3 4h18v16H3zM9 4v16',find:'M17 10a7 7 0 1 1-14 0 7 7 0 1 1 14 0M15 15l6 6',menu:'M3 6h18M3 12h14M3 18h18',up:'M12 20V4m-7 7 7-7 7 7',folder:'M2 6q0-2 2-2h5l3 3h8q2 0 2 2v10H2z',copy:'M8 8h12v13H8z M15 5V3H4v13h1',spark:'M12 2Q12 12 22 12Q12 12 12 22Q12 12 2 12Q12 12 12 2Z',settings:'M4 7h16M4 17h16M10 4v6M15 14v6',downV:'M6 9l6 6 6-6'})
function envSwitch(){
 dialog('Escolher ambiente',`<p class="sub pad">O histórico e os créditos são independentes. A troca não transfere a mensagem.</p>${[3,4].map(a=>`<button class="profileBtn" onclick="modal.close();openPage(${a})">${appIcon(a,34)}<span><b>${apps[a]}</b><small>${allowed(users[signed],a)?fmt(left(signed,a))+' créditos disponíveis':'Acesso restrito'}</small></span></button>`).join('')}`)
}
function showThreads(a){
 const s=space(a)
 dialog('Buscar conversas',`<input id="look" placeholder="Filtrar pelo título" style="margin:16px 0;width:100%" oninput="filterThreads(${a})"><div id="found"></div>`)
 filterThreads(a)
}
function filterThreads(a){
 $('found').innerHTML=space(a).list.map((t,i)=>t.label.toLowerCase().includes($('look').value.toLowerCase())?`<button class="entry" onclick="modal.close();historySelect(${a},${i})">${icon('chat',17)}${t.label}</button>`:'').join('')||'<p>Nenhuma conversa encontrada.</p>'
}
function pickExample(a){
 dialog('Mensagens de exemplo',samplesFor(space(a)).map((p,i)=>`<button class="entry" onclick="modal.close();example(${a},${i})"><span><b>${p[0]}</b><small>${p[1]}</small></span></button>`).join(''))
}
function chatSidebar(a){
 const s=space(a),lib=!free(a)
 const top=[appIcon(0,29),'Gemini','Claude','MGS AI','MGS AI'][a]
 const heading=['Seus chats','Recentes','Recentes','Hoje','Hoje'][a]
 return `<div class="threadRail">
 <div class="railHeading"><b>${top}</b><button title="Recolher menu" aria-label="Recolher menu" onclick="fold(${a})">${icon(a===1?'menu':'panel',19)}</button></div>
 <button class="newChat" onclick="scenario(${a},0)">${icon(lib||a===2?'plus':'edit',18)}${a===0?'Novo chat':a===2?'Nova conversa':'Nova conversa'}</button>
 <button onclick="showThreads(${a})">${icon('find',18)} ${a===0?'Buscar em chats':'Buscar conversas'}</button>
 <button onclick="pickExample(${a})">${icon('folder',18)} Exemplos</button>
 <div class="sectionLabel">${heading}</div>
 <div class="threadList">${s.list.map((t,i)=>`<button class="${i===s.index?'now':''}" onclick="historySelect(${a},${i})">${lib?icon(t.agent?catalog[t.agent].icon:'chat',16):''}<span>${t.label}</span></button>`).join('')}</div>
 <button class="railFoot" onclick="changeAccount()">${personIcon(signed)}<span>${names[signed]}<small>${lib?'Conta corporativa':'Conta pessoal'}</small></span></button></div>`
}
function fold(a){const s=space(a);s.folded=!s.folded;chat(a)}
function greeting(a){
 const first=names[signed].split(' ')[0]
 if(a===0)return '<h1>Como posso ajudar?</h1>'
 if(a===1)return `<div class="gemHello"><span>${appIcon(1,34)} Olá, ${first}</span><h1>Por onde começamos?</h1></div>`
 if(a===2)return `<h1>${appIcon(2,44)} Olá, ${first}</h1>`
 return agentWelcome(a)
}
function compose(a,s){
 const lib=!free(a),low=lib&&left(signed,a)<price[a]
 if(agentBlocked(a))return `<div class="writeWrap notice">Agente desativado neste ambiente. Escolha outro agente ou abra uma nova conversa.</div>`
 const tips=s.agent?samplesFor(s).map(t=>t[0]):['Comunicado','CPF','Senha','Salário','Documento','Reunião']
 return `<div class="writeWrap">
 <div class="promptCard">
 <div id="fileList" aria-live="polite">${fileRows(a,s)}</div>
 <div class="readyText" role="textbox" aria-readonly="true" aria-label="Exemplo preenchido">${previewText(s)}</div>
 <div class="composeTools">
 <button class="picker attach" title="Anexar arquivos" aria-label="Anexar arquivos" onclick="fileDialog(${a})">${icon('clip',18)}<span>Anexar</span></button>
 <button class="picker" title="Escolher exemplo" aria-label="Escolher exemplo" onclick="pickExample(${a})">${icon('plus',20)}</button>
 ${a===1?`<button class="picker" onclick="pickExample(1)">${icon('settings',16)} Ferramentas</button>`:''}
 <span class="spacer"></span>
 ${a===2?'<span class="modelName">Sonnet</span>':a===1?'<span class="modelName">Rápido</span>':lib?`<small>${price[a]} crédito${a===4?'s':''} por envio</small>`:''}
 <button id="sendMessage" class="push" ${filesReady(a,s)?'':'disabled'} onclick="${low?'wallet()':'sendExample('+a+')'}" title="${low?'Meus créditos':'Enviar'}" aria-label="${low?'Meus créditos':'Enviar'}">${low?'Sem saldo':s.masked?'Confirmar envio':icon('up',20)}</button>
 </div></div>
 <div class="sampleStrip">${tips.map((t,i)=>`<button class="${s.sample===i?'activeSample':''}" onclick="example(${a},${i})">${t}</button>`).join('')}</div>
 <div class="simulationNote">${icon(a===3?'cpu':'shield',14)} ${s.masked?'Revise o texto mascarado antes de confirmar.':a===3?'Dados sensíveis permitidos. Processamento local simulado.':'Exemplos fictícios · Análise antes do envio'}</div></div>`
}
function renderWorkspace(a){
 const s=space(a),thread=s.list[s.index],lib=!free(a),t=themes[a]
 const mainTitle=lib?`<button class="modelBtn" onclick="envSwitch()">${appIcon(a,24)}${apps[a]}${icon('downV',15)}</button>`:`<b class="serviceWord">${apps[a]}</b>`
 surface.innerHTML=`<section class="workbench ${t} ${s.folded?'folded':''} ${thread?'hasMessages':'fresh'}">
 ${chatSidebar(a)}
 <div class="chatSpace">
 <div class="workHead"><div class="row"><button class="unfold" title="Menu" aria-label="Menu" onclick="fold(${a})">${icon('panel',19)}</button>${mainTitle}</div>
 ${lib?`<button class="fund" onclick="wallet()">${icon('coins',17)} ${fmt(left(signed,a))} créditos</button>`:`<button class="personalBadge" onclick="changeAccount()"><span>Pessoal</span>${personIcon(signed)}</button>`}</div>
 ${lib?agentHeader(a):''}
 ${thread?`<div class="feed" id="stream"><div class="feedInner">${thread.items.map(([msg,reply,files])=>`<div class="talkUser">${sentFiles(files)}${msg}</div><div class="talkReply">${a===0?'':thread.agent?emblem(thread.agent):appIcon(a,28)}<div>${lib?`<strong>${thread.agent?catalog[thread.agent].title+' · ':''}${apps[a]}</strong>`:''}<div class="replyBody">${reply}</div></div></div>`).join('')}</div></div>`:`<div class="welcome">${greeting(a)}</div>`}
 ${compose(a,s)}
 </div></section>`
 if(thread)$('stream').scrollTop=$('stream').scrollHeight
}

