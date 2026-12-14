package com.k4.logitrack.audit;

import com.k4.logitrack.model.EntidadAuditable;
import com.k4.logitrack.model.enums.TipoOperacion;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostRemove;
import jakarta.persistence.PostUpdate;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Listener de JPA: se ejecuta solo cada vez que una entidad auditable
 * se carga, se inserta, se actualiza o se elimina.
 *
 * - INSERT: guarda todos los valores nuevos.
 * - UPDATE: compara la foto anterior con los valores actuales y guarda SOLO lo que cambio.
 * - DELETE: guarda todos los valores que tenia antes de borrarse.
 *
 * Se usa ObjectProvider porque Hibernate crea este listener mientras arranca,
 * antes de que existan los demas beans; asi el registrador se pide recien cuando se necesita.
 */
@Component
public class AuditoriaListener {

    private final ObjectProvider<AuditoriaRegistrador> registrador;

    public AuditoriaListener(ObjectProvider<AuditoriaRegistrador> registrador) {
        this.registrador = registrador;
    }

    //Al leer la entidad de la base de datos se toma la "foto" del estado anterior
    @PostLoad
    public void alCargar(EntidadAuditable entidad) {
        entidad.setEstadoAnterior(entidad.datosAuditoria());
    }

    //Cuando se crea un registro nuevo, se anota con sus datos
    @PostPersist
    public void alInsertar(EntidadAuditable entidad) {
        Map<String, Object> nuevos = entidad.datosAuditoria();
        registrador.getObject().registrar(TipoOperacion.INSERT, nombre(entidad), entidad.getId(), null, nuevos);
        entidad.setEstadoAnterior(nuevos);
    }

    //Cuando se modifica un registro, se anota como estaba antes y como quedo
    @PostUpdate
    public void alActualizar(EntidadAuditable entidad) {
        Map<String, Object> antes = entidad.getEstadoAnterior();
        Map<String, Object> ahora = entidad.datosAuditoria();

        Map<String, Object> camposAntes = new LinkedHashMap<>();
        Map<String, Object> camposDespues = new LinkedHashMap<>();

        for (String campo : ahora.keySet()) {
            Object valorAntes = antes == null ? null : antes.get(campo);
            Object valorDespues = ahora.get(campo);
            if (!Objects.equals(valorAntes, valorDespues)) {
                camposAntes.put(campo, valorAntes);
                camposDespues.put(campo, valorDespues);
            }
        }

        //Si en realidad no cambio nada no se registra
        if (!camposDespues.isEmpty()) {
            registrador.getObject().registrar(TipoOperacion.UPDATE, nombre(entidad), entidad.getId(), camposAntes, camposDespues);
        }
        //La foto se actualiza por si la entidad vuelve a cambiar en la misma transaccion
        entidad.setEstadoAnterior(ahora);
    }

    //Cuando se borra un registro, se anota que datos tenia
    @PostRemove
    public void alEliminar(EntidadAuditable entidad) {
        registrador.getObject().registrar(TipoOperacion.DELETE, nombre(entidad), entidad.getId(), entidad.datosAuditoria(), null);
    }

    //Devuelve el nombre de lo que cambio (Producto, Bodega...)
    private String nombre(EntidadAuditable entidad) {
        return entidad.getClass().getSimpleName();
    }
}
