package dev.felippevaz.vdf_api.models;

import jakarta.persistence.*;

@Entity
@Table(name = "maquina_tipo")
public class MaquinaTipo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_maquina_tipo")
    private Integer id;

    @Column(name = "descricao")
    private String descricao;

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
}
