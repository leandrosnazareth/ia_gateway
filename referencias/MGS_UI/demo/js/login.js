function loginPage(){
const {paths,icon,brand}=MGS
const shieldArt=`<svg viewBox="0 0 540 370" aria-hidden="true"><defs>
<linearGradient id="fade" x1="0" y1="0" x2="1" y2="1"><stop stop-color="#baddff"/><stop offset=".53" stop-color="#538eff"/><stop offset="1" stop-color="#2c54d9"/></linearGradient>
<linearGradient id="inner" x1=".4" y1="0" x2=".6" y2="1"><stop stop-color="#578dff"/><stop offset="1" stop-color="#193bb7"/></linearGradient>
<radialGradient id="glow"><stop stop-color="#779eff" stop-opacity=".63"/><stop offset="1" stop-color="#2056aa" stop-opacity="0"/></radialGradient>
</defs><circle cx="270" cy="185" r="180" fill="url(#glow)"/>
${[160,136,110].map((r,i)=>`<circle cx="270" cy="185" r="${r}" stroke="#bcdcff" stroke-opacity=".28" stroke-dasharray="${i===1?'3 7':'none'}" fill="none"/>`).join('')}
<g transform="rotate(-18 270 185)"><ellipse cx="270" cy="185" rx="247" ry="91" stroke="#97cdff" stroke-opacity=".53" fill="none"/><circle cx="99" cy="119" r="6" fill="#91caff"/><circle cx="429" cy="255" r="6" fill="#679fff"/></g>
<path d="M270 65 367 101v72q0 81-97 133-97-52-97-133V101z" fill="url(#fade)" stroke="#b3dcff" stroke-width="2"/><path d="M270 80 354 111v62q0 71-84 117-84-46-84-117V111z" fill="url(#inner)" stroke="#c1e4ff"/><path fill="#bceaff" opacity=".19" d="M270 80 354 111v62q0 71-84 117z"/><path stroke="white" d="M230 174l28 28 55-60" stroke-width="14" fill="none" stroke-linecap="round" stroke-linejoin="round"/>
${[[106,220,'lock'],[400,85,'chat'],[380,256,'cpu']].map(([x,y,k])=>`<g transform="translate(${x} ${y})"><rect stroke="#91baff" stroke-opacity=".7" fill="#2854a4" width="46" height="46" rx="13"/><path transform="translate(11 11)" stroke="white" stroke-width="1.6" fill="none" stroke-linecap="round" stroke-linejoin="round" d="${paths[k]}"/></g>`).join('')}</svg>`
return `<div id="login">
  <section class="splash">${brand()}<div class="art">${shieldArt}</div>
  <div><h1>Portal corporativo</h1><p>Um só lugar para acompanhar solicitações, acessar cadastros e consultar relatórios.</p></div></section>
  <div class="loginArea"><section class="authBox">
    ${MGS.badge('Demonstração','blue')}
    <h1>Entrar no sistema</h1><p>Escolha um perfil para simular o acesso.</p>
    <h3>Perfil de acesso</h3>
    ${profiles.map((p,i)=>`<button class="profileBtn ${i===selected?'selected':''}" aria-pressed="${i===selected}" data-do="choose" data-id="${i}">
      ${MGS.avatar(p.name)}<span><b>${p.name}</b><small>${p.role}</small></span><i class="radio"></i></button>`).join('')}
    <div class="loginInputs"><label>Usuário de rede<input readonly value="${selected===0?'alex.silva':'ana.ribeiro'}"></label>
    <label>Senha simulada<input readonly value="••••••••"></label></div>
    <button data-do="enter" class="primary enter">${icon('lock',18)} Entrar com AD</button>
    <p class="note">Dados fictícios. Nenhuma credencial real é solicitada.</p>
  </section></div></div>`
}
