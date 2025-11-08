/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.elabella.config;

import com.elabella.model.Cliente;
import com.elabella.model.Usuario;
import com.elabella.repository.ClienteRepository;
import com.elabella.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;


/**
 *
 * @author Legiano
 */

@Configuration
public class AdminInitializer {

    @Bean
    CommandLineRunner init(UsuarioRepository usuarioRepo, ClienteRepository clienteRepo, PasswordEncoder passwordEncoder) {
        return (args) -> {

            // 🔹 Admin
            if (usuarioRepo.findByEmail("admin@elabella.com") == null) {
                Usuario admin = new Usuario();
                admin.setEmail("admin@elabella.com"); // login
                admin.setSenha(passwordEncoder.encode("1234")); // senha criptografada
                admin.setPerfil(Usuario.Perfil.ADMIN);
                usuarioRepo.save(admin);
                System.out.println("Admin criado com sucesso!");
            }

            // 🔹 Cliente de teste
            if (clienteRepo.findByEmail("cliente@teste.com") == null) {
                Cliente cliente = new Cliente();
                cliente.setNome("Cliente Teste");
                cliente.setTelefone("(11) 99999-9999");
                cliente.setEmail("cliente@teste.com"); // login
                cliente.setSenha(passwordEncoder.encode("1234")); // senha criptografada
                clienteRepo.save(cliente);
                System.out.println("Cliente de teste criado com sucesso!");
            }
        };
    }
}


