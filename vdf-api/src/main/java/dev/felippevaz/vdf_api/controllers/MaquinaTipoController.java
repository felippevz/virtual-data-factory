package dev.felippevaz.vdf_api.controllers;

import dev.felippevaz.vdf_api.models.MaquinaTipo;
import dev.felippevaz.vdf_api.services.MaquinaTipoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/maquinas-tipo")
public class MaquinaTipoController {

    private final MaquinaTipoService service;

    public MaquinaTipoController(MaquinaTipoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<MaquinaTipo>> findAll() {
        return ResponseEntity.ok(this.service.findAll());
    }

    @PostMapping
    public ResponseEntity<MaquinaTipo> create(@RequestBody MaquinaTipo entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.service.createMaquinaTipo(entity));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MaquinaTipo> read(@PathVariable Integer id) {
        return ResponseEntity.ok(service.readMaquinaTipo(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MaquinaTipo> update(@PathVariable Integer id, @RequestBody MaquinaTipo entity) {
        return ResponseEntity.ok(service.updateMaquinaTipo(id, entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.deleteMaquinaTipo(id);
        return ResponseEntity.noContent().build();
    }
}
