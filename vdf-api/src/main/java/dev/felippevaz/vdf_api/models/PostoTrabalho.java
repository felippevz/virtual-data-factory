package dev.felippevaz.vdf_api.models;

import jakarta.persistence.*;

@Entity
@Table(name = "posto_trabalho")
public class PostoTrabalho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_posto")
    private Integer id;

    @Column(name = "nome")
    private String nome;

    @Column(name = "ordem")
    private Integer ordem;

    @ManyToOne
    @JoinColumn(name = "id_maquina_tipo")
    private MaquinaTipo maquinaTipo;

    public Integer getId() {
        return this.id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNome() {
        return this.nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Integer getOrdem() {
        return this.ordem;
    }

    public void setOrdem(Integer ordem) {
        this.ordem = ordem;
    }

    public MaquinaTipo getMaquinaTipo() {
        return this.maquinaTipo;
    }

    public void setMaquinaTipo(MaquinaTipo maquinaTipo) {
        this.maquinaTipo = maquinaTipo;
    }
}
