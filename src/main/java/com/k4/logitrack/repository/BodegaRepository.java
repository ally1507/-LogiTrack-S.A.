package com.k4.logitrack.repository;

import com.k4.logitrack.model.Bodega;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

//Consultas a la tabla de bodegas
@Repository
public interface BodegaRepository extends JpaRepository<Bodega, Long> {

    //Bodegas de una ciudad
    List<Bodega> findByCiudadId(Long ciudadId);

    //Bodegas a cargo de un empleado
    List<Bodega> findByEncargadoId(Long usuarioId);

    boolean existsByIdAndEncargadoId(Long bodegaId, Long usuarioId);

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

    boolean existsByCiudadId(Long ciudadId);
}
