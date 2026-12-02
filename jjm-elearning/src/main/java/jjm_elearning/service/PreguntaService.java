package jjm_elearning.service;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import jjm_elearning.model.EstadoEvaluacion;
import jjm_elearning.model.Evaluacion;
import jjm_elearning.model.Modulo;
import jjm_elearning.model.OpcionRespuesta;
import jjm_elearning.model.Pregunta;
import jjm_elearning.model.TipoEvaluacion;
import jjm_elearning.model.TipoPregunta;

import jjm_elearning.repository.EvaluacionRepository;
import jjm_elearning.repository.ModuloRepository;
import jjm_elearning.repository.OpcionRespuestaRepository;
import jjm_elearning.repository.PreguntaRepository;

@Service
public class PreguntaService {

    private final EvaluacionRepository evaluacionRepository;

    private final PreguntaRepository preguntaRepository;

    private final OpcionRespuestaRepository opcionRespuestaRepository;

    private final ModuloRepository moduloRepository;

    private final CursoInstructorService cursoInstructorService;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public PreguntaService(
            EvaluacionRepository evaluacionRepository,
            PreguntaRepository preguntaRepository,
            OpcionRespuestaRepository opcionRespuestaRepository,
            ModuloRepository moduloRepository,
            CursoInstructorService cursoInstructorService) {

        this.evaluacionRepository = evaluacionRepository;
        this.preguntaRepository = preguntaRepository;
        this.opcionRespuestaRepository = opcionRespuestaRepository;
        this.moduloRepository = moduloRepository;
        this.cursoInstructorService = cursoInstructorService;

    }

    // ==========================================
    // CREAR PREGUNTA DE EVALUACION DE MODULO
    // ==========================================

    @Transactional
    public Pregunta crearPregunta(
            String correo,
            Long idCurso,
            Long idModulo,
            String enunciado,
            BigDecimal valor,
            Integer orden,
            List<String> opciones,
            Integer opcionCorrecta) {

        Evaluacion evaluacion =
            obtenerEvaluacionParaGestion(
                correo,
                idCurso,
                idModulo
            );

        Modulo modulo =
            obtenerModulo(idCurso, idModulo);

        return registrarPregunta(
            evaluacion,
            modulo,
            enunciado,
            valor,
            orden,
            opciones,
            opcionCorrecta
        );

    }

    // ==========================================
    // CONSULTAR PREGUNTAS DE EVALUACION DE MODULO
    // ==========================================

    @Transactional(readOnly = true)
    public List<Pregunta> consultarPreguntas(
            String correo,
            Long idCurso,
            Long idModulo) {

        Evaluacion evaluacion =
            obtenerEvaluacionParaConsulta(
                correo,
                idCurso,
                idModulo
            );

        return preguntaRepository
            .findByEvaluacion_IdEvaluacionOrderByOrdenAsc(
                evaluacion.getIdEvaluacion()
            );

    }

    // ==========================================
    // CONSULTAR PREGUNTA ESPECIFICA
    // ==========================================

    @Transactional(readOnly = true)
    public Pregunta consultarPregunta(
            String correo,
            Long idCurso,
            Long idModulo,
            Long idPregunta) {

        validarIdentificador(idPregunta);

        Evaluacion evaluacion =
            obtenerEvaluacionParaConsulta(
                correo,
                idCurso,
                idModulo
            );

        return obtenerPregunta(
            evaluacion.getIdEvaluacion(),
            idPregunta
        );

    }

    // ==========================================
    // CONSULTAR OPCIONES DE RESPUESTA
    // ==========================================

    @Transactional(readOnly = true)
    public List<OpcionRespuesta> consultarOpciones(
            String correo,
            Long idCurso,
            Long idModulo,
            Long idPregunta) {

        Pregunta pregunta =
            consultarPregunta(
                correo,
                idCurso,
                idModulo,
                idPregunta
            );

        return obtenerOpciones(
            pregunta.getIdPregunta()
        );

    }

    // ==========================================
    // EDITAR PREGUNTA DE EVALUACION DE MODULO
    // ==========================================

    @Transactional
    public Pregunta editarPregunta(
            String correo,
            Long idCurso,
            Long idModulo,
            Long idPregunta,
            String enunciado,
            BigDecimal valor,
            Integer orden,
            List<String> opciones,
            Integer opcionCorrecta) {

        validarIdentificador(idPregunta);

        Evaluacion evaluacion =
            obtenerEvaluacionParaGestion(
                correo,
                idCurso,
                idModulo
            );

        Pregunta pregunta =
            obtenerPregunta(
                evaluacion.getIdEvaluacion(),
                idPregunta
            );

        return actualizarPregunta(
            evaluacion,
            pregunta,
            enunciado,
            valor,
            orden,
            opciones,
            opcionCorrecta
        );

    }

    // ==========================================
    // ELIMINAR PREGUNTA DE EVALUACION DE MODULO
    // ==========================================

    @Transactional
    public void eliminarPregunta(
            String correo,
            Long idCurso,
            Long idModulo,
            Long idPregunta) {

        validarIdentificador(idPregunta);

        Evaluacion evaluacion =
            obtenerEvaluacionParaGestion(
                correo,
                idCurso,
                idModulo
            );

        Pregunta pregunta =
            obtenerPregunta(
                evaluacion.getIdEvaluacion(),
                idPregunta
            );

        eliminarPreguntaRegistrada(pregunta);

    }

    // ==========================================
    // CREAR PREGUNTA DEL EXAMEN FINAL
    // ==========================================

    @Transactional
    public Pregunta crearPreguntaExamenFinal(
            String correo,
            Long idCurso,
            Long idModulo,
            String enunciado,
            Integer orden,
            List<String> opciones,
            Integer opcionCorrecta) {

        validarIdentificador(idModulo);

        Evaluacion evaluacion =
            obtenerExamenFinalParaGestion(
                correo,
                idCurso
            );

        Modulo modulo =
            obtenerModulo(
                idCurso,
                idModulo
            );

        validarOrdenExamenFinal(orden);

        verificarLimitePreguntas(
            evaluacion,
            modulo
        );

        return registrarPregunta(
            evaluacion,
            modulo,
            enunciado,
            EvaluacionService.VALOR_PREGUNTA_FINAL,
            orden,
            opciones,
            opcionCorrecta
        );

    }

    // ==========================================
    // CONSULTAR TODAS LAS PREGUNTAS
    // DEL EXAMEN FINAL
    // ==========================================

    @Transactional(readOnly = true)
    public List<Pregunta> consultarPreguntasExamenFinal(
            String correo,
            Long idCurso) {

        Evaluacion evaluacion =
            obtenerExamenFinalParaConsulta(
                correo,
                idCurso
            );

        return preguntaRepository
            .findByEvaluacion_IdEvaluacionOrderByModulo_OrdenAscOrdenAsc(
                evaluacion.getIdEvaluacion()
            );

    }

    // ==========================================
    // CONSULTAR PREGUNTAS DEL EXAMEN FINAL
    // POR MODULO
    // ==========================================

    @Transactional(readOnly = true)
    public List<Pregunta> consultarPreguntasExamenFinalPorModulo(
            String correo,
            Long idCurso,
            Long idModulo) {

        validarIdentificador(idModulo);

        Evaluacion evaluacion =
            obtenerExamenFinalParaConsulta(
                correo,
                idCurso
            );

        obtenerModulo(
            idCurso,
            idModulo
        );

        return preguntaRepository
            .findByEvaluacion_IdEvaluacionAndModulo_IdModuloOrderByOrdenAsc(
                evaluacion.getIdEvaluacion(),
                idModulo
            );

    }

    // ==========================================
    // CONSULTAR PREGUNTA DEL EXAMEN FINAL
    // ==========================================

    @Transactional(readOnly = true)
    public Pregunta consultarPreguntaExamenFinal(
            String correo,
            Long idCurso,
            Long idPregunta) {

        validarIdentificador(idPregunta);

        Evaluacion evaluacion =
            obtenerExamenFinalParaConsulta(
                correo,
                idCurso
            );

        return obtenerPregunta(
            evaluacion.getIdEvaluacion(),
            idPregunta
        );

    }

    // ==========================================
    // CONSULTAR OPCIONES DEL EXAMEN FINAL
    // ==========================================

    @Transactional(readOnly = true)
    public List<OpcionRespuesta> consultarOpcionesExamenFinal(
            String correo,
            Long idCurso,
            Long idPregunta) {

        Pregunta pregunta =
            consultarPreguntaExamenFinal(
                correo,
                idCurso,
                idPregunta
            );

        return obtenerOpciones(
            pregunta.getIdPregunta()
        );

    }

    // ==========================================
    // EDITAR PREGUNTA DEL EXAMEN FINAL
    // ==========================================

    @Transactional
    public Pregunta editarPreguntaExamenFinal(
            String correo,
            Long idCurso,
            Long idModulo,
            Long idPregunta,
            String enunciado,
            Integer orden,
            List<String> opciones,
            Integer opcionCorrecta) {

        validarIdentificador(idModulo);
        validarIdentificador(idPregunta);

        Evaluacion evaluacion =
            obtenerExamenFinalParaGestion(
                correo,
                idCurso
            );

        Modulo modulo =
            obtenerModulo(
                idCurso,
                idModulo
            );

        Pregunta pregunta =
            obtenerPregunta(
                evaluacion.getIdEvaluacion(),
                idPregunta
            );

        validarOrdenExamenFinal(orden);

        long totalModulo =
            preguntaRepository
                .countByEvaluacion_IdEvaluacionAndModulo_IdModuloAndIdPreguntaNot(
                    evaluacion.getIdEvaluacion(),
                    idModulo,
                    idPregunta
                );

        if (totalModulo
                >= EvaluacionService.PREGUNTAS_POR_MODULO) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El modulo seleccionado ya tiene seis preguntas."
            );

        }

        pregunta.setModulo(modulo);

        return actualizarPregunta(
            evaluacion,
            pregunta,
            enunciado,
            EvaluacionService.VALOR_PREGUNTA_FINAL,
            orden,
            opciones,
            opcionCorrecta
        );

    }

    // ==========================================
    // ELIMINAR PREGUNTA DEL EXAMEN FINAL
    // ==========================================

    @Transactional
    public void eliminarPreguntaExamenFinal(
            String correo,
            Long idCurso,
            Long idPregunta) {

        validarIdentificador(idPregunta);

        Evaluacion evaluacion =
            obtenerExamenFinalParaGestion(
                correo,
                idCurso
            );

        Pregunta pregunta =
            obtenerPregunta(
                evaluacion.getIdEvaluacion(),
                idPregunta
            );

        eliminarPreguntaRegistrada(pregunta);

    }

    // ==========================================
    // CONTAR PREGUNTAS DEL EXAMEN FINAL
    // ==========================================

    @Transactional(readOnly = true)
    public long contarPreguntasExamenFinal(
            String correo,
            Long idCurso) {

        Evaluacion evaluacion =
            obtenerExamenFinalParaConsulta(
                correo,
                idCurso
            );

        return preguntaRepository
            .countByEvaluacion_IdEvaluacion(
                evaluacion.getIdEvaluacion()
            );

    }

    // ==========================================
    // CONTAR PREGUNTAS POR MODULO
    // ==========================================

    @Transactional(readOnly = true)
    public long contarPreguntasExamenFinalPorModulo(
            String correo,
            Long idCurso,
            Long idModulo) {

        validarIdentificador(idModulo);

        Evaluacion evaluacion =
            obtenerExamenFinalParaConsulta(
                correo,
                idCurso
            );

        obtenerModulo(
            idCurso,
            idModulo
        );

        return preguntaRepository
            .countByEvaluacion_IdEvaluacionAndModulo_IdModulo(
                evaluacion.getIdEvaluacion(),
                idModulo
            );

    }

    // ==========================================
    // REGISTRAR PREGUNTA
    // ==========================================

    private Pregunta registrarPregunta(
            Evaluacion evaluacion,
            Modulo modulo,
            String enunciado,
            BigDecimal valor,
            Integer orden,
            List<String> opciones,
            Integer opcionCorrecta) {

        validarPregunta(
            enunciado,
            valor,
            orden,
            opciones,
            opcionCorrecta
        );

        if (preguntaRepository
                .existsByEvaluacion_IdEvaluacionAndOrden(
                    evaluacion.getIdEvaluacion(),
                    orden
                )) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe una pregunta con ese orden."
            );

        }

        Pregunta pregunta =
            new Pregunta();

        pregunta.setEvaluacion(evaluacion);

        pregunta.setModulo(modulo);

        pregunta.setEnunciado(
            enunciado.trim()
        );

        pregunta.setTipo(
            TipoPregunta.OPCION_MULTIPLE
        );

        pregunta.setValor(valor);

        pregunta.setOrden(orden);

        pregunta =
            preguntaRepository.saveAndFlush(
                pregunta
            );

        guardarOpciones(
            pregunta,
            opciones,
            opcionCorrecta
        );

        return pregunta;

    }

    // ==========================================
    // ACTUALIZAR PREGUNTA REGISTRADA
    // ==========================================

    private Pregunta actualizarPregunta(
            Evaluacion evaluacion,
            Pregunta pregunta,
            String enunciado,
            BigDecimal valor,
            Integer orden,
            List<String> opciones,
            Integer opcionCorrecta) {

        validarPregunta(
            enunciado,
            valor,
            orden,
            opciones,
            opcionCorrecta
        );

        if (preguntaRepository
                .existsByEvaluacion_IdEvaluacionAndOrdenAndIdPreguntaNot(
                    evaluacion.getIdEvaluacion(),
                    orden,
                    pregunta.getIdPregunta()
                )) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El orden pertenece a otra pregunta."
            );

        }

        List<OpcionRespuesta> opcionesActuales =
            obtenerOpciones(
                pregunta.getIdPregunta()
            );

        if (opcionesActuales.size() != 4) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La pregunta no tiene cuatro opciones registradas."
            );

        }

        for (int i = 0; i < 4; i++) {

            OpcionRespuesta opcion =
                opcionesActuales.get(i);

            if (opcion.getOrden() == null
                    || opcion.getOrden() != i + 1) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El orden de las opciones no es valido."
                );

            }

        }

        pregunta.setEnunciado(
            enunciado.trim()
        );

        pregunta.setTipo(
            TipoPregunta.OPCION_MULTIPLE
        );

        pregunta.setValor(valor);

        pregunta.setOrden(orden);

        preguntaRepository.saveAndFlush(
            pregunta
        );

        for (int i = 0; i < 4; i++) {

            OpcionRespuesta opcion =
                opcionesActuales.get(i);

            opcion.setTexto(
                opciones.get(i).trim()
            );

            opcion.setEsCorrecta(
                opcionCorrecta == i + 1
            );

        }

        opcionRespuestaRepository.saveAllAndFlush(
            opcionesActuales
        );

        return pregunta;

    }

    // ==========================================
    // ELIMINAR PREGUNTA REGISTRADA
    // ==========================================

    private void eliminarPreguntaRegistrada(
            Pregunta pregunta) {

        List<OpcionRespuesta> opciones =
            obtenerOpciones(
                pregunta.getIdPregunta()
            );

        opcionRespuestaRepository.deleteAll(
            opciones
        );

        opcionRespuestaRepository.flush();

        preguntaRepository.delete(
            pregunta
        );

        preguntaRepository.flush();

    }

    // ==========================================
    // VERIFICAR LIMITE DE PREGUNTAS
    // ==========================================

    private void verificarLimitePreguntas(
            Evaluacion evaluacion,
            Modulo modulo) {

        long totalPreguntas =
            preguntaRepository
                .countByEvaluacion_IdEvaluacion(
                    evaluacion.getIdEvaluacion()
                );

        if (totalPreguntas
                >= EvaluacionService.TOTAL_PREGUNTAS_FINAL) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El examen final ya contiene 30 preguntas."
            );

        }

        long totalModulo =
            preguntaRepository
                .countByEvaluacion_IdEvaluacionAndModulo_IdModulo(
                    evaluacion.getIdEvaluacion(),
                    modulo.getIdModulo()
                );

        if (totalModulo
                >= EvaluacionService.PREGUNTAS_POR_MODULO) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El modulo ya contiene seis preguntas."
            );

        }

    }

    // ==========================================
    // VALIDAR ORDEN DEL EXAMEN FINAL
    // ==========================================

    private void validarOrdenExamenFinal(
            Integer orden) {

        if (orden == null
                || orden < 1
                || orden > EvaluacionService.TOTAL_PREGUNTAS_FINAL) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El orden de la pregunta debe estar entre 1 y 30."
            );

        }

    }

    // ==========================================
    // GUARDAR LAS CUATRO OPCIONES
    // ==========================================

    private void guardarOpciones(
            Pregunta pregunta,
            List<String> opciones,
            Integer opcionCorrecta) {

        for (int i = 0; i < 4; i++) {

            OpcionRespuesta opcion =
                new OpcionRespuesta();

            opcion.setPregunta(pregunta);

            opcion.setTexto(
                opciones.get(i).trim()
            );

            opcion.setOrden(i + 1);

            opcion.setEsCorrecta(
                opcionCorrecta == i + 1
            );

            opcionRespuestaRepository.save(
                opcion
            );

        }

        opcionRespuestaRepository.flush();

    }

    // ==========================================
    // OBTENER OPCIONES
    // ==========================================

    private List<OpcionRespuesta> obtenerOpciones(
            Long idPregunta) {

        return opcionRespuestaRepository
            .findByPregunta_IdPreguntaOrderByOrdenAsc(
                idPregunta
            );

    }

    // ==========================================
    // VALIDAR INFORMACION DE LA PREGUNTA
    // ==========================================

    private void validarPregunta(
            String enunciado,
            BigDecimal valor,
            Integer orden,
            List<String> opciones,
            Integer opcionCorrecta) {

        if (enunciado == null
                || enunciado.isBlank()
                || enunciado.trim().length() > 5000) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El enunciado debe contener entre 1 y 5000 caracteres."
            );

        }

        if (valor == null
                || valor.signum() <= 0
                || valor.compareTo(
                    new BigDecimal("100.00")
                ) > 0
                || valor.stripTrailingZeros().scale() > 2) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El valor debe ser mayor a cero y menor o igual a 100, con hasta dos decimales."
            );

        }

        if (orden == null || orden <= 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El orden debe ser mayor a cero."
            );

        }

        if (opciones == null
                || opciones.size() != 4) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La pregunta debe tener exactamente cuatro opciones."
            );

        }

        if (opcionCorrecta == null
                || opcionCorrecta < 1
                || opcionCorrecta > 4) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Selecciona una respuesta correcta entre las cuatro opciones."
            );

        }

        Set<String> textos =
            new HashSet<>();

        for (String opcion : opciones) {

            if (opcion == null
                    || opcion.isBlank()
                    || opcion.trim().length() > 2000) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cada opcion debe contener entre 1 y 2000 caracteres."
                );

            }

            String texto =
                opcion.trim()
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
    // OBTENER EVALUACION DE MODULO
    // PARA GESTION CON BLOQUEO
    // ==========================================

    private Evaluacion obtenerEvaluacionParaGestion(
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
            evaluacionRepository
                .buscarEvaluacionParaActualizar(
                    idModulo
                )
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "El modulo no tiene una evaluacion."
                    )
                );

        verificarBorrador(evaluacion);

        return evaluacion;

    }

    // ==========================================
    // OBTENER EVALUACION DE MODULO
    // PARA CONSULTA
    // ==========================================

    private Evaluacion obtenerEvaluacionParaConsulta(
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
    // OBTENER EXAMEN FINAL PARA GESTION
    // CON BLOQUEO DE ESCRITURA
    // ==========================================

    private Evaluacion obtenerExamenFinalParaGestion(
            String correo,
            Long idCurso) {

        validarIdentificador(idCurso);

        cursoInstructorService.verificarPermisoGestion(
            correo,
            idCurso
        );

        Evaluacion evaluacion =
            evaluacionRepository
                .buscarExamenFinalParaActualizar(
                    idCurso
                )
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "El curso no tiene un examen final."
                    )
                );

        verificarBorrador(evaluacion);

        return evaluacion;

    }

    // ==========================================
    // OBTENER EXAMEN FINAL PARA CONSULTA
    // ==========================================

    private Evaluacion obtenerExamenFinalParaConsulta(
            String correo,
            Long idCurso) {

        validarIdentificador(idCurso);

        cursoInstructorService.verificarPermisoConsulta(
            correo,
            idCurso
        );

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
    // VERIFICAR ESTADO BORRADOR
    // ==========================================

    private void verificarBorrador(
            Evaluacion evaluacion) {

        if (evaluacion.getEstado()
                != EstadoEvaluacion.BORRADOR) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Solo se pueden modificar preguntas de evaluaciones en borrador."
            );

        }

    }

    // ==========================================
    // OBTENER PREGUNTA
    // ==========================================

    private Pregunta obtenerPregunta(
            Long idEvaluacion,
            Long idPregunta) {

        return preguntaRepository
            .findByIdPreguntaAndEvaluacion_IdEvaluacion(
                idPregunta,
                idEvaluacion
            )
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "La pregunta no pertenece a la evaluacion."
                )
            );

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