package jjm_elearning.service;

import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import jjm_elearning.model.Curso;
import jjm_elearning.model.CursoInstructor;
import jjm_elearning.model.Rol;
import jjm_elearning.model.Usuario;

import jjm_elearning.repository.CursoInstructorRepository;
import jjm_elearning.repository.CursoRepository;
import jjm_elearning.repository.UsuarioRepository;

@Service
public class CursoInstructorService {

    private final CursoInstructorRepository
            cursoInstructorRepository;

    private final CursoRepository cursoRepository;

    private final UsuarioRepository usuarioRepository;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public CursoInstructorService(
            CursoInstructorRepository cursoInstructorRepository,
            CursoRepository cursoRepository,
            UsuarioRepository usuarioRepository) {

        this.cursoInstructorRepository =
                cursoInstructorRepository;

        this.cursoRepository = cursoRepository;

        this.usuarioRepository = usuarioRepository;
    }

    // ==========================================
    // OBTENER USUARIO ACTIVO
    // ==========================================

    private Usuario obtenerUsuarioActivo(String correo) {

        if (correo == null || correo.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Debes iniciar sesión."
            );
        }

        String correoNormalizado =
                correo.trim().toLowerCase(Locale.ROOT);

        return usuarioRepository
                .findByCorreoAndActivoTrue(correoNormalizado)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.FORBIDDEN,
                                "Usuario no autorizado o cuenta inactiva."
                        )
                );
    }

    // ==========================================
    // VALIDAR IDENTIFICADOR
    // ==========================================

    private void validarIdentificador(
            Long identificador,
            String nombre) {

        if (identificador == null || identificador <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El identificador de " + nombre
                            + " no es válido."
            );
        }
    }

    // ==========================================
    // OBTENER CURSO
    // ==========================================

    private Curso obtenerCurso(Long idCurso) {

        validarIdentificador(idCurso, "curso");

        return cursoRepository
                .findById(idCurso)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Curso no encontrado."
                        )
                );
    }

    // ==========================================
    // VERIFICAR ADMINISTRADOR
    // ==========================================

    private void verificarAdministrador(String correo) {

        Usuario usuario = obtenerUsuarioActivo(correo);

        if (usuario.getRol() != Rol.ADMIN) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo un administrador puede realizar esta acción."
            );
        }
    }

    // ==========================================
    // VERIFICAR ASIGNACION DEL INSTRUCTOR
    // ==========================================

    private boolean tieneCursoAsignado(
            Long idCurso,
            Long idInstructor) {

        return cursoInstructorRepository
                .existsByCurso_IdCursoAndInstructor_IdUsuario(
                        idCurso,
                        idInstructor
                );
    }

    // ==========================================
    // ASIGNAR CURSO A UN INSTRUCTOR
    // ==========================================

    @Transactional
    public CursoInstructor asignarCurso(
            String correoAdministrador,
            Long idCurso,
            Long idInstructor) {

        verificarAdministrador(correoAdministrador);

        validarIdentificador(idInstructor, "instructor");

        Curso curso = obtenerCurso(idCurso);

        if (!Boolean.TRUE.equals(curso.getActivo())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El curso no está activo."
            );
        }

        Usuario instructor = usuarioRepository
                .findById(idInstructor)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Instructor no encontrado."
                        )
                );

        if (instructor.getRol() != Rol.INSTRUCTOR) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El usuario seleccionado no es instructor."
            );
        }

        if (!Boolean.TRUE.equals(instructor.getActivo())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El instructor no está activo."
            );
        }

        boolean existeAsignacion =
                tieneCursoAsignado(
                        idCurso,
                        idInstructor
                );

        if (existeAsignacion) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El instructor ya tiene asignado este curso."
            );
        }

        CursoInstructor asignacion =
                new CursoInstructor();

        asignacion.setCurso(curso);

        asignacion.setInstructor(instructor);

        return cursoInstructorRepository
                .saveAndFlush(asignacion);
    }

    // ==========================================
    // CONSULTAR CURSOS DEL INSTRUCTOR
    // ==========================================

    @Transactional(readOnly = true)
    public List<Curso> obtenerCursosAsignados(
            String correoInstructor) {

        Usuario instructor =
                obtenerUsuarioActivo(correoInstructor);

        if (instructor.getRol() != Rol.INSTRUCTOR) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "El usuario no es instructor."
            );
        }

        return cursoInstructorRepository
                .findByInstructor_IdUsuario(
                        instructor.getIdUsuario()
                )
                .stream()
                .map(CursoInstructor::getCurso)
                .filter(curso ->
                        Boolean.TRUE.equals(curso.getActivo())
                )
                .toList();
    }

    // ==========================================
    // CONSULTAR INSTRUCTORES DE UN CURSO
    // ==========================================

    @Transactional(readOnly = true)
    public List<CursoInstructor> obtenerInstructoresDelCurso(
            String correoAdministrador,
            Long idCurso) {

        verificarAdministrador(correoAdministrador);

        obtenerCurso(idCurso);

        List<CursoInstructor> asignaciones =
                cursoInstructorRepository
                        .findByCurso_IdCurso(idCurso);

        for (CursoInstructor asignacion : asignaciones) {

            asignacion.getInstructor().getNombreCompleto();

            asignacion.getCurso().getNombre();
        }

        return asignaciones;
    }

    // ==========================================
    // VERIFICAR PERMISO DE CONSULTA
    // ==========================================

    @Transactional(readOnly = true)
    public boolean puedeConsultarCurso(
            String correo,
            Long idCurso) {

        Usuario usuario = obtenerUsuarioActivo(correo);

        // Solo administradores e instructores pueden
        // consultar mediante este servicio.

        if (usuario.getRol() != Rol.ADMIN
                && usuario.getRol() != Rol.INSTRUCTOR) {

            return false;
        }

        Curso curso = obtenerCurso(idCurso);

        // El administrador puede consultar todos los
        // cursos, incluso aquellos que estén inactivos.
        // Su acceso académico es de supervisión.

        if (usuario.getRol() == Rol.ADMIN) {

            return true;
        }

        // El instructor solamente puede consultar
        // cursos activos que tenga asignados.

        return Boolean.TRUE.equals(curso.getActivo())
                && tieneCursoAsignado(
                        idCurso,
                        usuario.getIdUsuario()
                );
    }

    // ==========================================
    // EXIGIR PERMISO DE CONSULTA
    // ==========================================

    @Transactional(readOnly = true)
    public void verificarPermisoConsulta(
            String correo,
            Long idCurso) {

        if (!puedeConsultarCurso(correo, idCurso)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No tienes permiso para consultar este curso."
            );
        }
    }

    // ==========================================
    // VERIFICAR PERMISO DE GESTION
    // ==========================================

    @Transactional(readOnly = true)
    public boolean puedeGestionarCurso(
            String correo,
            Long idCurso) {

        Usuario usuario = obtenerUsuarioActivo(correo);

        // IMPORTANTE:
        // Solamente los instructores pueden modificar
        // el contenido educativo de los cursos.
        //
        // Los administradores tienen acceso académico
        // de consulta y supervisión.
        //
        // Los estudiantes no pueden gestionar contenido.

        if (usuario.getRol() != Rol.INSTRUCTOR) {

            return false;
        }

        Curso curso = obtenerCurso(idCurso);

        // El curso debe encontrarse activo.

        if (!Boolean.TRUE.equals(curso.getActivo())) {

            return false;
        }

        // El instructor debe tener asignado el curso.

        return tieneCursoAsignado(
                idCurso,
                usuario.getIdUsuario()
        );
    }

    // ==========================================
    // EXIGIR PERMISO PARA GESTIONAR CONTENIDO
    // ==========================================

    @Transactional(readOnly = true)
    public void verificarPermisoGestion(
            String correo,
            Long idCurso) {

        if (!puedeGestionarCurso(correo, idCurso)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No tienes permiso para modificar el contenido "
                            + "educativo de este curso."
            );
        }
    }

    // ==========================================
    // RETIRAR ASIGNACION
    // ==========================================

    @Transactional
    public void retirarAsignacion(
            String correoAdministrador,
            Long idCurso,
            Long idInstructor) {

        verificarAdministrador(correoAdministrador);

        validarIdentificador(idCurso, "curso");

        validarIdentificador(idInstructor, "instructor");

        CursoInstructor asignacion =
                cursoInstructorRepository
                    .findByCurso_IdCursoAndInstructor_IdUsuario(
                            idCurso,
                            idInstructor
                    )
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Asignación no encontrada."
                            )
                    );

        cursoInstructorRepository.delete(asignacion);
    }
}