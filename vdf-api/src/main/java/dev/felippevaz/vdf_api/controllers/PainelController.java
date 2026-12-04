package dev.felippevaz.vdf_api.controllers;

import dev.felippevaz.vdf_api.dto.PostoLinhaDTO;
import dev.felippevaz.vdf_api.dto.ResumoGeralDTO;
import dev.felippevaz.vdf_api.dto.ResumoPostoDTO;
import dev.felippevaz.vdf_api.dto.ResumoTurnoDTO;
import dev.felippevaz.vdf_api.services.PainelService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Endpoints prontos para as telas do site
@RestController
public class PainelController {

    private final PainelService service;

    public PainelController(PainelService service) {
        this.service = service;
    }

    // Linha ao vivo: todos os postos (inclusive livres) e o motor em cada um
    @GetMapping("/linha")
    public ResponseEntity<List<PostoLinhaDTO>> linha() {
        return ResponseEntity.ok(service.linha());
    }

    // Resumo geral da linha
    @GetMapping("/resumo")
    public ResponseEntity<ResumoGeralDTO> resumo() {
        return ResponseEntity.ok(service.resumoGeral());
    }

    // Produção do turno em andamento (meta, retrabalhos, ritmo)
    @GetMapping("/resumo/turno")
    public ResponseEntity<ResumoTurnoDTO> resumoTurno() {
        return ResponseEntity.ok(service.resumoTurno());
    }

    // Resumo de um posto: problemas e em quais motores
    @GetMapping("/postos/{id}/resumo")
    public ResponseEntity<ResumoPostoDTO> resumoPosto(@PathVariable Integer id) {
        return ResponseEntity.ok(service.resumoPosto(id));
    }
}
