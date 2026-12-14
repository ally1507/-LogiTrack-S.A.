package com.k4.logitrack.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Relacion N:M entre Bodega y Producto con un dato extra: la cantidad.
 * Una bodega tiene muchos productos y un producto esta en muchas bodegas.
 */
@Entity
@Table(name = "inventario",
        uniqueConstraints = @UniqueConstraint(columnNames = {"bodega_id", "producto_id"}))
@Getter @Setter
@NoArgsConstructor
public class Inventario extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bodega_id", nullable = false)
    private Bodega bodega;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;

    //Datos del inventario que se anotan en la auditoria
    @Override
    public Map<String, Object> datosAuditoria() {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("bodegaId", idDe(bodega));
        datos.put("productoId", idDe(producto));
        datos.put("cantidad", valor(cantidad));
        return datos;
    }
}
