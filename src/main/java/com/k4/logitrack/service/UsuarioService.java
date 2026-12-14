package com.k4.logitrack.service;

import com.k4.logitrack.dto.response.MensajeResponseDto;
import com.k4.logitrack.dto.response.UsuarioResponseDto;
import com.k4.logitrack.model.enums.EstadoUsuario;

import java.util.List;

public interface UsuarioService {

    List<UsuarioResponseDto> listar(EstadoUsuario estado, Long ciudadId);

    UsuarioResponseDto buscarId(Long id);

    UsuarioResponseDto aprobar(Long id);

    MensajeResponseDto denegar(Long id);

    UsuarioResponseDto inactivar(Long id);

    UsuarioResponseDto reactivar(Long id);
}
