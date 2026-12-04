package dev.felippevaz.vdf_api.services;

import dev.felippevaz.vdf_api.models.FuncaoOperador;
import dev.felippevaz.vdf_api.models.Operador;
import dev.felippevaz.vdf_api.repositories.OperadorRepository;
import dev.felippevaz.vdf_api.repositories.TurnoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OperadorService {

    private final OperadorRepository repository;
    private final TurnoRepository turnoRepository;

    public OperadorService(OperadorRepository repository, TurnoRepository turnoRepository) {
        this.repository = repository;
        this.turnoRepository = turnoRepository;
    }

    public List<Operador> findAll() {
        return this.repository.findAll();
    }

    // RN19: matrícula, nome, função e turno fixo (função padrão OPERADOR, ativo por padrão)
    public Operador createOperador(Operador entity) {
        entity.setId(null);
        entity.setTurno(Beans.buscar(turnoRepository,
                entity.getTurno() == null ? null : entity.getTurno().getId(), "o turno"));

        if (entity.getFuncao() == null) {
            entity.setFuncao(FuncaoOperador.OPERADOR);
        }
        if (entity.getAtivo() == null) {
            entity.setAtivo(true);
        }

        return this.repository.save(entity);
    }

    public Operador readOperador(Integer id) {
        return getOperador(id);
    }

    // Para inativar (RN25): PUT com {"ativo": false}
    public Operador updateOperador(Integer id, Operador updated) {

        Operador entity = getOperador(id);

        Beans.copiarNaoNulos(updated, entity);

        return this.repository.save(entity);
    }

    // RN25: operador com passagens ou defeitos não é excluído (o banco bloqueia e a API responde 409)
    public void deleteOperador(Integer id) {
        this.repository.delete(getOperador(id));
    }

    private Operador getOperador(Integer id) {
        return repository.findById(id)
                .orElseThrow( () -> new EntityNotFoundException("Operador not found"));
    }
}
