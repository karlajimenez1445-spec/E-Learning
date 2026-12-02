/* =====================================================
   JJM E-LEARNING
   MODULO ADMINISTRATIVO DE INSTRUCTORES
   Archivo: instructores.js
===================================================== */

"use strict";

document.addEventListener("DOMContentLoaded", function () {

    /* =================================================
       1. ELEMENTOS PRINCIPALES
    ================================================= */

    const modulo = document.querySelector(".instructores-main");

    if (!modulo) {

        return;

    }

    /* =================================================
       2. ELEMENTOS DE BUSQUEDA Y FILTROS
    ================================================= */

    const buscarInstructor =
        document.getElementById("buscarInstructor");

    const filtroEstado =
        document.getElementById("filtroEstadoInstructor");

    const btnLimpiarFiltros =
        document.getElementById("limpiarFiltrosInstructor");

    const btnRestablecerBusqueda =
        document.getElementById("restablecerBusquedaInstructor");

    const tablaInstructores =
        document.getElementById("tablaInstructores");

    const tablaWrapper =
        document.querySelector(".instructores-tabla-wrapper");

    const filasInstructores =
        Array.from(
            document.querySelectorAll(".instructor-fila")
        );

    const sinResultados =
        document.getElementById("sinResultadosInstructores");

    const instructoresVisibles =
        document.getElementById("instructoresVisibles");

    const instructoresRegistrados =
        document.getElementById("instructoresRegistrados");


    /* =================================================
       3. ELEMENTOS DEL FORMULARIO MODAL
    ================================================= */

    const modalInstructor =
        document.getElementById("modalInstructor");

    const btnNuevoInstructor =
        document.getElementById("btnNuevoInstructor");

    const btnCerrarModal =
        document.getElementById("cerrarModalInstructor");

    const btnCancelarRegistro =
        document.getElementById("cancelarRegistroInstructor");

    const formRegistro =
        document.getElementById("formRegistroInstructor");

    const nombreInstructor =
        document.getElementById("nombreInstructor");

    const correoInstructor =
        document.getElementById("correoInstructor");

    const passwordInstructor =
        document.getElementById("passwordInstructor");

    const confirmarPassword =
        document.getElementById("confirmarPasswordInstructor");

    const errorPassword =
        document.getElementById("errorPasswordInstructor");

    const btnGuardarInstructor =
        document.getElementById("guardarInstructor");

    const botonesPassword =
        document.querySelectorAll(
            ".instructores-toggle-password"
        );

    let formularioEnviado = false;

    let elementoAnterior = null;

    const contenidoOriginalBoton =
        btnGuardarInstructor
            ? btnGuardarInstructor.innerHTML
            : "";


    /* =================================================
       4. NORMALIZAR TEXTO
       Permite buscar sin importar mayusculas o acentos
    ================================================= */

    function normalizarTexto(texto) {

        return String(texto || "")
            .normalize("NFD")
            .replace(/[\u0300-\u036f]/g, "")
            .toLowerCase()
            .trim()
            .replace(/\s+/g, " ");

    }


    /* =================================================
       5. APLICAR FILTROS
    ================================================= */

    function aplicarFiltros() {

        const textoBusqueda = normalizarTexto(

            buscarInstructor
                ? buscarInstructor.value
                : ""

        );

        const estadoSeleccionado = filtroEstado
            ? filtroEstado.value
            : "TODOS";

        const palabrasBusqueda = textoBusqueda
            .split(" ")
            .filter(Boolean);

        let totalVisibles = 0;

        filasInstructores.forEach(function (fila) {

            const nombre = normalizarTexto(
                fila.dataset.nombre
            );

            const correo = normalizarTexto(
                fila.dataset.correo
            );

            const estado = String(
                fila.dataset.estado || ""
            ).toUpperCase();

            const textoInstructor =
                nombre + " " + correo;

            const coincideBusqueda =
                palabrasBusqueda.every(function (palabra) {

                    return textoInstructor.includes(palabra);

                });

            const coincideEstado =

                estadoSeleccionado === "TODOS"

                || estado === estadoSeleccionado;

            const mostrar =

                coincideBusqueda && coincideEstado;

            fila.hidden = !mostrar;

            if (mostrar) {

                totalVisibles++;

            }

        });


        /* ACTUALIZAR CONTADORES */

        if (instructoresVisibles) {

            instructoresVisibles.textContent =
                String(totalVisibles);

        }

        if (instructoresRegistrados) {

            instructoresRegistrados.textContent =
                String(filasInstructores.length);

        }


        /* MOSTRAR U OCULTAR TABLA */

        if (tablaWrapper) {

            tablaWrapper.hidden =
                totalVisibles === 0;

        }


        /* MOSTRAR MENSAJE SIN RESULTADOS */

        if (sinResultados) {

            sinResultados.hidden =

                filasInstructores.length === 0

                || totalVisibles > 0;

        }

    }


    /* =================================================
       6. LIMPIAR FILTROS
    ================================================= */

    function limpiarFiltros() {

        if (buscarInstructor) {

            buscarInstructor.value = "";

        }

        if (filtroEstado) {

            filtroEstado.value = "TODOS";

        }

        aplicarFiltros();

        if (buscarInstructor) {

            buscarInstructor.focus();

        }

    }


    /* =================================================
       7. EVENTOS DE BUSQUEDA
    ================================================= */

    if (buscarInstructor) {

        buscarInstructor.addEventListener(
            "input",
            aplicarFiltros
        );

        buscarInstructor.addEventListener(
            "search",
            aplicarFiltros
        );

    }

    if (filtroEstado) {

        filtroEstado.addEventListener(
            "change",
            aplicarFiltros
        );

    }

    if (btnLimpiarFiltros) {

        btnLimpiarFiltros.addEventListener(
            "click",
            limpiarFiltros
        );

    }

    if (btnRestablecerBusqueda) {

        btnRestablecerBusqueda.addEventListener(
            "click",
            limpiarFiltros
        );

    }


    /* =================================================
       8. RESTABLECER BOTON DE REGISTRO
    ================================================= */

    function restablecerBotonRegistro() {

        formularioEnviado = false;

        if (!btnGuardarInstructor) {

            return;

        }

        btnGuardarInstructor.disabled = false;

        btnGuardarInstructor.innerHTML =
            contenidoOriginalBoton;

        if (formRegistro) {

            formRegistro.removeAttribute("aria-busy");

        }

    }


    /* =================================================
       9. RESTABLECER VISIBILIDAD DE CONTRASENAS
    ================================================= */

    function restablecerVisibilidadPassword() {

        botonesPassword.forEach(function (boton) {

            const idCampo =
                boton.dataset.passwordTarget;

            const campo =
                document.getElementById(idCampo);

            if (campo) {

                campo.type = "password";

            }

            boton.setAttribute(
                "aria-pressed",
                "false"
            );

            boton.setAttribute(
                "aria-label",

                idCampo === "confirmarPasswordInstructor"
                    ? "Mostrar confirmación de contraseña"
                    : "Mostrar contraseña"
            );

            const icono =
                boton.querySelector("i");

            if (icono) {

                icono.classList.remove("fa-eye-slash");

                icono.classList.add("fa-eye");

            }

        });

    }


    /* =================================================
       10. LIMPIAR VALIDACIONES
    ================================================= */

    function limpiarValidaciones() {

        if (!formRegistro) {

            return;

        }

        const campos = formRegistro.querySelectorAll(
            "input:not([type='hidden'])"
        );

        campos.forEach(function (campo) {

            campo.setCustomValidity("");

            campo.removeAttribute("aria-invalid");

            campo.classList.remove("is-invalid");

        });

        if (errorPassword) {

            errorPassword.hidden = true;

            errorPassword.textContent =
                "Las contraseñas no coinciden.";

        }

    }


    /* =================================================
       11. LIMPIAR FORMULARIO
    ================================================= */

    function limpiarFormulario() {

        if (!formRegistro) {

            return;

        }

        formRegistro.reset();

        /*
         * Se limpian expresamente los campos porque
         * Thymeleaf puede haber conservado el nombre
         * y correo despues de un error del servidor.
         */

        [
            nombreInstructor,
            correoInstructor,
            passwordInstructor,
            confirmarPassword

        ].forEach(function (campo) {

            if (campo) {

                campo.value = "";

            }

        });

        limpiarValidaciones();

        restablecerVisibilidadPassword();

        restablecerBotonRegistro();

        if (modalInstructor) {

            const alertaServidor =
                modalInstructor.querySelector(
                    ".instructores-alert.alerta-error"
                );

            if (alertaServidor) {

                alertaServidor.hidden = true;

            }

        }

    }


    /* =================================================
       12. ABRIR FORMULARIO MODAL
    ================================================= */

    function abrirModal(conservarDatos = false) {

        if (!modalInstructor || modalInstructor.open) {

            return;

        }

        elementoAnterior = document.activeElement;

        if (!conservarDatos) {

            limpiarFormulario();

        } else {

            /*
             * Si existe un error del servidor,
             * conservar nombre y correo.
             * Las contrasenas nunca se conservan.
             */

            if (passwordInstructor) {

                passwordInstructor.value = "";

            }

            if (confirmarPassword) {

                confirmarPassword.value = "";

            }

            limpiarValidaciones();

            restablecerVisibilidadPassword();

            restablecerBotonRegistro();

        }

        modalInstructor.showModal();

        const campoInicial = conservarDatos
            ? passwordInstructor
            : nombreInstructor;

        if (campoInicial) {

            campoInicial.focus();

        }

    }


    /* =================================================
       13. CERRAR FORMULARIO MODAL
    ================================================= */

    function cerrarModal() {

        if (!modalInstructor || formularioEnviado) {

            return;

        }

        if (modalInstructor.open) {

            modalInstructor.close();

        }

    }


    /* =================================================
       14. EVENTOS DEL MODAL
    ================================================= */

    if (btnNuevoInstructor) {

        btnNuevoInstructor.addEventListener(
            "click",
            function () {

                abrirModal(false);

            }
        );

    }

    if (btnCerrarModal) {

        btnCerrarModal.addEventListener(
            "click",
            cerrarModal
        );

    }

    if (btnCancelarRegistro) {

        btnCancelarRegistro.addEventListener(
            "click",
            cerrarModal
        );

    }

    if (modalInstructor) {

        /* CERRAR CON LA TECLA ESCAPE */

        modalInstructor.addEventListener(
            "cancel",
            function (evento) {

                evento.preventDefault();

                cerrarModal();

            }
        );


        /* RESTABLECER FORMULARIO AL CERRAR */

        modalInstructor.addEventListener(
            "close",
            function () {

                limpiarFormulario();

                if (

                    elementoAnterior

                    && elementoAnterior !== document.body

                    && elementoAnterior.isConnected

                    && typeof elementoAnterior.focus === "function"

                ) {

                    elementoAnterior.focus();

                } else if (btnNuevoInstructor) {

                    btnNuevoInstructor.focus();

                }

                elementoAnterior = null;

            }
        );

    }


    /* =================================================
       15. MOSTRAR Y OCULTAR CONTRASENAS
    ================================================= */

    botonesPassword.forEach(function (boton) {

        boton.addEventListener(
            "click",
            function () {

                const idCampo =
                    boton.dataset.passwordTarget;

                const campo =
                    document.getElementById(idCampo);

                if (!campo) {

                    return;

                }

                const mostrar =
                    campo.type === "password";

                campo.type = mostrar
                    ? "text"
                    : "password";

                boton.setAttribute(

                    "aria-pressed",

                    String(mostrar)

                );

                const descripcion =

                    idCampo === "confirmarPasswordInstructor"

                    ? "confirmación de contraseña"

                    : "contraseña";

                boton.setAttribute(

                    "aria-label",

                    (mostrar ? "Ocultar " : "Mostrar ")

                    + descripcion

                );

                const icono =
                    boton.querySelector("i");

                if (icono) {

                    icono.classList.toggle(
                        "fa-eye",
                        !mostrar
                    );

                    icono.classList.toggle(
                        "fa-eye-slash",
                        mostrar
                    );

                }

            }
        );

    });


    /* =================================================
       16. VALIDAR LONGITUD DE CONTRASENA EN BYTES
       BCrypt admite hasta 72 bytes
    ================================================= */

    function obtenerBytes(texto) {

        return new TextEncoder()
            .encode(texto)
            .length;

    }


    function validarLongitudPassword() {

        if (!passwordInstructor) {

            return true;

        }

        const password =
            passwordInstructor.value;

        passwordInstructor.setCustomValidity("");

        if (password.length === 0) {

            passwordInstructor.removeAttribute(
                "aria-invalid"
            );

            return true;

        }

        if (password.length < 8) {

            passwordInstructor.setCustomValidity(
                "La contraseña debe tener al menos 8 caracteres."
            );

            passwordInstructor.setAttribute(
                "aria-invalid",
                "true"
            );

            return false;

        }

        if (obtenerBytes(password) > 72) {

            passwordInstructor.setCustomValidity(
                "La contraseña no puede superar los 72 bytes."
            );

            passwordInstructor.setAttribute(
                "aria-invalid",
                "true"
            );

            return false;

        }

        passwordInstructor.removeAttribute(
            "aria-invalid"
        );

        return true;

    }


    /* =================================================
       17. VALIDAR COINCIDENCIA DE CONTRASENAS
    ================================================= */

    function validarCoincidenciaPassword(
        mostrarError = false
    ) {

        if (!passwordInstructor || !confirmarPassword) {

            return true;

        }

        const password =
            passwordInstructor.value;

        const confirmacion =
            confirmarPassword.value;

        confirmarPassword.setCustomValidity("");

        if (!confirmacion && !mostrarError) {

            confirmarPassword.removeAttribute(
                "aria-invalid"
            );

            confirmarPassword.classList.remove(
                "is-invalid"
            );

            if (errorPassword) {

                errorPassword.hidden = true;

            }

            return true;

        }

        const coinciden =
            password === confirmacion;

        if (!coinciden) {

            confirmarPassword.setCustomValidity(
                "Las contraseñas no coinciden."
            );

            confirmarPassword.setAttribute(
                "aria-invalid",
                "true"
            );

            confirmarPassword.classList.add(
                "is-invalid"
            );

            if (errorPassword) {

                errorPassword.textContent =
                    "Las contraseñas no coinciden.";

                errorPassword.hidden = false;

            }

            return false;

        }

        confirmarPassword.removeAttribute(
            "aria-invalid"
        );

        confirmarPassword.classList.remove(
            "is-invalid"
        );

        if (errorPassword) {

            errorPassword.hidden = true;

        }

        return true;

    }


    /* =================================================
       18. EVENTOS DE VALIDACION DE CONTRASENAS
    ================================================= */

    if (passwordInstructor) {

        passwordInstructor.addEventListener(
            "input",
            function () {

                validarLongitudPassword();

                validarCoincidenciaPassword();

            }
        );

    }

    if (confirmarPassword) {

        confirmarPassword.addEventListener(
            "input",
            function () {

                validarCoincidenciaPassword();

            }
        );

        confirmarPassword.addEventListener(
            "blur",
            function () {

                validarCoincidenciaPassword();

            }
        );

    }


    /* =================================================
       19. VALIDAR NOMBRE COMPLETO
    ================================================= */

    function validarNombre() {

        if (!nombreInstructor) {

            return true;

        }

        const nombre =
            nombreInstructor.value.trim();

        nombreInstructor.setCustomValidity("");

        if (nombre.length < 3) {

            nombreInstructor.setCustomValidity(
                "Escribe un nombre de al menos 3 caracteres."
            );

            nombreInstructor.setAttribute(
                "aria-invalid",
                "true"
            );

            return false;

        }

        if (nombre.length > 150) {

            nombreInstructor.setCustomValidity(
                "El nombre no puede superar los 150 caracteres."
            );

            nombreInstructor.setAttribute(
                "aria-invalid",
                "true"
            );

            return false;

        }

        nombreInstructor.removeAttribute(
            "aria-invalid"
        );

        return true;

    }

    if (nombreInstructor) {

        nombreInstructor.addEventListener(
            "input",
            function () {

                nombreInstructor.setCustomValidity("");

                nombreInstructor.removeAttribute(
                    "aria-invalid"
                );

            }
        );

    }


    /* =================================================
       20. VALIDAR CORREO ELECTRONICO
    ================================================= */

    function validarCorreo() {

        if (!correoInstructor) {

            return true;

        }

        const correo =
            correoInstructor.value.trim();

        correoInstructor.setCustomValidity("");

        const formatoCorreo =
            /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

        if (

            !formatoCorreo.test(correo)

            || correo.length > 150

        ) {

            correoInstructor.setCustomValidity(
                "Escribe un correo electrónico válido."
            );

            correoInstructor.setAttribute(
                "aria-invalid",
                "true"
            );

            return false;

        }

        correoInstructor.removeAttribute(
            "aria-invalid"
        );

        return true;

    }

    if (correoInstructor) {

        correoInstructor.addEventListener(
            "input",
            function () {

                correoInstructor.setCustomValidity("");

                correoInstructor.removeAttribute(
                    "aria-invalid"
                );

            }
        );

    }


    /* =================================================
       21. VALIDAR Y ENVIAR FORMULARIO
    ================================================= */

    if (formRegistro) {

        formRegistro.addEventListener(
            "submit",
            function (evento) {

                /* EVITAR ENVIOS DUPLICADOS */

                if (formularioEnviado) {

                    evento.preventDefault();

                    return;

                }


                /* NORMALIZAR DATOS */

                if (nombreInstructor) {

                    nombreInstructor.value =
                        nombreInstructor.value.trim();

                }

                if (correoInstructor) {

                    correoInstructor.value =
                        correoInstructor.value
                            .trim()
                            .toLowerCase();

                }


                /* VALIDAR TODOS LOS CAMPOS */

                const nombreValido =
                    validarNombre();

                const correoValido =
                    validarCorreo();

                const passwordValido =
                    validarLongitudPassword();

                const passwordsCoinciden =
                    validarCoincidenciaPassword(true);

                const formularioValido =

                    nombreValido

                    && correoValido

                    && passwordValido

                    && passwordsCoinciden

                    && formRegistro.checkValidity();


                /* DETENER ENVIO SI EXISTEN ERRORES */

                if (!formularioValido) {

                    evento.preventDefault();

                    formRegistro.reportValidity();

                    return;

                }


                /* BLOQUEAR ENVIOS ADICIONALES */

                formularioEnviado = true;

                formRegistro.setAttribute(
                    "aria-busy",
                    "true"
                );

                if (btnGuardarInstructor) {

                    btnGuardarInstructor.disabled = true;

                    btnGuardarInstructor.innerHTML =

                        '<i class="fa-solid fa-spinner fa-spin"></i>'

                        + ' Registrando instructor...';

                }

                /*
                 * No se deshabilitan los campos de texto.
                 * Spring Boot necesita recibir sus valores.
                 *
                 * El formulario se envia normalmente
                 * mediante POST y conserva el token CSRF
                 * generado por Thymeleaf.
                 */

            }
        );

    }


    /* =================================================
       22. RESTABLECER ESTADO AL VOLVER A LA PAGINA
    ================================================= */

    window.addEventListener(
        "pageshow",
        function (evento) {

            restablecerBotonRegistro();

            aplicarFiltros();

            if (evento.persisted) {

                if (passwordInstructor) {

                    passwordInstructor.value = "";

                }

                if (confirmarPassword) {

                    confirmarPassword.value = "";

                }

                limpiarValidaciones();

                restablecerVisibilidadPassword();

            }

        }
    );


    /* =================================================
       23. REABRIR MODAL SI EL SERVIDOR DEVUELVE ERROR
    ================================================= */

    if (modalInstructor) {

        const abrirFormulario =

            modalInstructor.dataset.abrir === "true";

        if (abrirFormulario) {

            abrirModal(true);

        }

    }


    /* =================================================
       24. INICIALIZACION DEL MODULO
    ================================================= */

    aplicarFiltros();

    console.info(
        "JJM E-learning: módulo de Instructores inicializado correctamente."
    );

});