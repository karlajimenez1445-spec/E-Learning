"use strict";

/* ==========================================
   JJM E-LEARNING
   GESTION DE CONTENIDO DEL INSTRUCTOR
   PUBLICACION Y EDICION DE LECCIONES
   SOPORTE MP4 Y PDF
========================================== */

document.addEventListener("DOMContentLoaded", () => {

    // ======================================
    // 1. CONFIGURACION GENERAL
    // ======================================

    const MAX_VIDEO_BYTES = 500 * 1024 * 1024;
    const MAX_DOCUMENTO_BYTES = 50 * 1024 * 1024;

    const MAX_TITULO = 200;
    const MAX_CONTENIDO = 10000;
    const MAX_ORDEN = 2147483647;

    const idCurso = document.body.dataset.cursoId;

    const csrfToken = document.querySelector(
        'meta[name="_csrf"]'
    )?.content;

    const csrfHeader = document.querySelector(
        'meta[name="_csrf_header"]'
    )?.content;

    const obtener = id => document.getElementById(id);

    const gestionMensaje = obtener("gestionMensaje");

    const botonesNuevaLeccion = document.querySelectorAll(
        ".btn-nueva-leccion"
    );

    const botonesEditarLeccion = document.querySelectorAll(
        ".btn-editar-leccion"
    );


    // ======================================
    // 2. ELEMENTOS DE PUBLICACION
    // ======================================

    const publicacion = {

        modo: "publicacion",

        modal: obtener("modalLeccion"),
        formulario: obtener("formNuevaLeccion"),

        cerrar: obtener("btnCerrarModal"),
        cancelar: obtener("btnCancelarLeccion"),
        guardar: obtener("btnPublicarLeccion"),

        idModulo: obtener("idModuloSeleccionado"),
        nombreModulo: obtener("nombreModuloSeleccionado"),

        titulo: obtener("tituloLeccion"),
        contenido: obtener("contenidoLeccion"),
        orden: obtener("ordenLeccion"),

        video: obtener("videoLeccion"),
        zonaVideo: obtener("zonaVideo"),
        informacionVideo: obtener("informacionVideo"),

        documento: obtener("documentoLeccion"),
        zonaDocumento: obtener("zonaDocumento"),
        informacionDocumento: obtener("informacionDocumento"),

        quitarDocumento: obtener("btnQuitarDocumento"),

        progreso: obtener("contenedorProgreso"),
        barra: obtener("barraProgreso"),
        porcentaje: obtener("porcentajeCarga"),
        estado: obtener("estadoCarga"),

        mensaje: obtener("mensajeFormulario")

    };


    // ======================================
    // 3. ELEMENTOS DE EDICION
    // ======================================

    const edicion = {

        modo: "edicion",

        modal: obtener("modalEditarLeccion"),
        formulario: obtener("formEditarLeccion"),

        cerrar: obtener("btnCerrarModalEdicion"),
        cancelar: obtener("btnCancelarEdicion"),
        guardar: obtener("btnGuardarEdicion"),

        idModulo: obtener("idModuloEdicion"),
        idUnidad: obtener("idUnidadEdicion"),

        nombreModulo: obtener("nombreModuloEdicion"),

        titulo: obtener("tituloLeccionEdicion"),
        contenido: obtener("contenidoLeccionEdicion"),
        orden: obtener("ordenLeccionEdicion"),

        campos: obtener("camposEdicion"),
        cargandoLeccion: obtener("cargandoLeccionEdicion"),

        video: obtener("videoLeccionEdicion"),
        zonaVideo: obtener("zonaVideoEdicion"),
        informacionVideo: obtener("informacionVideoEdicion"),
        quitarVideo: obtener("btnQuitarVideoEdicion"),

        videoActual: obtener("videoActualEdicion"),
        sinVideoActual: obtener("sinVideoActualEdicion"),

        documento: obtener("documentoLeccionEdicion"),
        zonaDocumento: obtener("zonaDocumentoEdicion"),

        informacionDocumento: obtener(
            "informacionDocumentoEdicion"
        ),

        quitarDocumento: obtener(
            "btnQuitarDocumentoEdicion"
        ),

        documentoActual: obtener(
            "documentoActualEdicion"
        ),

        sinDocumentoActual: obtener(
            "sinDocumentoActualEdicion"
        ),

        opcionEliminarDocumento: obtener(
            "opcionEliminarDocumentoEdicion"
        ),

        eliminarDocumento: obtener(
            "eliminarDocumentoEdicion"
        ),

        avisoEliminarDocumento: obtener(
            "avisoEliminarDocumentoEdicion"
        ),

        progreso: obtener("contenedorProgresoEdicion"),
        barra: obtener("barraProgresoEdicion"),
        porcentaje: obtener("porcentajeCargaEdicion"),
        estado: obtener("estadoCargaEdicion"),

        mensaje: obtener("mensajeFormularioEdicion")

    };


    // ======================================
    // 4. VERIFICAR ELEMENTOS HTML
    // ======================================

    function verificarElementos(configuracion) {

        const faltantes = Object.entries(configuracion)
            .filter(([nombre, elemento]) => {

                return nombre !== "modo" && !elemento;

            })
            .map(([nombre]) => nombre);

        if (faltantes.length > 0) {

            console.error(
                "Elementos faltantes del formulario:",
                configuracion.modo,
                faltantes
            );

            return false;
        }

        return true;
    }

    const publicacionDisponible =
        verificarElementos(publicacion);

    const edicionDisponible =
        verificarElementos(edicion);

    if (!gestionMensaje) {

        console.error(
            "No se encontró gestionMensaje."
        );

        return;
    }


    // ======================================
    // 5. ESTADO GENERAL
    // ======================================

    let cargando = false;

    let requiereRecarga = false;

    let formularioActivo = null;

    let botonOrigen = null;

    let overflowAnterior = "";

    let consultaEdicion = null;

    let numeroConsulta = 0;

    let datosEdicionCargados = false;

    let existeVideoActual = false;

    let existeDocumentoActual = false;

    const claveMensaje =
        `jjm-publicacion-curso-${idCurso}`;

    const botonesOriginales = new Map();


    // ======================================
    // 6. VALIDAR IDENTIFICADORES
    // ======================================

    function identificadorValido(valor) {

        return /^[1-9]\d*$/.test(
            String(valor ?? "")
        );
    }

    function ordenValido(valor) {

        const orden = Number(valor);

        return Number.isInteger(orden) &&
            orden >= 1 &&
            orden <= MAX_ORDEN;
    }


    // ======================================
    // 7. MENSAJES DEL SISTEMA
    // ======================================

    function mostrarMensaje(
        elemento,
        mensaje,
        tipo = "error"
    ) {

        elemento.textContent = mensaje;

        elemento.classList.remove(
            "error",
            "success",
            "exito",
            "info",
            "warning"
        );

        elemento.classList.add(tipo);

        elemento.hidden = false;
    }

    function limpiarMensaje(elemento) {

        elemento.textContent = "";

        elemento.hidden = true;

        elemento.classList.remove(
            "error",
            "success",
            "exito",
            "info",
            "warning"
        );
    }

    function mostrarMensajeGeneral(
        mensaje,
        tipo = "success"
    ) {

        mostrarMensaje(
            gestionMensaje,
            mensaje,
            tipo
        );
    }

    function mostrarMensajeFormulario(
        configuracion,
        mensaje,
        tipo = "error"
    ) {

        mostrarMensaje(
            configuracion.mensaje,
            mensaje,
            tipo
        );
    }


    // ======================================
    // 8. FORMATEAR TAMANO
    // ======================================

    function formatearTamano(bytes) {

        if (bytes < 1024) {

            return `${bytes} B`;
        }

        if (bytes < 1024 * 1024) {

            return `${(bytes / 1024).toFixed(2)} KiB`;
        }

        return `${
            (bytes / (1024 * 1024)).toFixed(2)
        } MiB`;
    }


    // ======================================
    // 9. VALIDAR ARCHIVOS MP4
    // ======================================

    function obtenerErrorVideo(
        archivo,
        obligatorio = false
    ) {

        if (!archivo) {

            return obligatorio
                ? "Selecciona un video educativo."
                : null;
        }

        if (archivo.size === 0) {

            return "El video seleccionado está vacío.";
        }

        if (!archivo.name.toLowerCase().endsWith(".mp4")) {

            return "Solamente se permiten videos MP4.";
        }

        if (archivo.size > MAX_VIDEO_BYTES) {

            return "El video supera el límite de 500 MiB.";
        }

        return null;
    }


    // ======================================
    // 10. VALIDAR ARCHIVOS PDF
    // ======================================

    function obtenerErrorDocumento(archivo) {

        if (!archivo) {

            return null;
        }

        if (archivo.size === 0) {

            return "El documento seleccionado está vacío.";
        }

        if (!archivo.name.toLowerCase().endsWith(".pdf")) {

            return "Solamente se permiten documentos PDF.";
        }

        if (archivo.size > MAX_DOCUMENTO_BYTES) {

            return "El documento supera el límite de 50 MiB.";
        }

        return null;
    }


    // ======================================
    // 11. LIMPIAR ARCHIVOS SELECCIONADOS
    // ======================================

    function limpiarArchivo(
        configuracion,
        tipo
    ) {

        const esVideo = tipo === "video";

        const input = esVideo
            ? configuracion.video
            : configuracion.documento;

        const informacion = esVideo
            ? configuracion.informacionVideo
            : configuracion.informacionDocumento;

        const zona = esVideo
            ? configuracion.zonaVideo
            : configuracion.zonaDocumento;

        const botonQuitar = esVideo
            ? configuracion.quitarVideo
            : configuracion.quitarDocumento;

        input.value = "";

        input.setCustomValidity("");

        informacion.textContent = "";

        informacion.hidden = true;

        informacion.classList.remove("error");

        zona.classList.remove("drag-over");

        if (botonQuitar) {

            botonQuitar.hidden = true;

            botonQuitar.disabled = true;
        }
    }


    // ======================================
    // 12. MOSTRAR ARCHIVOS SELECCIONADOS
    // ======================================

    function procesarArchivo(
        configuracion,
        tipo
    ) {

        if (
            cargando ||
            requiereRecarga ||
            formularioActivo !== configuracion
        ) {

            return;
        }

        const esVideo = tipo === "video";

        const input = esVideo
            ? configuracion.video
            : configuracion.documento;

        const informacion = esVideo
            ? configuracion.informacionVideo
            : configuracion.informacionDocumento;

        const botonQuitar = esVideo
            ? configuracion.quitarVideo
            : configuracion.quitarDocumento;

        const archivo = input.files[0];

        limpiarMensaje(configuracion.mensaje);

        input.setCustomValidity("");

        informacion.classList.remove("error");

        if (!archivo) {

            limpiarArchivo(configuracion, tipo);

            actualizarBotonGuardar(configuracion);

            return;
        }

        const error = esVideo
            ? obtenerErrorVideo(archivo)
            : obtenerErrorDocumento(archivo);

        if (error) {

            input.setCustomValidity(error);

            informacion.textContent = error;

            informacion.classList.add("error");

            informacion.hidden = false;

            if (botonQuitar) {

                botonQuitar.hidden = false;

                botonQuitar.disabled = false;
            }

            mostrarMensajeFormulario(
                configuracion,
                error
            );

            actualizarBotonGuardar(configuracion);

            return;
        }

        informacion.textContent =
            `${archivo.name} — ` +
            `${formatearTamano(archivo.size)}`;

        informacion.hidden = false;

        if (botonQuitar) {

            botonQuitar.hidden = false;

            botonQuitar.disabled = false;
        }

        if (
            configuracion === edicion &&
            tipo === "documento"
        ) {

            edicion.eliminarDocumento.checked = false;

            actualizarOpcionesDocumento();
        }

        actualizarBotonGuardar(configuracion);
    }


    // ======================================
    // 13. CONFIGURAR ARRASTRAR Y SOLTAR
    // ======================================

    function configurarZonaCarga(
        configuracion,
        tipo
    ) {

        const esVideo = tipo === "video";

        const zona = esVideo
            ? configuracion.zonaVideo
            : configuracion.zonaDocumento;

        const input = esVideo
            ? configuracion.video
            : configuracion.documento;

        function puedeRecibirArchivo() {

            return !cargando &&
                !requiereRecarga &&
                !input.matches(":disabled") &&
                formularioActivo === configuracion;
        }

        ["dragenter", "dragover"].forEach(evento => {

            zona.addEventListener(evento, e => {

                e.preventDefault();

                if (e.dataTransfer) {

                    e.dataTransfer.dropEffect =
                        puedeRecibirArchivo()
                            ? "copy"
                            : "none";
                }

                if (puedeRecibirArchivo()) {

                    zona.classList.add("drag-over");
                }
            });
        });

        zona.addEventListener("dragleave", e => {

            if (!zona.contains(e.relatedTarget)) {

                zona.classList.remove("drag-over");
            }
        });

        zona.addEventListener("drop", e => {

            e.preventDefault();

            zona.classList.remove("drag-over");

            if (!puedeRecibirArchivo()) {

                return;
            }

            const archivos = e.dataTransfer?.files;

            if (!archivos || archivos.length !== 1) {

                mostrarMensajeFormulario(
                    configuracion,
                    "Selecciona solamente un archivo."
                );

                return;
            }

            try {

                const transferencia = new DataTransfer();

                transferencia.items.add(archivos[0]);

                input.files = transferencia.files;

                procesarArchivo(
                    configuracion,
                    tipo
                );

            } catch (error) {

                mostrarMensajeFormulario(
                    configuracion,
                    "Utiliza el botón de selección " +
                    "para agregar el archivo."
                );
            }
        });
    }


    // ======================================
    // 14. BARRAS DE PROGRESO
    // ======================================

    function reiniciarProgreso(configuracion) {

        configuracion.progreso.hidden = true;

        configuracion.barra.max = 100;

        configuracion.barra.value = 0;

        configuracion.porcentaje.textContent = "0%";

        configuracion.estado.textContent =
            "Preparando información...";
    }

    function actualizarProgreso(
        configuracion,
        porcentaje,
        mensaje
    ) {

        const valor = Math.min(
            100,
            Math.max(0, Math.round(porcentaje))
        );

        configuracion.progreso.hidden = false;

        configuracion.barra.max = 100;

        configuracion.barra.value = valor;

        configuracion.porcentaje.textContent =
            `${valor}%`;

        configuracion.estado.textContent =
            mensaje || "Enviando información...";
    }


    // ======================================
    // 15. VALIDAR FORMULARIO COMPLETO
    // ======================================

    function obtenerErrorFormulario(configuracion) {

        if (!identificadorValido(idCurso)) {

            return "El curso no es válido.";
        }

        if (!identificadorValido(
            configuracion.idModulo.value
        )) {

            return "El módulo no es válido.";
        }

        const esEdicion = configuracion === edicion;

        if (esEdicion) {

            if (!datosEdicionCargados) {

                return "Los datos de la lección no están disponibles.";
            }

            if (!identificadorValido(
                edicion.idUnidad.value
            )) {

                return "La lección no es válida.";
            }
        }

        const titulo =
            configuracion.titulo.value.trim();

        const contenido =
            configuracion.contenido.value.trim();

        if (!titulo) {

            return "Escribe el título de la lección.";
        }

        if (titulo.length > MAX_TITULO) {

            return "El título no puede superar los 200 caracteres.";
        }

        if (contenido.length > MAX_CONTENIDO) {

            return "El contenido no puede superar los 10,000 caracteres.";
        }

        if (!ordenValido(configuracion.orden.value)) {

            return "El orden debe ser un número entero positivo.";
        }

        const video = configuracion.video.files[0];

        const documento =
            configuracion.documento.files[0];

        const videoObligatorio =
            !esEdicion || !existeVideoActual;

        const errorVideo = obtenerErrorVideo(
            video,
            videoObligatorio
        );

        if (errorVideo) {

            return errorVideo;
        }

        const errorDocumento =
            obtenerErrorDocumento(documento);

        if (errorDocumento) {

            return errorDocumento;
        }

        if (
            esEdicion &&
            edicion.eliminarDocumento.checked &&
            documento
        ) {

            return "No puedes retirar y reemplazar el PDF al mismo tiempo.";
        }

        if (!csrfToken || !csrfHeader) {

            return "No se encontró el token de seguridad. Actualiza la página.";
        }

        return null;
    }


    // ======================================
    // 16. HABILITAR BOTONES
    // ======================================

    function actualizarBotonGuardar(configuracion) {

        configuracion.guardar.disabled =

            cargando ||

            requiereRecarga ||

            formularioActivo !== configuracion ||

            Boolean(
                obtenerErrorFormulario(configuracion)
            );
    }


    // ======================================
    // 17. RESTABLECER FORMULARIOS
    // ======================================

    function reiniciarFormulario(configuracion) {

        configuracion.formulario.reset();

        configuracion.idModulo.value = "";

        configuracion.nombreModulo.value = "";

        configuracion.titulo.disabled = false;

        configuracion.contenido.disabled = false;

        configuracion.orden.disabled = false;

        configuracion.video.disabled = false;

        configuracion.documento.disabled = false;

        configuracion.cerrar.disabled = false;

        configuracion.cancelar.disabled = false;

        configuracion.guardar.disabled = true;

        configuracion.formulario.setAttribute(
            "aria-busy",
            "false"
        );

        configuracion.guardar.innerHTML =
            botonesOriginales.get(configuracion);

        limpiarArchivo(configuracion, "video");

        limpiarArchivo(configuracion, "documento");

        limpiarMensaje(configuracion.mensaje);

        reiniciarProgreso(configuracion);

        if (configuracion === edicion) {

            datosEdicionCargados = false;

            existeVideoActual = false;

            existeDocumentoActual = false;

            edicion.idUnidad.value = "";

            edicion.campos.disabled = true;

            edicion.cargandoLeccion.hidden = true;

            edicion.videoActual.hidden = true;

            edicion.sinVideoActual.hidden = true;

            edicion.documentoActual.hidden = true;

            edicion.sinDocumentoActual.hidden = true;

            edicion.opcionEliminarDocumento.hidden = true;

            edicion.avisoEliminarDocumento.hidden = true;

            edicion.eliminarDocumento.checked = false;

            edicion.eliminarDocumento.disabled = true;

            edicion.video.required = false;
        }
    }


    // ======================================
    // 18. ABRIR MODALES
    // ======================================

    function puedeAbrirModal() {

        if (cargando || formularioActivo) {

            return false;
        }

        if (requiereRecarga) {

            mostrarMensajeGeneral(
                "Actualiza la página y verifica las " +
                "lecciones antes de continuar.",
                "error"
            );

            return false;
        }

        if (!identificadorValido(idCurso)) {

            mostrarMensajeGeneral(
                "No se pudo identificar el curso.",
                "error"
            );

            return false;
        }

        return true;
    }

    function mostrarModal(
        configuracion,
        boton
    ) {

        formularioActivo = configuracion;

        botonOrigen = boton;

        overflowAnterior =
            document.body.style.overflow;

        configuracion.modal.showModal();

        document.body.style.overflow = "hidden";

        const cuerpoModal =
            configuracion.modal.querySelector(
                ".gestion-modal-body"
            );

        if (cuerpoModal) {

            cuerpoModal.scrollTop = 0;
        }
    }


    // ======================================
    // 19. ABRIR NUEVA LECCION
    // ======================================

    function abrirNuevaLeccion(boton) {

        if (!puedeAbrirModal()) {

            return;
        }

        const idModulo = boton.dataset.moduloId;

        const nombreModulo =
            boton.dataset.moduloNombre;

        const siguienteOrden =
            boton.dataset.siguienteOrden;

        if (
            !identificadorValido(idModulo) ||
            !ordenValido(siguienteOrden)
        ) {

            mostrarMensajeGeneral(
                "No se pudo identificar el módulo " +
                "o su siguiente posición.",
                "error"
            );

            return;
        }

        reiniciarFormulario(publicacion);

        publicacion.idModulo.value = idModulo;

        publicacion.nombreModulo.value =
            nombreModulo || "Módulo seleccionado";

        publicacion.orden.value = siguienteOrden;

        mostrarModal(publicacion, boton);

        publicacion.titulo.focus();

        actualizarBotonGuardar(publicacion);
    }


    // ======================================
    // 20. CONSTRUIR RUTAS DEL CONTROLADOR
    // ======================================

    function rutaModulo(idModulo) {

        return `/instructor/contenido/cursos/` +

            `${encodeURIComponent(idCurso)}/modulos/` +

            `${encodeURIComponent(idModulo)}`;
    }

    function rutaUnidad(idModulo, idUnidad) {

        return rutaModulo(idModulo) +

            `/unidades/${encodeURIComponent(idUnidad)}`;
    }


    // ======================================
    // 21. DETECTAR SESION EXPIRADA
    // ======================================

    function esRutaLogin(url) {

        if (!url) {

            return false;
        }

        try {

            const ruta = new URL(
                url,
                window.location.origin
            ).pathname;

            return ruta === "/login" ||
                ruta.endsWith("/login");

        } catch (error) {

            return false;
        }
    }


    // ======================================
    // 22. MENSAJES DE ERROR DEL SERVIDOR
    // ======================================

    function obtenerMensajeServidor(
        codigo,
        respuesta
    ) {

        switch (codigo) {

            case 400:

                return respuesta?.mensaje ||
                    "Verifica la información y los archivos.";

            case 401:

                return "Tu sesión ha expirado. Inicia sesión nuevamente.";

            case 403:

                return "No tienes permiso para gestionar este contenido.";

            case 404:

                return "No se encontró el curso, módulo o lección.";

            case 409:

                return respuesta?.mensaje ||
                    "Existe un conflicto con el orden de la lección.";

            case 413:

                return "Los archivos superan el tamaño permitido.";

            case 415:

                return respuesta?.mensaje ||
                    "El formato del archivo no es compatible.";

            case 422:

                return respuesta?.mensaje ||
                    "No fue posible validar los archivos.";

            case 500:

                return "Ocurrió un error interno en el servidor.";

            case 502:
            case 503:
            case 504:

                return "El servidor no está disponible.";

            default:

                return respuesta?.mensaje ||
                    `No se pudo completar la operación. HTTP ${codigo}.`;
        }
    }


    // ======================================
    // 23. ABRIR FORMULARIO DE EDICION
    // ======================================

    async function abrirEditarLeccion(boton) {

        if (!puedeAbrirModal()) {

            return;
        }

        const idModulo = boton.dataset.moduloId;

        const idUnidad = boton.dataset.unidadId;

        const nombreModulo =
            boton.dataset.moduloNombre;

        if (
            !identificadorValido(idModulo) ||
            !identificadorValido(idUnidad)
        ) {

            mostrarMensajeGeneral(
                "No se pudo identificar la lección.",
                "error"
            );

            return;
        }

        reiniciarFormulario(edicion);

        edicion.idModulo.value = idModulo;

        edicion.idUnidad.value = idUnidad;

        edicion.nombreModulo.value =
            nombreModulo || "Módulo seleccionado";

        edicion.cargandoLeccion.hidden = false;

        edicion.campos.disabled = true;

        mostrarModal(edicion, boton);

        const consultaActual = ++numeroConsulta;

        consultaEdicion = new AbortController();

        try {

            const respuesta = await fetch(

                rutaUnidad(idModulo, idUnidad),

                {
                    method: "GET",

                    credentials: "same-origin",

                    cache: "no-store",

                    headers: {
                        "Accept": "application/json"
                    },

                    signal: consultaEdicion.signal
                }
            );

            if (
                consultaActual !== numeroConsulta ||
                !edicion.modal.open
            ) {

                return;
            }

            if (esRutaLogin(respuesta.url)) {

                requiereRecarga = true;

                throw new Error(
                    "Tu sesión ha expirado. Inicia sesión nuevamente."
                );
            }

            const datos = await respuesta.json()
                .catch(() => null);

            if (
                consultaActual !== numeroConsulta ||
                !edicion.modal.open
            ) {

                return;
            }

            if (!respuesta.ok) {

                if (
                    [401, 403, 404].includes(
                        respuesta.status
                    )
                ) {

                    requiereRecarga = true;
                }

                throw new Error(
                    obtenerMensajeServidor(
                        respuesta.status,
                        datos
                    )
                );
            }

            if (
                datos?.exito !== true ||
                !datos.unidad
            ) {

                throw new Error(
                    "El servidor no devolvió los datos de la lección."
                );
            }

            const unidad = datos.unidad;

            if (
                String(unidad.idUnidad) !== String(idUnidad) ||
                String(datos.idCurso) !== String(idCurso) ||
                String(datos.idModulo) !== String(idModulo) ||
                typeof unidad.titulo !== "string" ||
                !ordenValido(unidad.orden) ||
                typeof unidad.videoDisponible !== "boolean" ||
                typeof unidad.documentoDisponible !== "boolean"
            ) {

                throw new Error(
                    "Los datos recibidos de la lección no son válidos."
                );
            }

            cargarDatosEdicion(unidad);

        } catch (error) {

            if (
                error.name === "AbortError" ||
                consultaActual !== numeroConsulta ||
                !edicion.modal.open
            ) {

                return;
            }

            datosEdicionCargados = false;

            edicion.campos.disabled = true;

            edicion.guardar.disabled = true;

            mostrarMensajeFormulario(
                edicion,
                error.message ||
                "No fue posible consultar la lección."
            );

        } finally {

            if (
                consultaActual === numeroConsulta &&
                edicion.modal.open
            ) {

                edicion.cargandoLeccion.hidden = true;

                consultaEdicion = null;
            }
        }
    }


    // ======================================
    // 24. CARGAR DATOS DE LA LECCION
    // ======================================

    function cargarDatosEdicion(unidad) {

        edicion.titulo.value =
            unidad.titulo ?? "";

        edicion.contenido.value =
            unidad.contenido ?? "";

        edicion.orden.value =
            unidad.orden;

        existeVideoActual =
            unidad.videoDisponible === true;

        existeDocumentoActual =
            unidad.documentoDisponible === true;

        edicion.videoActual.hidden =
            !existeVideoActual;

        edicion.sinVideoActual.hidden =
            existeVideoActual;

        edicion.documentoActual.hidden =
            !existeDocumentoActual;

        edicion.sinDocumentoActual.hidden =
            existeDocumentoActual;

        edicion.video.required =
            !existeVideoActual;

        edicion.eliminarDocumento.checked = false;

        edicion.campos.disabled = false;

        datosEdicionCargados = true;

        actualizarOpcionesDocumento();

        actualizarBotonGuardar(edicion);

        edicion.titulo.focus();
    }


    // ======================================
    // 25. CONTROLAR DOCUMENTO PDF ACTUAL
    // ======================================

    function actualizarOpcionesDocumento() {

        if (!edicionDisponible) {

            return;
        }

        const eliminar =

            existeDocumentoActual &&

            edicion.eliminarDocumento.checked;

        const nuevoDocumento =
            Boolean(edicion.documento.files[0]);

        edicion.opcionEliminarDocumento.hidden =
            !existeDocumentoActual;

        edicion.eliminarDocumento.disabled =

            cargando ||

            requiereRecarga ||

            !datosEdicionCargados ||

            !existeDocumentoActual ||

            nuevoDocumento;

        edicion.documento.disabled =

            cargando ||

            requiereRecarga ||

            !datosEdicionCargados ||

            eliminar;

        edicion.avisoEliminarDocumento.hidden =
            !eliminar;

        edicion.zonaDocumento.classList.toggle(
            "gestion-upload-disabled",
            eliminar
        );

        actualizarBotonGuardar(edicion);
    }


    // ======================================
    // 26. CERRAR MODALES
    // ======================================

    function cerrarModal(configuracion) {

        if (cargando) {

            return;
        }

        if (configuracion.modal.open) {

            configuracion.modal.close();
        }
    }

    function finalizarCierre(configuracion) {

        if (formularioActivo !== configuracion) {

            return;
        }

        if (configuracion === edicion) {

            numeroConsulta++;

            if (consultaEdicion) {

                consultaEdicion.abort();

                consultaEdicion = null;
            }
        }

        document.body.style.overflow =
            overflowAnterior;

        formularioActivo = null;

        reiniciarFormulario(configuracion);

        if (botonOrigen?.isConnected) {

            botonOrigen.focus();
        }

        botonOrigen = null;
    }


    // ======================================
    // 27. BLOQUEAR DURANTE EL ENVIO
    // ======================================

    function establecerEstadoCarga(
        configuracion,
        estado
    ) {

        cargando = estado;

        configuracion.formulario.setAttribute(
            "aria-busy",
            String(estado)
        );

        configuracion.cerrar.disabled = estado;

        configuracion.cancelar.disabled = estado;

        configuracion.titulo.disabled = estado;

        configuracion.contenido.disabled = estado;

        configuracion.orden.disabled = estado;

        configuracion.video.disabled = estado;

        configuracion.documento.disabled = estado;

        configuracion.quitarDocumento.disabled =

            estado ||

            !configuracion.documento.files[0];

        if (configuracion.quitarVideo) {

            configuracion.quitarVideo.disabled =

                estado ||

                !configuracion.video.files[0];
        }

        if (configuracion === edicion) {

            edicion.campos.disabled =

                estado ||

                !datosEdicionCargados;

            actualizarOpcionesDocumento();
        }

        if (estado) {

            configuracion.guardar.disabled = true;

            configuracion.guardar.textContent =

                configuracion === edicion

                    ? "Guardando cambios..."

                    : "Publicando lección...";

        } else {

            configuracion.guardar.innerHTML =
                botonesOriginales.get(configuracion);

            actualizarBotonGuardar(configuracion);
        }
    }


    // ======================================
    // 28. CONSERVAR MENSAJES
    // ======================================

    function guardarMensajeRecarga(mensaje) {

        try {

            sessionStorage.setItem(
                claveMensaje,
                mensaje
            );

        } catch (error) {

            console.warn(
                "No se pudo conservar el mensaje."
            );
        }
    }

    try {

        const mensajeGuardado =
            sessionStorage.getItem(claveMensaje);

        if (mensajeGuardado) {

            sessionStorage.removeItem(claveMensaje);

            mostrarMensajeGeneral(
                mensajeGuardado,
                "success"
            );
        }

    } catch (error) {

        console.warn(
            "El almacenamiento de sesión no está disponible."
        );
    }


    // ======================================
    // 29. PREVENIR SALIDA DURANTE CARGA
    // ======================================

    window.addEventListener(
        "beforeunload",
        evento => {

            if (cargando) {

                evento.preventDefault();

                evento.returnValue = "";
            }
        }
    );


    // ======================================
    // 30. BLOQUEAR REINTENTOS INSEGUROS
    // ======================================

    function bloquearReintento(
        configuracion,
        mensaje
    ) {

        requiereRecarga = true;

        establecerEstadoCarga(
            configuracion,
            false
        );

        reiniciarProgreso(configuracion);

        mostrarMensajeFormulario(
            configuracion,
            mensaje
        );

        mostrarMensajeGeneral(
            "Actualiza la página y verifica el estado " +
            "de las lecciones antes de reintentar.",
            "error"
        );

        configuracion.guardar.disabled = true;
    }


    // ======================================
    // 31. PREPARAR INFORMACION DEL FORMULARIO
    // ======================================

    function prepararDatos(configuracion) {

        const datos = new FormData();

        datos.append(
            "titulo",
            configuracion.titulo.value.trim()
        );

        datos.append(
            "contenido",
            configuracion.contenido.value.trim()
        );

        datos.append(
            "orden",
            configuracion.orden.value
        );

        const video = configuracion.video.files[0];

        const documento =
            configuracion.documento.files[0];

        if (video) {

            datos.append(
                "video",
                video,
                video.name
            );
        }

        if (documento) {

            datos.append(
                "documento",
                documento,
                documento.name
            );
        }

        if (configuracion === edicion) {

            datos.append(
                "eliminarDocumento",
                String(
                    edicion.eliminarDocumento.checked
                )
            );
        }

        return datos;
    }


    // ======================================
    // 32. ENVIAR PUBLICACION O EDICION
    // ======================================

    function enviarFormulario(
        configuracion,
        evento
    ) {

        evento.preventDefault();

        if (
            cargando ||
            requiereRecarga ||
            formularioActivo !== configuracion
        ) {

            return;
        }

        limpiarMensaje(configuracion.mensaje);

        const error =
            obtenerErrorFormulario(configuracion);

        if (error) {

            mostrarMensajeFormulario(
                configuracion,
                error
            );

            return;
        }

        const esEdicion =
            configuracion === edicion;

        const idModulo =
            configuracion.idModulo.value;

        const idUnidad = esEdicion
            ? edicion.idUnidad.value
            : null;

        const videoIncluido =
            Boolean(configuracion.video.files[0]);

        const documentoIncluido =
            Boolean(configuracion.documento.files[0]);

        const retirarDocumento =

            esEdicion &&

            edicion.eliminarDocumento.checked;

        const documentoEsperado =

            documentoIncluido ||

            (
                esEdicion &&
                existeDocumentoActual &&
                !retirarDocumento
            );

        const datos =
            prepararDatos(configuracion);

        const url = esEdicion

            ? rutaUnidad(idModulo, idUnidad) + "/editar"

            : rutaModulo(idModulo) + "/videos";


        // ==================================
        // CONFIRMAR RETIRO DEL PDF
        // ==================================

        if (retirarDocumento) {

            const confirmado = window.confirm(
                "¿Confirmas que deseas retirar el " +
                "documento PDF actual de esta lección?"
            );

            if (!confirmado) {

                return;
            }
        }


        // ==================================
        // CONFIGURAR SOLICITUD HTTP
        // ==================================

        const xhr = new XMLHttpRequest();

        try {

            xhr.open("POST", url, true);

            xhr.setRequestHeader(
                csrfHeader,
                csrfToken
            );

            xhr.setRequestHeader(
                "Accept",
                "application/json"
            );

            xhr.timeout = 0;

        } catch (error) {

            mostrarMensajeFormulario(
                configuracion,
                "No fue posible preparar la solicitud."
            );

            return;
        }

        establecerEstadoCarga(
            configuracion,
            true
        );

        reiniciarProgreso(configuracion);

        actualizarProgreso(
            configuracion,
            0,
            "Preparando información..."
        );


        // ==================================
        // 33. PROGRESO DE SUBIDA
        // ==================================

        let mensajeCarga = "Enviando información...";

        if (videoIncluido && documentoIncluido) {

            mensajeCarga =
                "Subiendo video MP4 y documento PDF...";

        } else if (videoIncluido) {

            mensajeCarga =
                "Subiendo video MP4...";

        } else if (documentoIncluido) {

            mensajeCarga =
                "Subiendo documento PDF...";
        }

        xhr.upload.addEventListener(
            "progress",
            evento => {

                if (evento.lengthComputable) {

                    actualizarProgreso(
                        configuracion,
                        (evento.loaded / evento.total) * 100,
                        mensajeCarga
                    );

                } else {

                    configuracion.barra.removeAttribute(
                        "value"
                    );

                    configuracion.porcentaje.textContent =
                        "—";

                    configuracion.estado.textContent =
                        mensajeCarga;
                }
            }
        );

        xhr.upload.addEventListener("load", () => {

            actualizarProgreso(
                configuracion,
                100,
                "Procesando información en el servidor..."
            );
        });


        // ==================================
        // 34. RESPUESTA DEL SERVIDOR
        // ==================================

        xhr.addEventListener("load", () => {

            let respuesta = null;

            try {

                respuesta = JSON.parse(
                    xhr.responseText
                );

            } catch (error) {

                respuesta = null;
            }

            if (esRutaLogin(xhr.responseURL)) {

                bloquearReintento(
                    configuracion,
                    "Tu sesión ha expirado. " +
                    "Inicia sesión nuevamente."
                );

                return;
            }


            // ==============================
            // OPERACION EXITOSA
            // ==============================

            if (
                xhr.status >= 200 &&
                xhr.status < 300 &&
                respuesta?.exito === true
            ) {

                const identificadoresCorrectos =

                    String(respuesta.idCurso) ===
                        String(idCurso) &&

                    String(respuesta.idModulo) ===
                        String(idModulo) &&

                    identificadorValido(
                        respuesta.idUnidad
                    ) &&

                    (
                        !esEdicion ||

                        String(respuesta.idUnidad) ===
                            String(idUnidad)
                    );

                const recursosCorrectos =

                    respuesta.videoDisponible === true &&

                    respuesta.documentoDisponible ===
                        documentoEsperado;

                const edicionConfirmada =

                    !esEdicion ||

                    (
                        respuesta.actualizada === true &&

                        respuesta.videoReemplazado ===
                            videoIncluido &&

                        respuesta.documentoActualizado ===
                            documentoIncluido &&

                        respuesta.documentoRetirado ===
                            retirarDocumento
                    );

                if (
                    !identificadoresCorrectos ||
                    !recursosCorrectos ||
                    !edicionConfirmada
                ) {

                    bloquearReintento(
                        configuracion,
                        "El servidor no confirmó todos los " +
                        "cambios esperados. Actualiza la página " +
                        "y verifica la lección."
                    );

                    return;
                }

                requiereRecarga = true;

                let mensaje;

                if (esEdicion) {

                    mensaje =
                        "La lección se actualizó correctamente.";

                } else {

                    mensaje = documentoIncluido

                        ? "La lección se publicó correctamente " +
                          "con su video MP4 y documento PDF."

                        : "La lección se publicó correctamente " +
                          "con su video MP4.";
                }

                actualizarProgreso(
                    configuracion,
                    100,
                    mensaje
                );

                mostrarMensajeFormulario(
                    configuracion,
                    mensaje,
                    "success"
                );

                guardarMensajeRecarga(mensaje);

                establecerEstadoCarga(
                    configuracion,
                    false
                );

                configuracion.guardar.disabled = true;

                window.location.reload();

                return;
            }


            // ==============================
            // RESPUESTA INESPERADA
            // ==============================

            if (
                xhr.status >= 200 &&
                xhr.status < 300
            ) {

                bloquearReintento(
                    configuracion,
                    "El servidor devolvió una respuesta " +
                    "inesperada. Verifica la lección."
                );

                return;
            }


            // ==============================
            // ERRORES CONTROLADOS
            // ==============================

            const mensajeError =
                obtenerMensajeServidor(
                    xhr.status,
                    respuesta
                );

            if (
                [400, 413, 415, 422].includes(
                    xhr.status
                )
            ) {

                establecerEstadoCarga(
                    configuracion,
                    false
                );

                reiniciarProgreso(configuracion);

                mostrarMensajeFormulario(
                    configuracion,
                    mensajeError
                );

                return;
            }


            // ==============================
            // ERRORES QUE REQUIEREN RECARGA
            // ==============================

            bloquearReintento(
                configuracion,
                mensajeError +
                " Verifica el estado de la lección."
            );
        });


        // ==================================
        // 35. ERRORES DE CONEXION
        // ==================================

        xhr.addEventListener("error", () => {

            bloquearReintento(
                configuracion,
                "Se perdió la conexión con el servidor. " +
                "Verifica si los cambios fueron registrados."
            );
        });

        xhr.addEventListener("timeout", () => {

            bloquearReintento(
                configuracion,
                "La solicitud excedió el tiempo de espera."
            );
        });

        xhr.addEventListener("abort", () => {

            bloquearReintento(
                configuracion,
                "La solicitud fue interrumpida."
            );
        });


        // ==================================
        // 36. ENVIAR SOLICITUD
        // ==================================

        try {

            xhr.send(datos);

        } catch (error) {

            bloquearReintento(
                configuracion,
                "No fue posible enviar la información. " +
                "Actualiza la página antes de reintentar."
            );
        }
    }


    // ======================================
    // 37. CONFIGURAR EVENTOS COMPARTIDOS
    // ======================================

    function configurarFormulario(configuracion) {

        botonesOriginales.set(
            configuracion,
            configuracion.guardar.innerHTML
        );

        configuracion.cerrar.addEventListener(
            "click",
            () => cerrarModal(configuracion)
        );

        configuracion.cancelar.addEventListener(
            "click",
            () => cerrarModal(configuracion)
        );

        configuracion.modal.addEventListener(
            "close",
            () => finalizarCierre(configuracion)
        );

        configuracion.modal.addEventListener(
            "cancel",
            evento => {

                if (cargando) {

                    evento.preventDefault();
                }
            }
        );

        configuracion.modal.addEventListener(
            "click",
            evento => {

                if (
                    evento.target !== configuracion.modal ||
                    cargando
                ) {

                    return;
                }

                const rect =
                    configuracion.modal.getBoundingClientRect();

                const fueraDelModal =

                    evento.clientX < rect.left ||

                    evento.clientX > rect.right ||

                    evento.clientY < rect.top ||

                    evento.clientY > rect.bottom;

                if (fueraDelModal) {

                    cerrarModal(configuracion);
                }
            }
        );

        [
            configuracion.titulo,
            configuracion.contenido,
            configuracion.orden

        ].forEach(elemento => {

            elemento.addEventListener(
                "input",
                () => actualizarBotonGuardar(configuracion)
            );
        });

        configuracion.video.addEventListener(
            "change",
            () => procesarArchivo(
                configuracion,
                "video"
            )
        );

        configuracion.documento.addEventListener(
            "change",
            () => procesarArchivo(
                configuracion,
                "documento"
            )
        );

        configuracion.quitarDocumento.addEventListener(
            "click",
            evento => {

                evento.preventDefault();

                if (cargando) {

                    return;
                }

                limpiarArchivo(
                    configuracion,
                    "documento"
                );

                limpiarMensaje(configuracion.mensaje);

                if (configuracion === edicion) {

                    actualizarOpcionesDocumento();
                }

                actualizarBotonGuardar(configuracion);

                configuracion.documento.focus();
            }
        );

        if (configuracion.quitarVideo) {

            configuracion.quitarVideo.addEventListener(
                "click",
                evento => {

                    evento.preventDefault();

                    if (cargando) {

                        return;
                    }

                    limpiarArchivo(
                        configuracion,
                        "video"
                    );

                    limpiarMensaje(configuracion.mensaje);

                    actualizarBotonGuardar(configuracion);

                    configuracion.video.focus();
                }
            );
        }

        configurarZonaCarga(
            configuracion,
            "video"
        );

        configurarZonaCarga(
            configuracion,
            "documento"
        );


        // Evitar que el navegador abra archivos
        // soltados fuera de las zonas de carga.

        configuracion.modal.addEventListener(
            "dragover",
            evento => {

                if (
                    evento.dataTransfer &&
                    Array.from(
                        evento.dataTransfer.types
                    ).includes("Files")
                ) {

                    evento.preventDefault();
                }
            }
        );

        configuracion.modal.addEventListener(
            "drop",
            evento => {

                if (evento.dataTransfer?.files.length) {

                    evento.preventDefault();
                }
            }
        );

        configuracion.formulario.addEventListener(
            "submit",
            evento => enviarFormulario(
                configuracion,
                evento
            )
        );

        reiniciarFormulario(configuracion);
    }


    // ======================================
    // 38. INICIALIZAR PUBLICACION
    // ======================================

    if (publicacionDisponible) {

        configurarFormulario(publicacion);

        botonesNuevaLeccion.forEach(boton => {

            boton.addEventListener(
                "click",
                () => abrirNuevaLeccion(boton)
            );
        });

        console.info(
            "JJM E-learning: publicación habilitada."
        );
    }


    // ======================================
    // 39. INICIALIZAR EDICION
    // ======================================

    if (edicionDisponible) {

        configurarFormulario(edicion);

        edicion.eliminarDocumento.addEventListener(
            "change",
            () => {

                if (cargando) {

                    return;
                }

                limpiarMensaje(edicion.mensaje);

                actualizarOpcionesDocumento();
            }
        );

        botonesEditarLeccion.forEach(boton => {

            const idModulo =
                boton.dataset.moduloId;

            const idUnidad =
                boton.dataset.unidadId;

            const identificadoresCorrectos =

                identificadorValido(idCurso) &&

                identificadorValido(idModulo) &&

                identificadorValido(idUnidad);

            boton.disabled =

                !identificadoresCorrectos ||

                !csrfToken ||

                !csrfHeader;

            if (!boton.disabled) {

                boton.addEventListener(
                    "click",
                    () => abrirEditarLeccion(boton)
                );
            }
        });

        console.info(
            "JJM E-learning: edición habilitada."
        );
    }


    // ======================================
    // 40. VERIFICAR CONFIGURACION DE SEGURIDAD
    // ======================================

    if (!csrfToken || !csrfHeader) {

        mostrarMensajeGeneral(
            "No se encontró el token de seguridad. " +
            "Actualiza la página antes de continuar.",
            "error"
        );
    }


    // ======================================
    // 41. INICIALIZACION COMPLETADA
    // ======================================

    console.info(
        "JJM E-learning: gestión de contenido iniciada."
    );

    console.info(
        "Soporte de publicación y edición de lecciones."
    );

    console.info(
        "Video máximo: 500 MiB."
    );

    console.info(
        "Documento máximo: 50 MiB."
    );

});

/* ==========================================
   FIN DE GESTIONAR-CURSO.JS
========================================== */
/* =====================================================
   JJM E-LEARNING
   ELIMINACION DE LECCIONES
===================================================== */

document.addEventListener("DOMContentLoaded", () => {

    "use strict";

    // ======================================
    // 1. CONFIGURACION GENERAL
    // ======================================

    const idCurso = document.body.dataset.cursoId;

    const csrfToken = document.querySelector(
        'meta[name="_csrf"]'
    )?.content;

    const csrfHeader = document.querySelector(
        'meta[name="_csrf_header"]'
    )?.content;

    const obtener = id => document.getElementById(id);

    const botonesEliminar = document.querySelectorAll(
        ".btn-eliminar-leccion"
    );

    const gestionMensaje = obtener("gestionMensaje");

    // ======================================
    // 2. ELEMENTOS DEL MODAL
    // ======================================

    const modal = obtener("modalEliminarLeccion");

    const formulario = obtener("formEliminarLeccion");

    const idModuloInput = obtener("idModuloEliminacion");

    const idUnidadInput = obtener("idUnidadEliminacion");

    const nombreModulo = obtener("nombreModuloEliminacion");

    const tituloLeccion = obtener("tituloLeccionEliminacion");

    const ordenLeccion = obtener("ordenLeccionEliminacion");

    const video = obtener("videoEliminacion");

    const documento = obtener("documentoEliminacion");

    const sinRecursos = obtener("sinRecursosEliminacion");

    const confirmacion = obtener(
        "confirmarEliminacionLeccion"
    );

    const mensajeFormulario = obtener(
        "mensajeFormularioEliminacion"
    );

    const btnCerrar = obtener(
        "btnCerrarModalEliminacion"
    );

    const btnCancelar = obtener(
        "btnCancelarEliminacion"
    );

    const btnConfirmar = obtener(
        "btnConfirmarEliminacion"
    );

    const indicadorCarga = modal?.querySelector(
        ".gestion-delete-loading"
    );

    // ======================================
    // 3. VERIFICAR ELEMENTOS
    // ======================================

    const elementos = {

        modal,
        formulario,
        idModuloInput,
        idUnidadInput,
        nombreModulo,
        tituloLeccion,
        ordenLeccion,
        video,
        documento,
        sinRecursos,
        confirmacion,
        mensajeFormulario,
        btnCerrar,
        btnCancelar,
        btnConfirmar,
        gestionMensaje

    };

    const faltantes = Object.entries(elementos)

        .filter(([nombre, elemento]) => !elemento)

        .map(([nombre]) => nombre);

    if (faltantes.length > 0) {

        console.error(
            "JJM E-learning: elementos de eliminación faltantes:",
            faltantes
        );

        return;
    }

    // ======================================
    // 4. ESTADO GENERAL
    // ======================================

    let eliminando = false;

    let consultando = false;

    let requiereRecarga = false;

    let datosCargados = false;

    let botonOrigen = null;

    let overflowAnterior = "";

    let consultaActual = null;

    let numeroConsulta = 0;

    const contenidoOriginalBoton =
        btnConfirmar.innerHTML;

    const claveMensaje =
        `jjm-publicacion-curso-${idCurso}`;

    // ======================================
    // 5. VALIDAR IDENTIFICADORES
    // ======================================

    function identificadorValido(valor) {

        return /^[1-9]\d*$/.test(
            String(valor ?? "")
        );
    }

    // ======================================
    // 6. MOSTRAR MENSAJES
    // ======================================

    function mostrarMensaje(
        elemento,
        mensaje,
        tipo = "error"
    ) {

        elemento.textContent = mensaje;

        elemento.classList.remove(
            "error",
            "success",
            "exito",
            "info",
            "warning"
        );

        elemento.classList.add(tipo);

        elemento.hidden = false;
    }

    function limpiarMensaje(elemento) {

        elemento.textContent = "";

        elemento.hidden = true;

        elemento.classList.remove(
            "error",
            "success",
            "exito",
            "info",
            "warning"
        );
    }

    // ======================================
    // 7. ASIGNAR TEXTO A ELEMENTOS
    // ======================================

    function asignarTexto(elemento, texto) {

        if (!elemento) {

            return;
        }

        if (
            elemento instanceof HTMLInputElement ||
            elemento instanceof HTMLTextAreaElement
        ) {

            elemento.value = texto;

        } else {

            elemento.textContent = texto;
        }
    }

    // ======================================
    // 8. CONSTRUIR RUTA DEL CONTROLADOR
    // ======================================

    function rutaUnidad(idModulo, idUnidad) {

        return `/instructor/contenido/cursos/` +

            `${encodeURIComponent(idCurso)}/modulos/` +

            `${encodeURIComponent(idModulo)}/unidades/` +

            `${encodeURIComponent(idUnidad)}`;
    }

    // ======================================
    // 9. DETECTAR SESION EXPIRADA
    // ======================================

    function esRutaLogin(url) {

        try {

            const ruta = new URL(
                url,
                window.location.origin
            ).pathname;

            return ruta === "/login" ||
                ruta.endsWith("/login");

        } catch (error) {

            return false;
        }
    }

    // ======================================
    // 10. MENSAJES DEL SERVIDOR
    // ======================================

    function obtenerMensajeServidor(
        codigo,
        respuesta
    ) {

        switch (codigo) {

            case 400:

                return respuesta?.mensaje ||
                    "La solicitud no es válida.";

            case 401:

                return "Tu sesión ha expirado. " +
                    "Inicia sesión nuevamente.";

            case 403:

                return "No tienes permiso para eliminar " +
                    "esta lección o tu sesión ha expirado.";

            case 404:

                return "No se encontró la lección seleccionada.";

            case 409:

                return respuesta?.mensaje ||
                    "No fue posible eliminar la lección " +
                    "por restricciones de integridad.";

            case 500:

                return "Ocurrió un error interno en el servidor.";

            case 502:
            case 503:
            case 504:

                return "El servidor no está disponible.";

            default:

                return respuesta?.mensaje ||
                    `No se pudo completar la operación. HTTP ${codigo}.`;
        }
    }

    // ======================================
    // 11. ACTUALIZAR BOTON CONFIRMAR
    // ======================================

    function actualizarBotonConfirmar() {

        btnConfirmar.disabled =

            eliminando ||

            consultando ||

            requiereRecarga ||

            !datosCargados ||

            !modal.open ||

            !confirmacion.checked ||

            !identificadorValido(idCurso) ||

            !identificadorValido(idModuloInput.value) ||

            !identificadorValido(idUnidadInput.value) ||

            !csrfToken ||

            !csrfHeader;

        confirmacion.disabled =

            eliminando ||

            consultando ||

            requiereRecarga ||

            !datosCargados;
    }

    // ======================================
    // 12. RESTABLECER MODAL
    // ======================================

    function reiniciarModal() {

        formulario.reset();

        datosCargados = false;

        consultando = false;

        idModuloInput.value = "";

        idUnidadInput.value = "";

        asignarTexto(nombreModulo, "");

        asignarTexto(tituloLeccion, "");

        asignarTexto(ordenLeccion, "");

        video.hidden = true;

        documento.hidden = true;

        sinRecursos.hidden = true;

        confirmacion.checked = false;

        confirmacion.disabled = true;

        btnConfirmar.disabled = true;

        btnCerrar.disabled = false;

        btnCancelar.disabled = false;

        btnConfirmar.innerHTML =
            contenidoOriginalBoton;

        formulario.setAttribute(
            "aria-busy",
            "false"
        );

        if (indicadorCarga) {

            indicadorCarga.hidden = true;
        }

        limpiarMensaje(mensajeFormulario);
    }

    // ======================================
    // 13. BLOQUEAR OPERACIONES INSEGURAS
    // ======================================

    function bloquearReintento(mensaje) {

        requiereRecarga = true;

        datosCargados = false;

        establecerEstadoEliminacion(false);

        mostrarMensaje(
            mensajeFormulario,
            mensaje,
            "error"
        );

        mostrarMensaje(
            gestionMensaje,
            "Actualiza la página y verifica el estado " +
            "de las lecciones antes de continuar.",
            "error"
        );

        botonesEliminar.forEach(boton => {

            boton.disabled = true;
        });

        document.querySelectorAll(
            ".btn-nueva-leccion, .btn-editar-leccion"
        ).forEach(boton => {

            boton.disabled = true;
        });

        actualizarBotonConfirmar();
    }

    // ======================================
    // 14. ABRIR MODAL DE ELIMINACION
    // ======================================

    async function abrirEliminarLeccion(boton) {

        if (
            eliminando ||
            consultando ||
            requiereRecarga ||
            document.querySelector("dialog[open]")
        ) {

            return;
        }

        const idModulo = boton.dataset.moduloId;

        const idUnidad = boton.dataset.unidadId;

        if (
            !identificadorValido(idCurso) ||
            !identificadorValido(idModulo) ||
            !identificadorValido(idUnidad)
        ) {

            mostrarMensaje(
                gestionMensaje,
                "No se pudo identificar la lección.",
                "error"
            );

            return;
        }

        reiniciarModal();

        botonOrigen = boton;

        idModuloInput.value = idModulo;

        idUnidadInput.value = idUnidad;

        asignarTexto(
            nombreModulo,
            boton.dataset.moduloNombre ||
                "Módulo seleccionado"
        );

        asignarTexto(
            tituloLeccion,
            "Consultando lección..."
        );

        overflowAnterior =
            document.body.style.overflow;

        modal.showModal();

        document.body.style.overflow = "hidden";

        const cuerpo = modal.querySelector(
            ".gestion-modal-body"
        );

        if (cuerpo) {

            cuerpo.scrollTop = 0;
        }

        consultando = true;

        actualizarBotonConfirmar();

        mostrarMensaje(
            mensajeFormulario,
            "Consultando los datos de la lección...",
            "info"
        );

        const numero = ++numeroConsulta;

        consultaActual = new AbortController();

        try {

            const respuesta = await fetch(

                rutaUnidad(idModulo, idUnidad),

                {

                    method: "GET",

                    credentials: "same-origin",

                    cache: "no-store",

                    headers: {

                        "Accept": "application/json"

                    },

                    signal: consultaActual.signal

                }
            );

            if (
                numero !== numeroConsulta ||
                !modal.open
            ) {

                return;
            }

            if (esRutaLogin(respuesta.url)) {

                bloquearReintento(
                    "Tu sesión ha expirado. " +
                    "Inicia sesión nuevamente."
                );

                return;
            }

            const datos = await respuesta.json()
                .catch(() => null);

            if (
                numero !== numeroConsulta ||
                !modal.open
            ) {

                return;
            }

            if (!respuesta.ok) {

                const mensaje =
                    obtenerMensajeServidor(
                        respuesta.status,
                        datos
                    );

                if (
                    [401, 403, 404].includes(
                        respuesta.status
                    )
                ) {

                    bloquearReintento(mensaje);

                    return;
                }

                throw new Error(mensaje);
            }

            const unidad = datos?.unidad;

            if (

                datos?.exito !== true ||

                !unidad ||

                String(datos.idCurso) !==
                    String(idCurso) ||

                String(datos.idModulo) !==
                    String(idModulo) ||

                String(unidad.idUnidad) !==
                    String(idUnidad) ||

                typeof unidad.titulo !== "string" ||

                !Number.isInteger(Number(unidad.orden)) ||

                Number(unidad.orden) < 1 ||

                typeof unidad.videoDisponible !== "boolean" ||

                typeof unidad.documentoDisponible !== "boolean"

            ) {

                throw new Error(
                    "El servidor devolvió información " +
                    "incorrecta de la lección."
                );
            }

            // ==================================
            // MOSTRAR INFORMACION DE LA LECCION
            // ==================================

            asignarTexto(
                tituloLeccion,
                unidad.titulo
            );

            asignarTexto(
                ordenLeccion,
                `Orden: ${unidad.orden}`
            );

            video.hidden =
                !unidad.videoDisponible;

            documento.hidden =
                !unidad.documentoDisponible;

            sinRecursos.hidden =

                unidad.videoDisponible ||

                unidad.documentoDisponible;

            datosCargados = true;

            limpiarMensaje(mensajeFormulario);

        } catch (error) {

            if (
                error.name === "AbortError" ||
                numero !== numeroConsulta ||
                !modal.open
            ) {

                return;
            }

            datosCargados = false;

            mostrarMensaje(
                mensajeFormulario,
                error.message ||
                    "No fue posible consultar la lección.",
                "error"
            );

        } finally {

            if (
                numero === numeroConsulta &&
                modal.open
            ) {

                consultando = false;

                consultaActual = null;

                actualizarBotonConfirmar();
            }
        }
    }

    // ======================================
    // 15. CERRAR MODAL
    // ======================================

    function cerrarModal() {

        if (eliminando) {

            return;
        }

        if (modal.open) {

            modal.close();
        }
    }

    function finalizarCierre() {

        numeroConsulta++;

        if (consultaActual) {

            consultaActual.abort();

            consultaActual = null;
        }

        document.body.style.overflow =
            overflowAnterior;

        reiniciarModal();

        if (
            botonOrigen?.isConnected &&
            !botonOrigen.disabled
        ) {

            botonOrigen.focus();
        }

        botonOrigen = null;
    }

    // ======================================
    // 16. ESTADO DE PROCESAMIENTO
    // ======================================

    function establecerEstadoEliminacion(estado) {

        eliminando = estado;

        formulario.setAttribute(
            "aria-busy",
            String(estado)
        );

        btnCerrar.disabled = estado;

        btnCancelar.disabled = estado;

        if (indicadorCarga) {

            indicadorCarga.hidden = !estado;
        }

        if (estado) {

            btnConfirmar.textContent =
                "Eliminando lección...";

        } else {

            btnConfirmar.innerHTML =
                contenidoOriginalBoton;
        }

        actualizarBotonConfirmar();
    }

    // ======================================
    // 17. CONSERVAR MENSAJE DE EXITO
    // ======================================

    function guardarMensajeRecarga(mensaje) {

        try {

            sessionStorage.setItem(
                claveMensaje,
                mensaje
            );

        } catch (error) {

            console.warn(
                "No se pudo conservar el mensaje de éxito."
            );
        }
    }

    // ======================================
    // 18. ELIMINAR LECCION
    // ======================================

    async function eliminarLeccion(evento) {

        evento.preventDefault();

        if (

            eliminando ||

            consultando ||

            requiereRecarga ||

            !datosCargados ||

            !confirmacion.checked ||

            !modal.open

        ) {

            return;
        }

        limpiarMensaje(mensajeFormulario);

        const idModulo = idModuloInput.value;

        const idUnidad = idUnidadInput.value;

        if (

            !identificadorValido(idCurso) ||

            !identificadorValido(idModulo) ||

            !identificadorValido(idUnidad)

        ) {

            mostrarMensaje(
                mensajeFormulario,
                "Los identificadores de la lección " +
                "no son válidos.",
                "error"
            );

            return;
        }

        if (!csrfToken || !csrfHeader) {

            bloquearReintento(
                "No se encontró el token de seguridad."
            );

            return;
        }

        establecerEstadoEliminacion(true);

        try {

            const respuesta = await fetch(

                rutaUnidad(idModulo, idUnidad),

                {

                    method: "DELETE",

                    credentials: "same-origin",

                    cache: "no-store",

                    redirect: "error",

                    headers: {

                        "Accept": "application/json",

                        [csrfHeader]: csrfToken

                    }
                }
            );

            const datos = await respuesta.json()
                .catch(() => null);

            // ==================================
            // VERIFICAR RESPUESTA EXITOSA
            // ==================================

            if (respuesta.ok) {

                const eliminacionConfirmada =

                    datos?.exito === true &&

                    datos.eliminada === true &&

                    String(datos.idCurso) ===
                        String(idCurso) &&

                    String(datos.idModulo) ===
                        String(idModulo) &&

                    String(datos.idUnidad) ===
                        String(idUnidad);

                if (!eliminacionConfirmada) {

                    bloquearReintento(
                        "El servidor no confirmó correctamente " +
                        "la eliminación. Actualiza la página " +
                        "y verifica la lección."
                    );

                    return;
                }

                requiereRecarga = true;

                datosCargados = false;

                const mensaje =
                    "La lección se eliminó correctamente.";

                mostrarMensaje(
                    mensajeFormulario,
                    mensaje,
                    "success"
                );

                guardarMensajeRecarga(mensaje);

                establecerEstadoEliminacion(false);

                btnConfirmar.disabled = true;

                btnCerrar.disabled = true;

                btnCancelar.disabled = true;

                window.location.reload();

                return;
            }

            // ==================================
            // ERRORES DEL SERVIDOR
            // ==================================

            bloquearReintento(

                obtenerMensajeServidor(
                    respuesta.status,
                    datos
                ) +

                " Actualiza la página antes de reintentar."

            );

        } catch (error) {

            console.error(
                "Error durante la eliminación:",
                error
            );

            bloquearReintento(
                "No fue posible confirmar la eliminación. " +
                "Verifica la conexión, tu sesión y el estado " +
                "de la lección antes de volver a intentarlo."
            );
        }
    }

    // ======================================
    // 19. CONFIGURAR EVENTOS DEL MODAL
    // ======================================

    btnCerrar.addEventListener(
        "click",
        cerrarModal
    );

    btnCancelar.addEventListener(
        "click",
        cerrarModal
    );

    confirmacion.addEventListener(
        "change",
        actualizarBotonConfirmar
    );

    formulario.addEventListener(
        "submit",
        eliminarLeccion
    );

    modal.addEventListener(
        "close",
        finalizarCierre
    );

    // ======================================
    // 20. CONTROLAR TECLA ESCAPE
    // ======================================

    modal.addEventListener(
        "cancel",
        evento => {

            if (eliminando) {

                evento.preventDefault();
            }
        }
    );

    // ======================================
    // 21. CERRAR AL PRESIONAR FUERA
    // ======================================

    modal.addEventListener(
        "click",
        evento => {

            if (
                evento.target !== modal ||
                eliminando
            ) {

                return;
            }

            const rect =
                modal.getBoundingClientRect();

            const fueraDelModal =

                evento.clientX < rect.left ||

                evento.clientX > rect.right ||

                evento.clientY < rect.top ||

                evento.clientY > rect.bottom;

            if (fueraDelModal) {

                cerrarModal();
            }
        }
    );

    // ======================================
    // 22. PREVENIR SALIDA DURANTE ELIMINACION
    // ======================================

    window.addEventListener(
        "beforeunload",
        evento => {

            if (eliminando) {

                evento.preventDefault();

                evento.returnValue = "";
            }
        }
    );

    // ======================================
    // 23. INICIALIZAR MODAL
    // ======================================

    reiniciarModal();

    // ======================================
    // 24. HABILITAR BOTONES DE PAPELERA
    // ======================================

    botonesEliminar.forEach(boton => {

        const idModulo = boton.dataset.moduloId;

        const idUnidad = boton.dataset.unidadId;

        const identificadoresCorrectos =

            identificadorValido(idCurso) &&

            identificadorValido(idModulo) &&

            identificadorValido(idUnidad);

        boton.disabled =

            !identificadoresCorrectos ||

            !csrfToken ||

            !csrfHeader;

        if (!boton.disabled) {

            boton.addEventListener(
                "click",
                () => abrirEliminarLeccion(boton)
            );
        }
    });

    // ======================================
    // 25. VERIFICAR SEGURIDAD
    // ======================================

    if (!csrfToken || !csrfHeader) {

        mostrarMensaje(
            gestionMensaje,
            "No se encontró el token de seguridad. " +
            "Actualiza la página antes de continuar.",
            "error"
        );

        return;
    }

    // ======================================
    // 26. INICIALIZACION COMPLETADA
    // ======================================

    console.info(
        "JJM E-learning: eliminación de lecciones habilitada."
    );

    console.info(
        "Papeleras habilitadas:",
        Array.from(botonesEliminar)
            .filter(boton => !boton.disabled)
            .length
    );

});

/* =====================================================
   FIN DE ELIMINACION DE LECCIONES
===================================================== */