package com.nexus.store.controller;

import com.nexus.store.model.table_Cliente;
import com.nexus.store.model.talbe_Pedido;
import com.nexus.store.model.table_Produto;
import com.nexus.store.service.PedidoService;
import com.nexus.store.service.ProdutoService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final ProdutoService produtoService;
    private final PedidoService pedidoService;

    @GetMapping("/{produtoId}")
    public String formCheckout(@PathVariable String produtoId,
                               @RequestParam(defaultValue = "1") int quantidade,
                               HttpSession session,
                               Model model,
                               RedirectAttributes ra) {
        table_Cliente cliente = (table_Cliente) session.getAttribute("clienteLogado");
        if (cliente == null) {
            ra.addFlashAttribute("info", "Faça login para comprar.");
            return "redirect:/login";
        }

        Optional<table_Produto> opt = produtoService.buscarPorId(produtoId);
        if (opt.isEmpty()) {
            ra.addFlashAttribute("erro", "Produto não encontrado.");
            return "redirect:/";
        }

        table_Produto produto = opt.get();
        if (produto.getQuantidade() < quantidade) {
            ra.addFlashAttribute("erro", "Estoque insuficiente. Disponível: " + produto.getQuantidade());
            return "redirect:/produtos/" + produtoId;
        }

        model.addAttribute("produto", produto);
        model.addAttribute("cliente", cliente);
        model.addAttribute("quantidade", quantidade);
        model.addAttribute("metodosPagamento", talbe_Pedido.MetodoPagamento.values());
        model.addAttribute("metodosEntrega", talbe_Pedido.MetodoEntrega.values());
        return "checkout";
    }

    @PostMapping("/confirmar")
    public String confirmar(@RequestParam String produtoId,
                            @RequestParam int quantidade,
                            @RequestParam String metodoPagamento,
                            @RequestParam String metodoEntrega,
                            @RequestParam(required = false) String observacoes,
                            HttpSession session,
                            RedirectAttributes ra) {
        table_Cliente cliente = (table_Cliente) session.getAttribute("clienteLogado");
        if (cliente == null) return "redirect:/login";

        talbe_Pedido pedido = new talbe_Pedido();
        pedido.setClienteId(cliente.getId());
        pedido.setClienteNome(cliente.getNome());
        pedido.setProdutoId(produtoId);
        pedido.setQuantidade(quantidade);
        pedido.setMetodoPagamento(metodoPagamento);
        pedido.setMetodoEntrega(metodoEntrega);
        pedido.setEnderecoEntrega(
                cliente.getEndereco() + ", " + cliente.getCidade() + " - " + cliente.getEstado());
        pedido.setObservacoes(observacoes);

        Optional<talbe_Pedido> resultado = pedidoService.processarPedido(pedido);
        if (resultado.isPresent()) {
            ra.addFlashAttribute("pedidoConfirmado", resultado.get());
            ra.addFlashAttribute("sucesso", "Pedido realizado com sucesso!");
            return "redirect:/checkout/sucesso";
        } else {
            ra.addFlashAttribute("erro", "Não foi possível processar o pedido. Verifique o estoque.");
            return "redirect:/checkout/" + produtoId;
        }
    }

    @GetMapping("/sucesso")
    public String sucesso(HttpSession session, Model model) {
        table_Cliente cliente = (table_Cliente) session.getAttribute("clienteLogado");
        if (cliente == null) return "redirect:/";
        // O pedido é passado via Flash Attributes pelo redirect
        return "checkout-sucesso";
    }

    // Admin: todos os pedidos
    @GetMapping("/admin/pedidos")
    public String listarPedidos(Model model) {
        model.addAttribute("pedidos", pedidoService.listarTodos());
        return "pedidos/lista-admin";
    }
}
