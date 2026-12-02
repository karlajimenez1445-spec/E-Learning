package jjm_elearning.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jjm_elearning.model.ProgresoModulo;

@Repository
public interface ProgresoModuloRepository
        extends JpaRepository<ProgresoModulo, Long> {

    // ==========================================
    // OBTENER TODO EL PROGRESO DE UNA INSCRIPCION
    // ==========================================

    List<ProgresoModulo>
        findByInscripcion_IdInscripcion(
            Long idInscripcion
        );

    // ==========================================
    // OBTENER EL PROGRESO DE UN MODULO ESPECIFICO
    // ==========================================

    Optional<ProgresoModulo>
        findByInscripcion_IdInscripcionAndModulo_IdModulo(
            Long idInscripcion,
            Long idModulo
        );

    // ==========================================
    // VERIFICAR SI EXISTE UN REGISTRO DE PROGRESO
    // ==========================================

    boolean
        existsByInscripcion_IdInscripcionAndModulo_IdModulo(
            Long idInscripcion,
            Long idModulo
        );

    // ==========================================
    // VERIFICAR SI UN MODULO ESTA COMPLETADO
    // ==========================================

    boolean
        existsByInscripcion_IdInscripcionAndModulo_IdModuloAndCompletadoTrue(
            Long idInscripcion,
            Long idModulo
        );

    // ==========================================
    // OBTENER LOS MODULOS COMPLETADOS
    // ==========================================

    List<ProgresoModulo>
        findByInscripcion_IdInscripcionAndCompletadoTrue(
            Long idInscripcion
        );

    // ==========================================
    // CONTAR LOS MODULOS COMPLETADOS
    // ==========================================

    long
        countByInscripcion_IdInscripcionAndCompletadoTrue(
            Long idInscripcion
        );

    // ==========================================
    // CONTAR TODOS LOS REGISTROS DE PROGRESO
    // ==========================================

    long
        countByInscripcion_IdInscripcion(
            Long idInscripcion
        );

    // ==========================================
    // OBTENER MODULOS COMPLETADOS DE UN CURSO
    // ==========================================

    List<ProgresoModulo>
        findByInscripcion_IdInscripcionAndModulo_Curso_IdCursoAndCompletadoTrue(
            Long idInscripcion,
            Long idCurso
        );

    // ==========================================
    // CONTAR MODULOS COMPLETADOS DE UN CURSO
    // ==========================================

    long
        countByInscripcion_IdInscripcionAndModulo_Curso_IdCursoAndCompletadoTrue(
            Long idInscripcion,
            Long idCurso
        );

}