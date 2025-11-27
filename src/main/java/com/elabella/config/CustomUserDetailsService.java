/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.elabella.config;

import com.elabella.model.Cliente;
import com.elabella.model.Usuario;
import com.elabella.repository.ClienteRepository;
import com.elabella.repository.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.Collection;
import java.util.List;

/**
 *
 * @author Legiano
 */
/**
 * Implementação personalizada de UserDetailsService.
 *
 * O Spring Security utiliza essa classe automaticamente para carregar
 * um usuário do banco de dados durante o processo de autenticação.
 *
 * Nesta aplicação, o login pode ser feito por:
 *  - ADMIN  → tabela Usuario
 *  - CLIENTE → tabela Cliente
 *
 * O método loadUserByUsername() é chamado sempre que alguém tenta fazer login.
 */

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;

    /**
     * Injeta os repositórios necessários para buscar usuários
     * tanto na tabela de administradores quanto na tabela de clientes.
     * @param usuarioRepository
     * @param clienteRepository
     */
    public CustomUserDetailsService(UsuarioRepository usuarioRepository,
                                    ClienteRepository clienteRepository) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
    }

    /**
     * Método responsável por buscar no banco um usuário pelo email (username).
     *
     * A ordem de busca é:
     *  1) Procurar na tabela de Usuario (ADMIN)
     *  2) Se não achar, procurar na tabela Cliente
     *  3) Se não achar em nenhum lugar, lançar exceção
     *
     * O objeto retornado deve ser um UserDetails, que contém:
     *  - email (username)
     *  - senha criptografada
     *  - authorities (perfis)
     * @param email
     * @return 
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        // =====================================================================
        // 1️⃣ PRIMEIRO: tenta buscar na tabela de USUÁRIOS (ADMIN)
        // =====================================================================

        Usuario usuario = usuarioRepository.findByEmail(email);
        
        if (usuario != null) {

            // Define as autoridades (perfis) do usuário ADMIN
            Collection<SimpleGrantedAuthority> authorities = List.of(
                    new SimpleGrantedAuthority("ROLE_" + usuario.getPerfil().name())
            );

            // Constrói um objeto UserDetails para o Spring Security
            return org.springframework.security.core.userdetails.User.builder()
                    .username(usuario.getEmail())
                    .password(usuario.getSenha())       // senha já criptografada no cadastro
                    .authorities(authorities)
                    .build();
        }

        // =====================================================================
        // 2️⃣ SE NÃO FOR ADMIN → buscar na tabela de CLIENTE
        // =====================================================================

        Cliente cliente = clienteRepository.findByEmail(email);

        if (cliente != null) {

            // Perfil fixo para clientes → ROLE_CLIENTE
            Collection<SimpleGrantedAuthority> authorities = List.of(
                    new SimpleGrantedAuthority("ROLE_CLIENTE")
            );

            return org.springframework.security.core.userdetails.User.builder()
                    .username(cliente.getEmail())
                    .password(cliente.getSenha())       // senha já criptografada
                    .authorities(authorities)
                    .build();
        }

        // =====================================================================
        // 3️⃣ NENHUM USUÁRIO FOI ENCONTRADO
        // =====================================================================
        throw new UsernameNotFoundException("Usuário não encontrado: " + email);
    }
}
