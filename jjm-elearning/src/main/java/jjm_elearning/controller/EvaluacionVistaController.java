package jjm_elearning.controller;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import jjm_elearning.service.EvaluacionService;
import jjm_elearning.service.IntentoEvaluacionService;
import jjm_elearning.service.IntentoEvaluacionService.DisponibilidadExamenFinal;

@Controller
@RequestMapping("/estudiante/evaluacion")
public class EvaluacionVistaController {

    private final IntentoEvaluacionService intentoService;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public EvaluacionVistaController(
            IntentoEvaluacionService intentoService) {

        this.intentoService = intentoService;

    }

    // ==========================================
    // MOSTRAR EVALUACION DE MODULO
    // COMPATIBILIDAD CON EL SISTEMA ANTERIOR
    // ==========================================

    @GetMapping("/cursos/{idCurso}/modulos/{idModulo}")
    public String mostrarEvaluacion(
            @PathVariable Long idCurso,
            @PathVariable Long idModulo,
            Principal principal,
            Model model) {

        validarIdentificador(idCurso);

        validarIdentificador(idModulo);

        String correo =
            obtenerCorreo(principal);

        intentoService.consultarHistorial(
            correo,
            idCurso,
            idModulo
        );

        model.addAttribute(
            "idCurso",
            idCurso
        );

        model.addAttribute(
            "idModulo",
            idModulo
        );

        model.addAttribute(
            "examenFinal",
            false
        );

        return "estudiante/evaluacion";

    }

    // ==========================================
    // MOSTRAR INTERFAZ DEL EXAMEN FINAL
    // ==========================================

    @GetMapping("/cursos/{idCurso}/final")
    public String mostrarExamenFinal(
            @PathVariable Long idCurso,
            Principal principal,
            Model model) {

        validarIdentificador(idCurso);

        String correo =
            obtenerCorreo(principal);

        DisponibilidadExamenFinal disponibilidad =
            intentoService
                .consultarDisponibilidadExamenFinal(
                    correo,
                    idCurso
                );

        // ======================================
        // IDENTIFICADORES
        // ======================================

        model.addAttribute(
            "idCurso",
            idCurso
        );

        model.addAttribute(
            "idEvaluacion",
            disponibilidad.idEvaluacion()
        );

        model.addAttribute(
            "examenFinal",
            true
        );

        // ======================================
        // INFORMACION DEL EXAMEN
        // ======================================

        model.addAttribute(
            "totalPreguntas",
            disponibilidad.totalPreguntas()
        );

        model.addAttribute(
            "preguntasPorModulo",
            EvaluacionService.PREGUNTAS_POR_MODULO
        );

        model.addAttribute(
            "calificacionMinima",
            disponibilidad.calificacionMinima()
        );

        model.addAttribute(
            "aciertosMinimos",
            24
        );

        // ======================================
        // PROGRESO ACADEMICO
        // ======================================

        model.addAttribute(
            "totalModulos",
            disponibilidad.totalModulos()
        );

        model.addAttribute(
            "modulosCompletados",
            disponibilidad.modulosCompletados()
        );

        model.addAttribute(
            "modulosTerminados",
            disponibilidad.modulosTerminados()
        );

        // ======================================
        // DISPONIBILIDAD DEL EXAMEN
        // ======================================

        model.addAttribute(
            "publicado",
            disponibilidad.publicado()
        );

        model.addAttribute(
            "disponible",
            disponibilidad.disponible()
        );

        model.addAttribute(
            "aprobado",
            disponibilidad.aprobado()
        );

        model.addAttribute(
            "intentoEnProgreso",
            disponibilidad.intentoEnProgreso()
        );

        // ======================================
        // INFORMACION DE INTENTOS
        // ======================================

        model.addAttribute(
            "intentosMaximos",
            disponibilidad.intentosMaximos()
        );

        model.addAttribute(
            "intentosUtilizados",
            disponibilidad.intentosUtilizados()
        );

        model.addAttribute(
            "intentosRestantes",
            disponibilidad.intentosRestantes()
        );

        // ======================================
        // MENSAJE PARA EL ESTUDIANTE
        // ======================================

        model.addAttribute(
            "mensaje",
            disponibilidad.mensaje()
        );

        // ======================================
        // RUTAS DE NAVEGACION
        // ======================================

        model.addAttribute(
            "rutaApi",
            "/estudiante/evaluaciones/cursos/"
                + idCurso
                + "/final"
        );

        model.addAttribute(
            "rutaAprendizaje",
            "/estudiante/aprendizaje/"
                + idCurso
        );

        model.addAttribute(
            "rutaMisCursos",
            "/mi-aprendizaje"
        );

        // ======================================
        // OBJETO COMPLETO DE DISPONIBILIDAD
        // ======================================

        model.addAttribute(
            "disponibilidad",
            disponibilidad
        );

        return "estudiante/examen-final";

    }

    // ==========================================
    // OBTENER ESTUDIANTE AUTENTICADO
    // ==========================================

    private String obtenerCorreo(
            Principal principal) {

        if (principal == null
                || principal.getName() == null
                || principal.getName().isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Debes iniciar sesion."
            );

        }

        return principal.getName();

    }

    // ==========================================
    // VALIDAR IDENTIFICADORES
    // ==========================================

    private void validarIdentificador(
            Long identificador) {

        if (identificador == null
                || identificador <= 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Identificador no valido."
            );

        }

    }

}