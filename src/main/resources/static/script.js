"use strict";
const $ = id => document.getElementById(id);
const admin = document.body.dataset.page === 'admin';
const keys = ['busNumber','route','driver','location','eta','status'];
let buses = [], editId = null;
function element(tag,text,cls){const e=document.createElement(tag);e.textContent=text;if(cls)e.className=cls;return e;}
function message(text,error=false){$('message').textContent=text;$('message').classList.toggle('error',error);}
async function api(path='', options={}){
 const res=await fetch('/api/buses'+path,options);
 if(!res.ok)throw new Error(({400:'Check all bus details.',404:'Bus no longer exists.',409:'Bus number already exists.'})[res.status]||'Request failed ('+res.status+').');
 return res.status===204||res.status===201?null:res.json();
}
function badge(status){return element('span',status,'pill '+status.toLowerCase().replaceAll(' ','-'));}
function render(){
 const stats=$('stats');stats.replaceChildren();
 for(const [label,n] of [['Total buses',buses.length],['Running',buses.filter(b=>b.status==='Running').length],['Delayed',buses.filter(b=>b.status==='Delayed').length],['Arrived',buses.filter(b=>b.status==='Arrived').length]]){
  const card=element('div','','stat');card.append(element('span',label),element('strong',n));stats.append(card);
 }
 const q=$('search').value.trim().toLowerCase();const filtered=buses.filter(b=>[b.busNumber,b.route,b.location].some(x=>x.toLowerCase().includes(q)));
 const target=admin?$('rows'):$('cards');target.replaceChildren();
 if(!filtered.length){if(admin){const tr=element('tr','');const td=element('td','No matching buses.');td.colSpan=7;tr.append(td);target.append(tr);}else target.append(element('p','No matching buses.'));return;}
 for(const b of filtered){
  if(admin){const tr=element('tr','');for(const k of keys){const td=element('td','');if(k==='status')td.append(badge(b[k]));else td.textContent=b[k];tr.append(td);}
   const actions=element('td',''),edit=element('button','Edit','secondary'),remove=element('button','Delete','danger');edit.onclick=()=>startEdit(b);remove.onclick=()=>deleteBus(b);actions.append(edit,remove);tr.append(actions);target.append(tr);
  }else{const card=element('article','','bus-card');card.append(badge(b.status),element('h3',b.busNumber),element('p','Route: '+b.route),element('p','Current location: '+b.location),element('p','Estimated arrival: '+b.eta));target.append(card);}
 }
}
async function load(){try{buses=await api();render();message(buses.length?'Updated '+new Date().toLocaleTimeString():'No buses added yet.');}catch(e){message(e.message,true);}}
function startEdit(b){editId=b.id;for(const k of keys)$('bus-form').elements[k].value=b[k];$('form-title').textContent='Edit '+b.busNumber;$('save').textContent='Save changes';$('cancel').hidden=false;$('bus-form').scrollIntoView({behavior:'smooth'});}
function reset(){editId=null;$('bus-form').reset();$('form-title').textContent='Add a bus';$('save').textContent='Add bus';$('cancel').hidden=true;}
async function deleteBus(b){if(!confirm('Delete '+b.busNumber+'?'))return;try{await api('/'+b.id,{method:'DELETE'});if(editId===b.id)reset();await load();}catch(e){message(e.message,true);}}
$('search').addEventListener('input',render);
if(admin){$('cancel').onclick=reset;$('bus-form').addEventListener('submit',async e=>{e.preventDefault();const data=Object.fromEntries(new FormData(e.target));for(const k of keys)data[k]=data[k].trim();$('save').disabled=true;try{await api(editId===null?'':'/'+editId,{method:editId===null?'POST':'PUT',headers:{'Content-Type':'application/json'},body:JSON.stringify(data)});reset();await load();}catch(err){message(err.message,true);}finally{$('save').disabled=false;}});}else{$('refresh').onclick=load;setInterval(load,10000);}
load();
