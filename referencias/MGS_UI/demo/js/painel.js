// Indicadores e gráficos SVG sem bibliotecas externas.
'use strict'
let period=7
function periodField(){
  return `<label class="dateSelect">${icon('cal',17)}<select aria-label="Período" id="period">${[7,14,30].map(n=>`<option value="${n}" ${period===n?'selected':''}>Últimos ${n} dias</option>`).join('')}</select></label>`
}
function mountPeriod(){
  $('period').onchange=e=>{period=Number(e.target.value);render()}
}
function volumeChart(rows){
  const days=Array.from({length:period},(_,i)=>period-1-i)
  const bucket=days.map(d=>rows.filter(r=>sameDay(r.created,d)))
  const totals=bucket.map(b=>b.length),done=bucket.map(b=>count(b,statusList[0]))
  const step=Math.max(1,Math.ceil(Math.max(...totals)/4))
  const x=i=>100*i/(period-1),y=v=>100-v*25/step
  function line(values,color,key){
    let d='M0 '+y(values[0])
    for(let i=1;i<period;i++){
      const mid=(x(i-1)+x(i))/2
      d+=` C${mid} ${y(values[i-1])},${mid} ${y(values[i])},${x(i)} ${y(values[i])}`
    }
    return `<defs><linearGradient id="${key}" x1="0" y1="0" x2="0" y2="1"><stop stop-color="${color}" stop-opacity=".16"/><stop offset="1" stop-color="${color}" stop-opacity="0"/></linearGradient></defs>
      <path fill="url(#${key})" d="${d} L100 100 H0 Z"/>
      <path d="${d}" stroke="${color}" fill="none" stroke-width="2.7" vector-effect="non-scaling-stroke"/>`
  }
  const ticks=[0,1,2,3,4]
  return `<section class="box chart">
    <h2>Solicitações por dia</h2>
    <div class="leg"><span><i class="dot" style="background:${colors[1]}"></i>Recebidas</span><span><i class="dot" style="background:${colors[0]}"></i>Já concluídas</span></div>
    <div class="plot">
      ${ticks.map(n=>`<span class="tick" style="top:${100-n*25}%">${step*n}</span>`).join('')}
      <svg viewBox="0 0 100 100" preserveAspectRatio="none" aria-hidden="true">
        ${ticks.map(n=>`<path d="M0 ${n*25}H100" stroke="#e0e7f1" stroke-dasharray="4 4" vector-effect="non-scaling-stroke"/>`).join('')}
        ${line(totals,colors[1],'total')+line(done,colors[0],'done')}
      </svg>
      ${days.map((day,i)=>{
        const dt=smallDate(dayStart(day))
        const text=dt+' · '+totals[i]+' recebidas · '+done[i]+' concluídas'
        return (period===7||i%(period===14?2:5)===0?`<span class="xt" style="left:${x(i)}%">${dt}</span>`:'')+
          (period<=14?[totals,done].map((arr,k)=>`<i class="point" style="left:${x(i)}%;top:${y(arr[i])}%;background:${colors[1-k]}"></i>`).join(''):'')+
          `<button class="hot" data-do="daily" data-id="${day}" aria-label="${text}" style="width:${85/period}%;left:${x(i)}%"><span>${text.replaceAll(' · ','<br>')}</span></button>`
      }).join('')}
    </div></section>`
}
function statusChart(rows){
  let start=0
  const data=statusList.map((s,i)=>{
    const qty=count(rows,s),pct=rows.length?qty*100/rows.length:0
    const part=colors[i]+' '+start+'% '+(start+pct)+'%'
    start+=pct
    return {s,qty,pct,part}
  })
  return `<section class="box distribution"><h2>Por situação</h2>
    <div class="ring" style="background:${rows.length?'conic-gradient('+data.map(r=>r.part).join(',')+')':'#edf1f7'}">
      <div><b>${fmt(rows.length)}</b><small>solicitações</small></div></div>
    <div class="breakdown">${data.map((r,i)=>`<button data-do="byStatus" data-id="${i}"><i class="dot" style="background:${colors[i]}"></i><span>${r.s}</span><b>${r.qty}</b><small>${Math.round(r.pct)}%</small></button>`).join('')}</div>
  </section>`
}
function dashboard(){
  const rows=fromDays(period)
  const metrics=[
    ['Total de solicitações',rows.length,'log','blue',-1],
    ['Em andamento',count(rows,statusList[1]),'clock','purple',1],
    ['Pendentes',count(rows,statusList[2]),'warn','orange',2],
    ['Concluídas',count(rows,statusList[0]),'check','green',0]
  ]
  return title('Visão geral','Acompanhe as solicitações da sua equipe.',
    `<div class="btns">${periodField()}${newButton('tickets')}</div>`)+
    `<div class="grid cards">${metrics.map(([label,num,ico,tone,id])=>{
      const info=id<0?smallDate(dayStart(period-1))+' a '+smallDate(Date.now()):percent(num,rows.length)+' do total'
      return card(label,fmt(num),info,ico,tone).replace('</strong>',`</strong><button class="stretch" data-do="byStatus" data-id="${id}" aria-label="Ver ${label}"></button>`)
    }).join('')}</div>
    <div class="grid charts">${volumeChart(rows)}${statusChart(rows)}</div>
    <section class="box"><div class="between"><h2>Solicitações recentes</h2>${act('byStatus','Ver todas','','link',-1)}</div>
      ${ticketTable(rows.slice(0,5),true)}</section>`
}
function percent(n,total){
  return (total?n/total:0).toLocaleString('pt-BR',{style:'percent',maximumFractionDigits:1})
}
function reportRows(){
  const rows=fromDays(period)
  return departments.map(area=>{
    const subset=rows.filter(t=>t.area===area)
    return [area,subset.length,...statusList.map(s=>count(subset,s)),percent(count(subset,statusList[0]),subset.length)]
  })
}
const reportColumns=['Departamento','Total',...statusList,'Conclusão']
function reports(){
  return title('Relatórios','Solicitações por departamento e situação atual.',
    `<div class="btns">${periodField()}${act('reportCSV','Exportar CSV','down','primary')}</div>`)+
    `<div class="box"><h2>Volume por departamento</h2>${table(reportColumns,reportRows().map(row=>'<tr>'+row.map(v=>'<td>'+esc(v)+'</td>').join('')+'</tr>').join(''))}</div>
    <div class="box pad"><h2>Taxa de conclusão</h2>${reportRows().map(([name,total,done])=>`<div class="item"><div class="between"><b>${name}</b><span>${done} de ${total} · ${percent(done,total)}</span></div>${bar(total?done*100/total:0)}</div>`).join('')}</div>`
}
