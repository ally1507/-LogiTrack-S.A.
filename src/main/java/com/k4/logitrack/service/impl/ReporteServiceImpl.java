package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.response.*;
import com.k4.logitrack.mapper.InventarioMapper;
import com.k4.logitrack.mapper.MovimientoMapper;
import com.k4.logitrack.model.Bodega;
import com.k4.logitrack.model.Movimiento;
import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.model.enums.EstadoUsuario;
import com.k4.logitrack.model.enums.Rol;
import com.k4.logitrack.model.enums.TipoMovimiento;
import com.k4.logitrack.repository.*;
import com.k4.logitrack.security.AlcanceBodegas;
import com.k4.logitrack.security.UsuarioActual;
import com.k4.logitrack.service.ReporteService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Reportes REST en JSON para el dashboard.
 * Todos respetan el alcance del rol: ADMIN ve todas las sedes, ASESOR su sede
 * y EMPLEADO solo sus bodegas. Ademas se puede filtrar por ciudad.
 */
@Service
public class ReporteServiceImpl implements ReporteService {

    private final InventarioRepository inventarioRepository;
    private final DetalleMovimientoRepository detalleMovimientoRepository;
    private final MovimientoRepository movimientoRepository;
    private final BodegaRepository bodegaRepository;
    private final UsuarioRepository usuarioRepository;
    private final MovimientoMapper movimientoMapper;
    private final InventarioMapper inventarioMapper;
    private final UsuarioActual usuarioActual;
    private final AlcanceBodegas alcanceBodegas;
    private final int stockMinimo;

    public ReporteServiceImpl(InventarioRepository inventarioRepository,
                              DetalleMovimientoRepository detalleMovimientoRepository,
                              MovimientoRepository movimientoRepository, BodegaRepository bodegaRepository,
                              UsuarioRepository usuarioRepository, MovimientoMapper movimientoMapper,
                              InventarioMapper inventarioMapper, UsuarioActual usuarioActual,
                              AlcanceBodegas alcanceBodegas, @Value("${logitrack.stock-minimo}") int stockMinimo) {
        this.inventarioRepository = inventarioRepository;
        this.detalleMovimientoRepository = detalleMovimientoRepository;
        this.movimientoRepository = movimientoRepository;
        this.bodegaRepository = bodegaRepository;
        this.usuarioRepository = usuarioRepository;
        this.movimientoMapper = movimientoMapper;
        this.inventarioMapper = inventarioMapper;
        this.usuarioActual = usuarioActual;
        this.alcanceBodegas = alcanceBodegas;
        this.stockMinimo = stockMinimo;
    }

    //Totales generales segun lo que el usuario puede ver
    @Override
    @Transactional(readOnly = true)
    public ResumenGeneralDto resumen(Long ciudadId) {
        Usuario actual = usuarioActual.obtener();
        List<Long> ids = alcance(actual, ciudadId);
        List<StockBodegaDto> stock = stockPorBodega(ids);

        long unidades = stock.stream().mapToLong(StockBodegaDto::unidades).sum();
        long capacidad = stock.stream().mapToLong(StockBodegaDto::capacidad).sum();
        BigDecimal valor = stock.stream().map(StockBodegaDto::valorInventario).reduce(BigDecimal.ZERO, BigDecimal::add);

        LocalDateTime inicioHoy = LocalDate.now().atStartOfDay();
        int movimientosHoy = movimientosVisibles(ids, inicioHoy, null).size();

        return new ResumenGeneralDto(
                LocalDateTime.now().withNano(0),
                descripcionAlcance(actual, ciudadId),
                stock.size(),
                inventarioRepository.contarProductosConStock(ids == null, lista(ids)),
                unidades,
                capacidad,
                porcentaje(unidades, capacidad),
                valor,
                inventarioRepository.contarStockBajo(stockMinimo, ids == null, lista(ids)),
                movimientosHoy,
                pendientes(actual));
    }

    //Cuanto hay en cada bodega
    @Override
    @Transactional(readOnly = true)
    public List<StockBodegaDto> stockPorBodega(Long ciudadId) {
        return stockPorBodega(alcance(usuarioActual.obtener(), ciudadId));
    }

    //Agrupa el stock de las bodegas por ciudad (sede)
    @Override
    @Transactional(readOnly = true)
    public List<StockCiudadDto> stockPorCiudad() {
        Map<String, List<StockBodegaDto>> porCiudad = new TreeMap<>();
        for (StockBodegaDto fila : stockPorBodega((Long) null)) {
            porCiudad.computeIfAbsent(fila.ciudad(), c -> new ArrayList<>()).add(fila);
        }
        List<StockCiudadDto> resultado = new ArrayList<>();
        porCiudad.forEach((ciudad, bodegas) -> resultado.add(new StockCiudadDto(
                ciudad,
                bodegas.size(),
                bodegas.stream().mapToLong(StockBodegaDto::unidades).sum(),
                bodegas.stream().map(StockBodegaDto::valorInventario).reduce(BigDecimal.ZERO, BigDecimal::add))));
        return resultado;
    }

    //Los productos que mas se mueven
    @Override
    @Transactional(readOnly = true)
    public List<ProductoMovidoDto> productosMasMovidos(Integer limite, LocalDateTime desde, LocalDateTime hasta, Long ciudadId) {
        List<Long> ids = alcance(usuarioActual.obtener(), ciudadId);
        int top = limite == null ? 5 : Math.min(Math.max(limite, 1), 50);

        return detalleMovimientoRepository
                .reporteProductosMasMovidos(desde, hasta, ids == null, lista(ids), PageRequest.of(0, top))
                .stream()
                .map(f -> new ProductoMovidoDto(aLong(f[0]), (String) f[1], (String) f[2], aLong(f[3]), aLong(f[4])))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientosPorTipoDto> movimientosPorTipo(LocalDateTime desde, LocalDateTime hasta, Long ciudadId) {
        List<Long> ids = alcance(usuarioActual.obtener(), ciudadId);
        Map<TipoMovimiento, MovimientosPorTipoDto> porTipo = new EnumMap<>(TipoMovimiento.class);
        //Siempre salen los 3 tipos, aunque alguno este en cero
        for (TipoMovimiento tipo : TipoMovimiento.values()) {
            porTipo.put(tipo, new MovimientosPorTipoDto(tipo, 0L, 0L));
        }
        for (Object[] f : detalleMovimientoRepository.reporteMovimientosPorTipo(desde, hasta, ids == null, lista(ids))) {
            TipoMovimiento tipo = (TipoMovimiento) f[0];
            porTipo.put(tipo, new MovimientosPorTipoDto(tipo, aLong(f[1]), aLong(f[2])));
        }
        return new ArrayList<>(porTipo.values());
    }

    //Movimientos de los ultimos N dias, agrupados por dia y tipo (para la grafica)
    @Override
    @Transactional(readOnly = true)
    public List<MovimientosPorDiaDto> movimientosPorDia(Integer dias, Long ciudadId) {
        List<Long> ids = alcance(usuarioActual.obtener(), ciudadId);
        int n = dias == null ? 7 : Math.min(Math.max(dias, 1), 90);
        LocalDate hoy = LocalDate.now();
        LocalDate inicio = hoy.minusDays(n - 1L);

        //Se arranca cada dia en cero para que la grafica no tenga huecos
        Map<LocalDate, int[]> conteo = new TreeMap<>();
        for (LocalDate d = inicio; !d.isAfter(hoy); d = d.plusDays(1)) {
            conteo.put(d, new int[3]);
        }
        for (Movimiento m : movimientosVisibles(ids, inicio.atStartOfDay(), null)) {
            int[] fila = conteo.get(m.getFecha().toLocalDate());
            if (fila != null) {
                fila[m.getTipo().ordinal()]++;
            }
        }
        List<MovimientosPorDiaDto> resultado = new ArrayList<>();
        conteo.forEach((fecha, c) -> resultado.add(new MovimientosPorDiaDto(fecha, c[0], c[1], c[2])));
        return resultado;
    }

    //Junta todos los datos del tablero en una sola respuesta
    @Override
    @Transactional(readOnly = true)
    public DashboardDto dashboard(Long ciudadId) {
        Usuario actual = usuarioActual.obtener();
        List<Long> ids = alcance(actual, ciudadId);

        List<MovimientoResponseDto> ultimos = movimientosVisibles(ids, null, null).stream()
                .limit(10)
                .map(movimientoMapper::entityToDto)
                .toList();

        List<InventarioResponseDto> stockBajo = inventarioRepository.findByCantidadLessThanOrderByCantidadAsc(stockMinimo)
                .stream()
                .filter(i -> ids == null || ids.contains(i.getBodega().getId()))
                .limit(10)
                .map(inventarioMapper::entityToDto)
                .toList();

        return new DashboardDto(
                resumen(ciudadId),
                stockPorBodega(ids),
                productosMasMovidos(5, null, null, ciudadId),
                movimientosPorTipo(null, null, ciudadId),
                movimientosPorDia(7, ciudadId),
                ultimos,
                stockBajo);
    }

    // ----------------- ayudas -----------------

    /**
     * Bodegas que entran en el reporte: el alcance del rol cruzado con la ciudad pedida.
     * null = todas las bodegas.
     */
    private List<Long> alcance(Usuario usuario, Long ciudadId) {
        List<Long> visibles = alcanceBodegas.idsVisibles(usuario);
        if (ciudadId == null) {
            return visibles;
        }
        List<Long> deCiudad = bodegaRepository.findByCiudadId(ciudadId).stream().map(Bodega::getId).toList();
        if (visibles == null) {
            return deCiudad;
        }
        return deCiudad.stream().filter(visibles::contains).toList();
    }

    //Calcula cuanto hay en cada bodega y que tan llena esta
    private List<StockBodegaDto> stockPorBodega(List<Long> ids) {
        return inventarioRepository.reporteStockPorBodega(ids == null, lista(ids)).stream()
                .map(f -> {
                    Integer capacidad = (Integer) f[3];
                    long unidades = aLong(f[4]);
                    return new StockBodegaDto(aLong(f[0]), (String) f[1], (String) f[2], capacidad,
                            unidades, porcentaje(unidades, capacidad), aBigDecimal(f[5]));
                })
                .toList();
    }

    //Movimientos que el usuario puede ver en un rango de fechas
    private List<Movimiento> movimientosVisibles(List<Long> ids, LocalDateTime desde, LocalDateTime hasta) {
        return movimientoRepository.filtrar(null, null, null, desde, hasta).stream()
                .filter(m -> ids == null
                        || (m.getBodegaOrigen() != null && ids.contains(m.getBodegaOrigen().getId()))
                        || (m.getBodegaDestino() != null && ids.contains(m.getBodegaDestino().getId())))
                .toList();
    }

    //Solicitudes pendientes: el ADMIN ve todas, el ASESOR las de su sede, el EMPLEADO no aplica
    private Long pendientes(Usuario actual) {
        if (actual.getRol() == Rol.ADMIN) {
            return usuarioRepository.countByEstado(EstadoUsuario.PENDIENTE);
        }
        if (actual.getRol() == Rol.ASESOR) {
            return usuarioRepository.countByEstadoAndPersonaCiudadId(EstadoUsuario.PENDIENTE,
                    actual.getPersona().getCiudad().getId());
        }
        return null;
    }

    //Texto que dice que se esta viendo (todo, una ciudad, mis bodegas)
    private String descripcionAlcance(Usuario actual, Long ciudadId) {
        String base = switch (actual.getRol()) {
            case ADMIN -> "Todas las sedes";
            case ASESOR -> "Sede " + actual.getPersona().getCiudad().getNombre();
            case EMPLEADO -> "Bodegas a cargo de " + actual.getUsername();
        };
        return ciudadId == null ? base : base + " (filtro ciudad id " + ciudadId + ")";
    }

    //En JPQL "IN" con una lista vacia falla, por eso se manda un id que no existe
    private List<Long> lista(List<Long> ids) {
        return ids == null || ids.isEmpty() ? List.of(-1L) : ids;
    }

    //Calcula un porcentaje sin dividir entre cero
    private double porcentaje(long parte, long total) {
        if (total == 0) return 0;
        return Math.round(parte * 10000.0 / total) / 100.0;
    }

    //Convierte un numero a entero largo
    private long aLong(Object valor) {
        return valor == null ? 0L : ((Number) valor).longValue();
    }

    //Convierte un numero a dinero con decimales
    private BigDecimal aBigDecimal(Object valor) {
        if (valor == null) return BigDecimal.ZERO;
        if (valor instanceof BigDecimal numero) return numero;
        return new BigDecimal(valor.toString());
    }
}
