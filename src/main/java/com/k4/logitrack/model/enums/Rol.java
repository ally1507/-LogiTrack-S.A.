package com.k4.logitrack.model.enums;

/**
 * ADMIN    -> controla todo el sistema (bodegas, productos, auditoria, reportes globales).
 * ASESOR   -> empleado de recursos humanos: aprueba, deniega o inactiva solicitudes de registro.
 * EMPLEADO -> encargado de bodega: registra entradas, salidas y transferencias de SUS bodegas.
 */
public enum Rol {
    ADMIN,
    ASESOR,
    EMPLEADO
}
