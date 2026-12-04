package dev.felippevaz.vdf_api.services;

import dev.felippevaz.vdf_api.models.MaquinaTipo;
import dev.felippevaz.vdf_api.repositories.MaquinaTipoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MaquinaTipoService {

    private final MaquinaTipoRepository repository;

    public MaquinaTipoService(MaquinaTipoRepository repository) {
        this.repository = repository;
    }

    public List<MaquinaTipo> findAll() {
        return this.repository.findAll();
    }

    public MaquinaTipo createMaquinaTipo(MaquinaTipo entity) {
        return this.repository.save(entity);
    }

    public MaquinaTipo readMaquinaTipo(Integer id) {
        return getMaquinaTipo(id);
    }

    public MaquinaTipo updateMaquinaTipo(Integer id, MaquinaTipo updated) {

        MaquinaTipo entity = getMaquinaTipo(id);

        Beans.copiarNaoNulos(updated, entity);

        return this.repository.save(entity);
    }

    public void deleteMaquinaTipo(Integer id) {
        this.repository.delete(getMaquinaTipo(id));
    }

    private MaquinaTipo getMaquinaTipo(Integer id) {
        return repository.findById(id)
                .orElseThrow( () -> new EntityNotFoundException("MaquinaTipo not found"));
    }
}
