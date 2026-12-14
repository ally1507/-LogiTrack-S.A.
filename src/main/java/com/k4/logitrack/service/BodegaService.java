package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.BodegaRequestDto;
import com.k4.logitrack.dto.response.BodegaDestinoDto;
import com.k4.logitrack.dto.response.BodegaResponseDto;

import java.util.List;

//Lo que se puede hacer con las bodegas
public interface BodegaService {

    BodegaResponseDto guardar(BodegaRequestDto dto);

    BodegaResponseDto actualizar(BodegaRequestDto dto, Long id);

    List<BodegaResponseDto> listar(Long ciudadId);

    BodegaResponseDto buscarId(Long id);

    List<BodegaDestinoDto> listarDestinos();

    void eliminar(Long id);
}
