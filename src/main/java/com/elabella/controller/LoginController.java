package com.elabella.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 *
 * @author Legiano
 */

@Controller
public class LoginController {

    // Apenas mapeia para o template de login. O Spring Security cuidará do POST /login.
    @GetMapping("/login")
    public String loginPage(Model model, 
                            // Captura os parâmetros de sucesso/falha do Spring Security
                            @RequestParam(value = "logout", required = false) String logout,
                            @RequestParam(value = "error", required = false) String error) {

        // Se o usuário já estiver autenticado e não for anônimo, redireciona para a home
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && 
            !auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ANONYMOUS"))) {
             return "redirect:/";
        }

        if (logout != null) {
            model.addAttribute("mensagem", "Você saiu com sucesso!");
        }
        
        if (error != null) {
            // Essa mensagem será exibida se houver falha de login (ex: senha errada)
            model.addAttribute("erro", "Usuário ou senha inválidos! Tente novamente.");
        }

        return "public/login";
    }
    
    @GetMapping("/acesso-negado")
    public String acessoNegado(Model model) {
        model.addAttribute("erro", "Você não tem permissão para acessar esta página.");
        return "public/acesso-negado";
    }
}
