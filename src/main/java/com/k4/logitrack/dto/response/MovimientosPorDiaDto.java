package com.k4.logitrack.dto.response;

import java.time.LocalDate;

//Movimientos de un dia (para la grafica)
public record MovimientosPorDiaDto(
        LocalDate fecha,
        int entradas,
        int salidas,
        int transferencias
) {
}
