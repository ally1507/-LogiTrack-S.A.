package com.k4.logitrack.model;

import com.k4.logitrack.model.enums.TipoOperacion;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Registro de auditoria. NO hereda de EntidadAuditable para no auditar la propia auditoria.
 *
 * usuario se guarda como texto (no como relacion) para que el registro
 * se conserve aunque el usuario despues se elimine.
 */
@Entity
@Table(name = "auditoria")
@Getter @Setter
@NoArgsConstructor
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoOperacion operacion;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @Column(nullable = false, length = 40)
    private String usuario;

    //Nombre de la entidad afectada: Producto, Bodega, Usuario...
    @Column(nullable = false, length = 40)
    private String entidad;

    @Column(name = "entidad_id")
    private Long entidadId;

    //JSON con los valores ANTES del cambio (solo los campos que cambiaron)
    @Column(name = "valores_anteriores", columnDefinition = "json")
    private String valoresAnteriores;

    //JSON con los valores DESPUES del cambio (solo los campos que cambiaron)
    @Column(name = "valores_nuevos", columnDefinition = "json")
    private String valoresNuevos;
}
