package local.encuestas.api;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class EncuestaRepository {
    private static final String TABLE = "dbo.EncuestasUnificadas";
    private static final List<String> COLUMNS = List.of(
            "NumeroEncuesta", "Consentimiento", "Sexo", "Edad", "Canton", "Zona",
            "ColegioUnidadEducativa", "CursoCondicion", "Correo", "Celular",
            "NivelInteres", "MotivoPocoInteres", "TipoCarrera",
            "CienciasNaturalesOpcion1", "CienciasNaturalesOpcion2", "TicOpcion1", "TicOpcion2",
            "AgriculturaOpcion1", "AgriculturaOpcion2", "Factor1", "Factor2",
            "InstitucionPreferida1", "InstitucionPreferida2", "InstitucionOtra", "SedeUleam",
            "SedeOtra", "Modalidad", "Jornada", "RecursosTecnologicos", "Comentarios",
            "ArchivoOrigen", "FilaOrigen", "Observaciones"
    );

    private final NamedParameterJdbcTemplate jdbc;

    public EncuestaRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Map<String, Object>> findAll() {
        return jdbc.queryForList("SELECT * FROM " + TABLE + " ORDER BY NumeroEncuesta", Map.of());
    }

    public Map<String, Object> findById(int id) {
        return jdbc.queryForMap("SELECT * FROM " + TABLE + " WHERE EncuestaId = :id", Map.of("id", id));
    }

    public int insert(Map<String, Object> body) {
        MapSqlParameterSource params = parameters(body);
        String names = String.join(", ", COLUMNS);
        String values = COLUMNS.stream().map(column -> ":" + column).reduce((a, b) -> a + ", " + b).orElseThrow();
        return jdbc.update("INSERT INTO " + TABLE + " (" + names + ") VALUES (" + values + ")", params);
    }

    public int update(int id, Map<String, Object> body) {
        MapSqlParameterSource params = parameters(body).addValue("id", id);
        String assignments = COLUMNS.stream().map(column -> column + " = :" + column).reduce((a, b) -> a + ", " + b).orElseThrow();
        return jdbc.update("UPDATE " + TABLE + " SET " + assignments + " WHERE EncuestaId = :id", params);
    }

    public int delete(int id) {
        return jdbc.update("DELETE FROM " + TABLE + " WHERE EncuestaId = :id", Map.of("id", id));
    }

    private MapSqlParameterSource parameters(Map<String, Object> body) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        for (String column : COLUMNS) params.addValue(column, body.get(column));
        return params;
    }
}
