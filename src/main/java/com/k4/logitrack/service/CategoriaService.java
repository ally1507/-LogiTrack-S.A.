package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.CategoriaRequestDto;
import com.k4.logitrack.dto.response.CategoriaResponseDto;

import java.util.List;

//Lo que se puede hacer con las categorias
public interface CategoriaService {

    CategoriaResponseDto guardar(CategoriaRequestDto dto);

    CategoriaResponseDto actualizar(CategoriaRequestDto dto, Long id);

    List<CategoriaResponseDto> listar();

    CategoriaResponseDto buscarId(Long id);

    void eliminar(Long id);
}
