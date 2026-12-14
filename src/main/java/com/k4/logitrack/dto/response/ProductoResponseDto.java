package com.k4.logitrack.dto.response;

import java.math.BigDecimal;

public record ProductoResponseDto(
        Long id,
        String nombre,
        BigDecimal precio,
        Long categoriaId,
        String categoria,
        Long stockTotal
) {
}
