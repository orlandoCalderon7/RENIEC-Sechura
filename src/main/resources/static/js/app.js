// Archivo principal de JavaScript para la aplicación de gestión de citas y trámites en RENIEC Sechura
const API_BASE = window.location.origin;

const state = {
  ciudadano: null,
  ciudadanoPrevalidado: null,
  dniPrevalidado: null,
  imagenBiofacial: null,
  cameraStream: null,
  tramite: null,
  horarios: [],
  fechasDisponibles: [],
  fechaSeleccionada: null,
  horarioSeleccionado: null,
  citaRegistrada: false,
  reprogramandoCita: null,
  citasCiudadano: []
};

const $ = (selector) => document.querySelector(selector);
const $$ = (selector) => Array.from(document.querySelectorAll(selector));

const toast = $('#toast');
const modalOverlay = $('#modalOverlay');
const modalIcon = $('#modalIcon');
const modalTitle = $('#modalTitle');
const modalBody = $('#modalBody');
const modalActions = $('#modalActions');

const viewLogin = $('#viewLogin');
const viewBiofacial = $('#viewBiofacial');
const viewDashboard = $('#viewDashboard');
const viewTramite = $('#viewTramite');
const viewFechaCita = $('#viewFechaCita');
const viewHorarios = $('#viewHorarios');
const viewMisTramites = $('#viewMisTramites');

const formLogin = $('#formLogin');
const formTramite = $('#formTramite');
const ciudadanoBox = $('#ciudadanoBox');
const dashboardNombre = $('#dashboardNombre');
const biofacialCiudadanoBox = $('#biofacialCiudadanoBox');
const cameraBox = $('#cameraBox');
const cameraVideo = $('#cameraVideo');
const cameraCanvas = $('#cameraCanvas');
const fotoPreview = $('#fotoPreview');
const biofacialStatus = $('#biofacialStatus');
const tramiteResumen = $('#tramiteResumen');
const fechaResumen = $('#fechaResumen');

const btnLogin = $('#btnLogin');
const btnMostrarTramite = $('#btnMostrarTramite');
const btnMisTramites = $('#btnMisTramites');
const btnCambiarCiudadano = $('#btnCambiarCiudadano');
const btnVolverDesdeBiofacial = $('#btnVolverDesdeBiofacial');
const btnActivarCamara = $('#btnActivarCamara');
const btnCapturarRostro = $('#btnCapturarRostro');
const btnValidarBiofacial = $('#btnValidarBiofacial');
const btnVolverDesdeTramite = $('#btnVolverDesdeTramite');
const btnVolverDesdeFecha = $('#btnVolverDesdeFecha');
const btnVolverDesdeHorarios = $('#btnVolverDesdeHorarios');
const btnVolverDesdeMisTramites = $('#btnVolverDesdeMisTramites');

const diasGrid = $('#diasGrid');
const tituloHorarios = $('#tituloHorarios');
const horariosGrid = $('#horariosGrid');
const misTramitesBox = $('#misTramitesBox');
const fechaPickerInput = $('#fecha-picker');

const diasSemana = ['Domingo', 'Lunes', 'Martes', 'Miércoles', 'Jueves', 'Viernes', 'Sábado'];
const diaIndex = {
  'Domingo': 0,
  'Lunes': 1,
  'Martes': 2,
  'Miércoles': 3,
  'Miercoles': 3,
  'Jueves': 4,
  'Viernes': 5,
  'Sábado': 6,
};

function showToast(message, isError = false) {
  if (!toast) return;
  toast.textContent = message;
  toast.classList.toggle('error', isError);
  toast.classList.remove('hidden');
  clearTimeout(showToast.timer);
  showToast.timer = setTimeout(() => toast.classList.add('hidden'), 3400);
}

function showModal({ title, body, icon = '✓', iconType = 'success', actions = [] }) {
  if (!modalTitle || !modalBody || !modalIcon || !modalActions || !modalOverlay) {
    console.error(' Elementos del modal no encontrados');
    return;
  }

  modalTitle.textContent = title;
  modalBody.innerHTML = body;
  modalIcon.textContent = icon;
  modalIcon.className = `modal-icon ${iconType === 'success' ? '' : iconType}`;
  modalActions.innerHTML = '';

  actions.forEach((action) => {
    const button = document.createElement('button');
    button.type = 'button';
    button.textContent = action.text;
    button.className = `modal-btn ${action.variant === 'secondary' ? 'secondary' : ''}`;
    button.addEventListener('click', () => {
      if (action.close !== false) closeModal();
      if (typeof action.onClick === 'function') action.onClick();
    });
    modalActions.appendChild(button);
  });

  if (!actions.length) {
    const button = document.createElement('button');
    button.type = 'button';
    button.className = 'modal-btn';
    button.textContent = 'Aceptar';
    button.addEventListener('click', closeModal);
    modalActions.appendChild(button);
  }

  modalOverlay.classList.remove('hidden');
  modalOverlay.setAttribute('aria-hidden', 'false');
}

function closeModal() {
  if (modalOverlay) {
    modalOverlay.classList.add('hidden');
    modalOverlay.setAttribute('aria-hidden', 'true');
  }
}

function showView(view) {
  if (!view) {
    console.error(' Vista no encontrada');
    return;
  }
  $$('.view').forEach((item) => item.classList.add('hidden'));
  view.classList.remove('hidden');
  window.scrollTo({ top: 0, behavior: 'auto' });
}

async function request(url, options = {}) {
  const response = await fetch(url, options);
  const contentType = response.headers.get('content-type') || '';
  const payload = contentType.includes('application/json')
    ? await response.json()
    : await response.text();

  if (!response.ok) {
    const message = typeof payload === 'string' ? payload : JSON.stringify(payload);
    throw new Error(message || 'Ocurrió un error en la solicitud.');
  }

  return payload;
}

function getNombreCiudadano(ciudadano) {
  const persona = ciudadano?.datosPersonales || {};
  return `${persona.nombres || ''} ${persona.apellidos || ''}`.replace(/\s+/g, ' ').trim() || 'Ciudadano validado';
}

function renderCiudadano(ciudadano) {
  const nombre = getNombreCiudadano(ciudadano);
  if (dashboardNombre) dashboardNombre.textContent = nombre;
  if (ciudadanoBox) ciudadanoBox.innerHTML = '';
}

function renderPrevalidacion(ciudadano) {
  if (!biofacialCiudadanoBox) return;
  biofacialCiudadanoBox.innerHTML = `<strong>${getNombreCiudadano(ciudadano)}</strong>`;
}

function mostrarModalInicioBiofacial(ciudadano) {
  const nombre = getNombreCiudadano(ciudadano);
  const dni = state.dniPrevalidado || '--------';

  showModal({
    title: `Hola, Ciudadano validado`,
    icon: '✓',
    body: `
      <p><strong>Nombres y Apellidos:</strong> ${nombre}</p>
      <p><strong>DNI:</strong> ${dni}</p>
      <p style="margin-top: 16px; color: #666; font-size: 14px;">Validamos su pago con Éxito. Para continuar necesitamos validar tu identidad mediante nuestro sistema de validación biofacial.</p>
      <p>Presiona <strong>Continuar</strong> para activar tu cámara y capturar tu rostro.</p>
    `,
    actions: [
      { text: 'Cambiar DNI', variant: 'secondary', onClick: resetSession },
      { text: 'Continuar', onClick: () => activarCamaraBiofacial() }
    ]
  });
}

function formatDate(fecha) {
  if (!fecha) return '-';
  
  try {
    // Si es string ISO (2026-07-08T10:08:54.699 o 2026-07-08)
    if (typeof fecha === 'string') {
      // Extraer solo la parte de la fecha (YYYY-MM-DD)
      const fechaSolo = fecha.split('T')[0];
      const [year, month, day] = fechaSolo.split('-');
      
      if (year && month && day) {
        return `${day}/${month}/${year}`;
      }
    }
    
    // Si es Date
    if (fecha instanceof Date) {
      const dia = String(fecha.getDate()).padStart(2, '0');
      const mes = String(fecha.getMonth() + 1).padStart(2, '0');
      const año = fecha.getFullYear();
      return `${dia}/${mes}/${año}`;
    }
    
    return String(fecha);
  } catch (error) {
    console.error('Error al formatear fecha:', error);
    return '-';
  }
}

function formatDateOnly(fecha) {
  if (!fecha) return '-';
  
  try {
    // Si es string ISO (2026-07-08T10:08:54.699 o 2026-07-08)
    if (typeof fecha === 'string') {
      // Extraer solo la parte de la fecha (YYYY-MM-DD)
      const fechaSolo = fecha.split('T')[0];
      const [year, month, day] = fechaSolo.split('-');
      
      if (year && month && day) {
        return `${day}/${month}/${year}`;
      }
    }
    
    // Si es Date
    if (fecha instanceof Date) {
      const dia = String(fecha.getDate()).padStart(2, '0');
      const mes = String(fecha.getMonth() + 1).padStart(2, '0');
      const año = fecha.getFullYear();
      return `${dia}/${mes}/${año}`;
    }
    
    return String(fecha);
  } catch (error) {
    console.error('Error al formatear fecha:', error);
    return '-';
  }
}

function formatLongDate(fecha) {
  if (!fecha) return '-';
  const [year, month, day] = String(fecha).split('-').map(Number);
  const date = new Date(year, month - 1, day);
  return `${diasSemana[date.getDay()]} ${String(day).padStart(2, '0')}/${String(month).padStart(2, '0')}/${year}`;
}

function formatHour(hora) {
  return hora ? String(hora).slice(0, 5) : '-';
}

function getCitaFechaTexto(cita) {
  if (cita?.fechaCita) return formatLongDate(cita.fechaCita);
  if (cita?.horario?.diaSemana) return `día ${cita.horario.diaSemana}`;
  return 'fecha pendiente de asignación';
}

function getCitaHoraTexto(cita) {
  return formatHour(cita?.horaCita || cita?.horario?.horaInicio);
}

function getTipoTramiteTexto(tramite) {
  return tramite?.tipoTramite?.nombre || $('#tipoTramite')?.selectedOptions?.[0]?.textContent || 'Trámite registrado';
}

function toIsoDate(date) {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}

function getNextDateForHorario(horario) {
  const now = new Date();
  const todayIndex = now.getDay();
  const target = diaIndex[horario.diaSemana] ?? todayIndex;

  let diff = target - todayIndex;

  if (diff < 0) {
    diff += 7;
  }

  const date = new Date(now.getFullYear(), now.getMonth(), now.getDate() + diff);

  return toIsoDate(date);
}

function getFechasDisponibles(horariosBase) {
  const map = new Map();
  const hoy = new Date();

  for (let i = 0; i < 30; i++) {
    const fechaBucle = new Date();
    fechaBucle.setDate(hoy.getDate() + i);

    const diaNombre = diasSemana[fechaBucle.getDay()];
    const fechaIso = toIsoDate(fechaBucle);

    const horariosParaEsteDia = horariosBase.filter(h => h.diaSemana === diaNombre);

    if (horariosParaEsteDia.length > 0) {
      map.set(fechaIso, {
        fecha: fechaIso,
        items: horariosParaEsteDia
      });
    }
  }

  return Array.from(map.values()).sort((a, b) => a.fecha.localeCompare(b.fecha));
}

//  FUNCIÓN resetTramiteFlow()
function resetTramiteFlow() {
  state.tramite = null;
  state.horarios = [];
  state.fechasDisponibles = [];
  state.fechaSeleccionada = null;
  state.horarioSeleccionado = null;
  state.citaRegistrada = false;
  state.reprogramandoCita = null;

  if (diasGrid) diasGrid.innerHTML = '';
  if (horariosGrid) horariosGrid.innerHTML = '';
  if (tramiteResumen) tramiteResumen.innerHTML = '';
  if (fechaResumen) fechaResumen.innerHTML = '';

  const tipoTramite = $('#tipoTramite');
  if (tipoTramite) tipoTramite.value = '1';

  console.log(' Flujo de trámite reiniciado');
}

function stopCamera() {
  if (state.cameraStream) {
    state.cameraStream.getTracks().forEach((track) => track.stop());
    state.cameraStream = null;
  }

  if (cameraVideo) {
    cameraVideo.srcObject = null;
  }
  const modalVideo = $('#modalCameraVideo');
  if (modalVideo) {
    modalVideo.srcObject = null;
  }
  if (cameraBox) {
    cameraBox.classList.add('hidden');
  }
}

function resetBiofacial() {
  stopCamera();
  state.ciudadanoPrevalidado = null;
  state.dniPrevalidado = null;
  state.imagenBiofacial = null;
  if (fotoPreview) {
    fotoPreview.src = '';
    fotoPreview.classList.add('hidden');
  }
  if (cameraBox) cameraBox.classList.add('hidden');
  if (cameraVideo) cameraVideo.classList.remove('hidden');
  if (biofacialStatus) {
    biofacialStatus.textContent = '';
    biofacialStatus.classList.remove('ready');
  }
  if (btnCapturarRostro) btnCapturarRostro.disabled = true;
  if (btnValidarBiofacial) btnValidarBiofacial.disabled = true;
}

//  FUNCIÓN CORREGIDA: resetSession()
function resetSession() {
  console.log(' Reiniciando sesión...');
  
  state.ciudadano = null;
  state.citasCiudadano = [];
  resetBiofacial();
  resetTramiteFlow();

  const dniInput = $('#dni');
  if (dniInput) dniInput.value = '';

  if (dashboardNombre) dashboardNombre.textContent = 'Ciudadano validado';

  if (viewLogin) showView(viewLogin);

  setTimeout(() => {
    const dniField = $('#dni');
    if (dniField) dniField.focus();
  }, 50);

  console.log(' Sesión reiniciada');
}

async function obtenerCitaActiva() {
  if (!state.ciudadano?.idUsuario) return null;
  const data = await request(`${API_BASE}/api/citas/ciudadano/${state.ciudadano.idUsuario}/activa`);
  return data?.tieneCitaActiva ? data.cita : null;
}

function renderCitaActivaModal(cita) {
  showModal({
    title: 'Ya tienes una cita pendiente',
    icon: '!',
    iconType: 'warning',
    body: `
      <p>Actualmente tienes una cita registrada para el <strong>${getCitaFechaTexto(cita)}</strong> a horas <strong>${getCitaHoraTexto(cita)}</strong>.</p>
      <p>Ticket: <strong>${cita.ticketDigital || '-'}</strong>.</p>
      <p>Desde tus trámites puedes revisar el detalle, reprogramar la cita o cancelar el trámite si corresponde.</p>
    `,
    actions: [
      { text: 'Cerrar', variant: 'secondary' },
      { text: 'Ver mis trámites', onClick: () => cargarMisTramites() }
    ]
  });
}

async function validarCitaActivaAntesDeTramite() {
  try {
    const citaActiva = await obtenerCitaActiva();
    if (citaActiva) {
      renderCitaActivaModal(citaActiva);
      return false;
    }
    return true;
  } catch (error) {
    showToast(error.message, true);
    return false;
  }
}

//  FUNCIÓN: cargarFechasDisponibles() 
async function cargarFechasDisponibles() {
  console.log(' Intentando cargar calendario...');
  console.log(' idTramite:', state.tramite?.idTramite);
  
  if (fechaPickerInput) fechaPickerInput.value = '';
  if (horariosGrid) horariosGrid.innerHTML = '';

  try {
    //  USAR idTramite del state
    const idTramite = state.tramite?.idTramite;
    
    if (!idTramite) {
      showToast('No hay trámite seleccionado', true);
      return;
    }
    
    const url = `${API_BASE}/api/citas/horarios/${idTramite}`;
    
    console.log(' URL:', url);
    console.log(' Solicitando horarios...');
    
    const response = await request(url);
    
    console.log(' Respuesta completa:', response);
    console.log(' Tipo de respuesta:', typeof response);
    
    //  VALIDAR que sea un array
    if (!Array.isArray(response)) {
      console.error(' La respuesta NO es un array:', response);
      showToast('Error: Respuesta inválida del servidor', true);
      return;
    }
    
    state.horarios = response;
    
    console.log(' Horarios recibidos:', state.horarios.length);
    console.log(' Primeros 5 horarios:', state.horarios.slice(0, 5));
    
    if (!state.horarios || state.horarios.length === 0) {
      showToast('No hay horarios disponibles para este trámite', true);
      console.warn(' Array vacío de horarios');
      return;
    }

    //  AGRUPAR por fecha
    const fechasUnicas = {};
    state.horarios.forEach(h => {
      const fecha = h.fecha;
      if (!fechasUnicas[fecha]) {
        fechasUnicas[fecha] = [];
      }
      fechasUnicas[fecha].push(h.hora);
    });

    console.log(' Fechas únicas encontradas:', Object.keys(fechasUnicas));
    console.log(' Fechas únicas:', fechasUnicas);

    state.fechasDisponibles = Object.keys(fechasUnicas).map(fecha => ({
      fecha: fecha,
      items: fechasUnicas[fecha]
    }));

    console.log(' Estado.fechasDisponibles:', state.fechasDisponibles);
    console.log(' Array de fechas para enable:', state.fechasDisponibles.map(f => f.fecha));

    //  DESTRUIR instancia anterior si existe
    const existingPicker = document.querySelector('#fecha-picker')._flatpickr;
    if (existingPicker) {
      existingPicker.destroy();
    }

    //  CREAR calendario con fechas habilitadas
    const fechasHabilitadas = state.fechasDisponibles.map(f => f.fecha);
    
    console.log(' Habilitando fechas:', fechasHabilitadas);

    flatpickr('#fecha-picker', {
      locale: 'es',
      dateFormat: 'Y-m-d',
      enable: fechasHabilitadas,  //  Solo estas fechas
      disable: [],
      minDate: 'today',
      onChange: function (selectedDates, dateStr) {
        console.log(' Fecha seleccionada:', dateStr);
        seleccionarFecha(dateStr);
      }
    });

    showToast(`Calendario actualizado: ${fechasHabilitadas.length} fechas disponibles`);

  } catch (error) {
    console.error(' Error al cargar horarios:', error);
    showToast('Error al cargar el calendario: ' + error.message, true);
  }
}


function seleccionarFecha(fecha) {
  if (state.citaRegistrada) return;

  const fechaData = state.fechasDisponibles.find((item) => item.fecha === fecha);
  if (!fechaData) return;

  state.fechaSeleccionada = fechaData;
  state.horarioSeleccionado = null;

  if (fechaResumen) {
    fechaResumen.innerHTML = `
      <strong>${formatLongDate(fechaData.fecha)}</strong>
      <span>Selecciona uno de los horarios disponibles para esta fecha.</span>
    `;
  }

  if (tituloHorarios) {
    tituloHorarios.textContent = `Horarios para ${formatLongDate(fechaData.fecha)}`;
  }

  //  AGRUPAR por bloque de horario (08:00-12:00 y 14:00-18:00)
  const horariosAgrupados = {};
  
  state.horarios.forEach(h => {
    if (h.fecha === fecha) {
      const bloqueKey = `${h.horaInicio}-${h.horaFin}`;
      if (!horariosAgrupados[bloqueKey]) {
        horariosAgrupados[bloqueKey] = h;
      }
    }
  });

  if (horariosGrid) {
    horariosGrid.innerHTML = Object.entries(horariosAgrupados).map(([bloqueKey, horario]) => {
      const cuposDisponibles = horario.capacidadMax - horario.citasActuales;
      const deshabilitado = cuposDisponibles <= 0 ? 'disabled' : '';
      
      return `
        <div class="horario-card">
          <strong>${horario.horaInicio.slice(0, 5)} - ${horario.horaFin.slice(0, 5)}</strong>
          <span>Cupos usados: ${horario.citasActuales}/${horario.capacidadMax}</span>
          <button type="button" class="full-btn" data-hora-inicio="${horario.horaInicio}" ${deshabilitado}>
            ${deshabilitado ? 'Sin cupos' : 'Seleccionar horario'}
          </button>
        </div>
      `;
    }).join('');

    horariosGrid.querySelectorAll('[data-hora-inicio]').forEach((button) => {
      if (!button.disabled) {
        button.addEventListener('click', () => {
          const horaInicio = button.dataset.horaInicio;
          confirmarReserva(horaInicio);
        });
      }
    });
  }

  if (viewHorarios) showView(viewHorarios);
}


function confirmarReserva(horaInicio) {
  if (state.citaRegistrada) {
    showToast('La cita de este trámite ya fue registrada.', true);
    return;
  }

  const horario = state.horarios.find((item) => 
    item.fecha === state.fechaSeleccionada.fecha && 
    item.horaInicio === horaInicio
  );
  
  if (!horario || !state.tramite || !state.fechaSeleccionada) return;

  state.horarioSeleccionado = horario;
  const esReprogramacion = Boolean(state.reprogramandoCita);
  
  showModal({
    title: esReprogramacion ? 'Confirmar reprogramación' : 'Confirmar cita',
    icon: '!',
    iconType: 'warning',
    body: `
      <p>${esReprogramacion ? 'Vas a reprogramar tu cita para el' : 'Vas a reservar una cita para el'} <strong>${formatLongDate(state.fechaSeleccionada.fecha)}</strong>, de <strong>${horario.horaInicio.slice(0, 5)}</strong> a <strong>${horario.horaFin.slice(0, 5)}</strong>.</p>
      <p>Cupos disponibles: <strong>${horario.capacidadMax - horario.citasActuales}/${horario.capacidadMax}</strong>.</p>
      <p>¿Deseas continuar?</p>
    `,
    actions: [
      { text: 'Cancelar', variant: 'secondary' },
      { text: 'Confirmar', onClick: () => reservarCita(horaInicio) }
    ]
  });
}

async function reservarCita(idHorario) {
  if (state.citaRegistrada) return;

  state.citaRegistrada = true;
  if (horariosGrid) {
    horariosGrid.querySelectorAll('button').forEach((button) => button.disabled = true);
  }

  const esReprogramacion = Boolean(state.reprogramandoCita);

  try {
    let url, method;
    
    if (esReprogramacion) {
      url = `${API_BASE}/api/citas/${state.reprogramandoCita.idCita}/reprogramar?fechaCita=${state.fechaSeleccionada.fecha}&horaInicio=${idHorario}`;
      method = 'PUT';
    } else {
      url = `${API_BASE}/api/citas/reservar?idTramite=${state.tramite.idTramite}&fechaCita=${state.fechaSeleccionada.fecha}&horaInicio=${idHorario}`;
      method = 'POST';
    }

    console.log(' ===== RESERVANDO CITA =====');
    console.log(' URL:', url);
    console.log(' Método:', method);
    console.log(' idTramite:', state.tramite.idTramite);
    console.log(' fechaCita:', state.fechaSeleccionada.fecha);
    console.log(' horaInicio:', idHorario);

    const cita = await request(url, { method: method });

    console.log(' Cita registrada:', cita);

    const horario = cita.horario || state.horarioSeleccionado || {};
    showToast(esReprogramacion ? 'Cita reprogramada correctamente.' : 'Cita registrada correctamente.');
    showModal({
      title: esReprogramacion ? 'Su cita ha sido reprogramada' : 'Su cita ha sido registrada',
      body: `
        <p>Su cita para el <strong>${formatLongDate(cita.fechaCita || state.fechaSeleccionada.fecha)}</strong> a horas <strong>${formatHour(cita.horaCita || horario.horaInicio)}</strong> ${esReprogramacion ? 'ha sido reprogramada correctamente' : 'ha sido registrada correctamente'}.</p>
        <p>El número de ticket es <strong>${cita.ticketDigital || cita.numTicket || '-'}</strong>.</p>
        <p>Sírvase presentarse puntualmente en el horario establecido.</p>
      `,
      actions: [
        {
          text: 'Ver mis trámites',
          onClick: () => {
            resetTramiteFlow();
            cargarMisTramites();
          }
        },
        {
          text: 'Inicio',
          variant: 'secondary',
          onClick: () => {
            resetTramiteFlow();
            if (viewDashboard) showView(viewDashboard);
          }
        }
      ]
    });
  } catch (error) {
    console.error('❌ Error al reservar cita:', error);
    state.citaRegistrada = false;
    if (horariosGrid) {
      horariosGrid.querySelectorAll('button').forEach((button) => button.disabled = false);
    }
    showToast(error.message, true);
    showModal({
      title: esReprogramacion ? 'No se pudo reprogramar la cita' : 'No se pudo registrar la cita',
      icon: '×',
      iconType: 'error',
      body: `<p>${error.message}</p>`,
      actions: [{ text: 'Aceptar' }]
    });
  }
}


async function crearTramite() {
  const tipoTramiteSelect = $('#tipoTramite');
  const idTipo = tipoTramiteSelect ? Number(tipoTramiteSelect.value) : 1;

  console.log(' state.ciudadano:', state.ciudadano);
  console.log(' state.ciudadano.idUsuario:', state.ciudadano?.idUsuario);
  console.log(' state.ciudadanoPrevalidado:', state.ciudadanoPrevalidado);

  try {
    const citaActiva = await obtenerCitaActiva();
    if (citaActiva) {
      renderCitaActivaModal(citaActiva);
      return;
    }
  } catch (error) {
    showToast(error.message, true);
    return;
  }

  let idUsuario = state.ciudadano?.idUsuario
    || state.ciudadano?.id
    || state.ciudadano?.idPersona
    || state.ciudadanoPrevalidado?.idUsuario
    || state.ciudadanoPrevalidado?.id
    || state.ciudadanoPrevalidado?.idPersona;

  console.log(' idUsuario extraído:', idUsuario);
  console.log(' idTipo:', idTipo);

  if (!idUsuario) {
    console.error(' NO SE ENCONTRÓ idUsuario');
    console.log(' Contenido completo de state.ciudadano:', JSON.stringify(state.ciudadano, null, 2));
    console.log(' Contenido completo de state.ciudadanoPrevalidado:', JSON.stringify(state.ciudadanoPrevalidado, null, 2));
    showToast('Error: No se pudo obtener el ID del ciudadano.', true);
    return;
  }

  const body = {
    ciudadano: { idUsuario: idUsuario },
    tipoTramite: { idTipo }
  };

  console.log(' Body a enviar:', JSON.stringify(body, null, 2));

  try {
    const tramite = await request(`${API_BASE}/api/tramites`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body)
    });

    console.log(' Trámite creado:', tramite);

    state.tramite = tramite;
    state.citaRegistrada = false;

    if (tramiteResumen) {
      tramiteResumen.innerHTML = `
        <strong>${getTipoTramiteTexto(tramite)}</strong>
        <span>Código de trámite: ${tramite.codigoTramite || '-'} · Fecha de solicitud: ${formatDate(tramite.fechaSolicitud)}</span>
      `;
    }

    showToast('Trámite iniciado correctamente.');
    showModal({
      title: 'Trámite iniciado',
      body: `
        <p>Se ha iniciado el trámite con código <strong>${tramite.codigoTramite || '-'}</strong>.</p>
        <p>Fecha de solicitud: <strong>${formatDate(tramite.fechaSolicitud)}</strong>.</p>
        <p>Presione continuar para seleccionar la fecha disponible.</p>
      `,
      actions: [
        {
          text: 'Continuar',
          onClick: async () => {
            if (viewFechaCita) showView(viewFechaCita);
            await cargarFechasDisponibles();
          }
        }
      ]
    });
  } catch (error) {
    console.error(' Error al crear trámite:', error);
    showToast(error.message, true);
    showModal({
      title: 'No se pudo iniciar el trámite',
      icon: '×',
      iconType: 'error',
      body: `<p>${error.message}</p>`,
      actions: [{ text: 'Aceptar' }]
    });
  }
}

function renderCameraModal() {
  showModal({
    title: 'Validación Facial',
    icon: '●',
    iconType: 'warning',
    body: `
      <p>Coloca tu rostro al centro de la cámara y presiona <strong>Capturar rostro</strong>.</p>
      <div id="modalCameraArea" class="camera-box modal-camera-box">
        <video id="modalCameraVideo" autoplay playsinline muted></video>
        <canvas id="modalCameraCanvas" class="hidden"></canvas>
      </div>
      <div id="modalBiofacialLoading" class="biofacial-loading hidden">
        <div class="loading-spinner" aria-hidden="true"></div>
        <strong>Validando identidad...</strong>
        <span>Comparando la captura facial con el DNI ingresado.</span>
      </div>
    `,
    actions: [
      { text: 'Cancelar', variant: 'secondary', onClick: () => stopCamera() },
      { text: 'Capturar rostro', close: false, onClick: () => capturarRostro() }
    ]
  });
}

async function activarCamaraBiofacial() {
  if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
    showModal({
      title: 'Cámara no disponible',
      icon: '×',
      iconType: 'error',
      body: '<p>Tu navegador no permite acceder a la cámara. Prueba desde Chrome, Edge o un navegador compatible en localhost.</p>',
      actions: [{ text: 'Aceptar' }]
    });
    return;
  }

  try {
    stopCamera();
    state.imagenBiofacial = null;
    renderCameraModal();

    const video = $('#modalCameraVideo');
    const captureButton = Array.from(modalActions?.querySelectorAll('button') || [])
      .find((button) => button.textContent === 'Capturar rostro');
    if (captureButton) captureButton.disabled = true;

    if (biofacialStatus) {
      biofacialStatus.textContent = '';
      biofacialStatus.classList.remove('ready');
    }

    state.cameraStream = await navigator.mediaDevices.getUserMedia({
      video: { facingMode: 'user', width: { ideal: 720 }, height: { ideal: 720 } },
      audio: false
    });

    if (!video) throw new Error('No se pudo preparar la vista de cámara.');
    video.srcObject = state.cameraStream;
    await video.play();

    if (captureButton) captureButton.disabled = false;
    if (biofacialStatus) {
      biofacialStatus.textContent = '';
      biofacialStatus.classList.remove('ready');
    }
  } catch (error) {
    stopCamera();
    showToast('No se pudo acceder a la cámara.', true);
    showModal({
      title: 'Permiso de cámara requerido',
      icon: '×',
      iconType: 'error',
      body: '<p>Autoriza el acceso a la cámara para continuar con la validación biofacial.</p>',
      actions: [{ text: 'Aceptar' }]
    });
  }
}

async function capturarRostro() {
  const video = $('#modalCameraVideo');
  const canvas = $('#modalCameraCanvas');

  if (!state.cameraStream || !video || !canvas || !video.videoWidth) {
    showToast('Primero activa la cámara.', true);
    return;
  }

  canvas.width = video.videoWidth;
  canvas.height = video.videoHeight;
  const context = canvas.getContext('2d');
  context.drawImage(video, 0, 0, canvas.width, canvas.height);

  state.imagenBiofacial = canvas.toDataURL('image/jpeg', 0.88);
  stopCamera();

  const cameraArea = $('#modalCameraArea');
  const loadingBox = $('#modalBiofacialLoading');
  if (cameraArea) cameraArea.classList.add('hidden');
  if (loadingBox) loadingBox.classList.remove('hidden');

  if (modalTitle) modalTitle.textContent = 'Validando identidad';
  if (modalIcon) {
    modalIcon.textContent = '…';
    modalIcon.className = 'modal-icon loading';
  }
  if (modalActions) modalActions.innerHTML = '';

  if (biofacialStatus) {
    biofacialStatus.textContent = '';
    biofacialStatus.classList.add('ready');
  }

  showToast('Rostro capturado. Validando identidad...');
  await new Promise((resolve) => setTimeout(resolve, 1200));
  await validarBiofacial();
}

async function validarBiofacial() {
  if (!state.imagenBiofacial) {
    showToast('Primero captura tu rostro.', true);
    return;
  }

  try {
    const url = `${API_BASE}/api/auth/biofacial/verificar?dni=${encodeURIComponent(state.dniPrevalidado)}`;
    console.log(' Enviando a:', url);

    const response = await fetch(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' }
    });

    console.log(' Status:', response.status);

    if (!response.ok) {
      throw new Error(`HTTP ${response.status}: ${response.statusText}`);
    }

    const text = await response.text();
    console.log(' Texto crudo:', text);

    if (!text) {
      throw new Error('Respuesta vacía del servidor');
    }

    const resultado = JSON.parse(text);
    console.log(' JSON parseado:', resultado);

    if (!resultado.aprobado) {
      showToast(resultado.mensaje || 'La validación biofacial no fue aprobada.', true);
      showModal({
        title: 'Validación no aprobada',
        icon: '×',
        iconType: 'error',
        body: `<p>${resultado.mensaje || 'El rostro capturado no corresponde al titular del DNI.'}</p>`,
        actions: [
          { text: 'Cambiar DNI', variant: 'secondary', onClick: resetSession },
          { text: 'Intentar nuevamente', onClick: () => activarCamaraBiofacial() }
        ]
      });
      return;
    }

    state.ciudadano = resultado.ciudadano || state.ciudadanoPrevalidado;

    console.log(' state.ciudadano recibido:', state.ciudadano);

    if (state.ciudadano && !state.ciudadano.idUsuario) {
      state.ciudadano.idUsuario = state.ciudadano.idPersona
        || state.ciudadano.id
        || state.ciudadanoPrevalidado?.idUsuario;
      console.log(' idUsuario asignado:', state.ciudadano.idUsuario);
    }

    console.log(' state.ciudadano FINAL con idUsuario:', state.ciudadano);
    console.log(' state.ciudadano.idUsuario:', state.ciudadano?.idUsuario);

    const ciudadanoValidado = JSON.parse(JSON.stringify(state.ciudadano));

    renderCiudadano(state.ciudadano);
    stopCamera();
    closeModal();
    if (viewDashboard) showView(viewDashboard);

    state.ciudadano = ciudadanoValidado;
    console.log(' state.ciudadano RESTAURADO:', state.ciudadano);

    showToast('Identidad validada correctamente.');

  } catch (error) {
    console.error(' Error completo:', error);
    showToast(error.message, true);
    showModal({
      title: 'Error en validación biofacial',
      icon: '×',
      iconType: 'error',
      body: `<p>${error.message}</p>`,
      actions: [
        { text: 'Cambiar DNI', variant: 'secondary', onClick: resetSession },
        { text: 'Intentar nuevamente', onClick: () => activarCamaraBiofacial() }
      ]
    });
  }
}

if (formLogin) {
  formLogin.addEventListener('submit', async (event) => {
    event.preventDefault();
    const dniInput = $('#dni');
    const dni = dniInput ? dniInput.value.trim() : '';

    if (!/^\d{8}$/.test(dni)) {
      showToast('Ingresa un DNI válido de 8 dígitos.', true);
      return;
    }

    if (btnLogin) btnLogin.disabled = true;

    try {
      resetBiofacial();
      const data = await request(`${API_BASE}/api/auth/prevalidar?dni=${encodeURIComponent(dni)}`, { method: 'POST' });
      const ciudadano = data.ciudadano;

      console.log(' Respuesta del servidor (prevalidar):', data);
      console.log(' Ciudadano recibido:', ciudadano);

      if (ciudadano && !ciudadano.idUsuario) {
        ciudadano.idUsuario = ciudadano.idPersona
          || ciudadano.id
          || ciudadano.datosPersonales?.id;
        console.log(' idUsuario asignado:', ciudadano.idUsuario);
      }

      state.ciudadanoPrevalidado = ciudadano;
      state.dniPrevalidado = dni;

      console.log(' state.ciudadanoPrevalidado guardado:', state.ciudadanoPrevalidado);

      resetTramiteFlow();
      renderPrevalidacion(ciudadano);
      mostrarModalInicioBiofacial(ciudadano);
    } catch (error) {
      console.error('❌ Error en prevalidar:', error);
      showToast(error.message, true);
      showModal({
        title: 'No se pudo validar el ciudadano',
        icon: '×',
        iconType: 'error',
        body: `<p>${error.message}</p>`,
        actions: [{ text: 'Aceptar' }]
      });
    } finally {
      if (btnLogin) btnLogin.disabled = false;
    }
  });
}

if (formTramite) {
  formTramite.addEventListener('submit', (event) => {
    event.preventDefault();

    if (!state.ciudadano) {
      showToast('Primero valida tu DNI.', true);
      return;
    }

    const tipoTramiteSelect = $('#tipoTramite');
    const tipo = tipoTramiteSelect?.selectedOptions?.[0]?.textContent || 'Trámite';

    showModal({
      title: 'Confirmar trámite',
      icon: '!',
      iconType: 'warning',
      body: `<p>Se iniciará el trámite de <strong>${tipo}</strong>. ¿Deseas continuar?</p>`,
      actions: [
        { text: 'Cancelar', variant: 'secondary' },
        { text: 'Confirmar', onClick: crearTramite }
      ]
    });
  });
}

if (btnMostrarTramite) {
  btnMostrarTramite.addEventListener('click', async () => {
    if (!state.ciudadano) {
      showToast('Primero valida tu DNI.', true);
      return;
    }

    const puedeContinuar = await validarCitaActivaAntesDeTramite();
    if (!puedeContinuar) return;

    resetTramiteFlow();
    if (viewTramite) showView(viewTramite);
  });
}

async function cargarMisTramites() {
  if (!state.ciudadano) {
    showToast('Primero valida tu DNI.', true);
    return;
  }

  if (viewMisTramites) showView(viewMisTramites);
  if (misTramitesBox) {
    misTramitesBox.innerHTML = '<div class="empty-state">Cargando trámites...</div>';
  }

  try {
    const [tramites, citas] = await Promise.all([
      request(`${API_BASE}/api/tramites/ciudadano/${state.ciudadano.idUsuario}`),
      request(`${API_BASE}/api/citas/ciudadano/${state.ciudadano.idUsuario}`)
    ]);

    state.citasCiudadano = citas;

    if (!tramites.length) {
      if (misTramitesBox) {
        misTramitesBox.innerHTML = '<div class="empty-state">No tienes trámites registrados.</div>';
      }
      return;
    }

    const tramitesOrdenados = [...tramites].sort((a, b) => {
      const fechaA = a.fechaSolicitud ? new Date(a.fechaSolicitud).getTime() : 0;
      const fechaB = b.fechaSolicitud ? new Date(b.fechaSolicitud).getTime() : 0;
      return fechaB - fechaA;
    });

    if (misTramitesBox) {
      misTramitesBox.innerHTML = tramitesOrdenados
        .map((tramite) => renderTramiteItem(tramite, citas.find((item) => item.tramite?.idTramite === tramite.idTramite)))
        .join('');

      //  PROGRAMAR CITA
      misTramitesBox.querySelectorAll('[data-action="programar"]').forEach((button) => {
        button.addEventListener('click', () => 
          iniciarProgramacionTramiteExistente(Number(button.dataset.idTramite))
        );
      });

      //  REPROGRAMAR CITA
      misTramitesBox.querySelectorAll('[data-action="reprogramar"]').forEach((button) => {
        button.addEventListener('click', () => 
          iniciarReprogramacion(Number(button.dataset.idTramite), Number(button.dataset.idCita))
        );
      });

      //  CANCELAR CITA (NUEVO)
      misTramitesBox.querySelectorAll('[data-action="cancelar-cita"]').forEach((button) => {
        button.addEventListener('click', () => 
          confirmarCancelacionCita(Number(button.dataset.idCita))
        );
      });

      //  CANCELAR TRÁMITE
      misTramitesBox.querySelectorAll('[data-action="cancelar-tramite"]').forEach((button) => {
        button.addEventListener('click', () => 
          confirmarCancelacionTramite(Number(button.dataset.idTramite))
        );
      });
    }

    showToast('Trámites cargados correctamente.');
  } catch (error) {
    if (misTramitesBox) {
      misTramitesBox.innerHTML = '<div class="empty-state">No se pudieron cargar tus trámites.</div>';
    }
    showToast(error.message, true);
  }
}



function renderTramiteItem(tramite, cita) {
  console.log('Renderizando trámite:', tramite);
  console.log('Con cita:', cita);
  
  //  COMPARAR CON NÚMEROS
  const tramiteActivo = tramite.estado === 1;
  const tramiteCompletado = tramite.estado === 2;
  const tramiteCancelado = tramite.estado === 3;
  
  //  COMPARAR CON BOOLEANOS
  const citaActiva = cita?.estadoCita === true;
  const citaCancelada = cita?.estadoCita === false;
  
  console.log('Trámite activo:', tramiteActivo, 'Cita activa:', citaActiva);
  
  //  MAPEAR ESTADOS
  const estadoTexto = {
    1: 'ACTIVO',
    2: 'COMPLETADO',
    3: 'CANCELADO'
  }[tramite.estado] || 'DESCONOCIDO';
  
  const estadoCitaTexto = cita 
    ? (cita.estadoCita ? 'CONFIRMADA' : 'CANCELADA')
    : 'SIN CITA';
  
  //  LÓGICA DE PERMISOS
  const puedeProgramar = !cita && tramiteActivo;
  const puedeReprogramar = cita && tramiteActivo && citaActiva;
  const puedeCancelarCita = cita && citaActiva;
  const puedeCancelarTramite = tramiteActivo;
  
  console.log('Puede programar:', puedeProgramar);
  console.log('Puede reprogramar:', puedeReprogramar);
  console.log('Puede cancelar cita:', puedeCancelarCita);
  console.log('Puede cancelar trámite:', puedeCancelarTramite);
  
  //  CONSTRUIR BOTONES
  const acciones = [];
  
  if (puedeProgramar) {
    acciones.push(
      `<button type="button" class="small-btn" data-action="programar" data-id-tramite="${tramite.idTramite}">
         Programar cita
      </button>`
    );
  }
  
  if (puedeReprogramar) {
    acciones.push(
      `<button type="button" class="small-btn" data-action="reprogramar" data-id-tramite="${tramite.idTramite}" data-id-cita="${cita.idCita}">
         Reprogramar cita
      </button>`
    );
  }
  
  if (puedeCancelarCita) {
    acciones.push(
      `<button type="button" class="small-btn warning" data-action="cancelar-cita" data-id-cita="${cita.idCita}">
         Cancelar cita
      </button>`
    );
  }
  
  if (puedeCancelarTramite) {
    acciones.push(
      `<button type="button" class="small-btn danger" data-action="cancelar-tramite" data-id-tramite="${tramite.idTramite}">
         Cancelar trámite
      </button>`
    );
  }
  
  //  CONSTRUIR HTML DE CITA
  let citaHtml = '';
  if (cita) {
    const fechaCita = cita.fechaCita ? new Date(cita.fechaCita).toLocaleDateString('es-PE', { 
      weekday: 'long', 
      year: 'numeric', 
      month: '2-digit', 
      day: '2-digit' 
    }) : 'Fecha no disponible';
    
    const horaCita = cita.horaCita || 'Hora no disponible';
    const numTicket = cita.numTicket || cita.ticketDigital || '-';
    
    citaHtml = `
      <div class="cita-line">
        <strong>Cita:</strong> ${fechaCita} · ${horaCita} · Ticket: ${numTicket}
      </div>
      <div class="badge ${citaCancelada ? 'muted' : 'success'}">${estadoCitaTexto}</div>
    `;
  } else {
    citaHtml = '<div class="cita-line"> Cita pendiente de programación.</div>';
  }
  
  //  RENDER FINAL
  const html = `
    <div class="list-item">
      <strong>${tramite.codigoTramite || 'Trámite sin código'}</strong>
      <span>${tramite.tipoTramite?.nombre || 'Tipo de trámite no disponible'}</span><br>
      <span> Fecha de solicitud: ${formatDate(tramite.fechaSolicitud)}</span>
      <div class="badge ${tramiteCancelado ? 'danger' : tramiteCompletado ? 'success' : 'info'}">${estadoTexto}</div>
      ${citaHtml}
      ${acciones.length ? `<div class="item-actions">${acciones.join('')}</div>` : ''}
    </div>
  `;
  
  console.log('HTML generado:', html);
  return html;
}

//  ===== FUNCIONES DE CANCELACIÓN DE CITA =====

function confirmarCancelacionCita(idCita) {
  showModal({
    title: 'Cancelar cita',
    icon: '!',
    iconType: 'warning',
    body: '<p>Se cancelará tu cita registrada. Podrás programar una nueva posteriormente.</p><p>¿Deseas continuar?</p>',
    actions: [
      { text: 'Volver', variant: 'secondary' },
      { text: 'Cancelar cita', onClick: () => cancelarCita(idCita) }
    ]
  });
}

//  NUEVA FUNCIÓN: Cancelar cita (ejecutar)
async function cancelarCita(idCita) {
  try {
    console.log(' Cancelando cita:', idCita);
    
    await request(`${API_BASE}/api/citas/${idCita}/cancelar`, { method: 'PUT' });
    
    showToast('Cita cancelada correctamente.');
    showModal({
      title: 'Cita cancelada',
      body: '<p>Tu cita fue cancelada correctamente. Puedes programar una nueva desde tus trámites.</p>',
      actions: [{ text: 'Ver mis trámites', onClick: () => cargarMisTramites() }]
    });
  } catch (error) {
    console.error(' Error al cancelar cita:', error);
    showToast(error.message, true);
    showModal({
      title: 'No se pudo cancelar la cita',
      icon: '×',
      iconType: 'error',
      body: `<p>${error.message}</p>`,
      actions: [{ text: 'Aceptar' }]
    });
  }
}

//  ACTUALIZAR: Función confirmarCancelacionTramite
function confirmarCancelacionTramite(idTramite) {
  showModal({
    title: 'Cancelar trámite',
    icon: '!',
    iconType: 'warning',
    body: '<p>El trámite quedará cancelado, pero seguirá visible en tu historial. Si tenía una cita activa, también será cancelada.</p><p>¿Deseas continuar?</p>',
    actions: [
      { text: 'Volver', variant: 'secondary' },
      { text: 'Cancelar trámite', onClick: () => cancelarTramite(idTramite) }
    ]
  });
}


async function iniciarProgramacionTramiteExistente(idTramite) {
  const puedeContinuar = await validarCitaActivaAntesDeTramite();
  if (!puedeContinuar) return;

  state.tramite = { idTramite };
  state.reprogramandoCita = null;
  state.citaRegistrada = false;

  if (tramiteResumen) {
    tramiteResumen.innerHTML = '<strong>Programación de cita</strong><span>Selecciona una fecha disponible para este trámite.</span>';
  }

  if (viewFechaCita) showView(viewFechaCita);
  await cargarFechasDisponibles();
}

async function iniciarReprogramacion(idTramite, idCita) {
  const cita = state.citasCiudadano.find((item) => item.idCita === idCita);
  if (!cita) {
    showToast('No se encontró la cita seleccionada.', true);
    return;
  }

  showModal({
    title: 'Reprogramar cita',
    icon: '!',
    iconType: 'warning',
    body: `
      <p>Tu cita actual está registrada para el <strong>${getCitaFechaTexto(cita)}</strong> a horas <strong>${getCitaHoraTexto(cita)}</strong>.</p>
      <p>Seleccionarás una nueva fecha y horario disponible.</p>
    `,
    actions: [
      { text: 'Cancelar', variant: 'secondary' },
      {
        text: 'Continuar',
        onClick: async () => {
          state.tramite = { idTramite };
          state.reprogramandoCita = cita;
          state.citaRegistrada = false;

          if (tramiteResumen) {
            tramiteResumen.innerHTML = '<strong>Reprogramación de cita</strong><span>Selecciona una nueva fecha disponible.</span>';
          }

          if (viewFechaCita) showView(viewFechaCita);
          await cargarFechasDisponibles();
        }
      }
    ]
  });
}

function confirmarCancelacionTramite(idTramite) {
  showModal({
    title: 'Cancelar trámite',
    icon: '!',
    iconType: 'warning',
    body: '<p>El trámite quedará cancelado, pero seguirá visible en tu historial. Si tenía una cita activa, también será cancelada.</p><p>¿Deseas continuar?</p>',
    actions: [
      { text: 'Volver', variant: 'secondary' },
      { text: 'Cancelar trámite', onClick: () => cancelarTramite(idTramite) }
    ]
  });
}

async function cancelarTramite(idTramite) {
  try {
    await request(`${API_BASE}/api/tramites/${idTramite}/cancelar`, { method: 'PUT' });
    showToast('Trámite cancelado correctamente.');
    showModal({
      title: 'Trámite cancelado',
      body: '<p>El trámite fue cancelado correctamente y seguirá apareciendo en tu historial.</p>',
      actions: [{ text: 'Ver mis trámites', onClick: () => cargarMisTramites() }]
    });
  } catch (error) {
    showToast(error.message, true);
    showModal({
      title: 'No se pudo cancelar el trámite',
      icon: '×',
      iconType: 'error',
      body: `<p>${error.message}</p>`,
      actions: [{ text: 'Aceptar' }]
    });
  }
}

//  FUNCIÓN: Ejecutar cancelación de cita
async function cancelarCita(idCita) {
  try {
    console.log(' Cancelando cita:', idCita);
    
    await request(`${API_BASE}/api/citas/${idCita}/cancelar`, { method: 'PUT' });
    
    showToast('Cita cancelada correctamente.');
    showModal({
      title: 'Cita cancelada',
      body: '<p>Tu cita fue cancelada correctamente. Puedes programar una nueva desde tus trámites.</p>',
      actions: [{ text: 'Ver mis trámites', onClick: () => cargarMisTramites() }]
    });
  } catch (error) {
    console.error('❌ Error al cancelar cita:', error);
    showToast(error.message, true);
    showModal({
      title: 'No se pudo cancelar la cita',
      icon: '×',
      iconType: 'error',
      body: `<p>${error.message}</p>`,
      actions: [{ text: 'Aceptar' }]
    });
  }
}

// Event Listeners
if (btnActivarCamara) btnActivarCamara.addEventListener('click', activarCamaraBiofacial);
if (btnCapturarRostro) btnCapturarRostro.addEventListener('click', capturarRostro);
if (btnValidarBiofacial) btnValidarBiofacial.addEventListener('click', validarBiofacial);

if (btnVolverDesdeBiofacial) {
  btnVolverDesdeBiofacial.addEventListener('click', () => {
    showModal({
      title: 'Cambiar DNI',
      icon: '!',
      iconType: 'warning',
      body: '<p>Se cancelará la validación biofacial actual para ingresar otro DNI.</p>',
      actions: [
        { text: 'Cancelar', variant: 'secondary' },
        { text: 'Continuar', onClick: resetSession }
      ]
    });
  });
}

if (btnMisTramites) {
  btnMisTramites.addEventListener('click', cargarMisTramites);
}

if (btnCambiarCiudadano) {
  btnCambiarCiudadano.addEventListener('click', () => {
    showModal({
      title: 'Salir',
      icon: '!',
      iconType: 'warning',
      body: '<p>Se cerrará tu sesión actual y volverás a la pantalla de ingreso.</p>',
      actions: [
        { text: 'No, volver', variant: 'secondary' },
        { text: 'Salir', onClick: resetSession }
      ]
    });
  });
}

if (btnVolverDesdeTramite) btnVolverDesdeTramite.addEventListener('click', () => { if (viewDashboard) showView(viewDashboard); });
if (btnVolverDesdeFecha) btnVolverDesdeFecha.addEventListener('click', () => { if (viewTramite) showView(viewTramite); });
if (btnVolverDesdeHorarios) btnVolverDesdeHorarios.addEventListener('click', () => { if (viewFechaCita) showView(viewFechaCita); });
if (btnVolverDesdeMisTramites) btnVolverDesdeMisTramites.addEventListener('click', () => { if (viewDashboard) showView(viewDashboard); });

if (modalOverlay) {
  modalOverlay.addEventListener('click', (event) => {
    if (event.target === modalOverlay) closeModal();
  });
}

document.addEventListener('keydown', (event) => {
  if (event.key === 'Escape' && modalOverlay && !modalOverlay.classList.contains('hidden')) closeModal();
});

document.addEventListener('DOMContentLoaded', () => {
  localStorage.removeItem('reniecCiudadano');
  sessionStorage.removeItem('reniecCiudadano');
  resetSession();
});
