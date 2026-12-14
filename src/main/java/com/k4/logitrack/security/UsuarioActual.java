package com.k4.logitrack.security;

import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.model.enums.Rol;
import com.k4.logitrack.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Da acceso al usuario que hizo la peticion (el dueno del token).
 * Lo usan los servicios para saber quien registra un movimiento,
 * que bodegas puede ver un empleado o de que sede es un asesor.
 */
@Component
@RequiredArgsConstructor
public class UsuarioActual {

    private final UsuarioRepository usuarioRepository;

    //Busca el usuario que inicio sesion
    public Usuario obtener() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            throw new BadCredentialsException("No hay un usuario autenticado");
        }
        return usuarioRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new BadCredentialsException("El usuario del token ya no existe"));
    }

    //Dice si es administrador
    public boolean esAdmin(Usuario usuario) {
        return usuario.getRol() == Rol.ADMIN;
    }

    //Dice si es empleado
    public boolean esEmpleado(Usuario usuario) {
        return usuario.getRol() == Rol.EMPLEADO;
    }
}
