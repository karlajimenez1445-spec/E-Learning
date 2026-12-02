
package jjm_elearning.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jjm_elearning.model.EstadoInscripcion;
import jjm_elearning.model.Inscripcion;
import jjm_elearning.model.Usuario;

import jjm_elearning.service.CompraService;
import jjm_elearning.service.ProgresoService;
import jjm_elearning.service.ProgresoService.ResumenProgreso;

@Controller
public class EstudianteController {

    private final CompraService compraService;

    private final ProgresoService progresoService;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public EstudianteController(
            CompraService compraService,
            ProgresoService progresoService) {

        this.compraService = compraService;

        this.progresoService = progresoService;

    }

    // ==========================================
    // MI APRENDIZAJE
    // ==========================================

    @GetMapping("/mi-aprendizaje")
    public String miAprendizaje(
            Principal principal,
            Model model) {

        // ======================================
        // VERIFICAR SESION
        // ======================================

        if (principal == null ||
            principal.getName() == null ||
            principal.getName().isBlank()) {

            return "redirect:/login";

        }

        String correo = principal.getName();

        // ======================================
        // OBTENER ESTUDIANTE AUTENTICADO
        // ======================================

        Usuario estudiante =
            compraService.obtenerEstudiante(
                correo
            );

        // ======================================
        // OBTENER CURSOS ADQUIRIDOS
        // ======================================

        List<Inscripcion> inscripciones =
            compraService.obtenerCursosAdquiridos(
                correo
            );

        // ======================================
        // ESTADISTICAS DE LOS CURSOS
        // ======================================

        long totalCursos =
            inscripciones.size();

        long cursosActivos =
            inscripciones.stream()
                .filter(inscripcion ->
                    inscripcion.getEstado()
                        == EstadoInscripcion.ACTIVA
                )
                .count();

        long cursosCompletados =
            inscripciones.stream()
                .filter(inscripcion ->
                    inscripcion.getEstado()
                        == EstadoInscripcion.COMPLETADA
                )
                .count();

        // ======================================
        // PROGRESO ACADEMICO POR CURSO
        // ======================================

        Map<Long, ResumenProgreso> progresosCursos =
            new LinkedHashMap<>();

        long totalModulosAcademicos = 0;

        long totalModulosCompletados = 0;

        long totalModulosPendientes = 0;

        long cursosConModulosFinalizados = 0;

        // Consultar el progreso de cada curso

        for (Inscripcion inscripcion : inscripciones) {

            // Evitar consultar cursos no disponibles

            if (!Boolean.TRUE.equals(
                    inscripcion.getCurso().getActivo())) {

                continue;

            }

            Long idCurso =
                inscripcion.getCurso().getIdCurso();

            ResumenProgreso progreso =
                progresoService.obtenerProgresoCurso(
                    correo,
                    idCurso
                );

            // Guardar el progreso por identificador

            progresosCursos.put(
                idCurso,
                progreso
            );

            // Acumular estadisticas academicas

            totalModulosAcademicos +=
                progreso.totalModulos();

            totalModulosCompletados +=
                progreso.totalCompletados();

            totalModulosPendientes +=
                progreso.totalPendientes();

            if (progreso.todosCompletados()) {

                cursosConModulosFinalizados++;

            }

        }

        // ======================================
        // CALCULAR PROGRESO GENERAL
        // ======================================

        int progresoGeneral = 0;

        if (totalModulosAcademicos > 0) {

            progresoGeneral = (int) Math.round(

                totalModulosCompletados * 100.0
                    / totalModulosAcademicos

            );

        }

        progresoGeneral = Math.max(
            0,
            Math.min(100, progresoGeneral)
        );

        // ======================================
        // ENVIAR DATOS DEL ESTUDIANTE
        // ======================================

        model.addAttribute(
            "estudiante",
            estudiante
        );

        model.addAttribute(
            "nombreCompleto",
            estudiante.getNombreCompleto()
        );

        // ======================================
        // ENVIAR CURSOS ADQUIRIDOS
        // ======================================

        model.addAttribute(
            "inscripciones",
            inscripciones
        );

        // ======================================
        // ENVIAR ESTADISTICAS DE INSCRIPCIONES
        // ======================================

        model.addAttribute(
            "totalCursos",
            totalCursos
        );

        model.addAttribute(
            "cursosActivos",
            cursosActivos
        );

        model.addAttribute(
            "cursosCompletados",
            cursosCompletados
        );

        // ======================================
        // ENVIAR PROGRESO DE CADA CURSO
        // ======================================

        model.addAttribute(
            "progresosCursos",
            progresosCursos
        );

        // ======================================
        // ENVIAR ESTADISTICAS ACADEMICAS
        // ======================================

        model.addAttribute(
            "totalModulosAcademicos",
            totalModulosAcademicos
        );

        model.addAttribute(
            "totalModulosCompletados",
            totalModulosCompletados
        );

        model.addAttribute(
            "totalModulosPendientes",
            totalModulosPendientes
        );

        model.addAttribute(
            "cursosConModulosFinalizados",
            cursosConModulosFinalizados
        );

        model.addAttribute(
            "progresoGeneral",
            progresoGeneral
        );

        // ======================================
        // MOSTRAR INTERFAZ DE APRENDIZAJE
        // ======================================

        return "estudiante/mi-aprendizaje";

    }

}
