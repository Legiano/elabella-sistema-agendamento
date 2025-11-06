package com.elabella.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.elabella.model.Cliente;
import com.elabella.repository.ClienteRepository;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 *
 * @author Legiano
 */


@Controller
@RequestMapping("/clientes")
public class ClienteController {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ==========================
    // 🔹 ÁREA PÚBLICA
    // ==========================
    @GetMapping("/novo")
    public String novoClienteForm(Model model) {
        model.addAttribute("cliente", new Cliente());
        return "public/cadastro-cliente";
    }

    @PostMapping("/salvar-cadastro")
    public String salvarCadastroPublico(
            @ModelAttribute("cliente") @Valid Cliente cliente,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            return "public/cadastro-cliente";
        }

        // Criptografa senha sempre no cadastro público
        cliente.setSenha(passwordEncoder.encode(cliente.getSenha()));
        clienteRepository.save(cliente);

        redirectAttributes.addFlashAttribute("sucesso",
                "Cadastro realizado com sucesso! Você já pode fazer login.");
        return "redirect:/login";
    }

    // ==========================
    // 🔹 ÁREA ADMINISTRATIVA
    // ==========================
    @GetMapping
    public String listarClientes(Model model) {
        model.addAttribute("clientes", clienteRepository.findAll());
        model.addAttribute("cliente", new Cliente());
        return "admin/clientes";
    }

    @PostMapping("/salvar")
    public String salvarAdmin(
            @ModelAttribute("cliente") @Valid Cliente cliente,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("clientes", clienteRepository.findAll());
            return "admin/clientes";
        }

        // Se for novo cliente ou se a senha foi preenchida, encode
        if (cliente.getId() == null || (cliente.getSenha() != null && !cliente.getSenha().isEmpty())) {
            cliente.setSenha(passwordEncoder.encode(cliente.getSenha()));
        } else {
            // Se não for novo e senha vazia, mantém a senha atual do banco
            Cliente clienteExistente = clienteRepository.findById(cliente.getId()).orElse(null);
            if (clienteExistente != null) {
                cliente.setSenha(clienteExistente.getSenha());
            }
        }

        clienteRepository.save(cliente);
        redirectAttributes.addFlashAttribute("sucesso", "Cliente salvo com sucesso!");
        return "redirect:/clientes";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID inválido: " + id));
        model.addAttribute("cliente", cliente);
        model.addAttribute("clientes", clienteRepository.findAll());
        return "admin/clientes";
    }

    @GetMapping("/remover/{id}")
    public String remover(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        clienteRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("sucesso", "Cliente removido com sucesso!");
        return "redirect:/clientes";
    }
}
