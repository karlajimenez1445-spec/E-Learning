/* =====================================================
   JJM E-LEARNING
   MODULO ADMINISTRATIVO
   DETALLE DEL INSTRUCTOR
   Archivo: instructor-detalle.js
===================================================== */

"use strict";

document.addEventListener("DOMContentLoaded", function () {

    /* =================================================
       1. VERIFICAR EL MODULO
    ================================================= */

    const moduloDetalle = document.querySelector(
        ".instructor-detalle-main"
    );

    if (!moduloDetalle) {
        return;
    }


    /* =================================================
       2. ELEMENTOS DEL DOM
    ================================================= */

    const buscarCurso = document.getElementById(
        "buscarCursoInstructor"
    );

    const limpiarBusqueda = document.getElementById(
        "limpiarBusquedaCurso"
    );

    const restablecerBusqueda = document.getElementById(
        "restablecerBusquedaCurso"
    );

    const listaCursos = document.getElementById(
        "listaCursosInstructor"
    );

    const sinResultados = document.getElementById(
        "sinResultadosCursos"
    );

    const cursosVisibles = document.getElementById(
        "cursosVisibles"
    );

    const tarjetasCursos = Array.from(
        moduloDetalle.querySelectorAll(
            ".detalle-curso-card"
        )
    );


    /* =================================================
       3. NORMALIZAR TEXTO
    ================================================= */

    function normalizarTexto(texto) {

        return String(texto ?? "")
            .normalize("NFD")
            .replace(/[\u0300-\u036f]/g, "")
            .toLowerCase()
            .trim()
            .replace(/\s+/g, " ");

    }


    /* =================================================
       4. ACTUALIZAR CONTADOR DE CURSOS
    ================================================= */

    function actualizarContador(total) {

        if (cursosVisibles) {

            cursosVisibles.textContent = String(total);

        }

    }


    /* =================================================
       5. FILTRAR CURSOS
    ================================================= */

    function filtrarCursos() {

        if (!buscarCurso || !listaCursos) {

            return;

        }

        const terminoBusqueda = normalizarTexto(
            buscarCurso.value
        );

        const palabrasBusqueda = terminoBusqueda
            .split(" ")
            .filter(Boolean);

        let totalVisibles = 0;

        tarjetasCursos.forEach(function (tarjeta) {

            const nombreCurso = normalizarTexto(
                tarjeta.dataset.nombre
            );

            const categoriaCurso = normalizarTexto(
                tarjeta.dataset.categoria
            );

            const textoCurso =
                nombreCurso + " " + categoriaCurso;

            const coincide = palabrasBusqueda.every(
                function (palabra) {

                    return textoCurso.includes(palabra);

                }
            );

            tarjeta.hidden = !coincide;

            if (coincide) {

                totalVisibles++;

            }

        });


        /* ACTUALIZAR CONTADOR */

        actualizarContador(totalVisibles);


        /* MOSTRAR U OCULTAR LISTADO */

        listaCursos.hidden = totalVisibles === 0;


        /* MOSTRAR MENSAJE SIN RESULTADOS */

        if (sinResultados) {

            sinResultados.hidden = !(
                tarjetasCursos.length > 0 &&
                totalVisibles === 0
            );

        }

    }


    /* =================================================
       6. LIMPIAR BUSQUEDA
    ================================================= */

    function limpiarFiltros() {

        if (!buscarCurso) {

            return;

        }

        buscarCurso.value = "";

        filtrarCursos();

        buscarCurso.focus();

    }


    /* =================================================
       7. EVENTO DEL BUSCADOR
    ================================================= */

    if (buscarCurso) {

        buscarCurso.addEventListener(
            "input",
            filtrarCursos
        );

        buscarCurso.addEventListener(
            "keydown",
            function (evento) {

                if (evento.key === "Escape") {

                    evento.preventDefault();

                    limpiarFiltros();

                }

            }
        );

    }


    /* =================================================
       8. BOTON LIMPIAR
    ================================================= */

    if (limpiarBusqueda) {

        limpiarBusqueda.addEventListener(
            "click",
            limpiarFiltros
        );

    }


    /* =================================================
       9. BOTON RESTABLECER BUSQUEDA
    ================================================= */

    if (restablecerBusqueda) {

        restablecerBusqueda.addEventListener(
            "click",
            limpiarFiltros
        );

    }


    /* =================================================
       10. MANEJO DE IMAGENES NO DISPONIBLES
    ================================================= */

    function mostrarImagenAlternativa(imagen) {

        const contenedor = imagen.closest(
            ".detalle-curso-imagen"
        );

        if (!contenedor) {

            return;

        }

        imagen.hidden = true;

        const placeholderExistente =
            contenedor.querySelector(
                ".detalle-curso-imagen-placeholder"
            );

        if (placeholderExistente) {

            placeholderExistente.hidden = false;

            return;

        }

        const placeholder = document.createElement(
            "div"
        );

        placeholder.className =
            "detalle-curso-imagen-placeholder";

        placeholder.setAttribute(
            "role",
            "img"
        );

        placeholder.setAttribute(
            "aria-label",
            "Imagen del curso no disponible"
        );

        const icono = document.createElement("i");

        icono.className =
            "fa-solid fa-book-open";

        icono.setAttribute(
            "aria-hidden",
            "true"
        );

        placeholder.appendChild(icono);

        contenedor.insertBefore(
            placeholder,
            imagen
        );

    }


    /* =================================================
       11. VERIFICAR IMAGENES DE LOS CURSOS
    ================================================= */

    const imagenesCursos = moduloDetalle.querySelectorAll(
        ".detalle-curso-imagen img"
    );

    imagenesCursos.forEach(function (imagen) {

        imagen.addEventListener(
            "error",
            function () {

                mostrarImagenAlternativa(imagen);

            },
            { once: true }
        );

        /*
         * Verificar si la imagen fallo antes
         * de que JavaScript se inicializara.
         */

        if (
            imagen.complete &&
            imagen.naturalWidth === 0
        ) {

            mostrarImagenAlternativa(imagen);

        }

    });


    /* =================================================
       12. INICIALIZAR LISTADO
    ================================================= */

    if (buscarCurso && listaCursos) {

        filtrarCursos();

    } else {

        actualizarContador(
            tarjetasCursos.length
        );

    }


    /* =================================================
       13. MENSAJES DE CONFIRMACION
    ================================================= */

    console.info(
        "JJM E-learning: módulo de detalle del instructor inicializado correctamente."
    );

    console.info(
        "JJM E-learning: cursos asignados encontrados:",
        tarjetasCursos.length
    );

});