package local.encuestas.api;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class EstadisticaRepository {
    private final NamedParameterJdbcTemplate jdbc;

    public EstadisticaRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Map<String, Object>> fieldStats(String column) {
        if (!ALLOWED_COLUMNS.contains(column)) {
            throw new IllegalArgumentException("Campo no permitido");
        }
        String sql;
        if ("Edad".equals(column)) {
            sql = "SELECT CAST(Edad AS nvarchar(10)) AS categoria, COUNT(*) AS cantidad "
                    + "FROM dbo.EncuestasUnificadas WHERE Edad IS NOT NULL "
                    + "GROUP BY Edad ORDER BY Edad";
        } else {
            sql = "SELECT ISNULL([" + column + "], N'(Sin respuesta)') AS categoria, "
                    + "COUNT(*) AS cantidad FROM dbo.EncuestasUnificadas "
                    + "GROUP BY [" + column + "] ORDER BY cantidad DESC, categoria";
        }
        List<Map<String, Object>> rows = jdbc.queryForList(sql, Map.of());
        if ("Edad".equals(column)) {
            Integer missing = jdbc.queryForObject("SELECT COUNT(*) FROM dbo.EncuestasUnificadas WHERE Edad IS NULL", Map.of(), Integer.class);
            if (missing != null && missing > 0) {
                Map<String, Object> noAnswer = new java.util.LinkedHashMap<>();
                noAnswer.put("categoria", "(Sin respuesta)");
                noAnswer.put("cantidad", missing);
                rows.add(noAnswer);
            }
        }
        if ("Modalidad".equals(column)) {
            rows.removeIf(row -> "Matutina".equalsIgnoreCase(String.valueOf(row.get("categoria")).trim()));
        }
        long total = rows.stream().mapToLong(row -> ((Number) row.get("cantidad")).longValue()).sum();
        for (Map<String, Object> row : rows) {
            long count = ((Number) row.get("cantidad")).longValue();
            row.put("porcentaje", total == 0 ? 0 : Math.round(count * 1000.0 / total) / 10.0);
        }
        return rows;
    }

    public Map<String, Object> crossStats(String ejeX, String ejeY, String carrera, String sexo) {
        if (!ALLOWED_COLUMNS.contains(ejeX) || !ALLOWED_COLUMNS.contains(ejeY)) {
            throw new IllegalArgumentException("Campo no permitido");
        }

        String ejeXExpression = "Edad".equals(ejeX)
                ? "CASE WHEN Edad IS NULL THEN N'(Sin respuesta)' ELSE CAST(Edad AS nvarchar(10)) END"
                : "ISNULL([" + ejeX + "], N'(Sin respuesta)')";
        String ejeYExpression = "Edad".equals(ejeY)
                ? "CASE WHEN Edad IS NULL THEN N'(Sin respuesta)' ELSE CAST(Edad AS nvarchar(10)) END"
                : "ISNULL([" + ejeY + "], N'(Sin respuesta)')";
        StringBuilder sql = new StringBuilder("SELECT " + ejeXExpression + " AS eje_x, ")
                .append(ejeYExpression + " AS eje_y, COUNT(*) AS cantidad ")
                .append("FROM dbo.EncuestasUnificadas WHERE 1=1");

        Map<String, Object> params = new java.util.HashMap<>();
        if (carrera != null && !carrera.isBlank()) {
            sql.append(" AND (CienciasNaturalesOpcion1 = :carrera OR CienciasNaturalesOpcion2 = :carrera ")
                .append("OR TicOpcion1 = :carrera OR TicOpcion2 = :carrera ")
                .append("OR AgriculturaOpcion1 = :carrera OR AgriculturaOpcion2 = :carrera)");
            params.put("carrera", carrera);
        }
        if (sexo != null && !sexo.isBlank()) {
            sql.append(" AND Sexo = :sexo");
            params.put("sexo", sexo);
        }
        String ejeXGroup = "Edad".equals(ejeX) ? "Edad" : "[" + ejeX + "]";
        String ejeYGroup = "Edad".equals(ejeY) ? "Edad" : "[" + ejeY + "]";
        sql.append(" GROUP BY " + ejeXGroup + ", " + ejeYGroup + " ")
            .append("ORDER BY eje_x, eje_y");

        List<Map<String, Object>> rows = jdbc.queryForList(sql.toString(), params);
        if ("Modalidad".equals(ejeX) || "Modalidad".equals(ejeY)) {
            rows.removeIf(row -> {
                Object eje = "Modalidad".equals(ejeX) ? row.get("eje_x") : row.get("eje_y");
                return "Matutina".equalsIgnoreCase(String.valueOf(eje).trim());
            });
        }
        long total = rows.stream().mapToLong(row -> ((Number) row.get("cantidad")).longValue()).sum();
        for (Map<String, Object> row : rows) {
            long count = ((Number) row.get("cantidad")).longValue();
            row.put("porcentaje", total == 0 ? 0 : Math.round(count * 1000.0 / total) / 10.0);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", total);
        result.put("filas", rows);
        return result;
    }

    public Map<String, Object> summary() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", jdbc.queryForObject("SELECT COUNT(*) FROM dbo.EncuestasUnificadas", Map.of(), Integer.class));
        return result;
    }

    private static final List<String> ALLOWED_COLUMNS = List.of(
            "Sexo", "Edad", "Canton", "Zona", "ColegioUnidadEducativa", "CursoCondicion",
            "NivelInteres", "MotivoPocoInteres", "TipoCarrera", "InstitucionPreferida1",
            "InstitucionPreferida2", "InstitucionOtra", "SedeUleam", "SedeOtra", "Modalidad",
            "Jornada", "RecursosTecnologicos", "CienciasNaturalesOpcion1", "CienciasNaturalesOpcion2",
            "TicOpcion1", "TicOpcion2", "AgriculturaOpcion1", "AgriculturaOpcion2", "Factor1", "Factor2"
    );
}
