/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.elabella.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.ui.Model;

/**
 *
 * @author Legiano
 */
@Controller
public class HomeController {

    /**
     * Controlador responsável por exibir a página inicial do sistema.
     * A rota "/" é pública e acessível tanto para usuários não autenticados
     * quanto para usuários logados (Administrador ou Cliente).
     *
     * @param user  objeto do tipo User fornecido automaticamente pelo Spring Security.
     *              Representa o usuário atualmente autenticado no sistema.
     *
     * @param model usado para enviar dados para a View (template Thymeleaf).
     *
     * @return retorna o caminho do arquivo HTML localizado em /templates/public/home.html
     */
    @GetMapping("/")
    public String home(@AuthenticationPrincipal User user, Model model) {

        // Se o usuário estiver autenticado, adiciona seu nome de usuário ao modelo.
        // Isso permite personalizar a página, por exemplo, exibir "Bem-vindo, fulano".
        if (user != null) {
            model.addAttribute("username", user.getUsername());
        }

        // Retorna o template "public/home", que será renderizado para o usuário.
        return "public/home";
    }
}
