package com.k4.logitrack.dto.response;

public record DetalleMovimientoResponseDto(
        Long id,
        Long productoId,
        String producto,
        Integer cantidad,
        Integer stockAnteriorOrigen,
        Integer stockNuevoOrigen,
        Integer stockAnteriorDestino,
        Integer stockNuevoDestino
) {
}
