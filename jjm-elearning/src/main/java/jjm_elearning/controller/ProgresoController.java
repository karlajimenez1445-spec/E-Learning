package jjm_elearning.controller;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ExceptionHandler;

import org.springframework.web.server.ResponseStatusException;

import jjm_elearning.service.ProgresoService;
import jjm_elearning.service.ProgresoService.ResumenProgreso;

@RestController
@RequestMapping("/estudiante/progreso")
public class ProgresoController {

    private final ProgresoService progresoService;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public ProgresoController(
            ProgresoService progresoService) {

        this.progresoService = progresoService;

    }

    // ==========================================
    // OBTENER CORREO DEL ESTUDIANTE
    // ==========================================

    private String obtenerCorreo(
            Principal principal) {

        if (principal == null ||
            principal.getName() == null ||
            principal.getName().isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Debes iniciar sesión."
            );

        }

        return principal.getName();

    }

    // ==========================================
    // CONSULTAR PROGRESO GENERAL DEL CURSO
    // ==========================================

    @GetMapping(
        value = "/cursos/{idCurso}",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Map<String, Object>>
            consultarProgresoCurso(

            @PathVariable("idCurso")
            Long idCurso,

            Principal principal) {

        String correo =
            obtenerCorreo(principal);

        ResumenProgreso resumen =
            progresoService.obtenerProgresoCurso(
                correo,
                idCurso
            );

        Map<String, Object> respuesta =
            generarRespuestaProgreso(resumen);

        respuesta.put(
            "mensaje",
            "Progreso consultado correctamente."
        );

        return ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .body(respuesta);

    }

    // ==========================================
    // CONSULTAR PROGRESO DE UN MODULO
    // ==========================================

    @GetMapping(
        value = "/cursos/{idCurso}/modulos/{idModulo}",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Map<String, Object>>
            consultarProgresoModulo(

            @PathVariable("idCurso")
            Long idCurso,

            @PathVariable("idModulo")
            Long idModulo,

            Principal principal) {

        String correo =
            obtenerCorreo(principal);

        boolean completado =
            progresoService.moduloCompletado(
                correo,
                idCurso,
                idModulo
            );

        LocalDateTime fechaFinalizacion =
            progresoService.obtenerFechaFinalizacion(
                correo,
                idCurso,
                idModulo
            );

        Map<String, Object> respuesta =
            new LinkedHashMap<>();

        respuesta.put(
            "exito",
            true
        );

        respuesta.put(
            "idCurso",
            idCurso
        );

        respuesta.put(
            "idModulo",
            idModulo
        );

        respuesta.put(
            "completado",
            completado
        );

        respuesta.put(
            "fechaFinalizacion",
            fechaFinalizacion
        );

        return ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .body(respuesta);

    }

    // ==========================================
    // MARCAR MODULO COMO COMPLETADO
    // ==========================================

    @PostMapping(
        value = "/cursos/{idCurso}/modulos/{idModulo}/completar",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Map<String, Object>>
            completarModulo(

            @PathVariable("idCurso")
            Long idCurso,

            @PathVariable("idModulo")
            Long idModulo,

            Principal principal) {

        String correo =
            obtenerCorreo(principal);

        ResumenProgreso resumen =
            progresoService.marcarModuloCompletado(
                correo,
                idCurso,
                idModulo
            );

        Map<String, Object> respuesta =
            generarRespuestaProgreso(resumen);

        respuesta.put(
            "idModulo",
            idModulo
        );

        respuesta.put(
            "completado",
            true
        );

        respuesta.put(
            "mensaje",
            "El módulo está registrado como completado."
        );

        return ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .body(respuesta);

    }

    // ==========================================
    // GENERAR RESPUESTA DEL PROGRESO
    // ==========================================

    private Map<String, Object>
            generarRespuestaProgreso(
                ResumenProgreso resumen) {

        Map<String, Object> respuesta =
            new LinkedHashMap<>();

        respuesta.put(
            "exito",
            true
        );

        respuesta.put(
            "idInscripcion",
            resumen.idInscripcion()
        );

        respuesta.put(
            "idCurso",
            resumen.idCurso()
        );

        respuesta.put(
            "totalModulos",
            resumen.totalModulos()
        );

        respuesta.put(
            "totalCompletados",
            resumen.totalCompletados()
        );

        respuesta.put(
            "totalPendientes",
            resumen.totalPendientes()
        );

        respuesta.put(
            "porcentaje",
            resumen.porcentaje()
        );

        respuesta.put(
            "todosCompletados",
            resumen.todosCompletados()
        );

        respuesta.put(
            "modulosCompletados",
            resumen.modulosCompletados()
        );

        return respuesta;

    }

    // ==========================================
    // MANEJO DE ERRORES CONTROLADOS
    // ==========================================

    @ExceptionHandler(
        ResponseStatusException.class
    )
    public ResponseEntity<Map<String, Object>>
            manejarError(
                ResponseStatusException ex) {

        Map<String, Object> respuesta =
            new LinkedHashMap<>();

        int codigo =
            ex.getStatusCode().value();

        String mensaje =
            codigo >= 500
                ? "Ocurrió un error interno."
                : ex.getReason();

        if (mensaje == null ||
            mensaje.isBlank()) {

            mensaje =
                "No fue posible procesar la solicitud.";

        }

        respuesta.put(
            "exito",
            false
        );

        respuesta.put(
            "codigo",
            codigo
        );

        respuesta.put(
            "mensaje",
            mensaje
        );

        return ResponseEntity
            .status(ex.getStatusCode())
            .cacheControl(CacheControl.noStore())
            .body(respuesta);

    }

}