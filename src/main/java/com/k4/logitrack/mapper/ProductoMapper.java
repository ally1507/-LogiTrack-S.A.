package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.request.ProductoRequestDto;
import com.k4.logitrack.dto.response.ProductoResponseDto;
import com.k4.logitrack.model.Categoria;
import com.k4.logitrack.model.Producto;
import org.springframework.stereotype.Component;

@Component
public class ProductoMapper {

    public Producto dtoToEntity(ProductoRequestDto dto, Categoria categoria) {
        if (dto == null) return null;
        Producto producto = new Producto();
        updateEntityFromDto(dto, producto, categoria);
        return producto;
    }

    // stockTotal = suma del producto en todas las bodegas (o en las bodegas visibles)
    public ProductoResponseDto entityToDto(Producto producto, Long stockTotal) {
        if (producto == null) return null;
        return new ProductoResponseDto(
                producto.getId(),
                producto.getNombre(),
                producto.getPrecio(),
                producto.getCategoria().getId(),
                producto.getCategoria().getNombre(),
                stockTotal);
    }

    public void updateEntityFromDto(ProductoRequestDto dto, Producto producto, Categoria categoria) {
        if (dto == null || producto == null) return;
        producto.setNombre(dto.nombre().trim());
        producto.setPrecio(dto.precio());
        producto.setCategoria(categoria);
    }
}
