/* =====================================================
   JJM E-LEARNING
   MÓDULO DE ADMINISTRACIÓN DE USUARIOS
   Archivo: usuarios.js
===================================================== */

"use strict";


/* =====================================================
   1. INICIALIZACIÓN DEL MÓDULO
===================================================== */

document.addEventListener("DOMContentLoaded", function () {

    const moduloUsuarios = document.querySelector(
        ".usuarios-main"
    );

    // Evitar ejecutar el código en otros módulos.

    if (!moduloUsuarios) {

        return;

    }


    /* =================================================
       2. ELEMENTOS DE LA INTERFAZ
    ================================================= */

    const buscarUsuario = document.getElementById(
        "buscarUsuario"
    );

    const filtroRol = document.getElementById(
        "filtroRol"
    );

    const filtroEstado = document.getElementById(
        "filtroEstado"
    );

    const limpiarFiltros = document.getElementById(
        "limpiarFiltros"
    );

    const restablecerBusqueda = document.getElementById(
        "restablecerBusqueda"
    );

    const tablaUsuarios = document.getElementById(
        "tablaUsuarios"
    );

    const contenedorTabla = moduloUsuarios.querySelector(
        ".usuarios-tabla-wrapper"
    );

    const sinResultados = document.getElementById(
        "sinResultadosUsuarios"
    );

    const usuariosVisibles = document.getElementById(
        "usuariosVisibles"
    );

    const usuariosRegistrados = document.getElementById(
        "usuariosRegistrados"
    );


    /* =================================================
       3. VALIDACIÓN DE ELEMENTOS
    ================================================= */

    if (
        !buscarUsuario ||
        !filtroRol ||
        !filtroEstado ||
        !limpiarFiltros ||
        !sinResultados ||
        !usuariosVisibles ||
        !usuariosRegistrados
    ) {

        console.warn(
            "JJM E-learning: no se encontraron todos " +
            "los elementos del módulo de usuarios."
        );

        return;

    }


    /* =================================================
       4. OBTENER USUARIOS REGISTRADOS
    ================================================= */

    const filasUsuarios = Array.from(
        moduloUsuarios.querySelectorAll(
            ".usuario-fila"
        )
    );

    const totalUsuarios = filasUsuarios.length;


    /* =================================================
       5. NORMALIZACIÓN DE TEXTOS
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
       6. PREPARAR INFORMACIÓN PARA LA BÚSQUEDA
    ================================================= */

    const registrosUsuarios = filasUsuarios.map(
        function (fila) {

            return {

                elemento: fila,

                nombre: normalizarTexto(
                    fila.dataset.nombre
                ),

                correo: normalizarTexto(
                    fila.dataset.correo
                ),

                rol: String(
                    fila.dataset.rol ?? ""
                ).toUpperCase(),

                estado: String(
                    fila.dataset.estado ?? ""
                ).toUpperCase()

            };

        }
    );


    /* =================================================
       7. ACTUALIZAR CONTADOR DE RESULTADOS
    ================================================= */

    function actualizarContador(cantidadVisible) {

        usuariosVisibles.textContent =
            String(cantidadVisible);

        usuariosRegistrados.textContent =
            String(totalUsuarios);

    }


    /* =================================================
       8. MOSTRAR O ESCONDER LA TABLA
    ================================================= */

    function actualizarEstadoTabla(cantidadVisible) {

        // Si no existen usuarios registrados,
        // Thymeleaf mostrará su propio estado vacío.

        if (totalUsuarios === 0) {

            sinResultados.hidden = true;

            if (contenedorTabla) {

                contenedorTabla.hidden = true;

            }

            return;

        }

        const hayResultados = cantidadVisible > 0;

        if (contenedorTabla) {

            contenedorTabla.hidden = !hayResultados;

        }

        sinResultados.hidden = hayResultados;

    }


    /* =================================================
       9. APLICAR BÚSQUEDA Y FILTROS
    ================================================= */

    function aplicarFiltros() {

        const textoBusqueda = normalizarTexto(
            buscarUsuario.value
        );

        const rolSeleccionado = filtroRol.value;

        const estadoSeleccionado = filtroEstado.value;

        let cantidadVisible = 0;


        registrosUsuarios.forEach(function (usuario) {

            /* -----------------------------------------
               Buscar por nombre o correo electrónico
            ----------------------------------------- */

            const coincideBusqueda =

                textoBusqueda === "" ||

                usuario.nombre.includes(textoBusqueda) ||

                usuario.correo.includes(textoBusqueda);


            /* -----------------------------------------
               Comprobar rol
            ----------------------------------------- */

            const coincideRol =

                rolSeleccionado === "TODOS" ||

                usuario.rol === rolSeleccionado;


            /* -----------------------------------------
               Comprobar estado
            ----------------------------------------- */

            const coincideEstado =

                estadoSeleccionado === "TODOS" ||

                usuario.estado === estadoSeleccionado;


            /* -----------------------------------------
               Combinar los tres filtros
            ----------------------------------------- */

            const mostrarUsuario =

                coincideBusqueda &&

                coincideRol &&

                coincideEstado;


            /* -----------------------------------------
               Actualizar visibilidad
            ----------------------------------------- */

            usuario.elemento.hidden = !mostrarUsuario;


            if (mostrarUsuario) {

                cantidadVisible++;

            }

        });


        actualizarContador(cantidadVisible);

        actualizarEstadoTabla(cantidadVisible);

        actualizarBotonLimpiar();

    }


    /* =================================================
       10. ESTADO DEL BOTÓN LIMPIAR
    ================================================= */

    function actualizarBotonLimpiar() {

        const existenFiltros =

            buscarUsuario.value !== "" ||

            filtroRol.value !== "TODOS" ||

            filtroEstado.value !== "TODOS";


        limpiarFiltros.disabled = !existenFiltros;

    }


    /* =================================================
       11. RESTABLECER FILTROS
    ================================================= */

    function restablecerFiltros(enfocarBuscador = true) {

        buscarUsuario.value = "";

        filtroRol.value = "TODOS";

        filtroEstado.value = "TODOS";


        aplicarFiltros();


        if (enfocarBuscador) {

            buscarUsuario.focus();

        }

    }


    /* =================================================
       12. EVENTO DE BÚSQUEDA INSTANTÁNEA
    ================================================= */

    buscarUsuario.addEventListener(

        "input",

        aplicarFiltros

    );


    /* =================================================
       13. EVENTO DEL FILTRO POR ROL
    ================================================= */

    filtroRol.addEventListener(

        "change",

        aplicarFiltros

    );


    /* =================================================
       14. EVENTO DEL FILTRO POR ESTADO
    ================================================= */

    filtroEstado.addEventListener(

        "change",

        aplicarFiltros

    );


    /* =================================================
       15. BOTÓN LIMPIAR FILTROS
    ================================================= */

    limpiarFiltros.addEventListener(

        "click",

        function () {

            restablecerFiltros();

        }

    );


    /* =================================================
       16. BOTÓN RESTABLECER BÚSQUEDA
    ================================================= */

    if (restablecerBusqueda) {

        restablecerBusqueda.addEventListener(

            "click",

            function () {

                restablecerFiltros();

            }

        );

    }


    /* =================================================
       17. LIMPIAR BÚSQUEDA CON LA TECLA ESCAPE
    ================================================= */

    buscarUsuario.addEventListener(

        "keydown",

        function (evento) {

            if (

                evento.key === "Escape" &&

                buscarUsuario.value !== ""

            ) {

                evento.preventDefault();

                buscarUsuario.value = "";

                aplicarFiltros();

            }

        }

    );


    /* =================================================
       18. ESTADO SIN USUARIOS REGISTRADOS
    ================================================= */

    if (totalUsuarios === 0) {

        buscarUsuario.disabled = true;

        filtroRol.disabled = true;

        filtroEstado.disabled = true;

        limpiarFiltros.disabled = true;

        actualizarContador(0);

        actualizarEstadoTabla(0);

        return;

    }


    /* =================================================
       19. VALIDAR EXISTENCIA DE LA TABLA
    ================================================= */

    if (!tablaUsuarios || !contenedorTabla) {

        console.warn(
            "JJM E-learning: no se encontró " +
            "la tabla de usuarios."
        );

        return;

    }


    /* =================================================
       20. RESTAURACIÓN DESDE EL NAVEGADOR
    ================================================= */

    window.addEventListener(

        "pageshow",

        function () {

            aplicarFiltros();

        }

    );


    /* =================================================
       21. EJECUCIÓN INICIAL
    ================================================= */

    aplicarFiltros();

});


/* =====================================================
   FIN DEL ARCHIVO USUARIOS.JS
===================================================== */