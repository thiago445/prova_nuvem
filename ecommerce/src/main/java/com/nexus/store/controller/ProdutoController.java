package com.nexus.store.controller;

import com.nexus.store.model.table_Produto;
import com.nexus.store.service.ProdutoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/produtos")
@RequiredArgsConstructor
public class ProdutoController {

    private final ProdutoService produtoService;

    @GetMapping
    public String listar(Model model,
                         @RequestParam(required = false) String marca,
                         @RequestParam(required = false) String modelo,
                         @RequestParam(required = false) Double precoMax) {
        var lista = (marca != null || modelo != null || precoMax != null)
                ? produtoService.buscar(marca, modelo, precoMax)
                : produtoService.listarTodos();
        model.addAttribute("produtos", lista);
        model.addAttribute("marca", marca);
        model.addAttribute("modelo", modelo);
        model.addAttribute("precoMax", precoMax);
        return "produtos/lista";
    }

    @GetMapping("/novo")
    public String formNovo(Model model) {
        model.addAttribute("produto", new table_Produto());
        model.addAttribute("modo", "novo");
        return "produtos/form";
    }

    @PostMapping("/novo")
    public String salvar(@ModelAttribute table_Produto produto,
                         @RequestParam("imagemFile") MultipartFile imagemFile,
                         RedirectAttributes ra) {
        try {
            produtoService.salvar(produto, imagemFile);
            ra.addFlashAttribute("sucesso", "Produto cadastrado com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao salvar: " + e.getMessage());
        }
        return "redirect:/produtos";
    }

    @GetMapping("/editar/{marca}/{id}")
    public String formEditar(@PathVariable String marca,
                             @PathVariable String id,
                             Model model) {
        return produtoService.buscarPorId(marca, id)
                .map(p -> {
                    model.addAttribute("produto", p);
                    model.addAttribute("modo", "editar");
                    return "produtos/form";
                })
                .orElse("redirect:/produtos");
    }

    @PostMapping("/editar/{marca}/{id}")
    public String atualizar(@PathVariable String marca,
                            @PathVariable String id,
                            @ModelAttribute table_Produto produto,
                            @RequestParam("imagemFile") MultipartFile imagemFile,
                            RedirectAttributes ra) {
        try {
            produto.setId(id);
            produto.setMarca(marca);
            produtoService.atualizar(produto, imagemFile);
            ra.addFlashAttribute("sucesso", "Produto atualizado com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", "Erro ao atualizar: " + e.getMessage());
        }
        return "redirect:/produtos";
    }

    @PostMapping("/deletar/{marca}/{id}")
    public String deletar(@PathVariable String marca,
                          @PathVariable String id,
                          RedirectAttributes ra) {
        produtoService.deletar(marca, id);
        ra.addFlashAttribute("sucesso", "Produto removido.");
        return "redirect:/produtos";
    }

    @GetMapping("/{id}")
    public String detalhe(@PathVariable String id, Model model) {
        return produtoService.buscarPorId(id)
                .map(p -> {
                    model.addAttribute("produto", p);
                    return "produtos/detalhe";
                })
                .orElse("redirect:/");
    }
}
