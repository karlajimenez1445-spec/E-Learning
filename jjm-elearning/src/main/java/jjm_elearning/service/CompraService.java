package jjm_elearning.service;

import jjm_elearning.model.Curso;
import jjm_elearning.model.Usuario;
import jjm_elearning.model.Inscripcion;
import jjm_elearning.model.Pago;
import jjm_elearning.model.EstadoInscripcion;
import jjm_elearning.model.EstadoPago;
import jjm_elearning.model.Rol;

import jjm_elearning.repository.CursoRepository;
import jjm_elearning.repository.UsuarioRepository;
import jjm_elearning.repository.InscripcionRepository;
import jjm_elearning.repository.PagoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;
import java.util.UUID;
import java.math.BigDecimal;

@Service
public class CompraService {

    private final CursoRepository cursoRepository;
    private final UsuarioRepository usuarioRepository;
    private final InscripcionRepository inscripcionRepository;
    private final PagoRepository pagoRepository;

    @Value("${jjm.pagos.simulados:false}")
    private boolean pagosSimulados;

    public CompraService(
            CursoRepository cursoRepository,
            UsuarioRepository usuarioRepository,
            InscripcionRepository inscripcionRepository,
            PagoRepository pagoRepository) {

        this.cursoRepository = cursoRepository;
        this.usuarioRepository = usuarioRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.pagoRepository = pagoRepository;
    }

    @Transactional(readOnly = true)
    public Curso obtenerCurso(Long idCurso) {

        Curso curso = cursoRepository.findById(idCurso)
            .orElseThrow(() -> new IllegalArgumentException(
                "El curso seleccionado no existe."
            ));

        if (!Boolean.TRUE.equals(curso.getActivo())) {
            throw new IllegalArgumentException(
                "El curso no está disponible."
            );
        }

        return curso;
    }

    @Transactional(readOnly = true)
    public Usuario obtenerEstudiante(String correo) {

        Usuario usuario = usuarioRepository
            .findByCorreoAndActivoTrue(correo)
            .orElseThrow(() -> new IllegalArgumentException(
                "El estudiante no existe o está deshabilitado."
            ));

        if (usuario.getRol() != Rol.ESTUDIANTE) {
            throw new IllegalArgumentException(
                "Solamente los estudiantes pueden comprar cursos."
            );
        }

        return usuario;
    }

    @Transactional(readOnly = true)
    public boolean cursoAdquirido(
            Long idUsuario,
            Long idCurso) {

        return inscripcionRepository
            .findByUsuario_IdUsuarioAndCurso_IdCurso(
                idUsuario,
                idCurso
            )
            .map(inscripcion ->
                inscripcion.getEstado() == EstadoInscripcion.ACTIVA
                ||
                inscripcion.getEstado() == EstadoInscripcion.COMPLETADA
            )
            .orElse(false);
    }

    @Transactional
    public Inscripcion realizarCompraSimulada(
            String correo,
            Long idCurso) {

        if (!pagosSimulados) {
            throw new IllegalStateException(
                "Los pagos simulados están deshabilitados."
            );
        }

        Usuario usuario = obtenerEstudiante(correo);

        Curso curso = obtenerCurso(idCurso);

        if (curso.getPrecio() == null ||
            curso.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                "El precio del curso no es válido."
            );
        }

        Inscripcion inscripcion = inscripcionRepository
            .findByUsuario_IdUsuarioAndCurso_IdCurso(
                usuario.getIdUsuario(),
                curso.getIdCurso()
            )
            .orElseGet(Inscripcion::new);

        if (inscripcion.getEstado() == EstadoInscripcion.ACTIVA
            ||
            inscripcion.getEstado() == EstadoInscripcion.COMPLETADA) {

            throw new IllegalArgumentException(
                "Ya tienes adquirido este curso."
            );
        }

        if (inscripcion.getIdInscripcion() != null &&
            pagoRepository
                .existsByInscripcion_IdInscripcionAndEstado(
                    inscripcion.getIdInscripcion(),
                    EstadoPago.APROBADO
                )) {

            throw new IllegalStateException(
                "Ya existe un pago aprobado para esta inscripción."
            );
        }

        inscripcion.setUsuario(usuario);
        inscripcion.setCurso(curso);
        inscripcion.setEstado(
            EstadoInscripcion.PENDIENTE
        );

        inscripcion = inscripcionRepository.saveAndFlush(
            inscripcion
        );

        Pago pago = new Pago();

        pago.setInscripcion(inscripcion);
        pago.setMonto(curso.getPrecio());
        pago.setMoneda("MXN");
        pago.setMetodoPago("SIMULADO");

        pago.setReferencia(
            "SIM-" + UUID.randomUUID().toString()
        );

        pago.setEstado(EstadoPago.APROBADO);

        pagoRepository.save(pago);

        inscripcion.setEstado(
            EstadoInscripcion.ACTIVA
        );

        return inscripcionRepository.save(inscripcion);
    }

    @Transactional(readOnly = true)
    public List<Inscripcion> obtenerCursosAdquiridos(
            String correo) {

        Usuario usuario = obtenerEstudiante(correo);

        List<Inscripcion> inscripciones =
            inscripcionRepository
                .findByUsuario_IdUsuarioAndEstadoIn(
                    usuario.getIdUsuario(),
                    List.of(
                        EstadoInscripcion.ACTIVA,
                        EstadoInscripcion.COMPLETADA
                    )
                );

        // Cargar los cursos antes de cerrar la transacción.
        for (Inscripcion inscripcion : inscripciones) {
            inscripcion.getCurso().getNombre();
        }

        return inscripciones;
    }

}
