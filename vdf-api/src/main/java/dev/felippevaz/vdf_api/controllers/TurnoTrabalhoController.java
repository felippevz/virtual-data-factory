package dev.felippevaz.vdf_api.controllers;

import dev.felippevaz.vdf_api.models.TurnoTrabalho;
import dev.felippevaz.vdf_api.services.TurnoTrabalhoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/turnos-trabalho")
public class TurnoTrabalhoController {

    private final TurnoTrabalhoService service;

    public TurnoTrabalhoController(TurnoTrabalhoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<TurnoTrabalho>> findAll() {
        return ResponseEntity.ok(this.service.findAll());
    }

    @PostMapping
    public ResponseEntity<TurnoTrabalho> create(@RequestBody TurnoTrabalho entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.service.createTurnoTrabalho(entity));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TurnoTrabalho> read(@PathVariable Integer id) {
        return ResponseEntity.ok(service.readTurnoTrabalho(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TurnoTrabalho> update(@PathVariable Integer id, @RequestBody TurnoTrabalho entity) {
        return ResponseEntity.ok(service.updateTurnoTrabalho(id, entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.deleteTurnoTrabalho(id);
        return ResponseEntity.noContent().build();
    }

    // Turno de trabalho em andamento (404 se nenhum)
    @GetMapping("/atual")
    public ResponseEntity<TurnoTrabalho> atual() {
        return ResponseEntity.ok(service.atual());
    }
}
