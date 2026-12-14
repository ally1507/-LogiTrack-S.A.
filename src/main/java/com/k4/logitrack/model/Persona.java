package com.k4.logitrack.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Datos personales que llegan del formulario de registro.
 * Los datos de acceso (username, password, rol, estado) estan en Usuario.
 */
@Entity
@Table(name = "persona")
@Getter @Setter
@NoArgsConstructor
public class Persona extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20, unique = true)
    private String documento;

    @Column(nullable = false, length = 60)
    private String nombre;

    @Column(nullable = false, length = 60)
    private String apellido;

    @Column(nullable = false, length = 120)
    private String direccion;

    @Column(nullable = false, length = 120, unique = true)
    private String correo;

    @Column(length = 20)
    private String telefono;

    //Muchas personas viven / trabajan en una ciudad (sede)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ciudad_id", nullable = false)
    private Ciudad ciudad;

    //Datos de la persona que se anotan en la auditoria
    @Override
    public Map<String, Object> datosAuditoria() {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("documento", valor(documento));
        datos.put("nombre", valor(nombre));
        datos.put("apellido", valor(apellido));
        datos.put("direccion", valor(direccion));
        datos.put("correo", valor(correo));
        datos.put("telefono", valor(telefono));
        datos.put("ciudadId", idDe(ciudad));
        return datos;
    }
}
