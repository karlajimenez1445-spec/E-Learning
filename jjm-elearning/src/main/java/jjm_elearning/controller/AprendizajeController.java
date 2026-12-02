package jjm_elearning.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import jjm_elearning.model.Curso;
import jjm_elearning.model.Modulo;
import jjm_elearning.model.Unidad;

import jjm_elearning.service.AprendizajeService;
import jjm_elearning.service.ProgresoService;

@Controller
@RequestMapping("/estudiante/aprendizaje")
public class AprendizajeController {

    private final AprendizajeService aprendizajeService;

    private final ProgresoService progresoService;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public AprendizajeController(
            AprendizajeService aprendizajeService,
            ProgresoService progresoService) {

        this.aprendizajeService = aprendizajeService;

        this.progresoService = progresoService;

    }

    // ==========================================
    // INGRESAR AL CURSO
    // ==========================================

    @GetMapping("/{idCurso}")
    public String ingresarCurso(
            @PathVariable("idCurso") Long idCurso,
            Principal principal) {

        if (principal == null) {

            return "redirect:/login";

        }

        Modulo primerModulo =
            aprendizajeService.obtenerPrimerModulo(
                principal.getName(),
                idCurso
            );

        return "redirect:/estudiante/aprendizaje/"
            + idCurso
            + "/modulo/"
            + primerModulo.getIdModulo();

    }

    // ==========================================
    // MOSTRAR MODULO DEL CURSO
    // ==========================================

    @GetMapping("/{idCurso}/modulo/{idModulo}")
    public String mostrarModulo(
            @PathVariable("idCurso") Long idCurso,
            @PathVariable("idModulo") Long idModulo,
            Principal principal,
            Model model) {

        if (principal == null) {

            return "redirect:/login";

        }

        return cargarContenido(
            principal.getName(),
            idCurso,
            idModulo,
            null,
            model
        );

    }

    // ==========================================
    // MOSTRAR LECCION ESPECIFICA
    // ==========================================

    @GetMapping(
        "/{idCurso}/modulo/{idModulo}/leccion/{idUnidad}"
    )
    public String mostrarLeccion(
            @PathVariable("idCurso") Long idCurso,
            @PathVariable("idModulo") Long idModulo,
            @PathVariable("idUnidad") Long idUnidad,
            Principal principal,
            Model model) {

        if (principal == null) {

            return "redirect:/login";

        }

        return cargarContenido(
            principal.getName(),
            idCurso,
            idModulo,
            idUnidad,
            model
        );

    }

    // ==========================================
    // CARGAR CONTENIDO EDUCATIVO
    // ==========================================

    private String cargarContenido(
            String correo,
            Long idCurso,
            Long idModulo,
            Long idUnidad,
            Model model) {

        // ======================================
        // VERIFICAR ACCESO AL CURSO
        // ======================================

        Curso curso =
            aprendizajeService.verificarAcceso(
                correo,
                idCurso
            );

        // ======================================
        // OBTENER MODULOS
        // ======================================

        List<Modulo> modulos =
            aprendizajeService.obtenerModulos(
                correo,
                idCurso
            );

        Modulo moduloActual =
            aprendizajeService.obtenerModulo(
                correo,
                idCurso,
                idModulo
            );

        // ======================================
        // OBTENER LECCIONES
        // ======================================

        List<Unidad> lecciones =
            aprendizajeService.obtenerLecciones(
                correo,
                idCurso,
                idModulo
            );

        Unidad leccionActual = null;

        // ======================================
        // SELECCIONAR LECCION
        // ======================================

        if (idUnidad != null) {

            leccionActual =
                aprendizajeService.obtenerLeccion(
                    correo,
                    idCurso,
                    idModulo,
                    idUnidad
                );

        } else if (!lecciones.isEmpty()) {

            leccionActual = lecciones.get(0);

        }

        // ======================================
        // VARIABLES DE NAVEGACION
        // ======================================

        Unidad leccionAnterior = null;

        Unidad siguienteLeccion = null;

        Modulo moduloAnterior = null;

        Modulo siguienteModulo = null;

        int numeroLeccionActual = 0;

        // ======================================
        // NAVEGACION ENTRE LECCIONES
        // ======================================

        if (leccionActual != null) {

            for (int i = 0; i < lecciones.size(); i++) {

                Unidad unidad = lecciones.get(i);

                if (unidad.getIdUnidad().equals(
                        leccionActual.getIdUnidad())) {

                    numeroLeccionActual = i + 1;

                    if (i > 0) {

                        leccionAnterior =
                            lecciones.get(i - 1);

                    }

                    if (i < lecciones.size() - 1) {

                        siguienteLeccion =
                            lecciones.get(i + 1);

                    }

                    break;

                }

            }

        }

        // ======================================
        // NAVEGACION ENTRE MODULOS
        // ======================================

        for (int i = 0; i < modulos.size(); i++) {

            Modulo modulo = modulos.get(i);

            if (modulo.getIdModulo().equals(
                    moduloActual.getIdModulo())) {

                if (i > 0) {

                    moduloAnterior =
                        modulos.get(i - 1);

                }

                if (i < modulos.size() - 1) {

                    siguienteModulo =
                        modulos.get(i + 1);

                }

                break;

            }

        }

        // ======================================
        // DISPONIBILIDAD DE MATERIAL EDUCATIVO
        // ======================================

        boolean videoDisponible =
            aprendizajeService.tieneVideo(
                leccionActual
            );

        boolean documentoDisponible =
            aprendizajeService.tieneDocumento(
                leccionActual
            );

        // ======================================
        // GENERAR RUTAS PROTEGIDAS
        // ======================================

        String videoUrl = null;

        String documentoUrl = null;

        if (leccionActual != null) {

            String rutaMaterial =
                "/estudiante/material/"
                + idCurso
                + "/"
                + idModulo
                + "/"
                + leccionActual.getIdUnidad();

            if (videoDisponible) {

                videoUrl =
                    rutaMaterial + "/video";

            }

            if (documentoDisponible) {

                documentoUrl =
                    rutaMaterial + "/documento";

            }

        }

        // ======================================
        // OBTENER PROGRESO ACADEMICO
        // ======================================

        ProgresoService.ResumenProgreso progreso =
            progresoService.obtenerProgresoCurso(
                correo,
                idCurso
            );

        boolean moduloActualCompletado =
            progresoService.moduloCompletado(
                correo,
                idCurso,
                idModulo
            );

        // ======================================
        // VALIDAR DISPONIBILIDAD DE FINALIZACION
        // ======================================

        boolean puedeCompletarModulo =
            !lecciones.isEmpty()
            && !moduloActualCompletado;

        // ======================================
        // ENVIAR DATOS DEL CURSO
        // ======================================

        model.addAttribute(
            "curso",
            curso
        );

        model.addAttribute(
            "modulos",
            modulos
        );

        model.addAttribute(
            "moduloActual",
            moduloActual
        );

        model.addAttribute(
            "totalModulos",
            modulos.size()
        );

        // ======================================
        // ENVIAR DATOS DE LAS LECCIONES
        // ======================================

        model.addAttribute(
            "lecciones",
            lecciones
        );

        model.addAttribute(
            "leccionActual",
            leccionActual
        );

        model.addAttribute(
            "totalLecciones",
            lecciones.size()
        );

        model.addAttribute(
            "numeroLeccionActual",
            numeroLeccionActual
        );

        model.addAttribute(
            "tieneLecciones",
            !lecciones.isEmpty()
        );

        // ======================================
        // ENVIAR DATOS DE NAVEGACION
        // ======================================

        model.addAttribute(
            "leccionAnterior",
            leccionAnterior
        );

        model.addAttribute(
            "siguienteLeccion",
            siguienteLeccion
        );

        model.addAttribute(
            "moduloAnterior",
            moduloAnterior
        );

        model.addAttribute(
            "siguienteModulo",
            siguienteModulo
        );

        // ======================================
        // ENVIAR MATERIAL EDUCATIVO
        // ======================================

        model.addAttribute(
            "videoDisponible",
            videoDisponible
        );

        model.addAttribute(
            "documentoDisponible",
            documentoDisponible
        );

        model.addAttribute(
            "videoUrl",
            videoUrl
        );

        model.addAttribute(
            "documentoUrl",
            documentoUrl
        );

        // ======================================
        // ENVIAR PROGRESO ACADEMICO
        // ======================================

        model.addAttribute(
            "progreso",
            progreso
        );

        model.addAttribute(
            "moduloActualCompletado",
            moduloActualCompletado
        );

        model.addAttribute(
            "puedeCompletarModulo",
            puedeCompletarModulo
        );

        // ======================================
        // MOSTRAR INTERFAZ DEL ESTUDIANTE
        // ======================================

        return "estudiante/contenido-curso";

    }

}