package jjm_elearning.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import jjm_elearning.model.Modulo;

public interface ModuloRepository
        extends JpaRepository<Modulo, Long> {

    // ==========================================
    // OBTENER MODULOS DE UN CURSO
    // ==========================================

    List<Modulo> findByCurso_IdCursoOrderByOrdenAsc(
        Long idCurso
    );

    // ==========================================
    // OBTENER UN MODULO ESPECIFICO DE UN CURSO
    // ==========================================

    Optional<Modulo> findByIdModuloAndCurso_IdCurso(
        Long idModulo,
        Long idCurso
    );

    // ==========================================
    // CONTAR MODULOS DE UN CURSO
    // ==========================================

    long countByCurso_IdCurso(
        Long idCurso
    );

    // ==========================================
    // OBTENER EL PRIMER MODULO DEL CURSO
    // ==========================================

    Optional<Modulo> findFirstByCurso_IdCursoOrderByOrdenAsc(
        Long idCurso
    );

    // ==========================================
    // VERIFICAR SI EXISTE UN MODULO EN EL CURSO
    // ==========================================

    boolean existsByIdModuloAndCurso_IdCurso(
        Long idModulo,
        Long idCurso
    );

}