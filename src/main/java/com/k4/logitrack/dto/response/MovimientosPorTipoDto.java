package com.k4.logitrack.dto.response;

import com.k4.logitrack.model.enums.TipoMovimiento;

//Cantidad de movimientos de un tipo
public record MovimientosPorTipoDto(
        TipoMovimiento tipo,
        Long movimientos,
        Long unidades
) {
}
