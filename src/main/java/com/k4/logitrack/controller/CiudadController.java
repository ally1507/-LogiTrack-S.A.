package com.k4.logitrack.controller;

import com.k4.logitrack.dto.request.CiudadRequestDto;
import com.k4.logitrack.dto.response.CiudadResponseDto;
import com.k4.logitrack.service.CiudadService;
import io.swagger.v3.oas.annotations.Operation;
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

//Rutas para manejar las ciudades (sedes)
@RestController
@RequestMapping("/api/ciudades")
@RequiredArgsConstructor
@Tag(name = "03. Ciudades (sedes)", description = "Consulta: todos los roles. Crear/editar/eliminar: ADMIN")
public class CiudadController {

    private final CiudadService ciudadService;

    //Crea una ciudad
    @Operation(summary = "Crear ciudad")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Ciudad creada"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o nombre repetido"),
            @ApiResponse(responseCode = "403", description = "Solo ADMIN")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<CiudadResponseDto> crear(@Valid @RequestBody CiudadRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ciudadService.guardar(dto));
    }

    //Cambia una ciudad
    @Operation(summary = "Actualizar ciudad")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<CiudadResponseDto> actualizar(@PathVariable Long id, @Valid @RequestBody CiudadRequestDto dto) {
        return ResponseEntity.ok(ciudadService.actualizar(dto, id));
    }

    //Lista todas las ciudades
    @Operation(summary = "Listar ciudades")
    @GetMapping
    public ResponseEntity<List<CiudadResponseDto>> listar() {
        return ResponseEntity.ok(ciudadService.listar());
    }

    //Muestra una sola ciudad
    @Operation(summary = "Buscar ciudad por id")
    @ApiResponse(responseCode = "404", description = "La ciudad no existe")
    @GetMapping("/{id}")
    public ResponseEntity<CiudadResponseDto> buscarId(@PathVariable Long id) {
        return ResponseEntity.ok(ciudadService.buscarId(id));
    }

    //Borra una ciudad si no tiene bodegas ni personas
    @Operation(summary = "Eliminar ciudad", description = "Solo si no tiene bodegas ni personas")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Eliminada"),
            @ApiResponse(responseCode = "400", description = "Tiene bodegas o personas asociadas")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ciudadService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
