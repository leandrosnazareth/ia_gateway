
'use strict'
Object.assign(paths,{plus:'M12 5v14M5 12h14',door:'M10 3H4v18h6M9 12h12M16 7l5 5-5 5',back:'M20 12H4m7-7-7 7 7 7',forward:'M4 12h16m-7-7 7 7-7 7',house:'m3 10 9-8 9 8v11h-7v-7h-4v7H3z',lock:'M5 10h14v11H5zM8 10V7a4 4 0 0 1 8 0v3M12 14v3',switcher:'M3 7h17l-4-4M21 17H4l4 4',key:'M13 10a5 5 0 1 1 2 2L8 19H5v2H2v-5z',file:'M5 2h9l5 5v15H5z M14 2v6h5 M9 12h6 M9 16h6',warn:'M12 3 2 21h20L12 3zM12 10v4m0 3v.3'})
const brand=`<div class="brand"><svg width="36" height="40" viewBox="0 0 36 40"><path fill="#4b7bff" d="M18 1 34 7v12Q34 31 18 39 2 31 2 19V7z"/><path fill="#81ccff" d="M18 1 34 7 18 39z"/><path fill="none" stroke="white" stroke-width="3.5" stroke-linejoin="round" d="M10 25V12l8 10 8-10v13"/></svg><div>MGS<span> AI</span></div></div>`
const shieldArt=`<svg viewBox="0 0 540 370" aria-hidden="true"><defs>
<linearGradient id="fade" x1="0" y1="0" x2="1" y2="1"><stop stop-color="#baddff"/><stop offset=".53" stop-color="#538eff"/><stop offset="1" stop-color="#2c54d9"/></linearGradient>
<linearGradient id="inner" x1=".4" y1="0" x2=".6" y2="1"><stop stop-color="#578dff"/><stop offset="1" stop-color="#193bb7"/></linearGradient>
<radialGradient id="glow"><stop stop-color="#779eff" stop-opacity=".63"/><stop offset="1" stop-color="#2056aa" stop-opacity="0"/></radialGradient>
</defs><circle cx="270" cy="185" r="180" fill="url(#glow)"/>
${[160,136,110].map((r,i)=>`<circle cx="270" cy="185" r="${r}" stroke="#bcdcff" stroke-opacity=".28" stroke-dasharray="${i===1?'3 7':'none'}" fill="none"/>`).join('')}
<g transform="rotate(-18 270 185)"><ellipse cx="270" cy="185" rx="247" ry="91" stroke="#97cdff" stroke-opacity=".53" fill="none"/><circle cx="99" cy="119" r="6" fill="#91caff"/><circle cx="429" cy="255" r="6" fill="#679fff"/></g>
<path d="M270 65 367 101v72q0 81-97 133-97-52-97-133V101z" fill="url(#fade)" stroke="#b3dcff" stroke-width="2"/><path d="M270 80 354 111v62q0 71-84 117-84-46-84-117V111z" fill="url(#inner)" stroke="#c1e4ff"/><path fill="#bceaff" opacity=".19" d="M270 80 354 111v62q0 71-84 117z"/><path stroke="white" d="M230 174l28 28 55-60" stroke-width="14" fill="none" stroke-linecap="round" stroke-linejoin="round"/>
${[[106,220,'lock'],[400,85,'chat'],[380,256,'cpu']].map(([x,y,k])=>`<g transform="translate(${x} ${y})"><rect stroke="#91baff" stroke-opacity=".7" fill="#2854a4" width="46" height="46" rx="13"/><path transform="translate(11 11)" stroke="white" stroke-width="1.6" fill="none" stroke-linecap="round" stroke-linejoin="round" d="${paths[k]}"/></g>`).join('')}</svg>`
names.push('Alex Silva')
users.push({name:names[12],area:'Segurança da Informação',quota:100000,spent:6400,auth:[true,true,true,true]})
const personas=[0,2,12],loginNames=['ana.ribeiro','camila.rocha','alex.silva'],roles=['Colaboradora','Colaboradora','Administrador'],addresses=['chatgpt.com','gemini.google.com','claude.ai','llama.interno']
const personIcon=i=>`<span class="avatar ${i===12?'purple':i===2?'green':'blue'}">${names[i].split(' ').map(x=>x[0]).join('')}</span>`
const labelRole=i=>roles[personas.indexOf(i)]
let signed=null,selected=0,tabs=[],tab=0
const surface=$('surface'),chromeBar=$('chrome'),lockScreen=$('login')
function choose(i){
 selected=i
 
 
 document.querySelectorAll('.profileBtn').forEach((el,k)=>{el.setAttribute('aria-pressed',String(k===i));el.classList.toggle('selected',k===i)})
 $('adlogin').value='CORP\\'+loginNames[i]
 $('enterText').textContent='Entrar com AD'
}
function login(i=0){
 Object.values(histories).forEach(s=>s.files=[])
 signed=null;tab=0;tabs=[];menu(false);modal.close();$('browser').hidden=true;lockScreen.hidden=false
 surface.innerHTML=chromeBar.innerHTML=out.innerHTML=$('side').innerHTML=modal.innerHTML=''
 $('toast').classList.add('hidden');$('admin').hidden=true
 lockScreen.innerHTML=`<div class="splash">${brand}<div class="art">${shieldArt}</div><div><h1>Navegador<br>corporativo de IA</h1><p>Acesse as IAs autorizadas pela empresa com proteção de dados e controle de acesso.</p></div></div>
 <div class="loginArea"><div class="authBox">${badge('Ambiente de demonstração','blue')}
 <h1>Entrar no MGS AI</h1><p>Escolha um perfil para simular o login pelo Active Directory.</p>
 <h3>Perfil de acesso</h3><div role="group" aria-label="Perfis de demonstração">
 ${personas.map((u,k)=>`<button type="button" class="profileBtn" onclick="choose(${k})">${personIcon(u)}<span><b>${names[u]}</b><small>${u===12?'Administrador · Painel e navegador':users[u].area+' · '+(allowed(users[u],3)?'Com IA local':'Sem IA local')}</small></span><span class="radio"></span></button>`).join('')}</div>
 <form id="loginform" autocomplete="off"><div class="loginInputs"><label>Usuário de rede<input readonly id="adlogin" autocomplete="off"></label><label>Senha simulada<input readonly value="••••••••••" autocomplete="off"></label></div><button class="primary enter" type="submit">${icon('lock',18)}<span id="enterText">Entrar com AD</span></button></form><div class="note">Todos os dados são fictícios. Nenhuma credencial real é solicitada.</div></div></div>`
 choose(i);$('loginform').onsubmit=e=>{e.preventDefault();enter()};window.scrollTo(0,0)
}
function enter(){
 if(signed!==null)return
 if(!fleet[personas[selected]].active){dialog('Estação suspensa','<p class="pad">O administrador suspendeu este dispositivo. Use o perfil de Alex Silva para reativá-lo em Dispositivos.</p><button class="primary pad" onclick="login(2)">Escolher administrador</button>');return}
 signed=personas[selected];lockScreen.innerHTML='';lockScreen.hidden=true;$('browser').hidden=false;page=0;period=7;role='Todos';mode=provider='Todas';search=''
 const first=signed===12?'admin':'home';tabs=[{hist:['home'],at:0}];tab=0;if(first==='admin')openPage('admin');else paint()
}
function changeAccount(){
 dialog('Trocar perfil',`<p class="pad">A sessão atual será encerrada. As configurações e os eventos da demonstração serão mantidos até recarregar a página.</p><div class="roleSwitch">${personas.map((id,k)=>id===signed?'':`<button class="profileBtn" onclick="login(${k})">${personIcon(id)}<span><b>${names[id]}</b><small>${id===12?'Administrador · Painel e navegador':users[id].area+' · '+(allowed(users[id],3)?'Com IA local':'Sem IA local')}</small></span></button>`).join('')}</div><div class="actions"><button onclick="login(selected)">Sair</button></div>`)
}
const appSvg=[
 `<rect width="40" height="40" fill="#142424"/><g fill="none" stroke="white" stroke-width="1.9">${[0,60,120,180,240,300].map(n=>`<path transform="rotate(${n} 20 20)" d="M15 17v-5a7 7 0 0 1 13-2l2 4-10 6"/>`).join('')}</g>`,
 '<rect width="40" height="40" fill="#eff3ff"/><path fill="#4278f6" d="M20 2Q21 18 38 20Q21 22 20 38Q18 22 2 20Q18 18 20 2"/><path fill="#d7547c" d="M20 2Q21 18 38 20L20 20Z"/><path fill="#8065da" d="M38 20Q21 22 20 38V20Z"/>',
 `<rect width="40" height="40" fill="#fcf0e8"/><g stroke="#d4653d" stroke-linecap="round" stroke-width="3.4">${Array.from({length:13},(_,i)=>`<path d="M20 20V${5+i%3}" transform="rotate(${i*27.69} 20 20)"/>`).join('')}</g>`,
 '<rect width="40" height="40" fill="#e9f0ff"/><path d="M4 26C9 3 15 12 21 21S31 33 35 26C37 18 30 5 24 15L15 27Q4 38 4 26Z" stroke="#255fe1" fill="none" stroke-width="3.6"/>'
]
const appIcon=(i,w=40)=>`<span class="appIcon" style="width:${w}px;height:${w}px"><svg viewBox="0 0 40 40" aria-hidden="true">${appSvg[i]}</svg></span>`
appSvg[4]=appSvg[1]
appSvg[0]=`<rect width="40" height="40" rx="10" fill="#171717"/><g transform="translate(20 20)" stroke="#fff" fill="none" stroke-width="1.8" stroke-linejoin="round">${Array.from({length:6},(_,i)=>`<path transform="rotate(${i*60})" d="M-4.5 2.598v-10.3a7.2 7.2 0 0 1 13.45-3.55L10-9.4M-4.5-2.598 0-5.196l4.5 2.598"/>`).join('')}</g>`
appSvg[1]=appSvg[4]='<rect width="40" height="40" rx="10" fill="#f4f7ff"/><path fill="#4b81f4" d="M20 2Q22 18 38 20Q22 22 20 38Q18 22 2 20Q18 18 20 2"/><path fill="#d85c91" d="M20 2Q18 18 2 20Q18 20 20 2"/><path fill="#8656df" d="M20 2Q18 20 2 20L17 22Q21 16 20 2"/>'
addresses.push('mgs-ai://empresa/gemini')
apps.push('Gemini corporativo')
enabled.push(true)
users.forEach((u,i)=>{u.auth.push(i%4!==3);u.quota=50000;u.spent=i===0?15000:Math.min(49999,u.spent);u.corp={quota:10000,spent:i===2?9997:2500}})
rules.forEach(r=>r.push(null,'Bloquear'))
const current=()=>tabs[tab].hist[tabs[tab].at]
const tabName=r=>r==='home'?'Início':r==='admin'?'Administração':apps[r]
const tabIcon=r=>r==='home'?icon('house',16):r==='admin'?icon('shield',16):appIcon(r,18)
function openPage(r,force=false){
 if(signed===null||r==='admin'&&signed!==12)return
 const exists=tabs.findIndex(t=>t.hist[t.at]===r)
 if(exists>=0&&!force)tab=exists
 else if(force||tabs.length<8&&r!=='home'&&current()==='home'){tab=tabs.push({hist:[r],at:0})-1}
 else{const t=tabs[tab];t.hist.splice(t.at+1,Infinity,r);t.at++}
 paint()
}
function focusTab(i){tab=i;paint()}
function closeTab(i){tabs.splice(i,1);if(i<tab)tab--;tab=Math.max(0,Math.min(tab,tabs.length-1));if(!tabs.length)tabs=[{hist:['home'],at:0}];paint()}
function backBy(n){const t=tabs[tab];if(t.at+n>=0&&t.at+n<t.hist.length){t.at+=n;paint()}}
function newTab(){if(tabs.length>=8){toast('Feche uma aba para abrir outra.');return}openPage('home',true)}
function chromeButtons(){
 const t=tabs[tab],r=current()
 chromeBar.innerHTML=`<div class="tabbar">${brand}<div class="tabs">${tabs.map((a,i)=>`<div class="tab ${i===tab?'active':''}"><button onclick="focusTab(${i})">${tabIcon(a.hist[a.at])}${tabName(a.hist[a.at])}</button><button class="closeTab" aria-label="Fechar aba ${tabName(a.hist[a.at])}" onclick="closeTab(${i})">${icon('close',14)}</button></div>`).join('')}</div><button class="addTab" aria-label="Nova aba" title="Nova aba" onclick="newTab()">${icon('plus')}</button><span class="demoText">Demonstração</span></div>
 <div class="toolbar"><button class="buttonIcon" aria-label="Voltar" onclick="backBy(-1)" ${t.at===0?'disabled':''}>${icon('back',17)}</button><button class="buttonIcon navForward" aria-label="Avançar" onclick="backBy(1)" ${t.at===t.hist.length-1?'disabled':''}>${icon('forward',17)}</button>
 <button class="buttonIcon" title="Início" aria-label="Início" onclick="openPage('home')">${icon('house',18)}</button>
 <div class="url">${icon('shield',16)}<span>${r==='home'?'mgs-ai://inicio':r==='admin'?'mgs-ai://administracao':addresses[r]+'　·　Simulação'}</span></div>
 ${signed===12?`<button class="topBtn" aria-label="Administração" title="Administração" onclick="openPage('admin')">${icon('home',17)}<span>Administração</span></button>`:''}
 <button class="topBtn" aria-label="Meus créditos" title="Meus créditos" onclick="wallet()">${icon('coins',18)}<span>Meus créditos</span></button><button class="account" title="Trocar perfil" aria-label="Trocar perfil" onclick="changeAccount()">${personIcon(signed)}<div>${names[signed]}<small>Trocar perfil</small></div>${icon('switcher',16)}</button>
 <button class="buttonIcon" aria-label="Sair" title="Sair" onclick="login(selected)">${icon('door',18)}</button></div>`
 document.querySelector('.tab.active')?.scrollIntoView({block:'nearest',inline:'nearest'})
}
function paint(){
 if(signed===null)return
 const r=current(),isAdmin=r==='admin'&&signed===12
 menu(false);chromeButtons();surface.hidden=isAdmin;$('admin').hidden=!isAdmin
 if(isAdmin){surface.innerHTML='';draw()}else if(r==='home'){surface.innerHTML=homeScreen()}else chat(r)
 surface.scrollTop=0
}


const prompts=[
 ['Comunicado','Prepare um comunicado curto sobre a manutenção do portal na sexta-feira, das 18h às 20h.','Manutenção programada\n\nNesta sexta-feira, o portal ficará indisponível das 18h às 20h para manutenção. Salve seu trabalho antes das 18h. O acesso será restabelecido após a conclusão do serviço.'],
 ['CPF','Escreva uma confirmação de cadastro para o colaborador com CPF 000.000.000-00.','Cadastro confirmado. Os dados do colaborador foram registrados. Para solicitar alterações, entre em contato com o RH.','000.000.000-00'],
 ['Credencial','Revise o comunicado de troca de senha. A senha temporária é SENHA_FICTICIA.','Sugestão de comunicado\n\nSolicitamos que você redefina a senha pelo portal interno. Acesse a opção de recuperação e siga as instruções.','SENHA_FICTICIA'],
 ['Salário','Calcule um reajuste de 5% para uma pessoa com salário de R$ 4.000,00.','O reajuste é de R$ 200,00. O novo salário passa a ser R$ 4.200,00.','R$ 4.000,00'],
 ['Documento','Resuma a minuta marcada como CONFIDENCIAL sobre a abertura de uma nova filial em abril.','A minuta prevê a abertura de uma filial em abril. A equipe precisa confirmar o orçamento e os responsáveis pela implantação.','CONFIDENCIAL sobre a abertura de uma nova filial em abril'],
 ['Reunião','Organize uma pauta de 30 minutos para a reunião de acompanhamento do projeto.','Pauta de acompanhamento\n\n5 min — Atualizar os objetivos da semana.\n10 min — Revisar entregas e pendências.\n10 min — Resolver impedimentos.\n5 min — Definir os próximos responsáveis e prazos.']
]
const canned=[
 ['Revisão de comunicado','Resuma o aviso de atualização do portal.','O portal terá uma atualização na sexta-feira. A equipe de TI avisará quando o serviço estiver disponível.'],
 ['Pauta de acompanhamento',prompts[5][1],prompts[5][2]],
 ['Plano de integração','Sugira três ações para receber novos colaboradores.','1. Apresentar a equipe e o espaço de trabalho.\n2. Confirmar os acessos às ferramentas.\n3. Agendar uma conversa de acompanhamento.'],
 ['Planejamento interno','Como organizar a revisão interna de acessos?','Liste os usuários ativos, confira as permissões com cada gestor e registre as alterações aprovadas.']
]
canned.push(['Resumo da reunião','Liste as decisões da reunião de planejamento.','A equipe aprovou o calendário de entregas e agendou uma revisão para sexta-feira.'])
const histories={}
function space(a){
 const key=signed+'_'+a
 return histories[key]??={list:[{label:canned[a][0],items:[[canned[a][1],canned[a][2]]]}],index:-1,sample:[0,5,0,3,0][a],masked:false}
}
function homeScreen(){
 const u=users[signed]
 const arr=apps.map((_,i)=>i).filter(a=>allowed(u,a)).sort((a,b)=>(space(b).last||0)-(space(a).last||0))
 return `<div class="start"><div class="split"><div><h1>Olá, ${u.name.split(' ')[0]}!</h1><p>Escolha uma IA para começar ou retome uma conversa.</p></div><button onclick="changeAccount()">${icon('switcher',17)} Trocar perfil AD</button></div>
 ${shortcuts()}
 <div class="startCols"><div class="box"><h2>Conversas recentes</h2>${arr.map(a=>{const s=space(a),idx=s.list.findIndex(t=>t.items.length);return idx<0?'':`<button class="entry" onclick="resume(${a},${idx})">${appIcon(a,35)}<span>${s.list[idx].label}<small>${apps[a]} · ${s.list[idx].when||'Exemplo de conversa'}</small></span></button>`}).join('')||'<p>Sem histórico disponível.</p>'}</div>
 <div class="box"><h2>${signed===12?'Administração':'Experimente os controles'}</h2>
 ${signed===12?`<button class="entry" onclick="adminPage(1)"><span class="sq">${icon('people')}</span><span>Gerenciar acessos<small>Liberar o Llama para Camila Rocha</small></span></button><button class="entry" onclick="adminPage(5)"><span class="sq green">${icon('log')}</span><span>Consultar auditoria<small>Revisar acessos e bloqueios</small></span></button>`:''}
 <button class="entry" onclick="scenario(0,1)"><span class="sq red">${icon('shield')}</span><span>Testar envio de CPF<small>ChatGPT · Exemplo preenchido</small></span></button>
 <button class="entry" onclick="scenario(3,3)"><span class="sq green">${icon('cpu')}</span><span>Simular reajuste salarial<small>Llama · Dados internos fictícios</small></span></button>
 ${signed!==12?`<button class="entry" onclick="login(2)"><span class="sq purple">${icon('people')}</span><span>Testar perfil de administrador<small>Sair e entrar como Alex Silva</small></span></button>`:''}</div></div>
 <div class="info pad">Demonstração com respostas prontas. As mensagens e as permissões ficam somente nesta sessão.</div></div>`
}
function adminPage(p){if(signed===12){openPage('admin');go(p)}}
function resume(a,i){threadOpen(a,i);openPage(a)}
function scenario(a,n){if(signed===null)return;const s=space(a);s.files=[];s.index=-1;s.agent=0;s.sample=n;s.masked=false;modal.close();openPage(a)}
function previewText(s){let p=samplesFor(s)[s.sample];return s.masked?p[1].replace(s.agent?p[4]:p[3],'['+cats[s.agent?p[3]:s.sample-1].toUpperCase()+']'):p[1]}
function example(a,i){let s=space(a);s.sample=i;s.masked=false;chat(a)}
function historySelect(a,i){threadOpen(a,i);chat(a)}
function chat(a){
 if(signed===null||!Number.isInteger(a))return
 const u=users[signed]
 if(!allowed(u,a)){
 surface.innerHTML=`<div class="accessError box"><span class="sq red">${icon('lock')}</span><h2>Acesso restrito</h2><p>${!enabled[a]?'Esta plataforma está suspensa para toda a empresa.':u.name+' não tem permissão para usar '+apps[a]+'. O administrador pode liberar o acesso em Colaboradores.'}</p><div class="btns"><button onclick="openPage('home')">Voltar ao início</button><button class="primary" onclick="${signed===12?'adminPage(1)':'login(2)'}">${signed===12?'Gerenciar acesso':'Testar como administrador'}</button></div></div>`;return}
 renderWorkspace(a)
}
let order=0
function eventAdd(a,cat,question,answer,attachment){
 const blocked=cat>=0
 let x={agent:space(a).agent||0,id:events.length,d:0,date:date(0),time:clock(),u:signed,a,cat,status:blocked?'Bloqueada':'Permitida'}
 if(!blocked&&(a===3||a===4||externalLog)){x.prompt=question;x.reply=answer}
 if(attachment)x.attachment=attachment
 events.unshift(x);(a===3?loc:ext)[29]++
}
function clock(){return new Date().toLocaleTimeString('pt-BR',{hour:'2-digit',minute:'2-digit'})}
function maskIt(a){space(a).masked=true;modal.close();chat(a)}
function sendExample(a){
 if(signed===null||current()!==a)return
 const s=space(a),u=users[signed],n=s.sample,k=s.agent||0,task=samplesFor(s)[n],cat=k?(task[3]??-1):n-1
 if(!allowed(u,a)||agentBlocked(a))return chat(a)
 if(!filesReady(a,s))return
 if(!free(a)&&left(signed,a)<price[a]){wallet();return}
 if(a!==3&&cat>=0&&cat<4&&!s.masked){
 const mask=rules[cat][a]==='Mascarar'
 eventAdd(a,cat)
 if(mask){maskIt(a);toast('Original bloqueado. Revise o texto mascarado e confirme o envio.');return}
 dialog('Envio bloqueado',`<div class="check red"><b>${policies[cat]}</b><p>O conteúdo ficou no editor protegido. O registro de auditoria contém o motivo, sem o texto bloqueado.</p></div><p class="pad">${offerLocal&&allowed(u,3)&&agentAllowed(3,k)?'Você pode revisar a mensagem em uma conversa local. O envio exige sua confirmação.':'Edite o exemplo ou remova a informação detectada antes de continuar.'}</p><div class="actions btns"><button onclick="modal.close()">Voltar ao editor</button><button onclick="maskIt(${a})">Mascarar dado</button>${offerLocal&&allowed(u,3)&&agentAllowed(3,k)?`<button class="primary" onclick="moveDraft(${a})">Usar IA local</button>`:''}</div>`)
 return
 }
 const question=previewText(s),reply=k?task[2]:s.masked&&n===3?'Para calcular o reajuste sem expor o salário, multiplique o valor original por 1,05.':s.masked&&n===4?'Para resumir a minuta, forneça somente os trechos públicos autorizados.':prompts[n][2]
 debit(a)
 const sent=(s.files||[]).map(f=>f.name)
 eventAdd(a,-1,question,reply,sent.length?{count:sent.length,status:a===3?'Uso local sem verificação':'Verificado e liberado'}:null)
 s.files=[]
 let thread=s.list[s.index]
 if(thread)s.list.splice(s.index,1)
 else thread={agent:k,label:k?task[0]:['Comunicado de manutenção','Confirmação de cadastro','Troca de senha','Reajuste salarial','Resumo de minuta','Pauta de reunião'][n],items:[]}
 thread.items.push([question,reply,sent]);thread.when=clock();s.list.unshift(thread);s.index=0;s.last=++order;s.masked=false;s.sample=k?(n+1)%samplesFor(s).length:n===5?0:5;chat(a)
}


nav.push('Dispositivos','Relatórios','Configurações')
icons.push('monitor','bars','sliders')
Object.assign(paths,{monitor:'M2 4h20v13H2zM12 17v4m-5 0h10',bars:'M4 3v18h17M9 17v-5m5 5V4m5 13V8',sliders:'M3 7h9m4 0h5M3 17h4m4 0h10M12 5h4v4h-4zM7 15h4v4H7z'})
let externalLog=false,offerLocal=true
const fleet=users.map((u,i)=>({active:true,version:[1,6,9].includes(i)?'1.0.3':'1.1.0'}))
function devices(){
 const stale=fleet.filter(x=>x.version!=='1.1.0').length
 return title('Dispositivos','Estações associadas às contas do Active Directory.')+
 `<div class="box"><div class="split"><h2>${stale?stale+' com atualização pendente':'Versões atualizadas'}</h2><button class="primary" onclick="updateAll()" ${stale?'':'disabled'}>Atualizar pendentes</button></div>
 ${table(['Estação','Colaborador','Versão','Acesso',''],fleet.map((m,i)=>`<tr><td>PC-${q(i+1)}</td><td>${person(i)}</td><td>${badge(m.version,m.version==='1.1.0'?'gray':'purple')}</td><td>${badge(m.active?'Habilitado':'Suspenso',m.active?'green':'red')}</td><td>${i===signed?'Nesta estação':`<button class="link" onclick="machine(${i})">${m.active?'Suspender':'Reativar'}</button>`}</td></tr>`).join(''))}</div>`
}
function updateAll(){fleet.forEach(x=>x.version='1.1.0');save('Estações atualizadas para a versão 1.1.0')}
function machine(i){
 let m=fleet[i];dialog((m.active?'Suspender':'Reativar')+' PC-'+q(i+1)+'?',`<form id="machine"><p class="pad">Esta alteração afeta o próximo login de ${names[i]} no navegador de demonstração.</p>${actions('Confirmar')}</form>`)
 $('machine').onsubmit=e=>{e.preventDefault();m.active=!m.active;save('PC-'+q(i+1)+(m.active?' reativado':' suspenso'))}
}
function summaryData(){
 let data=inrange()
 return [...new Set(users.map(u=>u.area))].map(area=>{
 const all=data.filter(x=>users[x.u].area===area),local=all.filter(x=>x.a===3).length,corp=all.filter(x=>x.a===4).length,blocks=all.filter(x=>x.cat>=0).length
 return [area,new Set(all.map(x=>x.u)).size,all.length-local-corp,local,corp,blocks,all.length]
 })
}
const summaryHead=['Departamento','Colaboradores ativos','Pessoais','Locais','Corporativas','Bloqueadas','Total']
function reports(){
 const data=summaryData()
 return title('Relatórios','Uso por departamento de '+date(period-1)+' a 18/12/2026',range())+`<div class="box"><div class="split"><h2>Volume de mensagens</h2><button onclick="downloadTeam()">${icon('down',16)}Exportar CSV</button></div>
 ${table(summaryHead,data.map(r=>'<tr>'+r.map(x=>'<td>'+x+'</td>').join('')+'</tr>').join(''))}</div><p class="mini">Os totais incluem as tentativas bloqueadas.</p>`
}
function downloadTeam(){
 const t=[summaryHead,...summaryData()].map(r=>r.join(';')).join('\r\n')
 const a=document.createElement('a');a.href=URL.createObjectURL(new Blob(['\uFEFF'+t],{type:'text/csv;charset=utf-8;'}));a.download='departamentos-'+period+'-dias.csv';a.click();setTimeout(()=>URL.revokeObjectURL(a.href),2000)
}
function settings(){return title('Configurações','Preferências para o navegador de demonstração.')+`<div class="box"><h2>Mensagens e auditoria</h2>
 <div class="item split"><div><b>Oferecer o Llama após um bloqueio</b><p>Apenas colaboradores autorizados podem revisar o texto na IA local.</p></div><button onclick="setting(0)">${offerLocal?'Desativar':'Ativar'}</button></div>
 <div class="item split"><div><b>Consulta de conversas externas fictícias</b><p>${externalLog?'Ativa para novos envios permitidos.':'Apenas metadados nos novos eventos externos.'} O texto bloqueado nunca entra na auditoria.</p></div><button onclick="setting(1)">${externalLog?'Desativar':'Ativar'}</button></div>
 <div class="item"><b>Autenticação</b><p>Active Directory simulado · Domínio CORP · Login obrigatório a cada troca de perfil.</p></div></div>
 <div class="notice pad" style="margin-top:18px">Nenhum provedor real está conectado. A captura de conteúdo em produção dependerá das permissões de cada serviço e das regras de privacidade da empresa.</div>`}
function setting(i){
 if(i===0){offerLocal=!offerLocal;save('Sugestão de uso local '+(offerLocal?'ativada':'desativada'))}
 else{externalLog=!externalLog;save('Consulta de conversas externas fictícias '+(externalLog?'ativada':'desativada'))}
}
nav.push("Créditos");icons.push("coins");requests.push({who:1,a:3,qty:100,why:"Apoiar projeto interno",state:"Pendente"})
Object.assign(paths,{bank:'M2 9 12 3l10 6H2z M5 12v6m5-6v6m4-6v6m5-6v6 M3 21h18',ledger:'M3 7h17l-4-4m4 4-4 4M21 17H4l4 4m-4-4 4-4',agents:'M4 7h16v12H4z M12 3v4M8 12v2m8-2v2M1 11v4m22-4v4'})
nav.push('Agentes')
icons.push('agents')
login()

