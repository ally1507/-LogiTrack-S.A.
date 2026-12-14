package com.k4.logitrack.model.enums;

/**
 * PENDIENTE -> se acaba de registrar, espera que un asesor lo apruebe.
 * ACTIVO    -> fue aprobado y puede iniciar sesion.
 * INACTIVO  -> fue despedido o lleva mas de 120 dias sin iniciar sesion.
 * (Si la solicitud se deniega, la persona y su usuario se eliminan.)
 */
public enum EstadoUsuario {
    PENDIENTE,
    ACTIVO,
    INACTIVO
}
