package com.k4.logitrack.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Producto y cantidad de un movimiento.
 * Guarda el stock antes y despues en cada bodega: es el historial de
 * "habia X, entraron/salieron Y, quedaron Z".
 */
@Entity
@Table(name = "detalle_movimiento")
@Getter @Setter
@NoArgsConstructor
public class DetalleMovimiento extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movimiento_id", nullable = false)
    private Movimiento movimiento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(name = "stock_anterior_origen")
    private Integer stockAnteriorOrigen;

    @Column(name = "stock_nuevo_origen")
    private Integer stockNuevoOrigen;

    @Column(name = "stock_anterior_destino")
    private Integer stockAnteriorDestino;

    @Column(name = "stock_nuevo_destino")
    private Integer stockNuevoDestino;

    //Datos del detalle que se anotan en la auditoria
    @Override
    public Map<String, Object> datosAuditoria() {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("movimientoId", idDe(movimiento));
        datos.put("productoId", idDe(producto));
        datos.put("cantidad", valor(cantidad));
        datos.put("stockAnteriorOrigen", valor(stockAnteriorOrigen));
        datos.put("stockNuevoOrigen", valor(stockNuevoOrigen));
        datos.put("stockAnteriorDestino", valor(stockAnteriorDestino));
        datos.put("stockNuevoDestino", valor(stockNuevoDestino));
        return datos;
    }
}
