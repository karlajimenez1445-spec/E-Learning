package jjm_elearning.service;

import java.util.List;
import java.util.Comparator;
import java.util.Locale;
import java.util.Objects;
import java.time.LocalDateTime;
import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.dao.DataIntegrityViolationException;

import jjm_elearning.dto.RegistroInstructorDTO;

import jjm_elearning.model.Usuario;
import jjm_elearning.model.Rol;
import jjm_elearning.model.Curso;
import jjm_elearning.model.Modulo;
import jjm_elearning.model.Unidad;
import jjm_elearning.model.CursoInstructor;

import jjm_elearning.repository.UsuarioRepository;
import jjm_elearning.repository.CursoRepository;
import jjm_elearning.repository.ModuloRepository;
import jjm_elearning.repository.UnidadRepository;
import jjm_elearning.repository.CursoInstructorRepository;

@Service
public class AdminService {

    private final UsuarioRepository usuarioRepository;

    private final CursoRepository cursoRepository;

    private final ModuloRepository moduloRepository;

    private final UnidadRepository unidadRepository;

    private final CursoInstructorRepository cursoInstructorRepository;

    private final CursoInstructorService cursoInstructorService;

    private final PasswordEncoder passwordEncoder;

    // ==============================================
    // CONSTRUCTOR
    // ==============================================

    public AdminService(
            UsuarioRepository usuarioRepository,
            CursoRepository cursoRepository,
            ModuloRepository moduloRepository,
            UnidadRepository unidadRepository,
            CursoInstructorRepository cursoInstructorRepository,
            CursoInstructorService cursoInstructorService,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.cursoRepository = cursoRepository;
        this.moduloRepository = moduloRepository;
        this.unidadRepository = unidadRepository;
        this.cursoInstructorRepository = cursoInstructorRepository;
        this.cursoInstructorService = cursoInstructorService;
        this.passwordEncoder = passwordEncoder;
    }

    // ==============================================
    // VALIDAR ADMINISTRADOR
    // ==============================================

    @Transactional(readOnly = true)
    public Usuario obtenerAdministrador(String correo) {

        if (correo == null || correo.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Debes iniciar sesion."
            );
        }

        Usuario administrador = usuarioRepository
                .findByCorreoAndActivoTrue(
                        correo.trim().toLowerCase(Locale.ROOT)
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.FORBIDDEN,
                                "Usuario no autorizado."
                        )
                );

        if (administrador.getRol() != Rol.ADMIN) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No tienes permisos de administrador."
            );
        }

        return administrador;
    }

    // ==============================================
    // ESTADISTICAS DEL PANEL ADMINISTRATIVO
    // ==============================================

    @Transactional(readOnly = true)
    public ResumenPanel obtenerResumenPanel(String correo) {

        Usuario administrador = obtenerAdministrador(correo);

        long totalUsuarios = usuarioRepository.count();

        long totalEstudiantes =
                usuarioRepository.countByRol(Rol.ESTUDIANTE);

        long totalInstructores =
                usuarioRepository.countByRol(Rol.INSTRUCTOR);

        long totalAdministradores =
                usuarioRepository.countByRol(Rol.ADMIN);

        long usuariosActivos =
                usuarioRepository.countByActivoTrue();

        long usuariosInactivos =
                usuarioRepository.countByActivoFalse();

        long totalCursos = cursoRepository.count();

        long cursosActivos = cursoRepository.findAll()
                .stream()
                .filter(curso ->
                        Boolean.TRUE.equals(curso.getActivo()))
                .count();

        long totalModulos = moduloRepository.count();

        long totalLecciones = unidadRepository.count();

        long totalAsignaciones =
                cursoInstructorRepository.count();

        return new ResumenPanel(
                administrador.getNombreCompleto(),
                administrador.getCorreo(),
                totalUsuarios,
                totalEstudiantes,
                totalInstructores,
                totalAdministradores,
                usuariosActivos,
                usuariosInactivos,
                totalCursos,
                cursosActivos,
                totalModulos,
                totalLecciones,
                totalAsignaciones
        );
    }

    // ==============================================
    // CONSULTAR USUARIOS
    // ==============================================

    @Transactional(readOnly = true)
    public List<UsuarioResumen> obtenerUsuarios(String correo) {

        obtenerAdministrador(correo);

        return usuarioRepository
                .findAllByOrderByNombreCompletoAsc()
                .stream()
                .map(this::convertirUsuario)
                .toList();
    }

    // ==============================================
    // CONSULTAR INSTRUCTORES ACTIVOS
    // UTILIZADO EN EL MODULO DE ASIGNACIONES
    // ==============================================

    @Transactional(readOnly = true)
    public List<UsuarioResumen> obtenerInstructores(String correo) {

        obtenerAdministrador(correo);

        return usuarioRepository
                .findByRolAndActivoTrueOrderByNombreCompletoAsc(
                        Rol.INSTRUCTOR
                )
                .stream()
                .map(this::convertirUsuario)
                .toList();
    }

    // ==============================================
    // CONSULTAR TODOS LOS INSTRUCTORES
    // ACTIVOS E INACTIVOS
    // ==============================================

    @Transactional(readOnly = true)
    public List<InstructorResumen> obtenerTodosLosInstructores(
            String correoAdministrador) {

        obtenerAdministrador(correoAdministrador);

        return usuarioRepository
                .findByRolOrderByNombreCompletoAsc(
                        Rol.INSTRUCTOR
                )
                .stream()
                .map(this::convertirInstructor)
                .toList();
    }

    // ==============================================
    // ESTADISTICAS DEL MODULO DE INSTRUCTORES
    // ==============================================

    @Transactional(readOnly = true)
    public ResumenInstructores obtenerResumenInstructores(
            String correoAdministrador) {

        obtenerAdministrador(correoAdministrador);

        List<InstructorResumen> instructores =
                obtenerTodosLosInstructores(
                        correoAdministrador
                );

        long totalInstructores = instructores.size();

        long instructoresActivos = instructores
                .stream()
                .filter(instructor ->
                        Boolean.TRUE.equals(instructor.activo()))
                .count();

        long instructoresInactivos =
                totalInstructores - instructoresActivos;

        long totalAsignaciones = instructores
                .stream()
                .mapToLong(InstructorResumen::totalCursos)
                .sum();

        // Evitar contar dos veces un curso que tenga
        // asignado mas de un instructor.

        List<Curso> cursosAsignados =
                cursoInstructorRepository.findAll()
                        .stream()
                        .filter(asignacion ->
                                asignacion.getInstructor().getRol()
                                        == Rol.INSTRUCTOR)
                        .map(CursoInstructor::getCurso)
                        .toList();

        List<Long> idsCursos = cursosAsignados
                .stream()
                .map(Curso::getIdCurso)
                .distinct()
                .toList();

        long totalCursosAsignados = idsCursos.size();

        long totalModulos = 0;
        long totalLecciones = 0;
        long totalVideos = 0;
        long totalDocumentos = 0;

        for (Long idCurso : idsCursos) {

            EstadisticasContenido estadisticas =
                    obtenerEstadisticasContenido(idCurso);

            totalModulos += estadisticas.totalModulos();

            totalLecciones += estadisticas.totalLecciones();

            totalVideos += estadisticas.totalVideos();

            totalDocumentos += estadisticas.totalDocumentos();
        }

        return new ResumenInstructores(
                totalInstructores,
                instructoresActivos,
                instructoresInactivos,
                totalAsignaciones,
                totalCursosAsignados,
                totalModulos,
                totalLecciones,
                totalVideos,
                totalDocumentos,
                instructores
        );
    }

    // ==============================================
    // REGISTRAR NUEVO INSTRUCTOR
    // ==============================================

    @Transactional
    public Long registrarInstructor(
            String correoAdministrador,
            RegistroInstructorDTO registro) {

        obtenerAdministrador(correoAdministrador);

        validarRegistroInstructor(registro);

        String nombreCompleto =
                registro.getNombreCompleto().trim();

        String correo = registro.getCorreo()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (usuarioRepository.existsByCorreo(correo)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo electronico ya esta registrado."
            );
        }

        Usuario instructor = new Usuario();

        instructor.setNombreCompleto(nombreCompleto);

        instructor.setCorreo(correo);

        instructor.setContrasena(
                passwordEncoder.encode(
                        registro.getPassword()
                )
        );

        // El rol se establece exclusivamente
        // desde el servidor.

        instructor.setRol(Rol.INSTRUCTOR);

        instructor.setActivo(true);

        try {

            Usuario instructorGuardado =
                    usuarioRepository.saveAndFlush(instructor);

            return instructorGuardado.getIdUsuario();

        } catch (DataIntegrityViolationException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No fue posible registrar al instructor. "
                    + "Verifica que el correo no este registrado.",
                    e
            );
        }
    }

    // ==============================================
    // VALIDAR INFORMACION DEL NUEVO INSTRUCTOR
    // ==============================================

    private void validarRegistroInstructor(
            RegistroInstructorDTO registro) {

        if (registro == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La informacion del instructor es obligatoria."
            );
        }

        String nombre = registro.getNombreCompleto();

        if (nombre == null
                || nombre.isBlank()
                || nombre.trim().length() < 3
                || nombre.trim().length() > 150) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El nombre debe contener entre 3 y 150 caracteres."
            );
        }

        String correo = registro.getCorreo();

        if (correo == null
                || correo.isBlank()
                || correo.trim().length() > 150
                || !correo.trim().matches(
                        "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
                )) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ingresa un correo electronico valido."
            );
        }

        String password = registro.getPassword();

        if (password == null
                || password.isBlank()
                || password.length() < 8
                || password.length() > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contrasena debe contener entre 8 y 72 caracteres."
            );
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contrasena no puede superar los 72 bytes."
            );
        }

        if (!Objects.equals(
                password,
                registro.getConfirmarPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Las contrasenas no coinciden."
            );
        }
    }

    // ==============================================
    // CONSULTAR UN INSTRUCTOR POR ID
    // ==============================================

    @Transactional(readOnly = true)
    public InstructorResumen obtenerInstructorPorId(
            String correoAdministrador,
            Long idInstructor) {

        obtenerAdministrador(correoAdministrador);

        Usuario instructor =
                buscarInstructor(idInstructor);

        return convertirInstructor(instructor);
    }

    // ==============================================
    // CONSULTAR DETALLES DEL INSTRUCTOR
    // ==============================================

    @Transactional(readOnly = true)
    public InstructorDetalle obtenerDetalleInstructor(
            String correoAdministrador,
            Long idInstructor) {

        obtenerAdministrador(correoAdministrador);

        Usuario instructor =
                buscarInstructor(idInstructor);

        List<CursoInstructorResumen> cursos =
                obtenerCursosDelInstructor(idInstructor);

        long totalCursos = cursos.size();

        long totalModulos = cursos
                .stream()
                .mapToLong(
                        CursoInstructorResumen::totalModulos
                )
                .sum();

        long totalLecciones = cursos
                .stream()
                .mapToLong(
                        CursoInstructorResumen::totalLecciones
                )
                .sum();

        long totalVideos = cursos
                .stream()
                .mapToLong(
                        CursoInstructorResumen::totalVideos
                )
                .sum();

        long totalDocumentos = cursos
                .stream()
                .mapToLong(
                        CursoInstructorResumen::totalDocumentos
                )
                .sum();

        return new InstructorDetalle(
                instructor.getIdUsuario(),
                instructor.getNombreCompleto(),
                instructor.getCorreo(),
                instructor.getActivo(),
                instructor.getFechaRegistro(),
                totalCursos,
                totalModulos,
                totalLecciones,
                totalVideos,
                totalDocumentos,
                cursos
        );
    }

    // ==============================================
    // ACTIVAR O DESACTIVAR INSTRUCTOR
    // ==============================================

    @Transactional
    public void cambiarEstadoInstructor(
            String correoAdministrador,
            Long idInstructor,
            Boolean activo) {

        obtenerAdministrador(correoAdministrador);

        if (activo == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El estado seleccionado no es valido."
            );
        }

        Usuario instructor =
                buscarInstructor(idInstructor);

        instructor.setActivo(activo);

        usuarioRepository.saveAndFlush(instructor);
    }

    // ==============================================
    // ACTIVAR INSTRUCTOR
    // ==============================================

    @Transactional
    public void activarInstructor(
            String correoAdministrador,
            Long idInstructor) {

        cambiarEstadoInstructor(
                correoAdministrador,
                idInstructor,
                true
        );
    }

    // ==============================================
    // DESACTIVAR INSTRUCTOR
    // ==============================================

    @Transactional
    public void desactivarInstructor(
            String correoAdministrador,
            Long idInstructor) {

        cambiarEstadoInstructor(
                correoAdministrador,
                idInstructor,
                false
        );
    }

    // ==============================================
    // BUSCAR INSTRUCTOR
    // ==============================================

    private Usuario buscarInstructor(Long idInstructor) {

        if (idInstructor == null || idInstructor <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El instructor seleccionado no es valido."
            );
        }

        return usuarioRepository
                .findByIdUsuarioAndRol(
                        idInstructor,
                        Rol.INSTRUCTOR
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Instructor no encontrado."
                        )
                );
    }

    // ==============================================
    // CONSULTAR CURSOS DE UN INSTRUCTOR
    // ==============================================

    @Transactional(readOnly = true)
    public List<CursoInstructorResumen> consultarCursosInstructor(
            String correoAdministrador,
            Long idInstructor) {

        obtenerAdministrador(correoAdministrador);

        buscarInstructor(idInstructor);

        return obtenerCursosDelInstructor(idInstructor);
    }

    // ==============================================
    // OBTENER CURSOS ASIGNADOS
    // METODO INTERNO
    // ==============================================

    private List<CursoInstructorResumen> obtenerCursosDelInstructor(
            Long idInstructor) {

        return cursoInstructorRepository
                .findByInstructor_IdUsuario(idInstructor)
                .stream()
                .map(asignacion -> {

                    Curso curso = asignacion.getCurso();

                    EstadisticasContenido estadisticas =
                            obtenerEstadisticasContenido(
                                    curso.getIdCurso()
                            );

                    return new CursoInstructorResumen(
                            asignacion.getIdAsignacion(),
                            curso.getIdCurso(),
                            curso.getNombre(),
                            curso.getCategoria(),
                            curso.getImagen(),
                            curso.getHoras(),
                            curso.getActivo(),
                            asignacion.getFechaAsignacion(),
                            estadisticas.totalModulos(),
                            estadisticas.totalLecciones(),
                            estadisticas.totalVideos(),
                            estadisticas.totalDocumentos()
                    );
                })
                .sorted(
                        Comparator.comparing(
                                CursoInstructorResumen::nombreCurso,
                                String.CASE_INSENSITIVE_ORDER
                        )
                )
                .toList();
    }

    // ==============================================
    // ESTADISTICAS DEL CONTENIDO DE UN CURSO
    // ==============================================

    private EstadisticasContenido obtenerEstadisticasContenido(
            Long idCurso) {

        List<Modulo> modulos = moduloRepository
                .findByCurso_IdCursoOrderByOrdenAsc(idCurso);

        long totalModulos = modulos.size();

        long totalLecciones = 0;

        long totalVideos = 0;

        long totalDocumentos = 0;

        for (Modulo modulo : modulos) {

            List<Unidad> unidades = unidadRepository
                    .findByModulo_IdModuloOrderByOrdenAsc(
                            modulo.getIdModulo()
                    );

            totalLecciones += unidades.size();

            for (Unidad unidad : unidades) {

                if (unidad.getVideoUrl() != null
                        && !unidad.getVideoUrl().isBlank()) {

                    totalVideos++;
                }

                if (unidad.getMaterialUrl() != null
                        && !unidad.getMaterialUrl().isBlank()) {

                    totalDocumentos++;
                }
            }
        }

        return new EstadisticasContenido(
                totalModulos,
                totalLecciones,
                totalVideos,
                totalDocumentos
        );
    }

    // ==============================================
    // CONSULTAR CURSOS ACTIVOS
    // ==============================================

    @Transactional(readOnly = true)
    public List<CursoResumen> obtenerCursosActivos(String correo) {

        obtenerAdministrador(correo);

        return cursoRepository.findAll()
                .stream()
                .filter(curso ->
                        Boolean.TRUE.equals(curso.getActivo()))
                .sorted(Comparator.comparing(Curso::getNombre))
                .map(curso -> new CursoResumen(
                        curso.getIdCurso(),
                        curso.getNombre(),
                        curso.getCategoria(),
                        curso.getHoras(),
                        curso.getActivo()
                ))
                .toList();
    }

    // ==============================================
    // CONSULTAR ASIGNACIONES
    // ==============================================

    @Transactional(readOnly = true)
    public List<AsignacionResumen> obtenerAsignaciones(
            String correo) {

        obtenerAdministrador(correo);

        return cursoInstructorRepository.findAll()
                .stream()
                .map(asignacion -> new AsignacionResumen(

                        asignacion.getIdAsignacion(),

                        asignacion.getCurso().getIdCurso(),

                        asignacion.getCurso().getNombre(),

                        asignacion.getInstructor().getIdUsuario(),

                        asignacion.getInstructor()
                                .getNombreCompleto(),

                        asignacion.getInstructor().getCorreo()

                ))
                .toList();
    }

    // ==============================================
    // ASIGNAR CURSO A INSTRUCTOR
    // ==============================================

    @Transactional
    public Long asignarCurso(
            String correoAdministrador,
            Long idCurso,
            Long idInstructor) {

        obtenerAdministrador(correoAdministrador);

        if (idCurso == null || idCurso <= 0
                || idInstructor == null || idInstructor <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selecciona un curso y un instructor validos."
            );
        }

        CursoInstructor asignacion =
                cursoInstructorService.asignarCurso(
                        correoAdministrador,
                        idCurso,
                        idInstructor
                );

        return asignacion.getIdAsignacion();
    }

    // ==============================================
    // RETIRAR CURSO A INSTRUCTOR
    // ==============================================

    @Transactional
    public void retirarAsignacion(
            String correoAdministrador,
            Long idCurso,
            Long idInstructor) {

        obtenerAdministrador(correoAdministrador);

        if (idCurso == null || idCurso <= 0
                || idInstructor == null || idInstructor <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La asignacion seleccionada no es valida."
            );
        }

        cursoInstructorService.retirarAsignacion(
                correoAdministrador,
                idCurso,
                idInstructor
        );
    }

    // ==============================================
    // CONVERTIR USUARIO A RESUMEN
    // ==============================================

    private UsuarioResumen convertirUsuario(Usuario usuario) {

        return new UsuarioResumen(
                usuario.getIdUsuario(),
                usuario.getNombreCompleto(),
                usuario.getCorreo(),
                usuario.getRol(),
                usuario.getActivo()
        );
    }

    // ==============================================
    // CONVERTIR INSTRUCTOR A RESUMEN
    // ==============================================

    private InstructorResumen convertirInstructor(
            Usuario instructor) {

        List<CursoInstructorResumen> cursos =
                obtenerCursosDelInstructor(
                        instructor.getIdUsuario()
                );

        long totalCursos = cursos.size();

        long totalModulos = cursos
                .stream()
                .mapToLong(
                        CursoInstructorResumen::totalModulos
                )
                .sum();

        long totalLecciones = cursos
                .stream()
                .mapToLong(
                        CursoInstructorResumen::totalLecciones
                )
                .sum();

        long totalVideos = cursos
                .stream()
                .mapToLong(
                        CursoInstructorResumen::totalVideos
                )
                .sum();

        long totalDocumentos = cursos
                .stream()
                .mapToLong(
                        CursoInstructorResumen::totalDocumentos
                )
                .sum();

        return new InstructorResumen(
                instructor.getIdUsuario(),
                instructor.getNombreCompleto(),
                instructor.getCorreo(),
                instructor.getActivo(),
                instructor.getFechaRegistro(),
                totalCursos,
                totalModulos,
                totalLecciones,
                totalVideos,
                totalDocumentos
        );
    }

    // ==============================================
    // ESTRUCTURAS DE INFORMACION
    // ==============================================

    public record ResumenPanel(

            String nombreCompleto,
            String correo,

            long totalUsuarios,
            long totalEstudiantes,
            long totalInstructores,
            long totalAdministradores,

            long usuariosActivos,
            long usuariosInactivos,

            long totalCursos,
            long cursosActivos,
            long totalModulos,
            long totalLecciones,
            long totalAsignaciones

    ) {}

    public record UsuarioResumen(

            Long idUsuario,
            String nombreCompleto,
            String correo,
            Rol rol,
            Boolean activo

    ) {}

    public record CursoResumen(

            Long idCurso,
            String nombre,
            String categoria,
            Integer horas,
            Boolean activo

    ) {}

    public record AsignacionResumen(

            Long idAsignacion,
            Long idCurso,
            String nombreCurso,
            Long idInstructor,
            String nombreInstructor,
            String correoInstructor

    ) {}

    // ==============================================
    // RESUMEN DE INSTRUCTOR
    // ==============================================

    public record InstructorResumen(

            Long idUsuario,
            String nombreCompleto,
            String correo,
            Boolean activo,
            LocalDateTime fechaRegistro,

            long totalCursos,
            long totalModulos,
            long totalLecciones,
            long totalVideos,
            long totalDocumentos

    ) {}

    // ==============================================
    // ESTADISTICAS GENERALES DE INSTRUCTORES
    // ==============================================

    public record ResumenInstructores(

            long totalInstructores,
            long instructoresActivos,
            long instructoresInactivos,

            long totalAsignaciones,
            long totalCursosAsignados,

            long totalModulos,
            long totalLecciones,
            long totalVideos,
            long totalDocumentos,

            List<InstructorResumen> instructores

    ) {}

    // ==============================================
    // DETALLE DEL INSTRUCTOR
    // ==============================================

    public record InstructorDetalle(

            Long idUsuario,
            String nombreCompleto,
            String correo,
            Boolean activo,
            LocalDateTime fechaRegistro,

            long totalCursos,
            long totalModulos,
            long totalLecciones,
            long totalVideos,
            long totalDocumentos,

            List<CursoInstructorResumen> cursos

    ) {}

    // ==============================================
    // RESUMEN DE CURSO ASIGNADO
    // ==============================================

    public record CursoInstructorResumen(

            Long idAsignacion,
            Long idCurso,

            String nombreCurso,
            String categoria,
            String imagen,

            Integer horas,
            Boolean activo,

            LocalDateTime fechaAsignacion,

            long totalModulos,
            long totalLecciones,
            long totalVideos,
            long totalDocumentos

    ) {}

    // ==============================================
    // ESTADISTICAS INTERNAS DE CONTENIDO
    // ==============================================

    private record EstadisticasContenido(

            long totalModulos,
            long totalLecciones,
            long totalVideos,
            long totalDocumentos

    ) {}

}