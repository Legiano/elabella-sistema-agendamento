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

    // =====================================================================
    // 🔹 ÁREA PÚBLICA — CADASTRO ACESSÍVEL PARA QUALQUER PESSOA
    // =====================================================================

    /**
     * Exibe o formulário de cadastro público de clientes.
     * Essa rota é acessível sem login.
     *
     * @param model usado para enviar um objeto Cliente vazio ao formulário.
     * @return página de cadastro público localizada em /templates/public/cadastro-cliente.html
     */
    @GetMapping("/novo")
    public String novoClienteForm(Model model) {
        model.addAttribute("cliente", new Cliente());
        return "public/cadastro-cliente";
    }

    /**
     * Processa o cadastro público de um novo cliente.
     * Aplica validações, trata erros e salva no banco.
     *
     * @param cliente objeto preenchido pelo usuário
     * @param result resultados da validação do formulário
     * @param redirectAttributes permite enviar mensagens de feedback após redirecionamento
     * @param model envia dados de volta ao formulário em caso de erro
     * @return redireciona para a página de login após sucesso
     */
    @PostMapping("/salvar-cadastro")
    public String salvarCadastroPublico(
            @ModelAttribute("cliente") @Valid Cliente cliente,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        // Se houver erros de validação, volta para o formulário
        if (result.hasErrors()) {
            return "public/cadastro-cliente";
        }

        // Criptografa a senha antes de salvar (boa prática de segurança)
        cliente.setSenha(passwordEncoder.encode(cliente.getSenha()));

        clienteRepository.save(cliente);

        // Envia mensagem de sucesso para a próxima página
        redirectAttributes.addFlashAttribute("sucesso",
                "Cadastro realizado com sucesso! Você já pode fazer login.");

        return "redirect:/login";
    }

    // =====================================================================
    // 🔹 ÁREA ADMINISTRATIVA — APENAS PARA ADMINISTRADORES
    // =====================================================================

    /**
     * Lista todos os clientes cadastrados no sistema (visão administrativa).
     *
     * @param model usado para enviar a lista de clientes para a View
     * @return retorna a página /templates/admin/clientes.html
     */
    @GetMapping
    public String listarClientes(Model model) {
        model.addAttribute("clientes", clienteRepository.findAll());
        model.addAttribute("cliente", new Cliente()); // usado no formulário de criação/edição
        return "admin/clientes";
    }

    /**
     * Salva um cliente a partir do formulário administrativo.
     * Permite criar ou editar clientes.
     *
     * Contém regra especial para tratar atualização de senha:
     * - Se senha for preenchida → encripta e salva
     * - Se senha estiver vazia ao editar → mantém a senha atual do banco
     * @param cliente
     * @param result
     * @param redirectAttributes
     * @param model
     * @return 
     */
    @PostMapping("/salvar")
    public String salvarAdmin(
            @ModelAttribute("cliente") @Valid Cliente cliente,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        // Se houver erros, recarrega a página com a lista
        if (result.hasErrors()) {
            model.addAttribute("clientes", clienteRepository.findAll());
            return "admin/clientes";
        }

        // Se for NOVO cliente ou se uma NOVA senha foi informada
        if (cliente.getId() == null || (cliente.getSenha() != null && !cliente.getSenha().isEmpty())) {
            cliente.setSenha(passwordEncoder.encode(cliente.getSenha())); // criptografa senha
        } else {
            // Se estiver editando e senha foi deixada vazia → mantém a anterior
            Cliente clienteExistente = clienteRepository.findById(cliente.getId()).orElse(null);
            if (clienteExistente != null) {
                cliente.setSenha(clienteExistente.getSenha());
            }
        }

        clienteRepository.save(cliente);
        redirectAttributes.addFlashAttribute("sucesso", "Cliente salvo com sucesso!");

        return "redirect:/clientes";
    }

    /**
     * Carrega os dados de um cliente para edição.
     *
     * @param id identificador do cliente
     * @param model envia o cliente selecionado para o formulário
     * @return retorna para a própria página de clientes com o formulário preenchido
     */
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID inválido: " + id));

        model.addAttribute("cliente", cliente);
        model.addAttribute("clientes", clienteRepository.findAll());

        return "admin/clientes";
    }

    /**
     * Remove um cliente do sistema.
     *
     * @param id identificador do cliente a ser removido
     * @param redirectAttributes envia mensagem de confirmação após exclusão
     * @return redireciona para a lista de clientes
     */
    @GetMapping("/remover/{id}")
    public String remover(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        clienteRepository.deleteById(id);

        redirectAttributes.addFlashAttribute("sucesso", "Cliente removido com sucesso!");
        return "redirect:/clientes";
    }
}

