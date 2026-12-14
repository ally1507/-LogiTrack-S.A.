package com.k4.logitrack.dto.response;

import java.math.BigDecimal;

public record StockBodegaDto(
        Long bodegaId,
        String bodega,
        String ciudad,
        Integer capacidad,
        Long unidades,
        double porcentajeOcupacion,
        BigDecimal valorInventario
) {
}
