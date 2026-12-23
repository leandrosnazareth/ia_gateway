'use strict'

// Os trechos fictícios representam texto extraído de cada formato na demonstração.
const fileSamples = [
 ['Comunicado.pdf','Aviso público de manutenção','Manutenção do portal na sexta-feira, das 18h às 20h.'],
 ['Folha de pagamento.xlsx','Salários e dados bancários','Matrícula;Salário;Conta bancária\nDEMO;4000;0000-0'],
 ['Cadastro.png','Imagem com CPF','Cadastro de teste / CPF 000.000.000-00'],
 ['Acessos.txt','Credenciais de teste','Senha: SENHA_FICTICIA'],
 ['Minuta.docx','Documento de uso restrito','CONFIDENCIAL — minuta de contrato'],
 ['Arquivo protegido.zip','Conteúdo indisponível para análise',null]
]
paths.clip='M21 11 11 21a6 6 0 0 1-8.5-8.5L13 2a4 4 0 0 1 5.7 5.7L8.5 18.2a2 2 0 0 1-2.8-2.8L15 6'
const fileRules=[
 /\b(?:cpf|rg|cnpj)\b|\b\d{3}\.?\d{3}\.?\d{3}-?\d{2}\b|\b\d{2}\.?\d{3}\.?\d{3}\/?\d{4}-?\d{2}\b/,
 /\b(?:senhas?|passwords?|segredo|credenciais|tokens?|api[ -]?key|chave (?:de )?api|private key)\b/,
 /\b(?:salarios?|folha (?:de )?pagamento|holerites?|contracheques?|remuneracao|contas? (?:bancarias?|correntes?)|extrato bancario|dados bancarios|chave pix|cartao de credito)\b/,
 /\b(?:confidencial|confidenciais|sigilos[oa]s?|restrit[oa]s?|uso interno|dados sensiveis|prontuarios?|laudo medico)\b/
]
const fileReasons=['CPF ou outro documento pessoal','Senha ou chave de acesso','Dados financeiros','Informação restrita']
let fileSequence=0
function canAttach(a){
 return signed!==null && Number.isInteger(a) && current()===a && allowed(users[signed],a) && !agentBlocked(a)
}
function fileDialog(a){
 if(!canAttach(a))return
 dialog('Anexar arquivos',`<div class="filePolicy ${a===3?'inside':''}">${icon(a===3?'cpu':'shield',22)}
 <span><b>${apps[a]}</b>${a===3?'O Llama local aceita anexos sem verificação de dados sensíveis.':'Cada anexo passa por uma análise simulada. Arquivos sensíveis ou sem leitura ficam bloqueados.'}</span></div>
 <h3>Arquivos de exemplo</h3><div class="fileExamples">${fileSamples.map(([label,hint],i)=>`<button class="entry" onclick="addFiles(${a},[fileSamples[${i}]])"><span class="typeTag t${i}">${label.split('.').pop().toUpperCase()}</span><span>${label}<small>${hint}</small></span>${icon('plus',16)}</button>`).join('')}</div>
 <input type="file" id="localFiles" hidden multiple onchange="addFiles(${a},Array.from(this.files));this.value=''">
 <button class="selectFiles" onclick="$('localFiles').click()">${icon('clip',17)} Selecionar do computador</button>
 <p class="fileHint">Use somente dados fictícios. Nenhum arquivo é enviado a um servidor. ${a===3?'':'A demonstração lê texto UTF-8 de até 2 MB. Para outros formatos, use os exemplos acima.'}</p>`)
}
function fileName(value){
 return String(value).replace(/[\u0000-\u001f\u202a-\u202e\u2066-\u2069]/g,'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]))
}
async function checkFile(source){
 const demo=Array.isArray(source),name=demo?source[0]:source.name
 let body
 if(demo)body=source[2]
 else{
  if(!source.size||source.size>2000000)return {cat:3,reason:source.size?'Acima de 2 MB':'Arquivo vazio'}
  const bytes=await source.arrayBuffer()
  body=new TextDecoder('utf-8',{fatal:true}).decode(bytes)
 }
 if(!body?.trim()||/[\x00-\x08\x0b\x0e-\x1f]/.test(body)||/^\s*(%PDF-|\{\\rtf)/i.test(body))throw Error('Sem leitura')
 const text=(body+'\n'+name).normalize('NFD').replace(/[\u0300-\u036f]/g,'').replace(/_/g,' ').toLowerCase()
 const cat=fileRules.findIndex(rule=>rule.test(text))
 return {cat,reason:fileReasons[cat]}
}
function addFiles(a,sources){
 if(!canAttach(a)||!sources.length)return
 const s=space(a),queue=s.files??=[]
 modal.close()
 const additions=sources.map(source=>({
  id:++fileSequence,name:fileName(Array.isArray(source)?source[0]:source.name),
  state:a===3?'local':'checking',target:a
 }))
 queue.push(...additions)
 chat(a)
 if(a===3)return
 // O original existe apenas durante a leitura. A fila guarda nome e resultado.
 additions.forEach((item,i)=>inspectFile(a,s,queue,item,sources[i]))
}
async function inspectFile(a,s,queue,item,source){
 const [result]=await Promise.all([
  checkFile(source).catch(()=>({cat:3,reason:'Não foi possível ler o conteúdo'})),
  new Promise(resolve=>setTimeout(resolve,1150))
 ])
 if(s.files!==queue||!queue.includes(item)||signed===null||space(a)!==s)return
 item.state=result.cat<0?'approved':'blocked'
 if(result.cat>=0){
  item.reason=result.reason
  eventAdd(a,result.cat,undefined,undefined,{count:1,status:'Bloqueado',reason:result.reason})
 }
 if(current()===a&&canAttach(a)){
  const list=$('fileList')
  if(list)list.innerHTML=fileRows(a,s)
  const send=$('sendMessage')
  if(send)send.disabled=!filesReady(a,s)
 }else if(current()==='admin'&&[0,5,7].includes(page))draw()
}
function removeFile(a,id){
 if(!canAttach(a))return
 const s=space(a)
 const index=s.files.findIndex(f=>f.id===id)
 if(index>=0)s.files.splice(index,1)
 chat(a)
}
function filesReady(a,s){
 return (s.files||[]).every(f=>f.target===a&&f.state===(a===3?'local':'approved'))
}
function fileRows(a,s){
 const files=s.files||[]
 if(!files.length)return ''
 const blocked=files.some(f=>f.state==='blocked')
 const labels={local:'Uso local · Sem verificação',checking:'Analisando conteúdo…',approved:'Liberado para envio',blocked:'Bloqueado'}
 return `<div class="fileQueue">${files.map(f=>`<div class="fileRow ${f.state}">${icon(f.state==='blocked'?'warn':f.state==='local'?'cpu':f.state==='checking'?'find':'shield',20)}
 <div><bdi>${f.name}</bdi><span>${labels[f.state]}${f.reason?' · '+f.reason:''}</span></div>
 <button title="Remover anexo" aria-label="Remover ${f.name}" onclick="removeFile(${a},${f.id})">${icon('close',16)}</button></div>`).join('')}</div>
 ${blocked?'<div class="fileError">Remova os anexos bloqueados para enviar a mensagem.</div>':''}`
}
function sentFiles(names=[]){
 return names.map(name=>`<div class="sentFile">${icon('clip',16)}<bdi>${name}</bdi></div>`).join('')
}
function receiveFiles(event,transfer){
 if(!transfer?.files?.length)return
 event.preventDefault()
 if(signed!==null&&!modal.open&&canAttach(current()))addFiles(current(),Array.from(transfer.files))
}
document.addEventListener('dragover',e=>{if(e.dataTransfer?.types.includes('Files'))e.preventDefault()})
document.addEventListener('drop',e=>{e.preventDefault();receiveFiles(e,e.dataTransfer)})
document.addEventListener('paste',e=>receiveFiles(e,e.clipboardData))
