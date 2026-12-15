package com.alzhecare.backend.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record ReportResponse(
        LocalDate fechaInicio,
        LocalDate fechaFin,
        Integer categoriaId,
        Resumen resumen,
        List<EstadisticaRol> usuariosPorRol,
        List<EstadisticaCategoria> articulosPorCategoria,
        List<EstadisticaMensual> publicacionesPorMes,
        List<ArticuloInforme> articulos) {

    public record Resumen(
            long totalUsuarios,
            long totalArticulos,
            long totalCategorias,
            long articulosFiltrados,
            long articulosActualizados) {
    }

    public record EstadisticaRol(
            String rol,
            long cantidad,
            double porcentaje) {
    }

    public record EstadisticaCategoria(
            Integer id,
            String categoria,
            long cantidad,
            double porcentaje) {
    }

    public record EstadisticaMensual(
            String mes,
            long cantidad) {
    }

    public record ArticuloInforme(
            Integer id,
            String titulo,
            LocalDateTime fechaPublicacion,
            LocalDateTime fechaActualizacion,
            String categorias) {
    }
}