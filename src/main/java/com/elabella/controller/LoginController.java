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

    /**
     * Exibe a página de login do sistema.
     *
     * Importante:
     * O POST /login NÃO é tratado manualmente aqui,
     * pois o Spring Security intercepta essa rota automaticamente
     * para realizar autenticação.
     *
     * Este método apenas:
     * - mostra a tela de login
     * - exibe mensagens de erro ou logout
     * - impede que usuários já logados acessem a página de login novamente
     */
    @GetMapping("/login")
    public String loginPage(
            Model model,

            // Se o usuário acabou de deslogar, Spring envia ?logout
            @RequestParam(value = "logout", required = false) String logout,

            // Se houve erro de autenticação, Spring envia ?error
            @RequestParam(value = "error", required = false) String error) {

        // ---------------------------------------------------------------------
        // 🔹 Impedir que um usuário já logado veja a página de login
        // ---------------------------------------------------------------------

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // Se está autenticado e não é ROLE_ANONYMOUS → redireciona para home
        if (auth != null && auth.isAuthenticated()
                && !auth.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ANONYMOUS"))) {

            return "redirect:/";
        }

        // ---------------------------------------------------------------------
        // 🔹 Mensagem de logout bem-sucedido
        // ---------------------------------------------------------------------
        if (logout != null) {
            model.addAttribute("mensagem", "Você saiu com sucesso!");
        }

        // ---------------------------------------------------------------------
        // 🔹 Mensagem de erro ao tentar logar
        // Exemplo: senha incorreta ou usuário inexistente
        // ---------------------------------------------------------------------
        if (error != null) {
            model.addAttribute("erro",
                    "Usuário ou senha inválidos! Tente novamente.");
        }

        // ---------------------------------------------------------------------
        // 🔹 Retorna a view da página de login
        // template: /templates/public/login.html
        // ---------------------------------------------------------------------
        return "public/login";
    }

    // =====================================================================
    // 🔹 ACESSO NEGADO (403) — ÁREA RESTRITA A USUÁRIOS SEM PERMISSÃO
    // =====================================================================

    /**
     * Página exibida quando um usuário tenta acessar uma área sem permissão.
     * Exemplo: um cliente tentando acessar uma rota exclusiva do ADMIN.
     */
    @GetMapping("/acesso-negado")
    public String acessoNegado(Model model) {
        model.addAttribute("erro",
                "Você não tem permissão para acessar esta página.");
        return "public/acesso-negado";
    }
}

