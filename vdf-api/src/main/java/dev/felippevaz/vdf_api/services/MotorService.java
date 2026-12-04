package dev.felippevaz.vdf_api.services;

import dev.felippevaz.vdf_api.models.Motor;
import dev.felippevaz.vdf_api.models.StatusMotor;
import dev.felippevaz.vdf_api.repositories.MotorRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MotorService {

    private final MotorRepository repository;

    public MotorService(MotorRepository repository) {
        this.repository = repository;
    }

    public List<Motor> findAll() {
        return this.repository.findAll();
    }

    // RN06: o motor entra na linha EM_PRODUCAO e sem data de saída.
    // A data de entrada é ajustada para a entrada no primeiro posto (ver PassagemPostoService).
    public Motor createMotor(Motor entity) {
        entity.setId(null);
        entity.setStatus(StatusMotor.EM_PRODUCAO);
        entity.setDataSaida(null);

        if (entity.getDataEntrada() == null) {
            entity.setDataEntrada(Beans.agora());
        }

        return this.repository.save(entity);
    }

    public Motor readMotor(Integer id) {
        return getMotor(id);
    }

    // RN11 / RN12: status e data de saída são definidos pelo sistema na saída do último posto
    public Motor updateMotor(Integer id, Motor updated) {

        Motor entity = getMotor(id);

        Beans.copiarNaoNulos(updated, entity, "status", "dataSaida");

        return this.repository.save(entity);
    }

    public void deleteMotor(Integer id) {
        this.repository.delete(getMotor(id));
    }

    public List<Motor> porStatus(StatusMotor status) {
        return this.repository.findByStatus(status);
    }

    private Motor getMotor(Integer id) {
        return repository.findById(id)
                .orElseThrow( () -> new EntityNotFoundException("Motor not found"));
    }
}
