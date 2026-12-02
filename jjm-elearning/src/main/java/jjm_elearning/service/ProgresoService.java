package jjm_elearning.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import jjm_elearning.model.Curso;
import jjm_elearning.model.Usuario;
import jjm_elearning.model.Modulo;
import jjm_elearning.model.Inscripcion;
import jjm_elearning.model.EstadoInscripcion;
import jjm_elearning.model.ProgresoModulo;

import jjm_elearning.repository.InscripcionRepository;
import jjm_elearning.repository.ModuloRepository;
import jjm_elearning.repository.UnidadRepository;
import jjm_elearning.repository.ProgresoModuloRepository;

@Service
public class ProgresoService {

    private final CompraService compraService;

    private final InscripcionRepository inscripcionRepository;

    private final ModuloRepository moduloRepository;

    private final UnidadRepository unidadRepository;

    private final ProgresoModuloRepository progresoModuloRepository;

    private final EntityManager entityManager;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public ProgresoService(
            CompraService compraService,
            InscripcionRepository inscripcionRepository,
            ModuloRepository moduloRepository,
            UnidadRepository unidadRepository,
            ProgresoModuloRepository progresoModuloRepository,
            EntityManager entityManager) {

        this.compraService = compraService;

        this.inscripcionRepository =
            inscripcionRepository;

        this.moduloRepository =
            moduloRepository;

        this.unidadRepository =
            unidadRepository;

        this.progresoModuloRepository =
            progresoModuloRepository;

        this.entityManager =
            entityManager;

    }

    // ==========================================
    // VALIDAR IDENTIFICADORES
    // ==========================================

    private void validarIdentificador(
            Long identificador,
            String nombre) {

        if (identificador == null ||
            identificador <= 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                nombre + " no válido."
            );

        }

    }

    // ==========================================
    // OBTENER ESTUDIANTE AUTORIZADO
    // ==========================================

    private Usuario obtenerEstudiante(
            String correo) {

        if (correo == null ||
            correo.isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Debes iniciar sesión."
            );

        }

        try {

            return compraService
                .obtenerEstudiante(correo);

        } catch (IllegalArgumentException ex) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "No tienes permisos de estudiante."
            );

        }

    }

    // ==========================================
    // VERIFICAR ESTADO DE LA INSCRIPCION
    // ==========================================

    private void verificarEstadoInscripcion(
            Inscripcion inscripcion) {

        EstadoInscripcion estado =
            inscripcion.getEstado();

        if (estado != EstadoInscripcion.ACTIVA &&
            estado != EstadoInscripcion.COMPLETADA) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "No tienes una inscripción válida."
            );

        }

    }

    // ==========================================
    // OBTENER INSCRIPCION AUTORIZADA
    // ==========================================

    private Inscripcion obtenerInscripcion(
            String correo,
            Long idCurso) {

        validarIdentificador(
            idCurso,
            "Curso"
        );

        Usuario estudiante =
            obtenerEstudiante(correo);

        Inscripcion inscripcion =
            inscripcionRepository
                .findByUsuario_IdUsuarioAndCurso_IdCurso(
                    estudiante.getIdUsuario(),
                    idCurso
                )
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "No tienes acceso a este curso."
                    )
                );

        verificarEstadoInscripcion(inscripcion);

        Curso curso = inscripcion.getCurso();

        if (!Boolean.TRUE.equals(curso.getActivo())) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "El curso no está disponible."
            );

        }

        return inscripcion;

    }

    // ==========================================
    // OBTENER MODULO DEL CURSO
    // ==========================================

    private Modulo obtenerModulo(
            Long idCurso,
            Long idModulo) {

        validarIdentificador(
            idCurso,
            "Curso"
        );

        validarIdentificador(
            idModulo,
            "Módulo"
        );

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
    // MARCAR MODULO COMO COMPLETADO
    // ==========================================

    @Transactional
    public ResumenProgreso marcarModuloCompletado(
            String correo,
            Long idCurso,
            Long idModulo) {

        validarIdentificador(
            idModulo,
            "Módulo"
        );

        Inscripcion inscripcion =
            obtenerInscripcion(
                correo,
                idCurso
            );

        // Bloquear la inscripción durante
        // el registro del progreso.

        entityManager.refresh(
            inscripcion,
            LockModeType.PESSIMISTIC_WRITE
        );

        verificarEstadoInscripcion(inscripcion);

        if (!Boolean.TRUE.equals(
                inscripcion.getCurso().getActivo())) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "El curso no está disponible."
            );

        }

        Modulo modulo =
            obtenerModulo(
                idCurso,
                idModulo
            );

        Long idInscripcion =
            inscripcion.getIdInscripcion();

        ProgresoModulo progreso =
            progresoModuloRepository
                .findByInscripcion_IdInscripcionAndModulo_IdModulo(
                    idInscripcion,
                    idModulo
                )
                .orElseGet(() ->
                    new ProgresoModulo(
                        inscripcion,
                        modulo
                    )
                );

        // Si ya fue completado, conservar
        // el registro y la fecha original.

        if (Boolean.TRUE.equals(
                progreso.getCompletado())) {

            return construirResumen(
                inscripcion,
                idCurso
            );

        }

        // No modificar inscripciones que
        // ya fueron finalizadas académicamente.

        if (inscripcion.getEstado() !=
                EstadoInscripcion.ACTIVA) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La inscripción ya está completada."
            );

        }

        // Impedir que se complete un módulo
        // sin lecciones publicadas.

        long totalLecciones =
            unidadRepository
                .countByModulo_IdModulo(
                    idModulo
                );

        if (totalLecciones == 0) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El módulo todavía no tiene lecciones."
            );

        }

        // Registrar la finalización.

        progreso.marcarCompletado();

        try {

            progresoModuloRepository
                .saveAndFlush(progreso);

        } catch (DataIntegrityViolationException ex) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se pudo registrar el progreso. "
                + "Actualiza la página e inténtalo nuevamente.",
                ex
            );

        }

        return construirResumen(
            inscripcion,
            idCurso
        );

    }

    // ==========================================
    // CONSULTAR PROGRESO GENERAL DEL CURSO
    // ==========================================

    @Transactional(readOnly = true)
    public ResumenProgreso obtenerProgresoCurso(
            String correo,
            Long idCurso) {

        Inscripcion inscripcion =
            obtenerInscripcion(
                correo,
                idCurso
            );

        return construirResumen(
            inscripcion,
            idCurso
        );

    }

    // ==========================================
    // CONSULTAR SI UN MODULO ESTA COMPLETADO
    // ==========================================

    @Transactional(readOnly = true)
    public boolean moduloCompletado(
            String correo,
            Long idCurso,
            Long idModulo) {

        Inscripcion inscripcion =
            obtenerInscripcion(
                correo,
                idCurso
            );

        obtenerModulo(
            idCurso,
            idModulo
        );

        return progresoModuloRepository
            .existsByInscripcion_IdInscripcionAndModulo_IdModuloAndCompletadoTrue(
                inscripcion.getIdInscripcion(),
                idModulo
            );

    }

    // ==========================================
    // CONSULTAR FECHA DE FINALIZACION
    // ==========================================

    @Transactional(readOnly = true)
    public LocalDateTime obtenerFechaFinalizacion(
            String correo,
            Long idCurso,
            Long idModulo) {

        Inscripcion inscripcion =
            obtenerInscripcion(
                correo,
                idCurso
            );

        obtenerModulo(
            idCurso,
            idModulo
        );

        return progresoModuloRepository
            .findByInscripcion_IdInscripcionAndModulo_IdModulo(
                inscripcion.getIdInscripcion(),
                idModulo
            )
            .filter(progreso ->
                Boolean.TRUE.equals(
                    progreso.getCompletado()
                )
            )
            .map(ProgresoModulo::getFechaFinalizacion)
            .orElse(null);

    }

    // ==========================================
    // OBTENER IDENTIFICADORES COMPLETADOS
    // ==========================================

    @Transactional(readOnly = true)
    public Set<Long> obtenerModulosCompletados(
            String correo,
            Long idCurso) {

        Inscripcion inscripcion =
            obtenerInscripcion(
                correo,
                idCurso
            );

        return consultarModulosCompletados(
            inscripcion.getIdInscripcion(),
            idCurso
        );

    }

    // ==========================================
    // CONSULTA INTERNA DE MODULOS COMPLETADOS
    // ==========================================

    private Set<Long> consultarModulosCompletados(
            Long idInscripcion,
            Long idCurso) {

        List<ProgresoModulo> registros =
            progresoModuloRepository
                .findByInscripcion_IdInscripcionAndModulo_Curso_IdCursoAndCompletadoTrue(
                    idInscripcion,
                    idCurso
                );

        return registros.stream()

            .map(progreso ->
                progreso.getModulo().getIdModulo()
            )

            .collect(
                Collectors.toUnmodifiableSet()
            );

    }

    // ==========================================
    // CONSTRUIR RESUMEN DEL PROGRESO
    // ==========================================

    private ResumenProgreso construirResumen(
            Inscripcion inscripcion,
            Long idCurso) {

        Long idInscripcion =
            inscripcion.getIdInscripcion();

        long totalModulos =
            moduloRepository
                .countByCurso_IdCurso(
                    idCurso
                );

        Set<Long> modulosCompletados =
            consultarModulosCompletados(
                idInscripcion,
                idCurso
            );

        long totalCompletados =
            modulosCompletados.size();

        long totalPendientes =
            Math.max(
                0,
                totalModulos - totalCompletados
            );

        int porcentaje = 0;

        if (totalModulos > 0) {

            porcentaje = (int) Math.round(
                totalCompletados * 100.0
                / totalModulos
            );

        }

        porcentaje = Math.max(
            0,
            Math.min(100, porcentaje)
        );

        boolean todosCompletados =
            totalModulos > 0 &&
            totalCompletados == totalModulos;

        return new ResumenProgreso(
            idInscripcion,
            idCurso,
            totalModulos,
            totalCompletados,
            totalPendientes,
            porcentaje,
            todosCompletados,
            modulosCompletados
        );

    }

    // ==========================================
    // MODELO DEL RESUMEN DE PROGRESO
    // ==========================================

    public record ResumenProgreso(

        Long idInscripcion,

        Long idCurso,

        long totalModulos,

        long totalCompletados,

        long totalPendientes,

        int porcentaje,

        boolean todosCompletados,

        Set<Long> modulosCompletados

    ) {

    }

}