package com.k4.logitrack.repository;

import com.k4.logitrack.model.Movimiento;
import com.k4.logitrack.model.enums.TipoMovimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

//Consultas a la tabla de movimientos
@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    //Movimientos por rango de fechas (BETWEEN)
    List<Movimiento> findByFechaBetweenOrderByFechaDesc(LocalDateTime desde, LocalDateTime hasta);

    //Movimientos de un tipo
    List<Movimiento> findByTipoOrderByFechaDesc(TipoMovimiento tipo);

    //Movimientos que registro un usuario
    List<Movimiento> findByUsuarioIdOrderByFechaDesc(Long usuarioId);

    //Dice si una bodega ya tuvo movimientos
    boolean existsByBodegaOrigenIdOrBodegaDestinoId(Long bodegaOrigenId, Long bodegaDestinoId);

    //Dice si un usuario ya registro movimientos
    boolean existsByUsuarioId(Long usuarioId);

    //Filtro combinado: cada parametro es opcional (si llega null no filtra por ese campo).
    //LEFT JOIN porque una ENTRADA no tiene origen y una SALIDA no tiene destino.
    @Query("""
            SELECT m FROM Movimiento m
            LEFT JOIN m.bodegaOrigen o
            LEFT JOIN m.bodegaDestino d
            WHERE (:tipo IS NULL OR m.tipo = :tipo)
              AND (:bodegaId IS NULL OR o.id = :bodegaId OR d.id = :bodegaId)
              AND (:ciudadId IS NULL OR o.ciudad.id = :ciudadId OR d.ciudad.id = :ciudadId)
              AND (:desde IS NULL OR m.fecha >= :desde)
              AND (:hasta IS NULL OR m.fecha <= :hasta)
            ORDER BY m.fecha DESC
            """)
    List<Movimiento> filtrar(@Param("tipo") TipoMovimiento tipo,
                             @Param("bodegaId") Long bodegaId,
                             @Param("ciudadId") Long ciudadId,
                             @Param("desde") LocalDateTime desde,
                             @Param("hasta") LocalDateTime hasta);
}
