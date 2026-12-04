package dev.felippevaz.vdf_api.models;

import jakarta.persistence.*;

import java.time.LocalTime;

@Entity
@Table(name = "turno")
public class Turno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_turno")
    private Integer id;

    @Column(name = "descricao")
    private String descricao;

    @Column(name = "hora_inicio")
    private LocalTime horaInicio;

    @Column(name = "hora_fim")
    private LocalTime horaFim;

    public Integer getId() {
        return this.id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getDescricao() {
        return this.descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public LocalTime getHoraInicio() {
        return this.horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalTime getHoraFim() {
        return this.horaFim;
    }

    public void setHoraFim(LocalTime horaFim) {
        this.horaFim = horaFim;
    }

    // true se o horário cai dentro do turno (o turno da noite atravessa a meia-noite)
    public boolean contem(LocalTime hora) {
        if (this.horaInicio.isBefore(this.horaFim)) {
            return !hora.isBefore(this.horaInicio) && hora.isBefore(this.horaFim);
        }
        return !hora.isBefore(this.horaInicio) || hora.isBefore(this.horaFim);
    }
}
