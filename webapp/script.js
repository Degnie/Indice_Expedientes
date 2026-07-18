const API = ""; // mismo origen (el propio ApiServer sirve este HTML)

// ---------------- Navegación entre paneles ----------------
const navItems = document.querySelectorAll(".nav-item");
navItems.forEach((btn) => {
  btn.addEventListener("click", () => {
    navItems.forEach((b) => b.classList.remove("active"));
    document.querySelectorAll(".panel").forEach((p) => p.classList.remove("active"));
    btn.classList.add("active");
    document.getElementById("panel-" + btn.dataset.panel).classList.add("active");

    if (btn.dataset.panel === "consultar") cargarExpedientes();
    if (btn.dataset.panel === "actualizar") poblarSelectExpedientes();
    if (btn.dataset.panel === "eliminar") cargarAuditoria();
  });
});

// ---------------- Estado del servidor ----------------
async function verificarServidor() {
  const dot = document.getElementById("statusDot");
  const text = document.getElementById("statusText");
  try {
    const resp = await fetch(API + "/api/indice/estado");
    const contentType = resp.headers.get("content-type") || "";
    if (!resp.ok || !contentType.includes("application/json")) {
      throw new Error("Respuesta inesperada (¿se abrió con Live Server en vez de http://localhost:8080?)");
    }
    dot.classList.add("ok");
    text.textContent = "Servidor conectado";
  } catch (e) {
    dot.classList.add("error");
    text.textContent = "Sin conexión al servidor (abre http://localhost:8080, no Live Server)";
  }
}
verificarServidor();

// ---------------- Utilitario: pintar resultado ----------------
function pintarResultado(elId, data, tipoForzado) {
  const el = document.getElementById(elId);
  const exito = data.exito !== false; // si no viene "exito", se asume éxito informativo
  const tipo = tipoForzado || (exito ? "success" : "error");

  const mensaje = data.mensaje || "";
  const entradas = Object.entries(data).filter(([k]) => k !== "mensaje" && k !== "exito");

  let html = `<div class="result-box ${tipo}">`;
  if (mensaje) html += `<span class="headline">${escapeHtml(mensaje)}</span>`;
  if (entradas.length) {
    html += "<dl>";
    for (const [k, v] of entradas) {
      html += `<dt>${escapeHtml(k)}</dt><dd>${escapeHtml(String(v))}</dd>`;
    }
    html += "</dl>";
  }
  html += "</div>";
  el.innerHTML = html;
}

function escapeHtml(s) {
  return s.replace(/[&<>"']/g, (c) => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
  }[c]));
}

async function llamar(url, opciones, resultId, boton) {
  if (boton) boton.disabled = true;
  document.getElementById(resultId).innerHTML = `<div class="result-box info">Procesando…</div>`;
  try {
    const resp = await fetch(url, opciones);
    const data = await resp.json();
    pintarResultado(resultId, data);
    return data;
  } catch (e) {
    pintarResultado(resultId, { exito: false, mensaje: "No se pudo conectar con el servidor Java. ¿Está corriendo Main?" });
  } finally {
    if (boton) boton.disabled = false;
  }
}

// ---------------- CREATE ----------------
document.getElementById("btnInsertarExp").addEventListener("click", async (e) => {
  const nombreArchivo = document.getElementById("inNombreExp").value.trim();
  const contenido = document.getElementById("inContenidoExp").value.trim();

  if (!nombreArchivo || !contenido) {
    pintarResultado("resInsertarExp", { exito: false, mensaje: "Ingresa el nombre del archivo y el contenido del expediente." });
    return;
  }

  const body = new URLSearchParams({ nombreArchivo, contenido });
  const data = await llamar(API + "/api/expedientes/agregar", {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body: body.toString(),
  }, "resInsertarExp", e.target);

  if (data && data.exito) {
    document.getElementById("inNombreExp").value = "";
    document.getElementById("inContenidoExp").value = "";
    cargarExpedientes();
    poblarSelectExpedientes();
  }
});

document.getElementById("btnCrear").addEventListener("click", async (e) => {
  const data = await llamar(API + "/api/indice/crear", { method: "POST" }, "resCrear", e.target);
  if (data) {
    cargarExpedientes();
    poblarSelectExpedientes();
  }
});

// ---------------- READ ----------------
document.getElementById("btnBuscar").addEventListener("click", async (e) => {
  const criterio = document.getElementById("inBuscarTermino").value.trim();
  if (!criterio) {
    pintarResultado("resBuscar", { exito: false, mensaje: "Ingresa un término, id de expediente o id de registro." });
    return;
  }

  const boton = e.target;
  boton.disabled = true;
  document.getElementById("resBuscar").innerHTML = `<div class="result-box info">Procesando…</div>`;
  try {
    const resp = await fetch(API + "/api/indice/buscar?" + new URLSearchParams({ criterio }));
    const data = await resp.json();
    if (!data.exito) {
      pintarResultado("resBuscar", data);
      return;
    }
    let html = `<div class="result-box success"><span class="headline">Se encontraron ${data.registros.length} coincidencia(s) para "${escapeHtml(criterio)}"</span>`;
    html += `<table class="postings-table"><thead><tr><th>ID Registro</th><th>ID Exp.</th><th>Término</th><th>Frecuencia</th></tr></thead><tbody>`;
    data.registros.forEach((r) => {
      html += `<tr><td>${r.idRegistro}</td><td>${r.idExpediente}</td><td>${escapeHtml(r.termino)}</td><td>${r.frecuencia}</td></tr>`;
    });
    html += `</tbody></table></div>`;
    document.getElementById("resBuscar").innerHTML = html;
  } catch (err) {
    pintarResultado("resBuscar", { exito: false, mensaje: "No se pudo conectar con el servidor Java. ¿Está corriendo Main?" });
  } finally {
    boton.disabled = false;
  }
});

document.getElementById("btnConsultar").addEventListener("click", (e) => {
  llamar(API + "/api/indice/estado", { method: "GET" }, "resConsultar", e.target);
});

async function cargarExpedientes() {
  const cont = document.getElementById("listaExpedientes");
  try {
    const resp = await fetch(API + "/api/expedientes");
    const lista = await resp.json();
    if (!lista.length) {
      cont.textContent = "No hay expedientes cargados.";
      return;
    }
    cont.innerHTML = lista.map(e =>
      `<span class="chip">#${e.idExpediente} · ${escapeHtml(e.nombreArchivo)}</span>`
    ).join("");
  } catch (e) {
    cont.textContent = "No se pudo cargar la lista de expedientes.";
  }
}

// ---------------- UPDATE ----------------
document.getElementById("btnActualizar").addEventListener("click", async (e) => {
  const data = await llamar(API + "/api/indice/actualizar", { method: "POST" }, "resActualizar", e.target);
  if (data) {
    cargarExpedientes();
    poblarSelectExpedientes();
  }
});

let expedientesCache = [];

async function poblarSelectExpedientes() {
  const sel = document.getElementById("selExpediente");
  try {
    const resp = await fetch(API + "/api/expedientes");
    expedientesCache = await resp.json();
    const seleccionActual = sel.value;
    sel.innerHTML = expedientesCache.map((e) =>
      `<option value="${e.idExpediente}">#${e.idExpediente} · ${escapeHtml(e.nombreArchivo)}</option>`
    ).join("");
    if (expedientesCache.some((e) => String(e.idExpediente) === seleccionActual)) sel.value = seleccionActual;
    cargarContenidoSeleccionado();
  } catch (e) {
    sel.innerHTML = "";
  }
}

function cargarContenidoSeleccionado() {
  const sel = document.getElementById("selExpediente");
  const exp = expedientesCache.find((e) => String(e.idExpediente) === sel.value);
  document.getElementById("inContenidoEditar").value = exp ? exp.contenido : "";
}

document.getElementById("selExpediente").addEventListener("change", cargarContenidoSeleccionado);

document.getElementById("btnGuardarEdicion").addEventListener("click", async (e) => {
  const sel = document.getElementById("selExpediente");
  const idExpediente = sel.value;
  const contenido = document.getElementById("inContenidoEditar").value.trim();

  if (!idExpediente) {
    pintarResultado("resEditar", { exito: false, mensaje: "Selecciona un expediente." });
    return;
  }
  if (!contenido) {
    pintarResultado("resEditar", { exito: false, mensaje: "El contenido no puede estar vacío." });
    return;
  }

  const body = new URLSearchParams({ idExpediente, contenido });
  const data = await llamar(API + "/api/expedientes/actualizar", {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body: body.toString(),
  }, "resEditar", e.target);

  if (data && data.exito) {
    cargarExpedientes();
    poblarSelectExpedientes();
  }
});

// ---------------- DELETE (buscar -> seleccionar fila -> borrado quirúrgico) ----------------
document.getElementById("btnBuscarEliminar").addEventListener("click", async (e) => {
  const criterio = document.getElementById("inCriterio").value.trim();
  if (!criterio) {
    pintarResultado("resEliminar", { exito: false, mensaje: "Ingresa un criterio de búsqueda (término, id de expediente o id de registro)." });
    return;
  }

  const boton = e.target;
  boton.disabled = true;
  document.getElementById("resEliminar").innerHTML = `<div class="result-box info">Buscando…</div>`;
  try {
    const resp = await fetch(API + "/api/indice/buscar?" + new URLSearchParams({ criterio }));
    const data = await resp.json();
    if (!data.exito) {
      pintarResultado("resEliminar", data);
      return;
    }
    let html = `<div class="result-box success"><span class="headline">${data.registros.length} coincidencia(s). Elimina solo la fila exacta que corresponda:</span>`;
    html += `<table class="postings-table"><thead><tr><th>ID Registro</th><th>ID Exp.</th><th>Término</th><th>Frecuencia</th><th></th></tr></thead><tbody>`;
    data.registros.forEach((r) => {
      html += `<tr><td>${r.idRegistro}</td><td>${r.idExpediente}</td><td>${escapeHtml(r.termino)}</td><td>${r.frecuencia}</td>`
            + `<td><button class="btn btn-danger btn-fila-eliminar" data-id-registro="${r.idRegistro}">Eliminar</button></td></tr>`;
    });
    html += `</tbody></table></div>`;
    document.getElementById("resEliminar").innerHTML = html;
  } catch (err) {
    pintarResultado("resEliminar", { exito: false, mensaje: "No se pudo conectar con el servidor Java. ¿Está corriendo Main?" });
  } finally {
    boton.disabled = false;
  }
});

// Delegación: los botones "Eliminar" de fila se generan dinámicamente en la tabla de arriba.
document.getElementById("resEliminar").addEventListener("click", async (e) => {
  const boton = e.target.closest(".btn-fila-eliminar");
  if (!boton) return;

  const idRegistro = boton.dataset.idRegistro;
  const motivo = document.getElementById("inMotivo").value.trim();
  if (!motivo) {
    pintarResultado("resEliminar", { exito: false, mensaje: "Ingresa el motivo antes de eliminar (mínimo 5 caracteres)." });
    return;
  }

  const body = new URLSearchParams({ idRegistro, motivo });
  const data = await llamar(API + "/api/indice/eliminarRegistro", {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body: body.toString(),
  }, "resEliminar", boton);

  if (data && data.exito) cargarAuditoria();
});

async function cargarAuditoria() {
  const cont = document.getElementById("listaAuditoria");
  try {
    const resp = await fetch(API + "/api/auditoria");
    const lista = await resp.json();
    if (!lista.length) {
      cont.textContent = "Sin eventos todavía.";
      return;
    }
    cont.innerHTML = lista.map(a =>
      `<span class="chip">#${a.id} · ${escapeHtml(a.accion)} · ${escapeHtml(a.motivo)} · ${escapeHtml(a.datos)}</span>`
    ).join("");
  } catch (e) {
    cont.textContent = "No se pudo cargar la bitácora de auditoría.";
  }
}
