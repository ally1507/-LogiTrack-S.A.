package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.response.InventarioResponseDto;
import com.k4.logitrack.mapper.InventarioMapper;
import com.k4.logitrack.model.Bodega;
import com.k4.logitrack.model.Inventario;
import com.k4.logitrack.model.Producto;
import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.repository.BodegaRepository;
import com.k4.logitrack.repository.InventarioRepository;
import com.k4.logitrack.repository.ProductoRepository;
import com.k4.logitrack.security.AlcanceBodegas;
import com.k4.logitrack.security.UsuarioActual;
import com.k4.logitrack.service.InventarioService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Consultas de stock por bodega y por sede. Solo lectura:
 * el inventario cambia unicamente a traves de MovimientoService.
 */
@Service
public class InventarioServiceImpl implements InventarioService {

    private final InventarioRepository inventarioRepository;
    private final BodegaRepository bodegaRepository;
    private final ProductoRepository productoRepository;
    private final InventarioMapper inventarioMapper;
    private final UsuarioActual usuarioActual;
    private final AlcanceBodegas alcanceBodegas;
    private final int stockMinimo;

    public InventarioServiceImpl(InventarioRepository inventarioRepository, BodegaRepository bodegaRepository,
                                 ProductoRepository productoRepository, InventarioMapper inventarioMapper,
                                 UsuarioActual usuarioActual, AlcanceBodegas alcanceBodegas,
                                 @Value("${logitrack.stock-minimo}") int stockMinimo) {
        this.inventarioRepository = inventarioRepository;
        this.bodegaRepository = bodegaRepository;
        this.productoRepository = productoRepository;
        this.inventarioMapper = inventarioMapper;
        this.usuarioActual = usuarioActual;
        this.alcanceBodegas = alcanceBodegas;
        this.stockMinimo = stockMinimo;
    }

    //Lista el inventario por bodega, por ciudad o todo
    @Override
    @Transactional(readOnly = true)
    public List<InventarioResponseDto> listar(Long bodegaId, Long ciudadId) {
        Usuario actual = usuarioActual.obtener();
        List<Long> visibles = alcanceBodegas.idsVisibles(actual);
        List<Inventario> inventario;

        if (bodegaId != null) {
            alcanceBodegas.validarAcceso(actual, bodegaId);
            inventario = inventarioRepository.findByBodegaId(bodegaId);
        } else if (ciudadId != null) {
            inventario = inventarioRepository.findByBodegaCiudadId(ciudadId);
        } else {
            inventario = visibles == null ? inventarioRepository.findAll() : inventarioRepository.findByBodegaIdIn(visibles);
        }

        return inventario.stream()
                .filter(i -> visibles == null || visibles.contains(i.getBodega().getId()))
                .map(inventarioMapper::entityToDto)
                .toList();
    }

    //Consulta previa: cuanto hay de un producto en una bodega antes de registrar un movimiento
    @Override
    @Transactional(readOnly = true)
    public InventarioResponseDto consultar(Long bodegaId, Long productoId) {
        alcanceBodegas.validarAcceso(usuarioActual.obtener(), bodegaId);
        Bodega bodega = bodegaRepository.findById(bodegaId)
                .orElseThrow(() -> new EntityNotFoundException("La bodega con id " + bodegaId + " no existe"));
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new EntityNotFoundException("El producto con id " + productoId + " no existe"));

        return inventarioRepository.findByBodegaIdAndProductoId(bodegaId, productoId)
                .map(inventarioMapper::entityToDto)
                //Si nunca ha tenido ese producto, la cantidad es 0
                .orElse(new InventarioResponseDto(null, bodega.getId(), bodega.getNombre(),
                        bodega.getCiudad().getNombre(), producto.getId(), producto.getNombre(),
                        producto.getCategoria().getNombre(), 0, true));
    }

    //Productos con stock bajo (por defecto < 10 unidades)
    @Override
    @Transactional(readOnly = true)
    public List<InventarioResponseDto> stockBajo(Long bodegaId, Integer limite) {
        Usuario actual = usuarioActual.obtener();
        List<Long> visibles = alcanceBodegas.idsVisibles(actual);
        int tope = limite == null ? stockMinimo : limite;

        List<Inventario> inventario;
        if (bodegaId != null) {
            alcanceBodegas.validarAcceso(actual, bodegaId);
            inventario = inventarioRepository.findByBodegaIdAndCantidadLessThanOrderByCantidadAsc(bodegaId, tope);
        } else {
            inventario = inventarioRepository.findByCantidadLessThanOrderByCantidadAsc(tope);
        }

        return inventario.stream()
                .filter(i -> visibles == null || visibles.contains(i.getBodega().getId()))
                .map(inventarioMapper::entityToDto)
                .toList();
    }
}
