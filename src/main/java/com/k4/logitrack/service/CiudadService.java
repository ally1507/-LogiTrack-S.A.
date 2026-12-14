package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.CiudadRequestDto;
import com.k4.logitrack.dto.response.CiudadResponseDto;

import java.util.List;

//Lo que se puede hacer con las ciudades
public interface CiudadService {

    CiudadResponseDto guardar(CiudadRequestDto dto);

    CiudadResponseDto actualizar(CiudadRequestDto dto, Long id);

    List<CiudadResponseDto> listar();

    CiudadResponseDto buscarId(Long id);

    void eliminar(Long id);
}
