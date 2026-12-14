package com.k4.logitrack.repository;

import com.k4.logitrack.model.Inventario;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

//Consultas a la tabla de inventario
@Repository
public interface InventarioRepository extends JpaRepository<Inventario, Long> {

    //Consulta previa: cuanto hay de un producto en una bodega
    Optional<Inventario> findByBodegaIdAndProductoId(Long bodegaId, Long productoId);

    /**
     * Igual que la anterior pero BLOQUEA la fila hasta terminar la transaccion (SELECT ... FOR UPDATE).
     * Asi dos empleados que mueven el mismo producto al mismo tiempo no dejan el stock mal calculado.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Inventario i WHERE i.bodega.id = :bodegaId AND i.producto.id = :productoId")
    Optional<Inventario> bloquearPorBodegaYProducto(@Param("bodegaId") Long bodegaId,
                                                    @Param("productoId") Long productoId);

    //Inventario de una bodega
    List<Inventario> findByBodegaId(Long bodegaId);

    //Inventario de varias bodegas
    List<Inventario> findByBodegaIdIn(List<Long> bodegaIds);

    //Inventario de toda una sede (todas las bodegas de la ciudad)
    List<Inventario> findByBodegaCiudadId(Long ciudadId);

    //Donde esta guardado un producto
    List<Inventario> findByProductoId(Long productoId);

    //Stock bajo (cantidad < limite) en todas las bodegas o en una
    List<Inventario> findByCantidadLessThanOrderByCantidadAsc(Integer limite);

    //Productos que se acaban en una bodega
    List<Inventario> findByBodegaIdAndCantidadLessThanOrderByCantidadAsc(Long bodegaId, Integer limite);

    //Dice si la bodega todavia tiene mercancia
    boolean existsByBodegaIdAndCantidadGreaterThan(Long bodegaId, Integer cantidad);

    //Dice si el producto todavia tiene existencias
    boolean existsByProductoIdAndCantidadGreaterThan(Long productoId, Integer cantidad);

    //Unidades ocupadas en una bodega (para validar la capacidad)
    @Query("SELECT COALESCE(SUM(i.cantidad), 0) FROM Inventario i WHERE i.bodega.id = :bodegaId")
    Long sumarCantidadPorBodega(@Param("bodegaId") Long bodegaId);

    /**
     * REPORTE: stock total por bodega (unidades y valor del inventario = cantidad * precio).
     * LEFT JOIN para que tambien salgan las bodegas vacias.
     * todas = true -> sin filtro; si no, solo las bodegas cuyo id esta en la lista.
     * Devuelve: [bodegaId, bodega, ciudad, capacidad, unidades, valor]
     */
    @Query("""
            SELECT b.id, b.nombre, c.nombre, b.capacidad,
                   COALESCE(SUM(i.cantidad), 0),
                   COALESCE(SUM(i.cantidad * p.precio), 0)
            FROM Bodega b
            JOIN b.ciudad c
            LEFT JOIN Inventario i ON i.bodega = b
            LEFT JOIN i.producto p
            WHERE (:todas = true OR b.id IN :ids)
            GROUP BY b.id, b.nombre, c.nombre, b.capacidad
            ORDER BY c.nombre, b.nombre
            """)
    List<Object[]> reporteStockPorBodega(@Param("todas") boolean todas, @Param("ids") List<Long> ids);

    //Cantidad de registros con stock bajo dentro del alcance
    @Query("SELECT COUNT(i) FROM Inventario i WHERE i.cantidad < :limite AND (:todas = true OR i.bodega.id IN :ids)")
    Long contarStockBajo(@Param("limite") Integer limite, @Param("todas") boolean todas, @Param("ids") List<Long> ids);

    //Productos distintos con existencias dentro del alcance
    @Query("SELECT COUNT(DISTINCT i.producto.id) FROM Inventario i WHERE i.cantidad > 0 AND (:todas = true OR i.bodega.id IN :ids)")
    Long contarProductosConStock(@Param("todas") boolean todas, @Param("ids") List<Long> ids);

    //Stock total de un producto sumando todas las bodegas
    @Query("SELECT COALESCE(SUM(i.cantidad), 0) FROM Inventario i WHERE i.producto.id = :productoId")
    Long sumarCantidadPorProducto(@Param("productoId") Long productoId);
}
