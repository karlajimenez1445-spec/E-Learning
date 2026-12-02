document.addEventListener("DOMContentLoaded", function () {

    // ==========================================
    // 1. MENU RESPONSIVE
    // ==========================================

    const menuToggle = document.getElementById("menuToggle");
    const navegacion = document.getElementById("navegacion");

    if (menuToggle && navegacion) {

        let menuAbierto = false;

        function actualizarMenu(abierto) {

            menuAbierto = abierto;

            navegacion.classList.toggle("abierto", abierto);
            navegacion.classList.toggle("abierta", abierto);
            navegacion.classList.toggle("activa", abierto);

            menuToggle.setAttribute(
                "aria-expanded",
                String(abierto)
            );

            menuToggle.setAttribute(
                "aria-label",
                abierto ? "Cerrar menú" : "Abrir menú"
            );

            menuToggle.textContent = abierto ? "✕" : "☰";

        }

        // Abrir y cerrar el menu

        menuToggle.addEventListener("click", function () {

            actualizarMenu(!menuAbierto);

        });

        // Cerrar el menu al seleccionar un enlace

        navegacion.querySelectorAll("a").forEach(function (enlace) {

            enlace.addEventListener("click", function () {

                actualizarMenu(false);

            });

        });

        // Cerrar el menu al presionar fuera de el

        document.addEventListener("click", function (evento) {

            if (
                menuAbierto &&
                !navegacion.contains(evento.target) &&
                !menuToggle.contains(evento.target)
            ) {

                actualizarMenu(false);

            }

        });

        // Cerrar el menu con la tecla Escape

        document.addEventListener("keydown", function (evento) {

            if (evento.key === "Escape" && menuAbierto) {

                actualizarMenu(false);

                menuToggle.focus();

            }

        });

        // Estado inicial del menu

        actualizarMenu(false);

    }

    // ==========================================
    // 2. BUSCADOR Y FILTROS DEL CATALOGO
    // ==========================================

    const buscador = document.getElementById("buscarCurso");

    const filtros = document.querySelectorAll(".filtro");

    const cursos = document.querySelectorAll(".curso-card");

    const sinResultados =
        document.getElementById("sinResultados");

    let categoriaSeleccionada = "Todos";

    function normalizar(texto) {

        return String(texto || "")
            .toLowerCase()
            .normalize("NFD")
            .replace(/[\u0300-\u036f]/g, "")
            .trim();

    }

    function filtrarCursos() {

        const textoBusqueda = buscador
            ? normalizar(buscador.value)
            : "";

        let cursosVisibles = 0;

        cursos.forEach(function (curso) {

            const categoria = curso.dataset.categoria || "";

            const contenido = normalizar(curso.textContent);

            const coincideCategoria =
                categoriaSeleccionada === "Todos"
                ||
                normalizar(categoria) ===
                normalizar(categoriaSeleccionada);

            const coincideBusqueda =
                contenido.includes(textoBusqueda);

            const mostrar =
                coincideCategoria && coincideBusqueda;

            curso.hidden = !mostrar;

            curso.style.display = mostrar ? "" : "none";

            if (mostrar) {

                cursosVisibles++;

            }

        });

        if (sinResultados) {

            sinResultados.hidden = cursosVisibles !== 0;

        }

    }

    // ==========================================
    // 3. BOTONES DE CATEGORIAS
    // ==========================================

    filtros.forEach(function (filtro) {

        filtro.addEventListener("click", function () {

            filtros.forEach(function (elemento) {

                elemento.classList.remove("seleccionado");

            });

            filtro.classList.add("seleccionado");

            categoriaSeleccionada =
                filtro.dataset.categoria || "Todos";

            filtrarCursos();

        });

    });

    // Buscar cursos mientras el usuario escribe

    if (buscador) {

        buscador.addEventListener("input", filtrarCursos);

    }

    // Aplicar filtros al cargar la pagina

    filtrarCursos();

    // ==========================================
    // 4. FUNCIONALIDADES PENDIENTES
    // ==========================================

    const botonesPendientes =
        document.querySelectorAll("[data-pendiente]");

    botonesPendientes.forEach(function (boton) {

        boton.addEventListener("click", function () {

            const funcion = boton.dataset.pendiente;

            alert(
                funcion +
                " estará disponible en una próxima etapa."
            );

        });

    });

    // ==========================================
    // 5. SISTEMA DE COMPRAS
    // ==========================================

    // Los botones Comprar se conectan directamente
    // con CompraController.java mediante Thymeleaf.
    //
    // La seguridad de las compras se controla
    // mediante SecurityConfig.java.
    //
    // Ya no se necesita la ventana modal anterior.

});