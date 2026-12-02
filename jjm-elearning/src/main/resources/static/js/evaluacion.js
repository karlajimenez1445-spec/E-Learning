
"use strict";

document.addEventListener("DOMContentLoaded", () => {

    // ==========================================
    // CONFIGURACION GENERAL
    // ==========================================

    const idCurso = document.body.dataset.cursoId;
    const idModulo = document.body.dataset.moduloId;

    const csrfToken = document
        .querySelector('meta[name="_csrf"]')
        ?.content;

    const csrfHeader = document
        .querySelector('meta[name="_csrf_header"]')
        ?.content;

    const API = `/estudiante/evaluaciones/cursos/${idCurso}/modulos/${idModulo}`;

    const MAX_INTENTOS = 3;

    let idIntento = null;
    let preguntas = [];
    let respuestas = new Map();
    let preguntaActual = 0;
    let intentosRestantes = 0;
    let procesando = false;
    let evaluacionActiva = false;

    // ==========================================
    // ELEMENTOS HTML
    // ==========================================

    const elementos = {

        titulo: document.getElementById(
            "tituloEvaluacion"
        ),

        descripcion: document.getElementById(
            "descripcionEvaluacion"
        ),

        totalPreguntas: document.getElementById(
            "totalPreguntas"
        ),

        intentosMaximos: document.getElementById(
            "intentosMaximos"
        ),

        intentosRestantes: document.getElementById(
            "intentosRestantes"
        ),

        mensaje: document.getElementById(
            "mensajeEvaluacion"
        ),

        pantallaInicio: document.getElementById(
            "pantallaInicio"
        ),

        pantallaExamen: document.getElementById(
            "pantallaExamen"
        ),

        pantallaResultado: document.getElementById(
            "pantallaResultado"
        ),

        btnIniciar: document.getElementById(
            "btnIniciarEvaluacion"
        ),

        textoProgreso: document.getElementById(
            "textoProgreso"
        ),

        barraProgreso: document.getElementById(
            "barraProgreso"
        ),

        numeroPregunta: document.getElementById(
            "numeroPregunta"
        ),

        enunciado: document.getElementById(
            "enunciadoPregunta"
        ),

        opciones: document.getElementById(
            "contenedorOpciones"
        ),

        btnAnterior: document.getElementById(
            "btnPreguntaAnterior"
        ),

        btnSiguiente: document.getElementById(
            "btnPreguntaSiguiente"
        ),

        navegador: document.getElementById(
            "navegadorPreguntas"
        ),

        btnFinalizar: document.getElementById(
            "btnFinalizarEvaluacion"
        ),

        estadoResultado: document.getElementById(
            "estadoResultado"
        ),

        calificacion: document.getElementById(
            "calificacionResultado"
        ),

        mensajeResultado: document.getElementById(
            "mensajeResultado"
        ),

        btnReintentar: document.getElementById(
            "btnReintentar"
        ),

        historial: document.getElementById(
            "historialIntentos"
        )

    };

    // ==========================================
    // MOSTRAR MENSAJES
    // ==========================================

    function mostrarMensaje(
        mensaje,
        tipo = "informacion"
    ) {

        elementos.mensaje.textContent = mensaje;

        elementos.mensaje.className =
            `evaluacion-mensaje ${tipo}`;

        elementos.mensaje.hidden = false;

    }

    function ocultarMensaje() {

        elementos.mensaje.hidden = true;

        elementos.mensaje.textContent = "";

    }

    // ==========================================
    // CAMBIAR PANTALLA
    // ==========================================

    function mostrarPantalla(pantalla) {

        elementos.pantallaInicio.hidden =
            pantalla !== "inicio";

        elementos.pantallaExamen.hidden =
            pantalla !== "examen";

        elementos.pantallaResultado.hidden =
            pantalla !== "resultado";

    }

    // ==========================================
    // PETICIONES AL SERVIDOR
    // ==========================================

    async function solicitar(
        ruta,
        metodo = "GET",
        datos = null
    ) {

        const headers = {

            "Accept": "application/json"

        };

        if (metodo !== "GET") {

            if (!csrfToken || !csrfHeader) {

                throw new Error(
                    "No se encontro el token de seguridad. Recarga la pagina."
                );

            }

            headers[csrfHeader] = csrfToken;

        }

        const configuracion = {

            method: metodo,
            headers: headers,
            credentials: "same-origin",
            cache: "no-store"

        };

        if (datos !== null) {

            headers["Content-Type"] =
                "application/json";

            configuracion.body =
                JSON.stringify(datos);

        }

        const respuesta = await fetch(
            `${API}${ruta}`,
            configuracion
        );

        if (
            respuesta.redirected ||
            respuesta.status === 401
        ) {

            throw new Error(
                "Tu sesion puede haber expirado. Vuelve a iniciar sesion."
            );

        }

        const tipoContenido =
            respuesta.headers.get("content-type") || "";

        let resultado = null;

        if (
            tipoContenido.includes("application/json")
        ) {

            resultado = await respuesta.json();

        }

        if (!respuesta.ok) {

            if (respuesta.status === 403) {

                throw new Error(
                    resultado?.mensaje ||
                    "No tienes permiso para realizar esta operacion."
                );

            }

            throw new Error(
                resultado?.mensaje ||
                `Error del servidor: ${respuesta.status}`
            );

        }

        if (
            !resultado ||
            resultado.exito !== true
        ) {

            throw new Error(
                resultado?.mensaje ||
                "El servidor devolvio una respuesta inesperada."
            );

        }

        return resultado;

    }

    // ==========================================
    // FORMATEAR CALIFICACION
    // ==========================================

    function formatearCalificacion(valor) {

        if (
            valor === null ||
            valor === undefined
        ) {

            return "—";

        }

        const numero = Number(valor);

        if (!Number.isFinite(numero)) {

            return "—";

        }

        return numero.toLocaleString("es-MX", {

            maximumFractionDigits: 2

        });

    }

    // ==========================================
    // MOSTRAR HISTORIAL
    // ==========================================

    function renderizarHistorial(intentos) {

        elementos.historial.replaceChildren();

        if (intentos.length === 0) {

            const fila = document.createElement("tr");

            const celda = document.createElement("td");

            celda.colSpan = 4;

            celda.textContent =
                "Todavia no has realizado ninguna evaluacion.";

            fila.appendChild(celda);

            elementos.historial.appendChild(fila);

            return;

        }

        intentos.forEach(intento => {

            const fila =
                document.createElement("tr");

            const numero =
                document.createElement("td");

            numero.textContent =
                `Intento ${intento.numeroIntento}`;

            const calificacion =
                document.createElement("td");

            calificacion.textContent =
                formatearCalificacion(
                    intento.calificacion
                );

            const estado =
                document.createElement("td");

            estado.textContent =
                String(intento.estado || "")
                    .replaceAll("_", " ");

            const resultado =
                document.createElement("td");

            const etiqueta =
                document.createElement("span");

            etiqueta.className =
                "historial-estado";

            if (
                intento.estado === "EN_PROGRESO"
            ) {

                etiqueta.textContent =
                    "En progreso";

                etiqueta.classList.add(
                    "en-progreso"
                );

            } else if (
                intento.estado === "CANCELADO"
            ) {

                etiqueta.textContent =
                    "Cancelado";

            } else if (
                intento.aprobado === true
            ) {

                etiqueta.textContent =
                    "Aprobado";

                etiqueta.classList.add(
                    "aprobado"
                );

            } else if (
                intento.aprobado === false
            ) {

                etiqueta.textContent =
                    "No aprobado";

                etiqueta.classList.add(
                    "reprobado"
                );

            } else {

                etiqueta.textContent = "—";

            }

            resultado.appendChild(etiqueta);

            fila.append(
                numero,
                calificacion,
                estado,
                resultado
            );

            elementos.historial.appendChild(fila);

        });

    }

    // ==========================================
    // CONSULTAR HISTORIAL DEL ESTUDIANTE
    // ==========================================

    async function cargarHistorial() {

        const datos = await solicitar(
            "/historial"
        );

        const intentos = Array.isArray(
            datos.intentos
        ) ? datos.intentos : [];

        intentosRestantes = Math.max(
            0,
            Math.min(
                MAX_INTENTOS,
                MAX_INTENTOS - intentos.length
            )
        );

        elementos.intentosMaximos.textContent =
            MAX_INTENTOS;

        elementos.intentosRestantes.textContent =
            intentosRestantes;

        renderizarHistorial(intentos);

        return {

            intentos: intentos,

            aprobado: datos.aprobado === true,

            intentoActivo: intentos.find(
                intento =>
                    intento.estado === "EN_PROGRESO"
            ),

            intentoAprobado: intentos.find(
                intento =>
                    intento.aprobado === true
            )

        };

    }

    // ==========================================
    // CONFIGURAR PANTALLA INICIAL
    // ==========================================

    async function cargarEstadoInicial() {

        elementos.btnIniciar.disabled = true;

        mostrarPantalla("inicio");

        try {

            const historial =
                await cargarHistorial();

            if (historial.aprobado) {

                if (historial.intentoAprobado) {

                    mostrarResultado(
                        historial.intentoAprobado
                    );

                }

                mostrarMensaje(
                    "Ya aprobaste esta evaluacion.",
                    "exito"
                );

                return;

            }

            if (historial.intentoActivo) {

                elementos.btnIniciar.textContent =
                    "Continuar evaluacion";

                elementos.btnIniciar.disabled =
                    false;

                mostrarMensaje(
                    "Tienes una evaluacion en progreso."
                );

                return;

            }

            if (intentosRestantes === 0) {

                mostrarMensaje(
                    "Has agotado los tres intentos permitidos.",
                    "advertencia"
                );

                return;

            }

            elementos.btnIniciar.textContent =
                "Iniciar evaluacion";

            elementos.btnIniciar.disabled =
                false;

            ocultarMensaje();

        } catch (error) {

            mostrarMensaje(
                error.message,
                "error"
            );

        }

    }

    // ==========================================
    // INICIAR O RECUPERAR INTENTO
    // ==========================================

    async function iniciarEvaluacion() {

        if (procesando) {

            return;

        }

        procesando = true;

        elementos.btnIniciar.disabled = true;

        elementos.btnReintentar.disabled = true;

        mostrarMensaje(
            "Preparando tu evaluacion..."
        );

        try {

            const datos = await solicitar(
                "/iniciar",
                "POST"
            );

            const intento = datos.intento;

            if (
                !intento ||
                !datos.idIntento ||
                intento.estado !== "EN_PROGRESO"
            ) {

                throw new Error(
                    "No se pudo obtener un intento activo."
                );

            }

            idIntento = datos.idIntento;

            const datosPreguntas = await solicitar(
                `/intentos/${idIntento}/preguntas`
            );

            if (
                !Array.isArray(datosPreguntas.preguntas) ||
                datosPreguntas.preguntas.length === 0
            ) {

                throw new Error(
                    "La evaluacion no contiene preguntas disponibles."
                );

            }

            preguntas = datosPreguntas.preguntas.map(
                pregunta => {

                    const opciones =
                        pregunta.opciones ||
                        pregunta.opcionesRespuesta;

                    if (
                        pregunta.idPregunta == null ||
                        typeof pregunta.enunciado !== "string" ||
                        !Array.isArray(opciones) ||
                        opciones.length < 2 ||
                        opciones.some(opcion =>
                            opcion.idOpcion == null ||
                            typeof opcion.texto !== "string"
                        )
                    ) {

                        throw new Error(
                            "El formato de las preguntas no es valido."
                        );

                    }

                    return {

                        idPregunta: String(
                            pregunta.idPregunta
                        ),

                        enunciado: pregunta.enunciado,

                        opciones: opciones.map(
                            opcion => ({

                                idOpcion: String(
                                    opcion.idOpcion
                                ),

                                texto: opcion.texto

                            })
                        )

                    };

                }
            );

            respuestas = new Map();

            preguntaActual = 0;

            evaluacionActiva = true;

            elementos.totalPreguntas.textContent =
                preguntas.length;

            mostrarPantalla("examen");

            mostrarPregunta();

            ocultarMensaje();

            try {

                await cargarHistorial();

            } catch (error) {

                mostrarMensaje(
                    "El examen esta disponible, pero no se pudo actualizar el historial.",
                    "advertencia"
                );

            }

        } catch (error) {

            mostrarMensaje(
                error.message,
                "error"
            );

        } finally {

            procesando = false;

            elementos.btnIniciar.disabled = false;

            elementos.btnReintentar.disabled = false;

            actualizarProgreso();

        }

    }

    // ==========================================
    // MOSTRAR PREGUNTA ACTUAL
    // ==========================================

    function mostrarPregunta() {

        if (
            preguntaActual < 0 ||
            preguntaActual >= preguntas.length
        ) {

            return;

        }

        const pregunta =
            preguntas[preguntaActual];

        elementos.numeroPregunta.textContent =
            `Pregunta ${preguntaActual + 1} de ${preguntas.length}`;

        elementos.enunciado.textContent =
            pregunta.enunciado;

        elementos.opciones.replaceChildren();

        pregunta.opciones.forEach(opcion => {

            const etiqueta =
                document.createElement("label");

            const radio =
                document.createElement("input");

            radio.type = "radio";

            radio.name =
                `pregunta-${pregunta.idPregunta}`;

            radio.value =
                opcion.idOpcion;

            radio.checked =
                respuestas.get(
                    pregunta.idPregunta
                ) === opcion.idOpcion;

            const texto =
                document.createElement("span");

            texto.textContent =
                opcion.texto;

            radio.addEventListener(
                "change",
                () => {

                    if (
                        procesando ||
                        !evaluacionActiva
                    ) {

                        return;

                    }

                    respuestas.set(
                        pregunta.idPregunta,
                        opcion.idOpcion
                    );

                    actualizarProgreso();

                    renderizarNavegador();

                }
            );

            etiqueta.append(
                radio,
                texto
            );

            elementos.opciones.appendChild(
                etiqueta
            );

        });

        elementos.btnAnterior.disabled =
            preguntaActual === 0;

        elementos.btnSiguiente.disabled =
            preguntaActual === preguntas.length - 1;

        renderizarNavegador();

        actualizarProgreso();

    }

    // ==========================================
    // NAVEGADOR DE PREGUNTAS
    // ==========================================

    function renderizarNavegador() {

        elementos.navegador.replaceChildren();

        preguntas.forEach(
            (pregunta, indice) => {

                const boton =
                    document.createElement("button");

                boton.type = "button";

                boton.textContent =
                    indice + 1;

                const respondida =
                    respuestas.has(
                        pregunta.idPregunta
                    );

                boton.setAttribute(
                    "aria-label",
                    `Pregunta ${indice + 1}, ${respondida ? "respondida" : "pendiente"}`
                );

                if (respondida) {

                    boton.classList.add(
                        "respondida"
                    );

                }

                if (indice === preguntaActual) {

                    boton.classList.add(
                        "activa"
                    );

                    boton.setAttribute(
                        "aria-current",
                        "true"
                    );

                }

                boton.addEventListener(
                    "click",
                    () => {

                        if (
                            procesando ||
                            !evaluacionActiva
                        ) {

                            return;

                        }

                        preguntaActual = indice;

                        mostrarPregunta();

                    }
                );

                elementos.navegador.appendChild(
                    boton
                );

            }
        );

    }

    // ==========================================
    // ACTUALIZAR PROGRESO
    // ==========================================

    function actualizarProgreso() {

        const total = preguntas.length;

        const respondidas = respuestas.size;

        const porcentaje = total > 0
            ? (respondidas / total) * 100
            : 0;

        elementos.textoProgreso.textContent =
            `${respondidas} de ${total}`;

        elementos.barraProgreso.value =
            porcentaje;

        elementos.btnFinalizar.disabled =

            procesando ||

            !evaluacionActiva ||

            total === 0 ||

            respondidas !== total;

    }

    // ==========================================
    // BLOQUEAR CONTROLES DURANTE LA ENTREGA
    // ==========================================

    function bloquearExamen(bloquear) {

        elementos.opciones.disabled =
            bloquear;

        elementos.btnAnterior.disabled =
            bloquear || preguntaActual === 0;

        elementos.btnSiguiente.disabled =
            bloquear ||
            preguntaActual === preguntas.length - 1;

        elementos.navegador
            .querySelectorAll("button")
            .forEach(boton => {

                boton.disabled = bloquear;

            });

        actualizarProgreso();

    }

    // ==========================================
    // FINALIZAR EVALUACION
    // ==========================================

    async function finalizarEvaluacion() {

        if (
            procesando ||
            !evaluacionActiva ||
            !idIntento
        ) {

            return;

        }

        if (
            respuestas.size !== preguntas.length
        ) {

            mostrarMensaje(
                "Debes responder todas las preguntas.",
                "advertencia"
            );

            return;

        }

        const confirmar = window.confirm(

            "¿Deseas finalizar la evaluacion?\n\n" +

            "Una vez enviada, no podras modificar tus respuestas."

        );

        if (!confirmar) {

            return;

        }

        procesando = true;

        bloquearExamen(true);

        mostrarMensaje(
            "Enviando respuestas y calculando tu calificacion..."
        );

        try {

            const datos = await solicitar(

                `/intentos/${idIntento}/finalizar`,

                "POST",

                {

                    respuestas:
                        Object.fromEntries(respuestas)

                }

            );

            if (
                !datos.intento ||
                datos.intento.estado !== "FINALIZADO"
            ) {

                throw new Error(
                    "No se pudo confirmar la finalizacion del examen."
                );

            }

            evaluacionActiva = false;

            respuestas.clear();

            mostrarResultado(
                datos.intento
            );

            ocultarMensaje();

            try {

                await cargarHistorial();

                actualizarBotonReintentar(
                    datos.intento
                );

            } catch (error) {

                elementos.btnReintentar.hidden = true;

                mostrarMensaje(
                    "Tu resultado fue recibido, pero no se pudo actualizar el historial.",
                    "advertencia"
                );

            }

        } catch (error) {

            // Si se perdio la conexion, verificar
            // si el servidor ya guardo el resultado.

            try {

                const resultado = await solicitar(
                    `/intentos/${idIntento}/resultado`
                );

                if (
                    resultado.intento?.estado === "FINALIZADO"
                ) {

                    evaluacionActiva = false;

                    respuestas.clear();

                    mostrarResultado(
                        resultado.intento
                    );

                    elementos.btnReintentar.hidden = true;

                    mostrarMensaje(
                        "Tu evaluacion fue guardada correctamente. Recarga la pagina para actualizar el historial.",
                        "exito"
                    );

                    return;

                }

            } catch (errorConsulta) {

                console.warn(
                    "No se pudo verificar el resultado."
                );

            }

            // No reenviar automaticamente una
            // solicitud cuyo resultado es incierto.

            evaluacionActiva = false;

            mostrarMensaje(

                error.message +

                " Recarga la pagina para verificar el estado del intento antes de volver a enviarlo.",

                "error"

            );

        } finally {

            procesando = false;

            if (evaluacionActiva) {

                bloquearExamen(false);

            }

            actualizarProgreso();

        }

    }

    // ==========================================
    // MOSTRAR RESULTADO
    // ==========================================

    function mostrarResultado(intento) {

        evaluacionActiva = false;

        mostrarPantalla("resultado");

        elementos.calificacion.textContent =
            formatearCalificacion(
                intento.calificacion
            );

        elementos.estadoResultado.className =
            "resultado-estado";

        if (intento.aprobado === true) {

            elementos.estadoResultado.textContent =
                "Evaluacion aprobada";

            elementos.estadoResultado.classList.add(
                "aprobado"
            );

            elementos.mensajeResultado.textContent =
                "¡Felicidades! Has aprobado la evaluacion correctamente.";

        } else {

            elementos.estadoResultado.textContent =
                "Evaluacion no aprobada";

            elementos.estadoResultado.classList.add(
                "reprobado"
            );

            elementos.mensajeResultado.textContent =
                "Repasa los temas del curso antes de realizar otro intento.";

        }

        actualizarBotonReintentar(intento);

    }

    // ==========================================
    // CONTROLAR NUEVOS INTENTOS
    // ==========================================

    function actualizarBotonReintentar(intento) {

        elementos.btnReintentar.hidden =

            intento.aprobado === true ||

            intentosRestantes <= 0;

        if (
            intento.aprobado === false &&
            intentosRestantes === 0
        ) {

            elementos.mensajeResultado.textContent =
                "Has agotado los tres intentos permitidos para esta evaluacion.";

        }

    }

    // ==========================================
    // EVENTOS DE LOS BOTONES
    // ==========================================

    elementos.btnIniciar.addEventListener(
        "click",
        iniciarEvaluacion
    );

    elementos.btnReintentar.addEventListener(
        "click",
        iniciarEvaluacion
    );

    elementos.btnAnterior.addEventListener(
        "click",
        () => {

            if (
                !procesando &&
                evaluacionActiva &&
                preguntaActual > 0
            ) {

                preguntaActual--;

                mostrarPregunta();

            }

        }
    );

    elementos.btnSiguiente.addEventListener(
        "click",
        () => {

            if (
                !procesando &&
                evaluacionActiva &&
                preguntaActual < preguntas.length - 1
            ) {

                preguntaActual++;

                mostrarPregunta();

            }

        }
    );

    elementos.btnFinalizar.addEventListener(
        "click",
        finalizarEvaluacion
    );

    // ==========================================
    // ADVERTENCIA AL ABANDONAR EL EXAMEN
    // ==========================================

    window.addEventListener(
        "beforeunload",
        evento => {

            if (
                evaluacionActiva &&
                respuestas.size > 0
            ) {

                evento.preventDefault();

                evento.returnValue = "";

            }

        }
    );

    // ==========================================
    // INICIALIZAR INTERFAZ
    // ==========================================

    if (
        !/^[1-9]\d*$/.test(idCurso || "") ||
        !/^[1-9]\d*$/.test(idModulo || "")
    ) {

        mostrarMensaje(
            "No se pudo identificar la evaluacion.",
            "error"
        );

        return;

    }

    cargarEstadoInicial();

    console.log(
        "Modulo de evaluaciones JJM E-learning inicializado."
    );

});
