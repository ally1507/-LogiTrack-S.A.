package com.k4.logitrack.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * El stock NO se guarda aqui porque depende de la bodega.
 * El stock total de un producto es la suma de sus registros en Inventario.
 */
@Entity
@Table(name = "producto")
@Getter @Setter
@NoArgsConstructor
public class Producto extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80, unique = true)
    private String nombre;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    //Muchos productos pertenecen a una categoria
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    //Datos del producto que se anotan en la auditoria
    @Override
    public Map<String, Object> datosAuditoria() {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("nombre", valor(nombre));
        datos.put("precio", valor(precio));
        datos.put("categoriaId", idDe(categoria));
        return datos;
    }
}
