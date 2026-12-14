package com.k4.logitrack.dto.response;

import com.k4.logitrack.model.enums.EstadoUsuario;
import com.k4.logitrack.model.enums.Rol;

import java.time.LocalDateTime;

public record UsuarioResponseDto(
        Long id,
        String username,
        Rol rol,
        EstadoUsuario estado,
        String documento,
        String nombre,
        String apellido,
        String direccion,
        String correo,
        String telefono,
        Long ciudadId,
        String ciudad,
        LocalDateTime fechaRegistro,
        LocalDateTime ultimoAcceso,
        String gestionadoPor,
        LocalDateTime fechaGestion
) {
}
