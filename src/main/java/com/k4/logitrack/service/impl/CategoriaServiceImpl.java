package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.request.CategoriaRequestDto;
import com.k4.logitrack.dto.response.CategoriaResponseDto;
import com.k4.logitrack.mapper.CategoriaMapper;
import com.k4.logitrack.model.Categoria;
import com.k4.logitrack.repository.CategoriaRepository;
import com.k4.logitrack.repository.ProductoRepository;
import com.k4.logitrack.service.CategoriaService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final CategoriaMapper categoriaMapper;

    @Override
    @Transactional
    public CategoriaResponseDto guardar(CategoriaRequestDto dto) {
        if (categoriaRepository.existsByNombreIgnoreCase(dto.nombre().trim())) {
            throw new IllegalArgumentException("Ya existe una categoria llamada '" + dto.nombre().trim() + "'");
        }
        return categoriaMapper.entityToDto(categoriaRepository.save(categoriaMapper.dtoToEntity(dto)));
    }

    @Override
    @Transactional
    public CategoriaResponseDto actualizar(CategoriaRequestDto dto, Long id) {
        Categoria categoria = buscar(id);
        if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(dto.nombre().trim(), id)) {
            throw new IllegalArgumentException("Ya existe otra categoria llamada '" + dto.nombre().trim() + "'");
        }
        categoriaMapper.updateEntityFromDto(dto, categoria);
        return categoriaMapper.entityToDto(categoriaRepository.save(categoria));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaResponseDto> listar() {
        return categoriaRepository.findAll().stream().map(categoriaMapper::entityToDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoriaResponseDto buscarId(Long id) {
        return categoriaMapper.entityToDto(buscar(id));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscar(id);
        if (productoRepository.existsByCategoriaId(id)) {
            throw new IllegalArgumentException("No se puede eliminar la categoria: tiene productos asociados");
        }
        categoriaRepository.delete(categoria);
    }

    private Categoria buscar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("La categoria con id " + id + " no existe"));
    }
}
