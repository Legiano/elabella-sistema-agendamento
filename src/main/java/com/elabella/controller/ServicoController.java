package com.elabella.controller;

import com.elabella.model.Servico;
import com.elabella.repository.AgendamentoRepository;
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

    @Autowired
    private AgendamentoRepository agendamentoRepo;

    // =====================================================================
    // 🔹 ÁREA ADMINISTRATIVA — LISTAR / CADASTRAR / EDITAR SERVIÇOS
    // =====================================================================
    /**
     * Exibe a página de administração de serviços. Nesta tela o administrador
     * pode: - visualizar todos os serviços cadastrados - criar novos serviços -
     * editar serviços existentes
     *
     * @param model usado para enviar dados para o template
     * @return retorna a view /templates/admin/servicos.html
     */
    @GetMapping
    public String listarAdmin(Model model) {
        model.addAttribute("servicos", servicoRepo.findAll());  // lista completa
        model.addAttribute("servico", new Servico());           // objeto vazio para o formulário
        return "admin/servicos";
    }

    // =====================================================================
    // 🔹 ÁREA PÚBLICA — LISTAGEM VISÍVEL A QUALQUER USUÁRIO
    // =====================================================================
    /**
     * Exibe a lista pública de serviços disponíveis. Essa rota não exige
     * autenticação.
     *
     * Informações do usuário logado (se houver) são adicionadas automaticamente
     * pelo GlobalModelAttributes.
     *
     * @param model envia lista de serviços para a view
     * @param session
     * @return retorna a view /templates/public/servicos-publico.html
     */
    @GetMapping("/publico")
    public String listarPublico(Model model, HttpSession session) {
        model.addAttribute("servicos", servicoRepo.findAll());
        return "public/servicos-publico";
    }

    // =====================================================================
    // 🔹 EDITAR SERVIÇO (ADMIN)
    // =====================================================================
    /**
     * Carrega os dados de um serviço para edição.
     *
     * @param id identificador do serviço
     * @param model envia o serviço selecionado e a lista completa de serviços
     * @return retorna novamente a tela administrativa com os dados preenchidos
     */
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Servico s = servicoRepo.findById(id).orElse(new Servico());
        model.addAttribute("servico", s);
        model.addAttribute("servicos", servicoRepo.findAll());
        return "admin/servicos";
    }

    // =====================================================================
    // 🔹 SALVAR OU ATUALIZAR UM SERVIÇO (ADMIN)
    // =====================================================================
    /**
     * Salva um serviço no banco de dados. A definição do preço e duração é
     * automática com base no tipo selecionado.
     *
     * Regras automáticas: - Cada tipo de serviço (PE, MAO, PE_MAO, etc.)
     * define: nome → descrição do tipo preço → valor fixo duração → minutos
     * fixos
     *
     * @param servico objeto recebido do formulário
     * @param redirectAttributes usado para enviar mensagens de sucesso/erro
     * @return redireciona para /servicos (admin)
     */
    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Servico servico, RedirectAttributes redirectAttributes) {

        // Verifica se o tipo foi informado
        if (servico.getTipo() != null) {

            // Define o nome baseado no enum TipoServico
            servico.setNome(servico.getTipo().getDescricao());

            // Define automaticamente os valores e duração conforme o tipo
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
            // Caso o usuário clique em salvar sem escolher um tipo
            redirectAttributes.addFlashAttribute(
                    "erro", "Selecione um tipo de serviço válido!");
            return "redirect:/servicos";
        }

        // Salva no banco
        servicoRepo.save(servico);
        redirectAttributes.addFlashAttribute("sucesso", "Serviço salvo com sucesso!");

        return "redirect:/servicos";
    }

    // =====================================================================
    // 🔹 REMOVER SERVIÇO (ADMIN)
    // =====================================================================
    /**
     * Remove um serviço pelo ID.
     *
     * @param id identificador do serviço
     * @param ra
     * @return redireciona para a tela de administração de serviços
     */
    @GetMapping("/remover/{id}")
    public String remover(@PathVariable Long id, RedirectAttributes ra) {

        long totalAgendamentos = agendamentoRepo.countByServicoId(id);

        if (totalAgendamentos > 0) {
            ra.addFlashAttribute("erro",
                    "Este serviço não pode ser excluído pois existem agendamentos vinculados a ele.");
            return "redirect:/servicos"; // ✔️ AJUSTADO
        }

        servicoRepo.deleteById(id);
        ra.addFlashAttribute("sucesso", "Serviço removido com sucesso!");

        return "redirect:/servicos"; // ✔️ AJUSTADO
    }

}
