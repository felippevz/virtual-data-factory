package dev.felippevaz.vdf_api.services;

import dev.felippevaz.vdf_api.models.RegistroProducao;
import dev.felippevaz.vdf_api.models.Turno;
import dev.felippevaz.vdf_api.repositories.RegistroProducaoRepository;
import dev.felippevaz.vdf_api.repositories.TurnoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;

@Service
public class RegistroProducaoService {

    private final RegistroProducaoRepository repository;
    private final TurnoRepository turnoRepository;

    public RegistroProducaoService(RegistroProducaoRepository repository, TurnoRepository turnoRepository) {
        this.repository = repository;
        this.turnoRepository = turnoRepository;
    }

    public List<RegistroProducao> findAll() {
        return this.repository.findAll();
    }

    // RN35: o id é informado por quem envia e não pode se repetir
    public RegistroProducao createRegistroProducao(RegistroProducao entity) {
        if (entity.getId() == null) {
            throw new RegraNegocioException("RN35: informe o id da leitura");
        }
        if (this.repository.existsById(entity.getId())) {
            throw new RegraNegocioException("RN35: já existe uma leitura com o id " + entity.getId());
        }

        validarTurno(entity);

        return this.repository.save(entity);
    }

    public RegistroProducao readRegistroProducao(Integer id) {
        return getRegistroProducao(id);
    }

    public RegistroProducao updateRegistroProducao(Integer id, RegistroProducao updated) {

        RegistroProducao entity = getRegistroProducao(id);

        Beans.copiarNaoNulos(updated, entity);

        validarTurno(entity);

        return this.repository.save(entity);
    }

    public void deleteRegistroProducao(Integer id) {
        this.repository.delete(getRegistroProducao(id));
    }

    public List<RegistroProducao> porPosto(Integer idPosto) {
        return this.repository.findByPosto_IdOrderByDataHoraDesc(idPosto);
    }

    public RegistroProducao ultimaDoPosto(Integer idPosto) {
        return this.repository.findFirstByPosto_IdOrderByDataHoraDesc(idPosto)
                .orElseThrow(() -> new EntityNotFoundException("Nenhuma leitura de sensores para o posto " + idPosto));
    }

    // RN36: o turno da leitura deve corresponder ao horário dela (se não vier, é preenchido)
    private void validarTurno(RegistroProducao entity) {
        if (entity.getDataHora() == null) {
            throw new RegraNegocioException("Informe a data/hora da leitura");
        }

        LocalTime hora = entity.getDataHora().toLocalTime();
        Turno turnoCerto = this.turnoRepository.findAll().stream()
                .filter(turno -> turno.contem(hora))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException("RN36: nenhum turno cobre o horário " + hora));

        if (entity.getTurno() == null || entity.getTurno().getId() == null) {
            entity.setTurno(turnoCerto);
        } else if (!entity.getTurno().getId().equals(turnoCerto.getId())) {
            throw new RegraNegocioException("RN36: a leitura das " + hora + " é do turno "
                    + turnoCerto.getDescricao() + " (id " + turnoCerto.getId() + ")");
        }
    }

    private RegistroProducao getRegistroProducao(Integer id) {
        return repository.findById(id)
                .orElseThrow( () -> new EntityNotFoundException("RegistroProducao not found"));
    }
}
