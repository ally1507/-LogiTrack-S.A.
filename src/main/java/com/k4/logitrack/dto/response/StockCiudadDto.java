package com.k4.logitrack.dto.response;

import java.math.BigDecimal;

public record StockCiudadDto(
        String ciudad,
        int bodegas,
        Long unidades,
        BigDecimal valorInventario
) {
}
