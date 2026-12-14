package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.request.CiudadRequestDto;
import com.k4.logitrack.dto.response.CiudadResponseDto;
import com.k4.logitrack.mapper.CiudadMapper;
import com.k4.logitrack.model.Ciudad;
import com.k4.logitrack.repository.BodegaRepository;
import com.k4.logitrack.repository.CiudadRepository;
import com.k4.logitrack.repository.PersonaRepository;
import com.k4.logitrack.service.CiudadService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

//Aqui estan las reglas de las ciudades
@Service
@RequiredArgsConstructor
public class CiudadServiceImpl implements CiudadService {

    private final CiudadRepository ciudadRepository;
    private final BodegaRepository bodegaRepository;
    private final PersonaRepository personaRepository;
    private final CiudadMapper ciudadMapper;

    //Crea la ciudad
    @Override
    @Transactional
    public CiudadResponseDto guardar(CiudadRequestDto dto) {
        if (ciudadRepository.existsByNombreIgnoreCase(dto.nombre().trim())) {
            throw new IllegalArgumentException("Ya existe una ciudad llamada '" + dto.nombre().trim() + "'");
        }
        return ciudadMapper.entityToDto(ciudadRepository.save(ciudadMapper.dtoToEntity(dto)));
    }

    //Cambia la ciudad
    @Override
    @Transactional
    public CiudadResponseDto actualizar(CiudadRequestDto dto, Long id) {
        Ciudad ciudad = buscar(id);
        if (ciudadRepository.existsByNombreIgnoreCaseAndIdNot(dto.nombre().trim(), id)) {
            throw new IllegalArgumentException("Ya existe otra ciudad llamada '" + dto.nombre().trim() + "'");
        }
        ciudadMapper.updateEntityFromDto(dto, ciudad);
        return ciudadMapper.entityToDto(ciudadRepository.save(ciudad));
    }

    //Lista todas las ciudades
    @Override
    @Transactional(readOnly = true)
    public List<CiudadResponseDto> listar() {
        return ciudadRepository.findAll().stream().map(ciudadMapper::entityToDto).toList();
    }

    //Busca una ciudad
    @Override
    @Transactional(readOnly = true)
    public CiudadResponseDto buscarId(Long id) {
        return ciudadMapper.entityToDto(buscar(id));
    }

    //No se elimina una sede que tiene bodegas o personas asociadas
    @Override
    @Transactional
    public void eliminar(Long id) {
        Ciudad ciudad = buscar(id);
        if (bodegaRepository.existsByCiudadId(id)) {
            throw new IllegalArgumentException("No se puede eliminar la ciudad: tiene bodegas registradas");
        }
        if (personaRepository.existsByCiudadId(id)) {
            throw new IllegalArgumentException("No se puede eliminar la ciudad: tiene personas registradas");
        }
        ciudadRepository.delete(ciudad);
    }

    //Busca la ciudad o avisa que no existe
    private Ciudad buscar(Long id) {
        return ciudadRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("La ciudad con id " + id + " no existe"));
    }
}
