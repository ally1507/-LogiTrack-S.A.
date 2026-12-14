package com.k4.logitrack.audit;

import com.k4.logitrack.model.Auditoria;
import com.k4.logitrack.model.enums.TipoOperacion;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Arma y guarda el registro de auditoria.
 *
 * - El usuario se toma del SecurityContext (el que viene en el token).
 * - Los valores se convierten a JSON con Jackson (ObjectMapper).
 * - Se guarda DESPUES del commit: si la operacion falla y se hace rollback,
 *   no queda una auditoria de algo que nunca paso.
 * - Se usa un EntityManager propio porque durante los eventos de JPA
 *   no se debe usar el mismo EntityManager que esta guardando la entidad.
 */
@Component
public class AuditoriaRegistrador {

    private static final Logger log = LoggerFactory.getLogger(AuditoriaRegistrador.class);

    private final EntityManagerFactory entityManagerFactory;
    private final ObjectMapper objectMapper;

    public AuditoriaRegistrador(EntityManagerFactory entityManagerFactory, ObjectMapper objectMapper) {
        this.entityManagerFactory = entityManagerFactory;
        this.objectMapper = objectMapper;
    }

    //Prepara el registro de auditoria con quien, que y cuando
    public void registrar(TipoOperacion operacion, String entidad, Long entidadId,
                          Map<String, Object> valoresAnteriores, Map<String, Object> valoresNuevos) {

        Auditoria auditoria = new Auditoria();
        auditoria.setOperacion(operacion);
        auditoria.setFechaHora(LocalDateTime.now().withNano(0));
        auditoria.setUsuario(usuarioActual());
        auditoria.setEntidad(entidad);
        auditoria.setEntidadId(entidadId);
        auditoria.setValoresAnteriores(aJson(valoresAnteriores));
        auditoria.setValoresNuevos(aJson(valoresNuevos));

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            //Se guarda solo si la transaccion principal termina bien
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    guardar(auditoria);
                }
            });
        } else {
            guardar(auditoria);
        }
    }

    //Guarda el registro de auditoria en la base de datos
    private void guardar(Auditoria auditoria) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(auditoria);
            em.getTransaction().commit();
        } catch (RuntimeException ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            log.error("No se pudo guardar la auditoria de {} {}: {}",
                    auditoria.getOperacion(), auditoria.getEntidad(), ex.getMessage());
        } finally {
            em.close();
        }
    }

    //Convierte los datos en texto para poder guardarlos
    private String aJson(Map<String, Object> valores) {
        if (valores == null || valores.isEmpty()) return null;
        return objectMapper.writeValueAsString(valores);
    }

    //Usuario autenticado en la peticion actual; si no hay (ej. registro publico) queda ANONIMO
    private String usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return "ANONIMO";
        }
        return auth.getName();
    }
}
