package com.elabella.controller;

import com.elabella.model.Agendamento;
import com.elabella.model.Agendamento.Status;
import com.elabella.model.Cliente;
import com.elabella.model.Servico;
import com.elabella.model.Usuario;
import com.elabella.repository.AgendamentoRepository;
import com.elabella.repository.ClienteRepository;
import com.elabella.repository.ServicoRepository;
import com.elabella.repository.UsuarioRepository;
import jakarta.validation.Valid;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 *
 * @author Legiano
 */

@Controller
@RequestMapping("/agendamentos")
public class AgendamentoController {

    @Autowired
    private AgendamentoRepository agendamentoRepo;

    @Autowired
    private ClienteRepository clienteRepo;

    @Autowired
    private ServicoRepository servicoRepo;

    @Autowired
    private UsuarioRepository usuarioRepo;

    // ============================================================
    // MÉTODO AUXILIAR: Verifica Conflito
    // ============================================================
    private boolean verificarConflito(Agendamento novoAgendamento, Servico servico) {

        if (servico == null || novoAgendamento.getDataHora() == null
                || servico.getDuracaoMinutos() == null || servico.getDuracaoMinutos() <= 0) {
            return false;
        }

        LocalDateTime inicioNovo = novoAgendamento.getDataHora();
        LocalDateTime fimNovo = inicioNovo.plusMinutes(servico.getDuracaoMinutos());

        Long agendamentoId = novoAgendamento.getId() != null ? novoAgendamento.getId() : 0L;

        List<Agendamento> conflitos = agendamentoRepo.findConflitos(
                inicioNovo,
                fimNovo,
                agendamentoId,
                novoAgendamento.getProfissional()
        );

        return !conflitos.isEmpty();
    }

    // ============================================================
    // REDIRECIONAMENTO AUTOMÁTICO
    // ============================================================
    @GetMapping
    public String redirectAgendamentos(Principal principal) {

        if (principal == null) {
            return "redirect:/login";
        }

        Usuario admin = usuarioRepo.findByEmail(principal.getName());
        if (admin != null && admin.getPerfil() == Usuario.Perfil.ADMIN) {
            return "redirect:/agendamentos/admin";
        }

        return "redirect:/agendamentos/publico";
    }

    // ============================================================
    // ÁREA DO CLIENTE
    // ============================================================
    @GetMapping("/publico")
    public String listarPublico(@RequestParam(required = false) Long servicoId,
            Model model, Principal principal, RedirectAttributes ra) {

        Cliente cliente = clienteRepo.findByEmail(principal.getName());
        if (cliente == null) {
            ra.addFlashAttribute("erro", "Cliente não encontrado.");
            return "redirect:/login";
        }

        model.addAttribute("agendamentosCliente", agendamentoRepo.findByCliente(cliente));
        model.addAttribute("servicos", servicoRepo.findAll());

        Agendamento novoAgendamento = new Agendamento();
        novoAgendamento.setServico(new Servico());
        novoAgendamento.setDataHora(LocalDateTime.now());

        if (servicoId != null) {
            servicoRepo.findById(servicoId).ifPresent(novoAgendamento::setServico);
        }

        model.addAttribute("agendamento", novoAgendamento);
        return "public/agendamentos-publico";
    }

    @PostMapping("/publico/salvar")
public String salvarPublico(@ModelAttribute("agendamento") @Valid Agendamento agendamento,
                            BindingResult result,
                            Principal principal,
                            RedirectAttributes ra) {

    Cliente cliente = clienteRepo.findByEmail(principal.getName());
    if (cliente == null) {
        ra.addFlashAttribute("erro", "Sessão inválida. Faça login novamente.");
        return "redirect:/login";
    }

    if (result.hasErrors()
            || agendamento.getServico() == null || agendamento.getServico().getId() == null
            || agendamento.getDataHora() == null) {

        ra.addFlashAttribute("erro", "Dados obrigatórios faltando.");
        return "redirect:/agendamentos/publico";
    }

    Servico servico = servicoRepo.findById(agendamento.getServico().getId()).orElse(null);
    if (servico == null) {
        ra.addFlashAttribute("erro", "Serviço não encontrado.");
        return "redirect:/agendamentos/publico";
    }

    if (agendamento.getDataHora().isBefore(LocalDateTime.now())) {
        ra.addFlashAttribute("erro", "Não é possível agendar no passado.");
        return "redirect:/agendamentos/publico";
    }

    if (verificarConflito(agendamento, servico)) {
        ra.addFlashAttribute("erro",
                "Horário indisponível! O profissional já possui um atendimento neste horário.");
        return "redirect:/agendamentos/publico";
    }

    agendamento.setCliente(cliente);
    agendamento.setServico(servico);
    agendamento.setProfissional(servico.getProfissional());

    if (agendamento.getId() == null) {
        agendamento.setStatus(Status.AGENDADO);
    }

    agendamentoRepo.save(agendamento);
    ra.addFlashAttribute("sucesso", "Agendamento realizado com sucesso!");

    return "redirect:/agendamentos/publico";
}


    @GetMapping("/publico/cancelar/{id}")
    public String cancelarPublico(@PathVariable Long id, Principal principal, RedirectAttributes ra) {

        Cliente cliente = clienteRepo.findByEmail(principal.getName());
        Agendamento agendamento = agendamentoRepo.findById(id).orElse(null);

        if (cliente == null || agendamento == null
                || !agendamento.getCliente().getId().equals(cliente.getId())) {

            ra.addFlashAttribute("erro", "Agendamento inválido.");
            return "redirect:/agendamentos/publico";
        }

        if (agendamento.getStatus() == Status.AGENDADO
                && agendamento.getDataHora().isAfter(LocalDateTime.now())) {

            agendamento.setStatus(Status.CANCELADO);
            agendamentoRepo.save(agendamento);

            ra.addFlashAttribute("sucesso", "Agendamento cancelado!");
        } else {
            ra.addFlashAttribute("erro", "Esse agendamento não pode ser cancelado.");
        }

        return "redirect:/agendamentos/publico";
    }

    // ============================================================
    // ÁREA ADMINISTRATIVA
    // ============================================================
    @GetMapping("/admin")
    public String listarAdmin(Model model, @RequestParam(required = false) Long id) {

        Agendamento agendamento = (id != null)
                ? agendamentoRepo.findById(id).orElse(new Agendamento())
                : new Agendamento();

        model.addAttribute("agendamento", agendamento);
        model.addAttribute("agendamentos", agendamentoRepo.findAllByOrderByDataHoraAsc());
        model.addAttribute("clientes", clienteRepo.findAll());

        List<Servico> servicos = servicoRepo.findAll();
        model.addAttribute("servicos", servicos);

        model.addAttribute("profissionais",
                servicos.stream().map(Servico::getProfissional).distinct().toList());

        return "admin/agendamentos";
    }

    @PostMapping("/admin/salvar")
    public String salvarAdmin(@ModelAttribute("agendamento") @Valid Agendamento agendamento,
            BindingResult result,
            RedirectAttributes ra) {

        if (result.hasErrors()
                || agendamento.getCliente() == null || agendamento.getCliente().getId() == null
                || agendamento.getServico() == null || agendamento.getServico().getId() == null
                || agendamento.getDataHora() == null) {

            ra.addFlashAttribute("erro", "Dados obrigatórios faltando.");
            return "redirect:/agendamentos/admin";
        }

        Cliente cliente = clienteRepo.findById(agendamento.getCliente().getId()).orElse(null);
        Servico servico = servicoRepo.findById(agendamento.getServico().getId()).orElse(null);

        if (cliente == null || servico == null) {
            ra.addFlashAttribute("erro", "Cliente ou serviço inválido.");
            return "redirect:/agendamentos/admin";
        }

        agendamento.setCliente(cliente);
        agendamento.setServico(servico);
        agendamento.setProfissional(servico.getProfissional());

        LocalDateTime inicio = agendamento.getDataHora();
        LocalDateTime fim = inicio.plusMinutes(servico.getDuracaoMinutos());
        Long id = agendamento.getId() != null ? agendamento.getId() : 0L;

        List<Agendamento> conflitos = agendamentoRepo.findConflitos(
                inicio,
                fim,
                id,
                agendamento.getProfissional()
        );

        if (!conflitos.isEmpty()) {
            ra.addFlashAttribute("erro",
                    "Conflito detectado! Já existe atendimento deste profissional nesse horário.");
            return "redirect:/agendamentos/admin";
        }

        if (agendamento.getId() == null) {
            agendamento.setStatus(Status.AGENDADO);
        }

        agendamentoRepo.save(agendamento);
        ra.addFlashAttribute("sucesso", "Agendamento salvo com sucesso!");

        return "redirect:/agendamentos/admin";
    }

    @GetMapping("/remover/{id}")
    public String removerAdmin(@PathVariable Long id, RedirectAttributes ra) {

        if (agendamentoRepo.existsById(id)) {
            agendamentoRepo.deleteById(id);
            ra.addFlashAttribute("sucesso", "Agendamento removido com sucesso!");
        } else {
            ra.addFlashAttribute("erro", "Agendamento não encontrado.");
        }

        return "redirect:/agendamentos/admin";
    }

    @GetMapping("/editar/{id}")
    public String editarAdmin(@PathVariable Long id, Model model) {
        return listarAdmin(model, id);
    }

    @GetMapping("/novo")
    public String novoAgendamento(@RequestParam(required = false) Long servicoId,
            Principal principal,
            RedirectAttributes ra) {

        if (principal == null) {
            return "redirect:/login";
        }

        Cliente cliente = clienteRepo.findByEmail(principal.getName());
        if (cliente == null) {
            ra.addFlashAttribute("erro", "Sessão inválida. Faça login novamente.");
            return "redirect:/login";
        }

        return "redirect:/agendamentos/publico?servicoId=" + servicoId;
    }
}

