package dev.felippevaz.vdf_api.controllers;

import dev.felippevaz.vdf_api.models.PostoTrabalho;
import dev.felippevaz.vdf_api.services.PostoTrabalhoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/postos")
public class PostoTrabalhoController {

    private final PostoTrabalhoService service;

    public PostoTrabalhoController(PostoTrabalhoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<PostoTrabalho>> findAll() {
        return ResponseEntity.ok(this.service.findAll());
    }

    @PostMapping
    public ResponseEntity<PostoTrabalho> create(@RequestBody PostoTrabalho entity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.service.createPostoTrabalho(entity));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostoTrabalho> read(@PathVariable Integer id) {
        return ResponseEntity.ok(service.readPostoTrabalho(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PostoTrabalho> update(@PathVariable Integer id, @RequestBody PostoTrabalho entity) {
        return ResponseEntity.ok(service.updatePostoTrabalho(id, entity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.deletePostoTrabalho(id);
        return ResponseEntity.noContent().build();
    }
}
