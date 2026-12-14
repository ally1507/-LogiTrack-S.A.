package com.k4.logitrack.dto.response;

//Lo que se muestra del inventario: bodega, producto y cantidad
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
