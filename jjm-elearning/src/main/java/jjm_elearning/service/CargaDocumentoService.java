
package jjm_elearning.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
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
public class CargaDocumentoService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(CargaDocumentoService.class);

    private static final int TAMANO_BUFFER = 8192;

    private static final Pattern NOMBRE_PDF_VALIDO =
            Pattern.compile(
                    "^[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-"
                    + "[a-f0-9]{4}-[a-f0-9]{12}\\.pdf$"
            );

    private final Path rutaAlmacenamiento;

    private final long maxBytes;

    private final CursoInstructorService cursoInstructorService;

    public CargaDocumentoService(
            @Value("${jjm.almacenamiento.ruta:./almacenamiento}")
            String rutaAlmacenamiento,

            @Value("${jjm.documentos.max-bytes:52428800}")
            long maxBytes,

            CursoInstructorService cursoInstructorService
    ) {

        if (rutaAlmacenamiento == null
                || rutaAlmacenamiento.isBlank()) {

            throw new IllegalArgumentException(
                    "La ruta de almacenamiento no es valida."
            );
        }

        if (maxBytes <= 0) {

            throw new IllegalArgumentException(
                    "El limite de documentos debe ser mayor que cero."
            );
        }

        this.rutaAlmacenamiento = Path
                .of(rutaAlmacenamiento)
                .toAbsolutePath()
                .normalize();

        this.maxBytes = maxBytes;

        this.cursoInstructorService =
                cursoInstructorService;
    }

    // ==========================================
    // GUARDAR DOCUMENTO PDF
    // ==========================================

    public String guardarDocumento(
            String correo,
            Long idCurso,
            MultipartFile archivo
    ) {

        if (idCurso == null || idCurso <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El identificador del curso no es valido."
            );
        }

        cursoInstructorService.verificarPermisoGestion(
                correo,
                idCurso
        );

        validarDocumento(archivo);

        String nombreArchivo =
                UUID.randomUUID().toString() + ".pdf";

        Path archivoTemporal = null;

        try {

            Path carpetaDocumentos =
                    obtenerCarpetaSegura("documentos");

            Path carpetaTemporales =
                    obtenerCarpetaSegura("temporales");

            Path destino = carpetaDocumentos
                    .resolve(nombreArchivo)
                    .normalize();

            if (!destino.startsWith(carpetaDocumentos)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La ruta del documento no es valida."
                );
            }

            if (Files.exists(
                    destino,
                    LinkOption.NOFOLLOW_LINKS
            )) {

                throw new IOException(
                        "El archivo de destino ya existe."
                );
            }

            archivoTemporal = Files.createTempFile(
                    carpetaTemporales,
                    "documento-",
                    ".tmp"
            );

            long bytesCopiados = copiarDocumento(
                    archivo,
                    archivoTemporal
            );

            if (bytesCopiados != archivo.getSize()
                    || Files.size(archivoTemporal)
                    != bytesCopiados) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El documento no se recibio completamente."
                );
            }

            try (InputStream entrada =
                    Files.newInputStream(archivoTemporal)) {

                verificarCabeceraPDF(entrada);
            }

            Files.move(
                    archivoTemporal,
                    destino
            );

            archivoTemporal = null;

            LOGGER.info(
                    "Documento PDF almacenado correctamente: {}",
                    nombreArchivo
            );

            return nombreArchivo;

        } catch (IOException e) {

            LOGGER.error(
                    "Error al almacenar el documento PDF.",
                    e
            );

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No fue posible almacenar el documento PDF.",
                    e
            );

        } finally {

            limpiarArchivoTemporal(archivoTemporal);
        }
    }

    // ==========================================
    // VALIDAR DOCUMENTO
    // ==========================================

    private void validarDocumento(
            MultipartFile archivo
    ) {

        if (archivo == null || archivo.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debes seleccionar un documento PDF."
            );
        }

        if (archivo.getSize() > maxBytes) {

            throw new ResponseStatusException(
                    HttpStatus.CONTENT_TOO_LARGE,
                    "El documento supera el tamano maximo permitido."
            );
        }

        String nombreOriginal =
                archivo.getOriginalFilename();

        if (nombreOriginal == null
                || nombreOriginal.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El nombre del documento no es valido."
            );
        }

        String nombreNormalizado =
                nombreOriginal.toLowerCase(Locale.ROOT);

        if (!nombreNormalizado.endsWith(".pdf")) {

            throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "Solamente se permiten documentos PDF."
            );
        }

        try (InputStream entrada =
                archivo.getInputStream()) {

            verificarCabeceraPDF(entrada);

        } catch (IOException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No fue posible leer el documento.",
                    e
            );
        }
    }

    // ==========================================
    // VERIFICAR CABECERA PDF
    // ==========================================

    private void verificarCabeceraPDF(
            InputStream entrada
    ) throws IOException {

        byte[] cabecera = entrada.readNBytes(5);

        boolean formatoValido =
                cabecera.length == 5
                && cabecera[0] == '%'
                && cabecera[1] == 'P'
                && cabecera[2] == 'D'
                && cabecera[3] == 'F'
                && cabecera[4] == '-';

        if (!formatoValido) {

            throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "El archivo no tiene una cabecera PDF valida."
            );
        }
    }

    // ==========================================
    // COPIAR DOCUMENTO AL ALMACENAMIENTO
    // ==========================================

    private long copiarDocumento(
            MultipartFile archivo,
            Path destino
    ) throws IOException {

        long totalBytes = 0;

        byte[] buffer = new byte[TAMANO_BUFFER];

        try (
                InputStream entrada =
                        archivo.getInputStream();

                OutputStream salida =
                        Files.newOutputStream(
                                destino,
                                StandardOpenOption.WRITE,
                                StandardOpenOption.TRUNCATE_EXISTING
                        )
        ) {

            int bytesLeidos;

            while ((bytesLeidos =
                    entrada.read(buffer)) != -1) {

                if (bytesLeidos > maxBytes - totalBytes) {

                    throw new ResponseStatusException(
                            HttpStatus.CONTENT_TOO_LARGE,
                            "El documento supera el limite permitido."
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

        if (totalBytes == 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El documento esta vacio."
            );
        }

        return totalBytes;
    }

    // ==========================================
    // OBTENER CARPETA SEGURA
    // ==========================================

    private Path obtenerCarpetaSegura(
            String nombreCarpeta
    ) throws IOException {

        Files.createDirectories(rutaAlmacenamiento);

        if (Files.isSymbolicLink(rutaAlmacenamiento)) {

            throw new IOException(
                    "La ruta de almacenamiento no es segura."
            );
        }

        Path rutaReal =
                rutaAlmacenamiento.toRealPath();

        Path carpeta = rutaReal
                .resolve(nombreCarpeta)
                .normalize();

        if (!carpeta.startsWith(rutaReal)) {

            throw new IOException(
                    "La carpeta esta fuera del almacenamiento."
            );
        }

        Files.createDirectories(carpeta);

        if (Files.isSymbolicLink(carpeta)) {

            throw new IOException(
                    "No se permiten enlaces simbolicos."
            );
        }

        Path carpetaReal =
                carpeta.toRealPath();

        if (!carpetaReal.equals(carpeta)
                || !carpetaReal.startsWith(rutaReal)) {

            throw new IOException(
                    "La carpeta de almacenamiento no es valida."
            );
        }

        return carpetaReal;
    }

    // ==========================================
    // ELIMINAR DOCUMENTO
    // USO INTERNO DEL SERVICIO
    // ==========================================

    void eliminarDocumento(
            String nombreArchivo
    ) {

        if (nombreArchivo == null
                || !NOMBRE_PDF_VALIDO
                        .matcher(nombreArchivo)
                        .matches()) {

            throw new IllegalArgumentException(
                    "El nombre del documento no es valido."
            );
        }

        try {

            Path carpetaDocumentos =
                    obtenerCarpetaSegura("documentos");

            Path archivo = carpetaDocumentos
                    .resolve(nombreArchivo)
                    .normalize();

            if (!archivo.startsWith(carpetaDocumentos)) {

                throw new IOException(
                        "La ruta del documento no es segura."
                );
            }

            if (Files.exists(
                    archivo,
                    LinkOption.NOFOLLOW_LINKS
            )) {

                if (Files.isSymbolicLink(archivo)
                        || !Files.isRegularFile(
                                archivo,
                                LinkOption.NOFOLLOW_LINKS
                        )) {

                    throw new IOException(
                            "El documento no es un archivo regular."
                    );
                }

                Files.deleteIfExists(archivo);

                LOGGER.info(
                        "Documento PDF eliminado: {}",
                        nombreArchivo
                );
            }

        } catch (IOException e) {

            LOGGER.error(
                    "No fue posible eliminar el documento: {}",
                    nombreArchivo,
                    e
            );

            throw new IllegalStateException(
                    "No fue posible eliminar el documento.",
                    e
            );
        }
    }

    // ==========================================
    // LIMPIAR ARCHIVOS TEMPORALES
    // ==========================================

    private void limpiarArchivoTemporal(
            Path archivoTemporal
    ) {

        if (archivoTemporal == null) {
            return;
        }

        try {

            Files.deleteIfExists(archivoTemporal);

        } catch (IOException e) {

            LOGGER.warn(
                    "No fue posible limpiar el archivo temporal: {}",
                    archivoTemporal,
                    e
            );
        }
    }
}
