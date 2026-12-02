package jjm_elearning.controller;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.stereotype.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ExceptionHandler;

import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import org.springframework.web.server.ResponseStatusException;

import jjm_elearning.model.Modulo;
import jjm_elearning.model.Unidad;

import jjm_elearning.service.GestionContenidoService;

@Controller
@RequestMapping("/instructor/contenido")
public class GestionContenidoController {

    private final GestionContenidoService
            gestionContenidoService;

    // ==========================================
    // 1. CONSTRUCTOR
    // ==========================================

    public GestionContenidoController(
            GestionContenidoService
                    gestionContenidoService) {

        this.gestionContenidoService =
                gestionContenidoService;
    }

    // ==========================================
    // 2. CONSULTAR MODULOS DE UN CURSO
    // ==========================================

    @GetMapping(
            value = "/cursos/{idCurso}/modulos",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Map<String, Object>>
            consultarModulos(

            @PathVariable("idCurso")
            Long idCurso,

            Principal principal) {

        String correo = obtenerCorreo(principal);

        List<Modulo> modulos =
                gestionContenidoService.consultarModulos(
                        correo,
                        idCurso
                );

        List<Map<String, Object>> datos =
                modulos.stream()
                        .map(this::convertirModulo)
                        .toList();

        Map<String, Object> respuesta =
                new LinkedHashMap<>();

        respuesta.put("exito", true);
        respuesta.put("idCurso", idCurso);
        respuesta.put("totalModulos", datos.size());
        respuesta.put("modulos", datos);

        return ResponseEntity.ok(respuesta);
    }

    // ==========================================
    // 3. CONSULTAR LECCIONES DE UN MODULO
    // ==========================================

    @GetMapping(
            value = "/cursos/{idCurso}/modulos/{idModulo}/unidades",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Map<String, Object>>
            consultarUnidades(

            @PathVariable("idCurso")
            Long idCurso,

            @PathVariable("idModulo")
            Long idModulo,

            Principal principal) {

        String correo = obtenerCorreo(principal);

        List<Unidad> unidades =
                gestionContenidoService.consultarUnidades(
                        correo,
                        idCurso,
                        idModulo
                );

        List<Map<String, Object>> datos =
                unidades.stream()
                        .map(this::convertirUnidad)
                        .toList();

        Map<String, Object> respuesta =
                new LinkedHashMap<>();

        respuesta.put("exito", true);
        respuesta.put("idCurso", idCurso);
        respuesta.put("idModulo", idModulo);
        respuesta.put("totalUnidades", datos.size());
        respuesta.put("unidades", datos);

        return ResponseEntity.ok(respuesta);
    }

    // ==========================================
    // 4. CONSULTAR UNA LECCION ESPECIFICA
    // ==========================================

    @GetMapping(
            value = "/cursos/{idCurso}/modulos/{idModulo}/unidades/{idUnidad}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Map<String, Object>>
            consultarUnidad(

            @PathVariable("idCurso")
            Long idCurso,

            @PathVariable("idModulo")
            Long idModulo,

            @PathVariable("idUnidad")
            Long idUnidad,

            Principal principal) {

        String correo = obtenerCorreo(principal);

        Unidad unidad =
                gestionContenidoService.consultarUnidad(
                        correo,
                        idCurso,
                        idModulo,
                        idUnidad
                );

        Map<String, Object> respuesta =
                new LinkedHashMap<>();

        respuesta.put("exito", true);
        respuesta.put("idCurso", idCurso);
        respuesta.put("idModulo", idModulo);

        respuesta.put(
                "unidad",
                convertirUnidad(unidad)
        );

        return ResponseEntity
                .ok()
                .cacheControl(CacheControl.noStore())
                .body(respuesta);
    }

    // ==========================================
    // 5. PUBLICAR LECCION CON VIDEO Y PDF
    // ==========================================

    @PostMapping(
            value = {
                    "/cursos/{idCurso}/modulos/{idModulo}/videos",
                    "/cursos/{idCurso}/modulos/{idModulo}/lecciones"
            },
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Map<String, Object>>
            publicarLeccion(

            @PathVariable("idCurso")
            Long idCurso,

            @PathVariable("idModulo")
            Long idModulo,

            @RequestParam("titulo")
            String titulo,

            @RequestParam(
                    value = "contenido",
                    required = false
            )
            String contenido,

            @RequestParam("orden")
            Integer orden,

            @RequestParam("video")
            MultipartFile video,

            @RequestParam(
                    value = "documento",
                    required = false
            )
            MultipartFile documento,

            Principal principal) {

        String correo = obtenerCorreo(principal);

        // Verificar video obligatorio

        if (video == null || video.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debes seleccionar un archivo de video."
            );
        }

        // Verificar documento opcional

        validarArchivoOpcional(
                documento,
                "documento PDF"
        );

        // Publicar lección

        Unidad unidad =
                gestionContenidoService.publicarLeccion(
                        correo,
                        idCurso,
                        idModulo,
                        titulo,
                        contenido,
                        orden,
                        video,
                        documento
                );

        boolean documentoDisponible =
                tieneArchivo(unidad.getMaterialUrl());

        String mensaje;

        if (documentoDisponible) {

            mensaje =
                    "Lección publicada correctamente "
                    + "con video y documento PDF.";

        } else {

            mensaje =
                    "Video publicado correctamente.";
        }

        Map<String, Object> respuesta =
                generarRespuestaLeccion(
                        unidad,
                        idCurso,
                        idModulo,
                        mensaje
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(respuesta);
    }

    // ==========================================
    // 6. EDITAR UNA LECCION EXISTENTE
    // ==========================================

    @PostMapping(
            value = "/cursos/{idCurso}/modulos/{idModulo}/unidades/{idUnidad}/editar",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Map<String, Object>>
            editarLeccion(

            @PathVariable("idCurso")
            Long idCurso,

            @PathVariable("idModulo")
            Long idModulo,

            @PathVariable("idUnidad")
            Long idUnidad,

            @RequestParam("titulo")
            String titulo,

            @RequestParam(
                    value = "contenido",
                    required = false
            )
            String contenido,

            @RequestParam("orden")
            Integer orden,

            @RequestParam(
                    value = "video",
                    required = false
            )
            MultipartFile video,

            @RequestParam(
                    value = "documento",
                    required = false
            )
            MultipartFile documento,

            @RequestParam(
                    value = "eliminarDocumento",
                    defaultValue = "false"
            )
            boolean eliminarDocumento,

            Principal principal) {

        // Obtener usuario autenticado

        String correo = obtenerCorreo(principal);

        // Validar archivos opcionales

        validarArchivoOpcional(
                video,
                "video MP4"
        );

        validarArchivoOpcional(
                documento,
                "documento PDF"
        );

        // Verificar acciones solicitadas

        boolean reemplazarVideo =
                video != null
                && !video.isEmpty();

        boolean reemplazarDocumento =
                documento != null
                && !documento.isEmpty();

        // Evitar acciones contradictorias

        if (eliminarDocumento
                && reemplazarDocumento) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No puedes reemplazar y eliminar "
                    + "el documento PDF al mismo tiempo."
            );
        }

        // Actualizar lección

        Unidad unidad =
                gestionContenidoService.editarLeccion(
                        correo,
                        idCurso,
                        idModulo,
                        idUnidad,
                        titulo,
                        contenido,
                        orden,
                        video,
                        documento,
                        eliminarDocumento
                );

        // Generar mensaje de confirmación

        String mensaje =
                "Lección actualizada correctamente.";

        if (reemplazarVideo) {

            mensaje +=
                    " El video MP4 fue actualizado.";
        }

        if (reemplazarDocumento) {

            mensaje +=
                    " El documento PDF fue actualizado.";
        }

        if (eliminarDocumento) {

            mensaje +=
                    " La lección quedó sin documento PDF.";
        }

        // Generar respuesta JSON

        Map<String, Object> respuesta =
                generarRespuestaLeccion(
                        unidad,
                        idCurso,
                        idModulo,
                        mensaje
                );

        respuesta.put(
                "actualizada",
                true
        );

        respuesta.put(
                "videoReemplazado",
                reemplazarVideo
        );

        respuesta.put(
                "documentoActualizado",
                reemplazarDocumento
        );

        respuesta.put(
                "documentoRetirado",
                eliminarDocumento
        );

        respuesta.put(
                "unidad",
                convertirUnidad(unidad)
        );

        return ResponseEntity
                .ok()
                .cacheControl(CacheControl.noStore())
                .body(respuesta);
    }

    // ==========================================
    // 7. ELIMINAR UNA LECCION COMPLETA
    // ==========================================

    @DeleteMapping(
            value = "/cursos/{idCurso}/modulos/{idModulo}/unidades/{idUnidad}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Map<String, Object>>
            eliminarLeccion(

            @PathVariable("idCurso")
            Long idCurso,

            @PathVariable("idModulo")
            Long idModulo,

            @PathVariable("idUnidad")
            Long idUnidad,

            Principal principal) {

        // Obtener usuario autenticado

        String correo = obtenerCorreo(principal);

        // Ejecutar eliminación mediante el servicio.
        // El servicio verifica permisos, pertenencia,
        // referencias compartidas y transacciones.

        gestionContenidoService.eliminarLeccion(
                correo,
                idCurso,
                idModulo,
                idUnidad
        );

        // Generar respuesta después de que
        // el servicio confirme la transacción.

        Map<String, Object> respuesta =
                new LinkedHashMap<>();

        respuesta.put(
                "exito",
                true
        );

        respuesta.put(
                "mensaje",
                "La lección se eliminó correctamente."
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
                "idUnidad",
                idUnidad
        );

        respuesta.put(
                "eliminada",
                true
        );

        return ResponseEntity
                .ok()
                .cacheControl(CacheControl.noStore())
                .body(respuesta);
    }

    // ==========================================
    // 8. GENERAR RESPUESTA DE UNA LECCION
    // ==========================================

    private Map<String, Object>
            generarRespuestaLeccion(

            Unidad unidad,
            Long idCurso,
            Long idModulo,
            String mensaje) {

        Map<String, Object> respuesta =
                new LinkedHashMap<>();

        respuesta.put(
                "exito",
                true
        );

        respuesta.put(
                "mensaje",
                mensaje
        );

        respuesta.put(
                "idUnidad",
                unidad.getIdUnidad()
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
                "titulo",
                unidad.getTitulo()
        );

        respuesta.put(
                "orden",
                unidad.getOrden()
        );

        respuesta.put(
                "videoDisponible",
                tieneArchivo(unidad.getVideoUrl())
        );

        respuesta.put(
                "documentoDisponible",
                tieneArchivo(unidad.getMaterialUrl())
        );

        return respuesta;
    }

    // ==========================================
    // 9. VALIDAR ARCHIVO OPCIONAL
    // ==========================================

    private void validarArchivoOpcional(
            MultipartFile archivo,
            String tipoArchivo) {

        if (archivo == null) {

            return;
        }

        if (archivo.isEmpty()
                && archivo.getOriginalFilename() != null
                && !archivo.getOriginalFilename().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El archivo de "
                    + tipoArchivo
                    + " seleccionado está vacío."
            );
        }
    }

    // ==========================================
    // 10. OBTENER USUARIO AUTENTICADO
    // ==========================================

    private String obtenerCorreo(
            Principal principal) {

        if (principal == null
                || principal.getName() == null
                || principal.getName().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Debes iniciar sesión."
            );
        }

        return principal.getName();
    }

    // ==========================================
    // 11. CONVERTIR MODULO A RESPUESTA JSON
    // ==========================================

    private Map<String, Object> convertirModulo(
            Modulo modulo) {

        Map<String, Object> datos =
                new LinkedHashMap<>();

        datos.put(
                "idModulo",
                modulo.getIdModulo()
        );

        datos.put(
                "nombre",
                modulo.getNombre()
        );

        datos.put(
                "descripcion",
                modulo.getDescripcion()
        );

        datos.put(
                "orden",
                modulo.getOrden()
        );

        datos.put(
                "horas",
                modulo.getHoras()
        );

        return datos;
    }

    // ==========================================
    // 12. CONVERTIR UNIDAD A RESPUESTA JSON
    // ==========================================

    private Map<String, Object> convertirUnidad(
            Unidad unidad) {

        Map<String, Object> datos =
                new LinkedHashMap<>();

        datos.put(
                "idUnidad",
                unidad.getIdUnidad()
        );

        datos.put(
                "titulo",
                unidad.getTitulo()
        );

        datos.put(
                "contenido",
                unidad.getContenido()
        );

        datos.put(
                "orden",
                unidad.getOrden()
        );

        datos.put(
                "videoDisponible",
                tieneArchivo(unidad.getVideoUrl())
        );

        datos.put(
                "documentoDisponible",
                tieneArchivo(unidad.getMaterialUrl())
        );

        // No exponer rutas físicas de almacenamiento.

        return datos;
    }

    // ==========================================
    // 13. VERIFICAR REFERENCIA DE ARCHIVO
    // ==========================================

    private boolean tieneArchivo(
            String archivo) {

        return archivo != null
                && !archivo.isBlank();
    }

    // ==========================================
    // 14. MANEJAR ERRORES DEL SERVICIO
    // ==========================================

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>>
            manejarError(

            ResponseStatusException error) {

        int codigo =
                error.getStatusCode().value();

        String mensaje;

        if (codigo >= 500) {

            mensaje =
                    "Ocurrió un error interno al procesar "
                    + "la solicitud.";

        } else {

            mensaje = error.getReason();

            if (mensaje == null || mensaje.isBlank()) {

                mensaje =
                        "No fue posible procesar la solicitud.";
            }
        }

        Map<String, Object> respuesta =
                new LinkedHashMap<>();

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
                .status(error.getStatusCode())
                .cacheControl(CacheControl.noStore())
                .body(respuesta);
    }

    // ==========================================
    // 15. MANEJAR ARCHIVOS DEMASIADO GRANDES
    // ==========================================

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, Object>>
            manejarArchivoGrande(

            MaxUploadSizeExceededException error) {

        Map<String, Object> respuesta =
                new LinkedHashMap<>();

        respuesta.put(
                "exito",
                false
        );

        respuesta.put(
                "codigo",
                413
        );

        respuesta.put(
                "mensaje",
                "Se superó el tamaño máximo permitido. "
                + "Video: 500 MiB. Documento PDF: 50 MiB. "
                + "Solicitud completa: 560 MiB."
        );

        return ResponseEntity
                .status(HttpStatus.CONTENT_TOO_LARGE)
                .body(respuesta);
    }

    // ==========================================
    // 16. MANEJAR PARAMETROS OBLIGATORIOS
    // ==========================================

    @ExceptionHandler(
            MissingServletRequestParameterException.class
    )
    public ResponseEntity<Map<String, Object>>
            manejarParametroFaltante(

            MissingServletRequestParameterException error) {

        Map<String, Object> respuesta =
                new LinkedHashMap<>();

        respuesta.put(
                "exito",
                false
        );

        respuesta.put(
                "codigo",
                400
        );

        respuesta.put(
                "mensaje",
                "Falta un campo obligatorio: "
                + error.getParameterName()
        );

        return ResponseEntity
                .badRequest()
                .body(respuesta);
    }

    // ==========================================
    // 17. MANEJAR ARCHIVOS OBLIGATORIOS
    // ==========================================

    @ExceptionHandler(
            MissingServletRequestPartException.class
    )
    public ResponseEntity<Map<String, Object>>
            manejarArchivoFaltante(

            MissingServletRequestPartException error) {

        Map<String, Object> respuesta =
                new LinkedHashMap<>();

        respuesta.put(
                "exito",
                false
        );

        respuesta.put(
                "codigo",
                400
        );

        respuesta.put(
                "mensaje",
                "Falta un archivo o campo obligatorio: "
                + error.getRequestPartName()
        );

        return ResponseEntity
                .badRequest()
                .body(respuesta);
    }

    // ==========================================
    // 18. MANEJAR PARAMETROS INVALIDOS
    // ==========================================

    @ExceptionHandler(
            MethodArgumentTypeMismatchException.class
    )
    public ResponseEntity<Map<String, Object>>
            manejarParametroInvalido(

            MethodArgumentTypeMismatchException error) {

        Map<String, Object> respuesta =
                new LinkedHashMap<>();

        respuesta.put(
                "exito",
                false
        );

        respuesta.put(
                "codigo",
                400
        );

        respuesta.put(
                "mensaje",
                "El valor proporcionado para el campo "
                + error.getName()
                + " no es válido."
        );

        return ResponseEntity
                .badRequest()
                .body(respuesta);
    }
}