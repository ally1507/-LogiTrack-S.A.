package com.k4.logitrack.repository;

import com.k4.logitrack.model.DetalleMovimiento;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

//Consultas al detalle de los movimientos (se usan en los reportes)
@Repository
public interface DetalleMovimientoRepository extends JpaRepository<DetalleMovimiento, Long> {

    //Dice si un producto ya fue movido alguna vez
    boolean existsByProductoId(Long productoId);

    /**
     * REPORTE: productos mas movidos (suma de unidades en entradas, salidas y transferencias).
     * Pageable limita el TOP (ej. los 5 primeros).
     * Devuelve: [productoId, producto, categoria, unidades, cantidadMovimientos]
     */
    @Query("""
            SELECT p.id, p.nombre, cat.nombre, SUM(d.cantidad), COUNT(DISTINCT m.id)
            FROM DetalleMovimiento d
            JOIN d.movimiento m
            JOIN d.producto p
            JOIN p.categoria cat
            LEFT JOIN m.bodegaOrigen o
            LEFT JOIN m.bodegaDestino de
            WHERE (:desde IS NULL OR m.fecha >= :desde)
              AND (:hasta IS NULL OR m.fecha <= :hasta)
              AND (:todas = true OR o.id IN :ids OR de.id IN :ids)
            GROUP BY p.id, p.nombre, cat.nombre
            ORDER BY SUM(d.cantidad) DESC
            """)
    List<Object[]> reporteProductosMasMovidos(@Param("desde") LocalDateTime desde,
                                              @Param("hasta") LocalDateTime hasta,
                                              @Param("todas") boolean todas,
                                              @Param("ids") List<Long> ids,
                                              Pageable limite);

    /**
     * REPORTE: cantidad de movimientos y unidades por tipo (ENTRADA, SALIDA, TRANSFERENCIA).
     * Devuelve: [tipo, cantidadMovimientos, unidades]
     */
    @Query("""
            SELECT m.tipo, COUNT(DISTINCT m.id), SUM(d.cantidad)
            FROM DetalleMovimiento d
            JOIN d.movimiento m
            LEFT JOIN m.bodegaOrigen o
            LEFT JOIN m.bodegaDestino de
            WHERE (:desde IS NULL OR m.fecha >= :desde)
              AND (:hasta IS NULL OR m.fecha <= :hasta)
              AND (:todas = true OR o.id IN :ids OR de.id IN :ids)
            GROUP BY m.tipo
            """)
    List<Object[]> reporteMovimientosPorTipo(@Param("desde") LocalDateTime desde,
                                             @Param("hasta") LocalDateTime hasta,
                                             @Param("todas") boolean todas,
                                             @Param("ids") List<Long> ids);
}
