package dev.felippevaz.vdf_api.controllers;

import dev.felippevaz.vdf_api.models.RegistroProducao;
import dev.felippevaz.vdf_api.services.RegistroProducaoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/registros-producao")
public class RegistroProducaoController {

    private final RegistroProducaoService service;

    public RegistroProducaoController(RegistroProducaoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<RegistroProducao>> findAll() {
        return ResponseEntity.ok(this.service.findAll());
    }

    @PostMapping
    public ResponseEntity<RegistroProducao> create(@RequestBody RegistroProducao entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.service.createRegistroProducao(entity));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RegistroProducao> read(@PathVariable Integer id) {
        return ResponseEntity.ok(service.readRegistroProducao(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RegistroProducao> update(@PathVariable Integer id, @RequestBody RegistroProducao entity) {
        return ResponseEntity.ok(service.updateRegistroProducao(id, entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.deleteRegistroProducao(id);
        return ResponseEntity.noContent().build();
    }

    // Leituras de sensores do posto
    @GetMapping("/posto/{idPosto}")
    public ResponseEntity<List<RegistroProducao>> porPosto(@PathVariable Integer idPosto) {
        return ResponseEntity.ok(service.porPosto(idPosto));
    }

    // Última leitura de sensores do posto
    @GetMapping("/posto/{idPosto}/ultima")
    public ResponseEntity<RegistroProducao> ultimaDoPosto(@PathVariable Integer idPosto) {
        return ResponseEntity.ok(service.ultimaDoPosto(idPosto));
    }
}
