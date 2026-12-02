(function(){
  var root=document.documentElement;
  var themeBtn=document.getElementById('theme-toggle');
  var nav=document.querySelector('.nav');

  function setTheme(t){
    root.setAttribute('data-theme',t);
    try{localStorage.setItem('lms-theme',t)}catch(e){}
    themeBtn.setAttribute('aria-label',t==='dark'?'Switch to light theme':'Switch to dark theme');
    var m=document.querySelector('meta[name="theme-color"]');
    if(m)m.setAttribute('content',t==='dark'?'#0b1220':'#f5f7fb');
  }
  var saved=null;try{saved=localStorage.getItem('lms-theme')}catch(e){}
  setTheme(saved||root.getAttribute('data-theme')||'light');
  themeBtn.addEventListener('click',function(){setTheme(root.getAttribute('data-theme')==='dark'?'light':'dark')});

  function onScroll(){
    if(!nav)return;
    nav.classList.toggle('is-scrolled', window.scrollY>8);
    if(topBtn) topBtn.classList.toggle('show', window.scrollY>500);
  }
  window.addEventListener('scroll',onScroll,{passive:true});

  var menuBtn=document.getElementById('menu-toggle');
  var panel=document.getElementById('nav-panel');
  var links=document.getElementById('nav-links');
  var iconOpen='<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.6" aria-hidden="true"><path d="M4 7h16M4 12h16M4 17h16"/></svg>';
  var iconClose='<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.6" aria-hidden="true"><path d="M6 6l12 12M18 6L6 18"/></svg>';
  function layoutMenu(){
    if(!nav||!panel)return;
    var rect=nav.getBoundingClientRect();
    var top=Math.max(0,Math.round(rect.bottom));
    var maxH=Math.max(160, Math.round(window.innerHeight - top - 12));
    root.style.setProperty('--nav-h', top+'px');
    root.style.setProperty('--menu-max-h', maxH+'px');
    panel.style.top=top+'px';
    panel.style.height=maxH+'px';
    panel.style.maxHeight=maxH+'px';
  }
  function isMobileNav(){return window.matchMedia('(max-width:900px)').matches}
  function setMenu(o){
    if(o&&!isMobileNav())return;
    if(o)layoutMenu();
    panel.classList.toggle('open',o);
    document.body.classList.toggle('menu-open',o);
    menuBtn.setAttribute('aria-expanded',o?'true':'false');
    menuBtn.setAttribute('aria-label',o?'Close menu':'Open menu');
    menuBtn.innerHTML=o?iconClose:iconOpen;
    if(o){
      requestAnimationFrame(function(){
        layoutMenu();
        panel.scrollTop=0;
      });
    }
  }
  menuBtn.addEventListener('click',function(){if(!isMobileNav())return;setMenu(!panel.classList.contains('open'))});
  links.addEventListener('click',function(e){if(e.target.tagName==='A')setMenu(false)});
  window.addEventListener('resize',function(){
    if(!isMobileNav()){
      if(panel.classList.contains('open'))setMenu(false);
      panel.style.top='';panel.style.height='';panel.style.maxHeight='';
      return;
    }
    if(panel.classList.contains('open'))layoutMenu();
  },{passive:true});
  window.addEventListener('orientationchange',function(){if(panel.classList.contains('open'))layoutMenu()});

  var navA=[].slice.call(links.querySelectorAll('a[href^="#"]'));
  var secs=navA.map(function(a){return document.querySelector(a.getAttribute('href'))}).filter(Boolean);
  if('IntersectionObserver' in window){
    var spy=new IntersectionObserver(function(es){
      es.forEach(function(en){
        if(en.isIntersecting){
          navA.forEach(function(a){
            var on=a.getAttribute('href')==='#'+en.target.id;
            a.classList.toggle('active',on);
            if(on)a.setAttribute('aria-current','true'); else a.removeAttribute('aria-current');
          });
        }
      });
    },{rootMargin:'-42% 0px -50% 0px'});
    secs.forEach(function(s){spy.observe(s)});
    var rv=new IntersectionObserver(function(es){
      es.forEach(function(en){if(en.isIntersecting){en.target.classList.add('in');rv.unobserve(en.target)}});
    },{rootMargin:'0px 0px -8% 0px'});
    document.querySelectorAll('.reveal').forEach(function(el){rv.observe(el)});
  }else{
    document.querySelectorAll('.reveal').forEach(function(el){el.classList.add('in')});
  }

  document.addEventListener('click',function(e){
    var b=e.target.closest('.btn'); if(!b)return;
    var r=b.getBoundingClientRect(),s=Math.max(r.width,r.height),sp=document.createElement('span');
    sp.className='ripple';sp.style.width=sp.style.height=s+'px';
    sp.style.left=(e.clientX-r.left-s/2)+'px';sp.style.top=(e.clientY-r.top-s/2)+'px';
    b.appendChild(sp); setTimeout(function(){sp.remove()},650);
  });

  var topBtn=document.getElementById('to-top');
  topBtn.addEventListener('click',function(){window.scrollTo({top:0,behavior:'smooth'})});
  onScroll();

  document.querySelectorAll('.code-wrap').forEach(function(w){
    var b=w.querySelector('.copy'),pre=w.querySelector('pre');
    if(!b||!pre)return;
    b.addEventListener('click',function(){
      var c=pre.querySelector('code'); var txt=(c||pre).innerText;
      (navigator.clipboard?navigator.clipboard.writeText(txt):Promise.reject()).then(function(){b.textContent='Copied!'},function(){b.textContent='Press Ctrl+C'});
      setTimeout(function(){b.textContent='Copy'},1600);
    });
  });

  var shots=[].slice.call(document.querySelectorAll('.shot'));
  var chips=[].slice.call(document.querySelectorAll('.chip'));
  var q=document.getElementById('search'),empty=document.getElementById('no-results');
  var cat='all';
  function filter(){
    var term=(q&&q.value||'').trim().toLowerCase(),n=0;
    shots.forEach(function(s){
      var ok=(cat==='all'||s.dataset.cat===cat)&&(!term||s.textContent.toLowerCase().indexOf(term)>-1);
      s.classList.toggle('hide',!ok); if(ok)n++;
    });
    if(empty) empty.style.display=n?'none':'block';
  }
  chips.forEach(function(c){c.addEventListener('click',function(){
    cat=c.dataset.filter; chips.forEach(function(x){x.setAttribute('aria-pressed',x===c?'true':'false')}); filter();
  })});
  if(q) q.addEventListener('input',filter);

  var lb=document.getElementById('lightbox'),lbImg=lb.querySelector('img'),lbCap=lb.querySelector('p'),idx=0,lastFocus=null;
  function visible(){return shots.filter(function(s){return !s.classList.contains('hide')})}
  function show(i){
    var v=visible(); if(!v.length)return;
    idx=(i+v.length)%v.length;
    var s=v[idx],im=s.querySelector('img');
    lbImg.src=s.dataset.full; lbImg.alt=im.alt;
    lbCap.textContent=(idx+1)+' / '+v.length+' — '+s.querySelector('figcaption').childNodes[0].textContent.trim();
  }
  function open(s){lastFocus=document.activeElement; show(visible().indexOf(s)); lb.classList.add('open'); document.body.style.overflow='hidden'; lb.querySelector('.close').focus()}
  function close(){lb.classList.remove('open'); document.body.style.overflow=''; if(lastFocus)lastFocus.focus()}
  shots.forEach(function(s){s.querySelector('button').addEventListener('click',function(){open(s)})});
  lb.querySelector('.close').addEventListener('click',close);
  lb.querySelector('.prev').addEventListener('click',function(){show(idx-1)});
  lb.querySelector('.next').addEventListener('click',function(){show(idx+1)});
  lb.addEventListener('click',function(e){if(e.target===lb)close()});
  document.addEventListener('keydown',function(e){
    if(!lb.classList.contains('open'))return;
    if(e.key==='Escape')close();
    else if(e.key==='ArrowRight')show(idx+1);
    else if(e.key==='ArrowLeft')show(idx-1);
  });
  var sx=0,sy=0;
  lb.addEventListener('touchstart',function(e){var t=e.changedTouches[0];sx=t.clientX;sy=t.clientY},{passive:true});
  lb.addEventListener('touchend',function(e){
    var t=e.changedTouches[0],dx=t.clientX-sx,dy=t.clientY-sy;
    if(Math.abs(dx)>50&&Math.abs(dx)>Math.abs(dy)*1.3)show(idx+(dx<0?1:-1));
    else if(dy>90&&Math.abs(dy)>Math.abs(dx)*1.5)close();
  },{passive:true});
})();
