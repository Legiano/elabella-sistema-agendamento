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

    // =====================================================================
    // 🔹 TELA DE LOGIN MANUAL (NÃO É O LOGIN DO SPRING SECURITY)
    // =====================================================================

    /**
     * Exibe a tela de login manual.
     * IMPORTANTE:
     * Este método retorna a mesma página usada no login do Spring Security,
     * porém aqui ele está sendo utilizado com autenticação manual via sessão.
     *
     * @param model envia um objeto Usuario vazio para o formulário
     * @return página templates/public/login.html
     */
    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "public/login";
    }

    // =====================================================================
    // 🔹 PROCESSAMENTO MANUAL DE LOGIN (SEM SPRING SECURITY)
    // =====================================================================

    /**
     * Processa o login manual do usuário.
     * 
     * IMPORTANTE:
     * O sistema já utiliza Spring Security para autenticação real.
     * Este método implementa uma autenticação manual baseada em sessão,
     * algo comum em sistemas mais antigos ou simples.
     *
     * Como funciona:
     * 1. Busca o usuário no banco pelo email.
     * 2. Verifica se a senha informada é igual à salva.
     * 3. Se correto → adiciona o usuário na sessão.
     * 4. Redireciona conforme o perfil: ADMIN ou usuário comum.
     *
     * @param usuario dados enviados no formulário
     * @param model usado para mostrar mensagens de erro
     * @param session sessão HTTP para armazenar o usuário logado
     * @return redireciona para a home correspondente ao perfil
     */
    @PostMapping("/login")
    public String login(@ModelAttribute Usuario usuario,
                        Model model,
                        HttpSession session) {

        // Busca o usuário pelo email
        Usuario usuarioBanco = usuarioRepo.findByEmail(usuario.getEmail());

        // Validação simples de email e senha
        if (usuarioBanco == null || 
            !usuarioBanco.getSenha().equals(usuario.getSenha())) {

            model.addAttribute("erro", "E-mail ou senha inválidos!");
            return "public/login";
        }

        // Salva o usuário autenticado na sessão
        session.setAttribute("usuarioLogado", usuarioBanco);

        // Redireciona para páginas diferentes conforme o perfil do usuário
        if (usuarioBanco.getPerfil() == Usuario.Perfil.ADMIN) {
            return "redirect:/admin/home";
        } else {
            return "redirect:/home";
        }
    }

    // =====================================================================
    // 🔹 LOGOUT MANUAL (SEM SPRING SECURITY)
    // =====================================================================

    /**
     * Faz o logout manual do usuário.
     * Remove todas as informações da sessão atual.
     *
     * @param session sessão HTTP do usuário
     * @return redireciona para a página de login com mensagem "?logout"
     */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // invalida toda a sessão
        return "redirect:/usuario/login?logout"; // adiciona parâmetro para feedback
    }
}
