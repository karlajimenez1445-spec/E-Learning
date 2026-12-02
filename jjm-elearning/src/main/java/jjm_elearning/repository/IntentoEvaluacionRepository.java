package jjm_elearning.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jjm_elearning.model.IntentoEvaluacion;

@Repository
public interface IntentoEvaluacionRepository
        extends JpaRepository<IntentoEvaluacion, Long> {

    // CONSULTAR INTENTOS DEL ESTUDIANTE
    List<IntentoEvaluacion>
        findByEvaluacion_IdEvaluacionAndInscripcion_IdInscripcionOrderByNumeroIntentoDesc(
            Long idEvaluacion,
            Long idInscripcion
        );

    // CONTAR INTENTOS REALIZADOS
    long countByEvaluacion_IdEvaluacionAndInscripcion_IdInscripcion(
        Long idEvaluacion,
        Long idInscripcion
    );

    // CONSULTAR EL ULTIMO INTENTO
    Optional<IntentoEvaluacion>
        findFirstByEvaluacion_IdEvaluacionAndInscripcion_IdInscripcionOrderByNumeroIntentoDesc(
            Long idEvaluacion,
            Long idInscripcion
        );

    // CONSULTAR UN INTENTO ESPECIFICO
    Optional<IntentoEvaluacion>
        findByIdIntentoAndInscripcion_IdInscripcion(
            Long idIntento,
            Long idInscripcion
        );

    // VERIFICAR SI LA EVALUACION FUE APROBADA
    boolean existsByEvaluacion_IdEvaluacionAndInscripcion_IdInscripcionAndAprobadoTrue(
        Long idEvaluacion,
        Long idInscripcion
    );

    // CONSULTAR HISTORIAL ACADEMICO
    List<IntentoEvaluacion>
        findByInscripcion_IdInscripcionOrderByFechaInicioDesc(
            Long idInscripcion
        );

    // CONSULTAR INTENTOS DE UNA EVALUACION
    List<IntentoEvaluacion>
        findByEvaluacion_IdEvaluacionOrderByFechaInicioDesc(
            Long idEvaluacion
        );

}