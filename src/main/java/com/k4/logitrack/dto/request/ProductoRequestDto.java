package com.k4.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

//Datos que se piden para crear o editar un producto
public record ProductoRequestDto(
        @Schema(example = "Licuadora 10 velocidades")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 80, message = "El nombre debe tener entre 2 y 80 caracteres")
        String nombre,

        @Schema(example = "1")
        @NotNull(message = "La categoria es obligatoria")
        @Positive(message = "La categoria debe ser un id valido")
        Long categoriaId,

        @Schema(example = "250000")
        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser mayor a cero")
        @Digits(integer = 10, fraction = 2, message = "El precio admite maximo 10 enteros y 2 decimales")
        BigDecimal precio
) {
}
