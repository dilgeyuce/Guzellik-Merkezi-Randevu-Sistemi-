const $=id=>document.getElementById(id);
// Şu an açık mı? (İstanbul saati)
function acikMi(){
  let d=new Date();try{d=new Date(d.toLocaleString('en-US',{timeZone:'Europe/Istanbul'}))}catch(e){}
  const g=d.getDay(),s=d.getHours()+d.getMinutes()/60,aralik=g===0?null:g===6?[10,18]:[9,18];
  const ac=!!aralik&&s>=aralik[0]&&s<aralik[1],b=$('acik');
  b.className='badge'+(ac?' on':'');b.innerHTML='<i></i>'+(ac?'Şu an açığız':'Şu an kapalıyız');
}
acikMi();setInterval(acikMi,60000);

// Tema
const kok=document.documentElement,tema=$('tema');
const koyuMu=()=>kok.dataset.theme?kok.dataset.theme==='dark':matchMedia('(prefers-color-scheme: dark)').matches;
const temaIkon=()=>tema.textContent=koyuMu()?'☀':'☾';
try{const k=localStorage.getItem('aura-tema');if(k)kok.dataset.theme=k}catch(e){}
temaIkon();
tema.addEventListener('click',()=>{const y=koyuMu()?'light':'dark';kok.dataset.theme=y;try{localStorage.setItem('aura-tema',y)}catch(e){}temaIkon()});

// Mobil menü
const bg=$('burger'),nav=document.querySelector('header nav');
bg.addEventListener('click',()=>{const o=nav.classList.toggle('open');bg.setAttribute('aria-expanded',o)});
nav.addEventListener('click',e=>{if(e.target.closest('a')){nav.classList.remove('open');bg.setAttribute('aria-expanded','false')}});

// Okuma çubuğu ve yukarı çık
const yk=$('yukari');
addEventListener('scroll',()=>{
  const m=document.documentElement.scrollHeight-innerHeight;
  $('prog').style.width=(m>0?scrollY/m*100:0)+'%';yk.classList.toggle('show',scrollY>600)
},{passive:true});
yk.addEventListener('click',()=>scrollTo({top:0}));

// Yorum kaydırıcı
const revs=[...document.querySelectorAll('.rev')],dots=$('dots');let ri=0,zm;
revs.forEach((_,i)=>{const b=document.createElement('button');b.setAttribute('aria-label','Yorum '+(i+1));b.onclick=()=>git(i,true);dots.appendChild(b)});
function git(i,elle){ri=(i+revs.length)%revs.length;revs.forEach((r,k)=>{r.classList.toggle('on',k===ri);dots.children[k].classList.toggle('on',k===ri)});if(elle)otomatik()}
function otomatik(){clearInterval(zm);if(!matchMedia('(prefers-reduced-motion: reduce)').matches)zm=setInterval(()=>git(ri+1),7000)}
$('onc').onclick=()=>git(ri-1,true);$('son').onclick=()=>git(ri+1,true);git(0);otomatik();

// Sayaçlar (görününce bir kez)
const sayac=document.querySelectorAll('[data-n]');
if('IntersectionObserver' in window&&!matchMedia('(prefers-reduced-motion: reduce)').matches){
  const io=new IntersectionObserver(es=>es.forEach(e=>{
    if(!e.isIntersecting)return;io.unobserve(e.target);
    const el=e.target,n=+el.dataset.n,p=el.dataset.pre||'',s=el.dataset.suf||'',t0=performance.now();
    (function adim(t){const k=Math.min((t-t0)/1400,1);el.textContent=p+Math.round(n*(1-Math.pow(1-k,3)))+s;if(k<1)requestAnimationFrame(adim)})(t0);
  }),{threshold:.6});
  sayac.forEach(el=>io.observe(el));
}

document.querySelectorAll('[data-islem]').forEach(a=>a.addEventListener('click',()=>{$('islem').value=a.dataset.islem}));
