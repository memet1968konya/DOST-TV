var S={dizi:'<rect x="3" y="7" width="18" height="12" rx="2"/><path d="M8 3l4 4 4-4M9 22h6M10.5 10.5v5l4-2.5z"/>',
prog:'<rect x="9" y="3" width="6" height="11" rx="3"/><path d="M5.5 11a6.5 6.5 0 0 0 13 0M12 17.5V21M8.5 21h7"/>',
video:'<path d="M3 7a2 2 0 0 1 2-2h4l2 2.5h8a2 2 0 0 1 2 2V17a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><path d="M10.5 10.7v5l4-2.5z"/>',
kalp:'<path d="M12 20.5S3.5 15.5 3.5 9.3A4.6 4.6 0 0 1 12 6.8a4.6 4.6 0 0 1 8.5 2.5c0 6.2-8.5 11.2-8.5 11.2z"/>',
saat:'<circle cx="12" cy="12" r="8.5"/><path d="M12 7.5V12l3 2"/>',arti:'<rect x="4" y="4" width="16" height="16" rx="3"/><path d="M12 8.5v7M8.5 12h7"/>',
oynat:'<path d="M7 4.5v15l12-7.5z"/>',dis:'<path d="M14 4h6v6M20 4l-9 9M18 14v5a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1V7a1 1 0 0 1 1-1h5"/>'};
"use strict";
var el=function(id){return document.getElementById(id)},menu=el('menu'),quick=el('hizli'),cards=el('kartlar');
var titles=['Live','Video','Serie','WEBDIZI'],icons=['dizi','video','serie','web'],subs=['Canlı kanallar','Filmler','Diziler','Web dizileri'];
S.serie='<rect x="2" y="8" width="20" height="14" rx="2"/><path d="M4 5h16M7 2h10M10 12v6l5-3z"/>';
S.web='<circle cx="12" cy="12" r="9"/><ellipse cx="12" cy="12" rx="4" ry="9"/><path d="M3 12h18"/>';
function make(p,tag,txt){var b=document.createElement(tag);if(txt)b.textContent=txt;p.appendChild(b);return b;}
function key(p,cls,text,icon,id){
 var b=make(p,'button');b.className=cls;
 if(icon)b.innerHTML='<svg viewBox="0 0 24 24" aria-hidden="true">'+S[icon]+'</svg>';
 if(text)make(b,'span',text);
 b.onclick=function(){if(id===-1)cards.children[0].focus();else Echo.go(id,'');};return b;
}
key(menu,'sec','Ana sayfa','',-1);
titles.forEach(function(t,i){
 key(menu,'',t,'',i);
 var b=key(cards,'kart','',icons[i],i);
 make(b,'b',t);make(b,'span',subs[i]);
});
key(menu,'','VPN','',10);
var search=make(menu,'input');search.placeholder='Kanal, film, dizi ara';search.type='search';
search.onkeydown=function(e){if(e.keyCode===13&&search.value.trim()){Echo.go(9,search.value.trim());search.blur();e.preventDefault();}};
[['Favoriler','kalp'],['Son izlenenler','saat'],['Son eklenenler','arti'],['Ayarlar','dis']].forEach(function(a,i){key(quick,'',a[0],a[1],4+i);});
var last=el('kaldigin');make(last,'small','Son izlediğiniz');var nameTag=make(last,'b','Henüz içerik izlenmedi');
function updateLast(s){nameTag.textContent=s||'Henüz içerik izlenmedi';}
last.onclick=function(){Echo.go(8,'');};
document.addEventListener('focusin',function(e){var old=document.querySelector('.odak');if(old)old.classList.remove('odak');e.target.classList.add('odak');});
document.addEventListener('keydown',function(e){
 var k=e.keyCode;if(k<37||k>40)return;
 var src=document.activeElement;if(src===search&&(k===37||k===39)&&search.value)return;
 var rect=src.getBoundingClientRect(),x=rect.left+rect.width/2,y=rect.top+rect.height/2;
 var best=null,score=Infinity;
 document.querySelectorAll('button,input').forEach(function(b){
 if(b===src)return;var r=b.getBoundingClientRect(),dx=r.left+r.width/2-x,dy=r.top+r.height/2-y;
 if(k===37&&r.right>rect.left+3||k===39&&r.left<rect.right-3||k===38&&r.bottom>rect.top+3||k===40&&r.top<rect.bottom-3)return;
 var cost=(k===37||k===39)?Math.abs(dx)+Math.abs(dy)*1.7:Math.abs(dy)+Math.abs(dx)*.8;
 if(cost<score){score=cost;best=b;}
 });
 if(best)best.focus();e.preventDefault();
});
cards.children[0].focus();
function refresh(){updateLast(Echo.last());} refresh();window.addEventListener("focus",refresh);document.addEventListener("visibilitychange",refresh);
