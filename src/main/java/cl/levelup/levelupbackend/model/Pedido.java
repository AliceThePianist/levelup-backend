package cl.levelup.levelupbackend.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private Instant fecha;

    @Column(nullable = false, columnDefinition = "numeric")
    private BigDecimal subtotal;

    @Column(nullable = false, columnDefinition = "numeric")
    private BigDecimal descuento;

    @Column(nullable = false, columnDefinition = "numeric")
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPedido estado;

    @Column(nullable = false)
    private boolean pagado;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.PERSIST)
    @OrderBy("id ASC")
    private List<DetallePedido> detalles = new ArrayList<>();

    public Pedido() {
    }

    public Pedido(Usuario usuario) {
        this.usuario = usuario;
        this.fecha = Instant.now();
        this.estado = EstadoPedido.PENDIENTE;
        this.pagado = false;
    }

    public void agregarDetalle(Producto producto, long cantidad) {
        detalles.add(new DetallePedido(this, producto, cantidad));
    }

    public void calcularImportes(BigDecimal descuento) {
        this.subtotal = detalles.stream().map(DetallePedido::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        this.descuento = descuento;
        this.total = subtotal.subtract(descuento);
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public Instant getFecha() { return fecha; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getDescuento() { return descuento; }
    public BigDecimal getTotal() { return total; }
    public EstadoPedido getEstado() { return estado; }
    public void setEstado(EstadoPedido estado) { this.estado = estado; }
    public boolean isPagado() { return pagado; }
    public List<DetallePedido> getDetalles() { return detalles; }
}
