package jjm_elearning.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.LinkOption;

import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CargaVideoService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    CargaVideoService.class
            );

    private static final int TAMANO_BUFFER = 8192;

    private static final Pattern PATRON_VIDEO =
            Pattern.compile(
                    "[0-9a-fA-F]{8}-"
                    + "[0-9a-fA-F]{4}-"
                    + "[0-9a-fA-F]{4}-"
                    + "[0-9a-fA-F]{4}-"
                    + "[0-9a-fA-F]{12}\\.mp4"
            );

    private final Path rutaPrincipal;

    private final long maxBytes;

    private final CursoInstructorService
            cursoInstructorService;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public CargaVideoService(
            @Value("${jjm.almacenamiento.ruta}")
            String rutaAlmacenamiento,

            @Value("${jjm.videos.max-bytes:524288000}")
            long maxBytes,

            CursoInstructorService cursoInstructorService) {

        if (rutaAlmacenamiento == null
                || rutaAlmacenamiento.isBlank()) {

            throw new IllegalArgumentException(
                    "La ruta de almacenamiento es obligatoria."
            );
        }

        if (maxBytes <= 0) {

            throw new IllegalArgumentException(
                    "El tamaño máximo del video debe ser positivo."
            );
        }

        this.rutaPrincipal = Path
                .of(rutaAlmacenamiento)
                .toAbsolutePath()
                .normalize();

        this.maxBytes = maxBytes;

        this.cursoInstructorService =
                cursoInstructorService;
    }

    // ==========================================
    // GUARDAR VIDEO
    // ==========================================

    public String guardarVideo(
            String correo,
            Long idCurso,
            MultipartFile archivo) {

        // Solo instructores activos con cursos
        // asignados pueden guardar videos.

        cursoInstructorService.verificarPermisoGestion(
                correo,
                idCurso
        );

        // Validar el archivo recibido.

        validarVideo(archivo);

        // Generar un nombre único.

        String nombreArchivo =
                UUID.randomUUID().toString() + ".mp4";

        Path archivoTemporal = null;

        try {

            Path carpetaVideos =
                    obtenerCarpetaSegura("videos");

            Path carpetaTemporales =
                    obtenerCarpetaSegura("temporales");

            Path destino = carpetaVideos
                    .resolve(nombreArchivo)
                    .normalize();

            if (!destino.startsWith(carpetaVideos)) {

                throw new IOException(
                        "Destino no permitido."
                );
            }

            // Evitar sobrescribir archivos existentes.

            if (Files.exists(
                    destino,
                    LinkOption.NOFOLLOW_LINKS)) {

                throw new IOException(
                        "El nombre del archivo ya existe."
                );
            }

            // Crear un archivo temporal.

            archivoTemporal = Files.createTempFile(
                    carpetaTemporales,
                    "video-",
                    ".tmp"
            );

            // Guardar el video por bloques.

            long totalBytes = copiarVideo(
                    archivo,
                    archivoTemporal
            );

            // Comprobar el tamaño real del archivo.

            long tamanoGuardado =
                    Files.size(archivoTemporal);

            if (tamanoGuardado <= 0
                    || tamanoGuardado != totalBytes
                    || tamanoGuardado != archivo.getSize()
                    || tamanoGuardado > maxBytes) {

                throw new IOException(
                        "El archivo guardado no es válido."
                );
            }

            // Verificar nuevamente la cabecera
            // del archivo almacenado.

            try (InputStream entrada =
                         Files.newInputStream(
                                 archivoTemporal)) {

                verificarCabeceraMP4(entrada);
            }

            // Mover el video a su carpeta definitiva.
            // No se permite reemplazar archivos.

            Files.move(
                    archivoTemporal,
                    destino
            );

            LOGGER.info(
                    "Video almacenado correctamente. "
                            + "Curso: {}, archivo: {}, bytes: {}",
                    idCurso,
                    nombreArchivo,
                    tamanoGuardado
            );

            return nombreArchivo;

        } catch (IOException e) {

            LOGGER.error(
                    "Error al guardar un video del curso {}",
                    idCurso,
                    e
            );

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo guardar el video.",
                    e
            );

        } finally {

            limpiarArchivoTemporal(
                    archivoTemporal
            );
        }
    }

    // ==========================================
    // COPIAR VIDEO POR BLOQUES
    // ==========================================

    private long copiarVideo(
            MultipartFile archivo,
            Path archivoTemporal) throws IOException {

        long totalBytes = 0;

        try (InputStream entrada =
                     archivo.getInputStream();

             OutputStream salida =
                     Files.newOutputStream(
                             archivoTemporal)) {

            byte[] buffer =
                    new byte[TAMANO_BUFFER];

            int bytesLeidos;

            while ((bytesLeidos =
                    entrada.read(buffer)) != -1) {

                // Comprobar el límite antes de escribir.

                if (bytesLeidos > maxBytes - totalBytes) {

                    throw new ResponseStatusException(
                            HttpStatus.CONTENT_TOO_LARGE,
                            "El video supera el límite permitido."
                    );
                }

                salida.write(
                        buffer,
                        0,
                        bytesLeidos
                );

                totalBytes += bytesLeidos;
            }
        }

        return totalBytes;
    }

    // ==========================================
    // VERIFICAR CARPETA DE ALMACENAMIENTO
    // ==========================================

    private Path obtenerCarpetaSegura(
            String nombreCarpeta) throws IOException {

        // Solo se permiten las carpetas necesarias
        // para este servicio.

        if (!"videos".equals(nombreCarpeta)
                && !"temporales".equals(nombreCarpeta)) {

            throw new IOException(
                    "Carpeta de almacenamiento no permitida."
            );
        }

        Files.createDirectories(rutaPrincipal);

        Path raizReal =
                rutaPrincipal.toRealPath();

        Path carpeta = raizReal
                .resolve(nombreCarpeta)
                .normalize();

        if (!carpeta.startsWith(raizReal)) {

            throw new IOException(
                    "Ruta de almacenamiento no permitida."
            );
        }

        // Rechazar enlaces simbólicos.

        if (Files.isSymbolicLink(carpeta)) {

            throw new IOException(
                    "No se permiten enlaces simbólicos."
            );
        }

        Files.createDirectories(carpeta);

        Path carpetaReal =
                carpeta.toRealPath();

        if (!carpetaReal.equals(carpeta)
                || !carpetaReal.startsWith(raizReal)
                || !Files.isDirectory(
                        carpetaReal,
                        LinkOption.NOFOLLOW_LINKS)) {

            throw new IOException(
                    "Carpeta de almacenamiento no válida."
            );
        }

        return carpetaReal;
    }

    // ==========================================
    // ELIMINAR VIDEO ALMACENADO
    // ==========================================

    // Método interno para limpiar archivos cuando
    // falla una transacción de la base de datos.
    //
    // No debe exponerse directamente mediante
    // un controlador HTTP.

    void eliminarVideo(String nombreArchivo) {

        if (nombreArchivo == null
                || nombreArchivo.isBlank()) {

            return;
        }

        // Aceptar únicamente nombres UUID
        // generados por el sistema.

        if (!PATRON_VIDEO
                .matcher(nombreArchivo)
                .matches()) {

            throw new IllegalArgumentException(
                    "Nombre de video no permitido."
            );
        }

        try {

            Path carpetaVideos =
                    obtenerCarpetaSegura("videos");

            Path archivo = carpetaVideos
                    .resolve(nombreArchivo)
                    .normalize();

            if (!archivo.startsWith(carpetaVideos)) {

                throw new IOException(
                        "Ruta de archivo no permitida."
                );
            }

            if (Files.isSymbolicLink(archivo)) {

                throw new IOException(
                        "No se permite eliminar enlaces simbólicos."
                );
            }

            if (Files.exists(
                    archivo,
                    LinkOption.NOFOLLOW_LINKS)

                    && !Files.isRegularFile(
                            archivo,
                            LinkOption.NOFOLLOW_LINKS)) {

                throw new IOException(
                        "El archivo no es un video regular."
                );
            }

            boolean eliminado =
                    Files.deleteIfExists(archivo);

            if (eliminado) {

                LOGGER.info(
                        "Video eliminado del almacenamiento: {}",
                        nombreArchivo
                );
            }

        } catch (IOException e) {

            LOGGER.error(
                    "No se pudo eliminar el video: {}",
                    nombreArchivo,
                    e
            );

            throw new IllegalStateException(
                    "No se pudo eliminar el video.",
                    e
            );
        }
    }

    // ==========================================
    // VALIDAR VIDEO
    // ==========================================

    private void validarVideo(
            MultipartFile archivo) {

        if (archivo == null || archivo.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debes seleccionar un video."
            );
        }

        if (archivo.getSize() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El video está vacío."
            );
        }

        if (archivo.getSize() > maxBytes) {

            throw new ResponseStatusException(
                    HttpStatus.CONTENT_TOO_LARGE,
                    "El video supera el tamaño permitido."
            );
        }

        String nombreOriginal =
                archivo.getOriginalFilename();

        if (nombreOriginal == null
                || nombreOriginal.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El archivo no tiene nombre."
            );
        }

        // Validar la extensión del archivo.

        if (!nombreOriginal
                .toLowerCase(Locale.ROOT)
                .endsWith(".mp4")) {

            throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "Solo se permiten videos MP4."
            );
        }

        // Validar la cabecera del archivo.

        try (InputStream entrada =
                     archivo.getInputStream()) {

            verificarCabeceraMP4(entrada);

        } catch (IOException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se pudo leer el video.",
                    e
            );
        }
    }

    // ==========================================
    // VERIFICAR CABECERA MP4
    // ==========================================

    private void verificarCabeceraMP4(
            InputStream entrada) throws IOException {

        byte[] cabecera =
                entrada.readNBytes(16);

        boolean formatoValido =
                cabecera.length >= 16
                && cabecera[4] == 'f'
                && cabecera[5] == 't'
                && cabecera[6] == 'y'
                && cabecera[7] == 'p';

        if (!formatoValido) {

            throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "El archivo no tiene una cabecera MP4 válida."
            );
        }
    }

    // ==========================================
    // LIMPIAR ARCHIVO TEMPORAL
    // ==========================================

    private void limpiarArchivoTemporal(
            Path archivoTemporal) {

        if (archivoTemporal == null) {

            return;
        }

        try {

            Files.deleteIfExists(
                    archivoTemporal
            );

        } catch (IOException e) {

            LOGGER.warn(
                    "No se pudo limpiar el archivo temporal: {}",
                    archivoTemporal.getFileName(),
                    e
            );
        }
    }
}