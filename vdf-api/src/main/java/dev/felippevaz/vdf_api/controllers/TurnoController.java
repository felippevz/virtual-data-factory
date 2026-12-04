package dev.felippevaz.vdf_api.controllers;

import dev.felippevaz.vdf_api.models.Turno;
import dev.felippevaz.vdf_api.services.TurnoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/turnos")
public class TurnoController {

    private final TurnoService service;

    public TurnoController(TurnoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Turno>> findAll() {
        return ResponseEntity.ok(this.service.findAll());
    }

    @PostMapping
    public ResponseEntity<Turno> create(@RequestBody Turno entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.service.createTurno(entity));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Turno> read(@PathVariable Integer id) {
        return ResponseEntity.ok(service.readTurno(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Turno> update(@PathVariable Integer id, @RequestBody Turno entity) {
        return ResponseEntity.ok(service.updateTurno(id, entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.deleteTurno(id);
        return ResponseEntity.noContent().build();
    }
}
