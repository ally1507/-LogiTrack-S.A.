package com.k4.logitrack.dto.response;

//Respuesta al iniciar sesion: el pase de entrada y el rol
public record LoginResponseDto(
        String token,
        String tipo,
        long expiraEnMinutos,
        UsuarioResponseDto usuario
) {
}
