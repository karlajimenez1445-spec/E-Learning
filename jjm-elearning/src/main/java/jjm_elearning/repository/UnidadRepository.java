package jjm_elearning.repository;

import jjm_elearning.model.Unidad;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UnidadRepository
        extends JpaRepository<Unidad, Long> {

    // Consultar las unidades de un módulo
    List<Unidad> findByModulo_IdModuloOrderByOrdenAsc(
            Long idModulo
    );

    // Consultar una unidad específica de un módulo
    Optional<Unidad> findByIdUnidadAndModulo_IdModulo(
            Long idUnidad,
            Long idModulo
    );

    // Consultar la primera unidad
    Optional<Unidad> findFirstByModulo_IdModuloOrderByOrdenAsc(
            Long idModulo
    );

    // Contar las unidades de un módulo
    long countByModulo_IdModulo(
            Long idModulo
    );

    // Verificar que una unidad pertenece al módulo
    boolean existsByIdUnidadAndModulo_IdModulo(
            Long idUnidad,
            Long idModulo
    );

    // Verificar si una posición está ocupada
    boolean existsByModulo_IdModuloAndOrden(
            Long idModulo,
            Integer orden
    );

    // Consultar la última unidad del módulo
    Optional<Unidad> findFirstByModulo_IdModuloOrderByOrdenDesc(
            Long idModulo
    );

    // Bloquear una unidad durante su modificación
    // o eliminación
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT u
            FROM Unidad u
            WHERE u.idUnidad = :idUnidad
            AND u.modulo.idModulo = :idModulo
            """)
    Optional<Unidad> buscarUnidadParaActualizar(
            @Param("idUnidad") Long idUnidad,
            @Param("idModulo") Long idModulo
    );

    // Verificar posiciones duplicadas durante la edición
    boolean existsByModulo_IdModuloAndOrdenAndIdUnidadNot(
            Long idModulo,
            Integer orden,
            Long idUnidad
    );

    // Verificar si otra lección utiliza el mismo video
    boolean existsByVideoUrlAndIdUnidadNot(
            String videoUrl,
            Long idUnidad
    );

    // Verificar si otra lección utiliza el mismo PDF
    boolean existsByMaterialUrlAndIdUnidadNot(
            String materialUrl,
            Long idUnidad
    );

}