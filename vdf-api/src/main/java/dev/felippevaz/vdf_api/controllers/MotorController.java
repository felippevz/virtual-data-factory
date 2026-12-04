package dev.felippevaz.vdf_api.controllers;

import dev.felippevaz.vdf_api.models.Motor;
import dev.felippevaz.vdf_api.models.StatusMotor;
import dev.felippevaz.vdf_api.services.MotorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/motores")
public class MotorController {

    private final MotorService service;

    public MotorController(MotorService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Motor>> findAll() {
        return ResponseEntity.ok(this.service.findAll());
    }

    @PostMapping
    public ResponseEntity<Motor> create(@RequestBody Motor entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.service.createMotor(entity));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Motor> read(@PathVariable Integer id) {
        return ResponseEntity.ok(service.readMotor(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Motor> update(@PathVariable Integer id, @RequestBody Motor entity) {
        return ResponseEntity.ok(service.updateMotor(id, entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.deleteMotor(id);
        return ResponseEntity.noContent().build();
    }

    // Motores por status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Motor>> porStatus(@PathVariable StatusMotor status) {
        return ResponseEntity.ok(service.porStatus(status));
    }
}
