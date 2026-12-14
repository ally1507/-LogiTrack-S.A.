package com.k4.logitrack.dto.response;

import java.math.BigDecimal;

//Cuanto hay guardado en una bodega y que tan llena esta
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
