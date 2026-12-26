'use strict';
// Maqueta: todo es simulado. En la app real, cada accion llamaria a Android.
const $ = s => document.querySelector(s);
const ico = d => '<svg class="i" viewBox="0 0 24 24" aria-hidden="true">' + d + '</svg>';
const letra = l => '<rect x="3" y="3" width="18" height="18" rx="5"/><text class="letra" x="12" y="17" text-anchor="middle" font-size="13">' + l + '</text>';
const APPS = {
  youtube:  {n:'YouTube',    d:'Videos y canales', c:'Video', i:'<rect x="2.5" y="5" width="19" height="14" rx="4"/><path d="m10 9 5 3-5 3z"/>', t:'video'},
  netflix:  {n:'Netflix',    d:'Series y películas', c:'Video', i:'<path d="M7 20V4l10 16V4"/>', t:'video alt'},
  archivos: {n:'Archivos',   d:'Videos y fotos guardados o en USB', c:'Sistema', i:'<path d="M3 6h6l2 3h10v10H3z"/>', t:'lista', l:['Películas','Fotos','Descargas','Memoria USB']},
  chrome:   {n:'Navegador',  d:'Páginas web', c:'Internet', i:'<circle cx="12" cy="12" r="9"/><path d="M3 12h18M12 3c5 5 5 13 0 18M12 3c-5 5-5 13 0 18"/>', t:'lista', l:['Buscar o escribir dirección','Favoritos','Historial']},
  hdmi:     {n:'HDMI',       d:'Consola, PC o decodificador', c:'Entrada', i:'<path d="M3 8h18v5l-3 3H6l-3-3zM8 11h8"/>', t:'video'},
  termux:   {n:'Termux',     d:'Terminal y conexión SSH', c:'Herramienta', i:'<path d="m4 6 6 6-6 6M12 18h8"/>', t:'term'},
  tienda:   {n:'Play Store', d:'Instalar y actualizar apps', c:'Sistema', i:'<path d="M5 8h14l-1 12H6zM9 8V6a3 3 0 0 1 6 0v2"/>', t:'lista', l:['Tus apps','Actualizaciones']},
  transmitir:{n:'Transmitir',d:'Ver la pantalla del celular', c:'Video', i:'<path d="M3 9V5h18v14h-7M3 13a6 6 0 0 1 6 6M3 17a2 2 0 0 1 2 2"/>', t:'lista', l:['Esperando un celular']},
  medios:   {n:'Multimedia', d:'Videos y música de tu red', c:'Video', i:'<path d="M9 18V5l11-2v13"/><circle cx="6" cy="18" r="3"/><circle cx="17" cy="16" r="3"/>', t:'lista', l:['Videos','Música','Imágenes']},
  midnight: {n:'MidnightBeam',d:'Atenuar y dar tono cálido', c:'Herramienta', i:'<path d="M20 14A8 8 0 1 1 10 4a7 7 0 0 0 10 10z"/>', t:'lista', l:['Brillo','Tono','Horario']},
  hub:      {n:'TermuxHub',  d:'Guías para Termux', c:'Herramienta', i:letra('T'), t:'lista', l:['Guías']},
  actividades:{n:'Activity Launcher',d:'Abrir pantallas ocultas', c:'Herramienta', i:letra('A'), t:'lista', l:['Actividades recientes','Todas']},
  ajustes:  {n:'Ajustes de Android',d:'Todos los ajustes del sistema', c:'Sistema', i:letra('S'), t:'lista', l:['Red','Pantalla','Apps','Sistema']}
};
// Lo que tambien puede ir en un boton del inicio
const FUNC = {
  '*todas':     {n:'Todas las apps', d:'Ver, ordenar y organizar', c:'Función', i:'<path d="M5 5h4v4H5zM15 5h4v4h-4zM5 15h4v4H5zM15 15h4v4h-4z"/>'},
  '*proyector': {n:'Proyector', d:'Brillo, imagen y enfoque', c:'Función', i:'<path d="M4 7h10M18 7h2M4 17h2M10 17h10"/><circle cx="16" cy="7" r="2"/><circle cx="8" cy="17" r="2"/>'},
  '*conexion':  {n:'Conexión', d:'Wi-Fi, Bluetooth y celular', c:'Función', i:'<path d="M2.5 9a14 14 0 0 1 19 0M6 13a9 9 0 0 1 12 0M9.5 16.500a4 4 0 0 1 5 0M12 20v0"/>'},
  '*general':   {n:'Ajustes', d:'Aspecto, hora y botones', c:'Función', i:'<circle cx="12" cy="12" r="3.500"/><path d="M12 3v3M12 18v3M3 12h3M18 12h3M5.600 5.600l2 2M16.400 16.400l2 2M5.600 18.400l2-2M16.400 7.600l2-2"/>'}
};
const cosa = k => APPS[k] || FUNC[k];
const REDES = ['Casa','Invitados','Vecino'], BTS = ['Control remoto','Parlante','Audífonos'];
const FIJO = {brillo:100, calido:0, volumen:40, tema:'noche', apagado:0, pc:false, propio:{}, fijas:{termux:true}, esq:[[0,0],[0,0],[0,0],[0,0]],
  botones:['youtube','netflix','archivos','chrome','hdmi','termux','*todas','*proyector'], orden:Object.keys(APPS), ordenar:'mio', modo:'iconos', ocultas:{},
  wifi:true, red:'Casa', bt:true, btcon:{'Control remoto':true}, zona:false, espejo:true, dns:true, protector:false, h24:true, widget:true, wlugar:0, wmas:false, wcalor:true};
let G; try { G = Object.assign(structuredClone(FIJO), JSON.parse(localStorage.hy300v2 || '{}')); } catch { G = structuredClone(FIJO); }
const S = {vista:'inicio', abiertas:[], huecos:[], activo:0, ancho:50, panel:null, sub:null, ctx:null, esquina:0, boton:0, item:'youtube', eligiendo:null, moviendo:null};
const guardar = () => { try { localStorage.hy300v2 = JSON.stringify(G); } catch {} };
const actual = () => S.vista === 'apps' ? S.huecos[S.activo] : null;
const brilloDe = () => { const a = actual(); return a && G.propio[a] != null ? G.propio[a] : G.brillo; };
let tAviso; const avisar = t => { const a = $('#aviso'); a.textContent = t; a.classList.add('on'); clearTimeout(tAviso); tAviso = setTimeout(() => a.classList.remove('on'), 2600); };

/* ---------- Pintado ---------- */
function pintar(foco) {
  const antes = foco || document.activeElement?.dataset?.k;
  $('#pantalla').dataset.tema = G.tema;
  for (const v of ['inicio','todas','apps','esquinas']) $('#' + v).hidden = S.vista !== v;
  ({inicio:pInicio, todas:pTodas, apps:pApps, esquinas:pEsquinas})[S.vista]();
  pPanel(); luz(); widget(); guardar();
  const capa = S.panel ? $('#panel') : $('#' + S.vista);
  const e = capa.querySelector('[data-k="' + antes + '"]') || capa.querySelector('#riel .on') || capa.querySelector('.item') || capa.querySelector('.f');
  e?.focus({preventScroll:true}); if (e?.classList.contains('item')) e.scrollIntoView({block:'nearest'});
}
function luz() { $('#sombra').style.opacity = (100 - brilloDe()) / 100 * .92; $('#calido').style.opacity = G.calido / 100 * .75; }
function reloj() {
  const d = new Date(), h = $('#hora'); if (!h) return;
  h.textContent = d.toLocaleTimeString('es', {hour:'numeric', minute:'2-digit', hour12:!G.h24});
  $('#fecha').textContent = d.toLocaleDateString('es', {weekday:'long', day:'numeric', month:'long'});
}
function titular(b) { const c = cosa(G.botones[b]); $('.titular').textContent = c ? c.n : 'Botón vacío'; $('.detalle').textContent = c ? c.d : 'Pulsa Enter para elegir qué poner aquí'; }
function pInicio() {
  $('#inicio').innerHTML = '<div class="estado"><span id="hora"></span><span id="fecha" class="suave"></span></div><h1 class="titular" style="font-weight:400"></h1><p class="detalle suave"></p><div class="fila">' +
    G.botones.map((k,i) => { const c = cosa(k); return '<button class="f app ' + (!c ? 'vacio' : S.abiertas.includes(k) ? 'abierta' : '') + '" data-k="b' + i + '" data-a="boton:' + i + '" aria-label="' + (c ? c.n : 'Botón vacío') + '">' + ico(c ? c.i : '<path d="M12 6v12M6 12h12"/>') + '</button>'; }).join('') + '</div>';
  titular(S.boton); reloj();
}
function listaApps() {
  const l = G.orden.filter(k => APPS[k]); for (const k in APPS) if (!l.includes(k)) l.push(k);
  const v = l.filter(k => !G.ocultas[k]); return G.ordenar === 'az' ? v.sort((a,b) => APPS[a].n.localeCompare(APPS[b].n, 'es')) : v;
}
function pTodas() {
  const el = S.eligiendo != null, l = el ? [...Object.keys(FUNC), ...listaApps()] : listaApps();
  $('#todas').innerHTML = '<header><h1>' + (S.moviendo ? 'Mueve ' + APPS[S.moviendo].n + ' con las flechas y pulsa Enter' : el ? 'Elige qué poner en el botón ' + (S.eligiendo + 1) : 'Todas las apps') + '</h1>' +
    (S.moviendo ? '' : (el ? '<button class="f" data-k="vaciar" data-a="poner:">Dejar vacío</button>' : '<button class="f" data-k="orden" data-a="ordenar">Orden: ' + (G.ordenar === 'az' ? 'A-Z' : 'el mío') + '</button>') +
    '<button class="f" data-k="modo" data-a="modo">Ver en ' + (G.modo === 'iconos' ? 'lista' : 'iconos') + '</button>') + '</header>' +
    '<div id="rejilla" class="' + (G.modo === 'iconos' ? 'iconos' : 'lista-apps') + '">' + l.map(k => { const c = cosa(k), en = G.botones.indexOf(k);
      return '<button class="f item ' + (S.moviendo === k ? 'moviendo' : '') + '" data-k="i-' + k + '" data-a="' + (el ? 'poner:' : 'abrir:') + k + '">' + ico(c.i) + '<span>' + c.n + '</span><span class="tipo suave">' + c.c + '</span><span class="marca suave">' + (en >= 0 ? 'En el botón ' + (en + 1) : '') + '</span></button>'; }).join('') + '</div>';
}
function pApps() {
  const dos = S.huecos.length > 1;
  $('#apps').innerHTML = S.huecos.map((k,i) => {
    const a = APPS[k], c = a.t;
    const dentro = c === 'term' ? '<div class="term">~ $ sshd\n~ $ uptime\n 1 usuario, carga 0.68\n~ $ _</div>'
      : c === 'lista' ? '<div class="lista"><h2>' + a.n + '</h2>' + a.l.map(x => '<p>' + x + '</p>').join('') + '</div>'
      : '<div class="' + c + '"></div><span class="nombre">' + a.n + '</span>';
    const g = !dos ? 1 : i === 0 ? S.ancho : 100 - S.ancho;
    return '<div class="hueco f ' + (dos ? 'dos ' : '') + (i === S.activo ? 'activo' : '') + '" tabindex="-1" data-k="h' + i + '" data-a="activar:' + i + '" style="flex-grow:' + g + ';border-radius:0;background:#0a0f12;color:#e6eeea">' + dentro + '</div>';
  }).join('');
}
const op = (k, a, izq, der) => '<button class="f op" data-k="' + k + '" data-a="' + a + '"><span>' + izq + '</span><span class="suave">' + (der || '') + '</span></button>';
const barra = (k, t, v, min) => '<button class="f op control" role="slider" aria-label="' + t + '" aria-valuemin="' + min + '" aria-valuemax="100" aria-valuenow="' + v + '" data-k="' + k + '" data-s="' + k + '" data-min="' + min + '"><div><b style="font-weight:400">' + t + '</b><b style="font-weight:400" class="num">' + v + '</b></div><span class="barra" style="--v:' + v + '%"></span></button>';
const si = v => v ? 'Sí' : 'No';
function secciones() {
  const c = S.ctx, n = c && (c.tipo === 'boton' ? 'Botón ' + (c.i + 1) : c.tipo === 'icono' ? 'Esta app' : S.huecos.length ? 'Esta app' : null);
  return [n && ['esta', n], ['apps','Apps'], ['conexion','Conexión'], ['proyector','Proyector'], ['estado','Estado'], ['general','General']].filter(Boolean);
}
function pPanel() {
  const p = $('#panel'); p.hidden = !S.panel; if (!S.panel) return;
  p.innerHTML = '<nav id="riel">' + secciones().map(([k,t]) => '<button class="f ' + (S.panel === k ? 'on' : '') + '" data-k="t-' + k + '" data-a="entrar">' + t + '</button>').join('') + '</nav><div id="ops"></div>';
  pOps();
}
function pOps() {
  const a = actual(), c = S.ctx; let h = '';
  const bot = (k, t, v) => op(k, 'conmutar:' + k, t, si(G[k]));
  if (S.sub === 'wifi') {
    h = '<h2>Wi-Fi</h2>' + bot('wifi','Activado') + (G.wifi ? REDES.map(r => op('r-' + r, 'red:' + r, r, G.red === r ? 'Conectado' : '')).join('') + op('otra','aviso:Aquí se escribiría el nombre y la clave','Añadir otra red') + op('detalles','aviso:Aquí se verían la dirección IP y la señal','Detalles de la conexión') : '');
  } else if (S.sub === 'bt') {
    h = '<h2>Bluetooth</h2>' + bot('bt','Activado') + (G.bt ? BTS.map(r => op('r-' + r, 'btdev:' + r, r, G.btcon[r] ? 'Conectado' : '')).join('') + op('buscar','aviso:Buscando dispositivos cercanos','Buscar dispositivos') : '');
  } else if (S.panel === 'esta' && c.tipo === 'boton') {
    const x = cosa(G.botones[c.i]);
    h = '<h2>' + (x ? x.n : 'Botón vacío') + '</h2>' + op('elegir','elegir:' + c.i, x ? 'Cambiar por otra' : 'Elegir app o función') + (c.i > 0 ? op('izq','correr:-1','Mover a la izquierda') : '') + (c.i < 7 ? op('der','correr:1','Mover a la derecha') : '') + (x ? op('quitar','quitar','Quitar del inicio') : '');
  } else if (S.panel === 'esta' && c.tipo === 'icono') {
    const en = G.botones.indexOf(c.k);
    h = '<h2>' + APPS[c.k].n + '</h2>' + op('ab','abrir:' + c.k,'Abrir') + op('mv','mover:' + c.k,'Mover de lugar') +
      (en >= 0 ? op('fuera','fuera:' + c.k,'Quitar del inicio','Botón ' + (en + 1)) : op('ini','alinicio:' + c.k,'Poner en el inicio')) + op('ocultar','ocultar:' + c.k,'Ocultar') + op('des','aviso:Android pediría confirmación para desinstalarla','Desinstalar');
  } else if (S.panel === 'esta') {
    h = '<h2>' + APPS[a].n + '</h2>' + (S.huecos.length > 1
      ? op('ancho','ancho','Tamaño', S.ancho === 50 ? 'Mitades' : S.ancho + ' / ' + (100 - S.ancho)) + op('cambiar','cambiar','Cambiar de lado') + op('sola','sola','Dejar solo esta')
      : op('junto','seccion:apps','Poner otra al lado')) + op('fijar','fijar','Mantener abierta', si(G.fijas[a])) + op('propio','propio','Brillo propio', si(G.propio[a] != null)) +
      (G.propio[a] != null ? barra('propioV','Brillo en ' + APPS[a].n, G.propio[a], 5) : '') + op('cerrar','cerrar','Cerrar ' + APPS[a].n);
  } else if (S.panel === 'apps') {
    const ab = S.abiertas, rec = [...ab, ...listaApps().filter(k => !ab.includes(k))].slice(0, 9);
    h = op('todas','todas', ico(FUNC['*todas'].i) + 'Ver todas') + rec.map(k => '<div class="par">' + op('a-' + k, 'abrir:' + k, ico(APPS[k].i) + APPS[k].n, S.huecos.includes(k) && a ? 'En pantalla' : ab.includes(k) ? 'Abierta' : '') +
      (a && !S.huecos.includes(k) ? '<button class="f op lado" data-k="l-' + k + '" data-a="lado:' + k + '">Al lado</button>' : '') + '</div>').join('');
  } else if (S.panel === 'conexion') {
    h = op('s-wifi','sub:wifi','Wi-Fi', G.wifi ? G.red || 'Sin conectar' : 'Apagado') + op('s-bt','sub:bt','Bluetooth', G.bt ? (n => n + (n === 1 ? ' conectado' : ' conectados'))(BTS.filter(x => G.btcon[x]).length) : 'Apagado') +
      bot('espejo','Recibir pantalla del celular') + bot('zona','Compartir internet') + bot('dns','Bloquear anuncios') + op('pc','conmutar:pc','Conexión con el PC', G.pc ? 'Abierta' : 'Cerrada') +
      '<p class="nota">Deja cerrada la conexión con el PC cuando no la uses: abierta, cualquiera en tu Wi-Fi podría entrar.</p>';
  } else if (S.panel === 'proyector') {
    h = barra('brillo','Brillo de imagen', G.brillo, 5) + barra('calido','Tono cálido', G.calido, 0) + barra('volumen','Volumen', G.volumen, 0) + op('esq','esquinas','Enderezar imagen') + op('enfoque','aviso:Aquí se abriría el enfoque del fabricante','Enfoque') + op('giro','aviso:Aquí se elegiría frontal, trasera o techo','Posición del proyector') + op('sonido','aviso:Se abriría Sonido del fabricante','Sonido');
  } else if (S.panel === 'estado') {
    h = bot('widget','Mostrar widget') + (G.widget ? op('wlugar','wlugar','Posición', LUGAR[G.wlugar]) + op('wmas','conmutar:wmas','Contenido', G.wmas ? 'Completo' : 'Breve') : '') + bot('wcalor','Avisar si se calienta') +
      [['temp','Procesador'],['cpu','Uso de CPU'],['ram','Memoria usada'],['enc','Encendido hace']].map(([k,t]) => '<p class="op"><span>' + t + '</span><span class="suave" data-v="' + k + '"></span></p>').join('') +
      '<p class="nota">En esta demo los datos son simulados. En la app salen del procesador; la lámpara no tiene sensor.</p>';
  } else {
    h = op('tema','tema','Aspecto', G.tema === 'noche' ? 'Noche' : 'Día') + op('h24','conmutar:h24','Reloj', G.h24 ? '24 horas' : '12 horas') + op('apagado','apagado','Apagar solo', G.apagado ? 'En ' + G.apagado + ' min' : 'No') + bot('protector','Protector de pantalla') +
      op('ocultas','mostrar','Mostrar apps ocultas', Object.values(G.ocultas).filter(Boolean).length) + op('restaurar','restaurar','Restaurar botones') + op('idioma','aviso:Se abriría Idioma del fabricante','Idioma y teclado') + op('fecha','aviso:Se abriría Tiempo del fabricante','Fecha y hora') + op('acerca','aviso:Se abriría Acerca de del fabricante','Acerca de') + op('fab','aviso:Se abriría la vista del botón de los dos cuadros','Ajustes del fabricante');
  }
  $('#ops').innerHTML = h; vivo();
}
/* Estado del equipo: valores inventados que suben un poco con las apps abiertas */
const LUGAR = ['Abajo derecha','Abajo izquierda','Arriba derecha','Arriba izquierda'], T0 = Date.now(), Q = {temp:67, cpu:12, ram:56};
const alta = () => Q.temp >= 85;
function latido() {
  const n = S.abiertas.length, ir = (k, meta, r) => { Q[k] = Math.round(Q[k] + (meta - Q[k]) * .3 + (Math.random() - .5) * r); };
  ir('cpu', S.vista === 'apps' ? 42 : 12, 12); ir('temp', S.vista === 'apps' ? 77 : 67, 3); Q.cpu = Math.max(3, Q.cpu); Q.ram = Math.min(88, 56 + n * 5);
  widget(); vivo();
}
const encendido = () => { const m = 80 + Math.floor((Date.now() - T0) / 60000); return Math.floor(m / 60) + ' h ' + m % 60 + ' min'; };
function vivo() { const v = {temp:Q.temp + ' °C, ' + (alta() ? 'alta' : 'normal'), cpu:Q.cpu + ' %', ram:Q.ram + ' %', enc:encendido()}; for (const e of document.querySelectorAll('[data-v]')) e.textContent = v[e.dataset.v]; }
function widget() {
  const w = $('#widget'); w.hidden = !G.widget; w.className = 'l' + G.wlugar + (alta() ? ' alta' : '');
  w.textContent = [Q.temp + ' °C' + (alta() ? ' alta' : ''), 'CPU ' + Q.cpu + ' %', ...(G.wmas ? ['RAM ' + Q.ram + ' %', encendido()] : [])].join('   ');
}
/* Esquinas: orden sup-izq, sup-der, inf-der, inf-izq */
const BASE = [[0,0],[700,0],[700,394],[0,394]], NOM = ['superior izquierda','superior derecha','inferior derecha','inferior izquierda'];
function pEsquinas() {
  const q = BASE.map((b,i) => [b[0] + G.esq[i][0], b[1] + G.esq[i][1]]);
  const en = (u,v) => [0,1].map(j => (1-u)*(1-v)*q[0][j] + u*(1-v)*q[1][j] + u*v*q[2][j] + (1-u)*v*q[3][j]);
  let l = ''; for (let n = 1; n < 8; n++) l += 'M' + en(n/8,0) + 'L' + en(n/8,1); for (let n = 1; n < 5; n++) l += 'M' + en(0,n/5) + 'L' + en(1,n/5);
  $('#esquinas').innerHTML = '<h1>Enderezar imagen</h1><p class="suave">Esquina ' + NOM[S.esquina] + '. Muévela con las flechas; Enter pasa a la siguiente.</p>' +
    '<svg class="malla" viewBox="0 0 700 394"><path class="borde" d="M' + q.join('L') + 'Z"/><path d="' + l + '"/>' + q.map((c,i) => '<circle class="' + (i === S.esquina ? 'on' : '') + '" data-a="esquina:' + i + '" cx="' + c[0] + '" cy="' + c[1] + '" r="12"/>').join('') + '</svg>' +
    '<div class="pie"><span class="suave">Menos corrección significa más luz: mejor si el proyector ya está recto.</span><button class="f op" style="width:auto" data-k="reset" data-a="reset">Quitar corrección</button></div>';
}

/* ---------- Acciones ---------- */
const HACER = {
  abrir(k) { S.moviendo = null; if (!S.abiertas.includes(k)) S.abiertas.push(k); const i = S.vista === 'apps' ? S.huecos.indexOf(k) : -1; if (i >= 0) S.activo = i; else { S.huecos = [k]; S.activo = 0; } S.vista = 'apps'; S.panel = null; pintar('h' + S.activo); },
  lado(k) { if (!S.abiertas.includes(k)) S.abiertas.push(k); S.huecos = [actual(), k]; S.activo = 1; S.ancho = 50; S.panel = null; pintar('h1'); },
  activar(i) { S.activo = +i; pintar('h' + i); },
  boton(i) { const k = G.botones[S.boton = +i]; if (!k) return HACER.elegir(i); if (APPS[k]) return HACER.abrir(k); if (k === '*todas') return HACER.todas(); S.ctx = {tipo:'boton', i:+i}; HACER.seccion(k.slice(1)); },
  seccion(k) { S.panel = k; S.sub = null; pintar('t-' + k); alContenido(); },
  entrar() { alContenido(); },
  sub(k) { S.sub = k; pOps(); alContenido(); },
  conmutar(k) { G[k] = !G[k]; pintar(); },
  red(r) { G.red = r; pintar(); avisar('Conectado a ' + r); },
  btdev(r) { G.btcon[r] = !G.btcon[r]; pintar(); },
  aviso(t) { avisar(t); },
  todas() { S.vista = 'todas'; S.panel = null; S.eligiendo = null; pintar('i-' + S.item); },
  modo() { G.modo = G.modo === 'iconos' ? 'lista' : 'iconos'; pintar(); },
  ordenar() { G.ordenar = G.ordenar === 'az' ? 'mio' : 'az'; pintar(); },
  mover(k) { if (G.ordenar === 'az') { G.orden = [...listaApps(), ...Object.keys(G.ocultas).filter(x => G.ocultas[x])]; G.ordenar = 'mio'; } S.antes = [...G.orden]; S.moviendo = k; S.panel = null; pintar('i-' + k); },
  elegir(i) { S.eligiendo = +i; S.vista = 'todas'; S.panel = null; pintar('i-' + (G.botones[i] || '*todas')); },
  poner(k) { const i = S.eligiendo, ya = k ? G.botones.indexOf(k) : -1; if (ya >= 0 && ya !== i) G.botones[ya] = G.botones[i]; G.botones[i] = k || null; S.eligiendo = null; S.vista = 'inicio'; S.boton = i; pintar('b' + i); },
  correr(d) { const i = S.ctx.i, j = i + +d; [G.botones[i], G.botones[j]] = [G.botones[j], G.botones[i]]; S.ctx.i = S.boton = j; pintar(); },
  quitar() { G.botones[S.ctx.i] = null; S.panel = null; pintar('b' + S.boton); },
  fuera(k) { G.botones[G.botones.indexOf(k)] = null; pintar('ini'); },
  alinicio(k) { const i = G.botones.indexOf(null); if (i < 0) return avisar('Los 8 botones están ocupados. Quita uno primero.'); G.botones[i] = k; pintar('fuera'); avisar(APPS[k].n + ' está en el botón ' + (i + 1)); },
  ocultar(k) { G.ocultas[k] = true; S.panel = null; pintar(); avisar(APPS[k].n + ' oculta. Puedes recuperarla en General.'); },
  mostrar() { G.ocultas = {}; pintar(); },
  restaurar() { G.botones = [...FIJO.botones]; pintar(); avisar('Botones restaurados'); },
  ancho() { S.ancho = {50:70, 70:30, 30:50}[S.ancho]; pintar(); },
  cambiar() { S.huecos.reverse(); S.activo = 1 - S.activo; S.ancho = 100 - S.ancho; pintar(); },
  sola() { S.huecos = [actual()]; S.activo = 0; S.panel = null; pintar('h0'); },
  fijar() { const a = actual(); G.fijas[a] = !G.fijas[a]; pintar(); },
  propio() { const a = actual(); if (G.propio[a] != null) delete G.propio[a]; else G.propio[a] = G.brillo; pintar(); },
  cerrar() { const a = actual(); S.abiertas = S.abiertas.filter(x => x !== a); S.huecos = S.huecos.filter(x => x !== a); S.activo = 0; S.panel = null; if (!S.huecos.length) S.vista = 'inicio'; pintar(S.huecos.length ? 'h0' : 'b' + S.boton); avisar(APPS[a].n + ' cerrada'); },
  esquinas() { S.volver = S.vista; S.vista = 'esquinas'; S.panel = null; pintar('reset'); },
  esquina(i) { S.esquina = +i; pintar('reset'); },
  reset() { G.esq = structuredClone(FIJO.esq); pintar(); avisar('Corrección quitada'); },
  tema() { G.tema = G.tema === 'noche' ? 'dia' : 'noche'; pintar(); },
  wlugar() { G.wlugar = (G.wlugar + 1) % 4; pintar(); },
  apagado() { G.apagado = {0:30, 30:60, 60:90, 90:0}[G.apagado]; pintar(); },
};
const hacer = s => { const n = s.indexOf(':'); HACER[n < 0 ? s : s.slice(0, n)](n < 0 ? undefined : s.slice(n + 1)); };
function alContenido() { $('#ops .f')?.focus({preventScroll:true}); }
function deslizar(b, d) {
  const k = b.dataset.s, min = +b.dataset.min, a = actual(), v = Math.max(min, Math.min(100, (k === 'propioV' ? G.propio[a] : G[k]) + d));
  if (k === 'propioV') G.propio[a] = v; else G[k] = v;
  b.querySelector('.num').textContent = v; b.querySelector('.barra').style.setProperty('--v', v + '%'); b.setAttribute('aria-valuenow', v); luz(); guardar();
}
function mover(dx, dy) {
  const yo = document.activeElement, enRiel = yo.closest?.('#riel'), capa = S.panel ? $(enRiel ? '#riel' : '#ops') : $('#' + S.vista);
  if (enRiel && dx) return dx < 0 ? cerrarPanel() : alContenido();
  if (!capa.contains(yo)) return capa.querySelector('.f')?.focus();
  const r = yo.getBoundingClientRect(), cx = r.x + r.width/2, cy = r.y + r.height/2; let mejor, m = 1e9;
  for (const e of capa.querySelectorAll('.f')) { if (e === yo) continue;
    const q = e.getBoundingClientRect(), x = q.x + q.width/2 - cx, y = q.y + q.height/2 - cy;
    const av = dx ? x*dx : y*dy, lat = dx ? Math.max(0, q.top - r.bottom, r.top - q.bottom) : Math.max(0, q.left - r.right, r.left - q.right);
    if (av < 4 || (dx && lat > 0)) continue; const c = av + lat*3 + Math.abs(dx ? y : x)*.1; if (c < m) { m = c; mejor = e; } }
  if (!mejor && S.panel && (dx < 0 || dy < 0)) mejor = $('#riel .on');
  if (!mejor && S.vista === 'inicio' && !S.panel && dy > 0) return HACER.todas();
  mejor?.focus({preventScroll:true}); mejor?.scrollIntoView({block:'nearest'});
}
function cerrarPanel() { S.panel = S.sub = null; pintar({inicio:'b' + S.boton, todas:'i-' + S.item, apps:'h' + S.activo}[S.vista]); }
function recolocar(dx, dy) {
  const v = listaApps(), i = v.indexOf(S.moviendo), j = i + (G.modo === 'iconos' ? dx + dy*6 : dy); if (j < 0 || j >= v.length || j === i) return;
  v.splice(i, 1); v.splice(j, 0, S.moviendo); G.orden = [...v, ...Object.keys(G.ocultas).filter(x => G.ocultas[x])]; pintar('i-' + S.moviendo);
}
function tecla(k) {
  const d = {ArrowLeft:[-1,0], ArrowRight:[1,0], ArrowUp:[0,-1], ArrowDown:[0,1]}[k], yo = document.activeElement;
  if (S.moviendo && !['Home','h'].includes(k)) { if (d) return recolocar(...d); if (k === 'Escape' || k === 'Backspace') G.orden = S.antes; else if (k !== 'Enter' && k !== ' ') return; const m = S.moviendo; S.moviendo = null; return pintar('i-' + m); }
  if (k === 'Home' || k === 'h') { S.vista = 'inicio'; S.panel = S.sub = S.eligiendo = S.moviendo = null; return pintar('b' + S.boton); }
  if (k === 'Menu' || k === 'ContextMenu' || k === 'm') {
    if (S.vista === 'esquinas' || S.eligiendo != null) return; if (S.panel) return cerrarPanel();
    S.ctx = S.vista === 'inicio' ? {tipo:'boton', i:S.boton} : S.vista === 'todas' ? {tipo:'icono', k:S.item} : {tipo:'app'}; return HACER.seccion('esta');
  }
  if (k === 'Escape' || k === 'Backspace') {
    if (S.panel) { if (S.sub) { const s = S.sub; S.sub = null; pOps(); return $('[data-k="s-' + s + '"]').focus(); } if (yo.closest('#ops')) return $('#riel .on').focus(); return cerrarPanel(); }
    if (S.vista === 'esquinas') { S.vista = S.volver || 'inicio'; S.panel = 'proyector'; return pintar('esq'); }
    S.vista = 'inicio'; S.eligiendo = null; return pintar('b' + S.boton);
  }
  if (S.vista === 'esquinas' && !S.panel) {
    if (d) { const e = G.esq[S.esquina], sx = [1,-1,-1,1][S.esquina], sy = [1,1,-1,-1][S.esquina]; e[0] = sx * Math.max(0, Math.min(160, sx*e[0] + sx*d[0]*6)); e[1] = sy * Math.max(0, Math.min(110, sy*e[1] + sy*d[1]*6)); return pintar('reset'); }
    if (k === 'Enter') return HACER.esquina((S.esquina + 1) % 4);
  }
  if (d) { if (yo?.dataset.s && d[0]) return deslizar(yo, d[0]*5); if (S.vista === 'apps' && !S.panel) { if (d[0] && S.huecos.length > 1) HACER.activar(d[0] > 0 ? 1 : 0); return; } return mover(...d); }
  if (k === 'Enter' || k === ' ') { if (yo?.dataset.a && $('#pantalla').contains(yo)) hacer(yo.dataset.a); }
}
document.addEventListener('keydown', e => {
  if (e.ctrlKey || e.metaKey || e.altKey || e.key === 'Tab') return;
  if (e.target.closest?.('footer') && (e.key === 'Enter' || e.key === ' ')) return;
  if (['ArrowLeft','ArrowRight','ArrowUp','ArrowDown','Enter',' ','Escape','Backspace','Home','ContextMenu','h','m'].includes(e.key)) { e.preventDefault(); tecla(e.key); }
});
document.addEventListener('click', e => {
  const t = e.target.closest('[data-tecla]'); if (t) return tecla(t.dataset.tecla);
  const s = e.target.closest('[data-s]'); if (s) { const r = s.querySelector('.barra').getBoundingClientRect(), v = Math.round((e.clientX - r.x) / r.width * 20) * 5, k = s.dataset.s; return deslizar(s, v - (k === 'propioV' ? G.propio[actual()] : G[k])); }
  const a = e.target.closest('[data-a]'); if (a) return hacer(a.dataset.a);
});
document.addEventListener('contextmenu', e => { if (!$('#pantalla').contains(e.target)) return; e.preventDefault(); e.target.closest('.f')?.focus({preventScroll:true}); tecla('Menu'); });
document.addEventListener('mouseover', e => { const f = e.target.closest?.('.f'); if (f && !S.moviendo && !f.closest('#riel') && !f.classList.contains('hueco')) f.focus({preventScroll:true}); });
document.addEventListener('focusin', e => {
  const k = e.target.dataset?.k; if (!k) return;
  if (k.startsWith('t-') && S.panel && S.panel !== k.slice(2)) { S.panel = k.slice(2); S.sub = null; document.querySelectorAll('#riel .f').forEach(b => b.classList.toggle('on', b === e.target)); pOps(); }
  if (e.target.classList.contains('app')) { S.boton = +k.slice(1); titular(S.boton); }
  if (e.target.classList.contains('item') && APPS[k.slice(2)]) S.item = k.slice(2);
});
$('#todas').addEventListener('wheel', e => { $('#rejilla').scrollTop += e.deltaY; });
function escalar() { const m = $('#marco'), k = Math.min(m.clientWidth/1280, m.clientHeight/720); $('#pantalla').style.transform = 'scale(' + k + ') translate(-50%,-50%)'; }
addEventListener('resize', escalar); setInterval(reloj, 5000); setInterval(latido, 3000);
escalar(); pintar('b0');
