package jjm_elearning.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import jjm_elearning.model.CursoInstructor;

public interface CursoInstructorRepository
        extends JpaRepository<CursoInstructor, Long> {

    // ==========================================
    // CONSULTAR CURSOS DE UN INSTRUCTOR
    // ==========================================

    List<CursoInstructor>
        findByInstructor_IdUsuario(
            Long idInstructor
        );

    // ==========================================
    // CONSULTAR INSTRUCTORES DE UN CURSO
    // ==========================================

    List<CursoInstructor>
        findByCurso_IdCurso(
            Long idCurso
        );

    // ==========================================
    // BUSCAR UNA ASIGNACION ESPECIFICA
    // ==========================================

    Optional<CursoInstructor>
        findByCurso_IdCursoAndInstructor_IdUsuario(
            Long idCurso,
            Long idInstructor
        );

    // ==========================================
    // VERIFICAR SI UN INSTRUCTOR TIENE UN CURSO
    // ==========================================

    boolean
        existsByCurso_IdCursoAndInstructor_IdUsuario(
            Long idCurso,
            Long idInstructor
        );

    // ==========================================
    // CONTAR CURSOS ASIGNADOS
    // ==========================================

    long countByInstructor_IdUsuario(
        Long idInstructor
    );

    // ==========================================
    // CONTAR INSTRUCTORES DE UN CURSO
    // ==========================================

    long countByCurso_IdCurso(
        Long idCurso
    );
}