package com.k4.logitrack.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

//Tabla bodega: lugar donde se guardan los productos
@Entity
@Table(name = "bodega")
@Getter @Setter
@NoArgsConstructor
public class Bodega extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80, unique = true)
    private String nombre;

    @Column(nullable = false, length = 120)
    private String ubicacion;

    //Maximo de unidades que puede almacenar la bodega
    @Column(nullable = false)
    private Integer capacidad;

    //Muchas bodegas pertenecen a una ciudad (sede)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ciudad_id", nullable = false)
    private Ciudad ciudad;

    //Empleado encargado: es quien registra entradas, salidas y transferencias en esta bodega
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encargado_id")
    private Usuario encargado;

    //Datos de la bodega que se anotan en la auditoria
    @Override
    public Map<String, Object> datosAuditoria() {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("nombre", valor(nombre));
        datos.put("ubicacion", valor(ubicacion));
        datos.put("capacidad", valor(capacidad));
        datos.put("ciudadId", idDe(ciudad));
        datos.put("encargadoId", idDe(encargado));
        return datos;
    }
}
