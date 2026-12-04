package dev.felippevaz.vdf_api.services;

import dev.felippevaz.vdf_api.models.StatusProducao;
import dev.felippevaz.vdf_api.repositories.StatusProducaoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatusProducaoService {

    private final StatusProducaoRepository repository;

    public StatusProducaoService(StatusProducaoRepository repository) {
        this.repository = repository;
    }

    public List<StatusProducao> findAll() {
        return this.repository.findAll();
    }

    public StatusProducao createStatusProducao(StatusProducao entity) {
        return this.repository.save(entity);
    }

    public StatusProducao readStatusProducao(Integer id) {
        return getStatusProducao(id);
    }

    public StatusProducao updateStatusProducao(Integer id, StatusProducao updated) {

        StatusProducao entity = getStatusProducao(id);

        Beans.copiarNaoNulos(updated, entity);

        return this.repository.save(entity);
    }

    public void deleteStatusProducao(Integer id) {
        this.repository.delete(getStatusProducao(id));
    }

    private StatusProducao getStatusProducao(Integer id) {
        return repository.findById(id)
                .orElseThrow( () -> new EntityNotFoundException("StatusProducao not found"));
    }
}
