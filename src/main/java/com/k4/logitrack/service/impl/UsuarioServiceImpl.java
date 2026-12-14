package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.response.MensajeResponseDto;
import com.k4.logitrack.dto.response.UsuarioResponseDto;
import com.k4.logitrack.mapper.UsuarioMapper;
import com.k4.logitrack.model.Bodega;
import com.k4.logitrack.model.Persona;
import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.model.enums.EstadoUsuario;
import com.k4.logitrack.model.enums.Rol;
import com.k4.logitrack.repository.BodegaRepository;
import com.k4.logitrack.repository.PersonaRepository;
import com.k4.logitrack.repository.UsuarioRepository;
import com.k4.logitrack.security.UsuarioActual;
import com.k4.logitrack.service.UsuarioService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Gestion de cuentas: aqui esta el "empleado de por medio".
 *
 * - ASESOR: gestiona solo cuentas de EMPLEADO de su misma sede (ciudad).
 * - ADMIN: gestiona cualquier cuenta (incluidas las solicitudes de ASESOR y ADMIN).
 * - Nadie puede gestionar su propia cuenta.
 *
 * Cada accion guarda quien la hizo (gestionadoPor) y queda en la auditoria.
 */
@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PersonaRepository personaRepository;
    private final BodegaRepository bodegaRepository;
    private final UsuarioMapper usuarioMapper;
    private final UsuarioActual usuarioActual;

    //Lista usuarios con los filtros que lleguen
    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponseDto> listar(EstadoUsuario estado, Long ciudadId) {
        Usuario actual = usuarioActual.obtener();

        //El asesor solo ve los usuarios de su sede, sin importar el filtro que envie
        if (actual.getRol() == Rol.ASESOR) {
            ciudadId = actual.getPersona().getCiudad().getId();
        }

        List<Usuario> usuarios;
        if (estado != null && ciudadId != null) {
            usuarios = usuarioRepository.findByEstadoAndPersonaCiudadId(estado, ciudadId);
        } else if (estado != null) {
            usuarios = usuarioRepository.findByEstado(estado);
        } else if (ciudadId != null) {
            usuarios = usuarioRepository.findByPersonaCiudadId(ciudadId);
        } else {
            usuarios = usuarioRepository.findAll();
        }
        return usuarios.stream().map(usuarioMapper::entityToDto).toList();
    }

    //Busca un usuario
    @Override
    @Transactional(readOnly = true)
    public UsuarioResponseDto buscarId(Long id) {
        Usuario actual = usuarioActual.obtener();
        Usuario usuario = buscar(id);
        if (actual.getRol() == Rol.ASESOR && !mismaSede(actual, usuario)) {
            throw new AccessDeniedException("Solo puede consultar usuarios de su sede");
        }
        return usuarioMapper.entityToDto(usuario);
    }

    //Acepta: PENDIENTE -> ACTIVO
    @Override
    @Transactional
    public UsuarioResponseDto aprobar(Long id) {
        Usuario actual = usuarioActual.obtener();
        Usuario usuario = buscar(id);
        validarPuedeGestionar(actual, usuario);
        validarEstado(usuario, EstadoUsuario.PENDIENTE, "aprobar");

        usuario.setEstado(EstadoUsuario.ACTIVO);
        registrarGestion(usuario, actual);
        return usuarioMapper.entityToDto(usuarioRepository.save(usuario));
    }

    //Declina: se elimina la solicitud (usuario y persona). La auditoria conserva los datos borrados.
    @Override
    @Transactional
    public MensajeResponseDto denegar(Long id) {
        Usuario actual = usuarioActual.obtener();
        Usuario usuario = buscar(id);
        validarPuedeGestionar(actual, usuario);
        validarEstado(usuario, EstadoUsuario.PENDIENTE, "denegar");

        String username = usuario.getUsername();
        Persona persona = usuario.getPersona();
        //Primero el usuario (depende de la persona) y luego la persona
        usuarioRepository.delete(usuario);
        personaRepository.delete(persona);

        return new MensajeResponseDto("La solicitud de '" + username + "' fue denegada y eliminada por " + actual.getUsername());
    }

    //Despido: ACTIVO -> INACTIVO. No se borra para conservar su historial de movimientos.
    @Override
    @Transactional
    public UsuarioResponseDto inactivar(Long id) {
        Usuario actual = usuarioActual.obtener();
        Usuario usuario = buscar(id);
        validarPuedeGestionar(actual, usuario);
        validarEstado(usuario, EstadoUsuario.ACTIVO, "inactivar");

        usuario.setEstado(EstadoUsuario.INACTIVO);
        registrarGestion(usuario, actual);

        //Si era encargado de bodegas, esas bodegas quedan sin encargado
        for (Bodega bodega : bodegaRepository.findByEncargadoId(usuario.getId())) {
            bodega.setEncargado(null);
            bodegaRepository.save(bodega);
        }
        return usuarioMapper.entityToDto(usuarioRepository.save(usuario));
    }

    //Recontratacion o vuelta despues de inactividad: INACTIVO -> ACTIVO
    @Override
    @Transactional
    public UsuarioResponseDto reactivar(Long id) {
        Usuario actual = usuarioActual.obtener();
        Usuario usuario = buscar(id);
        validarPuedeGestionar(actual, usuario);
        validarEstado(usuario, EstadoUsuario.INACTIVO, "reactivar");

        usuario.setEstado(EstadoUsuario.ACTIVO);
        //Se reinicia el conteo de inactividad
        usuario.setUltimoAcceso(null);
        registrarGestion(usuario, actual);
        return usuarioMapper.entityToDto(usuarioRepository.save(usuario));
    }

    // ----------------- validaciones -----------------

    //Busca el usuario o avisa que no existe
    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El usuario con id " + id + " no existe"));
    }

    //Revisa que quien hace el cambio tenga permiso sobre ese usuario
    private void validarPuedeGestionar(Usuario actual, Usuario objetivo) {
        if (actual.getId().equals(objetivo.getId())) {
            throw new IllegalArgumentException("No puede gestionar su propia cuenta");
        }
        if (actual.getRol() == Rol.ADMIN) {
            return;
        }
        //Desde aqui el actual es ASESOR
        if (objetivo.getRol() != Rol.EMPLEADO) {
            throw new AccessDeniedException("Un asesor solo gestiona cuentas de EMPLEADO; "
                    + "las cuentas de ASESOR y ADMIN las gestiona un administrador");
        }
        if (!mismaSede(actual, objetivo)) {
            throw new AccessDeniedException("Solo puede gestionar usuarios de su sede ("
                    + actual.getPersona().getCiudad().getNombre() + ")");
        }
    }

    //Revisa que el usuario este en el estado correcto para la accion
    private void validarEstado(Usuario usuario, EstadoUsuario esperado, String accion) {
        if (usuario.getEstado() != esperado) {
            throw new IllegalArgumentException("No se puede " + accion + " al usuario '" + usuario.getUsername()
                    + "' porque esta " + usuario.getEstado() + " (debe estar " + esperado + ")");
        }
    }

    //Dice si dos usuarios son de la misma ciudad
    private boolean mismaSede(Usuario a, Usuario b) {
        return a.getPersona().getCiudad().getId().equals(b.getPersona().getCiudad().getId());
    }

    //Anota quien hizo el cambio y cuando
    private void registrarGestion(Usuario usuario, Usuario gestor) {
        usuario.setGestionadoPor(gestor);
        usuario.setFechaGestion(LocalDateTime.now().withNano(0));
    }
}
