package dev.felippevaz.vdf_api.controllers;

import dev.felippevaz.vdf_api.models.Defeito;
import dev.felippevaz.vdf_api.services.DefeitoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/defeitos")
public class DefeitoController {

    private final DefeitoService service;

    public DefeitoController(DefeitoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Defeito>> findAll() {
        return ResponseEntity.ok(this.service.findAll());
    }

    @PostMapping
    public ResponseEntity<Defeito> create(@RequestBody Defeito entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.service.createDefeito(entity));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Defeito> read(@PathVariable Integer id) {
        return ResponseEntity.ok(service.readDefeito(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Defeito> update(@PathVariable Integer id, @RequestBody Defeito entity) {
        return ResponseEntity.ok(service.updateDefeito(id, entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.deleteDefeito(id);
        return ResponseEntity.noContent().build();
    }

    // Sanar o defeito: {"operadorResolucao": {"id": 14}, "solucao": "...", "dataResolucao": "..." (opcional)}
    @PostMapping("/{id}/sanar")
    public ResponseEntity<Defeito> sanar(@PathVariable Integer id, @RequestBody(required = false) Defeito dados) {
        return ResponseEntity.ok(service.sanar(id, dados));
    }

    // Defeitos ainda não sanados
    @GetMapping("/abertos")
    public ResponseEntity<List<Defeito>> abertos() {
        return ResponseEntity.ok(service.abertos());
    }

    // Problemas do posto e em quais motores
    @GetMapping("/posto/{idPosto}")
    public ResponseEntity<List<Defeito>> porPosto(@PathVariable Integer idPosto) {
        return ResponseEntity.ok(service.porPosto(idPosto));
    }

    // Defeitos de um motor
    @GetMapping("/motor/{idMotor}")
    public ResponseEntity<List<Defeito>> porMotor(@PathVariable Integer idMotor) {
        return ResponseEntity.ok(service.porMotor(idMotor));
    }

    // Defeitos registrados pelo operador
    @GetMapping("/registrados-por/{idOperador}")
    public ResponseEntity<List<Defeito>> registradosPor(@PathVariable Integer idOperador) {
        return ResponseEntity.ok(service.registradosPor(idOperador));
    }

    // Defeitos sanados pelo operador
    @GetMapping("/sanados-por/{idOperador}")
    public ResponseEntity<List<Defeito>> sanadosPor(@PathVariable Integer idOperador) {
        return ResponseEntity.ok(service.sanadosPor(idOperador));
    }

    // Defeitos de um turno de trabalho
    @GetMapping("/turno-trabalho/{idTurnoTrabalho}")
    public ResponseEntity<List<Defeito>> porTurnoTrabalho(@PathVariable Integer idTurnoTrabalho) {
        return ResponseEntity.ok(service.porTurnoTrabalho(idTurnoTrabalho));
    }
}
