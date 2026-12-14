package com.k4.logitrack.controller;

import com.k4.logitrack.dto.response.InventarioResponseDto;
import com.k4.logitrack.service.InventarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventario")
@RequiredArgsConstructor
@Tag(name = "07. Inventario", description = "Stock por bodega y por sede (solo consulta, segun el alcance del rol)")
public class InventarioController {

    private final InventarioService inventarioService;

    @Operation(summary = "Listar inventario", description = "Filtrar por bodega o por ciudad (sede)")
    @GetMapping
    public ResponseEntity<List<InventarioResponseDto>> listar(
            @Parameter(description = "Id de la bodega") @RequestParam(required = false) Long bodegaId,
            @Parameter(description = "Id de la ciudad") @RequestParam(required = false) Long ciudadId) {
        return ResponseEntity.ok(inventarioService.listar(bodegaId, ciudadId));
    }

    @Operation(summary = "Inventario de una bodega")
    @GetMapping("/bodega/{bodegaId}")
    public ResponseEntity<List<InventarioResponseDto>> porBodega(@PathVariable Long bodegaId) {
        return ResponseEntity.ok(inventarioService.listar(bodegaId, null));
    }

    @Operation(summary = "Inventario de una sede", description = "Todas las bodegas de la ciudad")
    @GetMapping("/ciudad/{ciudadId}")
    public ResponseEntity<List<InventarioResponseDto>> porCiudad(@PathVariable Long ciudadId) {
        return ResponseEntity.ok(inventarioService.listar(null, ciudadId));
    }

    @Operation(summary = "Consulta previa de stock",
            description = "Cuanto hay de un producto en una bodega antes de registrar un movimiento")
    @GetMapping("/consulta")
    public ResponseEntity<InventarioResponseDto> consultar(@RequestParam Long bodegaId, @RequestParam Long productoId) {
        return ResponseEntity.ok(inventarioService.consultar(bodegaId, productoId));
    }

    @Operation(summary = "Productos con stock bajo", description = "Por defecto menos de 10 unidades")
    @GetMapping("/stock-bajo")
    public ResponseEntity<List<InventarioResponseDto>> stockBajo(
            @Parameter(description = "Id de la bodega (opcional)") @RequestParam(required = false) Long bodegaId,
            @Parameter(description = "Limite (por defecto 10)") @RequestParam(required = false) Integer limite) {
        return ResponseEntity.ok(inventarioService.stockBajo(bodegaId, limite));
    }
}
