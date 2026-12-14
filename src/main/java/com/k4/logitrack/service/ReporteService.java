package com.k4.logitrack.service;

import com.k4.logitrack.dto.response.*;

import java.time.LocalDateTime;
import java.util.List;

//Lo que se puede consultar en los reportes
public interface ReporteService {

    ResumenGeneralDto resumen(Long ciudadId);

    List<StockBodegaDto> stockPorBodega(Long ciudadId);

    List<StockCiudadDto> stockPorCiudad();

    List<ProductoMovidoDto> productosMasMovidos(Integer limite, LocalDateTime desde, LocalDateTime hasta, Long ciudadId);

    List<MovimientosPorTipoDto> movimientosPorTipo(LocalDateTime desde, LocalDateTime hasta, Long ciudadId);

    List<MovimientosPorDiaDto> movimientosPorDia(Integer dias, Long ciudadId);

    DashboardDto dashboard(Long ciudadId);
}
