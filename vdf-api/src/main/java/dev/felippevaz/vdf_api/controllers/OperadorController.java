package dev.felippevaz.vdf_api.controllers;

import dev.felippevaz.vdf_api.models.Operador;
import dev.felippevaz.vdf_api.services.OperadorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/operadores")
public class OperadorController {

    private final OperadorService service;

    public OperadorController(OperadorService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Operador>> findAll() {
        return ResponseEntity.ok(this.service.findAll());
    }

    @PostMapping
    public ResponseEntity<Operador> create(@RequestBody Operador entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.service.createOperador(entity));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Operador> read(@PathVariable Integer id) {
        return ResponseEntity.ok(service.readOperador(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Operador> update(@PathVariable Integer id, @RequestBody Operador entity) {
        return ResponseEntity.ok(service.updateOperador(id, entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.deleteOperador(id);
        return ResponseEntity.noContent().build();
    }
}
