package com.k4.logitrack.model;

import com.k4.logitrack.model.enums.EstadoUsuario;
import com.k4.logitrack.model.enums.Rol;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Cuenta de acceso al sistema. Relacion 1 a 1 con Persona.
 */
@Entity
@Table(name = "usuario")
@Getter @Setter
@NoArgsConstructor
public class Usuario extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "persona_id", nullable = false, unique = true)
    private Persona persona;

    @Column(nullable = false, length = 40, unique = true)
    private String username;

    //Se guarda encriptada con BCrypt, nunca en texto plano
    @Column(nullable = false, length = 100)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoUsuario estado;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    //Sirve para inactivar a quien lleva mas de 120 dias sin entrar
    @Column(name = "ultimo_acceso")
    private LocalDateTime ultimoAcceso;

    //Asesor (o admin) que aprobo o inactivo esta cuenta: el "empleado de por medio"
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gestionado_por")
    private Usuario gestionadoPor;

    @Column(name = "fecha_gestion")
    private LocalDateTime fechaGestion;

    //Datos del usuario que se anotan en la auditoria
    @Override
    public Map<String, Object> datosAuditoria() {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("personaId", idDe(persona));
        datos.put("username", valor(username));
        //Nunca se guarda la contrasena (ni encriptada): solo se marca si cambio
        datos.put("password", password == null ? null : "[protegida-" + Integer.toHexString(password.hashCode()) + "]");
        datos.put("rol", valor(rol));
        datos.put("estado", valor(estado));
        datos.put("fechaRegistro", valor(fechaRegistro));
        datos.put("ultimoAcceso", valor(ultimoAcceso));
        datos.put("gestionadoPorId", idDe(gestionadoPor));
        datos.put("fechaGestion", valor(fechaGestion));
        return datos;
    }
}
