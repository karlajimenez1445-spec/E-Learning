package jjm_elearning.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

public class RegistroInstructorDTO {

    // =========================================
    // NOMBRE COMPLETO
    // =========================================

    @NotBlank(message = "El nombre completo es obligatorio.")
    @Size(
        min = 3,
        max = 150,
        message = "El nombre debe contener entre 3 y 150 caracteres."
    )
    private String nombreCompleto;

    // =========================================
    // CORREO ELECTRONICO
    // =========================================

    @NotBlank(message = "El correo electronico es obligatorio.")
    @Email(message = "Ingresa un correo electronico valido.")
    @Size(
        max = 150,
        message = "El correo no puede superar los 150 caracteres."
    )
    private String correo;

    // =========================================
    // CONTRASENA
    // =========================================

    @NotBlank(message = "La contrasena es obligatoria.")
    @Size(
        min = 8,
        max = 72,
        message = "La contrasena debe contener entre 8 y 72 caracteres."
    )
    private String password;

    // =========================================
    // CONFIRMACION DE CONTRASENA
    // =========================================

    @NotBlank(message = "Debes confirmar la contrasena.")
    @Size(
        max = 72,
        message = "La confirmacion no puede superar los 72 caracteres."
    )
    private String confirmarPassword;

    // =========================================
    // CONSTRUCTOR
    // =========================================

    public RegistroInstructorDTO() {
    }

    // =========================================
    // VALIDACION DE CONTRASENAS
    // =========================================

    @AssertTrue(
        message = "Las contrasenas no coinciden."
    )
    public boolean isPasswordsCoinciden() {

        if (password == null || confirmarPassword == null) {
            return true;
        }

        return Objects.equals(
            password,
            confirmarPassword
        );
    }

    // =========================================
    // VALIDACION DE LONGITUD PARA BCRYPT
    // =========================================

    @AssertTrue(
        message = "La contrasena no puede superar los 72 bytes."
    )
    public boolean isPasswordLongitudValida() {

        if (password == null) {
            return true;
        }

        return password
            .getBytes(StandardCharsets.UTF_8)
            .length <= 72;
    }

    // =========================================
    // GETTERS Y SETTERS
    // =========================================

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmarPassword() {
        return confirmarPassword;
    }

    public void setConfirmarPassword(
            String confirmarPassword) {

        this.confirmarPassword = confirmarPassword;
    }

}