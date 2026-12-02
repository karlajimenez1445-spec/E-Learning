package jjm_elearning.controller;

import jakarta.validation.Valid;

import jjm_elearning.dto.RegistroDTO;
import jjm_elearning.service.UsuarioService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // ==========================================
    // INICIO DE SESION
    // ==========================================

    @GetMapping("/login")
    public String mostrarLogin() {

        return "auth/login";

    }

    // ==========================================
    // FORMULARIO DE REGISTRO
    // ==========================================

    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {

        model.addAttribute(
            "registro", new RegistroDTO()
        );

        return "auth/registro";

    }

    // ==========================================
    // REGISTRAR NUEVO USUARIO
    // ==========================================

    @PostMapping("/registro")
    public String registrarUsuario(
            @Valid @ModelAttribute("registro")
            RegistroDTO registro,
            BindingResult resultado,
            Model model) {

        if (resultado.hasErrors()) {

            return "auth/registro";

        }

        try {

            usuarioService.registrarUsuario(registro);

            return "redirect:/login?registrado";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

            return "auth/registro";

        } catch (DataIntegrityViolationException e) {

            model.addAttribute(
                "error",
                "No fue posible registrar la cuenta. Verifica tu correo."
            );

            return "auth/registro";

        }

    }

    // ==========================================
    // REDIRECCION SEGUN EL ROL DEL USUARIO
    // ==========================================

    @GetMapping("/panel")
    public String redirigirPanel(Authentication auth) {

        boolean esAdmin = auth.getAuthorities()
            .stream()
            .anyMatch(a ->
                a.getAuthority().equals("ROLE_ADMIN")
            );

        boolean esInstructor = auth.getAuthorities()
            .stream()
            .anyMatch(a ->
                a.getAuthority().equals("ROLE_INSTRUCTOR")
            );

        if (esAdmin) {

            return "redirect:/admin/panel";

        }

        if (esInstructor) {

            return "redirect:/instructor/panel";

        }

        return "redirect:/mi-aprendizaje";

    }

}