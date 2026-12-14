package com.k4.logitrack.controller;

import com.k4.logitrack.dto.response.AuditoriaResponseDto;
import com.k4.logitrack.dto.response.ResumenAuditoriaDto;
import com.k4.logitrack.model.enums.TipoOperacion;
import com.k4.logitrack.service.AuditoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

//Rutas para consultar el historial de cambios (solo el administrador)
@RestController
@RequestMapping("/api/auditorias")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "10. Auditoria (solo ADMIN)",
        description = "Registro automatico de INSERT, UPDATE y DELETE con el antes y el despues (solo campos que cambiaron)")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    //Busca cambios por usuario, tipo, tabla o fechas
    @Operation(summary = "Consultar / filtrar auditoria",
            description = "Filtros opcionales y combinables. Mas recientes primero. Fechas: 2026-12-01T00:00:00")
    @GetMapping
    public ResponseEntity<List<AuditoriaResponseDto>> filtrar(
            @Parameter(description = "Username que hizo el cambio") @RequestParam(required = false) String usuario,
            @Parameter(description = "INSERT, UPDATE o DELETE") @RequestParam(required = false) TipoOperacion operacion,
            @Parameter(description = "Producto, Bodega, Usuario, Inventario, Movimiento...") @RequestParam(required = false) String entidad,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta,
            @Parameter(description = "Maximo de registros (por defecto 200)") @RequestParam(required = false) Integer limite) {
        return ResponseEntity.ok(auditoriaService.filtrar(usuario, operacion, entidad, desde, hasta, limite));
    }

    //Muestra todo lo que ha hecho un usuario
    @Operation(summary = "Auditorias de un usuario")
    @GetMapping("/usuario/{username}")
    public ResponseEntity<List<AuditoriaResponseDto>> porUsuario(@PathVariable String username) {
        return ResponseEntity.ok(auditoriaService.filtrar(username, null, null, null, null, null));
    }

    //Muestra solo los registros creados, modificados o borrados
    @Operation(summary = "Auditorias por tipo de operacion")
    @GetMapping("/operacion/{operacion}")
    public ResponseEntity<List<AuditoriaResponseDto>> porOperacion(@PathVariable TipoOperacion operacion) {
        return ResponseEntity.ok(auditoriaService.filtrar(null, operacion, null, null, null, null));
    }

    //Muestra todos los cambios de un mismo registro
    @Operation(summary = "Historial completo de un registro", description = "Ej: /entidad/Producto/5")
    @GetMapping("/entidad/{entidad}/{entidadId}")
    public ResponseEntity<List<AuditoriaResponseDto>> historial(@PathVariable String entidad, @PathVariable Long entidadId) {
        return ResponseEntity.ok(auditoriaService.historialDeRegistro(entidad, entidadId));
    }

    //Totales de cambios para ver de un vistazo
    @Operation(summary = "Resumen de auditoria", description = "Conteos por operacion, por usuario y por entidad")
    @GetMapping("/resumen")
    public ResponseEntity<ResumenAuditoriaDto> resumen(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde) {
        return ResponseEntity.ok(auditoriaService.resumen(desde));
    }

    //Muestra un cambio en especifico
    @Operation(summary = "Buscar registro de auditoria por id")
    @ApiResponse(responseCode = "404", description = "No existe")
    @GetMapping("/{id}")
    public ResponseEntity<AuditoriaResponseDto> buscarId(@PathVariable Long id) {
        return ResponseEntity.ok(auditoriaService.buscarId(id));
    }
}
