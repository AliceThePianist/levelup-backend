package cl.levelup.levelupbackend.dto;

public record ResumenAdminResponse(
    long productos, long usuarios, long pedidos, long pedidosPendientes, long productosStockBajo
) {
}
