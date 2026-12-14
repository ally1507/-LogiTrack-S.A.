package com.k4.logitrack.dto.response;

public record ProductoMovidoDto(
        Long productoId,
        String producto,
        String categoria,
        Long unidadesMovidas,
        Long cantidadMovimientos
) {
}
