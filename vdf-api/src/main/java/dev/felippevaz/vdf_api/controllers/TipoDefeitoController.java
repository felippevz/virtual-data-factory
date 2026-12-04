package dev.felippevaz.vdf_api.controllers;

import dev.felippevaz.vdf_api.models.TipoDefeito;
import dev.felippevaz.vdf_api.services.TipoDefeitoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tipos-defeito")
public class TipoDefeitoController {

    private final TipoDefeitoService service;

    public TipoDefeitoController(TipoDefeitoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<TipoDefeito>> findAll() {
        return ResponseEntity.ok(this.service.findAll());
    }

    @PostMapping
    public ResponseEntity<TipoDefeito> create(@RequestBody TipoDefeito entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.service.createTipoDefeito(entity));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipoDefeito> read(@PathVariable Integer id) {
        return ResponseEntity.ok(service.readTipoDefeito(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TipoDefeito> update(@PathVariable Integer id, @RequestBody TipoDefeito entity) {
        return ResponseEntity.ok(service.updateTipoDefeito(id, entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.deleteTipoDefeito(id);
        return ResponseEntity.noContent().build();
    }
}
