package jjm_elearning.service;

import jjm_elearning.model.Curso;
import jjm_elearning.repository.CursoRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;

    public CursoService(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    public List<Curso> listarCursosActivos() {
        return cursoRepository
                .findByActivoTrueOrderByIdCursoAsc();
    }

    public Curso obtenerCursoPorId(Long id) {

        return cursoRepository
                .findByIdCursoAndActivoTrue(id)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Curso no encontrado"
                    )
                );
    }

    public List<Curso> listarPorCategoria(String categoria) {

        return cursoRepository
                .findByCategoriaAndActivoTrue(categoria);
    }
}