
(function(){
  const body=document.body;
  const btn=document.getElementById('menuBtn');
  const scrim=document.querySelector('.scrim');
  if(btn){btn.addEventListener('click',()=>body.classList.toggle('nav-open'));}
  if(scrim){scrim.addEventListener('click',()=>body.classList.remove('nav-open'));}
  // copy buttons on code blocks
  document.querySelectorAll('.article pre').forEach(pre=>{
    const b=document.createElement('button'); b.textContent='Copy'; b.className='copy-btn';
    b.addEventListener('click',()=>{ navigator.clipboard.writeText(pre.innerText).then(()=>{b.textContent='Copied!'; setTimeout(()=>b.textContent='Copy',1400);}); });
    pre.style.position='relative'; pre.appendChild(b);
  });
  // search
  const input=document.getElementById('siteSearch');
  const box=document.getElementById('searchResults');
  let idx=null;
  async function loadIndex(){ if(idx) return idx; const r=await fetch('search-index.json'); idx=await r.json(); return idx; }
  function hide(){ if(box){box.classList.remove('show');} }
  if(input && box){
    input.addEventListener('focus', async()=>{ await loadIndex(); });
    input.addEventListener('input', async()=>{
      const q=input.value.trim().toLowerCase();
      if(q.length<2){ hide(); return; }
      const data=await loadIndex(); const out=[];
      for(const p of data){ for(const s of p.sections){ const hay=(s.t+' '+s.x).toLowerCase(); const i=hay.indexOf(q); if(i>=0){ out.push({p:p, s:s, score:(s.t.toLowerCase().includes(q)?0:1)}); } } }
      out.sort((a,b)=>a.score-b.score);
      box.innerHTML='';
      if(!out.length){ box.innerHTML='<div style="padding:10px;color:#93a4c3;font-size:.86rem">No results</div>'; }
      for(const r of out.slice(0,12)){
        const a=document.createElement('a'); a.href=r.p.u+(r.s.id?'#'+r.s.id:'');
        a.innerHTML='<span>'+r.p.t+' &rsaquo; '+r.s.t+'</span><small>'+(r.s.x||'').slice(0,90)+'</small>';
        box.appendChild(a);
      }
      box.classList.add('show');
    });
    document.addEventListener('click',(e)=>{ if(!box.contains(e.target) && e.target!==input) hide(); });
    input.addEventListener('keydown',(e)=>{ if(e.key==='Escape'){ hide(); input.blur(); } });
  }
})();
