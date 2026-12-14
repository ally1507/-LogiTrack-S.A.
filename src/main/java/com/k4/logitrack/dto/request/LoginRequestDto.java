package com.k4.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

//Usuario y contrasena para iniciar sesion
@Schema(description = "Credenciales para iniciar sesion")
public record LoginRequestDto(
        @Schema(example = "admin")
        @NotBlank(message = "El usuario es obligatorio")
        String username,

        @Schema(example = "1234")
        @NotBlank(message = "La contrasena es obligatoria")
        String password
) {
}
