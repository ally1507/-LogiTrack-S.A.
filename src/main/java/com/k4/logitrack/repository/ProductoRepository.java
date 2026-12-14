package com.k4.logitrack.repository;

import com.k4.logitrack.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

//Consultas a la tabla de productos
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    //Productos de una categoria
    List<Producto> findByCategoriaId(Long categoriaId);

    //Busca productos por parte del nombre
    List<Producto> findByNombreContainingIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

    boolean existsByCategoriaId(Long categoriaId);
}
