package com.k4.logitrack.repository;

import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.model.enums.EstadoUsuario;
import com.k4.logitrack.model.enums.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

//Consultas a la tabla de usuarios
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    //Busca un usuario por su nombre de usuario
    Optional<Usuario> findByUsername(String username);

    //Dice si el nombre de usuario ya esta ocupado
    boolean existsByUsername(String username);

    //Usuarios en un estado (pendiente, activo o inactivo)
    List<Usuario> findByEstado(EstadoUsuario estado);

    //Usuarios de un rol
    List<Usuario> findByRol(Rol rol);

    //Usuarios de una sede (ciudad de la persona) en un estado: lo usa el asesor de esa sede
    List<Usuario> findByEstadoAndPersonaCiudadId(EstadoUsuario estado, Long ciudadId);

    //Usuarios de una ciudad
    List<Usuario> findByPersonaCiudadId(Long ciudadId);

    //Cuenta usuarios en un estado
    long countByEstado(EstadoUsuario estado);

    //Cuenta usuarios en un estado dentro de una ciudad
    long countByEstadoAndPersonaCiudadId(EstadoUsuario estado, Long ciudadId);
}
