package com.k4.logitrack.dto.response;

//Lo que se muestra de una bodega
public record BodegaResponseDto(
        Long id,
        String nombre,
        String ubicacion,
        Integer capacidad,
        Long unidadesOcupadas,
        Long ciudadId,
        String ciudad,
        Long encargadoId,
        String encargado
) {
}
