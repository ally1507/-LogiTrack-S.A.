package com.k4.logitrack.dto.response;

import java.math.BigDecimal;

//Lo que se muestra de un producto
public record ProductoResponseDto(
        Long id,
        String nombre,
        BigDecimal precio,
        Long categoriaId,
        String categoria,
        Long stockTotal
) {
}
