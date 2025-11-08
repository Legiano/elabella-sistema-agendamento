/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.elabella.controller;

import com.elabella.model.Usuario;
import com.elabella.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 *
 * @author Legiano
 */

@Controller
@RequestMapping("/usuario")
public class UsuarioController {

    @Autowired
    private UsuarioRepository usuarioRepo;

    // Página de login
    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "public/login"; // arquivo: templates/public/login.html
    }

    // Processar login
    @PostMapping("/login")
    public String login(@ModelAttribute Usuario usuario,
                        Model model,
                        HttpSession session) {

        Usuario usuarioBanco = usuarioRepo.findByEmail(usuario.getEmail());

        if (usuarioBanco == null || 
            !usuarioBanco.getSenha().equals(usuario.getSenha())) {
            model.addAttribute("erro", "E-mail ou senha inválidos!");
            return "public/login";
        }

        // Armazena usuário logado na sessão
        session.setAttribute("usuarioLogado", usuarioBanco);

        // Redireciona conforme o perfil
        if (usuarioBanco.getPerfil() == Usuario.Perfil.ADMIN) {
            return "redirect:/admin/home";
        } else {
            return "redirect:/home";
        }
    }

    // Logout
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // limpa a sessão
        return "redirect:/usuario/login?logout"; // volta pra tela de login
    }
}