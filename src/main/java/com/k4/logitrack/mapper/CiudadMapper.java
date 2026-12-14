package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.request.CiudadRequestDto;
import com.k4.logitrack.dto.response.CiudadResponseDto;
import com.k4.logitrack.model.Ciudad;
import org.springframework.stereotype.Component;

//Pasa los datos de ciudad del formulario a la base de datos y al reves
@Component
public class CiudadMapper {

    //Formulario -> ciudad nueva
    public Ciudad dtoToEntity(CiudadRequestDto dto) {
        if (dto == null) return null;
        Ciudad ciudad = new Ciudad();
        updateEntityFromDto(dto, ciudad);
        return ciudad;
    }

    //Ciudad -> lo que se muestra
    public CiudadResponseDto entityToDto(Ciudad ciudad) {
        if (ciudad == null) return null;
        return new CiudadResponseDto(ciudad.getId(), ciudad.getNombre(), ciudad.getDepartamento());
    }

    //Copia los datos nuevos sobre la ciudad existente
    public void updateEntityFromDto(CiudadRequestDto dto, Ciudad ciudad) {
        if (dto == null || ciudad == null) return;
        ciudad.setNombre(dto.nombre().trim());
        ciudad.setDepartamento(dto.departamento().trim());
    }
}
