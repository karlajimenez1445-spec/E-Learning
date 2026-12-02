document.addEventListener("DOMContentLoaded", function () {

    const botones = document.querySelectorAll(
        ".toggle-password"
    );

    botones.forEach(function (boton) {

        boton.addEventListener("click", function () {

            const id = boton.dataset.target;

            const input = document.getElementById(id);

            if (!input) {
                return;
            }

            if (input.type === "password") {

                input.type = "text";

                boton.textContent = "Ocultar";

            } else {

                input.type = "password";

                boton.textContent = "Mostrar";

            }

        });

    });

    const password = document.getElementById("password");

    const confirmar = document.getElementById(
        "confirmarPassword"
    );

    if (password && confirmar) {

        function validarPassword() {

            if (password.value !== confirmar.value) {

                confirmar.setCustomValidity(
                    "Las contraseñas no coinciden."
                );

            } else {

                confirmar.setCustomValidity("");

            }

        }

        password.addEventListener(
            "input", validarPassword
        );

        confirmar.addEventListener(
            "input", validarPassword
        );

    }

});