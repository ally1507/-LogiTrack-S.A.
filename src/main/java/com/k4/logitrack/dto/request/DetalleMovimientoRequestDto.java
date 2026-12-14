package com.k4.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

//Un producto y su cantidad dentro de un movimiento
public record DetalleMovimientoRequestDto(
        @Schema(example = "1")
        @NotNull(message = "El producto es obligatorio")
        @Positive(message = "El producto debe ser un id valido")
        Long productoId,

        @Schema(example = "10")
        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad minima es 1")
        @Max(value = 100000, message = "La cantidad maxima por producto es 100.000")
        Integer cantidad
) {
}
