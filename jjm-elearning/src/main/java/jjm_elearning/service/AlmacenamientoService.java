package jjm_elearning.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AlmacenamientoService {

    private static final Logger LOGGER =
        LoggerFactory.getLogger(AlmacenamientoService.class);

    private static final String UUID =
        "[0-9a-fA-F]{8}-"
        + "[0-9a-fA-F]{4}-"
        + "[0-9a-fA-F]{4}-"
        + "[0-9a-fA-F]{4}-"
        + "[0-9a-fA-F]{12}";

    private static final Pattern PATRON_VIDEO =
        Pattern.compile(UUID + "\\.mp4");

    private static final Pattern PATRON_DOCUMENTO =
        Pattern.compile(UUID + "\\.pdf");

    private final Path rutaAlmacenamiento;

    public AlmacenamientoService(
            @Value("${jjm.almacenamiento.ruta:./almacenamiento}")
            String rutaAlmacenamiento) {

        this.rutaAlmacenamiento =
            Paths.get(rutaAlmacenamiento)
                .toAbsolutePath()
                .normalize();
    }

    public Resource obtenerVideo(String nombreArchivo) {

        return obtenerArchivo(
            "videos",
            nombreArchivo,
            PATRON_VIDEO
        );
    }

    public Resource obtenerDocumento(String nombreArchivo) {

        return obtenerArchivo(
            "documentos",
            nombreArchivo,
            PATRON_DOCUMENTO
        );
    }

    private Resource obtenerArchivo(
            String carpeta,
            String nombreArchivo,
            Pattern patron) {

        if (nombreArchivo == null
                || nombreArchivo.isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "No existe material educativo asociado."
            );
        }

        if (!patron.matcher(nombreArchivo).matches()) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Nombre de archivo no permitido."
            );
        }

        try {

            if (!Files.isDirectory(
                    rutaAlmacenamiento,
                    LinkOption.NOFOLLOW_LINKS)) {

                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Almacenamiento no disponible."
                );
            }

            Path rutaBaseReal =
                rutaAlmacenamiento.toRealPath();

            Path directorio =
                rutaBaseReal.resolve(carpeta).normalize();

            if (!directorio.startsWith(rutaBaseReal)
                    || Files.isSymbolicLink(directorio)) {

                throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Directorio no permitido."
                );
            }

            if (!Files.isDirectory(
                    directorio,
                    LinkOption.NOFOLLOW_LINKS)) {

                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Directorio no disponible."
                );
            }

            Path directorioReal =
                directorio.toRealPath();

            if (!directorioReal.startsWith(rutaBaseReal)) {

                throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Directorio fuera del almacenamiento."
                );
            }

            Path archivo =
                directorioReal
                    .resolve(nombreArchivo)
                    .normalize();

            if (!archivo.startsWith(directorioReal)
                    || Files.isSymbolicLink(archivo)) {

                throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Ruta de archivo no permitida."
                );
            }

            if (!Files.isRegularFile(
                    archivo,
                    LinkOption.NOFOLLOW_LINKS)) {

                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "El material educativo no existe."
                );
            }

            Path archivoReal =
                archivo.toRealPath();

            if (!archivoReal.startsWith(directorioReal)) {

                throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Archivo fuera del almacenamiento."
                );
            }

            if (!Files.isReadable(archivoReal)
                    || Files.size(archivoReal) <= 0) {

                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "El material educativo no esta disponible."
                );
            }

            Resource recurso =
                new FileSystemResource(archivoReal);

            if (!recurso.exists()
                    || !recurso.isReadable()) {

                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No fue posible obtener el material."
                );
            }

            return recurso;

        } catch (IOException exception) {

            LOGGER.error(
                "Error al consultar material educativo.",
                exception
            );

            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "No fue posible consultar el material educativo."
            );
        }
    }
}