package com.k4.logitrack.dto.request;

import com.k4.logitrack.model.enums.TipoMovimiento;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

//Datos que se piden para registrar un movimiento
@Schema(description = """
        ENTRADA: solo bodegaDestinoId. SALIDA: solo bodegaOrigenId.
        TRANSFERENCIA: bodegaOrigenId y bodegaDestinoId (distintas).
        El usuario responsable se toma del token.""")
public record MovimientoRequestDto(
        @Schema(example = "TRANSFERENCIA")
        @NotNull(message = "El tipo es obligatorio (ENTRADA, SALIDA o TRANSFERENCIA)")
        TipoMovimiento tipo,

        @Schema(example = "1")
        @Positive(message = "La bodega origen debe ser un id valido")
        Long bodegaOrigenId,

        @Schema(example = "2")
        @Positive(message = "La bodega destino debe ser un id valido")
        Long bodegaDestinoId,

        @Schema(example = "Reabastecimiento semanal")
        @Size(max = 255, message = "La observacion no puede superar 255 caracteres")
        String observacion,

        @NotEmpty(message = "Debe incluir al menos un producto")
        @Valid
        List<DetalleMovimientoRequestDto> detalles
) {
}
