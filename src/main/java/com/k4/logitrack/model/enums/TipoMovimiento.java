package com.k4.logitrack.model.enums;

/**
 * ENTRADA       -> suma al inventario de la bodega destino.
 * SALIDA        -> resta del inventario de la bodega origen.
 * TRANSFERENCIA -> resta en la bodega origen y suma en la bodega destino.
 */
public enum TipoMovimiento {
    ENTRADA,
    SALIDA,
    TRANSFERENCIA
}
