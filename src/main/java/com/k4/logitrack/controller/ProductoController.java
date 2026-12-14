package com.k4.logitrack.controller;

import com.k4.logitrack.dto.request.ProductoRequestDto;
import com.k4.logitrack.dto.response.ProductoResponseDto;
import com.k4.logitrack.service.ProductoService;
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

//Rutas para manejar los productos
@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
@Tag(name = "06. Productos",
        description = "Catalogo. El stock no se edita aqui: cambia solo con movimientos. Escritura: ADMIN")
public class ProductoController {

    private final ProductoService productoService;

    //Crea un producto
    @Operation(summary = "Crear producto")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto creado (stock 0 hasta registrar una entrada)"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o nombre repetido"),
            @ApiResponse(responseCode = "404", description = "La categoria no existe")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ProductoResponseDto> crear(@Valid @RequestBody ProductoRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.guardar(dto));
    }

    //Cambia un producto
    @Operation(summary = "Actualizar producto")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ProductoResponseDto> actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequestDto dto) {
        return ResponseEntity.ok(productoService.actualizar(dto, id));
    }

    //Lista productos, se puede buscar por categoria o nombre
    @Operation(summary = "Listar productos", description = "Filtros opcionales por categoria o por parte del nombre")
    @GetMapping
    public ResponseEntity<List<ProductoResponseDto>> listar(
            @Parameter(description = "Id de la categoria") @RequestParam(required = false) Long categoriaId,
            @Parameter(description = "Texto que contiene el nombre") @RequestParam(required = false) String nombre) {
        return ResponseEntity.ok(productoService.listar(categoriaId, nombre));
    }

    //Muestra un solo producto
    @Operation(summary = "Buscar producto por id")
    @ApiResponse(responseCode = "404", description = "El producto no existe")
    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponseDto> buscarId(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.buscarId(id));
    }

    //Borra un producto si no tiene existencias ni movimientos
    @Operation(summary = "Eliminar producto", description = "Solo si no tiene stock ni movimientos")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
