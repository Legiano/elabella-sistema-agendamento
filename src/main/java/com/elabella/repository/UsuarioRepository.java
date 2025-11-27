/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.elabella.repository;
import com.elabella.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Legiano
 *//**
 * Repositório responsável por acessar os dados da entidade Usuario.
 *
 * Por herdar de JpaRepository<Usuario, Long>, o Spring Data JPA
 * fornece automaticamente:
 *  - CRUD completo (salvar, editar, excluir, buscar)
 *  - paginação
 *  - ordenação
 *
 * Além disso, este repositório define uma consulta personalizada
 * usada para autenticação de usuários administradores.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /**
     * Busca um usuário pelo email.
     *
     * Este método é interpretado automaticamente pelo Spring Data JPA:
     *  - findByEmail → SELECT u FROM Usuario u WHERE u.email = :email
     *
     * Ele é essencial para:
     *  - login do administrador
     *  - autenticação no CustomUserDetailsService
     *  - criação automática de admin no AdminInitializer
     * @param email
     * @return 
     */
    Usuario findByEmail(String email);
}

