package com.k4.logitrack.controller;

import com.k4.logitrack.dto.response.*;
import com.k4.logitrack.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

//Rutas de los reportes y del tablero principal (dashboard)
@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
@Tag(name = "09. Reportes y dashboard",
        description = "Reportes en JSON. Cada rol ve solo su alcance; filtro opcional por ciudad (sede)")
public class ReporteController {

    private final ReporteService reporteService;

    //Todos los datos del tablero en una sola respuesta
    @Operation(summary = "Dashboard completo",
            description = "Resumen, stock por bodega, mas movidos, por tipo, por dia, ultimos movimientos y stock bajo. "
                    + "El frontend lo consulta cada pocos segundos (tiempo real)")
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardDto> dashboard(
            @Parameter(description = "Id de ciudad (opcional)") @RequestParam(required = false) Long ciudadId) {
        return ResponseEntity.ok(reporteService.dashboard(ciudadId));
    }

    //Totales generales: bodegas, productos, unidades, etc.
    @Operation(summary = "Resumen general",
            description = "Bodegas, unidades, ocupacion, valor del inventario, stock bajo, movimientos de hoy y pendientes")
    @GetMapping("/resumen")
    public ResponseEntity<ResumenGeneralDto> resumen(@RequestParam(required = false) Long ciudadId) {
        return ResponseEntity.ok(reporteService.resumen(ciudadId));
    }

    //Cuanto hay guardado en cada bodega
    @Operation(summary = "Stock total por bodega", description = "Unidades, % de ocupacion y valor por bodega")
    @GetMapping("/stock-bodegas")
    public ResponseEntity<List<StockBodegaDto>> stockPorBodega(@RequestParam(required = false) Long ciudadId) {
        return ResponseEntity.ok(reporteService.stockPorBodega(ciudadId));
    }

    //Cuanto hay guardado en cada ciudad
    @Operation(summary = "Stock total por ciudad (sede)")
    @GetMapping("/stock-ciudades")
    public ResponseEntity<List<StockCiudadDto>> stockPorCiudad() {
        return ResponseEntity.ok(reporteService.stockPorCiudad());
    }

    //Los productos que mas se mueven
    @Operation(summary = "Productos mas movidos", description = "TOP por unidades movidas; rango de fechas opcional")
    @GetMapping("/productos-mas-movidos")
    public ResponseEntity<List<ProductoMovidoDto>> productosMasMovidos(
            @Parameter(description = "Cuantos productos (por defecto 5)") @RequestParam(required = false) Integer limite,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta,
            @RequestParam(required = false) Long ciudadId) {
        return ResponseEntity.ok(reporteService.productosMasMovidos(limite, desde, hasta, ciudadId));
    }

    //Cuantas entradas, salidas y transferencias hubo
    @Operation(summary = "Movimientos por tipo", description = "Cantidad y unidades de entradas, salidas y transferencias")
    @GetMapping("/movimientos-por-tipo")
    public ResponseEntity<List<MovimientosPorTipoDto>> movimientosPorTipo(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta,
            @RequestParam(required = false) Long ciudadId) {
        return ResponseEntity.ok(reporteService.movimientosPorTipo(desde, hasta, ciudadId));
    }

    //Movimientos de los ultimos dias, para la grafica
    @Operation(summary = "Movimientos por dia", description = "Ultimos N dias (por defecto 7, maximo 90)")
    @GetMapping("/movimientos-por-dia")
    public ResponseEntity<List<MovimientosPorDiaDto>> movimientosPorDia(
            @RequestParam(required = false) Integer dias,
            @RequestParam(required = false) Long ciudadId) {
        return ResponseEntity.ok(reporteService.movimientosPorDia(dias, ciudadId));
    }
}
