package com.k4.logitrack.service;

import com.k4.logitrack.dto.response.InventarioResponseDto;

import java.util.List;

//Lo que se puede hacer con el inventario
public interface InventarioService {

    List<InventarioResponseDto> listar(Long bodegaId, Long ciudadId);

    InventarioResponseDto consultar(Long bodegaId, Long productoId);

    List<InventarioResponseDto> stockBajo(Long bodegaId, Integer limite);
}
