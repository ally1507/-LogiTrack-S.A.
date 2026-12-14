package com.k4.logitrack.dto.response;

//Lo que se muestra de cada producto movido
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
