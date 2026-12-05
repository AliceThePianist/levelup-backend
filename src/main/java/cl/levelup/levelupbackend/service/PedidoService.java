package cl.levelup.levelupbackend.service;

import cl.levelup.levelupbackend.dto.PedidoRequest;
import cl.levelup.levelupbackend.dto.PedidoResponse;
import cl.levelup.levelupbackend.dto.UsuarioResponse;
import cl.levelup.levelupbackend.model.DetallePedido;
import cl.levelup.levelupbackend.model.EstadoPedido;
import cl.levelup.levelupbackend.model.Pedido;
import cl.levelup.levelupbackend.model.Producto;
import cl.levelup.levelupbackend.model.Rol;
import cl.levelup.levelupbackend.model.Usuario;
import cl.levelup.levelupbackend.repository.PedidoRepository;
import cl.levelup.levelupbackend.repository.ProductoRepository;
import cl.levelup.levelupbackend.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.TreeMap;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoService(PedidoRepository pedidoRepository, ProductoRepository productoRepository,
                         UsuarioRepository usuarioRepository) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public PedidoResponse crear(String correo, PedidoRequest solicitud) {
        Usuario usuario = usuarioActual(correo);
        if (usuario.getRol() != Rol.CLIENTE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        // Agrupar repetidos y bloquear siempre en orden de ID evita sobreventa e interbloqueos.
        var cantidades = new TreeMap<Long, Long>();
        try {
            for (var item : solicitud.productos()) {
                cantidades.merge(item.id(), item.cantidad(), Math::addExact);
            }
        } catch (ArithmeticException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad solicitada es demasiado grande.");
        }
        Pedido pedido = new Pedido(usuario);
        for (var item : cantidades.entrySet()) {
            Producto producto = productoRepository.buscarParaActualizar(item.getKey())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                    "Uno de los productos ya no está disponible. Revisa tu carrito."));
            if (producto.getStock() < item.getValue()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Stock insuficiente para " + producto.getNombre() + ".");
            }
            pedido.agregarDetalle(producto, item.getValue());
            producto.setStock(producto.getStock() - item.getValue());
        }
        BigDecimal subtotal = pedido.getDetalles().stream().map(DetallePedido::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        // La tienda expresa el beneficio Duoc en pesos chilenos enteros.
        BigDecimal descuento = subtotal.multiply(BigDecimal.valueOf(UsuarioResponse.de(usuario).descuento()))
            .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        pedido.calcularImportes(descuento);
        return PedidoResponse.de(pedidoRepository.saveAndFlush(pedido));
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> misPedidos(String correo) {
        return pedidoRepository.findByUsuarioIdOrderByFechaDescIdDesc(usuarioActual(correo).getId())
            .stream().map(PedidoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse consultar(Long id, String correo) {
        Usuario usuario = usuarioActual(correo);
        Pedido pedido = pedidoRepository.findById(id).orElseThrow(PedidoService::noEncontrado);
        if (usuario.getRol() != Rol.ADMINISTRADOR && usuario.getRol() != Rol.VENDEDOR &&
                !pedido.getUsuario().getId().equals(usuario.getId())) {
            throw noEncontrado();
        }
        return PedidoResponse.de(pedido);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listar() {
        return pedidoRepository.findAllByOrderByFechaDescIdDesc().stream().map(PedidoResponse::de).toList();
    }

    @Transactional
    public PedidoResponse cambiarEstado(Long id, EstadoPedido nuevoEstado) {
        Pedido pedido = pedidoRepository.buscarParaActualizar(id).orElseThrow(PedidoService::noEncontrado);
        EstadoPedido actual = pedido.getEstado();
        if (actual == nuevoEstado) {
            return PedidoResponse.de(pedido);
        }
        boolean permitido = (actual == EstadoPedido.PENDIENTE &&
                (nuevoEstado == EstadoPedido.EN_PREPARACION || nuevoEstado == EstadoPedido.CANCELADO)) ||
            (actual == EstadoPedido.EN_PREPARACION &&
                (nuevoEstado == EstadoPedido.FINALIZADO || nuevoEstado == EstadoPedido.CANCELADO));
        if (!permitido) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El cambio de estado no está permitido.");
        }
        if (nuevoEstado == EstadoPedido.CANCELADO) {
            // El bloqueo del pedido impide que dos cancelaciones repongan stock dos veces.
            var detalles = pedido.getDetalles().stream()
                .sorted(Comparator.comparing(detalle -> detalle.getProducto().getId())).toList();
            for (var detalle : detalles) {
                Producto producto = productoRepository.buscarParaActualizar(detalle.getProducto().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                        "No se pudo reponer un producto del pedido."));
                try {
                    producto.setStock(Math.addExact(producto.getStock(), detalle.getCantidad()));
                } catch (ArithmeticException ex) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "El stock supera el límite permitido.");
                }
            }
        }
        pedido.setEstado(nuevoEstado);
        return PedidoResponse.de(pedido);
    }

    private Usuario usuarioActual(String correo) {
        return usuarioRepository.findByCorreoIgnoreCase(correo)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    private static ResponseStatusException noEncontrado() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado.");
    }
}
