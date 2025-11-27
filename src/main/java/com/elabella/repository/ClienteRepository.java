/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.elabella.repository;
import com.elabella.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author Legiano
 *//**
 * Repositório responsável por acessar os dados da entidade Cliente.
 *
 * Por herdar de JpaRepository<Cliente, Long>, ele fornece automaticamente:
 *  - operações CRUD completas (salvar, buscar, editar, deletar)
 *  - paginação e ordenação
 *
 * Aqui também definimos consultas personalizadas usadas no login
 * e em diferentes partes do sistema.
 */
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    /**
     * Busca um cliente pelo email.
     *
     * Essa consulta é montada automaticamente pelo Spring Data JPA,
     * pois o método segue o padrão:
     *
     *     findBy + NomeDoAtributo
     *
     * Neste caso:
     *     findByEmail → SELECT c FROM Cliente c WHERE c.email = :email
     *
     * O método é usado em:
     *  - login do cliente
     *  - agendamento público
     *  - inicialização de cliente padrão (AdminInitializer)
     * @param email
     * @return 
     */
    Cliente findByEmail(String email);
}

