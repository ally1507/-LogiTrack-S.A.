package com.k4.logitrack.dto.response;

public record LoginResponseDto(
        String token,
        String tipo,
        long expiraEnMinutos,
        UsuarioResponseDto usuario
) {
}
