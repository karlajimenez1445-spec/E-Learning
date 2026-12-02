package jjm_elearning.service;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import jjm_elearning.model.Unidad;
import jjm_elearning.repository.UnidadRepository;

@Service
public class MaterialEducativoService {

    private final AprendizajeService aprendizajeService;

    private final UnidadRepository unidadRepository;

    private final AlmacenamientoService almacenamientoService;

    public MaterialEducativoService(
            AprendizajeService aprendizajeService,
            UnidadRepository unidadRepository,
            AlmacenamientoService almacenamientoService) {

        this.aprendizajeService = aprendizajeService;

        this.unidadRepository = unidadRepository;

        this.almacenamientoService = almacenamientoService;
    }

    // ==========================================
    // OBTENER VIDEO EDUCATIVO
    // ==========================================

    @Transactional(readOnly = true)
    public Resource obtenerVideo(
            String correo,
            Long idCurso,
            Long idModulo,
            Long idUnidad) {

        Unidad unidad = verificarAccesoUnidad(
            correo,
            idCurso,
            idModulo,
            idUnidad
        );

        return almacenamientoService.obtenerVideo(
            unidad.getVideoUrl()
        );
    }

    // ==========================================
    // OBTENER DOCUMENTO EDUCATIVO
    // ==========================================

    @Transactional(readOnly = true)
    public Resource obtenerDocumento(
            String correo,
            Long idCurso,
            Long idModulo,
            Long idUnidad) {

        Unidad unidad = verificarAccesoUnidad(
            correo,
            idCurso,
            idModulo,
            idUnidad
        );

        return almacenamientoService.obtenerDocumento(
            unidad.getMaterialUrl()
        );
    }

    // ==========================================
    // VERIFICAR ACCESO A LA UNIDAD
    // ==========================================

    private Unidad verificarAccesoUnidad(
            String correo,
            Long idCurso,
            Long idModulo,
            Long idUnidad) {

        if (correo == null || correo.isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Debes iniciar sesion."
            );
        }

        validarIdentificador(idCurso, "curso");

        validarIdentificador(idModulo, "modulo");

        validarIdentificador(idUnidad, "unidad");

        aprendizajeService.obtenerModulo(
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