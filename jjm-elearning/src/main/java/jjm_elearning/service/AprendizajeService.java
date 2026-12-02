package jjm_elearning.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import jjm_elearning.model.Curso;
import jjm_elearning.model.Modulo;
import jjm_elearning.model.Unidad;
import jjm_elearning.model.Usuario;

import jjm_elearning.repository.ModuloRepository;
import jjm_elearning.repository.UnidadRepository;

@Service
public class AprendizajeService {

    private final CompraService compraService;

    private final ModuloRepository moduloRepository;

    private final UnidadRepository unidadRepository;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public AprendizajeService(
            CompraService compraService,
            ModuloRepository moduloRepository,
            UnidadRepository unidadRepository) {

        this.compraService = compraService;

        this.moduloRepository = moduloRepository;

        this.unidadRepository = unidadRepository;

    }

    // ==========================================
    // VERIFICAR ACCESO AL CURSO
    // ==========================================

    @Transactional(readOnly = true)
    public Curso verificarAcceso(
            String correo,
            Long idCurso) {

        validarIdentificador(idCurso, "curso");

        Usuario estudiante =
            compraService.obtenerEstudiante(correo);

        boolean tieneAcceso =
            compraService.cursoAdquirido(
                estudiante.getIdUsuario(),
                idCurso
            );

        if (!tieneAcceso) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "No tienes acceso a este curso."
            );

        }

        return compraService.obtenerCurso(idCurso);

    }

    // ==========================================
    // OBTENER MODULOS DEL CURSO
    // ==========================================

    @Transactional(readOnly = true)
    public List<Modulo> obtenerModulos(
            String correo,
            Long idCurso) {

        verificarAcceso(correo, idCurso);

        return moduloRepository
            .findByCurso_IdCursoOrderByOrdenAsc(
                idCurso
            );

    }

    // ==========================================
    // OBTENER UN MODULO ESPECIFICO
    // ==========================================

    @Transactional(readOnly = true)
    public Modulo obtenerModulo(
            String correo,
            Long idCurso,
            Long idModulo) {

        validarIdentificador(idModulo, "modulo");

        verificarAcceso(correo, idCurso);

        return moduloRepository
            .findByIdModuloAndCurso_IdCurso(
                idModulo,
                idCurso
            )
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "El modulo no pertenece al curso."
                )
            );

    }

    // ==========================================
    // OBTENER EL PRIMER MODULO
    // ==========================================

    @Transactional(readOnly = true)
    public Modulo obtenerPrimerModulo(
            String correo,
            Long idCurso) {

        verificarAcceso(correo, idCurso);

        return moduloRepository
            .findFirstByCurso_IdCursoOrderByOrdenAsc(
                idCurso
            )
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "El curso no tiene modulos disponibles."
                )
            );

    }

    // ==========================================
    // CONTAR MODULOS DEL CURSO
    // ==========================================

    @Transactional(readOnly = true)
    public long contarModulos(
            String correo,
            Long idCurso) {

        verificarAcceso(correo, idCurso);

        return moduloRepository
            .countByCurso_IdCurso(idCurso);

    }

    // ==========================================
    // OBTENER LECCIONES DEL MODULO
    // ==========================================

    @Transactional(readOnly = true)
    public List<Unidad> obtenerLecciones(
            String correo,
            Long idCurso,
            Long idModulo) {

        obtenerModulo(
            correo,
            idCurso,
            idModulo
        );

        return unidadRepository
            .findByModulo_IdModuloOrderByOrdenAsc(
                idModulo
            );

    }

    // ==========================================
    // OBTENER UNA LECCION ESPECIFICA
    // ==========================================

    @Transactional(readOnly = true)
    public Unidad obtenerLeccion(
            String correo,
            Long idCurso,
            Long idModulo,
            Long idUnidad) {

        validarIdentificador(idUnidad, "leccion");

        obtenerModulo(
            correo,
            idCurso,
            idModulo
        );

        return unidadRepository
            .findByIdUnidadAndModulo_IdModulo(
                idUnidad,
                idModulo
            )
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "La leccion no pertenece al modulo."
                )
            );

    }

    // ==========================================
    // OBTENER LA PRIMERA LECCION
    // ==========================================

    @Transactional(readOnly = true)
    public Unidad obtenerPrimeraLeccion(
            String correo,
            Long idCurso,
            Long idModulo) {

        obtenerModulo(
            correo,
            idCurso,
            idModulo
        );

        return unidadRepository
            .findFirstByModulo_IdModuloOrderByOrdenAsc(
                idModulo
            )
            .orElse(null);

    }

    // ==========================================
    // CONTAR LECCIONES DEL MODULO
    // ==========================================

    @Transactional(readOnly = true)
    public long contarLecciones(
            String correo,
            Long idCurso,
            Long idModulo) {

        obtenerModulo(
            correo,
            idCurso,
            idModulo
        );

        return unidadRepository
            .countByModulo_IdModulo(idModulo);

    }

    // ==========================================
    // OBTENER LECCION ANTERIOR
    // ==========================================

    @Transactional(readOnly = true)
    public Unidad obtenerLeccionAnterior(
            String correo,
            Long idCurso,
            Long idModulo,
            Long idUnidad) {

        Unidad leccionActual =
            obtenerLeccion(
                correo,
                idCurso,
                idModulo,
                idUnidad
            );

        List<Unidad> lecciones =
            obtenerLecciones(
                correo,
                idCurso,
                idModulo
            );

        for (int i = 0; i < lecciones.size(); i++) {

            if (lecciones.get(i)
                    .getIdUnidad()
                    .equals(leccionActual.getIdUnidad())) {

                if (i > 0) {

                    return lecciones.get(i - 1);

                }

                return null;

            }

        }

        return null;

    }

    // ==========================================
    // OBTENER SIGUIENTE LECCION
    // ==========================================

    @Transactional(readOnly = true)
    public Unidad obtenerSiguienteLeccion(
            String correo,
            Long idCurso,
            Long idModulo,
            Long idUnidad) {

        Unidad leccionActual =
            obtenerLeccion(
                correo,
                idCurso,
                idModulo,
                idUnidad
            );

        List<Unidad> lecciones =
            obtenerLecciones(
                correo,
                idCurso,
                idModulo
            );

        for (int i = 0; i < lecciones.size(); i++) {

            if (lecciones.get(i)
                    .getIdUnidad()
                    .equals(leccionActual.getIdUnidad())) {

                if (i < lecciones.size() - 1) {

                    return lecciones.get(i + 1);

                }

                return null;

            }

        }

        return null;

    }

    // ==========================================
    // VERIFICAR DISPONIBILIDAD DE VIDEO
    // ==========================================

    public boolean tieneVideo(Unidad unidad) {

        return unidad != null
            && unidad.getVideoUrl() != null
            && !unidad.getVideoUrl().isBlank();

    }

    // ==========================================
    // VERIFICAR DISPONIBILIDAD DE DOCUMENTO
    // ==========================================

    public boolean tieneDocumento(Unidad unidad) {

        return unidad != null
            && unidad.getMaterialUrl() != null
            && !unidad.getMaterialUrl().isBlank();

    }

    // ==========================================
    // VALIDAR IDENTIFICADORES
    // ==========================================

    private void validarIdentificador(
            Long identificador,
            String nombre) {

        if (identificador == null
                || identificador <= 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Identificador de " + nombre + " no valido."
            );

        }

    }

}