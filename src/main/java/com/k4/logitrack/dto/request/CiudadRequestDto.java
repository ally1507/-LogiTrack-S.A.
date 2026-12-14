package com.k4.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

//Datos que se piden para crear o editar una ciudad
public record CiudadRequestDto(
        @Schema(example = "Cartagena")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 60, message = "El nombre debe tener entre 2 y 60 caracteres")
        String nombre,

        @Schema(example = "Bolivar")
        @NotBlank(message = "El departamento es obligatorio")
        @Size(min = 2, max = 60, message = "El departamento debe tener entre 2 y 60 caracteres")
        String departamento
) {
}
