package jjm_elearning.controller;

import java.security.Principal;

import org.springframework.core.io.Resource;

import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.server.ResponseStatusException;

import jjm_elearning.service.MaterialEducativoService;

@RestController
@RequestMapping("/estudiante/material")
public class MaterialEducativoController {

    private final MaterialEducativoService materialEducativoService;

    public MaterialEducativoController(
            MaterialEducativoService materialEducativoService) {

        this.materialEducativoService =
            materialEducativoService;
    }

    // ==========================================
    // REPRODUCIR VIDEO MP4
    // ==========================================

    @GetMapping(
        value = "/{idCurso}/{idModulo}/{idUnidad}/video",
        produces = "video/mp4"
    )
    public ResponseEntity<Resource> reproducirVideo(
            @PathVariable("idCurso") Long idCurso,
            @PathVariable("idModulo") Long idModulo,
            @PathVariable("idUnidad") Long idUnidad,
            Principal principal) {

        String correo = obtenerCorreo(principal);

        Resource video =
            materialEducativoService.obtenerVideo(
                correo,
                idCurso,
                idModulo,
                idUnidad
            );

        return ResponseEntity.ok()

            .contentType(
                MediaType.parseMediaType("video/mp4")
            )

            .cacheControl(CacheControl.noStore())

            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.inline()
                    .filename("video.mp4")
                    .build()
                    .toString()
            )

            .header(
                "X-Content-Type-Options",
                "nosniff"
            )

            .body(video);
    }

    // ==========================================
    // VISUALIZAR DOCUMENTO PDF
    // ==========================================

    @GetMapping(
        value = "/{idCurso}/{idModulo}/{idUnidad}/documento",
        produces = MediaType.APPLICATION_PDF_VALUE
    )
    public ResponseEntity<Resource> visualizarDocumento(
            @PathVariable("idCurso") Long idCurso,
            @PathVariable("idModulo") Long idModulo,
            @PathVariable("idUnidad") Long idUnidad,
            Principal principal) {

        String correo = obtenerCorreo(principal);

        Resource documento =
            materialEducativoService.obtenerDocumento(
                correo,
                idCurso,
                idModulo,
                idUnidad
            );

        return ResponseEntity.ok()

            .contentType(MediaType.APPLICATION_PDF)

            .cacheControl(CacheControl.noStore())

            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.inline()
                    .filename("documento.pdf")
                    .build()
                    .toString()
            )

            .header(
                "X-Content-Type-Options",
                "nosniff"
            )

            .body(documento);
    }

    // ==========================================
    // OBTENER USUARIO AUTENTICADO
    // ==========================================

    private String obtenerCorreo(Principal principal) {

        if (principal == null
                || principal.getName() == null
                || principal.getName().isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Debes iniciar sesion."
            );
        }

        return principal.getName();
    }
}