package com.k4.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

//Datos que se piden para crear o editar una categoria
public record CategoriaRequestDto(
        @Schema(example = "Papeleria")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 60, message = "El nombre debe tener entre 2 y 60 caracteres")
        String nombre,

        @Schema(example = "Utiles de oficina")
        @Size(max = 200, message = "La descripcion no puede superar 200 caracteres")
        String descripcion
) {
}
