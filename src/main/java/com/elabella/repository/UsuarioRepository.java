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
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    // Busca usuário pelo email
    Usuario findByEmail(String email);
}
