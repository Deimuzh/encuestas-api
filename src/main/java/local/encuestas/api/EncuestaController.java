package local.encuestas.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/encuestas")
public class EncuestaController {
    private final EncuestaRepository repository;

    public EncuestaController(EncuestaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Map<String, Object>> all() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Map<String, Object> one(@PathVariable int id) {
        try {
            return repository.findById(id);
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Encuesta no encontrada");
        }
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> create(@RequestBody Map<String, Object> body) {
        validate(body);
        repository.insert(body);
        return Map.of("message", "Encuesta creada correctamente");
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable int id, @RequestBody Map<String, Object> body) {
        validate(body);
        if (repository.update(id, body) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Encuesta no encontrada");
        }
        return Map.of("message", "Encuesta actualizada correctamente");
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable int id) {
        if (repository.delete(id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Encuesta no encontrada");
        }
        return Map.of("message", "Encuesta eliminada correctamente");
    }

    private void validate(Map<String, Object> body) {
        Object number = body.get("NumeroEncuesta");
        if (number == null || Integer.parseInt(number.toString()) < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "NumeroEncuesta debe ser positivo");
        }
    }
}
