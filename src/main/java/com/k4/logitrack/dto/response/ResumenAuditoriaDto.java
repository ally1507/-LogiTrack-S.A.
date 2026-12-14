package com.k4.logitrack.dto.response;

import java.util.List;

//Totales de la auditoria
public record ResumenAuditoriaDto(
        Long totalRegistros,
        List<ConteoDto> porOperacion,
        List<ConteoDto> porUsuario,
        List<ConteoDto> porEntidad
) {
}
