package dev.felippevaz.vdf_api.services;

import dev.felippevaz.vdf_api.dto.DefeitoResumoDTO;
import dev.felippevaz.vdf_api.dto.PostoLinhaDTO;
import dev.felippevaz.vdf_api.dto.ResumoGeralDTO;
import dev.felippevaz.vdf_api.dto.ResumoPostoDTO;
import dev.felippevaz.vdf_api.dto.ResumoTurnoDTO;
import dev.felippevaz.vdf_api.models.Defeito;
import dev.felippevaz.vdf_api.models.Motor;
import dev.felippevaz.vdf_api.models.PassagemPosto;
import dev.felippevaz.vdf_api.models.PostoTrabalho;
import dev.felippevaz.vdf_api.models.StatusMotor;
import dev.felippevaz.vdf_api.models.TurnoTrabalho;
import dev.felippevaz.vdf_api.repositories.DefeitoRepository;
import dev.felippevaz.vdf_api.repositories.MotorRepository;
import dev.felippevaz.vdf_api.repositories.PassagemPostoRepository;
import dev.felippevaz.vdf_api.repositories.PostoTrabalhoRepository;
import dev.felippevaz.vdf_api.repositories.TurnoTrabalhoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

// Telas do site (seção 5 das regras de negócio): linha ao vivo, resumo geral e resumo do posto
@Service
public class PainelService {

    private final PostoTrabalhoRepository postoRepository;
    private final PassagemPostoRepository passagemRepository;
    private final MotorRepository motorRepository;
    private final DefeitoRepository defeitoRepository;
    private final TurnoTrabalhoRepository turnoTrabalhoRepository;

    public PainelService(PostoTrabalhoRepository postoRepository,
                         PassagemPostoRepository passagemRepository,
                         MotorRepository motorRepository,
                         DefeitoRepository defeitoRepository,
                         TurnoTrabalhoRepository turnoTrabalhoRepository) {
        this.postoRepository = postoRepository;
        this.passagemRepository = passagemRepository;
        this.motorRepository = motorRepository;
        this.defeitoRepository = defeitoRepository;
        this.turnoTrabalhoRepository = turnoTrabalhoRepository;
    }

    // Linha ao vivo: todos os postos na ordem da linha, livres ou com o motor que está neles agora
    public List<PostoLinhaDTO> linha() {
        LocalDateTime agora = LocalDateTime.now();

        Map<Integer, PassagemPosto> ocupados = this.passagemRepository.findByDataSaidaIsNullOrderByPostoOrdemAsc()
                .stream()
                .collect(Collectors.toMap(passagem -> passagem.getPosto().getId(), Function.identity(), (a, b) -> a));

        List<PostoLinhaDTO> linha = new ArrayList<>();
        for (PostoTrabalho posto : this.postoRepository.findAllByOrderByOrdemAsc()) {
            PassagemPosto passagem = ocupados.get(posto.getId());

            if (passagem == null) {
                linha.add(new PostoLinhaDTO(posto.getId(), posto.getOrdem(), posto.getNome(),
                        posto.getMaquinaTipo().getDescricao(), true,
                        null, null, null, null, null, null, null, 0, false));
                continue;
            }

            Motor motor = passagem.getMotor();
            long defeitosEmAberto = this.defeitoRepository.countByPassagem_Motor_IdAndDataResolucaoIsNull(motor.getId());

            linha.add(new PostoLinhaDTO(posto.getId(), posto.getOrdem(), posto.getNome(),
                    posto.getMaquinaTipo().getDescricao(), false,
                    passagem.getId(), motor.getId(), motor.getNumeroSerie(),
                    passagem.getOperador().getId(), passagem.getOperador().getNome(),
                    passagem.getDataEntrada(),
                    Duration.between(passagem.getDataEntrada(), agora).toMinutes(),
                    defeitosEmAberto, defeitosEmAberto > 0));
        }
        return linha;
    }

    // Resumo geral: motores por status, taxa de aprovação, tempo médio de linha e defeitos em aberto
    public ResumoGeralDTO resumoGeral() {
        List<Motor> motores = this.motorRepository.findAll();

        long emProducao = motores.stream().filter(m -> m.getStatus() == StatusMotor.EM_PRODUCAO).count();
        long aprovados = motores.stream().filter(m -> m.getStatus() == StatusMotor.APROVADO).count();
        long reprovados = motores.stream().filter(m -> m.getStatus() == StatusMotor.REPROVADO).count();
        long finalizados = aprovados + reprovados;

        OptionalDouble tempoMedio = motores.stream()
                .filter(m -> m.getDataSaida() != null)
                .mapToLong(m -> Duration.between(m.getDataEntrada(), m.getDataSaida()).toSeconds())
                .average();

        return new ResumoGeralDTO(
                motores.size(),
                emProducao,
                aprovados,
                reprovados,
                finalizados,
                finalizados == 0 ? null : arredondar(aprovados * 100.0 / finalizados),
                tempoMedio.isPresent() ? arredondar(tempoMedio.getAsDouble() / 60) : null,
                this.defeitoRepository.count(),
                this.defeitoRepository.countByDataResolucaoIsNull(),
                this.defeitoRepository.countByDataResolucaoIsNullAndPassagem_Motor_Status(StatusMotor.EM_PRODUCAO)
        );
    }

    // Resumo do posto: motores que passaram, defeitos (total, em aberto, por tipo), taxa de defeito e tempo médio
    public ResumoPostoDTO resumoPosto(Integer idPosto) {
        PostoTrabalho posto = this.postoRepository.findById(idPosto)
                .orElseThrow(() -> new EntityNotFoundException("PostoTrabalho not found"));

        List<PassagemPosto> passagens = this.passagemRepository.findByPosto_IdOrderByDataEntradaDesc(idPosto);
        List<Defeito> defeitos = this.defeitoRepository.findByPassagem_Posto_IdOrderByDataHoraDesc(idPosto);

        String motorAtual = passagens.stream()
                .filter(p -> p.getDataSaida() == null)
                .findFirst()
                .map(p -> p.getMotor().getNumeroSerie())
                .orElse(null);

        OptionalDouble tempoMedio = passagens.stream()
                .filter(p -> p.getDataSaida() != null)
                .mapToLong(p -> Duration.between(p.getDataEntrada(), p.getDataSaida()).toSeconds())
                .average();

        long motoresComDefeito = defeitos.stream()
                .map(d -> d.getPassagem().getMotor().getId())
                .distinct()
                .count();

        Map<String, Long> defeitosPorTipo = defeitos.stream()
                .collect(Collectors.groupingBy(d -> d.getTipoDefeito().getDescricao(),
                        LinkedHashMap::new, Collectors.counting()));

        return new ResumoPostoDTO(
                posto.getId(),
                posto.getOrdem(),
                posto.getNome(),
                posto.getMaquinaTipo().getDescricao(),
                motorAtual,
                passagens.size(),
                defeitos.size(),
                defeitos.stream().filter(d -> d.getDataResolucao() == null).count(),
                motoresComDefeito,
                passagens.isEmpty() ? null : arredondar(defeitos.size() * 100.0 / passagens.size()),
                tempoMedio.isPresent() ? arredondar(tempoMedio.getAsDouble() / 60) : null,
                defeitosPorTipo,
                defeitos.stream().map(DefeitoResumoDTO::de).toList()
        );
    }

    // Produção do turno em andamento: aprovados, retrabalhos, ritmo e previsão para o fim do turno
    public ResumoTurnoDTO resumoTurno() {
        TurnoTrabalho turnoTrabalho = this.turnoTrabalhoRepository.findFirstByFimIsNullOrderByInicioDesc()
                .orElseThrow(() -> new EntityNotFoundException("Nenhum turno de trabalho em andamento"));

        LocalDateTime agora = Beans.agora();
        LocalDateTime inicio = turnoTrabalho.getInicio();

        // Fim previsto: dia do turno + hora de fim (o turno da noite termina no dia seguinte)
        boolean viraODia = !turnoTrabalho.getTurno().getHoraFim().isAfter(turnoTrabalho.getTurno().getHoraInicio());
        LocalDateTime fimPrevisto = turnoTrabalho.getData().plusDays(viraODia ? 1 : 0)
                .atTime(turnoTrabalho.getTurno().getHoraFim());
        LocalDateTime ate = agora.isBefore(fimPrevisto) ? agora : fimPrevisto;

        List<Motor> finalizados = this.motorRepository.findByDataSaidaGreaterThanEqual(inicio);
        Set<Integer> tiveramDefeito = new HashSet<>(this.defeitoRepository.motoresComDefeitoFinalizadosDesde(inicio));

        long aprovados = finalizados.stream().filter(m -> m.getStatus() == StatusMotor.APROVADO).count();
        long reprovados = finalizados.stream().filter(m -> m.getStatus() == StatusMotor.REPROVADO).count();
        long aprovadosComRetrabalho = finalizados.stream()
                .filter(m -> m.getStatus() == StatusMotor.APROVADO && tiveramDefeito.contains(m.getId()))
                .count();

        long minutosDecorridos = Math.max(0, ChronoUnit.MINUTES.between(inicio, ate));
        long minutosRestantes = Math.max(0, ChronoUnit.MINUTES.between(agora, fimPrevisto));

        Double ritmo = null;
        Long previsao = null;
        if (minutosDecorridos > 0) {
            ritmo = aprovados * 60.0 / minutosDecorridos;
            previsao = aprovados + Math.round(ritmo * minutosRestantes / 60.0);
            ritmo = arredondar(ritmo);
        }

        // Aprovados por hora do turno (ex.: "14h" -> 120)
        Map<String, Long> porHora = new LinkedHashMap<>();
        for (LocalDateTime hora = inicio.truncatedTo(ChronoUnit.HOURS); hora.isBefore(fimPrevisto); hora = hora.plusHours(1)) {
            porHora.put(hora.getHour() + "h", 0L);
        }
        finalizados.stream()
                .filter(m -> m.getStatus() == StatusMotor.APROVADO && m.getDataSaida().isBefore(fimPrevisto))
                .forEach(m -> porHora.merge(m.getDataSaida().getHour() + "h", 1L, Long::sum));

        return new ResumoTurnoDTO(
                turnoTrabalho.getId(),
                turnoTrabalho.getTurno().getDescricao(),
                turnoTrabalho.getData(),
                inicio,
                fimPrevisto,
                minutosDecorridos,
                minutosRestantes,
                this.motorRepository.countByDataEntradaGreaterThanEqual(inicio),
                finalizados.size(),
                aprovados,
                reprovados,
                aprovados - aprovadosComRetrabalho,
                aprovadosComRetrabalho,
                this.defeitoRepository.countByDataResolucaoGreaterThanEqual(inicio),
                this.defeitoRepository.contarMotoresComDefeitoAberto(StatusMotor.EM_PRODUCAO),
                this.defeitoRepository.countByDataHoraGreaterThanEqual(inicio),
                ritmo,
                previsao,
                porHora
        );
    }

    private static Double arredondar(double valor) {
        return Math.round(valor * 100) / 100.0;
    }
}
