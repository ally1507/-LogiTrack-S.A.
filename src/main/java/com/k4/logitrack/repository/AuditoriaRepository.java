package com.k4.logitrack.repository;

import com.k4.logitrack.model.Auditoria;
import com.k4.logitrack.model.enums.TipoOperacion;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

//Consultas a la tabla de auditoria
@Repository
public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {

    //Cambios de un usuario, del mas reciente al mas viejo
    List<Auditoria> findByUsuarioOrderByFechaHoraDesc(String usuario);

    //Cambios de un tipo (crear, modificar o borrar)
    List<Auditoria> findByOperacionOrderByFechaHoraDesc(TipoOperacion operacion);

    //Todos los cambios de un mismo registro
    List<Auditoria> findByEntidadAndEntidadIdOrderByFechaHoraDesc(String entidad, Long entidadId);

    //Filtro combinado: usuario, operacion, entidad y rango de fechas (todos opcionales)
    @Query("""
            SELECT a FROM Auditoria a
            WHERE (:usuario IS NULL OR a.usuario = :usuario)
              AND (:operacion IS NULL OR a.operacion = :operacion)
              AND (:entidad IS NULL OR a.entidad = :entidad)
              AND (:desde IS NULL OR a.fechaHora >= :desde)
              AND (:hasta IS NULL OR a.fechaHora <= :hasta)
            ORDER BY a.fechaHora DESC
            """)
    List<Auditoria> filtrar(@Param("usuario") String usuario,
                            @Param("operacion") TipoOperacion operacion,
                            @Param("entidad") String entidad,
                            @Param("desde") LocalDateTime desde,
                            @Param("hasta") LocalDateTime hasta,
                            Pageable limite);

    //REPORTE: cuantas operaciones hubo de cada tipo -> [operacion, cantidad]
    @Query("SELECT a.operacion, COUNT(a) FROM Auditoria a WHERE (:desde IS NULL OR a.fechaHora >= :desde) GROUP BY a.operacion")
    List<Object[]> contarPorOperacion(@Param("desde") LocalDateTime desde);

    //REPORTE: usuarios con mas cambios -> [usuario, cantidad]
    @Query("SELECT a.usuario, COUNT(a) FROM Auditoria a WHERE (:desde IS NULL OR a.fechaHora >= :desde) GROUP BY a.usuario ORDER BY COUNT(a) DESC")
    List<Object[]> contarPorUsuario(@Param("desde") LocalDateTime desde);

    //REPORTE: entidades mas modificadas -> [entidad, cantidad]
    @Query("SELECT a.entidad, COUNT(a) FROM Auditoria a WHERE (:desde IS NULL OR a.fechaHora >= :desde) GROUP BY a.entidad ORDER BY COUNT(a) DESC")
    List<Object[]> contarPorEntidad(@Param("desde") LocalDateTime desde);
}
