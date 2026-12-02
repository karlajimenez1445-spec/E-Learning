package jjm_elearning.service;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import jjm_elearning.model.EstadoEvaluacion;
import jjm_elearning.model.Evaluacion;
import jjm_elearning.model.Modulo;
import jjm_elearning.model.OpcionRespuesta;
import jjm_elearning.model.Pregunta;
import jjm_elearning.model.Rol;
import jjm_elearning.model.TipoEvaluacion;
import jjm_elearning.model.TipoPregunta;
import jjm_elearning.model.Usuario;

import jjm_elearning.repository.EvaluacionRepository;
import jjm_elearning.repository.ModuloRepository;
import jjm_elearning.repository.OpcionRespuestaRepository;
import jjm_elearning.repository.PreguntaRepository;
import jjm_elearning.repository.UsuarioRepository;

@Service
public class EvaluacionService {

    // ==========================================
    // CONFIGURACION ACADEMICA
    // ==========================================

    public static final int INTENTOS_MAXIMOS = 3;

    public static final int MODULOS_REQUERIDOS = 5;

    public static final int PREGUNTAS_POR_MODULO = 6;

    public static final int TOTAL_PREGUNTAS_FINAL = 30;

    public static final BigDecimal CALIFICACION_MINIMA_FINAL =
        new BigDecimal("80.00");

    public static final BigDecimal VALOR_PREGUNTA_FINAL =
        new BigDecimal("1.00");

    private final EvaluacionRepository evaluacionRepository;

    private final ModuloRepository moduloRepository;

    private final PreguntaRepository preguntaRepository;

    private final OpcionRespuestaRepository opcionRespuestaRepository;

    private final UsuarioRepository usuarioRepository;

    private final CursoInstructorService cursoInstructorService;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public EvaluacionService(
            EvaluacionRepository evaluacionRepository,
            ModuloRepository moduloRepository,
            PreguntaRepository preguntaRepository,
            OpcionRespuestaRepository opcionRespuestaRepository,
            UsuarioRepository usuarioRepository,
            CursoInstructorService cursoInstructorService) {

        this.evaluacionRepository = evaluacionRepository;
        this.moduloRepository = moduloRepository;
        this.preguntaRepository = preguntaRepository;
        this.opcionRespuestaRepository = opcionRespuestaRepository;
        this.usuarioRepository = usuarioRepository;
        this.cursoInstructorService = cursoInstructorService;

    }

    // ==========================================
    // CREAR EVALUACION DE MODULO
    // COMPATIBILIDAD CON EL SISTEMA ANTERIOR
    // ==========================================

    @Transactional
    public Evaluacion crearEvaluacion(
            String correo,
            Long idCurso,
            Long idModulo,
            String titulo,
            String descripcion,
            String instrucciones,
            BigDecimal calificacionMinima) {

        validarIdentificador(idCurso);
        validarIdentificador(idModulo);

        cursoInstructorService.verificarPermisoGestion(
            correo,
            idCurso
        );

        Usuario instructor = obtenerInstructor(correo);

        Modulo modulo = obtenerModulo(
            idCurso,
            idModulo
        );

        if (evaluacionRepository.existsByModulo_IdModulo(
                idModulo)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El modulo ya tiene una evaluacion."
            );

        }

        Evaluacion evaluacion = new Evaluacion();

        evaluacion.setCurso(modulo.getCurso());

        evaluacion.setModulo(modulo);

        evaluacion.setInstructor(instructor);

        evaluacion.setTipoEvaluacion(
            TipoEvaluacion.MODULO
        );

        actualizarInformacion(
            evaluacion,
            titulo,
            descripcion,
            instrucciones,
            calificacionMinima
        );

        evaluacion.setEstado(
            EstadoEvaluacion.BORRADOR
        );

        evaluacion.setIntentosPermitidos(
            INTENTOS_MAXIMOS
        );

        return guardarNuevaEvaluacion(evaluacion);

    }

    // ==========================================
    // CONSULTAR EVALUACION DE MODULO
    // ==========================================

    @Transactional(readOnly = true)
    public Evaluacion consultarEvaluacion(
            String correo,
            Long idCurso,
            Long idModulo) {

        validarIdentificador(idCurso);
        validarIdentificador(idModulo);

        cursoInstructorService.verificarPermisoConsulta(
            correo,
            idCurso
        );

        obtenerModulo(
            idCurso,
            idModulo
        );

        return obtenerEvaluacion(idModulo);

    }

    // ==========================================
    // EDITAR EVALUACION DE MODULO
    // ==========================================

    @Transactional
    public Evaluacion editarEvaluacion(
            String correo,
            Long idCurso,
            Long idModulo,
            String titulo,
            String descripcion,
            String instrucciones,
            BigDecimal calificacionMinima) {

        validarIdentificador(idCurso);
        validarIdentificador(idModulo);

        cursoInstructorService.verificarPermisoGestion(
            correo,
            idCurso
        );

        obtenerModulo(
            idCurso,
            idModulo
        );

        Evaluacion evaluacion =
            obtenerEvaluacionParaActualizar(idModulo);

        verificarBorrador(evaluacion);

        actualizarInformacion(
            evaluacion,
            titulo,
            descripcion,
            instrucciones,
            calificacionMinima
        );

        evaluacion.setIntentosPermitidos(
            INTENTOS_MAXIMOS
        );

        return evaluacionRepository.saveAndFlush(
            evaluacion
        );

    }

    // ==========================================
    // PUBLICAR EVALUACION DE MODULO
    // ==========================================

    @Transactional
    public Evaluacion publicarEvaluacion(
            String correo,
            Long idCurso,
            Long idModulo) {

        validarIdentificador(idCurso);
        validarIdentificador(idModulo);

        cursoInstructorService.verificarPermisoGestion(
            correo,
            idCurso
        );

        obtenerModulo(
            idCurso,
            idModulo
        );

        Evaluacion evaluacion =
            obtenerEvaluacionParaActualizar(idModulo);

        verificarBorrador(evaluacion);

        List<Pregunta> preguntas =
            preguntaRepository
                .findByEvaluacion_IdEvaluacionOrderByOrdenAsc(
                    evaluacion.getIdEvaluacion()
                );

        if (preguntas.isEmpty()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La evaluacion debe contener preguntas."
            );

        }

        for (Pregunta pregunta : preguntas) {

            validarPreguntaParaPublicacion(pregunta);

        }

        evaluacion.setIntentosPermitidos(
            INTENTOS_MAXIMOS
        );

        evaluacion.setEstado(
            EstadoEvaluacion.PUBLICADA
        );

        return evaluacionRepository.saveAndFlush(
            evaluacion
        );

    }

    // ==========================================
    // CREAR EXAMEN FINAL DEL CURSO
    // ==========================================

    @Transactional
    public Evaluacion crearExamenFinal(
            String correo,
            Long idCurso,
            String titulo,
            String descripcion,
            String instrucciones) {

        validarIdentificador(idCurso);

        cursoInstructorService.verificarPermisoGestion(
            correo,
            idCurso
        );

        Usuario instructor =
            obtenerInstructor(correo);

        List<Modulo> modulos =
            obtenerModulosExamenFinal(idCurso);

        if (evaluacionRepository
                .existsByCurso_IdCursoAndTipoEvaluacion(
                    idCurso,
                    TipoEvaluacion.FINAL
                )) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El curso ya tiene un examen final."
            );

        }

        Evaluacion evaluacion =
            new Evaluacion();

        evaluacion.setCurso(
            modulos.get(0).getCurso()
        );

        evaluacion.setModulo(null);

        evaluacion.setInstructor(instructor);

        evaluacion.setTipoEvaluacion(
            TipoEvaluacion.FINAL
        );

        evaluacion.setEstado(
            EstadoEvaluacion.BORRADOR
        );

        actualizarInformacion(
            evaluacion,
            titulo,
            descripcion,
            instrucciones,
            CALIFICACION_MINIMA_FINAL
        );

        evaluacion.setIntentosPermitidos(
            INTENTOS_MAXIMOS
        );

        return guardarNuevaEvaluacion(evaluacion);

    }

    // ==========================================
    // CONSULTAR EXAMEN FINAL
    // ==========================================

    @Transactional(readOnly = true)
    public Evaluacion consultarExamenFinal(
            String correo,
            Long idCurso) {

        validarIdentificador(idCurso);

        cursoInstructorService.verificarPermisoConsulta(
            correo,
            idCurso
        );

        return obtenerExamenFinal(idCurso);

    }

    // ==========================================
    // EDITAR EXAMEN FINAL
    // ==========================================

    @Transactional
    public Evaluacion editarExamenFinal(
            String correo,
            Long idCurso,
            String titulo,
            String descripcion,
            String instrucciones) {

        validarIdentificador(idCurso);

        cursoInstructorService.verificarPermisoGestion(
            correo,
            idCurso
        );

        Evaluacion evaluacion =
            obtenerExamenFinalParaActualizar(idCurso);

        verificarBorrador(evaluacion);

        actualizarInformacion(
            evaluacion,
            titulo,
            descripcion,
            instrucciones,
            CALIFICACION_MINIMA_FINAL
        );

        evaluacion.setIntentosPermitidos(
            INTENTOS_MAXIMOS
        );

        return evaluacionRepository.saveAndFlush(
            evaluacion
        );

    }

    // ==========================================
    // CONSULTAR PROGRESO DE CREACION DEL EXAMEN
    // ==========================================

    @Transactional(readOnly = true)
    public ResumenExamenFinal consultarResumenExamenFinal(
            String correo,
            Long idCurso) {

        validarIdentificador(idCurso);

        cursoInstructorService.verificarPermisoConsulta(
            correo,
            idCurso
        );

        Evaluacion evaluacion =
            obtenerExamenFinal(idCurso);

        List<Modulo> modulos =
            obtenerModulosExamenFinal(idCurso);

        Long idEvaluacion =
            evaluacion.getIdEvaluacion();

        List<ResumenModulo> resumenModulos =
            modulos.stream()
                .map(modulo -> {

                    long totalPreguntas =
                        preguntaRepository
                            .countByEvaluacion_IdEvaluacionAndModulo_IdModulo(
                                idEvaluacion,
                                modulo.getIdModulo()
                            );

                    long preguntasFaltantes =
                        Math.max(
                            0L,
                            PREGUNTAS_POR_MODULO - totalPreguntas
                        );

                    return new ResumenModulo(
                        modulo.getIdModulo(),
                        modulo.getNombre(),
                        modulo.getOrden(),
                        totalPreguntas,
                        preguntasFaltantes,
                        totalPreguntas == PREGUNTAS_POR_MODULO
                    );

                })
                .toList();

        long totalPreguntas =
            preguntaRepository
                .countByEvaluacion_IdEvaluacion(
                    idEvaluacion
                );

        long preguntasFaltantes =
            Math.max(
                0L,
                TOTAL_PREGUNTAS_FINAL - totalPreguntas
            );

        boolean preguntasCompletas =
            totalPreguntas == TOTAL_PREGUNTAS_FINAL
                && resumenModulos.stream()
                    .allMatch(ResumenModulo::completo);

        return new ResumenExamenFinal(
            idEvaluacion,
            idCurso,
            evaluacion.getTitulo(),
            evaluacion.getEstado(),
            MODULOS_REQUERIDOS,
            PREGUNTAS_POR_MODULO,
            TOTAL_PREGUNTAS_FINAL,
            totalPreguntas,
            preguntasFaltantes,
            INTENTOS_MAXIMOS,
            CALIFICACION_MINIMA_FINAL,
            preguntasCompletas,
            resumenModulos
        );

    }

    // ==========================================
    // PUBLICAR EXAMEN FINAL
    // ==========================================

    @Transactional
    public Evaluacion publicarExamenFinal(
            String correo,
            Long idCurso) {

        validarIdentificador(idCurso);

        cursoInstructorService.verificarPermisoGestion(
            correo,
            idCurso
        );

        Evaluacion evaluacion =
            obtenerExamenFinalParaActualizar(idCurso);

        verificarBorrador(evaluacion);

        validarEstructuraExamenFinal(
            evaluacion,
            idCurso
        );

        evaluacion.setCalificacionMinima(
            CALIFICACION_MINIMA_FINAL
        );

        evaluacion.setIntentosPermitidos(
            INTENTOS_MAXIMOS
        );

        evaluacion.setEstado(
            EstadoEvaluacion.PUBLICADA
        );

        return evaluacionRepository.saveAndFlush(
            evaluacion
        );

    }

    // ==========================================
    // VALIDAR ESTRUCTURA DEL EXAMEN FINAL
    // ==========================================

    private void validarEstructuraExamenFinal(
            Evaluacion evaluacion,
            Long idCurso) {

        if (evaluacion.getTipoEvaluacion()
                != TipoEvaluacion.FINAL) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La evaluacion no corresponde a un examen final."
            );

        }

        List<Modulo> modulos =
            obtenerModulosExamenFinal(idCurso);

        List<Pregunta> preguntas =
            preguntaRepository
                .findByEvaluacion_IdEvaluacionOrderByOrdenAsc(
                    evaluacion.getIdEvaluacion()
                );

        if (preguntas.size()
                != TOTAL_PREGUNTAS_FINAL) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El examen final debe contener exactamente 30 preguntas."
            );

        }

        Map<Long, Integer> preguntasPorModulo =
            new HashMap<>();

        Set<Integer> ordenes =
            new HashSet<>();

        for (Modulo modulo : modulos) {

            preguntasPorModulo.put(
                modulo.getIdModulo(),
                0
            );

        }

        for (Pregunta pregunta : preguntas) {

            if (pregunta.getModulo() == null) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Todas las preguntas deben pertenecer a un modulo."
                );

            }

            Long idModulo =
                pregunta.getModulo().getIdModulo();

            if (!preguntasPorModulo.containsKey(idModulo)) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Existe una pregunta de un modulo ajeno al curso."
                );

            }

            Integer orden =
                pregunta.getOrden();

            if (orden == null
                    || orden < 1
                    || orden > TOTAL_PREGUNTAS_FINAL
                    || !ordenes.add(orden)) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Las preguntas deben tener un orden unico del 1 al 30."
                );

            }

            preguntasPorModulo.put(
                idModulo,
                preguntasPorModulo.get(idModulo) + 1
            );

            if (pregunta.getValor() == null
                    || pregunta.getValor().compareTo(
                        VALOR_PREGUNTA_FINAL
                    ) != 0) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Todas las preguntas del examen final deben valer 1 punto."
                );

            }

            validarPreguntaParaPublicacion(
                pregunta
            );

        }

        for (Modulo modulo : modulos) {

            int cantidad =
                preguntasPorModulo.get(
                    modulo.getIdModulo()
                );

            if (cantidad != PREGUNTAS_POR_MODULO) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El modulo "
                        + modulo.getNombre()
                        + " debe contener exactamente 6 preguntas."
                );

            }

        }

    }

    // ==========================================
    // VALIDAR PREGUNTAS ANTES DE PUBLICAR
    // ==========================================

    private void validarPreguntaParaPublicacion(
            Pregunta pregunta) {

        if (pregunta.getTipo()
                != TipoPregunta.OPCION_MULTIPLE) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Solo se permiten preguntas de opcion multiple."
            );

        }

        if (pregunta.getEnunciado() == null
                || pregunta.getEnunciado().isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Todas las preguntas deben tener un enunciado."
            );

        }

        if (pregunta.getValor() == null
                || pregunta.getValor().signum() <= 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El valor de cada pregunta debe ser positivo."
            );

        }

        List<OpcionRespuesta> opciones =
            opcionRespuestaRepository
                .findByPregunta_IdPreguntaOrderByOrdenAsc(
                    pregunta.getIdPregunta()
                );

        if (opciones.size() != 4) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Cada pregunta debe tener cuatro opciones."
            );

        }

        long correctas = opciones.stream()
            .filter(opcion ->
                Boolean.TRUE.equals(
                    opcion.getEsCorrecta()
                )
            )
            .count();

        if (correctas != 1) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Cada pregunta debe tener una sola respuesta correcta."
            );

        }

        Set<String> textos =
            new HashSet<>();

        for (int i = 0; i < opciones.size(); i++) {

            OpcionRespuesta opcion =
                opciones.get(i);

            if (opcion.getOrden() == null
                    || opcion.getOrden() != i + 1) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Las opciones deben estar ordenadas del 1 al 4."
                );

            }

            if (opcion.getEsCorrecta() == null) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cada opcion debe indicar si es correcta o incorrecta."
                );

            }

            if (opcion.getTexto() == null
                    || opcion.getTexto().isBlank()) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Las opciones no pueden estar vacias."
                );

            }

            String texto =
                opcion.getTexto()
                    .trim()
                    .toLowerCase(Locale.ROOT);

            if (!textos.add(texto)) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se permiten opciones duplicadas."
                );

            }

        }

    }

    // ==========================================
    // ACTUALIZAR INFORMACION
    // ==========================================

    private void actualizarInformacion(
            Evaluacion evaluacion,
            String titulo,
            String descripcion,
            String instrucciones,
            BigDecimal calificacionMinima) {

        if (titulo == null
                || titulo.isBlank()
                || titulo.trim().length() > 200) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El titulo debe contener entre 1 y 200 caracteres."
            );

        }

        if (calificacionMinima == null
                || calificacionMinima.compareTo(
                    BigDecimal.ZERO
                ) < 0
                || calificacionMinima.compareTo(
                    new BigDecimal("100.00")
                ) > 0
                || calificacionMinima.stripTrailingZeros()
                    .scale() > 2) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La calificacion minima debe estar entre 0 y 100, con hasta dos decimales."
            );

        }

        evaluacion.setTitulo(
            titulo.trim()
        );

        evaluacion.setDescripcion(
            normalizarTexto(descripcion)
        );

        evaluacion.setInstrucciones(
            normalizarTexto(instrucciones)
        );

        evaluacion.setCalificacionMinima(
            calificacionMinima
        );

        evaluacion.setIntentosPermitidos(
            INTENTOS_MAXIMOS
        );

    }

    // ==========================================
    // GUARDAR NUEVA EVALUACION
    // ==========================================

    private Evaluacion guardarNuevaEvaluacion(
            Evaluacion evaluacion) {

        try {

            return evaluacionRepository.saveAndFlush(
                evaluacion
            );

        } catch (DataIntegrityViolationException e) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No fue posible registrar la evaluacion.",
                e
            );

        }

    }

    // ==========================================
    // OBTENER EVALUACION DE MODULO
    // ==========================================

    private Evaluacion obtenerEvaluacion(
            Long idModulo) {

        return evaluacionRepository
            .findByModulo_IdModulo(idModulo)
            .filter(evaluacion ->
                evaluacion.getTipoEvaluacion()
                    == TipoEvaluacion.MODULO
            )
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "El modulo no tiene una evaluacion."
                )
            );

    }

    // ==========================================
    // OBTENER EVALUACION CON BLOQUEO
    // ==========================================

    private Evaluacion obtenerEvaluacionParaActualizar(
            Long idModulo) {

        return evaluacionRepository
            .buscarEvaluacionParaActualizar(idModulo)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "El modulo no tiene una evaluacion."
                )
            );

    }

    // ==========================================
    // OBTENER EXAMEN FINAL
    // ==========================================

    private Evaluacion obtenerExamenFinal(
            Long idCurso) {

        return evaluacionRepository
            .buscarExamenFinal(idCurso)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "El curso no tiene un examen final."
                )
            );

    }

    // ==========================================
    // OBTENER EXAMEN FINAL CON BLOQUEO
    // ==========================================

    private Evaluacion obtenerExamenFinalParaActualizar(
            Long idCurso) {

        return evaluacionRepository
            .buscarExamenFinalParaActualizar(idCurso)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "El curso no tiene un examen final."
                )
            );

    }

    // ==========================================
    // OBTENER MODULOS DEL EXAMEN FINAL
    // ==========================================

    private List<Modulo> obtenerModulosExamenFinal(
            Long idCurso) {

        List<Modulo> modulos =
            moduloRepository
                .findByCurso_IdCursoOrderByOrdenAsc(
                    idCurso
                );

        if (modulos.size()
                != MODULOS_REQUERIDOS) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El curso debe contener exactamente 5 modulos."
            );

        }

        for (int i = 0; i < modulos.size(); i++) {

            Modulo modulo =
                modulos.get(i);

            if (modulo.getOrden() == null
                    || modulo.getOrden() != i + 1) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Los modulos deben estar ordenados del 1 al 5."
                );

            }

        }

        return modulos;

    }

    // ==========================================
    // OBTENER MODULO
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
                    "El modulo no pertenece al curso."
                )
            );

    }

    // ==========================================
    // OBTENER INSTRUCTOR
    // ==========================================

    private Usuario obtenerInstructor(
            String correo) {

        if (correo == null
                || correo.isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Debes iniciar sesion."
            );

        }

        Usuario usuario =
            usuarioRepository
                .findByCorreoAndActivoTrue(
                    correo.trim()
                        .toLowerCase(Locale.ROOT)
                )
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Instructor no disponible."
                    )
                );

        if (usuario.getRol() != Rol.INSTRUCTOR) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Solo los instructores pueden gestionar evaluaciones."
            );

        }

        return usuario;

    }

    // ==========================================
    // VERIFICAR ESTADO BORRADOR
    // ==========================================

    private void verificarBorrador(
            Evaluacion evaluacion) {

        if (evaluacion.getEstado()
                != EstadoEvaluacion.BORRADOR) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Solo se pueden modificar evaluaciones en borrador."
            );

        }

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

    // ==========================================
    // NORMALIZAR TEXTO
    // ==========================================

    private String normalizarTexto(
            String texto) {

        if (texto == null
                || texto.isBlank()) {

            return null;

        }

        String resultado =
            texto.trim();

        if (resultado.length() > 10000) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El texto no puede superar los 10000 caracteres."
            );

        }

        return resultado;

    }

    // ==========================================
    // RESUMEN DE PREGUNTAS POR MODULO
    // ==========================================

    public record ResumenModulo(

        Long idModulo,

        String nombreModulo,

        Integer orden,

        long totalPreguntas,

        long preguntasFaltantes,

        boolean completo

    ) {}

    // ==========================================
    // RESUMEN GENERAL DEL EXAMEN FINAL
    // ==========================================

    public record ResumenExamenFinal(

        Long idEvaluacion,

        Long idCurso,

        String titulo,

        EstadoEvaluacion estado,

        int totalModulos,

        int preguntasPorModulo,

        int preguntasRequeridas,

        long totalPreguntas,

        long preguntasFaltantes,

        int intentosPermitidos,

        BigDecimal calificacionMinima,

        boolean preguntasCompletas,

        List<ResumenModulo> modulos

    ) {}

}