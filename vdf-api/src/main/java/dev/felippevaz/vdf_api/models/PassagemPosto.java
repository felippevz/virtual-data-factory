package dev.felippevaz.vdf_api.models;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "passagem_posto")
public class PassagemPosto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_passagem")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_motor")
    private Motor motor;

    @ManyToOne
    @JoinColumn(name = "id_posto")
    private PostoTrabalho posto;

    @ManyToOne
    @JoinColumn(name = "id_operador")
    private Operador operador;

    @ManyToOne
    @JoinColumn(name = "id_turno_trabalho")
    private TurnoTrabalho turnoTrabalho;

    @Column(name = "data_entrada")
    private LocalDateTime dataEntrada;

    @Column(name = "data_saida")
    private LocalDateTime dataSaida;

    public Integer getId() {
        return this.id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Motor getMotor() {
        return this.motor;
    }

    public void setMotor(Motor motor) {
        this.motor = motor;
    }

    public PostoTrabalho getPosto() {
        return this.posto;
    }

    public void setPosto(PostoTrabalho posto) {
        this.posto = posto;
    }

    public Operador getOperador() {
        return this.operador;
    }

    public void setOperador(Operador operador) {
        this.operador = operador;
    }

    public TurnoTrabalho getTurnoTrabalho() {
        return this.turnoTrabalho;
    }

    public void setTurnoTrabalho(TurnoTrabalho turnoTrabalho) {
        this.turnoTrabalho = turnoTrabalho;
    }

    public LocalDateTime getDataEntrada() {
        return this.dataEntrada;
    }

    public void setDataEntrada(LocalDateTime dataEntrada) {
        this.dataEntrada = dataEntrada;
    }

    public LocalDateTime getDataSaida() {
        return this.dataSaida;
    }

    public void setDataSaida(LocalDateTime dataSaida) {
        this.dataSaida = dataSaida;
    }
}
