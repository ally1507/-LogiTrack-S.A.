package com.k4.logitrack.dto.response;

import java.math.BigDecimal;

//Cuanto hay guardado en una ciudad
public record StockCiudadDto(
        String ciudad,
        int bodegas,
        Long unidades,
        BigDecimal valorInventario
) {
}
