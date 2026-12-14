package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.request.BodegaRequestDto;
import com.k4.logitrack.dto.response.BodegaResponseDto;
import com.k4.logitrack.model.Bodega;
import com.k4.logitrack.model.Ciudad;
import com.k4.logitrack.model.Usuario;
import org.springframework.stereotype.Component;

//Pasa los datos de bodega del formulario a la base de datos y al reves
@Component
public class BodegaMapper {

    // La ciudad y el encargado se buscan antes por sus ids
    public Bodega dtoToEntity(BodegaRequestDto dto, Ciudad ciudad, Usuario encargado) {
        if (dto == null) return null;
        Bodega bodega = new Bodega();
        updateEntityFromDto(dto, bodega, ciudad, encargado);
        return bodega;
    }

    //Convierte la bodega en lo que se muestra, con cuanto tiene ocupado
    public BodegaResponseDto entityToDto(Bodega bodega, Long unidadesOcupadas) {
        if (bodega == null) return null;
        Usuario encargado = bodega.getEncargado();
        return new BodegaResponseDto(
                bodega.getId(),
                bodega.getNombre(),
                bodega.getUbicacion(),
                bodega.getCapacidad(),
                unidadesOcupadas,
                bodega.getCiudad().getId(),
                bodega.getCiudad().getNombre(),
                encargado == null ? null : encargado.getId(),
                encargado == null ? null : encargado.getPersona().getNombre() + " " + encargado.getPersona().getApellido());
    }

    //Copia los datos nuevos sobre la bodega existente
    public void updateEntityFromDto(BodegaRequestDto dto, Bodega bodega, Ciudad ciudad, Usuario encargado) {
        if (dto == null || bodega == null) return;
        bodega.setNombre(dto.nombre().trim());
        bodega.setUbicacion(dto.ubicacion().trim());
        bodega.setCapacidad(dto.capacidad());
        bodega.setCiudad(ciudad);
        bodega.setEncargado(encargado);
    }
}
