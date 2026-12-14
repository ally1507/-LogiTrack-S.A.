package com.k4.logitrack.repository;

import com.k4.logitrack.model.Ciudad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

//Consultas a la tabla de ciudades
@Repository
public interface CiudadRepository extends JpaRepository<Ciudad, Long> {

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
