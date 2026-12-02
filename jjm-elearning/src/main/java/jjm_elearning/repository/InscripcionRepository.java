package jjm_elearning.repository;

import jjm_elearning.model.Inscripcion;
import jjm_elearning.model.EstadoInscripcion;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InscripcionRepository
        extends JpaRepository<Inscripcion, Long> {

    List<Inscripcion> findByUsuario_IdUsuario(
            Long idUsuario
    );

    Optional<Inscripcion>
        findByUsuario_IdUsuarioAndCurso_IdCurso(
            Long idUsuario,
            Long idCurso
        );

    boolean existsByUsuario_IdUsuarioAndCurso_IdCurso(
            Long idUsuario,
            Long idCurso
    );

    List<Inscripcion>
        findByUsuario_IdUsuarioAndEstado(
            Long idUsuario,
            EstadoInscripcion estado
        );

    List<Inscripcion>
        findByUsuario_IdUsuarioAndEstadoIn(
            Long idUsuario,
            List<EstadoInscripcion> estados
        );

}