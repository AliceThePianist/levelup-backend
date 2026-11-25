package cl.levelup.levelupbackend.controller;

import cl.levelup.levelupbackend.service.ImagenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.nio.file.NoSuchFileException;
import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/imagenes")
@Tag(name = "Imágenes", description = "Archivos persistentes del catálogo; consulta pública.")
public class ImagenController {

    private final ImagenService imagenService;

    public ImagenController(ImagenService imagenService) {
        this.imagenService = imagenService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Cargar imagen de producto", description = "Solo ADMINISTRADOR. Selecciona un archivo en " +
        "el campo archivo. Admite JPEG, PNG y WebP hasta 5 MB; devuelve la ruta para el producto.",
        security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "201", description = "Imagen guardada con nombre único"),
            @ApiResponse(responseCode = "400", description = "Archivo vacío o inválido", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "401", description = "JWT ausente, inválido o vencido", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "403", description = "Se requiere ADMINISTRADOR", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "413", description = "Archivo demasiado grande", content = @Content),
            @ApiResponse(responseCode = "415", description = "Formato de imagen no permitido", content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))})
    public ResponseEntity<Map<String, String>> subir(@RequestParam("archivo") MultipartFile archivo) throws IOException {
        String ruta = "/api/imagenes/" + imagenService.guardar(archivo);
        return ResponseEntity.created(URI.create(ruta)).body(Map.of("imagen", ruta));
    }

    @GetMapping("/{nombre}")
    @Operation(summary = "Consultar una imagen", description = "Usa el nombre devuelto por la carga, incluida su extensión.",
        responses = {@ApiResponse(responseCode = "200", description = "Contenido de la imagen",
            content = @Content(mediaType = "image/*", schema = @Schema(type = "string", format = "binary"))),
            @ApiResponse(responseCode = "404", description = "Imagen inexistente", content = @Content)})
    public ResponseEntity<byte[]> consultar(@PathVariable String nombre) throws IOException {
        ImagenService.Imagen imagen = imagenService.leer(nombre);
        return ResponseEntity.ok()
            .contentType(imagen.tipo())
            .cacheControl(CacheControl.maxAge(Duration.ofDays(1)).cachePublic())
            .body(imagen.bytes());
    }

    @ExceptionHandler(NoSuchFileException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public void imagenInexistente() {
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.CONTENT_TOO_LARGE)
    public void imagenDemasiadoGrande() {
    }

    @ExceptionHandler(IOException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public void errorDeAlmacenamiento() {
    }
}
