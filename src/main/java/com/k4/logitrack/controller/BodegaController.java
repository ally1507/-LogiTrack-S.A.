package com.k4.logitrack.controller;

import com.k4.logitrack.dto.request.BodegaRequestDto;
import com.k4.logitrack.dto.response.BodegaDestinoDto;
import com.k4.logitrack.dto.response.BodegaResponseDto;
import com.k4.logitrack.service.BodegaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//Rutas para manejar las bodegas
@RestController
@RequestMapping("/api/bodegas")
@RequiredArgsConstructor
@Tag(name = "05. Bodegas",
        description = "ADMIN gestiona todas. EMPLEADO ve solo las bodegas a su cargo. ASESOR ve las de su sede")
public class BodegaController {

    private final BodegaService bodegaService;

    //Crea una bodega nueva
    @Operation(summary = "Crear bodega", description = "El encargado debe ser un EMPLEADO ACTIVO de la misma ciudad")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Bodega creada"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos, nombre repetido o encargado no valido"),
            @ApiResponse(responseCode = "404", description = "La ciudad o el encargado no existen")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<BodegaResponseDto> crear(@Valid @RequestBody BodegaRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bodegaService.guardar(dto));
    }

    //Cambia los datos de una bodega
    @Operation(summary = "Actualizar bodega", description = "La capacidad no puede quedar por debajo de lo almacenado")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<BodegaResponseDto> actualizar(@PathVariable Long id, @Valid @RequestBody BodegaRequestDto dto) {
        return ResponseEntity.ok(bodegaService.actualizar(dto, id));
    }

    //Lista las bodegas que el usuario puede ver
    @Operation(summary = "Listar bodegas", description = "Filtro opcional por ciudad (sede)")
    @GetMapping
    public ResponseEntity<List<BodegaResponseDto>> listar(
            @Parameter(description = "Id de la ciudad") @RequestParam(required = false) Long ciudadId) {
        return ResponseEntity.ok(bodegaService.listar(ciudadId));
    }

    //Lista corta de bodegas a donde se puede enviar mercancia
    @Operation(summary = "Destinos para transferencias",
            description = "Todas las bodegas con id, nombre y ciudad (sin inventario). Lo usa el formulario de movimientos")
    @GetMapping("/destinos")
    public ResponseEntity<List<BodegaDestinoDto>> destinos() {
        return ResponseEntity.ok(bodegaService.listarDestinos());
    }

    //Bodegas de una ciudad
    @Operation(summary = "Bodegas de una ciudad (sede)")
    @GetMapping("/ciudad/{ciudadId}")
    public ResponseEntity<List<BodegaResponseDto>> porCiudad(@PathVariable Long ciudadId) {
        return ResponseEntity.ok(bodegaService.listar(ciudadId));
    }

    //Muestra una sola bodega
    @Operation(summary = "Buscar bodega por id")
    @ApiResponses({
            @ApiResponse(responseCode = "403", description = "La bodega no esta en su alcance"),
            @ApiResponse(responseCode = "404", description = "La bodega no existe")
    })
    @GetMapping("/{id}")
    public ResponseEntity<BodegaResponseDto> buscarId(@PathVariable Long id) {
        return ResponseEntity.ok(bodegaService.buscarId(id));
    }

    //Borra una bodega si esta vacia
    @Operation(summary = "Eliminar bodega", description = "Solo si esta vacia y no tiene movimientos")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        bodegaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
