
const catalog=[
 {title:'Assistente geral',icon:'chat',hint:'Converse livremente usando os exemplos do navegador.'},
 {title:'Conciliação Bancária',icon:'bank',hint:'Compare o extrato com os lançamentos e encontre divergências.',tasks:[
 ['Conferir extrato','Compare os lançamentos fictícios. Extrato de R$ 1.250, R$ 780 e R$ 45. Sistema com R$ 1.250 e R$ 780.','Dois lançamentos conferem, somando R$ 2.030,00.\n\nExtrato  ·  R$ 2.075,00\nSistema  ·  R$ 2.030,00\nDiferença  ·  R$ 45,00\n\nO valor de R$ 45,00 aparece somente no extrato. Confira a descrição e o comprovante antes de registrar qualquer ajuste.'],
 ['Duplicidades','O extrato mostra uma cobrança de R$ 320,00. No sistema há duas linhas de R$ 320,00 com a mesma referência DEMO-18. Identifique a divergência.','Possível duplicidade em DEMO-18.\n\nO sistema soma R$ 640,00 e o extrato registra R$ 320,00. Compare os identificadores das duas linhas e os comprovantes. Mantenha a diferença de R$ 320,00 em revisão.'],
 ['Dados bancários','Na conta fictícia 0000-0, compare o débito de R$ 380 com o lançamento de R$ 308.','O débito é R$ 72,00 maior que o lançamento. Os algarismos podem ter sido invertidos. Confira o documento de origem antes de corrigir o valor.',2,'0000-0']
 ]},
 {title:'Contas a Pagar e Receber',icon:'ledger',hint:'Organize vencimentos, cobranças e previsões de caixa.',tasks:[
 ['Contas a pagar','Organize os pagamentos fictícios por vencimento. Fornecedor A, R$ 2.400 em 22/12. Fornecedor B, R$ 850 em 19/12. Fornecedor C, R$ 500 em 21/12.','Agenda de pagamentos\n\n19/12  ·  Fornecedor B  ·  R$ 850,00\n21/12  ·  Fornecedor C  ·  R$ 500,00\n22/12  ·  Fornecedor A  ·  R$ 2.400,00\n\nTotal previsto de R$ 3.750,00. Nenhum pagamento foi executado.'],
 ['Contas a receber','Em 18/12, separe os recebíveis em aberto. Título A, R$ 900 com vencimento em 15/12. Título B, R$ 1.300 com vencimento em 21/12.','Total em aberto de R$ 2.200,00.\n\nVencido  ·  Título A, R$ 900,00, há 3 dias.\nA vencer  ·  Título B, R$ 1.300,00, em 3 dias.\n\nConfira a baixa do título A antes de encaminhar a cobrança.'],
 ['Fluxo de caixa','Projete o saldo de uma semana com R$ 5.000 de saldo inicial, R$ 2.200 de recebimentos e R$ 3.750 de pagamentos.','Saldo final previsto de R$ 3.450,00.\n\nEntradas de R$ 2.200,00 menos saídas de R$ 3.750,00 geram uma redução de R$ 1.550,00 no saldo inicial de R$ 5.000,00.']
 ]},
 {title:'Triagem e Recrutamento',icon:'people',hint:'Organize informações curriculares e prepare entrevistas.',tasks:[
 ['Triagem de currículo','Organize as evidências de um currículo fictício para assistente administrativo. A vaga pede planilhas, atendimento e organização de arquivos. O currículo informa Excel e atendimento ao público.','Evidências por requisito\n\nPlanilhas  ·  Excel mencionado, sem indicação de nível.\nAtendimento  ·  Experiência com atendimento ao público.\nArquivos  ·  A organização de documentos não foi descrita.\n\nPonto para a entrevista — peça um exemplo de como a pessoa organiza e recupera documentos. A ausência de informação no currículo não comprova falta de experiência.'],
 ['Entrevista','Crie três perguntas para uma entrevista de assistente administrativo, com foco em planilhas, atendimento e organização.','1. Que conferência você faria para encontrar registros duplicados em uma planilha?\n\n2. Como você explicaria um atraso a uma pessoa que aguarda atendimento?\n\n3. Como você organizaria os arquivos de um setor para facilitar a busca pela equipe?'],
 ['Cadastro com CPF','Monte uma lista de documentos pendentes no cadastro fictício com CPF 000.000.000-00. Faltam o currículo e o certificado do curso.','Pendências de cadastro\n\n• Currículo atualizado\n• Certificado do curso\n\nA conferência pode ser registrada sem repetir o CPF.',0,'000.000.000-00']
 ]}
]
for(const g of catalog)g.active=[true,true]
function agentAllowed(a,k){return k===0||(!free(a)&&!!catalog[k]?.active[a-3])}
function emblem(k){return `<span class="agentMark tone${k}">${icon(catalog[k].icon,20)}</span>`}
function agentOptions(a,grid=false){
 return catalog.map((g,k)=>!agentAllowed(a,k)||(!k&&grid)?'':`<button type="button" class="agentOption" onclick="selectAgent(${a},${k})">${emblem(k)}<span><b>${g.title}</b>${grid?'':`<small>${g.hint}</small>`}</span></button>`).join('')
}
function agentMenu(a){
 dialog('Selecionar agente',`<p class="sub pad">${apps[a]} · Cada seleção abre uma nova conversa. O histórico anterior continua disponível.</p><div class="agentList">${agentOptions(a)}</div>`)
}
function selectAgent(a,k,n=0){
 if(signed===null||free(a)||!allowed(users[signed],a)||!agentAllowed(a,k))return
 const s=space(a)
 s.files=[];s.agent=k;s.sample=n;s.masked=false;s.index=-1;modal.close();openPage(a)
}
function agentHeader(a){
 const k=space(a).agent||0
 return `<div class="agentHead"><button class="agentSelect" onclick="agentMenu(${a})">${emblem(k)}<span>${k?catalog[k].title:'Selecionar agente'}</span>${icon('downV',16)}</button></div>`
}
function agentWelcome(a){
 const k=space(a).agent||0
 if(k)return `<div class="agentWelcome">${emblem(k)}<h1>${catalog[k].title}</h1><p>${catalog[k].hint}</p></div>`
 const opts=agentOptions(a,true)
 return `<h1>Como posso ajudar hoje?</h1><div class="modelHint">${a===3?'Llama via Ollama · Dados sensíveis permitidos':'Gemini corporativo · Proteção de dados ativa'}</div>${opts?`<div class="agentGrid">${opts}</div>`:''}`
}
function agentAdmin(){
 return title('Agentes','Escolha em quais ambientes cada agente estará disponível.')+
 '<div class="notice">A permissão de acesso ao modelo continua obrigatória. Cada agente usa os créditos e as regras do ambiente selecionado.</div>'+
 catalog.slice(1).map((g,i)=>`<div class="box pad"><div class="row">${emblem(i+1)}<div><h2>${g.title}</h2><p>${g.hint}</p></div></div><div class="btns pad">${[3,4].map(a=>`<button onclick="agentSwitch(${a},${i+1})">${apps[a]} ${badge(agentAllowed(a,i+1)?'Ativo':'Inativo',agentAllowed(a,i+1)?'green':'gray')}</button>`).join('')}</div></div>`).join('')
}
function agentSwitch(a,k){
 if(signed!==12)return
 const g=catalog[k],v=!agentAllowed(a,k)
 dialog((v?'Ativar':'Desativar')+' agente?',`<form id="agentConfig"><p class="pad">${g.title} · ${apps[a]}</p>${actions('Confirmar')}</form>`)
 $('agentConfig').onsubmit=e=>{e.preventDefault();g.active[a-3]=v;save(g.title+' · '+apps[a]+(v?' · Ativado':' · Desativado'))}
}
function samplesFor(s){return s.agent?catalog[s.agent].tasks:prompts}
function threadOpen(a,i){
 const s=space(a);s.files=[];s.index=i;s.agent=s.list[i].agent||0;s.masked=false;s.sample=0
}
function agentBlocked(a){const s=space(a);return !agentAllowed(a,s.agent||0)}
function moveDraft(a){
 const s=space(a)
 if(!s.agent)return scenario(3,s.sample)
 selectAgent(3,s.agent,s.sample)
}

