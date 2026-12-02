package jjm_elearning.repository;

import jjm_elearning.model.Pago;
import jjm_elearning.model.EstadoPago;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PagoRepository
        extends JpaRepository<Pago, Long> {

    Optional<Pago> findByReferencia(
            String referencia
    );

    boolean existsByReferencia(
            String referencia
    );

    List<Pago> findByInscripcion_IdInscripcion(
            Long idInscripcion
    );

    List<Pago> findByEstado(
            EstadoPago estado
    );

    boolean existsByInscripcion_IdInscripcionAndEstado(
            Long idInscripcion,
            EstadoPago estado
    );

}