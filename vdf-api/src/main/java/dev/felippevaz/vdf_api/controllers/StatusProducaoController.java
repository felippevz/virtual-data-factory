package dev.felippevaz.vdf_api.controllers;

import dev.felippevaz.vdf_api.models.StatusProducao;
import dev.felippevaz.vdf_api.services.StatusProducaoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/status-producao")
public class StatusProducaoController {

    private final StatusProducaoService service;

    public StatusProducaoController(StatusProducaoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<StatusProducao>> findAll() {
        return ResponseEntity.ok(this.service.findAll());
    }

    @PostMapping
    public ResponseEntity<StatusProducao> create(@RequestBody StatusProducao entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.service.createStatusProducao(entity));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StatusProducao> read(@PathVariable Integer id) {
        return ResponseEntity.ok(service.readStatusProducao(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StatusProducao> update(@PathVariable Integer id, @RequestBody StatusProducao entity) {
        return ResponseEntity.ok(service.updateStatusProducao(id, entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.deleteStatusProducao(id);
        return ResponseEntity.noContent().build();
    }
}
