document.addEventListener("DOMContentLoaded", function () {

    const formulario = document.getElementById("formCompra");

    const boton = document.getElementById("btnConfirmarCompra");

    if (!formulario || !boton) {
        return;
    }

    let procesando = false;

    formulario.addEventListener("submit", function (event) {

        if (procesando) {
            event.preventDefault();
            return;
        }

        procesando = true;

        boton.disabled = true;

        boton.textContent = "Procesando compra...";

    });

    window.addEventListener("pageshow", function () {

        procesando = false;

        boton.disabled = false;

        boton.textContent = "Confirmar compra";

    });

});