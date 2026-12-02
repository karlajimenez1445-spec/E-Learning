package jjm_elearning.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jjm_elearning.model.Evaluacion;
import jjm_elearning.model.EstadoEvaluacion;
import jjm_elearning.model.TipoEvaluacion;

@Repository
public interface EvaluacionRepository
        extends JpaRepository<Evaluacion, Long> {

    // ==========================================
    // CONSULTAR EVALUACION POR MODULO
    // ==========================================

    Optional<Evaluacion> findByModulo_IdModulo(
        Long idModulo
    );

    // ==========================================
    // VERIFICAR SI EXISTE UNA EVALUACION
    // ==========================================

    boolean existsByModulo_IdModulo(
        Long idModulo
    );

    // ==========================================
    // BUSCAR EVALUACION CON BLOQUEO DE ESCRITURA
    // ==========================================

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT e
        FROM Evaluacion e
        WHERE e.modulo.idModulo = :idModulo
          AND e.tipoEvaluacion =
              jjm_elearning.model.TipoEvaluacion.MODULO
        """)
    Optional<Evaluacion> buscarEvaluacionParaActualizar(
        @Param("idModulo") Long idModulo
    );

    // ==========================================
    // CONSULTAR EVALUACIONES POR CURSO
    // ==========================================

    List<Evaluacion> findByCurso_IdCurso(
        Long idCurso
    );

    // ==========================================
    // CONSULTAR EVALUACIONES POR CURSO Y TIPO
    // ==========================================

    List<Evaluacion>
        findByCurso_IdCursoAndTipoEvaluacion(
            Long idCurso,
            TipoEvaluacion tipoEvaluacion
        );

    // ==========================================
    // CONSULTAR EVALUACIONES POR CURSO Y ESTADO
    // ==========================================

    List<Evaluacion>
        findByCurso_IdCursoAndEstado(
            Long idCurso,
            EstadoEvaluacion estado
        );

    // ==========================================
    // CONSULTAR EXAMEN FINAL DEL CURSO
    // ==========================================

    @Query("""
        SELECT e
        FROM Evaluacion e
        WHERE e.curso.idCurso = :idCurso
          AND e.tipoEvaluacion =
              jjm_elearning.model.TipoEvaluacion.FINAL
        """)
    Optional<Evaluacion> buscarExamenFinal(
        @Param("idCurso") Long idCurso
    );

    // ==========================================
    // VERIFICAR SI EXISTE UN EXAMEN FINAL
    // ==========================================

    boolean existsByCurso_IdCursoAndTipoEvaluacion(
        Long idCurso,
        TipoEvaluacion tipoEvaluacion
    );

    // ==========================================
    // CONSULTAR EXAMEN FINAL PUBLICADO
    // ==========================================

    @Query("""
        SELECT e
        FROM Evaluacion e
        WHERE e.curso.idCurso = :idCurso
          AND e.tipoEvaluacion =
              jjm_elearning.model.TipoEvaluacion.FINAL
          AND e.estado =
              jjm_elearning.model.EstadoEvaluacion.PUBLICADA
        """)
    Optional<Evaluacion> buscarExamenFinalPublicado(
        @Param("idCurso") Long idCurso
    );

    // ==========================================
    // BLOQUEAR EXAMEN FINAL PARA ACTUALIZACION
    // ==========================================

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT e
        FROM Evaluacion e
        WHERE e.curso.idCurso = :idCurso
          AND e.tipoEvaluacion =
              jjm_elearning.model.TipoEvaluacion.FINAL
        """)
    Optional<Evaluacion> buscarExamenFinalParaActualizar(
        @Param("idCurso") Long idCurso
    );

    // ==========================================
    // CONSULTAR EVALUACIONES DEL INSTRUCTOR
    // ==========================================

    List<Evaluacion>
        findByInstructor_IdUsuario(
            Long idInstructor
        );

    // ==========================================
    // CONSULTAR EVALUACIONES DEL INSTRUCTOR
    // DENTRO DE UN CURSO
    // ==========================================

    List<Evaluacion>
        findByInstructor_IdUsuarioAndCurso_IdCurso(
            Long idInstructor,
            Long idCurso
        );

    // ==========================================
    // CONTAR EVALUACIONES POR CURSO
    // ==========================================

    long countByCurso_IdCurso(
        Long idCurso
    );

    // ==========================================
    // CONTAR EVALUACIONES POR CURSO Y TIPO
    // ==========================================

    long countByCurso_IdCursoAndTipoEvaluacion(
        Long idCurso,
        TipoEvaluacion tipoEvaluacion
    );

}