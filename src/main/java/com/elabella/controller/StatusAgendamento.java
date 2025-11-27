/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.elabella.controller;

/**
 *
 * @author Legiano
 */
/**
 * Enum responsável por representar os possíveis estados (status)
 * de um agendamento no sistema.
 *
 * Esse tipo de estrutura é muito útil para evitar o uso de
 * strings soltas no código, garantindo consistência, segurança,
 * clareza e facilidade de manutenção.
 *
 * Exemplos de uso no sistema:
 * - Ao criar um agendamento: status inicia como AGENDADO
 * - Ao concluir um atendimento: muda para CONCLUIDO
 * - Ao cancelar (pelo cliente ou admin): muda para CANCELADO
 */
public enum StatusAgendamento {

    // --------------------------------------------------------------
    // 🔹 Cada constante representa um estado possível do agendamento
    // --------------------------------------------------------------

    AGENDADO("Agendado"),        // Cadastro inicial do agendamento
    CONCLUIDO("Concluído"),      // Serviço já foi realizado
    CANCELADO("Cancelado");      // Cancelamento pelo cliente ou admin

    // --------------------------------------------------------------
    // 🔹 Atributo interno para armazenar a descrição amigável
    // --------------------------------------------------------------
    private final String descricao;

    /**
     * Construtor interno do Enum.
     * Ele recebe a descrição de cada status e armazena no atributo 'descricao'.
     *
     * @param descricao texto que será exibido nas telas
     */
    StatusAgendamento(String descricao) {
        this.descricao = descricao;
    }

    /**
     * Retorna a descrição amigável que será exibida para o usuário.
     *
     * @return descrição como texto
     */
    public String getDescricao() {
        return descricao;
    }
}
