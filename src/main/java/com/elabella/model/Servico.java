package com.elabella.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 *
 * @author Legiano
 */

@Entity
public class Servico {

    public enum TipoServico {
        PE("Pé"), 
        MAO("Mão"), 
        PE_MAO("Pé e Mão"), 
        ALONGAMENTO_F1("Alongamento F1"), 
        SPA_PES("Spa dos Pés");
        
        private String descricao;
        TipoServico(String descricao) { this.descricao = descricao; }
        public String getDescricao() { return descricao; }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Enumerated(EnumType.STRING)
    private TipoServico tipo;

    private String profissional;
    private Integer duracaoMinutos;
    private BigDecimal preco;

    public Servico() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public TipoServico getTipo() { return tipo; }
    public void setTipo(TipoServico tipo) { this.tipo = tipo; }

    public String getProfissional() { return profissional; }
    public void setProfissional(String profissional) { this.profissional = profissional; }

    public Integer getDuracaoMinutos() { return duracaoMinutos; }
    public void setDuracaoMinutos(Integer duracaoMinutos) { this.duracaoMinutos = duracaoMinutos; }

    public BigDecimal getPreco() { return preco; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }

    @Override
    public String toString() {
        return "Servico{" +
               "id=" + id +
               ", nome='" + nome + '\'' +
               ", tipo=" + tipo +
               '}';
    }
}
