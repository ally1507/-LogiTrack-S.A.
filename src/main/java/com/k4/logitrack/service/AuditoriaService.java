package com.k4.logitrack.service;

import com.k4.logitrack.dto.response.AuditoriaResponseDto;
import com.k4.logitrack.dto.response.ResumenAuditoriaDto;
import com.k4.logitrack.model.enums.TipoOperacion;

import java.time.LocalDateTime;
import java.util.List;

//Lo que se puede hacer con la auditoria
public interface AuditoriaService {

    List<AuditoriaResponseDto> filtrar(String usuario, TipoOperacion operacion, String entidad,
                                       LocalDateTime desde, LocalDateTime hasta, Integer limite);

    AuditoriaResponseDto buscarId(Long id);

    List<AuditoriaResponseDto> historialDeRegistro(String entidad, Long entidadId);

    ResumenAuditoriaDto resumen(LocalDateTime desde);
}
