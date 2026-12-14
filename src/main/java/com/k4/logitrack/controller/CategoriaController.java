package com.k4.logitrack.controller;

import com.k4.logitrack.dto.request.CategoriaRequestDto;
import com.k4.logitrack.dto.response.CategoriaResponseDto;
import com.k4.logitrack.service.CategoriaService;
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

//Rutas para manejar las categorias de productos
@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
@Tag(name = "04. Categorias", description = "Consulta: todos los roles. Crear/editar/eliminar: ADMIN")
public class CategoriaController {

    private final CategoriaService categoriaService;

    //Crea una categoria
    @Operation(summary = "Crear categoria")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Categoria creada"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o nombre repetido")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<CategoriaResponseDto> crear(@Valid @RequestBody CategoriaRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.guardar(dto));
    }

    //Cambia una categoria
    @Operation(summary = "Actualizar categoria")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<CategoriaResponseDto> actualizar(@PathVariable Long id, @Valid @RequestBody CategoriaRequestDto dto) {
        return ResponseEntity.ok(categoriaService.actualizar(dto, id));
    }

    //Lista todas las categorias
    @Operation(summary = "Listar categorias")
    @GetMapping
    public ResponseEntity<List<CategoriaResponseDto>> listar() {
        return ResponseEntity.ok(categoriaService.listar());
    }

    //Muestra una sola categoria
    @Operation(summary = "Buscar categoria por id")
    @GetMapping("/{id}")
    public ResponseEntity<CategoriaResponseDto> buscarId(@PathVariable Long id) {
        return ResponseEntity.ok(categoriaService.buscarId(id));
    }

    //Borra una categoria si no tiene productos
    @Operation(summary = "Eliminar categoria", description = "Solo si no tiene productos")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        categoriaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
