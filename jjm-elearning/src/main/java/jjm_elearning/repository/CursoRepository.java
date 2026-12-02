package jjm_elearning.repository;

import jjm_elearning.model.Curso;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface CursoRepository
        extends JpaRepository<Curso, Long> {

    List<Curso> findByActivoTrueOrderByIdCursoAsc();

    List<Curso> findByCategoriaAndActivoTrue(String categoria);

    Optional<Curso> findByIdCursoAndActivoTrue(Long idCurso);
}