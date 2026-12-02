package jjm_elearning.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import jjm_elearning.model.EstadoEvaluacion;
import jjm_elearning.model.EstadoIntento;
import jjm_elearning.model.EstadoInscripcion;
import jjm_elearning.model.Evaluacion;
import jjm_elearning.model.Inscripcion;
import jjm_elearning.model.IntentoEvaluacion;
import jjm_elearning.model.OpcionRespuesta;
import jjm_elearning.model.Pregunta;
import jjm_elearning.model.RespuestaEstudiante;
import jjm_elearning.model.TipoEvaluacion;
import jjm_elearning.model.TipoPregunta;
import jjm_elearning.model.Usuario;
import jjm_elearning.model.Modulo;

import jjm_elearning.repository.EvaluacionRepository;
import jjm_elearning.repository.InscripcionRepository;
import jjm_elearning.repository.IntentoEvaluacionRepository;
import jjm_elearning.repository.OpcionRespuestaRepository;
import jjm_elearning.repository.PreguntaRepository;
import jjm_elearning.repository.RespuestaEstudianteRepository;
import jjm_elearning.repository.ModuloRepository;

@Service
public class IntentoEvaluacionService {

    private static final int INTENTOS_MAXIMOS = 3;

    private final EvaluacionRepository evaluacionRepository;
    private final InscripcionRepository inscripcionRepository;
    private final IntentoEvaluacionRepository intentoRepository;
    private final PreguntaRepository preguntaRepository;
    private final OpcionRespuestaRepository opcionRepository;
    private final RespuestaEstudianteRepository respuestaRepository;
    private final ModuloRepository moduloRepository;
    private final CompraService compraService;
    private final EntityManager entityManager;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public IntentoEvaluacionService(
            EvaluacionRepository evaluacionRepository,
            InscripcionRepository inscripcionRepository,
            IntentoEvaluacionRepository intentoRepository,
            PreguntaRepository preguntaRepository,
            OpcionRespuestaRepository opcionRepository,
            RespuestaEstudianteRepository respuestaRepository,
            ModuloRepository moduloRepository,
            CompraService compraService,
            EntityManager entityManager) {

        this.evaluacionRepository = evaluacionRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.intentoRepository = intentoRepository;
        this.preguntaRepository = preguntaRepository;
        this.opcionRepository = opcionRepository;
        this.respuestaRepository = respuestaRepository;
        this.moduloRepository = moduloRepository;
        this.compraService = compraService;
        this.entityManager = entityManager;

    }

    // ==========================================
    // INICIAR EVALUACION DE MODULO
    // COMPATIBILIDAD CON EL SISTEMA ANTERIOR
    // ==========================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ResumenIntento iniciarIntento(
            String correo,
            Long idCurso,
            Long idModulo) {

        Inscripcion inscripcion =
            obtenerInscripcion(correo, idCurso, true);

        Evaluacion evaluacion =
            obtenerEvaluacion(idCurso, idModulo);

        return iniciarEvaluacion(
            inscripcion,
            evaluacion
        );

    }

    // ==========================================
    // INICIAR EXAMEN FINAL
    // ==========================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ResumenIntento iniciarExamenFinal(
            String correo,
            Long idCurso) {

        Inscripcion inscripcion =
            obtenerInscripcion(correo, idCurso, true);

        Evaluacion evaluacion =
            obtenerExamenFinal(idCurso);

        verificarPublicacion(evaluacion);

        verificarModulosCompletados(
            inscripcion,
            idCurso
        );

        validarEstructuraExamenFinal(
            evaluacion,
            idCurso
        );

        return iniciarEvaluacion(
            inscripcion,
            evaluacion
        );

    }

    // ==========================================
    // INICIAR O RECUPERAR INTENTO
    // ==========================================

    private ResumenIntento iniciarEvaluacion(
            Inscripcion inscripcion,
            Evaluacion evaluacion) {

        verificarPublicacion(evaluacion);

        List<IntentoEvaluacion> intentos =
            obtenerIntentos(
                evaluacion,
                inscripcion
            );

        boolean aprobado = intentos.stream()
            .anyMatch(intento ->
                intento.getEstado()
                    == EstadoIntento.FINALIZADO
                && Boolean.TRUE.equals(
                    intento.getAprobado()
                )
            );

        if (aprobado) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya aprobaste esta evaluacion."
            );

        }

        // RECUPERAR INTENTO EXISTENTE

        for (IntentoEvaluacion intento : intentos) {

            if (intento.getEstado()
                    == EstadoIntento.EN_PROGRESO) {

                return convertirIntento(intento);

            }

        }

        int ultimoNumero = intentos.stream()
            .mapToInt(IntentoEvaluacion::getNumeroIntento)
            .max()
            .orElse(0);

        if (intentos.size() >= INTENTOS_MAXIMOS
                || ultimoNumero >= INTENTOS_MAXIMOS) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Has agotado tus tres intentos permitidos."
            );

        }

        List<Pregunta> preguntas =
            obtenerPreguntas(evaluacion);

        if (preguntas.isEmpty()) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La evaluacion no contiene preguntas."
            );

        }

        IntentoEvaluacion intento =
            new IntentoEvaluacion();

        intento.setEvaluacion(evaluacion);

        intento.setInscripcion(inscripcion);

        intento.setNumeroIntento(
            ultimoNumero + 1
        );

        intento.setCalificacionMinima(
            evaluacion.getTipoEvaluacion()
                == TipoEvaluacion.FINAL
                ? EvaluacionService.CALIFICACION_MINIMA_FINAL
                : evaluacion.getCalificacionMinima()
        );

        intento.setEstado(
            EstadoIntento.EN_PROGRESO
        );

        intento.setFechaInicio(
            LocalDateTime.now()
        );

        intento.setCalificacion(null);

        intento.setAprobado(null);

        intento = intentoRepository.saveAndFlush(
            intento
        );

        return convertirIntento(intento);

    }

    // ==========================================
    // CONSULTAR DISPONIBILIDAD DEL EXAMEN FINAL
    // ==========================================

    @Transactional(readOnly = true)
    public DisponibilidadExamenFinal
            consultarDisponibilidadExamenFinal(
                String correo,
                Long idCurso) {

        Inscripcion inscripcion =
            obtenerInscripcion(
                correo,
                idCurso,
                false
            );

        long totalModulos =
            moduloRepository.countByCurso_IdCurso(
                idCurso
            );

        long modulosCompletados =
            contarModulosCompletados(
                inscripcion,
                idCurso
            );

        boolean modulosTerminados =
            totalModulos
                == EvaluacionService.MODULOS_REQUERIDOS
            && modulosCompletados == totalModulos;

        Evaluacion evaluacion =
            evaluacionRepository
                .buscarExamenFinal(idCurso)
                .orElse(null);

        boolean publicado =
            evaluacion != null
            && evaluacion.getEstado()
                == EstadoEvaluacion.PUBLICADA;

        List<IntentoEvaluacion> intentos =
            evaluacion == null
                ? List.of()
                : obtenerIntentos(
                    evaluacion,
                    inscripcion
                );

        boolean aprobado = intentos.stream()
            .anyMatch(intento ->
                intento.getEstado()
                    == EstadoIntento.FINALIZADO
                && Boolean.TRUE.equals(
                    intento.getAprobado()
                )
            );

        boolean intentoEnProgreso =
            intentos.stream()
                .anyMatch(intento ->
                    intento.getEstado()
                        == EstadoIntento.EN_PROGRESO
                );

        int intentosUtilizados =
            Math.max(
                intentos.size(),
                intentos.stream()
                    .mapToInt(
                        IntentoEvaluacion::getNumeroIntento
                    )
                    .max()
                    .orElse(0)
            );

        int intentosRestantes =
            Math.max(
                0,
                INTENTOS_MAXIMOS - intentosUtilizados
            );

        boolean disponible =
            publicado
            && modulosTerminados
            && !aprobado
            && (
                intentosRestantes > 0
                || intentoEnProgreso
            );

        String mensaje;

        if (aprobado) {

            mensaje =
                "Ya aprobaste el examen final.";

        } else if (!modulosTerminados) {

            mensaje =
                "Debes completar los cinco modulos del curso.";

        } else if (!publicado) {

            mensaje =
                "El instructor aun no ha publicado el examen final.";

        } else if (intentoEnProgreso) {

            mensaje =
                "Puedes continuar tu intento pendiente.";

        } else if (intentosRestantes == 0) {

            mensaje =
                "Has agotado tus tres intentos.";

        } else {

            mensaje =
                "El examen final esta disponible.";

        }

        return new DisponibilidadExamenFinal(
            idCurso,
            evaluacion == null
                ? null
                : evaluacion.getIdEvaluacion(),
            totalModulos,
            modulosCompletados,
            modulosTerminados,
            publicado,
            disponible,
            aprobado,
            intentoEnProgreso,
            EvaluacionService.TOTAL_PREGUNTAS_FINAL,
            INTENTOS_MAXIMOS,
            intentosUtilizados,
            intentosRestantes,
            EvaluacionService.CALIFICACION_MINIMA_FINAL,
            mensaje
        );

    }

    // ==========================================
    // CONSULTAR PREGUNTAS DE MODULO
    // ==========================================

    @Transactional(readOnly = true)
    public List<PreguntaEstudiante> consultarPreguntas(
            String correo,
            Long idCurso,
            Long idModulo,
            Long idIntento) {

        Inscripcion inscripcion =
            obtenerInscripcion(
                correo,
                idCurso,
                false
            );

        Evaluacion evaluacion =
            obtenerEvaluacion(
                idCurso,
                idModulo
            );

        return consultarPreguntasIntento(
            inscripcion,
            evaluacion,
            idIntento
        );

    }

    // ==========================================
    // CONSULTAR PREGUNTAS DEL EXAMEN FINAL
    // ==========================================

    @Transactional(readOnly = true)
    public List<PreguntaEstudiante>
            consultarPreguntasExamenFinal(
                String correo,
                Long idCurso,
                Long idIntento) {

        Inscripcion inscripcion =
            obtenerInscripcion(
                correo,
                idCurso,
                false
            );

        Evaluacion evaluacion =
            obtenerExamenFinal(idCurso);

        verificarModulosCompletados(
            inscripcion,
            idCurso
        );

        validarEstructuraExamenFinal(
            evaluacion,
            idCurso
        );

        return consultarPreguntasIntento(
            inscripcion,
            evaluacion,
            idIntento
        );

    }

    // ==========================================
    // CONVERTIR PREGUNTAS A DATOS SEGUROS
    // ==========================================

    private List<PreguntaEstudiante>
            consultarPreguntasIntento(
                Inscripcion inscripcion,
                Evaluacion evaluacion,
                Long idIntento) {

        verificarPublicacion(evaluacion);

        IntentoEvaluacion intento =
            obtenerIntento(
                inscripcion,
                evaluacion,
                idIntento
            );

        verificarIntentoActivo(intento);

        return obtenerPreguntas(evaluacion)
            .stream()
            .map(pregunta -> {

                List<OpcionEstudiante> opciones =
                    opcionRepository
                        .findByPregunta_IdPreguntaOrderByOrdenAsc(
                            pregunta.getIdPregunta()
                        )
                        .stream()
                        .map(opcion ->
                            new OpcionEstudiante(
                                opcion.getIdOpcion(),
                                opcion.getTexto(),
                                opcion.getOrden()
                            )
                        )
                        .toList();

                return new PreguntaEstudiante(
                    pregunta.getIdPregunta(),
                    pregunta.getEnunciado(),
                    pregunta.getOrden(),
                    pregunta.getValor(),
                    opciones
                );

            })
            .toList();

    }

    // ==========================================
    // FINALIZAR EVALUACION DE MODULO
    // ==========================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ResumenIntento finalizarIntento(
            String correo,
            Long idCurso,
            Long idModulo,
            Long idIntento,
            Map<Long, Long> respuestas) {

        Inscripcion inscripcion =
            obtenerInscripcion(
                correo,
                idCurso,
                true
            );

        Evaluacion evaluacion =
            obtenerEvaluacion(
                idCurso,
                idModulo
            );

        return finalizarEvaluacion(
            inscripcion,
            evaluacion,
            idIntento,
            respuestas
        );

    }

    // ==========================================
    // FINALIZAR EXAMEN FINAL
    // ==========================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ResumenIntento finalizarExamenFinal(
            String correo,
            Long idCurso,
            Long idIntento,
            Map<Long, Long> respuestas) {

        Inscripcion inscripcion =
            obtenerInscripcion(
                correo,
                idCurso,
                true
            );

        Evaluacion evaluacion =
            obtenerExamenFinal(idCurso);

        return finalizarEvaluacion(
            inscripcion,
            evaluacion,
            idIntento,
            respuestas
        );

    }

    // ==========================================
    // CALIFICAR Y GUARDAR RESULTADO
    // ==========================================

    private ResumenIntento finalizarEvaluacion(
            Inscripcion inscripcion,
            Evaluacion evaluacion,
            Long idIntento,
            Map<Long, Long> respuestas) {

        IntentoEvaluacion intento =
            obtenerIntento(
                inscripcion,
                evaluacion,
                idIntento
            );

        entityManager.refresh(
            intento,
            LockModeType.PESSIMISTIC_WRITE
        );

        // EVITAR CALIFICAR DOS VECES

        if (intento.getEstado()
                == EstadoIntento.FINALIZADO) {

            return convertirIntento(intento);

        }

        verificarPublicacion(evaluacion);

        verificarIntentoActivo(intento);

        boolean examenFinal =
            evaluacion.getTipoEvaluacion()
                == TipoEvaluacion.FINAL;

        if (examenFinal) {

            Long idCurso =
                inscripcion.getCurso().getIdCurso();

            verificarModulosCompletados(
                inscripcion,
                idCurso
            );

            validarEstructuraExamenFinal(
                evaluacion,
                idCurso
            );

        }

        if (respuestas == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debes enviar las respuestas."
            );

        }

        List<Pregunta> preguntas =
            obtenerPreguntas(evaluacion);

        if (preguntas.isEmpty()) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La evaluacion no contiene preguntas."
            );

        }

        Map<Long, Pregunta> preguntasValidas =
            new HashMap<>();

        for (Pregunta pregunta : preguntas) {

            preguntasValidas.put(
                pregunta.getIdPregunta(),
                pregunta
            );

        }

        for (Long idPregunta : respuestas.keySet()) {

            validarIdentificador(idPregunta);

            if (!preguntasValidas.containsKey(
                    idPregunta)) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Una pregunta no pertenece a la evaluacion."
                );

            }

        }

        // EL EXAMEN FINAL REQUIERE
        // RESPONDER LAS 30 PREGUNTAS

        if (examenFinal) {

            for (Pregunta pregunta : preguntas) {

                if (respuestas.get(
                        pregunta.getIdPregunta()
                    ) == null) {

                    throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Debes responder las 30 preguntas antes de finalizar."
                    );

                }

            }

        }

        BigDecimal puntuacionTotal =
            BigDecimal.ZERO;

        BigDecimal puntuacionObtenida =
            BigDecimal.ZERO;

        LocalDateTime fechaFinalizacion =
            LocalDateTime.now();

        for (Pregunta pregunta : preguntas) {

            if (pregunta.getTipo()
                    != TipoPregunta.OPCION_MULTIPLE
                    || pregunta.getValor() == null
                    || pregunta.getValor().signum() <= 0) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La evaluacion contiene preguntas no validas."
                );

            }

            puntuacionTotal =
                puntuacionTotal.add(
                    pregunta.getValor()
                );

            Long idOpcion =
                respuestas.get(
                    pregunta.getIdPregunta()
                );

            OpcionRespuesta opcion = null;

            boolean correcta = false;

            if (idOpcion != null) {

                validarIdentificador(idOpcion);

                opcion = opcionRepository
                    .findByIdOpcionAndPregunta_IdPregunta(
                        idOpcion,
                        pregunta.getIdPregunta()
                    )
                    .orElseThrow(() ->
                        new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "La opcion no pertenece a la pregunta."
                        )
                    );

                correcta =
                    Boolean.TRUE.equals(
                        opcion.getEsCorrecta()
                    );

            }

            BigDecimal puntos =
                correcta
                    ? pregunta.getValor()
                    : BigDecimal.ZERO;

            puntuacionObtenida =
                puntuacionObtenida.add(puntos);

            RespuestaEstudiante respuesta =
                new RespuestaEstudiante();

            respuesta.setIntento(intento);

            respuesta.setEvaluacion(evaluacion);

            respuesta.setPregunta(pregunta);

            respuesta.setOpcion(opcion);

            respuesta.setEsCorrecta(correcta);

            respuesta.setPuntuacionObtenida(puntos);

            respuesta.setFechaRespuesta(
                fechaFinalizacion
            );

            respuestaRepository.save(respuesta);

        }

        if (puntuacionTotal.signum() <= 0) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La puntuacion total no es valida."
            );

        }

        BigDecimal calificacion =
            puntuacionObtenida
                .multiply(new BigDecimal("100"))
                .divide(
                    puntuacionTotal,
                    2,
                    RoundingMode.HALF_UP
                );

        boolean aprobado =
            calificacion.compareTo(
                intento.getCalificacionMinima()
            ) >= 0;

        intento.setCalificacion(calificacion);

        intento.setAprobado(aprobado);

        intento.setEstado(
            EstadoIntento.FINALIZADO
        );

        intento.setFechaFinalizacion(
            fechaFinalizacion
        );

        respuestaRepository.flush();

        intento =
            intentoRepository.saveAndFlush(
                intento
            );

        // LA APROBACION DEL EXAMEN NO GENERA
        // AUTOMATICAMENTE EL CERTIFICADO.
        // TAMBIEN DEBEN VALIDARSE LAS ACTIVIDADES.

        return convertirIntento(intento);

    }

    // ==========================================
    // CONSULTAR HISTORIAL DE MODULO
    // ==========================================

    @Transactional(readOnly = true)
    public List<ResumenIntento> consultarHistorial(
            String correo,
            Long idCurso,
            Long idModulo) {

        Inscripcion inscripcion =
            obtenerInscripcion(
                correo,
                idCurso,
                false
            );

        Evaluacion evaluacion =
            obtenerEvaluacion(
                idCurso,
                idModulo
            );

        return obtenerIntentos(
                evaluacion,
                inscripcion
            )
            .stream()
            .map(this::convertirIntento)
            .toList();

    }

    // ==========================================
    // CONSULTAR HISTORIAL DEL EXAMEN FINAL
    // ==========================================

    @Transactional(readOnly = true)
    public List<ResumenIntento>
            consultarHistorialExamenFinal(
                String correo,
                Long idCurso) {

        Inscripcion inscripcion =
            obtenerInscripcion(
                correo,
                idCurso,
                false
            );

        Evaluacion evaluacion =
            obtenerExamenFinal(idCurso);

        return obtenerIntentos(
                evaluacion,
                inscripcion
            )
            .stream()
            .map(this::convertirIntento)
            .toList();

    }

    // ==========================================
    // CONSULTAR RESULTADO DE MODULO
    // ==========================================

    @Transactional(readOnly = true)
    public ResumenIntento consultarResultado(
            String correo,
            Long idCurso,
            Long idModulo,
            Long idIntento) {

        Inscripcion inscripcion =
            obtenerInscripcion(
                correo,
                idCurso,
                false
            );

        Evaluacion evaluacion =
            obtenerEvaluacion(
                idCurso,
                idModulo
            );

        return convertirIntento(
            obtenerIntento(
                inscripcion,
                evaluacion,
                idIntento
            )
        );

    }

    // ==========================================
    // CONSULTAR RESULTADO DEL EXAMEN FINAL
    // ==========================================

    @Transactional(readOnly = true)
    public ResumenIntento
            consultarResultadoExamenFinal(
                String correo,
                Long idCurso,
                Long idIntento) {

        Inscripcion inscripcion =
            obtenerInscripcion(
                correo,
                idCurso,
                false
            );

        Evaluacion evaluacion =
            obtenerExamenFinal(idCurso);

        return convertirIntento(
            obtenerIntento(
                inscripcion,
                evaluacion,
                idIntento
            )
        );

    }

    // ==========================================
    // CONTAR MODULOS COMPLETADOS
    // ==========================================

    private long contarModulosCompletados(
            Inscripcion inscripcion,
            Long idCurso) {

        Number resultado =
            (Number) entityManager
                .createNativeQuery("""
                    SELECT COUNT(DISTINCT pm.id_modulo)
                    FROM progreso_modulos pm
                    INNER JOIN modulos m
                        ON m.id_modulo = pm.id_modulo
                    WHERE pm.id_inscripcion = :idInscripcion
                      AND m.id_curso = :idCurso
                      AND pm.completado = 1
                    """)
                .setParameter(
                    "idInscripcion",
                    inscripcion.getIdInscripcion()
                )
                .setParameter(
                    "idCurso",
                    idCurso
                )
                .getSingleResult();

        return resultado.longValue();

    }

    // ==========================================
    // VERIFICAR LOS CINCO MODULOS
    // ==========================================

    private void verificarModulosCompletados(
            Inscripcion inscripcion,
            Long idCurso) {

        long totalModulos =
            moduloRepository.countByCurso_IdCurso(
                idCurso
            );

        long completados =
            contarModulosCompletados(
                inscripcion,
                idCurso
            );

        if (totalModulos
                != EvaluacionService.MODULOS_REQUERIDOS
                || completados != totalModulos) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Debes completar los cinco modulos antes de presentar el examen final."
            );

        }

    }

    // ==========================================
    // VALIDAR ESTRUCTURA DEL EXAMEN FINAL
    // ==========================================

    private void validarEstructuraExamenFinal(
            Evaluacion evaluacion,
            Long idCurso) {

        List<Modulo> modulos =
            moduloRepository
                .findByCurso_IdCursoOrderByOrdenAsc(
                    idCurso
                );

        List<Pregunta> preguntas =
            obtenerPreguntas(evaluacion);

        if (modulos.size()
                != EvaluacionService.MODULOS_REQUERIDOS
                || preguntas.size()
                != EvaluacionService.TOTAL_PREGUNTAS_FINAL) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El examen final no tiene una estructura valida."
            );

        }

        Map<Long, Integer> conteo =
            new HashMap<>();

        for (Modulo modulo : modulos) {

            conteo.put(
                modulo.getIdModulo(),
                0
            );

        }

        for (Pregunta pregunta : preguntas) {

            if (pregunta.getModulo() == null
                    || pregunta.getTipo()
                        != TipoPregunta.OPCION_MULTIPLE
                    || pregunta.getValor() == null
                    || pregunta.getValor().compareTo(
                        EvaluacionService.VALOR_PREGUNTA_FINAL
                    ) != 0) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El examen contiene preguntas no validas."
                );

            }

            Long idModulo =
                pregunta.getModulo().getIdModulo();

            if (!conteo.containsKey(idModulo)) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El examen contiene preguntas ajenas al curso."
                );

            }

            conteo.put(
                idModulo,
                conteo.get(idModulo) + 1
            );

            List<OpcionRespuesta> opciones =
                opcionRepository
                    .findByPregunta_IdPreguntaOrderByOrdenAsc(
                        pregunta.getIdPregunta()
                    );

            long correctas =
                opciones.stream()
                    .filter(opcion ->
                        Boolean.TRUE.equals(
                            opcion.getEsCorrecta()
                        )
                    )
                    .count();

            if (opciones.size() != 4
                    || correctas != 1) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El examen contiene opciones de respuesta no validas."
                );

            }

        }

        for (Integer cantidad : conteo.values()) {

            if (cantidad
                    != EvaluacionService.PREGUNTAS_POR_MODULO) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cada modulo debe contener exactamente seis preguntas."
                );

            }

        }

    }

    // ==========================================
    // OBTENER INSCRIPCION DEL ESTUDIANTE
    // ==========================================

    private Inscripcion obtenerInscripcion(
            String correo,
            Long idCurso,
            boolean bloquear) {

        validarIdentificador(idCurso);

        if (correo == null || correo.isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Debes iniciar sesion."
            );

        }

        Usuario estudiante;

        try {

            estudiante =
                compraService.obtenerEstudiante(
                    correo
                );

        } catch (IllegalArgumentException e) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Estudiante no autorizado."
            );

        }

        Inscripcion inscripcion =
            inscripcionRepository
                .findByUsuario_IdUsuarioAndCurso_IdCurso(
                    estudiante.getIdUsuario(),
                    idCurso
                )
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "No estas inscrito en este curso."
                    )
                );

        if (bloquear) {

            entityManager.refresh(
                inscripcion,
                LockModeType.PESSIMISTIC_WRITE
            );

        }

        if (inscripcion.getEstado()
                != EstadoInscripcion.ACTIVA
                && inscripcion.getEstado()
                != EstadoInscripcion.COMPLETADA) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Tu inscripcion no permite acceder a la evaluacion."
            );

        }

        return inscripcion;

    }

    // ==========================================
    // OBTENER EVALUACION DE MODULO
    // ==========================================

    private Evaluacion obtenerEvaluacion(
            Long idCurso,
            Long idModulo) {

        validarIdentificador(idCurso);

        validarIdentificador(idModulo);

        Evaluacion evaluacion =
            evaluacionRepository
                .findByModulo_IdModulo(idModulo)
                .filter(elemento ->
                    elemento.getTipoEvaluacion()
                        == TipoEvaluacion.MODULO
                )
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe una evaluacion para este modulo."
                    )
                );

        if (evaluacion.getModulo() == null
                || !Objects.equals(
                    evaluacion.getModulo()
                        .getCurso()
                        .getIdCurso(),
                    idCurso
                )) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "La evaluacion no pertenece al curso."
            );

        }

        return evaluacion;

    }

    // ==========================================
    // OBTENER EXAMEN FINAL
    // ==========================================

    private Evaluacion obtenerExamenFinal(
            Long idCurso) {

        validarIdentificador(idCurso);

        return evaluacionRepository
            .buscarExamenFinal(idCurso)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "El curso aun no tiene un examen final."
                )
            );

    }

    // ==========================================
    // OBTENER INTENTOS DEL ESTUDIANTE
    // ==========================================

    private List<IntentoEvaluacion> obtenerIntentos(
            Evaluacion evaluacion,
            Inscripcion inscripcion) {

        return intentoRepository
            .findByEvaluacion_IdEvaluacionAndInscripcion_IdInscripcionOrderByNumeroIntentoDesc(
                evaluacion.getIdEvaluacion(),
                inscripcion.getIdInscripcion()
            );

    }

    // ==========================================
    // OBTENER INTENTO ESPECIFICO
    // ==========================================

    private IntentoEvaluacion obtenerIntento(
            Inscripcion inscripcion,
            Evaluacion evaluacion,
            Long idIntento) {

        validarIdentificador(idIntento);

        IntentoEvaluacion intento =
            intentoRepository
                .findByIdIntentoAndInscripcion_IdInscripcion(
                    idIntento,
                    inscripcion.getIdInscripcion()
                )
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro el intento."
                    )
                );

        if (!Objects.equals(
                intento.getEvaluacion().getIdEvaluacion(),
                evaluacion.getIdEvaluacion()
            )) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "El intento no pertenece a la evaluacion."
            );

        }

        return intento;

    }

    // ==========================================
    // OBTENER PREGUNTAS
    // ==========================================

    private List<Pregunta> obtenerPreguntas(
            Evaluacion evaluacion) {

        return preguntaRepository
            .findByEvaluacion_IdEvaluacionOrderByOrdenAsc(
                evaluacion.getIdEvaluacion()
            );

    }

    // ==========================================
    // VERIFICAR PUBLICACION
    // ==========================================

    private void verificarPublicacion(
            Evaluacion evaluacion) {

        if (evaluacion.getEstado()
                != EstadoEvaluacion.PUBLICADA) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "La evaluacion no esta disponible."
            );

        }

    }

    // ==========================================
    // VERIFICAR INTENTO ACTIVO
    // ==========================================

    private void verificarIntentoActivo(
            IntentoEvaluacion intento) {

        if (intento.getEstado()
                != EstadoIntento.EN_PROGRESO) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El intento ya no esta en progreso."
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
    // CONVERTIR INTENTO A RESPUESTA SEGURA
    // ==========================================

    private ResumenIntento convertirIntento(
            IntentoEvaluacion intento) {

        return new ResumenIntento(
            intento.getIdIntento(),
            intento.getNumeroIntento(),
            INTENTOS_MAXIMOS,
            intento.getCalificacion(),
            intento.getCalificacionMinima(),
            intento.getEstado(),
            intento.getAprobado(),
            intento.getFechaInicio(),
            intento.getFechaFinalizacion()
        );

    }

    // ==========================================
    // DATOS SEGUROS PARA EL ESTUDIANTE
    // ==========================================

    public record OpcionEstudiante(

        Long idOpcion,

        String texto,

        Integer orden

    ) {}

    public record PreguntaEstudiante(

        Long idPregunta,

        String enunciado,

        Integer orden,

        BigDecimal valor,

        List<OpcionEstudiante> opciones

    ) {}

    public record ResumenIntento(

        Long idIntento,

        Integer numeroIntento,

        Integer intentosMaximos,

        BigDecimal calificacion,

        BigDecimal calificacionMinima,

        EstadoIntento estado,

        Boolean aprobado,

        LocalDateTime fechaInicio,

        LocalDateTime fechaFinalizacion

    ) {}

    public record DisponibilidadExamenFinal(

        Long idCurso,

        Long idEvaluacion,

        long totalModulos,

        long modulosCompletados,

        boolean modulosTerminados,

        boolean publicado,

        boolean disponible,

        boolean aprobado,

        boolean intentoEnProgreso,

        int totalPreguntas,

        int intentosMaximos,

        int intentosUtilizados,

        int intentosRestantes,

        BigDecimal calificacionMinima,

        String mensaje

    ) {}

}