package cl.levelup.levelupbackend.service;

import cl.levelup.levelupbackend.dto.ResumenAdminResponse;
import cl.levelup.levelupbackend.model.EstadoPedido;
import cl.levelup.levelupbackend.repository.PedidoRepository;
import cl.levelup.levelupbackend.repository.ProductoRepository;
import cl.levelup.levelupbackend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResumenAdminService {

    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;
    private final PedidoRepository pedidos;

    public ResumenAdminService(ProductoRepository productos, UsuarioRepository usuarios, PedidoRepository pedidos) {
        this.productos = productos;
        this.usuarios = usuarios;
        this.pedidos = pedidos;
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public ResumenAdminResponse consultar() {
        return new ResumenAdminResponse(productos.count(), usuarios.count(), pedidos.count(),
            pedidos.countByEstado(EstadoPedido.PENDIENTE), productos.countByStockLessThanEqual(5));
    }
}
