package com.nexus.store.controller;

import com.nexus.store.model.table_Cliente;
import com.nexus.store.service.ClienteService;
import com.nexus.store.service.PedidoService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;
    private final PedidoService pedidoService;

    // ─── Cadastro ──────────────────────────────────────────────────────────────

    @GetMapping("/cadastro")
    public String formCadastro(Model model) {
        model.addAttribute("cliente", new table_Cliente());
        return "clientes/cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrar(@ModelAttribute table_Cliente cliente, RedirectAttributes ra) {
        if (clienteService.buscarPorEmail(cliente.getEmail()).isPresent()) {
            ra.addFlashAttribute("erro", "E-mail já cadastrado.");
            return "redirect:/cadastro";
        }
        clienteService.salvar(cliente);
        ra.addFlashAttribute("sucesso", "Cadastro realizado! Faça login.");
        return "redirect:/login";
    }

    // ─── Login / Logout ────────────────────────────────────────────────────────

    @GetMapping("/login")
    public String formLogin() {
        return "clientes/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String senha,
                        HttpSession session,
                        RedirectAttributes ra) {
        return clienteService.autenticar(email, senha)
                .map(c -> {
                    session.setAttribute("clienteLogado", c);
                    return "redirect:/area-cliente";
                })
                .orElseGet(() -> {
                    ra.addFlashAttribute("erro", "E-mail ou senha inválidos.");
                    return "redirect:/login";
                });
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    // ─── Área do Cliente ───────────────────────────────────────────────────────

    @GetMapping("/area-cliente")
    public String areaCliente(HttpSession session, Model model) {
        table_Cliente cliente = (table_Cliente) session.getAttribute("clienteLogado");
        if (cliente == null) return "redirect:/login";

        model.addAttribute("cliente", cliente);
        model.addAttribute("pedidos", pedidoService.listarPorCliente(cliente.getId()));
        return "clientes/area";
    }

    @GetMapping("/area-cliente/editar")
    public String formEditar(HttpSession session, Model model) {
        table_Cliente cliente = (table_Cliente) session.getAttribute("clienteLogado");
        if (cliente == null) return "redirect:/login";
        model.addAttribute("cliente", cliente);
        return "clientes/editar";
    }

    @PostMapping("/area-cliente/editar")
    public String atualizar(@ModelAttribute table_Cliente cliente,
                            HttpSession session,
                            RedirectAttributes ra) {
        table_Cliente logado = (table_Cliente) session.getAttribute("clienteLogado");
        if (logado == null) return "redirect:/login";
        cliente.setId(logado.getId());
        table_Cliente atualizado = clienteService.atualizar(cliente);
        session.setAttribute("clienteLogado", atualizado);
        ra.addFlashAttribute("sucesso", "Dados atualizados com sucesso!");
        return "redirect:/area-cliente";
    }

    // ─── Admin: lista clientes ─────────────────────────────────────────────────

    @GetMapping("/admin/clientes")
    public String listarAdmin(Model model) {
        model.addAttribute("clientes", clienteService.listarTodos());
        return "clientes/lista-admin";
    }
}
