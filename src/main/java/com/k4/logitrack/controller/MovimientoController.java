package com.k4.logitrack.controller;

import com.k4.logitrack.dto.request.MovimientoRequestDto;
import com.k4.logitrack.dto.response.MovimientoResponseDto;
import com.k4.logitrack.model.enums.TipoMovimiento;
import com.k4.logitrack.service.MovimientoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

//Rutas para registrar y consultar entradas, salidas y transferencias
@RestController
@RequestMapping("/api/movimientos")
@RequiredArgsConstructor
@Tag(name = "08. Movimientos de inventario",
        description = "Entradas, salidas y transferencias. No se editan ni eliminan: son el historial")
public class MovimientoController {

    private final MovimientoService movimientoService;

    //Registra un movimiento y actualiza las cantidades
    @Operation(summary = "Registrar movimiento",
            description = "ADMIN en cualquier bodega; EMPLEADO solo desde sus bodegas. El usuario sale del token")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Movimiento registrado y stock actualizado"),
            @ApiResponse(responseCode = "400", description = "Stock insuficiente, capacidad superada o bodegas incorrectas"),
            @ApiResponse(responseCode = "403", description = "La bodega no es suya o su rol no registra movimientos"),
            @ApiResponse(responseCode = "404", description = "Bodega o producto inexistente")
    })
    @PreAuthorize("hasAnyRole('ADMIN','EMPLEADO')")
    @PostMapping
    public ResponseEntity<MovimientoResponseDto> registrar(@Valid @RequestBody MovimientoRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movimientoService.registrar(dto));
    }

    //Lista los movimientos con filtros opcionales
    @Operation(summary = "Listar / filtrar movimientos",
            description = "Todos los filtros son opcionales. Fechas en formato 2026-12-01T00:00:00 (BETWEEN desde-hasta)")
    @GetMapping
    public ResponseEntity<List<MovimientoResponseDto>> listar(
            @Parameter(description = "ENTRADA, SALIDA o TRANSFERENCIA") @RequestParam(required = false) TipoMovimiento tipo,
            @Parameter(description = "Id de bodega (origen o destino)") @RequestParam(required = false) Long bodegaId,
            @Parameter(description = "Id de ciudad (sede)") @RequestParam(required = false) Long ciudadId,
            @Parameter(description = "Desde") @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @Parameter(description = "Hasta") @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return ResponseEntity.ok(movimientoService.listar(tipo, bodegaId, ciudadId, desde, hasta));
    }

    //Movimientos entre dos fechas
    @Operation(summary = "Movimientos por rango de fechas (BETWEEN)")
    @GetMapping("/rango")
    public ResponseEntity<List<MovimientoResponseDto>> porRango(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return ResponseEntity.ok(movimientoService.listar(null, null, null, desde, hasta));
    }

    //Muestra un movimiento con su detalle
    @Operation(summary = "Buscar movimiento por id", description = "Incluye el detalle con el stock antes y despues")
    @GetMapping("/{id}")
    public ResponseEntity<MovimientoResponseDto> buscarId(@PathVariable Long id) {
        return ResponseEntity.ok(movimientoService.buscarId(id));
    }
}
