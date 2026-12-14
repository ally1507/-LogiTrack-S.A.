package com.k4.logitrack.model;

import com.k4.logitrack.model.enums.TipoMovimiento;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Cabecera de un movimiento de inventario.
 * Los movimientos no se editan ni se eliminan: son el historial.
 * Si hubo un error se corrige con un movimiento contrario.
 */
@Entity
@Table(name = "movimiento")
@Getter @Setter
@NoArgsConstructor
public class Movimiento extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoMovimiento tipo;

    //Empleado logueado que registro el movimiento (sale del token, no del JSON)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bodega_origen_id")
    private Bodega bodegaOrigen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bodega_destino_id")
    private Bodega bodegaDestino;

    @Column(length = 255)
    private String observacion;

    //Un movimiento tiene muchos detalles (productos y cantidades).
    //cascade ALL: al guardar el movimiento se guardan sus detalles.
    @OneToMany(mappedBy = "movimiento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleMovimiento> detalles = new ArrayList<>();

    //Agrega un producto al movimiento
    public void agregarDetalle(DetalleMovimiento detalle) {
        detalle.setMovimiento(this);
        detalles.add(detalle);
    }

    //Datos del movimiento que se anotan en la auditoria
    @Override
    public Map<String, Object> datosAuditoria() {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("fecha", valor(fecha));
        datos.put("tipo", valor(tipo));
        datos.put("usuarioId", idDe(usuario));
        datos.put("bodegaOrigenId", idDe(bodegaOrigen));
        datos.put("bodegaDestinoId", idDe(bodegaDestino));
        datos.put("observacion", valor(observacion));
        return datos;
    }
}
