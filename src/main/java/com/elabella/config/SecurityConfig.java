/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.elabella.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 *
 * @author Legiano
 */

@Configuration
public class SecurityConfig {

    // 1. Bean obrigatório para criptografia de senhas
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 2. Provedor de autenticação: conecta PasswordEncoder com UserDetailsService
    @Bean
    public DaoAuthenticationProvider authenticationProvider(
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }

    // 3. Configuração do SecurityFilterChain
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            // Desativa CSRF e frameOptions (necessário para H2 console)
            .csrf(csrf -> csrf.disable())
            .headers(headers -> headers.frameOptions(frame -> frame.disable()))

            // Controle de acesso
            .authorizeHttpRequests(auth -> auth

                // =======================
                // Rotas Públicas (permitAll)
                // =======================
                .requestMatchers(
                        "/", "/login", "/logout",
                        "/servicos/publico/**",
                        "/clientes/novo", "/clientes/salvar-cadastro",
                        "/acesso-negado", "/error",
                        "/css/**", "/js/**", "/img/**", "/favicon.ico",
                        "/h2-console/**"
                ).permitAll()

                // =======================
                // Rotas Cliente e Admin
                // =======================
              .requestMatchers("/agendamentos/novo").permitAll()

                // =======================
                // Rotas Administrativas (somente ADMIN)
                // =======================
                .requestMatchers(
                        "/clientes/**",
                        "/servicos/**",
                        "/agendamentos/admin/**"
                ).hasRole("ADMIN")

                // =======================
                // Qualquer outra requisição exige autenticação
                // =======================
                .anyRequest().authenticated()
            )

            // Configuração de formulário de login
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/agendamentos/publico", true)
                .failureUrl("/login?error")
                .permitAll()
            )

            // Configuração de logout
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );

        return http.build();
    }
}



