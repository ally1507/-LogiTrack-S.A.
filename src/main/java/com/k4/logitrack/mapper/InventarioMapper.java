package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.response.InventarioResponseDto;
import com.k4.logitrack.model.Inventario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

//Convierte el inventario en lo que se muestra al usuario
@Component
public class InventarioMapper {

    @Value("${logitrack.stock-minimo}")
    private int stockMinimo;

    public InventarioResponseDto entityToDto(Inventario inventario) {
        if (inventario == null) return null;
        return new InventarioResponseDto(
                inventario.getId(),
                inventario.getBodega().getId(),
                inventario.getBodega().getNombre(),
                inventario.getBodega().getCiudad().getNombre(),
                inventario.getProducto().getId(),
                inventario.getProducto().getNombre(),
                inventario.getProducto().getCategoria().getNombre(),
                inventario.getCantidad(),
                inventario.getCantidad() < stockMinimo);
    }
}
