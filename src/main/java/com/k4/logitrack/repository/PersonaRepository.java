package com.k4.logitrack.repository;

import com.k4.logitrack.model.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

//Consultas a la tabla de personas
@Repository
public interface PersonaRepository extends JpaRepository<Persona, Long> {

    boolean existsByDocumento(String documento);

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByCiudadId(Long ciudadId);
}
