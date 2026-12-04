package dev.felippevaz.vdf_api.services;

import dev.felippevaz.vdf_api.models.FuncaoOperador;
import dev.felippevaz.vdf_api.models.Motor;
import dev.felippevaz.vdf_api.models.Operador;
import dev.felippevaz.vdf_api.models.PassagemPosto;
import dev.felippevaz.vdf_api.models.PostoTrabalho;
import dev.felippevaz.vdf_api.models.StatusMotor;
import dev.felippevaz.vdf_api.models.TurnoTrabalho;
import dev.felippevaz.vdf_api.repositories.DefeitoRepository;
import dev.felippevaz.vdf_api.repositories.MotorRepository;
import dev.felippevaz.vdf_api.repositories.OperadorRepository;
import dev.felippevaz.vdf_api.repositories.PassagemPostoRepository;
import dev.felippevaz.vdf_api.repositories.PostoTrabalhoRepository;
import dev.felippevaz.vdf_api.repositories.TurnoTrabalhoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PassagemPostoService {

    private final PassagemPostoRepository repository;
    private final MotorRepository motorRepository;
    private final PostoTrabalhoRepository postoRepository;
    private final OperadorRepository operadorRepository;
    private final TurnoTrabalhoRepository turnoTrabalhoRepository;
    private final DefeitoRepository defeitoRepository;

    public PassagemPostoService(PassagemPostoRepository repository,
                                MotorRepository motorRepository,
                                PostoTrabalhoRepository postoRepository,
                                OperadorRepository operadorRepository,
                                TurnoTrabalhoRepository turnoTrabalhoRepository,
                                DefeitoRepository defeitoRepository) {
        this.repository = repository;
        this.motorRepository = motorRepository;
        this.postoRepository = postoRepository;
        this.operadorRepository = operadorRepository;
        this.turnoTrabalhoRepository = turnoTrabalhoRepository;
        this.defeitoRepository = defeitoRepository;
    }

    public List<PassagemPosto> findAll() {
        return this.repository.findAll();
    }

    // Entrada de um motor em um posto (passos 1 e 4 do fluxo da linha)
    @Transactional
    public PassagemPosto createPassagemPosto(PassagemPosto entity) {
        entity.setId(null);
        entity.setDataSaida(null);
        if (entity.getDataEntrada() == null) {
            entity.setDataEntrada(Beans.agora());
        }

        Motor motor = Beans.buscar(motorRepository,
                entity.getMotor() == null ? null : entity.getMotor().getId(), "o motor");
        PostoTrabalho posto = Beans.buscar(postoRepository,
                entity.getPosto() == null ? null : entity.getPosto().getId(), "o posto");
        Operador operador = Beans.buscar(operadorRepository,
                entity.getOperador() == null ? null : entity.getOperador().getId(), "o operador");

        // RN14: motor finalizado não recebe novas passagens
        if (motor.getStatus() != StatusMotor.EM_PRODUCAO) {
            throw new RegraNegocioException("RN14: o motor " + motor.getNumeroSerie()
                    + " já foi finalizado (" + motor.getStatus() + ")");
        }

        // RN07: o motor passa pelos postos na ordem da linha, sem pular nenhum
        Optional<PassagemPosto> anterior = this.repository.findFirstByMotor_IdOrderByPostoOrdemDesc(motor.getId());
        PostoTrabalho proximo = proximoPosto(anterior);
        if (!proximo.getId().equals(posto.getId())) {
            throw new RegraNegocioException("RN07: o próximo posto do motor " + motor.getNumeroSerie()
                    + " é " + proximo.getNome() + " (id " + proximo.getId() + ", ordem " + proximo.getOrdem() + ")");
        }

        // RN03: um motor por posto
        if (this.repository.existsByPosto_IdAndDataSaidaIsNull(posto.getId())) {
            throw new RegraNegocioException("RN03: o posto " + posto.getNome()
                    + " está ocupado; o motor espera no posto anterior até ele liberar (RN04)");
        }

        // RN18: a passagem pertence ao turno de trabalho em andamento
        TurnoTrabalho turnoAtual = turnoEmAndamento();
        if (entity.getTurnoTrabalho() != null && entity.getTurnoTrabalho().getId() != null
                && !entity.getTurnoTrabalho().getId().equals(turnoAtual.getId())) {
            throw new RegraNegocioException("RN18: a passagem deve ser do turno de trabalho em andamento (id "
                    + turnoAtual.getId() + ")");
        }
        if (entity.getDataEntrada().isBefore(turnoAtual.getInicio())) {
            throw new RegraNegocioException("RN18: a entrada não pode ser antes do início do turno em andamento ("
                    + turnoAtual.getInicio() + ")");
        }

        // RN20, RN23, RN24
        validarOperador(operador, turnoAtual);

        if (anterior.isPresent()) {
            // RN09: a saída do posto anterior coincide com a entrada neste posto
            PassagemPosto passagemAnterior = anterior.get();
            LocalDateTime limite = passagemAnterior.getDataSaida() != null
                    ? passagemAnterior.getDataSaida()
                    : passagemAnterior.getDataEntrada();

            if (entity.getDataEntrada().isBefore(limite)) {
                throw new RegraNegocioException("RN09: a entrada neste posto não pode ser antes de " + limite);
            }
            if (passagemAnterior.getDataSaida() == null) {
                passagemAnterior.setDataSaida(entity.getDataEntrada());
                this.repository.save(passagemAnterior);
            }
        } else {
            // RN06: a data de entrada do motor é a entrada no primeiro posto
            motor.setDataEntrada(entity.getDataEntrada());
            this.motorRepository.save(motor);
        }

        entity.setMotor(motor);
        entity.setPosto(posto);
        entity.setOperador(operador);
        entity.setTurnoTrabalho(turnoAtual);

        return this.repository.save(entity);
    }

    // Saída do último posto: finaliza o motor (passo 5 do fluxo da linha)
    @Transactional
    public PassagemPosto registrarSaida(Integer id, LocalDateTime dataSaida) {
        PassagemPosto passagem = getPassagemPosto(id);

        if (passagem.getDataSaida() != null) {
            throw new RegraNegocioException("Esta passagem já tem saída registrada");
        }

        PostoTrabalho ultimo = this.postoRepository.findFirstByOrderByOrdemDesc()
                .orElseThrow(() -> new RegraNegocioException("A linha não tem postos cadastrados"));
        if (!passagem.getPosto().getId().equals(ultimo.getId())) {
            throw new RegraNegocioException("RN09: nos postos intermediários a saída é registrada quando o motor "
                    + "entra no próximo posto (POST /passagens)");
        }

        LocalDateTime saida = dataSaida != null ? dataSaida : Beans.agora();
        if (saida.isBefore(passagem.getDataEntrada())) {
            throw new RegraNegocioException("A saída não pode ser antes da entrada (" + passagem.getDataEntrada() + ")");
        }

        passagem.setDataSaida(saida);
        this.repository.save(passagem);

        // RN11 / RN12 / RN33: APROVADO só se todos os defeitos foram sanados até a saída
        Motor motor = passagem.getMotor();
        boolean temDefeitoAberto = this.defeitoRepository.existeDefeitoAbertoNaSaida(motor.getId(), saida);
        motor.setDataSaida(saida);
        motor.setStatus(temDefeitoAberto ? StatusMotor.REPROVADO : StatusMotor.APROVADO);
        this.motorRepository.save(motor);

        return passagem;
    }

    public PassagemPosto readPassagemPosto(Integer id) {
        return getPassagemPosto(id);
    }

    // PUT: permite trocar o operador e corrigir a entrada. Motor, posto e turno não mudam.
    // Se vier dataSaida numa passagem aberta, segue a mesma regra de POST /passagens/{id}/saida.
    @Transactional
    public PassagemPosto updatePassagemPosto(Integer id, PassagemPosto updated) {

        PassagemPosto entity = getPassagemPosto(id);
        boolean registrandoSaida = entity.getDataSaida() == null && updated.getDataSaida() != null;

        Beans.copiarNaoNulos(updated, entity, "motor", "posto", "turnoTrabalho", "operador", "dataSaida");

        if (updated.getOperador() != null && updated.getOperador().getId() != null) {
            Operador operador = Beans.buscar(operadorRepository, updated.getOperador().getId(), "o operador");
            validarOperador(operador, entity.getTurnoTrabalho());
            entity.setOperador(operador);
        }

        this.repository.save(entity);

        if (registrandoSaida) {
            return registrarSaida(id, updated.getDataSaida());
        }
        return entity;
    }

    public void deletePassagemPosto(Integer id) {
        this.repository.delete(getPassagemPosto(id));
    }

    public List<PassagemPosto> atuais() {
        return this.repository.findByDataSaidaIsNullOrderByPostoOrdemAsc();
    }

    public List<PassagemPosto> porPosto(Integer idPosto) {
        return this.repository.findByPosto_IdOrderByDataEntradaDesc(idPosto);
    }

    public List<PassagemPosto> porMotor(Integer idMotor) {
        return this.repository.findByMotor_IdOrderByPostoOrdemAsc(idMotor);
    }

    public List<PassagemPosto> porOperador(Integer idOperador) {
        return this.repository.findByOperador_IdOrderByDataEntradaDesc(idOperador);
    }

    public List<PassagemPosto> porTurnoTrabalho(Integer idTurnoTrabalho) {
        return this.repository.findByTurnoTrabalho_IdOrderByDataEntradaAsc(idTurnoTrabalho);
    }

    // Primeiro posto da linha (motor novo) ou o posto seguinte ao último em que o motor esteve
    private PostoTrabalho proximoPosto(Optional<PassagemPosto> anterior) {
        if (anterior.isEmpty()) {
            return this.postoRepository.findFirstByOrderByOrdemAsc()
                    .orElseThrow(() -> new RegraNegocioException("A linha não tem postos cadastrados"));
        }

        PassagemPosto passagem = anterior.get();
        return this.postoRepository.findFirstByOrdemGreaterThanOrderByOrdemAsc(passagem.getPosto().getOrdem())
                .orElseThrow(() -> new RegraNegocioException("RN07: o motor já está no último posto; registre a saída em "
                        + "POST /passagens/" + passagem.getId() + "/saida"));
    }

    // RN23: só OPERADOR é responsável por passagem; RN24: precisa estar ativo; RN20: precisa ser do turno
    private void validarOperador(Operador operador, TurnoTrabalho turnoTrabalho) {
        if (!Boolean.TRUE.equals(operador.getAtivo())) {
            throw new RegraNegocioException("RN24: o operador " + operador.getNome() + " está inativo");
        }
        if (operador.getFuncao() != FuncaoOperador.OPERADOR) {
            throw new RegraNegocioException("RN23: só operadores com função OPERADOR podem ser responsáveis por uma passagem ("
                    + operador.getNome() + " é " + operador.getFuncao() + ")");
        }
        if (!operador.getTurno().getId().equals(turnoTrabalho.getTurno().getId())) {
            throw new RegraNegocioException("RN20: o operador " + operador.getNome() + " é do turno "
                    + operador.getTurno().getDescricao() + " e o turno de trabalho é "
                    + turnoTrabalho.getTurno().getDescricao());
        }
    }

    private TurnoTrabalho turnoEmAndamento() {
        return this.turnoTrabalhoRepository.findFirstByFimIsNullOrderByInicioDesc()
                .orElseThrow(() -> new RegraNegocioException("RN18: nenhum turno de trabalho em andamento"));
    }

    private PassagemPosto getPassagemPosto(Integer id) {
        return repository.findById(id)
                .orElseThrow( () -> new EntityNotFoundException("PassagemPosto not found"));
    }
}
