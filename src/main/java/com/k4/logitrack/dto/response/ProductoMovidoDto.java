package com.k4.logitrack.dto.response;

//Un producto y cuanto se ha movido
public record ProductoMovidoDto(
        Long productoId,
        String producto,
        String categoria,
        Long unidadesMovidas,
        Long cantidadMovimientos
) {
}
