// Repositório local de demonstração. Substitua este adaptador ao integrar uma API.
'use strict'
const { $,icon,fmt,esc,fold,avatar,person,options,act,tool,goLink,empty,badge,title,
  card,table,bar,toast,dialog,actions,confirmAction,csv,copy,render }=MGS
const departments=['Tecnologia','Financeiro','Recursos Humanos','Operações','Compras','Jurídico']
const statusList=['Concluída','Em andamento','Pendente','Cancelada']
const tones=['green','blue','orange','purple']
const colors=['#0b9b87','#3566e4','#f2a536','#9470d9']
const categories=['Acessos','Materiais','Pessoal','Infraestrutura','Financeiro']
const roles=['Administrador','Consulta']
const keyDB='mgs-ui:demo:v1'
const dayText=value=>new Date(value).toLocaleDateString('pt-BR')
const smallDate=value=>dayText(value).slice(0,5)
const timeText=value=>new Date(value).toLocaleTimeString('pt-BR',{hour:'2-digit',minute:'2-digit'})
const sameDay=(time,days)=>dayText(time)===dayText(dayStart(days))
function dayStart(days){
  const d=new Date()
  d.setHours(0,0,0,0)
  d.setDate(d.getDate()-days)
  return d.getTime()
}
function seed(){
  const names=['Ana Ribeiro','Bruno Costa','Camila Rocha','Daniel Souza','Elisa Lima','Felipe Dias','Gabriela Alves','Hugo Santos','Isabela Nunes','João Braga','Lúcia Freitas','Marcos Reis']
  const people=names.map((name,i)=>({id:i+1,name,area:departments[(i+2)%6],
    email:fold(name).replace(' ','.')+'@exemplo.test',active:i!==11}))
  const subjects=['Acesso ao sistema de ponto','Compra de material de escritório','Atualização de vale-transporte','Manutenção de equipamento','Reembolso de viagem','Permissão na pasta de projetos','Reposição de suprimentos','Inclusão de dependente','Instalação de monitor','Adiantamento de despesas']
  const list=[]
  const volumes=[13,22,17,32,24,38,29,19,26,12,20,33,18,24,11,17,20,14,27,23,35,22,16,27,21,34,20,28,17,22]
  const now=Date.now()
  volumes.forEach((n,d)=>{
    for(let i=0;i<n;i++){
      const j=list.length,k=j%subjects.length
      const created=dayStart(d)+(d===0?Math.floor((now-dayStart(0))*(n-i)/(n+1)):Math.floor((18-i*10/n)*3600000))
      const score=(j*37+d*11)%100
      const status=([1,0,2,1,0][j]??(score<54?0:score<79?1:score<94?2:3))
      const user=people[j%11]
      list.push({id:3184-j,title:subjects[k],category:categories[k%5],person:user.id,
        area:user.area,status:statusList[status],created,notes:'Solicitação de exemplo para '+user.area+'.'})
    }
  })
  return {people,list,lastTicket:list[0].id,lastPerson:people.length,logs:[],pageSize:10,read:false}
}
function load(){
  try{const data=localStorage.getItem(keyDB);if(data)return JSON.parse(data)}catch{}
  return seed()
}
let db=load(),account=0
function save(action,detail){
  if(action)db.logs.unshift({time:Date.now(),action,detail,by:currentUser().name})
  try{localStorage.setItem(keyDB,JSON.stringify(db));return true}
  catch{toast('Armazenamento indisponível. Alterações válidas somente nesta aba.');return false}
}
const profiles=[{name:'Alex Silva',role:roles[0]},{name:'Ana Ribeiro',role:roles[1]}]
const currentUser=()=>profiles[account]
const editable=()=>account===0
const getPerson=id=>db.people.find(p=>p.id===Number(id))
const findTicket=id=>db.list.find(t=>t.id===Number(id))
const statusBadge=status=>badge(esc(status),tones[statusList.indexOf(status)])
const fromDays=days=>db.list.filter(r=>r.created>=dayStart(days-1))
const count=(list,status)=>list.filter(x=>x.status===status).length
const formatId=n=>'SOL-'+String(n).padStart(4,'0')
save()
