package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.request.CategoriaRequestDto;
import com.k4.logitrack.dto.response.CategoriaResponseDto;
import com.k4.logitrack.model.Categoria;
import org.springframework.stereotype.Component;

@Component
public class CategoriaMapper {

    public Categoria dtoToEntity(CategoriaRequestDto dto) {
        if (dto == null) return null;
        Categoria categoria = new Categoria();
        updateEntityFromDto(dto, categoria);
        return categoria;
    }

    public CategoriaResponseDto entityToDto(Categoria categoria) {
        if (categoria == null) return null;
        return new CategoriaResponseDto(categoria.getId(), categoria.getNombre(), categoria.getDescripcion());
    }

    public void updateEntityFromDto(CategoriaRequestDto dto, Categoria categoria) {
        if (dto == null || categoria == null) return;
        categoria.setNombre(dto.nombre().trim());
        categoria.setDescripcion(dto.descripcion());
    }
}
