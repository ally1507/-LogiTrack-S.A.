package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.request.CiudadRequestDto;
import com.k4.logitrack.dto.response.CiudadResponseDto;
import com.k4.logitrack.model.Ciudad;
import org.springframework.stereotype.Component;

@Component
public class CiudadMapper {

    public Ciudad dtoToEntity(CiudadRequestDto dto) {
        if (dto == null) return null;
        Ciudad ciudad = new Ciudad();
        updateEntityFromDto(dto, ciudad);
        return ciudad;
    }

    public CiudadResponseDto entityToDto(Ciudad ciudad) {
        if (ciudad == null) return null;
        return new CiudadResponseDto(ciudad.getId(), ciudad.getNombre(), ciudad.getDepartamento());
    }

    public void updateEntityFromDto(CiudadRequestDto dto, Ciudad ciudad) {
        if (dto == null || ciudad == null) return;
        ciudad.setNombre(dto.nombre().trim());
        ciudad.setDepartamento(dto.departamento().trim());
    }
}
