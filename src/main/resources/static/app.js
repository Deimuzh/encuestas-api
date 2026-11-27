const fields = [
  ['NumeroEncuesta','Número de encuesta','number'],['Consentimiento','Consentimiento','text'],['Sexo','Sexo','select',['Masculino','Femenino','Prefiero no especificar']],['Edad','Edad','number'],['Canton','Cantón','text'],['Zona','Zona','text'],['ColegioUnidadEducativa','Colegio / unidad educativa','text','wide'],['CursoCondicion','Curso o condición','text'],['Correo','Correo electrónico','email'],['Celular','Celular','text'],['NivelInteres','Nivel de interés','text'],['MotivoPocoInteres','Motivo de poco interés','text','wide'],['TipoCarrera','Tipo de carrera','text'],['CienciasNaturalesOpcion1','Ciencias naturales - opción 1','text'],['CienciasNaturalesOpcion2','Ciencias naturales - opción 2','text'],['TicOpcion1','Informática y tecnología - opción 1','text'],['TicOpcion2','Informática y tecnología - opción 2','text'],['AgriculturaOpcion1','Ciencias agropecuarias - opción 1','text'],['AgriculturaOpcion2','Ciencias agropecuarias - opción 2','text'],['Factor1','Factor 1','text'],['Factor2','Factor 2','text'],['InstitucionPreferida1','Institución preferida 1','text'],['InstitucionPreferida2','Institución preferida 2','text'],['InstitucionOtra','Otra institución','text'],['SedeUleam','Sede ULEAM','text'],['SedeOtra','Otra sede','text'],['Modalidad','Modalidad','text'],['Jornada','Jornada','text'],['RecursosTecnologicos','Recursos tecnológicos','text','wide'],['Comentarios','Comentarios','textarea','wide'],['ArchivoOrigen','Archivo de origen','text'],['FilaOrigen','Fila de origen','number'],['Observaciones','Observaciones','textarea','wide']
];

const questions = [
  ['Sexo','Sexo'],['Edad','Edad'],['Canton','Cantón'],['Zona','Zona'],['ColegioUnidadEducativa','Colegio o unidad educativa'],
  ['CursoCondicion','Curso o condición'],['NivelInteres','Nivel de interés'],['MotivoPocoInteres','Motivo de poco interés'],['TipoCarrera','Tipo de carrera'],
  ['CienciasNaturalesOpcion1','Ciencias naturales - opción 1'],['CienciasNaturalesOpcion2','Ciencias naturales - opción 2'],['TicOpcion1','Informática y tecnología - opción 1'],['TicOpcion2','Informática y tecnología - opción 2'],
  ['AgriculturaOpcion1','Ciencias agropecuarias - opción 1'],['AgriculturaOpcion2','Ciencias agropecuarias - opción 2'],['InstitucionPreferida1','Institución preferida 1'],['InstitucionPreferida2','Institución preferida 2'],
  ['SedeUleam','Sede ULEAM'],['SedeOtra','Otra sede'],['Modalidad','Modalidad'],['Jornada','Jornada'],['RecursosTecnologicos','Recursos tecnológicos'],['Factor1','Factor 1'],['Factor2','Factor 2']
];

let surveys=[], editingId=null, resultChart=null;
const $=id=>document.getElementById(id);

function showMessage(text,error=false){const el=$('message');el.textContent=text;el.className='message'+(error?' error':'');setTimeout(()=>el.classList.add('hidden'),4500)}
function buildForm(){ $('formFields').innerHTML=fields.map(([key,label,type,extra,maybeWide])=>{const wide=extra==='wide'||maybeWide==='wide'?' wide':'';if(type==='select')return `<div class="field${wide}"><label for="${key}">${label}</label><select id="${key}"><option value="">Seleccionar...</option>${extra.map(x=>`<option>${x}</option>`).join('')}</select></div>`;return `<div class="field${wide}"><label for="${key}">${label}</label>${type==='textarea'?`<textarea id="${key}"></textarea>`:`<input id="${key}" type="${type}">`}</div>`}).join('') }

async function load(){try{const r=await fetch('/api/encuestas');if(!r.ok)throw Error();surveys=await r.json();$('totalCount').textContent=surveys.length;$('resultCount').textContent=surveys.length;render();if(!$('panel-resultados').classList.contains('hidden'))loadQuestion(questions[0][0],questions[0][1])}catch(e){$('surveyRows').innerHTML='<tr><td colspan="7" class="empty">No fue posible cargar las encuestas.</td></tr>';showMessage('No se pudo conectar con la API.',true)}}

function label(key){return key.replace(/([A-Z])/g,' $1').replace(/^./,x=>x.toUpperCase())}
function safe(value){return String(value??'—').replace(/[&<>"']/g,x=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[x]))}

function render(){const query=$('searchInput').value.toLowerCase();const columns=surveys.length?Object.keys(surveys[0]).filter(c=>c!=='EncuestaId'):['NumeroEncuesta'];$('surveyHead').innerHTML=`<tr>${columns.map(c=>`<th title="${safe(c)}">${safe(label(c))}</th>`).join('')}<th>Acciones</th></tr>`;const list=surveys.filter(s=>Object.values(s).some(v=>String(v??'').toLowerCase().includes(query)));$('surveyRows').innerHTML=list.length?list.map(s=>`<tr>${columns.map(c=>`<td title="${safe(s[c])}">${c==='NumeroEncuesta'?`<strong>${safe(s[c])}</strong>`:safe(s[c])}</td>`).join('')}<td><div class="actions"><button class="icon-button" onclick="editSurvey(${s.EncuestaId})">Editar</button><button class="icon-button delete" onclick="deleteSurvey(${s.EncuestaId})">Eliminar</button></div></td></tr>`).join(''):`<tr><td colspan="${columns.length+1}" class="empty">No hay resultados.</td></tr>`}

function openForm(s=null){editingId=s?.EncuestaId??null;$('modalTitle').textContent=editingId?'Editar encuesta':'Nueva encuesta';fields.forEach(([key])=>{const el=$(key);if(el)el.value=s?.[key]??''});$('modal').classList.remove('hidden')}
function closeForm(){$('modal').classList.add('hidden');editingId=null}
async function save(e){e.preventDefault();const body={};fields.forEach(([key,,type])=>{const value=$(key).value;body[key]=value===''?null:(type==='number'?Number(value):value)});try{const r=await fetch(editingId?`/api/encuestas/${editingId}`:'/api/encuestas',{method:editingId?'PUT':'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(body)});if(!r.ok)throw Error();showMessage(editingId?'Encuesta actualizada correctamente.':'Encuesta creada correctamente.');closeForm();load()}catch(e){showMessage('No se pudo guardar la encuesta.',true)}}
async function deleteSurvey(id){if(!confirm('¿Deseas eliminar esta encuesta?'))return;try{const r=await fetch(`/api/encuestas/${id}`,{method:'DELETE'});if(!r.ok)throw Error();showMessage('Encuesta eliminada correctamente.');load()}catch(e){showMessage('No se pudo eliminar la encuesta.',true)}}

function buildQuestionTabs(){ $('questionTabs').innerHTML=questions.map(([field,title],i)=>`<button class="question-tab ${i===0?'active':''}" data-field="${field}" data-title="${safe(title)}">${safe(title)}</button>`).join('');document.querySelectorAll('.question-tab').forEach(button=>button.addEventListener('click',()=>loadQuestion(button.dataset.field,button.dataset.title)))}

async function loadQuestion(field,title){
  document.querySelectorAll('.question-tab').forEach(button=>button.classList.toggle('active',button.dataset.field===field));
  $('chartTitle').textContent=title;
  if(resultChart){resultChart.destroy();resultChart=null}
  $('resultTable').innerHTML='<p class="muted">Cargando resultados...</p>';
  try{
    const r=await fetch(`/api/estadisticas/${encodeURIComponent(field)}?v=${Date.now()}`);
    if(!r.ok)throw Error();
    let rows=await r.json();
    if(field==='Edad'){
      rows=rows.filter(row=>String(row.categoria).trim()!=='(Sin respuesta)').sort((a,b)=>{
        const aa=Number(a.categoria),bb=Number(b.categoria);
        if(Number.isFinite(aa)&&Number.isFinite(bb))return aa-bb;
        return String(a.categoria).localeCompare(String(b.categoria),'es',{numeric:true});
      });
    }
    const labels=rows.map(row=>String(row.categoria));
    const values=rows.map(row=>row.porcentaje);
    const chartColors=values.map((_,index)=>{
      const palette=['#315ea8','#4f86c6','#6c9bc7','#86aeca','#9bbbd4','#bed0df','#2f6f9f','#557da8','#7897b7','#9aaec4'];
      return palette[index%palette.length];
    });
    resultChart=new Chart($('resultChart'),{
      type:'bar',
      data:{labels,datasets:[{label:'Porcentaje',data:values,backgroundColor:chartColors,borderColor:chartColors.map(color=>color),borderWidth:0,borderRadius:7,borderSkipped:false,barPercentage:.72,categoryPercentage:.82}]},
      options:{
        indexAxis:'y',responsive:true,maintainAspectRatio:false,animation:{duration:450,easing:'easeOutQuart'},
        layout:{padding:{left:4,right:18,top:4,bottom:4}},
        plugins:{
          legend:{display:false},
          tooltip:{backgroundColor:'#18324a',titleColor:'#fff',bodyColor:'#f1f5f9',borderColor:'#9fb4c7',borderWidth:1,padding:12,cornerRadius:8,displayColors:false,boxPadding:4,callbacks:{title:items=>items[0]?.label||'',afterTitle:()=>'',label:ctx=>{const row=rows[ctx.dataIndex];return [`${ctx.raw}% del total`,`${row.cantidad} respuestas`]},footer:ctx=>''}}
        },
        scales:{
          x:{beginAtZero:true,max:100,grid:{color:'#edf1f5',drawBorder:false},border:{display:false},ticks:{color:'#7a8795',padding:8,font:{size:11},callback:value=>value+'%'}},
          y:{grid:{display:false,drawBorder:false},border:{display:false},ticks:{color:'#526174',padding:9,font:{size:12,weight:'600'},autoSkip:false}}
        }
      }
    });
    $('resultTable').innerHTML=rows.map((row,index)=>`<div class="stat-row"><span class="stat-color" style="--stat-color:${chartColors[index]}"></span><div class="stat-main"><strong>${safe(row.categoria)}</strong><small>${row.cantidad} respuesta${row.cantidad==1?'':'s'}</small></div><div class="progress"><span style="width:${row.porcentaje}%;background:${chartColors[index]}"></span></div><div class="stat-percent"><strong>${row.porcentaje}%</strong></div></div>`).join('')||'<p class="muted">No hay datos.</p>';
  }catch(e){
    $('resultTable').innerHTML='<p class="muted">No fue posible cargar los resultados.</p>';
  }
}

window.editSurvey=id=>openForm(surveys.find(s=>s.EncuestaId===id));window.deleteSurvey=deleteSurvey;
buildForm();buildQuestionTabs();load();
document.querySelectorAll('.tab').forEach(button=>button.addEventListener('click',()=>{document.querySelectorAll('.tab').forEach(t=>t.classList.toggle('active',t===button));document.querySelectorAll('.tab-panel').forEach(panel=>panel.classList.add('hidden'));$('panel-'+button.dataset.tab).classList.remove('hidden');if(button.dataset.tab==='resultados')loadQuestion(questions[0][0],questions[0][1])}));
$('searchInput').addEventListener('input',render);$('refreshButton').addEventListener('click',load);$('newButton').addEventListener('click',()=>openForm());$('closeButton').addEventListener('click',closeForm);$('cancelButton').addEventListener('click',closeForm);$('surveyForm').addEventListener('submit',save);$('modal').addEventListener('click',e=>{if(e.target.id==='modal')closeForm()});
