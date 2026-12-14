package com.k4.logitrack.dto.response;

import com.k4.logitrack.model.enums.TipoOperacion;

import java.time.LocalDateTime;
import java.util.Map;

public record AuditoriaResponseDto(
        Long id,
        TipoOperacion operacion,
        LocalDateTime fechaHora,
        String usuario,
        String entidad,
        Long entidadId,
        Map<String, Object> valoresAnteriores,
        Map<String, Object> valoresNuevos
) {
}
