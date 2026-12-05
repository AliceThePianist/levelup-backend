package cl.levelup.levelupbackend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductoRequest(
    @NotBlank(message = "Ingresa el nombre del producto.") @Size(min = 3, max = 100, message = "Ingresa un nombre de 3 a 100 caracteres.") String nombre,
    @NotBlank(message = "Ingresa la descripción del producto.") @Size(min = 10, max = 500, message = "Ingresa una descripción de 10 a 500 caracteres.") String descripcion,
    @NotBlank(message = "Ingresa una categoría.") String categoria,
    @NotNull(message = "Ingresa el precio.") @DecimalMin(value = "0", inclusive = false, message = "Ingresa un precio mayor que cero.") BigDecimal precio,
    @NotNull(message = "Ingresa el stock.") @Min(value = 0, message = "Ingresa un stock entero mayor o igual a cero.") Long stock,
    @NotBlank(message = "Selecciona una imagen del producto.") String imagen
) {
    public ProductoRequest {
        nombre = nombre == null ? null : nombre.trim();
        descripcion = descripcion == null ? null : descripcion.trim();
        categoria = categoria == null ? null : categoria.trim();
        imagen = imagen == null ? null : imagen.trim();
    }
}
