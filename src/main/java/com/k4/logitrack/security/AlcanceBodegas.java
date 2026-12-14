package com.k4.logitrack.security;

import com.k4.logitrack.model.Bodega;
import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.repository.BodegaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Define que bodegas puede ver u operar cada usuario (filtro por sede):
 *
 * - ADMIN    -> todas (devuelve null = sin restriccion)
 * - EMPLEADO -> solo las bodegas de las que es encargado
 * - ASESOR   -> las bodegas de su ciudad (solo consulta)
 */
@Component
@RequiredArgsConstructor
public class AlcanceBodegas {

    private final BodegaRepository bodegaRepository;

    public List<Long> idsVisibles(Usuario usuario) {
        return switch (usuario.getRol()) {
            case ADMIN -> null;
            case EMPLEADO -> ids(bodegaRepository.findByEncargadoId(usuario.getId()));
            case ASESOR -> ids(bodegaRepository.findByCiudadId(usuario.getPersona().getCiudad().getId()));
        };
    }

    public boolean puedeVer(Usuario usuario, Long bodegaId) {
        List<Long> ids = idsVisibles(usuario);
        return ids == null || ids.contains(bodegaId);
    }

    public void validarAcceso(Usuario usuario, Long bodegaId) {
        if (!puedeVer(usuario, bodegaId)) {
            throw new AccessDeniedException("No tiene acceso a la bodega con id " + bodegaId);
        }
    }

    private List<Long> ids(List<Bodega> bodegas) {
        return bodegas.stream().map(Bodega::getId).toList();
    }
}
