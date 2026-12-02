package jjm_elearning.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jjm_elearning.model.Pregunta;

@Repository
public interface PreguntaRepository
        extends JpaRepository<Pregunta, Long> {

    // ==========================================
    // CONSULTAR PREGUNTAS ORDENADAS
    // ==========================================

    List<Pregunta>
        findByEvaluacion_IdEvaluacionOrderByOrdenAsc(
            Long idEvaluacion
        );

    // ==========================================
    // CONSULTAR UNA PREGUNTA ESPECIFICA
    // ==========================================

    Optional<Pregunta>
        findByIdPreguntaAndEvaluacion_IdEvaluacion(
            Long idPregunta,
            Long idEvaluacion
        );

    // ==========================================
    // CONTAR PREGUNTAS DE UNA EVALUACION
    // ==========================================

    long countByEvaluacion_IdEvaluacion(
        Long idEvaluacion
    );

    // ==========================================
    // VERIFICAR SI EL ORDEN ESTA OCUPADO
    // ==========================================

    boolean existsByEvaluacion_IdEvaluacionAndOrden(
        Long idEvaluacion,
        Integer orden
    );

    // ==========================================
    // CONSULTAR LA ULTIMA PREGUNTA
    // ==========================================

    Optional<Pregunta>
        findFirstByEvaluacion_IdEvaluacionOrderByOrdenDesc(
            Long idEvaluacion
        );

    // ==========================================
    // VERIFICAR ORDEN AL EDITAR UNA PREGUNTA
    // ==========================================

    boolean
        existsByEvaluacion_IdEvaluacionAndOrdenAndIdPreguntaNot(
            Long idEvaluacion,
            Integer orden,
            Long idPregunta
        );

    // ==========================================
    // CONSULTAR PREGUNTAS POR MODULO
    // ==========================================

    List<Pregunta>
        findByModulo_IdModuloOrderByOrdenAsc(
            Long idModulo
        );

    // ==========================================
    // CONSULTAR PREGUNTAS DE UNA EVALUACION
    // Y DE UN MODULO ESPECIFICO
    // ==========================================

    List<Pregunta>
        findByEvaluacion_IdEvaluacionAndModulo_IdModuloOrderByOrdenAsc(
            Long idEvaluacion,
            Long idModulo
        );

    // ==========================================
    // CONTAR PREGUNTAS POR EVALUACION Y MODULO
    // ==========================================

    long countByEvaluacion_IdEvaluacionAndModulo_IdModulo(
        Long idEvaluacion,
        Long idModulo
    );

    // ==========================================
    // CONTAR PREGUNTAS DE UN MODULO
    // ==========================================

    long countByModulo_IdModulo(
        Long idModulo
    );

    // ==========================================
    // CONSULTAR PREGUNTA POR EVALUACION
    // Y MODULO DE ORIGEN
    // ==========================================

    Optional<Pregunta>
        findByIdPreguntaAndEvaluacion_IdEvaluacionAndModulo_IdModulo(
            Long idPregunta,
            Long idEvaluacion,
            Long idModulo
        );

    // ==========================================
    // VERIFICAR SI EXISTEN PREGUNTAS
    // DE UN MODULO EN UNA EVALUACION
    // ==========================================

    boolean existsByEvaluacion_IdEvaluacionAndModulo_IdModulo(
        Long idEvaluacion,
        Long idModulo
    );

    // ==========================================
    // CONSULTAR PREGUNTAS DEL EXAMEN
    // ORDENADAS POR MODULO Y ORDEN
    // ==========================================

    List<Pregunta>
        findByEvaluacion_IdEvaluacionOrderByModulo_OrdenAscOrdenAsc(
            Long idEvaluacion
        );

    // ==========================================
    // CONTAR PREGUNTAS DE UN MODULO
    // EXCLUYENDO UNA PREGUNTA ESPECIFICA
    // ==========================================

    long
        countByEvaluacion_IdEvaluacionAndModulo_IdModuloAndIdPreguntaNot(
            Long idEvaluacion,
            Long idModulo,
            Long idPregunta
        );

}