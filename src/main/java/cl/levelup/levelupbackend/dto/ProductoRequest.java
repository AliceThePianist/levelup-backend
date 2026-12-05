package cl.levelup.levelupbackend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Locale;

public record ProductoRequest(
    @NotBlank(message = "Ingresa el nombre del producto.") @Size(min = 3, max = 100, message = "Ingresa un nombre de 3 a 100 caracteres.") String nombre,
    @Size(max = 500, message = "La descripción debe tener como máximo 500 caracteres.") String descripcion,
    @NotBlank(message = "Ingresa una categoría.") String categoria,
    @NotNull(message = "Ingresa el precio.") @DecimalMin(value = "0", message = "Ingresa un precio mayor o igual a cero.") BigDecimal precio,
    @NotNull(message = "Ingresa el stock.") @Min(value = 0, message = "Ingresa un stock entero mayor o igual a cero.") Long stock,
    String imagen,
    @NotBlank(message = "Ingresa el código del producto.") @Size(min = 3, message = "El código debe tener al menos 3 caracteres.") String codigo,
    @Min(value = 0, message = "Ingresa un stock crítico entero mayor o igual a cero.") Long stockCritico
) {
    public ProductoRequest {
        nombre = nombre == null ? null : nombre.trim();
        descripcion = descripcion == null ? "" : descripcion.trim();
        categoria = categoria == null ? null : categoria.trim();
        imagen = imagen == null ? "" : imagen.trim();
        codigo = codigo == null ? null : codigo.trim().toUpperCase(Locale.ROOT);
        stockCritico = stockCritico == null ? 5L : stockCritico;
    }
}
