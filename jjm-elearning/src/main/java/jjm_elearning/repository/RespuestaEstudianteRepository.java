package jjm_elearning.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jjm_elearning.model.RespuestaEstudiante;

@Repository
public interface RespuestaEstudianteRepository
        extends JpaRepository<RespuestaEstudiante, Long> {

    // CONSULTAR RESPUESTAS DE UN INTENTO
    List<RespuestaEstudiante> findByIntento_IdIntento(
        Long idIntento
    );

    // CONSULTAR RESPUESTAS ORDENADAS POR PREGUNTA
    List<RespuestaEstudiante>
        findByIntento_IdIntentoOrderByPregunta_OrdenAsc(
            Long idIntento
        );

    // CONSULTAR RESPUESTA DE UNA PREGUNTA
    Optional<RespuestaEstudiante>
        findByIntento_IdIntentoAndPregunta_IdPregunta(
            Long idIntento,
            Long idPregunta
        );

    // VERIFICAR SI UNA PREGUNTA FUE RESPONDIDA
    boolean existsByIntento_IdIntentoAndPregunta_IdPregunta(
        Long idIntento,
        Long idPregunta
    );

    // CONTAR RESPUESTAS REGISTRADAS
    long countByIntento_IdIntento(
        Long idIntento
    );

    // CONTAR RESPUESTAS CORRECTAS
    long countByIntento_IdIntentoAndEsCorrectaTrue(
        Long idIntento
    );

    // CONTAR RESPUESTAS INCORRECTAS
    long countByIntento_IdIntentoAndEsCorrectaFalse(
        Long idIntento
    );

}