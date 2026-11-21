package cl.levelup.levelupbackend.repository;

import cl.levelup.levelupbackend.model.DetallePedido;
import cl.levelup.levelupbackend.model.EstadoPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {

    boolean existsByProductoIdAndPedidoEstadoIn(Long productoId, Collection<EstadoPedido> estados);

    @Modifying
    @Query("update DetallePedido d set d.producto = null where d.producto.id = :productoId")
    void desvincularProducto(Long productoId);
}
