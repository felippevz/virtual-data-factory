package dev.felippevaz.vdf_api.services;

import dev.felippevaz.vdf_api.models.TurnoTrabalho;
import dev.felippevaz.vdf_api.repositories.TurnoRepository;
import dev.felippevaz.vdf_api.repositories.TurnoTrabalhoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TurnoTrabalhoService {

    private final TurnoTrabalhoRepository repository;
    private final TurnoRepository turnoRepository;

    public TurnoTrabalhoService(TurnoTrabalhoRepository repository, TurnoRepository turnoRepository) {
        this.repository = repository;
        this.turnoRepository = turnoRepository;
    }

    public List<TurnoTrabalho> findAll() {
        return this.repository.findAll();
    }

    // Abre um turno de trabalho. RN16: a data é o dia em que o turno começou.
    public TurnoTrabalho createTurnoTrabalho(TurnoTrabalho entity) {
        entity.setId(null);
        entity.setTurno(Beans.buscar(turnoRepository,
                entity.getTurno() == null ? null : entity.getTurno().getId(), "o turno"));

        if (entity.getInicio() == null) {
            entity.setInicio(Beans.agora());
        }
        if (entity.getData() == null) {
            entity.setData(entity.getInicio().toLocalDate());
        }

        validar(entity);

        return this.repository.save(entity);
    }

    public TurnoTrabalho readTurnoTrabalho(Integer id) {
        return getTurnoTrabalho(id);
    }

    // Para encerrar o turno: PUT com {"fim": "2026-05-16T06:00:00"}
    public TurnoTrabalho updateTurnoTrabalho(Integer id, TurnoTrabalho updated) {

        TurnoTrabalho entity = getTurnoTrabalho(id);

        Beans.copiarNaoNulos(updated, entity);

        validar(entity);

        return this.repository.save(entity);
    }

    public void deleteTurnoTrabalho(Integer id) {
        this.repository.delete(getTurnoTrabalho(id));
    }

    // Turno de trabalho em andamento agora
    public TurnoTrabalho atual() {
        return this.repository.findFirstByFimIsNullOrderByInicioDesc()
                .orElseThrow(() -> new EntityNotFoundException("Nenhum turno de trabalho em andamento"));
    }

    private void validar(TurnoTrabalho entity) {
        if (entity.getFim() != null && entity.getFim().isBefore(entity.getInicio())) {
            throw new RegraNegocioException("O fim do turno não pode ser antes do início");
        }

        // RN17: só um turno de trabalho em andamento por vez
        if (entity.getFim() == null) {
            this.repository.findFirstByFimIsNullOrderByInicioDesc()
                    .filter(aberto -> !aberto.getId().equals(entity.getId()))
                    .ifPresent(aberto -> {
                        throw new RegraNegocioException("RN17: já existe um turno de trabalho em andamento (id "
                                + aberto.getId() + "). Encerre-o antes de abrir outro.");
                    });
        }
    }

    private TurnoTrabalho getTurnoTrabalho(Integer id) {
        return repository.findById(id)
                .orElseThrow( () -> new EntityNotFoundException("TurnoTrabalho not found"));
    }
}
