package com.k4.logitrack.dto.response;

import java.time.LocalDate;

public record MovimientosPorDiaDto(
        LocalDate fecha,
        int entradas,
        int salidas,
        int transferencias
) {
}
