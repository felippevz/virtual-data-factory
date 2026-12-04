package dev.felippevaz.vdf_api.services;

import dev.felippevaz.vdf_api.models.Turno;
import dev.felippevaz.vdf_api.repositories.TurnoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TurnoService {

    private final TurnoRepository repository;

    public TurnoService(TurnoRepository repository) {
        this.repository = repository;
    }

    public List<Turno> findAll() {
        return this.repository.findAll();
    }

    public Turno createTurno(Turno entity) {
        return this.repository.save(entity);
    }

    public Turno readTurno(Integer id) {
        return getTurno(id);
    }

    public Turno updateTurno(Integer id, Turno updated) {

        Turno entity = getTurno(id);

        Beans.copiarNaoNulos(updated, entity);

        return this.repository.save(entity);
    }

    public void deleteTurno(Integer id) {
        this.repository.delete(getTurno(id));
    }

    private Turno getTurno(Integer id) {
        return repository.findById(id)
                .orElseThrow( () -> new EntityNotFoundException("Turno not found"));
    }
}
