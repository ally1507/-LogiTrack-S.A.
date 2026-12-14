package com.k4.logitrack.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

//Tabla categoria: grupo al que pertenece un producto
@Entity
@Table(name = "categoria")
@Getter @Setter
@NoArgsConstructor
public class Categoria extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60, unique = true)
    private String nombre;

    @Column(length = 200)
    private String descripcion;

    //Datos de la categoria que se anotan en la auditoria
    @Override
    public Map<String, Object> datosAuditoria() {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("nombre", valor(nombre));
        datos.put("descripcion", valor(descripcion));
        return datos;
    }
}
