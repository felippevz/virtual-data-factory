package dev.felippevaz.vdf_api.dto;

// Tela "Resumo geral". Taxas em %, tempos em minutos (null quando ainda não há dados).
public record ResumoGeralDTO(
        long totalMotores,
        long emProducao,
        long aprovados,
        long reprovados,
        long finalizados,
        Double taxaAprovacaoPct,
        Double tempoMedioLinhaMin,
        long totalDefeitos,
        long defeitosEmAberto,
        long defeitosEmAbertoNaLinha
) {
}
