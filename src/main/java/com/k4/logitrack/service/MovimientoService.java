package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.MovimientoRequestDto;
import com.k4.logitrack.dto.response.MovimientoResponseDto;
import com.k4.logitrack.model.enums.TipoMovimiento;

import java.time.LocalDateTime;
import java.util.List;

//Lo que se puede hacer con los movimientos
public interface MovimientoService {

    MovimientoResponseDto registrar(MovimientoRequestDto dto);

    List<MovimientoResponseDto> listar(TipoMovimiento tipo, Long bodegaId, Long ciudadId,
                                       LocalDateTime desde, LocalDateTime hasta);

    MovimientoResponseDto buscarId(Long id);
}
