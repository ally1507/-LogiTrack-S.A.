package com.k4.logitrack.controller;

import com.k4.logitrack.dto.response.MensajeResponseDto;
import com.k4.logitrack.dto.response.UsuarioResponseDto;
import com.k4.logitrack.model.enums.EstadoUsuario;
import com.k4.logitrack.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//Rutas para manejar los usuarios (asesor y administrador)
@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','ASESOR')")
@Tag(name = "02. Gestion de usuarios (ASESOR / ADMIN)",
        description = "Aprobar, denegar, inactivar y reactivar cuentas. El asesor solo gestiona EMPLEADOS de su sede")
public class UsuarioController {

    private final UsuarioService usuarioService;

    //Lista usuarios, se puede filtrar por estado y ciudad
    @Operation(summary = "Listar usuarios", description = "Filtros opcionales. Un ASESOR siempre ve solo su sede")
    @GetMapping
    public ResponseEntity<List<UsuarioResponseDto>> listar(
            @Parameter(description = "PENDIENTE, ACTIVO o INACTIVO") @RequestParam(required = false) EstadoUsuario estado,
            @Parameter(description = "Id de la ciudad (solo ADMIN)") @RequestParam(required = false) Long ciudadId) {
        return ResponseEntity.ok(usuarioService.listar(estado, ciudadId));
    }

    //Solicitudes que esperan aprobacion
    @Operation(summary = "Solicitudes pendientes", description = "Atajo de listar con estado=PENDIENTE")
    @GetMapping("/pendientes")
    public ResponseEntity<List<UsuarioResponseDto>> pendientes() {
        return ResponseEntity.ok(usuarioService.listar(EstadoUsuario.PENDIENTE, null));
    }

    //Muestra un solo usuario
    @Operation(summary = "Buscar usuario por id")
    @ApiResponse(responseCode = "404", description = "El usuario no existe")
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDto> buscarId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.buscarId(id));
    }

    //Acepta una solicitud: el usuario ya puede entrar
    @Operation(summary = "Aprobar solicitud", description = "PENDIENTE -> ACTIVO")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario activado"),
            @ApiResponse(responseCode = "400", description = "El usuario no esta PENDIENTE"),
            @ApiResponse(responseCode = "403", description = "No puede gestionar ese usuario"),
            @ApiResponse(responseCode = "404", description = "El usuario no existe")
    })
    @PatchMapping("/{id}/aprobar")
    public ResponseEntity<UsuarioResponseDto> aprobar(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.aprobar(id));
    }

    //Rechaza una solicitud y la borra
    @Operation(summary = "Denegar solicitud", description = "PENDIENTE -> se elimina la persona y su usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Solicitud eliminada"),
            @ApiResponse(responseCode = "400", description = "El usuario no esta PENDIENTE"),
            @ApiResponse(responseCode = "403", description = "No puede gestionar ese usuario")
    })
    @DeleteMapping("/{id}/denegar")
    public ResponseEntity<MensajeResponseDto> denegar(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.denegar(id));
    }

    //Desactiva a un usuario (por ejemplo, un despido)
    @Operation(summary = "Inactivar (despido)", description = "ACTIVO -> INACTIVO; deja sus bodegas sin encargado")
    @PatchMapping("/{id}/inactivar")
    public ResponseEntity<UsuarioResponseDto> inactivar(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.inactivar(id));
    }

    //Vuelve a activar a un usuario
    @Operation(summary = "Reactivar", description = "INACTIVO -> ACTIVO (recontratacion o vuelta tras inactividad)")
    @PatchMapping("/{id}/reactivar")
    public ResponseEntity<UsuarioResponseDto> reactivar(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.reactivar(id));
    }
}
