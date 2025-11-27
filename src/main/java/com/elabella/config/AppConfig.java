/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.elabella.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 *
 * @author Legiano
 */
/**
 * Classe de configuração adicional da aplicação.
 *
 * O objetivo deste arquivo é registrar Beans específicos que podem ser
 * reutilizados em qualquer parte do sistema.
 *
 * Neste caso, é registrado um segundo PasswordEncoder usando BCrypt,
 * identificado pelo nome "appPasswordEncoder".
 *
 * Observação:
 * O projeto já possui outro PasswordEncoder principal definido na classe
 * SecurityConfig, então este Bean serve como alternativa para casos
 * onde você queira injetar um BCryptPasswordEncoder específico por nome.
 */
@Configuration
public class AppConfig {

    /**
     * Cria um Bean do tipo BCryptPasswordEncoder.
     * 
     * O nome do Bean ("appPasswordEncoder") permite diferenciar este encoder
     * de outros PasswordEncoders existentes na aplicação.
     *
     * Esse método é útil quando se deseja utilizar diretamente o encoder
     * em classes que não usam autenticação do Spring Security, como:
     * - cadastro manual de usuários
     * - testes unitários
     * - utilitários específicos
     *
     * @return uma nova instância de BCryptPasswordEncoder
     */
    @Bean("appPasswordEncoder")
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}


