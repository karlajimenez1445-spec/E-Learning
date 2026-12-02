package jjm_elearning.controller;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.CacheControl;
import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import jjm_elearning.model.Pregunta;
import jjm_elearning.model.OpcionRespuesta;

import jjm_elearning.service.PreguntaService;
import jjm_elearning.service.EvaluacionService;

@RestController
@RequestMapping("/instructor/evaluaciones/cursos/{idCurso}")
public class InstructorPreguntaController {

    private final PreguntaService preguntaService;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public InstructorPreguntaController(
            PreguntaService preguntaService) {

        this.preguntaService = preguntaService;

    }

    // ==========================================
    // CREAR PREGUNTA DE EVALUACION DE MODULO
    // ==========================================

    @PostMapping("/modulos/{idModulo}/preguntas")
    public ResponseEntity<Map<String, Object>> crearPregunta(
            @PathVariable Long idCurso,
            @PathVariable Long idModulo,
            @RequestBody DatosPregunta datos,
            Principal principal) {

        validarDatos(datos);

        Pregunta pregunta =
            preguntaService.crearPregunta(
                obtenerCorreo(principal),
                idCurso,
                idModulo,
                datos.enunciado(),
                datos.valor(),
                datos.orden(),
                datos.opciones(),
                datos.opcionCorrecta()
            );

        Map<String, Object> respuesta =
            generarRespuesta(
                "Pregunta registrada correctamente."
            );

        respuesta.put(
            "pregunta",
            convertirPregunta(pregunta)
        );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .cacheControl(CacheControl.noStore())
            .body(respuesta);

    }

    // ==========================================
    // CONSULTAR PREGUNTAS DE MODULO
    // ==========================================

    @GetMapping("/modulos/{idModulo}/preguntas")
    public ResponseEntity<Map<String, Object>> consultarPreguntas(
            @PathVariable Long idCurso,
            @PathVariable Long idModulo,
            Principal principal) {

        List<Pregunta> preguntas =
            preguntaService.consultarPreguntas(
                obtenerCorreo(principal),
                idCurso,
                idModulo
            );

        Map<String, Object> respuesta =
            generarListado(
                idCurso,
                idModulo,
                preguntas
            );

        return responder(respuesta);

    }

    // ==========================================
    // CONSULTAR PREGUNTA DE MODULO Y OPCIONES
    // ==========================================

    @GetMapping(
        "/modulos/{idModulo}/preguntas/{idPregunta}"
    )
    public ResponseEntity<Map<String, Object>> consultarPregunta(
            @PathVariable Long idCurso,
            @PathVariable Long idModulo,
            @PathVariable Long idPregunta,
            Principal principal) {

        String correo =
            obtenerCorreo(principal);

        Pregunta pregunta =
            preguntaService.consultarPregunta(
                correo,
                idCurso,
                idModulo,
                idPregunta
            );

        List<OpcionRespuesta> opciones =
            preguntaService.consultarOpciones(
                correo,
                idCurso,
                idModulo,
                idPregunta
            );

        return responder(
            generarDetallePregunta(
                pregunta,
                opciones
            )
        );

    }

    // ==========================================
    // EDITAR PREGUNTA DE MODULO
    // ==========================================

    @PostMapping(
        "/modulos/{idModulo}/preguntas/{idPregunta}/editar"
    )
    public ResponseEntity<Map<String, Object>> editarPregunta(
            @PathVariable Long idCurso,
            @PathVariable Long idModulo,
            @PathVariable Long idPregunta,
            @RequestBody DatosPregunta datos,
            Principal principal) {

        validarDatos(datos);

        preguntaService.editarPregunta(
            obtenerCorreo(principal),
            idCurso,
            idModulo,
            idPregunta,
            datos.enunciado(),
            datos.valor(),
            datos.orden(),
            datos.opciones(),
            datos.opcionCorrecta()
        );

        Map<String, Object> respuesta =
            generarRespuesta(
                "Pregunta actualizada correctamente."
            );

        respuesta.put(
            "idPregunta",
            idPregunta
        );

        return responder(respuesta);

    }

    // ==========================================
    // ELIMINAR PREGUNTA DE MODULO
    // ==========================================

    @DeleteMapping(
        "/modulos/{idModulo}/preguntas/{idPregunta}"
    )
    public ResponseEntity<Map<String, Object>> eliminarPregunta(
            @PathVariable Long idCurso,
            @PathVariable Long idModulo,
            @PathVariable Long idPregunta,
            Principal principal) {

        preguntaService.eliminarPregunta(
            obtenerCorreo(principal),
            idCurso,
            idModulo,
            idPregunta
        );

        Map<String, Object> respuesta =
            generarRespuesta(
                "Pregunta eliminada correctamente."
            );

        respuesta.put("idPregunta", idPregunta);

        respuesta.put("eliminada", true);

        return responder(respuesta);

    }

    // ==========================================
    // CREAR PREGUNTA DEL EXAMEN FINAL
    // ==========================================

    @PostMapping("/final/preguntas")
    public ResponseEntity<Map<String, Object>> crearPreguntaExamenFinal(
            @PathVariable Long idCurso,
            @RequestBody DatosPreguntaFinal datos,
            Principal principal) {

        validarDatosFinal(datos);

        Pregunta pregunta =
            preguntaService.crearPreguntaExamenFinal(
                obtenerCorreo(principal),
                idCurso,
                datos.idModulo(),
                datos.enunciado(),
                datos.orden(),
                datos.opciones(),
                datos.opcionCorrecta()
            );

        Map<String, Object> respuesta =
            generarRespuesta(
                "Pregunta del examen final registrada correctamente."
            );

        respuesta.put("idCurso", idCurso);

        respuesta.put(
            "idModulo",
            datos.idModulo()
        );

        respuesta.put(
            "idPregunta",
            pregunta.getIdPregunta()
        );

        respuesta.put(
            "pregunta",
            convertirPreguntaFinal(pregunta)
        );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .cacheControl(CacheControl.noStore())
            .body(respuesta);

    }

    // ==========================================
    // CONSULTAR LAS PREGUNTAS DEL EXAMEN FINAL
    // ==========================================

    @GetMapping("/final/preguntas")
    public ResponseEntity<Map<String, Object>> consultarPreguntasExamenFinal(
            @PathVariable Long idCurso,
            Principal principal) {

        List<Pregunta> preguntas =
            preguntaService.consultarPreguntasExamenFinal(
                obtenerCorreo(principal),
                idCurso
            );

        List<Map<String, Object>> resultado =
            preguntas.stream()
                .map(this::convertirPreguntaFinal)
                .toList();

        Map<String, Object> respuesta =
            generarRespuesta(
                "Preguntas del examen final consultadas correctamente."
            );

        respuesta.put("idCurso", idCurso);

        respuesta.put(
            "totalPreguntas",
            resultado.size()
        );

        respuesta.put(
            "preguntasRequeridas",
            EvaluacionService.TOTAL_PREGUNTAS_FINAL
        );

        respuesta.put(
            "preguntasFaltantes",
            Math.max(
                0,
                EvaluacionService.TOTAL_PREGUNTAS_FINAL
                    - resultado.size()
            )
        );

        respuesta.put(
            "preguntasPorModulo",
            EvaluacionService.PREGUNTAS_POR_MODULO
        );

        respuesta.put(
            "preguntas",
            resultado
        );

        return responder(respuesta);

    }

    // ==========================================
    // CONSULTAR PREGUNTAS DEL EXAMEN FINAL
    // POR MODULO
    // ==========================================

    @GetMapping(
        "/final/modulos/{idModulo}/preguntas"
    )
    public ResponseEntity<Map<String, Object>> consultarPreguntasExamenFinalPorModulo(
            @PathVariable Long idCurso,
            @PathVariable Long idModulo,
            Principal principal) {

        List<Pregunta> preguntas =
            preguntaService
                .consultarPreguntasExamenFinalPorModulo(
                    obtenerCorreo(principal),
                    idCurso,
                    idModulo
                );

        List<Map<String, Object>> resultado =
            preguntas.stream()
                .map(this::convertirPreguntaFinal)
                .toList();

        Map<String, Object> respuesta =
            generarRespuesta(
                "Preguntas del modulo consultadas correctamente."
            );

        respuesta.put("idCurso", idCurso);

        respuesta.put("idModulo", idModulo);

        respuesta.put(
            "totalPreguntas",
            resultado.size()
        );

        respuesta.put(
            "preguntasRequeridas",
            EvaluacionService.PREGUNTAS_POR_MODULO
        );

        respuesta.put(
            "preguntasFaltantes",
            Math.max(
                0,
                EvaluacionService.PREGUNTAS_POR_MODULO
                    - resultado.size()
            )
        );

        respuesta.put(
            "moduloCompleto",
            resultado.size()
                == EvaluacionService.PREGUNTAS_POR_MODULO
        );

        respuesta.put(
            "preguntas",
            resultado
        );

        return responder(respuesta);

    }

    // ==========================================
    // CONSULTAR PREGUNTA DEL EXAMEN FINAL
    // Y SUS OPCIONES
    // ==========================================

    @GetMapping("/final/preguntas/{idPregunta}")
    public ResponseEntity<Map<String, Object>> consultarPreguntaExamenFinal(
            @PathVariable Long idCurso,
            @PathVariable Long idPregunta,
            Principal principal) {

        String correo =
            obtenerCorreo(principal);

        Pregunta pregunta =
            preguntaService.consultarPreguntaExamenFinal(
                correo,
                idCurso,
                idPregunta
            );

        List<OpcionRespuesta> opciones =
            preguntaService.consultarOpcionesExamenFinal(
                correo,
                idCurso,
                idPregunta
            );

        Map<String, Object> respuesta =
            generarRespuesta(
                "Pregunta consultada correctamente."
            );

        respuesta.put("idCurso", idCurso);

        respuesta.put(
            "pregunta",
            convertirPreguntaFinal(pregunta)
        );

        respuesta.put(
            "opciones",
            opciones.stream()
                .map(this::convertirOpcion)
                .toList()
        );

        return responder(respuesta);

    }

    // ==========================================
    // EDITAR PREGUNTA DEL EXAMEN FINAL
    // ==========================================

    @PostMapping(
        "/final/preguntas/{idPregunta}/editar"
    )
    public ResponseEntity<Map<String, Object>> editarPreguntaExamenFinal(
            @PathVariable Long idCurso,
            @PathVariable Long idPregunta,
            @RequestBody DatosPreguntaFinal datos,
            Principal principal) {

        validarDatosFinal(datos);

        Pregunta pregunta =
            preguntaService.editarPreguntaExamenFinal(
                obtenerCorreo(principal),
                idCurso,
                datos.idModulo(),
                idPregunta,
                datos.enunciado(),
                datos.orden(),
                datos.opciones(),
                datos.opcionCorrecta()
            );

        Map<String, Object> respuesta =
            generarRespuesta(
                "Pregunta del examen final actualizada correctamente."
            );

        respuesta.put("idCurso", idCurso);

        respuesta.put(
            "idModulo",
            datos.idModulo()
        );

        respuesta.put("idPregunta", idPregunta);

        respuesta.put(
            "pregunta",
            convertirPreguntaFinal(pregunta)
        );

        respuesta.put("actualizada", true);

        return responder(respuesta);

    }

    // ==========================================
    // ELIMINAR PREGUNTA DEL EXAMEN FINAL
    // ==========================================

    @DeleteMapping("/final/preguntas/{idPregunta}")
    public ResponseEntity<Map<String, Object>> eliminarPreguntaExamenFinal(
            @PathVariable Long idCurso,
            @PathVariable Long idPregunta,
            Principal principal) {

        preguntaService.eliminarPreguntaExamenFinal(
            obtenerCorreo(principal),
            idCurso,
            idPregunta
        );

        Map<String, Object> respuesta =
            generarRespuesta(
                "Pregunta del examen final eliminada correctamente."
            );

        respuesta.put("idCurso", idCurso);

        respuesta.put("idPregunta", idPregunta);

        respuesta.put("eliminada", true);

        return responder(respuesta);

    }

    // ==========================================
    // CONTAR PREGUNTAS DEL EXAMEN FINAL
    // ==========================================

    @GetMapping("/final/preguntas/conteo")
    public ResponseEntity<Map<String, Object>> contarPreguntasExamenFinal(
            @PathVariable Long idCurso,
            Principal principal) {

        long total =
            preguntaService.contarPreguntasExamenFinal(
                obtenerCorreo(principal),
                idCurso
            );

        Map<String, Object> respuesta =
            generarRespuesta(
                "Conteo de preguntas consultado correctamente."
            );

        respuesta.put("idCurso", idCurso);

        respuesta.put("totalPreguntas", total);

        respuesta.put(
            "preguntasRequeridas",
            EvaluacionService.TOTAL_PREGUNTAS_FINAL
        );

        respuesta.put(
            "preguntasFaltantes",
            Math.max(
                0L,
                EvaluacionService.TOTAL_PREGUNTAS_FINAL
                    - total
            )
        );

        respuesta.put(
            "totalCompleto",
            total
                == EvaluacionService.TOTAL_PREGUNTAS_FINAL
        );

        return responder(respuesta);

    }

    // ==========================================
    // CONTAR PREGUNTAS POR MODULO
    // ==========================================

    @GetMapping(
        "/final/modulos/{idModulo}/preguntas/conteo"
    )
    public ResponseEntity<Map<String, Object>> contarPreguntasExamenFinalPorModulo(
            @PathVariable Long idCurso,
            @PathVariable Long idModulo,
            Principal principal) {

        long total =
            preguntaService
                .contarPreguntasExamenFinalPorModulo(
                    obtenerCorreo(principal),
                    idCurso,
                    idModulo
                );

        Map<String, Object> respuesta =
            generarRespuesta(
                "Conteo de preguntas del modulo consultado correctamente."
            );

        respuesta.put("idCurso", idCurso);

        respuesta.put("idModulo", idModulo);

        respuesta.put("totalPreguntas", total);

        respuesta.put(
            "preguntasRequeridas",
            EvaluacionService.PREGUNTAS_POR_MODULO
        );

        respuesta.put(
            "preguntasFaltantes",
            Math.max(
                0L,
                EvaluacionService.PREGUNTAS_POR_MODULO
                    - total
            )
        );

        respuesta.put(
            "moduloCompleto",
            total
                == EvaluacionService.PREGUNTAS_POR_MODULO
        );

        return responder(respuesta);

    }

    // ==========================================
    // GENERAR LISTADO DE PREGUNTAS
    // ==========================================

    private Map<String, Object> generarListado(
            Long idCurso,
            Long idModulo,
            List<Pregunta> preguntas) {

        List<Map<String, Object>> resultado =
            preguntas.stream()
                .map(this::convertirPregunta)
                .toList();

        Map<String, Object> respuesta =
            new LinkedHashMap<>();

        respuesta.put("exito", true);

        respuesta.put("idCurso", idCurso);

        respuesta.put("idModulo", idModulo);

        respuesta.put(
            "totalPreguntas",
            resultado.size()
        );

        respuesta.put(
            "preguntas",
            resultado
        );

        return respuesta;

    }

    // ==========================================
    // GENERAR DETALLE DE PREGUNTA
    // ==========================================

    private Map<String, Object> generarDetallePregunta(
            Pregunta pregunta,
            List<OpcionRespuesta> opciones) {

        Map<String, Object> respuesta =
            new LinkedHashMap<>();

        respuesta.put("exito", true);

        respuesta.put(
            "pregunta",
            convertirPregunta(pregunta)
        );

        respuesta.put(
            "opciones",
            opciones.stream()
                .map(this::convertirOpcion)
                .toList()
        );

        return respuesta;

    }

    // ==========================================
    // CONVERTIR PREGUNTA A JSON
    // ==========================================

    private Map<String, Object> convertirPregunta(
            Pregunta pregunta) {

        Map<String, Object> datos =
            new LinkedHashMap<>();

        datos.put(
            "idPregunta",
            pregunta.getIdPregunta()
        );

        datos.put(
            "enunciado",
            pregunta.getEnunciado()
        );

        datos.put(
            "tipo",
            pregunta.getTipo().name()
        );

        datos.put(
            "valor",
            pregunta.getValor()
        );

        datos.put(
            "orden",
            pregunta.getOrden()
        );

        return datos;

    }

    // ==========================================
    // CONVERTIR PREGUNTA DEL EXAMEN FINAL
    // ==========================================

    private Map<String, Object> convertirPreguntaFinal(
            Pregunta pregunta) {

        Map<String, Object> datos =
            convertirPregunta(pregunta);

        datos.put(
            "idModulo",
            pregunta.getModulo() == null
                ? null
                : pregunta.getModulo().getIdModulo()
        );

        return datos;

    }

    // ==========================================
    // CONVERTIR OPCION A JSON
    // EXCLUSIVO PARA INSTRUCTORES AUTORIZADOS
    // ==========================================

    private Map<String, Object> convertirOpcion(
            OpcionRespuesta opcion) {

        Map<String, Object> datos =
            new LinkedHashMap<>();

        datos.put(
            "idOpcion",
            opcion.getIdOpcion()
        );

        datos.put(
            "texto",
            opcion.getTexto()
        );

        datos.put(
            "esCorrecta",
            opcion.getEsCorrecta()
        );

        datos.put(
            "orden",
            opcion.getOrden()
        );

        return datos;

    }

    // ==========================================
    // VALIDAR DATOS DE PREGUNTA DE MODULO
    // ==========================================

    private void validarDatos(
            DatosPregunta datos) {

        if (datos == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debes proporcionar los datos de la pregunta."
            );

        }

    }

    // ==========================================
    // VALIDAR DATOS DE PREGUNTA FINAL
    // ==========================================

    private void validarDatosFinal(
            DatosPreguntaFinal datos) {

        if (datos == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debes proporcionar los datos de la pregunta."
            );

        }

        if (datos.idModulo() == null
                || datos.idModulo() <= 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debes seleccionar un modulo valido."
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
    // GENERAR RESPUESTA EXITOSA
    // ==========================================

    private Map<String, Object> generarRespuesta(
            String mensaje) {

        Map<String, Object> respuesta =
            new LinkedHashMap<>();

        respuesta.put("exito", true);

        respuesta.put("mensaje", mensaje);

        return respuesta;

    }

    // ==========================================
    // RESPONDER SIN ALMACENAMIENTO EN CACHE
    // ==========================================

    private ResponseEntity<Map<String, Object>> responder(
            Map<String, Object> respuesta) {

        return ResponseEntity
            .ok()
            .cacheControl(CacheControl.noStore())
            .body(respuesta);

    }

    // ==========================================
    // MANEJAR ERRORES DEL SERVICIO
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
                    "Los datos enviados no tienen un formato valido."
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
    // DATOS DE PREGUNTA DE MODULO
    // ==========================================

    public record DatosPregunta(

        String enunciado,

        BigDecimal valor,

        Integer orden,

        List<String> opciones,

        Integer opcionCorrecta

    ) {}

    // ==========================================
    // DATOS DE PREGUNTA DEL EXAMEN FINAL
    // ==========================================

    public record DatosPreguntaFinal(

        Long idModulo,

        String enunciado,

        Integer orden,

        List<String> opciones,

        Integer opcionCorrecta

    ) {}

}