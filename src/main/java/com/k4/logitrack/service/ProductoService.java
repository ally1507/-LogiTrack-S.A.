package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.ProductoRequestDto;
import com.k4.logitrack.dto.response.ProductoResponseDto;

import java.util.List;

//Lo que se puede hacer con los productos
public interface ProductoService {

    ProductoResponseDto guardar(ProductoRequestDto dto);

    ProductoResponseDto actualizar(ProductoRequestDto dto, Long id);

    List<ProductoResponseDto> listar(Long categoriaId, String nombre);

    ProductoResponseDto buscarId(Long id);

    void eliminar(Long id);
}
