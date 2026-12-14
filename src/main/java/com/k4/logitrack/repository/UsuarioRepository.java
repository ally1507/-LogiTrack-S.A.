package com.k4.logitrack.repository;

import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.model.enums.EstadoUsuario;
import com.k4.logitrack.model.enums.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);

    List<Usuario> findByEstado(EstadoUsuario estado);

    List<Usuario> findByRol(Rol rol);

    //Usuarios de una sede (ciudad de la persona) en un estado: lo usa el asesor de esa sede
    List<Usuario> findByEstadoAndPersonaCiudadId(EstadoUsuario estado, Long ciudadId);

    List<Usuario> findByPersonaCiudadId(Long ciudadId);

    long countByEstado(EstadoUsuario estado);

    long countByEstadoAndPersonaCiudadId(EstadoUsuario estado, Long ciudadId);
}
