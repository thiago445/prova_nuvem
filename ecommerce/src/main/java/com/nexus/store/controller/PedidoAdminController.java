package com.nexus.store.controller;

import com.nexus.store.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller auxiliar para operações administrativas de pedido.
 */
@Controller
@RequestMapping("/checkout/admin")
@RequiredArgsConstructor
public class PedidoAdminController {

    private final PedidoService pedidoService;

    @PostMapping("/status")
    public String atualizarStatus(@RequestParam String clienteId,
                                  @RequestParam String pedidoId,
                                  @RequestParam String status,
                                  RedirectAttributes ra) {
        pedidoService.atualizarStatus(clienteId, pedidoId, status);
        ra.addFlashAttribute("sucesso", "Status atualizado para: " + status);
        return "redirect:/checkout/admin/pedidos";
    }
}
