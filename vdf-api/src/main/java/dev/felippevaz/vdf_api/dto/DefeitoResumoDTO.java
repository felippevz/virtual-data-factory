package dev.felippevaz.vdf_api.dto;

import dev.felippevaz.vdf_api.models.Defeito;

import java.time.LocalDateTime;

// Linha da lista de defeitos do posto: motor, tipo, quem registrou, quem sanou e a solução
public record DefeitoResumoDTO(
        Integer id,
        Integer idMotor,
        String numeroSerie,
        String tipo,
        LocalDateTime dataHora,
        String observacao,
        String registradoPor,
        String sanadoPor,
        LocalDateTime dataResolucao,
        String solucao,
        boolean emAberto
) {

    public static DefeitoResumoDTO de(Defeito defeito) {
        return new DefeitoResumoDTO(
                defeito.getId(),
                defeito.getPassagem().getMotor().getId(),
                defeito.getPassagem().getMotor().getNumeroSerie(),
                defeito.getTipoDefeito().getDescricao(),
                defeito.getDataHora(),
                defeito.getObservacao(),
                defeito.getOperadorRegistro().getNome(),
                defeito.getOperadorResolucao() != null ? defeito.getOperadorResolucao().getNome() : null,
                defeito.getDataResolucao(),
                defeito.getSolucao(),
                defeito.getDataResolucao() == null
        );
    }
}
