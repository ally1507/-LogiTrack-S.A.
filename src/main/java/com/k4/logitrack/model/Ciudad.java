package com.k4.logitrack.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

//Tabla ciudad: cada sede de la empresa
@Entity
@Table(name = "ciudad")
@Getter @Setter
@NoArgsConstructor
public class Ciudad extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60, unique = true)
    private String nombre;

    @Column(nullable = false, length = 60)
    private String departamento;

    //Datos de la ciudad que se anotan en la auditoria
    @Override
    public Map<String, Object> datosAuditoria() {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("nombre", valor(nombre));
        datos.put("departamento", valor(departamento));
        return datos;
    }
}
