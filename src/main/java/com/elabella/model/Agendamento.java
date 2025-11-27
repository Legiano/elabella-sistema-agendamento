package com.elabella.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn; 
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat; // << IMPORTANTE

/**
 *
 * @author Legiano
 */
/**
 * Classe que representa a entidade Agendamento no banco de dados.
 *
 * Cada agendamento relaciona:
 * - um cliente
 * - um serviço
 * - uma data e horário específicos
 * - um status (Agendado, Cancelado ou Concluído)
 *
 * Essa entidade é essencial para controlar o fluxo de horários
 * e garantir que não haja conflitos entre agendamentos.
 */
@Entity
public class Agendamento {

    // ==============================================================
    // 🔹 IDENTIFICADOR ÚNICO (PRIMARY KEY)
    // ==============================================================
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ==============================================================
    // 🔹 RELACIONAMENTO COM CLIENTE (Muitos agendamentos → 1 cliente)
    // ==============================================================
    @ManyToOne
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    // ==============================================================
    // 🔹 RELACIONAMENTO COM SERVIÇO (Muitos agendamentos → 1 serviço)
    // ==============================================================
    @ManyToOne
    @JoinColumn(name = "servico_id", nullable = false)
    private Servico servico;

    // ==============================================================
    // 🔹 DATA E HORA DO AGENDAMENTO
    // ==============================================================

    /**
     * Usamos o padrão "yyyy-MM-dd'T'HH:mm" pois esse é o formato
     * utilizado pelos campos <input type="datetime-local"> no HTML.
     *
     * O @NotNull garante que o usuário deve informar o horário.
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @NotNull(message = "Data e hora são obrigatórias")
    private LocalDateTime dataHora;

    // ==============================================================
    // 🔹 PROFISSIONAL (ex.: Manicure, Pedicure, Spa)
    // ==============================================================
    private String profissional;

    // ==============================================================
    // 🔹 STATUS DO AGENDAMENTO
    // ==============================================================
    /**
     * Utilizamos EnumType.STRING para salvar o texto do enum no banco,
     * garantindo legibilidade e evitando problemas se a ordem do enum mudar.
     *
     * Valor padrão: AGENDADO
     */
    @Enumerated(EnumType.STRING)
    private Status status = Status.AGENDADO;

    // ==============================================================
    // 🔹 CAMPO OPCIONAL PARA OBSERVAÇÕES DO CLIENTE OU ADMIN
    // ==============================================================
    private String observacoes;

    // ==============================================================
    // 🔹 ENUM INTERNO REPRESENTANDO OS POSSÍVEIS STATUS
    // ==============================================================
    /**
     * Define os estados possíveis de um agendamento.
     * É usado para:
     * - controle de cancelamentos
     * - marcação de serviços concluídos
     * - exibição de status no painel administrativo
     */
    public enum Status {
        AGENDADO,
        CANCELADO,
        CONCLUIDO
    }

    // ==============================================================
    // 🔹 CONSTRUTOR PADRÃO (necessário para o Hibernate)
    // ==============================================================
    public Agendamento() {}

    // ==============================================================
    // 🔹 GETTERS E SETTERS (acessores dos atributos)
    // ==============================================================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public Servico getServico() { return servico; }
    public void setServico(Servico servico) { this.servico = servico; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }

    public String getProfissional() { return profissional; }
    public void setProfissional(String profissional) { this.profissional = profissional; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
}
