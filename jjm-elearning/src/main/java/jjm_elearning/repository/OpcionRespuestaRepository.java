package jjm_elearning.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jjm_elearning.model.OpcionRespuesta;

@Repository
public interface OpcionRespuestaRepository
        extends JpaRepository<OpcionRespuesta, Long> {

    // CONSULTAR OPCIONES DE UNA PREGUNTA
    List<OpcionRespuesta> findByPregunta_IdPreguntaOrderByOrdenAsc(
        Long idPregunta
    );

    // CONSULTAR UNA OPCION ESPECIFICA
    Optional<OpcionRespuesta> findByIdOpcionAndPregunta_IdPregunta(
        Long idOpcion,
        Long idPregunta
    );

    // CONTAR OPCIONES DE RESPUESTA
    long countByPregunta_IdPregunta(
        Long idPregunta
    );

    // CONTAR RESPUESTAS CORRECTAS
    long countByPregunta_IdPreguntaAndEsCorrectaTrue(
        Long idPregunta
    );

    // CONSULTAR RESPUESTAS CORRECTAS
    List<OpcionRespuesta> findByPregunta_IdPreguntaAndEsCorrectaTrue(
        Long idPregunta
    );

    // VERIFICAR SI EL ORDEN ESTA OCUPADO
    boolean existsByPregunta_IdPreguntaAndOrden(
        Long idPregunta,
        Integer orden
    );

    // VERIFICAR ORDEN AL EDITAR UNA OPCION
    boolean existsByPregunta_IdPreguntaAndOrdenAndIdOpcionNot(
        Long idPregunta,
        Integer orden,
        Long idOpcion
    );

}