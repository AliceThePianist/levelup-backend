package cl.levelup.levelupbackend.dto;

import cl.levelup.levelupbackend.model.DetallePedido;
import cl.levelup.levelupbackend.model.EstadoPedido;
import cl.levelup.levelupbackend.model.Pedido;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record PedidoResponse(
    Long id, Cliente cliente, Instant fecha, BigDecimal subtotal, BigDecimal descuento,
    BigDecimal total, EstadoPedido estado, boolean pagado, List<Detalle> detalles
) {
    public static PedidoResponse de(Pedido pedido) {
        var usuario = pedido.getUsuario();
        return new PedidoResponse(
            pedido.getId(), new Cliente(usuario.getId(), usuario.getNombre(), usuario.getApellido()),
            pedido.getFecha(), pedido.getSubtotal(), pedido.getDescuento(), pedido.getTotal(),
            pedido.getEstado(), pedido.isPagado(), pedido.getDetalles().stream().map(Detalle::de).toList()
        );
    }

    public record Cliente(Long id, String nombre, String apellido) {
    }

    public record Detalle(Long id, Long productoId, String nombreProducto, BigDecimal precioUnitario,
                          long cantidad, BigDecimal subtotal) {
        static Detalle de(DetallePedido detalle) {
            return new Detalle(detalle.getId(), detalle.getProducto() == null ? null : detalle.getProducto().getId(),
                detalle.getNombreProducto(), detalle.getPrecioUnitario(), detalle.getCantidad(), detalle.getSubtotal());
        }
    }
}
