package cl.levelup.levelupbackend.service;

import cl.levelup.levelupbackend.model.Producto;
import cl.levelup.levelupbackend.model.EstadoPedido;
import cl.levelup.levelupbackend.repository.DetallePedidoRepository;
import cl.levelup.levelupbackend.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final DetallePedidoRepository detallePedidoRepository;

    public ProductoService(ProductoRepository productoRepository, DetallePedidoRepository detallePedidoRepository) {
        this.productoRepository = productoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
    }

    public List<Producto> listar() {
        return productoRepository.findAll();
    }

    public Optional<Producto> buscarPorId(Long id) {
        return productoRepository.findById(id);
    }

    public Producto crear(Producto producto) {
        validarPrecioYStock(producto);
        if (productoRepository.existsByCodigoIgnoreCase(producto.getCodigo())) throw codigoDuplicado();
        try { return productoRepository.saveAndFlush(producto); }
        catch (DataIntegrityViolationException ex) { throw codigoDuplicado(); }
    }

    @Transactional
    public Optional<Producto> actualizar(Long id, Producto datos) {
        validarPrecioYStock(datos);
        if (productoRepository.existsByCodigoIgnoreCaseAndIdNot(datos.getCodigo(), id)) throw codigoDuplicado();
        return productoRepository.buscarParaActualizar(id).map(producto -> {
            producto.setCodigo(datos.getCodigo());
            producto.setStockCritico(datos.getStockCritico());
            producto.setNombre(datos.getNombre());
            producto.setDescripcion(datos.getDescripcion());
            producto.setCategoria(datos.getCategoria());
            producto.setPrecio(datos.getPrecio());
            producto.setStock(datos.getStock());
            producto.setImagen(datos.getImagen());
            try { return productoRepository.saveAndFlush(producto); }
            catch (DataIntegrityViolationException ex) { throw codigoDuplicado(); }
        });
    }

    @Transactional
    public boolean eliminar(Long id) {
        Optional<Producto> producto = productoRepository.buscarParaActualizar(id);
        if (producto.isEmpty()) {
            return false;
        }

        if (detallePedidoRepository.existsByProductoIdAndPedidoEstadoIn(id,
                List.of(EstadoPedido.PENDIENTE, EstadoPedido.EN_PREPARACION))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "El producto tiene pedidos activos. Finalízalos o cancélalos antes de eliminarlo.");
        }
        detallePedidoRepository.desvincularProducto(id);
        productoRepository.delete(producto.get());
        return true;
    }

    private void validarPrecioYStock(Producto producto) {
        if (producto.getPrecio() == null || producto.getPrecio().signum() < 0) {
            throw new IllegalArgumentException("El precio debe ser mayor o igual a cero.");
        }

        if (producto.getStock() == null || producto.getStock() < 0) {
            throw new IllegalArgumentException("El stock debe ser mayor o igual a cero.");
        }
    }

    private static ResponseStatusException codigoDuplicado() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "El código de producto ya está registrado.");
    }
}
