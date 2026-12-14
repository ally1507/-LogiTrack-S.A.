package com.k4.logitrack.dto.response;

import java.util.List;

/**
 * Todo lo que necesita el dashboard en UNA sola peticion
 * (el frontend la repite cada pocos segundos para verse en tiempo real).
 */
public record DashboardDto(
        ResumenGeneralDto resumen,
        List<StockBodegaDto> stockPorBodega,
        List<ProductoMovidoDto> productosMasMovidos,
        List<MovimientosPorTipoDto> movimientosPorTipo,
        List<MovimientosPorDiaDto> movimientosPorDia,
        List<MovimientoResponseDto> ultimosMovimientos,
        List<InventarioResponseDto> stockBajo
) {
}
