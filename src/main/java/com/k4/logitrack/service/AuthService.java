package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.LoginRequestDto;
import com.k4.logitrack.dto.request.RegistroRequestDto;
import com.k4.logitrack.dto.response.CiudadResponseDto;
import com.k4.logitrack.dto.response.LoginResponseDto;
import com.k4.logitrack.dto.response.UsuarioResponseDto;

import java.util.List;

//Lo que se puede hacer para entrar y registrarse
public interface AuthService {

    LoginResponseDto login(LoginRequestDto dto);

    UsuarioResponseDto registrar(RegistroRequestDto dto);

    UsuarioResponseDto perfilActual();

    List<CiudadResponseDto> ciudadesDisponibles();
}
