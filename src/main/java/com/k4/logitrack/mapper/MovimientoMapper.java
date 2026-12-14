package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.response.DetalleMovimientoResponseDto;
import com.k4.logitrack.dto.response.MovimientoResponseDto;
import com.k4.logitrack.model.Bodega;
import com.k4.logitrack.model.DetalleMovimiento;
import com.k4.logitrack.model.Movimiento;
import org.springframework.stereotype.Component;

import java.util.List;

//Convierte un movimiento en lo que se muestra al usuario
@Component
public class MovimientoMapper {

    //Movimiento completo con sus productos
    public MovimientoResponseDto entityToDto(Movimiento movimiento) {
        if (movimiento == null) return null;
        Bodega origen = movimiento.getBodegaOrigen();
        Bodega destino = movimiento.getBodegaDestino();

        List<DetalleMovimientoResponseDto> detalles = movimiento.getDetalles().stream()
                .map(this::detalleToDto)
                .toList();

        int totalUnidades = movimiento.getDetalles().stream()
                .mapToInt(DetalleMovimiento::getCantidad)
                .sum();

        return new MovimientoResponseDto(
                movimiento.getId(),
                movimiento.getFecha(),
                movimiento.getTipo(),
                movimiento.getUsuario().getUsername(),
                origen == null ? null : origen.getId(),
                origen == null ? null : origen.getNombre(),
                destino == null ? null : destino.getId(),
                destino == null ? null : destino.getNombre(),
                movimiento.getObservacion(),
                totalUnidades,
                detalles);
    }

    //Un producto del movimiento con cuanto habia antes y despues
    public DetalleMovimientoResponseDto detalleToDto(DetalleMovimiento d) {
        if (d == null) return null;
        return new DetalleMovimientoResponseDto(
                d.getId(),
                d.getProducto().getId(),
                d.getProducto().getNombre(),
                d.getCantidad(),
                d.getStockAnteriorOrigen(),
                d.getStockNuevoOrigen(),
                d.getStockAnteriorDestino(),
                d.getStockNuevoDestino());
    }
}
