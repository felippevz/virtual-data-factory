package dev.felippevaz.vdf_api.models;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "registro_producao")
public class RegistroProducao {

    @Id
    @Column(name = "id_registro")
    private Integer id;

    @Column(name = "data_hora")
    private LocalDateTime dataHora;

    @ManyToOne
    @JoinColumn(name = "id_posto")
    private PostoTrabalho posto;

    @ManyToOne
    @JoinColumn(name = "id_turno")
    private Turno turno;

    @ManyToOne
    @JoinColumn(name = "id_status")
    private StatusProducao status;

    @Column(name = "temperatura_c")
    private BigDecimal temperaturaC;

    @Column(name = "vibracao_mm_s")
    private BigDecimal vibracaoMmS;

    @Column(name = "consumo_kwh")
    private BigDecimal consumoKwh;

    @Column(name = "quantidade_produzida")
    private Integer quantidadeProduzida;

    @Column(name = "produtos_defeituosos")
    private Integer produtosDefeituosos;

    @Column(name = "velocidade_rpm")
    private Integer velocidadeRpm;

    @Column(name = "eficiencia_pct")
    private BigDecimal eficienciaPct;

    @Column(name = "qualidade_pct")
    private BigDecimal qualidadePct;

    public Integer getId() {
        return this.id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDateTime getDataHora() {
        return this.dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public PostoTrabalho getPosto() {
        return this.posto;
    }

    public void setPosto(PostoTrabalho posto) {
        this.posto = posto;
    }

    public Turno getTurno() {
        return this.turno;
    }

    public void setTurno(Turno turno) {
        this.turno = turno;
    }

    public StatusProducao getStatus() {
        return this.status;
    }

    public void setStatus(StatusProducao status) {
        this.status = status;
    }

    public BigDecimal getTemperaturaC() {
        return this.temperaturaC;
    }

    public void setTemperaturaC(BigDecimal temperaturaC) {
        this.temperaturaC = temperaturaC;
    }

    public BigDecimal getVibracaoMmS() {
        return this.vibracaoMmS;
    }

    public void setVibracaoMmS(BigDecimal vibracaoMmS) {
        this.vibracaoMmS = vibracaoMmS;
    }

    public BigDecimal getConsumoKwh() {
        return this.consumoKwh;
    }

    public void setConsumoKwh(BigDecimal consumoKwh) {
        this.consumoKwh = consumoKwh;
    }

    public Integer getQuantidadeProduzida() {
        return this.quantidadeProduzida;
    }

    public void setQuantidadeProduzida(Integer quantidadeProduzida) {
        this.quantidadeProduzida = quantidadeProduzida;
    }

    public Integer getProdutosDefeituosos() {
        return this.produtosDefeituosos;
    }

    public void setProdutosDefeituosos(Integer produtosDefeituosos) {
        this.produtosDefeituosos = produtosDefeituosos;
    }

    public Integer getVelocidadeRpm() {
        return this.velocidadeRpm;
    }

    public void setVelocidadeRpm(Integer velocidadeRpm) {
        this.velocidadeRpm = velocidadeRpm;
    }

    public BigDecimal getEficienciaPct() {
        return this.eficienciaPct;
    }

    public void setEficienciaPct(BigDecimal eficienciaPct) {
        this.eficienciaPct = eficienciaPct;
    }

    public BigDecimal getQualidadePct() {
        return this.qualidadePct;
    }

    public void setQualidadePct(BigDecimal qualidadePct) {
        this.qualidadePct = qualidadePct;
    }
}
