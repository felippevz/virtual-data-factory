package dev.felippevaz.vdf_api.dto;

import java.util.List;
import java.util.Map;

// Tela "Resumo do posto". Taxas em %, tempos em minutos (null quando ainda não há dados).
public record ResumoPostoDTO(
        Integer idPosto,
        Integer ordem,
        String posto,
        String maquinaTipo,
        String motorAtual,
        long motoresPassaram,
        long totalDefeitos,
        long defeitosEmAberto,
        long motoresComDefeito,
        Double taxaDefeitoPct,
        Double tempoMedioNoPostoMin,
        Map<String, Long> defeitosPorTipo,
        List<DefeitoResumoDTO> defeitos
) {
}
