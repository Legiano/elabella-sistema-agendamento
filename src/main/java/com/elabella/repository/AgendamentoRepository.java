/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.elabella.repository;
import com.elabella.model.Agendamento;
import com.elabella.model.Cliente;
import com.elabella.model.Usuario;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 *
 * @author Legiano
 */
public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    // ======================
    // LISTAGENS PADRÃO
    // ======================

    // Lista todos os agendamentos ordenados por data/hora (para Admin)
    List<Agendamento> findAllByOrderByDataHoraAsc();

    // Lista todos os agendamentos de um cliente específico (para Cliente)
    List<Agendamento> findByCliente(Cliente cliente);

    // Lista todos os agendamentos de um cliente, ordenados do mais recente para o mais antigo
    List<Agendamento> findByClienteOrderByDataHoraDesc(Cliente cliente);

    // ======================
    // CONSULTA DE CONFLITOS
    // ======================

    /**
     * Verifica se existe algum agendamento que conflite com o período do novo agendamento.
     *
     * Um conflito ocorre quando:
     * AgendamentoExistente.início < NovoAgendamento.fim
     * E AgendamentoExistente.fim > NovoAgendamento.início
     *
     * @param inicio Horário de início do novo agendamento
     * @param fim Horário de fim do novo agendamento
     * @param id ID do agendamento atual (usar 0L se for novo)
     * @return Lista de agendamentos conflitantes
     */
    @Query("SELECT a FROM Agendamento a JOIN a.servico s " +
           "WHERE a.id <> :id " +
           "AND a.dataHora < :fim " +
           "AND FUNCTION('DATEADD', MINUTE, s.duracaoMinutos, a.dataHora) > :inicio")
    List<Agendamento> findConflitos(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim,
            @Param("id") Long id
    );
}
