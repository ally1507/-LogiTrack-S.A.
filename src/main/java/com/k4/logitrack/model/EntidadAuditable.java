package com.k4.logitrack.model;

import com.k4.logitrack.audit.AuditoriaListener;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Transient;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Clase padre de todas las entidades que se auditan automaticamente.
 *
 * El AuditoriaListener escucha los eventos de JPA (insertar, actualizar, eliminar)
 * de cualquier entidad que herede de esta clase.
 *
 * estadoAnterior guarda una "foto" de los valores tal como se leyeron de la base de datos.
 * Asi, cuando se actualiza, se puede comparar el ANTES con el DESPUES y guardar
 * solo los campos que cambiaron.
 */
@MappedSuperclass
@EntityListeners(AuditoriaListener.class)
public abstract class EntidadAuditable {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    //@Transient: este atributo NO es una columna de la tabla
    @Transient
    private Map<String, Object> estadoAnterior;

    //Cada tabla dice cual es su id
    public abstract Long getId();

    /**
     * Cada entidad dice que campos se auditan y con que valor.
     * Las relaciones se guardan solo con su id para no cargar objetos completos.
     */
    public abstract Map<String, Object> datosAuditoria();

    //Como estaba el registro antes del cambio
    public Map<String, Object> getEstadoAnterior() {
        return estadoAnterior;
    }

    //Guarda como estaba el registro antes del cambio
    public void setEstadoAnterior(Map<String, Object> estadoAnterior) {
        this.estadoAnterior = estadoAnterior;
    }

    // Devuelve el id de una relacion (o null) sin cargar toda la entidad relacionada
    protected static Long idDe(EntidadAuditable entidad) {
        return entidad == null ? null : entidad.getId();
    }

    // Convierte el valor a un formato simple para que la comparacion antes/despues sea exacta
    protected static Object valor(Object valor) {
        if (valor == null) return null;
        if (valor instanceof BigDecimal numero) return numero.stripTrailingZeros().toPlainString();
        //Fechas con formato legible y sin fracciones de segundo (la columna DATETIME guarda segundos)
        if (valor instanceof LocalDateTime fecha) return fecha.withNano(0).format(FORMATO_FECHA);
        if (valor instanceof Number || valor instanceof String || valor instanceof Boolean) return valor;
        return valor.toString();
    }
}
