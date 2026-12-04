package dev.felippevaz.vdf_api.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

// Produção do turno de trabalho em andamento (base para a meta do turno no site).
// Retrabalho = defeito sanado; em retrabalho = motor na linha com defeito em aberto.
public record ResumoTurnoDTO(
        Integer idTurnoTrabalho,
        String turno,
        LocalDate data,
        LocalDateTime inicio,
        LocalDateTime fimPrevisto,
        long minutosDecorridos,
        long minutosRestantes,
        long entradas,
        long produzidos,
        long aprovados,
        long reprovados,
        long aprovadosDePrimeira,
        long aprovadosComRetrabalho,
        long retrabalhos,
        long emRetrabalho,
        long defeitosRegistrados,
        Double ritmoPorHora,
        Long previsaoAprovadosFimTurno,
        Map<String, Long> aprovadosPorHora
) {
}
