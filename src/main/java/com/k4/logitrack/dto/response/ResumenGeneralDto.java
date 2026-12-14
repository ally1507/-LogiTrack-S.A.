package com.k4.logitrack.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

//Totales generales del sistema
public record ResumenGeneralDto(
        LocalDateTime generadoEn,
        String alcance,
        int bodegas,
        Long productosConStock,
        Long unidadesTotales,
        Long capacidadTotal,
        double porcentajeOcupacion,
        BigDecimal valorInventario,
        Long registrosStockBajo,
        int movimientosHoy,
        Long usuariosPendientes
) {
}
