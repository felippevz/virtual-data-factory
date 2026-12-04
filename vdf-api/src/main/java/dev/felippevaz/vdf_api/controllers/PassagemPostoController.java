package dev.felippevaz.vdf_api.controllers;

import dev.felippevaz.vdf_api.models.PassagemPosto;
import dev.felippevaz.vdf_api.services.PassagemPostoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/passagens")
public class PassagemPostoController {

    private final PassagemPostoService service;

    public PassagemPostoController(PassagemPostoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<PassagemPosto>> findAll() {
        return ResponseEntity.ok(this.service.findAll());
    }

    @PostMapping
    public ResponseEntity<PassagemPosto> create(@RequestBody PassagemPosto entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.service.createPassagemPosto(entity));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PassagemPosto> read(@PathVariable Integer id) {
        return ResponseEntity.ok(service.readPassagemPosto(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PassagemPosto> update(@PathVariable Integer id, @RequestBody PassagemPosto entity) {
        return ResponseEntity.ok(service.updatePassagemPosto(id, entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.deletePassagemPosto(id);
        return ResponseEntity.noContent().build();
    }

    // Saída do último posto: finaliza o motor (APROVADO/REPROVADO). Corpo opcional: {"dataSaida": "..."}
    @PostMapping("/{id}/saida")
    public ResponseEntity<PassagemPosto> saida(@PathVariable Integer id, @RequestBody(required = false) PassagemPosto dados) {
        return ResponseEntity.ok(service.registrarSaida(id, dados == null ? null : dados.getDataSaida()));
    }

    // Só os postos ocupados (para a linha completa, com postos livres, use GET /linha)
    @GetMapping("/atuais")
    public ResponseEntity<List<PassagemPosto>> atuais() {
        return ResponseEntity.ok(service.atuais());
    }

    // Motores que passaram pelo posto
    @GetMapping("/posto/{idPosto}")
    public ResponseEntity<List<PassagemPosto>> porPosto(@PathVariable Integer idPosto) {
        return ResponseEntity.ok(service.porPosto(idPosto));
    }

    // Caminho do motor na linha e quem trabalhou nele
    @GetMapping("/motor/{idMotor}")
    public ResponseEntity<List<PassagemPosto>> porMotor(@PathVariable Integer idMotor) {
        return ResponseEntity.ok(service.porMotor(idMotor));
    }

    // Motores trabalhados pelo operador
    @GetMapping("/operador/{idOperador}")
    public ResponseEntity<List<PassagemPosto>> porOperador(@PathVariable Integer idOperador) {
        return ResponseEntity.ok(service.porOperador(idOperador));
    }

    // Passagens de um turno de trabalho
    @GetMapping("/turno-trabalho/{idTurnoTrabalho}")
    public ResponseEntity<List<PassagemPosto>> porTurnoTrabalho(@PathVariable Integer idTurnoTrabalho) {
        return ResponseEntity.ok(service.porTurnoTrabalho(idTurnoTrabalho));
    }
}
