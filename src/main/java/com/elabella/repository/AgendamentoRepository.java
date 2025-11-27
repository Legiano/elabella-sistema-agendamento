/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.elabella.repository;

import com.elabella.model.Agendamento;
import com.elabella.model.Cliente;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Legiano
 */
/**
 * Repositório responsável por acessar os dados da entidade Agendamento.
 *
 * Herda de JpaRepository, o que fornece: - CRUD completo (salvar, buscar,
 * deletar, atualizar) - paginação - ordenação
 *
 * Além disso, aqui definimos consultas personalizadas utilizadas no controle de
 * horários e na rotina de agendamentos.
 */
@Repository
public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    long countByServicoId(Long servicoId);

    // ==============================================================
    // LISTAGENS PADRÃO
    // ==============================================================
    /**
     * Retorna todos os agendamentos do sistema, ordenados pela data e hora.
     *
     * Usado na área administrativa, permitindo visualizar a agenda completa de
     * forma cronológica.
     *
     * @return
     */
    List<Agendamento> findAllByOrderByDataHoraAsc();

    /**
     * Busca todos os agendamentos de um cliente específico.
     *
     * Usado na área pública, para que o cliente veja seus próprios
     * agendamentos.
     *
     * @param cliente
     * @return
     */
    List<Agendamento> findByCliente(Cliente cliente);

    /**
     * Lista os agendamentos de um cliente, ordenando do mais recente para o
     * mais antigo.
     *
     * Útil para melhorar a visualização do histórico do cliente.
     *
     * @param cliente
     * @return
     */
    List<Agendamento> findByClienteOrderByDataHoraDesc(Cliente cliente);

    // ==============================================================
    // CONSULTA DE CONFLITOS DE HORÁRIO
    // ==============================================================
    /**
     * Verifica conflitos de horário entre agendamentos para um mesmo
     * profissional.
     *
     * Regra de conflito (no banco): - Mesmo profissional - Agendamentos não
     * CANCELADOS - Intervalo de horário existente intercepta o intervalo do
     * novo
     *
     * Implementação em SQL nativo (MySQL) usando DATE_ADD.
     *
     * @param inicio
     * @param fim
     * @param id
     * @param profissional
     * @return
     */
    @Query(value = """
        SELECT a.*
        FROM agendamento a
        JOIN servico s ON a.servico_id = s.id
        WHERE a.id <> :id
          AND a.profissional = :profissional
          AND a.status <> 'CANCELADO'
          AND a.data_hora < :fim
          AND DATE_ADD(a.data_hora, INTERVAL s.duracao_minutos MINUTE) > :inicio
        """,
            nativeQuery = true)
    List<Agendamento> findConflitos(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim,
            @Param("id") Long id,
            @Param("profissional") String profissional
    );
}
