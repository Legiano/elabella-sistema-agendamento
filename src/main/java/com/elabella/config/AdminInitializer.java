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
/**
 * Classe responsável por inicializar dados essenciais no banco
 * assim que a aplicação é iniciada.
 *
 * Utiliza um CommandLineRunner para criar automaticamente:
 *  - um usuário ADMIN
 *  - um cliente de teste
 *
 * Isso facilita o desenvolvimento, os testes e a apresentação,
 * garantindo que sempre exista um administrador para realizar login.
 */

@Configuration
public class AdminInitializer {

    /**
     * CommandLineRunner é executado automaticamente assim que a aplicação
     * Spring Boot termina de inicializar.
     *
     * Aqui, ele verifica se já existem usuários e clientes no banco.
     * Se não existirem, cria automaticamente:
     *
     *  - admin@elabella.com  (perfil ADMIN, senha "1234")
     *  - cliente@teste.com   (cliente comum, senha "1234")
     *
     * Ambos são armazenados com a senha criptografada.
     */
    @Bean
    CommandLineRunner init(
            UsuarioRepository usuarioRepo,
            ClienteRepository clienteRepo,
            PasswordEncoder passwordEncoder) {

        return (args) -> {

            // =====================================================================
            // 🔹 CRIAR ADMINISTRADOR PADRÃO (caso não exista)
            // =====================================================================

            if (usuarioRepo.findByEmail("admin@elabella.com") == null) {

                Usuario admin = new Usuario();
                admin.setEmail("admin@elabella.com");                  // login do admin
                admin.setSenha(passwordEncoder.encode("1234"));        // senha criptografada
                admin.setPerfil(Usuario.Perfil.ADMIN);                 // Perfil ADMIN

                usuarioRepo.save(admin);
                System.out.println("Admin criado com sucesso!");
            }

            // =====================================================================
            // 🔹 CRIAR CLIENTE DE TESTE (caso não exista)
            // =====================================================================

            if (clienteRepo.findByEmail("cliente@teste.com") == null) {

                Cliente cliente = new Cliente();
                cliente.setNome("Cliente Teste");
                cliente.setTelefone("(11) 99999-9999");
                cliente.setEmail("cliente@teste.com");
                cliente.setSenha(passwordEncoder.encode("1234"));  // senha criptografada

                clienteRepo.save(cliente);
                System.out.println("Cliente de teste criado com sucesso!");
            }
        };
    }
}



