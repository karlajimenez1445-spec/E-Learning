package jjm_elearning.controller;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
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

import jjm_elearning.model.EstadoIntento;

import jjm_elearning.service.EvaluacionService;
import jjm_elearning.service.IntentoEvaluacionService;
import jjm_elearning.service.IntentoEvaluacionService.ResumenIntento;
import jjm_elearning.service.IntentoEvaluacionService.PreguntaEstudiante;
import jjm_elearning.service.IntentoEvaluacionService.DisponibilidadExamenFinal;

@RestController
@RequestMapping("/estudiante/evaluaciones/cursos/{idCurso}")
public class EstudianteEvaluacionController {

    private final IntentoEvaluacionService intentoService;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public EstudianteEvaluacionController(
            IntentoEvaluacionService intentoService) {

        this.intentoService = intentoService;

    }

    // ==========================================
    // INICIAR EVALUACION DE MODULO
    // COMPATIBILIDAD CON EL SISTEMA ANTERIOR
    // ==========================================

    @PostMapping("/modulos/{idModulo}/iniciar")
    public ResponseEntity<Map<String, Object>> iniciarIntento(
            @PathVariable Long idCurso,
            @PathVariable Long idModulo,
            Principal principal) {

        ResumenIntento intento =
            intentoService.iniciarIntento(
                obtenerCorreo(principal),
                idCurso,
                idModulo
            );

        return generarRespuesta(
            "Intento disponible correctamente.",
            idCurso,
            idModulo,
            intento
        );

    }

    // ==========================================
    // CONSULTAR PREGUNTAS DE MODULO
    // ==========================================

    @GetMapping(
        "/modulos/{idModulo}/intentos/{idIntento}/preguntas"
    )
    public ResponseEntity<Map<String, Object>> consultarPreguntas(
            @PathVariable Long idCurso,
            @PathVariable Long idModulo,
            @PathVariable Long idIntento,
            Principal principal) {

        List<PreguntaEstudiante> preguntas =
            intentoService.consultarPreguntas(
                obtenerCorreo(principal),
                idCurso,
                idModulo,
                idIntento
            );

        return generarRespuestaPreguntas(
            idCurso,
            idModulo,
            idIntento,
            preguntas
        );

    }

    // ==========================================
    // FINALIZAR EVALUACION DE MODULO
    // ==========================================

    @PostMapping(
        "/modulos/{idModulo}/intentos/{idIntento}/finalizar"
    )
    public ResponseEntity<Map<String, Object>> finalizarIntento(
            @PathVariable Long idCurso,
            @PathVariable Long idModulo,
            @PathVariable Long idIntento,
            @RequestBody DatosRespuestas datos,
            Principal principal) {

        validarRespuestas(datos);

        ResumenIntento intento =
            intentoService.finalizarIntento(
                obtenerCorreo(principal),
                idCurso,
                idModulo,
                idIntento,
                datos.respuestas()
            );

        return generarRespuesta(
            "Resultado de la evaluacion disponible.",
            idCurso,
            idModulo,
            intento
        );

    }

    // ==========================================
    // CONSULTAR HISTORIAL DE MODULO
    // ==========================================

    @GetMapping("/modulos/{idModulo}/historial")
    public ResponseEntity<Map<String, Object>> consultarHistorial(
            @PathVariable Long idCurso,
            @PathVariable Long idModulo,
            Principal principal) {

        List<ResumenIntento> intentos =
            intentoService.consultarHistorial(
                obtenerCorreo(principal),
                idCurso,
                idModulo
            );

        return generarRespuestaHistorial(
            idCurso,
            idModulo,
            intentos
        );

    }

    // ==========================================
    // CONSULTAR RESULTADO DE MODULO
    // ==========================================

    @GetMapping(
        "/modulos/{idModulo}/intentos/{idIntento}/resultado"
    )
    public ResponseEntity<Map<String, Object>> consultarResultado(
            @PathVariable Long idCurso,
            @PathVariable Long idModulo,
            @PathVariable Long idIntento,
            Principal principal) {

        ResumenIntento intento =
            intentoService.consultarResultado(
                obtenerCorreo(principal),
                idCurso,
                idModulo,
                idIntento
            );

        return generarRespuesta(
            "Resultado consultado correctamente.",
            idCurso,
            idModulo,
            intento
        );

    }

    // ==========================================
    // CONSULTAR DISPONIBILIDAD DEL EXAMEN FINAL
    // ==========================================

    @GetMapping("/final/disponibilidad")
    public ResponseEntity<Map<String, Object>> consultarDisponibilidadExamenFinal(
            @PathVariable Long idCurso,
            Principal principal) {

        DisponibilidadExamenFinal disponibilidad =
            intentoService
                .consultarDisponibilidadExamenFinal(
                    obtenerCorreo(principal),
                    idCurso
                );

        Map<String, Object> respuesta =
            new LinkedHashMap<>();

        respuesta.put("exito", true);

        respuesta.put("examenFinal", true);

        respuesta.put(
            "idCurso",
            disponibilidad.idCurso()
        );

        respuesta.put(
            "idEvaluacion",
            disponibilidad.idEvaluacion()
        );

        respuesta.put(
            "totalModulos",
            disponibilidad.totalModulos()
        );

        respuesta.put(
            "modulosCompletados",
            disponibilidad.modulosCompletados()
        );

        respuesta.put(
            "modulosTerminados",
            disponibilidad.modulosTerminados()
        );

        respuesta.put(
            "publicado",
            disponibilidad.publicado()
        );

        respuesta.put(
            "disponible",
            disponibilidad.disponible()
        );

        respuesta.put(
            "aprobado",
            disponibilidad.aprobado()
        );

        respuesta.put(
            "intentoEnProgreso",
            disponibilidad.intentoEnProgreso()
        );

        respuesta.put(
            "totalPreguntas",
            disponibilidad.totalPreguntas()
        );

        respuesta.put(
            "preguntasPorModulo",
            EvaluacionService.PREGUNTAS_POR_MODULO
        );

        respuesta.put(
            "intentosMaximos",
            disponibilidad.intentosMaximos()
        );

        respuesta.put(
            "intentosUtilizados",
            disponibilidad.intentosUtilizados()
        );

        respuesta.put(
            "intentosRestantes",
            disponibilidad.intentosRestantes()
        );

        respuesta.put(
            "calificacionMinima",
            disponibilidad.calificacionMinima()
        );

        respuesta.put(
            "aciertosMinimos",
            24
        );

        respuesta.put(
            "mensaje",
            disponibilidad.mensaje()
        );

        return responder(respuesta);

    }

    // ==========================================
    // INICIAR O RECUPERAR EXAMEN FINAL
    // ==========================================

    @PostMapping("/final/iniciar")
    public ResponseEntity<Map<String, Object>> iniciarExamenFinal(
            @PathVariable Long idCurso,
            Principal principal) {

        ResumenIntento intento =
            intentoService.iniciarExamenFinal(
                obtenerCorreo(principal),
                idCurso
            );

        return generarRespuesta(
            "Intento del examen final disponible correctamente.",
            idCurso,
            null,
            intento
        );

    }

    // ==========================================
    // CONSULTAR LAS 30 PREGUNTAS
    // DEL EXAMEN FINAL
    // ==========================================

    @GetMapping(
        "/final/intentos/{idIntento}/preguntas"
    )
    public ResponseEntity<Map<String, Object>> consultarPreguntasExamenFinal(
            @PathVariable Long idCurso,
            @PathVariable Long idIntento,
            Principal principal) {

        List<PreguntaEstudiante> preguntas =
            intentoService
                .consultarPreguntasExamenFinal(
                    obtenerCorreo(principal),
                    idCurso,
                    idIntento
                );

        return generarRespuestaPreguntas(
            idCurso,
            null,
            idIntento,
            preguntas
        );

    }

    // ==========================================
    // FINALIZAR Y CALIFICAR EXAMEN FINAL
    // ==========================================

    @PostMapping(
        "/final/intentos/{idIntento}/finalizar"
    )
    public ResponseEntity<Map<String, Object>> finalizarExamenFinal(
            @PathVariable Long idCurso,
            @PathVariable Long idIntento,
            @RequestBody DatosRespuestas datos,
            Principal principal) {

        validarRespuestas(datos);

        ResumenIntento intento =
            intentoService.finalizarExamenFinal(
                obtenerCorreo(principal),
                idCurso,
                idIntento,
                datos.respuestas()
            );

        String mensaje;

        if (Boolean.TRUE.equals(
                intento.aprobado())) {

            mensaje =
                "Felicidades, has aprobado el examen final.";

        } else {

            mensaje =
                "Examen final calificado. Consulta tu resultado.";

        }

        return generarRespuesta(
            mensaje,
            idCurso,
            null,
            intento
        );

    }

    // ==========================================
    // CONSULTAR HISTORIAL DEL EXAMEN FINAL
    // ==========================================

    @GetMapping("/final/historial")
    public ResponseEntity<Map<String, Object>> consultarHistorialExamenFinal(
            @PathVariable Long idCurso,
            Principal principal) {

        List<ResumenIntento> intentos =
            intentoService
                .consultarHistorialExamenFinal(
                    obtenerCorreo(principal),
                    idCurso
                );

        return generarRespuestaHistorial(
            idCurso,
            null,
            intentos
        );

    }

    // ==========================================
    // CONSULTAR RESULTADO DEL EXAMEN FINAL
    // ==========================================

    @GetMapping(
        "/final/intentos/{idIntento}/resultado"
    )
    public ResponseEntity<Map<String, Object>> consultarResultadoExamenFinal(
            @PathVariable Long idCurso,
            @PathVariable Long idIntento,
            Principal principal) {

        ResumenIntento intento =
            intentoService
                .consultarResultadoExamenFinal(
                    obtenerCorreo(principal),
                    idCurso,
                    idIntento
                );

        return generarRespuesta(
            "Resultado del examen final consultado correctamente.",
            idCurso,
            null,
            intento
        );

    }

    // ==========================================
    // GENERAR RESPUESTA DE INTENTO
    // ==========================================

    private ResponseEntity<Map<String, Object>> generarRespuesta(
            String mensaje,
            Long idCurso,
            Long idModulo,
            ResumenIntento intento) {

        Map<String, Object> respuesta =
            new LinkedHashMap<>();

        boolean examenFinal =
            idModulo == null;

        respuesta.put("exito", true);

        respuesta.put("mensaje", mensaje);

        respuesta.put("idCurso", idCurso);

        respuesta.put("idModulo", idModulo);

        respuesta.put(
            "examenFinal",
            examenFinal
        );

        respuesta.put(
            "idIntento",
            intento.idIntento()
        );

        respuesta.put(
            "numeroIntento",
            intento.numeroIntento()
        );

        respuesta.put(
            "intentosMaximos",
            intento.intentosMaximos()
        );

        respuesta.put(
            "calificacion",
            intento.calificacion()
        );

        respuesta.put(
            "calificacionMinima",
            intento.calificacionMinima()
        );

        respuesta.put(
            "estado",
            intento.estado().name()
        );

        respuesta.put(
            "aprobado",
            intento.aprobado()
        );

        respuesta.put(
            "finalizado",
            intento.estado()
                == EstadoIntento.FINALIZADO
        );

        respuesta.put(
            "intento",
            intento
        );

        if (examenFinal) {

            respuesta.put(
                "totalPreguntas",
                EvaluacionService.TOTAL_PREGUNTAS_FINAL
            );

            respuesta.put(
                "aciertosMinimos",
                24
            );

        }

        return responder(respuesta);

    }

    // ==========================================
    // GENERAR RESPUESTA DE PREGUNTAS
    // SIN EXPONER LAS RESPUESTAS CORRECTAS
    // ==========================================

    private ResponseEntity<Map<String, Object>> generarRespuestaPreguntas(
            Long idCurso,
            Long idModulo,
            Long idIntento,
            List<PreguntaEstudiante> preguntas) {

        Map<String, Object> respuesta =
            new LinkedHashMap<>();

        boolean examenFinal =
            idModulo == null;

        respuesta.put("exito", true);

        respuesta.put("idCurso", idCurso);

        respuesta.put("idModulo", idModulo);

        respuesta.put("idIntento", idIntento);

        respuesta.put(
            "examenFinal",
            examenFinal
        );

        respuesta.put(
            "totalPreguntas",
            preguntas.size()
        );

        respuesta.put(
            "preguntas",
            preguntas
        );

        if (examenFinal) {

            respuesta.put(
                "preguntasRequeridas",
                EvaluacionService.TOTAL_PREGUNTAS_FINAL
            );

            respuesta.put(
                "calificacionMinima",
                EvaluacionService.CALIFICACION_MINIMA_FINAL
            );

            respuesta.put(
                "responderTodas",
                true
            );

        }

        return responder(respuesta);

    }

    // ==========================================
    // GENERAR HISTORIAL DE INTENTOS
    // ==========================================

    private ResponseEntity<Map<String, Object>> generarRespuestaHistorial(
            Long idCurso,
            Long idModulo,
            List<ResumenIntento> intentos) {

        Map<String, Object> respuesta =
            new LinkedHashMap<>();

        int intentosMaximos =
            EvaluacionService.INTENTOS_MAXIMOS;

        int ultimoNumeroIntento =
            intentos.stream()
                .mapToInt(
                    ResumenIntento::numeroIntento
                )
                .max()
                .orElse(0);

        int intentosUtilizados =
            Math.max(
                intentos.size(),
                ultimoNumeroIntento
            );

        int intentosRestantes =
            Math.max(
                0,
                intentosMaximos - intentosUtilizados
            );

        boolean aprobado =
            intentos.stream()
                .anyMatch(intento ->
                    intento.estado()
                        == EstadoIntento.FINALIZADO
                    && Boolean.TRUE.equals(
                        intento.aprobado()
                    )
                );

        boolean intentoEnProgreso =
            intentos.stream()
                .anyMatch(intento ->
                    intento.estado()
                        == EstadoIntento.EN_PROGRESO
                );

        long intentosFinalizados =
            intentos.stream()
                .filter(intento ->
                    intento.estado()
                        == EstadoIntento.FINALIZADO
                )
                .count();

        respuesta.put("exito", true);

        respuesta.put("idCurso", idCurso);

        respuesta.put("idModulo", idModulo);

        respuesta.put(
            "examenFinal",
            idModulo == null
        );

        respuesta.put(
            "intentosMaximos",
            intentosMaximos
        );

        respuesta.put(
            "totalIntentos",
            intentos.size()
        );

        respuesta.put(
            "intentosUtilizados",
            intentosUtilizados
        );

        respuesta.put(
            "intentosRestantes",
            intentosRestantes
        );

        respuesta.put(
            "intentosFinalizados",
            intentosFinalizados
        );

        respuesta.put(
            "intentoEnProgreso",
            intentoEnProgreso
        );

        respuesta.put(
            "aprobado",
            aprobado
        );

        respuesta.put(
            "intentosAgotados",
            intentosRestantes == 0
                && !intentoEnProgreso
                && !aprobado
        );

        respuesta.put(
            "intentos",
            intentos
        );

        if (idModulo == null) {

            respuesta.put(
                "totalPreguntas",
                EvaluacionService.TOTAL_PREGUNTAS_FINAL
            );

            respuesta.put(
                "calificacionMinima",
                EvaluacionService.CALIFICACION_MINIMA_FINAL
            );

        }

        return responder(respuesta);

    }

    // ==========================================
    // VALIDAR RESPUESTAS ENVIADAS
    // ==========================================

    private void validarRespuestas(
            DatosRespuestas datos) {

        if (datos == null
                || datos.respuestas() == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debes enviar las respuestas."
            );

        }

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
    // GENERAR RESPUESTA SIN CACHE
    // ==========================================

    private ResponseEntity<Map<String, Object>> responder(
            Map<String, Object> respuesta) {

        return ResponseEntity
            .ok()
            .cacheControl(CacheControl.noStore())
            .body(respuesta);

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

        if (mensaje == null
                || mensaje.isBlank()) {

            mensaje =
                "No fue posible procesar la solicitud.";

        }

        return ResponseEntity
            .status(exception.getStatusCode())
            .cacheControl(CacheControl.noStore())
            .body(
                generarError(
                    codigo,
                    mensaje
                )
            );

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
            .body(
                generarError(
                    400,
                    "Las respuestas enviadas no tienen un formato valido."
                )
            );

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
            .body(
                generarError(
                    400,
                    "El identificador proporcionado no es valido."
                )
            );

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
    // RESPUESTAS ENVIADAS POR EL ESTUDIANTE
    // ==========================================

    public record DatosRespuestas(

        Map<Long, Long> respuestas

    ) {}

}