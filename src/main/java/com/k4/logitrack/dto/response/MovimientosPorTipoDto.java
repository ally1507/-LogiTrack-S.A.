package com.k4.logitrack.dto.response;

import com.k4.logitrack.model.enums.TipoMovimiento;

public record MovimientosPorTipoDto(
        TipoMovimiento tipo,
        Long movimientos,
        Long unidades
) {
}
