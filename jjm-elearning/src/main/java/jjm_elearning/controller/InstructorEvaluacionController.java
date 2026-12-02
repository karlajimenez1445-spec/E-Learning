package jjm_elearning.controller;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import jjm_elearning.model.Evaluacion;
import jjm_elearning.service.EvaluacionService;

@RestController
@RequestMapping("/instructor/evaluaciones")
public class InstructorEvaluacionController {

    private final EvaluacionService evaluacionService;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public InstructorEvaluacionController(
            EvaluacionService evaluacionService) {

        this.evaluacionService = evaluacionService;

    }

    // ==========================================
    // CREAR EVALUACION DE MODULO
    // COMPATIBILIDAD CON EL SISTEMA ANTERIOR
    // ==========================================

    @PostMapping("/cursos/{idCurso}/modulos/{idModulo}")
    public ResponseEntity<Map<String, Object>> crearEvaluacion(
            @PathVariable Long idCurso,
            @PathVariable Long idModulo,
            @RequestBody DatosEvaluacion datos,
            Principal principal) {

        validarDatosEvaluacion(datos);

        Evaluacion evaluacion =
            evaluacionService.crearEvaluacion(
                obtenerCorreo(principal),
                idCurso,
                idModulo,
                datos.titulo(),
                datos.descripcion(),
                datos.instrucciones(),
                datos.calificacionMinima()
            );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .cacheControl(CacheControl.noStore())
            .body(generarRespuesta(
                "Evaluacion creada correctamente.",
                idCurso,
                idModulo,
                evaluacion
            ));

    }

    // ==========================================
    // CONSULTAR EVALUACION DE MODULO
    // ==========================================

    @GetMapping("/cursos/{idCurso}/modulos/{idModulo}")
    public ResponseEntity<Map<String, Object>> consultarEvaluacion(
            @PathVariable Long idCurso,
            @PathVariable Long idModulo,
            Principal principal) {

        Evaluacion evaluacion =
            evaluacionService.consultarEvaluacion(
                obtenerCorreo(principal),
                idCurso,
                idModulo
            );

        return ResponseEntity
            .ok()
            .cacheControl(CacheControl.noStore())
            .body(generarRespuesta(
                "Evaluacion consultada correctamente.",
                idCurso,
                idModulo,
                evaluacion
            ));

    }

    // ==========================================
    // EDITAR EVALUACION DE MODULO
    // ==========================================

    @PostMapping(
        "/cursos/{idCurso}/modulos/{idModulo}/editar"
    )
    public ResponseEntity<Map<String, Object>> editarEvaluacion(
            @PathVariable Long idCurso,
            @PathVariable Long idModulo,
            @RequestBody DatosEvaluacion datos,
            Principal principal) {

        validarDatosEvaluacion(datos);

        Evaluacion evaluacion =
            evaluacionService.editarEvaluacion(
                obtenerCorreo(principal),
                idCurso,
                idModulo,
                datos.titulo(),
                datos.descripcion(),
                datos.instrucciones(),
                datos.calificacionMinima()
            );

        return ResponseEntity
            .ok()
            .cacheControl(CacheControl.noStore())
            .body(generarRespuesta(
                "Evaluacion actualizada correctamente.",
                idCurso,
                idModulo,
                evaluacion
            ));

    }

    // ==========================================
    // PUBLICAR EVALUACION DE MODULO
    // ==========================================

    @PostMapping(
        "/cursos/{idCurso}/modulos/{idModulo}/publicar"
    )
    public ResponseEntity<Map<String, Object>> publicarEvaluacion(
            @PathVariable Long idCurso,
            @PathVariable Long idModulo,
            Principal principal) {

        Evaluacion evaluacion =
            evaluacionService.publicarEvaluacion(
                obtenerCorreo(principal),
                idCurso,
                idModulo
            );

        return ResponseEntity
            .ok()
            .cacheControl(CacheControl.noStore())
            .body(generarRespuesta(
                "Evaluacion publicada correctamente.",
                idCurso,
                idModulo,
                evaluacion
            ));

    }

    // ==========================================
    // CREAR EXAMEN FINAL DEL CURSO
    // ==========================================

    @PostMapping("/cursos/{idCurso}/final")
    public ResponseEntity<Map<String, Object>> crearExamenFinal(
            @PathVariable Long idCurso,
            @RequestBody DatosExamenFinal datos,
            Principal principal) {

        validarDatosExamenFinal(datos);

        Evaluacion evaluacion =
            evaluacionService.crearExamenFinal(
                obtenerCorreo(principal),
                idCurso,
                datos.titulo(),
                datos.descripcion(),
                datos.instrucciones()
            );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .cacheControl(CacheControl.noStore())
            .body(generarRespuesta(
                "Examen final creado correctamente.",
                idCurso,
                null,
                evaluacion
            ));

    }

    // ==========================================
    // CONSULTAR EXAMEN FINAL DEL CURSO
    // ==========================================

    @GetMapping("/cursos/{idCurso}/final")
    public ResponseEntity<Map<String, Object>> consultarExamenFinal(
            @PathVariable Long idCurso,
            Principal principal) {

        Evaluacion evaluacion =
            evaluacionService.consultarExamenFinal(
                obtenerCorreo(principal),
                idCurso
            );

        return ResponseEntity
            .ok()
            .cacheControl(CacheControl.noStore())
            .body(generarRespuesta(
                "Examen final consultado correctamente.",
                idCurso,
                null,
                evaluacion
            ));

    }

    // ==========================================
    // EDITAR EXAMEN FINAL
    // ==========================================

    @PostMapping("/cursos/{idCurso}/final/editar")
    public ResponseEntity<Map<String, Object>> editarExamenFinal(
            @PathVariable Long idCurso,
            @RequestBody DatosExamenFinal datos,
            Principal principal) {

        validarDatosExamenFinal(datos);

        Evaluacion evaluacion =
            evaluacionService.editarExamenFinal(
                obtenerCorreo(principal),
                idCurso,
                datos.titulo(),
                datos.descripcion(),
                datos.instrucciones()
            );

        return ResponseEntity
            .ok()
            .cacheControl(CacheControl.noStore())
            .body(generarRespuesta(
                "Examen final actualizado correctamente.",
                idCurso,
                null,
                evaluacion
            ));

    }

    // ==========================================
    // CONSULTAR RESUMEN DEL EXAMEN FINAL
    // ==========================================

    @GetMapping("/cursos/{idCurso}/final/resumen")
    public ResponseEntity<Map<String, Object>> consultarResumenExamenFinal(
            @PathVariable Long idCurso,
            Principal principal) {

        EvaluacionService.ResumenExamenFinal resumen =
            evaluacionService.consultarResumenExamenFinal(
                obtenerCorreo(principal),
                idCurso
            );

        Map<String, Object> respuesta =
            new LinkedHashMap<>();

        respuesta.put("exito", true);

        respuesta.put(
            "mensaje",
            "Resumen del examen final consultado correctamente."
        );

        respuesta.put(
            "idCurso",
            resumen.idCurso()
        );

        respuesta.put(
            "idEvaluacion",
            resumen.idEvaluacion()
        );

        respuesta.put(
            "titulo",
            resumen.titulo()
        );

        respuesta.put(
            "estado",
            resumen.estado().name()
        );

        respuesta.put(
            "totalModulos",
            resumen.totalModulos()
        );

        respuesta.put(
            "preguntasPorModulo",
            resumen.preguntasPorModulo()
        );

        respuesta.put(
            "preguntasRequeridas",
            resumen.preguntasRequeridas()
        );

        respuesta.put(
            "totalPreguntas",
            resumen.totalPreguntas()
        );

        respuesta.put(
            "preguntasFaltantes",
            resumen.preguntasFaltantes()
        );

        respuesta.put(
            "intentosPermitidos",
            resumen.intentosPermitidos()
        );

        respuesta.put(
            "calificacionMinima",
            resumen.calificacionMinima()
        );

        respuesta.put(
            "preguntasCompletas",
            resumen.preguntasCompletas()
        );

        respuesta.put(
            "distribucionCompleta",
            resumen.preguntasCompletas()
        );

        respuesta.put(
            "modulos",
            resumen.modulos()
        );

        return ResponseEntity
            .ok()
            .cacheControl(CacheControl.noStore())
            .body(respuesta);

    }

    // ==========================================
    // PUBLICAR EXAMEN FINAL
    // ==========================================

    @PostMapping("/cursos/{idCurso}/final/publicar")
    public ResponseEntity<Map<String, Object>> publicarExamenFinal(
            @PathVariable Long idCurso,
            Principal principal) {

        Evaluacion evaluacion =
            evaluacionService.publicarExamenFinal(
                obtenerCorreo(principal),
                idCurso
            );

        return ResponseEntity
            .ok()
            .cacheControl(CacheControl.noStore())
            .body(generarRespuesta(
                "Examen final publicado correctamente.",
                idCurso,
                null,
                evaluacion
            ));

    }

    // ==========================================
    // VALIDAR DATOS DE EVALUACION DE MODULO
    // ==========================================

    private void validarDatosEvaluacion(
            DatosEvaluacion datos) {

        if (datos == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debes proporcionar los datos de la evaluacion."
            );

        }

    }

    // ==========================================
    // VALIDAR DATOS DEL EXAMEN FINAL
    // ==========================================

    private void validarDatosExamenFinal(
            DatosExamenFinal datos) {

        if (datos == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debes proporcionar los datos del examen final."
            );

        }

    }

    // ==========================================
    // OBTENER USUARIO AUTENTICADO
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
    // GENERAR RESPUESTA JSON
    // ==========================================

    private Map<String, Object> generarRespuesta(
            String mensaje,
            Long idCurso,
            Long idModulo,
            Evaluacion evaluacion) {

        Map<String, Object> respuesta =
            new LinkedHashMap<>();

        respuesta.put("exito", true);

        respuesta.put("mensaje", mensaje);

        respuesta.put("idCurso", idCurso);

        respuesta.put("idModulo", idModulo);

        respuesta.put(
            "idEvaluacion",
            evaluacion.getIdEvaluacion()
        );

        respuesta.put(
            "tipoEvaluacion",
            evaluacion.getTipoEvaluacion().name()
        );

        respuesta.put(
            "titulo",
            evaluacion.getTitulo()
        );

        respuesta.put(
            "descripcion",
            evaluacion.getDescripcion()
        );

        respuesta.put(
            "instrucciones",
            evaluacion.getInstrucciones()
        );

        respuesta.put(
            "calificacionMinima",
            evaluacion.getCalificacionMinima()
        );

        respuesta.put(
            "intentosPermitidos",
            evaluacion.getIntentosPermitidos()
        );

        respuesta.put(
            "estado",
            evaluacion.getEstado().name()
        );

        respuesta.put(
            "fechaCreacion",
            evaluacion.getFechaCreacion()
        );

        respuesta.put(
            "fechaActualizacion",
            evaluacion.getFechaActualizacion()
        );

        boolean examenFinal =
            evaluacion.getTipoEvaluacion()
                == jjm_elearning.model.TipoEvaluacion.FINAL;

        respuesta.put(
            "examenFinal",
            examenFinal
        );

        if (examenFinal) {

            respuesta.put(
                "totalModulos",
                EvaluacionService.MODULOS_REQUERIDOS
            );

            respuesta.put(
                "preguntasPorModulo",
                EvaluacionService.PREGUNTAS_POR_MODULO
            );

            respuesta.put(
                "preguntasRequeridas",
                EvaluacionService.TOTAL_PREGUNTAS_FINAL
            );

            respuesta.put(
                "opcionesPorPregunta",
                4
            );

            respuesta.put(
                "aciertosMinimos",
                24
            );

        }

        return respuesta;

    }

    // ==========================================
    // MANEJO DE ERRORES DEL SERVICIO
    // ==========================================

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> manejarError(
            ResponseStatusException exception) {

        int codigo =
            exception.getStatusCode().value();

        String mensaje =
            codigo >= 500
                ? "Ocurrio un error interno."
                : exception.getReason();

        if (mensaje == null || mensaje.isBlank()) {

            mensaje =
                "No fue posible procesar la solicitud.";

        }

        return ResponseEntity
            .status(exception.getStatusCode())
            .cacheControl(CacheControl.noStore())
            .body(generarError(
                codigo,
                mensaje
            ));

    }

    // ==========================================
    // MANEJAR JSON INCORRECTO
    // ==========================================

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> manejarJsonIncorrecto(
            HttpMessageNotReadableException exception) {

        return ResponseEntity
            .badRequest()
            .cacheControl(CacheControl.noStore())
            .body(generarError(
                400,
                "Los datos enviados no tienen un formato valido."
            ));

    }

    // ==========================================
    // MANEJAR IDENTIFICADORES INCORRECTOS
    // ==========================================

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> manejarIdentificadorIncorrecto(
            MethodArgumentTypeMismatchException exception) {

        return ResponseEntity
            .badRequest()
            .cacheControl(CacheControl.noStore())
            .body(generarError(
                400,
                "El identificador proporcionado no es valido."
            ));

    }

    // ==========================================
    // GENERAR RESPUESTA DE ERROR
    // ==========================================

    private Map<String, Object> generarError(
            int codigo,
            String mensaje) {

        Map<String, Object> respuesta =
            new LinkedHashMap<>();

        respuesta.put("exito", false);

        respuesta.put("codigo", codigo);

        respuesta.put("mensaje", mensaje);

        return respuesta;

    }

    // ==========================================
    // DATOS DE EVALUACION DE MODULO
    // ==========================================

    public record DatosEvaluacion(

        String titulo,

        String descripcion,

        String instrucciones,

        BigDecimal calificacionMinima

    ) {}

    // ==========================================
    // DATOS DEL EXAMEN FINAL
    // ==========================================

    public record DatosExamenFinal(

        String titulo,

        String descripcion,

        String instrucciones

    ) {}

}