package com.k4.logitrack.dto.response;

public record InventarioResponseDto(
        Long id,
        Long bodegaId,
        String bodega,
        String ciudad,
        Long productoId,
        String producto,
        String categoria,
        Integer cantidad,
        boolean stockBajo
) {
}
