package dev.felippevaz.vdf_api.services;

// Erro de regra de negócio (as mensagens citam o código da regra, ex.: "RN03: ...")
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
