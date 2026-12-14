package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.request.CategoriaRequestDto;
import com.k4.logitrack.dto.response.CategoriaResponseDto;
import com.k4.logitrack.model.Categoria;
import org.springframework.stereotype.Component;

//Pasa los datos de categoria del formulario a la base de datos y al reves
@Component
public class CategoriaMapper {

    //Formulario -> categoria nueva
    public Categoria dtoToEntity(CategoriaRequestDto dto) {
        if (dto == null) return null;
        Categoria categoria = new Categoria();
        updateEntityFromDto(dto, categoria);
        return categoria;
    }

    //Categoria -> lo que se muestra
    public CategoriaResponseDto entityToDto(Categoria categoria) {
        if (categoria == null) return null;
        return new CategoriaResponseDto(categoria.getId(), categoria.getNombre(), categoria.getDescripcion());
    }

    //Copia los datos nuevos sobre la categoria existente
    public void updateEntityFromDto(CategoriaRequestDto dto, Categoria categoria) {
        if (dto == null || categoria == null) return;
        categoria.setNombre(dto.nombre().trim());
        categoria.setDescripcion(dto.descripcion());
    }
}
