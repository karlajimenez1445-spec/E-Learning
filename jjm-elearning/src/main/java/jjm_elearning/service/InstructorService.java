package jjm_elearning.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import jjm_elearning.model.Curso;
import jjm_elearning.model.Modulo;
import jjm_elearning.model.Unidad;
import jjm_elearning.model.Usuario;
import jjm_elearning.model.Rol;

import jjm_elearning.repository.UsuarioRepository;
import jjm_elearning.repository.ModuloRepository;
import jjm_elearning.repository.UnidadRepository;

@Service
public class InstructorService {

    private final UsuarioRepository usuarioRepository;

    private final CursoInstructorService
            cursoInstructorService;

    private final ModuloRepository moduloRepository;

    private final UnidadRepository unidadRepository;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public InstructorService(
            UsuarioRepository usuarioRepository,
            CursoInstructorService cursoInstructorService,
            ModuloRepository moduloRepository,
            UnidadRepository unidadRepository) {

        this.usuarioRepository = usuarioRepository;

        this.cursoInstructorService =
                cursoInstructorService;

        this.moduloRepository = moduloRepository;

        this.unidadRepository = unidadRepository;
    }

    // ==========================================
    // OBTENER INSTRUCTOR AUTENTICADO
    // ==========================================

    @Transactional(readOnly = true)
    public Usuario obtenerInstructor(String correo) {

        if (correo == null || correo.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Debes iniciar sesión."
            );
        }

        String correoNormalizado = correo
                .trim()
                .toLowerCase(Locale.ROOT);

        Usuario instructor = usuarioRepository
                .findByCorreoAndActivoTrue(
                        correoNormalizado
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.FORBIDDEN,
                                "Instructor no autorizado."
                        )
                );

        if (instructor.getRol() != Rol.INSTRUCTOR) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "El usuario no tiene el rol de instructor."
            );
        }

        return instructor;
    }

    // ==========================================
    // OBTENER INFORMACION DEL PANEL
    // ==========================================

    @Transactional(readOnly = true)
    public ResumenPanel obtenerResumenPanel(
            String correo) {

        Usuario instructor =
                obtenerInstructor(correo);

        List<Curso> cursos =
                cursoInstructorService
                        .obtenerCursosAsignados(
                                instructor.getCorreo()
                        );

        List<ResumenCurso> cursosAsignados =
                new ArrayList<>();

        long totalModulos = 0;
        long totalLecciones = 0;
        long totalVideos = 0;

        // RECORRER LOS CURSOS ASIGNADOS

        for (Curso curso : cursos) {

            List<Modulo> modulos =
                    moduloRepository
                        .findByCurso_IdCursoOrderByOrdenAsc(
                                curso.getIdCurso()
                        );

            long leccionesCurso = 0;
            long videosCurso = 0;

            // RECORRER LOS MODULOS DEL CURSO

            for (Modulo modulo : modulos) {

                List<Unidad> unidades =
                        unidadRepository
                            .findByModulo_IdModuloOrderByOrdenAsc(
                                    modulo.getIdModulo()
                            );

                leccionesCurso += unidades.size();

                videosCurso += unidades.stream()
                        .filter(unidad ->
                                tieneArchivo(
                                        unidad.getVideoUrl()
                                )
                        )
                        .count();
            }

            totalModulos += modulos.size();

            totalLecciones += leccionesCurso;

            totalVideos += videosCurso;

            cursosAsignados.add(
                    new ResumenCurso(
                            curso.getIdCurso(),
                            curso.getNombre(),
                            curso.getDescripcion(),
                            curso.getCategoria(),
                            curso.getImagen(),
                            curso.getHoras(),
                            modulos.size(),
                            leccionesCurso,
                            videosCurso
                    )
            );
        }

        return new ResumenPanel(
                instructor.getNombreCompleto(),
                instructor.getCorreo(),
                cursosAsignados.size(),
                totalModulos,
                totalLecciones,
                totalVideos,
                List.copyOf(cursosAsignados)
        );
    }

    // ==========================================
    // OBTENER DETALLE DEL CURSO ASIGNADO
    // ==========================================

    @Transactional(readOnly = true)
    public DetalleCurso obtenerDetalleCurso(
            String correo,
            Long idCurso) {

        // Validar identificador del curso.

        if (idCurso == null || idCurso <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El identificador del curso no es válido."
            );
        }

        // Verificar que el usuario sea instructor.

        Usuario instructor =
                obtenerInstructor(correo);

        // Verificar que tenga permiso de gestion.

        cursoInstructorService.verificarPermisoGestion(
                instructor.getCorreo(),
                idCurso
        );

        // Obtener los cursos asignados.

        List<Curso> cursosAsignados =
                cursoInstructorService
                        .obtenerCursosAsignados(
                                instructor.getCorreo()
                        );

        // Localizar el curso seleccionado.

        Curso curso = cursosAsignados.stream()
                .filter(cursoAsignado ->
                        idCurso.equals(
                                cursoAsignado.getIdCurso()
                        )
                )
                .findFirst()
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.FORBIDDEN,
                                "No tienes asignado este curso."
                        )
                );

        // Obtener los modulos del curso.

        List<Modulo> modulos =
                moduloRepository
                        .findByCurso_IdCursoOrderByOrdenAsc(
                                idCurso
                        );

        List<DetalleModulo> modulosCurso =
                new ArrayList<>();

        long totalLecciones = 0;
        long totalVideos = 0;
        long totalDocumentos = 0;

        // Recorrer todos los modulos.

        for (Modulo modulo : modulos) {

            DetalleModulo detalleModulo =
                    convertirDetalleModulo(modulo);

            modulosCurso.add(detalleModulo);

            totalLecciones +=
                    detalleModulo.totalLecciones();

            totalVideos +=
                    detalleModulo.totalVideos();

            totalDocumentos +=
                    detalleModulo.totalDocumentos();
        }

        // Generar informacion completa del curso.

        return new DetalleCurso(
                instructor.getNombreCompleto(),
                instructor.getCorreo(),
                curso.getIdCurso(),
                curso.getNombre(),
                curso.getDescripcion(),
                curso.getCategoria(),
                curso.getImagen(),
                curso.getHoras(),
                modulosCurso.size(),
                totalLecciones,
                totalVideos,
                totalDocumentos,
                List.copyOf(modulosCurso)
        );
    }

    // ==========================================
    // OBTENER DETALLE DE CADA MODULO
    // ==========================================

    private DetalleModulo convertirDetalleModulo(
            Modulo modulo) {

        List<Unidad> unidades =
                unidadRepository
                        .findByModulo_IdModuloOrderByOrdenAsc(
                                modulo.getIdModulo()
                        );

        List<DetalleLeccion> lecciones =
                new ArrayList<>();

        long totalVideos = 0;
        long totalDocumentos = 0;

        int mayorOrden = 0;

        for (Unidad unidad : unidades) {

            boolean videoDisponible =
                    tieneArchivo(
                            unidad.getVideoUrl()
                    );

            boolean documentoDisponible =
                    tieneArchivo(
                            unidad.getMaterialUrl()
                    );

            if (videoDisponible) {

                totalVideos++;
            }

            if (documentoDisponible) {

                totalDocumentos++;
            }

            if (unidad.getOrden() != null
                    && unidad.getOrden() > mayorOrden) {

                mayorOrden = unidad.getOrden();
            }

            lecciones.add(
                    new DetalleLeccion(
                            unidad.getIdUnidad(),
                            unidad.getTitulo(),
                            unidad.getContenido(),
                            unidad.getOrden(),
                            videoDisponible,
                            documentoDisponible
                    )
            );
        }

        // Calcular el orden sugerido para
        // la siguiente leccion.

        Integer siguienteOrden =
                mayorOrden == Integer.MAX_VALUE
                        ? null
                        : mayorOrden + 1;

        return new DetalleModulo(
                modulo.getIdModulo(),
                modulo.getNombre(),
                modulo.getDescripcion(),
                modulo.getOrden(),
                modulo.getHoras(),
                lecciones.size(),
                totalVideos,
                totalDocumentos,
                siguienteOrden,
                List.copyOf(lecciones)
        );
    }

    // ==========================================
    // VERIFICAR REFERENCIA DE ARCHIVO
    // ==========================================

    private boolean tieneArchivo(
            String archivo) {

        return archivo != null
                && !archivo.isBlank();
    }

    // ==========================================
    // INFORMACION INDIVIDUAL DE CADA CURSO
    // ==========================================

    public record ResumenCurso(

            Long idCurso,

            String nombre,

            String descripcion,

            String categoria,

            String imagen,

            Integer horas,

            long totalModulos,

            long totalLecciones,

            long totalVideos

    ) {}

    // ==========================================
    // INFORMACION GENERAL DEL PANEL
    // ==========================================

    public record ResumenPanel(

            String nombreCompleto,

            String correo,

            long totalCursos,

            long totalModulos,

            long totalLecciones,

            long totalVideos,

            List<ResumenCurso> cursos

    ) {}

    // ==========================================
    // DETALLE COMPLETO DEL CURSO
    // ==========================================

    public record DetalleCurso(

            String nombreCompleto,

            String correo,

            Long idCurso,

            String nombre,

            String descripcion,

            String categoria,

            String imagen,

            Integer horas,

            long totalModulos,

            long totalLecciones,

            long totalVideos,

            long totalDocumentos,

            List<DetalleModulo> modulos

    ) {}

    // ==========================================
    // DETALLE DE CADA MODULO
    // ==========================================

    public record DetalleModulo(

            Long idModulo,

            String nombre,

            String descripcion,

            Integer orden,

            Integer horas,

            long totalLecciones,

            long totalVideos,

            long totalDocumentos,

            Integer siguienteOrden,

            List<DetalleLeccion> lecciones

    ) {}

    // ==========================================
    // DETALLE DE CADA LECCION
    // ==========================================

    public record DetalleLeccion(

            Long idUnidad,

            String titulo,

            String contenido,

            Integer orden,

            boolean videoDisponible,

            boolean documentoDisponible

    ) {}
}