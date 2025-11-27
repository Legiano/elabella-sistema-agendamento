/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.elabella.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 *
 * @author Legiano
 */

/**
 * Classe de configuração do Spring Security.
 *
 * Aqui são definidos:
 *  - criptografia de senhas (PasswordEncoder)
 *  - mecanismo de autenticação (DaoAuthenticationProvider)
 *  - permissões de acesso às rotas
 *  - configuração de login e logout
 *  - integração com o CustomUserDetailsService
 *
 * Esta classe é essencial para garantir segurança e controle de acesso no sistema.
 */

@Configuration
public class SecurityConfig {

    // =========================================================================
    // 1️⃣ BEAN DE CRIPTOGRAFIA DE SENHAS
    // =========================================================================

    /**
     * PasswordEncoder baseado em BCrypt.
     * 
     * O BCrypt é o algoritmo mais recomendado atualmente para hash de senhas.
     * Ele adiciona um salt automático e torna o hash mais seguro e resistente.
     *
     * Sempre que um usuário for criado ou editado, sua senha deve ser
     * criptografada usando esse encoder.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // =========================================================================
    // 2️⃣ PROVEDOR DE AUTENTICAÇÃO (UserDetailsService + PasswordEncoder)
    // =========================================================================

    /**
     * Configura o AuthenticationProvider responsável por autenticar usuários.
     *
     * Ele conecta:
     *  - CustomUserDetailsService → busca o usuário no banco
     *  - PasswordEncoder → compara a senha informada com a senha criptografada
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider(
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService); // responsável por carregar o usuário
        authProvider.setPasswordEncoder(passwordEncoder);       // responsável por validar a senha
        return authProvider;
    }

    // =========================================================================
    // 3️⃣ CONFIGURAÇÃO PRINCIPAL DO SPRING SECURITY
    // =========================================================================

    /**
     * Define regras de segurança do sistema:
     *  - quais URLs são públicas
     *  - quem pode acessar cada área
     *  - como o login funciona
     *  - comportamento do logout
     *
     * Essa configuração segue o padrão moderno do Spring Security (versões 6+).
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            // -----------------------------------------------------------------
            // 🔹 CSRF DESATIVADO
            // -----------------------------------------------------------------
            /**
             * O CSRF é um mecanismo de segurança para formulários.
             * Em sistemas pequenos ou APIs REST costuma ser desativado.
             * Necessário para permitir o uso do H2-console sem erros.
             */
            .csrf(csrf -> csrf.disable())

            // Permite carregamento de páginas internas para o H2 console
            .headers(headers -> headers.frameOptions(frame -> frame.disable()))

            // -----------------------------------------------------------------
            // 🔹 REGRAS DE AUTORIZAÇÃO (quem pode acessar o quê)
            // -----------------------------------------------------------------
            .authorizeHttpRequests(auth -> auth

                // Rotas completamente públicas (acessíveis sem login)
                .requestMatchers(
                        "/", "/login", "/logout",
                        "/clientes/novo", "/clientes/salvar-cadastro",
                        "/servicos/publico/**",
                        "/acesso-negado", "/error",
                        "/css/**", "/js/**", "/img/**", "/favicon.ico",
                        "/h2-console/**"
                ).permitAll()

                // Rotas apenas para ADMIN
                .requestMatchers(
                        "/clientes/**",
                        "/servicos/**",
                        "/agendamentos/admin/**"
                ).hasRole("ADMIN")

                // Qualquer outra rota exige login
                .anyRequest().authenticated()
            )

            // -----------------------------------------------------------------
            // 🔹 FORMULÁRIO DE LOGIN
            // -----------------------------------------------------------------
            .formLogin(form -> form
                .loginPage("/login")              // URL da página de login
                .loginProcessingUrl("/login")     // POST processado pelo Spring Security
                .defaultSuccessUrl("/", true) // para onde vai após login com sucesso
                .failureUrl("/login?error")       // mensagem de erro no login
                .permitAll()
            )

            // -----------------------------------------------------------------
            // 🔹 LOGOUT
            // -----------------------------------------------------------------
            .logout(logout -> logout
                .logoutUrl("/logout")             // rota de logout
                .logoutSuccessUrl("/")            // volta para home após sair
                .permitAll()
            );

        return http.build();
    }
}



