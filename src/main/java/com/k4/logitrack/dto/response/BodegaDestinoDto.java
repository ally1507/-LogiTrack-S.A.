package com.k4.logitrack.dto.response;

/**
 * Datos minimos de una bodega para elegirla como destino de una transferencia
 * (sin stock ni valores: un empleado puede enviar a otra sede pero no ver su inventario).
 */
public record BodegaDestinoDto(Long id, String nombre, String ciudad) {
}
