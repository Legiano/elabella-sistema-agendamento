/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.elabella.config;
import com.elabella.model.Usuario;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 *
 * @author Legiano
 *//**
 * Classe responsável por adicionar atributos globais ao Model
 * em todas as requisições da aplicação.
 *
 * @ControllerAdvice permite que essa classe execute lógica
 * automaticamente antes de qualquer Controller.
 *
 * Isso evita repetir código em todos os controllers e facilita
 * o uso de informações comuns nas views (como o usuário logado).
 */
@ControllerAdvice
public class GlobalModelAttributes {

    /**
     * O método anotado com @ModelAttribute sem nome específico
     * é executado antes de cada método de controller.
     *
     * Ele adiciona ao Model:
     *  - usuarioLogado → objeto do usuário armazenado na sessão
     *  - isAdmin → booleano indicando se o usuário é administrador
     *
     * Esses valores ficam automaticamente acessíveis nos templates Thymeleaf,
     * permitindo mostrar/ocultar menus, botões e conteúdos dependendo do perfil.
     * @param model
     * @param session
     */
    @ModelAttribute
    public void addGlobalAttributes(Model model, HttpSession session) {

        // Recupera o usuário da sessão (login manual, não do Spring Security)
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");

        // Adiciona diretamente o objeto para uso em qualquer página
        model.addAttribute("usuarioLogado", usuario);

        // Verifica se o usuário existe e se possui perfil ADMIN
        boolean isAdmin = (usuario != null && usuario.getPerfil() == Usuario.Perfil.ADMIN);
        model.addAttribute("isAdmin", isAdmin);
    }
}




