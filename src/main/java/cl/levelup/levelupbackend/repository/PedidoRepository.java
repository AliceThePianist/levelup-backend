package cl.levelup.levelupbackend.repository;

import cl.levelup.levelupbackend.model.EstadoPedido;
import cl.levelup.levelupbackend.model.Pedido;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByUsuarioIdOrderByFechaDescIdDesc(Long usuarioId);

    List<Pedido> findAllByOrderByFechaDescIdDesc();

    long countByEstado(EstadoPedido estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pedido p where p.id = :id")
    Optional<Pedido> buscarParaActualizar(Long id);
}
