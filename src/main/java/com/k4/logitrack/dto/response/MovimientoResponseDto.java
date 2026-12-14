package com.k4.logitrack.dto.response;

import com.k4.logitrack.model.enums.TipoMovimiento;

import java.time.LocalDateTime;
import java.util.List;

//Lo que se muestra de un movimiento
public record MovimientoResponseDto(
        Long id,
        LocalDateTime fecha,
        TipoMovimiento tipo,
        String usuario,
        Long bodegaOrigenId,
        String bodegaOrigen,
        Long bodegaDestinoId,
        String bodegaDestino,
        String observacion,
        Integer totalUnidades,
        List<DetalleMovimientoResponseDto> detalles
) {
}
