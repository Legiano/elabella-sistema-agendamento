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

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;

    public CustomUserDetailsService(UsuarioRepository usuarioRepository, ClienteRepository clienteRepository) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        // 🔹 1. Tenta encontrar na tabela de usuários (admins)
        Usuario usuario = usuarioRepository.findByEmail(email);
        if (usuario != null) {
            Collection<SimpleGrantedAuthority> authorities = List.of(
                    new SimpleGrantedAuthority("ROLE_" + usuario.getPerfil().name())
            );

            return org.springframework.security.core.userdetails.User.builder()
                    .username(usuario.getEmail())
                    .password(usuario.getSenha())
                    .authorities(authorities)
                    .build();
        }

        // 🔹 2. Tenta encontrar na tabela de clientes
        Cliente cliente = clienteRepository.findByEmail(email);
        if (cliente != null) {
            Collection<SimpleGrantedAuthority> authorities = List.of(
                    new SimpleGrantedAuthority("ROLE_CLIENTE")
            );

            return org.springframework.security.core.userdetails.User.builder()
                    .username(cliente.getEmail())
                    .password(cliente.getSenha())
                    .authorities(authorities)
                    .build();
        }

        // 🔹 3. Se não encontrou em nenhum dos dois
        throw new UsernameNotFoundException("Usuário não encontrado: " + email);
    }
}
