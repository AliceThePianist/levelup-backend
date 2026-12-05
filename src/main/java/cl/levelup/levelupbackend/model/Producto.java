package cl.levelup.levelupbackend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "text default ('LUG-' || gen_random_uuid()::text)")
    private String codigo;

    @Column(nullable = false, columnDefinition = "bigint default 5")
    private Long stockCritico = 5L;

    @Column(nullable = false, columnDefinition = "text")
    private String nombre;

    @Column(nullable = false, columnDefinition = "text")
    private String descripcion;

    @Column(nullable = false, columnDefinition = "text")
    private String categoria;

    @Column(nullable = false, columnDefinition = "numeric")
    private BigDecimal precio;

    @Column(nullable = false)
    private Long stock;

    @Column(nullable = false, columnDefinition = "text")
    private String imagen;

    public Producto() {
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public Long getStockCritico() { return stockCritico; }
    public void setStockCritico(Long stockCritico) { this.stockCritico = stockCritico; }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public Long getStock() {
        return stock;
    }

    public void setStock(Long stock) {
        this.stock = stock;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }
}
