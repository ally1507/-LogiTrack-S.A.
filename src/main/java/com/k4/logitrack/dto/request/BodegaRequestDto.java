package com.k4.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

//Datos que se piden para crear o editar una bodega
public record BodegaRequestDto(
        @Schema(example = "Bodega Sur Bucaramanga")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres")
        String nombre,

        @Schema(example = "Carrera 15 # 100-20")
        @NotBlank(message = "La ubicacion es obligatoria")
        @Size(max = 120, message = "La ubicacion no puede superar 120 caracteres")
        String ubicacion,

        @Schema(description = "Unidades maximas que puede almacenar", example = "3000")
        @NotNull(message = "La capacidad es obligatoria")
        @Min(value = 1, message = "La capacidad minima es 1")
        @Max(value = 1000000, message = "La capacidad maxima es 1.000.000")
        Integer capacidad,

        @Schema(example = "1")
        @NotNull(message = "La ciudad es obligatoria")
        @Positive(message = "La ciudad debe ser un id valido")
        Long ciudadId,

        @Schema(description = "Usuario EMPLEADO encargado (opcional)", example = "3")
        @Positive(message = "El encargado debe ser un id valido")
        Long encargadoId
) {
}
