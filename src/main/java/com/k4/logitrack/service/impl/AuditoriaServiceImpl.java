package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.response.AuditoriaResponseDto;
import com.k4.logitrack.dto.response.ConteoDto;
import com.k4.logitrack.dto.response.ResumenAuditoriaDto;
import com.k4.logitrack.mapper.AuditoriaMapper;
import com.k4.logitrack.model.enums.TipoOperacion;
import com.k4.logitrack.repository.AuditoriaRepository;
import com.k4.logitrack.service.AuditoriaService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Consultas sobre la auditoria. Es de solo lectura: los registros
 * los crea automaticamente el AuditoriaListener y nadie los puede editar ni borrar.
 */
@Service
@RequiredArgsConstructor
public class AuditoriaServiceImpl implements AuditoriaService {

    private static final int LIMITE_POR_DEFECTO = 200;
    private static final int LIMITE_MAXIMO = 1000;

    private final AuditoriaRepository auditoriaRepository;
    private final AuditoriaMapper auditoriaMapper;

    //Busca cambios con los filtros que lleguen
    @Override
    @Transactional(readOnly = true)
    public List<AuditoriaResponseDto> filtrar(String usuario, TipoOperacion operacion, String entidad,
                                              LocalDateTime desde, LocalDateTime hasta, Integer limite) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha 'desde' no puede ser posterior a 'hasta'");
        }
        int tope = limite == null ? LIMITE_POR_DEFECTO : Math.min(Math.max(limite, 1), LIMITE_MAXIMO);

        return auditoriaRepository.filtrar(vacioANull(usuario), operacion, vacioANull(entidad), desde, hasta,
                        PageRequest.of(0, tope))
                .stream()
                .map(auditoriaMapper::entityToDto)
                .toList();
    }

    //Busca un cambio por su id
    @Override
    @Transactional(readOnly = true)
    public AuditoriaResponseDto buscarId(Long id) {
        return auditoriaMapper.entityToDto(auditoriaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El registro de auditoria con id " + id + " no existe")));
    }

    //Toda la historia de un registro: ej. todos los cambios del Producto 5
    @Override
    @Transactional(readOnly = true)
    public List<AuditoriaResponseDto> historialDeRegistro(String entidad, Long entidadId) {
        return auditoriaRepository.findByEntidadAndEntidadIdOrderByFechaHoraDesc(entidad, entidadId)
                .stream()
                .map(auditoriaMapper::entityToDto)
                .toList();
    }

    //Totales de cambios por tipo, usuario y tabla
    @Override
    @Transactional(readOnly = true)
    public ResumenAuditoriaDto resumen(LocalDateTime desde) {
        List<ConteoDto> porOperacion = conteos(auditoriaRepository.contarPorOperacion(desde));
        long total = porOperacion.stream().mapToLong(ConteoDto::cantidad).sum();
        return new ResumenAuditoriaDto(total, porOperacion,
                conteos(auditoriaRepository.contarPorUsuario(desde)),
                conteos(auditoriaRepository.contarPorEntidad(desde)));
    }

    //Cada fila llega como [nombre, cantidad]
    private List<ConteoDto> conteos(List<Object[]> filas) {
        return filas.stream()
                .map(f -> new ConteoDto(String.valueOf(f[0]), ((Number) f[1]).longValue()))
                .toList();
    }

    //Si el texto llega vacio se toma como si no hubiera filtro
    private String vacioANull(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
