package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.request.ProductoRequestDto;
import com.k4.logitrack.dto.response.ProductoResponseDto;
import com.k4.logitrack.mapper.ProductoMapper;
import com.k4.logitrack.model.Categoria;
import com.k4.logitrack.model.Inventario;
import com.k4.logitrack.model.Producto;
import com.k4.logitrack.repository.CategoriaRepository;
import com.k4.logitrack.repository.DetalleMovimientoRepository;
import com.k4.logitrack.repository.InventarioRepository;
import com.k4.logitrack.repository.ProductoRepository;
import com.k4.logitrack.service.ProductoService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Catalogo de productos. El stock no se edita aqui: cambia solo con movimientos
 * (entradas, salidas y transferencias), asi todo cambio de stock queda en el historial.
 */
@Service
@RequiredArgsConstructor
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final InventarioRepository inventarioRepository;
    private final DetalleMovimientoRepository detalleMovimientoRepository;
    private final ProductoMapper productoMapper;

    //Crea el producto
    @Override
    @Transactional
    public ProductoResponseDto guardar(ProductoRequestDto dto) {
        if (productoRepository.existsByNombreIgnoreCase(dto.nombre().trim())) {
            throw new IllegalArgumentException("Ya existe un producto llamado '" + dto.nombre().trim() + "'");
        }
        Producto producto = productoRepository.save(productoMapper.dtoToEntity(dto, buscarCategoria(dto.categoriaId())));
        return productoMapper.entityToDto(producto, 0L);
    }

    //Cambia el producto
    @Override
    @Transactional
    public ProductoResponseDto actualizar(ProductoRequestDto dto, Long id) {
        Producto producto = buscar(id);
        if (productoRepository.existsByNombreIgnoreCaseAndIdNot(dto.nombre().trim(), id)) {
            throw new IllegalArgumentException("Ya existe otro producto llamado '" + dto.nombre().trim() + "'");
        }
        productoMapper.updateEntityFromDto(dto, producto, buscarCategoria(dto.categoriaId()));
        return productoMapper.entityToDto(productoRepository.save(producto), stockTotal(id));
    }

    //Lista productos con los filtros que lleguen
    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponseDto> listar(Long categoriaId, String nombre) {
        List<Producto> productos;
        if (categoriaId != null) {
            productos = productoRepository.findByCategoriaId(categoriaId);
        } else if (nombre != null && !nombre.isBlank()) {
            productos = productoRepository.findByNombreContainingIgnoreCase(nombre.trim());
        } else {
            productos = productoRepository.findAll();
        }
        return productos.stream()
                .map(p -> productoMapper.entityToDto(p, stockTotal(p.getId())))
                .toList();
    }

    //Busca un producto
    @Override
    @Transactional(readOnly = true)
    public ProductoResponseDto buscarId(Long id) {
        return productoMapper.entityToDto(buscar(id), stockTotal(id));
    }

    //Solo se elimina un producto sin stock y sin historial de movimientos
    @Override
    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscar(id);
        if (detalleMovimientoRepository.existsByProductoId(id)) {
            throw new IllegalArgumentException("No se puede eliminar el producto: tiene movimientos en su historial");
        }
        if (inventarioRepository.existsByProductoIdAndCantidadGreaterThan(id, 0)) {
            throw new IllegalArgumentException("No se puede eliminar el producto: todavia tiene stock en alguna bodega");
        }
        for (Inventario inventario : inventarioRepository.findByProductoId(id)) {
            inventarioRepository.delete(inventario);
        }
        productoRepository.delete(producto);
    }

    //Suma cuanto hay del producto en todas las bodegas
    private Long stockTotal(Long productoId) {
        return inventarioRepository.sumarCantidadPorProducto(productoId);
    }

    //Busca el producto o avisa que no existe
    private Producto buscar(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El producto con id " + id + " no existe"));
    }

    //Busca la categoria o avisa que no existe
    private Categoria buscarCategoria(Long categoriaId) {
        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new EntityNotFoundException("La categoria con id " + categoriaId + " no existe"));
    }
}
