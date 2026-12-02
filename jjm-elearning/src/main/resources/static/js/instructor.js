/* ==================================================
   JJM E-LEARNING
   PANEL DEL INSTRUCTOR
   ================================================== */

document.addEventListener("DOMContentLoaded", () => {

    "use strict";

    // ==============================================
    // 1. ELEMENTOS PRINCIPALES
    // ==============================================

    const body = document.body;

    if (!body.classList.contains("instructor-body")) {
        return;
    }

    const sidebar = document.getElementById(
        "instructorSidebar"
    );

    const menuToggle = document.getElementById(
        "menuToggle"
    );

    const sidebarClose = document.getElementById(
        "sidebarClose"
    );

    const sidebarOverlay = document.getElementById(
        "sidebarOverlay"
    );

    const mobileNavigation = document.querySelector(
        ".mobile-navigation"
    );

    const instructorLayout = document.querySelector(
        ".instructor-layout"
    );

    const sidebarLinks = document.querySelectorAll(
        ".sidebar-navigation a.sidebar-link"
    );

    const mobileLinks = document.querySelectorAll(
        ".mobile-navigation a.mobile-nav-link"
    );

    const cursosSection = document.getElementById(
        "misCursos"
    );

    const breadcrumb = document.querySelector(
        ".header-breadcrumb strong"
    );


    // ==============================================
    // 2. VALIDAR ELEMENTOS NECESARIOS
    // ==============================================

    if (!sidebar || !menuToggle || !sidebarOverlay) {

        console.warn(
            "No se encontraron los elementos del menu."
        );

        return;
    }


    // ==============================================
    // 3. CONFIGURACION RESPONSIVE
    // ==============================================

    const tabletMedia = window.matchMedia(
        "(max-width: 900px)"
    );

    const mobileMedia = window.matchMedia(
        "(max-width: 600px)"
    );

    const reducedMotion = window.matchMedia(
        "(prefers-reduced-motion: reduce)"
    );

    let menuAbierto = false;


    // ==============================================
    // 4. ACTUALIZAR ICONO DEL MENU
    // ==============================================

    function actualizarIconoMenu() {

        const icono = menuToggle.querySelector("i");

        if (!icono) {
            return;
        }

        icono.classList.toggle(
            "fa-bars",
            !menuAbierto
        );

        icono.classList.toggle(
            "fa-xmark",
            menuAbierto
        );
    }


    // ==============================================
    // 5. ABRIR MENU LATERAL
    // ==============================================

    function abrirMenu() {

        if (!tabletMedia.matches || menuAbierto) {
            return;
        }

        menuAbierto = true;

        sidebar.inert = false;

        sidebar.classList.add("is-open");

        body.classList.add("sidebar-open");

        sidebarOverlay.hidden = false;

        menuToggle.setAttribute(
            "aria-expanded",
            "true"
        );

        menuToggle.setAttribute(
            "aria-label",
            "Cerrar menú"
        );

        sidebar.removeAttribute("aria-hidden");

        actualizarIconoMenu();

        // Enviar el foco al boton de cierre.

        const primerElemento =
            sidebarClose ||
            sidebar.querySelector("a[href]");

        if (primerElemento) {

            primerElemento.focus({
                preventScroll: true
            });
        }

        // Bloquear interacciones con el fondo.

        if (instructorLayout) {
            instructorLayout.inert = true;
        }

        if (mobileNavigation) {
            mobileNavigation.inert = true;
        }
    }


    // ==============================================
    // 6. CERRAR MENU LATERAL
    // ==============================================

    function cerrarMenu(restaurarFoco = true) {

        const estabaAbierto = menuAbierto;

        menuAbierto = false;

        // Restaurar interacciones con el contenido.

        if (instructorLayout) {
            instructorLayout.inert = false;
        }

        if (mobileNavigation) {
            mobileNavigation.inert = false;
        }

        if (
            estabaAbierto &&
            restaurarFoco &&
            tabletMedia.matches &&
            !menuToggle.hidden
        ) {

            menuToggle.focus({
                preventScroll: true
            });
        }

        sidebar.classList.remove("is-open");

        body.classList.remove("sidebar-open");

        sidebarOverlay.hidden = true;

        menuToggle.setAttribute(
            "aria-expanded",
            "false"
        );

        menuToggle.setAttribute(
            "aria-label",
            "Abrir menú"
        );

        if (tabletMedia.matches) {

            sidebar.inert = true;

            sidebar.setAttribute(
                "aria-hidden",
                "true"
            );

        } else {

            sidebar.inert = false;

            sidebar.removeAttribute(
                "aria-hidden"
            );
        }

        actualizarIconoMenu();
    }


    // ==============================================
    // 7. BOTON PRINCIPAL DEL MENU
    // ==============================================

    menuToggle.addEventListener("click", () => {

        if (menuAbierto) {

            cerrarMenu();

        } else {

            abrirMenu();
        }
    });


    // ==============================================
    // 8. BOTON INTERNO PARA CERRAR EL MENU
    // ==============================================

    if (sidebarClose) {

        sidebarClose.addEventListener("click", () => {

            cerrarMenu();
        });
    }


    // ==============================================
    // 9. CERRAR AL PRESIONAR FUERA DEL MENU
    // ==============================================

    sidebarOverlay.addEventListener("click", () => {

        cerrarMenu();
    });


    // ==============================================
    // 10. NAVEGACION MEDIANTE TECLADO
    // ==============================================

    document.addEventListener("keydown", (event) => {

        if (!menuAbierto) {
            return;
        }

        // Cerrar mediante la tecla Escape.

        if (event.key === "Escape") {

            event.preventDefault();

            cerrarMenu();

            return;
        }

        // Mantener el foco dentro del menu.

        if (event.key === "Tab") {

            const elementos = Array.from(

                sidebar.querySelectorAll(
                    'a[href], button:not([disabled]), ' +
                    '[tabindex="0"]'
                )

            ).filter(elemento =>

                elemento.getClientRects().length > 0 &&
                getComputedStyle(elemento).visibility
                    !== "hidden"
            );

            if (elementos.length === 0) {
                return;
            }

            const primero = elementos[0];

            const ultimo = elementos[
                elementos.length - 1
            ];

            if (!sidebar.contains(document.activeElement)) {

                event.preventDefault();

                primero.focus();

                return;
            }

            if (
                event.shiftKey &&
                document.activeElement === primero
            ) {

                event.preventDefault();

                ultimo.focus();

            } else if (
                !event.shiftKey &&
                document.activeElement === ultimo
            ) {

                event.preventDefault();

                primero.focus();
            }
        }
    });


    // ==============================================
    // 11. ACTUALIZAR DISPOSITIVO
    // ==============================================

    function actualizarResponsive() {

        const focoEnSidebar = sidebar.contains(
            document.activeElement
        );

        const focoEnMenu = document.activeElement
            === menuToggle;

        const focoEnNavegacionMovil =
            mobileNavigation &&
            mobileNavigation.contains(
                document.activeElement
            );

        menuToggle.hidden = !tabletMedia.matches;

        cerrarMenu(false);

        if (mobileNavigation) {

            mobileNavigation.hidden =
                !mobileMedia.matches;

            body.classList.toggle(
                "mobile-nav-enabled",
                mobileMedia.matches
            );
        }

        // Restaurar el foco cuando cambia la pantalla.

        if (
            tabletMedia.matches &&
            (
                focoEnSidebar ||
                (focoEnNavegacionMovil &&
                 !mobileMedia.matches)
            )
        ) {

            menuToggle.focus({
                preventScroll: true
            });

        } else if (
            !tabletMedia.matches &&
            (
                focoEnMenu ||
                focoEnNavegacionMovil ||
                document.activeElement === sidebarClose
            )
        ) {

            const enlaceActivo =
                sidebar.querySelector("a.active") ||
                sidebar.querySelector("a[href]");

            if (enlaceActivo) {

                enlaceActivo.focus({
                    preventScroll: true
                });
            }
        }
    }


    // ==============================================
    // 12. IDENTIFICAR OPCION ACTIVA
    // ==============================================

    function actualizarNavegacion(seccion) {

        const enlaces = [
            ...sidebarLinks,
            ...mobileLinks
        ];

        enlaces.forEach(enlace => {

            const href = enlace.getAttribute("href");

            const esCursos =
                href === "#misCursos";

            const esInicio =
                href &&
                href.endsWith("/instructor/panel");

            const activo =

                (seccion === "cursos" && esCursos) ||

                (seccion === "inicio" && esInicio);

            enlace.classList.toggle(
                "active",
                activo
            );

            if (activo) {

                enlace.setAttribute(
                    "aria-current",
                    esCursos ? "location" : "page"
                );

            } else {

                enlace.removeAttribute(
                    "aria-current"
                );
            }
        });

        // Actualizar el texto del encabezado.

        if (breadcrumb) {

            breadcrumb.textContent =
                seccion === "cursos"
                    ? "Mis cursos"
                    : "Inicio";
        }
    }


    // ==============================================
    // 13. NAVEGAR A LOS CURSOS ASIGNADOS
    // ==============================================

    const enlacesCursos = document.querySelectorAll(
        'a[href="#misCursos"]'
    );

    enlacesCursos.forEach(enlace => {

        enlace.addEventListener("click", event => {

            if (!cursosSection) {
                return;
            }

            if (
                event.ctrlKey ||
                event.metaKey ||
                event.shiftKey ||
                event.altKey
            ) {
                return;
            }

            event.preventDefault();

            cerrarMenu();

            actualizarNavegacion("cursos");

            cursosSection.setAttribute(
                "tabindex",
                "-1"
            );

            cursosSection.focus({
                preventScroll: true
            });

            cursosSection.scrollIntoView({

                behavior: reducedMotion.matches
                    ? "auto"
                    : "smooth",

                block: "start"
            });

            if (
                window.location.hash !== "#misCursos"
            ) {

                window.history.pushState(
                    null,
                    "",
                    "#misCursos"
                );
            }
        });
    });


    // ==============================================
    // 14. CERRAR MENU AL NAVEGAR
    // ==============================================

    sidebarLinks.forEach(enlace => {

        enlace.addEventListener("click", event => {

            if (
                event.ctrlKey ||
                event.metaKey ||
                event.shiftKey ||
                event.altKey
            ) {
                return;
            }

            if (
                enlace.getAttribute("href")
                    !== "#misCursos"
            ) {

                cerrarMenu();
            }
        });
    });


    // ==============================================
    // 15. SINCRONIZAR NAVEGACION
    // ==============================================

    function sincronizarNavegacion() {

        if (
            window.location.hash === "#misCursos"
        ) {

            actualizarNavegacion("cursos");

        } else {

            actualizarNavegacion("inicio");
        }
    }

    window.addEventListener(
        "hashchange",
        sincronizarNavegacion
    );

    window.addEventListener(
        "popstate",
        sincronizarNavegacion
    );


    // ==============================================
    // 16. DETECTAR CAMBIOS DE PANTALLA
    // ==============================================

    tabletMedia.addEventListener(
        "change",
        actualizarResponsive
    );

    mobileMedia.addEventListener(
        "change",
        actualizarResponsive
    );


    // ==============================================
    // 17. RESTAURAR ESTADO AL REGRESAR A LA PAGINA
    // ==============================================

    window.addEventListener("pageshow", () => {

        actualizarResponsive();

        sincronizarNavegacion();
    });


    // ==============================================
    // 18. INICIALIZAR PANEL DEL INSTRUCTOR
    // ==============================================

    actualizarResponsive();

    sincronizarNavegacion();

    console.info(
        "Panel del instructor inicializado correctamente."
    );

});

/* ==================================================
   FIN DE INSTRUCTOR.JS
   ================================================== */