package local.encuestas.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/estadisticas")
public class EstadisticaController {
    private final EstadisticaRepository repository;

    public EstadisticaController(EstadisticaRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/cruzado")
    public Map<String, Object> cruzado(@RequestParam(defaultValue = "Sexo") String ejeX,
                                    @RequestParam(defaultValue = "ColegioUnidadEducativa") String ejeY,
                                    @RequestParam(required = false) String carrera,
                                    @RequestParam(required = false) String sexo) {
        try {
            return repository.crossStats(ejeX, ejeY, carrera, sexo);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
    }

    @GetMapping("/{campo}")
    public List<Map<String, Object>> porCampo(@PathVariable String campo) {
        try {
            return repository.fieldStats(campo);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
    }

    @GetMapping("/resumen/general")
    public Map<String, Object> resumen() {
        return repository.summary();
    }
}
