package jjm_elearning.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;

import jjm_elearning.service.InstructorService;
import jjm_elearning.service.InstructorService.ResumenPanel;
import jjm_elearning.service.InstructorService.DetalleCurso;

@Controller
@RequestMapping("/instructor")
public class InstructorController {

    private final InstructorService instructorService;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public InstructorController(
            InstructorService instructorService) {

        this.instructorService = instructorService;
    }

    // ==========================================
    // PANEL PRINCIPAL DEL INSTRUCTOR
    // ==========================================

    @GetMapping("/panel")
    public String panelInstructor(
            Principal principal,
            Model model) {

        if (principal == null) {

            return "redirect:/login";
        }

        String correo = principal.getName();

        ResumenPanel resumen =
                instructorService.obtenerResumenPanel(
                        correo
                );

        model.addAttribute(
                "nombreCompleto",
                resumen.nombreCompleto()
        );

        model.addAttribute(
                "correo",
                resumen.correo()
        );

        model.addAttribute(
                "totalCursos",
                resumen.totalCursos()
        );

        model.addAttribute(
                "totalModulos",
                resumen.totalModulos()
        );

        model.addAttribute(
                "totalLecciones",
                resumen.totalLecciones()
        );

        model.addAttribute(
                "totalVideos",
                resumen.totalVideos()
        );

        model.addAttribute(
                "cursos",
                resumen.cursos()
        );

        model.addAttribute(
                "paginaActiva",
                "inicio"
        );

        model.addAttribute(
                "tituloPagina",
                "Panel del instructor"
        );

        return "instructor/panel";
    }

    // ==========================================
    // GESTIONAR CURSO ASIGNADO
    // ==========================================

    @GetMapping("/cursos/{idCurso}/gestionar")
    public String gestionarCurso(

            @PathVariable("idCurso")
            Long idCurso,

            Principal principal,

            Model model) {

        if (principal == null) {

            return "redirect:/login";
        }

        String correo = principal.getName();

        // ======================================
        // OBTENER INFORMACION DEL CURSO
        // ======================================

        DetalleCurso detalle =
                instructorService.obtenerDetalleCurso(
                        correo,
                        idCurso
                );

        // ======================================
        // INFORMACION DEL INSTRUCTOR
        // ======================================

        model.addAttribute(
                "nombreCompleto",
                detalle.nombreCompleto()
        );

        model.addAttribute(
                "correo",
                detalle.correo()
        );

        // ======================================
        // INFORMACION DEL CURSO
        // ======================================

        model.addAttribute(
                "curso",
                detalle
        );

        model.addAttribute(
                "idCurso",
                detalle.idCurso()
        );

        model.addAttribute(
                "nombreCurso",
                detalle.nombre()
        );

        model.addAttribute(
                "descripcionCurso",
                detalle.descripcion()
        );

        model.addAttribute(
                "categoriaCurso",
                detalle.categoria()
        );

        model.addAttribute(
                "imagenCurso",
                detalle.imagen()
        );

        model.addAttribute(
                "horasCurso",
                detalle.horas()
        );

        // ======================================
        // ESTADISTICAS DEL CURSO
        // ======================================

        model.addAttribute(
                "totalModulos",
                detalle.totalModulos()
        );

        model.addAttribute(
                "totalLecciones",
                detalle.totalLecciones()
        );

        model.addAttribute(
                "totalVideos",
                detalle.totalVideos()
        );

        model.addAttribute(
                "totalDocumentos",
                detalle.totalDocumentos()
        );

        // ======================================
        // MODULOS Y LECCIONES
        // ======================================

        model.addAttribute(
                "modulos",
                detalle.modulos()
        );

        // ======================================
        // CONFIGURACION DE LA INTERFAZ
        // ======================================

        model.addAttribute(
                "paginaActiva",
                "cursos"
        );

        model.addAttribute(
                "tituloPagina",
                "Gestionar curso"
        );

        return "instructor/gestionar-curso";
    }

    // ==========================================
    // INTERFAZ TEMPORAL DEL EXAMEN FINAL
    // ==========================================

    @GetMapping("/cursos/1/prueba-examen-final")
    public String pruebaExamenFinal(

            Principal principal,

            Model model) {

        // Verificar sesion activa.

        if (principal == null) {

            return "redirect:/login";
        }

        String correo = principal.getName();

        // Curso utilizado para las pruebas.

        Long idCurso = 1L;

        // Verificar que el instructor tenga
        // permiso para gestionar el curso.

        DetalleCurso detalle =
                instructorService.obtenerDetalleCurso(
                        correo,
                        idCurso
                );

        // ======================================
        // INFORMACION DEL INSTRUCTOR
        // ======================================

        model.addAttribute(
                "nombreCompleto",
                detalle.nombreCompleto()
        );

        model.addAttribute(
                "correo",
                detalle.correo()
        );

        // ======================================
        // INFORMACION DEL CURSO
        // ======================================

        model.addAttribute(
                "curso",
                detalle
        );

        model.addAttribute(
                "idCurso",
                detalle.idCurso()
        );

        model.addAttribute(
                "nombreCurso",
                detalle.nombre()
        );

        model.addAttribute(
                "totalModulos",
                detalle.totalModulos()
        );

        // ======================================
        // CONFIGURACION DE LA INTERFAZ
        // ======================================

        model.addAttribute(
                "paginaActiva",
                "cursos"
        );

        model.addAttribute(
                "tituloPagina",
                "Prueba del examen final"
        );

        // ======================================
        // MOSTRAR PLANTILLA TEMPORAL
        // ======================================

        return "instructor/prueba-examen-final";
    }
}