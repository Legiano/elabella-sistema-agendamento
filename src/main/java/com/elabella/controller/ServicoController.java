package com.elabella.controller;

import com.elabella.model.Servico;
import com.elabella.repository.ServicoRepository;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal; 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable; 
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 *
 * @author Legiano
 */

@Controller
@RequestMapping("/servicos")
public class ServicoController {

    @Autowired
    private ServicoRepository servicoRepo;

    // Página de administração (listar e cadastrar)
    @GetMapping
    public String listarAdmin(Model model) {
        model.addAttribute("servicos", servicoRepo.findAll());
        model.addAttribute("servico", new Servico());
        return "admin/servicos"; // View de administração (não muda)
    }

    // Página pública (visível a todos os usuários)
    @GetMapping("/publico")
    public String listarPublico(Model model, HttpSession session) {
        model.addAttribute("servicos", servicoRepo.findAll());
        // Atributos usuarioLogado e isAdmin já vêm do GlobalModelAttributes
        return "public/servicos-publico"; // <-- Renomeamos a view pública
    }

    // Editar serviço (Admin)
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Servico s = servicoRepo.findById(id).orElse(new Servico());
        model.addAttribute("servico", s);
        model.addAttribute("servicos", servicoRepo.findAll());
        return "admin/servicos"; 
    }

    // Salvar ou atualizar serviço (Admin)
 @PostMapping("/salvar")
public String salvar(@ModelAttribute Servico servico, RedirectAttributes redirectAttributes) {
    if (servico.getTipo() != null) {
        // Define nome automático com base no tipo selecionado
        servico.setNome(servico.getTipo().getDescricao());

        // Define valores automáticos conforme o tipo
        switch (servico.getTipo()) {
            case PE -> {
                servico.setPreco(new BigDecimal("30"));
                servico.setDuracaoMinutos(40);
            }
            case MAO -> {
                servico.setPreco(new BigDecimal("25"));
                servico.setDuracaoMinutos(30);
            }
            case PE_MAO -> {
                servico.setPreco(new BigDecimal("50"));
                servico.setDuracaoMinutos(60);
            }
            case ALONGAMENTO_F1 -> {
                servico.setPreco(new BigDecimal("80"));
                servico.setDuracaoMinutos(90);
            }
            case SPA_PES -> {
                servico.setPreco(new BigDecimal("60"));
                servico.setDuracaoMinutos(45);
            }
        }
    } else {
        redirectAttributes.addFlashAttribute("erro", "Selecione um tipo de serviço válido!");
        return "redirect:/servicos";
    }

    servicoRepo.save(servico);
    redirectAttributes.addFlashAttribute("sucesso", "Serviço salvo com sucesso!");
    return "redirect:/servicos";
}


    // Remover serviço (Admin)
    @GetMapping("/remover/{id}")
    public String remover(@PathVariable Long id) {
        servicoRepo.deleteById(id);
        return "redirect:/servicos";
    }
}

