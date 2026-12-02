package jjm_elearning.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jjm_elearning.model.Rol;
import jjm_elearning.model.Usuario;

@Repository
public interface UsuarioRepository
        extends JpaRepository<Usuario, Long> {

    // =========================================
    // BUSQUEDA DE USUARIOS
    // =========================================

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);

    Optional<Usuario> findByCorreoAndActivoTrue(
            String correo);

    List<Usuario> findAllByOrderByNombreCompletoAsc();

    Optional<Usuario> findByIdUsuarioAndActivoTrue(
            Long idUsuario);

    // =========================================
    // CONSULTAS POR ROL
    // =========================================

    List<Usuario> findByRol(Rol rol);

    List<Usuario> findByRolOrderByNombreCompletoAsc(
            Rol rol);

    List<Usuario> findByRolAndActivoTrueOrderByNombreCompletoAsc(
            Rol rol);

    List<Usuario> findByRolAndActivoFalseOrderByNombreCompletoAsc(
            Rol rol);

    Optional<Usuario> findByIdUsuarioAndRol(
            Long idUsuario,
            Rol rol);

    Optional<Usuario> findByIdUsuarioAndRolAndActivoTrue(
            Long idUsuario,
            Rol rol);

    // =========================================
    // ESTADO DE LAS CUENTAS
    // =========================================

    List<Usuario> findByActivoTrue();

    List<Usuario> findByActivoFalse();

    // =========================================
    // ESTADISTICAS GENERALES
    // =========================================

    long countByRol(Rol rol);

    long countByRolAndActivoTrue(Rol rol);

    long countByRolAndActivoFalse(Rol rol);

    long countByActivoTrue();

    long countByActivoFalse();

    // =========================================
    // BUSQUEDA ADMINISTRATIVA POR ROL
    // =========================================

    List<Usuario>
        findByRolAndNombreCompletoContainingIgnoreCaseOrderByNombreCompletoAsc(
            Rol rol,
            String nombreCompleto);

    List<Usuario>
        findByRolAndCorreoContainingIgnoreCaseOrderByNombreCompletoAsc(
            Rol rol,
            String correo);

}