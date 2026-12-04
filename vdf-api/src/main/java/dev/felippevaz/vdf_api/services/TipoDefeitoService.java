package dev.felippevaz.vdf_api.services;

import dev.felippevaz.vdf_api.models.TipoDefeito;
import dev.felippevaz.vdf_api.repositories.TipoDefeitoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TipoDefeitoService {

    private final TipoDefeitoRepository repository;

    public TipoDefeitoService(TipoDefeitoRepository repository) {
        this.repository = repository;
    }

    public List<TipoDefeito> findAll() {
        return this.repository.findAll();
    }

    public TipoDefeito createTipoDefeito(TipoDefeito entity) {
        return this.repository.save(entity);
    }

    public TipoDefeito readTipoDefeito(Integer id) {
        return getTipoDefeito(id);
    }

    public TipoDefeito updateTipoDefeito(Integer id, TipoDefeito updated) {

        TipoDefeito entity = getTipoDefeito(id);

        Beans.copiarNaoNulos(updated, entity);

        return this.repository.save(entity);
    }

    public void deleteTipoDefeito(Integer id) {
        this.repository.delete(getTipoDefeito(id));
    }

    private TipoDefeito getTipoDefeito(Integer id) {
        return repository.findById(id)
                .orElseThrow( () -> new EntityNotFoundException("TipoDefeito not found"));
    }
}
