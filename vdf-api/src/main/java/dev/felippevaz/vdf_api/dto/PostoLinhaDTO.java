package dev.felippevaz.vdf_api.dto;

import java.time.LocalDateTime;

// Um posto na tela "Linha ao vivo". Posto livre: livre = true e os dados do motor nulos.
public record PostoLinhaDTO(
        Integer idPosto,
        Integer ordem,
        String posto,
        String maquinaTipo,
        boolean livre,
        Integer idPassagem,
        Integer idMotor,
        String numeroSerie,
        Integer idOperador,
        String operador,
        LocalDateTime dataEntrada,
        Long minutosNoPosto,
        long defeitosEmAberto,
        boolean temDefeitoEmAberto
) {
}
