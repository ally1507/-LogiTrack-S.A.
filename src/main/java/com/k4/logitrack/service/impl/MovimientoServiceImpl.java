package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.request.DetalleMovimientoRequestDto;
import com.k4.logitrack.dto.request.MovimientoRequestDto;
import com.k4.logitrack.dto.response.MovimientoResponseDto;
import com.k4.logitrack.mapper.MovimientoMapper;
import com.k4.logitrack.model.*;
import com.k4.logitrack.model.enums.TipoMovimiento;
import com.k4.logitrack.repository.BodegaRepository;
import com.k4.logitrack.repository.InventarioRepository;
import com.k4.logitrack.repository.MovimientoRepository;
import com.k4.logitrack.repository.ProductoRepository;
import com.k4.logitrack.security.AlcanceBodegas;
import com.k4.logitrack.security.UsuarioActual;
import com.k4.logitrack.service.MovimientoService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Registra entradas, salidas y transferencias y actualiza el inventario.
 *
 *  ENTRADA       -> solo destino. Suma.          Valida capacidad del destino.
 *  SALIDA        -> solo origen.  Resta.         Valida stock suficiente.
 *  TRANSFERENCIA -> origen y destino distintos. Resta en origen y suma en destino.
 *
 * Todo ocurre en UNA transaccion: si un solo producto falla (ej. no hay stock),
 * no se guarda nada del movimiento (rollback).
 */
@Service
@RequiredArgsConstructor
public class MovimientoServiceImpl implements MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final BodegaRepository bodegaRepository;
    private final ProductoRepository productoRepository;
    private final InventarioRepository inventarioRepository;
    private final MovimientoMapper movimientoMapper;
    private final UsuarioActual usuarioActual;
    private final AlcanceBodegas alcanceBodegas;

    //Revisa todo, mueve las cantidades y guarda el movimiento
    @Override
    @Transactional
    public MovimientoResponseDto registrar(MovimientoRequestDto dto) {
        Usuario usuario = usuarioActual.obtener();
        validarBodegasSegunTipo(dto);
        validarProductosNoRepetidos(dto.detalles());

        Bodega origen = dto.bodegaOrigenId() == null ? null : buscarBodega(dto.bodegaOrigenId());
        Bodega destino = dto.bodegaDestinoId() == null ? null : buscarBodega(dto.bodegaDestinoId());

        //Un empleado solo opera desde sus bodegas: la que entrega en salidas/transferencias
        //y la que recibe en entradas. En una transferencia el destino puede ser de otra sede.
        if (origen != null) {
            alcanceBodegas.validarAcceso(usuario, origen.getId());
        } else {
            alcanceBodegas.validarAcceso(usuario, destino.getId());
        }

        //Capacidad: lo que ya hay + lo que entra no puede superar la capacidad del destino
        if (destino != null) {
            validarCapacidad(destino, dto.detalles());
        }

        Movimiento movimiento = new Movimiento();
        movimiento.setFecha(LocalDateTime.now().withNano(0));
        movimiento.setTipo(dto.tipo());
        movimiento.setUsuario(usuario);
        movimiento.setBodegaOrigen(origen);
        movimiento.setBodegaDestino(destino);
        movimiento.setObservacion(dto.observacion());

        for (DetalleMovimientoRequestDto item : dto.detalles()) {
            Producto producto = productoRepository.findById(item.productoId())
                    .orElseThrow(() -> new EntityNotFoundException("El producto con id " + item.productoId() + " no existe"));

            DetalleMovimiento detalle = new DetalleMovimiento();
            detalle.setProducto(producto);
            detalle.setCantidad(item.cantidad());

            if (origen != null) {
                restar(origen, producto, item.cantidad(), detalle);
            }
            if (destino != null) {
                sumar(destino, producto, item.cantidad(), detalle);
            }
            movimiento.agregarDetalle(detalle);
        }

        //cascade ALL: se guardan tambien los detalles
        return movimientoMapper.entityToDto(movimientoRepository.save(movimiento));
    }

    //Lista los movimientos que el usuario puede ver
    @Override
    @Transactional(readOnly = true)
    public List<MovimientoResponseDto> listar(TipoMovimiento tipo, Long bodegaId, Long ciudadId,
                                              LocalDateTime desde, LocalDateTime hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha 'desde' no puede ser posterior a 'hasta'");
        }
        Usuario actual = usuarioActual.obtener();
        if (bodegaId != null) {
            alcanceBodegas.validarAcceso(actual, bodegaId);
        }
        //Se calcula una sola vez que bodegas ve el usuario (null = todas)
        List<Long> visibles = alcanceBodegas.idsVisibles(actual);

        return movimientoRepository.filtrar(tipo, bodegaId, ciudadId, desde, hasta).stream()
                .filter(m -> esVisible(visibles, m))
                .map(movimientoMapper::entityToDto)
                .toList();
    }

    //Busca un movimiento si el usuario lo puede ver
    @Override
    @Transactional(readOnly = true)
    public MovimientoResponseDto buscarId(Long id) {
        Movimiento movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El movimiento con id " + id + " no existe"));
        if (!esVisible(alcanceBodegas.idsVisibles(usuarioActual.obtener()), movimiento)) {
            throw new AccessDeniedException("No tiene acceso a este movimiento");
        }
        return movimientoMapper.entityToDto(movimiento);
    }

    // ----------------- reglas del negocio -----------------

    //Revisa que cada tipo tenga las bodegas correctas
    private void validarBodegasSegunTipo(MovimientoRequestDto dto) {
        Long origen = dto.bodegaOrigenId();
        Long destino = dto.bodegaDestinoId();
        switch (dto.tipo()) {
            case ENTRADA -> {
                if (destino == null || origen != null) {
                    throw new IllegalArgumentException("Una ENTRADA solo lleva bodegaDestinoId (sin bodegaOrigenId)");
                }
            }
            case SALIDA -> {
                if (origen == null || destino != null) {
                    throw new IllegalArgumentException("Una SALIDA solo lleva bodegaOrigenId (sin bodegaDestinoId)");
                }
            }
            case TRANSFERENCIA -> {
                if (origen == null || destino == null) {
                    throw new IllegalArgumentException("Una TRANSFERENCIA necesita bodegaOrigenId y bodegaDestinoId");
                }
                if (origen.equals(destino)) {
                    throw new IllegalArgumentException("La bodega origen y la bodega destino deben ser distintas");
                }
            }
        }
    }

    //Un producto no puede ir dos veces en el mismo movimiento
    private void validarProductosNoRepetidos(List<DetalleMovimientoRequestDto> detalles) {
        Set<Long> vistos = new HashSet<>();
        for (DetalleMovimientoRequestDto d : detalles) {
            if (!vistos.add(d.productoId())) {
                throw new IllegalArgumentException("El producto con id " + d.productoId()
                        + " esta repetido en el movimiento; sume las cantidades en una sola linea");
            }
        }
    }

    //Revisa que lo que llega quepa en la bodega
    private void validarCapacidad(Bodega destino, List<DetalleMovimientoRequestDto> detalles) {
        long ocupadas = inventarioRepository.sumarCantidadPorBodega(destino.getId());
        long entran = detalles.stream().mapToLong(DetalleMovimientoRequestDto::cantidad).sum();
        if (ocupadas + entran > destino.getCapacidad()) {
            throw new IllegalArgumentException("La bodega " + destino.getNombre() + " no tiene espacio: capacidad "
                    + destino.getCapacidad() + ", ocupadas " + ocupadas + ", disponibles "
                    + (destino.getCapacidad() - ocupadas) + ", intenta ingresar " + entran);
        }
    }

    //Resta del inventario del origen y deja en el detalle cuanto habia y cuanto quedo
    private void restar(Bodega origen, Producto producto, int cantidad, DetalleMovimiento detalle) {
        Inventario inventario = inventarioRepository.bloquearPorBodegaYProducto(origen.getId(), producto.getId())
                .orElse(null);
        int disponible = inventario == null ? 0 : inventario.getCantidad();

        if (disponible < cantidad) {
            throw new IllegalArgumentException("Stock insuficiente de '" + producto.getNombre() + "' en "
                    + origen.getNombre() + ": disponible " + disponible + ", solicitado " + cantidad);
        }
        inventario.setCantidad(disponible - cantidad);
        inventarioRepository.save(inventario);

        detalle.setStockAnteriorOrigen(disponible);
        detalle.setStockNuevoOrigen(disponible - cantidad);
    }

    //Suma al inventario del destino (si el producto nunca estuvo en esa bodega, se crea el registro)
    private void sumar(Bodega destino, Producto producto, int cantidad, DetalleMovimiento detalle) {
        Inventario inventario = inventarioRepository.bloquearPorBodegaYProducto(destino.getId(), producto.getId())
                .orElse(null);
        if (inventario == null) {
            inventario = new Inventario();
            inventario.setBodega(destino);
            inventario.setProducto(producto);
            inventario.setCantidad(0);
        }
        int anterior = inventario.getCantidad();
        inventario.setCantidad(anterior + cantidad);
        inventarioRepository.save(inventario);

        detalle.setStockAnteriorDestino(anterior);
        detalle.setStockNuevoDestino(anterior + cantidad);
    }

    //Un movimiento es visible si el usuario puede ver su bodega origen o su bodega destino
    private boolean esVisible(List<Long> visibles, Movimiento m) {
        if (visibles == null) return true;
        return (m.getBodegaOrigen() != null && visibles.contains(m.getBodegaOrigen().getId()))
                || (m.getBodegaDestino() != null && visibles.contains(m.getBodegaDestino().getId()));
    }

    //Busca la bodega o avisa que no existe
    private Bodega buscarBodega(Long id) {
        return bodegaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("La bodega con id " + id + " no existe"));
    }
}
