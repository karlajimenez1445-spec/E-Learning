package jjm_elearning.controller;

import jjm_elearning.model.Curso;
import jjm_elearning.model.Usuario;
import jjm_elearning.service.CompraService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;

import java.security.Principal;

@Controller
@RequestMapping("/compras")
public class CompraController {

    private final CompraService compraService;

    @Value("${jjm.pagos.simulados:false}")
    private boolean pagosSimulados;

    public CompraController(CompraService compraService) {
        this.compraService = compraService;
    }

    @GetMapping("/{idCurso}")
    public String mostrarCompra(
            @PathVariable Long idCurso,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (principal == null) {
            return "redirect:/login";
        }

        try {

            Usuario estudiante =
                compraService.obtenerEstudiante(
                    principal.getName()
                );

            Curso curso =
                compraService.obtenerCurso(idCurso);

            boolean adquirido =
                compraService.cursoAdquirido(
                    estudiante.getIdUsuario(),
                    curso.getIdCurso()
                );

            model.addAttribute("estudiante", estudiante);
            model.addAttribute("curso", curso);
            model.addAttribute("adquirido", adquirido);
            model.addAttribute("pagosSimulados", pagosSimulados);

            return "pagos/resumen-compra";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                "errorCompra",
                e.getMessage()
            );

            return "redirect:/compras/fallido";
        }
    }

    @PostMapping("/{idCurso}/confirmar")
    public String confirmarCompra(
            @PathVariable Long idCurso,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        if (principal == null) {
            return "redirect:/login";
        }

        try {

            compraService.realizarCompraSimulada(
                principal.getName(),
                idCurso
            );

            redirectAttributes.addFlashAttribute(
                "mensaje",
                "Tu compra se registró correctamente."
            );

            return "redirect:/compras/exitoso";

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                "errorCompra",
                e.getMessage()
            );

            return "redirect:/compras/fallido";

        } catch (DataIntegrityViolationException e) {

            redirectAttributes.addFlashAttribute(
                "errorCompra",
                "No fue posible registrar la compra. "
                + "Verifica tus cursos adquiridos."
            );

            return "redirect:/compras/fallido";
        }
    }

    @GetMapping("/exitoso")
    public String compraExitosa(Model model) {

        if (!model.containsAttribute("mensaje")) {
            return "redirect:/mi-aprendizaje";
        }

        return "pagos/pago-exitoso";
    }

    @GetMapping("/fallido")
    public String compraFallida() {

        return "pagos/pago-fallido";
    }

}