package com.k4.logitrack.controller;

import com.k4.logitrack.dto.request.LoginRequestDto;
import com.k4.logitrack.dto.request.RegistroRequestDto;
import com.k4.logitrack.dto.response.CiudadResponseDto;
import com.k4.logitrack.dto.response.LoginResponseDto;
import com.k4.logitrack.dto.response.UsuarioResponseDto;
import com.k4.logitrack.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//Rutas libres para iniciar sesion y registrarse
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "01. Autenticacion", description = "Login, registro y perfil del usuario")
public class AuthController {

    private final AuthService authService;

    //Revisa usuario y contrasena y entrega el pase de entrada (token)
    @Operation(summary = "Iniciar sesion", description = "Valida usuario y contrasena y devuelve el JWT con el rol")
    @SecurityRequirements //publico: no pide token
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login correcto, devuelve el token"),
            @ApiResponse(responseCode = "400", description = "Faltan datos"),
            @ApiResponse(responseCode = "401", description = "Usuario o contrasena incorrectos"),
            @ApiResponse(responseCode = "403", description = "Cuenta PENDIENTE o INACTIVA")
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto dto) {
        return ResponseEntity.ok(authService.login(dto));
    }

    //Guarda una solicitud de registro que queda esperando aprobacion
    @Operation(summary = "Registrarse", description = "Crea la persona y su usuario en estado PENDIENTE")
    @SecurityRequirements
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Registro creado, queda PENDIENTE de aprobacion"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o usuario/documento/correo repetido"),
            @ApiResponse(responseCode = "404", description = "La ciudad no existe")
    })
    @PostMapping("/register")
    public ResponseEntity<UsuarioResponseDto> registrar(@Valid @RequestBody RegistroRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(dto));
    }

    //Lista de ciudades para el formulario de registro
    @Operation(summary = "Ciudades del formulario de registro", description = "Lista publica de sedes")
    @SecurityRequirements
    @GetMapping("/ciudades")
    public ResponseEntity<List<CiudadResponseDto>> ciudades() {
        return ResponseEntity.ok(authService.ciudadesDisponibles());
    }

    //Muestra los datos de quien inicio sesion
    @Operation(summary = "Mi perfil", description = "Datos del usuario dueno del token")
    @ApiResponse(responseCode = "401", description = "Sin token o token invalido")
    @GetMapping("/me")
    public ResponseEntity<UsuarioResponseDto> perfil() {
        return ResponseEntity.ok(authService.perfilActual());
    }
}
