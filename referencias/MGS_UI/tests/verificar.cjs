// Executar com Node.js 20+ na pasta raiz usando node tests/verificar.cjs
const fs=require('node:fs'), vm=require('node:vm'), assert=require('node:assert/strict')
const path=require('node:path')
process.chdir(path.resolve(__dirname,'..'))
function suite(dir,extra=false){
  const elements={}
  function element(id){
    return elements[id]??={
      classList:{toggle(){},add(){},remove(){}},
      value:'',innerHTML:'',focus(){},addEventListener(){},replaceChildren(){this.innerHTML=''},
      close(){this.open=false},showModal(){this.open=true},querySelector(){return null}
    }
  }
  const ctx=vm.createContext({
    console,assert,setTimeout(){},clearTimeout(){},
    document:{getElementById:element,addEventListener(){}},
    window:{addEventListener(){},scrollTo(){}},location:{hash:''},
    localStorage:{getItem(){return null},setItem(){}}
  })
  const run=(src,file)=>vm.runInContext(src,ctx,{filename:file||'teste'})
  const html=fs.readFileSync(dir+'/index.html','utf8')
  for(const m of html.matchAll(/(?:src|href)="([^"#]+)"/g)){
    const name=dir+'/'+m[1]
    assert(fs.existsSync(name),'Arquivo ausente '+name)
    if(!name.endsWith('.js'))continue
    if(extra&&name.endsWith('app.js'))run(fs.readFileSync('exemplos/produtos.js','utf8'))
    run(fs.readFileSync(name,'utf8'),name)
  }
  run(`
    assert.equal(MGS.esc('<span>'), '&lt;span&gt;')
    assert.equal(MGS.fold('Gestão'), 'gestao')
    assert.equal(new Set(pages.map(p=>p.id)).size,pages.length)
    for(const p of pages){
      location.hash='#'+p.id
      MGS.render()
      const view=MGS.$(p.full?'standalone':'out').innerHTML
      assert(view.length>20,p.id)
      assert(!view.includes('undefined'),p.id)
      assert(!MGS.$('side').innerHTML.includes('</a>,'))
      for (const match of view.matchAll(/data-do="([^"]+)"/g)) {
        assert(typeof handlers[match[1]]==='function'||['dismiss','showMenu','hideMenu','searchPages'].includes(match[1]),'Ação ausente '+match[1])
      }
    }
    console.log(pages.length+' rotas renderizadas')
  `)
  if(extra)run("assert(Produtos.page.view().includes('Monitor'));Produtos.handlers.verProduto(1);assert(MGS.$('modal').innerHTML.includes('12 unidades'))")
  if(dir==='demo')run(`
    for (const n of [7,14,30]) {
      period=n
      assert.equal(reportRows().reduce((t,r)=>t+r[1],0),fromDays(n).length)
      assert.equal(statusList.reduce((t,s)=>t+count(fromDays(n),s),0),fromDays(n).length)
      assert(!dashboard().includes('NaN'))
    }
    filters.tickets.query='vale-transporte'
    assert(filtered('tickets').length>0)
    filters.tickets.status='Pendente'
    assert(filtered('tickets').every(t=>t.status==='Pendente'&&t.title.includes('vale-transporte')))
    account=1
    assert(!newButton('tickets'))
    assert(!newButton('people'))
    console.log('Métricas, relatórios, filtros e perfil de consulta verificados')
  `)
}
suite('base',true)
suite('demo')
