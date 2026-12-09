'use strict';
// Browser frontend only: all permanent writes and authoritative calculations use Java REST APIs.
const $ = id => document.getElementById(id);
const state = { buildings: [], tanks: [], rain: [], harvests: [], usage: [], active: 'buildings', selected: null, report: null, busy: false };
const num = (n, digits = 0) => Number.isFinite(Number(n)) && n !== null && n !== undefined ? Number(n).toLocaleString('en-IN', {minimumFractionDigits: digits, maximumFractionDigits: digits}) : '–';
const now = new Date();
const pad = n => String(n).padStart(2, '0');
const today = `${now.getFullYear()}-${pad(now.getMonth()+1)}-${pad(now.getDate())}`;
function notice(text, error = false) { $('notice').hidden = !text; $('notice').textContent = text || ''; $('notice').classList.toggle('error', error); }
async function api(path, method = 'GET', body) {
  let response;
  try { response = await fetch(path, {method, cache: 'no-store', ...(body === undefined ? {} : {headers: {'Content-Type':'application/json'}, body:JSON.stringify(body)})}); }
  catch { throw new Error('Cannot reach the Spring Boot server. Start it with mvn spring-boot:run and refresh.'); }
  const text = await response.text();
  let data = text;
  if (response.headers.get('content-type')?.includes('json') && text) { try { data = JSON.parse(text); } catch { throw new Error('Invalid JSON response from ' + path); } }
  if (!response.ok) { const message = typeof data === 'object' && data ? data.message && data.message !== 'No message available' ? data.message : data.error : ''; throw new Error(`${message || response.statusText || 'Request failed'} (HTTP ${response.status}) — ${path}`); }
  return response.status === 204 ? null : data;
}
function list(data, path) { if (!Array.isArray(data)) throw new Error('Expected a JSON array from ' + path); return data; }
function building(id) { return state.buildings.find(b => Number(b.id) === Number(id)); }
function buildingName(id) { return building(id)?.name ?? '?'; }
function tank(id) { return state.tanks.find(t => Number(t.buildingId) === Number(id)); }
function idOf(id) { const n = Number($(id).value); if (!Number.isInteger(n) || n <= 0) throw new Error('Select a building first.'); return n; }
function valueOf(id, min = 0, inclusive = false) { const input = $(id).value.trim(); const n = Number(input); if (!input || !Number.isFinite(n) || (inclusive ? n < min : n <= min)) throw new Error('Enter a valid ' + $(id).getAttribute('aria-label') + '.'); return n; }
function dateOf(id) { const date = $(id).value; if (!date || date > today) throw new Error('Select a date that is not in the future.'); return date; }
function renderRows(id, rows, columns, idFn) {
  const target = $(id); target.replaceChildren();
  if (!rows.length) { const tr = target.insertRow(); const td = tr.insertCell(); td.colSpan = columns.length; td.className = 'empty'; td.textContent = 'No content in table'; return; }
  for (const item of rows) {
    const tr = target.insertRow();
    for (const get of columns) tr.insertCell().textContent = get(item) ?? '–';
    if (idFn) { tr.dataset.id = idFn(item); tr.tabIndex = 0; tr.setAttribute('aria-selected', 'false'); tr.addEventListener('click', () => selectBuilding(Number(tr.dataset.id))); tr.addEventListener('keydown', e => { if (e.key === 'Enter' || e.key === ' ') {e.preventDefault(); selectBuilding(Number(tr.dataset.id));} }); }
  }
}
function selectBuilding(id) { state.selected = id; document.querySelectorAll('#building-rows tr[data-id]').forEach(tr => { const selected = Number(tr.dataset.id) === id; tr.classList.toggle('selected', selected); tr.setAttribute('aria-selected', String(selected)); }); $('delete-building').disabled = state.busy || !building(id); }
function renderBuildings() {
  renderRows('building-rows', state.buildings, [b=>b.id,b=>b.name,b=>num(b.roofAreaSqM,1),b=>b.roof?.type,b=>num(b.roof?.runoffCoefficient,2)], b=>b.id);
  if (!building(state.selected)) state.selected = null; selectBuilding(state.selected);
  document.querySelectorAll('.building-select').forEach(el => { const previous = el.value; el.replaceChildren(new Option('Building','')); for (const b of state.buildings) el.add(new Option(b.name, b.id)); if (building(previous)) el.value = previous; });
}
function estimate(b, mm) { return Number(b.roofAreaSqM)*Number(b.roof.runoffCoefficient)*Number(mm); }
function showEstimate() { const b = building($('rain-building').value), raw = $('rain-mm').value, mm = Number(raw); $('estimate').textContent = b && raw !== '' && Number.isFinite(mm) && mm >= 0 && mm <= 1000 ? `Estimated harvest: ${num(estimate(b, mm))} L  (${num(b.roofAreaSqM,1)} m² × ${num(mm,1)} mm × ${num(b.roof.runoffCoefficient,2)})` : 'Estimated harvest: -'; }
function renderRainfall() { renderRows('rainfall-rows', state.rain, [r=>r.date,r=>buildingName(r.buildingId),r=>num(r.rainfallMm,1),r=>building(r.buildingId)?num(estimate(building(r.buildingId),r.rainfallMm)):'–']); showEstimate(); }
function showTank() {
  const b = building($('tank-building').value), t = b && tank(b.id);
  const pct = t ? Number(t.utilizationPercent ?? t.currentLevelL/t.capacityL*100) : 0;
  $('tank-bar').value = pct; $('tank-status').classList.toggle('warning', !!t && (pct >= 100 || pct < 20));
  $('tank-level').textContent = !b ? 'Select a building to see its tank' : !t ? `No tank registered for ${b.name} - enter a capacity and create one.` : `${num(t.currentLevelL)} L of ${num(t.capacityL)} L stored (${num(pct,1)}% utilization)`;
  $('tank-status').textContent = !t ? '' : pct >= 100 ? '⚠ FULL - any further rain will overflow' : pct >= 80 ? 'Nearly full' : pct < 20 ? 'Low - conserve water' : 'Normal';
  const prefix = today.slice(0,7); const overflow = b ? state.harvests.filter(h=>Number(h.buildingId)===Number(b.id) && String(h.date).startsWith(prefix)).reduce((s,h)=>s+Number(h.overflowL),0) : 0;
  $('tank-overflow').textContent = b ? `Overflow this month: ${num(overflow)} L${overflow > 0 ? '  (available for groundwater recharge)' : ''}` : '';
}
function renderTanks() { renderRows('tank-rows', state.tanks,[t=>buildingName(t.buildingId),t=>num(t.capacityL),t=>num(t.currentLevelL),t=>num(t.availableSpaceL ?? t.capacityL-t.currentLevelL),t=>num(t.utilizationPercent ?? t.currentLevelL/t.capacityL*100,1)+'%']); showTank(); showAvailable(); }
function showAvailable() { const b=building($('usage-building').value), t=b&&tank(b.id); $('available').textContent = !b ? '' : !t ? 'No tank registered for this building' : `Water available in tank: ${num(t.currentLevelL)} L`; }
function renderUsage() { renderRows('usage-rows', state.usage,[u=>u.date,u=>buildingName(u.buildingId),u=>num(u.litres),u=>u.purpose]); showAvailable(); }
async function loadTab() {
  state.buildings = list(await api('/api/buildings'), '/api/buildings'); renderBuildings(); showEstimate();
  if (state.active === 'rainfall') {state.rain=list(await api('/api/rainfall'),'/api/rainfall'); renderRainfall();}
  if (state.active === 'tanks') {const [t,h]=await Promise.all([api('/api/tanks'),api('/api/rainfall/harvests')]); state.tanks=list(t,'/api/tanks'); state.harvests=list(h,'/api/rainfall/harvests'); renderTanks();}
  if (state.active === 'usage') {const [t,u]=await Promise.all([api('/api/tanks'),api('/api/usage')]);state.tanks=list(t,'/api/tanks');state.usage=list(u,'/api/usage');renderUsage();}
  if (state.active === 'reports') await generateReport();
  $('connection').textContent='Connected to Spring Boot backend';
}
// A single pending action prevents double submission and overlapping refreshes.
function setBusy(busy) { state.busy=busy; document.querySelectorAll('button').forEach(b=>b.disabled=busy); if (!busy) { $('delete-building').disabled=!building(state.selected); $('export-csv').disabled=$('export-txt').disabled=!state.report; } }
async function action(task) { if (state.busy) return; setBusy(true); notice(''); try { await task(); } catch(e) {notice(e.message || String(e),true);} finally {setBusy(false);} }
async function refresh() { try {await loadTab();} catch(e) { $('connection').textContent='Could not refresh backend data'; throw e; } }
async function afterWrite(message) { try {await refresh(); notice(message);} catch(e) {notice(message+'\nSaved successfully, but refresh failed: '+e.message,true);} }
function form(id, task) { $(id).addEventListener('submit',e=>{e.preventDefault(); action(task);}); }
for (const btn of document.querySelectorAll('[data-tab]')) btn.addEventListener('click',()=>action(async()=>{state.active=btn.dataset.tab; document.querySelectorAll('[data-tab]').forEach(b=>b.setAttribute('aria-selected',String(b===btn))); document.querySelectorAll('.panel').forEach(p=>p.hidden=p.id!==state.active); await refresh();}));
$('refresh').addEventListener('click',()=>action(refresh));
$('sample').addEventListener('click',()=>action(async()=>{ if (!confirm('Load demo buildings, rainfall, tanks and usage into an empty database?')) return; try {await api('/api/sample-data','POST');} catch(e) {if(e.message.includes('HTTP 404')) throw new Error('Sample-data endpoint not installed. Add SampleDataController.java or use Load sample data in JavaFX.'); throw e;} await afterWrite('Sample data loaded.'); }));
form('building-form',async()=>{const name=$('building-name').value.trim(); if(!name) throw new Error('Building name is required.'); await api('/api/buildings','POST',{name,roofAreaSqM:valueOf('roof-area'),roofType:$('roof-type').value}); $('building-name').value=$('roof-area').value=''; await afterWrite('Building registered.');});
$('delete-building').addEventListener('click',()=>action(async()=>{const b=building(state.selected); if(!b) throw new Error('Select a building in the table first.'); if(!confirm(`Delete "${b.name}" with its tank, rainfall and usage records?`))return; await api('/api/buildings/'+b.id,'DELETE');state.selected=null;await afterWrite('Building deleted.');}));
$('rain-building').addEventListener('change',showEstimate); $('rain-mm').addEventListener('input',showEstimate);
form('rainfall-form',async()=>{const result=await api('/api/rainfall','POST',{buildingId:idOf('rain-building'),date:dateOf('rain-date'),rainfallMm:valueOf('rain-mm',0,true)});$('rain-mm').value='';await afterWrite(`Harvested: ${num(result.harvestedL)} L\nStored in tank: ${num(result.storedL)} L\nOverflow: ${num(result.overflowL)} L${result.overflowL>0?'\nDirect overflow to a recharge pit.':''}`);});
$('tank-building').addEventListener('change',showTank);
form('tank-form',async()=>{await api('/api/tanks','POST',{buildingId:idOf('tank-building'),capacityL:valueOf('tank-capacity')});$('tank-capacity').value='';await afterWrite('Tank saved.');});
$('usage-building').addEventListener('change',showAvailable);
form('usage-form',async()=>{await api('/api/usage','POST',{buildingId:idOf('usage-building'),date:dateOf('usage-date'),litres:valueOf('usage-litres'),purpose:$('usage-purpose').value.trim()});$('usage-litres').value='';await afterWrite('Water usage recorded successfully.');});
// Reports: fetch the same summaries, text and annual series that JavaFX uses.
function drawChart(data) {
  const svg=$('year-chart'); svg.replaceChildren(); const ns='http://www.w3.org/2000/svg';
  function el(tag,attrs,text) {const node=document.createElementNS(ns,tag);Object.entries(attrs).forEach(([k,v])=>node.setAttribute(k,v));if(text!==undefined)node.textContent=text;svg.append(node);return node;}
  const harvest=data.harvested, used=data.used; if(!Array.isArray(harvest)||!Array.isArray(used)||harvest.length!==12||used.length!==12)throw new Error('Yearly report must contain 12 harvested and 12 used values.');
  const max=Math.max(1,...harvest,...used), base=220, height=190, left=90, width=850, step=width/12;
  const raw=max/4, mag=10**Math.floor(Math.log10(raw)), tick=Math.ceil(raw/mag)*mag, top=tick*4;
  for(let i=0;i<=4;i++){const y=base-i*height/4;el('line',{x1:left,x2:left+width,y1:y,y2:y,stroke:'#d0d0d0'});el('text',{x:left-9,y:y+4,'text-anchor':'end','font-size':11,fill:'#555'},num(i*tick, tick<1?2:0));}
  el('text',{x:18,y:125,transform:'rotate(-90 18 125)','text-anchor':'middle','font-size':12,fill:'#555'},'Litres');
  for(let i=0;i<12;i++){const center=left+step*(i+.5);const month=new Date(2000,i,1).toLocaleString('en',{month:'short'});[harvest[i],used[i]].forEach((v,j)=>{const h=Math.max(0,Number(v))*height/top;const rect=el('rect',{x:center+(j===0?-20:2),y:base-h,width:18,height:h,fill:j===0?'#f3622d':'#fba71b'});const title=document.createElementNS(ns,'title');title.textContent=`${month} ${j===0?'harvested':'used'}: ${num(v)} L`;rect.append(title);});el('text',{x:center,y:base+18,'text-anchor':'middle','font-size':12,fill:'#555'},month);}
}
async function generateReport() {state.report=null;$('report-text').textContent='Loading report…';$('year-chart').replaceChildren(); const year=$('report-year').value,month=$('report-month').value,query=`?year=${year}&month=${month}`;try{const [rows,text,yearly]=await Promise.all([api('/api/reports'+query),api('/api/reports/text'+query),api('/api/reports/yearly?year='+year)]);list(rows,'/api/reports'); if(typeof text!=='string')throw new Error('Expected a plain text report.');drawChart(yearly);$('report-text').textContent=text;state.report={rows,text,year,month};}catch(e){$('report-text').textContent='Report could not be loaded.';throw e;} }
function invalidateReport() {state.report=null;$('export-csv').disabled=$('export-txt').disabled=true;$('report-text').textContent='Generate a report for the selected period.';$('year-chart').replaceChildren();}
form('report-form',generateReport);$('report-year').addEventListener('change',invalidateReport);$('report-month').addEventListener('change',invalidateReport);
function download(text,name,type){const url=URL.createObjectURL(new Blob([text],{type}));const a=document.createElement('a');a.href=url;a.download=name;document.body.append(a);a.click();a.remove();setTimeout(()=>URL.revokeObjectURL(url),1000);}
// Guard spreadsheet formula-like building names when exporting CSV.
function csvString(value){let s=String(value??'');if(/^\s*[=+@-]|^[\t\r\n]/.test(s))s="'"+s;return '"'+s.replaceAll('"','""')+'"';}
$('export-csv').addEventListener('click',()=>{const r=state.report;if(!r)return;const header='Building,Rainfall (mm),Harvested (L),Stored (L),Used (L),Overflow (L),Tank utilization (%)';const lines=r.rows.map(x=>[csvString(x.buildingName),x.rainfallMm,x.harvestedL,x.storedL,x.usedL,x.overflowL,x.tankUtilizationPercent].join(','));download([header,...lines].join('\r\n')+'\r\n',`rwh_report_${r.year}_${pad(r.month)}.csv`,'text/csv;charset=utf-8');});
$('export-txt').addEventListener('click',()=>{const r=state.report;if(r)download(r.text,`rwh_report_${r.year}_${pad(r.month)}.txt`,'text/plain;charset=utf-8');});
for(const id of ['rain-date','usage-date']){$(id).value=today;$(id).max=today;}
for(let y=now.getFullYear()-5;y<=now.getFullYear();y++)$('report-year').add(new Option(y,y));$('report-year').value=now.getFullYear();
for(let m=1;m<=12;m++)$('report-month').add(new Option(m,m));$('report-month').value=now.getMonth()+1;
action(refresh);
