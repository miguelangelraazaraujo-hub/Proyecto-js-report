package com.alzhecare.backend.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.alzhecare.backend.dto.response.ReportResponse;
import com.alzhecare.backend.dto.response.ReportResponse.ArticuloInforme;
import com.alzhecare.backend.dto.response.ReportResponse.EstadisticaCategoria;
import com.alzhecare.backend.dto.response.ReportResponse.EstadisticaMensual;
import com.alzhecare.backend.dto.response.ReportResponse.EstadisticaRol;
import com.alzhecare.backend.dto.response.ReportResponse.Resumen;

@Service
public class ReportService {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public ReportService(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public ReportResponse generarInforme(
            LocalDate fechaInicio,
            LocalDate fechaFin,
            Integer categoriaId) {

        if (fechaInicio == null || fechaFin == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Las fechas de inicio y fin son obligatorias.");
        }

        if (fechaInicio.isAfter(fechaFin)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La fecha inicial no puede ser posterior a la final.");
        }

        if (categoriaId != null) {
            Long existe = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM categoria WHERE id_categoria = :id",
                    Map.of("id", categoriaId),
                    Long.class);

            if (existe == null || existe == 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La categoría seleccionada no existe.");
            }
        }

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("fechaInicio", fechaInicio.atStartOfDay())
                .addValue("fechaFin", fechaFin.plusDays(1).atStartOfDay())
                .addValue("categoriaId", categoriaId);

        Resumen resumen = obtenerResumen(params);

        List<EstadisticaRol> usuariosPorRol = obtenerUsuariosPorRol();

        List<EstadisticaCategoria> articulosPorCategoria = obtenerArticulosPorCategoria(params);

        List<EstadisticaMensual> publicacionesPorMes = obtenerPublicacionesPorMes(params);

        List<ArticuloInforme> articulos = obtenerArticulos(params);

        return new ReportResponse(
                fechaInicio,
                fechaFin,
                categoriaId,
                resumen,
                usuariosPorRol,
                articulosPorCategoria,
                publicacionesPorMes,
                articulos);
    }

    private Resumen obtenerResumen(MapSqlParameterSource params) {

        Long totalUsuarios = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM usuario",
                Map.of(),
                Long.class);

        Long totalArticulos = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM articulo",
                Map.of(),
                Long.class);

        Long totalCategorias = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM categoria",
                Map.of(),
                Long.class);

        String filtroCategoria = """
                AND (
                    :categoriaId IS NULL
                    OR EXISTS (
                        SELECT 1
                        FROM articulo_categoria ac
                        WHERE ac.id_articulo = a.id_articulo
                        AND ac.id_categoria = :categoriaId
                    )
                )
                """;

        String sqlFiltrados = """
                SELECT COUNT(*)
                FROM articulo a
                WHERE a.fecha_publicacion >= :fechaInicio
                AND a.fecha_publicacion < :fechaFin
                """ + filtroCategoria;

        String sqlActualizados = """
                SELECT COUNT(*)
                FROM articulo a
                WHERE a.fecha_actualizacion >= :fechaInicio
                AND a.fecha_actualizacion < :fechaFin
                """ + filtroCategoria;

        Long articulosFiltrados = jdbcTemplate.queryForObject(
                sqlFiltrados, params, Long.class);

        Long articulosActualizados = jdbcTemplate.queryForObject(
                sqlActualizados, params, Long.class);

        return new Resumen(
                totalUsuarios,
                totalArticulos,
                totalCategorias,
                articulosFiltrados,
                articulosActualizados);
    }

    private List<EstadisticaRol> obtenerUsuariosPorRol() {

        String sql = """
                SELECT rol, COUNT(*) AS cantidad
                FROM usuario
                GROUP BY rol
                ORDER BY rol
                """;

        List<Map<String, Object>> resultados = jdbcTemplate.queryForList(sql, Map.of());

        long total = resultados.stream()
                .mapToLong(r -> ((Number) r.get("cantidad")).longValue())
                .sum();

        return resultados.stream().map(r -> {
            String valor = r.get("rol").toString();

            String nombre = switch (valor) {
                case "paciente" -> "Pacientes";
                case "cuidador" -> "Cuidadores";
                case "admin" -> "Administradores";
                default -> valor;
            };

            long cantidad = ((Number) r.get("cantidad")).longValue();

            return new EstadisticaRol(
                    nombre,
                    cantidad,
                    porcentaje(cantidad, total));
        }).toList();
    }

    private List<EstadisticaCategoria> obtenerArticulosPorCategoria(
            MapSqlParameterSource params) {

        String sql = """
                SELECT
                    c.id_categoria AS id,
                    c.nombre AS categoria,
                    COUNT(DISTINCT a.id_articulo) AS cantidad
                FROM categoria c
                INNER JOIN articulo_categoria ac
                    ON ac.id_categoria = c.id_categoria
                INNER JOIN articulo a
                    ON a.id_articulo = ac.id_articulo
                WHERE a.fecha_publicacion >= :fechaInicio
                  AND a.fecha_publicacion < :fechaFin
                  AND (
                      :categoriaId IS NULL
                      OR c.id_categoria = :categoriaId
                  )
                GROUP BY c.id_categoria, c.nombre
                ORDER BY cantidad DESC, c.nombre
                """;

        List<Map<String, Object>> resultados = jdbcTemplate.queryForList(sql, params);

        long total = resultados.stream()
                .mapToLong(r -> ((Number) r.get("cantidad")).longValue())
                .sum();

        return resultados.stream().map(r -> {
            long cantidad = ((Number) r.get("cantidad")).longValue();

            return new EstadisticaCategoria(
                    ((Number) r.get("id")).intValue(),
                    (String) r.get("categoria"),
                    cantidad,
                    porcentaje(cantidad, total));
        }).toList();
    }

    private List<EstadisticaMensual> obtenerPublicacionesPorMes(
            MapSqlParameterSource params) {

        String sql = """
                SELECT
                    DATE_FORMAT(a.fecha_publicacion, '%Y-%m') AS mes,
                    COUNT(*) AS cantidad
                FROM articulo a
                WHERE a.fecha_publicacion >= :fechaInicio
                  AND a.fecha_publicacion < :fechaFin
                  AND (
                      :categoriaId IS NULL
                      OR EXISTS (
                          SELECT 1
                          FROM articulo_categoria ac
                          WHERE ac.id_articulo = a.id_articulo
                            AND ac.id_categoria = :categoriaId
                      )
                  )
                GROUP BY DATE_FORMAT(a.fecha_publicacion, '%Y-%m')
                ORDER BY mes
                """;

        return jdbcTemplate.query(sql, params, (rs, rowNum) -> new EstadisticaMensual(
                rs.getString("mes"),
                rs.getLong("cantidad")));
    }

    private List<ArticuloInforme> obtenerArticulos(
            MapSqlParameterSource params) {

        String sql = """
                SELECT
                    a.id_articulo,
                    a.titulo,
                    a.fecha_publicacion,
                    a.fecha_actualizacion,
                    GROUP_CONCAT(
                        DISTINCT c.nombre
                        ORDER BY c.nombre
                        SEPARATOR ', '
                    ) AS categorias
                FROM articulo a
                LEFT JOIN articulo_categoria ac
                    ON ac.id_articulo = a.id_articulo
                LEFT JOIN categoria c
                    ON c.id_categoria = ac.id_categoria
                WHERE a.fecha_publicacion >= :fechaInicio
                  AND a.fecha_publicacion < :fechaFin
                  AND (
                      :categoriaId IS NULL
                      OR EXISTS (
                          SELECT 1
                          FROM articulo_categoria ac2
                          WHERE ac2.id_articulo = a.id_articulo
                            AND ac2.id_categoria = :categoriaId
                      )
                  )
                GROUP BY
                    a.id_articulo,
                    a.titulo,
                    a.fecha_publicacion,
                    a.fecha_actualizacion
                ORDER BY a.fecha_publicacion DESC
                """;

        return jdbcTemplate.query(sql, params, (rs, rowNum) -> {

            Timestamp publicacion = rs.getTimestamp("fecha_publicacion");
            Timestamp actualizacion = rs.getTimestamp("fecha_actualizacion");

            return new ArticuloInforme(
                    rs.getInt("id_articulo"),
                    rs.getString("titulo"),
                    publicacion != null
                            ? publicacion.toLocalDateTime()
                            : null,
                    actualizacion != null
                            ? actualizacion.toLocalDateTime()
                            : null,
                    rs.getString("categorias"));
        });
    }

    private double porcentaje(long cantidad, long total) {
        if (total == 0) {
            return 0;
        }

        return BigDecimal.valueOf(cantidad * 100.0 / total)
                .setScale(1, RoundingMode.HALF_UP)
                .doubleValue();
    }
}