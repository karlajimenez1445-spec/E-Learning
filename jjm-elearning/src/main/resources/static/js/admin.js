/* ==================================================
   JJM E-LEARNING
   PANEL ADMINISTRATIVO
   Archivo: admin.js
================================================== */

"use strict";

document.addEventListener("DOMContentLoaded", function () {

    /* ==================================================
       1. ELEMENTOS PRINCIPALES
    ================================================== */

    const body = document.body;

    const sidebar = document.getElementById("adminSidebar");

    const sidebarOverlay = document.getElementById("sidebarOverlay");

    const sidebarClose = document.getElementById("sidebarClose");

    const menuToggle = document.getElementById("menuToggle");

    const adminLayout = document.getElementById("adminLayout");

    const mobileNavigation = document.getElementById("mobileNavigation");


    /* ==================================================
       2. VALIDACION DE ELEMENTOS
    ================================================== */

    if (!body.classList.contains("admin-body")) {

        return;
    }

    if (
        !sidebar ||
        !sidebarOverlay ||
        !sidebarClose ||
        !menuToggle ||
        !adminLayout ||
        !mobileNavigation
    ) {

        console.warn(
            "JJM E-learning: faltan elementos del panel administrativo."
        );

        return;
    }


    /* ==================================================
       3. CONFIGURACION RESPONSIVE
    ================================================== */

    const tabletMedia = window.matchMedia(
        "(max-width: 900px)"
    );

    const mobileMedia = window.matchMedia(
        "(max-width: 600px)"
    );

    let menuAbierto = false;

    let elementoAnterior = null;


    /* ==================================================
       4. ABRIR MENU LATERAL
    ================================================== */

    function abrirMenu() {

        if (!tabletMedia.matches || menuAbierto) {

            return;
        }

        elementoAnterior = document.activeElement;

        menuAbierto = true;

        sidebar.inert = false;

        sidebar.removeAttribute("aria-hidden");

        sidebar.classList.add("is-open");

        sidebarOverlay.hidden = false;

        sidebarOverlay.setAttribute(
            "aria-hidden",
            "true"
        );

        body.classList.add("sidebar-open");

        menuToggle.setAttribute(
            "aria-expanded",
            "true"
        );

        menuToggle.setAttribute(
            "aria-label",
            "Cerrar menú"
        );

        sidebar.setAttribute(
            "role",
            "dialog"
        );

        sidebar.setAttribute(
            "aria-modal",
            "true"
        );

        sidebar.setAttribute(
            "aria-label",
            "Menú administrativo"
        );

        sidebarClose.focus();

        adminLayout.inert = true;

        mobileNavigation.inert = true;
    }


    /* ==================================================
       5. CERRAR MENU LATERAL
    ================================================== */

    function cerrarMenu(restaurarFoco = true) {

        const estabaAbierto = menuAbierto;

        menuAbierto = false;

        adminLayout.inert = false;

        mobileNavigation.inert = false;

        menuToggle.setAttribute(
            "aria-expanded",
            "false"
        );

        menuToggle.setAttribute(
            "aria-label",
            "Abrir menú"
        );

        if (
            restaurarFoco &&
            estabaAbierto &&
            tabletMedia.matches
        ) {

            if (
                elementoAnterior instanceof HTMLElement &&
                elementoAnterior.isConnected &&
                elementoAnterior.getClientRects().length > 0
            ) {

                elementoAnterior.focus();

            } else {

                menuToggle.focus();
            }
        }

        sidebar.classList.remove("is-open");

        sidebarOverlay.hidden = true;

        body.classList.remove("sidebar-open");

        sidebar.removeAttribute("role");

        sidebar.removeAttribute("aria-modal");

        sidebar.removeAttribute("aria-label");

        if (tabletMedia.matches) {

            if (sidebar.contains(document.activeElement)) {

                menuToggle.focus();
            }

            sidebar.inert = true;

            sidebar.setAttribute(
                "aria-hidden",
                "true"
            );

        } else {

            sidebar.inert = false;

            sidebar.removeAttribute("aria-hidden");
        }

        elementoAnterior = null;
    }


    /* ==================================================
       6. ALTERNAR MENU LATERAL
    ================================================== */

    function alternarMenu() {

        if (menuAbierto) {

            cerrarMenu();

        } else {

            abrirMenu();
        }
    }


    /* ==================================================
       7. EVENTOS DE LOS BOTONES
    ================================================== */

    menuToggle.addEventListener(
        "click",
        alternarMenu
    );

    sidebarClose.addEventListener(
        "click",
        function () {

            cerrarMenu();
        }
    );

    sidebarOverlay.addEventListener(
        "click",
        function () {

            cerrarMenu();
        }
    );


    /* ==================================================
       8. ACTUALIZAR DISEÑO RESPONSIVE
    ================================================== */

    function actualizarResponsive() {

        const esTableta = tabletMedia.matches;

        const esCelular = mobileMedia.matches;

        menuToggle.hidden = !esTableta;

        sidebarClose.hidden = !esTableta;

        if (!esTableta) {

            cerrarMenu(false);

            sidebar.inert = false;

            sidebar.removeAttribute("aria-hidden");

        } else if (!menuAbierto) {

            cerrarMenu(false);
        }

        mobileNavigation.hidden = !esCelular;

        body.classList.toggle(
            "mobile-nav-enabled",
            esCelular
        );

        mobileNavigation.inert = menuAbierto;

        adminLayout.inert = menuAbierto;
    }


    /* ==================================================
       9. DETECTAR CAMBIOS DE PANTALLA
    ================================================== */

    tabletMedia.addEventListener(
        "change",
        actualizarResponsive
    );

    mobileMedia.addEventListener(
        "change",
        actualizarResponsive
    );


    /* ==================================================
       10. ELEMENTOS NAVEGABLES CON TECLADO
    ================================================== */

    function obtenerElementosNavegables() {

        const selector = [

            "a[href]",

            "button:not([disabled])",

            "input:not([disabled])",

            "select:not([disabled])",

            "textarea:not([disabled])",

            '[tabindex]:not([tabindex="-1"])'

        ].join(",");

        return Array.from(
            sidebar.querySelectorAll(selector)
        ).filter(function (elemento) {

            return (

                !elemento.hidden &&

                elemento.tabIndex >= 0 &&

                elemento.getClientRects().length > 0 &&

                !elemento.closest("[inert]")

            );
        });
    }


    /* ==================================================
       11. ACCESIBILIDAD MEDIANTE TECLADO
    ================================================== */

    document.addEventListener(
        "keydown",
        function (evento) {

            if (!menuAbierto) {

                return;
            }

            /* CERRAR CON ESCAPE */

            if (evento.key === "Escape") {

                evento.preventDefault();

                cerrarMenu();

                return;
            }

            /* MANTENER EL FOCO DENTRO DEL MENU */

            if (evento.key === "Tab") {

                const elementos =
                    obtenerElementosNavegables();

                if (elementos.length === 0) {

                    evento.preventDefault();

                    return;
                }

                const primero = elementos[0];

                const ultimo =
                    elementos[elementos.length - 1];

                if (
                    !sidebar.contains(
                        document.activeElement
                    )
                ) {

                    evento.preventDefault();

                    primero.focus();

                    return;
                }

                if (
                    evento.shiftKey &&
                    document.activeElement === primero
                ) {

                    evento.preventDefault();

                    ultimo.focus();

                } else if (
                    !evento.shiftKey &&
                    document.activeElement === ultimo
                ) {

                    evento.preventDefault();

                    primero.focus();
                }
            }
        }
    );


    /* ==================================================
       12. CERRAR MENU AL NAVEGAR
    ================================================== */

    const enlacesSidebar = sidebar.querySelectorAll(
        ".admin-nav-link[href], .admin-brand-link[href]"
    );

    enlacesSidebar.forEach(function (enlace) {

        enlace.addEventListener(
            "click",
            function (evento) {

                if (
                    evento.ctrlKey ||
                    evento.metaKey ||
                    evento.shiftKey ||
                    evento.altKey
                ) {

                    return;
                }

                if (tabletMedia.matches) {

                    cerrarMenu();
                }
            }
        );
    });


    /* ==================================================
       13. NAVEGACION ACTIVA
    ================================================== */

    function normalizarRuta(ruta) {

        return ruta.replace(/\/+$/, "") || "/";
    }

    function actualizarNavegacionActiva() {

        const rutaActual = normalizarRuta(
            window.location.pathname
        );

        const enlaces = document.querySelectorAll(

            ".admin-nav-link[href], " +

            ".admin-mobile-link[href]"

        );

        enlaces.forEach(function (enlace) {

            const destino = new URL(
                enlace.href,
                window.location.origin
            );

            const rutaEnlace = normalizarRuta(
                destino.pathname
            );

            const esActivo =

                destino.origin === window.location.origin &&

                rutaEnlace === rutaActual;

            enlace.classList.toggle(
                "active",
                esActivo
            );

            if (esActivo) {

                enlace.setAttribute(
                    "aria-current",
                    "page"
                );

            } else {

                enlace.removeAttribute(
                    "aria-current"
                );
            }
        });
    }


    /* ==================================================
       14. CONFIRMACIONES ADMINISTRATIVAS

       Preparado para futuras operaciones:
       - Retirar asignaciones.
       - Desactivar usuarios.
       - Eliminar contenido.
    ================================================== */

    document.addEventListener(
        "submit",
        function (evento) {

            const formulario = evento.target;

            if (!(formulario instanceof HTMLFormElement)) {

                return;
            }

            if (evento.defaultPrevented) {

                return;
            }

            const mensaje = formulario.dataset.confirmar;

            if (!mensaje) {

                return;
            }

            const confirmado = window.confirm(mensaje);

            if (!confirmado) {

                evento.preventDefault();
            }
        }
    );


    /* ==================================================
       15. RESTAURAR ESTADO AL REGRESAR A LA PAGINA
    ================================================== */

    window.addEventListener(
        "pageshow",
        function () {

            cerrarMenu(false);

            actualizarResponsive();

            actualizarNavegacionActiva();
        }
    );


    /* ==================================================
       16. INICIALIZACION DEL PANEL
    ================================================== */

    actualizarResponsive();

    actualizarNavegacionActiva();

    console.info(
        "JJM E-learning: panel administrativo inicializado correctamente."
    );

});