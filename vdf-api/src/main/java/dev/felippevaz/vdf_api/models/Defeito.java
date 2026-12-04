package dev.felippevaz.vdf_api.models;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "defeito")
public class Defeito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_defeito")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_passagem")
    private PassagemPosto passagem;

    @ManyToOne
    @JoinColumn(name = "id_tipo_defeito")
    private TipoDefeito tipoDefeito;

    @ManyToOne
    @JoinColumn(name = "id_operador_registro")
    private Operador operadorRegistro;

    @Column(name = "data_hora")
    private LocalDateTime dataHora;

    @Column(name = "observacao")
    private String observacao;

    @ManyToOne
    @JoinColumn(name = "id_operador_resolucao")
    private Operador operadorResolucao;

    @Column(name = "data_resolucao")
    private LocalDateTime dataResolucao;

    @Column(name = "solucao")
    private String solucao;

    public Integer getId() {
        return this.id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public PassagemPosto getPassagem() {
        return this.passagem;
    }

    public void setPassagem(PassagemPosto passagem) {
        this.passagem = passagem;
    }

    public TipoDefeito getTipoDefeito() {
        return this.tipoDefeito;
    }

    public void setTipoDefeito(TipoDefeito tipoDefeito) {
        this.tipoDefeito = tipoDefeito;
    }

    public Operador getOperadorRegistro() {
        return this.operadorRegistro;
    }

    public void setOperadorRegistro(Operador operadorRegistro) {
        this.operadorRegistro = operadorRegistro;
    }

    public LocalDateTime getDataHora() {
        return this.dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public String getObservacao() {
        return this.observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public Operador getOperadorResolucao() {
        return this.operadorResolucao;
    }

    public void setOperadorResolucao(Operador operadorResolucao) {
        this.operadorResolucao = operadorResolucao;
    }

    public LocalDateTime getDataResolucao() {
        return this.dataResolucao;
    }

    public void setDataResolucao(LocalDateTime dataResolucao) {
        this.dataResolucao = dataResolucao;
    }

    public String getSolucao() {
        return this.solucao;
    }

    public void setSolucao(String solucao) {
        this.solucao = solucao;
    }
}
