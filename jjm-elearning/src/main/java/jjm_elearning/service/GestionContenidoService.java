package jjm_elearning.service;

import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import jjm_elearning.model.Modulo;
import jjm_elearning.model.Unidad;

import jjm_elearning.repository.ModuloRepository;
import jjm_elearning.repository.UnidadRepository;

@Service
public class GestionContenidoService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    GestionContenidoService.class
            );

    private final ModuloRepository moduloRepository;
    private final UnidadRepository unidadRepository;
    private final CursoInstructorService cursoInstructorService;
    private final CargaVideoService cargaVideoService;
    private final CargaDocumentoService cargaDocumentoService;

    // ==========================================
    // 1. CONSTRUCTOR
    // ==========================================

    public GestionContenidoService(
            ModuloRepository moduloRepository,
            UnidadRepository unidadRepository,
            CursoInstructorService cursoInstructorService,
            CargaVideoService cargaVideoService,
            CargaDocumentoService cargaDocumentoService) {

        this.moduloRepository = moduloRepository;
        this.unidadRepository = unidadRepository;
        this.cursoInstructorService = cursoInstructorService;
        this.cargaVideoService = cargaVideoService;
        this.cargaDocumentoService = cargaDocumentoService;
    }

    // ==========================================
    // 2. CONSULTAR MODULOS
    // ==========================================

    @Transactional(readOnly = true)
    public List<Modulo> consultarModulos(
            String correo,
            Long idCurso) {

        validarIdentificador(idCurso, "curso");

        cursoInstructorService.verificarPermisoConsulta(
                correo,
                idCurso
        );

        return moduloRepository
                .findByCurso_IdCursoOrderByOrdenAsc(idCurso);
    }

    // ==========================================
    // 3. CONSULTAR UNIDADES
    // ==========================================

    @Transactional(readOnly = true)
    public List<Unidad> consultarUnidades(
            String correo,
            Long idCurso,
            Long idModulo) {

        validarIdentificador(idCurso, "curso");
        validarIdentificador(idModulo, "módulo");

        cursoInstructorService.verificarPermisoConsulta(
                correo,
                idCurso
        );

        obtenerModulo(idCurso, idModulo);

        return unidadRepository
                .findByModulo_IdModuloOrderByOrdenAsc(idModulo);
    }

    // ==========================================
    // 4. CONSULTAR UNIDAD ESPECIFICA
    // ==========================================

    @Transactional(readOnly = true)
    public Unidad consultarUnidad(
            String correo,
            Long idCurso,
            Long idModulo,
            Long idUnidad) {

        validarIdentificador(idCurso, "curso");
        validarIdentificador(idModulo, "módulo");
        validarIdentificador(idUnidad, "unidad");

        cursoInstructorService.verificarPermisoConsulta(
                correo,
                idCurso
        );

        obtenerModulo(idCurso, idModulo);

        return unidadRepository
                .findByIdUnidadAndModulo_IdModulo(
                        idUnidad,
                        idModulo
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "La lección no pertenece al módulo."
                        )
                );
    }

    // ==========================================
    // 5. PUBLICAR UNIDAD CON VIDEO
    // ==========================================

    @Transactional
    public Unidad publicarVideo(
            String correo,
            Long idCurso,
            Long idModulo,
            String titulo,
            String contenido,
            Integer orden,
            MultipartFile video) {

        return publicarLeccion(
                correo,
                idCurso,
                idModulo,
                titulo,
                contenido,
                orden,
                video,
                null
        );
    }

    // ==========================================
    // 6. PUBLICAR LECCION CON VIDEO Y PDF
    // ==========================================

    @Transactional
    public Unidad publicarLeccion(
            String correo,
            Long idCurso,
            Long idModulo,
            String titulo,
            String contenido,
            Integer orden,
            MultipartFile video,
            MultipartFile documento) {

        validarIdentificador(idCurso, "curso");
        validarIdentificador(idModulo, "módulo");

        cursoInstructorService.verificarPermisoGestion(
                correo,
                idCurso
        );

        validarInformacion(titulo, contenido, orden);

        if (video == null || video.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debes seleccionar un archivo de video."
            );
        }

        boolean tieneDocumento =
                tieneArchivoNuevo(documento);

        Modulo modulo = obtenerModulo(
                idCurso,
                idModulo
        );

        verificarOrdenDisponible(
                idModulo,
                orden
        );

        verificarTransaccionActiva();

        // Guardar video MP4

        String nombreVideo =
                cargaVideoService.guardarVideo(
                        correo,
                        idCurso,
                        video
                );

        registrarLimpiezaVideo(nombreVideo);

        // Guardar documento PDF

        String nombreDocumento = null;

        if (tieneDocumento) {

            nombreDocumento =
                    cargaDocumentoService.guardarDocumento(
                            correo,
                            idCurso,
                            documento
                    );

            registrarLimpiezaDocumento(
                    nombreDocumento
            );
        }

        // Crear lección

        Unidad unidad = new Unidad();

        unidad.setModulo(modulo);
        unidad.setTitulo(titulo.trim());
        unidad.setContenido(
                normalizarContenido(contenido)
        );
        unidad.setVideoUrl(nombreVideo);
        unidad.setMaterialUrl(nombreDocumento);
        unidad.setOrden(orden);

        try {

            return unidadRepository.saveAndFlush(
                    unidad
            );

        } catch (DataIntegrityViolationException e) {

            LOGGER.warn(
                    "Conflicto al registrar una lección. "
                            + "Curso: {}, módulo: {}, orden: {}",
                    idCurso,
                    idModulo,
                    orden
            );

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No fue posible registrar la lección "
                            + "por un conflicto de integridad de datos.",
                    e
            );
        }
    }

    // ==========================================
    // 7. AGREGAR PDF A UNA LECCION EXISTENTE
    // ==========================================

    @Transactional
    public Unidad agregarDocumento(
            String correo,
            Long idCurso,
            Long idModulo,
            Long idUnidad,
            MultipartFile documento) {

        validarIdentificador(idCurso, "curso");
        validarIdentificador(idModulo, "módulo");
        validarIdentificador(idUnidad, "unidad");

        cursoInstructorService.verificarPermisoGestion(
                correo,
                idCurso
        );

        if (documento == null || documento.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debes seleccionar un documento PDF."
            );
        }

        obtenerModulo(idCurso, idModulo);

        verificarTransaccionActiva();

        Unidad unidad = obtenerUnidadParaActualizar(
                idUnidad,
                idModulo
        );

        if (tieneReferencia(unidad.getMaterialUrl())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La lección ya tiene un documento PDF."
            );
        }

        String nombreDocumento =
                cargaDocumentoService.guardarDocumento(
                        correo,
                        idCurso,
                        documento
                );

        registrarLimpiezaDocumento(
                nombreDocumento
        );

        unidad.setMaterialUrl(nombreDocumento);

        try {

            return unidadRepository.saveAndFlush(
                    unidad
            );

        } catch (DataIntegrityViolationException e) {

            LOGGER.warn(
                    "Conflicto al agregar un documento. "
                            + "Curso: {}, módulo: {}, unidad: {}",
                    idCurso,
                    idModulo,
                    idUnidad
            );

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No fue posible registrar el documento PDF.",
                    e
            );
        }
    }

    // ==========================================
    // 8. EDITAR LECCION EXISTENTE
    // ==========================================

    @Transactional
    public Unidad editarLeccion(
            String correo,
            Long idCurso,
            Long idModulo,
            Long idUnidad,
            String titulo,
            String contenido,
            Integer orden,
            MultipartFile video,
            MultipartFile documento,
            boolean eliminarDocumento) {

        // Validar identificadores

        validarIdentificador(idCurso, "curso");
        validarIdentificador(idModulo, "módulo");
        validarIdentificador(idUnidad, "unidad");

        // Verificar permisos

        cursoInstructorService.verificarPermisoGestion(
                correo,
                idCurso
        );

        validarInformacion(titulo, contenido, orden);

        // Verificar archivos nuevos

        boolean reemplazarVideo =
                tieneArchivoNuevo(video);

        boolean reemplazarDocumento =
                tieneArchivoNuevo(documento);

        if (eliminarDocumento && reemplazarDocumento) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No puedes reemplazar y eliminar "
                            + "el documento PDF al mismo tiempo."
            );
        }

        // Verificar relación entre curso y módulo

        obtenerModulo(idCurso, idModulo);

        verificarTransaccionActiva();

        // Bloquear la lección

        Unidad unidad = obtenerUnidadParaActualizar(
                idUnidad,
                idModulo
        );

        verificarOrdenDisponibleParaEdicion(
                idModulo,
                orden,
                idUnidad
        );

        // Conservar referencias originales

        String videoAnterior =
                unidad.getVideoUrl();

        String documentoAnterior =
                unidad.getMaterialUrl();

        String videoActualizado =
                videoAnterior;

        String documentoActualizado =
                documentoAnterior;

        // El video debe permanecer disponible

        if (!reemplazarVideo
                && !tieneReferencia(videoAnterior)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La lección debe tener un video MP4."
            );
        }

        // Reemplazar video

        if (reemplazarVideo) {

            videoActualizado =
                    cargaVideoService.guardarVideo(
                            correo,
                            idCurso,
                            video
                    );

            registrarLimpiezaVideo(
                    videoActualizado
            );
        }

        // Agregar o reemplazar PDF

        if (reemplazarDocumento) {

            documentoActualizado =
                    cargaDocumentoService.guardarDocumento(
                            correo,
                            idCurso,
                            documento
                    );

            registrarLimpiezaDocumento(
                    documentoActualizado
            );
        }

        // Retirar PDF

        if (eliminarDocumento) {

            documentoActualizado = null;
        }

        // Actualizar información

        unidad.setTitulo(titulo.trim());

        unidad.setContenido(
                normalizarContenido(contenido)
        );

        unidad.setOrden(orden);
        unidad.setVideoUrl(videoActualizado);
        unidad.setMaterialUrl(documentoActualizado);

        Unidad unidadActualizada;

        try {

            unidadActualizada =
                    unidadRepository.saveAndFlush(
                            unidad
                    );

        } catch (DataIntegrityViolationException e) {

            LOGGER.warn(
                    "Conflicto al editar una lección. "
                            + "Curso: {}, módulo: {}, "
                            + "unidad: {}, orden: {}",
                    idCurso,
                    idModulo,
                    idUnidad,
                    orden
            );

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No fue posible actualizar la lección "
                            + "por un conflicto de integridad de datos.",
                    e
            );
        }

        // Eliminar video anterior únicamente
        // si no está compartido con otra lección

        if (tieneReferencia(videoAnterior)
                && !Objects.equals(
                        videoAnterior,
                        videoActualizado
                )) {

            programarEliminacionVideoNoCompartido(
                    videoAnterior,
                    idUnidad
            );
        }

        // Eliminar PDF anterior únicamente
        // si no está compartido con otra lección

        if (tieneReferencia(documentoAnterior)
                && !Objects.equals(
                        documentoAnterior,
                        documentoActualizado
                )) {

            programarEliminacionDocumentoNoCompartido(
                    documentoAnterior,
                    idUnidad
            );
        }

        return unidadActualizada;
    }

    // ==========================================
    // 9. ELIMINAR LECCION COMPLETA
    // ==========================================

    @Transactional
    public void eliminarLeccion(
            String correo,
            Long idCurso,
            Long idModulo,
            Long idUnidad) {

        // Validar identificadores

        validarIdentificador(idCurso, "curso");
        validarIdentificador(idModulo, "módulo");
        validarIdentificador(idUnidad, "unidad");

        // Solo el instructor autorizado puede eliminar

        cursoInstructorService.verificarPermisoGestion(
                correo,
                idCurso
        );

        // Verificar que el módulo pertenece al curso

        obtenerModulo(idCurso, idModulo);

        verificarTransaccionActiva();

        // Bloquear la lección

        Unidad unidad = obtenerUnidadParaActualizar(
                idUnidad,
                idModulo
        );

        // Conservar referencias antes de eliminar

        String titulo = unidad.getTitulo();

        String nombreVideo =
                unidad.getVideoUrl();

        String nombreDocumento =
                unidad.getMaterialUrl();

        // Comprobar referencias compartidas
        // y programar limpieza después del commit

        programarEliminacionVideoNoCompartido(
                nombreVideo,
                idUnidad
        );

        programarEliminacionDocumentoNoCompartido(
                nombreDocumento,
                idUnidad
        );

        // Eliminar registro de MySQL

        try {

            unidadRepository.delete(unidad);

            unidadRepository.flush();

        } catch (DataIntegrityViolationException e) {

            LOGGER.warn(
                    "Conflicto al eliminar una lección. "
                            + "Curso: {}, módulo: {}, unidad: {}",
                    idCurso,
                    idModulo,
                    idUnidad
            );

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No fue posible eliminar la lección "
                            + "porque existen restricciones "
                            + "de integridad de datos.",
                    e
            );
        }

        // Registrar eliminación confirmada

        TransactionSynchronizationManager
                .registerSynchronization(
                        new TransactionSynchronization() {

            @Override
            public void afterCompletion(int status) {

                if (status == STATUS_COMMITTED) {

                    LOGGER.info(
                            "Lección eliminada correctamente. "
                                    + "Curso: {}, módulo: {}, "
                                    + "unidad: {}, título: {}",
                            idCurso,
                            idModulo,
                            idUnidad,
                            titulo
                    );

                } else {

                    LOGGER.warn(
                            "Eliminación no confirmada. "
                                    + "Unidad: {}, estado: {}",
                            idUnidad,
                            status
                    );
                }
            }
        });
    }

    // ==========================================
    // 10. PROTEGER VIDEOS COMPARTIDOS
    // ==========================================

    private void programarEliminacionVideoNoCompartido(
            String nombreVideo,
            Long idUnidad) {

        if (!tieneReferencia(nombreVideo)) {

            return;
        }

        boolean videoCompartido =
                unidadRepository
                        .existsByVideoUrlAndIdUnidadNot(
                                nombreVideo,
                                idUnidad
                        );

        if (videoCompartido) {

            LOGGER.info(
                    "El video se conserva porque otra "
                            + "lección lo utiliza: {}",
                    nombreVideo
            );

            return;
        }

        registrarEliminacionVideoAnterior(
                nombreVideo
        );
    }

    // ==========================================
    // 11. PROTEGER DOCUMENTOS COMPARTIDOS
    // ==========================================

    private void programarEliminacionDocumentoNoCompartido(
            String nombreDocumento,
            Long idUnidad) {

        if (!tieneReferencia(nombreDocumento)) {

            return;
        }

        boolean documentoCompartido =
                unidadRepository
                        .existsByMaterialUrlAndIdUnidadNot(
                                nombreDocumento,
                                idUnidad
                        );

        if (documentoCompartido) {

            LOGGER.info(
                    "El documento se conserva porque otra "
                            + "lección lo utiliza: {}",
                    nombreDocumento
            );

            return;
        }

        registrarEliminacionDocumentoAnterior(
                nombreDocumento
        );
    }

    // ==========================================
    // 12. OBTENER MODULO DEL CURSO
    // ==========================================

    private Modulo obtenerModulo(
            Long idCurso,
            Long idModulo) {

        return moduloRepository
                .findByIdModuloAndCurso_IdCurso(
                        idModulo,
                        idCurso
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "El módulo no pertenece al curso."
                        )
                );
    }

    // ==========================================
    // 13. OBTENER UNIDAD CON BLOQUEO
    // ==========================================

    private Unidad obtenerUnidadParaActualizar(
            Long idUnidad,
            Long idModulo) {

        return unidadRepository
                .buscarUnidadParaActualizar(
                        idUnidad,
                        idModulo
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "La lección no pertenece al módulo."
                        )
                );
    }

    // ==========================================
    // 14. VALIDAR IDENTIFICADORES
    // ==========================================

    private void validarIdentificador(
            Long identificador,
            String nombre) {

        if (identificador == null
                || identificador <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El identificador de "
                            + nombre
                            + " no es válido."
            );
        }
    }

    // ==========================================
    // 15. VALIDAR INFORMACION
    // ==========================================

    private void validarInformacion(
            String titulo,
            String contenido,
            Integer orden) {

        if (titulo == null || titulo.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El título es obligatorio."
            );
        }

        if (titulo.trim().length() > 200) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El título no puede superar 200 caracteres."
            );
        }

        if (contenido != null
                && contenido.length() > 10000) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La descripción no puede superar "
                            + "10000 caracteres."
            );
        }

        if (orden == null || orden <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El orden debe ser mayor que cero."
            );
        }
    }

    // ==========================================
    // 16. NORMALIZAR CONTENIDO
    // ==========================================

    private String normalizarContenido(
            String contenido) {

        if (contenido == null
                || contenido.isBlank()) {

            return null;
        }

        return contenido.trim();
    }

    // ==========================================
    // 17. VERIFICAR ARCHIVO NUEVO
    // ==========================================

    private boolean tieneArchivoNuevo(
            MultipartFile archivo) {

        if (archivo == null) {

            return false;
        }

        if (archivo.isEmpty()) {

            String nombre =
                    archivo.getOriginalFilename();

            if (nombre != null && !nombre.isBlank()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El archivo seleccionado está vacío."
                );
            }

            return false;
        }

        return true;
    }

    // ==========================================
    // 18. VERIFICAR REFERENCIA
    // ==========================================

    private boolean tieneReferencia(
            String nombreArchivo) {

        return nombreArchivo != null
                && !nombreArchivo.isBlank();
    }

    // ==========================================
    // 19. VERIFICAR ORDEN PARA PUBLICACION
    // ==========================================

    private void verificarOrdenDisponible(
            Long idModulo,
            Integer orden) {

        boolean existeUnidad =
                unidadRepository
                        .existsByModulo_IdModuloAndOrden(
                                idModulo,
                                orden
                        );

        if (existeUnidad) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una lección en esa posición."
            );
        }
    }

    // ==========================================
    // 20. VERIFICAR ORDEN PARA EDICION
    // ==========================================

    private void verificarOrdenDisponibleParaEdicion(
            Long idModulo,
            Integer orden,
            Long idUnidad) {

        boolean existeOtraUnidad =
                unidadRepository
                        .existsByModulo_IdModuloAndOrdenAndIdUnidadNot(
                                idModulo,
                                orden,
                                idUnidad
                        );

        if (existeOtraUnidad) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Otra lección ya utiliza esa posición."
            );
        }
    }

    // ==========================================
    // 21. VERIFICAR TRANSACCION ACTIVA
    // ==========================================

    private void verificarTransaccionActiva() {

        if (!TransactionSynchronizationManager
                .isActualTransactionActive()

                || !TransactionSynchronizationManager
                .isSynchronizationActive()) {

            throw new IllegalStateException(
                    "No existe una transacción activa."
            );
        }
    }

    // ==========================================
    // 22. LIMPIAR VIDEO NUEVO SI FALLA MYSQL
    // ==========================================

    private void registrarLimpiezaVideo(
            String nombreVideo) {

        try {

            TransactionSynchronizationManager
                    .registerSynchronization(
                            new TransactionSynchronization() {

                @Override
                public void afterCompletion(int status) {

                    if (status == STATUS_ROLLED_BACK) {

                        limpiarVideo(nombreVideo);

                    } else if (status == STATUS_UNKNOWN) {

                        LOGGER.warn(
                                "Verificar el estado del video: {}",
                                nombreVideo
                        );
                    }
                }
            });

        } catch (RuntimeException e) {

            limpiarVideo(nombreVideo);

            throw e;
        }
    }

    // ==========================================
    // 23. LIMPIAR PDF NUEVO SI FALLA MYSQL
    // ==========================================

    private void registrarLimpiezaDocumento(
            String nombreDocumento) {

        try {

            TransactionSynchronizationManager
                    .registerSynchronization(
                            new TransactionSynchronization() {

                @Override
                public void afterCompletion(int status) {

                    if (status == STATUS_ROLLED_BACK) {

                        limpiarDocumento(
                                nombreDocumento
                        );

                    } else if (status == STATUS_UNKNOWN) {

                        LOGGER.warn(
                                "Verificar el estado del documento: {}",
                                nombreDocumento
                        );
                    }
                }
            });

        } catch (RuntimeException e) {

            limpiarDocumento(nombreDocumento);

            throw e;
        }
    }

    // ==========================================
    // 24. ELIMINAR VIDEO DESPUES DEL COMMIT
    // ==========================================

    private void registrarEliminacionVideoAnterior(
            String nombreVideo) {

        TransactionSynchronizationManager
                .registerSynchronization(
                        new TransactionSynchronization() {

            @Override
            public void afterCompletion(int status) {

                if (status == STATUS_COMMITTED) {

                    limpiarVideo(nombreVideo);

                } else if (status == STATUS_UNKNOWN) {

                    LOGGER.warn(
                            "No se eliminó el video porque "
                                    + "el estado de la transacción "
                                    + "es desconocido: {}",
                            nombreVideo
                    );
                }
            }
        });
    }

    // ==========================================
    // 25. ELIMINAR PDF DESPUES DEL COMMIT
    // ==========================================

    private void registrarEliminacionDocumentoAnterior(
            String nombreDocumento) {

        TransactionSynchronizationManager
                .registerSynchronization(
                        new TransactionSynchronization() {

            @Override
            public void afterCompletion(int status) {

                if (status == STATUS_COMMITTED) {

                    limpiarDocumento(nombreDocumento);

                } else if (status == STATUS_UNKNOWN) {

                    LOGGER.warn(
                            "No se eliminó el documento porque "
                                    + "el estado de la transacción "
                                    + "es desconocido: {}",
                            nombreDocumento
                    );
                }
            }
        });
    }

    // ==========================================
    // 26. LIMPIAR ARCHIVO DE VIDEO
    // ==========================================

    private void limpiarVideo(
            String nombreVideo) {

        if (!tieneReferencia(nombreVideo)) {

            return;
        }

        try {

            cargaVideoService.eliminarVideo(
                    nombreVideo
            );

        } catch (RuntimeException e) {

            LOGGER.error(
                    "No se pudo limpiar el video: {}",
                    nombreVideo,
                    e
            );
        }
    }

    // ==========================================
    // 27. LIMPIAR DOCUMENTO PDF
    // ==========================================

    private void limpiarDocumento(
            String nombreDocumento) {

        if (!tieneReferencia(nombreDocumento)) {

            return;
        }

        try {

            cargaDocumentoService.eliminarDocumento(
                    nombreDocumento
            );

        } catch (RuntimeException e) {

            LOGGER.error(
                    "No se pudo limpiar el documento: {}",
                    nombreDocumento,
                    e
            );
        }
    }
}