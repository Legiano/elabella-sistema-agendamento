package com.elabella.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 *
 * @author Legiano
 */
@Entity
public class Servico {

    // ==============================================================
    // 🔹 ENUM PARA OS TIPOS DE SERVIÇO POSSÍVEIS
    // ==============================================================

    /**
     * Enum responsável por representar os tipos de serviços oferecidos
     * pelo salão. Cada tipo contém:
     * - um código (nome do enum)
     * - uma descrição amigável a ser exibida na interface
     *
     * Esse enum é utilizado para:
     * - preencher automaticamente o nome do serviço
     * - definir preço e duração no ServicoController
     * - evitar valores inválidos e manter padronização
     */
    public enum TipoServico {

        PE("Pé"),
        MAO("Mão"),
        PE_MAO("Pé e Mão"),
        ALONGAMENTO_F1("Alongamento"),
        SPA_PES("Spa dos Pés");

        private String descricao;

        TipoServico(String descricao) {
            this.descricao = descricao;
        }

        public String getDescricao() {
            return descricao;
        }
    }

    // ==============================================================
    // 🔹 IDENTIFICADOR ÚNICO DO SERVIÇO (PRIMARY KEY)
    // ==============================================================
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ==============================================================
    // 🔹 NOME DO SERVIÇO
    // ==============================================================

    /**
     * O nome é obrigatório e normalmente é preenchido
     * automaticamente com base no TipoServico.
     * Exemplo: TipoServico.PE → "Pé"
     */
    @Column(nullable = false)
    private String nome;

    // ==============================================================
    // 🔹 TIPO DO SERVIÇO (ENUM)
    // ==============================================================

    /**
     * Guardamos o tipo em formato STRING no banco (EnumType.STRING),
     * o que facilita leitura, manutenção e evita problemas caso a ordem
     * dos enums seja alterada.
     */
    @Enumerated(EnumType.STRING)
    private TipoServico tipo;

    // ==============================================================
    // 🔹 PROFISSIONAL RESPONSÁVEL
    // ==============================================================

    /**
     * Indica qual profissional executa esse serviço.
     * Esse valor é opcional e pode ser usado para filtrar agendamentos.
     */
    private String profissional;

    // ==============================================================
    // 🔹 DURAÇÃO TOTAL DO SERVIÇO (em minutos)
    // ==============================================================

    /**
     * A duração é definida automaticamente no controller
     * conforme o tipo de serviço.
     * Exemplos:
     *  - Pé → 40 minutos
     *  - Mão → 30 minutos
     *  - Pé e Mão → 60 minutos
     */
    private Integer duracaoMinutos;

    // ==============================================================
    // 🔹 PREÇO DO SERVIÇO
    // ==============================================================

    /**
     * O preço é armazenado como BigDecimal para evitar problemas
     * de precisão comuns com tipos double.
     *
     * Também é preenchido automaticamente conforme o tipo.
     */
    private BigDecimal preco;

    // ==============================================================
    // 🔹 CONSTRUTOR PADRÃO (necessário pelo JPA/Hibernate)
    // ==============================================================
    public Servico() {}

    // ==============================================================
    // 🔹 GETTERS E SETTERS
    // ==============================================================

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

    // ==============================================================
    // 🔹 MÉTODO AUXILIAR SOMENTE PARA DEBUG / LOGS
    // ==============================================================

    @Override
    public String toString() {
        return "Servico{" +
               "id=" + id +
               ", nome='" + nome + '\'' +
               ", tipo=" + tipo +
               '}';
    }
}

