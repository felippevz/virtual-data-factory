package dev.felippevaz.vdf_api.services;

import dev.felippevaz.vdf_api.models.Defeito;
import dev.felippevaz.vdf_api.models.FuncaoOperador;
import dev.felippevaz.vdf_api.models.Operador;
import dev.felippevaz.vdf_api.models.PassagemPosto;
import dev.felippevaz.vdf_api.models.TurnoTrabalho;
import dev.felippevaz.vdf_api.repositories.DefeitoRepository;
import dev.felippevaz.vdf_api.repositories.OperadorRepository;
import dev.felippevaz.vdf_api.repositories.PassagemPostoRepository;
import dev.felippevaz.vdf_api.repositories.TipoDefeitoRepository;
import dev.felippevaz.vdf_api.repositories.TurnoTrabalhoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DefeitoService {

    private final DefeitoRepository repository;
    private final PassagemPostoRepository passagemRepository;
    private final TipoDefeitoRepository tipoDefeitoRepository;
    private final OperadorRepository operadorRepository;
    private final TurnoTrabalhoRepository turnoTrabalhoRepository;

    public DefeitoService(DefeitoRepository repository,
                          PassagemPostoRepository passagemRepository,
                          TipoDefeitoRepository tipoDefeitoRepository,
                          OperadorRepository operadorRepository,
                          TurnoTrabalhoRepository turnoTrabalhoRepository) {
        this.repository = repository;
        this.passagemRepository = passagemRepository;
        this.tipoDefeitoRepository = tipoDefeitoRepository;
        this.operadorRepository = operadorRepository;
        this.turnoTrabalhoRepository = turnoTrabalhoRepository;
    }

    public List<Defeito> findAll() {
        return this.repository.findAll();
    }

    // Registro de um defeito (passo 2 do fluxo da linha). O defeito nasce em aberto.
    public Defeito createDefeito(Defeito entity) {
        entity.setId(null);

        if (entity.getOperadorResolucao() != null || entity.getDataResolucao() != null || entity.getSolucao() != null) {
            throw new RegraNegocioException("Registre o defeito em aberto e use POST /defeitos/{id}/sanar para saná-lo");
        }

        // RN26 e RN29: passagem e tipo obrigatórios
        PassagemPosto passagem = Beans.buscar(passagemRepository,
                entity.getPassagem() == null ? null : entity.getPassagem().getId(), "a passagem");
        entity.setPassagem(passagem);
        entity.setTipoDefeito(Beans.buscar(tipoDefeitoRepository,
                entity.getTipoDefeito() == null ? null : entity.getTipoDefeito().getId(), "o tipo de defeito"));
        Operador registrou = Beans.buscar(operadorRepository,
                entity.getOperadorRegistro() == null ? null : entity.getOperadorRegistro().getId(), "o operador que registrou");
        entity.setOperadorRegistro(registrou);

        if (entity.getDataHora() == null) {
            entity.setDataHora(Beans.agora());
        }

        // RN27: o defeito é registrado durante a passagem
        if (entity.getDataHora().isBefore(passagem.getDataEntrada())
                || (passagem.getDataSaida() != null && entity.getDataHora().isAfter(passagem.getDataSaida()))) {
            throw new RegraNegocioException("RN27: o defeito deve ser registrado durante a passagem (entre "
                    + passagem.getDataEntrada() + " e " + (passagem.getDataSaida() != null ? passagem.getDataSaida() : "agora") + ")");
        }

        // RN24: operador inativo não registra defeitos
        if (!Boolean.TRUE.equals(registrou.getAtivo())) {
            throw new RegraNegocioException("RN24: o operador " + registrou.getNome() + " está inativo");
        }

        // RN28: registra o responsável pela passagem ou um inspetor do turno em andamento
        boolean responsavel = registrou.getId().equals(passagem.getOperador().getId());
        if (!responsavel) {
            TurnoTrabalho turnoAtual = turnoEmAndamento();
            boolean inspetorDoTurno = registrou.getFuncao() == FuncaoOperador.INSPETOR
                    && registrou.getTurno().getId().equals(turnoAtual.getTurno().getId());

            if (!inspetorDoTurno) {
                throw new RegraNegocioException("RN28: só o operador responsável pela passagem ("
                        + passagem.getOperador().getNome() + ") ou um inspetor do turno em andamento ("
                        + turnoAtual.getTurno().getDescricao() + ") pode registrar este defeito");
            }
        }

        return this.repository.save(entity);
    }

    // Sanar um defeito (passo 3 do fluxo da linha)
    public Defeito sanar(Integer id, Defeito dados) {
        Defeito defeito = getDefeito(id);

        if (defeito.getDataResolucao() != null) {
            throw new RegraNegocioException("Este defeito já foi sanado");
        }
        if (dados == null) {
            throw new RegraNegocioException("RN31: informe operadorResolucao e solucao");
        }

        // RN31: quem sanou, quando e o que foi feito
        Operador sanou = Beans.buscar(operadorRepository,
                dados.getOperadorResolucao() == null ? null : dados.getOperadorResolucao().getId(), "o operador que sanou");
        if (dados.getSolucao() == null || dados.getSolucao().isBlank()) {
            throw new RegraNegocioException("RN31: informe o que foi feito para sanar (solucao)");
        }

        LocalDateTime dataResolucao = dados.getDataResolucao() != null ? dados.getDataResolucao() : Beans.agora();
        if (dataResolucao.isBefore(defeito.getDataHora())) {
            throw new RegraNegocioException("RN31: a resolução não pode ser antes do registro do defeito ("
                    + defeito.getDataHora() + ")");
        }

        // RN24 e RN32: qualquer operador ou inspetor ativo do turno em andamento
        if (!Boolean.TRUE.equals(sanou.getAtivo())) {
            throw new RegraNegocioException("RN24: o operador " + sanou.getNome() + " está inativo");
        }
        TurnoTrabalho turnoAtual = turnoEmAndamento();
        if (!sanou.getTurno().getId().equals(turnoAtual.getTurno().getId())) {
            throw new RegraNegocioException("RN32: só quem é do turno em andamento ("
                    + turnoAtual.getTurno().getDescricao() + ") pode sanar defeitos");
        }

        defeito.setOperadorResolucao(sanou);
        defeito.setDataResolucao(dataResolucao);
        defeito.setSolucao(dados.getSolucao());

        // RN33: se o motor já saiu da linha, o status final não muda (é calculado só na saída)
        return this.repository.save(defeito);
    }

    public Defeito readDefeito(Integer id) {
        return getDefeito(id);
    }

    // PUT: corrige tipo, observação ou data/hora. Passagem e quem registrou não mudam; para sanar use /sanar.
    public Defeito updateDefeito(Integer id, Defeito updated) {

        Defeito entity = getDefeito(id);

        Beans.copiarNaoNulos(updated, entity, "passagem", "operadorRegistro",
                "operadorResolucao", "dataResolucao", "solucao");

        PassagemPosto passagem = entity.getPassagem();
        if (entity.getDataHora().isBefore(passagem.getDataEntrada())
                || (passagem.getDataSaida() != null && entity.getDataHora().isAfter(passagem.getDataSaida()))) {
            throw new RegraNegocioException("RN27: o defeito deve estar dentro da passagem (entre "
                    + passagem.getDataEntrada() + " e " + (passagem.getDataSaida() != null ? passagem.getDataSaida() : "agora") + ")");
        }

        return this.repository.save(entity);
    }

    public void deleteDefeito(Integer id) {
        this.repository.delete(getDefeito(id));
    }

    public List<Defeito> abertos() {
        return this.repository.findByDataResolucaoIsNullOrderByDataHoraAsc();
    }

    public List<Defeito> porPosto(Integer idPosto) {
        return this.repository.findByPassagem_Posto_IdOrderByDataHoraDesc(idPosto);
    }

    public List<Defeito> porMotor(Integer idMotor) {
        return this.repository.findByPassagem_Motor_IdOrderByDataHoraAsc(idMotor);
    }

    public List<Defeito> registradosPor(Integer idOperador) {
        return this.repository.findByOperadorRegistro_IdOrderByDataHoraDesc(idOperador);
    }

    public List<Defeito> sanadosPor(Integer idOperador) {
        return this.repository.findByOperadorResolucao_IdOrderByDataResolucaoDesc(idOperador);
    }

    public List<Defeito> porTurnoTrabalho(Integer idTurnoTrabalho) {
        return this.repository.findByPassagem_TurnoTrabalho_IdOrderByDataHoraAsc(idTurnoTrabalho);
    }

    private TurnoTrabalho turnoEmAndamento() {
        return this.turnoTrabalhoRepository.findFirstByFimIsNullOrderByInicioDesc()
                .orElseThrow(() -> new RegraNegocioException("Nenhum turno de trabalho em andamento"));
    }

    private Defeito getDefeito(Integer id) {
        return repository.findById(id)
                .orElseThrow( () -> new EntityNotFoundException("Defeito not found"));
    }
}
