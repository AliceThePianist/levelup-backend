package cl.levelup.levelupbackend.controller;

import cl.levelup.levelupbackend.dto.ProductoRequest;
import cl.levelup.levelupbackend.model.Producto;
import cl.levelup.levelupbackend.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Consulta pública y mantenimiento exclusivo de ADMINISTRADOR.")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    @Operation(summary = "Listar productos", responses = @ApiResponse(responseCode = "200", description = "Catálogo disponible"))
    public List<Producto> listar() {
        return productoService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un producto", responses = {
        @ApiResponse(responseCode = "200", description = "Producto encontrado"),
        @ApiResponse(responseCode = "404", description = "Producto inexistente", content = @Content)})
    public ResponseEntity<Producto> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.of(productoService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear un producto", description = "Solo ADMINISTRADOR. ID generado por PostgreSQL; " +
        "código único, precio mayor o igual a cero y stock entero no negativo. Imagen y descripción opcionales.",
        security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "201", description = "Producto creado; Location contiene su ruta"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "409", description = "Código ya registrado", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "401", description = "JWT ausente, inválido o vencido", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "403", description = "Se requiere ADMINISTRADOR", content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))})
    public ResponseEntity<Producto> crear(@Valid @RequestBody ProductoRequest solicitud) {
        Producto producto = productoService.crear(convertir(solicitud));
        URI ubicacion = URI.create("/api/productos/" + producto.getId());
        return ResponseEntity.created(ubicacion).body(producto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un producto", description = "Solo ADMINISTRADOR. Reemplaza los campos enviados " +
        "y conserva el ID de la URL. Envía todos los campos; conservar la imagen no requiere volver a cargarla.",
        security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "200", description = "Producto actualizado con el mismo ID"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "401", description = "JWT ausente, inválido o vencido", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "403", description = "Se requiere ADMINISTRADOR", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "404", description = "Producto inexistente", content = @Content)})
    public ResponseEntity<Producto> actualizar(
        @PathVariable Long id,
        @Valid @RequestBody ProductoRequest solicitud
    ) {
        return ResponseEntity.of(productoService.actualizar(id, convertir(solicitud)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un producto", description = "Solo ADMINISTRADOR. No elimina productos asociados " +
        "a pedidos activos. El historial de pedidos terminados conserva los datos de sus productos.",
        security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "204", description = "Producto eliminado; respuesta sin cuerpo", content = @Content),
            @ApiResponse(responseCode = "401", description = "JWT ausente, inválido o vencido", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "403", description = "Se requiere ADMINISTRADOR", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            @ApiResponse(responseCode = "404", description = "Producto inexistente", content = @Content),
            @ApiResponse(responseCode = "409", description = "El producto tiene pedidos activos", content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))})
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (productoService.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private Producto convertir(ProductoRequest solicitud) {
        Producto producto = new Producto();
        producto.setCodigo(solicitud.codigo());
        producto.setStockCritico(solicitud.stockCritico());
        producto.setNombre(solicitud.nombre().trim());
        producto.setDescripcion(solicitud.descripcion().trim());
        producto.setCategoria(solicitud.categoria().trim());
        producto.setPrecio(solicitud.precio());
        producto.setStock(solicitud.stock());
        producto.setImagen(solicitud.imagen().trim());
        return producto;
    }
}
